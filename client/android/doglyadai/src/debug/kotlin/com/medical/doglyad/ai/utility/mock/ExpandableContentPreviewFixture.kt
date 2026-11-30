package com.medical.doglyad.ai.utility.mock

class ExpandableContentPreviewFixture
constructor(
    scenario: Scenario,
) {
    val text: String =
        when (scenario) {
            Scenario.short -> "Без особенностей."
            Scenario.threeLines -> "Печень не увеличена.\nКонтуры ровные.\nСтруктура однородная."
            Scenario.fourLines ->
                "Печень не увеличена.\nКонтуры ровные.\nСтруктура однородная.\nОчагов не выявлено."
            Scenario.long,
            Scenario.narrow,
            Scenario.singleLineLimit ->
                "Правая почка расположена обычно, размеры 110 на 48 миллиметров. Контуры ровные, чёткие. Толщина паренхимы 16 миллиметров. Чашечно-лоханочная система не расширена.\n\nЛевая почка расположена обычно, размеры 108 на 46 миллиметров. Контуры ровные, чёткие. Толщина паренхимы 17 миллиметров. Конкременты не определяются. Свободная жидкость не выявлена."
            Scenario.markdown ->
                "### Описание исследования\n\n**Печень** не увеличена, контуры ровные. Структура паренхимы однородная.\n\n- Желчный пузырь без конкрементов.\n- Внутрипечёночные протоки не расширены.\n- Свободная жидкость не выявлена.\n\n**Заключение:** эхографических изменений не выявлено."
        }
    val width: Int = if (scenario == Scenario.narrow) 260 else 360
    val collapsedLineLimit: Int = if (scenario == Scenario.singleLineLimit) 1 else 3
    val isMarkdown: Boolean = scenario == Scenario.markdown

    enum class Scenario {
        short,
        threeLines,
        fourLines,
        long,
        narrow,
        singleLineLimit,
        markdown,
    }
}
