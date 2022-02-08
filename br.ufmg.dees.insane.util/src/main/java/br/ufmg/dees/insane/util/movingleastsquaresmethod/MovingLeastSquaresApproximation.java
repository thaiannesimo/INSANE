package br.ufmg.dees.insane.util.movingleastsquaresmethod;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * A class for data fitting based on Moving Least Squares Approximation.
 * @author Kelson Wolff & Roque Pitangueira
 * @since March, 2018
 * @see "https://www.hindawi.com/journals/mpe/2015/195023/"
 */
public class MovingLeastSquaresApproximation {
  
  protected BasisFunction basisFct;
  protected WeightingFunction weightFct;
  
  public MovingLeastSquaresApproximation() {
    super();
    // TODO Auto-generated constructor stub
  }

  /**
   * The constructor with parameters of this MovingLeastSquaresApproximation class.
   * @param basisFct the provided basis functions
   * @param weightFct the provided weighting function
   */
  public MovingLeastSquaresApproximation(BasisFunction basisFct, WeightingFunction weightFct) {
    super();
    this.basisFct = basisFct;
    this.weightFct = weightFct;
  }

  /**
   * Returns the approximation function.
   * @param unknownPoints the provided unknown points
   * @param knownPoints the provided known points
   * @return the approximation function
   */
  public Map<Double, Double> getApproximationFunction(List<Double> unknownPoints, Map<Double, Double> knownPoints) {
    int n = knownPoints.size();
    int m = this.basisFct.getNumberOfTerms();
    // Matrix P
    IMatrix matrixP = new IMatrix(n, m);
    IMatrix fKnown = new IMatrix(n, 1);
    // iterate over Map
    int i = 0;
    for (Double key : knownPoints.keySet()) {
      double[] p = this.basisFct.getBasisFct(key);
      matrixP.setRow(i, p);
      fKnown.setElement(i, 0, knownPoints.get(key));
      i++;
    }
    
    Map<Double, Double> approximationFunctionMap = new LinkedHashMap<Double, Double>();
    
    // loop over unknown points
    ListIterator<Double> unknowns = unknownPoints.listIterator();
    while (unknowns.hasNext()) {
      double x = unknowns.next();
      IMatrix matrixW = new IMatrix(n, n);
      matrixW.setZero();
      int j = 0;
      for (Double key : knownPoints.keySet()) {
        double xI = key;
        double w = this.weightFct.getWeightingFunction(x, xI);
        matrixW.setElement(j, j, w);
        j++;
      }
      IMatrix matrixWp = new IMatrix(n, m);
      matrixWp.mul(matrixW, matrixP);
      IMatrix matrixA = new IMatrix(m, m);
      matrixA.mulTransposeLeft(matrixP, matrixWp);
      IMatrix matrixB = new IMatrix(m, n);
      matrixB.mulTransposeLeft(matrixP, matrixW);
      IMatrix aInv = matrixA.inverse();
      IMatrix aInvB = new IMatrix(m, n);
      aInvB.mul(aInv, matrixB); 
      IMatrix phi = new IMatrix(1, n);
      double[] px = this.basisFct.getBasisFct(x);
      IMatrix pxMatrix = new IMatrix(1, m);
      pxMatrix.set(px);
      phi.mul(pxMatrix, aInvB);
      IMatrix fUnknown = new IMatrix(1,1);
      fUnknown.mul(phi, fKnown);
      approximationFunctionMap.put(x, fUnknown.getElement(0, 0)); 
    }
    
    return approximationFunctionMap;
  }

  public BasisFunction getBasisFct() {
    return basisFct;
  }

  public void setBasisFct(BasisFunction basisFct) {
    this.basisFct = basisFct;
  }

  public WeightingFunction getWeightFct() {
    return weightFct;
  }

  public void setWeightFct(WeightingFunction weightFct) {
    this.weightFct = weightFct;
  }  
}
