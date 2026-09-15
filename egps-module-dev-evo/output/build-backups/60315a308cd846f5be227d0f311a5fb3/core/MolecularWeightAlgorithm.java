package core;

public final class MolecularWeightAlgorithm implements PeptidePropertyAlgorithm {

    public static final String ID = "mw";
    public static final String NAME = "Molecular Weight";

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
            return new PropertyResult(NAME, 0, 0.0, "kDa", 2);
        }

        double totalMassDa = AminoAcidTables.WATER_MASS_DA;
        for (char residue : normalizedSequence.toCharArray()) {
            totalMassDa += AminoAcidTables.RESIDUE_MASS_DA.get(residue);
        }

        return new PropertyResult(NAME, normalizedSequence.length(), totalMassDa / 1000.0, "kDa", 2);
    }
}
