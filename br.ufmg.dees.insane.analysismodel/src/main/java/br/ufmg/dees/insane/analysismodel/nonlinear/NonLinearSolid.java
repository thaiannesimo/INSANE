package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents methods for geometrically nonlinear analysis in Solid.
 * @author Flavio Fonseca, Roque Pitangueira, Danilo B Oliveira, Samuel Silva Penna
 * @since July 2020
 */
public abstract class NonLinearSolid extends AnalysisModel implements NonLinearAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix bTilde = new IMatrix(3, 3 * nNos - 2);

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    for (int i = 0; i < nNos; i++) {
      bTilde.setElement(0, 3 * i, dG.getElement(0, i)); // du/dx
      bTilde.setElement(1, 3 * i, dG.getElement(1, i)); // dv/dy
      bTilde.setElement(2, 3 * i, dG.getElement(2, i)); // dw/dz
    }

    IMatrix b = new IMatrix(9, (3 * nNos));
    bTilde.copySubMatrix(0, 0, 3, 3 * nNos - 2, 0, 0, b);
    bTilde.copySubMatrix(0, 0, 3, 3 * nNos - 2, 3, 1, b);
    bTilde.copySubMatrix(0, 0, 3, 3 * nNos - 2, 6, 2, b);

    return b;

  }
  
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian.determinantLu();
  }

  /**
   * Returns the jacobian matrix.
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Return the inverse of jacobian matrix.
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(3, 3);

    b.setElement(0, 0, (((a.getElement(1, 1)) * (a.getElement(2, 2))) - ((a.getElement(1, 2)) * (a.getElement(2, 1)))));
    b.setElement(0, 1, (-1) * (((a.getElement(1, 0)) * (a.getElement(2, 2))) - ((a.getElement(1, 2)) * (a.getElement(2, 0)))));
    b.setElement(0, 2, (((a.getElement(1, 0)) * (a.getElement(2, 1))) - ((a.getElement(1, 1)) * (a.getElement(2, 0)))));
    b.setElement(1, 0, (-1) * (((a.getElement(0, 1)) * (a.getElement(2, 2))) - ((a.getElement(0, 2)) * (a.getElement(2, 1)))));
    b.setElement(1, 1, (((a.getElement(0, 0)) * (a.getElement(2, 2))) - ((a.getElement(0, 2)) * (a.getElement(2, 0)))));
    b.setElement(1, 2, (-1) * (((a.getElement(0, 0)) * (a.getElement(2, 1))) - ((a.getElement(0, 1)) * (a.getElement(2, 0)))));
    b.setElement(2, 0, (((a.getElement(0, 1)) * (a.getElement(1, 2))) - ((a.getElement(0, 2)) * (a.getElement(1, 1)))));
    b.setElement(2, 1, (-1) * (((a.getElement(0, 0)) * (a.getElement(1, 2))) - ((a.getElement(0, 2)) * (a.getElement(1, 0)))));
    b.setElement(2, 2, (((a.getElement(0, 0)) * (a.getElement(1, 1))) - ((a.getElement(0, 1)) * (a.getElement(1, 0)))));

    b.transpose();
    b.setScale((1.0 / (a.determinantLu())));

    return b;
  }
  
  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {

    IMatrix mat = new IMatrix(9, 9);
    IMatrix matTilde = new IMatrix(3, 3);

    matTilde.setElement(0, 0, a.getElement(0));
    matTilde.setElement(0, 1, a.getElement(3));
    matTilde.setElement(0, 2, a.getElement(4));
    matTilde.setElement(1, 0, a.getElement(3));
    matTilde.setElement(1, 1, a.getElement(1));
    matTilde.setElement(1, 2, a.getElement(5));
    matTilde.setElement(2, 0, a.getElement(4));
    matTilde.setElement(2, 1, a.getElement(5));
    matTilde.setElement(2, 2, a.getElement(2));

    matTilde.copySubMatrix(0, 0, 3, 3, 0, 0, mat);
    matTilde.copySubMatrix(0, 0, 3, 3, 3, 3, mat);
    matTilde.copySubMatrix(0, 0, 3, 3, 6, 6, mat);

    return mat;
  }

  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
    ucn.add(c, u);
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, ucn);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, ucn, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(-0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }

  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }

}
