# 更好的竹子和甘蔗收割 — NeoForge 26.4.1

Minecraft **26.4.1** · NeoForge 版本的完整源码。

功能说明、快捷键、配置文件、许可与作者信息见
[仓库主页 README](../../blob/main/README.md)。

## 依赖

- NeoForge **26.4.1.3-beta**（无需 Fabric API，也无需 ModMenu）

## 构建

需要 **JDK 25**（Gradle 通过 `JAVA_HOME` 或 `-Dorg.gradle.java.home` 指定）。

```bash
# Windows
gradlew.bat build
# Linux / macOS
./gradlew build
```

产物在 `build/libs/betterbamboocane-neoforge-26.4.1-0.1.0.jar`。

构建使用 [ModDevGradle](https://github.com/neoforged/ModDevGradle)
（`net.neoforged.moddev`）；首次构建会从 NeoForged 官方 Maven 拉取依赖。

## 与 Fabric 分支的实现差异

- 破坏拦截走 NeoForge 事件总线（`net.neoforged.neoforge.event.level.BlockEvent.BreakEvent`），成功破坏用
  `BlockDropsEvent` 作等价信号清空连续计数，另有 120 秒时间窗兜底。
- 快捷键通过 `RegisterKeyMappingsEvent` 注册，客户端 tick 用 `ClientTickEvent.Post`。
- 没有 ModMenu 集成，设置界面只通过快捷键（默认 **O**）打开。
- 元数据为 `src/main/templates/META-INF/neoforge.mods.toml`（构建期展开）。

## 许可

MIT License，见 [LICENSE](LICENSE)。

## 作者

黑山大叔 · https://space.bilibili.com/19428259 · https://github.com/heiheids

---

## English

Full source of the NeoForge build for Minecraft **26.4.1**.

Requirements: NeoForge 26.4.1.3-beta (no Fabric API, no ModMenu), JDK 25.
Build with `gradlew build`; the jar is written to
`build/libs/betterbamboocane-neoforge-26.4.1-0.1.0.jar`.

Block breaking is intercepted through the NeoForge event bus (`net.neoforged.neoforge.event.level.BlockEvent.BreakEvent`),
hotkeys are registered via `RegisterKeyMappingsEvent`, and the settings screen is
opened with the hotkey only (default **O**).

Licensed under MIT.
