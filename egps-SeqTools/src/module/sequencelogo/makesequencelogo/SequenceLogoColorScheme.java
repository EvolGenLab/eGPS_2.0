package module.sequencelogo.makesequencelogo;

import java.awt.Color;
import java.util.Map;

/**
 * WebLogo 兼容的标准配色方案。
 * 字符分组和 CSS 命名颜色依据 WebLogo 3 官方手册定义；未命中的字符统一使用黑色。
 */
public enum SequenceLogoColorScheme {

	AUTO("Auto"),
	MONOCHROME("Monochrome"),
	BASE_PAIRING("Base pairing (NA default)"),
	CLASSIC("Classic (NA)"),
	HYDROPHOBICITY("Hydrophobicity (AA default)"),
	CHEMISTRY("Chemistry (AA)"),
	CHARGE("Charge (AA)"),
	CUSTOM("Custom");

	// 使用 CSS 标准颜色值，确保视觉效果与 WebLogo 一致。
	private static final Color BLACK = new Color(0x00, 0x00, 0x00);
	private static final Color BLUE = new Color(0x00, 0x00, 0xFF);
	private static final Color GREEN = new Color(0x00, 0x80, 0x00);
	private static final Color RED = new Color(0xFF, 0x00, 0x00);
	private static final Color PURPLE = new Color(0x80, 0x00, 0x80);
	private static final Color ORANGE = new Color(0xFF, 0xA5, 0x00);
	private static final Color DARK_ORANGE = new Color(0xFF, 0x8C, 0x00);

	private final String displayName;

	SequenceLogoColorScheme(String displayName) {
		this.displayName = displayName;
	}

	/**
	 * 返回指定字符的颜色。sequenceType 中 0 表示核酸，1 表示蛋白质。
	 */
	public Color getColor(char symbol, int sequenceType, Map<Character, Color> customColors) {
		char upperSymbol = Character.toUpperCase(symbol);
		SequenceLogoColorScheme effectiveScheme = this;
		if (this == AUTO) {
			// WebLogo 的 Auto：核酸默认 Base pairing，蛋白质默认 Hydrophobicity。
			effectiveScheme = sequenceType == 0 ? BASE_PAIRING : HYDROPHOBICITY;
		}

		switch (effectiveScheme) {
		case MONOCHROME:
			return BLACK;
		case BASE_PAIRING:
			return colorByGroups(upperSymbol, "TAU", DARK_ORANGE, "GC", BLUE);
		case CLASSIC:
			return colorByGroups(upperSymbol, "G", ORANGE, "TU", RED, "C", BLUE, "A", GREEN);
		case HYDROPHOBICITY:
			return colorByGroups(upperSymbol, "RKDENQ", BLUE, "SGHTAP", GREEN, "YVMCLFIW", BLACK);
		case CHEMISTRY:
			return colorByGroups(upperSymbol, "GSTYC", GREEN, "QN", PURPLE, "KRH", BLUE, "DE", RED,
					"AVLIPWFM", BLACK);
		case CHARGE:
			return colorByGroups(upperSymbol, "KRH", BLUE, "DE", RED);
		case CUSTOM:
			return customColors == null ? BLACK : customColors.getOrDefault(upperSymbol, BLACK);
		case AUTO:
		default:
			return BLACK;
		}
	}

	/**
	 * 使用“字符组、颜色”成对参数查找颜色，未属于任何分组的字符返回黑色。
	 */
	private static Color colorByGroups(char symbol, Object... groupsAndColors) {
		for (int index = 0; index < groupsAndColors.length; index += 2) {
			String symbols = (String) groupsAndColors[index];
			Color color = (Color) groupsAndColors[index + 1];
			if (symbols.indexOf(symbol) >= 0) {
				return color;
			}
		}
		return BLACK;
	}

	@Override
	public String toString() {
		return displayName;
	}
}


