package demo.page.overview

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.ink
import io.github.shijianjs.ktjs.demo.page.opensInNewTab
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import web.html.HtmlTagName
import demo.SiteMenu

/**
 * Landing page: what the library wraps, how it is consumed, where the reference lives.
 */
internal class OverviewPage : DemoPage() {

    init {
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SiteMenu.DOCS_URL; opensInNewTab() }) { textContent = it.docsLink })
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SiteMenu.API_URL; opensInNewTab() }) { textContent = it.apiLink })
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SiteMenu.SOURCE_URL; opensInNewTab() }) { textContent = it.sourceLink })

        val purpose = SectionBlock.NAME { show() }
        overviewTexts.bind(purpose.heading) { textContent = it.purposeHeading }
        // One bound <li> per bullet, so a language switch rewrites each line in place.
        val bullets = HtmlTagName.ul {
            List(3) { index -> overviewTexts.bind(+HtmlTagName.li()) { textContent = it.bullets.getOrNull(index).orEmpty() } }
        }
        purpose.body.append(overviewTexts.bind(HtmlTagName.p()) { textContent = it.body }, bullets)

        val options = SectionBlock.NAME { show() }
        overviewTexts.bind(options.heading) { textContent = it.optionsHeading }
        options.body.append(
            overviewTexts.bind(HtmlTagName.p()) { textContent = it.optionsBody },
            Row.NAME { add(HtmlTagName.code { ink(); textContent = "gridStackOptions { column = columnCount(12.0); cellHeight = numberOrString(\"80px\") }" }) },
        )

        val next = SectionBlock.NAME { show() }
        overviewTexts.bind(next.heading) { textContent = it.nextHeading }
        next.body.append(overviewTexts.bind(HtmlTagName.p()) { textContent = it.nextBody })

        body.append(purpose.root, options.root, next.root)
        overviewTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
        }
    }

    companion object : OverviewPageDefaultReference() {

        private val overviewEnglish: OverviewTexts = OverviewTexts(
            i18nLang = Langs.EN,
            title = "Overview",
            summary = "A Kotlin/JS wrapper for the GridStack dashboard engine: typed options, typed widgets, " +
                "and every command reachable from Kotlin.",
            docsLink = "Documentation",
            sourceLink = "Source repository",
            apiLink = "API reference",
            purposeHeading = "What it wraps",
            body = "GridStack lays cards out on a column grid and lets the user drag and resize them; the " +
                "wrapper makes its options and its widgets typed objects. Instead of an untyped literal, " +
                "`gridStackOptions { column = columnCount(12.0); cellHeight = numberOrString(\"80px\") }` is " +
                "checked, `gridStackWidget { x = 0.0; w = 3.0; content = … }` describes a card, and the " +
                "`change` event arrives as `GridStack.on`.",
            bullets = listOf(
                "initGrid(gridStackOptions { … }, element) — one engine over one container.",
                "grid.addWidget(gridStackWidget { … }) — a card, as data.",
                "grid.on(\"change\") { … } — the engine's own event, not a DOM listener.",
            ),
            optionsHeading = "Options are values",
            optionsBody = "Columns, cell height, margins and the packing mode are all part of the options " +
                "value, so a dashboard's layout is a `gridStackOptions` block instead of a dictionary of " +
                "strings. Changing the column count later is one call: `grid.column(6.0)`.",
            nextHeading = "Reading order",
            nextBody = "The overview, then the dashboard: the official basic demo with 11 draggable, " +
                "resizable items rendered by GridStack.renderCB.",
        )
        private val overviewChinese: OverviewTexts = OverviewTexts(
            i18nLang = Langs.ZH_HANS,
            title = "概览",
            summary = "GridStack 仪表盘引擎的 Kotlin/JS 封装：选项有类型、卡片有类型，每条命令都能从 Kotlin 发起。",
            docsLink = "使用文档",
            sourceLink = "源码仓库",
            apiLink = "API 文档",
            purposeHeading = "它封装了什么",
            body = "GridStack 把卡片排在列网格上，并允许拖动、缩放；封装把选项与卡片都变成有类型的对象：" +
                "不再是字面量，`gridStackOptions { column = columnCount(12.0); cellHeight = numberOrString(\"80px\") }` " +
                "会被检查，`gridStackWidget { x = 0.0; w = 3.0; content = … }` 描述一张卡片，" +
                "`change` 事件通过 `GridStack.on` 抵达。",
            bullets = listOf(
                "initGrid(gridStackOptions { … }, element) —— 一个容器上的一个引擎。",
                "grid.addWidget(gridStackWidget { … }) —— 卡片本身就是数据。",
                "grid.on(\"change\") { … } —— 引擎自己的事件，而不是 DOM 监听。",
            ),
            optionsHeading = "选项就是值",
            optionsBody = "列数、单元格高度、间距与排列模式都属于同一个选项值，所以一个仪表盘的版式是 " +
                "`gridStackOptions` 块，而不是一堆字符串字典。之后改列数是调用一次：`grid.column(6.0)`。",
            nextHeading = "建议顺序",
            nextBody = "先看概览，再看仪表盘：官方基础示例的 11 个卡片由 GridStack.renderCB 渲染，可拖动、可缩放。",
        )
        private val overviewTexts: Translations<OverviewTexts> = Translations(overviewEnglish, overviewChinese)
    }
}
