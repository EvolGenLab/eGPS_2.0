package egps2.panels;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

import egps2.panels.pref.FontPreferencePage;

@SuppressWarnings("serial")
/**
 * SubTextPanelNode is a reusable Swing panel or dialog within eGPS.
 */
public class SubTextPanelNode extends FontPreferencePage{
	
	private FontAppearancePanel upComp;
	private FontAppearancePanel downComp;
	
	private String title;
	
	public SubTextPanelNode(String upTitle, String downTitle,Font titleFont ,Font defaultFont) {
		this(upTitle, "", downTitle, "", titleFont, defaultFont);
	}

	public SubTextPanelNode(String upTitle, String upDescription, String downTitle, String downDescription,
			Font titleFont, Font defaultFont) {
		super(null);

		String[] availableFamilyList = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		upComp = new FontAppearancePanel(upTitle, upDescription, availableFamilyList, titleFont );
		add(upComp);
		downComp = new FontAppearancePanel(downTitle, downDescription, availableFamilyList, defaultFont);
		add(downComp);
	}
	
	public Font getUpFont() {
		return upComp.getExampleLabel().getFont();
	}
	
	public Font getDownFont() {
		return downComp.getExampleLabel().getFont();
	}

	@Override
	public String toString() {
		return this.title;
	}
	
	public void setTitle(String title) {
		this.title = title;
		setPageTitle(title);
	}
	
	
}
