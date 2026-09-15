package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class PeptidePropertyCalculatorApp {

    private PeptidePropertyCalculatorApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("fit_for_bio");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(PeptidePropertyCalculatorPanel.createDefaultPanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
