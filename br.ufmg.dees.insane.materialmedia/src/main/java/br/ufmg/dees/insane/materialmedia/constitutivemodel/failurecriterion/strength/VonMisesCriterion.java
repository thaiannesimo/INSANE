package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class VonMisesCriterion extends StrengthCriteria {

  private IVector principais;

  public VonMisesCriterion() {

  }


  @Override
  public double computeCriterion() {
    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    principais = principalStressCalc(stress, am);
    double res = (Math.pow((principais.getElement(0) - principais.getElement(0)), 2)) + (Math.pow((principais.getElement(1) - principais.getElement(2)), 2))
        + (Math.pow((principais.getElement(2) - principais.getElement(1)), 2));
    return res;

  }

  public double materialResistance_(double ft) {

    double k = ft / (Math.pow(3, 0.5));
    return k;

  }

  @Override
  public double materialResistanceCalc() {
    double materialResistance = (this.getMaterialResistance()) / (Math.pow(3, 0.5));
    return materialResistance;

  }


 
}
