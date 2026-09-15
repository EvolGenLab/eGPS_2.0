package module.sequencelogo;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;
import org.jdesktop.swingx.painter.MattePainter;

import egps2.UnifiedAccessPoint;
import egps2.frame.ModuleFace;
import egps2.frame.MyFrame;
import egps2.frame.gui.EGPSMainGuiUtil;
import module.sequencelogo.gui.MakeSeqLogoJpanel;
import module.sequencelogo.gui.MakeSeqLogoThroughMEMEChipFilePanel;
import module.sequencelogo.gui.SequenceLogoViewControlPanel;
import module.sequencelogo.makesequencelogo.ResizableSequenceLogoPanel;
import egps2.modulei.IInformation;
import egps2.modulei.IModuleLoader;

/**
 * 
 * @ClassName: Main_makeSeqLogo
 * @Description: 绘制sequence logo的主类
 * @author zjw
 * @date 2024-04-28 03:19:59
 */
@SuppressWarnings("serial")
public class Main_makeSeqLogo extends ModuleFace {

	MakeSeqLogoController controller;
	private Font defaultFont;
	private JSplitPane jSplitPane;

	private JPanel rightJPanel;
	private JXTaskPaneContainer jxTaskPaneContainer;
	private SequenceLogoViewControlPanel viewControlPanel;

	private JScrollPane jScrollPanel = new JScrollPane();

	public Main_makeSeqLogo(IModuleLoader moduleLoader) {
		super(moduleLoader);
		controller = new MakeSeqLogoController(this);
		// 左侧控制栏和导入任务面板统一使用 eGPS 当前配置的默认字体。
		defaultFont = UnifiedAccessPoint.getLaunchProperty().getDefaultFont();
		this.setBackground(Color.WHITE);
		this.setLayout(new BorderLayout());

		jxTaskPaneContainer = new JXTaskPaneContainer();
		jxTaskPaneContainer.setBackground(Color.white);
		MattePainter mattePainter = new MattePainter(Color.white);
		jxTaskPaneContainer.setBackgroundPainter(mattePainter);

		MakeSeqLogoJpanel panel1 = new MakeSeqLogoJpanel(controller);
		JXTaskPane taskPane1 = new JXTaskPane();
		taskPane1.add(panel1);
		taskPane1.setFont(defaultFont);
		taskPane1.setTitle("Generate sequence logo");
		jxTaskPaneContainer.add(taskPane1);

		MakeSeqLogoThroughMEMEChipFilePanel panel2 = new MakeSeqLogoThroughMEMEChipFilePanel(controller);
		JXTaskPane taskPane2 = new JXTaskPane();
		taskPane2.add(panel2);
		taskPane2.setFont(defaultFont);
		taskPane2.setTitle("Generate sequence logo by MEME-ChIP out file");
		taskPane2.setCollapsed(true);
		jxTaskPaneContainer.add(taskPane2);
//		add((Component) jxTaskPaneContainer, "Center");


		jSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
		JPanel rightJPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g;
				EGPSMainGuiUtil.setupHighQualityRendering(g2d);
				EGPSMainGuiUtil.drawLetUserImportDataString(g2d);
			}
		};
		rightJPanel.setBackground(Color.white);
		this.setRightJPanel(rightJPanel);

		// 结果页采用与 Alignment view 一致的“左侧控制栏 + 右侧画布”水平分割结构。
		viewControlPanel = new SequenceLogoViewControlPanel(defaultFont, this::getActiveResizablePanel);
		JScrollPane leftScrollPane = new JScrollPane(viewControlPanel);
		leftScrollPane.setBorder(null);
		// 左侧控件跟随视口宽度伸缩，禁止出现会遮挡右侧内容的横向滚动条。
		leftScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		leftScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		leftScrollPane.getVerticalScrollBar().setUnitIncrement(16);
		leftScrollPane.setPreferredSize(new Dimension(300, 0));
		jSplitPane.setLeftComponent(leftScrollPane);
		jSplitPane.setRightComponent(jScrollPanel);
		jSplitPane.setBorder(null);
		jSplitPane.setDividerSize(8);
		jSplitPane.setOneTouchExpandable(true);
		jSplitPane.setResizeWeight(0.0);
		this.add(jSplitPane, BorderLayout.CENTER);
		// Default 模式随右侧视口宽高变化持续适配，包括窗口缩放和分隔线拖动。
		jScrollPanel.getViewport().addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent event) {
				ResizableSequenceLogoPanel activePanel = getActiveResizablePanel();
				if (activePanel != null) {
					SwingUtilities.invokeLater(activePanel::fitDefaultViewToViewport);
				}
			}
		});
		SwingUtilities.invokeLater(() -> jSplitPane.setDividerLocation(300));
	}

	public void setRightJPanel(JPanel rightJPanel) {
		this.rightJPanel = rightJPanel;
		jScrollPanel.setViewportView(rightJPanel);
		registerTabRefresh(rightJPanel);
		if (viewControlPanel != null) {
			SwingUtilities.invokeLater(() -> {
				ResizableSequenceLogoPanel activePanel = getActiveResizablePanel();
				if (activePanel != null) {
					activePanel.fitDefaultViewToViewport();
				}
				viewControlPanel.refreshFromTarget();
			});
		}
	}

	/**
	 * 查找右侧当前可见的可交互 Logo。
	 * MEME 多结果使用标签页时只返回当前选中项，避免控制到隐藏的 Logo。
	 */
	private ResizableSequenceLogoPanel getActiveResizablePanel() {
		return findResizablePanel(rightJPanel);
	}

	private ResizableSequenceLogoPanel findResizablePanel(Component component) {
		if (component instanceof ResizableSequenceLogoPanel) {
			return (ResizableSequenceLogoPanel) component;
		}
		if (component instanceof JTabbedPane) {
			return findResizablePanel(((JTabbedPane) component).getSelectedComponent());
		}
		if (component instanceof Container) {
			for (Component child : ((Container) component).getComponents()) {
				ResizableSequenceLogoPanel result = findResizablePanel(child);
				if (result != null) {
					return result;
				}
			}
		}
		return null;
	}

	/** 标签页切换后更新左侧宽高数值，使控制面板始终对应当前 Logo。 */
	private void registerTabRefresh(Component component) {
		if (component instanceof JTabbedPane) {
			((JTabbedPane) component).addChangeListener(e -> viewControlPanel.refreshFromTarget());
		}
		if (component instanceof Container) {
			for (Component child : ((Container) component).getComponents()) {
				registerTabRefresh(child);
			}
		}
	}

	public JPanel getRightJPanel() {
		return rightJPanel;
	}
	
	public JPanel getJxTaskPaneContainer() {
		return jxTaskPaneContainer;
	}
	
	public MakeSeqLogoController getController() {
		return controller;
	}

	@Override
	public boolean canImport() {
		return true;
	}

	@Override
	public String[] getFeatureNames() {
		return new String[] { "Plot the sequence logo" };
	}

	@Override
	public void importData() {

		MyFrame instanceFrame = UnifiedAccessPoint.getInstanceFrame();
		JDialog jDialog = new JDialog(instanceFrame);
		jDialog.setTitle("Import Data");
		JScrollPane jScrollPane = new JScrollPane(jxTaskPaneContainer);
		jScrollPane.setBorder(null);
		jDialog.add(jScrollPane, BorderLayout.CENTER);

		EGPSMainGuiUtil.addEscapeListener(jDialog);

		jDialog.setSize(800, 700);
		jDialog.setLocationRelativeTo(instanceFrame);
		jDialog.setVisible(true);

	}

	@Override
	public boolean canExport() {
		return true;
	}

	@Override
	public void exportData() {
		SwingUtilities.invokeLater(() -> {
			controller.saveViewPanelAs();
		});
	}

	@Override
	protected void initializeGraphics() {
		importData();
	}

	@Override
	public IInformation getModuleInfo() {
		IInformation iInformation = new IInformation() {

			@Override
			public String getWhatDataInvoked() {
				return "The data is loading from the import dialog.";
			}

			@Override
			public String getSummaryOfResults() {
				return "The functionality is powered by the eGPS software.";
			}
		};
		return iInformation;
	}
	
}


