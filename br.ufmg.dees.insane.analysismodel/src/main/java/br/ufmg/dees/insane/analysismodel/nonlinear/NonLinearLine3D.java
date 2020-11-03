package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents methods for geometrically nonlinear analysis in Line3D.
 * @author Flavio Fonseca, Roque Pitangueira, Danilo B Oliveira, Samuel Silva Penna
 * @since July 2020
 */
public abstract class NonLinearLine3D extends Line implements NonLinearAnalysisModel {
  
  private static final long serialVersionUID = 1L;
  
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(3, 3);

    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(1, 1, a.getElement(0));
    mat.setElement(2, 2, a.getElement(0));

    return mat;
  }

  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(3, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 3 * i, d.getElement(0, i));
      b.setElement(1, 3 * i + 1, d.getElement(0, i));
      b.setElement(2, 3 * i + 2, d.getElement(0, i));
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
    IMatrix displ = new IMatrix(u.getNumRow() * u.getNumCol(), 1);
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, 0, u.getElement(i, j));
        k++;
      }
    }

    // Linear Fraction
    IMatrix t = this.getTransformationMatrix(d, ucn);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
    this.modifyInternalVariablesOperator(matrixB, null);

    IMatrix displ2 = new IMatrix(t.getNumRow(), displ.getNumCol());
    displ2.mul(t, displ);
    IMatrix linearIntVar = new IMatrix(matrixB.getNumRow(), 1);
    linearIntVar.mul(matrixB, displ2);

    // Non-Linear Fraction
    IMatrix derivedN = new IMatrix(3, 3 * d.getNumCol());
    derivedN.setZero();
    for (int i = 0; i < d.getNumCol(); i++) {
      derivedN.setElement(0, 3 * i, d.getElement(0, i));
      derivedN.setElement(1, 3 * i + 1, d.getElement(0, i));
      derivedN.setElement(2, 3 * i + 2, d.getElement(0, i));
    }
    double jacobian = this.getJacobianTransformation(d, c);
    derivedN.scale(1 / jacobian);
    derivedN.mul(displ2);

    IMatrix aux1 = new IMatrix(1, 1);
    aux1.mulTransposeLeft(derivedN, derivedN);

    IVector nonLinearIntVar = new IVector(1);
    nonLinearIntVar.setElement(0, aux1.getElement(0, 0));
    nonLinearIntVar.scale(-0.5);
    nonLinearIntVar.setElement(0, nonLinearIntVar.getElement(0) + linearIntVar.getElement(0, 0));

    return nonLinearIntVar;

  }

  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IMatrix displ = new IMatrix(u.getNumRow() * u.getNumCol(), 1);
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, 0, u.getElement(i, j));
        k++;
      }
    }

    // Linear Fraction
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);

    IMatrix displ2 = new IMatrix(t.getNumRow(), displ.getNumCol());
    displ2.mul(t, displ);
    IMatrix linearIntVar = new IMatrix(matrixB.getNumRow(), 1);
    linearIntVar.mul(matrixB, displ2);

    // Non-Linear Fraction
    IMatrix derivedN = new IMatrix(3, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      derivedN.setElement(0, 3 * i, d.getElement(0, i));
      derivedN.setElement(1, 3 * i + 1, d.getElement(0, i));
      derivedN.setElement(2, 3 * i + 2, d.getElement(0, i));
    }
    double jacobian = this.getJacobianTransformation(d, c);
    derivedN.scale(1 / jacobian);
    derivedN.mul(displ2);

    IMatrix aux1 = new IMatrix(1, 1);
    aux1.mulTransposeLeft(derivedN, derivedN);

    IVector nonLinearIntVar = new IVector(1);
    nonLinearIntVar.setElement(0, aux1.getElement(0, 0));
    nonLinearIntVar.scale(0.5);
    nonLinearIntVar.setElement(0, nonLinearIntVar.getElement(0) + linearIntVar.getElement(0, 0));

    return nonLinearIntVar;

  }

}
