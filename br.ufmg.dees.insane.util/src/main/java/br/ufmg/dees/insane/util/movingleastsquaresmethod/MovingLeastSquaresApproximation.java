package br.ufmg.dees.insane.util.movingleastsquaresmethod;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class for data fitting based on Moving Least Squares Approximation.
 * @author Kelson Wolff & Roque Pitangueira
 * @since March, 2018
 * @see https://www.hindawi.com/journals/mpe/2015/195023/
 */
public class MovingLeastSquaresApproximation {
  
  protected BasisFunction basisFct;
  protected WeightingFunction weightFct;
  
  public MovingLeastSquaresApproximation() {
    super();
    // TODO Auto-generated constructor stub
  }

  public MovingLeastSquaresApproximation(BasisFunction basisFct, WeightingFunction weightFct) {
    super();
    this.basisFct = basisFct;
    this.weightFct = weightFct;
  }

  public Map<Double, Double> getApproximationFunction(List<Double> unknownPoints, Map<Double, Double> knownPoints) {
    int n = knownPoints.size();
    int m = this.basisFct.getNumberOfTerms();
    // Matrix P
    IMatrix P = new IMatrix(n, m);
    IMatrix fKnown = new IMatrix(n, 1);
    // iterate over Map
    int i = 0;
    for (Double key : knownPoints.keySet()) {
      double[] p = this.basisFct.getBasisFct(key);
      P.setRow(i, p);
      fKnown.setElement(i, 0, knownPoints.get(key));
      i++;
    }
    
    Map<Double, Double> approximationFunctionMap = new LinkedHashMap<Double, Double>();
    
    // loop over unknown points
    ListIterator<Double> unknowns = unknownPoints.listIterator();
    while (unknowns.hasNext()) {
      double x = unknowns.next();
      IMatrix W = new IMatrix(n, n);
      W.setZero();
      int j = 0;
      for (Double key : knownPoints.keySet()) {
        double xI = key;
        double w = this.weightFct.getWeightingFunction(x, xI);
        W.setElement(j, j, w);
        j++;
      }
      IMatrix WP = new IMatrix(n, m);
      WP.mul(W, P);
      IMatrix A = new IMatrix(m, m);
      A.mulTransposeLeft(P, WP);
      IMatrix B = new IMatrix(m, n);
      B.mulTransposeLeft(P, W);
      IMatrix Ainv = A.inverse();
      IMatrix AinvB = new IMatrix(m, n);
      AinvB.mul(Ainv, B); 
      IMatrix phi = new IMatrix(1, n);
      double[] px = this.basisFct.getBasisFct(x);
      IMatrix pxMatrix = new IMatrix(1, m);
      pxMatrix.set(px);
      phi.mul(pxMatrix, AinvB);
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
