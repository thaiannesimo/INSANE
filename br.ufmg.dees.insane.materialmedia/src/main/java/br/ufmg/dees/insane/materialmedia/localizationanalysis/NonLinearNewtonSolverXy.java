package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Random;

/**
 * A class representing Newton's method applied for solving a nonlinear optimization in face at which Z is constant.
 * @author Lucas Fioresi
 *
 */
public class NonLinearNewtonSolverXy {
  
  private double x;
  private double y;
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
  private double n;
  private double o;
  private double p;
  private double q;
  private double r;
  private double s;
  private double t;
  private double u;
  private double v;
  private double w;
  private double ab;
  private double ac;
  private double ad;
  private double ae;
  private double af;
  private double ag;
  private double ah;
  private double al;
  
  
  /**
   * Class constructor.
   * @param array Coefficients of the polynomial expression
   */
  public NonLinearNewtonSolverXy(double[] array) {
    this.b = array[1];
    this.c = array[2];
    this.d = array[3];
    this.e = array[4];
    this.f = array[5];
    this.g = array[6];
    this.h = array[7];
    this.l = array[8];
    this.m = array[9];
    this.n = array[10];
    this.o = array[11];
    this.p = array[12];
    this.q = array[13];
    this.r = array[14];
    this.s = array[15];
    this.t = array[16];
    this.u = array[17];
    this.v = array[18];
    this.w = array[19];
    this.ab = array[20];
    this.ac = array[21];
    this.ad = array[22];
    this.ae = array[23];
    this.af = array[24];
    this.ag = array[25];
    this.ah = array[26];
    this.al = array[27];
  }
  
  /**
   * Computes the function's gradient vector at a specific point.
   * @param x X coordinate
   * @param y Y coordinate
   * @return Gradient vector at a specific point
   */
  public IVector getGradient(double x, double y) {
    IVector grad = new IVector(2);
    grad.setElement(0, 6 * ac * Math.pow(x,5) + 5 * ad * Math.pow(x,4) * y + 5 * s * Math.pow(x,4) + 4 * ae * Math.pow(x,3) * Math.pow(y,2) + 4 * t * Math.pow(x,3) * y + 4 * n * Math.pow(x,3) + 3 * af * Math.pow(x,2) * Math.pow(y,3) + 3 * u * Math.pow(x,2) * Math.pow(y,2) + 3 * o * Math.pow(x,2) * y + 3 * g * Math.pow(x,2) + 2 * ag * x * Math.pow(y,4) + 2 * v * x * Math.pow(y,3) + 2 * p * x * Math.pow(y,2) + 2 * h * x * y + 2 * d * x + ah * Math.pow(y,5) + w * Math.pow(y,4) + q * Math.pow(y,3) + l * Math.pow(y,2) + e * y + b);
    grad.setElement(1, ad * Math.pow(x,5) + 2 * ae * Math.pow(x,4) * y + t * Math.pow(x,4) + 3 * af * Math.pow(x,3) * Math.pow(y,2) + 2 * u * Math.pow(x,3) * y + o * Math.pow(x,3) + 4 * ag * Math.pow(x,2) * Math.pow(y,3) + 3 * v * Math.pow(x,2) * Math.pow(y,2) + 2 * p * Math.pow(x,2) * y + h * Math.pow(x,2) + 5 * ah * x * Math.pow(y,4) + 4 * w * x * Math.pow(y,3) + 3 * q * x * Math.pow(y,2) + 2 * l * x * y + e * x + 6 * al * Math.pow(y,5) + 5 * ab * Math.pow(y,4) + 4 * r * Math.pow(y,3) + 3 * m * Math.pow(y,2) + 2 * f * y + c);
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
    heiss.setElement(0, 0, 30 * ac * Math.pow(x,4) + 20 * ad * Math.pow(x,3) * y + 20 * s * Math.pow(x,3) + 12 * ae * Math.pow(x,2) * Math.pow(y,2) + 12 * t * Math.pow(x,2) * y + 12 * n * Math.pow(x,2) + 6 * af * x * Math.pow(y,3) + 6 * u * x * Math.pow(y,2) + 6 * o * x * y + 6 * g * x + 2 * ag * Math.pow(y,4) + 2 * v * Math.pow(y,3) + 2 * p * Math.pow(y,2) + 2 * h * y + 2 * d);
    heiss.setElement(0, 1, 5 * ad * Math.pow(x,4) + 8 * ae * Math.pow(x,3) * y + 4 * t * Math.pow(x,3) + 9 * af * Math.pow(x,2) * Math.pow(y,2) + 6 * u * Math.pow(x,2) * y + 3 * o * Math.pow(x,2) + 8 * ag * x * Math.pow(y,3) + 6 * v * x * Math.pow(y,2) + 4 * p * x * y + 2 * h * x + 5 * ah * Math.pow(y,4) + 4 * w * Math.pow(y,3) + 3 * q * Math.pow(y,2) + 2 * l * y + e);
    heiss.setElement(1, 0, 5 * ad * Math.pow(x,4) + 8 * ae * Math.pow(x,3) * y + 4 * t * Math.pow(x,3) + 9 * af * Math.pow(x,2) * Math.pow(y,2) + 6 * u * Math.pow(x,2) * y + 3 * o * Math.pow(x,2) + 8 * ag * x * Math.pow(y,3) + 6 * v * x * Math.pow(y,2) + 4 * p * x * y + 2 * h * x + 5 * ah * Math.pow(y,4) + 4 * w * Math.pow(y,3) + 3 * q * Math.pow(y,2) + 2 * l * y + e);
    heiss.setElement(1, 1, 2 * ae * Math.pow(x,4) + 6 * af * Math.pow(x,3) * y + 2 * u * Math.pow(x,3) + 12 * ag * Math.pow(x,2) * Math.pow(y,2) + 6 * v * Math.pow(x,2) * y + 2 * p * Math.pow(x,2) + 20 * ah * x * Math.pow(y,3) + 12 * w * x * Math.pow(y,2) + 6 * q * x * y + 2 * l * x + 30 * al * Math.pow(y,4) + 20 * ab * Math.pow(y,3) + 12 * r * Math.pow(y,2) + 6 * m * y + 2 * f);
    return heiss;
  }
  
  /**
   * Starts the iterative solution process.
   * @return Vector with optimization output
   */
  public IVector execute() {
    IVector sol = new IVector(2);
    
//    Random r = new Random();
//    double rangeMin = -1;
//    double rangeMax = 1;
//    
//    x = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
//    y = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
//    
//    sol.setElement(0, x);
//    sol.setElement(1, y);
    
    ///// teste com direção inicial fixa
    sol.setElement(0, 1);
    sol.setElement(1, 0);
    /////////////////////// fim do teste
    
    for (int i = 0; i < n_iterations; i++) {
      double xCurrent = sol.getElement(0);
      double yCurrent = sol.getElement(1);
      
      IMatrix heiss = this.getHeissian(xCurrent, yCurrent);
      
      IMatrix invHeiss = heiss.inverse();
      
      ///////////////////////impressão para testes
//      System.out.println(heiss);
//      System.out.println(invHeiss);
      /////////////////////// fim
      
      IVector grad = this.getGradient(xCurrent, yCurrent);
      
      IVector prodInvHeissByGrad = invHeiss.mul(grad);
      
      sol = sol.sub2(prodInvHeissByGrad);      
      
      double exitflag = grad.norm();
      if (exitflag < 1e-6) {
        //System.out.println("Mínimo da função: "+sol);
        return sol;
      }
    }
//    System.out.println("Não convergiu (xy)!");
    return new IVector(2);
  }
}
