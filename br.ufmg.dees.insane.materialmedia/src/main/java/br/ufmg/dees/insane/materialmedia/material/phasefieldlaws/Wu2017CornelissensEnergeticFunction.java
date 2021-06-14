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
    double aux1 = this.getK0Multiplier();
    double aux2 = this.getWcMultiplier();
    double mult = aux1 / aux2;
    double ft = this.getEnergDegFuncValues().get(Concrete.F_T);
    double gf = this.getMaterialProperties().get(PhaseFieldMaterial.FRACTURE_ENERGY);
    
    return mult * Math.pow(ft, 2) / gf;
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
    double wcMult = this.getWcMultiplier();
    double k0Mult = this.getK0Multiplier();
    double k0Mult2 = k0Mult / wcMult;
    
    double a1 = 2 * e0 * gf * xi / (ft * ft * c0 * l0);
    
    double a2 = 1.0 / xi * (Math.pow(- 4 * Math.PI * Math.pow(xi, 2) * k0Mult2 / c0, 2.0 / 3.0) + 1) - (2.0 - 1);
    
    double a3 = 1.0 / a2 * (1.0 / xi * Math.pow(c0 * wcMult / (2 * Math.PI), 2) - (1 + a2));
    
    this.setA1(a1);
    this.setA2(a2);
    this.setA3(a3);

    try {
      this.consistenceCheck();
    } catch (OperationNotSupportedException e) {
      e.printStackTrace();
    }
  }

  private double getK0Multiplier() {
    //k0 = m * ft / wc
    double eta1 = this.getEnergDegFuncValues().get(Wu2017CornelissensEnergeticFunction.eta1);
    double eta2 = this.getEnergDegFuncValues().get(Wu2017CornelissensEnergeticFunction.eta2);
    double m = - eta2 - (1 + Math.pow(eta1, 3)) * Math.exp(-eta2);
    return m;
  }

  private double getWcMultiplier() {
    //wc = m * Gf/ft, this method returns wc
    double eta1 = this.getEnergDegFuncValues().get(Wu2017CornelissensEnergeticFunction.eta1);
    double eta2 = this.getEnergDegFuncValues().get(Wu2017CornelissensEnergeticFunction.eta2);
    
    double m = (1 + Math.pow(eta1, 3)) * (0.5 + 1.0 / eta2) + 3 * Math.pow(eta1, 3) / Math.pow(eta2, 2) 
        + 6 * Math.pow(eta1, 3) / Math.pow(eta2, 3) + 6 * Math.pow(eta1, 3) / Math.pow(eta2, 4);
    m = (-m) * Math.exp(-eta2);
    m = m + 1.0 / eta2 + 6 * Math.pow(eta1, 3) / Math.pow(eta2, 4);
    return 1 / m;
  }

  @Override
  public HashMap<String, Double> getParametersDefault() {
    HashMap<String, Double> param = new HashMap<>();
    param.put(Concrete.F_T, 0.0);
    param.put(Wu2017CornelissensEnergeticFunction.eta1, 3.0);
    param.put(Wu2017CornelissensEnergeticFunction.eta2, 6.93);
    return param;
  }

}