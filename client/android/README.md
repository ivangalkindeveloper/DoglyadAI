# DoglyadAI для Android

Папки проекта используют lowercase, Kotlin-файлы — PascalCase. Например,
`doglyadai/src/main/kotlin/com/medical/doglyad/ai/application/module/history/viewmodel/HistoryViewModel.kt`.
Логические имена Gradle-модулей, например `:DoglyadAI`, связаны с папками
через `projectDir` в `settings.gradle.kts`. Служебные имена Android и Gradle,
включая `src/androidTest` и `AndroidManifest.xml`, следуют правилам инструментов.

Базовый Kotlin-пакет и namespace приложения — `com.medical.doglyad.ai`.
Namespace библиотек добавляет суффикс модуля, например `.ui`, `.database`
или `.network`. Пакет тестов — `com.medical.doglyad.ai.tests`.
Пакеты внешних зависимостей сохраняют имена их авторов.

Клиент на Kotlin и Jetpack Compose. Откройте эту папку в Android Studio.
Различия платформ: [матрица соответствия](../parity.json).
Проверки: [test/android](../../test/android/README.md).

## Сборка

Нужны JDK 17, Android SDK 36 и Build Tools 35.0.0. Версии Gradle 8.13,
AGP 8.13.2, Kotlin 2.3.21 и Compose BOM 2025.09.01 закреплены в проекте.
Для WhisperKit также нужны NDK 29.0.13113456, CMake 3.22.1, Python 3, Git и curl.
Gradle загружает закреплённые заголовки при первой сборке и проверяет SHA-256.
Укажите `sdk.dir` в игнорируемом `local.properties` либо установите `ANDROID_HOME`.

Из корня репозитория:

```sh
git submodule update --init --recursive
make build-android-local
make test-android
make lint-android
make check-client-parity
```

Варианты: `localDebug`, `developmentDebug`, `productionRelease`.
Application IDs: `com.medical.doglyad.ai.local`, `com.medical.doglyad.ai.development`,
`com.medical.doglyad.ai`. Production APK нужно подписать перед распространением.
Выполните `make init-client-local`, чтобы записать адрес Mac из `en0` в локальные
конфиги iOS и Android. Команда меняет только `BASE_URL`, сохраняет токен и остальные
значения. Оба локальных файла должны существовать и содержать один `BASE_URL`.
Без локального конфига Android использует `http://10.0.2.2:8000` для эмулятора.
В Development и Production разрешён HTTPS. Адреса серверов не угадываются.

## Подпись первой сборки

В Android Studio откройте `client/android`, затем выберите
**Build → Generate Signed Bundle / APK → APK** и модуль `DoglyadAI`.
Нажмите **Create new** и создайте хранилище ключа вне репозитория, например
`~/Signing/DoglyadAI/release.jks`. Укажите собственный пароль, alias `doglyadai`
и срок действия не меньше 25 лет. Сохраните резервную копию ключа и пароль.
Для сборки выберите `productionRelease`. Готовый подписанный APK можно найти
через **Locate** в уведомлении Android Studio и загрузить в RuStore.
Мастер передаёт настройки подписи этой сборке; обычный
`make build-android-production` пока создаёт неподписанный APK.

При последующем подключении Google Play выберите загрузку собственного ключа
подписи в Play App Signing, чтобы использовать тот же сертификат в обоих
магазинах. Для загрузки в Google Play мастер создаёт Android App Bundle.
См. [подпись Android-приложения](https://developer.android.com/studio/publish/app-signing).

Ссылки обновления задаются на сервере в `backend/main/config/<environment>/application.json`,
в объекте `update`: `appleUpdateUrl`, `ruStoreUpdateUrl`, `googlePlayUpdateUrl`.
Все значения — полные HTTPS-ссылки на карточки приложения. Клиенты получают их
через `/v1/application_config`; пересборка для изменения ссылки не нужна.
Android определяет установщик: `ru.vk.store` — RuStore, `com.android.vending` —
Google Play. При неизвестном или недоступном источнике экран NewVersion показывает
две кнопки: RuStore и Google Play. Известный источник даёт одну кнопку «Обновить».
Проверка мажорной версии остаётся общей для обеих платформ.

## Локальный запуск с очисткой

В Android Studio выберите `localDebug` в **Build Variants** для модуля `DoglyadAI`.
Затем выберите один из общих профилей в `.run/`:

* `DoglyadAI-Debug-Local` сохраняет данные.
* `DoglyadAI-Debug-Local-Clean` очищает общую и защищённую базы перед регистрацией
  нового анонимного пользователя: исследования, фотографии, шаблоны, черновик,
  настройки, onboarding, принятие документов, billing identity, recovery key и
  ожидающую оплату.

Android Studio выбирает вариант сборки отдельно от профиля запуска. Эти профили
не переключают Build Variant автоматически. Очистка защищена проверками DEBUG,
application ID Local и окружения development. На другом варианте она не сработает.
Используйте Run или Debug с новым запуском приложения, а не Apply Changes.
Пересоздание Activity и восстановление процесса не повторяют очистку.
При ошибке хранения инициализация останавливается до регистрации пользователя.

Профиль Clean передаёт `-S --ez resetLocalData true`: останавливает старый процесс
и запускает Activity с флагом очистки. После установки
`localDebug` тот же новый запуск можно выполнить через ADB:

```sh
adb shell am start -S -n com.medical.doglyad.ai.local/com.medical.doglyad.ai.MainActivity --ez resetLocalData true
```

Очищаются данные двух баз приложения. Системные разрешения, данные Firebase SDK
и серверная БД остаются. Для очистки локальной серверной БД отдельно запустите
`Backend: Local Mock (Cold)` или `Backend: Local Inference (Cold)` в VS Code.

## Firebase и окружение

Зарегистрируйте Android-приложение для каждого используемого application ID.
Сохраните скачанные `google-services.json` без изменения имени:

| Окружение | Путь из корня репозитория | Package name в Firebase |
|---|---|---|
| Local | `client/android/firebase/local/google-services.json` | `com.medical.doglyad.ai.local` |
| Development | `client/android/firebase/development/google-services.json` | `com.medical.doglyad.ai.development` |
| Production | `client/android/firebase/production/google-services.json` | `com.medical.doglyad.ai` |

Если каталог отсутствует, создайте его вручную. Весь `firebase/` исключён из Git.
Debug и Release одного окружения используют один JSON. Сборка автоматически
выбирает Android client с совпадающим package name и читает его Firebase application
ID, API key и общий project ID. Некорректный JSON, отсутствие подходящего client
или обязательного значения останавливают сборку с указанием файла.

Окружения читаются из отдельных файлов `client/android/config/local.properties`,
`development.properties` и `production.properties`. Имена ключей одинаковы:

```properties
ENVIRONMENT=development
BASE_URL=http://10.0.2.2:8000
```

Local и Development используют `ENVIRONMENT=development`, Production —
`ENVIRONMENT=production`. Для Development и Production нужен HTTPS.
В `.properties` пишите обычные `http://` и `https://`, без Xcode-экранирования `$()`.
Ссылки магазинов не входят в BuildConfig. Старое локальное свойство
`ANDROID_UPDATE_URL`, если оно осталось в файле, больше не используется.
Gradle-параметр вида `-Plocal.BASE_URL=...` переопределяет значение соответствующего
файла. Файлы конфигурации не коммитятся. Корневой `client/android/local.properties`
содержит только путь к Android SDK.

Укажите `APP_CHECK_DEBUG_TOKEN` в `config/local.properties`. Для `localDebug`
Gradle передаёт его через ресурс `firebase_app_check_debug_token` в штатный
Firebase Debug Provider. Для этого оба провайдера App Check закреплены на
версии 20.1.0. После изменения токена пересоберите приложение.
Тот же токен используется при обычном запуске, Local-Clean и E2E. В Development,
Production и любом Release этот ресурс из конфигурации не генерируется.
Пустое значение сохраняет обычную генерацию токена самим SDK.
`init-client-local` сохраняет заданное значение. Токен должен быть зарегистрирован
для Android Local в Firebase App Check один раз.

Gradle создаёт из той же конфигурации ресурсы `google_app_id`, `google_api_key`
и `project_id` для Firebase SDK. Исходные JSON-файлы остаются в `firebase/`.
Analytics включается при инициализации приложения после App Check. Экраны
отправляют общие с iOS события через `AnalyticsManager`; автоматический учёт
Activity и сбор Advertising ID выключены. Preview и offline-тесты не отправляют
события. Crashlytics подключён через Firebase SDK и Gradle plugin. Сбор диагностики
включается в обычной инициализации; фиксированные Preview его не включают.
Доставка событий и отчётов в Firebase Console пока не проверена.

Для CI без JSON можно передать `-Plocal.FIREBASE_APPLICATION_ID=...`,
`-Plocal.FIREBASE_API_KEY=...` и `-Plocal.FIREBASE_PROJECT_ID=...` либо указать
`FIREBASE_APPLICATION_ID`, `FIREBASE_API_KEY` и `FIREBASE_PROJECT_ID` в файле
нужного окружения. Для других окружений замените префикс Gradle-параметра.
Если JSON присутствует, все три значения
берутся из него; отдельные properties их не переопределяют. Firebase application ID
и package name — разные значения. ID iOS-приложения использовать нельзя.
Без JSON и явных Firebase properties приложение собирается для проверок,
но инициализация Firebase при запуске завершается bootstrap error.

В debug-сборке без фиксированного Local-токена зарегистрируйте выданный SDK
debug token в Firebase App Check.
В release используется Play Integrity. App Check обязателен до загрузки
конфигурации и локализации. Без настройки приложение показывает bootstrap error.
App Check проверяет токен на сервере. Release не содержит Local debug-токен.
Инструкция Firebase: [App Check](https://firebase.google.com/docs/app-check/android/play-integrity-provider).

Первый магазин — RuStore, затем Google Play. Для выпуска только в RuStore
официальная рекомендация Firebase для распространения вне Google Play:
`PLAY_RECOGNIZED` и `LICENSED` не требуются, минимальная проверка устройства —
`Device integrity`. Стандартное требование `PLAY_RECOGNIZED` не подходит приложению,
которое ещё не опубликовано в Google Play. Эти параметры настраиваются в Firebase
Console; перед выпуском добавьте SHA-256 сертификата фактической подписи приложения.
При подключении второго магазина повторно проверьте настройки и сертификаты.
Play Integrity требует Google Play services. Поддержка устройств без них нужна,
но текущая release-реализация её ещё не обеспечивает: App Check блокирует даже
начальную загрузку конфигурации. Кандидат для отдельной интеграции —
[App Check reCAPTCHA Enterprise](https://firebase.google.com/docs/app-check/android/recaptcha-enterprise-provider),
доступный с Firebase BoM 34.17.0+. Google Play services для него рекомендованы,
но не обязательны согласно [таблице Firebase](https://firebase.google.com/docs/android/android-play-services).
Нужны обновление SDK, настройка ключа/порогов и проверка на устройстве без GMS.
Этот провайдер пока не подключён; проверка токена на backend остаётся обязательной.

## Реализация

Модули повторяют границы iOS: UI, сеть, база, камера, речь и нейронный контракт.
Доменные модели и маршруты сохраняют имена и camelCase-поля. Сервер владеет
локализацией, лимитами, каталогами, промптами и подтверждением подписки.
Клинические данные и billing identity лежат в отдельных атомарно заменяемых
AES-GCM файлах с ключами Android Keystore; файлы исключены из Auto Backup.
`DDatabase` предоставляет типизированные stores и методы настроек, как на iOS.
Запись формы не заменяет фотографии, запись фотографий сохраняет актуальную форму.
Сохранение результата генерации проверяет исходный generation ID.

`ScanCamera` использует CameraX с собственной рамкой кадрирования. `ImportMedia`
только выбирает источник, `PhotoLibraryPicker` открывает системный picker.
Локально сохраняются исходное изображение и thumbnail. `prepareGeneration` и
`makeEmail` создают JPEG с размерами и качеством из конфигурации сервера.

`PermissionManager` запрашивает доступ к камере и микрофону перед открытием модуля.
Системный выборщик фотографий предоставляет доступ только к выбранным URI.
Координатор загружает изображения, а Scan создаёт сохраняемые фотографии.
Превью галереи снимается с настоящей системной Activity на эмуляторе.
Для него используется Run Preview; статический Compose Canvas не показывает
Activity другого приложения.

После появления сохранённых отчётов MainRoot может запросить оценку приложения,
как на iOS. `StoreReviewFactory` выбирает SDK по текущему источнику установки:
[RuStore 10.5.2](https://www.rustore.ru/help/sdk/reviews-ratings/kotlin-java/10-5-2)
или [Google Play 2.0.2](https://developer.android.com/guide/playcore/in-app-review/kotlin-java).
Для неизвестного источника, включая обычную установку через ADB, запрос пропускается.
Ограничения магазина могут предотвратить показ окна. Информация об установщике
может отсутствовать после восстановления приложения или установки через режим
совместимости. Эти случаи требуют проверки магазинных сборок.
SDK отзывов не получает медицинские данные из кода приложения.

`DMarkdown` и `DStreamingMarkdown` используют CommonMark и Compose. Появление
текста меняет прозрачность уже размещённых фрагментов и сохраняет высоту блока.
Fallback сохраняет шрифты цитат и заголовков таблиц, рассчитывает ширину колонок по содержимому и учитывает выравнивание. Coil отображает изображения с исходными пропорциями без дискового кеша. Визуальное сопоставление с iOS остаётся отдельной проверкой.

## Пакеты из GitHub

`DependencyInitializer`, `Handler` и `Router` подключены как Git submodules
в `dependencies/`. URL находятся в [`.gitmodules`](../../.gitmodules), а точные
commits закреплены Git-ссылками основного репозитория. `Router` содержит оба
модуля: `router` и `router-compose`. Исходники и Gradle-файлы пакетов не изменяем
внутри DoglyadAI.

[`settings.gradle.kts`](settings.gradle.kts) подключает папку `kotlin/` каждого
пакета через `includeBuild`. Gradle заменяет зависимости
`io.ivangalkindeveloper:dependency-initializer`, `handler` и `router-compose`
проектами из этих подмодулей. Публикация в Maven и локальные копии в `vendor`
для этого не нужны.

В составной сборке все Android-модули используют AGP из
`androidGradlePluginVersion` в `gradle.properties`. Скрипт
`gradle/dependencies.init.gradle.kts` задаёт эту версию подключённым сборкам
без правок в репозиториях пакетов. Kotlin сохраняет закреплённую версию каждой
сборки. Если SDK задан только через `sdk.dir` основного `local.properties`,
настройки сборки передают этот путь подключённым проектам. Отдельные
`local.properties` в подмодулях не нужны. Явные настройки SDK через окружение
или системное свойство сохраняются.

После клонирования и после получения новых commits DoglyadAI выполните из корня:

```sh
git submodule update --init --recursive
```

Команда загружает закреплённые commits, не последние версии веток. Для обновления
пакета выберите проверенный commit в его подмодуле, затем зафиксируйте изменённую
Git-ссылку в DoglyadAI вместе с результатами сборки и тестов. При смене версии
пакета обновите также его координату в `doglyadai/build.gradle.kts`. Не используйте
`git submodule update --remote` при обычной подготовке проекта. CI загружает
подмодули автоматически.

## Границы первой версии

Распознавание использует on-device Android SpeechRecognizer либо явно выбранный
T-one для русского языка. SpeechRecognizer требует API 33+ и установленной
модели выбранного языка; доступность проверяет `DSpeechFactory`. Парсер Gemini Nano подключён через
`DNeuralUltrasoundModelFactory`; его провайдер проверяет готовность ML Kit/AICore
и structured output перед локальным разбором. При недоступности нет скрытого
перехода на сервер. T-one фиксирует серверный parser, как в iOS.
Проверки на эмуляторе охватывают состояния и отмену операций. Работа микрофона
и качество локального сценария на поддерживаемом физическом устройстве ещё
не проверены. Подробности и ограничения — в
[описании нейронного модуля](doglyadaineuralmodel/README.md).
Robokassa проверяет точный платёж через backend. Google Play Billing требует
отдельного серверного провайдера и решения о магазине распространения.
Автоматического переноса локальной истории между платформами нет.

Компиляция и JVM-тесты не доказывают полное совпадение экранов, работу камеры,
микрофона, SMTP или оплаты. Выполненные проверки описаны в
[test/android/README.md](../../test/android/README.md). Проверку распространения
и внешних сервисов перед выпуском выполняет владелец проекта.

## WhisperKitAndroid

В настройках ИИ доступен WhisperKitAndroid 0.3.3 с многоязычной моделью Whisper base.
Модель загружается на устройство при первом использовании. Проверенный кэш работает
без сети; удалить его можно на экране хранилища. Настройка распознавания по умолчанию
осталась прежней. Русский и английский текст используют общую коррекцию словаря.

Исходник закреплён в `dependencies/whisperkit` на `58bef50cef86140be2aaa821c9194a9cf3a57d05`.
Патчи применяются к копии в `doglyadaispeech/build/whisperkit`, без изменений submodule.
Сборка и ограничения описаны в [native/README.md](doglyadaispeech/native/README.md).
SDK работает на CPU в ARM64-процессе с размером страницы памяти 4 КБ.
Перед распространением через Google Play нужно пересобрать оставшиеся нативные
зависимости для 16 КБ или перейти на другой SDK. Успешная сборка APK этого не проверяет.

Архивный SDK определяет язык автоматически. Его API не предоставляет оценки
уверенности, необходимые для автоматического применения полей: результат требует
подтверждения. Модель base отличается от iOS large-v3-turbo; одинаковое качество
распознавания не предполагается. Argmax Pro SDK в проект не добавлен.
