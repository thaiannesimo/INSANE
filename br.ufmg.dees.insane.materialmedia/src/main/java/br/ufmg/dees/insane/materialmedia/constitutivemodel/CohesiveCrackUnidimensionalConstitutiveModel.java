package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmGenericFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.CohesiveMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class CohesiveCrackUnidimensionalConstitutiveModel extends UnifiedConstitutiveModel {
  
  private static final long serialVersionUID = 1L;
  
  private String label = this.getClass().getSimpleName();
  
  private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
  private static final String SECANT_MODULUS = "SECANT_MODULUS";
  private static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  
  private UnifiedConstitutiveModelFilter filter = new SlfiCmGenericFilter();
 
  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    IVector aux = (IVector) cv.get(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS);

    IMatrix tangModulus = new IMatrix(aux.getSize(), aux.getSize());
    for (int i = 0; i < aux.getSize(); i++) {
      tangModulus.setElement(i, i, aux.getElement(i));
    }
    IMatrix ct = am.getDualInternalVariablesOperator(tangModulus);

    return ct;
  }
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    IVector aux = (IVector) cv.get(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS);

    IMatrix tangModulus = new IMatrix(aux.getSize(), aux.getSize());
    for (int i = 0; i < aux.getSize(); i++) {
      tangModulus.setElement(i, i, aux.getElement(i));
    }
    IMatrix ct = am.getDualInternalVariablesOperator(tangModulus);

    return ct;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    IVector aux = (IVector) cv.get(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS);

    IMatrix secModulus = new IMatrix(aux.getSize(), aux.getSize());
    for (int i = 0; i < aux.getSize(); i++) {
      secModulus.setElement(i, i, aux.getElement(i));
    }

    IMatrix c = am.getDualInternalVariablesOperator(secModulus);

    return c;
  }

  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    CohesiveMaterial cohesiveMat = (CohesiveMaterial) mat;
    
    //CMOD
    double stress;
    double w = e.getElement(0);
    stress = cohesiveMat.getCohesiveLawI().getStress(w);
    
    double esW = cohesiveMat.getCohesiveLawI().getSecantModulus(w);
    double etW = cohesiveMat.getCohesiveLawI().getTangentModulus(w);
    
    //set an infinite resistance into the 
    if(stress < 0.0) {
      esW = 100000.0 * esW;
    }
    
    //CMSD
    double t;
    double ws = e.getElement(1);
    t = cohesiveMat.getCohesiveLawII().getStress(ws);
    
    double esT = cohesiveMat.getCohesiveLawII().getSecantModulus(t);
    double etT = cohesiveMat.getCohesiveLawII().getTangentModulus(t);

    IVector s = new IVector(1);
    s.setElement(0, stress);
    //s.setElement(1, 0);
    
    IVector secModulus = new IVector(am.getNumberOfDualInternalVariables());
    IVector tangModulus = new IVector(am.getNumberOfDualInternalVariables());

    secModulus.setElement(0, esW);
    //secModulus.setElement(1, 0);
    
    tangModulus.setElement(0, etW);
    //tangModulus.setElement(1, 0);
    
    
//    IMatrix aux1 = cohesiveMat.getPs(w);
//    secModulus.setElement(0, aux1.getElement(0, 0));
//    secModulus.setElement(1, aux1.getElement(1, 1));
//    IMatrix aux2 = cohesiveMat.getPt(w);
//    tangModulus.setElement(0, aux2.getElement(0, 0));
//    tangModulus.setElement(1, aux2.getElement(1, 1));
    
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS, secModulus);
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.TANGENT_MODULUS, tangModulus);
    
    IVector strain = new IVector(1);
    double eps = stress / esW;
    
    strain.setElement(0, eps);
    
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.TOTAL_STRAIN_VECTOR, strain);
    
    return s;
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {

  }

  @Override
  public String getLabel() {
    return this.label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public UnifiedConstitutiveModelFilter getFilter() {
    return filter;
  }

  public void setFilter(UnifiedConstitutiveModelFilter filter) {
    this.filter = filter;
  }
  
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

  }

  @Override
  public int getNumberOfVariables() {
    // TODO Auto-generated method stub
    return 1;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    // TODO Auto-generated method stub
    return 1;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    return true;
  }

  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    // cv.put(Degeneration.IVAR, new
    // IVector(am.getNumberOfInternalVariables()));
    // cv.put(Degeneration.DIVAR, new
    // IVector(am.getNumberOfDualInternalVariables()));

    IVector aux = new IVector(am.getNumberOfDualInternalVariables());
    aux.setElement(0, 33800.0);

    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.TANGENT_MODULUS, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS, aux);

  }



}
