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

import br.ufmg.dees.insane.solution.step.OrthogonalResidueStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;

import java.util.HashMap;

/**
 * A class defining a Orthogonal Residue Control.
 * 
 * @author Jamile Fuina, Roque Pitangueira
 * @since July 2005
 */
public class OrthogonalResidueControl implements IterativeStrategy {

  private static final long serialVersionUID = 1L;
  private Step step;
  private double loadFactor;
  private double lambda;

  public static final String LOAD_FACTOR = "LOAD_FACTOR";

  /**
   * Constructor method.
   */
  public OrthogonalResidueControl() {
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#setIterativeStrategy(java.util.HashMap)
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map) {
    this.loadFactor = (Double) map.get(OrthogonalResidueControl.LOAD_FACTOR);
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy#getKeys()
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[1];
    keys[0] = OrthogonalResidueControl.LOAD_FACTOR;
    return keys;
  }

  /**
   * @param loadFactor the load factor adopted to the Orthogonal Residue Control
   *          Strategy
   */
  public OrthogonalResidueControl(double loadFactor) {
    this.loadFactor = loadFactor;
  }

  /** {@inheritDoc} */

  public double getPredictor() {
    lambda = this.loadFactor;
    return lambda;
  }

  /** {@inheritDoc} */

  public double getCorrector() {
    lambda = ((OrthogonalResidueStandardNewtonRaphson) this.step).getCsi()
        * ((OrthogonalResidueStandardNewtonRaphson) this.step).getDIncFactor();
    return lambda;
  }

  /** {@inheritDoc} */

  public double getLoadFactor() {
    return loadFactor;
  }

  /** {@inheritDoc} */

  public void setLoadFactor(double lf) {
    this.loadFactor = lf;
  }

  /** {@inheritDoc} */

  public double getLambda() {
    return lambda;
  }

  /** {@inheritDoc} */

  public void setStep(Step sp) {
    this.step = sp;
  }

  /** {@inheritDoc} */

  public Step getStep() {
    return step;
  }

}
