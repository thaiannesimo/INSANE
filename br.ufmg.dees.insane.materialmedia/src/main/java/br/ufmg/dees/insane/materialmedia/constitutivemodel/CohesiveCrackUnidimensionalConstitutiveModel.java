package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.CohesiveMaterial;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class CohesiveCrackUnidimensionalConstitutiveModel extends ConstitutiveModel {
  private static final long serialVersionUID = 1L;
  private String label = this.getClass().getSimpleName();
  private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
  private static final String SECANT_MODULUS = "SECANT_MODULUS";

 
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
    double stress;
    double w = e.getElement(0);
    stress = (((CohesiveMaterial) mat).getCohesiveLaw().getStress(w));

    IVector s = new IVector(2);
    //IVector s = new IVector(1);
    s.setElement(0, stress);

    IVector secModulus = new IVector(am.getNumberOfDualInternalVariables());
    IVector tangModulus = new IVector(am.getNumberOfDualInternalVariables());

    IMatrix aux1 = cohesiveMat.getPs(w);
    secModulus.setElement(0, aux1.getElement(0, 0));
    IMatrix aux2 = cohesiveMat.getPt(w);
    tangModulus.setElement(0, aux2.getElement(0, 0));
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS, secModulus);
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.TANGENT_MODULUS, tangModulus);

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

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

  }

  @Override
  public int getNumberOfVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    // TODO Auto-generated method stub
    return 0;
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
    aux.setElement(0, 33800);

    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.TANGENT_MODULUS, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(CohesiveCrackUnidimensionalConstitutiveModel.SECANT_MODULUS, aux);

  }

}
