package br.ufmg.dees.insane.util.analyticalstressintensityfactor;

/**
 * A class that computes stress intensity factor for compact tension specimen.
 * @author Kelson Wolff & Roque Pitangueira
 * @since January 2018
 *
 */
public class CompactTensionSpecimen extends StressIntensityFactorAnalyticalCalculator {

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
   * @param a The length of the crack
   * @param w The depth (width) of the specimen
   * @param p The applied concentrated load
   * @param b The thickness of the specimen
   * @return The stress intensity factor KI.
   * @see "Bower, A. F. (2009). Applied mechanics of solids. CRC Press."
   */
  public double getK1(double a, double w, double p, double b) {
    double k1 = (p / b) * (Math.sqrt((Math.PI) / w)) * ((16.7 * Math.pow((a / w), 1.0 / 2.0)) - (104.7 * Math.pow((a / w), 3.0 / 2.0)) 
        + (369.9 * Math.pow((a / w), 5.0 / 2.0)) - (573.8 * Math.pow((a / w), 7.0 / 2.0)) + (360.5 * Math.pow((a / w), 9.0 / 2.0)));
    return k1;
  }
  
  /**
   * Returns the mode I stress intensity factor (KI).
   * @param a The length of the crack
   * @param w The depth (width) of the specimen
   * @param p The applied concentrated load
   * @param b The thickness of the specimen
   * @return The stress intensity factor KI.
   * @see "S. K. Kudari et alii, Frattura ed Integrità Strutturale, 39 (2017) 216-225; DOI: 10.3221/IGF-ESIS.39.21"
   */
  public double getK1Kudari(double a, double w, double p, double b) {
    double sigma = ((2.0 * p) * ((2.0 * w) + a)) / (b * Math.pow(w, 2.0));
    double k1 = this.getC1(a, w) * sigma * Math.sqrt(Math.PI * a);
    return k1;
  }
  
  private double getZy(double a, double w) {
    double zy = 0;
    if ((a / w) < 0.701) {
      zy = this.getY3(a, w);
    } else if ((a / w) > 0.701) {
      zy = this.getY4(a, w) * this.getY(a, w);
    }
    return zy;
  }
  
  private double getY3(double a, double w) {
    double y3 = 29.6 - (185.5 * (a / w)) + (655.7 * Math.pow((a / w), 2.0)) - (1017.0 * Math.pow((a / w), 3.0)) + (638.9 * Math.pow((a / w), 4.0));
    return y3;
  }
  
  private double getY4(double a, double w) {
    double y4 = 4.0 - ((6.0 * (a / w)) * (0.6366 - (0.365 * (a / w)) + (0.0581 * Math.pow((a / w), 2.0))));
    return y4;
  }
  
  private double getY(double a, double w) {
    double y = ((Math.sqrt(Math.PI) * (1.0 + (2.0 * (a / w)))) / (Math.pow((1.0 - (a / w)), (3.0 / 2.0)))) * this.getV(a, w);
    return y;
  }
  
  private double getV(double a, double w) {
    double v = 1.12078 - (3.68220 * (a / w)) + (11.95434 * Math.pow((a / w), 2.0)) - (25.85210 * Math.pow((a / w), 3.0))
        + (33.09762 * Math.pow((a / w), 4.0)) - (22.4422 * Math.pow((a / w), 5.0)) + (6.17836 * Math.pow((a / w), 6.0));
    return v;
  }
  
  private double getC1(double a, double w) {
    double c1 = 4.4827 - (14.99985 * (a / w)) + (20.44016 * Math.pow((a / w), 2.0)) - (3.85185 * Math.pow((a / w), 3.0));
    return c1;
  }

}
