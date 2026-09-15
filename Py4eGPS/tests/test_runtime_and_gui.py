import importlib
import tempfile
import types
import unittest
from pathlib import Path
from unittest import mock

import pandas as pd

from eGPS4Py import gui
from eGPS4Py.ete3egps.egps2 import jvm_launcher
from eGPS4Py.phylo import trees


class SourceTreeRuntimeTests(unittest.TestCase):
    def setUp(self):
        self.repo_root = Path(__file__).resolve().parents[2]
        self.bundle_root = Path(__file__).resolve().parents[4] / "eGPS_v2.1_windows_x64_selfTest"
        self.bundle_dependency_dir = self.bundle_root / "dependency-egps"

    def test_parse_egps_args_ignores_comments(self):
        args = jvm_launcher._parse_egps_args(self.repo_root / "egps-shell" / "eGPS.args")

        self.assertIn("--add-opens=java.desktop/java.awt=ALL-UNNAMED", args)
        self.assertIn("-Dcom.sun.xml.bind.v2.bytecode.ClassTailor.noOptimize", args)
        self.assertTrue(all(not item.startswith("#") for item in args))

    def test_build_source_tree_classpath_contains_both_modules(self):
        classpath_entries = jvm_launcher._build_source_tree_classpath(self.repo_root)

        self.assertIn(str(self.repo_root / "egps-shell" / "out" / "production" / "egps-shell"), classpath_entries)
        self.assertIn(
            str(self.repo_root / "egps-pathway.evol.browser" / "out" / "production" / "egps-pathway.evol.browser"),
            classpath_entries,
        )
        self.assertTrue(any(entry.endswith(".jar") for entry in classpath_entries))

    def test_resolve_source_tree_layout_from_nested_shell_directory(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            repo_root = Path(temp_dir).resolve()
            for module in ("egps-shell", "egps-pathway.evol.browser"):
                (repo_root / module / "out" / "production" / module).mkdir(parents=True)
                dependency_dir = repo_root / module / "dependency-egps"
                dependency_dir.mkdir()
                (dependency_dir / "fixture.jar").touch()
            args_path = repo_root / "egps-shell" / "eGPS.args"
            args_path.write_text("# JVM options\n-Xmx1g\n", encoding="utf-8")

            layout = jvm_launcher._resolve_runtime_layout(repo_root / "egps-shell" / "out")

            self.assertEqual("source_tree", layout["kind"])
            self.assertEqual(str(repo_root), layout["root"])
            self.assertEqual(str(args_path), layout["args_path"])
            self.assertIsNone(layout["bundled_jvm_path"])
            self.assertEqual(["-Xmx1g"], jvm_launcher._parse_egps_args(layout["args_path"]))
            for module in ("egps-shell", "egps-pathway.evol.browser"):
                self.assertIn(str(repo_root / module / "out" / "production" / module), layout["classpath"])
                self.assertIn(str(repo_root / module / "dependency-egps" / "fixture.jar"), layout["classpath"])

    def test_resolve_bundle_layout_from_dependency_directory(self):
        layout = jvm_launcher._resolve_runtime_layout(self.bundle_dependency_dir)

        self.assertEqual("bundle", layout["kind"])
        self.assertEqual(str(self.bundle_root), layout["root"])
        self.assertEqual(str(self.bundle_root / "eGPS2.args"), layout["args_path"])
        self.assertEqual(
            str(self.bundle_root / "jre" / "bin" / "server" / "jvm.dll"),
            layout["bundled_jvm_path"],
        )
        self.assertIn(str(self.bundle_dependency_dir / "egps-shell-0.0.1.jar"), layout["classpath"])

    def test_build_jvm_args_normalizes_module_options_for_jpype(self):
        layout = jvm_launcher._resolve_runtime_layout(self.bundle_dependency_dir)
        jvm_args = jvm_launcher._build_jvm_args(layout, "8g")

        self.assertIn(
            "--add-exports=java.desktop/com.sun.java.swing.plaf.windows=ALL-UNNAMED",
            jvm_args,
        )
        self.assertNotIn(
            "--add-exports java.desktop/com.sun.java.swing.plaf.windows=ALL-UNNAMED",
            jvm_args,
        )

    def test_resolve_repo_root_prompts_for_bundle_path_and_persists_it(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            config_path = Path(temp_dir) / "runtime_config.json"
            with mock.patch.object(jvm_launcher, "_config_file_path", return_value=config_path), \
                    mock.patch.object(jvm_launcher, "_prompt_for_runtime_root", return_value=str(self.bundle_dependency_dir)), \
                    mock.patch.object(jvm_launcher, "_discover_repo_root", side_effect=AssertionError("unexpected discovery")):
                resolved_root = jvm_launcher._resolve_repo_root()
                runtime = jvm_launcher.get_runtime_configuration()

        self.assertEqual(self.bundle_root, resolved_root)
        self.assertEqual("bundle", runtime["runtime_kind"])
        self.assertEqual(str(self.bundle_root / "jre" / "bin" / "server" / "jvm.dll"), runtime["jvm_path"])


class GuiConfigTests(unittest.TestCase):
    def test_create_modern_tree_view_config_uses_temp_tree_file(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            config_path = gui._create_modern_tree_view_config(
                tree_path=None,
                newick_text="(A:1,B:1);",
                layout="CIRCULAR",
                leaf_label=False,
                title="Demo title",
                reverse_axis=True,
                blank_space=(1, 2, 3, 4),
                node_visual_config_path="C:/tmp/node.tsv",
                temp_dir=Path(temp_dir),
            )
            content = Path(config_path).read_text(encoding="utf-8")

        self.assertIn("$input.nwk.path=", content)
        self.assertIn("$layout.initial=CIRCULAR", content)
        self.assertIn("$leaf.show.label=F", content)
        self.assertIn("$tree.title.string=Demo title", content)
        self.assertIn("$tree.need.reverse.axis=T", content)
        self.assertIn("$layout.blank.space=1,2,3,4", content)
        self.assertIn("$advanced.node.visual.config=C:/tmp/node.tsv", content)
        self.assertNotIn("$input.nwk.string=", content)

    def test_create_pathway_family_browser_config_materializes_tables(self):
        component_counts = pd.DataFrame({"Name": ["sp1"], "WNT3A": [2]})
        species_info = pd.DataFrame({"Name": ["sp1"], "Clade": ["A"]})
        species_traits = pd.DataFrame({"Name": ["sp1"], "Trait": ["Wet"]})

        with tempfile.TemporaryDirectory() as temp_dir:
            config_path = gui._create_pathway_family_browser_config(
                tree_path="C:/tmp/tree.nwk",
                component_counts=component_counts,
                species_info=species_info,
                species_traits=species_traits,
                gallery_paths=["C:/tmp/fig1.pptx", "C:/tmp/fig2.pptx"],
                layout="RECTANGULAR",
                leaf_label=True,
                title="Pathway browser",
                reverse_axis=False,
                blank_space=(10, 20, 30, 40),
                node_visual_config_path=None,
                temp_dir=Path(temp_dir),
            )
            content = Path(config_path).read_text(encoding="utf-8")

        self.assertIn("$input.nwk.path=C:/tmp/tree.nwk", content)
        self.assertIn("$pathway.gallery.figure.paths=", content)
        self.assertIn("C:/tmp/fig1.pptx", content)
        self.assertIn("C:/tmp/fig2.pptx", content)
        self.assertIn("$pathway.species.info.path=", content)
        self.assertIn("$pathway.component.counts.path=", content)
        self.assertIn("$species.traits.path=", content)
        self.assertIn("$layout.initial=RECTANGULAR", content)
        self.assertIn("$leaf.show.label=T", content)
        self.assertIn("$tree.title.string=Pathway browser", content)
        self.assertIn("$tree.need.reverse.axis=F", content)
        self.assertIn("$layout.blank.space=10,20,30,40", content)


class GuiLaunchTests(unittest.TestCase):
    def test_open_modern_tree_view_from_config_uses_java_launcher(self):
        fake_launcher = mock.Mock()
        fake_jclass = mock.Mock(return_value=fake_launcher)
        fake_jpype = types.SimpleNamespace(JClass=fake_jclass)

        with mock.patch.object(gui, "start_jvm") as mock_start_jvm, \
                mock.patch.object(gui, "_load_jpype", return_value=fake_jpype):
            gui.open_modern_tree_view_from_config("C:/tmp/mtv.voice")

        mock_start_jvm.assert_called_once()
        fake_jclass.assert_called_once_with("api.rpython.ModernTreeViewPyLauncher")
        fake_launcher.launchFromConfigFile.assert_called_once_with("C:/tmp/mtv.voice")

    def test_open_pathway_family_browser_from_config_uses_java_launcher(self):
        fake_launcher = mock.Mock()
        fake_jclass = mock.Mock(return_value=fake_launcher)
        fake_jpype = types.SimpleNamespace(JClass=fake_jclass)

        with mock.patch.object(gui, "start_jvm") as mock_start_jvm, \
                mock.patch.object(gui, "_load_jpype", return_value=fake_jpype):
            gui.open_pathway_family_browser_from_config("C:/tmp/pathway.voice")

        mock_start_jvm.assert_called_once()
        fake_jclass.assert_called_once_with("api.rpython.PathwayFamilyBrowserPyLauncher")
        fake_launcher.launchFromConfigFile.assert_called_once_with("C:/tmp/pathway.voice")


class LegacyCompatibilityTests(unittest.TestCase):
    def test_legacy_myutils_module_paths_remain_importable(self):
        dicts_module = importlib.import_module("eGPS4Py.myutils.dicts")
        lists_module = importlib.import_module("eGPS4Py.myutils.lists")
        helpers_module = importlib.import_module("eGPS4Py.myutils.helpers")

        self.assertIs(dicts_module.sort_dict_by_value, helpers_module.sort_dict_by_value)
        self.assertTrue(callable(dicts_module.sort_dict_by_value))
        self.assertIs(lists_module.head, helpers_module.head)


class PhyloBridgeTests(unittest.TestCase):
    def test_get_node_names_calls_extract_node_names(self):
        fake_bridge_instance = mock.Mock()
        fake_bridge_instance.extractNodeNames.return_value = ["leaf1", "leaf2"]
        fake_jpype = types.SimpleNamespace(
            JClass=mock.Mock(return_value=mock.Mock(return_value=fake_bridge_instance)),
            JString=lambda value: value,
            JBoolean=lambda value: value,
        )

        with mock.patch.object(trees, "start_jvm") as mock_start_jvm, \
                mock.patch.object(trees, "_load_jpype", return_value=fake_jpype):
            result = trees.get_node_names("C:/tmp/tree.nwk", target_htu="Node1", get_otu=True, get_htu=False)

        mock_start_jvm.assert_called_once()
        fake_bridge_instance.extractNodeNames.assert_called_once_with("C:/tmp/tree.nwk", "Node1", True, False)
        self.assertEqual(["leaf1", "leaf2"], result)


if __name__ == "__main__":
    unittest.main()
