package demo.page.dashboard

import demo.dataGridAttr
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.gridstack.GridStackHooks
import io.github.shijianjs.ktjs.gridstack.core.GridStackWidget
import io.github.shijianjs.ktjs.gridstack.core.gridStackOptions
import io.github.shijianjs.ktjs.gridstack.core.gridStackWidget
import io.github.shijianjs.ktjs.gridstack.core.numberOrString
import io.github.shijianjs.ktjs.gridstack.initGrid
import web.animations.requestAnimationFrame
import web.cssom.ClassName
import web.cssom.CSSStyleSheet
import web.html.HtmlSource
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * A direct Kotlin translation of the official GridStack basic demo
 * (`gridstack/gridstack.js/demo/web1.html`, the "Basic demo" on gridstack.com).
 *
 * The 11 numbered items, their `x/y/w/h` geometry, `cellHeight: 70`, `GridStack.renderCB` and the
 * `added removed change` logger are the upstream ones. No custom toolbar, cards or status readout:
 * the kit provides the page shell, and the grid itself is plain GridStack.
 *
 * GridStack needs its own stylesheet. `index.html` links `gridstack.min.css`, but the cards live in
 * this page's shadow tree and document styles do not cross that boundary, so the page re-hosts the
 * sheet through [addLinkedSheet] and adds one small sheet for the centred card look of the official
 * homepage. [CSSStyleSheet.replaceSync] with `overflow: hidden` also avoids the vertical scrollbars
 * that upstream's `overflow-y: auto` produces on short items.
 */
internal class DashboardPage : DemoPage() {
    private val gridHost: HTMLElement = HtmlTagName.div {
        classList.add(ClassName("grid-stack"))
        dataGridAttr.value = true
    }

    init {
        addLinkedSheet("gridstack.min.css")
        addSheet(basicDemoSheet())

        val section = SectionBlock.NAME { show() }
        dashboardTexts.bind(section.heading) { textContent = it.gridHeading }
        dashboardTexts.bind(section.hint) { textContent = it.hint }
        // The kit's ExampleBox gives the grid full width; Vaadin's vertical layout defaults to
        // align-items: flex-start, so a bare div would collapse to zero width.
        section.body.append(ExampleBox.NAME { add(gridHost) })
        body.append(section.root)

        dashboardTexts {
            setTitle(it.title)
            setSummary(it.summary)
        }

        // Upstream's renderCB: render w.content as HTML instead of plain text. The content here is
        // static demo markup, not user input (see upstream's XSS note in demo/web1.html).
        GridStackHooks.renderCB = { el, w -> el.innerHTML = HtmlSource(w.content ?: "") }

        createOnceMounted()
    }

    /**
     * Creates the grid as soon as the container is in the document *and* laid out.
     *
     * GridStack measures the container to place its cells; a grid built while the page is still being
     * attached places every card at column zero.
     */
    private fun createOnceMounted() {
        if (!gridHost.isConnected || gridHost.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        val grid = initGrid(
            gridStackOptions {
                cellHeight = numberOrString(70.0)
                children = OFFICIAL_CHILDREN
            },
            gridHost,
        ) ?: return
        grid.on("added removed change") { event, items ->
            console.log("${event.type} ${items.size} items:" + items.joinToString(" ") { " (x,y)=${it.x},${it.y}" })
        }
    }

    companion object : DashboardPageDefaultReference() {
        private val dashboardEnglish: DashboardTexts = DashboardTexts(
            i18nLang = Langs.EN,
            title = "Basic demo",
            summary = "Simple to use, configure, and customize. Drag and drop the items below to try it !",
            gridHeading = "Demonstration",
            hint = "The official GridStack basic demo, translated from demo/web1.html: 11 items, " +
                "cellHeight 70, renderCB, and the added/removed/change logger.",
        )
        private val dashboardChinese: DashboardTexts = DashboardTexts(
            i18nLang = Langs.ZH_HANS,
            title = "基础示例",
            summary = "简单易用、可配置、可定制。拖动下面的卡片试试！",
            gridHeading = "演示",
            hint = "GridStack 官方基础示例的翻译，来自 demo/web1.html：11 个卡片、cellHeight 70、" +
                "renderCB，以及 added/removed/change 事件日志。",
        )
        private val dashboardTexts: Translations<DashboardTexts> = Translations(dashboardEnglish, dashboardChinese)

        /** The inline SVG hand from Lucide ("hand", MIT), standing in for the CDN `ion-icon` in web1.html. */
        private const val HAND_ICON: String =
            "<svg xmlns='http://www.w3.org/2000/svg' width='48' height='48' viewBox='0 0 24 24' " +
                "fill='none' stroke='#4f46e5' stroke-width='2' stroke-linecap='round' " +
                "stroke-linejoin='round' style='display:block;margin:0 auto'>" +
                "<path d='M18 11V6a2 2 0 0 0-2-2a2 2 0 0 0-2 2'/>" +
                "<path d='M14 10V4a2 2 0 0 0-2-2a2 2 0 0 0-2 2v2'/>" +
                "<path d='M10 10.5V6a2 2 0 0 0-2-2a2 2 0 0 0-2 2v8'/>" +
                "<path d='M18 8a2 2 0 1 1 4 0v6a8 8 0 0 1-8 8h-2c-2.8 0-4.5-.86-5.99-2.34l-3.6-3.6" +
                "a2 2 0 0 1 2.83-2.82L7 15'/></svg>"

        /** The exact `children` array from `demo/web1.html`, with the hand icon inlined. */
        private val OFFICIAL_CHILDREN: Array<GridStackWidget> = arrayOf(
            gridStackWidget { x = 0.0; y = 0.0; w = 4.0; h = 2.0; content = "1" },
            gridStackWidget { x = 4.0; y = 0.0; w = 4.0; h = 4.0; content = "2" },
            gridStackWidget {
                x = 8.0; y = 0.0; w = 2.0; h = 2.0
                content = "<p style='margin-bottom:0'>Drag me!</p>$HAND_ICON"
            },
            gridStackWidget { x = 10.0; y = 0.0; w = 2.0; h = 2.0; content = "4" },
            gridStackWidget { x = 0.0; y = 2.0; w = 2.0; h = 2.0; content = "5" },
            gridStackWidget { x = 2.0; y = 2.0; w = 2.0; h = 4.0; content = "6" },
            gridStackWidget { x = 8.0; y = 2.0; w = 4.0; h = 2.0; content = "7" },
            gridStackWidget { x = 0.0; y = 4.0; w = 2.0; h = 2.0; content = "8" },
            gridStackWidget { x = 4.0; y = 4.0; w = 4.0; h = 2.0; content = "9" },
            gridStackWidget { x = 8.0; y = 4.0; w = 2.0; h = 2.0; content = "10" },
            gridStackWidget { x = 10.0; y = 4.0; w = 2.0; h = 2.0; content = "11" },
        )

        /** Centred, bordered tiles like gridstack.com's basic demo, without inner scrollbars. */
        private fun basicDemoSheet(): CSSStyleSheet = CSSStyleSheet().apply {
            replaceSync(
                """
                .grid-stack > .grid-stack-item > .grid-stack-item-content {
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  justify-content: center;
                  text-align: center;
                  overflow: hidden;
                  background: #fff;
                  border: 1px solid #e5e7eb;
                  border-radius: 4px;
                  color: #1f2937;
                }
                """.trimIndent(),
            )
        }
    }
}
