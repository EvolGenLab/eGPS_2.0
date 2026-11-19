package graphic.engine.guirelated;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import static org.junit.jupiter.api.Assertions.*;

class EGPSVectorExporterTest {
    @Test
    void svgPreservesDimensionsTextTransformsAndImages(@TempDir Path directory) throws Exception {
        var output = directory.resolve("fixture.svg").toFile();
        EGPSVectorExporter.exportAsSVG(graphics -> {
            var title = (Graphics2D) graphics.create();
            try {
                title.rotate(-Math.PI / 2);
                title.drawString("Track", -30, 20);
            } finally {
                title.dispose();
            }
            graphics.drawString("Legend 中文", 50, 30);
            graphics.setColor(new Color(255, 0, 0, 128));
            graphics.fillRect(50, 40, 20, 10);
            graphics.drawImage(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), 50, 60, null);
        }, new Dimension(200, 100), output);

        var factory = DocumentBuilderFactory.newDefaultInstance();
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        var svg = factory.newDocumentBuilder().parse(output).getDocumentElement();
        assertEquals("200", svg.getAttribute("width"));
        assertEquals("100", svg.getAttribute("height"));
        var labels = svg.getElementsByTagName("text");
        assertEquals(2, labels.getLength());
        assertEquals("Track", labels.item(0).getTextContent().strip());
        assertTrue(transformed(labels.item(0)));
        assertEquals("Legend 中文", labels.item(1).getTextContent().strip());
        assertFalse(transformed(labels.item(1)));
        assertEquals(1, svg.getElementsByTagName("rect").getLength());
        var image = (Element) svg.getElementsByTagName("image").item(0);
        assertNotNull(image);
        assertTrue(image.getAttribute("xlink:href").startsWith("data:image/png;base64,"));
    }

    private static boolean transformed(Node node) {
        for (Node ancestor = node; ancestor instanceof Element element; ancestor = ancestor.getParentNode()) {
            if (element.hasAttribute("transform")) return true;
        }
        return false;
    }
}
