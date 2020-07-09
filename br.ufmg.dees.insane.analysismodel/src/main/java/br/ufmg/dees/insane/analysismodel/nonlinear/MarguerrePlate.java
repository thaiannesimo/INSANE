package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class MarguerrePlate extends ReissnerMindlinPlate {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a MarguerrePlate AnalysisModel.
   */
  public MarguerrePlate() {
  }

  @Override
  public String getLabel() {
    return "MarguerrePlate";
  }
  
    @Override
    public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
      int nNos = d.getNumCol();
      IMatrix cl = this.getLocalCartesianNodalCoordsMatrix(c);
      IMatrix dG = new IMatrix(2, d.getNumCol());
      IMatrix b = new IMatrix(5, (3 * nNos));
      IMatrix j1 = this.invertJacobian(this.getJacobian(d, cl));
      dG.mul(j1, d);
      for (int i = 0; i < nNos; i++) {
        b.setElement(0, (3 * i) + 2, dG.getElement(0, i));
        b.setElement(1, (3 * i) + 1, -dG.getElement(1, i));
        b.setElement(2, (3 * i) + 1, -dG.getElement(0, i));
        b.setElement(2, (3 * i) + 2, dG.getElement(1, i));
        b.setElement(3, (3 * i) + 0, dG.getElement(0, i));
        b.setElement(3, (3 * i) + 2, n.getElement(i));
        b.setElement(4, (3 * i) + 0, dG.getElement(1, i));
        b.setElement(4, (3 * i) + 1, -n.getElement(i));
      }
      return b;
    }
    
    @Override
    public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
      return e;
    }
    
    /**
     * Returns the jacobian matrix.
     * @param dl The matrix of local derivates
     * @param cN The matrix of nodal coordinates.
     * @return dl * cN The jacobian matrix.
     */
    public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
      IMatrix jacobian = new IMatrix(2, 2);
      jacobian.mul(dl, cN);
      return jacobian;
    }

    /**
     * Returns the inverse of jacobian matrix.
     * @param a The jacobian matrix.
     * @return the inverse of jacobian matrix.
     */
    public IMatrix invertJacobian(IMatrix a) {
      IMatrix b = new IMatrix(2, 2);
      b.setElement(0, 0, a.getElement(1, 1));
      b.setElement(0, 1, -1.0 * a.getElement(1, 0));
      b.setElement(1, 0, -1.0 * a.getElement(0, 1));
      b.setElement(1, 1, a.getElement(0, 0));
      b.transpose();
      b.setScale(1.0 / a.determinantLu());
      return b;
    }
}
