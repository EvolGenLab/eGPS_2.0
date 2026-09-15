package core;

import java.util.Locale;

public final class SequenceNormalizer {

    private SequenceNormalizer() {
    }

    public static String normalize(String rawSequence) {
        if (rawSequence == null) {
            throw new IllegalArgumentException("Sequence is required.");
        }

        StringBuilder normalized = new StringBuilder();
        for (char residue : rawSequence.toUpperCase(Locale.US).toCharArray()) {
            if (Character.isWhitespace(residue)) {
                continue;
            }
            if (!AminoAcidTables.CANONICAL_RESIDUES.contains(residue)) {
                throw new IllegalArgumentException(
                        "Unsupported residue '" + residue + "'. Allowed residues: ACDEFGHIKLMNPQRSTVWY."
                );
            }
            normalized.append(residue);
        }

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Sequence is empty after removing whitespace.");
        }

        return normalized.toString();
    }
}
