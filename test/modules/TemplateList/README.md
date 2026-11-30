# TemplateList

Исходники: [client/ios/DoglyadAI/Application/Module/Template/TemplateList](../../../client/ios/DoglyadAI/Application/Module/Template/TemplateList).

Сценарии и ожидаемые результаты: [cases.yaml](cases.yaml). `e2e/` содержит исполняемые Maestro-файлы, `atlas/` — только снимки Preview.

| ID | Сценарий | Автоматизация |
|---|---|---|
| `TemplateList.list` | Пустой и заполненный список шаблонов | maestro |
| `TemplateList.load-failure` | Ошибка загрузки шаблонов | maestro |
| `TemplateList.reappearance` | Обновление списка после возвращения | manual |

Сначала выполните предусловия сценария. Каждый шаг содержит действие и наблюдаемый результат. Не считайте наличие YAML или Preview успешным прохождением.
