package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Geometric Crack Function of Bourdin et al.
 * Article: B. Bourdin, G. Francfort, and J.-J. Marigo. Numerical experiments in revisited brittle fracture.
 * Journal of the Mechanics and Physics of Solids, 48(4):797 – 826, 2000.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class BourdinQuadraticCrackFunction extends GeometricCrackFunction {

  public BourdinQuadraticCrackFunction() {
    this.label = "BourdinQuadraticFunction";
  }

  @Override
  public double getFunctionValue(double fi) {
    return fi * fi;
  }

  @Override
  public double getFirstDerivative(double fi) {
    return 2 * fi;
  }

  @Override
  public double getSecondDerivative(double fi) {
    return 2.0;
  }

  @Override
  public double getC0() {
    return 2.0;
  }
   
}
