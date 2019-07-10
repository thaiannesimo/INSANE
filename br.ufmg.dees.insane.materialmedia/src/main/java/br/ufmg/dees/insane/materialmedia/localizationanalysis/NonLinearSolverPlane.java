package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Random;

/**
 * A class representing Newton's method applied for solving a nonlinear optimization for plane elements.
 * @author Lucas Fioresi
 *
 */
public class NonLinearSolverPlane {
  
  private int n_iterations = 500;
  private double b;
  private double c;
  private double d;
  private double e;
  private double f;
  private double g;
  private double h;
  private double l;
  private double m;
  
  /**
   * Class constructor.
   * @param array Coefficients of the polynomial expression
   */
  public NonLinearSolverPlane(double[]array) {
    this.b = array[1];
    this.c = array[2];
    this.d = array[3];
    this.e = array[4];
    this.f = array[5];
    this.g = array[6];
    this.h = array[7];
    this.l = array[8];
    this.m = array[9];
  }
  
  /**
   * Computes the function's gradient vector at a specific point.
   * @param x X coordinate
   * @param y Y coordinate
   * @return Gradient vector at a specific point
   */
  public IVector getGradient(double x, double y) {
    IVector grad = new IVector(2);
    grad.setElement(0, 6 * l * Math.pow(x, 5) + 4 * h * Math.pow(x, 3) * Math.pow(y, 2) + 4 * f * Math.pow(x, 3) + 2 * e * x * Math.pow(y, 4) + 2 * d * x * Math.pow(y, 2) + 2 * b * x);
    grad.setElement(1, 2 * h * Math.pow(x, 4) * y + 4 * e * Math.pow(x, 2) * Math.pow(y, 3) + 2 * d * Math.pow(x, 2) * y + 6 * m * Math.pow(y, 5) + 4 * g * Math.pow(y, 3) + 2 * c * y);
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
    heiss.setElement(0, 0, 30 * l * Math.pow(x, 4) + 12 * h * Math.pow(x, 2) * Math.pow(y, 2) + 12 * f * Math.pow(x, 2) + 2 * e * Math.pow(y, 4) + 2 * d * Math.pow(y, 2) + 2 * b);
    heiss.setElement(0, 1, 8 * h * Math.pow(x, 3) * y + 8 * e * x * Math.pow(y, 3) + 4 * d * x * y);
    heiss.setElement(1, 0, 8 * h * Math.pow(x, 3) * y + 8 * e * x * Math.pow(y, 3) + 4 * d * x * y);
    heiss.setElement(1, 1, 2 * h * Math.pow(x, 4) + 12 * e * Math.pow(x, 2) * Math.pow(y, 2) + 2 * d * Math.pow(x, 2) + 30 * m * Math.pow(y, 4) + 12 * g * Math.pow(y, 2) + 2 * c);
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
