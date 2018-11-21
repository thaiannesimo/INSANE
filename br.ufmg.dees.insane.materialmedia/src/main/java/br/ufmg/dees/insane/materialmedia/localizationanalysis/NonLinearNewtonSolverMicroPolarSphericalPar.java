package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Random;

public class NonLinearNewtonSolverMicroPolarSphericalPar {
  
  private int n_iterations = 500;
  private double a;
  private double b;
  private double c;
  private double d;
  private double e;
  private double f;
  private double g;
  
  public NonLinearNewtonSolverMicroPolarSphericalPar(double[]array) {
    this.a = array[0];
    this.b = array[1];
    this.c = array[2];
    this.d = array[3];
    this.e = array[4];
    this.f = array[5];
    this.g = array[6];
  }
  
  public double getGradient(double cos, double sen) {
    double grad = b * Math.pow(cos, 6.0) - f * Math.pow(sen, 6.0) - 5.0 * b * Math.pow(cos, 4.0) * Math.pow(sen, 2.0) 
        - 4.0 * c * Math.pow(cos, 3.0) * Math.pow(sen, 3.0) - 3.0 * d * Math.pow(cos, 2.0) * Math.pow(sen, 4.0) 
        + 3.0 * d * Math.pow(cos, 4.0) * Math.pow(sen, 2.0) + 4.0 * e * Math.pow(cos, 3.0) * Math.pow(sen, 3.0) 
        + 5.0 * f * Math.pow(cos, 2.0) * Math.pow(sen, 4.0) - 6.0 * a * Math.pow(cos, 5.0) * sen 
        + 2.0 * c * Math.pow(cos, 5.0) * sen - 2.0 * e * cos * Math.pow(sen, 5.0) + 6.0 * g * cos * Math.pow(sen, 5.0);
    return grad;
  }
  
  public double getHeissian(double cos, double sen) {
    double heiss = 2.0 * e * Math.pow(sen, 6.0) - 6.0 * g * Math.pow(sen, 6.0) - 6.0 * a * Math.pow(cos, 6.0) 
        + 2.0 * c * Math.pow(cos, 6.0) + 30.0 * a * Math.pow(cos, 4.0) * Math.pow(sen, 2.0) + 20.0 * b * Math.pow(cos, 3.0) * Math.pow(sen, 3.0)
        + 12.0 * c * Math.pow(cos, 2.0) * Math.pow(sen, 4.0) - 22.0 * c * Math.pow(cos, 4.0) * Math.pow(sen, 2.0)
        - 24.0 * d * Math.pow(cos, 3.0) * Math.pow(sen, 3.0) - 22.0 * e * Math.pow(cos, 2.0) * Math.pow(sen, 4.0)
        + 12.0 * e * Math.pow(cos, 4.0) * Math.pow(sen, 2.0) + 20.0 * f * Math.pow(cos, 3.0) * Math.pow(sen, 3.0)
        + 30.0 * g * Math.pow(cos, 2.0) * Math.pow(sen, 4.0) - 16.0 * b * Math.pow(cos, 5.0) * sen
        + 6.0 * d * cos * Math.pow(sen, 5.0) + 6.0 * d * Math.pow(cos, 5.0) * sen - 16.0 * f * cos * Math.pow(sen, 5.0);
    return heiss;
  }
  
  public double execute() {
    double sol;
    
    Random r = new Random();
    double rangeMin = 0;
    double rangeMax = 2.0*Math.PI;
    
    double theta_guess = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    sol = theta_guess;
    
    for(int i = 0; i < n_iterations; i++) {
      double cos = Math.cos(sol);
      double sen = Math.sin(sol);
      
      double heiss = this.getHeissian(cos, sen);
      double invHeiss = 1.0/heiss;
      
      double grad = this.getGradient(cos, sen);
      
      double prodInvHeissByGrad = invHeiss*grad;
      
      sol = sol - prodInvHeissByGrad;      
      
      if(Math.abs(grad) < 1e-6) {
        //System.out.println("Mínimo da função: "+sol);
        return sol;
      }
    }
    return 0.0;
  }

}
