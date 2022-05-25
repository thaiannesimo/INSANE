package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;

import java.util.HashMap;

import javax.naming.OperationNotSupportedException;

public class Wu2017HyperbolicEnergeticFunction extends Wu2017EnergeticFunction {

  @Override
  public double getK0() {
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    return - 2 * ft * ft / (gf);
  }
  
  public void setEnergDegFuncValues(HashMap<String, Double> energDegFuncValues) {
    super.setEnergDegFuncValues(energDegFuncValues);
  }

  @Override
  public void initVariables() {
    this.setP(this.getEnergDegFuncValues().get(Wu2017GeneralEnergeticFunction.P));
    
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double e0 = this.getMaterialProperties().get(PhaseFieldMaterial.ELASTICITY);
    double xi = this.getGeoCrackProperties().get(WuXiCrackFunction.XI);
    double l0 = this.getMaterialProperties().get(PhaseFieldMaterial.LENGTH_SCALE);
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    double c0 = WuXiCrackFunction.getC0(xi);
    double k0 = this.getK0();
    double a1 = 2 * e0 * gf * xi / (ft * ft * c0 * l0);
    double p = this.getP();
    double a2 = Math.pow(xi, -1) * (Math.pow(4 * Math.PI * xi * xi * 2 * Math.pow(c0, -1), 2*Math.pow(3, -1)) + 1) - p - 1;;
    this.setA1(a1);
    this.setA2(a2);
    this.setA3(0.0);
    
    try {
      this.consistenceCheck();
    } catch (OperationNotSupportedException e) {
      e.printStackTrace();
    }
  }
  
  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> param = new HashMap<>();
    param.put(Wu2017GeneralEnergeticFunction.P, 4.0);
    param.put(Concrete.F_T, 0.0);
    return param;
  }

}
