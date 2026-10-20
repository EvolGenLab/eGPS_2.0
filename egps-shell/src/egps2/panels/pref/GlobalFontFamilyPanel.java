package egps2.panels.pref;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import egps2.LaunchProperty;
import egps2.UnifiedAccessPoint;

/** Preference page for changing the family of all shell-level fonts at once. */
@SuppressWarnings("serial")
public class GlobalFontFamilyPanel extends JPanel {

    private final JComboBox<String> fontFamilyComboBox;

    public GlobalFontFamilyPanel(String selectedFamily, Consumer<String> familyChangeListener) {
        LaunchProperty launchProperty = UnifiedAccessPoint.getLaunchProperty();
        String[] availableFamilies = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        JPanel content = new JPanel(new GridBagLayout());
        String description = UnifiedAccessPoint.getResourceString("Pref.font.global.description");
        String tooltip = UnifiedAccessPoint.getResourceString("Pref.font.global.tooltip");
        content.setToolTipText(tooltip);
        content.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.lightGray, 1),
                UnifiedAccessPoint.getResourceString("Pref.font.global.name"), TitledBorder.LEFT,
                TitledBorder.TOP, launchProperty.getDefaultTitleFont()));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(launchProperty.getDefaultFont());
        descriptionLabel.setToolTipText(tooltip);

        JLabel familyLabel = new JLabel(UnifiedAccessPoint.getResourceString("Pref.font.family.name"));
        familyLabel.setFont(launchProperty.getDefaultFont());
        familyLabel.setToolTipText(tooltip);

        fontFamilyComboBox = new JComboBox<>();
        for (String family : availableFamilies) {
            fontFamilyComboBox.addItem(family);
        }
        fontFamilyComboBox.setFont(launchProperty.getDefaultFont());
        fontFamilyComboBox.setToolTipText(tooltip);
        if (selectedFamily != null) {
            fontFamilyComboBox.setSelectedItem(selectedFamily);
        }
        fontFamilyComboBox.addActionListener(e -> {
            Object selected = fontFamilyComboBox.getSelectedItem();
            if (selected != null) {
                familyChangeListener.accept(selected.toString());
            }
        });

        GridBagConstraints descriptionConstraints = new GridBagConstraints();
        descriptionConstraints.gridx = 0;
        descriptionConstraints.gridy = 0;
        descriptionConstraints.gridwidth = 2;
        descriptionConstraints.fill = GridBagConstraints.HORIZONTAL;
        descriptionConstraints.anchor = GridBagConstraints.WEST;
        descriptionConstraints.insets = new Insets(5, 5, 8, 5);
        content.add(descriptionLabel, descriptionConstraints);

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = 1;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(5, 5, 5, 5);
        content.add(familyLabel, labelConstraints);

        GridBagConstraints comboConstraints = new GridBagConstraints();
        comboConstraints.gridx = 1;
        comboConstraints.gridy = 1;
        comboConstraints.anchor = GridBagConstraints.WEST;
        comboConstraints.fill = GridBagConstraints.HORIZONTAL;
        comboConstraints.weightx = 1;
        comboConstraints.insets = new Insets(5, 5, 5, 5);
        content.add(fontFamilyComboBox, comboConstraints);

        setLayout(new BorderLayout());
        add(content, BorderLayout.CENTER);
        setBorder(null);
        setToolTipText(tooltip);
    }

    public String getSelectedFamily() {
        Object selected = fontFamilyComboBox.getSelectedItem();
        return selected == null ? null : selected.toString();
    }

    public void setSelectedFamily(String fontFamily) {
        fontFamilyComboBox.setSelectedItem(fontFamily);
    }
}
