package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public abstract class Solver {

  protected IMatrix a;
  
  protected IVector b;
  
  protected IVector x;
  
  public Solver() {
    
  }

  /**Method for solving the linear equation system.
   * @return systems' X vector containing 
   */
  public abstract IVector solveX();

  public IMatrix getAMatrix() {
    return a;
  }

  public void setAMatrix(IMatrix a) {
    this.a = a;
  }

  public IVector getBVector() {
    return b;
  }

  public void setBVector(IVector b) {
    this.b = b;
  }

  public IVector getXVector() {
    return x;
  }

  public void setXVector(IVector x) {
    this.x = x;
  }
 
  /**
   * The factory method to create a object Solver.
   * @param type integer value for Solver's type
   * @return a new instance 
   */
  public static Solver createInstance(int type) {
    switch (type) {  
      case 1:
        return new BabuskaPccgDiag();
      case 2:
        return new BabuskaCrout();
      case 3:
        return new BabuskaCholesky();
      case 4:
        return new BabuskaPccgIncompleteCholesky();
      case 5:
        return new Cholesky();
      case 6:
        return new Crout();
      case 7:
        return new PreConditionedConjugateGradient();
      case 8:
        return new PreConditionedConjugateGradientIncompleteCholesky();
      case 9:
        return new SkylineLdlt();
      case 10:
        return new ColtBiConjugateGradient();
      case 11:
        return new ColtLuDecomposition();
      case 100:
        return new Flame();
      case 200:
        return new SuitSparse();
      case 201:
        return new BabuskaSuitSparse();
      default:
        return new Crout();
    }
  }
}  
