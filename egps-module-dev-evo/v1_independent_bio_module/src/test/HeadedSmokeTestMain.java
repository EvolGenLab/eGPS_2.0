package test;

import app.PeptidePropertyCalculatorPanel;
import core.PeptidePropertyService;
import core.PropertyResult;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicReference;

public final class HeadedSmokeTestMain {

    private static final long DEMO_PAUSE_MILLIS = 1800L;

    private HeadedSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        TestSupport.assertTrue(!GraphicsEnvironment.isHeadless(), "Headed smoke test requires a desktop environment.");

        AtomicReference<JFrame> frameRef = new AtomicReference<>();
        AtomicReference<PeptidePropertyCalculatorPanel> panelRef = new AtomicReference<>();

        try {
            SwingUtilities.invokeAndWait(() -> {
                PeptidePropertyCalculatorPanel panel = PeptidePropertyCalculatorPanel.createDefaultPanel();
                JFrame frame = new JFrame("Headed Smoke Test");
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setLayout(new BorderLayout());
                frame.add(panel, BorderLayout.CENTER);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                panelRef.set(panel);
                frameRef.set(frame);
            });

            PeptidePropertyCalculatorPanel panel = panelRef.get();
            PeptidePropertyService service = PeptidePropertyService.createDefault();
            PropertyResult expected = service.calculate("gravy", "VVVV");

            SwingUtilities.invokeAndWait(() -> {
                panel.setInputSequence("VVVV");
                panel.selectAlgorithm("GRAVY (Hydrophobicity)");
                panel.clickCalculate();
            });

            Thread.sleep(DEMO_PAUSE_MILLIS);

            TestSupport.assertEquals(
                    expected.formatDisplay(),
                    panel.getResultText(),
                    "Headed smoke test should show the expected result."
            );

            TestSupport.printPass("Headed smoke test");
            System.out.println("HeadedSmokeTestMain finished successfully.");
        } finally {
            JFrame frame = frameRef.get();
            if (frame != null) {
                SwingUtilities.invokeAndWait(frame::dispose);
            }
        }
    }
}
