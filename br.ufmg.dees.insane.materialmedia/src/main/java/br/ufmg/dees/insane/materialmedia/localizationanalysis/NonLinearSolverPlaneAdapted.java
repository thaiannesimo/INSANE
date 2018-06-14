package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import java.util.Random;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class NonLinearSolverPlaneAdapted {
  
  private int n_iterations = 500;
  private double a;
  private double b;
  private double c;
  
  public NonLinearSolverPlaneAdapted(double[]array) {
    this.a = array[0];
    this.b = array[1];
    this.c = array[2];
  }
  
  public IVector getGradient(double x, double y) {
    IVector grad = new IVector(2);
    grad.setElement(0, 4*a*Math.pow(x, 3) + 2*c*x*Math.pow(y, 2));
    grad.setElement(1, 2*c*Math.pow(x, 2)*y + 4*b*Math.pow(y, 3));
    return grad;
  }
  
  public IMatrix getHeissian(double x, double y) {
    IMatrix heiss = new IMatrix(2,2);
    heiss.setElement(0, 0, 12*a*Math.pow(x, 2) + 2*c*Math.pow(y, 2));
    heiss.setElement(0, 1, 4*c*x*y);
    heiss.setElement(1, 0, 4*c*x*y);
    heiss.setElement(1, 1, 2*c*Math.pow(x, 2) + 12*b*Math.pow(y, 2));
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
