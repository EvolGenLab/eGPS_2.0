# eGPS 2 (eGPS v2) Module and Build Collection

[中文版 README](README_zh.md)

This repository collects the core framework, bundled functional modules, and build resources of the eGPS 2 (eGPS v2) platform. It is used to maintain and assemble the desktop release package. eGPS (*The evolutionary Genotype Phenotype System Biology*) is a modular desktop platform for bioinformatics analysis and visualization.

For end users, we recommend downloading a packaged release from [eGPS v2 Releases](https://github.com/EvolGenLab/eGPS_2.0/releases/latest). After extracting the archive, launch the application with the included launcher; knowledge of the internal modules and manual build process is not required.

This is the main framework of a multi-module software system. Built around this framework, we have restructured the primary architecture of eGPS 1 and are working toward a plugin-based, multi-module application.

## What is eGPS2?

**eGPS (The evolutionary Genotype Phenotype System Biology)** is a modular bioinformatics software platform.

This repository/directory brings together the eGPS2 core framework and a number of application/tool modules in order to release a **final usable software package** that is friendlier to non-technical users.

We published eGPS v1 in 2019; see http://www.egps-software.net/ for details.

## For users unfamiliar with the command line (recommended)

- Download the latest packaged version from the project's Release page.
- Extract it to any directory.
- Double-click the launcher included in the package to start eGPS2.

Notes:

- Some release packages bundle a Java runtime. If you choose a no-JRE package that does not include a Java runtime, you need to install a Java runtime that matches the requirements of that release.

## Project components

The eGPS 2 core consists of the following two modules:

- `egps-base`: base utilities and shared infrastructure.
- `egps-shell`: the desktop GUI shell responsible for hosting and managing functional modules.

![egps-shell Screenshot](egps-shell/snapshot/ScreenShot_2025-12-13_171628_725.png)

`egps-shell` is a fully open-source software product that provides the GUI shell framework for hosting eGPS desktop modules. Reference documentation and development tutorials are available in `docs/` and `manuals/`.

The following built-in modules are included in the release package:

| Module | Description | Build artifact |
| --- | --- | --- |
| `egps-SeqTools` | Biological sequence-analysis tools and workflows | `egps-SeqTools-0.0.1.jar` |
| `egps-sanky-venn` | Sankey-plot and Venn-diagram module | `egps-sanky-venn-0.0.1.jar` |
| `egps-heatmap` | Heatmap module | `egps-heatmap-0.0.1.jar` |
| `egps-chorddiagram` | Chord-diagram module | `egps-chorddiagram-0.0.1.jar` |

The repository also contains two independently installable example extensions. They are not part of the default eGPS v2 release package:

| Module | Description | Build artifact |
| --- | --- | --- |
| `egps-pathway.evol.browser` | Pathway Evolution Browser; also serves as an application-module development example | `egps-pathway.browser-0.0.1.jar` |
| `egps-mutationPre` | Genomic mutation presentation module; depends on `egps-pathway.evol.browser` | `egps-mutationPre-0.0.1.jar` |

The module dependencies are shown below (**the dashed box contains exactly what the eGPS v2 release package ships**; solid arrows point from a base module to the higher-level modules that depend on it):

```mermaid
graph TD
  subgraph bundle["eGPS v2 (bundled with the release package)"]
    base[egps-base] --> shell["egps-shell (GUI shell)"]
    shell --> seq[egps-SeqTools]
    shell --> sankyvenn[egps-sanky-venn]
    shell --> heat[egps-heatmap]
    shell --> chord[egps-chorddiagram]
  end
  shell -.->|standalone plugin| pe[egps-pathway.evol.browser]
  pe -.->|standalone plugin| mut[egps-mutationPre]
  style bundle fill:#f8f8f8,stroke:#999,stroke-dasharray:6 4
```

There are also two **standalone plugins** — they are **not** part of the eGPS v2 release package and can be installed separately as optional extensions (they sit outside the dashed box in the figure and are connected by dashed arrows):

- `egps-pathway.evol.browser`: application module (Pathway Evolution Browser), the template for other application modules
- `egps-mutationPre`: genomic mutation presentation (depends on egps-pathway.evol.browser)

You can of course also develop projects on top of higher-level modules such as `egps-pathway.evol.browser`, because all eGPS2 functional modules are open source.

They are presented here as an example showing that eGPS has the capability to serve as a framework.

`egps-wechat_publish` is used to maintain WeChat public-account content and is not part of the runtime module dependency graph.

## Build and run

### General software compilation process

It is useful to briefly introduce how software is produced from source code in common programming languages.

- Popular languages such as Python and R are usually interpreted languages. The text files or scripts you can see can themselves be run as software.
- Most mainstream software, however, is written in compiled languages: the program must first be compiled into multiple intermediate files and then turned into an executable file.

- Languages such as Rust, Go, and C/C++ usually involve more complex build steps, which are not discussed further here.
- Java is a hybrid programming language: it first compiles source code into `.class` bytecode, which can run across platforms.
- A packaged `.jar` file contains `.class` files.

### `egps-base`

`egps-base` is the foundational Maven project and has no dependency on other eGPS JAR files. After a Maven build, run the relevant entry class directly. Its `build_jar_and_remove.sh` script creates the JAR artifact.

### `egps-shell`

`egps-shell` is the GUI shell framework. It is a standard Java project rather than a Maven project, and can be imported, compiled, and run in IntelliJ IDEA, Eclipse, or VS Code. Its `dependency-egps` directory contains the eGPS dependencies required for compilation and runtime, including `egps-base`.

### Higher-level functional modules

The remaining functional modules are also standard Java projects. When developing or building them, place all required JAR files in the appropriate dependency directory, then run the module's `build_jar_and_move.sh` script to create the build artifact.

Java source files are compiled into cross-platform `.class` bytecode and then packaged as `.jar` files. The latter are normally used for distribution and deployment.

## Module discovery and deployment

eGPS 2 stores user-level configuration and extension information under `~/.egps2/config`. In this directory, `egps2.loading.module.config.txt` records module-loading configuration, and the `plugin` directory stores plugins.

JAR files that conform to the module specification are discovered and loaded when the application starts. Built-in modules are generally supplied with `dependency-egps` in the application installation directory; independent extensions can be deployed to the plugin location according to the module specification. The two have no fundamental code-level difference; their main distinction is their UI entry point:

- Plugins appear in the **Plug-in** menu.
- Built-in modules appear in the **iTools** menu and can be recognized by Module Gallery.

![eGPS 2 module configuration](https://yudalang.top/imgs/2026/09/5cc5dcd8f2b86e24e594188c3c88fbf7.png)

`egps2.loading.module.config.txt` is the module-loading configuration file.

The **plugin** directory is the storage location for plugins.

After JAR files that conform to the module definition are placed in this location, the corresponding modules are displayed when the software starts.

## Built-in modules

![Built-in module location](https://yudalang.top/imgs/2026/09/7653f2ce973b6b4fabd0b40801ab9875.png)

If a JAR file that conforms to the definition is placed in the `dependency-egps` directory of the software installation, it can be used as a built-in module.

## Difference between built-in modules and plugins

At the code level, the two are fundamentally the same; the difference is where they appear in the interface: plugins are shown in the **Plug-in** menu, while modules are shown under **iTools**.

Module Gallery can detect these built-in modules.

![Interface distinction](https://yudalang.top/imgs/2026/09/7653f2ce973b6b4fabd0b40801ab9875.png)

## Developing extensions (modules and plugins)

See the development guidance in [egps-module-dev-evo](egps-module-dev-evo) for procedures to create, adapt, and deploy modules and plugins at different levels. Depending on the requirement, development can use the following capabilities:

- Build desktop modules on the VOICE framework provided by `egps-shell`.
- Reuse common algorithms and foundational classes from `egps-base`.
- Introduce third-party dependencies through configuration files or additional JAR files.
- Invoke installed R, Python, or other external programs and integrate them through scripts.

This directory provides detailed guidance on the specific procedures for developing modules or plugins at different levels. It also includes skills for current large-language-model AI agents.

The source code of every project is open and can be viewed in the corresponding GitHub repository; entry points are linked in the documentation section below.

You can import the projects into IntelliJ IDEA, Eclipse, or VS Code; we use IntelliJ IDEA by default. The portable release package already provides the JAR file for `egps-shell`; when developing, add the compile dependencies as described in the project instructions.

### The most important question

What reusable components does the current `eGPS 2` provide to help me develop more effectively? Otherwise, could I not simply write an R or Python package? How can the resulting development work be incorporated here?

Answer: First, an independent development approach can be adopted. Second, our `VOICE` development framework can be used. Third, `egps-base` provides algorithms, and its classes can also be inherited or reused.

Fourth, other JAR libraries can be depended on through configuration files.

However, when external software is used—for example, R or Python packages—it can also be invoked externally, such as by directly calling bash/zsh or PowerShell scripts. The prerequisite is that the required software has already been installed on the computer; once this requirement is met, it can be packaged and integrated directly.

## Related documentation

- [eGPS v2 release packages](https://github.com/EvolGenLab/eGPS_2.0/releases)
- [eGPS platform reference documentation](https://github.com/EvolGenLab/eGPS_2.0/blob/main/egps-shell/docs/README_TableOfContents.md)
- [Module and plugin development tutorials](https://github.com/EvolGenLab/eGPS_2.0/blob/main/egps-shell/manuals/module_plugin_course/README.md)
- [Immersive module and plugin development tutorial](https://github.com/EvolGenLab/eGPS_2.0/tree/main/egps-module-dev-evo)
- [eGPS v2 Chinese user manual (Yuque)](https://www.yuque.com/yudalang3/egpsdoc)

## License

See [LICENSE](LICENSE) and the `LICENSE` files in the relevant module directories.
