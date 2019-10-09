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
   * @param w The depth of the specimen
   * @param sigma The uncracked body uniform stress
   * @return The stress intensity factor KI.
   */
  public double getK1(double a, double w, double sigma) {
    double k1 = sigma * this.getZy(a, w) * Math.sqrt(a);
    return k1;
  }
  
  /**
   * Returns the mode I stress intensity factor (KI).
   * @param a The depth of the crack
   * @param w The depth of the specimen
   * @param sigma The uncracked body uniform stress
   * @return The stress intensity factor KI.
   */
  public double getK1a(double a, double w, double sigma) {
    double k1a = sigma * this.getY(a, w) * Math.sqrt(a);
    return k1a;
  }
  
  private double getY(double a, double w) {
    double y = (1.12 * Math.sqrt(Math.PI)) - (0.41 * Math.pow((a / w),(1.0))) + (18.7 * Math.pow((a / w),(2.0))) 
        - (38.48 * Math.pow((a / w),(3.0))) + (53.85 * Math.pow((a / w),(4.0)));
    return y;
  }
  
  private double getV(double a, double w) {
    double v = 1.12078 - (3.68220 * (a / w)) + (11.95434 * Math.pow((a / w), 2.0)) - (25.85210 * Math.pow((a / w), 3.0))
        + (33.09762 * Math.pow((a / w), 4.0)) - (22.4422 * Math.pow((a / w), 5.0)) + (6.17836 * Math.pow((a / w), 6.0));
    return v;
  }
  
  private double getZy(double a, double w) {
    double zy = ((Math.sqrt(Math.PI) * (1.0 + (2.0 * (a / w)))) / (Math.pow((1.0 - (a / w)), (3.0 / 2.0)))) * this.getV(a, w);
    return zy;
  }

}
