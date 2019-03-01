package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

public class SphericalParametrization extends AcousticTensorBased {
  
  //private IVector planeDirection;
  //private IVector solidDirection;
  
  public SphericalParametrization() {
    //this.planeDirection = new IVector(2);
    //this.solidDirection = new IVector(3);
  }
  
  /**
   * Strain localization method proposed by Ortiz et al. (1987) in "A finite element method localized failure analysis"
   * @param ct Tangent stiffness tensor
   * @return Boolean referring to strain localization occurrence
   */
  public boolean checkPlaneElementOrtiz1987(Tensor ct) {
    
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    double d1112 = ct.getValue(1, 1, 1, 2);
    double d1222 = ct.getValue(1, 2, 2, 2);
    double d1211 = ct.getValue(1, 2, 1, 1);
    double d2212 = ct.getValue(2, 2, 1, 2);
    
    double a0 = d1111 * d1212 - d1112 * d1211;
    double a1 = d1111 * d1222 + d1111 * d2212 - d1112 * d2211 - d1122 * d1211;
    double a2 = d1111 * d2222 + d1112 * d1222 + d1211 * d2212 - d1122 * d1212 - d1122 * d2211 - d1212 * d2211;
    double a3 = d1112 * d2222 + d1211 * d2222 - d1122 * d2212 - d1222 * d2211;
    double a4 = d1212 * d2222 - d2212 * d1222;
    
    double a = 4 * a4;
    double b = 3 * a3;
    double c = 2 * a2;
    double d = a1;
  
    LinearEquationSystems l = new LinearEquationSystems();
    IVector roots = l.cardanMethod(b / a, c / a, d / a);
    
    for (int i = 0; i < roots.getSize(); i++) {
      double root = roots.getElement(i);
      double evalFunction = a4 * Math.pow(root, 4) + a3 * Math.pow(root, 3) + a2 * Math.pow(root, 2) + a1 * root + a0;
      if (evalFunction < 0) {
        return true;
      }
    }
    return false;
  }
  
}
  
