package egps2.panels.pref;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

import egps2.UnifiedAccessPoint;
import egps2.panels.FontAppearancePanel;

@SuppressWarnings("serial")
/**
 * DataDisplayFontPanel manages data display component font settings
 */
public class DataDisplayFontPanel extends FontPreferencePage {

	private FontAppearancePanel tableFontPanel;
	private FontAppearancePanel tableHeaderFontPanel;
	private FontAppearancePanel listFontPanel;
	private FontAppearancePanel treeFontPanel;

	private String title = "Data views";

	public DataDisplayFontPanel(Font tableFont, Font tableHeaderFont, Font listFont, Font treeFont) {
		super("Data views");

		String[] availableFamilyList = GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getAvailableFontFamilyNames();

		tableFontPanel = new FontAppearancePanel("Table cells",
				UnifiedAccessPoint.getResourceString("Pref.font.description.data.table"), availableFamilyList, tableFont);
		add(tableFontPanel);

		tableHeaderFontPanel = new FontAppearancePanel("Table headers",
				UnifiedAccessPoint.getResourceString("Pref.font.description.data.table.header"), availableFamilyList,
				tableHeaderFont);
		add(tableHeaderFontPanel);

		listFontPanel = new FontAppearancePanel("Lists",
				UnifiedAccessPoint.getResourceString("Pref.font.description.data.list"), availableFamilyList, listFont);
		add(listFontPanel);

		treeFontPanel = new FontAppearancePanel("Trees",
				UnifiedAccessPoint.getResourceString("Pref.font.description.data.tree"), availableFamilyList, treeFont);
		add(treeFontPanel);
	}

	public Font getTableFont() {
		return tableFontPanel.getExampleLabel().getFont();
	}

	public Font getTableHeaderFont() {
		return tableHeaderFontPanel.getExampleLabel().getFont();
	}

	public Font getListFont() {
		return listFontPanel.getExampleLabel().getFont();
	}

	public Font getTreeFont() {
		return treeFontPanel.getExampleLabel().getFont();
	}

	@Override
	public String toString() {
		return this.title;
	}
}
