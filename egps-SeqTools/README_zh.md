# egps-SeqTools（SeqTools）

本仓库是 eGPS2 的扩展模块集合，主要面向生物序列分析相关工具与工作流面板（SeqTools）。

- English README: `README.md`

---

## 项目定位

- 本项目是 eGPS2 桌面软件（Swing）的扩展模块集合。源码位于 `src/`，依赖 JAR 位于 `dependency-egps/`。
- 当前仓库共有 **34 个对外功能模块入口**，按实现 `IModuleLoader` 的模块统计，不包含内部子面板。
- 下表列出全部模块入口、对应源码位置和简介。

### 功能模块总览

| # | 模块名称 | 入口类 | 简介 |
|---:|---|---|---|
| 1 | `Analyse homogeneous with species tree` | `src/module/analysehomogene/IndependentModuleLoader.java` | 基于物种树信息并结合简约原则推断同源基因。 |
| 2 | `Back mutation presenter` | `src/module/backmutpres/IndependentModuleLoader.java` | 回突变结果的文本可视化。 |
| 3 | `Batch Peptides Operator` | `src/module/batchpepo/IndependentModuleLoader.java` | 多条肽序列的批量处理流水线工具。 |
| 4 | `Bed merger` | `src/module/bedmerger/IndependentModuleLoader.java` | 按记录坐标合并 BED 文件。 |
| 5 | `Batch Ensembl annotation downloader` | `src/module/benchensdownloader/IndependentModuleLoader.java` | 批量下载 Ensembl 注释文件，例如 CDS、protein 和 GFF3。 |
| 6 | `Direct sequence mapping` | `src/module/brutemapping/IndependentModuleLoader.java` | 使用 KMP 算法将短序列映射到基因组。 |
| 7 | `Correlation visualization for WNT` | `src/module/correlation4wnt/ModuleLoader.java` | Wnt 通路相关性可视化。 |
| 8 | `Datetime calculator` | `src/module/datetimecalculator/IndependentModuleLoader.java` | 基于字符串条目快速生成日期时间。 |
| 9 | `Fasta dumper` | `src/module/fastadumper/IndependentModuleLoader.java` | 快速导出 FASTA 内容，支持去除 gap、重命名和子串截取。 |
| 10 | `Fasta Tools` | `src/module/fastatools/IndependentModuleLoader.java` | 一组 FASTA 文件处理工具。 |
| 11 | `GEO Supplementary File Processor` | `src/module/geoprocessor/IndependentModuleLoader.java` | 便捷处理 GEO 数据库的补充文件。 |
| 12 | `GFF3 operator` | `src/module/gff3opr/IndependentModuleLoader.java` | 快速提取 GFF 格式文件中的信息。 |
| 13 | `Quick histogram` | `src/module/histogram/IndependentModuleLoader.java` | 根据数据序列快速绘制直方图。 |
| 14 | `Homologous gene identification` | `src/module/homoidentify/IndependentModuleLoader.java` | 结合 BLAST 和 HMMER 识别同源基因。 |
| 15 | `Line break eliminator` | `src/module/linebEliminator/IndependentModuleLoader.java` | 快速去除段落中的冗余换行。 |
| 16 | `Local blast wrapper` | `src/module/localblast/gui/IndependentModuleLoader.java` | 本地 BLAST 运行与结果处理封装界面。 |
| 17 | `MA plot` | `src/module/maplot/IndependentModuleLoader.java` | 便捷绘制 MA 图。 |
| 18 | `Multi-seqs struct view` | `src/module/multiseqview/IndependentModuleLoader.java` | 面向多序列的结构可视化工具，可展示结构域和 motif。 |
| 19 | `Extract text by regex` | `src/module/regexExtract/IndependentModuleLoader.java` | 使用正则表达式提取目标文本。 |
| 20 | `Sequence logo` | `src/module/sequencelogo/IndependentModuleLoader.java` | 便捷绘制序列 logo。 |
| 21 | `Skeleton scatter plot` | `src/module/skeletonscatter/IndependentModuleLoader.java` | 基础骨架散点图，用于展示可视化与计算能力。 |
| 22 | `String set operator` | `src/module/stringsetoperator/IndependentModuleLoader.java` | 便捷进行字符串集合运算。 |
| 23 | `Table-like text curation` | `src/module/tablecuration/IndependentModuleLoader.java` | 对类表格文本文件进行多种整理操作。 |
| 24 | `Table-like text view` | `src/module/tablelikeview/IndependentModuleLoader.java` | 导入 TSV/CSV 后快速查看类表格数据。 |
| 25 | `Theoretical target genes with motif` | `src/module/targetoftf/IndependentModuleLoader.java` | 根据基因组上的结合 motif 理论推断靶基因。 |
| 26 | `Two strings comparator` | `src/module/twostringcomp/IndependentModuleLoader.java` | 比较两条字符串，适用于检查成对比对结果。 |
| 27 | `Bio. sequence operator` | `src/operator/sequences/IndependentModuleLoader.java` | 按行处理单序列的工具集合。 |
| 28 | `Primary Struct Drawer` | `src/primary/struct/display/IndependentModuleLoader.java` | 按结构域绘制蛋白结构。 |
| 29 | `Aligned Protein To CDS` | `src/module/alignedpro2cds/IndependentModuleLoader.java` | 将蛋白比对转换为 CDS 比对。 |
| 30 | `CDS 2Protein translator` | `src/module/cds2prot/IndependentModuleLoader.java` | 将编码序列翻译为蛋白序列。 |
| 31 | `File greper` | `src/module/filegreper/IndependentModuleLoader.java` | 类似 grep，在文件中查找匹配行。 |
| 32 | `Sample counts merger` | `src/module/scountmerger/IndependentModuleLoader.java` | 合并 featureCounts 生成的基因表达计数。 |
| 33 | `Gene symbol to entrezID` | `src/module/symbol2id/IndependentModuleLoader.java` | 将基因符号转换为 Entrez ID。 |
| 34 | `Two table LeftJoin` | `src/module/tableleftjoin/IndependentModuleLoader.java` | 根据参考表查询列值，支持大文件。 |

## 编译与打包

需要 JDK 25、Bash，以及 `dependency-egps/` 中的依赖 JAR（包含 `egps-base` 和 `egps-shell`）。将 `JAVA_HOME` 指向 JDK 根目录，或将 JDK 25 加入 `PATH`。Linux/macOS/WSL 直接运行 Bash 脚本，在 zsh 中也一样，无需 PowerShell。

```bash
bash compile.sh
jar --create --file egps-SeqTools-0.0.1.jar -C out/production/egps-SeqTools .
```

编译时排除 `src/test/`，复制所有非 Java 资源，且仅在编译成功后替换正式输出。旧输出保存在 `out/build-egps-SeqTools.*/backup_egps-SeqTools`。

若要使用当前平台源码重新生成的类，而不是本地平台 JAR：

```bash
bash compile.sh --base-classes /path/to/base/classes --shell-classes /path/to/shell/classes
```

可选的维护者本地脚本 `build_jar_and_move.sh`（Git 忽略，不随仓库提供）打包已有输出，保留本地 `egps-SeqTools-0.0.1.jar`，并备份旧 JAR。不带参数时不部署；显式传入已有目标目录才复制过去。

## 在 eGPS2 中运行

本集合直接使用 `egps-shell` 和 `egps-base` 的 API。JAR 是 classpath 模块集合，不是独立应用，也不是带插件元数据的插件归档。将 JAR 加入宿主 classpath，再在模块管理器中启用发现的模块。

```bash
java @eGPS.args -cp "out/production/egps-SeqTools:dependency-egps/*" egps2.Launcher4Dev
```

JVM 访问参数以当前宿主为准。Windows 多项 classpath 使用 `;`，而非 `:`。Bash 构建脚本面向使用原生 Unix Java 的 Linux/macOS/WSL。

## 目录结构

- `src/`：模块源码和资源。
- `dependency-egps/`：编译与运行依赖 JAR。
- `out/production/egps-SeqTools/`：重新编译的类和资源。
- `egps-SeqTools.iml`：带本地依赖 JAR 目录的 IDEA 模块配置。
