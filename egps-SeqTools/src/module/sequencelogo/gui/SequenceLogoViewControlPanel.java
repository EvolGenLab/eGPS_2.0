package module.sequencelogo.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.function.Supplier;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;

import module.sequencelogo.makesequencelogo.MakeSequenceLogo;
import module.sequencelogo.makesequencelogo.ResizableSequenceLogoPanel;
import module.sequencelogo.makesequencelogo.SequenceLogoColorScheme;

/**
 * Sequence Logo 结果页左侧样式控制面板。
 * 使用与 Alignment view 相同的 JXTaskPane 结构，所有选项只作用于当前显示的 Logo。
 */
@SuppressWarnings("serial")
public class SequenceLogoViewControlPanel extends JPanel implements Scrollable {

	private final Supplier<ResizableSequenceLogoPanel> targetSupplier;
	private final JComboBox<String> unitsComboBox;
	private final JComboBox<String> abscissaAngleComboBox;
	private final JComboBox<String> logoSizeComboBox;
	private final SequenceLogoColorSchemeSelector colorSchemeSelector;
	private final JButton resetViewButton;
	private final JSpinner horizontalAxisWidthSpinner;
	private final JSpinner verticalAxisWidthSpinner;
	private final JSpinner axisAnnotationFontSizeSpinner;
	private final JCheckBox showTitleCheckBox;
	private final JTextField titleTextField;
	private final JSpinner titleFontSizeSpinner;
	// 切换 Logo 时会把目标值写回控件；同步期间禁止监听器反向修改目标。
	private boolean synchronizing;

	public SequenceLogoViewControlPanel(Font defaultFont,
			Supplier<ResizableSequenceLogoPanel> targetSupplier) {
		this.targetSupplier = targetSupplier;
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);

		JXTaskPaneContainer taskPaneContainer = new JXTaskPaneContainer();
		taskPaneContainer.setBackground(Color.WHITE);
		taskPaneContainer.setBackgroundPainter(null);

		JXTaskPane logoTaskPane = new JXTaskPane();
		logoTaskPane.setFont(defaultFont);
		logoTaskPane.setTitle("Logo settings");
		JPanel logoPanel = createOptionPanel();

		unitsComboBox = new JComboBox<>(new String[] { "Bits", "Probability" });
		abscissaAngleComboBox = new JComboBox<>(new String[] { "Horizontal", "Vertical" });
		logoSizeComboBox = new JComboBox<>(
				new String[] { "Default", "100", "150", "200", "250", "300", "350", "400" });
		unitsComboBox.setFont(defaultFont);
		abscissaAngleComboBox.setFont(defaultFont);
		logoSizeComboBox.setFont(defaultFont);
		// 配色选择完成（包括 Custom 弹窗确认）后立即更新当前 Logo。
		colorSchemeSelector = new SequenceLogoColorSchemeSelector(defaultFont, this::applyColorScheme);
		colorSchemeSelector.useFlexibleWidth();
		addRow(logoPanel, "Units", unitsComboBox, 0, defaultFont);
		addRow(logoPanel, "Abscissa angle", abscissaAngleComboBox, 1, defaultFont);
		addRow(logoPanel, "Logo size", logoSizeComboBox, 2, defaultFont);
		addRow(logoPanel, "Color scheme", colorSchemeSelector, 3, defaultFont);
		resetViewButton = new JButton("Reset view");
		resetViewButton.setFont(defaultFont);
		// Reset view 是操作按钮，文字使用按钮常规的居中对齐。
		resetViewButton.setHorizontalAlignment(SwingConstants.CENTER);
		GridBagConstraints resetConstraints = new GridBagConstraints();
		resetConstraints.gridx = 0;
		// 前四项采用“标签一行、控件一行”，因此按钮从第 8 行开始。
		resetConstraints.gridy = 8;
		resetConstraints.gridwidth = 2;
		resetConstraints.fill = GridBagConstraints.HORIZONTAL;
		resetConstraints.insets = new Insets(4, 0, 0, 0);
		logoPanel.add(resetViewButton, resetConstraints);
		logoTaskPane.add(logoPanel);
		taskPaneContainer.add(logoTaskPane);

		JXTaskPane axesTaskPane = new JXTaskPane();
		axesTaskPane.setFont(defaultFont);
		axesTaskPane.setTitle("Coordinate axes");
		JPanel axesPanel = createOptionPanel();

		horizontalAxisWidthSpinner = new JSpinner(new SpinnerNumberModel(3.0, 0.5, 20.0, 0.5));
		verticalAxisWidthSpinner = new JSpinner(new SpinnerNumberModel(3.0, 0.5, 20.0, 0.5));
		axisAnnotationFontSizeSpinner = new JSpinner(new SpinnerNumberModel(30, 6, 120, 1));
		alignSpinnerTextLeft(horizontalAxisWidthSpinner);
		alignSpinnerTextLeft(verticalAxisWidthSpinner);
		alignSpinnerTextLeft(axisAnnotationFontSizeSpinner);
		horizontalAxisWidthSpinner.setFont(defaultFont);
		verticalAxisWidthSpinner.setFont(defaultFont);
		axisAnnotationFontSizeSpinner.setFont(defaultFont);
		addRow(axesPanel, "Horizontal axis width", horizontalAxisWidthSpinner, 0, defaultFont);
		addRow(axesPanel, "Vertical axis width", verticalAxisWidthSpinner, 1, defaultFont);
		addRow(axesPanel, "Annotation font size", axisAnnotationFontSizeSpinner, 2, defaultFont);
		axesTaskPane.add(axesPanel);
		taskPaneContainer.add(axesTaskPane);

		JXTaskPane titleTaskPane = new JXTaskPane();
		titleTaskPane.setFont(defaultFont);
		titleTaskPane.setTitle("Title");
		// 标题设置使用频率较低，结果页打开时默认收起，用户需要时可以展开。
		titleTaskPane.setCollapsed(true);
		JPanel titlePanel = createOptionPanel();

		showTitleCheckBox = new JCheckBox("Show title");
		showTitleCheckBox.setBackground(Color.WHITE);
		showTitleCheckBox.setFont(defaultFont);
		GridBagConstraints showTitleConstraints = new GridBagConstraints();
		showTitleConstraints.gridx = 0;
		showTitleConstraints.gridy = 0;
		showTitleConstraints.gridwidth = 2;
		showTitleConstraints.anchor = GridBagConstraints.WEST;
		showTitleConstraints.insets = new Insets(0, 0, 8, 0);
		titlePanel.add(showTitleCheckBox, showTitleConstraints);

		titleTextField = new JTextField("Sequence logo");
		titleTextField.setFont(defaultFont);
		titleFontSizeSpinner = new JSpinner(new SpinnerNumberModel(36, 6, 160, 1));
		alignSpinnerTextLeft(titleFontSizeSpinner);
		titleFontSizeSpinner.setFont(defaultFont);
		addRow(titlePanel, "Title text", titleTextField, 1, defaultFont);
		addRow(titlePanel, "Title font size", titleFontSizeSpinner, 2, defaultFont);
		titleTaskPane.add(titlePanel);
		taskPaneContainer.add(titleTaskPane);

		add(taskPaneContainer, BorderLayout.NORTH);
		addListeners();
		refreshFromTarget();
	}

	private JPanel createOptionPanel() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBorder(new EmptyBorder(10, 10, 10, 10));
		panel.setBackground(Color.WHITE);
		return panel;
	}

	/** Swing 的数字微调框默认右对齐，这里统一改为与其他编辑框相同的左对齐。 */
	private void alignSpinnerTextLeft(JSpinner spinner) {
		if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
			JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
			editor.getTextField().setHorizontalAlignment(SwingConstants.LEFT);
		}
	}

	/**
	 * 使用响应式单列布局：标签在上、控件在下。
	 * 这样分隔线被拖窄时控件仍能占满可见宽度，不会被标签挤出面板。
	 */
	private void addRow(JPanel panel, String labelText, java.awt.Component editor,
			int row, Font defaultFont) {
		int labelRow = row * 2;
		// 解除 JComboBox、JSpinner 和 JTextField 的默认最小宽度，允许它们随侧栏一起变窄。
		Dimension editorPreferredSize = editor.getPreferredSize();
		editor.setMinimumSize(new Dimension(60, editorPreferredSize.height));
		JLabel label = new JLabel(labelText);
		label.setFont(defaultFont);
		GridBagConstraints labelConstraints = new GridBagConstraints();
		labelConstraints.gridx = 0;
		labelConstraints.gridy = labelRow;
		labelConstraints.gridwidth = 2;
		labelConstraints.anchor = GridBagConstraints.WEST;
		labelConstraints.insets = new Insets(0, 0, 3, 0);
		panel.add(label, labelConstraints);

		GridBagConstraints editorConstraints = new GridBagConstraints();
		editorConstraints.gridx = 0;
		editorConstraints.gridy = labelRow + 1;
		editorConstraints.gridwidth = 2;
		editorConstraints.weightx = 1.0;
		editorConstraints.fill = GridBagConstraints.HORIZONTAL;
		editorConstraints.insets = new Insets(0, 0, 10, 0);
		panel.add(editor, editorConstraints);
	}

	/** 告诉 JScrollPane 始终按视口宽度布局本面板，从根源上消除横向溢出。 */
	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return false;
	}

	@Override
	public Dimension getPreferredScrollableViewportSize() {
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
		return orientation == SwingConstants.VERTICAL ? 16 : 8;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
		return orientation == SwingConstants.VERTICAL
				? Math.max(16, visibleRect.height - 16)
				: Math.max(8, visibleRect.width - 8);
	}

	/** 控件变化后直接更新当前 Logo；无需重新读取输入或重新计算字符频率。 */
	private void addListeners() {
		unitsComboBox.addActionListener(e -> updateLogo(logo ->
				logo.setBitsUnits("Bits".equals(unitsComboBox.getSelectedItem()))));
		abscissaAngleComboBox.addActionListener(e -> updateLogo(logo ->
				logo.setAbscissaVertical("Vertical".equals(abscissaAngleComboBox.getSelectedItem()))));
		logoSizeComboBox.addActionListener(e -> {
			if (synchronizing) {
				return;
			}
			ResizableSequenceLogoPanel target = targetSupplier.get();
			if (target == null) {
				return;
			}
			String selectedSize = (String) logoSizeComboBox.getSelectedItem();
			if ("Default".equals(selectedSize)) {
				target.getLogo().setLogoSizeDefault();
				// 等逻辑画板恢复事件进入队列后，再按右侧当前可见区域完成最终适配。
				SwingUtilities.invokeLater(target::fitDefaultViewToViewport);
			} else {
				target.getLogo().setLogoFontSize(Integer.parseInt(selectedSize));
			}
		});
		// Reset view 只恢复画布尺寸和位置，左侧样式设置保持不变。
		resetViewButton.addActionListener(e -> {
			ResizableSequenceLogoPanel target = targetSupplier.get();
			if (target != null) {
				target.resetCanvasView();
			}
		});
		horizontalAxisWidthSpinner.addChangeListener(e -> updateLogo(logo ->
				logo.setHorizontalAxisStrokeWidth(((Double) horizontalAxisWidthSpinner.getValue()).floatValue())));
		verticalAxisWidthSpinner.addChangeListener(e -> updateLogo(logo ->
				logo.setVerticalAxisStrokeWidth(((Double) verticalAxisWidthSpinner.getValue()).floatValue())));
		axisAnnotationFontSizeSpinner.addChangeListener(e -> updateLogo(logo ->
				logo.setAxisAnnotationFontSize((Integer) axisAnnotationFontSizeSpinner.getValue())));
		showTitleCheckBox.addActionListener(e -> updateLogo(logo ->
				logo.setTitleVisible(showTitleCheckBox.isSelected())));
		titleFontSizeSpinner.addChangeListener(e -> updateLogo(logo ->
				logo.setTitleFontSize((Integer) titleFontSizeSpinner.getValue())));
		titleTextField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent event) {
				updateTitleText();
			}

			@Override
			public void removeUpdate(DocumentEvent event) {
				updateTitleText();
			}

			@Override
			public void changedUpdate(DocumentEvent event) {
				updateTitleText();
			}
		});
	}

	private void updateTitleText() {
		updateLogo(logo -> logo.setTitleText(titleTextField.getText()));
	}

	/** 将标准方案或 Custom 字符颜色副本写入当前 Logo。 */
	private void applyColorScheme() {
		updateLogo(logo -> logo.setColorScheme(colorSchemeSelector.getSelectedScheme(),
				colorSchemeSelector.getCustomColors()));
	}

	private void updateLogo(java.util.function.Consumer<MakeSequenceLogo> action) {
		if (synchronizing) {
			return;
		}
		ResizableSequenceLogoPanel target = targetSupplier.get();
		if (target != null) {
			action.accept(target.getLogo());
		}
	}

	/** 生成新 Logo 或切换 MEME 标签页后，同步当前 Logo 的全部样式值。 */
	public void refreshFromTarget() {
		ResizableSequenceLogoPanel target = targetSupplier.get();
		boolean enabled = target != null;
		unitsComboBox.setEnabled(enabled);
		abscissaAngleComboBox.setEnabled(enabled);
		logoSizeComboBox.setEnabled(enabled);
		colorSchemeSelector.setSelectorEnabled(enabled);
		resetViewButton.setEnabled(enabled);
		horizontalAxisWidthSpinner.setEnabled(enabled);
		verticalAxisWidthSpinner.setEnabled(enabled);
		axisAnnotationFontSizeSpinner.setEnabled(enabled);
		showTitleCheckBox.setEnabled(enabled);
		titleTextField.setEnabled(enabled);
		titleFontSizeSpinner.setEnabled(enabled);
		if (!enabled) {
			return;
		}

		MakeSequenceLogo logo = target.getLogo();
		synchronizing = true;
		try {
			unitsComboBox.setSelectedItem(logo.isBitsUnits() ? "Bits" : "Probability");
			abscissaAngleComboBox.setSelectedItem(logo.isAbscissaVertical() ? "Vertical" : "Horizontal");
			logoSizeComboBox.setSelectedItem(
					logo.isLogoSizeDefault() ? "Default" : Integer.toString(logo.getLogoFontSize()));
			SequenceLogoColorScheme selectedScheme = logo.getColorScheme();
			colorSchemeSelector.setSelection(selectedScheme, logo.getCustomColors());
			horizontalAxisWidthSpinner.setValue((double) logo.getHorizontalAxisStrokeWidth());
			verticalAxisWidthSpinner.setValue((double) logo.getVerticalAxisStrokeWidth());
			axisAnnotationFontSizeSpinner.setValue(logo.getAxisAnnotationFontSize());
			showTitleCheckBox.setSelected(logo.isTitleVisible());
			titleTextField.setText(logo.getTitleText());
			titleFontSizeSpinner.setValue(logo.getTitleFontSize());
		} finally {
			synchronizing = false;
		}
	}
}


