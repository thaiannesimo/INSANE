package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import insaneflame.FlameJni;

public class Flame extends Solver {

  @Override
  public IVector solveX() {
    int m = this.a.getNumRow();
    int n = this.b.getSize() / m;
    double[] w = new double[this.b.getSize()];
    w = FlameJni.flameLU2(((FlameMatrix) this.a).getFlameVector(), this.getBVector().getVector(), w, m, n);
    this.x = new IVector(w);
    return x;
  }

}
