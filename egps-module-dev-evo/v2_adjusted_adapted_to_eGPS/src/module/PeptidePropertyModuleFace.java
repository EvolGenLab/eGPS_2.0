package module;

import core.HydrophobicityAlgorithm;
import core.MolecularWeightAlgorithm;
import core.PeptidePropertyAlgorithm;
import core.PeptidePropertyService;
import core.PropertyResult;
import egps2.frame.ModuleFace;
import egps2.modulei.IModuleLoader;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("serial")
public final class PeptidePropertyModuleFace extends ModuleFace {

    private final PeptidePropertyService service;
    private final Map<String, String> algorithmIdByComboLabel;
    private final JTextArea inputArea;
    private final JComboBox<String> algorithmComboBox;
    private final JButton calculateButton;
    private final JLabel resultLabel;

    private PropertyResult lastResult;

    PeptidePropertyModuleFace(IModuleLoader moduleLoader) {
        super(moduleLoader);
        this.service = PeptidePropertyService.createDefault();
        this.algorithmIdByComboLabel = new LinkedHashMap<>();

        setOpaque(true);
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setPreferredSize(new Dimension(760, 420));

        JLabel titleLabel = new JLabel("Peptide / Protein Property eGPS Module");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        JLabel inputLabel = new JLabel("Input Amino Acid Sequence");
        JLabel helperLabel = new JLabel("Whitespace is ignored. Allowed residues: ACDEFGHIKLMNPQRSTVWY");
        helperLabel.setForeground(new Color(100, 100, 100));

        inputArea = new JTextArea(10, 40);
        inputArea.setName("inputSequenceArea");
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        inputArea.setText("MKWVTFISLLFLFSSAYS");

        for (PeptidePropertyAlgorithm algorithm : service.getAlgorithms()) {
            algorithmIdByComboLabel.put(toComboLabel(algorithm), algorithm.getId());
        }

        algorithmComboBox = new JComboBox<>(algorithmIdByComboLabel.keySet().toArray(String[]::new));
        algorithmComboBox.setName("algorithmComboBox");

        calculateButton = new JButton("Calculate");
        calculateButton.setName("calculateButton");
        calculateButton.addActionListener(event -> computeAndDisplay());

        resultLabel = new JLabel("Algorithm: - | Length: 0 aa | Value: -");
        resultLabel.setName("resultLabel");
        resultLabel.setOpaque(true);
        resultLabel.setBackground(new Color(245, 248, 255));
        resultLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(inputLabel);
        topPanel.add(Box.createVerticalStrut(4));
        topPanel.add(helperLabel);

        JPanel controlPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        controlPanel.setOpaque(false);
        controlPanel.add(algorithmComboBox);
        controlPanel.add(calculateButton);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.add(controlPanel, BorderLayout.NORTH);
        bottomPanel.add(resultLabel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(inputArea), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void setInputSequence(String sequence) {
        inputArea.setText(sequence == null ? "" : sequence);
    }

    public void selectAlgorithm(String displayName) {
        algorithmComboBox.setSelectedItem(displayName);
    }

    public void clickCalculate() {
        calculateButton.doClick();
    }

    public String getResultText() {
        return resultLabel.getText();
    }

    public PropertyResult getLastResult() {
        return lastResult;
    }

    public BufferedImage renderToImage(int width, int height) {
        setSize(width, height);
        setPreferredSize(new Dimension(width, height));
        validateRecursively(this);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    @Override
    protected void initializeGraphics() {
    }

    @Override
    public boolean canImport() {
        return false;
    }

    @Override
    public void importData() {
    }

    @Override
    public boolean canExport() {
        return false;
    }

    @Override
    public void exportData() {
    }

    private void computeAndDisplay() {
        String comboLabel = (String) algorithmComboBox.getSelectedItem();
        String algorithmId = algorithmIdByComboLabel.get(comboLabel);
        try {
            lastResult = service.calculate(algorithmId, inputArea.getText());
            resultLabel.setBackground(new Color(245, 248, 255));
            resultLabel.setForeground(Color.BLACK);
            resultLabel.setText(lastResult.formatDisplay());
        } catch (IllegalArgumentException ex) {
            lastResult = null;
            resultLabel.setBackground(new Color(255, 243, 243));
            resultLabel.setForeground(new Color(160, 30, 30));
            resultLabel.setText("Error: " + ex.getMessage());
        }
    }

    private static String toComboLabel(PeptidePropertyAlgorithm algorithm) {
        if (MolecularWeightAlgorithm.ID.equals(algorithm.getId())) {
            return "Molecular Weight (kDa)";
        }
        if (HydrophobicityAlgorithm.ID.equals(algorithm.getId())) {
            return "GRAVY (Hydrophobicity)";
        }
        return algorithm.getName();
    }

    private static void validateRecursively(Component component) {
        if (component instanceof java.awt.Container container) {
            container.doLayout();
            for (Component child : container.getComponents()) {
                child.setVisible(true);
                validateRecursively(child);
            }
            container.validate();
        }
    }
}
