package datamanager;

import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoMechanicalAm;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ThermoMechanicalCm;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.ThermoMechanicalMaterial;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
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
    this.removeDualityOnElements(thermalModel, ThermoMechanicalAm.THERMAL);
    this.removeDualityOnDegenerations(thermalModel, ThermoMechanicalMaterial.THERMAL);
    this.removeDualityOnMaterials(thermalModel, ThermoMechanicalMaterial.THERMAL);
    this.removeDualityOnProblemDriver(thermalModel, ThermoMechanicalPd.THERMAL);
    this.removeDualityOnGlobalAnalysisModels(thermalModel, ThermoMechanicalAm.THERMAL);
    this.removeDualityOnAnalysisModels(thermalModel, ThermoMechanicalAm.THERMAL);
    this.removeDualityOnConstitutiveModels(thermalModel, ThermoMechanicalCm.THERMAL);


  }

  private void removeDualityOnMechanicalModel() {
    this.removeDualityOnElements(mechanicalModel,ThermoMechanicalAm.MECHANICAL);
    this.removeDualityOnDegenerations(mechanicalModel, ThermoMechanicalMaterial.MECHANICAL);
    this.removeDualityOnMaterials(mechanicalModel, ThermoMechanicalMaterial.MECHANICAL);
    this.removeDualityOnProblemDriver(mechanicalModel, ThermoMechanicalPd.MECHANICAL);
    this.removeDualityOnGlobalAnalysisModels(mechanicalModel, ThermoMechanicalAm.MECHANICAL);
    this.removeDualityOnAnalysisModels(mechanicalModel, ThermoMechanicalAm.MECHANICAL);
    this.removeDualityOnConstitutiveModels(mechanicalModel, ThermoMechanicalCm.MECHANICAL);


  }

  private void removeDualityOnElements(Model model, boolean pysics) {    
    Element auxElem;
    Iterator<Element> elemIterator = model.getElementsList().iterator();
    while (elemIterator.hasNext()) {
      auxElem = elemIterator.next();
      if (pysics == ThermoMechanicalAm.THERMAL) {
        if (auxElem.getAnalysisModel() instanceof ThermoMechanicalAm) {
          auxElem.setAnalysisModel(((ThermoMechanicalAm)auxElem.getAnalysisModel()).getThermalAnalysisModel());
        }
        if (auxElem.getConstitutiveModel() instanceof ThermoMechanicalCm) {
          auxElem.setConstitutiveModel(((ThermoMechanicalCm)auxElem.getConstitutiveModel()).getThermalConstitutiveModel());
        }
        if (auxElem.getProblemDriver() instanceof ThermoMechanicalPd) {
          auxElem.setProblemDriver(((ThermoMechanicalPd)auxElem.getProblemDriver()).getThermalProblemDriver());
        }
        Iterator<Degeneration> degenIterator = auxElem.getDegenerations().iterator();
        Degeneration auxDegen;
        while (degenIterator.hasNext()) {
          auxDegen = degenIterator.next();
          if (auxDegen instanceof PrescribedDegeneration) {
            if (auxDegen.getMaterial() instanceof ThermoMechanicalMaterial) {
              ((PrescribedDegeneration)auxDegen).setMaterial(((ThermoMechanicalMaterial)auxDegen.getMaterial()).getThermalMaterial());
            }
          }
        }
      } else {
        if (auxElem.getAnalysisModel() instanceof ThermoMechanicalAm) {
          auxElem.setAnalysisModel(((ThermoMechanicalAm)auxElem.getAnalysisModel()).getMechanicalAnalysisModel());
        }
        if (auxElem.getConstitutiveModel() instanceof ThermoMechanicalCm) {
          auxElem.setConstitutiveModel(((ThermoMechanicalCm)auxElem.getConstitutiveModel()).getMechanicalConstitutiveModel());
        }
        if (auxElem.getProblemDriver() instanceof ThermoMechanicalPd) {
          auxElem.setProblemDriver(((ThermoMechanicalPd)auxElem.getProblemDriver()).getMechanicalProblemDriver());
        }
        Iterator<Degeneration> degenIterator = auxElem.getDegenerations().iterator();
        Degeneration auxDegen;
        while (degenIterator.hasNext()) {
          auxDegen = degenIterator.next();
          if (auxDegen instanceof PrescribedDegeneration) {
            if (auxDegen.getMaterial() instanceof ThermoMechanicalMaterial) {
              ((PrescribedDegeneration)auxDegen).setMaterial(((ThermoMechanicalMaterial)auxDegen.getMaterial()).getMechanicalMaterial());
            }
          }
        }
      }      
    }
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
    ArrayList<AnalysisModel> analysisModelsList = model.getAnalysisModelsList();
    for (int i = 0; i < analysisModelsList.size(); i++) {
      aux = analysisModelsList.get(i);
      if (aux instanceof ThermoMechanicalAm) {
        if (physics == ThermoMechanicalAm.THERMAL) {
          aux = ((ThermoMechanicalAm) aux).getThermalAnalysisModel();
        } else {
          aux = ((ThermoMechanicalAm) aux).getMechanicalAnalysisModel();
        }
        analysisModelsList.set(i, aux);
      }
      
    }
  }


  private void removeDualityOnConstitutiveModels(Model model, boolean physics) {
    ConstitutiveModel aux;
    ArrayList<ConstitutiveModel> constitutiveModelsList = model.getConstitutiveModelsList();
    for (int i = 0; i < constitutiveModelsList.size(); i++) {
      aux = constitutiveModelsList.get(i);
      if (aux instanceof ThermoMechanicalCm) {
        if (physics == ThermoMechanicalCm.THERMAL) {
          aux = ((ThermoMechanicalCm) aux).getThermalConstitutiveModel();
        } else {
          aux = ((ThermoMechanicalCm) aux).getMechanicalConstitutiveModel();
        }
        constitutiveModelsList.set(i, aux);
      }      
    }
  }

  private void removeDualityOnMaterials(Model model, boolean physics) {
    Material aux;   
    ArrayList<Material> materialsList = model.getMaterialsList();
    for (int i = 0; i < materialsList.size(); i++) {
      aux = materialsList.get(i);
      if (aux instanceof ThermoMechanicalMaterial) {
        if (physics == ThermoMechanicalMaterial.THERMAL) {
          aux = ((ThermoMechanicalMaterial) aux).getThermalMaterial();
        } else {
          aux = ((ThermoMechanicalMaterial) aux).getMechanicalMaterial();
        }
        materialsList.set(i, aux);
      }      
    }    
  }  

  private void removeDualityOnDegenerations(Model model, boolean physics) {
    Degeneration aux;
    ArrayList<Degeneration> degenerationsList = model.getDegenerationsList();
    for (int i = 0; i < degenerationsList.size(); i++) {
      aux = degenerationsList.get(i);
      if (aux instanceof PrescribedDegeneration) {
        if (aux.getMaterial() instanceof ThermoMechanicalMaterial) {
          if (physics == ThermoMechanicalMaterial.THERMAL) {
            ((PrescribedDegeneration)aux).setMaterial(((ThermoMechanicalMaterial)aux.getMaterial()).getThermalMaterial());
          } else {
            ((PrescribedDegeneration)aux).setMaterial(((ThermoMechanicalMaterial)aux.getMaterial()).getMechanicalMaterial());
          }
          degenerationsList.set(i, aux);
        }        
      }      
    }
  }


}
