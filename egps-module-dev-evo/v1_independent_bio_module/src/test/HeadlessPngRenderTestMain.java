package test;

import app.PeptidePropertyCalculatorPanel;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.atomic.AtomicReference;

public final class HeadlessPngRenderTestMain {

    private HeadlessPngRenderTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        AtomicReference<BufferedImage> emptyImageRef = new AtomicReference<>();
        AtomicReference<BufferedImage> filledImageRef = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            PeptidePropertyCalculatorPanel emptyPanel = PeptidePropertyCalculatorPanel.createDefaultPanel();
            emptyImageRef.set(emptyPanel.renderToImage(760, 420));

            PeptidePropertyCalculatorPanel panel = PeptidePropertyCalculatorPanel.createDefaultPanel();
            panel.setInputSequence("MKWVTFISLLFLFSSAYSR");
            panel.selectAlgorithm("Molecular Weight (kDa)");
            panel.clickCalculate();
            filledImageRef.set(panel.renderToImage(760, 420));
        });

        File outputDirectory = new File("output");
        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            throw new IllegalStateException("Could not create output directory.");
        }

        File outputFile = new File(outputDirectory, "headless-peptide-property-panel.png");
        BufferedImage image = filledImageRef.get();
        ImageIO.write(image, "png", outputFile);

        TestSupport.assertTrue(outputFile.exists(), "Headless PNG should be created.");
        TestSupport.assertTrue(outputFile.length() > 0, "Headless PNG should not be empty.");
        TestSupport.assertTrue(hasNonWhitePixel(image), "Headless PNG should not be blank.");
        TestSupport.assertTrue(
                regionDiffers(emptyImageRef.get(), image, 28, 92, 732, 300),
                "Headless PNG should render sequence content inside the text area."
        );

        TestSupport.printPass("Headless PNG render test");
        System.out.println("HeadlessPngRenderTestMain finished successfully.");
        System.out.println("Generated file: " + outputFile.getAbsolutePath());
    }

    private static boolean hasNonWhitePixel(BufferedImage image) {
        int white = Color.WHITE.getRGB();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x, y) != white) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean regionDiffers(BufferedImage leftImage, BufferedImage rightImage, int left, int top, int right, int bottom) {
        for (int y = top; y < bottom; y++) {
            for (int x = left; x < right; x++) {
                if (leftImage.getRGB(x, y) != rightImage.getRGB(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }
}
