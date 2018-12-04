package br.ufmg.dees.insane.model.femmodel.problemdriver;

public abstract class MultiphysicsProblemDriver extends ProblemDriver {
  
  private String label;
  
  public void setLabel(String label) {
    this.label = label;
  }
  
  public String getLabel() {
    return this.label;
  }
  
}
