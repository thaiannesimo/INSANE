package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Geometric Quartic Fuction of Karma et al.
 * Article: A. Karma, D. A. Kessler, and H. Levine. Phase-field model of mode III dynamic fracture.
 * Physics Review Letter, 87:045501, 2001.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class KarmaQuarticCrackFunction extends GeometricCrackFunction {

  public KarmaQuarticCrackFunction() {
    this.label = "KarmaQuarticFunction";
  }
  
  @Override
  public double getFunctionValue(double fi) {
    return 16 * fi * fi * (1 - fi) * (1 - fi);
  }

  @Override
  public double getFirstDerivative(double fi) {
    return 32 * (fi - 3 * fi * fi + 2 * fi * fi * fi);
  }

  @Override
  public double getSecondDerivative(double fi) {
    return 32 * (1 - 6 * fi + 6 * fi * fi);
  }

  @Override
  public double getC0() {
    return 2.6666666667;
  }

}
