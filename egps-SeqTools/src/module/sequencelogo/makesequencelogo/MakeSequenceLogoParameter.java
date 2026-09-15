package module.sequencelogo.makesequencelogo;

import java.awt.Color;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.lang3.tuple.Triple;

public class MakeSequenceLogoParameter {
	// Logo 字母统一使用 Lucida Console：保持等宽，同时让 Q 的尾部比 Consolas 更短、更规整。
	public static final String SEQUENCE_LOGO_FONT_FAMILY = "Lucida Console";

	// 当通过MEMEChipOut生成sequence logo图时最多展示的图的数量
	public int numOfLabelsDisplayed4MEMEChipOut = 5;
	// 坐标轴刻度线的长度
	protected int tickLength = 20;
	// sequence logo字体的类型
	protected Font seqLogoFontType;
	// WebLogo 兼容的标准配色方案，默认由序列类型自动选择。
	protected SequenceLogoColorScheme colorScheme = SequenceLogoColorScheme.AUTO;
	// Custom 方案下逐字符保存用户选择的颜色。
	protected final LinkedHashMap<Character, Color> customColors = new LinkedHashMap<>();
	// numOfseqAndfrequenceOfBasesPerPositionAndBitsOfBasesPerPosition = NFB;
	protected Triple<Integer, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>> NFB;
	// True:类型为bits;Flase:类型为频率图
	protected boolean seqLogoType;
	// 0代表是DNA或者RNA序列，1代表是蛋白质序列
	protected int sequenceType;
	// 用户是否要求根据输入内容自动识别序列类型。
	protected boolean autoSequenceType;
	// True:代表横坐标的角度是竖直的；False:代表横坐标的角度是水平的
	protected boolean abscissaAngle;
	// 选择sequence logo的字体大小时是否选择了默认字体
	protected boolean isSeqLogoFontSizeDefault;
	// 画板的宽度
	protected double drawingBoardWidth;
	// 画板的高度
	protected double drawingBoardHeight;
	// sequence logo的字体大小
	protected int seqLogoFontSize;
	// 在sequence logo的字体大小一定时，字母在画板上画出时的实际宽度
	protected double seqLogoFontWidth;
	// 在sequence logo的字体大小一定时，字母在画板上画出时的实际高度
	protected double seqLogoFontHeight;
	// 坐标轴的字体类型
	protected Font coordinateAxisFontType = new Font("Serif", Font.BOLD, 30);
	// 初始横坐标
	protected double initialAbscissa;
	// 初始纵坐标
	protected double initialOrdinate;

	public void setNFB(
			Triple<Integer, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>> NFB) {
		this.NFB = NFB;
	}

	public void setSeqLogoType(boolean seqLogoType) {
		this.seqLogoType = seqLogoType;
	}

	public void setSequenceType(int sequenceType) {
		this.sequenceType = sequenceType;
	}

	public void setAutoSequenceType(boolean autoSequenceType) {
		this.autoSequenceType = autoSequenceType;
	}

	public void setColorScheme(SequenceLogoColorScheme colorScheme) {
		this.colorScheme = colorScheme == null ? SequenceLogoColorScheme.AUTO : colorScheme;
	}

	/** 复制自定义颜色，避免 GUI 修改映射后影响已经生成的图。 */
	public void setCustomColors(Map<Character, Color> colors) {
		customColors.clear();
		if (colors != null) {
			for (Map.Entry<Character, Color> entry : colors.entrySet()) {
				customColors.put(Character.toUpperCase(entry.getKey()), entry.getValue());
			}
		}
	}

	public void setAbscissaAngle(boolean abscissaAngle) {
		this.abscissaAngle = abscissaAngle;
	}

	public void setDrawingBoardWidth(double drawingBoardWidth) {
		this.drawingBoardWidth = drawingBoardWidth;
	}

	public void setdrawingBoardHeight(double drawingBoardHeight) {
		this.drawingBoardHeight = drawingBoardHeight;
	}

	public void setIsSeqLogoFontSizeDefault(Boolean isSeqLogoFontSizeDefault) {
		this.isSeqLogoFontSizeDefault = isSeqLogoFontSizeDefault;
	}

	public void setSeqLogoFontSize(int seqLogoFontSize) {
		this.seqLogoFontSize = seqLogoFontSize;
	}

	public void setSeqLogoFontWidth(double seqLogoFontWidth) {
		this.seqLogoFontWidth = seqLogoFontWidth;
	}

	public void setSeqLogoFontHeight(double seqLogoFontHeight) {
		this.seqLogoFontHeight = seqLogoFontHeight;
	}

	public void setSeqLogoFontType() {
		this.seqLogoFontType = new Font(SEQUENCE_LOGO_FONT_FAMILY, Font.BOLD, seqLogoFontSize);
	}

	public void setCoordinateAxisFontType(Font coordinateAxisFontType) {
		this.coordinateAxisFontType = coordinateAxisFontType;
	}

	// 一定要在画的高度设置完之后在进行设置
	public void setInitialCoordinate() {
		this.initialAbscissa = 150.0;
		this.initialOrdinate = drawingBoardHeight - 200;
	}
	
	public Triple<Integer, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>> getNFB() {
		return NFB;
	}

	public boolean getSeqLogoType() {
		return seqLogoType;
	}

	public int getSequenceType() {
		return sequenceType;
	}

	public boolean isAutoSequenceType() {
		return autoSequenceType;
	}

	public SequenceLogoColorScheme getColorScheme() {
		return colorScheme;
	}

	public LinkedHashMap<Character, Color> getCustomColors() {
		return new LinkedHashMap<>(customColors);
	}

	/** 绘制层只调用该方法取色，从而避免在 DNA 和蛋白质绘制代码中重复配色判断。 */
	public Color getSymbolColor(char symbol) {
		return colorScheme.getColor(symbol, sequenceType, customColors);
	}

	public boolean getAbscissaAngle() {
		return abscissaAngle;
	}

	public double getDrawingBoardWidth() {
		return drawingBoardWidth;
	}

	public double getdrawingBoardHeight() {
		return drawingBoardHeight;
	}

	public boolean getIsSeqLogoFontSizeDefault() {
		return isSeqLogoFontSizeDefault;
	}

	public int getSeqLogoFontSize() {
		return seqLogoFontSize;
	}

	public double getSeqLogoFontWidth() {
		return seqLogoFontWidth;
	}

	public double getSeqLogoFontHeight() {
		return seqLogoFontHeight;
	}

	public Font getSeqLogoFontType() {
		return seqLogoFontType;
	}

	public Font getCoordinateAxisFontType() {
		return coordinateAxisFontType;
	}
	
	public double getInitialAbscissa() {
		return initialAbscissa;
	}
	
	public double getInitialOrdinate() {
		return initialOrdinate;
	}
	
}


