package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Cholesky extends Solver {

  @Override
  public IVector solveX() {
    IVector x = new IVector(this.getAMatrix().getNumRow());
    IMatrix cho = new IMatrix(this.getAMatrix().getNumRow(), this.getAMatrix().getNumCol());
    this.getAMatrix().choleskyD(cho);
    x.choleskyDBackSolve(cho, this.getBVector());
    return x;
  }
}

