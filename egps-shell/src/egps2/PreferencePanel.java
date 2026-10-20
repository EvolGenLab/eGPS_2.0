package egps2;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import org.jdesktop.swingx.JXTree;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import egps2.panels.FontAppearancePanel;
import egps2.panels.SubTextPanelNode;
import egps2.panels.pref.ComponentFontPanel;
import egps2.panels.pref.DataDisplayFontPanel;
import egps2.panels.pref.DialogFontPanel;
import egps2.panels.pref.GlobalFontFamilyPanel;
import egps2.panels.pref.HtmlDocumentPanel;
import egps2.panels.pref.IconSizePrefJPanel;
import egps2.panels.pref.InputFontPanel;
import egps2.panels.pref.LanguageSettingPanel;
import egps2.panels.pref.LookAndFeelPanel;
import egps2.panels.pref.TestDataDirPanel;
import egps2.panels.pref.TextAntiAliasPanel;

/** Global preferences, grouped by purpose. */
public class PreferencePanel extends JPanel implements TreeSelectionListener {

	private static final long serialVersionUID = 1258237703985293775L;
	private static final Logger log = LoggerFactory.getLogger(PreferencePanel.class);
	/** Last page within this application run; never written to user configuration. */
	private static String lastSelectedPreferencePage;
	private final JXTree tree;
	private final JScrollPane rightJScrollPane;
	private final LaunchProperty launchProperty;
	private final List<FontAppearancePanel> appearanceFontPanels = new ArrayList<>();
	private GlobalFontFamilyPanel globalFontFamilyPanel;
	private SubTextPanelNode moduleFontPanel;
	private SubTextPanelNode menuFontPanel;
	private SubTextPanelNode tabFontPanel;
	private DefaultMutableTreeNode fontsCategory;
	private boolean globalFontFamilyChanged;

	public PreferencePanel(LaunchProperty launchProperty) {
		super(new BorderLayout());
		this.launchProperty = launchProperty;
		DefaultMutableTreeNode root = new DefaultMutableTreeNode();
		DefaultMutableTreeNode defaultNode = createNodes(root);
		tree = new JXTree(root, true);
		tree.setRootVisible(false);
		tree.setShowsRootHandles(true);
		tree.setFont(launchProperty.getDefaultTitleFont());
		tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		tree.expandAll();
		tree.setExpandsSelectedPaths(true);
		TreePath initialPath = new TreePath(defaultNode.getPath());
		for (int row = 0; row < tree.getRowCount(); row++) {
			TreePath path = tree.getPathForRow(row);
			Object page = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
			if (page instanceof JPanel && page.toString().equals(lastSelectedPreferencePage)) {
				initialPath = path;
				break;
			}
		}
		tree.setSelectionPath(initialPath);
		JPanel page = (JPanel) ((DefaultMutableTreeNode) initialPath.getLastPathComponent()).getUserObject();
		rightJScrollPane = new JScrollPane(page);
		tree.addTreeSelectionListener(this);
		JScrollPane treeView = new JScrollPane(tree);
		JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeView, rightJScrollPane);
		splitPane.setBorder(null);
		rightJScrollPane.setMinimumSize(new Dimension(100, 50));
		treeView.setMinimumSize(new Dimension(100, 50));
		splitPane.setDividerLocation(190);
		splitPane.setPreferredSize(new Dimension(700, 500));
		add(splitPane, BorderLayout.CENTER);
	}

	@Override
	public void valueChanged(TreeSelectionEvent event) {
		DefaultMutableTreeNode node = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
		if (node != null && node.getUserObject() instanceof JPanel) {
			JPanel page = (JPanel) node.getUserObject();
			lastSelectedPreferencePage = page.toString();
			rightJScrollPane.setViewportView(page);
			rightJScrollPane.getVerticalScrollBar().setValue(0);
			rightJScrollPane.revalidate();
		}
	}

	private DefaultMutableTreeNode addPage(DefaultMutableTreeNode category, JPanel page) {
		DefaultMutableTreeNode node = new DefaultMutableTreeNode(page, false);
		category.add(node);
		return node;
	}

	private DefaultMutableTreeNode createNodes(DefaultMutableTreeNode root) {
		fontsCategory = new DefaultMutableTreeNode("Fonts");
		root.add(fontsCategory);
		globalFontFamilyPanel = new GlobalFontFamilyPanel(launchProperty.getGlobalFontFamily(),
				this::applyGlobalFontFamilyToPanels);
		DefaultMutableTreeNode defaultNode = addPage(fontsCategory, globalFontFamilyPanel);

		moduleFontPanel = new SubTextPanelNode("Titles",
				UnifiedAccessPoint.getResourceString("Pref.font.description.module.title"), "Body text",
				UnifiedAccessPoint.getResourceString("Pref.font.description.module.text"),
				launchProperty.getDefaultTitleFont(), launchProperty.getDefaultFont());
		moduleFontPanel.setTitle("Modules");
		addPage(fontsCategory, moduleFontPanel);
		menuFontPanel = new SubTextPanelNode("Menu bar",
				UnifiedAccessPoint.getResourceString("Pref.font.description.menu.first"), "Menu items",
				UnifiedAccessPoint.getResourceString("Pref.font.description.menu.second"),
				launchProperty.getMenuFistLevelFont(), launchProperty.getMenuSecondLevelFont());
		menuFontPanel.setTitle("Menus");
		addPage(fontsCategory, menuFontPanel);
		tabFontPanel = new SubTextPanelNode("Selected tab",
				UnifiedAccessPoint.getResourceString("Pref.font.description.tab.selected"), "Other tabs",
				UnifiedAccessPoint.getResourceString("Pref.font.description.tab.unselected"),
				launchProperty.getSelectedTabTitleFont(), launchProperty.getUnSelectedTabTitleFont());
		tabFontPanel.setTitle("Tabs");
		addPage(fontsCategory, tabFontPanel);
		addPage(fontsCategory, new HtmlDocumentPanel(launchProperty));
		addPage(fontsCategory, new DialogFontPanel(launchProperty.getDialogTitleFont(),
				launchProperty.getDialogContentFont(), launchProperty.getDialogButtonFont()));
		addPage(fontsCategory, new ComponentFontPanel(launchProperty.getLabelFont(),
				launchProperty.getButtonFont(), launchProperty.getCheckBoxFont()));
		addPage(fontsCategory, new InputFontPanel(launchProperty.getTextFieldFont(),
				launchProperty.getTextAreaFont(), launchProperty.getComboBoxFont()));
		addPage(fontsCategory, new DataDisplayFontPanel(launchProperty.getTableFont(),
				launchProperty.getTableHeaderFont(), launchProperty.getListFont(), launchProperty.getTreeFont()));
		for (int i = 0; i < fontsCategory.getChildCount(); i++) {
			collectFontAppearancePanels((Container) ((DefaultMutableTreeNode) fontsCategory.getChildAt(i)).getUserObject());
		}

		DefaultMutableTreeNode appearance = new DefaultMutableTreeNode("Appearance");
		root.add(appearance);
		addPage(appearance, new LookAndFeelPanel());
		addPage(appearance, new IconSizePrefJPanel(launchProperty));
		DefaultMutableTreeNode graphics = new DefaultMutableTreeNode("Graphics");
		root.add(graphics);
		addPage(graphics, new TextAntiAliasPanel());
		addPage(graphics, new LanguageSettingPanel());
		DefaultMutableTreeNode storage = new DefaultMutableTreeNode("Storage");
		root.add(storage);
		addPage(storage, new TestDataDirPanel(launchProperty));
		return defaultNode;
	}

	private void collectFontAppearancePanels(Container container) {
		if (container instanceof FontAppearancePanel) {
			appearanceFontPanels.add((FontAppearancePanel) container);
			return;
		}
		for (Component component : container.getComponents()) {
			if (component instanceof Container) {
				collectFontAppearancePanels((Container) component);
			}
		}
	}

	private void applyGlobalFontFamilyToPanels(String fontFamily) {
		globalFontFamilyChanged = true;
		for (FontAppearancePanel panel : appearanceFontPanels) {
			panel.setFontFamily(fontFamily);
		}
	}

	GlobalFontFamilyPanel getGlobalFontFamilyPanel() {
		return globalFontFamilyPanel;
	}

	List<FontAppearancePanel> getAppearanceFontPanels() {
		return appearanceFontPanels;
	}

	public void restoreToDefaults() {
		launchProperty.setRestoreToDefault(true);
	}

	public void applyAndClose() {
		applyAppearanceFontSettings();
		applyOtherSettings();
		launchProperty.applyFontsToUIManager();
		SwingUtilities.updateComponentTreeUI(UnifiedAccessPoint.getInstanceFrame());
		try {
			launchProperty.saveTheProperties(false);
		} catch (IOException e) {
			log.error("Unable to save preferences", e);
		}
	}

	void applyOtherSettings() {
		DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();
		var nodes = root.depthFirstEnumeration();
		while (nodes.hasMoreElements()) {
			Object page = ((DefaultMutableTreeNode) nodes.nextElement()).getUserObject();
			if (page instanceof IconSizePrefJPanel) {
				IconSizePrefJPanel panel = (IconSizePrefJPanel) page;
				Dimension icons = panel.getDefaultIconSize();
				Dimension tabs = panel.getTabIconSize();
				launchProperty.setIconHeight((byte) icons.height);
				launchProperty.setIconWidth((byte) icons.width);
				launchProperty.setTabIconHeight((byte) tabs.height);
				launchProperty.setTabIconWidth((byte) tabs.width);
			} else if (page instanceof TextAntiAliasPanel) {
				launchProperty.initializeAntialiasOption();
			} else if (page instanceof TestDataDirPanel) {
				launchProperty.setTestDataDir(((TestDataDirPanel) page).getTestDataDir());
			}
		}
	}

	void applyAppearanceFontSettings() {
		if (globalFontFamilyChanged) {
			launchProperty.applyGlobalFontFamily(globalFontFamilyPanel.getSelectedFamily());
		}
		launchProperty.setDefaultTitleFont(moduleFontPanel.getUpFont());
		launchProperty.setDefaultFont(moduleFontPanel.getDownFont());
		launchProperty.setMenuFistLevelFont(menuFontPanel.getUpFont());
		launchProperty.setMenuSecondLevelFont(menuFontPanel.getDownFont());
		launchProperty.setSelectedTabTitleFont(tabFontPanel.getUpFont());
		launchProperty.setUnSelectedTabTitleFont(tabFontPanel.getDownFont());
		for (int i = 0; i < fontsCategory.getChildCount(); i++) {
			Object page = ((DefaultMutableTreeNode) fontsCategory.getChildAt(i)).getUserObject();
			if (page instanceof HtmlDocumentPanel) {
				launchProperty.setDocumentFont(((HtmlDocumentPanel) page).getUpFont());
			} else if (page instanceof DialogFontPanel) {
				DialogFontPanel panel = (DialogFontPanel) page;
				launchProperty.setDialogTitleFont(panel.getTitleFont());
				launchProperty.setDialogContentFont(panel.getContentFont());
				launchProperty.setDialogButtonFont(panel.getButtonFont());
			} else if (page instanceof ComponentFontPanel) {
				ComponentFontPanel panel = (ComponentFontPanel) page;
				launchProperty.setLabelFont(panel.getLabelFont());
				launchProperty.setButtonFont(panel.getButtonFont());
				launchProperty.setCheckBoxFont(panel.getCheckBoxFont());
			} else if (page instanceof InputFontPanel) {
				InputFontPanel panel = (InputFontPanel) page;
				launchProperty.setTextFieldFont(panel.getTextFieldFont());
				launchProperty.setTextAreaFont(panel.getTextAreaFont());
				launchProperty.setComboBoxFont(panel.getComboBoxFont());
			} else if (page instanceof DataDisplayFontPanel) {
				DataDisplayFontPanel panel = (DataDisplayFontPanel) page;
				launchProperty.setTableFont(panel.getTableFont());
				launchProperty.setTableHeaderFont(panel.getTableHeaderFont());
				launchProperty.setListFont(panel.getListFont());
				launchProperty.setTreeFont(panel.getTreeFont());
			}
		}
	}
}
