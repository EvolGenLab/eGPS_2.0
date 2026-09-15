from __future__ import annotations

import json
import os
import sys
from pathlib import Path
from typing import Any


CONFIG_DIR_NAME = ".eGPS4Py"
CONFIG_FILE_NAME = "runtime_config.json"
DEFAULT_MAX_HEAP = "8g"
DEFAULT_INITIAL_HEAP = "256m"
DEFAULT_STACK_SIZE = "2m"


def _config_file_path() -> Path:
    return Path.home() / CONFIG_DIR_NAME / CONFIG_FILE_NAME


def _load_jpype() -> Any:
    import jpype

    return jpype


def _load_runtime_config() -> dict[str, Any]:
    config_file = _config_file_path()
    if not config_file.exists():
        return {}
    with config_file.open("r", encoding="utf-8") as handle:
        return json.load(handle)


def _save_runtime_config(data: dict[str, Any]) -> None:
    config_file = _config_file_path()
    config_file.parent.mkdir(parents=True, exist_ok=True)
    with config_file.open("w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=2, sort_keys=True)


def _discover_repo_root(start_path=None):
    if start_path is None:
        start_path = Path(__file__).resolve()
    search_roots = [Path.cwd(), Path(start_path).resolve()]

    for root in search_roots:
        current = root
        if current.is_file():
            current = current.parent

        layout = _find_source_tree_root(current)
        if layout is not None:
            return layout

        layout = _find_bundle_root(current)
        if layout is not None:
            return layout

    raise FileNotFoundError(
        "Unable to locate an eGPS runtime. Configure it explicitly with configure_runtime(repo_root=<install root or dependency-egps>)."
    )


def _resolve_runtime_layout(candidate_path):
    candidate = Path(candidate_path).resolve()
    if candidate.is_file():
        candidate = candidate.parent

    source_tree_root = _find_source_tree_root(candidate)
    if source_tree_root is not None:
        return {
            "kind": "source_tree",
            "root": str(source_tree_root),
            "args_path": str(source_tree_root / "egps-shell" / "eGPS.args"),
            "classpath": _build_source_tree_classpath(source_tree_root),
            "bundled_jvm_path": None,
        }

    bundle_root = _find_bundle_root(candidate)
    if bundle_root is not None:
        return {
            "kind": "bundle",
            "root": str(bundle_root),
            "args_path": str(bundle_root / "eGPS2.args"),
            "classpath": _build_bundle_classpath(bundle_root),
            "bundled_jvm_path": _find_bundle_jvm_path(bundle_root),
        }

    raise FileNotFoundError(
        "Unable to resolve an eGPS runtime layout. Pass the installation root, bundle root, or dependency-egps directory."
    )


def _find_source_tree_root(candidate):
    for current in (candidate, *candidate.parents):
        if (current / "egps-shell").is_dir() and (current / "egps-pathway.evol.browser").is_dir():
            return current
    return None


def _find_bundle_root(candidate):
    for current in (candidate, *candidate.parents):
        dependency_dir = current / "dependency-egps"
        if dependency_dir.is_dir() and (current / "eGPS2.args").is_file():
            return current
        if current.name == "dependency-egps" and (current.parent / "eGPS2.args").is_file():
            return current.parent
    return None


def _find_bundle_jvm_path(bundle_root):
    jvm_path = Path(bundle_root) / "jre" / "bin" / "server" / "jvm.dll"
    if jvm_path.is_file():
        return str(jvm_path)
    return None


def _parse_egps_args(args_path):
    args = []
    for raw_line in Path(args_path).read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#"):
            continue
        args.append(_normalize_jvm_arg(line))
    return args


def _normalize_jvm_arg(argument):
    for prefix in ("--add-exports ", "--add-opens "):
        if argument.startswith(prefix):
            return argument.replace(" ", "=", 1)
    return argument


def _iter_dependency_jars(dependency_dir):
    if not dependency_dir.exists():
        return []
    return sorted(str(path) for path in dependency_dir.glob("*.jar"))


def _unique_preserve_order(values):
    seen = set()
    result = []
    for value in values:
        if value in seen:
            continue
        seen.add(value)
        result.append(value)
    return result


def _build_source_tree_classpath(repo_root):
    repo_root = Path(repo_root).resolve()
    entries = [
        str(repo_root / "egps-shell" / "out" / "production" / "egps-shell"),
        str(repo_root / "egps-pathway.evol.browser" / "out" / "production" / "egps-pathway.evol.browser"),
    ]
    entries.extend(_iter_dependency_jars(repo_root / "egps-shell" / "dependency-egps"))
    entries.extend(_iter_dependency_jars(repo_root / "egps-pathway.evol.browser" / "dependency-egps"))
    return _unique_preserve_order(entries)


def _build_bundle_classpath(bundle_root):
    bundle_root = Path(bundle_root).resolve()
    return _iter_dependency_jars(bundle_root / "dependency-egps")


def _resolve_jvm_path(jpype, layout, explicit_jvm_path=None):
    if explicit_jvm_path:
        return str(Path(explicit_jvm_path).resolve())

    config = _load_runtime_config()
    configured_jvm_path = config.get("jvm_path") or config.get("java_vm_path")
    if configured_jvm_path:
        return str(Path(configured_jvm_path).resolve())

    if layout.get("bundled_jvm_path"):
        return layout["bundled_jvm_path"]

    return jpype.getDefaultJVMPath()


def _resolve_max_heap(explicit_max_heap=None):
    if explicit_max_heap:
        return explicit_max_heap

    config = _load_runtime_config()
    return config.get("max_heap", DEFAULT_MAX_HEAP)


def _build_jvm_args(layout, max_heap):
    args = [
        f"-Xms{DEFAULT_INITIAL_HEAP}",
        f"-Xmx{max_heap}",
        f"-Xss{DEFAULT_STACK_SIZE}",
        "-Dfile.encoding=UTF-8",
    ]
    args.extend(_parse_egps_args(layout["args_path"]))
    return _unique_preserve_order(args)


def _store_runtime_layout(layout, jvm_path=None, max_heap=DEFAULT_MAX_HEAP):
    data = _load_runtime_config()
    data["repo_root"] = layout["root"]
    data["runtime_root"] = layout["root"]
    data["runtime_kind"] = layout["kind"]
    data["max_heap"] = max_heap

    if jvm_path is not None:
        resolved_jvm_path = str(Path(jvm_path).resolve())
        data["jvm_path"] = resolved_jvm_path
        data["java_vm_path"] = resolved_jvm_path
    elif layout.get("bundled_jvm_path"):
        data["jvm_path"] = layout["bundled_jvm_path"]
        data["java_vm_path"] = layout["bundled_jvm_path"]

    _save_runtime_config(data)
    return data


def _prompt_for_runtime_root():
    title = "Select the eGPS installation folder or dependency-egps directory"

    try:
        import tkinter as tk
        from tkinter import filedialog

        root = tk.Tk()
        root.withdraw()
        try:
            root.attributes("-topmost", True)
        except Exception:
            pass

        selected = filedialog.askdirectory(title=title, mustexist=True)
        root.destroy()
        if selected:
            return selected.strip().strip('"')
    except Exception:
        pass

    if sys.stdin is not None and sys.stdin.isatty():
        selected = input(f"{title}: ").strip().strip('"')
        if selected:
            return selected

    return None


def configure_runtime(repo_root=None, jvm_path=None, max_heap=DEFAULT_MAX_HEAP):
    layout = _resolve_runtime_layout(repo_root or _resolve_repo_root())
    return dict(_store_runtime_layout(layout, jvm_path=jvm_path, max_heap=max_heap))


def _resolve_repo_root(explicit_repo_root=None):
    if explicit_repo_root:
        return Path(_resolve_runtime_layout(explicit_repo_root)["root"])

    config = _load_runtime_config()
    configured_repo_root = config.get("runtime_root") or config.get("repo_root")
    if configured_repo_root:
        return Path(_resolve_runtime_layout(configured_repo_root)["root"])

    prompted_repo_root = _prompt_for_runtime_root()
    if prompted_repo_root:
        layout = _resolve_runtime_layout(prompted_repo_root)
        _store_runtime_layout(layout, max_heap=config.get("max_heap", DEFAULT_MAX_HEAP))
        return Path(layout["root"])

    return _discover_repo_root()


def configure_jvm(java_vm_path, java_class_path):
    runtime_root = _resolve_repo_root()
    layout = _resolve_runtime_layout(runtime_root)
    data = _store_runtime_layout(layout, jvm_path=java_vm_path, max_heap=_load_runtime_config().get("max_heap", DEFAULT_MAX_HEAP))
    data["java_class_path"] = java_class_path
    _save_runtime_config(data)
    return dict(data)


def get_runtime_configuration(repo_root=None):
    layout = _resolve_runtime_layout(repo_root or _resolve_repo_root(repo_root))
    config = _load_runtime_config()
    return {
        "repo_root": layout["root"],
        "runtime_root": layout["root"],
        "runtime_kind": layout["kind"],
        "jvm_path": config.get("jvm_path") or config.get("java_vm_path") or layout.get("bundled_jvm_path"),
        "max_heap": config.get("max_heap", DEFAULT_MAX_HEAP),
        "classpath": layout["classpath"],
        "args_path": layout["args_path"],
    }


def get_user_jvm_configure():
    runtime = get_runtime_configuration()
    java_class_path = os.pathsep.join(runtime["classpath"])
    return runtime["jvm_path"], java_class_path


def start_jvm(repo_root=None, jvm_path=None, max_heap=None):
    jpype = _load_jpype()
    if jpype.isJVMStarted():
        return

    layout = _resolve_runtime_layout(repo_root or _resolve_repo_root(repo_root))
    resolved_max_heap = _resolve_max_heap(max_heap)
    resolved_jvm_path = _resolve_jvm_path(jpype, layout, jvm_path)
    classpath = layout["classpath"]
    jvm_args = _build_jvm_args(layout, resolved_max_heap)

    jpype.startJVM(resolved_jvm_path, *jvm_args, classpath=classpath)
