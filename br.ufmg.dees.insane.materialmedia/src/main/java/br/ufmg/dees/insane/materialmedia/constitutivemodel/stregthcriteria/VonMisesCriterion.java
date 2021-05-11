package br.ufmg.dees.insane.materialmedia.constitutivemodel.stregthcriteria;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class VonMisesCriterion extends StrengthCriteria {

  private IVector principais;

  public VonMisesCriterion() {

  }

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
