package egps2.panels;

import java.awt.Font;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;

import egps2.LaunchProperty;
import egps2.UnifiedAccessPoint;
import egps2.panels.pref.FontPreferencePage;
import net.miginfocom.swing.MigLayout;

/** A compact font editor with a live preview. */
@SuppressWarnings("serial")
public class FontAppearancePanel extends JPanel {

	private final JComboBox<Integer> fontSizeComboBox = new JComboBox<>();
	private final JComboBox<String> fontFamilyComboBox;
	private final JComboBox<String> fontStyleComboBox;
	private final JLabel exampleLabel;

	public FontAppearancePanel(String name, String[] availableFamilyList, Font exampleFont) {
		this(name, "", availableFamilyList, exampleFont);
	}

	public FontAppearancePanel(String name, String description, String[] availableFamilyList, Font exampleFont) {
		super(new MigLayout("insets 0, fillx, wrap 3, gapy 6",
				"[grow,fill,0:180:][fill,110:125:][fill,55:65:]"));
		LaunchProperty property = UnifiedAccessPoint.getLaunchProperty();
		setName(name);
		String tooltip = UnifiedAccessPoint.getResourceString("Pref.font.tooltip");
		String detail = description == null || description.isBlank() ? tooltip :
				"<html>" + description + "<br>" + tooltip.replace("<html>", "").replace("</html>", "") + "</html>";
		setToolTipText(detail);

		JLabel title = new JLabel(name);
		title.setFont(property.getDefaultTitleFont());
		title.setToolTipText(detail);
		add(title, "span 3");
		if (description != null && !description.isBlank()) {
			JTextArea usage = FontPreferencePage.description(description);
			usage.setToolTipText(detail);
			add(usage, "span 3, growx, wmin 0");
		}
		for (String key : new String[] { "family", "style", "size" }) {
			JLabel label = new JLabel(UnifiedAccessPoint.getResourceString("Pref.font." + key + ".name"));
			label.setFont(property.getDefaultFont());
			add(label);
		}

		fontFamilyComboBox = new JComboBox<>(availableFamilyList);
		fontFamilyComboBox.setPrototypeDisplayValue("Microsoft YaHei UI");
		fontFamilyComboBox.setSelectedItem(exampleFont.getFamily());
		fontStyleComboBox = new JComboBox<>(new String[] { "Regular", "Bold", "Italic", "Bold italic" });
		fontStyleComboBox.setSelectedIndex(exampleFont.getStyle());
		for (int size = 4; size < 30; size++) {
			fontSizeComboBox.addItem(size);
		}
		if (exampleFont.getSize() < 4 || exampleFont.getSize() >= 30) {
			fontSizeComboBox.addItem(exampleFont.getSize());
		}
		fontSizeComboBox.setSelectedItem(exampleFont.getSize());
		for (JComboBox<?> combo : new JComboBox<?>[] { fontFamilyComboBox, fontStyleComboBox, fontSizeComboBox }) {
			combo.setFont(property.getDefaultFont());
			combo.setToolTipText(detail);
			add(combo, "growx, wmin 0");
		}

		exampleLabel = new JLabel(UnifiedAccessPoint.getResourceString("Pref.font.sample"));
		exampleLabel.setFont(exampleFont);
		exampleLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
		exampleLabel.setToolTipText(exampleLabel.getText());
		add(exampleLabel, "span 3, growx, wmin 0");
		add(new JSeparator(), "span 3, growx, gaptop 4");

		ActionListener listener = e -> {
			exampleLabel.setFont(new Font((String) fontFamilyComboBox.getSelectedItem(),
					fontStyleComboBox.getSelectedIndex(), (Integer) fontSizeComboBox.getSelectedItem()));
			revalidate();
		};
		fontFamilyComboBox.addActionListener(listener);
		fontStyleComboBox.addActionListener(listener);
		fontSizeComboBox.addActionListener(listener);
	}

	public JLabel getExampleLabel() {
		return exampleLabel;
	}

	public void setFontFamily(String fontFamily) {
		fontFamilyComboBox.setSelectedItem(fontFamily);
	}
}
