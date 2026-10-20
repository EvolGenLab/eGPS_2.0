package egps2.panels.pref;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

import egps2.UnifiedAccessPoint;
import egps2.panels.FontAppearancePanel;

@SuppressWarnings("serial")
/**
 * ComponentFontPanel manages component-related font settings
 */
public class ComponentFontPanel extends FontPreferencePage {

	private FontAppearancePanel labelFontPanel;
	private FontAppearancePanel buttonFontPanel;
	private FontAppearancePanel checkBoxFontPanel;

	private String title = "Controls";

	public ComponentFontPanel(Font labelFont, Font buttonFont, Font checkBoxFont) {
		super("Controls");

		String[] availableFamilyList = GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getAvailableFontFamilyNames();

		labelFontPanel = new FontAppearancePanel("Labels",
				UnifiedAccessPoint.getResourceString("Pref.font.description.component.label"), availableFamilyList,
				labelFont);
		add(labelFontPanel);

		buttonFontPanel = new FontAppearancePanel("Buttons",
				UnifiedAccessPoint.getResourceString("Pref.font.description.component.button"), availableFamilyList,
				buttonFont);
		add(buttonFontPanel);

		checkBoxFontPanel = new FontAppearancePanel("Checkboxes and radio buttons",
				UnifiedAccessPoint.getResourceString("Pref.font.description.component.checkbox"), availableFamilyList,
				checkBoxFont);
		add(checkBoxFontPanel);
	}

	public Font getLabelFont() {
		return labelFontPanel.getExampleLabel().getFont();
	}

	public Font getButtonFont() {
		return buttonFontPanel.getExampleLabel().getFont();
	}

	public Font getCheckBoxFont() {
		return checkBoxFontPanel.getExampleLabel().getFont();
	}

	@Override
	public String toString() {
		return this.title;
	}
}
