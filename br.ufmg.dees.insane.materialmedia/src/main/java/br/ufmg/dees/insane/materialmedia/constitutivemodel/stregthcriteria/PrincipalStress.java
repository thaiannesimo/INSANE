package strengthcriteria;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.BrittleCrackConstModel;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class PrincipalStress {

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

  public IVector principalStressCalc(IVector stress, AnalysisModel am) {

    double aux1 = stress.getElement(0);
    double aux2 = stress.getElement(1);
    double aux3 = stress.getElement(2);

    IVector principais = new IVector(3);
    principais.setElement(0, (aux1 + aux2) / 2 + Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(1, (aux1 + aux2) / 2 - Math.pow((Math.pow((aux1 - aux2) / 2, 2) + Math.pow(aux3, 2)), 0.5));
    principais.setElement(2, 0);

    IEigenvalueDecomposition autov = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(stress));
    IMatrix avetor = autov.getV();
    IMatrix avalor = autov.getD();

    return principais;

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
}
