package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

public class SuitSparse extends Solver {

  @Override
  public IVector solveX() {
    double[] w = new double[this.b.getSize()];
    w = ((SparseMatrix) this.a).sparseSolver2(this.b.getVector(), w);
    this.x = new IVector(w);
    return this.x;
  }

}
