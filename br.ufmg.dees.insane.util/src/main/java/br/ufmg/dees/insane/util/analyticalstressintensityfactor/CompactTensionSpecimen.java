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
   * @param a The length of the crack
   * @param W The depth (width) of the specimen
   * @param P The applied concentrated load
   * @param B The thickness of the specimen
   * @return The stress intensity factor KI.
   * @see Bower, A. F. (2009). Applied mechanics of solids. CRC Press.
   */
  public double getKI(double a, double W, double P, double B) {
    double kI = (P / B) * (Math.sqrt((Math.PI) / W )) * ((16.7 * Math.pow((a / W), 1.0 / 2.0)) - (104.7 * Math.pow((a / W), 3.0 / 2.0)) 
        + (369.9 * Math.pow((a / W), 5.0 / 2.0)) - (573.8 * Math.pow((a / W), 7.0 / 2.0)) + (360.5 * Math.pow((a / W), 9.0 / 2.0)));
    return kI;
  }
  
  private double ZY(double a, double W) {
    double zy = 0;
    if ((a / W) < 0.701) {
      zy = this.Y3(a, W);
    } else if ((a / W) > 0.701) {
      zy = this.Y4(a, W) * this.Y(a, W);
    }
    return zy;
  }
  
  private double Y3(double a, double W) {
    double y3 = 29.6 - (185.5 * (a / W)) + (655.7 * Math.pow((a / W), 2.0)) - (1017.0 * Math.pow((a / W), 3.0)) + (638.9 * Math.pow((a / W), 4.0));
    return y3;
  }
  
  private double Y4(double a, double W) {
    double y4 = 4.0 - ((6.0 * (a / W)) * (0.6366 - (0.365 * (a / W)) + (0.0581 * Math.pow((a / W), 2.0))));
    return y4;
  }
  
  private double Y(double a, double W) {
    double y = ((Math.sqrt(Math.PI) * (1.0 + (2.0 * (a / W)))) / (Math.pow((1.0 - (a / W)), (3.0 / 2.0)))) * this.V(a, W);
    return y;
  }
  
  private double V(double a, double W) {
    double v = 1.12078 - (3.68220 * (a / W)) + (11.95434 * Math.pow((a / W), 2.0)) - (25.85210 * Math.pow((a / W), 3.0))
        + (33.09762 * Math.pow((a / W), 4.0)) - (22.4422 * Math.pow((a / W), 5.0)) + (6.17836 * Math.pow((a / W), 6.0));
    return v;
  }

}
