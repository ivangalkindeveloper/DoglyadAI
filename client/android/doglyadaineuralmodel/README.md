# DoglyadAINeuralModel для Android

Модуль повторяет контракты и обработку предложений iOS. Платформенная папка
`GeminiNano/` заменяет `FoundationModels/`. HTTP остаётся в приложении:
инициализация передаёт `UltrasoundReportRepository.parseTranscript` в фабрику.

`DNeuralUltrasoundModelFactory` проверяет доступность перед каждым выбором
локальной модели. Провайдер запрашивает ML Kit/AICore и требует `AVAILABLE`
вместе с `isStructuredOutputFeatureAvailable()`. Неготовая модель вызывает
`DNeuralModelError.unavailable`; фабрика не отправляет этот запрос серверу.
Сервер выбирается явно. Скачивание модели этим адаптером не запускается.

SDK: `genai-prompt:1.0.0-beta4`, KSP schema compiler `1.0.0-alpha1`,
Kotlin 2.3.21, KSP 2.3.6. API доступности асинхронный. В отличие от Apple,
ML Kit не предоставляет аналог `supportsLocale` в используемом API. Проверка
готовности не подтверждает качество русского языка или медицинских терминов.

Typed output требует именованный корневой тип. Android использует
`DNeuralUltrasoundGeminiNanoProposalResponse(proposals)`, а Apple — массив.
Генератор преобразует оба представления в общий по смыслу generation response.
Описания JSON-схемы приходят из `VoiceLocalization`, инструкции — из backend.
KSP не может включать эти динамические описания в аннотации, поэтому генератор
передаёт локализованную схему в prompt и отключает вставку статической схемы.
Каждая генерация создаёт и закрывает собственный SDK client. История пациентов
между запросами не сохраняется. Усечённый или ошибочный typed output отклоняется.

`DNeuralUltrasoundProposalProcessor` извлекает явно продиктованные поля,
проверяет цитаты, типы, единицы, отрицания, стороны и исправления, затем
согласует предложения. Локальный и серверный модели используют один обработчик.
При ошибке генератора локальная модель может вернуть только проверенные явно
продиктованные данные. Отмена не преобразуется в такой результат.

Ответ T-one проходит `DNeuralUltrasoundModelServer.process` без повторной
генерации. Нативное Android-распознавание аудио и полный перенос ScanSpeech
ещё не завершены. Готовность парсера не означает готовность всего голосового пути.

JVM-тесты находятся в `test/android/unit/`; проверка отсутствия AICore и состояния
выбора — в `test/android/instrumented/`. Поддерживаемое физическое устройство,
успешная генерация Gemini Nano и качество клинических диктовок пока не проверены.

Документация SDK: [ML Kit GenAI](https://developers.google.com/ml-kit/genai),
[Prompt API](https://developers.google.com/ml-kit/genai/prompt/android/get-started),
[structured output](https://developers.google.com/ml-kit/genai/prompt/android/structured-output).
