package br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.FailureCriterion;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public abstract class StrengthCriteria extends FailureCriterion{
  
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
  
  public IVector principalStressCalc2(IVector stress, AnalysisModel am) {

    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);

    IVector principais = new IVector(3);
    principais.setElement(0, (aux1 + aux2) / 2 + Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(1, (aux1 + aux2) / 2 - Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(2, 0);
   
    IMatrix aux = am.getActiveInternalVariablesTensor(stress);
    aux.trim(am.getNumberOfDualInternalVariables() - 1, am.getNumberOfDualInternalVariables() - 1);
    IEigenvalueDecomposition autov = new IEigenvalueDecomposition(aux);
    IMatrix avetor = autov.getV();
    IMatrix avalor = autov.getD();

    return principais;

  }
  
  public double principalDirection() {
    
    IVector stress = this.getStress();
    
    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);
    
    double anglee = (Math.atan2((aux1-aux2), 2*aux3))/2;
    double angle = Math.atan((2*aux3/(aux1-aux2)))/2;
    
    return angle;
  }
  
}
