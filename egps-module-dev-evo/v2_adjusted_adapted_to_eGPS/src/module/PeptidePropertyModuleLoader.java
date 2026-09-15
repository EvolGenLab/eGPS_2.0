package module;

import egps2.frame.ModuleFace;
import egps2.modulei.IModuleLoader;
import egps2.modulei.ModuleClassification;
import egps2.modulei.ModuleVersion;

public final class PeptidePropertyModuleLoader implements IModuleLoader {

    @Override
    public String getTabName() {
        return "Peptide Property";
    }

    @Override
    public String getShortDescription() {
        return "Native eGPS module example for peptide and protein property calculation.";
    }

    @Override
    public ModuleVersion getVersion() {
        return new ModuleVersion(0, 1, 0);
    }

    @Override
    public ModuleFace getFace() {
        return new PeptidePropertyModuleFace(this);
    }

    @Override
    public int[] getCategory() {
        return ModuleClassification.getOneModuleClassification(
                ModuleClassification.BYFUNCTIONALITY_SIMPLE_TOOLS_INDEX,
                ModuleClassification.BYAPPLICATION_PROTEOMICS_INDEX,
                ModuleClassification.BYCOMPLEXITY_LEVEL_1_INDEX,
                ModuleClassification.BYDEPENDENCY_ONLY_EMPLOY_CONTAINER
        );
    }
}
