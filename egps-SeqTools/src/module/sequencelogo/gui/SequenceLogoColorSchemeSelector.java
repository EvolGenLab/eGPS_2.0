package module.sequencelogo.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import module.sequencelogo.makesequencelogo.SequenceLogoColorScheme;

/**
 * WebLogo 风格的配色方案选择器。
 * 标准方案直接从下拉框选择；选择 Custom 时弹出 5 组字符与颜色编辑项。
 */
@SuppressWarnings("serial")
public class SequenceLogoColorSchemeSelector extends JPanel {

	private static final int CUSTOM_RULE_COUNT = 5;
	private final JComboBox<SequenceLogoColorScheme> schemeComboBox;
	private final String[] customSymbolGroups = new String[CUSTOM_RULE_COUNT];
	private final Color[] customGroupColors = { Color.GREEN, new Color(128, 0, 128), Color.BLUE, Color.RED,
			Color.BLACK };
	private final LinkedHashMap<Character, Color> customColors = new LinkedHashMap<>();
	private final Runnable selectionChangedCallback;
	private SequenceLogoColorScheme selectedScheme = SequenceLogoColorScheme.AUTO;
	private boolean updatingSelection;
	// 防止下拉框事件在 Custom 对话框打开过程中重复创建对话框。
	private boolean customEditorOpening;

	public SequenceLogoColorSchemeSelector(Font globalFont) {
		this(globalFont, () -> {
		});
	}

	/**
	 * 带回调的构造方法供结果页实时配色使用；导入面板继续使用无回调构造方法。
	 */
	public SequenceLogoColorSchemeSelector(Font globalFont, Runnable selectionChangedCallback) {
		this.selectionChangedCallback = selectionChangedCallback == null ? () -> {
		} : selectionChangedCallback;
		setOpaque(false);
		// 外层表单单独绘制标签；本组件只保留下拉框，便于和其他输入框严格对齐。
		setLayout(new BorderLayout());

		schemeComboBox = new JComboBox<>(SequenceLogoColorScheme.values());
		schemeComboBox.setFont(globalFont);
		schemeComboBox.setSelectedItem(selectedScheme);
		schemeComboBox.addActionListener(e -> handleSchemeSelection());
		// 选项文字较长，但可见框保持与 Units 等控件相同宽度。
		Dimension preferredSize = schemeComboBox.getPreferredSize();
		preferredSize.width = 185;
		schemeComboBox.setPreferredSize(preferredSize);
		setPreferredSize(preferredSize);
		add(schemeComboBox, BorderLayout.CENTER);
	}

	public SequenceLogoColorScheme getSelectedScheme() {
		return selectedScheme;
	}

	/** 返回自定义颜色映射的副本，避免参数对象与界面共享可变状态。 */
	public LinkedHashMap<Character, Color> getCustomColors() {
		return new LinkedHashMap<>(customColors);
	}

	/**
	 * 切换 MEME 标签页时从当前 Logo 同步配色。
	 * 该方法不会触发回调，也不会因为同步到 Custom 而自动打开编辑器。
	 */
	public void setSelection(SequenceLogoColorScheme scheme, Map<Character, Color> colors) {
		selectedScheme = scheme == null ? SequenceLogoColorScheme.AUTO : scheme;
		customColors.clear();
		if (colors != null) {
			customColors.putAll(colors);
		}
		rebuildCustomGroups();
		updatingSelection = true;
		try {
			schemeComboBox.setSelectedItem(selectedScheme);
		} finally {
			updatingSelection = false;
		}
	}

	/** 左侧结果面板尚未生成 Logo 时，通过该方法统一禁用下拉框。 */
	public void setSelectorEnabled(boolean enabled) {
		schemeComboBox.setEnabled(enabled);
	}

	/**
	 * 结果页侧栏需要随分隔线宽度伸缩，因此放宽固定 185 像素下拉框的最小宽度。
	 * 导入窗口不调用该方法，仍保持原先与其他输入框一致的固定宽度。
	 */
	public void useFlexibleWidth() {
		int height = schemeComboBox.getPreferredSize().height;
		Dimension minimumSize = new Dimension(60, height);
		schemeComboBox.setMinimumSize(minimumSize);
		setMinimumSize(minimumSize);
	}

	/** 将逐字符颜色重新合并为最多五个颜色组，供 Custom 编辑器继续修改。 */
	private void rebuildCustomGroups() {
		for (int row = 0; row < CUSTOM_RULE_COUNT; row++) {
			customSymbolGroups[row] = "";
		}
		LinkedHashMap<Color, StringBuilder> groupedSymbols = new LinkedHashMap<>();
		for (java.util.Map.Entry<Character, Color> entry : customColors.entrySet()) {
			groupedSymbols.computeIfAbsent(entry.getValue(), color -> new StringBuilder()).append(entry.getKey());
		}
		int row = 0;
		for (java.util.Map.Entry<Color, StringBuilder> entry : groupedSymbols.entrySet()) {
			if (row >= CUSTOM_RULE_COUNT) {
				break;
			}
			customSymbolGroups[row] = entry.getValue().toString();
			customGroupColors[row] = entry.getKey();
			row++;
		}
	}

	private void handleSchemeSelection() {
		if (updatingSelection || customEditorOpening) {
			return;
		}
		SequenceLogoColorScheme candidate = (SequenceLogoColorScheme) schemeComboBox.getSelectedItem();
		if (candidate == SequenceLogoColorScheme.CUSTOM) {
			customEditorOpening = true;
			// 必须先关闭 JComboBox 的下拉弹层，否则模态对话框弹出后下拉列表会残留在最上层。
			schemeComboBox.setPopupVisible(false);
			// 延迟到当前下拉选择事件结束后再弹窗，让 Swing 有机会完成弹层的隐藏和重绘。
			SwingUtilities.invokeLater(() -> {
				boolean accepted = showCustomColorEditor(this);
				if (accepted) {
					selectedScheme = SequenceLogoColorScheme.CUSTOM;
					selectionChangedCallback.run();
				} else {
					// 取消或输入无效时恢复上一个有效选项。
					updatingSelection = true;
					schemeComboBox.setSelectedItem(selectedScheme);
					updatingSelection = false;
				}
				customEditorOpening = false;
			});
			return;
		}
		selectedScheme = candidate;
		selectionChangedCallback.run();
	}

	/** 显示与 WebLogo 相同的 5 组 Symbols/Color 自定义编辑区域。 */
	private boolean showCustomColorEditor(Component parent) {
		JPanel editor = new JPanel(new GridBagLayout());
		JTextField[] symbolFields = new JTextField[CUSTOM_RULE_COUNT];
		JButton[] colorButtons = new JButton[CUSTOM_RULE_COUNT];

		addEditorLabel(editor, "Symbols:", 0, 0);
		addEditorLabel(editor, "Color:", 1, 0);

		for (int row = 0; row < CUSTOM_RULE_COUNT; row++) {
			final int currentRow = row;
			symbolFields[row] = new JTextField(customSymbolGroups[row] == null ? "" : customSymbolGroups[row], 12);
			GridBagConstraints symbolConstraints = createEditorConstraints(0, row + 1);
			symbolConstraints.fill = GridBagConstraints.HORIZONTAL;
			symbolConstraints.weightx = 1.0;
			editor.add(symbolFields[row], symbolConstraints);

			// eGPS 当前外观会覆盖普通 JButton 的背景色，因此使用自绘按钮显示真实颜色。
			colorButtons[row] = new ColorPreviewButton();
			updateColorButton(colorButtons[row], customGroupColors[row]);
			colorButtons[row].addActionListener(e -> {
				// 面向用户的对话框标题统一使用英文，与 Sequence Logo 主界面语言保持一致。
				Color selected = JColorChooser.showDialog(parent, "Choose symbol color", customGroupColors[currentRow]);
				if (selected != null) {
					customGroupColors[currentRow] = selected;
					updateColorButton(colorButtons[currentRow], selected);
				}
			});
			editor.add(colorButtons[row], createEditorConstraints(1, row + 1));
		}

		int result = JOptionPane.showConfirmDialog(parent, editor, "Custom color scheme",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (result != JOptionPane.OK_OPTION) {
			return false;
		}

		LinkedHashMap<Character, Color> parsedColors = new LinkedHashMap<>();
		Set<Character> usedSymbols = new HashSet<>();
		for (int row = 0; row < CUSTOM_RULE_COUNT; row++) {
			String normalized = symbolFields[row].getText().toUpperCase().replaceAll("[\\s,;]+", "");
			customSymbolGroups[row] = normalized;
			for (char symbol : normalized.toCharArray()) {
				if (!Character.isLetter(symbol)) {
					// 校验失败提示统一使用英文，避免同一个窗口内中英文混排。
					JOptionPane.showMessageDialog(parent, "Symbols must contain letters only.", "Invalid symbols",
							JOptionPane.ERROR_MESSAGE);
					return false;
				}
				if (!usedSymbols.add(symbol)) {
					JOptionPane.showMessageDialog(parent,
							"Symbol " + symbol + " cannot appear in more than one color group.",
							"Duplicate symbol", JOptionPane.ERROR_MESSAGE);
					return false;
				}
				parsedColors.put(symbol, customGroupColors[row]);
			}
		}
		if (parsedColors.isEmpty()) {
			JOptionPane.showMessageDialog(parent, "Please assign a color to at least one symbol.",
					"Empty color scheme",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}

		customColors.clear();
		customColors.putAll(parsedColors);
		return true;
	}

	private static void addEditorLabel(JPanel panel, String text, int x, int y) {
		panel.add(new JLabel(text), createEditorConstraints(x, y));
	}

	private static GridBagConstraints createEditorConstraints(int x, int y) {
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.gridx = x;
		constraints.gridy = y;
		constraints.insets = new Insets(3, 3, 3, 3);
		constraints.anchor = GridBagConstraints.WEST;
		return constraints;
	}

	/** 同时更新按钮背景、十六进制文字和对比色，保证深浅颜色下都可读。 */
	private static void updateColorButton(JButton button, Color color) {
		button.setText(toHex(color));
		button.setBackground(color);
		int brightness = (color.getRed() * 299 + color.getGreen() * 587 + color.getBlue() * 114) / 1000;
		button.setForeground(brightness < 128 ? Color.WHITE : Color.BLACK);
		button.setOpaque(true);
		if (button instanceof ColorPreviewButton) {
			((ColorPreviewButton) button).setPreviewColor(color);
		}
	}

	private static String toHex(Color color) {
		return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
	}

	/**
	 * 自绘颜色预览按钮。
	 * 不调用外观提供的内容区绘制，避免 eGPS LookAndFeel 把用户颜色重新覆盖成白色；
	 * JButton 原有的边框、点击事件和键盘焦点行为仍然保留。
	 */
	private static class ColorPreviewButton extends JButton {
		private static final long serialVersionUID = 1L;
		private Color previewColor = Color.WHITE;

		ColorPreviewButton() {
			// 边框及焦点外观继续由 eGPS 当前 LookAndFeel 负责绘制。
			setBorderPainted(true);
			setFocusPainted(true);
		}

		void setPreviewColor(Color previewColor) {
			this.previewColor = previewColor;
			repaint();
		}

		@Override
		protected void paintComponent(java.awt.Graphics g) {
			// 先让 eGPS LookAndFeel 完成基础绘制，再覆盖内容背景；边框会在本方法之后单独绘制。
			super.paintComponent(g);
			Color displayColor = getModel().isPressed() ? previewColor.darker() : previewColor;
			g.setColor(displayColor);
			// eGPS 的 Insets 含有较大的文字留白，不能用于计算填色范围，否则背景无法铺满。
			// 这里填满整个组件，随后 JButton.paintBorder() 会把 eGPS 原生边框重新绘制在最上层。
			g.fillRect(0, 0, getWidth(), getHeight());

			// 十六进制文字在按钮中居中显示，并使用 updateColorButton 计算出的对比色。
			g.setFont(getFont());
			g.setColor(getForeground());
			java.awt.FontMetrics metrics = g.getFontMetrics();
			int textX = (getWidth() - metrics.stringWidth(getText())) / 2;
			int textY = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
			g.drawString(getText(), textX, textY);
		}
	}
}


