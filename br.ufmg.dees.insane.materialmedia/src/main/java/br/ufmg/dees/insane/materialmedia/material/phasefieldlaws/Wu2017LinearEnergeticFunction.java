package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.HashMap;

import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

public class Wu2017LinearEnergeticFunction extends Wu2017EnergeticFunction {
  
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
    double a1 = 2 * e0 * gf * xi / (ft * ft * c0 * l0);
    this.setA1(a1);
    this.setA2(-0.5);
    this.setA3(0.0);
    this.setP(2.0);
  }
  
  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> param = new HashMap<>();
    param.put(PhaseFieldMaterial.FRACTURE_ENERGY, 0.0);
    param.put(Concrete.F_T, 0.0);
    return param;
  }
  

}
