# Main backend: local development

The main backend runs FastAPI through Uvicorn on port `8000`. VS Code launch profiles run it directly on the Mac using `debugpy`, with `--host 0.0.0.0` so a physical iPhone can connect over the local network.

Source Compose publishes main on loopback by default. For local devices, set `BACKEND_BIND` to the Mac's LAN address. Managed installations expose HTTPS through Caddy.

Main verifies the App Check token with Firebase Admin, then compares its signed `sub` with `firebase_app_ids` in the selected server-only `server.json`. Production accepts the iOS and Android Production registrations. Development accepts Local and Development registrations on both platforms. A valid token from another registration receives HTTP 403. When registering a replacement app, update the matching list before distributing the build. In Firebase Console, keep registered debug tokens limited to non-production App IDs. [Firebase backend verification](https://firebase.google.com/docs/app-check/custom-resource-backend)


Docker runs the backend as UID/GID `10001:10001`. `make start-backend-main-development` and `make start-backend-main-production` build the image, prepare mounted directory permissions with a temporary root helper, and start the backend. The helper preserves host file owners, grants the application group read access to credentials and write access to logs, and removes world access. Credentials remain mounted read-only. VS Code launches continue to run as the local user.

## Launch profiles

| VS Code profile | Configuration | Generation |
|---|---|---|
| `Backend: Local Mock (Cold)` | `config/development`, recreated local billing database | Local RU/EN fixtures; clears local billing data before every run |
| `Backend: Local Inference (Cold)` | `config/development`, recreated local billing database | Real GPU inference; clears local billing data before every run |
| `Backend: Development` | `config/development` | Real GPU inference |
| `Backend: Local Inference` | `config/development`, local billing database | Real GPU inference, including DGX Spark |
| `Backend: Local Mock` | `config/development` | Local RU/EN fixtures |
| `Backend: Production` | `config/production` | Real GPU inference |

Each profile's prelaunch task merges the existing shared `secrets/.env` and selected `secrets/.env.development` or `secrets/.env.production` into the ignored `secrets/.env.running`. `Variables` reads process environment values; it does not load an environment file itself.

For a clean billing test, use `Backend: Local Mock (Cold)` or
`Backend: Local Inference (Cold)` with the iOS
`DoglyadAI-Debug-Local-Clean` scheme. Stop the existing local backend before starting
this profile. See [BILLING_LOCAL.md](BILLING_LOCAL.md#чистый-локальный-запуск).

`ENVIRONMENT` selects configuration documents and the Robokassa payment mode: `development` accepts only test shops/payments, `production` accepts only live shops/payments. The selected profile supplies the matching merchant credentials; there is no separate payment-mode switch. `MODEL_SERVICE_TYPE` independently selects `inference` or `mock`; the default is `inference`. The launch profiles set this value explicitly so switching back to Development or Production restores real inference.

For a local main backend connected to DGX, select `Backend: Local Inference`
instead. This profile prepares the same local PostgreSQL database as Local Mock,
but routes generation through the existing `INFERENCE_ENDPOINTS_PATH` map.
A dedicated local main node can reach the DGX from its configured Tailscale address. Alternatively, forward a loopback port through an authorized development main node. See the
[DGX setup guide](../../deploy/dgx-spark/README.md).

To use local fixture generation:

1. Stop the running backend instance so port `8000` is free.
2. Select `Backend: Local Mock` in VS Code's Run and Debug panel and start it.
   Local profiles now run both the API and the report worker through `app.local_main`.
   The launcher creates and reuses a private local encryption key automatically.
   Restart an already running debug session after updating these profiles.
3. Run `make init-client-local` to point both mobile clients at the Mac, then select `DoglyadAI-Debug-Local` in Xcode or the Android `localDebug` variant. Run the command again if the Mac's local IP address changes.

Startup logs contain `Model service type: mock` and `Mock model service configured; GPU inference is not used`.

## Local logs

`app.local_main` writes logs to the console and to
`backend/main/logs/local/backend.log` by default. This applies to all four Local
profiles, including Cold, and to direct launcher runs. The file contains application
and report-worker messages, API errors, and Uvicorn access and lifecycle messages.
It appends across restarts; a Cold database reset does not clear these logs.

Files rotate daily at midnight UTC as `backend.log.YYYY-MM-DD`. `LOG_DIR` overrides
the directory; `LOG_RETENTION_DAYS` controls the number of daily archives retained
(365 by default). The default directory is ignored by Git. Request bodies, tokens
and payment-provider response bodies are not added to these logs.

Read recent messages or follow new ones from the repository root:

```sh
tail -n 100 backend/main/logs/local/backend.log
tail -f backend/main/logs/local/backend.log
```

## What is mocked

`NeuralModelServiceFactory.create()` creates one `MockNeuralModelService` at startup. Both generation routes keep their normal prompts, schemas, validation and response models. The internal `NeuralModelServiceRequest` identifies the operation and resolved language; this metadata is not added to the GPU HTTP request or client API.

- `POST /v1/ultrasound/report_generations` starts a job and returns `202`. Read its snapshot or SSE events to receive the selected language's demonstration report. Explicit measurement fragments from the examination notes are appended verbatim, using the same localized pattern as content validation. Values from the report template are not copied. Recommendations and description remarks follow the request flags. Photo remarks appear only when requested and photos are present: each uploaded photo receives two fixed points using its actual ID.
- `POST /v1/ultrasound/parse_transcript` returns fixture proposals whose evidence appears exactly once in the supplied transcript, ignoring case. The normal source validator still checks the result. Unmatched input receives no canned proposals; existing source-based validation can still extract explicitly labeled fields from that input.

Fixtures live in [`mock/`](mock/), beside `config`, with one `report.json` and `voice_form.json` per language. They are loaded and validated at startup; restart the backend after editing them. Docker copies them separately with `COPY mock /app/mock`.

The mock service does not call a GPU VM or read `INFERENCE_ENDPOINTS_PATH`. Firebase credentials and valid App Check tokens are still required. Configuration, localization, templates, rate limiting and report email delivery remain real, including SMTP.

Voice generation uses field-specific constraints for canonical gender and ISO date strings. Source validation independently verifies the actual date and gender, normalizes patient-name case, and retains valid, transcript-cited model proposals for clinical text. Differences from independently extracted source sections mark those proposals for physician review. Quoted evidence stays verbatim.

For dictation parsing, main resolves the selected examination's localized `contextualStrings` from its own configuration and includes them in the GPU prompt with `medicalTermCorrectionPrompt`. The vocabulary helps repair misrecognized medical terms and supplies no patient findings. Numbers, units, negations, laterality, identities and dates must remain unchanged; ambiguous terms must be retained. Report generation receives the examination data without this vocabulary or its correction instruction, so reference terms cannot be mistaken for missing patient findings.

During dictation parsing, a nonblank clinical `value` with valid verbatim `evidence` is retained even when it changes words, measurements, negations or laterality; differences receive `questionable` accuracy for physician review. Source extraction fills clinical fields omitted by the model. `medicalTermCorrections` belongs only to the client's preprocessing corrector and never limits the model's proposed corrections. Report validation permits medical term repairs while retaining its checks on explicit measurements and misplaced sections.

Report prompts separate an explicitly dictated conclusion from findings. Templates supply structure, not evidence of normality. Content validation removes a misplaced conclusion or complaint section only when its complete text is independently supported by the corresponding section. It retains following findings and rejects changed or missing explicit length/volume measurements; unsupported section removal also fails validation. These checks supplement generation and do not establish the clinical accuracy of an image interpretation.

## Server speech recognition

T-one runs on main CPU in one dedicated process. The GPU service receives only the transcript parsing prompt. See [SPEECH.md](SPEECH.md) for setup, limits and retry behavior.

## Voice test scenarios

The `transcript` in each `voice_form.json` is a sample dictation, and `generation` contains its expected model proposals. You can dictate the whole sample or a fragment with the same evidence text. It is a deterministic fixture matcher, not a replacement speech parser.

Russian sample:

> Номер исследования 123. Пациент Иванов Иван Иванович. Пол мужчина. Дата рождения 15 января 1985 года. Рост 180 сантиметров. Вес 75 килограммов. Жалобы: боль в животе. Описание исследования: контуры печени ровные, эхогенность не изменена.

English sample:

> Examination number 123. Patient John Smith. Male. Date of birth January 15, 1985. Height 180 centimeters. Weight 75 kilograms. Complaints: abdominal pain. Examination description: liver contours are smooth, echogenicity is unchanged.

The fixtures affect server-side parsing only. If the iOS app selects Apple Foundation Models for on-device parsing, that operation does not reach this backend.

## AI settings and parser selection

The current client/report contract uses `settingsAI` (`SettingsAI`), including report generation parameters, `transcriberType` and `transcriptParserType`. The iOS `SettingsAIRepository` persists the complete settings as one encoded value. Transcription defaults to WhisperKit; the initial parser is FoundationModels when available for the current device and locale, otherwise server parsing. Subsequent runs honor the saved choice.

`POST /v1/ultrasound/parse_transcript` accepts `selectedNeuralModelId` alongside `ultrasoundExaminationTypeId` and `transcript`. It resolves that model through the same published model catalog as report generation. The selected model ID is required; missing, null or blank values return 422. The server-only `server.json` contains the parsing token limit under `voice_form_parsing`; parsing keeps its own prompt, schema and temperature of zero. This endpoint accepts only a transcript; T-one audio uses `/v1/ultrasound/parse_audio`.

The SettingsAI screen and its entry cards are available independently of Pro. In iOS, `entitlement.settingsAI` applies only to report-generation controls: Markdown, temperature and token limit require an active Pro subscription with this entitlement available. Speech choices stay editable. Saving speech choices without Pro preserves stored report-generation preferences; generation uses the default report parameters until Pro access is available. Mapping `SettingsAIDB` to the domain trims speech identifiers and defaults missing, blank or unknown values to WhisperKit and server parsing without throwing.


## Application composition and dependencies

`DATABASE_URL` connects the main API and workers to one application PostgreSQL
database per environment. It stores subscriptions, payments, usage and encrypted
report-generation jobs. `ApplicationDatabase` owns the connection and sessions;
`ApplicationBase` holds the shared ORM metadata. The PostgreSQL database and Docker
service are named `doglyad_database`. Billing-specific tables retain their domain names.

`app.main` creates its HTTP application through `ApplicationFactory.create_main()`;
`app.payment_main` uses `create_payment()`. Every application gets independent settings,
request policies and rate limits. `MainLifespan` owns its HTTP client/database resources,
loads `Configuration`, calls `AppCheck.initialize()` and delegates service composition
to `ServiceFactory`. `ServiceDependencies` retrieves these ready instances from
`MainContainer`; it does not construct services per request. Resources close on shutdown
and startup failure.

`python -m app.billing_worker` starts the independent `BillingWorker`. It uses its own
HTTP client and `ApplicationDatabase` with the same configured PostgreSQL ledger. It creates
only billing services through `ServiceFactory`; it does not build FastAPI routes,
initialize Firebase, select a model or construct SMTP services. Cancellation closes
both its connection pool and HTTP client. See [BILLING.md](BILLING.md).

HTTP handlers receive services and the request language through FastAPI `Depends`. `ReportGenerationService`, `TranscriptParsingService`, `ConfigurationResponseService` and `ReportEmailService` own their respective operations. Their dependencies are passed through constructors; language, App Check token and request ID remain per-request method arguments. `ConfigurationLoader` returns data instead of publishing module-global dictionaries. `PromptFactory`, `ReportValidator` and `VoiceFormValidator` receive their configuration or localization explicitly.

## Server configuration

Report requests accept only `male` or `female` for `patientGender`, matching the iOS enum and voice parsing contract. Optional `patientHeight` (cm) and `patientWeight` (kg) accept finite positive JSON numbers or `null`; zero, negatives, booleans and numeric strings return `422` with the affected field location. No arbitrary upper medical bounds are imposed.

Each environment has `config/<environment>/server.json`, baked into the image alongside the application documents. This file is server-only and is never returned by configuration endpoints. Restart or redeploy after editing it. `Variables` supplies environment selection, paths, credentials, SMTP connection details and model-service selection. Operational timeouts are configured in JSON rather than `INFERENCE_REQUEST_TIMEOUT_SECONDS`.

- `endpoints`: the exact `/v1` paths, requests per minute per client IP, and maximum HTTP body sizes in bytes. Startup rejects missing or unknown paths. Rate counters are per application process; the deployment uses one Uvicorn worker.
- `inference`: HTTPX connect, read, write and pool timeouts plus an overall operation deadline. The 130-second operation deadline bounds the outgoing inference call and maps expiry to `504`. Inference overload remains `503` with `Retry-After`.
- `max_image_bytes`: maximum decoded bytes per Base64 image (4 MiB). Image count comes from `application.json` → `ultrasound.scanPhotoMaxNumber` (currently six). Invalid Base64 is rejected before generation.
- `voice_form_parsing.maxTokens`: generation token limit for voice parsing. The transcript length comes from the public `application.json` module configuration.
- `email`: SMTP socket timeout (15 seconds), attachment count, per-attachment bytes and total decoded attachment bytes. TLS verifies the SMTP server certificate and hostname. SMTP exceptions are logged by category without addresses or remote replies. Session shutdown errors do not turn an accepted send into a failed operation. SMTP acceptance does not establish delivery to the final mailbox or deduplicate separate client requests.

Main and the billing gateway each allow up to 80 MiB of concurrent request bodies and 115 seconds to receive a body. The deployed Uvicorn processes limit concurrency to 128. Caddy allows 10 seconds for request headers and 120 seconds for the body. The report and email body limit is 40 MiB. Six images of up to 4 MiB occupy about 32 MiB after Base64 encoding, leaving roughly 8 MiB for text and JSON. All fields contribute to the actual UTF-8 body size, including JSON escaping. This body bound and the selected model's token/context capacity are separate from per-field character limits.

## Module configuration and input lengths

Both environments publish independent `scan`, `scanSpeech`, `templateAdd`, `templateEdit`, `readyMadeTemplateList`, `userSettings` and `settingsAI` sections in `application.json`. These sections belong to their modules and may gain other settings. `ApplicationModuleConfig` validates this subset without creating a second model for the complete application document. Every configured maximum is a required positive integer; there are no runtime fallbacks for missing module sections.

The `update` object immediately after `isServiceAvailable` supplies complete HTTPS
destinations through `appleUpdateUrl`, `ruStoreUpdateUrl` and `googlePlayUpdateUrl`.
`UpdateConfig` validates all three at startup. `/v1/application_config` preserves
these URLs unchanged. iOS decodes only `appleUpdateUrl`; Android decodes only
`ruStoreUpdateUrl` and `googlePlayUpdateUrl`. Clients do not append identifiers or store update links in
build configuration. The former top-level `androidPackage`, `appStoreId` and
`appleUpdateUrl` fields are removed. Deploy the matching backend and clients together.

The required `legal` object contains `legalDate`, `privacyPolicyUrl` and
`termsAndConditionsUrl`. `LegalConfig` validates the timezone-aware revision date
and document URLs at startup. Billing reads the current revision from
`legal.legalDate`; purchase requests still carry the user's accepted `legalDate`.
Moving these fields does not change the document revision or stored consent.

| Module | Maximum characters |
|---|---|
| `scan` | Examination number 64; patient name 256; height/weight input 6 each; complaints 4000; examination description 8000 |
| `scanSpeech` | Transcript 8000 |
| `templateAdd`, `templateEdit` | Independently configured name 120 and content 8000 |
| `readyMadeTemplateList` | Search input 200 |
| `userSettings` | Email input 254 |
| `settingsAI` | Temperature input 8; max-token input 4 |

Main checks examination strings, transcript, email recipient and selected template before model execution or SMTP. `TextLengthValidator` counts extended Unicode grapheme clusters through pinned `regex`, matching the client formatter's whole-character counting for combining marks and emoji. Overflows return `422 textTooLong` with safe `fields` locations, without truncating server input. Numeric API values retain their numeric constraints; their input-string limits apply in the editor. Generation accepts template content up to the larger of the two independent editor limits. Published ready-made templates must fit both editors, checked at startup.

iOS creates each controller with `DTextFieldMaxLengthFormatter` last and a length validator using its module configuration. Ordinary entry and `setText` obey the formatter. `restoreText` preserves saved drafts, templates, preferences and recognized speech, displaying validation errors when a newly lowered limit is exceeded. Draft snapshots retain the full source; automatic and manual dictation parsing validate the editor before running. Bootstrap/preview `ApplicationConfig.default` uses unbounded placeholders while the service is unavailable; successful server decoding requires all real module limits.

The unused `defaultPatientHeightCM` and `defaultPatientWeightKG` settings have been removed; new examinations still leave both fields empty. Configurations are baked into backend images: change the environment's JSON, deploy the backend and reload application configuration. No iOS rebuild is needed for changing the published limits.

`RequestBodyLimitMiddleware` checks both declared and actually received bytes before JSON parsing, including requests with chunked bodies or incorrect `Content-Length`. Oversized HTTP bodies or decoded images return `413`; excessive photo counts and invalid encodings return `422`. This protection works with a direct Uvicorn launch and does not require Caddy. Local VS Code and `make start-backend-main-*` launches use Uvicorn directly; the separate `deploy/` VM composition still includes Caddy.


## API error contract

See [ERRORS.md](ERRORS.md). Expected failures are classes in `app/error/`, with code, description and status defined in the class. `ApiErrorHandler` formats errors from services, validation and body-limit middleware. `ApiErrorMiddleware` catches unexpected failures before they escape to the ASGI server's logger. Responses contain `code`, `detail`, `requestId`, and optional validation `fields`; `requestId` matches `X-Request-ID`. The current iOS transport handles HTTP failure statuses and does not decode the former FastAPI error body.

## Billing

StoreKit 2, Robokassa, anonymous identities, PostgreSQL migrations and launch prerequisites: [BILLING.md](BILLING.md).
Merchant activation, NPD receipt verification and Apple external-purchase reporting prerequisites: [BILLING_RELEASE_PLAN.md](BILLING_RELEASE_PLAN.md).
Backup and restoration templates: [deploy/database/README.md](../../deploy/database/README.md).

## Потоковая генерация

Запуск worker, контракт SSE и восстановление после обрыва описаны в
[REPORT_STREAMING.md](REPORT_STREAMING.md).

### Доступность сервиса и режим подписок

Для каждого окружения задайте правила в `config/<environment>/service_availability.json`. Основной API возвращает в `GET /v1/application_config` только решение `serviceAvailability`. Ответ зависит от подключения и содержит `Cache-Control: private, no-store`. Для остальных клиентских маршрутов региональный отказ возвращает HTTP 403 с кодом `countryUnavailable` или `countryUnknown`. Платёжный шлюз обрабатывает уведомления провайдеров отдельно.

```json
{
    "defaultAllowedCountryCodes": ["RU", "KZ"],
    "overrides": [
        {
            "platform": "android",
            "versionBelow": "1.5.0",
            "allowedCountryCodes": ["RU"]
        }
    ]
}
```

Используйте двухбуквенные коды стран в верхнем регистре. Значение `null` разрешает все страны, а `[]` закрывает доступ из всех стран. Совпавшее исключение полностью заменяет общий список. Для платформы `ios` или `android` можно задать точную `version` или диапазон с включительной границей `versionFrom` и исключительной `versionBelow`. Обе границы необязательны. Номер версии состоит из трёх чисел. Бэкенд отклоняет пересекающиеся правила для одной платформы при загрузке конфигурации.

Клиенты передают `X-App-Platform` и `X-App-Version` в запросах. При наличии исключений API сверяет платформу с проверенным Firebase App ID и проверяет формат версии. Версию сообщает приложение. Для стран, закрытых для всех клиентов, задайте одинаковое ограничение во всех применимых правилах.

При непустом списке стран установите GeoLite2 Country в `geoip/GeoLite2-Country.mmdb` рядом с Compose-файлом основного API. Compose монтирует каталог в `/app/geoip` только для чтения. Для запуска Python можно переопределить путь через `GEOIP_COUNTRY_DATABASE_PATH`. Используйте `geoipupdate` для обновления файла и перезапускайте основной API после замены базы. Отсутствие необходимой базы останавливает запуск API. Для исходной конфигурации без ограничений база не требуется. [Инструкция MaxMind по обновлению базы](https://dev.maxmind.com/geoip/updating-databases/)

Поле `subscriptionMode` в `application.json` принимает `{"type":"standard"}` для обычной оплаты или `{"type":"fullAccess","tier":"pro"}` для полного доступа. Конфигурация применяется при запуске API и обработчика генерации. Клиенты читают её при инициализации. Полный доступ действует до смены режима, открывает функции Pro и снимает дневную квоту. Учёт владельца отчёта, проверка доступности модели и технические ограничения запросов продолжают действовать. Режим блокирует создание новых заказов в приложении. Уже оформленные автопродления и сверка платежей следуют действующим условиям провайдера.
