package io.github.shijianjs.ktjs.gridstack.core

import io.github.shijianjs.ktjs.gridstack.GridStack
import kotlin.js.unsafeCast
import web.html.HTMLElement
import web.mouse.MouseEvent

/**
 * Callback shapes and small host-element interfaces from upstream `types.d.ts` and `gridstack.d.ts`.
 */

/** Upstream `AddRemoveFcn`: creates or removes a widget's DOM inside `parent`. */
typealias AddRemoveFcn = (parent: HTMLElement, w: GridStackWidget, add: Boolean, grid: Boolean) -> HTMLElement?

/** Upstream `SaveFcn`: lets the application inject extra fields into the saved widget. */
typealias SaveFcn = (node: GridStackNode, w: GridStackWidget) -> Unit

/** Upstream `RenderFcn`: renders widget content into `el`, replacing the default `textContent`. */
typealias RenderFcn = (el: HTMLElement, w: GridStackWidget) -> Unit

/** Upstream `updateCB`: called after a widget has been updated. */
typealias UpdateFcn = (w: GridStackNode) -> Unit

/** Upstream `ResizeToContentFcn`: custom sizing used by `resizeToContent`. */
typealias ResizeToContentFcn = (el: GridItemHTMLElement) -> Unit

/** Union of the four `GridStack.on` callback shapes, upstream `GridStackEventHandlerCallback`. */
external interface GridStackEventHandlerCallback

/** Wraps the `enable` / `disable` handler shape. */
fun GridStackEventHandlerCallback(handler: GridStackEventHandler): GridStackEventHandlerCallback =
    handler.unsafeCast<GridStackEventHandlerCallback>()

/** Wraps the `drag*` / `resize*` handler shape. */
fun GridStackEventHandlerCallback(handler: GridStackElementHandler): GridStackEventHandlerCallback =
    handler.unsafeCast<GridStackEventHandlerCallback>()

/** Wraps the `added` / `change` / `removed` / `resizecontent` handler shape. */
fun GridStackEventHandlerCallback(handler: GridStackNodesHandler): GridStackEventHandlerCallback =
    handler.unsafeCast<GridStackEventHandlerCallback>()

/** Wraps the `dropped` handler shape. */
fun GridStackEventHandlerCallback(handler: GridStackDroppedHandler): GridStackEventHandlerCallback =
    handler.unsafeCast<GridStackEventHandlerCallback>()

/** The grid host element, upstream `GridHTMLElement extends HTMLElement`. */
external interface GridHTMLElement {
    /** The instance attached by `GridStack.init`, if any. */
    var gridstack: GridStack?
}

/** Views a plain element as a [GridHTMLElement]. */
fun GridHTMLElement.asElement(): HTMLElement = this.unsafeCast<HTMLElement>()

/** Views a plain element as a [GridHTMLElement]. */
fun HTMLElement.asGridHost(): GridHTMLElement = this.unsafeCast<GridHTMLElement>()

/**
 * A DOM mouse event extended with GridStack's drag metadata, upstream `GridStackMouseEvent`.
 *
 * Like [GridItemHTMLElement], this cannot extend the `HTMLElement`/`MouseEvent` external *class*, so
 * it carries only the extra fields; use [asMouseEvent] to reach the DOM surface.
 */
external interface GridStackMouseEvent {
    /** Resize direction such as `"se"`. */
    var resizeDir: String?

    /** Whether the pointer moved horizontally during the drag. */
    var hasMovedX: Boolean?

    /** Whether the pointer moved vertically during the drag. */
    var hasMovedY: Boolean?
}

/** Views a [GridStackMouseEvent] as a plain [MouseEvent]. */
fun GridStackMouseEvent.asMouseEvent(): MouseEvent = this.unsafeCast<MouseEvent>()
