package test;

import egps2.frame.DefaultParamsAssignerAndParserHandler4VOICE;
import egps2.modulei.ModuleClassification;
import plugin.PeptidePropertyVoicePlugin;

import java.util.List;

public final class PluginModuleExecutionTestMain {

    private PluginModuleExecutionTestMain() {
    }

    public static void main(String[] args) throws Exception {
        testModuleMetadata();
        testExamplesCoverBothAlgorithms();
        testParameterRegistrationAndExecution();
        testInvalidResidueIsRejected();

        System.out.println("PluginModuleExecutionTestMain finished successfully.");
    }

    private static void testModuleMetadata() {
        PeptidePropertyVoicePlugin plugin = new PeptidePropertyVoicePlugin();
        TestSupport.assertEquals("Peptide Property VOICE", plugin.getTabName(), "Plugin tab name should stay aligned with v3.");
        TestSupport.assertEquals("0.1.0", plugin.getVersion().toString(), "Plugin version should be explicit.");
        TestSupport.assertEquals(
                ModuleClassification.BYFUNCTIONALITY_SIMPLE_TOOLS_INDEX,
                plugin.getCategory()[0],
                "Plugin should advertise a simple tools classification."
        );
        TestSupport.printPass("Plugin metadata");
    }

    private static void testExamplesCoverBothAlgorithms() throws Exception {
        PeptidePropertyVoicePlugin plugin = new PeptidePropertyVoicePlugin();

        int exampleCount = (int) invoke(plugin, "getNumberOfExamples", new Class<?>[0]);
        TestSupport.assertEquals(2, exampleCount, "Plugin should expose two curated examples.");

        String firstExample = (String) invoke(plugin, "getExampleText", new Class<?>[0]);
        String secondExample = (String) invoke(plugin, "getExampleText", new Class<?>[0]);

        TestSupport.assertTrue(firstExample.contains("$algorithm.id=mw"), "First plugin example should demonstrate molecular-weight mode.");
        TestSupport.assertTrue(secondExample.contains("$algorithm.id=gravy"), "Second plugin example should demonstrate GRAVY mode.");
        TestSupport.printPass("Plugin curated examples");
    }

    private static void testParameterRegistrationAndExecution() throws Exception {
        PeptidePropertyVoicePlugin plugin = new PeptidePropertyVoicePlugin();
        DefaultParamsAssignerAndParserHandler4VOICE parser = new DefaultParamsAssignerAndParserHandler4VOICE();
        invoke(
                plugin,
                "setParameter",
                new Class<?>[]{egps2.builtin.modules.voice.bean.AbstractParamsAssignerAndParser4VOICE.class},
                parser
        );

        String input = "$algorithm.id=mw\n$sequence=ACDE\n";
        invoke(
                plugin,
                "execute",
                new Class<?>[]{egps2.builtin.modules.voice.fastmodvoice.OrganizedParameterGetter.class},
                parser.getParameterParser().getOrganizedParameterGetter(input)
        );

        List<String> lines = plugin.getLastOutputLines();
        TestSupport.assertEquals(2, lines.size(), "Plugin execution should produce a compact two-line output.");
        TestSupport.assertEquals("Algorithm: Molecular Weight | Length: 4 aa | Value: 0.44 kDa", lines.get(1), "Plugin execution should reuse the formatted result.");
        TestSupport.printPass("Plugin execution flow");
    }

    private static void testInvalidResidueIsRejected() throws Exception {
        PeptidePropertyVoicePlugin plugin = new PeptidePropertyVoicePlugin();
        DefaultParamsAssignerAndParserHandler4VOICE parser = new DefaultParamsAssignerAndParserHandler4VOICE();
        invoke(
                plugin,
                "setParameter",
                new Class<?>[]{egps2.builtin.modules.voice.bean.AbstractParamsAssignerAndParser4VOICE.class},
                parser
        );

        boolean failed = false;
        try {
            invoke(
                    plugin,
                    "execute",
                    new Class<?>[]{egps2.builtin.modules.voice.fastmodvoice.OrganizedParameterGetter.class},
                    parser.getParameterParser().getOrganizedParameterGetter("$algorithm.id=mw\n$sequence=ACDZ\n")
            );
        } catch (IllegalArgumentException ex) {
            failed = ex.getMessage().contains("Z");
        } catch (java.lang.reflect.InvocationTargetException ex) {
            failed = ex.getCause() instanceof IllegalArgumentException
                    && ex.getCause().getMessage() != null
                    && ex.getCause().getMessage().contains("Z");
        }
        TestSupport.assertTrue(failed, "Plugin execution should reject invalid residues.");
        TestSupport.printPass("Plugin invalid residue handling");
    }

    private static Object invoke(Object target, String methodName, Class<?>[] parameterTypes, Object... args) throws Exception {
        java.lang.reflect.Method method = PeptidePropertyVoicePlugin.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method.invoke(target, args);
    }
}
