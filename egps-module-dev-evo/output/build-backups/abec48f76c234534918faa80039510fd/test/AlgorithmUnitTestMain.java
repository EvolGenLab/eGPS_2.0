package test;

import core.HydrophobicityAlgorithm;
import core.MolecularWeightAlgorithm;
import core.PeptidePropertyService;
import core.PropertyResult;
import core.SequenceNormalizer;

public final class AlgorithmUnitTestMain {

    private AlgorithmUnitTestMain() {
    }

    public static void main(String[] args) {
        testNormalizationRemovesWhitespaceAndUppercases();
        testNormalizationRejectsInvalidResidue();
        testMolecularWeightForAcde();
        testGravyForHydrophobicSequence();
        testGravyForHydrophilicSequence();
        testHydrophobicSequenceScoresHigherThanHydrophilicSequence();
        testServiceDispatchById();

        System.out.println("AlgorithmUnitTestMain finished successfully.");
    }

    private static void testNormalizationRemovesWhitespaceAndUppercases() {
        String normalized = SequenceNormalizer.normalize(" acd\ne\t ");
        TestSupport.assertEquals("ACDE", normalized, "Sequence should be uppercased and stripped of whitespace.");
        TestSupport.printPass("Normalization trims whitespace");
    }

    private static void testNormalizationRejectsInvalidResidue() {
        boolean failed = false;
        try {
            SequenceNormalizer.normalize("ACDZ");
        } catch (IllegalArgumentException ex) {
            failed = ex.getMessage().contains("Z");
        }
        TestSupport.assertTrue(failed, "Invalid residue should trigger a clear exception.");
        TestSupport.printPass("Normalization rejects invalid residue");
    }

    private static void testMolecularWeightForAcde() {
        MolecularWeightAlgorithm algorithm = new MolecularWeightAlgorithm();
        PropertyResult result = algorithm.calculate("ACDE");
        TestSupport.assertApproxEquals(0.436455, result.value(), 1e-6, "ACDE molecular weight should match the residue table.");
        TestSupport.printPass("Molecular weight ACDE");
    }

    private static void testGravyForHydrophobicSequence() {
        HydrophobicityAlgorithm algorithm = new HydrophobicityAlgorithm();
        PropertyResult result = algorithm.calculate("VVVV");
        TestSupport.assertApproxEquals(4.2, result.value(), 1e-9, "VVVV should be strongly hydrophobic.");
        TestSupport.printPass("GRAVY hydrophobic sequence");
    }

    private static void testGravyForHydrophilicSequence() {
        HydrophobicityAlgorithm algorithm = new HydrophobicityAlgorithm();
        PropertyResult result = algorithm.calculate("DEDE");
        TestSupport.assertApproxEquals(-3.5, result.value(), 1e-9, "DEDE should be hydrophilic.");
        TestSupport.printPass("GRAVY hydrophilic sequence");
    }

    private static void testHydrophobicSequenceScoresHigherThanHydrophilicSequence() {
        HydrophobicityAlgorithm algorithm = new HydrophobicityAlgorithm();
        double hydrophobic = algorithm.calculate("VVVV").value();
        double hydrophilic = algorithm.calculate("DEDE").value();
        TestSupport.assertTrue(hydrophobic > hydrophilic, "Hydrophobic sequence should score higher than hydrophilic sequence.");
        TestSupport.printPass("GRAVY relative ordering");
    }

    private static void testServiceDispatchById() {
        PeptidePropertyService service = PeptidePropertyService.createDefault();
        PropertyResult result = service.calculate("mw", " acde ");
        TestSupport.assertEquals(
                "Algorithm: Molecular Weight | Length: 4 aa | Value: 0.44 kDa",
                result.formatDisplay(),
                "Service should normalize sequence and format molecular weight output."
        );
        TestSupport.printPass("Service dispatch by id");
    }
}
