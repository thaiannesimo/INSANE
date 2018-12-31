package datamanager;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ThermoMechanicalCm;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.ThermoMechanicalMaterial;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ThermoMechanicalPd;

public class ClonedModelsThermoMecDataManager extends ThermoMechanicalDataManager {
  
  public static final String THERMAL_MODEL = "THERMAL_MODEL";
  public static final String MECHANICAL_MODEL = "MECHANICAL_MODEL";
  public static final String THERMAL_ASSEMBLER = "THERMAL_ASSEMBLER";
  public static final String MECHANICAL_ASSEMBLER = "MECHANICAL_ASSEMBLER";  
  
  public ClonedModelsThermoMecDataManager() {
    super();
  }
  
  public void setThermalModel(Model model) {
    this.thermalModel = model;
    super.addModel(THERMAL_MODEL, model);
  }
  
  public void setMechanicalModel(Model model) {
    this.mechanicalModel = model;
  }
  
  public void setThermalAssembler(Assembler assembler) {
    this.thermalAssembler = assembler;
  }
  
  public void setMechanicalAssembler(Assembler assembler) {
    this.mechanicalAssembler = assembler;
  }
  
  public void removeDuality() {
    removeDualityOnThermalModel();
    removeDualityOnMechanicalModel();
  }
  
  private void removeDualityOnThermalModel() {
    this.removeDualityOnProblemDriver(thermalModel, ThermoMechanicalAm.THERMAL);
    this.removeDualityOnGlobalAnalysisModels(thermalModel, ThermoMechanicalAm.THERMAL);
    this.removeDualityOnAnalysisModels(thermalModel, ThermoMechanicalAm.THERMAL);
    this.removeDualityOnConstitutiveModels(thermalModel, ThermoMechanicalCm.THERMAL);
    this.removeDualityOnMaterials(thermalModel, ThermoMechanicalMaterial.THERMAL);   
  }
  
  private void removeDualityOnMechanicalModel() {
    this.removeDualityOnProblemDriver(mechanicalModel, ThermoMechanicalAm.MECHANICAL);
    this.removeDualityOnGlobalAnalysisModels(mechanicalModel, ThermoMechanicalAm.MECHANICAL);
    this.removeDualityOnAnalysisModels(mechanicalModel, ThermoMechanicalAm.MECHANICAL);
    this.removeDualityOnConstitutiveModels(mechanicalModel, ThermoMechanicalCm.MECHANICAL);
    this.removeDualityOnMaterials(mechanicalModel, ThermoMechanicalMaterial.MECHANICAL);       
  }
  
  private void removeDualityOnProblemDriver(Model model, boolean physics) {
    ThermoMechanicalPd problemDriver = (ThermoMechanicalPd)model.getProblemDriver();

    if (physics == ThermoMechanicalPd.THERMAL) {
      model.setProblemDriver(problemDriver.getThermalProblemDriver());
    } else {
      model.setProblemDriver(problemDriver.getMechanicalProblemDriver());
    }
  }
  
  private void removeDualityOnGlobalAnalysisModels(Model model, boolean physics) {
    ThermoMechanicalAm globalAm = (ThermoMechanicalAm)model.getGlobalAnalysisModel();

    if (physics == ThermoMechanicalAm.THERMAL) {
      model.setGlobalAnalysisModel(globalAm.getThermalAnalysisModel());
    } else {
      model.setGlobalAnalysisModel(globalAm.getMechanicalAnalysisModel());
    }
  }
  
  private void removeDualityOnAnalysisModels(Model model, boolean physics) {
    AnalysisModel aux;
    Iterator<AnalysisModel> analysisModelsListIerator = model.getAnalysisModelsList().iterator();
    while (analysisModelsListIerator.hasNext()) {
      aux = analysisModelsListIerator.next();
      if (aux instanceof ThermoMechanicalAm) {
        if (physics == ThermoMechanicalAm.THERMAL) {
          aux = ((ThermoMechanicalAm) aux).getThermalAnalysisModel();
        } else {
          aux = ((ThermoMechanicalAm) aux).getMechanicalAnalysisModel();
        }  
      }
    }
  }

  
  private void removeDualityOnConstitutiveModels(Model model, boolean physics) {
    ConstitutiveModel aux;
    Iterator<ConstitutiveModel> constModelListIerator = 
        model.getConstitutiveModelsList().iterator();
    while (constModelListIerator.hasNext()) {
      aux = constModelListIerator.next();
      if (aux instanceof ThermoMechanicalCm) {
        if (physics == ThermoMechanicalCm.THERMAL) {
          aux = ((ThermoMechanicalCm) aux).getThermalConstitutiveModel();
        } else {
          aux = ((ThermoMechanicalCm) aux).getMechanicalConstitutiveModel();
        }
      }
    }
  }
  
  private void removeDualityOnMaterials(Model model, boolean physics) {
    Material aux;
    Iterator<Material> materialListIerator = model.getMaterialsList().iterator();
    while (materialListIerator.hasNext()) {
      aux = materialListIerator.next();
      if (aux instanceof ThermoMechanicalMaterial) {
        if (physics == ThermoMechanicalMaterial.THERMAL) {
          aux = ((ThermoMechanicalMaterial)aux).getThermalMaterial();
        } else {
          aux = ((ThermoMechanicalMaterial)aux).getMechanicalMaterial();
        }
      }
    }
  }  
  
  
  
  
}
