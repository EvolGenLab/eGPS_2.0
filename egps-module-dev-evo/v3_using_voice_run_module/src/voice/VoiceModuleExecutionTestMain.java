package voice;

import egps2.frame.DefaultParamsAssignerAndParserHandler4VOICE;
import egps2.modulei.ModuleClassification;

import java.util.List;

public final class VoiceModuleExecutionTestMain {

    private VoiceModuleExecutionTestMain() {
    }

    public static void main(String[] args) throws Exception {
        testModuleMetadata();
        testCustomExamplesCoverBothAlgorithms();
        testParameterRegistrationAndExecution();
        testInvalidResidueIsRejected();

        System.out.println("VoiceModuleExecutionTestMain finished successfully.");
    }

    private static void testModuleMetadata() {
        PeptidePropertyVoiceModule module = new PeptidePropertyVoiceModule();
        TestSupport.assertEquals("Peptide Property VOICE", module.getTabName(), "VOICE module tab name should be stable.");
        TestSupport.assertEquals("0.1.0", module.getVersion().toString(), "VOICE module version should be explicit.");
        TestSupport.assertEquals(
                ModuleClassification.BYFUNCTIONALITY_SIMPLE_TOOLS_INDEX,
                module.getCategory()[0],
                "VOICE module should advertise a simple tools classification."
        );
        TestSupport.printPass("VOICE module metadata");
    }

    private static void testCustomExamplesCoverBothAlgorithms() throws Exception {
        PeptidePropertyVoiceModule module = new PeptidePropertyVoiceModule();

        int exampleCount = (int) PeptidePropertyVoiceModule.class.getDeclaredMethod("getNumberOfExamples").invoke(module);
        TestSupport.assertEquals(2, exampleCount, "VOICE module should expose two curated examples.");

        String firstExample = (String) PeptidePropertyVoiceModule.class.getDeclaredMethod("getExampleText").invoke(module);
        String secondExample = (String) PeptidePropertyVoiceModule.class.getDeclaredMethod("getExampleText").invoke(module);

        TestSupport.assertTrue(firstExample.contains("$algorithm.id=mw"), "First VOICE example should demonstrate molecular-weight mode.");
        TestSupport.assertTrue(firstExample.contains("$sequence=MKWVTFISLLFLFSSAYS"), "First VOICE example should include the tutorial peptide sequence.");
        TestSupport.assertTrue(secondExample.contains("$algorithm.id=gravy"), "Second VOICE example should demonstrate GRAVY mode.");
        TestSupport.assertTrue(secondExample.contains("$sequence=VVVV"), "Second VOICE example should include a hydrophobic example sequence.");
        TestSupport.printPass("VOICE curated examples");
    }

    private static void testParameterRegistrationAndExecution() throws Exception {
        PeptidePropertyVoiceModule module = new PeptidePropertyVoiceModule();
        DefaultParamsAssignerAndParserHandler4VOICE parser = new DefaultParamsAssignerAndParserHandler4VOICE();
        module.setParameter(parser);

        String example = parser.getExampleString(module);
        TestSupport.assertTrue(example.contains("$algorithm.id"), "Example text should include the algorithm parameter.");
        TestSupport.assertTrue(example.contains("$sequence"), "Example text should include the sequence parameter.");

        String input = "$algorithm.id=mw\n$sequence=ACDE\n";
        module.execute(parser.getParameterParser().getOrganizedParameterGetter(input));

        List<String> lines = module.getLastOutputLines();
        TestSupport.assertEquals(2, lines.size(), "VOICE execution should produce a compact two-line output.");
        TestSupport.assertEquals("Algorithm: Molecular Weight | Length: 4 aa | Value: 0.44 kDa", lines.get(1), "VOICE execution should reuse the formatted result.");
        TestSupport.printPass("VOICE execution flow");
    }

    private static void testInvalidResidueIsRejected() throws Exception {
        PeptidePropertyVoiceModule module = new PeptidePropertyVoiceModule();
        DefaultParamsAssignerAndParserHandler4VOICE parser = new DefaultParamsAssignerAndParserHandler4VOICE();
        module.setParameter(parser);

        boolean failed = false;
        try {
            module.execute(parser.getParameterParser().getOrganizedParameterGetter("$algorithm.id=mw\n$sequence=ACDZ\n"));
        } catch (IllegalArgumentException ex) {
            failed = ex.getMessage().contains("Z");
        }
        TestSupport.assertTrue(failed, "VOICE execution should reject invalid residues.");
        TestSupport.printPass("VOICE invalid residue handling");
    }
}
