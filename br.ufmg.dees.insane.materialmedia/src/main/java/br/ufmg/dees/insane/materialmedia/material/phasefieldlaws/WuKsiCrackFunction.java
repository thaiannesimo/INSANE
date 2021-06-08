package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.HashMap;


/**
 * This class represents the Geometric Crack Function of Wu (2017).
 * Article: J-Y. Wu. A unified phase-field theory for the mechanics of damage and quasi-brittle failure.
 * Journal of the Mechanics and Physics of Solids, n. 103, p. 72-99, 2017
 * @author Rafael Gollner Bayao
 * @since May, 2021
 */
public class WuKsiCrackFunction extends GeometricCrackFunction {

  private double ksi;

  public WuKsiCrackFunction() {
    ksi = 2.0;
  }

//  @Override
//  public void setGeoCrackFuncValues(HashMap<String, Double> geoCrackFuncValues) {
//    super.setGeoCrackFuncValues(geoCrackFuncValues);
//    this.ksi = geoCrackFuncValues.get("ksi");
//  }
//
//  @Override
//  public HashMap<String, Double> getParametersDefault() {
//    HashMap<String, Double> defaultParameters = new HashMap<>();
//    defaultParameters.put("ksi", 0.0);
//    return defaultParameters;
//  }

  @Override
  public double getFunctionValue(double fi) {
    return ksi * fi + (1.0 - ksi) * Math.pow(fi, 2.0);
  }

  @Override
  public double getFirstDerivative(double fi) {
    return ksi + 2.0 * (1.0 - ksi) * fi;
  }

  @Override
  public double getSecondDerivative(double fi) {  
    return 2.0 * (1 - ksi);
  }

  @Override
  public double getC0() {
    return getC0(this.ksi);
  }
  
  public static double getC0(double ksi) {
    if (ksi < 1) {
      return 1.0 / Math.pow((1.0 - ksi), 1.5) 
          * (0.5 * Math.pow(ksi, 2.0) * Math.log(ksi / (2.0 * Math.sqrt(1.0 - ksi) + 2.0 - ksi)) 
              + (2.0 - ksi) * Math.sqrt(1.0 - ksi));
    } else {
      return 1.0 / Math.pow((ksi - 1.0), 1.5) 
          * (0.5 * Math.pow(ksi, 2.0) * (Math.PI / 2.0 - Math.asin((2.0 - ksi) / ksi)) 
              - (2.0 - ksi) * Math.sqrt(ksi - 1.0));
    }
  }

}
