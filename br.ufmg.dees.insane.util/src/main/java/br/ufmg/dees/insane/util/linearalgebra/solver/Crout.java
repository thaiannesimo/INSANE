package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Crout extends Solver {

  private IMatrix lu;
  
  private IVector permutation;
  
  public Crout() {
    super();
  }
  
  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      lu = null;
    }
  }
  
  @Override
  public IVector solveX() {
    if (this.lu == null) {
      this.lu = new IMatrix(this.a.getNumRow(), this.a.getNumCol());
      this.x = new IVector(this.a.getNumRow());
      this.permutation = new IVector(this.a.getNumRow());
      this.a.lud(lu, permutation);
      this.x.ludBackSolve(lu, this.b, this.permutation);
      return x;
    } else {
      this.x = new IVector(this.a.getNumRow());
      this.x.ludBackSolve(this.lu, this.b, this.permutation);
      return x;
    }
  }

}
