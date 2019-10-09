package br.ufmg.dees.insane.util.movingleastsquaresmethod;

public abstract class BasisFunction {

  protected int numberOfTerms;
  protected double[] basisFct;
  
  public BasisFunction() {
    this.numberOfTerms = 3;
    this.basisFct = new double[3];
  }
  
  /**
   * The constructor with parameters.
   * @param numberOfTerms the number of terms
   */
  public BasisFunction(int numberOfTerms) {
    super();
    this.numberOfTerms = numberOfTerms;
    this.basisFct = new double[numberOfTerms];
  }
  
  public abstract double[] getBasisFct(double x);

  public int getNumberOfTerms() {
    return this.numberOfTerms;
  }

  public void setNumberOfTerms(int m) {
    this.numberOfTerms = m;
  }
}
