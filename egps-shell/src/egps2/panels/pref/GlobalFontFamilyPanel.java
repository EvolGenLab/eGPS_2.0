package egps2.panels.pref;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import egps2.LaunchProperty;
import egps2.UnifiedAccessPoint;

/** Preference page for changing the family of all shell-level fonts at once. */
@SuppressWarnings("serial")
public class GlobalFontFamilyPanel extends FontPreferencePage {

	private final JComboBox<String> fontFamilyComboBox;

	public GlobalFontFamilyPanel(String selectedFamily, Consumer<String> familyChangeListener) {
		super(UnifiedAccessPoint.getResourceString("Pref.font.global.name"));
		LaunchProperty property = UnifiedAccessPoint.getLaunchProperty();
		String tooltip = UnifiedAccessPoint.getResourceString("Pref.font.global.tooltip");
		JTextArea description = description(UnifiedAccessPoint.getResourceString("Pref.font.global.description"));
		description.setToolTipText(tooltip);
		add(description, "growx, wmin 0, gapbottom 0");

		JLabel familyLabel = new JLabel(UnifiedAccessPoint.getResourceString("Pref.font.global.family.name"));
		familyLabel.setFont(property.getDefaultFont());
		add(familyLabel, "gapbottom 0");
		fontFamilyComboBox = new JComboBox<>(GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getAvailableFontFamilyNames());
		fontFamilyComboBox.setFont(property.getDefaultFont());
		fontFamilyComboBox.setPrototypeDisplayValue("Microsoft YaHei UI");
		fontFamilyComboBox.setSelectedItem(selectedFamily);
		fontFamilyComboBox.setToolTipText(tooltip);
		familyLabel.setLabelFor(fontFamilyComboBox);
		add(fontFamilyComboBox, "growx, wmin 0, gaptop -16");

		JLabel previewTitle = new JLabel(UnifiedAccessPoint.getResourceString("Pref.font.example.name"));
		previewTitle.setFont(property.getDefaultTitleFont());
		add(previewTitle, "gapbottom 0");
		JLabel preview = new JLabel(UnifiedAccessPoint.getResourceString("Pref.font.sample"));
		preview.setFont(new Font(selectedFamily, Font.PLAIN, property.getDefaultFont().getSize()));
		preview.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
		add(preview, "growx, wmin 0, gaptop -12");
		fontFamilyComboBox.addActionListener(e -> {
			String family = getSelectedFamily();
			if (family != null) {
				preview.setFont(new Font(family, preview.getFont().getStyle(), preview.getFont().getSize()));
				familyChangeListener.accept(family);
				revalidate();
			}
		});
	}

	public String getSelectedFamily() {
		return (String) fontFamilyComboBox.getSelectedItem();
	}

	public void setSelectedFamily(String fontFamily) {
		fontFamilyComboBox.setSelectedItem(fontFamily);
	}

	@Override
	public String toString() {
		return UnifiedAccessPoint.getResourceString("Pref.font.global.name");
	}
}
