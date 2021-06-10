package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.HashMap;

import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

public class Wu2017GeneralEnergeticFunction extends Wu2017EnergeticFunction {
  
  public static final String A1 = "A1";
  public static final String A2 = "A2";
  public static final String A3 = "A3";
  public static final String P = "P";
  
  
  
  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> param = new HashMap<>();
    param.put(Wu2017GeneralEnergeticFunction.A1, 0.0);
    param.put(Wu2017GeneralEnergeticFunction.A2, 0.0);
    param.put(Wu2017GeneralEnergeticFunction.A3, 0.0);
    param.put(Wu2017GeneralEnergeticFunction.P, 0.0);
    return param;
  }

  public void setEnergDegFuncValues(HashMap<String, Double> energDegFuncValues) {
    super.setEnergDegFuncValues(energDegFuncValues);
  }

  @Override
  public void initVariables() {
    HashMap<String, Double> values = this.getEnergDegFuncValues();
    this.setA1(values.get(Wu2017GeneralEnergeticFunction.A1));
    this.setA2(values.get(Wu2017GeneralEnergeticFunction.A2));
    this.setA3(values.get(Wu2017GeneralEnergeticFunction.A3));
    this.setP(values.get(Wu2017GeneralEnergeticFunction.P));
  }

  @Override
  public double getK0() {
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double e0 = this.getMaterialProperties().get(PhaseFieldMaterial.ELASTICITY);
    double xi = this.getGeoCrackProperties().get(WuXiCrackFunction.XI);
    double l0 = this.getMaterialProperties().get(PhaseFieldMaterial.LENGTH_SCALE);
    double c0 = WuXiCrackFunction.getC0(xi);
    double a1 = this.getA1();
    double a2 = this.getA2();
    double p = this.getP();
    double ft = Math.sqrt(2 * e0 * gf * xi / (c0 * l0 * a1));
    double k0 = - c0 * ft * ft * Math.pow((xi * (a2 + p + 1) - 1), 3/2) / (4 * Math.PI * gf * xi * xi);
    return k0;
  }
  

}
