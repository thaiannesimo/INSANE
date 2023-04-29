package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public abstract class FailureCriterion {

  private AnalysisModel anlModel;
  private IVector stress;
  private double materialResistance;
  private Material mat;
  private IVector strain;

  public abstract double computeCriterion();

  public abstract double materialResistanceCalc();

  // public abstract double principalDirection();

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

  public Material getMat() {
    return mat;
  }

  public void setMat(Material mat) {
    this.mat = mat;
  }

  public IVector getStrain() {
    return strain;
  }

  public void setStrain(IVector strain) {
    this.strain = strain;
  }

  public double principalDirection() {

    IVector stress = this.getStress();

    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);

    double angle = (Math.atan2(2 * aux3, (aux1 - aux2))) / 2;
    // double angle = Math.atan((2 * aux3 / (aux1 - aux2))) / 2;

    return angle;
  }

}
