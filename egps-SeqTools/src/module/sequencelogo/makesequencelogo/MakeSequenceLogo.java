package module.sequencelogo.makesequencelogo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.apache.commons.lang3.tuple.Triple;

/**
 *
 * @ClassName: MakeDNAorRNASeqLogo
 * @Description: 绘制sequence logo的核心代码
 * @author zjw
 * @date 2024-04-26 05:45:28
 */
@SuppressWarnings("serial")
public class MakeSequenceLogo extends JPanel {

	private MakeSequenceLogoParameter parameter;
	// 保存生成时的逻辑画板尺寸；字号缩小时最多收回到该尺寸。
	private double baseDrawingBoardWidth;
	private double baseDrawingBoardHeight;
	// 下列样式属性由结果页左侧控制面板实时修改，不影响 Logo 数据计算。
	private float horizontalAxisStrokeWidth = 3.0f;
	private float verticalAxisStrokeWidth = 3.0f;
	private int axisAnnotationFontSize = 30;
	private boolean titleVisible;
	private String titleText = "Sequence logo";
	private int titleFontSize = 36;

	public MakeSequenceLogo(MakeSequenceLogoParameter parameter) {
		this.parameter = parameter;
		baseDrawingBoardWidth = Math.max(1.0, parameter.getDrawingBoardWidth());
		baseDrawingBoardHeight = Math.max(1.0, parameter.getdrawingBoardHeight());
	}

	public float getHorizontalAxisStrokeWidth() {
		return horizontalAxisStrokeWidth;
	}

	/** 设置横坐标轴及其刻度线粗细，并立即重绘当前 Logo。 */
	public void setHorizontalAxisStrokeWidth(float width) {
		horizontalAxisStrokeWidth = Math.max(0.5f, width);
		repaint();
	}

	public float getVerticalAxisStrokeWidth() {
		return verticalAxisStrokeWidth;
	}

	/** 设置纵坐标轴及其刻度线粗细，并立即重绘当前 Logo。 */
	public void setVerticalAxisStrokeWidth(float width) {
		verticalAxisStrokeWidth = Math.max(0.5f, width);
		repaint();
	}

	public int getAxisAnnotationFontSize() {
		return axisAnnotationFontSize;
	}

	/** 坐标轴图注包括 Bits/Probability、横坐标序号和纵坐标刻度值。 */
	public void setAxisAnnotationFontSize(int fontSize) {
		axisAnnotationFontSize = Math.max(6, fontSize);
		repaint();
	}

	public boolean isTitleVisible() {
		return titleVisible;
	}

	public void setTitleVisible(boolean titleVisible) {
		this.titleVisible = titleVisible;
		repaint();
	}

	public String getTitleText() {
		return titleText;
	}

	/** 标题允许为空；为空时即使选中 Show title 也不会绘制占位文字。 */
	public void setTitleText(String titleText) {
		this.titleText = titleText == null ? "" : titleText;
		repaint();
	}

	public int getTitleFontSize() {
		return titleFontSize;
	}

	public void setTitleFontSize(int fontSize) {
		titleFontSize = Math.max(6, fontSize);
		repaint();
	}

	public boolean isBitsUnits() {
		return parameter.getSeqLogoType();
	}

	/** 在 NFB 已保存的 Bits 和频率数据之间切换，不需要重新读取输入文件。 */
	public void setBitsUnits(boolean bitsUnits) {
		parameter.setSeqLogoType(bitsUnits);
		repaint();
	}

	public boolean isAbscissaVertical() {
		return parameter.getAbscissaAngle();
	}

	public void setAbscissaVertical(boolean vertical) {
		parameter.setAbscissaAngle(vertical);
		repaint();
	}

	public boolean isLogoSizeDefault() {
		return parameter.getIsSeqLogoFontSizeDefault();
	}

	public int getLogoFontSize() {
		return parameter.getSeqLogoFontSize();
	}

	/** 恢复自动字号后，下一次绘制会根据逻辑画板和序列长度重新计算。 */
	public void setLogoSizeDefault() {
		parameter.setIsSeqLogoFontSizeDefault(true);
		// 从大字号切回 Default 时先恢复基础逻辑画板，避免沿用扩展画板计算出过大的自动字号。
		setLogicalBoardSize(baseDrawingBoardWidth, baseDrawingBoardHeight);
		repaint();
	}

	/**
	 * Default 模式下以右侧当前可见区域作为新的基础逻辑画板。
	 * 自动字号随后会按该宽高重新计算，而不是沿用大字号扩展后的画板。
	 */
	public void fitDefaultToLogicalBoard(int width, int height) {
		if (!isLogoSizeDefault()) {
			return;
		}
		baseDrawingBoardWidth = Math.max(1.0, width);
		baseDrawingBoardHeight = Math.max(1.0, height);
		setLogicalBoardSize(baseDrawingBoardWidth, baseDrawingBoardHeight);
		repaint();
	}

	public void setLogoFontSize(int fontSize) {
		parameter.setIsSeqLogoFontSizeDefault(false);
		parameter.setSeqLogoFontSize(Math.max(1, fontSize));
		repaint();
	}

	public SequenceLogoColorScheme getColorScheme() {
		return parameter.getColorScheme();
	}

	public LinkedHashMap<Character, Color> getCustomColors() {
		return parameter.getCustomColors();
	}

	/** 标准或 Custom 配色都直接写入当前参数对象并实时重绘。 */
	public void setColorScheme(SequenceLogoColorScheme scheme, Map<Character, Color> customColors) {
		parameter.setColorScheme(scheme);
		parameter.setCustomColors(customColors);
		repaint();
	}

	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		//将背景设置为白色
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, getWidth(), getHeight());

		Graphics2D canvasGraphics = (Graphics2D) g.create();

		Triple<Integer, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>> NFB = parameter.getNFB();

		boolean isDefaultFontSize = parameter.getIsSeqLogoFontSizeDefault();
		int seqLength = NFB.getLeft();
		int fontSize;
		if (isDefaultFontSize) {
			//如果选择默认大小，需要在这里设置合适的字体大小
			int[] fontSizeArrays = new int[400];
			for (int i = 1; i < 401; i++) {
				fontSizeArrays[i - 1] = i;
			}
			fontSize = getAppropriateFontSize(fontSizeArrays, seqLength, canvasGraphics);
			parameter.setSeqLogoFontSize(fontSize);
		}else {
			fontSize = parameter.getSeqLogoFontSize();
		}

		//在已经设置好sequence logo字体大小后，需要设置sequence logo的字体类型
		setSeqLogoFontType();
		//在已经设置好sequence logo字体大小后，需要设置当前字号的字体的宽度和高度
		setSeqLogoFontWidthAndHeight(canvasGraphics);
		if (!isDefaultFontSize) {
			// 仅手动大字号扩展画板；Default 必须严格使用当前视口，不能反向撑大视口。
			updateLogicalBoardForContent(seqLength);
		}

		// 参数中的画板尺寸作为逻辑坐标系，组件当前尺寸作为显示坐标系。
		// X、Y 分别缩放，因此用户可以自由改变长宽比，效果类似在 PPT 中拉伸图片。
		double logicalWidth = parameter.getDrawingBoardWidth();
		double logicalHeight = parameter.getdrawingBoardHeight();
		if (logicalWidth > 0 && logicalHeight > 0) {
			canvasGraphics.scale(getWidth() / logicalWidth, getHeight() / logicalHeight);
		}
		/**initialOrdinate
		 * 画sequence logo的本体
		 */
		List<LinkedHashMap<Character, ArrayList<Double>>> coordinateAndBitesOfPerBaseList = CalculateCoordinate.calculateCoordinate(parameter);
		drawSequenceLogo(coordinateAndBitesOfPerBaseList, canvasGraphics);

		/**
		 * 画坐标轴，以及坐标轴的标注，刻度线，刻度标度等
		 */
		LinkedHashMap<Integer, ArrayList<Double>> abscissaAxisCoordinates = CalculateAxisCoordinate.calculateAbscissaCoordinate(seqLength, parameter);
		LinkedHashMap<Integer, ArrayList<Double>> verticalAxisCoordinates = CalculateAxisCoordinate.calculateVerticalAxisCoordinate(parameter);
		drawCoordinateAxis(abscissaAxisCoordinates, verticalAxisCoordinates, canvasGraphics);
		drawTitle(canvasGraphics);
		// 释放复制出来的 Graphics2D，避免缩放变换影响 Swing 后续绘制。
		canvasGraphics.dispose();
	}

	/**
	 * 根据字符字号和序列长度计算完整内容所需的逻辑画板。
	 * 左侧保留纵轴空间，右侧保留末端字符空间，上下保留标题、横轴刻度和标签空间。
	 */
	private void updateLogicalBoardForContent(int sequenceLength) {
		double logoWidth = parameter.getInitialAbscissa()
				+ sequenceLength * parameter.getSeqLogoFontWidth() + 80.0;
		double stackHeight = parameter.getSeqLogoType()
				? 2.0 * parameter.getSeqLogoFontHeight()
				: parameter.getSeqLogoFontHeight();
		double topSpace = titleVisible ? titleFontSize + 60.0 : 60.0;
		double logoHeight = 200.0 + stackHeight + topSpace;
		setLogicalBoardSize(Math.max(baseDrawingBoardWidth, logoWidth),
				Math.max(baseDrawingBoardHeight, logoHeight));
	}

	/** 更新逻辑画板并通知外层工作区按相同比例扩展实际白色画布。 */
	private void setLogicalBoardSize(double width, double height) {
		Dimension oldSize = new Dimension((int) Math.round(parameter.getDrawingBoardWidth()),
				(int) Math.round(parameter.getdrawingBoardHeight()));
		Dimension newSize = new Dimension((int) Math.ceil(width), (int) Math.ceil(height));
		if (oldSize.equals(newSize)) {
			return;
		}
		parameter.setDrawingBoardWidth(newSize.width);
		parameter.setdrawingBoardHeight(newSize.height);
		parameter.setInitialCoordinate();
		// 避免在 paintComponent 调用栈中直接改变父组件布局。
		SwingUtilities.invokeLater(() -> firePropertyChange("logicalCanvasSize", oldSize, newSize));
	}

	/**
	 *
	 * @MethodName: drawSequenceLogo
	 * @Description: 绘制sequence logo的主体部分
	 * @author zjw
	 * @param coordinateAndBitesOfPerBaseList
	 * @param g void
	 * @date 2024-05-06 04:55:33
	 */
	private void drawSequenceLogo(List<LinkedHashMap<Character, ArrayList<Double>>> coordinateAndBitesOfPerBaseList, Graphics g) {

		int sequenceType = parameter.getSequenceType();
		Graphics2D g2d = (Graphics2D) g.create();

		if(sequenceType == 0) {
			drawNucleotideSequenceLogo(coordinateAndBitesOfPerBaseList, g2d);
		}else if (sequenceType == 1) {
			drawProteinSequenceLogo(coordinateAndBitesOfPerBaseList, g2d);
		}
	}

	/**
	 *
	 * @MethodName: drawNucleotideSequenceLogo
	 * @Description: 绘制DNA or RNA sequence logo
	 * @author zjw
	 * @param coordinateAndBitesOfPerBaseList
	 * @param g2d void
	 * @date 2024-05-06 05:09:53
	 */
	private void drawNucleotideSequenceLogo(
			List<LinkedHashMap<Character, ArrayList<Double>>> coordinateAndBitesOfPerBaseList, Graphics2D g2d) {

		Font seqLogoFontType = parameter.getSeqLogoFontType();

		for (Map<Character, ArrayList<Double>> coordinateOfBases : coordinateAndBitesOfPerBaseList) {

			for (Entry<Character, ArrayList<Double>> entry : coordinateOfBases.entrySet()) {

				String base = entry.getKey().toString();
				ArrayList<Double> coordinate = entry.getValue();
				double bite = coordinate.get(2);

				// 如果占的比例过小，就不用绘制了
				if (coordinate.get(2) < 0.01) {
					bite = 0;
				}

				if (bite > 0) {
					Shape s = getShape(g2d, coordinate, base, seqLogoFontType);

					// 所有标准和自定义方案都由参数对象统一解析，绘制层只负责应用颜色。
					g2d.setPaint(parameter.getSymbolColor(entry.getKey()));
					g2d.fill(s);
					g2d.draw(s);
				}
			}
		}
	}

	/**
	 *
	 * @MethodName: drawProteinSequenceLogo
	 * @Description: 绘制蛋白质sequence logo
	 * @author zjw
	 * @param coordinateAndBitesOfPerBaseList
	 * @param g2d void
	 * @date 2024-05-06 05:10:24
	 */
	private void drawProteinSequenceLogo(
			List<LinkedHashMap<Character, ArrayList<Double>>> coordinateAndBitesOfPerBaseList, Graphics2D g2d) {

		Font seqLogoFontType = parameter.getSeqLogoFontType();

		for (Map<Character, ArrayList<Double>> coordinateOfBases : coordinateAndBitesOfPerBaseList) {

			for (Entry<Character, ArrayList<Double>> entry : coordinateOfBases.entrySet()) {

				String base = entry.getKey().toString();
				ArrayList<Double> coordinate = entry.getValue();
				double bite = coordinate.get(2);

				// 如果占的比例过小，就不用绘制了
				if (coordinate.get(2) < 0.01) {
					bite = 0;
				}

				if (bite > 0) {
					Shape s = getShape(g2d, coordinate, base, seqLogoFontType);

					// 配色方案的字符分组集中维护，避免绘制代码与 GUI 选项不一致。
					g2d.setPaint(parameter.getSymbolColor(entry.getKey()));
					g2d.fill(s);
					g2d.draw(s);
				}
			}
		}
	}

	/**
	 * 将当前字母的实际轮廓归一化到数据指定的目标高度。
	 * 字形边界和最终轮廓来自同一个 GlyphVector，因此 Q 的尾部以及其他字母的基线差异
	 * 都会被包含在目标矩形内，不再需要针对 Q 单独选择字体或修正纵坐标。
	 */
	private Shape getShape(Graphics2D g2d, ArrayList<Double> coordinate, String base, Font fontType) {

		double seqLogoFontHeight = parameter.getSeqLogoFontHeight();
		double seqLogoFontWidth = parameter.getSeqLogoFontWidth();

		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		FontRenderContext frc = g2d.getFontRenderContext();
		// 使用同一个 GlyphVector 取得轮廓和边界，避免测量结果与实际绘制轮廓不一致。
		GlyphVector glyph = fontType.layoutGlyphVector(frc, base.toCharArray(), 0, base.length(), 0);
		Shape outline = glyph.getOutline();
		Rectangle2D bounds = outline.getBounds2D();
		// 数据值决定目标高度；每个字母都按自身完整可视边界计算纵向缩放倍率。
		double targetHeight = seqLogoFontHeight * coordinate.get(2);
		double scaleY = targetHeight / bounds.getHeight();
		// 不改变字母宽度，只将字形轮廓水平居中放入当前序列位点。
		double targetX = coordinate.get(0) + (seqLogoFontWidth - bounds.getWidth()) / 2.0;

		// 先移动到目标框左上角，再缩放，最后消除字形自身相对于基线的偏移。
		AffineTransform transform = new AffineTransform();
		transform.translate(targetX, coordinate.get(1));
		transform.scale(1.0, scaleY);
		transform.translate(-bounds.getX(), -bounds.getY());

		return transform.createTransformedShape(outline);
	}

	/**
	 *
	 * @MethodName: drawCoordinateAxis
	 * @Description: 绘制坐标轴，以及坐标轴的标注，刻度线，刻度标度等
	 * @author zjw
	 * @param abscissaAxisCoordinates
	 * @param verticalAxisCoordinates
	 * @param g void
	 * @date 2024-05-06 05:13:06
	 */
	private void drawCoordinateAxis(LinkedHashMap<Integer, ArrayList<Double>> abscissaAxisCoordinates,
									LinkedHashMap<Integer, ArrayList<Double>> verticalAxisCoordinates, Graphics g) {

		Graphics2D g2d = (Graphics2D) g.create();
		g2d.setColor(Color.BLACK);
		// 仅调整字体大小，保留参数中已有的坐标轴字体家族和粗体样式。
		Font coordinateAxisFont = parameter.getCoordinateAxisFontType()
				.deriveFont((float) axisAnnotationFontSize);
		g2d.setFont(coordinateAxisFont);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		drawVerticalAxis(g2d, verticalAxisCoordinates);
		drawAbscissaAxis(g2d, abscissaAxisCoordinates);
	}

	/**
	 *
	 * @MethodName: drawVerticalAxis
	 * @Description: 绘制纵坐标轴，以及纵坐标轴的标注，刻度线，刻度标度等
	 * @author zjw
	 * @param g2d
	 * @param verticalAxisCoordinates void
	 * @date 2024-05-06 05:13:50
	 */
	private void drawVerticalAxis(Graphics2D g2d, LinkedHashMap<Integer, ArrayList<Double>> verticalAxisCoordinates) {

		int tickLength = parameter.tickLength;
		// 纵轴主线和纵轴刻度使用同一粗细，避免视觉不一致。
		g2d.setStroke(new BasicStroke(verticalAxisStrokeWidth));
		// 绘制纵坐标轴
		ArrayList<Double> verticalAxisCoordinate = verticalAxisCoordinates.get(0);
		double x1_verticalAxis = verticalAxisCoordinate.get(0);
		double y1_verticalAxis = verticalAxisCoordinate.get(1);
		double x2_verticalAxis = verticalAxisCoordinate.get(2);
		double y2_verticalAxis = verticalAxisCoordinate.get(3);
		Line2D.Double verticalAxis = new Line2D.Double(x1_verticalAxis, y1_verticalAxis, x2_verticalAxis, y2_verticalAxis);
		g2d.draw(verticalAxis);

		// 绘制纵坐标轴的标注
		String label;
		if (verticalAxisCoordinates.size() > 4) {
			label = "Bits";
		} else {
			label = "Probability";
		}
		g2d.rotate(-Math.PI / 2);// 将纵坐标轴的标注逆时针旋转90°
		double labelWidth = g2d.getFontMetrics().stringWidth(label);
		double labelHeight = g2d.getFontMetrics().getHeight();
		double x_verticalAxisLabel = -( y1_verticalAxis +  y2_verticalAxis) / 2 - labelWidth / 2;
		double y_verticalAxisLabel = x1_verticalAxis - tickLength - labelHeight * 1.5;
		g2d.translate(x_verticalAxisLabel, y_verticalAxisLabel);
		g2d.drawString(label, 0, 0);
		g2d.translate(-x_verticalAxisLabel, -y_verticalAxisLabel);
		g2d.rotate(Math.PI / 2);

		verticalAxisCoordinates.remove(0);

		String[] verticalAxisScale;
		if ("Probability".equals(label)) {
			verticalAxisScale = new String[] { "0", "0.5", "1.0" };
		} else if (parameter.getSequenceType() == 0) {
			verticalAxisScale = new String[] { "0", "0.5", "1.0", "1.5", "2.0" };
		} else {
			verticalAxisScale = new String[] { "0", "1.0", "2.0", "3.0", "4.0" };
		}
		int i = 0;
		for (Entry<Integer, ArrayList<Double>> entry : verticalAxisCoordinates.entrySet()) {
			ArrayList<Double> coordinate = entry.getValue();
			double x1 = coordinate.get(0);
			double y1 = coordinate.get(1);
			double x2 = coordinate.get(2);
			double y2 = coordinate.get(3);
			// 纵坐标轴的刻度线
			Line2D.Double line = new Line2D.Double(x1, y1, x2, y2);
			g2d.draw(line);

			// 绘制纵坐标刻度数值
			String text = verticalAxisScale[i];
			int textWidth = g2d.getFontMetrics().stringWidth(text);
			int textHeight = g2d.getFontMetrics().getHeight();
			double x0 = x1 - tickLength - textWidth - textHeight / 4;
			double y0 = y1 + textHeight / 4;
			g2d.translate(x0, y0);
			g2d.drawString(text, 0, 0);
			g2d.translate(-x0, -y0);

			i++;
		}
	}

	/**
	 *
	 * @MethodName: drawAbscissaAxis
	 * @Description: 绘制横坐标轴，以及横坐标轴的刻度线，刻度标度等
	 * @author zjw
	 * @param g2d
	 * @param abscissaAxisCoordinates void
	 * @date 2024-05-06 05:14:24
	 */
	private void drawAbscissaAxis(Graphics2D g2d, LinkedHashMap<Integer, ArrayList<Double>> abscissaAxisCoordinates) {
		int tickLength = parameter.tickLength;
		boolean abscissaAngle = parameter.getAbscissaAngle();
		// 横轴主线和横轴刻度使用同一粗细。
		g2d.setStroke(new BasicStroke(horizontalAxisStrokeWidth));

		// 绘制横坐标轴
		ArrayList<Double> abscissaAxisCoordinate = abscissaAxisCoordinates.get(0);
		double x1_abscissaAxis = abscissaAxisCoordinate.get(0);
		double y1_abscissaAxis = abscissaAxisCoordinate.get(1);
		double x2_abscissaAxis = abscissaAxisCoordinate.get(2);
		double y2_abscissaAxis = abscissaAxisCoordinate.get(3);
		Line2D.Double abscissaAxis = new Line2D.Double(x1_abscissaAxis, y1_abscissaAxis, x2_abscissaAxis, y2_abscissaAxis);
		g2d.draw(abscissaAxis);

		abscissaAxisCoordinates.remove(0);

		int i = 1;
		for (Entry<Integer, ArrayList<Double>> entry : abscissaAxisCoordinates.entrySet()) {
			ArrayList<Double> coordinate = entry.getValue();
			double x1 = coordinate.get(0);
			double y1 = coordinate.get(1);
			double x2 = coordinate.get(2);
			double y2 = coordinate.get(3);
			// 横坐标轴的刻度线
			Line2D.Double line = new Line2D.Double(x1, y1, x2, y2);
			g2d.draw(line);

			// 绘制横坐标刻度数值
			String text = Integer.toString(i);
			int textWidth = g2d.getFontMetrics().stringWidth(text);
			int textHeight = g2d.getFontMetrics().getHeight();

			if (abscissaAngle) {
				// 这个是不将横坐标刻度数值旋转，横坐标刻度数值是垂直的
				double x0 = x1 - textWidth / 2;
				double y0 = y1 + tickLength + textHeight;
				g2d.translate(x0, y0);
				g2d.drawString(text, 0, 0);
				g2d.translate(-x0, -y0);
			} else {
				// 这个是将横坐标刻度数值进行向左旋转90度,横坐标刻度数值是水平的
				g2d.rotate(-Math.PI / 2, x1, y1 + tickLength + textWidth / 2);
				double x0 = x1 - textHeight / 2;
				double y0 = y1 + tickLength + textWidth;
				g2d.translate(x0, y0);
				g2d.drawString(text, 0, 0);
				g2d.translate(-x0, -y0);
				g2d.rotate(Math.PI / 2, x1, y1 + tickLength + textWidth / 2);
			}

			i++;
		}
	}

	/** 在逻辑画板顶部居中绘制标题，缩放画布时标题与 Logo 一起缩放。 */
	private void drawTitle(Graphics2D graphics) {
		if (!titleVisible || titleText.trim().isEmpty()) {
			return;
		}
		Graphics2D titleGraphics = (Graphics2D) graphics.create();
		titleGraphics.setColor(Color.BLACK);
		Font baseFont = parameter.getCoordinateAxisFontType();
		titleGraphics.setFont(new Font(baseFont.getFamily(), Font.BOLD, titleFontSize));
		titleGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int titleWidth = titleGraphics.getFontMetrics().stringWidth(titleText);
		int titleAscent = titleGraphics.getFontMetrics().getAscent();
		double x = (parameter.getDrawingBoardWidth() - titleWidth) / 2.0;
		double y = 30.0 + titleAscent;
		titleGraphics.drawString(titleText, (float) x, (float) y);
		titleGraphics.dispose();
	}

	/**
	 *
	 * @MethodName: getAppropriateFontSize
	 * @Description: 选择默认sequence logo的字体大小时，需要根据此时面板的大小选择合适的字体大小
	 * @author zjw
	 * @param fontSizeArray
	 * @param seqLength
	 * @param g
	 * @return int
	 * @date 2024-05-06 09:57:53
	 */
	private int getAppropriateFontSize(int[] fontSizeArray, int seqLength, Graphics g) {

		Graphics2D g2d = (Graphics2D) g.create();
		double panelWidth = parameter.getDrawingBoardWidth();
		double panelHeight = parameter.getdrawingBoardHeight();
		double stackMultiplier = parameter.getSeqLogoType() ? 2.0 : 1.0;
		double topSpace = titleVisible ? titleFontSize + 60.0 : 60.0;

		// 从大到小寻找第一个能连同坐标轴边距一起完整放入当前视口的字号。
		for (int orderOfFontSize = fontSizeArray.length - 1; orderOfFontSize >= 0; orderOfFontSize--) {
			int fontSize = fontSizeArray[orderOfFontSize];
			// 自动字号测量必须与最终绘制字体一致，否则可能错误估算 Logo 所需空间。
			Font font = new Font(MakeSequenceLogoParameter.SEQUENCE_LOGO_FONT_FAMILY, Font.BOLD, fontSize);
			char[] chs2 = "C".toCharArray();
			FontRenderContext frc2 = g2d.getFontRenderContext();
			GlyphVector pgv2 = font.layoutGlyphVector(frc2, chs2, 0, 1, 0);
			double fontHeight = pgv2.getVisualBounds().getHeight();
			double fontWidth = g2d.getFontMetrics(font).stringWidth("C");

			double logoWidth = seqLength * fontWidth + 230.0;
			double logoHeight = stackMultiplier * fontHeight + 200.0 + topSpace;
			if (logoWidth <= panelWidth && logoHeight <= panelHeight) {
				g2d.dispose();
				return fontSize;
			}
		}

		g2d.dispose();
		return fontSizeArray[0];
	}

	/**
	 *
	 * @MethodName: setSeqLogoFontType
	 * @Description: 设置sequence logo的字体类型
	 * @author zjw
	 * @date 2024-05-06 10:51:05
	 */
	private void setSeqLogoFontType() {
		parameter.setSeqLogoFontType();
	}

	/**
	 *
	 * @MethodName: setSeqLogoFontWidthAndHeight
	 * @Description: 设置sequence logo的选择的字体的大小的宽度和高度
	 * @author zjw
	 * @param g
	 * @date 2024-05-06 10:31:30
	 */
	private void setSeqLogoFontWidthAndHeight(Graphics g) {
		Graphics2D g2d = (Graphics2D) g.create();

		Font seqLogoFontType = parameter.getSeqLogoFontType();
		char[] charArray = "A".toCharArray();
		FontRenderContext frc = g2d.getFontRenderContext();
		GlyphVector pgv = seqLogoFontType.layoutGlyphVector(frc, charArray, 0, 1, 0);
		double seqLogoFontWidth = g2d.getFontMetrics(seqLogoFontType).stringWidth("A");
		double seqLogoFontHeight = pgv.getVisualBounds().getHeight();
		parameter.setSeqLogoFontWidth(seqLogoFontWidth);
		parameter.setSeqLogoFontHeight(seqLogoFontHeight);
	}

}


