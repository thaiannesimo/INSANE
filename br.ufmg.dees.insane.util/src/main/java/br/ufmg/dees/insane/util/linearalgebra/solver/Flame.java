package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Flame extends Solver {

  @Override
  public IVector solveX() {
    double[] w = new double[this.b.getSize()];
    w = ((FlameMatrix) this.a).flameSolve(this.b.getVector(), w, this.b.getSize(), 1);
    this.x = new IVector(w);
    return x;
  }

}
