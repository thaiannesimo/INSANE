package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class XigaPlaneStress extends PlaneStress implements XigaAnalysisModel{

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Plane Stress Analysis Model.
   */
  public XigaPlaneStress() {
    super();
  }
  
  @Override
  public String getLabel() {
    return "XigaPlaneStress";
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nGl = dG.getNumCol();
    IMatrix b = new IMatrix(3, nGl * 2);
    int problemDimension = c.getNumCol();
    if (problemDimension == 2) {
      for (int i = 0; i < nGl; i++) {
        b.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
        b.setElement(1, ((2 * i) + 1), dG.getElement(3, i)); // dv/dy
        b.setElement(2, (2 * i), dG.getElement(2, i)); // du/dy
        b.setElement(2, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      }
    } else {
      for (int i = 0; i < nGl; i++) {
        b.setElement(0, (2 * i), dG.getElement(0, i));
        b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
        b.setElement(2, (2 * i), dG.getElement(1, i));
        b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
      }
    }
    return b;
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c) {
    int nGl = dG.getNumCol();
    IMatrix b = new IMatrix(3, (2 * nGl));
    for (int i = 0; i < nGl; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      b.setElement(2, (2 * i), dG.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
    }
    return b;
  }
  
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getNumCol()));
    for (int i = 0; i < (n.getNumCol()); i++) {
      matrixN.setElement(0, 2 * i, n.getElement(0, i));
      matrixN.setElement(1, 2 * i + 1, n.getElement(1, i));
    }
    return matrixN;
  }
  
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix matrixT = new IMatrix(dl.getNumCol() * 2, dl.getNumCol() * 2);
    matrixT.setIdentity();
    return matrixT;
  }
}
