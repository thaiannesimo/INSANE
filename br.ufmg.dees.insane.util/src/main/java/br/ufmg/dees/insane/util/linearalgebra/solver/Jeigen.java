package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that uses the Jeigen package to solve a linear system.
 * @author Kelson Wolff
 * @see "https://github.com/hughperkins/jeigen"
 */
public class Jeigen extends Solver {
  
  private IMatrix aInverse;
  
  public Jeigen() {
    super();
  }
  
  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      aInverse = null;
    }
  }

  @Override
  public IVector solveX() {
    if (aInverse == null) {
      this.aInverse = new IMatrix(this.a.getNumRow(), this.a.getNumCol());
      this.x = new IVector(this.a.getNumRow());
      aInverse.set(this.a.inverseJeigen()); 
      IVector result = aInverse.mul(this.b);
      this.x.set(result);
      return x;
    } else {
      this.x = new IVector(this.a.getNumRow());
      IVector result = aInverse.mul(this.b);
      this.x.set(result);
      return x;
    }
    
  }

}
