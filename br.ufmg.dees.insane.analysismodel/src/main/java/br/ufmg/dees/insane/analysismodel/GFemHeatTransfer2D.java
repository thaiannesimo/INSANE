package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class GFemHeatTransfer2D extends HeatTransfer2D implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    int nGl = dG.getNumCol();
    IMatrix b = new IMatrix(2, nGl);
    for (int i = 0; i < nGl; i++) {
      b.setElement(0, i, dG.getElement(0, i)); // dT/dx
      b.setElement(1, i, dG.getElement(1, i)); // dT/dy mudei de 2 p 1
    }
    return b;
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n) {
    // TODO Auto-generated method stub
    return null;
  }

}
