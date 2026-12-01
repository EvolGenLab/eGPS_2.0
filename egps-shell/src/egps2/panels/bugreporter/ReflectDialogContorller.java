package egps2.panels.bugreporter;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.Map;

import javax.swing.SwingUtilities;

import egps2.panels.dialog.SwingDialog;

/**
 * ReflectDialogContorller is a reusable Swing panel or dialog within eGPS.
 */
public class ReflectDialogContorller {

	public static final String ISSUES_URL = "https://github.com/EvolGenLab/eGPS_2.0/issues";

	public void sentEMail(Map<String, String> inforMap) {
		String reportText = formatReport(inforMap);
		Runnable notifyTask = () -> {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(reportText), null);
			SwingDialog.showInfoMSGDialog(
					"Feedback copied",
					"Your bug report has been copied to the clipboard.\n"
							+ "Please submit it at: " + ISSUES_URL
							+ "\nor email it to: yudalang@ucas.edu.cn ; lihaipeng@sinh.ac.cn");
		};
		if (SwingUtilities.isEventDispatchThread()) {
			notifyTask.run();
		} else {
			SwingUtilities.invokeLater(notifyTask);
		}
	}

	private static String formatReport(Map<String, String> inforMap) {
		StringBuilder sb = new StringBuilder();
		if (inforMap != null) {
			for (Map.Entry<String, String> entry : inforMap.entrySet()) {
				sb.append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
			}
		}
		return sb.toString();
	}

}
