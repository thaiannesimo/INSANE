package br.ufmg.dees.insane.materialmedia.constitutivemodel.stregthcriteria;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public abstract class StrengthCriteria {
  
  private AnalysisModel anlModel;
  private IVector stress;
  private double materialResistance;
  
  


  public abstract double computeCriterion();
  
  public abstract double materialResistanceCalc();
  
  public abstract double principalDirection();


  public AnalysisModel getAnlModel() {
    return anlModel;
  }


  public void setAnlModel(AnalysisModel anlModel) {
    this.anlModel = anlModel;
  }


  public IVector getStress() {
    return stress;
  }


  public void setStress(IVector stress) {
    this.stress = stress;
  }
  
  public double getMaterialResistance() {
    return materialResistance;
  }

  public void setMaterialResistance(double materialResistance) {
    this.materialResistance = materialResistance;
  }
  
}
