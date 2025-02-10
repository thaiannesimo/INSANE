package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Random;

/**
 * A class representing Newton's method applied for solving a nonlinear optimization in face at which X is constant.
 * @author Lucas Fioresi
 *
 */
public class NonLinearNewtonSolverYz {
  
  private double y;
  private double z;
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
  public NonLinearNewtonSolverYz(double[] array) {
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
   * @param y Y coordinate
   * @param z Z coordinate
   * @return Gradient vector at a specific point
   */
  public IVector getGradient(double y, double z) {
    IVector grad = new IVector(2);
    grad.setElement(0, 6 * ac * Math.pow(y,5) + 5 * ad * Math.pow(y,4) * z + 5 * s * Math.pow(y,4) + 4 * ae * Math.pow(y,3) * Math.pow(z,2) + 4 * t * Math.pow(y,3) * z + 4 * n * Math.pow(y,3) + 3 * af * Math.pow(y,2) * Math.pow(z,3) + 3 * u * Math.pow(y,2) * Math.pow(z,2) + 3 * o * Math.pow(y,2) * z + 3 * g * Math.pow(y,2) + 2 * ag * y * Math.pow(z,4) + 2 * v * y * Math.pow(z,3) + 2 * p * y * Math.pow(z,2) + 2 * h * y * z + 2 * d * y + ah * Math.pow(z,5) + w * Math.pow(z,4) + q * Math.pow(z,3) + l * Math.pow(z,2) + e * z + b);
    grad.setElement(1, ad * Math.pow(y,5) + 2 * ae * Math.pow(y,4) * z + t * Math.pow(y,4) + 3 * af * Math.pow(y,3) * Math.pow(z,2) + 2 * u * Math.pow(y,3) * z + o * Math.pow(y,3) + 4 * ag * Math.pow(y,2) * Math.pow(z,3) + 3 * v * Math.pow(y,2) * Math.pow(z,2) + 2 * p * Math.pow(y,2) * z + h * Math.pow(y,2) + 5 * ah * y * Math.pow(z,4) + 4 * w * y * Math.pow(z,3) + 3 * q * y * Math.pow(z,2) + 2 * l * y * z + e * y + 6 * al * Math.pow(z,5) + 5 * ab * Math.pow(z,4) + 4 * r * Math.pow(z,3) + 3 * m * Math.pow(z,2) + 2 * f * z + c);
    return grad;
  }
  
  /**
   * Computes the function's heissian matrix at a specific point.
   * @param y Y coordinate
   * @param z Z coordinate
   * @return Heissian matrix at a specific point
   */
  public IMatrix getHeissian(double y, double z) {
    IMatrix heiss = new IMatrix(2,2);
    heiss.setElement(0, 0, 30 * ac * Math.pow(y,4) + 20 * ad * Math.pow(y,3) * z + 20 * s * Math.pow(y,3) + 12 * ae * Math.pow(y,2) * Math.pow(z,2) + 12 * t * Math.pow(y,2) * z + 12 * n * Math.pow(y,2) + 6 * af * y * Math.pow(z,3) + 6 * u * y * Math.pow(z,2) + 6 * o * y * z + 6 * g * y + 2 * ag * Math.pow(z,4) + 2 * v * Math.pow(z,3) + 2 * p * Math.pow(z,2) + 2 * h * z + 2 * d);
    heiss.setElement(0, 1, 5 * ad * Math.pow(y,4) + 8 * ae * Math.pow(y,3) * z + 4 * t * Math.pow(y,3) + 9 * af * Math.pow(y,2) * Math.pow(z,2) + 6 * u * Math.pow(y,2) * z + 3 * o * Math.pow(y,2) + 8 * ag * y * Math.pow(z,3) + 6 * v * y * Math.pow(z,2) + 4 * p * y * z + 2 * h * y + 5 * ah * Math.pow(z,4) + 4 * w * Math.pow(z,3) + 3 * q * Math.pow(z,2) + 2 * l * z + e);
    heiss.setElement(1, 0, 5 * ad * Math.pow(y,4) + 8 * ae * Math.pow(y,3) * z + 4 * t * Math.pow(y,3) + 9 * af * Math.pow(y,2) * Math.pow(z,2) + 6 * u * Math.pow(y,2) * z + 3 * o * Math.pow(y,2) + 8 * ag * y * Math.pow(z,3) + 6 * v * y * Math.pow(z,2) + 4 * p * y * z + 2 * h * y + 5 * ah * Math.pow(z,4) + 4 * w * Math.pow(z,3) + 3 * q * Math.pow(z,2) + 2 * l * z + e);
    heiss.setElement(1, 1, 2 * ae * Math.pow(y,4) + 6 * af * Math.pow(y,3) * z + 2 * u * Math.pow(y,3) + 12 * ag * Math.pow(y,2) * Math.pow(z,2) + 6 * v * Math.pow(y,2) * z + 2 * p * Math.pow(y,2) + 20 * ah * y * Math.pow(z,3) + 12 * w * y * Math.pow(z,2) + 6 * q * y * z + 2 * l * y + 30 * al * Math.pow(z,4) + 20 * ab * Math.pow(z,3) + 12 * r * Math.pow(z,2) + 6 * m * z + 2 * f);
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
//    y = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
//    z = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
//    
//    sol.setElement(0, y);
//    sol.setElement(1, z);
    
    ///// teste com direção inicial fixa
    sol.setElement(0, 1);
    sol.setElement(1, 0);
    /////////////////////// fim do teste
    
    for (int i = 0; i < n_iterations; i++) {
      double yCurrent = sol.getElement(0);
      double zCurrent = sol.getElement(1);
      
      IMatrix heiss = this.getHeissian(yCurrent, zCurrent);
      IMatrix invHeiss = heiss.inverse();
      
      IVector grad = this.getGradient(yCurrent, zCurrent);
      
      IVector prodInvHeissByGrad = invHeiss.mul(grad);
      
      ///////////////////////impressão para testes
//      System.out.println(heiss);
//      System.out.println(invHeiss);
      /////////////////////// fim
      
      sol = sol.sub2(prodInvHeissByGrad);      
      
      double exitflag = grad.norm();
      if (exitflag < 1e-6) {
        //System.out.println("Mínimo da função: "+sol);
        return sol;
      }
    } 
//    System.out.println("Não convergiu (yz)!");
    return new IVector(2);
  }

}
