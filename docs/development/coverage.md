# API Coverage

## 来源与范围

- 来源：`gridstack` 14.1.1（npm），源码克隆 `S:\workspace\github\gridstack\gridstack.js`
- 声明文件：`dist/gridstack.d.ts`、`dist/types.d.ts`、`dist/gridstack-engine.d.ts`、`dist/utils.d.ts`、
  `dist/dd-*.d.ts`
- 核对日期：2027-01-01
- 范围：`gridstack` 入口导出的全部 API —— `GridStack` 类（实例方法与静态入口/钩子）、
  `GridStackEngine`、`Utils` 的 35 个静态辅助函数、`types` 里的全部公开类型，以及 `dd-*` 的公开类。
- 不纳入统计：`angular/`、`react/`、`vue/` 三个框架适配子包（各自是独立入口，不属于本 wrapper）。

## 统计

| 状态 | 数量 |
|---|---:|
| 总计 | 29 |
| 已完成 | 26 |
| 明确不做 | 3 |
| 待完成 | 0 |

已完成组（实现见源码）：

1. `GridStack` 的构造与 `init` / `initAll` / `addGrid` 静态入口（`GridStack.kt` 的 `initGrid`、
   `initGridBySelector`、`initAllGrids`、`addGrid`、`createGridStack`）
2. 控件增删：`addWidget`、`createWidgetDivs`、`makeWidget`（元素与选择器两种入口）、`removeWidget`、
   `removeAll`、`update`（两种入口）
3. 布局：`compact`、`column`、`getColumn`、`mode`、`getMode`、`cellHeight`、`getCellHeight`、
   `cellWidth`、`margin`、`getMargin`、`getRow`、`isAreaEmpty`、`getCellFromPixel`、`batchUpdate`
4. 序列化：`save`（含 `SavedLayout` 联合、`SaveFcn` 与 `widgetsOrNull()`）、`load`（含 `AddRemoveOption`）
5. 交互开关：`movable` / `resizable`（两种入口）、`disable` / `enable`、`enableMove` / `enableResize`、
   `setAnimation`、`setStatic`、`prepareDragDrop`、`refreshDragHandles`
6. 事件：`on`（节点/元素/状态/`dropped`/`GridStackEventHandlerCallback` 全部形状）、`off`、`offAll`、
   `GridStackEvents` 常量
7. `updateOptions`（`GridStackPartialOptions`）、`willItFit`、`onResize`、`destroy`、
   `resizeToContent`、`rotate`、`isIgnoreChangeCB`、`getGridItems`、`makeSubGrid`、`removeAsSubGrid`
8. 选项面：`GridStackOptions`（约 40 字段）、`Responsive`、`Breakpoint`、`DDDragOpt`、`DDResizeOpt`、
   `DDRemoveOpt`、`PrintOptions`、`GridStackEngineOptions`，以及对应 `unsafeJso` 构造器
9. 控件与几何类型：`GridStackWidget`、`GridStackNode`、`GridStackPosition`、`GridStackMoveOpts`、
   `Position`、`Size`、`Rect`、`DDUIData`、`MousePosition`、`CellPosition`、`GridItemHTMLElement`、
   `GridHTMLElement`、`GridStackMouseEvent`
10. `GridStackEngine`（`createEngine` 与 24 个公开方法，见 `core/Engine.kt`）
11. `Utils` 的 35 个静态辅助函数（`utils/Utils.kt` 的 `GridStackUtils`）
12. 类级静态钩子（`GridStackHooks`：`addRemoveCB`、`saveCB`、`renderCB`、`updateCB`、
    `resizeToContentCB`、`resizeToContentParent`）
13. `GridStack.setupDragIn`（`setupDragIn` 与 `DragInTarget` / `DragInRoot`）
14. `GridStack.registerEngine` 与 `engineClass` 的强类型（`EngineConstructor`、`defaultEngineConstructor`）
15. `GridStack.getDD()` 与 `dd/` 包：`DDGridStack`、`DDElement`、`DDElementHost`、`DDBaseImplement`、
    `DDDraggable`、`DDResizable`、`DDDroppable`、`DDManager` 与对应选项/回调类型
16. `GridStackEventHandlerCallback` 的四种形状分别建模（`core/Callbacks.kt`）
17. 上游 14.1.1 声明对齐：剩余联合类型全部类型化（`AcceptWidgets`、`AlwaysShowResizeHandle`、
    `RemovableOption`、`RtlOption`、`DragHelper`、`DragPause`、`ResizeHandleElement`、`SizeToContent`、
    `FindAfter`、`SortDirection`、`GridStackElement`）

## 明确不做

| 名称 | 排除理由 |
|---|---|
| `angular/`、`react/`、`vue/` 三个适配子包 | 各自是独立的 npm 入口与框架绑定，Kotlin/JS 侧没有对应框架，纳入会引入无法使用的类型 |
| 头文件里的 `GridStack.GDRev` | 上游标注 `@internal`，版本由构建脚本注入 |
| `gridstack-all.js` 打包产物 | 同一份代码的另一种打包形式，不是独立 API |

## 验证依据

| 命令 | 结果 |
|---|---|
| `./gradlew :ktjs-gridstack:compileKotlinJs` | 通过，无警告 |
| `./gradlew :ktjs-gridstack:jsBrowserTest` | 13 个用例全部通过（Chromium） |
| `./gradlew :demo:jsBrowserDistribution` | 通过 |
| `./gradlew :demo:e2eTest` | 通过（Playwright：官方 basic demo 的 11 个卡片与几何、无内部滚动条、语言切换、无 console 报错） |
| `./gradlew :docs:docusaurusBuild` | en 与 zh-Hans 均成功 |
