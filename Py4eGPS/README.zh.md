[English](README.md) | [简体中文](README.zh.md)

# eGPS4Py

`eGPS4Py` 是 eGPS 的 Python 封装。现在推荐的运行模型是“正式安装版 eGPS + 安装包自带 `dependency-egps` 和 `jre`”。源码树布局仍然支持，但主要面向开发调试，不是普通用户的默认场景。

当前 wrapper 重点提供三类能力：

- 启动 eGPS desktop
- 打开 `Modern Tree View`
- 打开 `Pathway Family Browser`

同时保留了树节点提取这条 Java bridge 能力。

## 环境要求

- Python `>= 3.10`
- 一个可用的 eGPS 安装目录，例如 `C:/path/to/eGPS_v2.1_windows_x64_selfTest`
- 安装目录里应包含：
  - `dependency-egps/`
  - `eGPS2.args`
  - `jre/bin/server/jvm.dll`
- Python 依赖：
  - `jpype1`
  - `pandas`
  - `openpyxl`

## 本地安装 eGPS4Py

在当前仓库中执行：

```bash
cd Py4eGPS
python -m pip install -e .
```

这条 editable install 命令已经在当前工作区实测通过。

## 运行时模型

`configure_runtime(repo_root=...)` 目前接受三种路径：

- 正式安装版 eGPS 根目录，例如 `C:/path/to/eGPS_v2.1_windows_x64_selfTest`
- 上述目录里的 `dependency-egps` 子目录
- 源码树根目录，仅供开发调试使用

当 `repo_root` 指向安装版 eGPS 时：

- JVM 参数从 `eGPS2.args` 读取
- classpath 从 `dependency-egps/*.jar` 组装
- 默认优先使用安装包自带的 `jre/bin/server/jvm.dll`

当 `repo_root` 指向源码树时：

- JVM 参数从 `egps-shell/eGPS.args` 读取
- classpath 使用两个 `out/production/...` 目录加上两个 `dependency-egps` 目录中的 jar

## 首次配置

推荐显式配置：

```python
from eGPS4Py import configure_runtime

configure_runtime(
    repo_root="C:/path/to/eGPS_v2.1_windows_x64_selfTest",
)
```

也可以直接传安装版的 `dependency-egps` 目录：

```python
configure_runtime(
    repo_root="C:/path/to/eGPS_v2.1_windows_x64_selfTest/dependency-egps",
)
```

如果是安装版路径，并且没有显式传 `jvm_path`，wrapper 会自动使用：

```text
<install-root>/jre/bin/server/jvm.dll
```

如果用户还没有配置过运行时，并且当前会话是交互式的，那么第一次调用需要 JVM 的函数时，`eGPS4Py` 会弹出目录选择，让用户指定 eGPS 安装路径，并把结果持久化到：

```text
~/.eGPS4Py/runtime_config.json
```

如果你想强制重新选择路径，删掉这个文件即可。

注意：非交互脚本不要依赖弹窗。批处理脚本、定时任务、无头环境里都应该先显式调用 `configure_runtime(...)`。

## 公开 API

主要公开入口如下：

```python
from eGPS4Py import (
    configure_runtime,
    launch_desktop,
    open_modern_tree_view,
    open_modern_tree_view_from_config,
    open_pathway_family_browser,
    open_pathway_family_browser_from_config,
)
```

树工具入口保留在：

```python
from eGPS4Py.phylo import evoltree
```

## 快速开始

```python
from eGPS4Py import configure_runtime, launch_desktop

configure_runtime(
    repo_root="C:/path/to/eGPS_v2.1_windows_x64_selfTest",
)

hello = launch_desktop()
print(str(hello))
```

正常情况下会拿到类似这样的欢迎信息：

```text
Hello this is eGPS desktop, version: Version: 2.1.97
```

## Modern Tree View

`open_modern_tree_view(...)` 支持两种树输入：

- `tree_path`：已有 Newick 文件路径
- `newick_text`：直接传 Newick 字符串

这两个参数必须二选一，不能都传，也不能都不传。

其他常用参数包括：

- `layout`
- `leaf_label`
- `title`
- `reverse_axis`
- `blank_space`
- `node_visual_config_path`

示例：

```python
from eGPS4Py import configure_runtime, open_modern_tree_view

configure_runtime(
    repo_root="C:/path/to/eGPS_v2.1_windows_x64_selfTest",
)

open_modern_tree_view(
    newick_text="(Human:6.5,Chimp:6.5,Gorilla:8.9);",
    layout="CIRCULAR",
    leaf_label=True,
    title="Great apes",
    reverse_axis=False,
    blank_space=(20, 40, 80, 40),
)
```

当使用 `newick_text` 时，wrapper 会自动落一个临时 `.nwk` 文件再交给 Java 侧处理。

如果你已经自己准备好了 VOICE 配置文件，可以直接调用：

```python
open_modern_tree_view_from_config("C:/path/to/modern_tree.voice")
```

## Pathway Family Browser

`open_pathway_family_browser(...)` 支持以下输入：

- `tree_path` 或 `newick_text`
- `component_counts`
- `species_info`
- `species_traits`
- `gallery_paths`
- `layout`
- `leaf_label`
- `title`
- `reverse_axis`
- `blank_space`
- `node_visual_config_path`

输入规则如下：

- `component_counts`、`species_info`、`species_traits` 可以是文件路径，也可以是 `pandas.DataFrame`
- 如果传 `DataFrame`，必须包含 `Name` 列
- `gallery_paths` 必须是真实文件路径，不能传内存对象
- 某个表格参数如果传 `None`，生成的 VOICE 配置里会把该字段写成 `False`

示例：

```python
import pandas as pd

from eGPS4Py import configure_runtime, open_pathway_family_browser

configure_runtime(
    repo_root="C:/path/to/eGPS_v2.1_windows_x64_selfTest",
)

component_counts = pd.DataFrame({
    "Name": ["Human", "Chimp"],
    "WNT3A": [2, 1],
})

species_info = pd.DataFrame({
    "Name": ["Human", "Chimp"],
    "Clade": ["Hominini", "Hominini"],
})

species_traits = pd.DataFrame({
    "Name": ["Human", "Chimp"],
    "Habitat": ["Mixed", "Forest"],
})

open_pathway_family_browser(
    tree_path="C:/path/to/species_tree.nwk",
    component_counts=component_counts,
    species_info=species_info,
    species_traits=species_traits,
    gallery_paths=[
        "C:/path/to/wnt_pathway.pptx",
    ],
    layout="RECTANGULAR",
    leaf_label=True,
    title="WNT pathway family",
)
```

如果已经有现成的 VOICE 配置文件，可以直接：

```python
open_pathway_family_browser_from_config("C:/path/to/pathway_browser.voice")
```

## 树工具 Bridge

当前树节点提取入口为：

```python
from eGPS4Py.phylo import evoltree

names = evoltree.get_node_names(
    "C:/path/to/species_tree.nwk",
    target_htu=None,
    get_otu=True,
    get_htu=False,
)
```

这里底层调用的是当前 Java bridge：

```text
api.rpython.API4R.extractNodeNames(...)
```

## 运行时注意事项

- GUI 是嵌在当前 Python 进程里的。如果脚本马上退出，窗口也可能马上消失。
- 做 smoke test 时，建议在打开 GUI 后 `sleep` 几秒，留出观察时间。
- `open_modern_tree_view(...)` 和 `open_pathway_family_browser(...)` 的目的就是触发 Java GUI，不会返回复杂的 Python 对象。
- `launch_desktop()` 返回的是 Java 字符串，打印时建议包一层 `str(...)`。

一个最小 smoke 模式如下：

```python
import time

from eGPS4Py import configure_runtime, launch_desktop

configure_runtime(
    repo_root="C:/path/to/eGPS_v2.1_windows_x64_selfTest",
)

print(str(launch_desktop()))
time.sleep(8)
```

## 排错

### 看不到 GUI

- 先确认 `repo_root` 指向的是安装根目录或其 `dependency-egps` 子目录
- 确认安装目录里确实有 `eGPS2.args`、`dependency-egps`、`jre/bin/server/jvm.dll`
- 确认脚本在打开窗口后没有立刻退出

### 为什么会突然弹路径选择

- 说明当前没有已持久化的运行时配置，并且你也没有显式传 `repo_root`
- 自动化脚本里不要依赖它，始终先调用 `configure_runtime(...)`

### Pathway Family Browser 的 DataFrame 输入报错

- 检查每个 `DataFrame` 是否都有 `Name` 列
- 检查 `gallery_paths` 是否都是真实文件

### 想重新指定 eGPS 安装目录

- 删除 `~/.eGPS4Py/runtime_config.json`
- 或者直接再次调用 `configure_runtime(...)`

## 验证

单元测试：

```bash
cd Py4eGPS
python -m unittest tests.test_runtime_and_gui
```

本地 editable install 也已验证通过：

```bash
python -m pip install -e .
```
