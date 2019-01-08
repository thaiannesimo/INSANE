package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class ThermoMechanicalPd extends MultiphysicsProblemDriver {

  private static final long serialVersionUID = 1L;

  //Keys to change the active behavior
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;

  private boolean activePhysics;

  //Inner references to both Analysis Models
  private ProblemDriver thermalProblemDriver;
  private ProblemDriver mechanicalProblemDriver;

  /**
   * The empty constructor.
   */
  public ThermoMechanicalPd() {
    super();
    this.activePhysics = THERMAL;
  }

  /**
   * The complete constructor.
   */
  public ThermoMechanicalPd(ProblemDriver thermalProblemDriver,
      ProblemDriver mechanicalProblemDriver) {
    super();
    this.thermalProblemDriver = thermalProblemDriver;
    this.mechanicalProblemDriver = mechanicalProblemDriver;
    this.activePhysics = THERMAL;
  }

  /**
   * Set the mechanical problem driver of this problem driver object.
   * @param am The mechanical problem driver.
   */
  public void setMechanicalMultiphysicsProblemDriver(ProblemDriver pd) {
    this.mechanicalProblemDriver = pd;
  }

  /**
   * Set the thermal problem driver of this problem driver object.
   * @param am The thermal problem driver.
   */
  public void setThermalMultiphysicsProblemDriver(ProblemDriver pd) {
    this.thermalProblemDriver = pd;
  }

  /**
   * Get the thermal problem driver of this problem driver object.
   */
  public ProblemDriver getThermalProblemDriver() {
    return thermalProblemDriver;
  }

  /**
   * Get the mechanical problem driver of this problem driver object.
   */
  public ProblemDriver getMechanicalProblemDriver() {
    return mechanicalProblemDriver;
  }

  /**
   * Inform the user whether the active physics is the thermal or not.
   */
  public boolean isActivePhysicsThermal() {
    if (activePhysics == THERMAL) {
      return true;
    } else {
      return false;
    }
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

  public IMatrix getLocalC(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getLocalC(e);
    } else {
      return mechanicalProblemDriver.getLocalC(e);
    }
  }

  public IMatrix getA(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getA(e);
    } else {
      return mechanicalProblemDriver.getA(e);
    }
  }

  public IMatrix getB(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getB(e);
    } else {
      return mechanicalProblemDriver.getB(e);
    }
  }

  public IMatrix getC(Element e) throws Exception{
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getC(e);
    } else {
      return mechanicalProblemDriver.getC(e);
    }
  }

  public IVector getE(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getE(e);
    } else {
      return mechanicalProblemDriver.getE(e);
    }
  }

  public IVector getF(Element e) throws Exception{
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getF(e);
    } else {
      return mechanicalProblemDriver.getF(e);
    }
  }
  
  public IVector getH(Element e) throws Exception{
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getH(e);
    } else {
      return mechanicalProblemDriver.getH(e);
    }
  }
  
  public IVector getH(Element e, double factor) throws Exception{
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getH(e, factor);
    } else {
      return mechanicalProblemDriver.getH(e, factor);
    }
  }

  public IVector getRpm(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getRpm(e);
    } else {
      return mechanicalProblemDriver.getRpm(e);
    }
  }

  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getIncrementalRNmComplementary(e);
    } else {
      return mechanicalProblemDriver.getIncrementalRNmComplementary(e);
    }
  }

  public IVector getRNmComplementary(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getRNmComplementary(e);
    } else {
      return mechanicalProblemDriver.getRNmComplementary(e);
    }
  }

  public IVector getRpmCauchy(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getRpmCauchy(e);
    } else {
      return mechanicalProblemDriver.getRpmCauchy(e);
    }
  }

  public IVector getQlm(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getQlm(e);
    } else {
      return mechanicalProblemDriver.getQlm(e);
    }
  }

  public IMatrix getCpm(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCpm(e);
    } else {
      return mechanicalProblemDriver.getCpm(e);
    }
  }

  public IMatrix getCnm(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCnm(e);
    } else {
      return mechanicalProblemDriver.getCnm(e);
    }
  }


  public IMatrix getIncrementalCnm(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getIncrementalCnm(e);
    } else {
      return mechanicalProblemDriver.getIncrementalCnm(e);
    }
  }
  
  public IMatrix getTotalCnm(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getTotalCnm(e);
    } else {
      return mechanicalProblemDriver.getTotalCnm(e);
    }
  }


  public IMatrix getCpn(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCpn(e);
    } else {
      return mechanicalProblemDriver.getCpn(e);
    }
  }
  
  public IMatrix getCpmCauchy(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCpmCauchy(e);
    } else {
      return mechanicalProblemDriver.getCpmCauchy(e);
    }
  }
  
  public IMatrix getGlm(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getGlm(e);
    } else {
      return mechanicalProblemDriver.getGlm(e);
    }
  }

  public IMatrix getIncrementalA(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getIncrementalA(e);
    } else {
      return mechanicalProblemDriver.getIncrementalA(e);
    }
  }

  public IMatrix getIncrementalB(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getIncrementalB(e);
    } else {
      return mechanicalProblemDriver.getIncrementalB(e);
    }
  }

  public IMatrix getIncrementalC(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getIncrementalC(e);
    } else {
      return mechanicalProblemDriver.getIncrementalC(e);
    }
  }
  
  public IMatrix getTotalA(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getTotalA(e);
    } else {
      return mechanicalProblemDriver.getTotalA(e);
    }
  }
  
  public IMatrix getTotalB(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getTotalB(e);
    } else {
      return mechanicalProblemDriver.getTotalB(e);
    }
  }
  
  public IMatrix getTotalC(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getTotalC(e);
    } else {
      return mechanicalProblemDriver.getTotalC(e);
    }
  }
  
  public IVector getRNm(Element e) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getRNm(e);
    } else {
      return mechanicalProblemDriver.getRNm(e);
    }
  }

  public IVector getTotalRNmComplementary(Element e) throws Exception {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getTotalRNmComplementary(e);
    } else {
      return mechanicalProblemDriver.getTotalRNmComplementary(e);
    }
  }
  
  public String getStateVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getStateVariableLabel();
    } else {
      return mechanicalProblemDriver.getStateVariableLabel();
    }
  }
  
  public String getDerivedStateVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getDerivedStateVariableLabel();
    } else {
      return mechanicalProblemDriver.getDerivedStateVariableLabel();
    }
  }
  
  public String getSecondDerivedStateVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getSecondDerivedStateVariableLabel();
    } else {
      return mechanicalProblemDriver.getSecondDerivedStateVariableLabel();
    }
  }
  
  public String getDualVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getDualVariableLabel();
    } else {
      return mechanicalProblemDriver.getDualVariableLabel();
    }
  }
  
  public String getInternalVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getInternalVariableLabel();
    } else {
      return mechanicalProblemDriver.getInternalVariableLabel();
    }
  }
  
  public String getInternalDualVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getInternalDualVariableLabel();
    } else {
      return mechanicalProblemDriver.getInternalDualVariableLabel();
    }
  }
  
  public String getMpInternalVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getMpInternalVariableLabel();
    } else {
      return mechanicalProblemDriver.getMpInternalVariableLabel();
    }
  }
  
  public String getMpInternalDualVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getMpInternalDualVariableLabel();
    } else {
      return mechanicalProblemDriver.getMpInternalDualVariableLabel();
    }
  }
  
  public String getUnknownDualVariableLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getUnknownDualVariableLabel();
    } else {
      return mechanicalProblemDriver.getUnknownDualVariableLabel();
    }
  }
  
  public String getCoefficientALabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCoefficientALabel();
    } else {
      return mechanicalProblemDriver.getCoefficientALabel();
    }
  }
  
  public String getCoefficientBLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCoefficientBLabel();
    } else {
      return mechanicalProblemDriver.getCoefficientBLabel();
    }
  }
  
  public String getCoefficientCLabel() {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.getCoefficientCLabel();
    } else {
      return mechanicalProblemDriver.getCoefficientCLabel();
    }
  }
  
  public boolean isCombinable(AnalysisModel a) {
    if (activePhysics == THERMAL) {
      return thermalProblemDriver.isCombinable(a);
    } else {
      return mechanicalProblemDriver.isCombinable(a);
    }
  }

}
