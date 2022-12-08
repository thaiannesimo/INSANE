package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Energetic Degradation function of Karma et al.
 * Article: A. Karma, D. A. Kessler, and H. Levine. Phase-field model of mode III dynamic fracture.
 * Physics Review Letter, 87:045501, 2001.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class KarmaCubicEnergeticFunction extends EnergeticDegradationFunction {
  
  public KarmaCubicEnergeticFunction() {
  }
  
  @Override
  public double getFunctionValue(double fi) {
    double res = 3 * (1 - fi) * (1 - fi) - 2 * (1 - fi) * (1 - fi) * (1 - fi);
    return res + EnergeticDegradationFunction.ZERO;
  }

  @Override
  public double getFirstDerivative(double fi) {
    double res = -6 * fi * (1 - fi);
    return res + EnergeticDegradationFunction.ZERO;
  }

  @Override
  public double getSecondDerivative(double fi) {
    double res = 12 * fi - 6;
    return res + EnergeticDegradationFunction.ZERO;
  }

}
