package egps2;

import java.awt.Font;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.alibaba.fastjson.JSONObject;

import egps2.panels.FontAppearancePanel;
import egps2.panels.pref.GlobalFontFamilyPanel;
import egps2.utils.LaunchPropertyDTO;

/** Regression checks for global font-family propagation and configuration compatibility. */
public class GlobalFontFamilyTest {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("temp"));
        Path isolatedHome = Files.createTempDirectory(Path.of("temp"), "egps-global-font-test-").toAbsolutePath();
        System.setProperty("user.home", isolatedHome.toString());

        LaunchProperty seed = new LaunchProperty();
        setDistinctFontSizesAndStyles(seed);
        writeLegacyConfiguration(seed);

        LaunchProperty property = LaunchProperty.getInstance();
        check(property.getGlobalFontFamily().equals(property.getDefaultFont().getFamily()),
                "Old configuration did not fall back to the default font family.");
        Font[] originalFonts = allFonts(property);

        AtomicReference<Font[]> appearanceFontsReference = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            PreferencePanel preferencePanel = new PreferencePanel(property);
            List<FontAppearancePanel> panels = preferencePanel.getAppearanceFontPanels();
            check(panels.size() == 20, "Expected all 20 existing font controls.");
            appearanceFontsReference.set(panels.stream().map(p -> p.getExampleLabel().getFont()).toArray(Font[]::new));

            GlobalFontFamilyPanel globalPanel = preferencePanel.getGlobalFontFamilyPanel();
            globalPanel.setSelectedFamily("Serif");

            Font[] beforeGlobalChange = appearanceFontsReference.get();
            for (int i = 0; i < panels.size(); i++) {
                Font updated = panels.get(i).getExampleLabel().getFont();
                check(updated.getFamily().equals("Serif"), "Global family did not reach " + panels.get(i).getName());
                check(updated.getSize() == beforeGlobalChange[i].getSize(), "Font size changed for " + panels.get(i).getName());
                check(updated.getStyle() == beforeGlobalChange[i].getStyle(), "Font style changed for " + panels.get(i).getName());
            }

            FontAppearancePanel tableFontPanel = panels.stream()
                    .filter(panel -> "Table cells".equals(panel.getName()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Table cell font control not found."));
            tableFontPanel.setFontFamily("Monospaced");
            preferencePanel.applyAppearanceFontSettings();
        });

        Font[] updatedFonts = allFonts(property);
        String[] fontNames = allFontNames();
        for (int i = 0; i < updatedFonts.length; i++) {
            String expectedFamily = "tableFont".equals(fontNames[i]) ? "Monospaced" : "Serif";
            check(updatedFonts[i].getFamily().equals(expectedFamily),
                    fontNames[i] + " has unexpected family " + updatedFonts[i].getFamily());
            check(updatedFonts[i].getSize() == originalFonts[i].getSize(), fontNames[i] + " size changed.");
            check(updatedFonts[i].getStyle() == originalFonts[i].getStyle(), fontNames[i] + " style changed.");
        }

        check(property.getGlobalFontFamily().equals("Serif"), "Selected global family was not stored.");
        property.applyFontsToUIManager();
        check(UIManager.getFont("Menu.font").equals(property.getMenuFistLevelFont()), "Menu UIManager mapping failed.");
        check(UIManager.getFont("OptionPane.messageFont").equals(property.getDialogContentFont()), "Dialog UIManager mapping failed.");
        check(UIManager.getFont("Table.font").equals(property.getTableFont()), "Table UIManager mapping failed.");
        check(UIManager.getFont("ProgressBar.font").equals(property.getProgressBarFont()), "Hidden font UIManager mapping failed.");

        property.saveTheProperties(false);
        LaunchProperty reloaded = LaunchProperty.getInstance();
        check(reloaded.getGlobalFontFamily().equals("Serif"), "Global family did not survive save and reload.");
        check(reloaded.getTableFont().getFamily().equals("Monospaced"), "Category adjustment did not survive save and reload.");
        Font[] reloadedFonts = allFonts(reloaded);
        for (int i = 0; i < updatedFonts.length; i++) {
            check(reloadedFonts[i].getFamily().equals(updatedFonts[i].getFamily()), fontNames[i] + " family changed after reload.");
            check(reloadedFonts[i].getSize() == updatedFonts[i].getSize(), fontNames[i] + " size changed after reload.");
            check(reloadedFonts[i].getStyle() == updatedFonts[i].getStyle(), fontNames[i] + " style changed after reload.");
        }

        System.out.println("GlobalFontFamilyTest passed.");
    }

    private static void writeLegacyConfiguration(LaunchProperty property) throws Exception {
        Path jsonDirectory = Path.of(EGPSProperties.JSON_DIR);
        Files.createDirectories(jsonDirectory);
        JSONObject legacyJson = JSONObject.parseObject(JSONObject.toJSONString(new LaunchPropertyDTO(property)));
        legacyJson.remove("globalFontFamily");
        Files.writeString(jsonDirectory.resolve("defaultGlobalProperties.json"), legacyJson.toJSONString(),
                StandardCharsets.US_ASCII);
    }

    private static void setDistinctFontSizesAndStyles(LaunchProperty property) {
        Font[] fonts = new Font[26];
        for (int i = 0; i < fonts.length; i++) {
            fonts[i] = new Font("Dialog", i % 4, 10 + (i % 25));
        }
        setAllFonts(property, fonts);
    }

    private static void setAllFonts(LaunchProperty p, Font[] f) {
        int i = 0;
        p.setMenuFistLevelFont(f[i++]);
        p.setMenuSecondLevelFont(f[i++]);
        p.setSelectedTabTitleFont(f[i++]);
        p.setUnSelectedTabTitleFont(f[i++]);
        p.setDefaultFont(f[i++]);
        p.setDefaultTitleFont(f[i++]);
        p.setDocumentFont(f[i++]);
        p.setDialogTitleFont(f[i++]);
        p.setDialogContentFont(f[i++]);
        p.setDialogButtonFont(f[i++]);
        p.setLabelFont(f[i++]);
        p.setButtonFont(f[i++]);
        p.setCheckBoxFont(f[i++]);
        p.setTextFieldFont(f[i++]);
        p.setTextAreaFont(f[i++]);
        p.setComboBoxFont(f[i++]);
        p.setTableFont(f[i++]);
        p.setTableHeaderFont(f[i++]);
        p.setListFont(f[i++]);
        p.setTreeFont(f[i++]);
        p.setToolTipFont(f[i++]);
        p.setToolBarFont(f[i++]);
        p.setProgressBarFont(f[i++]);
        p.setSliderFont(f[i++]);
        p.setSpinnerFont(f[i++]);
        p.setScrollPaneFont(f[i]);
    }

    private static Font[] allFonts(LaunchProperty p) {
        return new Font[] {
                p.getMenuFistLevelFont(), p.getMenuSecondLevelFont(), p.getSelectedTabTitleFont(),
                p.getUnSelectedTabTitleFont(), p.getDefaultFont(), p.getDefaultTitleFont(), p.getDocumentFont(),
                p.getDialogTitleFont(), p.getDialogContentFont(), p.getDialogButtonFont(), p.getLabelFont(),
                p.getButtonFont(), p.getCheckBoxFont(), p.getTextFieldFont(), p.getTextAreaFont(), p.getComboBoxFont(),
                p.getTableFont(), p.getTableHeaderFont(), p.getListFont(), p.getTreeFont(), p.getToolTipFont(),
                p.getToolBarFont(), p.getProgressBarFont(), p.getSliderFont(), p.getSpinnerFont(), p.getScrollPaneFont()
        };
    }

    private static String[] allFontNames() {
        return new String[] {
                "menuFirstLevelFont", "menuSecondLevelFont", "selectedTabTitleFont", "unselectedTabTitleFont",
                "defaultFont", "defaultTitleFont", "documentFont", "dialogTitleFont", "dialogContentFont",
                "dialogButtonFont", "labelFont", "buttonFont", "checkBoxFont", "textFieldFont", "textAreaFont",
                "comboBoxFont", "tableFont", "tableHeaderFont", "listFont", "treeFont", "toolTipFont",
                "toolBarFont", "progressBarFont", "sliderFont", "spinnerFont", "scrollPaneFont"
        };
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
