package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.jni.flame.FlameJni;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Flame extends Solver {

  @Override
  public IVector solveX() {
    double[] w = new double[this.b.getSize()];
    w = FlameJni.flameLU(((FlameMatrix) this.a).getFlameVector(), this.getBVector().getVector(), w);
    this.x = new IVector(w);
    return x;
  }

}
