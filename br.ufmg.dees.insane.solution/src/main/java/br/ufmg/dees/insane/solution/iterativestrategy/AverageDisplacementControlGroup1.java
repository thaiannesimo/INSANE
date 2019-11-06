package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.solution.step.Step;

import java.io.Serializable;
import java.util.HashMap;

/**
 * 
 * Classe que representa o método de controle que controla a média de todos os deslocamentos da malha (Questão 2, letra (a)).
 * @author Álefe, Gabriel, Gabriela, Hugo, Pâmela e Renata
 *
 */
public class AverageDisplacementControlGroup1 extends IterativeStrategyAdapter implements IterativeStrategy, Serializable {

  private static final long serialVersionUID = 1L;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";

  private Step step;
  
  private double loadFactor;

  private double lambda;

  /**
   * Constructor method.
   */
  public AverageDisplacementControlGroup1() {
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(DisplacementControl.LOAD_FACTOR);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[3];
    keys[0] = DisplacementControl.LOAD_FACTOR;

    return keys;
  }

  /**
   * Creates new Displacement Control with given attributes.
   * 
   * @param loadFactor the displacement adopted to the Displacement Control
   *          Strategy
   * @param nodeControl node label
   * @param directionControl direction
   */
  public AverageDisplacementControlGroup1(double loadFactor, String nodeControl, int directionControl) {
    this.loadFactor = loadFactor;

  }

  @Override

  public double getPredictor() {

    // Média do vetor Up
    double normOfUp = this.step.getDxp().getAverage();

    lambda = (loadFactor / normOfUp);
    return lambda;
  }

  @Override

  public double getCorrector() throws Exception {

    // Mantido da classe Displacement Control
    double control = this.getLoadFactorControl();

    // Médias dos vetores Up e Uq
    double normOfUp = this.step.getDxp().getAverage();
    double normOfUq = this.step.getDxq().getAverage();

    lambda = (-normOfUq / normOfUp);

    // Mantido da classe Displacement Control
    lambda = lambda * control;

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

  @Override

  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override

  public Step getStep() {
    return step;
  }

}
