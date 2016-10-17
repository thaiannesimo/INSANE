package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransferAM;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.ThermalIsotropicMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class LinearHeatTransferConstitutiveModel extends ThermalConstitutiveModels {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs this Constitutive Model.
   */
  public LinearHeatTransferConstitutiveModel() {
  }

  public String getLabel() {

    return "LinearHeatTransferConstitutiveModel";
  }

  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof ThermalIsotropicMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  private void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error: Analysis Model not valid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error: Material not valid: " + e.getLocalizedMessage());
    }
  }

  public int getNumberOfPreviousVariables() {
    return 0;
  }

  public int getNumberOfVariables() {
    return 1;
  }

  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
  }

  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransferAM) {
      return true;
    }
    return false;
  }

  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> pr) throws Exception {
    this.check(am, mat);
    IVector s = new IVector(e.getSize());
    s.mul(this.mountCs(am, mat, cv), e);
    s.scale(-1.0); // Inclus�o do fator negativo proveniente da lei
                   // constitutiva.
    return s;
  }

  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
  }

}
