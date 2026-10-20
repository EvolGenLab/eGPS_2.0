package egps2.panels.pref;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

import egps2.UnifiedAccessPoint;
import egps2.panels.FontAppearancePanel;

@SuppressWarnings("serial")
/**
 * InputFontPanel manages input component font settings
 */
public class InputFontPanel extends FontPreferencePage {

	private FontAppearancePanel textFieldFontPanel;
	private FontAppearancePanel textAreaFontPanel;
	private FontAppearancePanel comboBoxFontPanel;

	private String title = "Text input";

	public InputFontPanel(Font textFieldFont, Font textAreaFont, Font comboBoxFont) {
		super("Text input");

		String[] availableFamilyList = GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getAvailableFontFamilyNames();

		textFieldFontPanel = new FontAppearancePanel("Text fields",
				UnifiedAccessPoint.getResourceString("Pref.font.description.input.textfield"), availableFamilyList,
				textFieldFont);
		add(textFieldFontPanel);

		textAreaFontPanel = new FontAppearancePanel("Text areas",
				UnifiedAccessPoint.getResourceString("Pref.font.description.input.textarea"), availableFamilyList, textAreaFont);
		add(textAreaFontPanel);

		comboBoxFontPanel = new FontAppearancePanel("Drop-down lists",
				UnifiedAccessPoint.getResourceString("Pref.font.description.input.combobox"), availableFamilyList,
				comboBoxFont);
		add(comboBoxFontPanel);
	}

	public Font getTextFieldFont() {
		return textFieldFontPanel.getExampleLabel().getFont();
	}

	public Font getTextAreaFont() {
		return textAreaFontPanel.getExampleLabel().getFont();
	}

	public Font getComboBoxFont() {
		return comboBoxFontPanel.getExampleLabel().getFont();
	}

	@Override
	public String toString() {
		return this.title;
	}
}
