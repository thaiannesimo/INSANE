package br.ufmg.dees.insane.materialmedia.localizationanalysis;


import java.util.Random;

public class NonLinearNewtonSolverMicroPolarCartesianParY {
  
  private int n_iterations = 500;
  private double a;
  private double b;
  private double c;
  private double d;
  private double e;
  private double f;
  private double g;
  
  public NonLinearNewtonSolverMicroPolarCartesianParY(double[]array) {
    this.a = array[0];
    this.b = array[1];
    this.c = array[2];
    this.d = array[3];
    this.e = array[4];
    this.f = array[5];
    this.g = array[6];
  }
  
  public double getGradient(double sen) {
    double grad = b - f * Math.pow(sen, 6.0) - 5.0 * b * Math.pow(sen, 2.0) 
        - 4.0 * c * Math.pow(sen, 3.0) - 3.0 * d * Math.pow(sen, 4.0) 
        + 3.0 * d * Math.pow(sen, 2.0) + 4.0 * e * Math.pow(sen, 3.0) 
        + 5.0 * f * Math.pow(sen, 4.0) - 6.0 * a * sen 
        + 2.0 * c * sen - 2.0 * e * Math.pow(sen, 5.0) + 6.0 * g * Math.pow(sen, 5.0);
    return grad;
  }
  
  public double getHeissian(double sen) {
    double heiss = 2.0 * e * Math.pow(sen, 6.0) - 6.0 * g * Math.pow(sen, 6.0) - 6.0 * a  
        + 2.0 * c + 30.0 * a * Math.pow(sen, 2.0) + 20.0 * b * Math.pow(sen, 3.0)
        + 12.0 * c * Math.pow(sen, 4.0) - 22.0 * c * Math.pow(sen, 2.0)
        - 24.0 * d * Math.pow(sen, 3.0) - 22.0 * e * Math.pow(sen, 4.0)
        + 12.0 * e * Math.pow(sen, 2.0) + 20.0 * f * Math.pow(sen, 3.0)
        + 30.0 * g * Math.pow(sen, 4.0) - 16.0 * b * sen
        + 6.0 * d * Math.pow(sen, 5.0) + 6.0 * d * sen - 16.0 * f * Math.pow(sen, 5.0);
    return heiss;
  }
  
  public double execute() {
    double sol;
    
    Random r = new Random();
    double rangeMin = -1.0;
    double rangeMax = 1.0;
    
    double theta_guess = rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    sol = theta_guess;
    
    for (int i = 0; i < n_iterations; i++) {
      
      double heiss = this.getHeissian(sol);
      double invHeiss = 1.0 / heiss;
      
      double grad = this.getGradient(sol);
      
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
