package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;

public class MarguerrePlaneShell extends NonLinearPlaneShell implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new MarguerrePlaneShell.
   */
  public MarguerrePlaneShell() {
    super.setPlateAnalysisModel(new MarguerrePlate());
  }

  @Override
  public String getLabel() {
    return "MarguerrePlaneShell";
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Nxx", "GeneralizedStress_Nyy", "GeneralizedStress_Nxy", "GeneralizedStress_Mxx", "GeneralizedStress_Myy", "GeneralizedStress_Mxy", "GeneralizedStress_Qxz",
        "GeneralizedStress_Qyz" };
    return dLabels;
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
    
    //IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    //IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ);
    IVector nonLinearIntVar = new IVector(matrixB1.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;
  }
  
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(2, 2);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(2));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(2));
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
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor s = new Tensor(4);

    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double vxy = e.getElement(0, 1);
    double vyx = e.getElement(1, 0);
    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);
    double k = (1 / (1 - (vxy * vyx)));

    s.setElement(0, 0, k * ex);
    s.setElement(1, 1, k * vxy * ex);
    s.setElement(3, 3, k * vyx * ey);
    s.setElement(4, 4, k * ey);
    s.setElement(0, 4, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(1, 3, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(4, 0, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(3, 1, (k * (1.0 - (vxy * vyx)) * gxy));
    s.setElement(0, 8, (5 * gxz / 6));
    s.setElement(2, 6, (5 * gxz / 6));
    s.setElement(6, 2, (5 * gxz / 6));
    s.setElement(8, 0, (5 * gxz / 6));
    s.setElement(4, 8, (5 * gyz / 6));
    s.setElement(5, 7, (5 * gyz / 6));
    s.setElement(7, 5, (5 * gyz / 6));
    s.setElement(8, 4, (5 * gyz / 6));
    return s; 
  }
  
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(8, 8);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(0, 1));
    s.setElement(0, 3, tensor.getElement(0, 2));
    s.setElement(0, 4, tensor.getElement(1, 2));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(3, 4));
    s.setElement(1, 3, tensor.getElement(3, 5));
    s.setElement(1, 4, tensor.getElement(4, 5));

    s.setElement(2, 0, tensor.getElement(0, 3));
    s.setElement(2, 1, tensor.getElement(1, 4));
    s.setElement(2, 2, tensor.getElement(0, 4));
    s.setElement(2, 3, tensor.getElement(0, 5));
    s.setElement(2, 4, tensor.getElement(1, 5));

    s.setElement(6, 3, tensor.getElement(0, 6));
    s.setElement(6, 4, tensor.getElement(1, 7));
    s.setElement(6, 5, tensor.getElement(0, 7));
    s.setElement(6, 6, tensor.getElement(0, 8));
    s.setElement(6, 7, tensor.getElement(1, 8));

    s.setElement(7, 3, tensor.getElement(3, 6));
    s.setElement(7, 4, tensor.getElement(4, 7));
    s.setElement(7, 5, tensor.getElement(3, 7));
    s.setElement(7, 6, tensor.getElement(3, 8));
    s.setElement(7, 7, tensor.getElement(4, 8));

    return s;
  }
  
  @Override
  public IMatrix getActiveGradDeformationTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, 1.0 + a.getElement(0));
    tensor.setElement(0, 1, a.getElement(1));
    tensor.setElement(0, 2, a.getElement(6));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(1, 1, 1.0 + a.getElement(3));
    tensor.setElement(1, 2, a.getElement(7));
    tensor.setElement(2, 0, a.getElement(4));
    tensor.setElement(2, 1, a.getElement(5));
    tensor.setElement(2, 2, 1.0 + a.getElement(5));
    return tensor;
  }
  
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(5);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1) + a.getElement(1, 0));
    vec.setElement(3, a.getElement(0, 2) + a.getElement(2, 0));
    vec.setElement(4, a.getElement(2, 1) + a.getElement(1, 2));
    return vec;
  }
  
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(8);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1));
    vec.setElement(6, a.getElement(0, 2));
    vec.setElement(7, a.getElement(1, 2));
    return vec;
  }
  
  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(5, 5);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);
    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);
    c.setElement(2, 2, 1.0 / gxy);

    c.setElement(3, 3, (6 / (gxz * 5)));
    c.setElement(4, 4, (6 / (gyz * 5)));

    return c;
  }
  
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    tensor.setElement(0, 2, a.getElement(3) / 2.0);
    tensor.setElement(2, 0, a.getElement(3) / 2.0);
    tensor.setElement(1, 2, a.getElement(4) / 2.0);
    tensor.setElement(2, 1, a.getElement(4) / 2.0);
    return tensor;
  }

      
}