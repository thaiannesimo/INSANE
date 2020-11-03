package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents methods for geometrically nonlinear analysis in GfemSolid.
 * @author Lorena Leocádio, Felicío Bruzzi, Danilo B Oliveira, Samuel Silva Penna
 * @since July 2020
 */

public abstract class GFemNlSolid extends Solid implements GFemNonLinearAnalysisModel {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
   
    int nNos = dG.getNumCol();
    IMatrix b = new IMatrix(6, (3 * nNos));

    IMatrix l = new IMatrix(dG.getNumRow(), u.getNumCol());
    l.mul(dG, u);
    
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(1, 2 * i, dG.getElement(3, i) * l.getElement(3, 0));
      b.setElement(2, 2 * i, dG.getElement(6, i) * l.getElement(6, 0));
      b.setElement(3, 2 * i, dG.getElement(3, i) * l.getElement(0, 0) + dG.getElement(0, i) * l.getElement(3, 0));
      b.setElement(4, 2 * i, dG.getElement(6, i) * l.getElement(0, 0) + dG.getElement(0, i) * l.getElement(6, 0));
      b.setElement(5, 2 * i, dG.getElement(6, i) * l.getElement(3, 0) + dG.getElement(3, i) * l.getElement(6, 0));
      b.setElement(0, (2 * i) + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(1, (2 * i) + 1, dG.getElement(4, i) * l.getElement(4, 1));
      b.setElement(2, (2 * i) + 1, dG.getElement(7, i) * l.getElement(7, 1));
      b.setElement(3, (2 * i) + 1, dG.getElement(4, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(4, 1));
      b.setElement(4, (2 * i) + 1, dG.getElement(7, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(7, 1));
      b.setElement(5, (2 * i) + 1, dG.getElement(7, i) * l.getElement(4, 1) + dG.getElement(4, i) * l.getElement(7, 1));
      b.setElement(0, (2 * i) + 2, dG.getElement(2, i) * l.getElement(2, 2));
      b.setElement(1, (2 * i) + 2, dG.getElement(5, i) * l.getElement(5, 2));
      b.setElement(2, (2 * i) + 2, dG.getElement(8, i) * l.getElement(8, 2));
      b.setElement(3, (2 * i) + 2, dG.getElement(5, i) * l.getElement(2, 2) + dG.getElement(2, i) * l.getElement(5, 2));
      b.setElement(4, (2 * i) + 2, dG.getElement(8, i) * l.getElement(2, 2) + dG.getElement(2, i) * l.getElement(8, 2));
      b.setElement(5, (2 * i) + 2, dG.getElement(8, i) * l.getElement(5, 2) + dG.getElement(5, i) * l.getElement(8, 2));
    }

    return b;

  }
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    
    return null;
  }
  
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    
    return null;
  }
  
  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IMatrix n, IMatrix c, IMatrix u) {
    
    return null;
  }
}

