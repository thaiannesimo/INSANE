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

import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a load.
 * 
 * @author Debora Cordeiro, Roque Pitangueira, Phillipe Alves
 * @since 19/10/2009
 */
public class Values implements Serializable {

  private static final long serialVersionUID = 1L;

  private String id;

  private HashMap<String, DoublePointValues> nodalValues;
  private HashMap<String, ArrayList<DomainValue>> elementValues;
  private HashMap<String, DoublePointValues> preStrains;
  private HashMap<String, DoublePointValues> initialEquivalentNodalValues;
  private HashMap<String, DoublePointValues> temperature;

  /**
   * The constructor.
   */
  public Values() {

  }

  /**
   * The constructor.
   * 
   * @param id the values name
   */
  public Values(String id) {
    this.id = id;
    this.nodalValues = new HashMap<String, DoublePointValues>();
    this.elementValues = new HashMap<String, ArrayList<DomainValue>>();
    this.preStrains = new HashMap<String, DoublePointValues>();
    this.initialEquivalentNodalValues = new HashMap<String, DoublePointValues>();
    this.temperature = new HashMap<String, DoublePointValues>();
  }

  /**
   * Returns the temperature.
   * @return the temperature
   */
  public HashMap<String, DoublePointValues> getTemperature() {
    return temperature;
  }

  /**
   * Sets the temperature.
   * @param temperature the temperature to set
   */
  public void setTemperature(HashMap<String, DoublePointValues> temperature) {
    this.temperature = temperature;
  }

  /**
   * The constructor.
   * 
   * @param id the values name
   * @param nodalLoads the nodal values
   * @param elementLoads the elements values
   */
  public Values(String id, HashMap<String, DoublePointValues> nodalLoads,
      HashMap<String, ArrayList<DomainValue>> elementLoads) {
    this.id = id;
    this.nodalValues = nodalLoads;
    this.elementValues = elementLoads;
  }

  /**
   * getDomainLoad.
   * @param edgeLabel label
   * @param valueLabel label.
   * @return domain value.
   */
  public DomainValue getDomainLoad(String edgeLabel, String valueLabel) {
    ArrayList<DomainValue> values = this.getElementLoads().get(edgeLabel);
    DomainValue domainLoad = null;

    for (int i = 0; i < values.size(); i++) {
      if (values.get(i).getId().equals(valueLabel)) {
        domainLoad = values.get(i);
      }
    }

    return domainLoad;
  }

  /**
   * Returns the nodalLoads.
   * @return the nodalLoads
   */
  public HashMap<String, DoublePointValues> getNodalLoads() {
    return nodalValues;
  }

  /**
   * Sets the nodalLoads.
   * @param nodalLoads the nodalLoads to set
   */
  public void setNodalLoads(HashMap<String, DoublePointValues> nodalLoads) {
    this.nodalValues = nodalLoads;
  }

  /**
   * Returns the elementLoads.
   * @return the elementLoads
   */
  public HashMap<String, ArrayList<DomainValue>> getElementLoads() {
    return elementValues;
  }

  /**
   * Sets the elementLoads. 
   * @param elementLoads the elementLoads to set
   */
  public void setElementLoads(HashMap<String, ArrayList<DomainValue>> elementLoads) {
    this.elementValues = elementLoads;
  }

  /**
   * Returns the id.
   * @return the id
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns the initialEquivalentNodalLoads.
   * @return the initialEquivalentNodalLoads
   */
  public HashMap<String, DoublePointValues> getInitialEquivalentNodalLoads() {
    return initialEquivalentNodalValues;
  }

  /**
   * Sets the initialEquivalentNodalLoads.
   * @param initialEquivalentNodalLoads the initialEquivalentNodalLoads to set
   */
  public void setInitialEquivalentNodalLoads(HashMap<String, DoublePointValues> initialEquivalentNodalLoads) {
    this.initialEquivalentNodalValues = initialEquivalentNodalLoads;
  }

  /**
   * Returns the preStrains.
   * @return the preStrains
   */
  public HashMap<String, DoublePointValues> getPreStrains() {
    return preStrains;
  }

  /**
   * Sets the preStrains.
   * @param preStrains the preStrains to set
   */
  public void setPreStrains(HashMap<String, DoublePointValues> preStrains) {
    this.preStrains = preStrains;
  }

}
