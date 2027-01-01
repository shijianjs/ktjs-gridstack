package io.github.shijianjs.ktjs.gridstack.core

import io.github.shijianjs.ktjs.gridstack.GridStackModule
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.dom.Element
import web.html.HTMLElement
import web.html.HTMLDocument

/**
 * Remaining upstream unions: class values, drag-in targets/roots, element selectors and sort direction.
 */

/** Upstream `typeof GridStackEngine`: the engine class passed to `engineClass` / `registerEngine`. */
external interface EngineConstructor

/** Wraps a constructor value (typically [GridStackModule.EngineClass] or a subclass). */
fun EngineConstructor(constructor: JsAny): EngineConstructor = constructor.unsafeCast<EngineConstructor>()

/** The engine class shipped by `gridstack`. */
val defaultEngineConstructor: EngineConstructor get() = EngineConstructor(GridStackModule.EngineClass)

/** Upstream `setupDragIn` first argument: a selector or an array of toolbar elements. */
external interface DragInTarget

/** Uses a CSS selector to find the toolbar items. */
fun DragInTarget(selector: String): DragInTarget = selector.unsafeCast<DragInTarget>()

/** Uses an explicit array of toolbar elements. */
fun DragInTarget(elements: Array<HTMLElement>): DragInTarget = elements.unsafeCast<DragInTarget>()

/** Upstream `setupDragIn` root argument: the document or a shadow-root host. */
external interface DragInRoot

/** Resolves the drag-in selector against a document. */
fun DragInRoot(document: HTMLDocument): DragInRoot = document.unsafeCast<DragInRoot>()

/** Resolves the drag-in selector against an element (for shadow DOM). */
fun DragInRoot(element: HTMLElement): DragInRoot = element.unsafeCast<DragInRoot>()

/** Upstream `GridStackElement`: a selector or a widget element. */
external interface GridStackElement

/** Selects elements by a CSS selector. */
fun GridStackElement(selector: String): GridStackElement = selector.unsafeCast<GridStackElement>()

/** Uses a widget element directly. */
fun GridStackElement(element: GridItemHTMLElement): GridStackElement = element.unsafeCast<GridStackElement>()

/** Upstream `sort` direction: `1` (ascending) or `-1` (descending). */
external interface SortDirection

/** Wraps `1` or `-1`. */
fun SortDirection(value: Double): SortDirection = value.unsafeCast<SortDirection>()

/** The two sort directions. */
object SortDirections {
    /** Ascending reading order (`1`). */
    val Ascending: SortDirection get() = SortDirection(1.0)

    /** Descending reading order (`-1`). */
    val Descending: SortDirection get() = SortDirection(-1.0)
}

/** Upstream `acceptWidgets`: `boolean | string | ((element: Element) => boolean)`. */
external interface AcceptWidgets

/** Enables or disables accepting widgets dragged from outside. */
fun AcceptWidgets(enabled: Boolean): AcceptWidgets = enabled.unsafeCast<AcceptWidgets>()

/** Accepts widgets matching a CSS selector. */
fun AcceptWidgets(selector: String): AcceptWidgets = selector.unsafeCast<AcceptWidgets>()

/** Decides acceptance per element. */
fun AcceptWidgets(check: (Element) -> Boolean): AcceptWidgets = check.unsafeCast<AcceptWidgets>()

/** Upstream `alwaysShowResizeHandle`: `true | false | "mobile"`. */
external interface AlwaysShowResizeHandle

/** Wraps `true` or `false`. */
fun AlwaysShowResizeHandle(always: Boolean): AlwaysShowResizeHandle = always.unsafeCast<AlwaysShowResizeHandle>()

/** Named handle-visibility values. */
object AlwaysShowResizeHandles {
    /** Always show the handles. */
    val Always: AlwaysShowResizeHandle get() = AlwaysShowResizeHandle(true)

    /** Show the handles on hover. */
    val OnHover: AlwaysShowResizeHandle get() = AlwaysShowResizeHandle(false)

    /** Show the handles only on mobile. */
    val Mobile: AlwaysShowResizeHandle get() = "mobile".unsafeCast<AlwaysShowResizeHandle>()
}

/** Upstream `removable`: `boolean | string`. */
external interface RemovableOption

/** Enables or disables dragging widgets out to remove them. */
fun RemovableOption(enabled: Boolean): RemovableOption = enabled.unsafeCast<RemovableOption>()

/** Uses a selector for the trash area. */
fun RemovableOption(trashSelector: String): RemovableOption = trashSelector.unsafeCast<RemovableOption>()

/** Upstream `rtl`: `boolean | "auto"`. */
external interface RtlOption

/** Forces RTL on or off. */
fun RtlOption(enabled: Boolean): RtlOption = enabled.unsafeCast<RtlOption>()

/** Named RTL values. */
object RtlOptions {
    /** Follow the document's direction. */
    val Auto: RtlOption get() = "auto".unsafeCast<RtlOption>()

    /** Enable right-to-left layout. */
    val Enabled: RtlOption get() = RtlOption(true)

    /** Disable right-to-left layout. */
    val Disabled: RtlOption get() = RtlOption(false)
}

/** Upstream `DDDragOpt.helper`: `"clone" | ((el: HTMLElement) => HTMLElement)`. */
external interface DragHelper

/** Uses the default cloned helper. */
fun DragHelper(clone: String): DragHelper = clone.unsafeCast<DragHelper>()

/** Builds a custom helper element. */
fun DragHelper(create: (HTMLElement) -> HTMLElement): DragHelper = create.unsafeCast<DragHelper>()

/** Named drag-helper values. */
object DragHelpers {
    /** Clone the dragged element. */
    val Clone: DragHelper get() = DragHelper("clone")
}

/** Upstream `DDDragOpt.pause`: `boolean | number`. */
external interface DragPause

/** Enables or disables the drag pause. */
fun DragPause(enabled: Boolean): DragPause = enabled.unsafeCast<DragPause>()

/** Pauses for the given number of milliseconds. */
fun DragPause(milliseconds: Double): DragPause = milliseconds.unsafeCast<DragPause>()

/** Upstream `DDResizeOpt.element`: `string | HTMLElement`. */
external interface ResizeHandleElement

/** Uses a selector for the resize handle. */
fun ResizeHandleElement(selector: String): ResizeHandleElement = selector.unsafeCast<ResizeHandleElement>()

/** Uses an explicit element for the resize handle. */
fun ResizeHandleElement(element: HTMLElement): ResizeHandleElement = element.unsafeCast<ResizeHandleElement>()

/** Upstream `GridStackWidget.sizeToContent`: `boolean | number`. */
external interface SizeToContent

/** Enables or disables sizing the widget to its content. */
fun SizeToContent(enabled: Boolean): SizeToContent = enabled.unsafeCast<SizeToContent>()

/** Sizes the widget to a fixed number of rows. */
fun SizeToContent(rows: Double): SizeToContent = rows.unsafeCast<SizeToContent>()

/** Upstream `GridStackEngine.findEmptyPosition(after)`: `GridStackNode | number`. */
external interface FindAfter

/** Searches after a node. */
fun FindAfter(node: GridStackNode): FindAfter = node.unsafeCast<FindAfter>()

/** Searches after a numeric index. */
fun FindAfter(index: Double): FindAfter = index.unsafeCast<FindAfter>()
