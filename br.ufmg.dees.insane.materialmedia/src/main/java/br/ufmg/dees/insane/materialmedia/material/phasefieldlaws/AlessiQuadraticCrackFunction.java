package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Geometric Crack Function of Alessi et al.
 * Article: R. Alessi, J.-J. Marigo, and S. Vidoli.
 * Gradient damage models coupled with plasticity: Variational formulation and main properties.
 * Mechanics of Materials, 80, Part B:351 – 367, 2015.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */

public class AlessiQuadraticCrackFunction extends GeometricCrackFunction {
  
  public AlessiQuadraticCrackFunction() {
    this.label = "AlessiQuadraticFunction";
  }

  @Override
  public double getFunctionValue(double fi) {
    return 1 - (1 - fi) * (1 - fi);
  }

  @Override
  public double getFirstDerivative(double fi) {
    return 2 - 2 * fi;
  }

  @Override
  public double getSecondDerivative(double fi) {
    return -2;
  }

  @Override
  public double getC0() {
    return 3.14159265359;
  }

}
