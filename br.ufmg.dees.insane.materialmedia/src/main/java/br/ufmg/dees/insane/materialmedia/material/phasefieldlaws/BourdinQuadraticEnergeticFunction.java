package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * This class represents the Energetic Degradation function of Bourdin et al.
 * Article: B. Bourdin, G. Francfort, and J.-J. Marigo. Numerical experiments in revisited brittle fracture.
 * Journal of the Mechanics and Physics of Solids, 48(4):797 – 826, 2000.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class BourdinQuadraticEnergeticFunction extends EnergeticDegradationFunction {
  
  public BourdinQuadraticEnergeticFunction() {
    this.label = "BourdinQuadraticFunction";  
  }
  
  @Override
  public double getFunctionValue(double fi) {
    double res = (1 - fi) * (1 - fi);
    return res;
  }

  @Override
  public double getFirstDerivative(double fi) {
    double res = -2 * (1 - fi);
    return res;
  }

  @Override
  public double getSecondDerivative(double fi) {
    return 2;
  }

}
