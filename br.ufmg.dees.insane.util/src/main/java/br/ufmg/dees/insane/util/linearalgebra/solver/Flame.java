package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Flame extends Solver {

  @Override
  public IVector solveX() {
    double[] w = new double[this.getBVector().getSize()];
    w = ((FlameMatrix) this.getAMatrix()).flameSolve(this.getBVector().getVector(), w, this.getBVector().getSize(), 1);
    IVector x = new IVector(w);
    return x;
  }

}
