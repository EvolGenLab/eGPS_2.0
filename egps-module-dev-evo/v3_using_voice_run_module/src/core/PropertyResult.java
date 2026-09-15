package core;

import java.util.Locale;

public record PropertyResult(
        String algorithmName,
        int sequenceLengthAa,
        double value,
        String unit,
        int displayPrecision
) {

    public String formatDisplay() {
        String valueText = String.format(Locale.US, "%." + displayPrecision + "f", value);
        if (unit == null || unit.isBlank()) {
            return String.format(
                    Locale.US,
                    "Algorithm: %s | Length: %d aa | Value: %s",
                    algorithmName,
                    sequenceLengthAa,
                    valueText
            );
        }

        return String.format(
                Locale.US,
                "Algorithm: %s | Length: %d aa | Value: %s %s",
                algorithmName,
                sequenceLengthAa,
                valueText,
                unit
        );
    }
}
