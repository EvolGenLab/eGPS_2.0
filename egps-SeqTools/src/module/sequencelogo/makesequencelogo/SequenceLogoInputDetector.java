package module.sequencelogo.makesequencelogo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Sequence Logo 输入格式和序列类型自动识别器。
 * 识别采用保守策略：存在歧义时抛出带有明确提示的异常，不静默猜测。
 */
public final class SequenceLogoInputDetector {

	public static final String TYPE_FASTA = "Fasta";
	public static final String TYPE_FREQUENCY = "Frequency";
	public static final String TYPE_SEQUENCES = "Sequences";

	private static final String DNA_ALPHABET = "ACGTRYSWKMBDHVN";
	private static final String RNA_ALPHABET = "ACGURYSWKMBDHVN";
	private static final String PROTEIN_ALPHABET = "ACDEFGHIKLMNPQRSTVWYBXZJUO";
	private static final String CANONICAL_DNA = "ACGTN";
	private static final String CANONICAL_RNA = "ACGUN";

	private SequenceLogoInputDetector() {
	}

	/** 根据非空行的结构识别 FASTA、频率矩阵或逐行序列。 */
	public static String detectInputType(File file) throws IOException {
		List<String> lines = readNonEmptyLines(file);
		if (lines.isEmpty()) {
			// 所有会显示在 GUI 中的异常消息统一使用英文。
			throw new IllegalArgumentException(
					"The input is empty, so the import data type cannot be detected. "
							+ "Check the input or select Import data type manually.");
		}

		if (lines.get(0).startsWith(">")) {
			validateFastaStructure(lines);
			return TYPE_FASTA;
		}
		if (isFrequencyMatrix(lines)) {
			return TYPE_FREQUENCY;
		}
		if (isPlainSequenceList(lines)) {
			return TYPE_SEQUENCES;
		}

		throw new IllegalArgumentException(
				"The import data type could not be detected. Supported formats are FASTA, "
						+ "a frequency matrix whose header starts with 'position', or equal-length sequences "
						+ "with one sequence per line. Check the input or select Import data type manually.");
	}

	/**
	 * 根据指定输入格式收集实际字符并识别 DNA、RNA 或蛋白质。
	 * 返回值与 MakeSequenceLogoParameter 一致：0 表示 DNA/RNA，1 表示蛋白质。
	 */
	public static int detectSequenceType(File file, String inputType) throws IOException {
		List<String> lines = readNonEmptyLines(file);
		// 即使 Import data type 是用户手动选择的，也先验证结构，避免在错误格式上推断字母表。
		validateSelectedInputType(lines, inputType);
		Set<Character> symbols = collectSymbols(lines, inputType);
		if (symbols.isEmpty()) {
			throw new IllegalArgumentException(
					"No valid sequence symbols were found, so Sequence type cannot be detected.");
		}

		boolean allDna = containsOnly(symbols, DNA_ALPHABET);
		boolean allRna = containsOnly(symbols, RNA_ALPHABET);
		boolean allProtein = containsOnly(symbols, PROTEIN_ALPHABET);
		boolean hasT = symbols.contains('T');
		boolean hasU = symbols.contains('U');

		if (hasT && hasU && containsOnly(symbols, DNA_ALPHABET + "U")) {
			throw new IllegalArgumentException(
					"The input contains both T and U, so it cannot be determined whether it is "
							+ "mixed nucleic-acid data or protein data. Select Sequence type manually.");
		}

		// 频率矩阵的列名就是完整字母表，A/C/G/T 或 A/C/G/U 可直接可靠判断。
		if (TYPE_FREQUENCY.equals(inputType)) {
			if (allDna && hasT && !hasU) {
				return 0;
			}
			if (allRna && hasU && !hasT) {
				return 0;
			}
			if (allProtein && hasProteinExclusiveSymbol(symbols)) {
				return 1;
			}
		}

		if (allProtein && hasProteinExclusiveSymbol(symbols)) {
			return 1;
		}
		if (allDna && hasT && !hasU && canonicalFraction(symbols, CANONICAL_DNA) >= 0.8) {
			return 0;
		}
		if (allRna && hasU && !hasT && canonicalFraction(symbols, CANONICAL_RNA) >= 0.8) {
			return 0;
		}
		if (allDna && allRna) {
			throw new IllegalArgumentException(
					"The sequences contain neither T nor U, so DNA and RNA cannot be distinguished. "
							+ "Select Sequence type manually.");
		}
		if (allProtein) {
			throw new IllegalArgumentException(
					"The symbol set could represent either degenerate nucleic-acid sequences or protein "
							+ "sequences. Select Sequence type manually.");
		}

		throw new IllegalArgumentException(
				"The input contains symbols outside the standard DNA, RNA, and protein alphabets. "
						+ "Check the input or select Sequence type manually.");
	}

	private static void validateSelectedInputType(List<String> lines, String inputType) {
		if (lines.isEmpty()) {
			throw new IllegalArgumentException(
					"The input is empty, so Sequence type cannot be detected.");
		}
		if (TYPE_FASTA.equals(inputType)) {
			validateFastaStructure(lines);
		} else if (TYPE_FREQUENCY.equals(inputType) && !isFrequencyMatrix(lines)) {
			throw new IllegalArgumentException(
					"The input does not match the Frequency matrix format, so Sequence type cannot be detected.");
		} else if (TYPE_SEQUENCES.equals(inputType) && !isPlainSequenceList(lines)) {
			throw new IllegalArgumentException(
					"The input is not a list of equal-length sequences, so Sequence type cannot be detected.");
		}
	}

	private static List<String> readNonEmptyLines(File file) throws IOException {
		List<String> lines = new ArrayList<>();
		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			String line;
			while ((line = reader.readLine()) != null) {
				String trimmed = line.trim();
				if (!trimmed.isEmpty()) {
					lines.add(trimmed);
				}
			}
		}
		return lines;
	}

	private static void validateFastaStructure(List<String> lines) {
		boolean hasSequence = false;
		boolean hasHeader = false;
		boolean currentEntryHasSequence = false;
		for (String line : lines) {
			if (line.startsWith(">")) {
				if (hasHeader && !currentEntryHasSequence) {
					throw new IllegalArgumentException(
							"The FASTA input contains a header without sequence data.");
				}
				hasHeader = true;
				currentEntryHasSequence = false;
			} else {
				if (!hasHeader || !isSequenceText(line)) {
					throw new IllegalArgumentException(
							"The FASTA structure or sequence symbols are invalid. Check the input.");
				}
				hasSequence = true;
				currentEntryHasSequence = true;
			}
		}
		if (!hasSequence || !currentEntryHasSequence) {
			throw new IllegalArgumentException("The FASTA input contains no usable sequence data.");
		}
	}

	private static boolean isFrequencyMatrix(List<String> lines) {
		String[] header = lines.get(0).split("\\s+");
		if (header.length < 3 || !"position".equalsIgnoreCase(header[0])) {
			return false;
		}
		for (int index = 1; index < header.length; index++) {
			if (header[index].length() != 1 || !Character.isLetter(header[index].charAt(0))) {
				return false;
			}
		}
		if (lines.size() < 2) {
			return false;
		}
		for (int row = 1; row < lines.size(); row++) {
			String[] values = lines.get(row).split("\\s+");
			if (values.length != header.length) {
				return false;
			}
			try {
				Integer.parseInt(values[0]);
				for (int column = 1; column < values.length; column++) {
					Double.parseDouble(values[column]);
				}
			} catch (NumberFormatException exception) {
				return false;
			}
		}
		return true;
	}

	private static boolean isPlainSequenceList(List<String> lines) {
		int expectedLength = -1;
		for (String line : lines) {
			if (!isSequenceText(line)) {
				return false;
			}
			if (expectedLength < 0) {
				expectedLength = line.length();
			} else if (line.length() != expectedLength) {
				return false;
			}
		}
		return expectedLength > 0;
	}

	private static boolean isSequenceText(String text) {
		return text.matches("[A-Za-z.*?-]+");
	}

	private static Set<Character> collectSymbols(List<String> lines, String inputType) {
		Set<Character> symbols = new HashSet<>();
		if (TYPE_FREQUENCY.equals(inputType)) {
			String[] header = lines.get(0).split("\\s+");
			for (int index = 1; index < header.length; index++) {
				symbols.add(Character.toUpperCase(header[index].charAt(0)));
			}
			return symbols;
		}

		for (String line : lines) {
			if (TYPE_FASTA.equals(inputType) && line.startsWith(">")) {
				continue;
			}
			for (char symbol : line.toUpperCase().toCharArray()) {
				// Gap、缺失值和终止符不参与字母表判断。
				if (symbol != '-' && symbol != '.' && symbol != '?' && symbol != '*') {
					symbols.add(symbol);
				}
			}
		}
		return symbols;
	}

	private static boolean containsOnly(Set<Character> symbols, String alphabet) {
		for (char symbol : symbols) {
			if (alphabet.indexOf(symbol) < 0) {
				return false;
			}
		}
		return true;
	}

	private static boolean hasProteinExclusiveSymbol(Set<Character> symbols) {
		String nucleotideUnion = DNA_ALPHABET + RNA_ALPHABET;
		for (char symbol : symbols) {
			if (nucleotideUnion.indexOf(symbol) < 0) {
				return true;
			}
		}
		return false;
	}

	private static double canonicalFraction(Set<Character> symbols, String canonicalAlphabet) {
		int canonicalCount = 0;
		for (char symbol : symbols) {
			if (canonicalAlphabet.indexOf(symbol) >= 0) {
				canonicalCount++;
			}
		}
		return symbols.isEmpty() ? 0.0 : (double) canonicalCount / symbols.size();
	}
}


