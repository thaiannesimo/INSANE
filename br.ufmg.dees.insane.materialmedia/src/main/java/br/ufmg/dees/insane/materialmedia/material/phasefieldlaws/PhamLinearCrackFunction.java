package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Geometric Crack Function of Pham et al.
 * Article: K. Pham, H. Amor, J.-J. Marigo, and C. Maurini.
 * Gradient damage models and their use to approximate brittle fracture.
 * International Journal of Damage Mechanics, 20(4):618–652, 2011.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class PhamLinearCrackFunction extends GeometricCrackFunction {
  
  public PhamLinearCrackFunction() {
    this.label = "PhamLinearFunction";
  }

  @Override
  public double getFunctionValue(double fi) {
    return fi;
  }

  @Override
  public double getFirstDerivative(double fi) {
    return 1;
  }

  @Override
  public double getSecondDerivative(double fi) {
    return 0;
  }

  @Override
  public double getC0() {
    return 2.6666666667;
  }
  

}
