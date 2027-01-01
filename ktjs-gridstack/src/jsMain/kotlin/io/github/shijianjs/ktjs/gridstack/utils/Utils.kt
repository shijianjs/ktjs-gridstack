package io.github.shijianjs.ktjs.gridstack.utils

import io.github.shijianjs.ktjs.gridstack.GridStack
import io.github.shijianjs.ktjs.gridstack.GridStackModule
import io.github.shijianjs.ktjs.gridstack.core.DragInRoot
import io.github.shijianjs.ktjs.gridstack.core.GridStackElement
import io.github.shijianjs.ktjs.gridstack.core.GridStackNode
import io.github.shijianjs.ktjs.gridstack.core.GridStackPosition
import io.github.shijianjs.ktjs.gridstack.core.GridStackWidget
import io.github.shijianjs.ktjs.gridstack.core.NumberOrString
import io.github.shijianjs.ktjs.gridstack.core.SortDirection
import js.objects.Record
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.events.EventTarget
import web.html.HTMLElement

/**
 * The static helpers of upstream `Utils` (also exposed as `GridStack.Utils`).
 *
 * Upstream exports `Utils` as a named export of `gridstack`; every call goes through a typed `js(…)`
 * shim taking the class value, so Kotlin/JS never emits an `instanceof` against an unexported name.
 * Unset optional arguments are passed as `undefined` (not `null`), matching the upstream defaults.
 */

/** Result of `parseHeight`, upstream `HeightData`. */
external interface HeightData {
    /** Height in cells (or pixels when [unit] is `"px"`). */
    var h: Double

    /** CSS unit of the height. */
    var unit: String
}

/** Scale and offset of a CSS-transformed element, upstream `DragTransform`. */
external interface DragTransform {
    /** Horizontal scale. */
    var xScale: Double

    /** Vertical scale. */
    var yScale: Double

    /** Horizontal offset in pixels. */
    var xOffset: Double

    /** Vertical offset in pixels. */
    var yOffset: Double
}

/** Typed facade over the 35 static methods of upstream `Utils`. */
object GridStackUtils {
    /** Resolves [els] to an array of elements, optionally scoped to [root]. */
    fun getElements(els: GridStackElement, root: DragInRoot? = null): Array<HTMLElement> =
        getElementsImpl(UtilsClass, els, root)

    /** Resolves [els] to one element, or `null` when it does not exist. */
    fun getElement(els: GridStackElement, root: DragInRoot? = null): HTMLElement? =
        getElementImpl(UtilsClass, els, root)

    /** Whether [n] should be lazily loaded. */
    fun lazyLoad(n: GridStackNode): Boolean = lazyLoadImpl(UtilsClass, n)

    /** Creates a div with [classes], optionally appended to [parent]. */
    fun createDiv(classes: Array<String>, parent: HTMLElement? = null): HTMLElement =
        createDivImpl(UtilsClass, classes, parent)

    /** Whether [n] should size itself to its content. */
    fun shouldSizeToContent(n: GridStackNode?, strict: Boolean? = null): Boolean =
        shouldSizeToContentImpl(UtilsClass, n, strict)

    /** Whether rectangles [a] and [b] overlap. */
    fun isIntercepted(a: GridStackPosition, b: GridStackPosition): Boolean =
        isInterceptedImpl(UtilsClass, a, b)

    /** Whether rectangles [a] and [b] touch along an edge. */
    fun isTouching(a: GridStackPosition, b: GridStackPosition): Boolean =
        isTouchingImpl(UtilsClass, a, b)

    /** Overlap area of [a] and [b], in cells. */
    fun areaIntercept(a: GridStackPosition, b: GridStackPosition): Double =
        areaInterceptImpl(UtilsClass, a, b)

    /** Area of [a], in cells. */
    fun area(a: GridStackPosition): Double = areaImpl(UtilsClass, a)

    /** Sorts [nodes] in reading order, optionally in reverse. */
    fun sort(nodes: Array<GridStackNode>, dir: SortDirection? = null): Array<GridStackNode> =
        sortImpl(UtilsClass, nodes, dir)

    /** Finds the node with [id] in [nodes]. */
    fun find(nodes: Array<GridStackNode>, id: String): GridStackNode? = findImpl(UtilsClass, nodes, id)

    /** Finds the node with [id] inside [g], optionally descending into sub-grids. */
    fun findInGrid(g: GridStack, id: String, recursive: Boolean? = null): GridStackNode? =
        findInGridImpl(UtilsClass, g, id, recursive)

    /** Coerces an unknown value to a boolean, as upstream does for options. */
    fun toBool(v: JsAny): Boolean = toBoolImpl(UtilsClass, v)

    /** Parses a numeric string into a number, or `null`. */
    fun toNumber(value: String?): Double? = toNumberImpl(UtilsClass, value)

    /** Parses `"80px"` / `80` / `"auto"` into [HeightData]. */
    fun parseHeight(value: NumberOrString): HeightData = parseHeightImpl(UtilsClass, value)

    /** Shallow-merges [sources] into [target], mutating and returning [target]. */
    fun defaults(
        target: Record<String, JsAny>,
        vararg sources: Record<String, JsAny>,
    ): Record<String, JsAny> = defaultsImpl(UtilsClass, target, arrayOf(*sources))

    /** Deep equality of two values, excluding internal GridStack fields. */
    fun same(a: JsAny, b: JsAny): Boolean = sameImpl(UtilsClass, a, b)

    /** Copies position and optional min/max constraints from [a] to [b]. */
    fun copyPos(
        a: GridStackWidget,
        b: GridStackWidget,
        doMinMax: Boolean? = null,
    ): GridStackWidget = copyPosImpl(UtilsClass, a, b, doMinMax)

    /** Whether [a] and [b] have the same x/y/w/h. */
    fun samePos(a: GridStackPosition, b: GridStackPosition): Boolean = samePosImpl(UtilsClass, a, b)

    /** Clamps a node's min/max constraints against its grid settings. */
    fun sanitizeMinMax(node: GridStackNode) = sanitizeMinMaxImpl(UtilsClass, node)

    /** Removes internal and equal fields from two plain objects, in place. */
    fun removeInternalAndSame(a: JsAny, b: JsAny) = removeInternalAndSameImpl(UtilsClass, a, b)

    /** Strips internal fields from a node before saving it. */
    fun removeInternalForSave(n: GridStackNode, removeEl: Boolean? = null) =
        removeInternalForSaveImpl(UtilsClass, n, removeEl)

    /** Returns a throttled wrapper around [func] that runs at most once per [delay] ms. */
    fun throttle(func: () -> Unit, delay: Double): () -> Unit = throttleImpl(UtilsClass, func, delay)

    /** Clears positioning styles applied by GridStack from [el]. */
    fun removePositioningStyles(el: HTMLElement) = removePositioningStylesImpl(UtilsClass, el)

    /** Pauses pointer events on iframes while dragging. */
    fun pauseIframePointerEvents(pause: Boolean) = pauseIframePointerEventsImpl(UtilsClass, pause)

    /** Shallow-clones [obj]. */
    fun <T : JsAny> clone(obj: T): T = cloneImpl(UtilsClass, obj).unsafeCast<T>()

    /** Deep-clones [obj]. */
    fun <T : JsAny> cloneDeep(obj: T): T = cloneDeepImpl(UtilsClass, obj).unsafeCast<T>()

    /** Clones a DOM node, without its GridStack-generated attributes. */
    fun cloneNode(el: HTMLElement): HTMLElement = cloneNodeImpl(UtilsClass, el)

    /** Appends [el] to a selector or parent element. */
    fun appendTo(el: HTMLElement, parent: JsAny) = appendToImpl(UtilsClass, el, parent)

    /** Sets several inline styles on [el] from a map of property names to values. */
    fun addElStyles(el: HTMLElement, styles: Record<String, JsAny>) = addElStylesImpl(UtilsClass, el, styles)

    /** Creates and dispatches an initialised DOM event, returning it as [T]. */
    fun <T : JsAny> initEvent(e: JsAny, info: Record<String, JsAny>): T =
        initEventImpl(UtilsClass, e, info).unsafeCast<T>()

    /** Simulates a mouse event of [simulatedType] from [e]. */
    fun simulateMouseEvent(e: JsAny, simulatedType: String, target: EventTarget? = null) =
        simulateMouseEventImpl(UtilsClass, e, simulatedType, target)

    /** Reads scale and offset from a CSS-transformed element. */
    fun getValuesFromTransformedElement(parent: HTMLElement): DragTransform =
        getValuesFromTransformedElementImpl(UtilsClass, parent)

    /** Swaps properties [a] and [b] on [o], in place. */
    fun swap(o: JsAny, a: String, b: String) = swapImpl(UtilsClass, o, a, b)

    /** Whether [n] can be rotated (width and height exchanged). */
    fun canBeRotated(n: GridStackNode): Boolean = canBeRotatedImpl(UtilsClass, n)
}

// Upstream assigns `GridStack.Utils = Utils`, so the shims reach the static helpers through the
// GridStack class (the documented form `GridStack.Utils.sort()`).
private val UtilsClass: JsAny get() = GridStackModule.GridStackClass

private val getElementsImpl: (JsAny, GridStackElement, DragInRoot?) -> Array<HTMLElement> =
    js("(cls, els, root) => cls.Utils.getElements(els, root === null ? undefined : root)")

private val getElementImpl: (JsAny, GridStackElement, DragInRoot?) -> HTMLElement? =
    js("(cls, els, root) => cls.Utils.getElement(els, root === null ? undefined : root)")

private val lazyLoadImpl: (JsAny, GridStackNode) -> Boolean = js("(cls, n) => cls.Utils.lazyLoad(n)")

private val createDivImpl: (JsAny, Array<String>, HTMLElement?) -> HTMLElement =
    js("(cls, classes, parent) => cls.Utils.createDiv(classes, parent === null ? undefined : parent)")

private val shouldSizeToContentImpl: (JsAny, GridStackNode?, Boolean?) -> Boolean =
    js("(cls, n, strict) => cls.Utils.shouldSizeToContent(n === null ? undefined : n, strict === null ? undefined : strict)")

private val isInterceptedImpl: (JsAny, GridStackPosition, GridStackPosition) -> Boolean =
    js("(cls, a, b) => cls.Utils.isIntercepted(a, b)")

private val isTouchingImpl: (JsAny, GridStackPosition, GridStackPosition) -> Boolean =
    js("(cls, a, b) => cls.Utils.isTouching(a, b)")

private val areaInterceptImpl: (JsAny, GridStackPosition, GridStackPosition) -> Double =
    js("(cls, a, b) => cls.Utils.areaIntercept(a, b)")

private val areaImpl: (JsAny, GridStackPosition) -> Double = js("(cls, a) => cls.Utils.area(a)")

private val sortImpl: (JsAny, Array<GridStackNode>, SortDirection?) -> Array<GridStackNode> =
    js("(cls, nodes, dir) => cls.Utils.sort(nodes, dir === null ? undefined : dir)")

private val findImpl: (JsAny, Array<GridStackNode>, String) -> GridStackNode? =
    js("(cls, nodes, id) => cls.Utils.find(nodes, id)")

private val findInGridImpl: (JsAny, GridStack, String, Boolean?) -> GridStackNode? =
    js("(cls, g, id, recursive) => cls.Utils.findInGrid(g, id, recursive === null ? undefined : recursive)")

private val toBoolImpl: (JsAny, JsAny) -> Boolean = js("(cls, v) => cls.Utils.toBool(v)")

private val toNumberImpl: (JsAny, String?) -> Double? =
    js("(cls, value) => cls.Utils.toNumber(value === null ? undefined : value)")

private val parseHeightImpl: (JsAny, NumberOrString) -> HeightData =
    js("(cls, value) => cls.Utils.parseHeight(value)")

private val defaultsImpl: (JsAny, Record<String, JsAny>, Array<Record<String, JsAny>>) -> Record<String, JsAny> =
    js("(cls, target, sources) => cls.Utils.defaults(target, ...sources)")

private val sameImpl: (JsAny, JsAny, JsAny) -> Boolean = js("(cls, a, b) => cls.Utils.same(a, b)")

private val copyPosImpl: (JsAny, GridStackWidget, GridStackWidget, Boolean?) -> GridStackWidget =
    js("(cls, a, b, doMinMax) => cls.Utils.copyPos(a, b, doMinMax === null ? undefined : doMinMax)")

private val samePosImpl: (JsAny, GridStackPosition, GridStackPosition) -> Boolean =
    js("(cls, a, b) => cls.Utils.samePos(a, b)")

private val sanitizeMinMaxImpl: (JsAny, GridStackNode) -> Unit = js("(cls, node) => cls.Utils.sanitizeMinMax(node)")

private val removeInternalAndSameImpl: (JsAny, JsAny, JsAny) -> Unit =
    js("(cls, a, b) => cls.Utils.removeInternalAndSame(a, b)")

private val removeInternalForSaveImpl: (JsAny, GridStackNode, Boolean?) -> Unit =
    js("(cls, n, removeEl) => cls.Utils.removeInternalForSave(n, removeEl === null ? undefined : removeEl)")

private val throttleImpl: (JsAny, () -> Unit, Double) -> () -> Unit =
    js("(cls, func, delay) => cls.Utils.throttle(func, delay)")

private val removePositioningStylesImpl: (JsAny, HTMLElement) -> Unit =
    js("(cls, el) => cls.Utils.removePositioningStyles(el)")

private val pauseIframePointerEventsImpl: (JsAny, Boolean) -> Unit =
    js("(cls, pause) => cls.Utils.pauseIframePointerEvents(pause)")

private val cloneImpl: (JsAny, JsAny) -> JsAny = js("(cls, obj) => cls.Utils.clone(obj)")

private val cloneDeepImpl: (JsAny, JsAny) -> JsAny = js("(cls, obj) => cls.Utils.cloneDeep(obj)")

private val cloneNodeImpl: (JsAny, HTMLElement) -> HTMLElement = js("(cls, el) => cls.Utils.cloneNode(el)")

private val appendToImpl: (JsAny, HTMLElement, JsAny) -> Unit =
    js("(cls, el, parent) => cls.Utils.appendTo(el, parent)")

private val addElStylesImpl: (JsAny, HTMLElement, Record<String, JsAny>) -> Unit =
    js("(cls, el, styles) => cls.Utils.addElStyles(el, styles)")

private val initEventImpl: (JsAny, JsAny, Record<String, JsAny>) -> JsAny =
    js("(cls, e, info) => cls.Utils.initEvent(e, info)")

private val simulateMouseEventImpl: (JsAny, JsAny, String, EventTarget?) -> Unit =
    js("(cls, e, simulatedType, target) => cls.Utils.simulateMouseEvent(e, simulatedType, target === null ? undefined : target)")

private val getValuesFromTransformedElementImpl: (JsAny, HTMLElement) -> DragTransform =
    js("(cls, parent) => cls.Utils.getValuesFromTransformedElement(parent)")

private val swapImpl: (JsAny, JsAny, String, String) -> Unit = js("(cls, o, a, b) => cls.Utils.swap(o, a, b)")

private val canBeRotatedImpl: (JsAny, GridStackNode) -> Boolean = js("(cls, n) => cls.Utils.canBeRotated(n)")
