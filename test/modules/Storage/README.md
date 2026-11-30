# Storage

Исходники: [client/ios/DoglyadAI/Application/Module/Storage/Storage](../../../client/ios/DoglyadAI/Application/Module/Storage/Storage).

Сценарии и ожидаемые результаты: [cases.yaml](cases.yaml). `e2e/` содержит исполняемые Maestro-файлы, `atlas/` — только снимки Preview.

| ID | Сценарий | Автоматизация |
|---|---|---|
| `Storage.summary` | Переходы и отмена очистки | maestro |
| `Storage.speech-model` | Удаление speech-модели | maestro |
| `Storage.failure-lifecycle` | Ошибка очистки и уход с экрана | mixed |
| `Storage.reappearance` | Повторное появление сохранённого экземпляра экрана | manual |

Сначала выполните предусловия сценария. Каждый шаг содержит действие и наблюдаемый результат. Не считайте наличие YAML или Preview успешным прохождением.
