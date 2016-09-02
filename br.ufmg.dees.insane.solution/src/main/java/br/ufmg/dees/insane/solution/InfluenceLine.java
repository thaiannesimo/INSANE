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
 * 
 * @author
 * @since
 */

public class InfluenceLine extends SteadyState implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  /** Barras que serao percorridas pela carga movel. */
  private String[] loadingPath;

  private double increment;

  /**
   * Secoes adicionais para o calculo da carga incrementalem que se deseja obter
   * a linha de influencia.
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
   * @param a increment.
   */
  public void setIncrement(double a) {
    this.increment = a;
  }

  /**
   * @return Increment.
   */
  public double getIncrement() {
    return this.increment;
  }

  /**
   * @return loading path.
   */
  public String[] getLoadingPath() {
    return loadingPath;
  }

  /**
   * @param loadingPath loading path.
   */
  public void setLoadingPath(String[] loadingPath) {
    this.loadingPath = loadingPath;
  }

  /**
   * @return sections map.
   */
  public HashMap<String, double[]> getSectionsMap() {
    return sectionsMap;
  }

  /**
   * @param sectionsMap sections map.
   */
  public void setSectionsMap(HashMap<String, double[]> sectionsMap) {
    this.sectionsMap = sectionsMap;
  }

  /**
   * @return elements keys.
   */
  public ArrayList<String> getElmKeys() {
    return elmKeys;
  }

  /**
   * @param keys keys.
   */
  public void setKeys(ArrayList<String> keys) {
    this.elmKeys = keys;
  }

  /**
   * @return section.
   */
  public ArrayList<Double> getSection() {
    return section;
  }

  /**
   * @param section section.
   */
  public void setSection(ArrayList<Double> section) {
    this.section = section;
  }

}