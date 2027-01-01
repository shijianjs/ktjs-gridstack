# Technical decisions

Decisions taken while wrapping `gridstack` 14.1.1. Each one is forced by the upstream declarations or
by a Kotlin/JS limitation; none of them is incidental.

## 1. The class is reached through a module object, not `@JsModule` on the class

`dist/gridstack.js` ends with `export { GridStack }` — a named export, no default. A Kotlin
`@JsModule` **class** is compiled as a *default* import, and webpack fails the build with

```text
export 'default' (imported as '…GridStack…') was not found in 'gridstack'
(possible exports: DDBaseImplement, …, GridStack, GridStackEngine, Utils, gridDefaults)
```

The same happened for `GridStackEngine`. Both therefore live in an external object
(`GridStackModule`, `EngineModule`) with a single `@JsName`-ed value, which compiles to a namespace
import, and every static is a typed `js(…)` shim that takes the class value as its first argument.

## 2. Statics become functions, with `undefined` for “not passed”

`GridStack.init(options = {}, elOrString = '.grid-stack')` distinguishes an omitted argument from an
explicit `null` (the defaults only apply for `undefined`). The shims pass `undefined` when the Kotlin
argument is null:

```text
(cls, opts, el) => cls.init(opts === null ? undefined : opts, el === null ? undefined : el)
```

The Kotlin entry points (`initGrid`, `initGridBySelector`, `initAllGrids`, `addGrid`) all default to
`null`, so a caller writes `initGrid(options, element)` or `initGridBySelector(options, ".grid")`.

## 3. `GridItemHTMLElement` cannot extend `HTMLElement`

Upstream declares `interface GridItemHTMLElement extends HTMLElement { gridstackNode?: GridStackNode }`.
kotlin-browser models `HTMLElement` as an **external class**, and an interface cannot extend a class —
Kotlin rejects it with “An interface cannot extend a class”. The wrapper therefore declares
`GridItemHTMLElement` with only the extra field, and hands the DOM surface back through
`asElement()`; `asGridItem()` goes the other way.

## 4. Selector-or-element became two methods

A dozen upstream methods take `GridStackElement = string | GridItemHTMLElement`. Kotlin cannot
overload on a union implicitly (the factories are ordinary functions, not conversions), so each such
method got a twin: `makeWidget` / `makeWidgetBySelector`, `removeWidget` / `removeWidgetBySelector`,
`update` / `updateBySelector`, `movable` / `movableBySelector`, `resizable` / `resizableBySelector`,
`init` / `initBySelector`. The twins carry `@JsName` so they reach the same JavaScript method.

## 5. Typed handler overloads, distinct Kotlin names

`on(name, callback)` is overloaded upstream by event name, because each event carries a different
payload. Kotlin cannot express that with one signature, and two `(Event, X) -> Unit` types erase to
the same JVM signature, so the wrapper declares four Kotlin functions — `on`, `onElement`, `onEvent`,
`onDropped` — all `@JsName("on")`. `off` has a `GridStackEvent` overload with the same treatment.

## 6. Literal unions are sealed-shaped types plus constant objects

`GridStackMode`, `CompactOptions`, `ColumnOptions` and `GridStackEvent` are string unions upstream.
Each is an opaque `external interface` with a `of(value: String)` factory, and the literals live in
`GridStackModes`, `CompactOptionsValues`, `ColumnOptionsValues`, `GridStackEvents` so a typo is a
compile error and `all` stays in one place.

## 7. `column` and `cellHeight` need unions, not `JsAny`

`column?: number | 'auto'` became `ColumnCount` (`columnCount(12.0)` / `autoColumnCount`), and
`cellHeight?: numberOrString` / `margin?: numberOrString` became `NumberOrString`
(`numberOrString(80.0)` / `numberOrString("80px")`). Both halves of each union are real call shapes,
so they are typed rather than dropped to `JsAny`.

## 8. `save()`'s return type is a union, so it is one type with two factories

`save()` returns `GridStackWidget[] | GridStackOptions`. `SavedLayout` is the opaque union with
`SavedLayout(widgets)` / `SavedLayout(options)`, and `widgetsOrNull()` (one `Array.isArray` shim)
narrows it to the widget list — the case every caller wants.

## 9. All upstream unions are typed

Every union previously listed as loose now has an opaque `external interface` plus one factory per
member in `core/Unions.kt`: `AcceptWidgets`, `RemovableOption`, `AlwaysShowResizeHandle`, `RtlOption`,
`EngineConstructor`, `DragHelper`, `DragPause`, `ResizeHandleElement`, `SizeToContent`, `FindAfter`,
`SortDirection`, `GridStackElement`, `DragInTarget`, `DragInRoot`. The remaining `JsAny` boundaries
are generic DOM/event helpers inside `Utils` and `DDGridStack.opts`, where upstream accepts
heterogeneous command objects.

## 10. Options are `unsafeJso` builders

`gridStackOptions { … }`, `gridStackWidget { … }`, `gridStackEngineOptions { … }` write only the
fields the caller set. That matters for three upstream behaviours: option merging (`defaults` treats
absent and `undefined` differently from a value), `autoPosition` (absent means “use x/y”),
`sizeToContent` (absent means “ask the grid”).

## 11. `Utils` is reached through `GridStack.Utils`

Upstream exports `Utils` as a named export *and* assigns `GridStack.Utils = Utils`. Reaching a static
on an imported class value needs one typed `js(…)` shim per member, so `utils/Utils.kt` exposes all
35 helpers via `GridStackUtils` while calling `cls.Utils.<method>(...)` on the `GridStack` class —
the documented form `GridStack.Utils.sort()`.

## 12. The browser tests assert positions, not pixels

GridStack lays out against a real document size, so jsTest runs in Chromium (`browser { test { chromium() } }`
in the module build script). The assertions read the library's own state (`getColumn()`,
`node.x`, `node.y`, `getRow()`), which is deterministic, instead of `getBoundingClientRect()`, which
depends on the test viewport.

## 13. The lock file is regenerated against the official registry

`kotlin-js-store/package-lock.json` is committed so CI (no mirror) resolves what a local build
resolves. Adding `gridstack` required `gradlew --stop` plus `kotlinUpgradePackageLock` with
`npm_config_registry=https://registry.npmjs.org`.

## 14. The test bundle caches a stale main module

Kotlin/JS incremental builds occasionally reuse an old test bundle after the main sources change
(symptoms: a compile error that no longer exists, or an assertion failing on code you just replaced).
`./gradlew :ktjs-gridstack:clean :ktjs-gridstack:jsBrowserTest` is the reliable form; deleting build
subdirectories by hand is not.

## 15. Localised documentation lives directly under `current/`

Docusaurus resolves a translated doc by its **doc id**, so
`i18n/zh-Hans/docusaurus-plugin-content-docs/current/user-guide/api-overview.md` is the only correct place
for `user-guide/api-overview`; an extra `docs/` segment silently falls back to the English page.

## 16. The demo is a direct translation of the official basic demo

`demo/web1.html` in the upstream clone (`gridstack/gridstack.js`) is the source of gridstack.com's
"Basic demo": 11 numbered items with fixed `x/y/w/h`, `cellHeight: 70`, `GridStack.renderCB` and an
`added removed change` console logger. The demo translates that file 1:1 instead of inventing a
toolbar, cards or counters. The only two substitutions are an inline Lucide hand SVG for the CDN
`ion-icon` (no network dependency) and a small shadow-root stylesheet that centres the tiles and
sets `overflow: hidden` — upstream's `gridstack.css` uses `overflow-y: auto`, which produced
spurious scrollbars inside short items when nested inside kit boxes.
