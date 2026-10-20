package egps2.builtin.modules.voice;

import javax.swing.tree.DefaultMutableTreeNode;

public final class BookmarkDisplayPanelExamplesTest {
    public static void main(String[] args) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Bookmarks");
        BookMarkNode examples = new BookMarkNode();
        examples.setName(BookmarkDisplayPanel.EXAMPLES);
        examples.setCategoryDirectory(true);
        DefaultMutableTreeNode exampleNode = new DefaultMutableTreeNode(examples);
        BookMarkNode oldExample = new BookMarkNode();
        oldExample.setName("Example-1");
        oldExample.setExample(true);
        oldExample.setContent("$input.nwk.path=null/bioData/example/tree.nwk");
        exampleNode.add(new DefaultMutableTreeNode(oldExample));
        BookMarkNode userExampleCategoryBookmark = new BookMarkNode();
        userExampleCategoryBookmark.setName("User node in Examples");
        userExampleCategoryBookmark.setContent("keep this too");
        DefaultMutableTreeNode retainedExampleCategoryBookmark = new DefaultMutableTreeNode(userExampleCategoryBookmark);
        exampleNode.add(retainedExampleCategoryBookmark);
        root.add(exampleNode);

        BookMarkNode defaults = new BookMarkNode();
        defaults.setName(BookmarkDisplayPanel.DEFAULT_CATEGORY);
        defaults.setCategoryDirectory(true);
        DefaultMutableTreeNode defaultsNode = new DefaultMutableTreeNode(defaults);
        BookMarkNode saved = new BookMarkNode();
        saved.setName("My saved bookmark");
        saved.setContent("keep this");
        defaultsNode.add(new DefaultMutableTreeNode(saved));
        root.add(defaultsNode);

        int[] generated = {0};
        BookmarkDisplayPanel.refreshExamples(exampleNode, 2, () -> "fresh example " + generated[0]++);

        require(exampleNode.getChildCount() == 3, "built-in examples are refreshed while the user entry is preserved");
        BookMarkNode first = (BookMarkNode) ((DefaultMutableTreeNode) exampleNode.getChildAt(0)).getUserObject();
        require(first.getName().equals("Example-1") && first.isExample(), "refreshed entries remain built-in examples");
        require(first.getContent().orElseThrow().equals("fresh example 0"), "stale example content is replaced");
        require(exampleNode.getChildAt(2) == retainedExampleCategoryBookmark,
                "non-example entries inside the Examples category are preserved");
        require(root.getChildAt(1) == defaultsNode, "user category node is preserved");
        BookMarkNode retained = (BookMarkNode) ((DefaultMutableTreeNode) defaultsNode.getChildAt(0)).getUserObject();
        require(retained.getName().equals("My saved bookmark") && retained.getContent().orElseThrow().equals("keep this"),
                "saved user bookmark is preserved");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
