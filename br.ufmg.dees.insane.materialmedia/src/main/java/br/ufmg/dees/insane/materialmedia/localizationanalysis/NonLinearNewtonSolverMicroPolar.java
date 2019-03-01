package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Random;

/**
 * A class representing Newton's method applied for solving a nonlinear optimization considering spherical parametrization
 * in a plane element and micropolar media.
 * @author Lucas Fioresi
 *
 */
public class NonLinearNewtonSolverMicroPolar {
  
  private int n_iterations = 500;
  private double a;
  private double b;
  private double c;
  private double d;
  private double e;
  private double f;
  private double g;
  
  /**
   * Class constructor.
   * @param array Coefficients of the polynomial expression
   */
  public NonLinearNewtonSolverMicroPolar(double[]array) {
    this.a = array[0];
    this.b = array[1];
    this.c = array[2];
    this.d = array[3];
    this.e = array[4];
    this.f = array[5];
    this.g = array[6];
  }
  
  /**
   * Computes the function's gradient vector at a specific point.
   * @param cos Cosine of the angle
   * @param sen Sine of the angle
   * @return Gradient vector at a specific point
   */
  public IVector getGradient(double cos, double sen) {
    IVector grad = new IVector(2);
    grad.setElement(0, 6 * a * Math.pow(cos, 5) + 5 * b * Math.pow(cos, 4) * sen + 4 * c * Math.pow(cos, 3) * Math.pow(sen, 2) + 3 * d * Math.pow(cos, 2) * Math.pow(sen, 3) + 2 * e * cos * Math.pow(sen, 4) + f * Math.pow(sen, 5));
    grad.setElement(1, b * Math.pow(cos, 5) + 2 * c * Math.pow(cos, 4) * sen + 3 * d * Math.pow(cos, 3) * Math.pow(sen, 2) + 4 * e * Math.pow(cos, 2) * Math.pow(sen, 3) + 5 * f * cos * Math.pow(sen,4) + 6 * g * Math.pow(sen, 5));
    return grad;
  }
  
  /**
   * Computes the function's heissian matrix at a specific point.
   * @param cos Cosine of the angle
   * @param sen Sine of the angle
   * @return Heissian matrix at a specific point
   */
  public IMatrix getHeissian(double cos, double sen) {
    IMatrix heiss = new IMatrix(2,2);
    heiss.setElement(0, 0, 30 * a * Math.pow(cos, 4) + 20 * b * Math.pow(cos, 3) * sen + 12 * c * Math.pow(cos, 2) * Math.pow(sen, 2) + 6 * d * cos * Math.pow(sen, 3) + 2 * e * Math.pow(sen, 4));
    heiss.setElement(0, 1, 5 * b * Math.pow(cos, 4) + 8 * c * Math.pow(cos, 3) * sen + 9 * d * Math.pow(cos, 2) * Math.pow(sen, 2) + 8 * e * cos * Math.pow(sen, 3) + 5 * f * Math.pow(sen, 4));
    heiss.setElement(1, 0, 5 * b * Math.pow(cos, 4) + 8 * c * Math.pow(cos, 3) * sen + 9 * d * Math.pow(cos, 2) * Math.pow(sen, 2) + 8 * e * cos * Math.pow(sen, 3) + 5 * f * Math.pow(sen, 4));
    heiss.setElement(1, 1, 2 * c * Math.pow(cos, 4) + 6 * d * Math.pow(cos, 3) * sen + 12 * e * Math.pow(cos, 2) * Math.pow(sen, 2) + 20 * f * cos * Math.pow(sen, 3) + 30 * g * Math.pow(sen, 4));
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
