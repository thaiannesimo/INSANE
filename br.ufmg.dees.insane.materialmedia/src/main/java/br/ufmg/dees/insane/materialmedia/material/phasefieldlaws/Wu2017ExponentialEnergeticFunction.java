package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.HashMap;

import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

public class Wu2017ExponentialEnergeticFunction extends Wu2017EnergeticFunction {

  @Override
  public double getK0() {
    double gf = this.getEnergDegFuncValues().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    return - ft * ft / (2 * gf);
  }
  
  public void setEnergDegFuncValues(HashMap<String, Double> energDegFuncValues) {
    super.setEnergDegFuncValues(energDegFuncValues);
    initVariables();
  }

  private void initVariables() {
    double gf = this.getEnergDegFuncValues().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double e0 = this.getEnergDegFuncValues().get(PhaseFieldMaterial.ELASTICITY);
    double xi = this.getEnergDegFuncValues().get(WuXiCrackFunction.XI);
    double l0 = this.getEnergDegFuncValues().get(PhaseFieldMaterial.LENGTH_SCALE);
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    double c0 = WuXiCrackFunction.getC0(xi);
    double k0 = this.getK0();
    double a1 = 2 * e0 * gf * xi / (ft * ft * c0 * l0);
    double p = 2.5;
    if (this.getEnergDegFuncValues().containsKey(Wu2017GeneralEnergeticFunction.P)) {
      p = this.getEnergDegFuncValues().get(Wu2017GeneralEnergeticFunction.P);
      if (p <= 2) {
        new UnsupportedOperationException("P has to be bigger than 2");
      }
    }
    double a2 = 1.0 / xi * ((Math.pow(-4 * Math.PI * xi * xi * gf * k0 / (c0 * ft * ft), 2/3) + 1) - p - 1);
    this.setA1(a1);
    this.setA2(a2);
    this.setA3(0.0);
    this.setP(p);
  }
  
  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> param = new HashMap<>();
    param.put(PhaseFieldMaterial.FRACTURE_ENERGY, 0.0);
    param.put(Concrete.F_T, 0.0);
    return param;
  }

}
