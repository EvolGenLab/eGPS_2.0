[English README](README.md)

# egps-module-dev-evo

`egps-module-dev-evo` 是一个`教学型仓库`，用来展示同一个`肽/蛋白性质计算器`如何在 eGPS 生态里逐步演进成四种实现形态。

我们也紧跟AI发展的时代潮流：新增开发者使用的skills，这在Windows上用codex开发。但是Skills在ClaudeCode, OpenCode中是通用的。

这个仓库不是放四个互不相关的 demo，而是固定同一个生物学业务场景，只改变集成方式：

- `v1_independent_bio_module`：独立运行的 Java 25 CLI + Swing 程序
- `v2_adjusted_adapted_to_eGPS`：基于 `IModuleLoader` + `ModuleFace` 的原生 eGPS 模块
- `v3_using_voice_run_module`：基于 `TabModuleFaceOfVoice` 的 VOICE 模块
- `v4_modify_module_toplugin`：带 `eGPS2.plugin.properties` 的 eGPS 插件模块



## 生物学应用场景

肽和蛋白质序列是生物信息学中最常见的输入之一。研究者经常需要在进一步分析前，快速了解一条序列的基本性质，例如估算分子量，或判断它整体偏向亲水还是疏水。

本仓库选择一个足够小、但具有真实科研用途的计算任务作为四个阶段的共同业务核心：输入一条由 20 种标准氨基酸组成的肽或蛋白质序列，计算以下性质：

- 分子量（`Molecular Weight`）：根据残基组成估算序列的分子量，并以 kDa 输出。
- GRAVY 疏水性（`GRAVY`）：根据 Kyte-Doolittle 疏水性指数计算序列的平均疏水性。

程序会自动去除输入两端和内部的空白并统一转换为大写，同时拒绝非标准氨基酸字符。这样的输入规则让同一套业务逻辑可以被命令行、Swing 面板、VOICE 参数界面和插件入口重复使用，而不依赖某一种界面。

这个例子不试图替代完整的蛋白质分析流程。它的教学重点是展示：一个明确的生物学问题如何先成为独立工具，再接入 eGPS，最后通过 VOICE 和插件机制进入可复用的桌面平台。





## 目录说明

### `v1_independent_bio_module`

这是基线版本，不依赖 eGPS 宿主。

- 支持命令行运行
- 支持 Swing 图形界面运行
- 自带基于 `main` 的验证入口

具体命令见 [v1_independent_bio_module/README.md](v1_independent_bio_module/README.md)。

### `v2_adjusted_adapted_to_eGPS`

这是把同一业务逻辑改造成原生 eGPS 模块之后的实现。

- 保持与 `v1` 一致的计算逻辑
- 集成方式改为 `IModuleLoader` + `ModuleFace`
- 目录内提供本地 PowerShell 编译与测试脚本

具体说明见 [v2_adjusted_adapted_to_eGPS/README.md](v2_adjusted_adapted_to_eGPS/README.md)。

### `v3_using_voice_run_module`

这是把同一业务逻辑改造成 VOICE 模块之后的实现。

- 保持与 `v1` 一致的计算逻辑
- 当前仓库把它实现为完整模块形态的 `TabModuleFaceOfVoice` 示例
- eGPS 里另外还有 `DockableTabModuleFaceOfVoice` 和 `AbstractGuiBaseVoiceFeaturedPanel` 两种常见 VOICE 形态
- 输入与运行方式改为 VOICE 参数驱动
- 目录内提供本地 PowerShell 编译与测试脚本

具体说明见 [v3_using_voice_run_module/README.md](v3_using_voice_run_module/README.md)。

### `v4_modify_module_toplugin`

这是把 `v3` 的 VOICE 计算器改装为插件的具体示例，保持相同业务逻辑。

- 部署方式改为当前用户的 `~/.egps2/config/plugin` 目录
- JAR 根目录包含 `eGPS2.plugin.properties`
- 配套 skill 同时介绍独立程序、内置模块和 VOICE 模块的插件化路径

参考 [egps-shell 模块与插件教程](../egps-shell/manuals/module_plugin_course/README_zh.md)。

具体说明见 [v4_modify_module_toplugin/README.md](v4_modify_module_toplugin/README.md)。

## 本地依赖假设

`v2` 直接依赖当前仓库根目录的 `dependency-egps` 编译和打包；该目录需要包含调试启动时使用的宿主运行期 JAR。

`v3` 通过 `../egps-shell/out/production/egps-shell` 和 `../egps-shell/dependency-egps` 完成编译期引用，并默认把产物放到本仓库的 `dependency-egps` 做 built-in 测试。IDEA 输出名称与源码仓库名称一致，均为 `egps-shell`。

`v4` 使用相同的同级 `egps-shell` 编译布局，默认安装到 `$HOME/.egps2/config/plugin`。宿主按 Java 的 `user.home` 解析目录；两者不一致时，通过 `-PluginInstallDir` 显式指定。

三个平台均使用原生 JDK 25。Windows 使用 PowerShell 7.3 或更高版本（`pwsh`），不支持 Windows PowerShell 5.1；Linux/macOS 使用 `bash build.sh`，无需安装 PowerShell。先准备匹配的宿主编译输出与依赖 JAR；新克隆不包含被忽略的宿主依赖。参见 [宿主构建说明](../egps-shell/README_zh.md)和[基础库说明](../egps-base/README_zh.md)。内置部署还要求本仓库 `dependency-egps` 中的运行期 JAR 与编译期匹配。

Linux/macOS 在 Bash 或 Zsh 中调用 `bash build.sh`，兼容 macOS 自带的 Bash 3.2。WSL 使用 Bash 入口和 Linux Java。脚本使用对应平台的 Java 类路径分隔符。GUI 验证需要图形桌面；`.bat` 仅保留为 Windows 的可选便捷入口，下面的 Java 启动命令适用于三个平台。

Java 命令失败时脚本会终止。替换旧编译输出和 JAR 前，会将其移动到 `output/build-backups`，并在 `AGENTS.md` 中记录移动。

## 快速开始

### Linux / macOS（Bash 或 Zsh）

在仓库根目录运行：

```bash
bash build.sh v1 compile
for stage in v1 v2 v3 v4; do bash build.sh "$stage" test; done
bash build.sh v2 verify
bash build.sh v3 verify
plugin_check_dir=$(mktemp -d)
bash build.sh v4 verify --plugin-install-dir "$plugin_check_dir"
java -cp "dependency-egps/*" "@eGPS2.args" egps2.Launcher4Dev
```

`compile` 编译该阶段全部源码；`test` 还运行现有检查（v1 包含 CLI 和无头渲染）；`package` 编译运行类并部署 JAR；`verify` 还检查 JAR 内容。v1 仅提供 `compile` 和 `test`。v3/v4 支持 `--jar-name NAME`，v4 支持 `--plugin-install-dir DIR`。给真实宿主用户安装时运行 `bash build.sh v4 package`，默认目标为 `$HOME/.egps2/config/plugin`。`verify` 会写入产物，v4 还会安装副本。以下为 Windows 命令。

### 运行独立基线版本

直接参考 [v1_independent_bio_module/README.md](v1_independent_bio_module/README.md) 中的命令。

### 编译并测试 `v2`

```powershell
pwsh ./v2_adjusted_adapted_to_eGPS/compile.ps1
pwsh ./v2_adjusted_adapted_to_eGPS/run_tests.ps1
```

### 打包并调试启动 `v2`

```powershell
pwsh ./v2_adjusted_adapted_to_eGPS/package.ps1
java -cp "dependency-egps/*" "@eGPS2.args" egps2.Launcher4Dev
```

这会生成 `dependency-egps/my_tutorial_v2.jar`，启动器通过类路径扫描发现模块。发现不等于自动打开；新发现的模块需要在模块管理器中启用，或通过加载器类名显式启动。

### 编译并测试 `v3`

```powershell
pwsh ./v3_using_voice_run_module/compile.ps1
pwsh ./v3_using_voice_run_module/run_tests.ps1
```

### 打包 `v3`

```powershell
pwsh ./v3_using_voice_run_module/package.ps1
```

默认会生成 `dependency-egps/my_tutorial_v3.jar`，也可以通过 `-JarName` 自定义名称。

### 编译并测试 `v4`

```powershell
pwsh ./v4_modify_module_toplugin/compile.ps1
pwsh ./v4_modify_module_toplugin/run_tests.ps1
```

### 打包并安装 `v4`

```powershell
pwsh ./v4_modify_module_toplugin/package.ps1
```

默认会生成 `v4_modify_module_toplugin/dist/my_tutorial_v4_plugin.jar`，并复制到 `$HOME/.egps2/config/plugin`。

隔离验证时，`package.ps1` 和 `verify_package.ps1` 均可传入 `-PluginInstallDir`。验证脚本会重新打包、安装，并检查 JAR 内容及安装副本的哈希，不是只读检查。

## 历史开发记录

以下记录来自教程最初开发过程。GUI 启动、已安装文件和打包产物属于历史观察，不代表新克隆或当前宿主已经通过验证。当前验证应重新运行上述命令；下列 Windows 用户路径仅标识原开发机器。

- 已建立根目录中英文双 README，顶部可互相跳转。
- 已确认 `v1` 仍然保持独立运行形态，并实际启动过 standalone GUI。
- 已完成 `v2` 的 builtin 改装，打包产物名称为 `dependency-egps/my_tutorial_v2.jar`。
- 已用当前仓库的 `start_debug_noJRE.bat` 对 `v2` 的 builtin 调试启动流程做过验证。
- 已完成 `v3` 的 VOICE 模块实现，当前教程示例采用 `TabModuleFaceOfVoice` 这一种完整模块形态。
- 已完成 `v3` 的 builtin 打包，打包产物名称为 `dependency-egps/my_tutorial_v3.jar`。
- 已完成 `v4` 的插件化改装，当前示例是把 `v3` 改装为插件，而不是把 `v1` / `v2` 都各做一份插件示例。
- 已完成 `v4` 的插件打包与安装，产物名称为 `v4_modify_module_toplugin/dist/my_tutorial_v4_plugin.jar`，并已复制到 `C:\Users\yudal\.egps2\config\plugin\my_tutorial_v4_plugin.jar`。
- 已生成 4 个通用 skill，分别覆盖 standalone 开发、builtin 改装、VOICE 改装、plugin 打包这四类任务。

当前仓库里的 4 个 skill 名称如下：

- `code-independent-egps-module`
- `adjust-itools-to-builtin-module`
- `adapt-to-voice-module`
- `package-module-as-egps-plugin`

## 四个阶段分别改变了什么

### 保持不变的部分

四个阶段都保留了同一套肽性质计算能力：

- 分子量 (`mw`)
- GRAVY 疏水性 (`gravy`)
- 相同的序列标准化和残基校验规则

### 改变的部分

- `v1`：独立应用，自己负责 CLI 和 Swing 界面
- `v2`：嵌入 eGPS 主框架，提供模块加载器元信息和 `ModuleFace` 面板
- `v3`：改为完整 VOICE 模块示例，使用参数输入、控制台式输出，并可打包到宿主依赖目录
- `v4`：改为插件形式，JAR 根目录带 `eGPS2.plugin.properties`，并安装到用户插件目录

## 现有验证入口

2026-09-07 已使用 Linux 原生 JDK 25 + Bash，以及 Windows JDK 25 + PowerShell 7.6.3，通过阶段测试和 v2/v3/v4 打包校验。两套脚本均通过含空格路径、宿主缺失和编译失败检查；插件安装副本在隔离目录核验。未实测 macOS 和完整宿主 GUI 加载；Bash 入口避免使用 macOS Bash 3.2 之后才支持的特性。

各阶段验证入口覆盖以下内容；存在验证代码不代表它们已在当前环境通过：

- 算法正确性
- 模块元信息绑定
- 模块执行流程
- `v2` 面板的无头渲染
- `v3` 的 VOICE 参数注册、示例文本、执行与 JAR 打包校验
- `v4` 的插件打包、插件入口配置、安装与 JAR 内容校验

从仓库根目录运行 `bash src/test/BuildScriptsTest.sh`（Linux/macOS）或 `pwsh ./src/test/BuildScriptsTest.ps1`（Windows），检查含空格路径的编译、宿主缺失诊断和编译器失败传播。PowerShell 检查还会在临时目录运行独立程序的算法、CLI 和无头渲染检查，其失败场景会打印预期的编译错误；通过时最后显示 `Build script checks passed`。临时文件保留，位置记录在 `AGENTS.md`。
