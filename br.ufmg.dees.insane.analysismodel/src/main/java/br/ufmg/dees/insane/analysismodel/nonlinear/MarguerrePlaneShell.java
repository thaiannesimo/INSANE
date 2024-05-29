package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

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
    return null;
  }
      
}