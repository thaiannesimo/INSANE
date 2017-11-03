package br.ufmg.dees.insane.conditions;

public class BoundaryConditionsSet {  
  String label;
  String stateVarBcId;
  String dualVarBcId;
  
  public BoundaryConditionsSet() {
    super();
  }
  
  public BoundaryConditionsSet(String label, String stateVarBcId, String dualVarBcId) {
    super();
    this.label = label;
    this.stateVarBcId = stateVarBcId;
    this.dualVarBcId = dualVarBcId;
  }
  public String getLabel() {
    return label;
  }
  public void setLabel(String label) {
    this.label = label;
  }
  public String getStateVarBcId() {
    return stateVarBcId;
  }
  public void setStateVarBcId(String stateVarBcId) {
    this.stateVarBcId = stateVarBcId;
  }
  public String getDualVarBcId() {
    return dualVarBcId;
  }
  public void setDualVarBcId(String dualVarBcId) {
    this.dualVarBcId = dualVarBcId;
  } 
  
  
}
