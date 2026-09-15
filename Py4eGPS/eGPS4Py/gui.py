from __future__ import annotations

import atexit
import tempfile
from pathlib import Path
from typing import Sequence

import pandas as pd

from eGPS4Py.ete3egps.egps2.jvm_launcher import _load_jpype, configure_runtime, start_jvm


_TEMPORARY_RUNTIME_ASSETS = []


def _cleanup_temporary_runtime_assets() -> None:
    while _TEMPORARY_RUNTIME_ASSETS:
        path = _TEMPORARY_RUNTIME_ASSETS.pop()
        try:
            Path(path).unlink(missing_ok=True)
        except OSError:
            pass


atexit.register(_cleanup_temporary_runtime_assets)


def _materialize_temp_file(suffix: str, temp_dir: str | Path | None = None) -> Path:
    directory = None if temp_dir is None else str(Path(temp_dir))
    with tempfile.NamedTemporaryFile("w", suffix=suffix, delete=False, encoding="utf-8", dir=directory) as handle:
        _TEMPORARY_RUNTIME_ASSETS.append(handle.name)
        return Path(handle.name)


def _bool_to_voice(value: object) -> str:
    return "T" if bool(value) else "F"


def _normalize_blank_space(blank_space: Sequence[int] | None) -> str | None:
    if blank_space is None:
        return None
    if len(blank_space) != 4:
        raise ValueError("blank_space must contain exactly four integers: top, left, bottom, right.")
    return ",".join(str(int(item)) for item in blank_space)


def _write_voice_config(entries: list[tuple[str, object]], temp_dir: str | Path | None = None) -> str:
    config_path = _materialize_temp_file(".voice", temp_dir=temp_dir)
    lines = []
    for key, value in entries:
        if value is None:
            continue
        if isinstance(value, list):
            lines.append(f"${key}=")
            lines.extend(str(item) for item in value)
        else:
            lines.append(f"${key}={value}")
    config_path.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return str(config_path)


def _materialize_tree_path(tree_path: str | Path | None = None, newick_text: str | None = None, temp_dir: str | Path | None = None) -> str:
    if bool(tree_path) == bool(newick_text):
        raise ValueError("Provide exactly one of tree_path or newick_text.")
    if tree_path is not None:
        return str(tree_path)

    temp_tree_path = _materialize_temp_file(".nwk", temp_dir=temp_dir)
    temp_tree_path.write_text(str(newick_text), encoding="utf-8")
    return str(temp_tree_path)


def _materialize_table_input(value: str | Path | pd.DataFrame | None, suffix: str, temp_dir: str | Path | None = None) -> str:
    if value is None:
        return "False"
    if isinstance(value, pd.DataFrame):
        if "Name" not in value.columns:
            raise ValueError("DataFrame inputs must contain a 'Name' column.")
        temp_path = _materialize_temp_file(suffix, temp_dir=temp_dir)
        value.to_csv(temp_path, sep="\t", index=False)
        return str(temp_path)
    return str(value)


def _normalize_gallery_paths(gallery_paths: Sequence[str | Path] | None) -> list[str] | None:
    if gallery_paths is None:
        return None
    return [str(path) for path in gallery_paths]


def _create_modern_tree_view_config(
    tree_path=None,
    newick_text=None,
    layout=None,
    leaf_label=True,
    title=None,
    reverse_axis=False,
    blank_space=None,
    node_visual_config_path=None,
    temp_dir=None,
):
    resolved_tree_path = _materialize_tree_path(tree_path=tree_path, newick_text=newick_text, temp_dir=temp_dir)
    entries = [
        ("input.nwk.path", resolved_tree_path),
        ("layout.initial", layout),
        ("leaf.show.label", _bool_to_voice(leaf_label) if leaf_label is not None else None),
        ("tree.title.string", title),
        ("tree.need.reverse.axis", _bool_to_voice(reverse_axis) if reverse_axis is not None else None),
        ("layout.blank.space", _normalize_blank_space(blank_space)),
        ("advanced.node.visual.config", node_visual_config_path),
    ]
    return _write_voice_config(entries, temp_dir=temp_dir)


def _create_pathway_family_browser_config(
    tree_path=None,
    newick_text=None,
    component_counts=None,
    species_info=None,
    species_traits=None,
    gallery_paths=None,
    layout=None,
    leaf_label=True,
    title=None,
    reverse_axis=False,
    blank_space=None,
    node_visual_config_path=None,
    temp_dir=None,
):
    resolved_tree_path = _materialize_tree_path(tree_path=tree_path, newick_text=newick_text, temp_dir=temp_dir)
    resolved_component_counts = _materialize_table_input(component_counts, ".tsv", temp_dir=temp_dir)
    resolved_species_info = _materialize_table_input(species_info, ".tsv", temp_dir=temp_dir)
    resolved_species_traits = _materialize_table_input(species_traits, ".tsv", temp_dir=temp_dir)
    resolved_gallery_paths = _normalize_gallery_paths(gallery_paths)

    entries = [
        ("input.nwk.path", resolved_tree_path),
        ("pathway.gallery.figure.paths", resolved_gallery_paths),
        ("pathway.species.info.path", resolved_species_info),
        ("pathway.component.counts.path", resolved_component_counts),
        ("species.traits.path", resolved_species_traits),
        ("layout.initial", layout),
        ("leaf.show.label", _bool_to_voice(leaf_label) if leaf_label is not None else None),
        ("tree.title.string", title),
        ("tree.need.reverse.axis", _bool_to_voice(reverse_axis) if reverse_axis is not None else None),
        ("layout.blank.space", _normalize_blank_space(blank_space)),
        ("advanced.node.visual.config", node_visual_config_path),
    ]
    return _write_voice_config(entries, temp_dir=temp_dir)


def launch_desktop() -> object:
    start_jvm()
    jpype = _load_jpype()
    bridge = jpype.JClass("api.rpython.RlangInterfaceEGPS")()
    return bridge.launchDesktop()


def open_modern_tree_view_from_config(config_path: str | Path) -> None:
    start_jvm()
    jpype = _load_jpype()
    launcher = jpype.JClass("api.rpython.ModernTreeViewPyLauncher")
    launcher.launchFromConfigFile(str(config_path))


def open_pathway_family_browser_from_config(config_path: str | Path) -> None:
    start_jvm()
    jpype = _load_jpype()
    launcher = jpype.JClass("api.rpython.PathwayFamilyBrowserPyLauncher")
    launcher.launchFromConfigFile(str(config_path))


def open_modern_tree_view(
    tree_path=None,
    newick_text=None,
    layout=None,
    leaf_label=True,
    title=None,
    reverse_axis=False,
    blank_space=None,
    node_visual_config_path=None,
):
    config_path = _create_modern_tree_view_config(
        tree_path=tree_path,
        newick_text=newick_text,
        layout=layout,
        leaf_label=leaf_label,
        title=title,
        reverse_axis=reverse_axis,
        blank_space=blank_space,
        node_visual_config_path=node_visual_config_path,
    )
    open_modern_tree_view_from_config(config_path)


def open_pathway_family_browser(
    tree_path=None,
    newick_text=None,
    component_counts=None,
    species_info=None,
    species_traits=None,
    gallery_paths=None,
    layout=None,
    leaf_label=True,
    title=None,
    reverse_axis=False,
    blank_space=None,
    node_visual_config_path=None,
):
    config_path = _create_pathway_family_browser_config(
        tree_path=tree_path,
        newick_text=newick_text,
        component_counts=component_counts,
        species_info=species_info,
        species_traits=species_traits,
        gallery_paths=gallery_paths,
        layout=layout,
        leaf_label=leaf_label,
        title=title,
        reverse_axis=reverse_axis,
        blank_space=blank_space,
        node_visual_config_path=node_visual_config_path,
    )
    open_pathway_family_browser_from_config(config_path)


__all__ = [
    "configure_runtime",
    "launch_desktop",
    "open_modern_tree_view",
    "open_modern_tree_view_from_config",
    "open_pathway_family_browser",
    "open_pathway_family_browser_from_config",
]
