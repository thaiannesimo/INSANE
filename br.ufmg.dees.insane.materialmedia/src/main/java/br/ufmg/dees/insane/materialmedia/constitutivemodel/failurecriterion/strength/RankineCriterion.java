package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class RankineCriterion extends StrengthCriteria {

  @Override
  public double computeCriterion() {
    IVector stress = this.getStress();
    AnalysisModel am = this.getAnlModel();
    
    IVector principais = principalStressCalc(stress, am);

    double maiorT = 0.0;

    for (int i = 0; i < principais.getSize(); i++) {
      if (maiorT < principais.getElement(i)) {
        maiorT = principais.getElement(i);
      }
    }
    return maiorT;
       
  }

  @Override
  public double materialResistanceCalc() {
    double materialResistance = this.getMaterialResistance();
    return materialResistance;
  }


  
}
