package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import java.util.HashMap;
import javax.naming.OperationNotSupportedException;

public class Wu2017CornelissensEnergeticFunction extends Wu2017EnergeticFunction {
  
  public static final String eta1 = "eta1";
  public static final String eta2 = "eta2";
  
  @Override
  public double getK0() {
    HashMap<String, Double> values = this.getEnergDegFuncValues();
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    double xi = this.getGeoCrackProperties().get(WuXiCrackFunction.XI);
    double a2 = this.getA2();
    double a3 = this.getA3();
    double eta_1 = values.get(Wu2017CornelissensEnergeticFunction.eta1);
    double eta_2 = values.get(Wu2017CornelissensEnergeticFunction.eta1);
    double wc = (2 * Math.sqrt(xi * (1 + a2 + a2 * a3))) * gf / ft;
    return (ft / wc) * (-eta_2 - (Math.pow(eta_1, 3) + 1) * (Math.exp(-eta_2)));
  }

  public void setEnergDegFuncValues(HashMap<String, Double> energDegFuncValues) {
    super.setEnergDegFuncValues(energDegFuncValues);
  }

  @Override
  public void initVariables() {
    HashMap<String, Double> values = this.getEnergDegFuncValues();
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    double e0 = this.getMaterialProperties().get(PhaseFieldMaterial.ELASTICITY);
    double xi = this.getGeoCrackProperties().get(WuXiCrackFunction.XI);
    double l0 = this.getMaterialProperties().get(PhaseFieldMaterial.LENGTH_SCALE);
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    double c0 = WuXiCrackFunction.getC0(xi);
    double k0 = this.getK0();
    double a1 = 2 * e0 * gf * xi / (ft * ft * c0 * l0);
    double p = this.getP();
    this.setA1(a1);
    this.setA2(values.get(Wu2017GeneralEnergeticFunction.A2));
    this.setA3(values.get(Wu2017GeneralEnergeticFunction.A3));
    this.setP(this.getEnergDegFuncValues().get(Wu2017GeneralEnergeticFunction.P));
    try {
      this.consistenceCheck();
    } catch (OperationNotSupportedException e) {
      e.printStackTrace();
    }
  }

  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> param = new HashMap<>();
    param.put(Concrete.F_T, 0.0);
    param.put(Wu2017GeneralEnergeticFunction.A2, 1.3868);
    param.put(Wu2017GeneralEnergeticFunction.A3, 0.6567);
    param.put(Wu2017GeneralEnergeticFunction.P, 2.0);
    param.put(Wu2017CornelissensEnergeticFunction.eta1, 3.0);
    param.put(Wu2017CornelissensEnergeticFunction.eta2, 6.93);
    return param;
  }

}