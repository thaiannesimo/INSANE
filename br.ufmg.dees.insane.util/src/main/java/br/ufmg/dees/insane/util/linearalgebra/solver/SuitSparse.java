package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

public class SuitSparse extends Solver {

  @Override
  public IVector solveX() {
    double[] w = new double[this.getBVector().getSize()];
    w = ((SparseMatrix) this.getAMatrix()).sparseSolver2(this.getBVector().getVector(), w);
    IVector x = new IVector(w);
    return x;
  }

}
