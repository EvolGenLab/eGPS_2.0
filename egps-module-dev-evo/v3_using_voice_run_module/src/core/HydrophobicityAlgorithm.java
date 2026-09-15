package core;

public final class HydrophobicityAlgorithm implements PeptidePropertyAlgorithm {

    public static final String ID = "gravy";
    public static final String NAME = "GRAVY (Hydrophobicity)";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public PropertyResult calculate(String normalizedSequence) {
        if (normalizedSequence == null || normalizedSequence.isEmpty()) {
            return new PropertyResult(NAME, 0, 0.0, "", 3);
        }

        double totalScore = 0.0;
        for (char residue : normalizedSequence.toCharArray()) {
            totalScore += AminoAcidTables.KYTE_DOOLITTLE.get(residue);
        }

        return new PropertyResult(NAME, normalizedSequence.length(), totalScore / normalizedSequence.length(), "", 3);
    }
}
