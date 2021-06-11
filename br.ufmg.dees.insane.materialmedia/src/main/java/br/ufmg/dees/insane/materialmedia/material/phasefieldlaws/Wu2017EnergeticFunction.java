package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

import java.util.HashMap;


import javax.naming.OperationNotSupportedException;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;


/**
 * This class has the methods to calculate the function values for the Wu2017 energetic degradation function.
 * Article: A unified phase-field theory for the mechanics of damage and quasi-brittle failure.
 * Autor: Jian-Ying Wu
 * Journal: Journal of the Mechanics and Physics of Solids
 * Date: 2017
 * 
 * @author Hugo Mouro Leão and Rafael Gollner Bayao
 * @since June, 2021
 *
 */


public abstract class Wu2017EnergeticFunction extends EnergeticDegradationFunction {
  
  private double a1;
  private double a2;
  private double a3;
  private double p;
  
  private HashMap<String, Double> materialProperties;
  private HashMap<String, Double> geoCrackProperties;
  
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
  

  @Override
  public boolean requiresMatProperties() {
    return true;
  }
  
  @Override
  public HashMap<String, Double> getMaterialProperties() {
    return this.materialProperties;
  }

  @Override
  public void setMaterialProperties(HashMap<String, Double> materialProperties) {
    this.materialProperties = materialProperties;
  }
  
  @Override
  public boolean requiresGeoCrackProperties() {
    return true;
  }
  
  @Override
  public HashMap<String, Double> getGeoCrackProperties() {
    return this.geoCrackProperties;
  }

  @Override
  public void setGeoCrackProperties(HashMap<String, Double> geoCrackProperties) {
    if (geoCrackProperties.isEmpty() || geoCrackProperties.get(WuXiCrackFunction.XI).equals(null)) {
      JOptionPane.showMessageDialog(null, "Choosing for Wu2017EnergeticFunction a GeoCrackFunction different from WuXiGeoCrackFunction may lead to errors!\n\n"
          + "Nevertheless the program will continue, if possible.", "Alert", JOptionPane.INFORMATION_MESSAGE);
    }
    this.geoCrackProperties = geoCrackProperties;
  }
  
  

  public double getC0() {
    double xi = this.getGeoCrackProperties().get(WuXiCrackFunction.XI);
    return WuXiCrackFunction.getC0(xi);
    
  }

  public abstract double getK0();
  


  public static boolean isCombinable(GeometricCrackFunction alfa) {
    return alfa instanceof WuXiCrackFunction;
  }
  
  public double getA1() {
    return a1;
  }

  public void setA1(double a1) {
    this.a1 = a1;
  }

  public double getA2() {
    return a2;
  }

  public void setA2(double a2) {
    this.a2 = a2;
  }

  public double getA3() {
    return a3;
  }

  public void setA3(double a3) {
    this.a3 = a3;
  }

  public double getP() {
    return p;
  }
  
  public void setP(double p) {
    this.p = p;
  }
  
  public void calcA3() {
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double e0 = this.getMaterialProperties().get(PhaseFieldMaterial.ELASTICITY);
    double xi = this.getGeoCrackProperties().get(WuXiCrackFunction.XI);
    double l0 = this.getMaterialProperties().get(PhaseFieldMaterial.LENGTH_SCALE);
    double c0 = WuXiCrackFunction.getC0(xi);
    double a1 = this.getA1();
    double a2 = this.getA2();
    double p = this.getP();
    double ft = Math.sqrt(2 * e0 * gf * xi / (c0 * l0 * a1));
    
    double dwda3 = Math.PI * gf * Math.sqrt(xi/p) * a2 / (c0 * ft);
    double a3i = 0;
    boolean conv = false;
    while (conv = false) {
      double p1 = 1 + a2 + a2 * a3;
      double wc = 2 * Math.PI * gf * Math.sqrt(xi * p1) / (c0 * ft);
      double df = 1 - 1 / a2 * (c0 * c0 * ft * ft * wc * dwda3 / (xi * 2 * Math.PI * Math.PI * gf *gf));
      double f = a3 - 1 / a2 * (1.0 / xi * Math.pow(c0 * wc* ft / (2* Math.PI * gf), 2) - 1 - a2);
      a3 = a3i - f / df;
      if (Math.abs(a3 - a3i) < 0.01) {
        conv = true;
      }
    }
  }
  
  protected boolean checkConsistence() {
    if(this.getP() < 2) {
      return false;
    } else if (this.getP() > 2 && this.getA3() != 0) {
      return false;
    } else {
      return true;
    }
  }
  
  protected void consistenceCheck() throws OperationNotSupportedException {
    if (this.checkConsistence()) {
      return;
    } else {
      System.out.println("WARNING: It is recommended to always use P >= 2 and P=2 if A3 != 0.");
      throw new OperationNotSupportedException("A3 and/or P not match");
    }
  }
  
  

}
