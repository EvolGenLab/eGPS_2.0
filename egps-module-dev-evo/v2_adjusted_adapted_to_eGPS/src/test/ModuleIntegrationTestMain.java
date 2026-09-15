package test;

import egps2.frame.ModuleFace;
import module.PeptidePropertyModuleFace;
import module.PeptidePropertyModuleLoader;

import java.awt.Color;
import java.awt.image.BufferedImage;

public final class ModuleIntegrationTestMain {

    private ModuleIntegrationTestMain() {
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");

        testLoaderMetadata();
        testFaceCalculationFlow();
        testFaceRenderToImage();

        System.out.println("ModuleIntegrationTestMain finished successfully.");
    }

    private static void testLoaderMetadata() {
        PeptidePropertyModuleLoader loader = new PeptidePropertyModuleLoader();
        TestSupport.assertEquals("Peptide Property", loader.getTabName(), "Loader tab name should be stable.");
        TestSupport.assertEquals("0.1.0", loader.getVersion().toString(), "Module version should be explicit.");

        ModuleFace face = loader.getFace();
        TestSupport.assertTrue(face instanceof PeptidePropertyModuleFace, "Loader should create the module face.");
        TestSupport.printPass("Loader metadata and face creation");
    }

    private static void testFaceCalculationFlow() {
        PeptidePropertyModuleLoader loader = new PeptidePropertyModuleLoader();
        PeptidePropertyModuleFace face = (PeptidePropertyModuleFace) loader.getFace();
        face.setInputSequence("ACDE");
        face.selectAlgorithm("Molecular Weight (kDa)");
        face.clickCalculate();

        TestSupport.assertEquals(
                "Algorithm: Molecular Weight | Length: 4 aa | Value: 0.44 kDa",
                face.getResultText(),
                "Module face should display the formatted calculation result."
        );
        TestSupport.printPass("Module face calculation flow");
    }

    private static void testFaceRenderToImage() {
        PeptidePropertyModuleLoader loader = new PeptidePropertyModuleLoader();
        PeptidePropertyModuleFace face = (PeptidePropertyModuleFace) loader.getFace();
        BufferedImage image = face.renderToImage(760, 420);
        TestSupport.assertTrue(hasNonWhitePixel(image), "Rendered module image should not be blank.");
        TestSupport.printPass("Module face render");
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
}
