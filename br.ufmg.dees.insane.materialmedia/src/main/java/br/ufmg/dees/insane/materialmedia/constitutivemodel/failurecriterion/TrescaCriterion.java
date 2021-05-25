package br.ufmg.dees.insane.materialmedia.constitutivemodel.stregthcriteria;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class TrescaCriterion extends StrengthCriteria {

  public IVector principalStressCalc(IVector stress, AnalysisModel am) {

    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);

    IVector principais = new IVector(3);
    principais.setElement(0, (aux1 + aux2) / 2 + Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(1, (aux1 + aux2) / 2 - Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(2, 0);

    return principais;
  }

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

  @Override
  public double principalDirection() {
    
    IVector stress = this.getStress();
    
    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);
    
    double angle = Math.atan((2*aux3/(aux1-aux2))/2);
    
    return angle;
  }
  
}
