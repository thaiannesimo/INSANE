package br.ufmg.dees.insane.util.linearalgebra;

public abstract class Solver {

  private IMatrix a;
  
  private IVector b;
  
  private IVector x;
  
  public Solver() {
    
  }

  public abstract IVector solveX();

  public IMatrix getAMatrix() {
    return a;
  }

  public void setMatrixA(IMatrix a) {
    this.a = a;
  }

  public IVector getVectorB() {
    return b;
  }

  public void setVectorB(IVector b) {
    this.b = b;
  }

  public IVector getVectorX() {
    return x;
  }

  public void setVectorX(IVector x) {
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
        
      case 2:
        return new Cholesky();
      case 3:
        //return new
      case 4:
      case 5:
      case 6:
      default:
        return new Crout(); 
    }
  }
}  
