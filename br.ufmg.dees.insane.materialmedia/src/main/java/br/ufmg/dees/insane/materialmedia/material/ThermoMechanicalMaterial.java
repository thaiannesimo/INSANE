package br.ufmg.dees.insane.materialmedia.material;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.HeatTransferConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class ThermoMechanicalMaterial extends MultiphysicsMaterial implements TemperatureDependable {

  private static final long serialVersionUID = 1L;

  //Keys to change the active properties
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;

  private boolean activePhysics;

  //Inner references to both materials
  private Material thermalMaterial;
  private Material mechanicalMaterial;

  
  public Material getThermalMaterial() {
    return thermalMaterial;
  }
  
  public Material getMechanicalMaterial() {
    return mechanicalMaterial;
  } 
  
  public void setMechanicalMaterial(Material mechanicalMaterial) {
    this.mechanicalMaterial = mechanicalMaterial;
  }

  public void setThermalMaterial(Material thermalMaterial) {
    this.thermalMaterial = thermalMaterial;
  }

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
   * Constructs a empty Thermo-mechanical Material.
   */
  public ThermoMechanicalMaterial() {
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
  
  public IMatrix getPs() {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getPs();
    } else {
      return mechanicalMaterial.getPs();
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
  
  @Override
  public double[] getMaterialValueAsVector(String key) {
    if (activePhysics == THERMAL) {
      return thermalMaterial.getMaterialValueAsVector(key);
    } else {
      return mechanicalMaterial.getMaterialValueAsVector(key);
    }
  }

  //TODO: include exception handling
  @Override
  public void setTemperature(double temperature) {
    if (activePhysics == THERMAL) {
      if (thermalMaterial instanceof TemperatureDependable) {
        ((TemperatureDependable)thermalMaterial).setTemperature(temperature);
      }      
    } else {
      if (mechanicalMaterial instanceof TemperatureDependable) {
        ((TemperatureDependable)mechanicalMaterial).setTemperature(temperature);
      }
    }
  }

  //TODO: include exception handling
  @Override
  public double getTemperature() {
    if (activePhysics == THERMAL) {
      if (thermalMaterial instanceof TemperatureDependable) {
        return ((TemperatureDependable)thermalMaterial).getTemperature();
      }      
    } else {
      if (mechanicalMaterial instanceof TemperatureDependable) {
        return ((TemperatureDependable)mechanicalMaterial).getTemperature();
      }
    }
    return 0.0;
  }
  
  public int getTemperatureDependenceIntegrationOrder() {
    if (activePhysics == THERMAL) {
      if (thermalMaterial instanceof TemperatureDependable) {
        return ((TemperatureDependable)thermalMaterial).getTemperatureDependenceIntegrationOrder();
      }      
    } else {
      if (mechanicalMaterial instanceof TemperatureDependable) {
        return ((TemperatureDependable)mechanicalMaterial).getTemperatureDependenceIntegrationOrder();
      }
    }
    return 0;
  }
}

