package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents methods for geometrically nonlinear analysis in GfemPlaneStress.
 * @author Lorena Leocádio, Felicío Bruzzi, Danilo Bento Oliveira, Samuel Silva Penna
 * @since July 2020
 */

public abstract class GFemNlPlaneStress extends PlaneStress implements GFemNonLinearAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(3, (2 * nNos));

    IMatrix l = new IMatrix(dG.getNumRow(), u.getNumCol());
    l.mul(dG, u);

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(1, 2 * i, dG.getElement(2, i) * l.getElement(2, 0));
      b.setElement(1, 2 * i + 1, dG.getElement(3, i) * l.getElement(3, 1));
      b.setElement(2, 2 * i, dG.getElement(0, i) * l.getElement(2, 0) + dG.getElement(2, i) * l.getElement(0, 0));
      b.setElement(2, 2 * i + 1, dG.getElement(1, i) * l.getElement(3, 1) + dG.getElement(3, i) * l.getElement(1, 1));
    }
    return b;
  }
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(4, 2 * nNos);
    
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i));
      b.setElement(1, 2 * i, dG.getElement(2, i));
      b.setElement(2, 2 * i + 1, dG.getElement(1, i));
      b.setElement(3, 2 * i + 1, dG.getElement(3, i));
    }
    return b;
  }
  
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(4, 4);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(2));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(2));
    mat.setElement(2, 2, a.getElement(0));
    mat.setElement(2, 3, a.getElement(2));
    mat.setElement(3, 3, a.getElement(1));
    mat.setElement(3, 2, a.getElement(2));
    return mat;
  }
  
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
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
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    
    //IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
    //ucn.add(c, u1);
    
    IMatrix ucn = c;
    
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
  

}
