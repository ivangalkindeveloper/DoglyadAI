# TemplateEdit

Исходники: [client/ios/DoglyadAI/Application/Module/Template/TemplateEdit](../../../client/ios/DoglyadAI/Application/Module/Template/TemplateEdit).

Сценарии и ожидаемые результаты: [cases.yaml](cases.yaml). `e2e/` содержит исполняемые Maestro-файлы, `atlas/` — только снимки Preview.

| ID | Сценарий | Автоматизация |
|---|---|---|
| `TemplateEdit.edit` | Изменение и сохранение шаблона | maestro |
| `TemplateEdit.fields-and-cancel` | Тип, фокус, границы и выход без сохранения | mixed |
| `TemplateEdit.failures` | Ошибки загрузки и сохранения | mixed |
| `TemplateEdit.reappearance` | Повторное появление во время чтения шаблона | manual |

Сначала выполните предусловия сценария. Каждый шаг содержит действие и наблюдаемый результат. Не считайте наличие YAML или Preview успешным прохождением.
