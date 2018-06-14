package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import java.util.Random;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class NonLinearSolverPlane {
  
  private int n_iterations = 500;
  private double a;
  private double b;
  private double c;
  private double d;
  private double e;
  private double f;
  private double g;
  private double h;
  private double l;
  private double m;
  
  public NonLinearSolverPlane(double[]array) {
    this.a = array[0];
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
  
  public IVector getGradient(double x, double y) {
    IVector grad = new IVector(2);
    grad.setElement(0, 6*l*Math.pow(x, 5) + 4*h*Math.pow(x, 3)*Math.pow(y, 2) + 4*f*Math.pow(x, 3) + 2*e*x*Math.pow(y, 4) + 2*d*x*Math.pow(y, 2) + 2*b*x);
    grad.setElement(1, 2*h*Math.pow(x, 4)*y + 4*e*Math.pow(x, 2)*Math.pow(y, 3) + 2*d*Math.pow(x, 2)*y + 6*m*Math.pow(y, 5) + 4*g*Math.pow(y, 3) + 2*c*y);
    return grad;
  }
  
  public IMatrix getHeissian(double x, double y) {
    IMatrix heiss = new IMatrix(2,2);
    heiss.setElement(0, 0, 30*l*Math.pow(x, 4) + 12*h*Math.pow(x, 2)*Math.pow(y, 2) + 12*f*Math.pow(x, 2) + 2*e*Math.pow(y, 4) + 2*d*Math.pow(y, 2) + 2*b);
    heiss.setElement(0, 1, 8*h*Math.pow(x, 3)*y + 8*e*x*Math.pow(y, 3) + 4*d*x*y);
    heiss.setElement(1, 0, 8*h*Math.pow(x, 3)*y + 8*e*x*Math.pow(y, 3) + 4*d*x*y);
    heiss.setElement(1, 1, 2*h*Math.pow(x, 4) + 12*e*Math.pow(x, 2)*Math.pow(y, 2) + 2*d*Math.pow(x, 2) + 30*m*Math.pow(y, 4) + 12*g*Math.pow(y, 2) + 2*c);
    return heiss;
  }
  
  public IVector execute() {
    IVector sol = new IVector(2);
    
    Random r = new Random();
    double rangeMin = -1;
    double rangeMax = 1;
    
    double x_guess = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    double y_guess = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    
    sol.setElement(0, x_guess);
    sol.setElement(1, y_guess);
    
    for(int i = 0; i < n_iterations; i++) {
      double x_current = sol.getElement(0);
      double y_current = sol.getElement(1);
      
      IMatrix heiss = this.getHeissian(x_current, y_current);
      IMatrix invHeiss = heiss.inverse();
      
      IVector grad = this.getGradient(x_current, y_current);
      
      IVector prodInvHeissByGrad = invHeiss.mul(grad);
      
      sol = sol.sub2(prodInvHeissByGrad);      
      
      double exitflag = grad.norm();
      if(exitflag < 1e-6) {
        //System.out.println("Mínimo da função: "+sol);
        return sol;
      }
    }
    return new IVector(2);
  }

}
