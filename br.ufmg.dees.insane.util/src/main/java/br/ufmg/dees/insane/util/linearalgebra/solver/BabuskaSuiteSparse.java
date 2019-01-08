package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

public class BabuskaSuiteSparse extends Solver {

  @Override
  public IVector solveX() {
    double[] w = new double[this.getBVector().getSize()];
    w = ((SparseMatrix) this.a).babuskaSparseSolver(this.b.getVector(), w);
    this.x = new IVector(w);
    return x;
  }

}
