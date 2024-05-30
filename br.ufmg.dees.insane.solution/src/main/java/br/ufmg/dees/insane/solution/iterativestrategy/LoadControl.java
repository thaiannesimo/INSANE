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

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class defining a Load Control.
 * @author Jamile Fuina, Roque Pitangueira
 * @since March 2005
 */
public class LoadControl  extends IterativeStrategyAdapter implements IterativeStrategy, Serializable {

  private static final long serialVersionUID = 1L;

  private double loadFactor;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";
  
  protected LoadFactorChange loadFactorChange = new LoadFactorChange(false);

  /**
   * Constructor method.
   */
  public LoadControl() {
  }

  @Override
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(LoadControl.LOAD_FACTOR);
  }

  @Override
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = LoadControl.LOAD_FACTOR;
    return keys;
  }

  /**
   * Constructor.
   * @param loadFactor the load factor adopted to the Load Control Strategy
   */
  public LoadControl(double loadFactor) {
    this.loadFactor = loadFactor;
  }

  @Override
  public double getPredictor() {
    return loadFactor;
  }

  @Override
  public double getCorrector() {
    return 0.0;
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
    return loadFactor;
  }

  @Override
  public void setStep(Step sp) {
  }

  @Override
  public Step getStep() {
    return null;
  }
  
  public LoadFactorChange getLoadFactorChange() {
    return loadFactorChange;
  }
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange) {
    this.loadFactorChange = loadFactorChange;
  }
}