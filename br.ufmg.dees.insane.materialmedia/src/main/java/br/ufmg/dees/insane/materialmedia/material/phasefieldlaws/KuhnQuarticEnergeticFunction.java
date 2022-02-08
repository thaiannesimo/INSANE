package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Energetic Degradation function of Kuhn et al.
 * Article: C. Kuhn, A. Schuter, and R. M�ller. On degradation functions in phase field fracture models.
 * Computational Materials Science, 108, Part B:374 to 384, 2015.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class KuhnQuarticEnergeticFunction extends EnergeticDegradationFunction {
  
  @Override
  public double getFunctionValue(double fi) {
    double res = 4 * Math.pow((1 - fi), 3) - 3 * Math.pow((1 - fi), 4);
    return res + EnergeticDegradationFunction.ZERO;
  }

  @Override
  public double getFirstDerivative(double fi) {
    double res = -12 * fi * (1 - fi) * (1 - fi);
    return res + EnergeticDegradationFunction.ZERO;
  }

  @Override
  public double getSecondDerivative(double fi) {
    double res = 12 * (1 - fi) * (3 * fi - 1);
    return res + EnergeticDegradationFunction.ZERO;
  }

}
