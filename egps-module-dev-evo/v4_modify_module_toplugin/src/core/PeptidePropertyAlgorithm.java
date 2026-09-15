package core;

public interface PeptidePropertyAlgorithm {

    String getId();

    String getName();

    PropertyResult calculate(String normalizedSequence);
}
