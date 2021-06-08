package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.HashMap;

public class Wu2017EnergeticFunction extends EnergeticDegradationFunction {
  
  private double a1;
  private double a2;
  private double a3;
  private double p;
  

  
  public Wu2017EnergeticFunction() {
    
    double E = 2.585E4;
    double gf = 0.09;
    double ft = 2.7;
    double ksi = 2.0;
    double l0 = 10;
    double c0 = WuKsiCrackFunction.getC0(ksi);
    double lch = E*gf/Math.pow(ft, 2);
    
    this.a1 = 2 * ksi * lch / (c0 * l0);
    this.a2 = 1.3868;
    this.a3 = 0.6567;
    this.p = 2.0;
  }

  @Override
  public double getFunctionValue(double fi) {
    return 1.0 / (1.0 + (a1 * fi * (1 + a2 * fi + a2 * a3 * Math.pow(fi, 2.0))) / Math.pow(1.0 - fi, p));
  }

  @Override
  public double getFirstDerivative(double fi) {
    return -a1 * Math.pow(1.0 - fi, p - 1.0) 
        * (a2 * a3 * (p - 3.0) * Math.pow(fi, 3.0) + a2 * Math.pow(fi, 2.0) * (3.0 * a3 + p - 2.0) + fi * (2.0 * a2 + p - 1.0) + 1.0)
        / Math.pow(a1 * fi * (a2 * fi * (a3 * fi + 1.0) + 1.0) + Math.pow(1.0 - fi, p), 2.0);
  }

  @Override
  public double getSecondDerivative(double fi) {
    // Plain text from WolframAlpha with x = fi
    // (2 ((a1 x (a2 + 2 a2 a3 x))/(1 - x)^p + (a1 (1 + a2 x + a2 a3 x^2))/(1 - x)^p + a1 p (1 - x)^(-1 - p) x (1 + a2 x + a2 a3 x^2))^2)/(1 + (a1 x (1 + a2 x + a2 a3 x^2))/(1 - x)^p)^3 - ((2 a1 a2 a3 x)/(1 - x)^p + (2 a1 (a2 + 2 a2 a3 x))/(1 - x)^p + 2 a1 p (1 - x)^(-1 - p) x (a2 + 2 a2 a3 x) + 2 a1 p (1 - x)^(-1 - p) (1 + a2 x + a2 a3 x^2) - a1 (-1 - p) p (1 - x)^(-2 - p) x (1 + a2 x + a2 a3 x^2))/(1 + (a1 x (1 + a2 x + a2 a3 x^2))/(1 - x)^p)^2
    
    double m1 = 2.0 * Math.pow(
        a1 * p * fi * Math.pow(1.0 - fi, -p - 1.0) * (a2 * a3 * Math.pow(fi, 2.0) + a2 * fi + 1.0) 
        + a1 * Math.pow(1.0 - fi, -p) * (a2 * a3 * Math.pow(fi, 2.0) + a2 * fi + 1.0) 
        + a1 * fi * Math.pow(1.0 - fi, -p) * (2.0 * a2 * a3 * fi + a2),2.0);
    
    double d1 = Math.pow(a1 * fi * Math.pow(1.0 - fi, -p) * (a2 * a3 * Math.pow(fi, 2.0) + a2 * fi + 1.0) + 1.0, 3.0);
    
    double m2 = -a1 * (-p - 1.0) * p * fi * Math.pow(1.0 - fi, -p - 2.0) * (a2 * a3 * Math.pow(fi, 2.0) + a2 * fi + 1.0) 
        + 2.0 * a1 * p * Math.pow(1.0 - fi, -p - 1.0) * (a2 * a3 * Math.pow(fi, 2.0) + a2 * fi + 1.0) 
        + 2.0 * a1 * p * fi * Math.pow(1.0 - fi, -p - 1.0) * (2.0 * a2 * a3 * fi + a2) 
        + 2.0 * a1 * a2 * a3 * fi * Math.pow(1.0 - fi, -p) + 2.0 * a1 * Math.pow(1.0 - fi,-p) * (2.0 * a2 * a3 * fi + a2);
    
    double d2 = Math.pow(a1 * fi * Math.pow(1.0 - fi, -p) * (a2 * a3 * Math.pow(fi, 2.0) + a2 * fi + 1.0) + 1.0, 2.0);
    
    return (m1 / d1) - (m2 / d2);
  }

  /**
  @Override
  public void setEnergDegFuncValues(HashMap<String, Double> energDegFuncValues) {
    super.setEnergDegFuncValues(energDegFuncValues);
    initVariables();
  }

  private void initVariables() {
    p = getEnergDegFuncValues().get("p");
    double E0 = getEnergDegFuncValues().get("ELASTICITY");
    double gf = getEnergDegFuncValues().get("FRACTURE_ENERGY");
    double ft = getEnergDegFuncValues().get("FAILURE_STRENGTH");
    double ksi = getEnergDegFuncValues().get("ksi");
    double c0 = getEnergDegFuncValues().get("c0");
    
    a1 = 2 * E0 * gf / Math.pow(ft, 2);
    
    a2 = 1 / ksi * ((-4 * Math.PI * Math.pow(ksi, 2)));

    
  }
  **/
  

}
