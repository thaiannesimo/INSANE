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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.HashMap;

/**
 * A class defining a Work Control.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class WorkControl  extends IterativeStrategyAdapter  implements IterativeStrategy {

  private static final long serialVersionUID = 1L;

  private Step step;

  private double loadFactor;
  private double workValue;
  private double lambda;
  private int q = 1;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  
  protected LoadFactorChange loadFactorChange = new LoadFactorChange(false);

  /**
   * Constructor method.
   */
  public WorkControl() {
  }

  @Override
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(WorkControl.LOAD_FACTOR);
  }

  @Override
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = WorkControl.LOAD_FACTOR;
    return keys;
  }

  /**
   * Constructor.
   * @param loadFactor the displacement adopted to the Displacement Control Strategy
   */
  public WorkControl(double loadFactor) {
    this.loadFactor = loadFactor;
  }

  @Override
  public double getPredictor() throws Exception {
    if (q == 1) {
      this.workValue = this.loadFactor * this.loadFactor * this.step.getDxp().dot(this.step.getProportionalLoad());
    }

    lambda = Math.sqrt(Math.abs(this.workValue / this.step.getDxp().dot(this.step.getProportionalLoad())));
    lambda = this.getPivot(this.step.getCuu()) * lambda;
    q++;
    return lambda;
  }

  @Override
  public double getCorrector() throws Exception {
    lambda = -(this.step.getDxq().dot(this.step.getProportionalLoad()) / this.step.getDxp().dot(this.step.getProportionalLoad()));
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
   * Returns the pivot.
   * @param c the matrix
   * @return the pivot
   */
  private double getPivot(IMatrix c) {
    double min = c.getElement(0, 0);
    for (int i = 1; i < this.step.getAssembler().getSizeOfXu(); i++) {
      if (c.getElement(i, i) < min) {
        min = c.getElement(i, i);
      }
    }
    if (min < 0.0) {
      min = -1.0;
    } else {
      min = 1.0;
    }

    return min;
  }
  
  public LoadFactorChange getLoadFactorChange() {
    return loadFactorChange;
  }
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange) {
    this.loadFactorChange = loadFactorChange;
  }

}