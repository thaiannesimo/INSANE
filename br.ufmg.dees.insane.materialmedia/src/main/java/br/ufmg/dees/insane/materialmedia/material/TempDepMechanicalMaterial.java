package br.ufmg.dees.insane.materialmedia.material;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class TempDepMechanicalMaterial extends PolynomialTempDepMaterial {

  
  private static final long serialVersionUID = 1L;
  
  public TempDepMechanicalMaterial() {
    super();
    String label = this.getClass().getSimpleName(); 
    this.setLabel(label);
  }

  @Override
  public IMatrix getPt() {
    setPropertiesAtTemperature();
    return super.getPt();
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    setPropertiesAtTemperature();
    return super.getPt(e);
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    setPropertiesAtTemperature();
    return super.getPt(e);
  }

  @Override
  public IMatrix getPs() {
    setPropertiesAtTemperature();
    return super.getPs();
  }

  @Override
  public Double getMaterialValues(String key) {
    setPropertiesAtTemperature();
    return super.getMaterialValues(key);
  }

  @Override
  public HashMap<String, Double> getMaterialValues() {
    setPropertiesAtTemperature();
    return super.getMaterialValues();
  }

  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    setPropertiesAtTemperature();
    return super.getMaterialValues(am);
  }
 
  
  public double getBulkModulus(AnalysisModel am) {
    setPropertiesAtTemperature();
    return material.getBulkModulus(am);
  }
  
  public double getShearModulus() {
    setPropertiesAtTemperature();
    return material.getShearModulus();
  }
}
