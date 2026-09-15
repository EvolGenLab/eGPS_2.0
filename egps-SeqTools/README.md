# egps-SeqTools (SeqTools)

This repository is an extension module collection for **eGPS2**, focused on biological sequence analysis tools and workflow panels (SeqTools).

- 中文说明请看：`README_zh.md`

---

## Project Positioning

- This project is a collection of eGPS2 desktop modules (Swing). The source code lives under `src/`, and the dependency JARs live under `dependency-egps/`.
- The repository currently exposes **34 public module entry points**, counted by modules that implement `IModuleLoader` and excluding internal subpanels.
- The table below lists every module entry point, its source location, and a short description.

### Module Overview

| # | Module Name | Entry Class | Description |
|---:|---|---|---|
| 1 | `Analyse homogeneous with species tree` | `src/module/analysehomogene/IndependentModuleLoader.java` | Infers homologous genes from species-tree information using the parsimony principle. |
| 2 | `Back mutation presenter` | `src/module/backmutpres/IndependentModuleLoader.java` | Text visualization of back mutations. |
| 3 | `Batch Peptides Operator` | `src/module/batchpepo/IndependentModuleLoader.java` | A pipeline for batch-processing multiple peptide sequences. |
| 4 | `Bed merger` | `src/module/bedmerger/IndependentModuleLoader.java` | Merges BED files according to record coordinates. |
| 5 | `Batch Ensembl annotation downloader` | `src/module/benchensdownloader/IndependentModuleLoader.java` | Bulk-downloads Ensembl annotation files such as CDS, protein, and GFF3. |
| 6 | `Direct sequence mapping` | `src/module/brutemapping/IndependentModuleLoader.java` | Maps short sequences to the genome using the Knuth-Morris-Pratt algorithm. |
| 7 | `Correlation visualization for WNT` | `src/module/correlation4wnt/ModuleLoader.java` | Correlation visualization for the Wnt pathway. |
| 8 | `Datetime calculator` | `src/module/datetimecalculator/IndependentModuleLoader.java` | Quickly generates date/time values from string entries. |
| 9 | `Fasta dumper` | `src/module/fastadumper/IndependentModuleLoader.java` | Quickly exports FASTA content, with support for gap removal, renaming, and substring extraction. |
| 10 | `Fasta Tools` | `src/module/fastatools/IndependentModuleLoader.java` | A collection of FASTA file processing tools. |
| 11 | `GEO Supplementary File Processor` | `src/module/geoprocessor/IndependentModuleLoader.java` | Convenient processing of GEO supplementary files. |
| 12 | `GFF3 operator` | `src/module/gff3opr/IndependentModuleLoader.java` | Quickly extracts information from GFF-formatted files. |
| 13 | `Quick histogram` | `src/module/histogram/IndependentModuleLoader.java` | Quickly draws histograms from data series. |
| 14 | `Homologous gene identification` | `src/module/homoidentify/IndependentModuleLoader.java` | Identifies homologous genes with BLAST and HMMER. |
| 15 | `Line break eliminator` | `src/module/linebEliminator/IndependentModuleLoader.java` | Quickly removes redundant line breaks from a paragraph. |
| 16 | `Local blast wrapper` | `src/module/localblast/gui/IndependentModuleLoader.java` | A wrapper for running local BLAST and processing the results. |
| 17 | `MA plot` | `src/module/maplot/IndependentModuleLoader.java` | A convenient tool for drawing MA plots. |
| 18 | `Multi-seqs struct view` | `src/module/multiseqview/IndependentModuleLoader.java` | A structure-visualization tool for multiple sequences, including domains and motifs. |
| 19 | `Extract text by regex` | `src/module/regexExtract/IndependentModuleLoader.java` | Extracts target text using regular expressions. |
| 20 | `Sequence logo` | `src/module/sequencelogo/IndependentModuleLoader.java` | A convenient tool for drawing sequence logos. |
| 21 | `Skeleton scatter plot` | `src/module/skeletonscatter/IndependentModuleLoader.java` | A basic skeleton scatter plot for demonstrating visualization and computation capabilities. |
| 22 | `String set operator` | `src/module/stringsetoperator/IndependentModuleLoader.java` | Convenient operations on string sets. |
| 23 | `Table-like text curation` | `src/module/tablecuration/IndependentModuleLoader.java` | Multiple tools for curating table-like text files. |
| 24 | `Table-like text view` | `src/module/tablelikeview/IndependentModuleLoader.java` | Quickly view table-like data imported from TSV/CSV files. |
| 25 | `Theoretical target genes with motif` | `src/module/targetoftf/IndependentModuleLoader.java` | Infers theoretical target genes from binding motifs on the genome. |
| 26 | `Two strings comparator` | `src/module/twostringcomp/IndependentModuleLoader.java` | Compares two strings, which is useful for checking pairwise alignment results. |
| 27 | `Bio. sequence operator` | `src/operator/sequences/IndependentModuleLoader.java` | A collection of line-by-line operations for single sequences. |
| 28 | `Primary Struct Drawer` | `src/primary/struct/display/IndependentModuleLoader.java` | Draws protein structures with domain annotations. |
| 29 | `Aligned Protein To CDS` | `src/module/alignedpro2cds/IndependentModuleLoader.java` | Converts protein alignments to CDS alignments. |
| 30 | `CDS 2Protein translator` | `src/module/cds2prot/IndependentModuleLoader.java` | Translates coding sequences into protein sequences. |
| 31 | `File greper` | `src/module/filegreper/IndependentModuleLoader.java` | Finds matching lines in files, similar to grep. |
| 32 | `Sample counts merger` | `src/module/scountmerger/IndependentModuleLoader.java` | Merges gene expression counts produced by featureCounts. |
| 33 | `Gene symbol to entrezID` | `src/module/symbol2id/IndependentModuleLoader.java` | Maps gene symbols to Entrez IDs. |
| 34 | `Two table LeftJoin` | `src/module/tableleftjoin/IndependentModuleLoader.java` | Looks up columns using a reference table, including large files. |

## Build and Package

Requires JDK 25, Bash, and the dependency JARs in `dependency-egps/`, including `egps-base` and `egps-shell`. Set `JAVA_HOME` to your JDK root or put JDK 25 on `PATH`. On Linux/macOS/WSL, run Bash scripts directly, including from zsh; PowerShell is not required.

```bash
bash compile.sh
jar --create --file egps-SeqTools-0.0.1.jar -C out/production/egps-SeqTools .
```

The compiler excludes `src/test/`, copies all non-Java resources, and replaces the production directory only after compilation succeeds. Old output remains in `out/build-egps-SeqTools.*/backup_egps-SeqTools`.

To validate against freshly compiled platform sources instead of local platform JARs:

```bash
bash compile.sh --base-classes /path/to/base/classes --shell-classes /path/to/shell/classes
```

The optional maintainer-only `build_jar_and_move.sh` (Git-ignored) packages existing output, preserves the local `egps-SeqTools-0.0.1.jar`, and backs up old JARs. With no arguments it does not deploy; supply existing destination directories explicitly to copy there.

## Run with eGPS2

This collection directly uses APIs from `egps-shell` and `egps-base`. Its JAR is a classpath module collection, not a standalone application or a plugin archive with plugin metadata. Add the JAR to the host classpath and enable discovered modules in the module manager.

```bash
java @eGPS.args -cp "out/production/egps-SeqTools:dependency-egps/*" egps2.Launcher4Dev
```

Use the host's current JVM access arguments. On Windows, use `;` instead of `:` in multi-entry classpaths. The Bash build scripts target Linux/macOS/WSL with native Unix Java.

## Directory Layout

- `src/`: module source and resources.
- `dependency-egps/`: compile/runtime JARs.
- `out/production/egps-SeqTools/`: freshly compiled classes and resources.
- `egps-SeqTools.iml`: IDEA module with a local dependency JAR directory.
