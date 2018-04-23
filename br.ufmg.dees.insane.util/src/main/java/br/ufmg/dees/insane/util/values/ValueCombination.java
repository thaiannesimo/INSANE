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
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * Class representing a load combination.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since 2006
 */
public class ValueCombination implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private final ArrayList<ValueCase> valueCases = new ArrayList<ValueCase>();

  /**
   * This default constructor.
   */
  public ValueCombination() {

  }

  /**
   * This constructor.
   * 
   * @param label the value combination label
   */
  public ValueCombination(String label) {
    this.label = label;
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
   * Returns number of value cases.
   * @return number of value cases
   */
  public int getNumberOfValueCases() {
    return (valueCases.size());
  }

  /**
   * Returns value cases list.
   * @return value cases list
   */
  public ArrayList<ValueCase> getValueCasesList() {
    return (valueCases);
  }

  /**
   * Returns value case with specified label.
   * @param a ValueCase label
   * @return value case with specified label
   */
  public ValueCase getValueCase(String a) {
    ValueCase lc;
    ListIterator<ValueCase> lcs = valueCases.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a)) {
        return (lc);
      }
    }
    return (null);
  }

  /**
   * Adds ValueCase.
   * @param lc ValueCase to add
   */
  public void add(ValueCase lc) {
    valueCases.add(lc);
  }

  /**
   * Removes ValueCase.
   * @param l ValueCase to remove
   */
  public void remove(ValueCase l) {
    ValueCase lc;
    ListIterator<ValueCase> lcs = valueCases.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(l.getLabel())) {
        valueCases.remove(lc);
      }
    }
  }

}
