# eGPS 2（eGPS v2）模块与构建集合

[English README](README.md)

本仓库汇集 eGPS 2（eGPS v2）平台的核心框架、内置功能模块及其构建资源，用于维护和组装桌面版发布包。eGPS（*The evolutionary Genotype Phenotype System Biology*）是面向生物信息学分析与可视化的模块化桌面软件平台。

对于普通使用者，建议直接从 [eGPS v2 Releases](https://github.com/EvolGenLab/eGPS_2.0/releases/latest) 下载已打包的发行版本；解压后即可通过启动器运行，无需了解本仓库的内部模块或手动构建过程。

这是一个多模块软件的主体框架。围绕这一框架，我们重构了 eGPS 1 的主要架构，致力于将其打造为插件化的多模块软件。


## eGPS2 是什么？

**eGPS（The evolutionary Genotype Phenotype System Biology）** 是一个模块化的生物信息学软件平台。

本仓库/目录将 eGPS2 的核心框架与多个应用/工具模块进行汇总，用于发布一个对非技术用户更友好的 **最终可用软件包**。

我们已经于2019年发表了 eGPS v1 版本，具体见 http://www.egps-software.net/

## 给不熟悉命令行的用户（推荐）

- 从项目的 Release 页面下载最新的打包版本。
- 解压到任意目录。
- 双击发布包内的启动程序启动 eGPS2。

说明：

- 部分发布包自带 Java 运行环境。如果选择不含 Java 运行环境的 no-JRE 版本，需要自行安装符合该发布版本要求的 Java 运行环境。

## 项目组成

eGPS 2 的核心由以下两个模块构成：

- `egps-base`：基础工具库与通用基础设施。
- `egps-shell`：桌面图形界面主框架，负责承载和管理功能模块。

![egps-shell 界面截图](egps-shell/snapshot/ScreenShot_2025-12-13_171628_725.png)

`egps-shell` 是完全开源的软件产品，提供承载 eGPS 桌面功能模块的 GUI 主框架。参考文档与开发教程分别位于 `docs/` 与 `manuals/`。

发行包中包含的内置模块如下：

| 模块 | 说明 | 构建产物 |
| --- | --- | --- |
| `egps-SeqTools` | 生物序列分析工具与工作流 | `egps-SeqTools-0.0.1.jar` |
| `egps-sanky-venn` | Sankey 图与 Venn 图模块 | `egps-sanky-venn-0.0.1.jar` |
| `egps-heatmap` | 热图模块 | `egps-heatmap-0.0.1.jar` |
| `egps-chorddiagram` | 弦图模块 | `egps-chorddiagram-0.0.1.jar` |

此外，仓库还包含两个可独立安装的示例扩展，它们不属于 eGPS v2 的默认发行包：

| 模块 | 说明 | 构建产物 |
| --- | --- | --- |
| `egps-pathway.evol.browser` | Pathway Evolution Browser；亦可作为应用模块开发示例 | `egps-pathway.browser-0.0.1.jar` |
| `egps-mutationPre` | 基因组突变展示模块，依赖 `egps-pathway.evol.browser` | `egps-mutationPre-0.0.1.jar` |

它们的依赖关系如下（**虚线框内即 eGPS v2 发布包自带的内容**；实线箭头由基础模块指向依赖它的上层模块）：

```mermaid
graph TD
  subgraph bundle["eGPS v2（发布包自带）"]
    base[egps-base] --> shell["egps-shell（GUI主框架）"]
    shell --> seq[egps-SeqTools]
    shell --> sankyvenn[egps-sanky-venn]
    shell --> heat[egps-heatmap]
    shell --> chord[egps-chorddiagram]
  end
  shell -.->|独立插件| pe[egps-pathway.evol.browser]
  pe -.->|独立插件| mut[egps-mutationPre]
  style bundle fill:#f8f8f8,stroke:#999,stroke-dasharray:6 4
```

此外还有两个**独立插件**——它们**不属于** eGPS v2 发布包，可作为可选扩展另行安装（图中位于虚线框外，以虚线箭头表示）：

- `egps-pathway.evol.browser`：应用模块（Pathway Evolution Browser），其他应用模块的模板
- `egps-mutationPre`：基因组突变展示（依赖于 egps-pathway.evol.browser）

当然您也可以在 `egps-pathway.evol.browser` 这些上层的模块基础上进行项目开发，因为eGPS2的所有功能模块都是开源的。

这里展示在此处，是作为一个示例，表示eGPS有作为框架的能力。

`egps-wechat_publish` 用于维护微信公众号发布内容，不参与软件运行时的模块依赖。

## 构建与运行

### 一般软件编译的过程简介

这里有必要简要介绍一般编程语言生成软件的过程。

- Python 和 R 等流行的软件通常使用解释型语言开发。你能看到的文本文件或脚本，本身就可以作为软件运行。
- 但大部分主流软件使用编译型语言开发：程序需要先编译为多个中间文件，最终再生成可执行文件。

- Rust、Go 和 C/C++ 等语言通常需要经历较为复杂的构建步骤，这里不再赘述。
- Java 是一种混合型编程语言：它先将源代码编译为 `.class` 格式的字节码，而该字节码可跨平台运行。
- 打包后的 `.jar` 文件中包含 `.class` 文件。



### `egps-base`

`egps-base` 是底层 Maven 项目，不依赖其他 eGPS JAR。完成 Maven 构建后，可直接运行其相应入口类。该模块通过 `build_jar_and_remove.sh` 生成 JAR 文件。

### `egps-shell`

`egps-shell` 是 GUI 主框架，为普通 Java 工程而非 Maven 项目。可使用 IntelliJ IDEA、Eclipse 或 VS Code 导入、编译和运行。其 `dependency-egps` 目录包含编译和运行所需的 eGPS 依赖，其中包括 `egps-base`。

### 上层功能模块

其余功能模块同样为普通 Java 工程。开发或构建时，应将所依赖的 JAR 文件置于相应的依赖目录中，并运行模块内提供的 `build_jar_and_move.sh` 脚本生成构建产物。

Java 源代码会先被编译为跨平台的 `.class` 字节码，再被打包为 `.jar` 文件；发布和部署通常使用后者。

## 模块发现与部署

eGPS 2 将用户级配置和扩展信息保存在用户目录下的 `~/.egps2/config`。其中，`egps2.loading.module.config.txt` 用于记录模块加载配置，`plugin` 目录用于存放插件。

符合模块规范的 JAR 文件会在应用启动时被发现并加载。内置模块通常随软件安装目录中的 `dependency-egps` 一同提供；独立扩展则可按模块规范部署到插件位置。两者在代码层面没有本质差异，主要区别在于界面入口：

- 插件显示在 **Plug-in** 菜单中。
- 内置模块显示在 **iTools** 菜单中，并可由 Module Gallery 识别。

![eGPS 2 模块配置示意](https://yudalang.top/imgs/2026/09/5cc5dcd8f2b86e24e594188c3c88fbf7.png)

`egps2.loading.module.config.txt` 是模块加载配置文件。

**plugin** 是插件的存放位置。

将符合模块定义的 JAR 文件放置在此处后，软件启动时会显示相应模块。

## 内置模块



![内置模块的地方](https://yudalang.top/imgs/2026/09/7653f2ce973b6b4fabd0b40801ab9875.png)

如果将符合定义的 JAR 文件放置在软件所在目录的 `dependency-egps` 中，即可将其作为内置模块使用。



## 内置模块和插件的区别

两者在代码层面本质上没有差别，但显示位置有所区别：插件显示在 **Plug-in** 菜单中；模块显示在 **iTools** 中。

Module Gallery 可以检测到这些内置模块。

![图示区别](https://yudalang.top/imgs/2026/09/7653f2ce973b6b4fabd0b40801ab9875.png)







## 开发扩展（模块和插件）

请参阅 [egps-module-dev-evo](egps-module-dev-evo) 中的开发说明，以了解不同层级模块和插件的创建、适配与部署流程。开发时可按实际需求选用以下能力：

- 基于 `egps-shell` 的 VOICE 框架开发桌面模块；
- 复用 `egps-base` 提供的通用算法和基础类；
- 通过配置文件或额外 JAR 引入第三方依赖；
- 调用已安装的 R、Python 或其他外部程序，并由脚本完成集成。

其中详细介绍了不同层级模块或插件的具体开发方式。我们还提供了一些适用于当前大语言模型 AI Agent 的 skills。



各项目源码均开放，可在相应的 GitHub 仓库中查看，相关入口见下方文档链接。

你可以将项目导入 IntelliJ IDEA、Eclipse 或 VS Code；我们默认使用 IntelliJ IDEA 开发。免安装发布包中已提供 `egps-shell` 对应的 JAR 文件，开发时请按项目说明添加编译依赖。



### 最重要的问题

当前的 `eGPS 2` 有哪些可复用的组件，可以帮助我更好地开发？否则，我直接编写 R 或 Python 包不就可以了吗？又该如何将开发成果放到这里面呢？

回答：首先，可以采用相对独立的开发方式。第二，可以使用我们的 `VOICE` 开发框架。第三，`egps-base` 中提供了一些算法，也可以继承或复用其中的类。

第四，可以通过配置文件依赖其他 JAR 库。

但是，如果使用的是外部软件，例如 R 包或 Python 包，也可以直接进行外部调用，即直接调用 bash/zsh 或 PowerShell 脚本。当然，前提是计算机中已经安装了这些软件；满足此前提后，即可将其直接打包集成。

## 相关文档

- [eGPS v2 发行包下载](https://github.com/EvolGenLab/eGPS_2.0/releases)
- [eGPS 平台参考文档](https://github.com/EvolGenLab/eGPS_2.0/blob/main/egps-shell/docs/README_TableOfContents.md)
- [模块与插件开发教程](https://github.com/EvolGenLab/eGPS_2.0/blob/main/egps-shell/manuals/module_plugin_course/README.md)
- [模块与插件开发沉浸式教学](https://github.com/EvolGenLab/eGPS_2.0/tree/main/egps-module-dev-evo)
- [eGPS v2 中文用户手册（语雀）](https://www.yuque.com/yudalang3/egpsdoc)

## 许可证

请参阅 [LICENSE](LICENSE) 及相关模块目录中的 `LICENSE` 文件。
