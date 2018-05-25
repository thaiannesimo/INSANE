package br.ufmg.dees.insane.util.analyticalstressintensityfactor;

/**
 * A class that computes stress intensity factor for single edge notched tension specimen.
 * @author Kelson Wolff & Roque Pitangueira
 * @since November 2017
 *
 */
public class SingleEdgeNotchedTension extends StressIntensityFactorAnalyticalCalculator {

  /**
   * Returns the mode I stress intensity factor (KI).
   * @param a The depth of the crack
   * @param W The depth of the specimen
   * @param sigma The uncracked body uniform stress
   * @return The stress intensity factor KI.
   */
  public double getKI(double a, double W, double sigma) {
    double kI = sigma * this.ZY(a, W) * Math.sqrt(a);
    return kI;
  }
  
  /**
   * Returns the mode I stress intensity factor (KI).
   * @param a The depth of the crack
   * @param W The depth of the specimen
   * @param sigma The uncracked body uniform stress
   * @return The stress intensity factor KI.
   */
  public double getKI2(double a, double W, double sigma) {
    double kI2 = sigma * this.Y(a, W) * Math.sqrt(a);
    return kI2;
  }
  
  private double Y(double a, double W) {
    double y = (1.12 * Math.sqrt(Math.PI)) - (0.41 * Math.pow((a / W),(1.0))) + (18.7 * Math.pow((a / W),(2.0))) 
        - (38.48 * Math.pow((a / W),(3.0))) + (53.85 * Math.pow((a / W),(4.0)));
    return y;
  }
  
  private double V(double a, double W) {
    double v = 1.12078 - (3.68220 * (a / W)) + (11.95434 * Math.pow((a / W), 2.0)) - (25.85210 * Math.pow((a / W), 3.0))
        + (33.09762 * Math.pow((a / W), 4.0)) - (22.4422 * Math.pow((a / W), 5.0)) + (6.17836 * Math.pow((a / W), 6.0));
    return v;
  }
  
  private double ZY(double a, double W) {
    double zy = ((Math.sqrt(Math.PI) * (1.0 + (2.0 * (a / W)))) / (Math.pow((1.0 - (a / W)), (3.0 / 2.0)))) * this.V(a, W);
    return zy;
  }

}
