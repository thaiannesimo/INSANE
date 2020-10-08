package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents methods for geometrically nonlinear analysis in Axisymmetric.
 * @author Flavio Fonseca, Roque Pitangueira, Danilo B Oliveira, Samuel Silva Penna
 * @since July 2020
 */

public abstract class NonLinearAxisymmetric extends Plane implements NonLinearAnalysisModel {
  
  private static final long serialVersionUID = 1L;
  private static final double ZERO = 1.0e-10;
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = n.getSize();
    IMatrix invertJacobian;
    IMatrix dG = new IMatrix(2, nNos);
    IMatrix b = new IMatrix(5, (2 * nNos));
    IVector x = new IVector(nNos);
    x.zero();

    invertJacobian = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(invertJacobian, d);

    c.getColumn(0, x); // nodal x-coordinates
    double r = x.dot(n); // radius at the integration point

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i)); // du/dr
      b.setElement(1, (2 * i), dG.getElement(1, i)); // dv/dy
      // u/r -> hoop strain
      if (r < ZERO) {
        b.setElement(2, (2 * i), b.getElement(0, (2 * i)));
      } else {
        b.setElement(2, (2 * i), (n.getElement(i)) / r);
      }
      b.setElement(3, ((2 * i) + 1), dG.getElement(0, i)); // dv/dr
      b.setElement(4, ((2 * i) + 1), dG.getElement(1, i)); // du/dy

    }

    return (b);
  }
  
  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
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

  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(5, 5);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(3));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(3));
    mat.setElement(2, 2, a.getElement(2));
    mat.setElement(3, 2, a.getElement(0));
    mat.setElement(3, 3, a.getElement(3));
    mat.setElement(4, 3, a.getElement(1));
    mat.setElement(4, 2, a.getElement(3));
    return mat;
  }

}
