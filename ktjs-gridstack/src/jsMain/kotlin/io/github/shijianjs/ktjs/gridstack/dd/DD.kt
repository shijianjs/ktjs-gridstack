package io.github.shijianjs.ktjs.gridstack.dd

import io.github.shijianjs.ktjs.gridstack.GridStackModule
import io.github.shijianjs.ktjs.gridstack.core.DDDragOpt
import io.github.shijianjs.ktjs.gridstack.core.DDResizeOpt
import io.github.shijianjs.ktjs.gridstack.core.DDUIData
import io.github.shijianjs.ktjs.gridstack.core.GridItemHTMLElement
import io.github.shijianjs.ktjs.gridstack.core.GridStackElement
import io.github.shijianjs.ktjs.gridstack.core.GridStackWidget
import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.dnd.DragEvent
import web.events.Event
import web.html.HTMLElement
import web.mouse.MouseEvent

/**
 * The drag-and-drop implementation classes re-exported by the `gridstack` entry point
 * (`dd-gridstack`, `dd-draggable`, `dd-resizable`, `dd-droppable`, `dd-element`, `dd-manager`,
 * `dd-base-impl`). Reachable through [getDD] and `GridStack.prepareDragDrop`.
 */

/** Drop acceptance options, upstream `DDDropOpt`. */
external interface DDDropOpt {
    /** Whether `el` may be dropped here. */
    var accept: ((GridItemHTMLElement) -> Boolean)?
}

/** Commands accepted by the `opts` parameter of `DDGridStack` methods, upstream `DDOpts`. */
external interface DDOpts

/** Wraps a command such as `"enable"`, `"disable"`, `"destroy"` or `"option"`. */
fun DDOpts(value: String): DDOpts = value.unsafeCast<DDOpts>()

/** Commands upstream defines by name. */
object DDOptsValues {
    /** Enable dragging, resizing or dropping. */
    val Enable: DDOpts get() = DDOpts("enable")

    /** Disable dragging, resizing or dropping. */
    val Disable: DDOpts get() = DDOpts("disable")

    /** Destroy the drag/drop behaviour. */
    val Destroy: DDOpts get() = DDOpts("destroy")

    /** Update a single option. */
    val Option: DDOpts get() = DDOpts("option")
}

/** Option keys accepted as the `key` argument, upstream `DDKey`. */
external interface DDKey

/** Wraps an option key. */
fun DDKey(value: String): DDKey = value.unsafeCast<DDKey>()

/** Named option keys. */
object DDKeys {
    /** Minimum width. */
    val MinWidth: DDKey get() = DDKey("minWidth")

    /** Minimum height. */
    val MinHeight: DDKey get() = DDKey("minHeight")

    /** Maximum width. */
    val MaxWidth: DDKey get() = DDKey("maxWidth")

    /** Maximum height. */
    val MaxHeight: DDKey get() = DDKey("maxHeight")

    /** Maximum height when moving upwards. */
    val MaxHeightMoveUp: DDKey get() = DDKey("maxHeightMoveUp")

    /** Maximum width when moving left. */
    val MaxWidthMoveLeft: DDKey get() = DDKey("maxWidthMoveLeft")
}

/** Value of an option set through `DDGridStack` with a [DDKey], upstream `DDValue`. */
external interface DDValue

/** Wraps a number. */
fun DDValue(value: Double): DDValue = value.unsafeCast<DDValue>()

/** Wraps a string. */
fun DDValue(value: String): DDValue = value.unsafeCast<DDValue>()

/** Callback passed to `DDGridStack.on`, upstream `DDCallback`. */
typealias DDCallback = (MouseEvent, GridItemHTMLElement, GridItemHTMLElement?) -> Unit

/** Event callback of [DDBaseImplement], upstream `EventCallback`. */
typealias DDBaseEventCallback = (Event) -> Boolean?

/** Base class of the drag/drop handlers, upstream `DDBaseImplement`. */
external open class DDBaseImplement {
    /** Whether the handler is disabled. */
    val disabled: Boolean?

    /** Registers [callback] for [event]. */
    fun on(event: String, callback: DDBaseEventCallback)

    /** Removes every callback for [event]. */
    fun off(event: String)

    /** Enables the handler. */
    fun enable()

    /** Disables the handler. */
    fun disable()

    /** Removes listeners and state. */
    fun destroy()

    /** Dispatches [event] to registered callbacks. */
    fun triggerEvent(eventName: String, event: Event): Boolean?
}

/** A widget element that may carry a [DDElement] instance, upstream `DDElementHost`. */
external interface DDElementHost : GridItemHTMLElement {
    /** The attached drag/drop element helper. */
    var ddElement: DDElement?
}

/** Drag/drop state attached to one widget element, upstream `DDElement`. */
external class DDElement {
    /** The host element. */
    var el: DDElementHost

    /** Draggable handler, when configured. */
    var ddDraggable: DDDraggable?

    /** Droppable handler, when configured. */
    var ddDroppable: DDDroppable?

    /** Resizable handler, when configured. */
    var ddResizable: DDResizable?

    /** Upstream constructor: `(el)`. */
    constructor(el: DDElementHost)

    /** Registers a mouse-event callback. */
    fun on(eventName: String, callback: (MouseEvent) -> Unit): DDElement

    /** Removes callbacks for [eventName]. */
    fun off(eventName: String): DDElement

    /** Configures dragging with [opts]. */
    fun setupDraggable(opts: DDDragOpt): DDElement

    /** Removes dragging. */
    fun cleanDraggable(): DDElement

    /** Configures resizing with [opts]. */
    fun setupResizable(opts: DDResizableOpt): DDElement

    /** Removes resizing. */
    fun cleanResizable(): DDElement

    /** Configures dropping with [opts]. */
    fun setupDroppable(opts: DDDroppableOpt): DDElement

    /** Removes dropping. */
    fun cleanDroppable(): DDElement
}

/** Drag event names of [DDDraggable]. */
external interface DDDragEvent

/** Wraps one of the three drag event names. */
fun DDDragEvent(value: String): DDDragEvent = value.unsafeCast<DDDragEvent>()

/** Named drag events. */
object DDDragEvents {
    /** While dragging. */
    val Drag: DDDragEvent get() = DDDragEvent("drag")

    /** Drag start. */
    val Start: DDDragEvent get() = DDDragEvent("dragstart")

    /** Drag end. */
    val Stop: DDDragEvent get() = DDDragEvent("dragstop")
}

/** Draggable handler, upstream `DDDraggable`. */
external class DDDraggable : DDBaseImplement {
    /** The widget element being dragged. */
    var el: GridItemHTMLElement

    /** Current drag options. */
    var option: DDDragOpt

    /** Upstream constructor: `(el, option?)`. */
    constructor(el: GridItemHTMLElement, option: DDDragOpt? = definedExternally)

    /** Registers a drag event callback. */
    fun on(event: DDDragEvent, callback: (MouseEvent) -> Unit)

    /** Removes callbacks for [event]. */
    fun off(event: DDDragEvent)

    /** Updates the options in place. */
    fun updateOption(opts: DDDragOpt): DDDraggable

    /** Re-scans the drag handles. */
    fun refreshHandles()
}

/** Resize options, upstream `DDResizableOpt`. */
external interface DDResizableOpt : DDResizeOpt {
    /** Maximum resize height. */
    var maxHeight: Double?

    /** Maximum height when moving the top edge up. */
    var maxHeightMoveUp: Double?

    /** Maximum resize width. */
    var maxWidth: Double?

    /** Maximum width when moving the left edge. */
    var maxWidthMoveLeft: Double?

    /** Minimum resize height. */
    var minHeight: Double?

    /** Minimum resize width. */
    var minWidth: Double?

    /** Resize start callback. */
    var start: ((Event, DDUIData) -> Unit)?

    /** Resize stop callback. */
    var stop: ((Event, DDUIData) -> Unit)?

    /** Resize step callback. */
    var resize: ((Event, DDUIData) -> Unit)?

    /** Right-to-left resizing. */
    var rtl: Boolean?
}

/** Builds a [DDResizableOpt]. */
fun ddResizableOpt(build: DDResizableOpt.() -> Unit): DDResizableOpt = unsafeJso(build)

/** Resize event names of [DDResizable]. */
external interface DDResizeEvent

/** Wraps one of the three resize event names. */
fun DDResizeEvent(value: String): DDResizeEvent = value.unsafeCast<DDResizeEvent>()

/** Named resize events. */
object DDResizeEvents {
    /** Resize start. */
    val Start: DDResizeEvent get() = DDResizeEvent("resizestart")

    /** While resizing. */
    val Resize: DDResizeEvent get() = DDResizeEvent("resize")

    /** Resize end. */
    val Stop: DDResizeEvent get() = DDResizeEvent("resizestop")
}

/** Resizable handler, upstream `DDResizable`. */
external class DDResizable : DDBaseImplement {
    /** The widget element being resized. */
    var el: GridItemHTMLElement

    /** Current resize options. */
    var option: DDResizableOpt

    /** Upstream constructor: `(el, option?)`. */
    constructor(el: GridItemHTMLElement, option: DDResizableOpt? = definedExternally)

    /** Registers a resize event callback. */
    fun on(event: DDResizeEvent, callback: (DragEvent) -> Unit)

    /** Removes callbacks for [event]. */
    fun off(event: DDResizeEvent)

    /** Updates the options in place. */
    fun updateOption(opts: DDResizableOpt): DDResizable
}

/** Droppable options, upstream `DDDroppableOpt`. */
external interface DDDroppableOpt {
    /** Elements or selector that may be dropped. */
    var accept: JsAny?
}

/** Droppable handler, upstream `DDDroppable`. */
external class DDDroppable : DDBaseImplement

/** Global drag/drop state, upstream `DDManager`. */
external class DDManager {
    /** Pauses dragging globally; a number defers it for that many milliseconds. */
    var pauseDrag: JsAny?

    /** Whether a mouse event was already handled. */
    var mouseHandled: Boolean?

    /** Timestamp of the last handled mouse event. */
    var mouseHandledTimeStamp: Double?

    /** The currently dragged element's handler. */
    var dragElement: DDDraggable?

    /** The current drop target's handler. */
    var dropElement: DDDroppable?

    /** The currently resized element's handler. */
    var overResizeElement: DDResizable?
}

/** The global drag/drop facade returned by `GridStack.getDD()`, upstream `DDGridStack`. */
external class DDGridStack {
    /** Configures resizing on [el]; [opts] may be a command or an options object. */
    fun resizable(
        el: GridItemHTMLElement,
        opts: JsAny,
        key: DDKey? = definedExternally,
        value: DDValue? = definedExternally,
    ): DDGridStack

    /** Configures dragging on [el]; [opts] may be a command or an options object. */
    fun draggable(
        el: GridItemHTMLElement,
        opts: JsAny,
        key: DDKey? = definedExternally,
        value: DDValue? = definedExternally,
    ): DDGridStack

    /** Sets up dragging from outside the grid (toolbar). */
    fun dragIn(el: GridStackElement, opts: DDDragOpt): DDGridStack

    /** Configures dropping on [el]. */
    fun droppable(
        el: GridItemHTMLElement,
        opts: JsAny,
        key: DDKey? = definedExternally,
        value: DDValue? = definedExternally,
    ): DDGridStack

    /** Whether [el] accepts drops. */
    fun isDroppable(el: DDElementHost): Boolean

    /** Whether [el] is draggable. */
    fun isDraggable(el: DDElementHost): Boolean

    /** Whether [el] is resizable. */
    fun isResizable(el: DDElementHost): Boolean

    /** Registers a drag/drop callback on [el]. */
    fun on(el: GridItemHTMLElement, name: String, callback: DDCallback): DDGridStack

    /** Removes callbacks for [name] on [el]. */
    fun off(el: GridItemHTMLElement, name: String): DDGridStack
}

/** Typed helper for the `opts` argument of [DDGridStack.resizable] / [DDGridStack.draggable]. */
fun DDResizableOpt.asDDOpts(): JsAny = unsafeCast<JsAny>()

/** Typed helper for [DDOpts]. */
fun DDOpts.asDDOpts(): JsAny = unsafeCast<JsAny>()

/** Typed helper for [DDDropOpt]. */
fun DDDropOpt.asDDOpts(): JsAny = unsafeCast<JsAny>()

/** Typed helper for [DDDragOpt]. */
fun DDDragOpt.asDDOpts(): JsAny = unsafeCast<JsAny>()

/** A convenience wrapper for building a widget definition used by drag-in. */
fun dragInWidget(build: GridStackWidget.() -> Unit): GridStackWidget = unsafeJso(build)

/** Casts a plain element to [DDElementHost] after `setupDraggable` has run. */
fun HTMLElement.asDDElementHost(): DDElementHost = unsafeCast<DDElementHost>()

/** Attaches a [DDElement] to [el] and returns it (`DDElement.init(el)`). */
fun initDDElement(el: DDElementHost): DDElement = initDDElementImpl(GridStackModule.DDElementClass, el)

/** Returns the global [DDGridStack] instance (`GridStack.getDD()`). */
fun getDD(): DDGridStack = getDDImpl(GridStackModule.GridStackClass)

private val initDDElementImpl: (JsAny, DDElementHost) -> DDElement = js("(cls, el) => cls.init(el)")

private val getDDImpl: (JsAny) -> DDGridStack = js("(cls) => cls.getDD()")
