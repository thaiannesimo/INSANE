package br.ufmg.dees.insane.solution.step;

/**
 * Class to perform a line search according to Armijo Backtraking algorithm.
 * follows the formulation: f(x + lambda(k) * d) <= [1 - alpha * lambda(k)] * f(x)
 * @author Rafael Bayao
 * @since May, 2021
 */
public class BacktrackingArmijoLineSearch {
  
  //Step scale
  private double lambda = 0.5;
  //Reduction parameter
  private double alpha = 1E-4;
  //Minimum step
  private double gama = 1E-12;
  //Step legth
  private double lambda0 = lambda;
  
  private boolean convergence;
  
  private double fx;
  private double fdx;
  private double steepestLambda;
  private double steepestDescent;
  
  public BacktrackingArmijoLineSearch() {
    this(-1);
  }
  
  /**
   * The constructor of this class.
   * @param target the value to minimize
   */
  public BacktrackingArmijoLineSearch(double target) {
    this.fx = target;
    this.convergence = false;
    this.steepestDescent = fx;
  }

  
  public double getLambda() {
    return lambda;
  }

  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  /**
   * Check if current values achieve convergence.
   * @return convergence the boolean
   */
  public boolean checkConvergence() {
    convergence = fdx <= (1 - alpha * lambda) * fx;
    if (fdx < steepestDescent) {
      steepestDescent = fdx;
      steepestLambda = lambda;
    }
    return convergence;
  }
  
  /**
   * Updates the value of lambda.
   * @return boolean whether lambda is above minimum
   */
  public boolean updateLambda() {
    lambda = lambda * lambda0;
    return canContinue();
  }
  
  /*
   * Return whether lambda is above minimum.
   */
  private boolean canContinue() {
    return lambda >= gama;
  }
  
  public void setFdx(double fdx) {
    this.fdx = fdx;
  }

  public boolean isConvergence() {
    return convergence;
  }

  public void setConvergence(boolean convergence) {
    this.convergence = convergence;
  }

  public double getSteepestLambda() {
    return steepestLambda;
  }

  public void setSteepestLambda(double steepestLambda) {
    this.steepestLambda = steepestLambda;
  }
  
  
  
  
  
  
  
  
  
  

}
