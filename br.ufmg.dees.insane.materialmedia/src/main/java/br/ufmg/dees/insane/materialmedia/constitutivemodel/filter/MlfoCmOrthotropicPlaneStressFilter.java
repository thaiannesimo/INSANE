package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

public class MlfoCmOrthotropicPlaneStressFilter extends MlfConstitutiveModelFilter implements Serializable {
  
  private static final long serialVersionUID = 1L;

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String W_1 = "W1";

  public static final String W_2 = "W2";

  public static final String DW_1 = "DW1";

  public static final String DW_2 = "DW2";

  public static final String KAPPA_1 = "KAPPA_1";

  public static final String KAPPA_2 = "KAPPA_2";

  /** The loading function 1. */
  public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

  public static final String IS_DAMAGE = "IS_DAMAGE";
  
  private boolean isFirst1 = true;
  private boolean isFirst2 = true;

  /** Constructs this Constitutive Model. */
  public MlfoCmOrthotropicPlaneStressFilter() {
    this.setSymmetrized(true);
  }
  
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double W1 = (Double) cv.get(MlfoCmOrthotropicPlaneStressFilter.W_1);
    double W2 = (Double) cv.get(MlfoCmOrthotropicPlaneStressFilter.W_1);
    Tensor demageEffectTensor = new Tensor(4);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    return 
  }
  
}
