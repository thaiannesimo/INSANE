/**
 * 
 */

package br.ufmg.dees.insane.util.analyticalstressintensityfactor;

import java.text.DecimalFormat;

/**
 * A test class for testing the SIFs analytical calculators.
 * @author Kelson Wolff e Roque Pitangueira
 * @since October 2018
 *
 */
public class TestStressIntensityFactorAnalyticalCalculator {

  /**
   * The main class.
   * @param args the args
   */
  public static void main(String[] args) {
    // TODO Auto-generated method stub

    DecimalFormat fmt1 = new DecimalFormat();
    fmt1.applyPattern("0.00");
    
    // TEST for the ThreePointBending class
    double a1 = 0.5;
    double w1 = 1.0;
    double p = 2000.0;
    double l = 4.0;
    double b = 0.6;
    double sigma1 = (3.0 * p * l) / (2.0 * b * Math.pow(w1, 2.0));
    ThreePointBending sifCalc1 = new ThreePointBending();
    double analyticalKI1a = sifCalc1.getK1Guinea1998(a1, w1, p, l, b);
    double analyticalKI1b = sifCalc1.getK1(a1, w1, sigma1);
    System.out.println("K_I analítico TPB1 = " + fmt1.format(analyticalKI1a));
    System.out.println("K_I analítico TPB2 = " + fmt1.format(analyticalKI1b));
    
    // TEST for the SingleEdgeNotchedTension class
    double a2 = 0.4;
    double w2 = 1.0;
    double sigma2 = 100.0;
    SingleEdgeNotchedTension sifCalc2 = new SingleEdgeNotchedTension();
    double analyticalKI2a = sifCalc2.getK1(a2, w2, sigma2);
    double analyticalKI2b = sifCalc2.getK1a(a2, w2, sigma2);
    System.out.println("K_I analítico SENT1 = " + fmt1.format(analyticalKI2a));
    System.out.println("K_I analítico SENT2 = " + fmt1.format(analyticalKI2b));
    
    // TEST for the CompactTensionSpecimen class
    double a3 = 10.0;
    double w3 = 20.0;
    double loadCts = 2000.0;
    double thickness = 4.0;
    double sigma3 = loadCts / (thickness * w3);
    CompactTensionSpecimen sifCalc3 = new CompactTensionSpecimen();
    double analyticalKI3a = sifCalc3.getK1(a3, w3, sigma3);
    double analyticalKI3b = sifCalc3.getK1(a3, w3, loadCts, thickness);
    double analyticalKI3c = sifCalc3.getK1Kudari(a3, w3, loadCts, thickness);
    System.out.println("K_I analítico CTS1 = " + fmt1.format(analyticalKI3a));
    System.out.println("K_I analítico CTS2 = " + fmt1.format(analyticalKI3b));
    System.out.println("K_I analítico CTS3 = " + fmt1.format(analyticalKI3c));
  }

}
