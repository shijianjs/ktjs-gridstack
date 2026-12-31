# ktjs-gridstack (module)

[`gridstack`](https://www.npmjs.com/package/gridstack) 14.1.1 的 Kotlin/JS wrapper。

一个 npm 包、一个 Gradle 模块、一个 Kotlin 包（`io.github.shijianjs.ktjs.gridstack`），含
`core` 子包，放类型与引擎。

## 安装

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-gridstack:14.1.1-kt.1")
}
```

页面还需要随包发布的样式表（`gridstack/dist/gridstack.min.css`）。demo 通过 Gradle 的 `Copy`
任务从 `node_modules` 复制，而不是走 CDN。

## 用法

```kotlin
import io.github.shijianjs.ktjs.gridstack.core.columnCount
import io.github.shijianjs.ktjs.gridstack.core.gridStackOptions
import io.github.shijianjs.ktjs.gridstack.core.gridStackWidget
import io.github.shijianjs.ktjs.gridstack.core.numberOrString
import io.github.shijianjs.ktjs.gridstack.initGrid

val grid = initGrid(
    gridStackOptions {
        column = columnCount(12.0)
        cellHeight = numberOrString("80px")
        margin = numberOrString(8.0)
    },
    element, // <div class="grid-stack">
)!!

grid.addWidget(gridStackWidget { x = 0.0; y = 0.0; w = 3.0; h = 2.0; content = "Revenue" })
grid.on("change") { _, _ -> println("${grid.getRow()} rows") }
```

- 网格元素必须带 `grid-stack` 类并加载样式表，否则控件会叠在一起。
- 上游凡是用选择器接收元素的方法，都另有一个 `…BySelector` 孪生（`makeWidgetBySelector`、
  `removeWidgetBySelector`、`updateBySelector` 等）。
- `GridItemHTMLElement` 只带 `gridstackNode`（Kotlin 接口不能继承 external 的 `HTMLElement` 类）；
  DOM 面用 `asElement()` 取回。

## 构建与测试

```bash
./gradlew :ktjs-gridstack:jsBrowserTest   # Chromium：建真实网格并断言位置
./gradlew :demo:e2eTest                   # 用 Playwright 跑 demo 页面
```

新增或升级 npm 依赖后，用官方源刷新共享锁文件（锁文件已入库，CI 没有镜像）：

```bash
./gradlew --stop
$env:npm_config_registry='https://registry.npmjs.org'
./gradlew kotlinUpgradePackageLock
```

## 许可证

MIT，与上游 `gridstack` 包相同（Copyright (c) 2021-2025 Alain Dumesny）。
