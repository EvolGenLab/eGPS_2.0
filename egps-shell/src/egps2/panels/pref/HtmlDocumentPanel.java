package egps2.panels.pref;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JCheckBox;

import egps2.LaunchProperty;
import egps2.UnifiedAccessPoint;
import egps2.panels.FontAppearancePanel;

@SuppressWarnings("serial")
/**
 * HtmlDocumentPanel is a reusable Swing panel or dialog within eGPS.
 */
public class HtmlDocumentPanel extends FontPreferencePage implements ActionListener{

	private LaunchProperty launchProperty;

	private FontAppearancePanel upComp;
	
	private String title = "Documents";
	
	public Font getUpFont() {
		return upComp.getExampleLabel().getFont();
	}

	public HtmlDocumentPanel(LaunchProperty launchProperty) {
		
		super("Documents");

		String[] availableFamilyList = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		upComp = new FontAppearancePanel("Document text",
				UnifiedAccessPoint.getResourceString("Pref.font.description.document"), availableFamilyList,
				launchProperty.getDocumentFont());
		
		add(upComp);
		
		this.launchProperty = launchProperty;
		
	}
	

	@Override
	public String toString() {
		return title;
	}


	@Override
	public void actionPerformed(ActionEvent e) {
		JCheckBox source = (JCheckBox) e.getSource();
		launchProperty.setShould_auto_click_import(source.isSelected());
		
	}

}
