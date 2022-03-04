package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.HashMap;


/**
 * This class represents the Geometric Crack Function of Wu (2017).
 * Article: J-Y. Wu. A unified phase-field theory for the mechanics of damage and quasi-brittle failure.
 * Journal of the Mechanics and Physics of Solids, n. 103, p. 72-99, 2017
 * @author Rafael Gollner Bayao
 * @since May, 2021
 */
public class WuXiCrackFunction extends GeometricCrackFunction {
  
  public static final String XI = "XI";

  private double xi;

  public WuXiCrackFunction() {
  }

  @Override
  public void setGeoCrackFuncValues(HashMap<String, Double> geoCrackFuncValues) {
    super.setGeoCrackFuncValues(geoCrackFuncValues);
    this.xi = geoCrackFuncValues.get("XI");
  }

  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> defaultParameters = new HashMap<>();
    defaultParameters.put(WuXiCrackFunction.XI, 2.0);
    return defaultParameters;
  }

  @Override
  public double getFunctionValue(double fi) {
    return xi * fi + (1.0 - xi) * Math.pow(fi, 2.0);
  }

  @Override
  public double getFirstDerivative(double fi) {
    return xi + 2.0 * (1.0 - xi) * fi;
  }

  @Override
  public double getSecondDerivative(double fi) {  
    return 2.0 * (1 - xi);
  }

  @Override
  public double getC0() {
    return getC0(this.xi);
  }
  
  public static double getC0(double xi) {
    if (xi == 0) {
      return 2.0;
    }
    if (xi == 1) {
      return 8*Math.pow(3, -1);
    }
    if (xi < 1 && xi > 0) {
      return 1.0 / Math.pow((1.0 - xi), 1.5) 
          * (0.5 * Math.pow(xi, 2.0) * Math.log(xi / (2.0 * Math.sqrt(1.0 - xi) + 2.0 - xi)) 
              + (2.0 - xi) * Math.sqrt(1.0 - xi));
    }
    else {
      return 1.0 / Math.pow((xi - 1.0), 1.5) 
          * (0.5 * Math.pow(xi, 2.0) * (Math.PI / 2.0 - Math.asin((2.0 - xi) / xi)) 
              - (2.0 - xi) * Math.sqrt(xi - 1.0));
    }
  }

}
