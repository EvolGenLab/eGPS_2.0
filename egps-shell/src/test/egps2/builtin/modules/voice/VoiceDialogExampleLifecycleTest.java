package egps2.builtin.modules.voice;

import egps2.EGPSProperties;
import org.slf4j.LoggerFactory;

import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Exercises the actual panel construction and deferred bookmark initialization. */
public final class VoiceDialogExampleLifecycleTest {
    private static final String SAVED_NAME = "Saved regression input";
    private static final String SAVED_CONTENT = "# User bookmark\n$input.file=custom.nwk";

    private static final class CyclicHandler extends VersatileOpenInputClickAbstractGuiBase {
        private final Path storage;
        private final List<String> examples;
        private final List<String> calls = new ArrayList<>();
        private int index;

        private CyclicHandler(Path storage, List<String> examples) {
            this.storage = storage;
            this.examples = examples;
        }

        @Override
        String internalFilePath2storageConfigFiles4voice() {
            return storage.toString();
        }

        @Override
        protected void actionBeforeVoiceGuiAppear() {
            calls.add("reset");
            index = 0;
        }

        @Override
        protected int getNumberOfExamples() {
            return examples.size();
        }

        @Override
        protected String getExampleText() {
            calls.add("example");
            String text = examples.get(index);
            index = (index + 1) % examples.size();
            return text;
        }

        @Override
        protected void execute(String inputs) { }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ENGLISH);
        Path directory = Path.of(EGPSProperties.PROPERTIES_DIR, "voice-lifecycle-test");
        Files.createDirectories(directory);
        for (int count : new int[]{3, 1}) {
            List<String> examples = new ArrayList<>();
            for (int i = 1; i <= count; i++) examples.add("$example=" + i);
            Path storage = Files.createTempDirectory(directory, "examples-" + count + "-").resolve("bookmarks.store.gz");
            CyclicHandler handler = new CyclicHandler(storage, examples);
            verifyReopens(handler, examples);
            require(handler.calls.getFirst().equals("reset"), "Reset must precede the first example read");
            require(handler.calls.stream().filter("reset"::equals).count() == 4,
                    "Reset must run exactly once for each panel creation");
        }
        LoggerFactory.getLogger(VoiceDialogExampleLifecycleTest.class).info("VOICE lifecycle regression passed");
    }

    private static void verifyReopens(VersatileOpenInputClickAbstractGuiBase handler,
                                     List<String> expected) throws Exception {
        for (int opening = 1; opening <= 3; opening++) {
            SwingUtilities.invokeAndWait(handler::generateImportDataDialogGUI);
            int currentOpening = opening;
            // A separate EDT task runs after produceInitialBookmark(), just as a user click does.
            SwingUtilities.invokeAndWait(() -> {
                List<DefaultMutableTreeNode> examples = examples(handler);
                verifyContents(examples, expected, currentOpening);
                require(handler.dataImportPanel.getJTextAreaDirectImport().getText().equals(expected.getFirst()),
                        "Initial input remains the first example");
                DefaultMutableTreeNode first = examples.getFirst();
                handler.bookmarkDisplayPanel.getjTree().setSelectionPath(new TreePath(first.getPath()));
                handler.eventUniformlyProcessor.action4singleLeftClick2anotherBookmark(
                        (BookMarkNode) first.getUserObject());
                require(handler.dataImportPanel.getJTextAreaDirectImport().getText().equals(expected.getFirst()),
                        "Clicking Example-1 loads the first example on opening " + currentOpening);
                for (int i = 1; i <= expected.size(); i++) {
                    handler.dataImportPanel.getExampleButtonBadges().doClick(0);
                    require(handler.dataImportPanel.getJTextAreaDirectImport().getText().equals(expected.get(i % expected.size())),
                            "Example button cycles in order and wraps");
                }
            });
        }

        SwingUtilities.invokeAndWait(() -> {
            BookMarkNode saved = handler.bookmarkDisplayPanel.addLeafNodeWithUserInputName(SAVED_NAME, SAVED_CONTENT);
            handler.setLastUsedBookmarkName(saved.getName());
            handler.setLastUsedBookmarkContentHash(Integer.toHexString(SAVED_CONTENT.hashCode()));
            handler.bookmarkDisplayPanel.save();
        });
        SwingUtilities.invokeAndWait(handler::generateImportDataDialogGUI);
        SwingUtilities.invokeAndWait(() -> {
            verifyContents(examples(handler), expected, 4);
            require(handler.dataImportPanel.getJTextAreaDirectImport().getText().equals(SAVED_CONTENT),
                    "Reopening restores the saved user bookmark");
            require(handler.getLinkedBookMarkNode() != null
                            && handler.getLinkedBookMarkNode().getName().equals(SAVED_NAME)
                            && handler.getLinkedBookMarkNode().getContent().orElseThrow().equals(SAVED_CONTENT),
                    "The saved bookmark remains linked with unchanged content");
        });
    }

    private static List<DefaultMutableTreeNode> examples(VersatileOpenInputClickAbstractGuiBase handler) {
        List<DefaultMutableTreeNode> result = new ArrayList<>();
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) handler.bookmarkDisplayPanel.getjTree().getModel().getRoot();
        var nodes = root.preorderEnumeration();
        while (nodes.hasMoreElements()) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodes.nextElement();
            if (node.getUserObject() instanceof BookMarkNode bookmark && bookmark.isExample()) result.add(node);
        }
        return result;
    }

    private static void verifyContents(List<DefaultMutableTreeNode> nodes, List<String> expected, int opening) {
        require(nodes.size() == expected.size(), "Example count on opening " + opening);
        for (int i = 0; i < expected.size(); i++) {
            BookMarkNode bookmark = (BookMarkNode) nodes.get(i).getUserObject();
            require(bookmark.getName().equals("Example-" + (i + 1)), "Stable example names");
            require(bookmark.getContent().orElseThrow().equals(expected.get(i)),
                    "Opening " + opening + ": " + bookmark.getName() + " must contain example " + (i + 1)
                            + ", got " + bookmark.getContent().orElseThrow().lines().findFirst().orElseThrow());
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
