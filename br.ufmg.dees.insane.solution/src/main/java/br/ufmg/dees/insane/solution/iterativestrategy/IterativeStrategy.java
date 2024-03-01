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
import br.ufmg.dees.insane.solution.step.ToleranceControl;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class defining a iterative strategy.
 * @author Jamile Fuina, Roque Pitangueira
 * @since March 2005
 */
public interface IterativeStrategy extends Serializable {

  /**
   * Returns the first iteractive load factor.
   * @return the first iteractive load factor
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when run by web Service - substitution of system.exit)
   */
  public abstract double getPredictor() throws Exception;

  /**
   * Returns the current iteractive load factor.
   * @return the current iteractive load factor
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when run by web Service - substitution of system.exit)
   */
  public abstract double getCorrector() throws Exception;

  /**
   * Returns initial Load Factor.
   * @return initial Load Factor
   */
  public abstract double getLoadFactor();

  /**
   * Sets initial Load Factor.
   * @param lf the first load factor
   */
  public abstract void setLoadFactor(double lf);

  /**
   * Returns Load Factor.
   * @return Load Factor
   */
  public abstract double getLambda();

  /**
   * Sets the current step.
   * @param sp the current step
   */
  public abstract void setStep(Step sp);

  /**
   * Returns the current step.
   * @return the current step
   */
  public abstract Step getStep();

  /**
   * Initializes an iterative strategy from a map.
   * @param map map
   */
  public void setIterativeStrategy(HashMap<String, Object> map);

  /**
   * Returns keys.
   * @return keys
   */
  public String[] getKeys();
  
  public LoadFactorChange getLoadFactorChange();
  
  public void setLoadFactorChange(LoadFactorChange loadFactorChange);

}