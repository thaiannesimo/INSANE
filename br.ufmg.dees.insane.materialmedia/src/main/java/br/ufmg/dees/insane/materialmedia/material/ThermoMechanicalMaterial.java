package br.ufmg.dees.insane.materialmedia.material;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.HeatTransferConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class ThermoMechanicalMaterial extends MultiphysicsMaterial {
  
  private static final long serialVersionUID = 1L;
  
  //Keys to change the acive properties
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;
  
  private boolean activePhysics;
  
  //Inner references to both materials
  private Material thermalMaterial;
  private Material mechanicalMaterial;
  
  /**
   * Inform the user the active physics as a String.
   * @return The active physics.
   */
  public String getActivePhysics() {
    if (activePhysics == THERMAL) {
      return "THERMAL";
    } else {
      return "MECHANICAL";
    }
  }

  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  public void setActivePhysics(boolean activePhysics) {   
    this.activePhysics = activePhysics;
  }

  /**
   * Constructs a Linear Thermo-structural Isotropic Material and sets its
   * label to "LinearThermoStructuralMaterial".
   */
  public ThermoMechanicalMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    activePhysics = THERMAL;
  }
  
  /**
   * isCombinable.
   * @param a cm
   * @return true or false
   */
  public boolean isCombinable(ConstitutiveModel a) {
    if (a instanceof LinearElasticConstModel) {
      return true;
    } else if (a instanceof HeatTransferConstitutiveModel) {
      return true;
    }
    return false;
  }
  
  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.isCombinable(constModel, am);
    } else {
      return mechanicalMaterial.isCombinable(constModel, am);
    }
  }
  
  
  
  @Override
  public IMatrix getPt() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPt();
    } else {
      return mechanicalMaterial.getPt();
    }
  }
  
  @Override
  public IMatrix getPt(IMatrix e) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPt(e);
    } else {
      return mechanicalMaterial.getPt(e);
    }
  }
  
  @Override
  public IMatrix getPs(IMatrix e) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPs();
    } else {
      return mechanicalMaterial.getPs();
    }
  }
  
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getConstitutiveModels();
    } else {
      return mechanicalMaterial.getConstitutiveModels();
    }
  }
  
  @Override
  public Double getMaterialValues(String key) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValues(key);
    } else {
      return mechanicalMaterial.getMaterialValues(key);
    }
  }
  
  @Override
  public HashMap<String, Double> getMaterialValues() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValues();
    } else {
      return mechanicalMaterial.getMaterialValues();
    }
  }
  
  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValues(am);
    } else {
      return mechanicalMaterial.getMaterialValues(am);
    }
  }
}
