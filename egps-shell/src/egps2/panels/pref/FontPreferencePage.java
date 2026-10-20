package egps2.panels.pref;

import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.JTextArea;
import javax.swing.UIManager;

import egps2.UnifiedAccessPoint;
import net.miginfocom.swing.MigLayout;

/** Shared, top-aligned layout for the font preference pages. */
@SuppressWarnings("serial")
public class FontPreferencePage extends JPanel implements Scrollable {

	private final JLabel heading = new JLabel();

	public FontPreferencePage(String title) {
		super(new MigLayout("insets 16, fillx, wrap 1, gapy 20", "[grow,fill]"));
		heading.setFont(UnifiedAccessPoint.getLaunchProperty().getDefaultTitleFont());
		setPageTitle(title);
		add(heading, "gapbottom 0");
	}

	protected void setPageTitle(String title) {
		heading.setText(title);
		heading.setVisible(title != null && !title.isBlank());
	}

	/** A wrapping secondary label, without a text editor's border or focus. */
	public static JTextArea description(String text) {
		JTextArea label = new JTextArea(text);
		label.setFont(UnifiedAccessPoint.getLaunchProperty().getDefaultFont());
		label.setForeground(UIManager.getColor("Label.disabledForeground"));
		label.setEditable(false);
		label.setFocusable(false);
		label.setOpaque(false);
		label.setLineWrap(true);
		label.setWrapStyleWord(true);
		label.setBorder(null);
		return label;
	}

	@Override
	public Dimension getPreferredScrollableViewportSize() {
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
		return 20;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
		return Math.max(20, visibleRect.height - 20);
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return false;
	}
}
