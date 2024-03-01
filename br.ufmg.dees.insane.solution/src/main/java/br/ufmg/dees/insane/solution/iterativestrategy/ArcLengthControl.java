/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class defining an Arc Length Control.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 * @
 */
public abstract class ArcLengthControl  extends IterativeStrategyAdapter implements IterativeStrategy {

  private static final long serialVersionUID = 1L;

  private Step step;
  private double loadFactor;
  private double arcLength;
  private double lambda;
  private IVector incXinicial;
  private IVector incX;
  private IVector stepIncX;
  private int q = 1;
  private SignControl signControl;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  
  protected LoadFactorChange loadFactorChange = new LoadFactorChange(false);

  /**
   * Constructor method.
   */
  public ArcLengthControl() {

  }

  @Override
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(ArcLengthControl.LOAD_FACTOR);
  }

  @Override
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = ArcLengthControl.LOAD_FACTOR;
    return keys;
  }

  /**
   * Constructor.
   * @param loadFactor the displacement adopted to the Displacement Control Strategy
   */
  public ArcLengthControl(double loadFactor) {
    this.loadFactor = loadFactor;
  }

  @Override
  public double getPredictor() throws Exception {
    IVector xp = this.step.getDxp();
    int n = xp.getSize();
    incXinicial = new IVector(n);
    incX = new IVector(n);

    if (q == 1) {
      this.arcLength = this.loadFactor * Math.sqrt(xp.dot(xp));
    }

    lambda = this.arcLength / Math.sqrt(xp.dot(xp));

    double sign = 1.0;
    if (signControl instanceof StepIncrementSignControl) {
      signControl = new StepIncrementSignControl(this.step, this.stepIncX);
      sign = signControl.getSign();
    } else if (signControl instanceof PivotSignControl) {
      signControl = new PivotSignControl(this.step.getCuu());
      sign = signControl.getSign();
    } else if (signControl == null) {
      signControl = new StepIncrementSignControl(this.step, this.stepIncX);
      sign = signControl.getSign();
    }
    lambda = lambda * sign;

    incXinicial.scale(lambda, xp);
    incX.add(incX, incXinicial);
    q++;

    stepIncX = new IVector(n);
    stepIncX.zero();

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

  @Override
  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override
  public Step getStep() {
    return step;
  }

  /**
   * Returns the arcLength.
   * @return the arcLength
   */
  public double getArcLength() {
    return arcLength;
  }

  /**
   * Sets the arcLength.
   * @param arcLength the arcLength to set
   */
  public void setArcLength(double arcLength) {
    this.arcLength = arcLength;
  }

  /**
   * Returns the incXinicial.
   * @return the incXinicial
   */
  public IVector getIncXinicial() {
    return incXinicial;
  }

  /**
   * Sets the incXinicial.
   * @param incXinicial the incXinicial to set
   */
  public void setIncXinicial(IVector incXinicial) {
    this.incXinicial = incXinicial;
  }

  /**
   * Returns the incX.
   * @return the incX
   */
  public IVector getIncX() {
    return incX;
  }

  /**
   * Sets the incX.
   * @param incX the incX to set
   */
  public void setIncX(IVector incX) {
    this.incX = incX;
  }

  /**
   * Returns the q.
   * @return the q
   */
  public int getQ() {
    return q;
  }

  /**
   * Sets the q.
   * @param q the q to set
   */
  public void setQ(int q) {
    this.q = q;
  }

  /**
   * Sets Lambda.
   * @param lambda the lambda to set
   */
  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  /**
   * The method return the getStepIncX.
   * @return the stepIncX
   */
  public IVector getStepIncX() {
    return stepIncX;
  }

  /**
   * The method sets the IVector.
   * @param stepIncX the stepIncX to set
   */
  public void setStepIncX(IVector stepIncX) {
    this.stepIncX = stepIncX;
  }

  /**
   * The method return the getSignControl.
   * @return the signControl
   */
  public SignControl getSignControl() {
    return signControl;
  }

  /**
   * The method sets the SignControl.
   * @param signControl the signControl to set
   */
  public void setSignControl(SignControl signControl) {
    this.signControl = signControl;
  }
  
  public LoadFactorChange getLoadFactorChange() {
    return loadFactorChange;
  }
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange) {
    this.loadFactorChange = loadFactorChange;
  }

}