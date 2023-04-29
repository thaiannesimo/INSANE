package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class TrescaCriterion extends StrengthCriteria {


  @Override
  public double computeCriterion() {
    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    IVector principais = principalStressCalc(stress, am);
    double maiorT = 0.0;

    for (int i = 0; i < principais.getSize(); i++) {
      for (int j = 0; j < principais.getSize(); j++) {
        double aux = (principais.getElement(i) - principais.getElement(j)) / 2;
        if (Math.abs(aux) > maiorT) {
          maiorT = aux;
        }
      }
    }

    return maiorT;

  }

  @Override
  public double materialResistanceCalc() {
    double materialResistance = (this.getMaterialResistance()) / 2;
    return materialResistance;
  }

  
  
}
