package br.ufmg.dees.insane.solution.iterativestrategy;

import java.io.Serializable;

/**
 * A class that represents changes in the load factor throughout the analysis.
 * @author Eduarda Ferreira
 * @since February 2024
 */

public class LoadFactorChange implements Serializable { 
  
  private static final long serialVersionUID = 1L;
  
  private boolean isControled = false;
  private int stepOfChange;
  private double newLoadFactor;

  /**
   * Creates a new LoadFactorChange.
   */
  public LoadFactorChange() {

  }
  
  /**
   * Creates a new LoadFactorChange.
   */
  public LoadFactorChange(boolean isControled) {
    this.isControled = isControled;
  }
  
  /**
   * The method return the isControled.
   * @return the isControled
   */
  public boolean isControled() {
    return isControled;
  }
  
  /**
   * The method sets the boolean isControled.
   * @param isControled (true for changing the load factor)
   */
  public void setControled(boolean isControled) {
    this.isControled = isControled;
  }
  
  /**
   * The method sets the stepOfChange.
   * @param stepOfChange (step of the analysis in which the change in the load factor occurs)
   */
  public void setStepOfChange(int stepOfChange) {
    this.stepOfChange = stepOfChange;
  }
  
  /**
   * The method sets the NewLoadFactor.
   * @param NewLoadFactor
   */
  public void setNewLoadFactor (double newLoadFactor) {
    this.newLoadFactor = newLoadFactor;
  }
  
  /**
   * The method return the StepOfChange.
   * @return the StepOfChange
   */
  public int getStepOfChange() {
    return stepOfChange;
  }
  
  /**
   * The method return the NewLoadFactor.
   * @return the NewLoadFactor
   */
  public double getNewLoadFactor() {
    return newLoadFactor;
  }
}
