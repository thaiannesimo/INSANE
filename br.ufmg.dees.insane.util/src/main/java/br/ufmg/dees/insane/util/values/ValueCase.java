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

package br.ufmg.dees.insane.util.values;

import java.io.Serializable;

import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

/**
 * A class representing a load case.
 * 
 * @author Roque Pitangueira, Flavio Fonseca
 * @since 2006, last modified October 2007
 */
public class ValueCase implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private Values loadings;
  private boolean isIncremental;
  private ScalarFunction function;

  /**
   * The constructor of this class.
   * 
   * @param label label.
   */
  public ValueCase(String label) {
    this.label = label;
  }

  /**
   * The constructor of this class.
   */
  public ValueCase() {

  }

  /**
   * getScalarFunction.
   * @return Returns the factor.
   */
  public ScalarFunction getScalarFunction() {
    return function;
  }

  /**
   * setScalarFunction.
   * @param function The function to set.
   */
  public void setScalarFunction(ScalarFunction function) {
    this.function = function;
  }

  /**
   * isIncremental.
   * @return Returns the isIncremental.
   */
  public boolean isIncremental() {
    return isIncremental;
  }

  /**
   * setIsIncremental.
   * @param isIncremental The isIncremental to set.
   */
  public void setIsIncremental(boolean isIncremental) {
    this.isIncremental = isIncremental;
  }

  /**
   * getLabel.
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * setLabel.
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the value of the scalar function in the time given.
   * 
   * @param time The time in which the function will be evaluated.
   * @return The value of the scalar function in the time given.
   */
  public double getValue(double time) {
    return function.getValue(time);
  }

  /**
   * Returns the loadings.
   * @return the loadings
   */
  public Values getLoading() {
    return loadings;
  }

  /**
   * Sets the loadings.
   * @param loadings the loadings to set
   */
  public void setLoading(Values loadings) {
    this.loadings = loadings;
  }

}
