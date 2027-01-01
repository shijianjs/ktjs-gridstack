---
sidebar_position: 3
title: API overview
---

# API overview

## Package layout

| Package | Contents |
| --- | --- |
| `io.github.shijianjs.ktjs.gridstack` | `GridStack`, `GridStackModule`, `initGrid`, `initGridBySelector`, `initAllGrids`, `addGrid`, `createGridStack`, `GridStackHooks`, `registerEngine`, `setupDragIn` |
| `…gridstack.core` | `GridStackOptions`, `gridStackOptions`, `GridStackPartialOptions`, `Responsive`, `Breakpoint`, `breakpoint`, `DDDragOpt`, `DDResizeOpt`, `DDRemoveOpt`, `PrintOptions` |
| `…gridstack.core` | `GridStackWidget`, `gridStackWidget`, `GridStackNode`, `GridStackPosition`, `GridStackMoveOpts`, `GridItemHTMLElement`, `SavedLayout`, `AddRemoveOption`, `GridStackEvents`, `GridStackModes`, `ColumnOptionsValues`, `GridStackEventHandlerCallback`, `AddRemoveFcn`, `SaveFcn`, `RenderFcn`, `ResizeToContentFcn` |
| `…gridstack.core` | `GridStackEngine`, `createEngine`, `NumberOrString`, `numberOrString`, `ColumnCount`, `columnCount`, `autoColumnCount`, `Position`, `Size`, `Rect`, `DDUIData`, `CellPosition`, `MousePosition`, and the union factories in `Unions.kt` |
| `…gridstack.utils` | `GridStackUtils` (all 35 static helpers of upstream `Utils`), `HeightData`, `DragTransform` |
| `…gridstack.dd` | `getDD`, `DDGridStack`, `DDElement`, `DDElementHost`, `DDBaseImplement`, `DDDraggable`, `DDResizable`, `DDDroppable`, `DDManager`, `DDResizableOpt`, `DDDropOpt`, `DDOpts`, `DDKey`, `DDValue` |

```mermaid
flowchart LR
    EXP["gridstack exports GridStack by name<br/>a @JsModule class would compile into a default import"] --> OBJ["module object + function entry points<br/>initGrid / initGridBySelector / addGrid / createGridStack"]
    OBJ --> GRID["a GridStack instance: addWidget / on('change') / getRow()"]
    OBJ --> HOOKS["GridStackHooks.renderCB / saveCB / setupDragIn / registerEngine"]
    OBJ --> UTILS["GridStackUtils + getDD()"]
    GRID --> ENG["GridStackEngine (createEngine)"]
    GRID --> SEL["the …BySelector twins: element or selector"]
```

## Conventions this wrapper follows

- `gridstack` exports its classes by name (`export { GridStack }`), and a Kotlin `@JsModule` **class**
  compiles into a *default* import, which webpack rejects (`export 'default' … was not found`). The
  wrapper binds the module as an external object and reaches the class through it.
- `HTMLElement` is an `external class` in kotlin-browser, and a Kotlin interface cannot extend a class;
  `GridItemHTMLElement` therefore carries only `gridstackNode`, plus `asElement()` to get the DOM
  surface back.
- Upstream takes “an element *or* a selector” in a dozen methods. Kotlin cannot overload on that
  union implicitly, so each such method has a `…BySelector` twin (`makeWidgetBySelector`,
  `removeWidgetBySelector`, `updateBySelector`, `movableBySelector`, `resizableBySelector`).
- Option and widget objects are built with `unsafeJso` builders: what you do not set stays absent,
  and the library reads “absent” differently from `null` (option merging, `sizeToContent`, `autoPosition`).
- Upstream unions are opaque `external interface` values with same-name factories in `core/Unions.kt`,
  e.g. `AcceptWidgets(true)`, `RtlOptions.Auto`, `DragHelpers.Clone`, `defaultEngineConstructor`.

## Static hooks

`GridStackHooks` exposes the class-level callbacks upstream documents: `renderCB`, `saveCB`,
`addRemoveCB`, `updateCB`, `resizeToContentCB` and `resizeToContentParent`. Setting `renderCB` is how
the demo renders HTML widget content instead of plain text:

```kotlin
GridStackHooks.renderCB = { el, w -> el.innerHTML = HtmlSource(w.content ?: "") }
```

## Remaining `JsAny` boundaries

Only upstream's heterogeneous command objects (`DDGridStack.resizable` / `draggable` `opts`, and
generic DOM helpers in `GridStackUtils`) still use `JsAny`. Everything else is checked at compile
time; any deliberate looseness is recorded in `docs/development/technical-decisions.md`.
