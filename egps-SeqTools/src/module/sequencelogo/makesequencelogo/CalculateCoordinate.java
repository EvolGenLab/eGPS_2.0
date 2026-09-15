package module.sequencelogo.makesequencelogo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.tuple.Triple;

/**
* @author zjw
* @date 2022年9月1日
*类说明 用于计算每个碱基的坐标位置
*/
public class CalculateCoordinate {
 	
	public static List<LinkedHashMap<Character, ArrayList<Double>>> calculateCoordinate(
			MakeSequenceLogoParameter parameter) {

		Triple<Integer, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>, LinkedHashMap<Integer, LinkedHashMap<Character, Double>>> NFB = parameter.getNFB();
		boolean seqLogoType = parameter.getSeqLogoType();
		double seqLogoFontWidth = parameter.getSeqLogoFontWidth();
		double seqLogoFontHeight = parameter.getSeqLogoFontHeight();
		double abscissa = parameter.getInitialAbscissa();
		double initialOrdinate = parameter.getInitialOrdinate();
		LinkedHashMap<Integer, LinkedHashMap<Character, Double>> bitsOrFrequenceOfBasesPerPosition = new LinkedHashMap<Integer, LinkedHashMap<Character, Double>>();
		if (seqLogoType) {
			bitsOrFrequenceOfBasesPerPosition = NFB.getRight();
		} else {
			bitsOrFrequenceOfBasesPerPosition = NFB.getMiddle();
		}

		List<LinkedHashMap<Character, ArrayList<Double>>> coordinateOfBasesList = new ArrayList<>();		
		for (Map.Entry<Integer, LinkedHashMap<Character, Double>> entry1 : bitsOrFrequenceOfBasesPerPosition.entrySet()) {

			LinkedHashMap<Character, Double> bitsOrFrequenceOfBases = entry1.getValue();
			LinkedHashMap<Character, ArrayList<Double>> coordinateOfPerBase = new LinkedHashMap<Character, ArrayList<Double>>();			
			double ordinate = initialOrdinate;
			for (Map.Entry<Character, Double> entry2 : bitsOrFrequenceOfBases.entrySet()) {
				ArrayList<Double> coordinateOfPerBaseList = new ArrayList<Double>();
				double bitsOrFrequence = entry2.getValue();
				// 每个字形都会被归一化到这个精确的目标高度区域，因此直接按数据高度逐层堆叠。
				ordinate = ordinate - bitsOrFrequence * seqLogoFontHeight;
				coordinateOfPerBaseList.add(abscissa);
				coordinateOfPerBaseList.add(ordinate);
				// 第三个元素存需要缩放的比例
				coordinateOfPerBaseList.add(entry2.getValue());
							
				coordinateOfPerBase.put(entry2.getKey(), coordinateOfPerBaseList);
			}
			abscissa = abscissa + seqLogoFontWidth;
			
			coordinateOfBasesList.add(coordinateOfPerBase);			
		}
		
		return coordinateOfBasesList;
	}
}


