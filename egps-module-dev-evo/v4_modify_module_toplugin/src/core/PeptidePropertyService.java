package core;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PeptidePropertyService {

    private final Map<String, PeptidePropertyAlgorithm> algorithmsById;

    public static PeptidePropertyService createDefault() {
        return new PeptidePropertyService(List.of(
                new MolecularWeightAlgorithm(),
                new HydrophobicityAlgorithm()
        ));
    }

    public PeptidePropertyService(List<PeptidePropertyAlgorithm> algorithms) {
        this.algorithmsById = new LinkedHashMap<>();
        for (PeptidePropertyAlgorithm algorithm : algorithms) {
            this.algorithmsById.put(algorithm.getId(), algorithm);
        }
    }

    public PropertyResult calculate(String algorithmId, String rawSequence) {
        PeptidePropertyAlgorithm algorithm = algorithmsById.get(algorithmId);
        if (algorithm == null) {
            throw new IllegalArgumentException("Unknown algorithm id: " + algorithmId);
        }

        String normalizedSequence = SequenceNormalizer.normalize(rawSequence);
        return algorithm.calculate(normalizedSequence);
    }

    public List<PeptidePropertyAlgorithm> getAlgorithms() {
        return List.copyOf(algorithmsById.values());
    }
}
