package br.ufmg.dees.insane.materiamedia.constitutivemodel.equivalentstraincriteria;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public abstract class EquivalentStrainCriteria {
  
  private AnalysisModel anlModel;
  private IVector stress;

  
  public abstract double computeCriterion();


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
  
  
  
  }
