package voice;

import core.PeptidePropertyService;
import core.PropertyResult;

import java.util.List;

final class PeptidePropertyVoiceExecution {

    private final PeptidePropertyService service;

    PeptidePropertyVoiceExecution(PeptidePropertyService service) {
        this.service = service;
    }

    static PeptidePropertyVoiceExecution createDefault() {
        return new PeptidePropertyVoiceExecution(PeptidePropertyService.createDefault());
    }

    List<String> run(String algorithmId, String rawSequence) {
        PropertyResult result = service.calculate(algorithmId, rawSequence);
        return List.of(
                "Peptide Property VOICE execution finished.",
                result.formatDisplay()
        );
    }
}
