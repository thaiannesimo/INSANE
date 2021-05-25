package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.BrittleCrackConstModel;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.awt.Image;
import java.util.HashMap;

public class PrincipalStress extends StrengthCriteria {

  private IVector principais;
  private double maiorT;
  private IVector stress;

  public PrincipalStress() {

  }

  public PrincipalStress(IVector stress, IVector principais, double maiorT) {
    this.stress = stress;
    this.principais = principais;
    this.maiorT = maiorT;
  }

  public IVector getPrincipais() {
    return principais;
  }

  public double getMaiorT() {
    return maiorT;
  }

  public IVector getStress() {
    return stress;
  }

  public void setStress(IVector stress) {
    this.stress = stress;
  }

 

  public double higherStress(IVector stress, AnalysisModel am) {

    principais = principalStressCalc(stress, am);

    double maiorT = 0.0;

    for (int i = 0; i < principais.getSize(); i++) {
      if (maiorT < principais.getElement(i)) {
        maiorT = principais.getElement(i);
      }
    }

    return maiorT;
  }

  @Override
  public double computeCriterion() {
    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    double res = higherStress(stress, am);
    return res;
  }



  @Override
  public double materialResistanceCalc() {
    double materialResistance = this.getMaterialResistance();
    return materialResistance;
  }


}
