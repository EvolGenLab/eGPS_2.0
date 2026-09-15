package plugin;

import egps2.builtin.modules.voice.bean.AbstractParamsAssignerAndParser4VOICE;
import egps2.builtin.modules.voice.fastmodvoice.OrganizedParameterGetter;
import egps2.builtin.modules.voice.fastmodvoice.TabModuleFaceOfVoice;
import egps2.modulei.ModuleClassification;
import egps2.modulei.ModuleVersion;

import java.util.List;

@SuppressWarnings("serial")
public final class PeptidePropertyVoicePlugin extends TabModuleFaceOfVoice {

    private final PeptidePropertyPluginExecution execution;
    private int exampleIndex = 0;
    private List<String> lastOutputLines = List.of();

    public PeptidePropertyVoicePlugin() {
        this(PeptidePropertyPluginExecution.createDefault());
    }

    PeptidePropertyVoicePlugin(PeptidePropertyPluginExecution execution) {
        this.execution = execution;
        this.showPrompt = false;
    }

    @Override
    protected void setParameter(AbstractParamsAssignerAndParser4VOICE mapProducer) {
        mapProducer.addKeyValueEntryBean("algorithm.id", "mw", "Supported values: mw, gravy");
        mapProducer.addKeyValueEntryBean("sequence", "MKWVTFISLLFLFSSAYS", "Input amino-acid sequence.");
    }

    @Override
    protected int getNumberOfExamples() {
        return 2;
    }

    @Override
    protected String getExampleText() {
        String example;
        if (exampleIndex == 0) {
            example = """
                    ### Module name: Peptide Property VOICE # See the right question label for help.###
                    # Supported values: mw, gravy
                    $algorithm.id=mw

                    # Input amino-acid sequence.
                    $sequence=MKWVTFISLLFLFSSAYS
                    """;
        } else {
            example = """
                    ### Module name: Peptide Property VOICE # See the right question label for help.###
                    # Supported values: mw, gravy
                    $algorithm.id=gravy

                    # Input amino-acid sequence.
                    $sequence=VVVV
                    """;
        }

        exampleIndex++;
        if (exampleIndex >= getNumberOfExamples()) {
            exampleIndex = 0;
        }
        return example;
    }

    @Override
    protected void execute(OrganizedParameterGetter o) {
        String algorithmId = o.getSimplifiedString("algorithm.id");
        String sequence = o.getSimplifiedString("sequence");
        lastOutputLines = List.copyOf(execution.run(algorithmId, sequence));
        setText4Console(lastOutputLines);
    }

    public List<String> getLastOutputLines() {
        return lastOutputLines;
    }

    @Override
    public String getTabName() {
        return "Peptide Property VOICE";
    }

    @Override
    public String getShortDescription() {
        return "Pluginized VOICE-style peptide and protein property calculator for eGPS.";
    }

    @Override
    public int[] getCategory() {
        return ModuleClassification.getOneModuleClassification(
                ModuleClassification.BYFUNCTIONALITY_SIMPLE_TOOLS_INDEX,
                ModuleClassification.BYAPPLICATION_PROTEOMICS_INDEX,
                ModuleClassification.BYCOMPLEXITY_LEVEL_1_INDEX,
                ModuleClassification.BYDEPENDENCY_voice_INVOKED
        );
    }

    @Override
    public ModuleVersion getVersion() {
        return new ModuleVersion(0, 1, 0);
    }
}
