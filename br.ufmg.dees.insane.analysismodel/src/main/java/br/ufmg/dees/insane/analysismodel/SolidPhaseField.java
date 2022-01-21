package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This class represents an staggered analysis model used in phase-field model for a 3D analysis.
 * @author Hugo Mouro Leão, Leilane Rodel Souza Gomes
 * @since January, 2022
 */

public class SolidPhaseField extends Solid implements PhaseFieldStaggeredAnalysisModel {

  
  private static final long serialVersionUID = 1L;
  
  /**
   * This method is used to get the additional degrees of freedom labels of the model.
   * @return StringPointValues
   */
  public StringPointValues getAdditionalDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("PF");
    return spv;
  }
  
  
  /**
   * This method is used to get the number of additionals degrees of freedom.
   * @param n integer
   * @return
   */
  public int getAdditionalNumberOfDof(int n) {
    return 1 * n;
  }
  
  @Override
  public IMatrix getAdditionalInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix b = new IMatrix(4, nNos);
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c)); 
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, i, n.getElement(i));
      b.setElement(1, i, dG.getElement(0, i));
      b.setElement(2, i, dG.getElement(1, i));
      b.setElement(3, i, dG.getElement(2, i));
    }
    return b;
  }

  @Override
  public IMatrix getReduccedAdditionalInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix b = new IMatrix(3, nNos);
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, i, dG.getElement(0, i));
      b.setElement(1, i, dG.getElement(1, i));
      b.setElement(1, i, dG.getElement(2, i));
    }
    return b;
  }

  @Override
  public IMatrix getAdditionalTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(cN.getNumRow(), cN.getNumRow());
    transf.setIdentity();
    return transf;
  }

  @Override
  public String[] getAdditionalInternalVariablesLabels() {
    String[] dLabels = { "Phi", "Phi,x", "Phi,y", "Phi,z"};
    return dLabels;
  }

  @Override
  public String[] getAdditionalDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Phi", "Stress_Phi,x", "Stress_Phi,y", "Stress_Phi,z" };
    return dLabels;
  }

  @Override
  public int getNumberOfAdditionalInternalVariables() {
    return 4;
  }

  @Override
  public IMatrix reduceToVoigtMatrix(Tensor tensor) {
    IMatrix c = new IMatrix(6,6);
    c.setElement(0, 0, tensor.getValue(1, 1, 1, 1));
    c.setElement(0, 1, tensor.getValue(1, 1, 2, 2));
    c.setElement(0, 2, tensor.getValue(1, 1, 3, 3));
    c.setElement(1, 0, tensor.getValue(1, 1, 2, 2));
    c.setElement(1, 1, tensor.getValue(2, 2, 2, 2));
    c.setElement(1, 2, tensor.getValue(2, 2, 3, 3));
    c.setElement(2, 0, tensor.getValue(1, 1, 3, 3));
    c.setElement(2, 1, tensor.getValue(2, 2, 3, 3));
    c.setElement(2, 2, tensor.getValue(3, 3, 3, 3));
    c.setElement(3, 3, tensor.getValue(1, 2, 1, 2));
    c.setElement(4, 4, tensor.getValue(1, 3, 1, 3));
    c.setElement(5, 5, tensor.getValue(2, 3, 2, 3));
    return c;
  }

  @Override
  public IMatrix getInternalVariablesTensor(IVector a, Tensor b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(3) / 2.0);
    tensor.setElement(0, 2, a.getElement(4) / 2.0);
    tensor.setElement(1, 0, a.getElement(3) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 2, a.getElement(5) / 2.0);
    tensor.setElement(2, 0, a.getElement(4) / 2.0);
    tensor.setElement(2, 1, a.getElement(5) / 2.0);
    tensor.setElement(2, 2, a.getElement(2));
    return tensor;
  }
 

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }
}
