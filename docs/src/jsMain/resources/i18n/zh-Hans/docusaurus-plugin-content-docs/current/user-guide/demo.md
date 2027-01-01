---
sidebar_position: 4
title: 演示页
---

# 演示页

演示页：[https://shijianjs.github.io/ktjs-gridstack/demo/](https://shijianjs.github.io/ktjs-gridstack/demo/)

演示页是 GridStack 官方「Basic demo」（上游 `gridstack/gridstack.js/demo/web1.html`）的 Kotlin 直译：
11 个带 `x/y/w/h` 的编号卡片、`cellHeight: 70`、用 `GridStack.renderCB` 渲染每张卡片的 `content`，
以及上游的 `added removed change` 控制台日志。拖动、缩放与碰撞处理全部来自库本身，没有自造工具栏、
卡片组件或状态读数。

```mermaid
flowchart LR
  W["demo/web1.html<br/>11 个 children + cellHeight 70"] -->|"initGrid(gridStackOptions { children })"| GS["GridStack 实例"]
  HOOK["GridStackHooks.renderCB"] --> GS
  GS -->|"拖动 / 缩放"| LAYOUT["上游布局引擎"]
  LAYOUT -->|"added / removed / change"| LOG["console.log"]
```

页面右上角的语言按钮在英文与简体中文之间切换：外壳文案随之变化，编号卡片保持上游原样。

API 文档在 [https://shijianjs.github.io/ktjs-gridstack/api/](https://shijianjs.github.io/ktjs-gridstack/api/)，由 Dokka 从已发布模块生成。
