package egps2.panels.pref;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

import egps2.UnifiedAccessPoint;
import egps2.panels.FontAppearancePanel;

@SuppressWarnings("serial")
/**
 * DialogFontPanel manages dialog-related font settings
 */
public class DialogFontPanel extends FontPreferencePage {

	private FontAppearancePanel titleFontPanel;
	private FontAppearancePanel contentFontPanel;
	private FontAppearancePanel buttonFontPanel;

	private String title = "Dialogs";

	public DialogFontPanel(Font dialogTitleFont, Font dialogContentFont, Font dialogButtonFont) {
		super("Dialogs");

		String[] availableFamilyList = GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getAvailableFontFamilyNames();

		titleFontPanel = new FontAppearancePanel("Titles",
				UnifiedAccessPoint.getResourceString("Pref.font.description.dialog.title"), availableFamilyList,
				dialogTitleFont);
		add(titleFontPanel);

		contentFontPanel = new FontAppearancePanel("Messages",
				UnifiedAccessPoint.getResourceString("Pref.font.description.dialog.content"), availableFamilyList,
				dialogContentFont);
		add(contentFontPanel);

		buttonFontPanel = new FontAppearancePanel("Buttons",
				UnifiedAccessPoint.getResourceString("Pref.font.description.dialog.button"), availableFamilyList,
				dialogButtonFont);
		add(buttonFontPanel);
	}

	public Font getTitleFont() {
		return titleFontPanel.getExampleLabel().getFont();
	}

	public Font getContentFont() {
		return contentFontPanel.getExampleLabel().getFont();
	}

	public Font getButtonFont() {
		return buttonFontPanel.getExampleLabel().getFont();
	}

	@Override
	public String toString() {
		return this.title;
	}
}
