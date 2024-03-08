package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class defining a Displacement Control to global local strategy.
 * @author Larissa Novelli
 * @since June 2018
 */
public class DisplacementControlGlobalLocal implements IterativeStrategy, Serializable {
  
  private static final long serialVersionUID = 1L;

  public static final int DIRECTION_X = 1;
  public static final int DIRECTION_Y = 2;
  public static final int DIRECTION_Z = 3;
  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  public static final String NODE_CONTROL = "NODE_CONTROL";
  public static final String DIRECTION_CONTROL = "DIRECTION_CONTROL";

  private Step step;
  private double loadFactor;
  private String nodeControl;
  private int directionControl;
  private int eqCtrl;
  private double lambda;
  
  protected LoadFactorChange loadFactorChange = new LoadFactorChange(false);

  /**
   * Constructor method.
   */
  public DisplacementControlGlobalLocal() {
  }

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(DisplacementControlGlobalLocal.LOAD_FACTOR);
    this.nodeControl = (String) map.get(DisplacementControlGlobalLocal.NODE_CONTROL);
    this.directionControl = (Integer) map.get(DisplacementControlGlobalLocal.DIRECTION_CONTROL);
  }

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[3];
    keys[0] = DisplacementControlGlobalLocal.LOAD_FACTOR;
    keys[1] = DisplacementControlGlobalLocal.NODE_CONTROL;
    keys[2] = DisplacementControlGlobalLocal.DIRECTION_CONTROL;

    return keys;
  }

  /**
   * Creates new Displacement Control with given attributes.
   * @param loadFactor the displacement adopted to the Displacement Control Strategy
   * @param nodeControl node label
   * @param directionControl direction
   */
  public DisplacementControlGlobalLocal(double loadFactor, String nodeControl, int directionControl) {
    this.loadFactor = loadFactor;
    this.nodeControl = nodeControl;
    this.directionControl = directionControl;

  }

  @Override

  public double getPredictor() {
    eqCtrl = this.getEqCtrl();
    IVector xp = this.step.getDxp();
    lambda = loadFactor / xp.getElement(eqCtrl - 1);
    return lambda;
  }

  @Override

  public double getCorrector() throws Exception {
    eqCtrl = this.getEqCtrl();
    lambda = -this.step.getDxq().getElement(eqCtrl - 1) / this.step.getDxp().getElement(eqCtrl - 1);
    return lambda;
  }

  @Override

  public double getLoadFactor() {
    return loadFactor;
  }

  @Override

  public void setLoadFactor(double lf) {
    this.loadFactor = lf;
  }

  @Override

  public double getLambda() {
    return lambda;
  }

  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  /**
   * getNodeControl.
   * @return Returns the nodeControl.
   */
  public String getNodeControl() {
    return nodeControl;
  }

  /**
   * Sets node control.
   * @param no node label
   */
  public void setNodeControl(String no) {
    this.nodeControl = no;
  }

  /**
   * getDirectionControl.
   * @return Returns the directionControl.
   */
  public int getDirectionControl() {
    return directionControl;
  }

  /**
   * Sets direction control.
   * @param dir direction
   */
  public void setDirectionControl(int dir) {
    this.directionControl = dir;
  }
    
  /**
   * getEqCtrl.
   * @return Returns the EqCtrl.
   */
  public int getEqCtrl() {
    return eqCtrl;
  }

  /**
   * Sets EqCtrl.
   * @param eqCtrl Control Equation.
   */
  public void setEqCtrl(int eqCtrl) {
    this.eqCtrl = eqCtrl;
  }

  @Override

  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override

  public Step getStep() {
    return step;
  }

  public LoadFactorChange getLoadFactorChange() {
    return loadFactorChange;
  }
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange) {
    this.loadFactorChange = loadFactorChange;
  }


}
