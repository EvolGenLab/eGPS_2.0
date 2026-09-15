package core;

import java.util.Map;
import java.util.Set;

final class AminoAcidTables {

    static final double WATER_MASS_DA = 18.015;

    static final Map<Character, Double> RESIDUE_MASS_DA = Map.ofEntries(
            Map.entry('A', 71.08),
            Map.entry('R', 156.19),
            Map.entry('N', 114.10),
            Map.entry('D', 115.09),
            Map.entry('C', 103.15),
            Map.entry('E', 129.12),
            Map.entry('Q', 128.13),
            Map.entry('G', 57.05),
            Map.entry('H', 137.14),
            Map.entry('I', 113.16),
            Map.entry('L', 113.16),
            Map.entry('K', 128.17),
            Map.entry('M', 131.19),
            Map.entry('F', 147.18),
            Map.entry('P', 97.12),
            Map.entry('S', 87.08),
            Map.entry('T', 101.11),
            Map.entry('W', 186.21),
            Map.entry('Y', 163.18),
            Map.entry('V', 99.13)
    );

    static final Map<Character, Double> KYTE_DOOLITTLE = Map.ofEntries(
            Map.entry('A', 1.8),
            Map.entry('R', -4.5),
            Map.entry('N', -3.5),
            Map.entry('D', -3.5),
            Map.entry('C', 2.5),
            Map.entry('Q', -3.5),
            Map.entry('E', -3.5),
            Map.entry('G', -0.4),
            Map.entry('H', -3.2),
            Map.entry('I', 4.5),
            Map.entry('L', 3.8),
            Map.entry('K', -3.9),
            Map.entry('M', 1.9),
            Map.entry('F', 2.8),
            Map.entry('P', -1.6),
            Map.entry('S', -0.8),
            Map.entry('T', -0.7),
            Map.entry('W', -0.9),
            Map.entry('Y', -1.3),
            Map.entry('V', 4.2)
    );

    static final Set<Character> CANONICAL_RESIDUES = RESIDUE_MASS_DA.keySet();

    private AminoAcidTables() {
    }
}
