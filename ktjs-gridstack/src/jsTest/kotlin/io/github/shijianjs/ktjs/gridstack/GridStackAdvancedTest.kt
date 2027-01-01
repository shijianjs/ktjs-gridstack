@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.shijianjs.ktjs.gridstack

import io.github.shijianjs.ktjs.gridstack.core.AcceptWidgets
import io.github.shijianjs.ktjs.gridstack.core.asElement
import io.github.shijianjs.ktjs.gridstack.core.DragHelpers
import io.github.shijianjs.ktjs.gridstack.core.DragInTarget
import io.github.shijianjs.ktjs.gridstack.core.EngineConstructor
import io.github.shijianjs.ktjs.gridstack.core.FindAfter
import io.github.shijianjs.ktjs.gridstack.core.GridStackEventHandlerCallback
import io.github.shijianjs.ktjs.gridstack.core.GridStackEvents
import io.github.shijianjs.ktjs.gridstack.core.GridStackNodesHandler
import io.github.shijianjs.ktjs.gridstack.core.RtlOptions
import io.github.shijianjs.ktjs.gridstack.core.SizeToContent
import io.github.shijianjs.ktjs.gridstack.core.columnCount
import io.github.shijianjs.ktjs.gridstack.core.defaultEngineConstructor
import io.github.shijianjs.ktjs.gridstack.core.gridStackOptions
import io.github.shijianjs.ktjs.gridstack.core.gridStackWidget
import io.github.shijianjs.ktjs.gridstack.core.numberOrString
import io.github.shijianjs.ktjs.gridstack.core.widgetsOrNull
import io.github.shijianjs.ktjs.gridstack.dd.getDD
import io.github.shijianjs.ktjs.gridstack.utils.GridStackUtils
import js.objects.Record
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import web.cssom.ClassName
import web.dom.document
import web.html.HtmlSource
import web.html.HTMLElement
import web.html.asStringOrNull
import web.html.HtmlTagName

/** Covers the static hooks, Utils facade, drag-in, engine registration and union factories. */
class GridStackAdvancedTest {
    private fun freshGrid(): HTMLElement {
        val grid = document.createElement(HtmlTagName.div).unsafeCast<HTMLElement>()
        grid.className = ClassName("grid-stack")
        document.body?.append(grid)
        return grid
    }

    @Test
    fun utilsHelpersComputeGeometryAndCloneObjects() {
        assertEquals(2.0, GridStackUtils.area(gridStackWidget { x = 0.0; y = 0.0; w = 2.0; h = 1.0 }))
        assertEquals(
            1.0,
            GridStackUtils.areaIntercept(
                gridStackWidget { x = 0.0; y = 0.0; w = 2.0; h = 2.0 },
                gridStackWidget { x = 1.0; y = 0.0; w = 2.0; h = 1.0 },
            ),
        )
        assertTrue(
            GridStackUtils.isIntercepted(
                gridStackWidget { x = 0.0; y = 0.0; w = 2.0; h = 2.0 },
                gridStackWidget { x = 1.0; y = 1.0; w = 1.0; h = 1.0 },
            ),
        )
        assertEquals("px", GridStackUtils.parseHeight(numberOrString("80px")).unit)
        assertEquals(80.0, GridStackUtils.parseHeight(numberOrString(80.0)).h)
        assertEquals(true, GridStackUtils.toBool(js("('true')")))
        assertEquals(42.0, GridStackUtils.toNumber("42"))

        val source = js("({ a: 1, nested: { b: 2 } })") as Record<String, JsAny>
        val copy = GridStackUtils.cloneDeep(source)
        assertFalse(GridStackUtils.same(source, copy), "cloneDeep produces a separate object")
        assertTrue(GridStackUtils.same(source, GridStackUtils.clone(source)))

        val nodes = arrayOf(
            gridStackWidget { x = 4.0; y = 0.0; id = "second" },
            gridStackWidget { x = 0.0; y = 0.0; id = "first" },
        ).unsafeCast<Array<io.github.shijianjs.ktjs.gridstack.core.GridStackNode>>()
        assertEquals("first", GridStackUtils.sort(nodes).first().id)
        assertEquals("second", assertNotNull(GridStackUtils.find(nodes, "second")).id)
    }

    @Test
    fun renderCBHookReplacesDefaultContentRendering() {
        val previous = GridStackHooks.renderCB
        try {
            GridStackHooks.renderCB = { el, w -> el.innerHTML = HtmlSource("<b>${w.content ?: ""}</b>") }
            val grid = initGrid(gridStackOptions { column = columnCount(2.0) }, freshGrid())!!
            val item = assertNotNull(grid.addWidget(gridStackWidget { w = 1.0; h = 1.0; content = "hello" }))
            val content = item.asElement().querySelector(".grid-stack-item-content") as HTMLElement
            assertEquals("<b>hello</b>", content.innerHTML.asStringOrNull())
            grid.destroy()
        } finally {
            GridStackHooks.renderCB = previous
        }
    }

    @Test
    fun staticHooksAreReadableAndWritable() {
        val previous = GridStackHooks.resizeToContentParent
        try {
            GridStackHooks.resizeToContentParent = ".my-content"
            assertEquals(".my-content", GridStackHooks.resizeToContentParent)
            val cb: io.github.shijianjs.ktjs.gridstack.core.SaveFcn = { _, _ -> }
            GridStackHooks.saveCB = cb
            assertNotNull(GridStackHooks.saveCB)
            GridStackHooks.saveCB = null
            assertEquals(null, GridStackHooks.saveCB)
        } finally {
            GridStackHooks.resizeToContentParent = previous
        }
    }

    @Test
    fun setupDragInAndGetDDAndRegisterEngineAreCallable() {
        registerEngine(defaultEngineConstructor)
        setupDragIn(DragInTarget(".toolbar-item"))

        val dd = getDD()
        assertNotNull(dd)
        val grid = initGrid(
            gridStackOptions {
                column = columnCount(2.0)
                engineClass = EngineConstructor(GridStackModule.EngineClass)
                acceptWidgets = AcceptWidgets(true)
                rtl = RtlOptions.Auto
            },
            freshGrid(),
        )!!
        assertNotNull(grid.engine)
        grid.destroy()
    }

    @Test
    fun onCallbackAndUnionFactoriesAreTyped() {
        val grid = initGrid(gridStackOptions { column = columnCount(2.0) }, freshGrid())!!
        var seen = 0
        val handler: GridStackNodesHandler = { _, nodes -> seen += nodes.size }
        grid.onCallback(GridStackEvents.Added, GridStackEventHandlerCallback(handler))
        grid.addWidget(gridStackWidget { w = 1.0; h = 1.0; content = "x" })
        assertTrue(seen > 0)

        val widgets = grid.save().widgetsOrNull()
        assertNotNull(widgets)
        assertEquals(1.0, widgets.size.toDouble())
        assertEquals(1.0, SizeToContent(1.0).unsafeCast<Any>())
        assertEquals(3.0, FindAfter(3.0).unsafeCast<Any>())
        assertEquals("clone", DragHelpers.Clone.unsafeCast<Any>())
        grid.destroy()
    }
}
