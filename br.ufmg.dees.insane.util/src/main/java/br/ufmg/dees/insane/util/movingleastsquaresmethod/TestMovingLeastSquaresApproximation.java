package br.ufmg.dees.insane.util.movingleastsquaresmethod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TestMovingLeastSquaresApproximation {

  /**
   * The main method of this TestMovingLeastSquaresApproximation class.
   * @param args the arguments
   */
  public static void main(String[] args) {
    // TODO Auto-generated method stub
    MovingLeastSquaresApproximation approx = new MovingLeastSquaresApproximation();
    int numberOfTerms = 3;
    BasisFunction basisFct = new PolynomialsBasisFunction1D(numberOfTerms);
    WeightingFunction weightFct = new CubicSplineWeightingFunction1D();
    //WeightingFunction weightFct = new GaussWeightingFunction1D();
    double beta = 2.4;
    double dmi = 0.5;
    weightFct.setInfluencingRadius(dmi);
    weightFct.setShapeParameter(beta);
    approx.setBasisFct(basisFct);
    approx.setWeightFct(weightFct);
    
    Map<Double, Double> knownPoints = new LinkedHashMap<Double, Double>();
    knownPoints.put(-3.0, 4.0);
    knownPoints.put(-2.0, 6.0);
    knownPoints.put(-1.0, -2.0);
    knownPoints.put(0.0, 5.0);
    knownPoints.put(1.0, -4.0);
    knownPoints.put(2.0, -3.0);
    knownPoints.put(3.0, 7.0);
    
    List<Double> unknownPoints = new ArrayList<Double>();
    unknownPoints.add(-3.0);
    unknownPoints.add(-2.5);
    unknownPoints.add(-2.0);
    unknownPoints.add(-1.5);
    unknownPoints.add(-1.0);
    unknownPoints.add(-0.5);
    unknownPoints.add(0.0);
    unknownPoints.add(0.5);
    unknownPoints.add(1.0);
    unknownPoints.add(1.5);
    unknownPoints.add(2.0);
    unknownPoints.add(2.5);
    unknownPoints.add(3.0);
    
    Map<Double, Double> resultMap = approx.getApproximationFunction(unknownPoints, knownPoints);
    
    System.out.println("Results:");
    for (Double key : resultMap.keySet()) {
      System.out.println(key + " ==> " + resultMap.get(key));
    }
  }

}
