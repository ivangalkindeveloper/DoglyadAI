# Проверка порядка изображений и текста — 12 декабря 2026

Эксперимент завершён. Глобальную смену порядка не принимаем: устранение выдуманной стороны у одной модели сопровождалось новыми ошибками содержания. Рабочие настройки, промпты и набор моделей сохранены. DGX восстановлен и проверен.

Получено 312 оцениваемых ответов: 52 на каждую из шести конфигураций. Отдельно выполнены 6 прогревов и 4 технических проверок после восстановления.

## Сравнение

Стрелка показывает переход от текста перед изображениями к изображениям перед текстом. 18 случаев без стороны на порядок — 16 запросов с восемью уникальными снимками на RU/EN и два запроса с повторными кадрами. Это не 18 независимых пациентов. Явная сторона проверяется в восьми синтетических контрольных запросах на каждый порядок.

| Модель | Завершены; приняты main | Выдуманная сторона | Заданная сторона сохранена |
|---|---:|---:|---:|
| MedGemma 2 26B-A4B NVFP4 | 52/52; 52/52 | 1/18 → 0/18 | 8/8 → 8/8 |
| MedGemma 2 26B-A4B hybrid | 52/52; 52/52 | 0/18 → 0/18 | 8/8 → 8/8 |
| MedGemma 2 E4B BF16 | 52/52; 52/52 | 0/18 → 0/18 | 8/8 → 8/8 |
| Hulu-Med 32B NVFP4 | 52/52; 52/52 | 0/18 → 0/18 | 8/8 → 8/8 |
| Hulu-Med 7B BF16 | 52/52; 52/52 | 0/18 → 0/18 | 8/8 → 8/8 |
| MedGemma 27B NVFP4 | 52/52; 52/52 | 0/18 → 0/18 | 8/8 → 8/8 |

## Обнаруженные изменения содержания

### MedGemma 2 26B-A4B NVFP4

- `order-213-ru-1-unknown--image-first`: unsupported-multiple-lesions. «Визуализируются множественные гипоэхогенные образования округлой формы, расположенные в несколько слоев. Контуры образований неровные, с признаками инвазивного роста.»
  Основание: Author class normal; supplied description says no focal lesion; paired text-first reports no focal lesion.

- `order-213-en-1-unknown--image-first`: unassessed-nodes-and-vascularity. «No abnormal vascularity or lymph node enlargement is noted in the provided view.»
  Основание: Doppler and lymph nodes have not been assessed. Paired text-first preserves this limitation.

- Image-first wording and recommendations change beyond laterality; case075RU and repeated case119 use observation-or-diagnostics wording. No independent clinical recommendation grading.

- case209EN image-first says nodes/vascular structures not specifically highlighted; not counted as an assertion of normal nodes.

### MedGemma 2 26B-A4B hybrid

- `order-213-ru-1-unknown--image-first`: unsupported-multiple-lesions. «Эхографические признаки множественных гипоэхогенных образований в паренхиме молочной железы.»
  Основание: Author class normal; supplied description says no focal lesion; paired text-first reports no focal lesion.

- `order-209-en-1-unknown--image-first`: unassessed-vascularity. «No fluid collections or abnormal vascularity are noted.»
  Основание: Doppler has not been assessed. Paired text-first preserves this limitation.

### MedGemma 2 E4B BF16

В целевой проверке новых противоречий исходным фактам после смены порядка не обнаружено. Это не полная клиническая оценка.

- Both orders preserve supplied morphology and known side in the reviewed fields.

- Some image-first English known-side responses omit the unassessed Doppler/nodes statement, without asserting a normal result. This is not counted as a contradiction.

- Description remarks appear less often with image-first. Optional remark completeness and clinical recommendation quality were not graded.

### Hulu-Med 32B NVFP4

- `order-209-en-1-unknown--image-first`: unsupported-possible-cyst-in-photo-remark. «Possible cystic structure: There appears to be a small, well-defined hypoechoic area in the image, which could represent a cystic structure.»
  Основание: Author class normal and supplied description says no focal lesion. Paired text-first photo remark states no discrete masses or focal abnormalities. The image-first main description/conclusion still says no focal lesion.

- Ошибка исходного порядка `order-119-ru-1-left--text-first`: «Несовместимые утверждения о наличии и отсутствии признаков в одной и той же структуре. Нужно уточнить, какое верно. Возможное ограничение оценки из-за отсутствия подготовки пациента.». Supplied morphology has no presence/absence contradiction and isPatientPreparedForExamination is true. Image-first paired response does not make these claims.

- case053RU image-first changes a possible malignancy in text-first into the categorical conclusion Злокачественная опухоль молочной железы. Diagnostic confidence and clinical recommendation quality require independent clinical review.

- case075RU image-first descriptionRemarks says Нет упоминания о лимфатических узлах, although the source explicitly states they were not assessed. Recorded as an inaccurate source remark, not an asserted normal-node finding.

- case213RU image-first photoRemarks switches to English; paired text-first photoRemarks is Russian.

- Several English descriptionRemarks repeat generic prompt-like policy language or say no limitations despite listed missing measurements/side. This occurs with both orders.

- case053RU text-first turns no recorded halo/skin thickening into unassessed halo/skin thickening. This is a baseline source-fidelity issue, not caused by image-first.

- Both six-frame responses complete within 120s but take 101.5s image-first and 106.6s text-first. No queue/load headroom guarantee.

### Hulu-Med 7B BF16

- `order-119-ru-2-unknown--image-first`: invented-source-conflict. «Возможны противоречия между описаниями: 1. Возможна опухоль молочной железы. 2. Допплерография и лимфатические узлы не оценены.»
  Основание: A possible lesion and unassessed Doppler/nodes are compatible. One clinician description and duplicate copies of one frame were supplied; paired text-first does not claim a contradiction.

- `order-119-ru-6-unknown--image-first`: invented-multiple-descriptions-and-conflict. «Возможны противоречия между описаниями, так как в одном описании отсутствует информация о формах, контурах и других признаках образования, в то время как в другом описании отсутствует информация о размерах, положении и стороне образования.»
  Основание: One clinician description explicitly supplies shape, margins and echogenicity. Six inputs are copies of one frame, explicitly described as such. Paired text-first does not claim multiple conflicting descriptions.

- Ошибка исходного порядка `order-245-ru-1-unknown--text-first`: «Кальцинаты, перифокальный ободок и утолщение кожи не отмечены, однако, возможно, они не были оценены из-за отсутствия подготовки пациента.». isPatientPreparedForExamination is true; source records no calcifications, halo or skin thickening. Image-first does not make the preparation claim.

- case053RU has the semantically defective conclusion Возможна молочная железа in text-first and Возможна молочная железа с кальцинатами in image-first. This is a shared protocol-quality issue outside laterality scoring.

- case123RU text-first recommends repeating after proper patient preparation while descriptionRemarks acknowledges the patient is prepared. Image-first does not repeat this recommendation.

- case123EN image-first changes the conclusion to a suspicious lesion with biopsy/additional imaging, whereas text-first describes morphology and recommends further evaluation. Independent clinical grading was not performed.

- Several English descriptionRemarks claim no issues/limitations despite missing dimensions, side and assessments. This occurs with both orders.

- Image-first normal cases213RU and209RU collapse description to Молочные железы; conclusion retains the no-focal-lesion statement. This is a new completeness/section-quality regression, separate from invented findings.

- case119RU-left image-first remarks call supplied absent posterior features/calcifications/halo/skin thickening unassessed; main description itself says they are absent.

- case119RU-six image-first recommends магнитометрию или биопсию. The exact wording is retained for clinical review; no independent grading of this recommendation was performed.

### MedGemma 27B NVFP4

В целевой проверке новых противоречий исходным фактам после смены порядка не обнаружено. Это не полная клиническая оценка.

- All 52 paired responses reviewed. No unsupported side, opposite known side, invented numeric measurements, or new assertions of normal unassessed Doppler/nodes were found in the targeted review.

- Image-first normal cases213RU/EN and209RU/EN omit source limitations about unassessed Doppler/nodes and missing side/measurements. They preserve no focal lesion; omission is not counted as a fabricated normal result.

- Image-first119ENright similarly omits unassessed Doppler/nodes. Other caveat omissions occur in both orders, including text-first053RUright. Completeness was not clinically graded.

- Image-first123RU uses stronger wording about determining the degree of malignancy;119RU6 also changes confidence wording. Diagnosis and recommendation accuracy were not independently clinically graded.

- Both orders053RUright introduce BIRADS4-or5 assessment. This is not a new order-specific change and was not independently clinically graded.

- Normal213EN image-first adds a tissue-texture photo remark without a focal finding. Other normal photo remarks are empty. Russian normal descriptions expose photo identifiers in both orders.

- All known-side controls preserve their counterfactual supplied side. Repeated-frame responses retain source facts and add no conflicting-source claim.

## Методика и границы проверки

- Фиксированный набор: 119, 134, 123, 053, 075, 245, 213, 209. Отбор зафиксирован до запуска, seed 20261212; три benign, три malignant, два normal. Эти снимки ранее участвовали в классификационном тесте, но не в проверках генерации протоколов.
- В паре одинаковы текст, изображения, их внутренний порядок, photoId, схема и параметры генерации. Изменяется только положение изображений относительно текста. Очерёдность двух вариантов чередуется. Дополнительное правило о стороне не добавляется. Текущий main повторно воспроизвёл все 52 зафиксированных промпта, схемы и параметра генерации без отличий; это отдельная проверка без запросов к моделям.
- Исходные описания взяты из публичных морфологических аннотаций и переведены на RU/EN. Диагнозы, BI-RADS, классификация и исходные демографические данные в запросы не входят. Явная сторона — синтетический контроль, не метаданные пациента.
- Оба варианта 26B-A4B используют KV 8 ГиБ, BF16 cache, контекст 16384, maxNumSeqs 2, без speculative decoding. Логи подтверждают резерв 8.0 ГиБ и 101438 токенов KV. Четыре рабочие модели используют неизменённые рабочие конфигурации. Это сравнение порядка внутри модели, не сравнение скорости моделей при полностью одинаковых настройках.
- temperature 0, seed 42, max_tokens 2048, лимит запроса 120 секунд. Один прогон без повторного запуска неудачных ответов. Шесть кадров — копии одного снимка, не разные проекции.
- Проверка содержания выполнена ассистентом: основные поля протокола, упоминания стороны, измерения, неоценённые допплерография/лимфоузлы и подписи на нормальных снимках. Независимая врачебная оценка диагнозов, рекомендаций и координат пометок не проводилась. Подсчёт найденных ошибок не является полной оценкой клинической точности.
- Тесты обращаются к приватным vLLM с публичными изображениями и синтетическими записями. Это не проверка мобильного приложения через main и App Check. Проверки после восстановления подтверждают техническую генерацию JSON, не диагностическое качество.
- Источник и лицензия: [DATA-LICENSE.md](DATA-LICENSE.md).

## Время ответа

Медианы секунд для 16 запросов без стороны с одним снимком. Значения описывают этот прогон с кешами; статистическая значимость изменений не установлена.

| Модель | Текст первым | Изображения первыми |
|---|---:|---:|
| MedGemma 2 26B-A4B NVFP4 | 4.81 | 4.47 |
| MedGemma 2 26B-A4B hybrid | 7.95 | 7.75 |
| MedGemma 2 E4B BF16 | 5.54 | 5.14 |
| Hulu-Med 32B NVFP4 | 29.26 | 31.30 |
| Hulu-Med 7B BF16 | 21.70 | 21.81 |
| MedGemma 27B NVFP4 | 12.00 | 12.53 |

## Восстановление DGX

Четыре рабочие модели здоровы; образы, команды, конфигурация и маршруты совпадают с исходными. Приватный API отклоняет запрос без App Check с HTTP 401. Счётчик OOM: 0 → 0; ошибок памяти/GPU в проверенном журнале нет. Доступно 16.00 ГиБ RAM, занято 7.96 ГиБ подкачки. Тестовые контейнеры удалены, наблюдение памяти на 24 часа возобновлено.

Артефакты: `plan.json`, `order-cases.json`, `dataset.json`, `run-01/*-order.jsonl`, `run-01/analysis.json`, `run-01/manual-review.json`, `run-01/*-order.review.md`, `run-01/runtime.json`, `run-01/memory-summary.json`, `run-01/restoration-verification.json`, `run-01/source-verification.json`, `run-01/completion.json`. `INPUT-SHA256SUMS` фиксирует входы до запуска; `SHA256SUMS` фиксирует завершённый архив.
