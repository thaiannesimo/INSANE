package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents methods for geometrically nonlinear analysis in Line2D.
 * @author Flavio Fonseca, Roque Pitangueira, Danilo B Oliveira, Samuel Silva Penna
 * @since July 2020
 */
public abstract class NonLinearLine2D extends Line implements NonLinearAnalysisModel {

  private static final long serialVersionUID = 1L;
  
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(2, 2);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(1, 1, a.getElement(0));
    return mat;
  }

  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(2, 2 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 2 * i, d.getElement(0, i));
      b.setElement(1, 2 * i + 1, d.getElement(0, i));
    }
    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / jacobian);
    return b;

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

}
