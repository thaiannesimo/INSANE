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

package br.ufmg.dees.insane.solution;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Observer;

/**
 * A class representing a Linear Solver.
 */

public class InfluenceLine extends SteadyState implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Elements which will be load by moving load.
   **/
  private String[] loadingPath;

  private double increment;

  /**
   * Additional sections for incremental load analysis.
   */
  private HashMap<String, double[]> sectionsMap = new HashMap<String, double[]>();

  private ArrayList<String> elmKeys = new ArrayList<String>();
  private ArrayList<Double> section = new ArrayList<Double>();

  /**
   * Default constructor.
   */
  public InfluenceLine() {

  }

  /**
   * Sets increment.
   * @param a increment
   */
  public void setIncrement(double a) {
    this.increment = a;
  }

  /**
   * Returns Increment.
   * @return Increment
   */
  public double getIncrement() {
    return this.increment;
  }

  /**
   * Returns loading path.
   * @return loading path
   */
  public String[] getLoadingPath() {
    return loadingPath;
  }

  /**
   * Sets loading path.
   * @param loadingPath loading path.
   */
  public void setLoadingPath(String[] loadingPath) {
    this.loadingPath = loadingPath;
  }

  /**
   * Returns sections map.
   * @return sections map
   */
  public HashMap<String, double[]> getSectionsMap() {
    return sectionsMap;
  }

  /**
   * Sets sections map.
   * @param sectionsMap sections map
   */
  public void setSectionsMap(HashMap<String, double[]> sectionsMap) {
    this.sectionsMap = sectionsMap;
  }

  /**
   * Returns elements keys.
   * @return elements keys
   */
  public ArrayList<String> getElmKeys() {
    return elmKeys;
  }

  /**
   * Sets keys.
   * @param keys keys.
   */
  public void setKeys(ArrayList<String> keys) {
    this.elmKeys = keys;
  }

  /**
   * Returns section.
   * @return section
   */
  public ArrayList<Double> getSection() {
    return section;
  }

  /**
   * Sets section.
   * @param section section
   */
  public void setSection(ArrayList<Double> section) {
    this.section = section;
  }

}