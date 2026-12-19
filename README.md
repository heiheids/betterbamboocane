# 更好的竹子和甘蔗收割 — Fabric 26.4.1

Minecraft **26.4.1** · Fabric 版本的完整源码。

功能说明、快捷键、配置文件、许可与作者信息见
[仓库主页 README](../../blob/main/README.md)。

## 依赖

- Fabric Loader **0.20.1+**
- Fabric API **0.170.0+26.4.1**
- ModMenu（可选）：装了之后「模组」列表里会多一个设置齿轮按钮

## 构建

需要 **JDK 25**（Gradle 通过 `JAVA_HOME` 或 `-Dorg.gradle.java.home` 指定）。

```bash
# Windows
gradlew.bat build
# Linux / macOS
./gradlew build
```

产物在 `build/libs/betterbamboocane-fabric-26.4.1-0.1.0.jar`。

> 若构建时提示找不到 ModMenu 类：本仓库不分发第三方 jar，
> 请自行下载 `modmenu-21.0.0.jar` 放到 `libs/` 目录后重新构建
> （它仅用于编译期的「设置按钮」集成，运行时不依赖）。

## 版本与映射说明

- Minecraft 26.x 起游戏本体不再混淆，因此本工程使用恒等映射
  `mappings/identity.tiny`，源码中直接使用 `net.minecraft.*` 官方类名。
- Loom 1.20.1 + Gradle 9.9.x（fabric-api 0.170.0 要求 Loom 1.20.1；loom 1.18.x 解析 26.4 的 LWJGL 版本号会抛 NumberFormatException）。

## 目录结构

```
src/main/java/com/heishan/betterbamboocane/
  BetterBambooSugarcane.java        公共入口
  config/                           配置模型与读写
  core/PlantRules.java              「最底一格」判定
  mixin/                            碰撞注入
  protection/                       甘蔗保护与连续拦截提示
  client/                           快捷键、设置界面、ModMenu 集成
src/main/resources/
  fabric.mod.json  mixins 配置  语言文件（中/英）  图标
```

## 许可

MIT License，见 [LICENSE](LICENSE)。

## 作者

黑山大叔 · https://space.bilibili.com/19428259 · https://github.com/heiheids

---

## English

Full source of the Fabric build for Minecraft **26.4.1**.

Requirements: Fabric Loader 0.20.1+, Fabric API 0.170.0+26.4.1, JDK 25
(ModMenu optional). Build with `gradlew build`; the jar is written to
`build/libs/betterbamboocane-fabric-26.4.1-0.1.0.jar`.

Third-party jars are not redistributed: place `modmenu-21.0.0.jar`
into `libs/` if you want the compile-time ModMenu integration.

Licensed under MIT.
