package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing GxFemSolid.
 * 
 * @author Kelson Wolff
 * @since 06/2017
 */
public class GxFemSolid extends Solid implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GxFem Solid Analysis Model.
   */
  public GxFemSolid() {
    super();
  }

  @Override
  public String getLabel() {
    return "GxFemSolid";
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IVector n, IMatrix c) {
    int nGL = dG.getNumCol();
    IMatrix b = new IMatrix(6, (3 * nGL));
    for (int i = 0; i < nGL; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i)); // du/dx
      b.setElement(1, ((3 * i) + 1), dG.getElement(4, i)); // dv/dy
      b.setElement(2, ((3 * i) + 2), dG.getElement(8, i)); // dw/dz
      b.setElement(3, ((3 * i) + 1), dG.getElement(5, i)); // dv/dz
      b.setElement(3, ((3 * i) + 2), dG.getElement(7, i)); // dw/dy
      b.setElement(4, (3 * i), dG.getElement(2, i)); // du/dz
      b.setElement(4, ((3 * i) + 2), dG.getElement(6, i)); // dw/dx
      b.setElement(5, ((3 * i)), dG.getElement(1, i)); // du/dy
      b.setElement(5, ((3 * i) + 1), dG.getElement(3, i)); // dv/dx
    }
    return b;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, 3 * (n.getNumCol()));
    for (int i = 0; i < (n.getNumCol()); i++) {
      matrixN.setElement(0, 3 * i, n.getElement(0, i));
      matrixN.setElement(1, 3 * i + 1, n.getElement(1, i));
      matrixN.setElement(2, 3 * i + 2, n.getElement(2, i));
    }
    return matrixN;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nGL = dG.getNumCol();
    IMatrix b = new IMatrix(6, (3 * nGL));
    for (int i = 0; i < nGL; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i)); // du/dx
      b.setElement(1, ((3 * i) + 1), dG.getElement(4, i)); // dv/dy
      b.setElement(2, ((3 * i) + 2), dG.getElement(8, i)); // dw/dz
      b.setElement(3, ((3 * i) + 1), dG.getElement(5, i)); // dv/dz
      b.setElement(3, ((3 * i) + 2), dG.getElement(7, i)); // dw/dy
      b.setElement(4, (3 * i), dG.getElement(2, i)); // du/dz
      b.setElement(4, ((3 * i) + 2), dG.getElement(6, i)); // dw/dx
      b.setElement(5, ((3 * i)), dG.getElement(1, i)); // du/dy
      b.setElement(5, ((3 * i) + 1), dG.getElement(3, i)); // dv/dx
    }
    return b;
  }

}
