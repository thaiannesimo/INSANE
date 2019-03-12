package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Random;

/**
 * A class representing Newton's method applied for solving a nonlinear optimization for plane elements.
 * @author Lucas Fioresi
 *
 */
public class NonLinearSolverPlaneAdapted {
  
  private int n_iterations = 500;
  private double a;
  private double b;
  private double c;
  
  /**
   * Class constructor.
   * @param array Coefficients of the polynomial expression
   */
  public NonLinearSolverPlaneAdapted(double[]array) {
    this.a = array[0];
    this.b = array[1];
    this.c = array[2];
  }
  
  /**
   * Computes the function's gradient vector at a specific point.
   * @param x X coordinate
   * @param y Y coordinate
   * @return Gradient vector at a specific point
   */
  public IVector getGradient(double x, double y) {
    IVector grad = new IVector(2);
    grad.setElement(0, 4 * a * Math.pow(x, 3) + 2 * c * x * Math.pow(y, 2));
    grad.setElement(1, 2 * c * Math.pow(x, 2) * y + 4 * b * Math.pow(y, 3));
    return grad;
  }
  
  /**
   * Computes the function's heissian matrix at a specific point.
   * @param x X coordinate
   * @param y Y coordinate
   * @return Heissian matrix at a specific point
   */
  public IMatrix getHeissian(double x, double y) {
    IMatrix heiss = new IMatrix(2,2);
    heiss.setElement(0, 0, 12 * a * Math.pow(x, 2) + 2 * c * Math.pow(y, 2));
    heiss.setElement(0, 1, 4 * c * x * y);
    heiss.setElement(1, 0, 4 * c * x * y);
    heiss.setElement(1, 1, 2 * c * Math.pow(x, 2) + 12 * b * Math.pow(y, 2));
    return heiss;
  }
  
  /**
   * Starts the iterative solution process.
   * @return Vector with optimization output
   */
  public IVector execute() {
    IVector sol = new IVector(2);
    
    Random r = new Random();
    double rangeMin = -1;
    double rangeMax = 1;
    
    double xGuess = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    double yGuess = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    
    sol.setElement(0, xGuess);
    sol.setElement(1, yGuess);
    
    for (int i = 0; i < n_iterations; i++) {
      double xCurrent = sol.getElement(0);
      double yCurrent = sol.getElement(1);
      
      IMatrix heiss = this.getHeissian(xCurrent, yCurrent);
      IMatrix invHeiss = heiss.inverse();
      
      IVector grad = this.getGradient(xCurrent, yCurrent);
      
      IVector prodInvHeissByGrad = invHeiss.mul(grad);
      
      sol = sol.sub2(prodInvHeissByGrad);      
      
      double exitflag = grad.norm();
      if (exitflag < 1e-6) {
        //System.out.println("Mínimo da função: "+sol);
        return sol;
      }
    }
    return new IVector(2);
  }

}
