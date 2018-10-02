package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Cholesky extends Solver {

  @Override
  public IVector solveX() {
    this.x = new IVector(this.a.getNumRow());
    IMatrix cho = new IMatrix(this.a.getNumRow(), this.a.getNumCol());
    this.a.choleskyD(cho);
    this.x.choleskyDBackSolve(cho, this.b);
    return x;
  }
}

