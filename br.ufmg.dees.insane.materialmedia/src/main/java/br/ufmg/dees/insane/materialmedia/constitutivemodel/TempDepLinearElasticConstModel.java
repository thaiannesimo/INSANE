package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.LinearThermoMechanicalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.TempDepLinearElasticIsotropic;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class TempDepLinearElasticConstModel extends LinearElasticConstModel {
  
  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    IMatrix constitutiveMatrix = ((TempDepLinearElasticIsotropic)mat).getPt((double)cv.get("TEMPERATURE"));
    return am.getDualInternalVariablesOperator(constitutiveMatrix);
  }
  
  /**
   * check.
   */
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof LinearElasticIsotropic
        || mat instanceof LinearThermoMechanicalIsotropicMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  /**
   * check.
   */
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /**
   * check.
   * @param am am
   * @param mat mat
   * @throws Exception exception
   */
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
  
  @Override
  public String getLabel() {
    return "TempDepLinearElasticConstModel";
  }

}
