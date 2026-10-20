package egps2;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;

import egps2.panels.FontAppearancePanel;
import egps2.panels.SubTextPanelNode;
import egps2.panels.pref.FontPreferencePage;
import egps2.panels.pref.IconSizePrefJPanel;
import egps2.panels.pref.TestDataDirPanel;
import egps2.panels.pref.TextAntiAliasPanel;

/** Behavioral regression and rendered evidence for the independent Fonts category. */
public class FontPreferencesTest {

	private static final String[] PAGES = { "All fonts", "Modules", "Menus", "Tabs", "Documents",
			"Dialogs", "Controls", "Text input", "Data views" };

	public static void main(String[] args) throws Exception {
		String scaleName = args.length == 0 ? "1" : args[0];
		Path temp = Path.of("temp");
		Files.createDirectories(temp);
		System.setProperty("user.home", Files.createTempDirectory(temp, "font-preferences-home-").toAbsolutePath().toString());
		Locale.setDefault(Locale.ENGLISH);
		UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		Launcher.lafPrepare();
		LaunchProperty property = UnifiedAccessPoint.getLaunchProperty();
		property.applyFontsToUIManager();
		Path evidence = Path.of("logs", "font-preferences", scaleName);
		Files.createDirectories(evidence);
		SwingUtilities.invokeAndWait(() -> {
			try {
				checkNavigationAndCancellation(property);
				checkOtherSettings(property);
				renderPages(property, evidence);
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		});
		System.out.println("FontPreferencesTest passed at UI scale " + scaleName + "; evidence: " + evidence);
	}

	private static void checkNavigationAndCancellation(LaunchProperty property) {
		PreferencePanel panel = new PreferencePanel(property);
		JTree tree = find(panel, JTree.class).getFirst();
		DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();
		check(root.getChildCount() == 4, "Expected Fonts, Appearance, Graphics, Storage.");
		check(root.getChildAt(0).toString().equals("Fonts"), "Fonts must be the first category.");
		DefaultMutableTreeNode fonts = (DefaultMutableTreeNode) root.getFirstChild();
		check(fonts.getChildCount() == PAGES.length, "Font page count changed.");
		for (int i = 0; i < PAGES.length; i++) {
			check(fonts.getChildAt(i).toString().equals(PAGES[i]), "Unexpected font page name.");
		}
		check(tree.getLastSelectedPathComponent().toString().equals("All fonts"), "Initial page must be All fonts.");
		check(root.getChildAt(1).getChildCount() == 2, "Appearance must contain only theme and icon settings.");

		Font originalTable = property.getTableFont();
		Font originalHidden = property.getProgressBarFont();
		String originalGlobal = property.getGlobalFontFamily();
		panel.getGlobalFontFamilyPanel().setSelectedFamily("Serif");
		check(property.getTableFont().equals(originalTable), "Pending font edits changed live settings.");
		check(property.getProgressBarFont().equals(originalHidden), "Pending global font changed hidden settings.");
		check(property.getGlobalFontFamily().equals(originalGlobal), "Pending family was stored before Apply.");
		tree.setSelectionPath(new TreePath(((DefaultMutableTreeNode) fonts.getLastChild()).getPath()));
		PreferencePanel reopened = new PreferencePanel(property);
		check(find(reopened, JTree.class).getFirst().getLastSelectedPathComponent().toString().equals("Data views"),
				"Last visited page was not restored.");
		check(reopened.getGlobalFontFamilyPanel().getSelectedFamily().equals(originalGlobal), "Cancelled family leaked into the next dialog.");
		Font tableEditor = reopened.getAppearanceFontPanels().stream().filter(p -> p.getName().equals("Table cells"))
				.findFirst().orElseThrow().getExampleLabel().getFont();
		check(tableEditor.equals(originalTable), "Cancelled individual edit leaked into the next dialog.");
		Font customHidden = new Font("Monospaced", Font.BOLD, 17);
		property.setProgressBarFont(customHidden);
		reopened.applyAppearanceFontSettings();
		check(property.getProgressBarFont().equals(customHidden), "Unchanged global choice overwrote a hidden font.");

		// Labels and category order must not control where values are saved.
		PreferencePanel renamed = new PreferencePanel(property);
		JTree renamedTree = find(renamed, JTree.class).getFirst();
		DefaultMutableTreeNode renamedRoot = (DefaultMutableTreeNode) renamedTree.getModel().getRoot();
		DefaultMutableTreeNode renamedFonts = (DefaultMutableTreeNode) renamedRoot.getFirstChild();
		SubTextPanelNode modules = (SubTextPanelNode) ((DefaultMutableTreeNode) renamedFonts.getChildAt(1)).getUserObject();
		modules.setTitle("Renamed module page");
		find(modules, FontAppearancePanel.class).getFirst().setFontFamily("Monospaced");
		renamedRoot.remove(renamedFonts);
		renamedRoot.add(renamedFonts);
		renamed.applyAppearanceFontSettings();
		check(property.getDefaultTitleFont().getFamily().equals("Monospaced"), "Saving depends on page label or category order.");
	}

	private static void checkOtherSettings(LaunchProperty property) {
		PreferencePanel panel = new PreferencePanel(property);
		JTree tree = find(panel, JTree.class).getFirst();
		DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();
		List<Object> pages = new ArrayList<>();
		root.depthFirstEnumeration().asIterator().forEachRemaining(n -> pages.add(((DefaultMutableTreeNode) n).getUserObject()));
		IconSizePrefJPanel icons = (IconSizePrefJPanel) pages.stream().filter(IconSizePrefJPanel.class::isInstance).findFirst().orElseThrow();
		List<JSpinner> spinners = find(icons, JSpinner.class);
		for (int i = 0; i < spinners.size(); i++) {
			spinners.get(i).setValue(Byte.valueOf((byte) (30 + i)));
		}
		TestDataDirPanel storage = (TestDataDirPanel) pages.stream().filter(TestDataDirPanel.class::isInstance).findFirst().orElseThrow();
		String directory = Path.of("temp", "preference-test-data").toAbsolutePath().toString();
		find(storage, JTextField.class).getFirst().setText(directory);
		TextAntiAliasPanel graphics = (TextAntiAliasPanel) pages.stream().filter(TextAntiAliasPanel.class::isInstance).findFirst().orElseThrow();
		find(graphics, JComboBox.class).getFirst().setSelectedItem("TEXT_ANTIALIAS_OFF");
		// Reordering categories reproduces the old hardcoded-index failure.
		DefaultMutableTreeNode first = (DefaultMutableTreeNode) root.getFirstChild();
		root.remove(first);
		root.add(first);
		panel.applyOtherSettings();
		check(property.getIconHeight() == 30 && property.getIconWidth() == 31, "Default icon values not applied.");
		check(property.getTabIconHeight() == 32 && property.getTabIconWidth() == 33, "Tab icon values not applied.");
		check(property.getTestDataDir().equals(directory), "Storage page was skipped.");
		check(property.getantialiasOption().equals("TEXT_ANTIALIAS_OFF"), "Antialias choice lost.");
		check(property.getGraphicsTextAntialiasObj() == RenderingHints.VALUE_TEXT_ANTIALIAS_OFF, "Antialias value not initialized.");
	}

	private static void renderPages(LaunchProperty property, Path evidence) throws Exception {
		// Use fresh normal defaults for visual evidence, independently of mutation tests.
		LaunchProperty defaults = new LaunchProperty();
		property.setDefaultFont(defaults.getDefaultFont());
		property.setDefaultTitleFont(defaults.getDefaultTitleFont());
		defaults.applyFontsToUIManager();
		PreferencePanel preferences = new PreferencePanel(defaults);
		JTree tree = find(preferences, JTree.class).getFirst();
		DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();
		DefaultMutableTreeNode fonts = (DefaultMutableTreeNode) root.getFirstChild();
		JDialog dialog = new JDialog();
		dialog.setTitle("Font preferences verification");
		dialog.add(preferences);
		JPanel footer = new JPanel(new BorderLayout());
		JPanel left = new JPanel();
		left.add(new JButton("Restore Defaults"));
		left.add(new JButton("Show Configuration"));
		JPanel right = new JPanel();
		right.add(new JButton("Cancel"));
		right.add(new JButton("Apply and close"));
		footer.add(left, BorderLayout.WEST);
		footer.add(right, BorderLayout.EAST);
		dialog.add(footer, BorderLayout.SOUTH);
		dialog.setSize(800, 600);
		dialog.addNotify();
		try {
			for (int i = 0; i < PAGES.length; i++) {
				DefaultMutableTreeNode node = (DefaultMutableTreeNode) fonts.getChildAt(i);
				tree.setSelectionPath(new TreePath(node.getPath()));
				dialog.validate();
				layoutRecursively(dialog);
				FontPreferencePage page = (FontPreferencePage) node.getUserObject();
				JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, page);
				check(page.getWidth() == scroll.getViewport().getWidth(), "Font page does not follow viewport width: " + PAGES[i]);
				check(!scroll.getHorizontalScrollBar().isVisible(), "Horizontal scrollbar on " + PAGES[i]);
				check(page.getComponent(0).getY() <= 20, "Heading not top aligned: " + PAGES[i]);
				for (JComboBox<?> combo : find(page, JComboBox.class)) {
					check(combo.getWidth() >= 40 && combo.getHeight() > 0, "Collapsed font control on " + PAGES[i]);
				}
				for (JTextArea text : find(page, JTextArea.class)) {
					check(text.getLineWrap(), "Description cannot wrap.");
					check(text.getHeight() >= text.getPreferredSize().height, "Description clipped: " + text.getText());
				}
				for (FontAppearancePanel editor : find(page, FontAppearancePanel.class)) {
					List<JComboBox> controls = find(editor, JComboBox.class);
					for (int c = 1; c < controls.size(); c++) {
						check(controls.get(c - 1).getX() + controls.get(c - 1).getWidth() <= controls.get(c).getX(), "Overlapping controls.");
					}
				}
				double scale = dialog.getGraphicsConfiguration().getDefaultTransform().getScaleX();
				Component canvas = dialog.getRootPane();
				BufferedImage image = new BufferedImage((int) Math.ceil(canvas.getWidth() * scale),
						(int) Math.ceil(canvas.getHeight() * scale), BufferedImage.TYPE_INT_RGB);
				Graphics2D graphics = image.createGraphics();
				graphics.scale(scale, scale);
				canvas.printAll(graphics);
				graphics.dispose();
				ImageIO.write(image, "png", evidence.resolve(PAGES[i].toLowerCase(Locale.ROOT).replace(' ', '-') + ".png").toFile());
			}
		} finally {
			dialog.dispose();
		}
	}

	private static void layoutRecursively(Container container) {
		container.doLayout();
		for (Component child : container.getComponents()) {
			if (child instanceof Container) {
				layoutRecursively((Container) child);
			}
		}
	}

	private static <T> List<T> find(Container container, Class<T> type) {
		List<T> result = new ArrayList<>();
		for (Component component : container.getComponents()) {
			if (type.isInstance(component)) {
				result.add(type.cast(component));
			}
			if (component instanceof Container) {
				result.addAll(find((Container) component, type));
			}
		}
		return result;
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
