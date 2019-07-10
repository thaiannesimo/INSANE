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

package br.ufmg.dees.insane.util.loads;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class representing a load.
 * 
 * @author Debora Cordeiro, Roque Pitangueira
 * @since 19/10/2009
 */
public class Loading implements Serializable {

  private static final long serialVersionUID = 1L;

  private String id;

  private HashMap<String, DoublePointValues> nodalLoads;
  private HashMap<String, ArrayList<DomainLoad>> elementLoads;
  private HashMap<String, DoublePointValues> preStrains;
  private HashMap<String, DoublePointValues> initialEquivalentNodalLoads;
  private HashMap<String, DoublePointValues> temperature;

  /**
   * The constructor.
   */
  public Loading() {

  }

  /**
   * The constructor.
   * 
   * @param id the loading name
   */
  public Loading(String id) {
    this.id = id;
    this.nodalLoads = new HashMap<String, DoublePointValues>();
    this.elementLoads = new HashMap<String, ArrayList<DomainLoad>>();
    this.preStrains = new HashMap<String, DoublePointValues>();
    this.initialEquivalentNodalLoads = new HashMap<String, DoublePointValues>();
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
   * Sets temperature.
   * @param temperature the temperature to set
   */
  public void setTemperature(HashMap<String, DoublePointValues> temperature) {
    this.temperature = temperature;
  }

  /**
   * The constructor.
   * 
   * @param id the loading name
   * @param nodalLoads the nodal loads
   * @param elementLoads the elements loads
   */
  public Loading(String id, HashMap<String, DoublePointValues> nodalLoads,
      HashMap<String, ArrayList<DomainLoad>> elementLoads) {
    this.id = id;
    this.nodalLoads = nodalLoads;
    this.elementLoads = elementLoads;
  }

  /**
   * getDomainLoad.
   * @param edgeLabel label
   * @param loadLabel label.
   * @return domain load.
   */
  public DomainLoad getDomainLoad(String edgeLabel, String loadLabel) {
    ArrayList<DomainLoad> loads = this.getElementLoads().get(edgeLabel);
    DomainLoad domainLoad = null;

    for (int i = 0; i < loads.size(); i++) {
      if (loads.get(i).getId().equals(loadLabel)) {
        domainLoad = loads.get(i);
      }
    }

    return domainLoad;
  }

  /**
   * Returns the nodalLoads.
   * @return the nodalLoads
   */
  public HashMap<String, DoublePointValues> getNodalLoads() {
    return nodalLoads;
  }

  /**
   * Sets NodalLoads.
   * @param nodalLoads the nodalLoads to set
   */
  public void setNodalLoads(HashMap<String, DoublePointValues> nodalLoads) {
    this.nodalLoads = nodalLoads;
  }

  /**
   * Returns the elementLoads.
   * @return the elementLoads
   */
  public HashMap<String, ArrayList<DomainLoad>> getElementLoads() {
    return elementLoads;
  }

  /**
   * Sets ElementLoads.
   * @param elementLoads the elementLoads to set
   */
  public void setElementLoads(HashMap<String, ArrayList<DomainLoad>> elementLoads) {
    this.elementLoads = elementLoads;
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
    return initialEquivalentNodalLoads;
  }

  /**
   * Sets the initialEquivalentNodalLoads.
   * @param initialEquivalentNodalLoads the initialEquivalentNodalLoads to set
   */
  public void setInitialEquivalentNodalLoads(HashMap<String, DoublePointValues> initialEquivalentNodalLoads) {
    this.initialEquivalentNodalLoads = initialEquivalentNodalLoads;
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
