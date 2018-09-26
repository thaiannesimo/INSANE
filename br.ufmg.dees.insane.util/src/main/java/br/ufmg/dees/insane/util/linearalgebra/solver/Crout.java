package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Crout extends Solver {

  public Crout() {
    super();
  }

  @Override
  public IVector solveX() {
    IVector x = new IVector(this.getAMatrix().getNumRow());
    IMatrix lu = new IMatrix(this.getAMatrix().getNumRow(), this.getAMatrix().getNumCol());
    IVector permutation = new IVector(this.getAMatrix().getNumRow());
    this.getAMatrix().lud(lu, permutation);
    x.ludBackSolve(lu, this.getBVector(), permutation);
    
    return x;
  }

}
