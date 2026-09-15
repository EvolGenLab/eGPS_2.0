package plugin;

import core.PeptidePropertyService;
import core.PropertyResult;

import java.util.List;

final class PeptidePropertyPluginExecution {

    private final PeptidePropertyService service;

    PeptidePropertyPluginExecution(PeptidePropertyService service) {
        this.service = service;
    }

    static PeptidePropertyPluginExecution createDefault() {
        return new PeptidePropertyPluginExecution(PeptidePropertyService.createDefault());
    }

    List<String> run(String algorithmId, String rawSequence) {
        PropertyResult result = service.calculate(algorithmId, rawSequence);
        return List.of(
                "Peptide Property VOICE execution finished.",
                result.formatDisplay()
        );
    }
}
