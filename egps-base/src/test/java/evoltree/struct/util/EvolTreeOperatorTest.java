package evoltree.struct.util;

import evoltree.struct.ArrayBasedNode;
import evoltree.struct.EvolNode;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EvolTreeOperatorTest {

    @Test
    void rerootPreservesNodeTypeAndSplitsBranchLength() throws Exception {
        ArrayBasedNode node = new ArrayBasedNode();
        EvolNode root = treeWith(node);
        EvolNode newRoot = EvolTreeOperator.rerootByNode(root, node);
        assertEquals(ArrayBasedNode.class, newRoot.getClass());
        assertEquals(2, newRoot.getChildCount());
        assertSame(node, newRoot.getChildAt(0));
        assertSame(newRoot, node.getParent());
        assertEquals(2.0, node.getLength());
        assertEquals(2.0, newRoot.getChildAt(1).getLength());
    }

    @Test
    void missingConstructorRemainsInstantiationException() {
        EvolNode node = new NoDefaultConstructorNode(1);
        EvolNode root = treeWith(node);
        InstantiationException exception = assertThrows(InstantiationException.class,
                () -> EvolTreeOperator.rerootByNode(root, node));
        assertInstanceOf(NoSuchMethodException.class, exception.getCause());
        assertTrue(exception.getMessage().contains(NoDefaultConstructorNode.class.getName()));
    }

    @Test
    void constructorFailurePreservesOriginalCause() {
        EvolNode node = new ThrowingConstructorNode(1);
        EvolNode root = treeWith(node);
        InstantiationException exception = assertThrows(InstantiationException.class,
                () -> EvolTreeOperator.rerootByNode(root, node));
        assertInstanceOf(IOException.class, exception.getCause());
        assertEquals("constructor failure", exception.getCause().getMessage());
    }

    private static EvolNode treeWith(EvolNode node) {
        ArrayBasedNode root = new ArrayBasedNode();
        root.addChild(node);
        root.addChild(new ArrayBasedNode());
        root.addChild(new ArrayBasedNode());
        node.setLength(4.0);
        return root;
    }

    public static class NoDefaultConstructorNode extends ArrayBasedNode {
        public NoDefaultConstructorNode(int ignored) {
        }
    }

    public static class ThrowingConstructorNode extends ArrayBasedNode {
        public ThrowingConstructorNode() throws IOException {
            throw new IOException("constructor failure");
        }

        public ThrowingConstructorNode(int ignored) {
        }
    }
}
