package br.ufmg.dees.insane.util.movingleastsquaresmethod;

public class PolynomialsBasisFunction1D extends BasisFunction {

  public PolynomialsBasisFunction1D(int numberOfTerms) {
    super(numberOfTerms);
    // TODO Auto-generated constructor stub
  }

  @Override
  public double[] getBasisFct(double x) {
    // TODO Auto-generated method stub
    switch (this.numberOfTerms) {
      case 2:
        this.basisFct[0] = Math.pow(x, 0);
        this.basisFct[1] = Math.pow(x, 1);
        break;
      case 3:
        this.basisFct[0] = Math.pow(x, 0);
        this.basisFct[1] = Math.pow(x, 1);
        this.basisFct[2] = Math.pow(x, 2);
        break;
      case 4:
        this.basisFct[0] = Math.pow(x, 0);
        this.basisFct[1] = Math.pow(x, 1);
        this.basisFct[2] = Math.pow(x, 2);
        this.basisFct[3] = Math.pow(x, 3);
        break;
      case 5:
        this.basisFct[0] = Math.pow(x, 0);
        this.basisFct[1] = Math.pow(x, 1);
        this.basisFct[2] = Math.pow(x, 2);
        this.basisFct[3] = Math.pow(x, 3);
        this.basisFct[4] = Math.pow(x, 4);
        break;
      default:
        this.basisFct[0] = Math.pow(x, 0);
        this.basisFct[1] = Math.pow(x, 1);
        this.basisFct[2] = Math.pow(x, 2);
        break;  
    }
    return this.basisFct;
  }

}
