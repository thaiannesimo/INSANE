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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;

/**
 * A class representing an integration domain for a meshfree model. 
 * The main characteristic of a integration domain is to contain a set of integration 
 * points. A integration domain is composed by a list of integration cells, i.e., 
 * instances of the class IntegrationCell. Each integration point is associated to 
 * an integration cell. This list is necessary for MLPG and PIM integration domain, 
 * which, in general, are not as simple as the ones of the EFG method. 
 * Due to accuracy reasons, the integration domains of an MLPG model are further 
 * divided in sub-domains, each one containing its own integration points. 
 * In two-dimensional PIM models, each integration domain is composed by a set 
 * of segments which the numerical integration is performed on. Three-dimensional 
 * PIM integration domains are instead composed by a set of surfaces. 
 * The simplest approach is for EFG models, where each integration domain is composed 
 * by a single integration cell. 
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class IntegrationDomain implements Serializable {


  private static final long serialVersionUID = 1L;
  
  /**
   * The label of this integration domain.
   */
  private String label;
  
  /**
   * The values of this integration domain.
   */
  private HashMap<String, Object> values = new HashMap<String, Object>();
  
  /**
   * The list of integration cells of this integration domain.
   */
  private ArrayList<IntegrationCell> integrationCells = new ArrayList<IntegrationCell>();
  
  /**
   * Indicates if this integration domain is crossed by the 
   * boundary of the physical domain of the problem.
   */
  private boolean isCrossed;

  /**
   * The integration order of this integration domain. 
   * For  EFG models (or PIM based on global weak forms) it indicates the 
   * integration points in the cell. 
   * For MLPG models (or PIM based on local weak forms) it indicates the 
   * integration points inside each partition.
   * For PIM models based on weakened-weak forms it indicates the 
   * integration points on the sides of the polygonal domains 
   * or on the faces of the solid domains.
   */
  private int[] integrationOrder;
  
  /**
   * The string for the map values associated to the area of the 
   * integration cell.
   */
  public static final String SMOOTHING_AREA = "SMOOTHING_AREA";
  
  /**
   * The string for the map values associated to the volume of the 
   * integration cell.
   */
  public static final String SMOOTHING_VOLUME = "SMOOTHING_VOLUME";
  
  /**
   * Constructs an empty integration domain.
   */
  public IntegrationDomain() {
	  this.values = new HashMap<>();
  }
  
  /**
   * Constructs an integration domain and set 
   * its label.
   * @param id the label of the integration domain
   */
  public IntegrationDomain(String id) {
    this.label = id;
    this.values = new HashMap<>();
  }
  
  /**
   * Returns the label of this integration domain.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this integration domain.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**Returns the values of the integration domain.
   * @return the values
   */
  public HashMap<String, Object> getValues() {
    return values;
  }
  
  /**
   * Returns true if the attribute values contains 
   * the informed key.
   * @param key the key
   * @return true if values contains the informed key, false otherwise
   */
  public boolean valuesContainsKey(String key) {
    return this.values.containsKey(key);
  }

  /**
   * Set the values of this integration domain.
   * @param values the values to set
   */
  public void setValues(HashMap<String, Object> values) {
    this.values = values;
  }
  
  /**
   * Stores a value into the map.
   * @param key the key associated to the object to be stored
   * @param ob the object to be stored
   */
  public void setValue(String key, Object ob) {
    this.values.put(key, ob);
  }

  /**
   * Returns the list of integration cells of this integration domain.
   * @return the list of integration cells of this integration domain
   */
  public ArrayList<IntegrationCell> getIntegrationCells() {
    return integrationCells;
  }

  /**
   * Set the list of integrations cells of this integration domain.
   * @param integrationCells the integrationCells to set
   */
  public void setIntegrationCells(ArrayList<IntegrationCell> integrationCells) {
    this.integrationCells = integrationCells;
  }
  
  /**
   * Add an integration cell to the list of integration cells of this 
   * integration domain.
   * @param intCell the cell to be added to the list
   */
  public void addIntegrationCell(IntegrationCell intCell) {
    this.integrationCells.add(intCell);
  }
  
  /**
   * Inits the degenerations of this integration domain. This method 
   * creates the proper number of degeneration of each integration cells, 
   * then set their representations.
   */
  public void initDegenerations() {
    ListIterator<IntegrationCell> intCells = this.integrationCells.listIterator();
    IntegrationCell intCell;
    while (intCells.hasNext()) {
      intCell = intCells.next();
      //Creates the proper number of degenerations
      intCell.createDegenerations(this.integrationOrder);
      //Fill the values of each degeneration
      intCell.initDegenerations(this.integrationOrder);
    }
  }
  
  /**
   * Inits this integration domain. First it generates the 
   * degenerations and their representations; then, it calls 
   * the method init of each degeneration.
   */
  public void init() {
    
    //Generation of the degenerations and their representations
    this.initDegenerations();
    
//    System.out.println("" + this.label);
//    String aux = "";
//    for (int i = 0; i < this.integrationCells.size(); i++) {
//      aux = aux + this.integrationCells.get(i).getDegenerations().get(0).getMeshFreeValues().get(Degeneration.FACE_ID) + " ";
//    }
//    System.out.println("" + aux);
    
    /*
     * Loop over the integrations cells of this integrations domain 
     * and over their integrations points, in order to call the method 
     * init of each degeneration.
     */
    ListIterator<IntegrationCell> intCells = this.integrationCells.listIterator();
    IntegrationCell intCell;
    while (intCells.hasNext()) {
      intCell = intCells.next();
      ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
      Degeneration deg;
      while (degenerations.hasNext()) {
        deg = degenerations.next();
        deg.init();
      }
    }
  }
  
  /**
   * Assigns the initial state of this integration domain. (Still used????)
   */
  public void assignInitialState() {
    
    this.initDegenerations();
    ListIterator<IntegrationCell> intCells = this.getIntegrationCells().listIterator();
    while (intCells.hasNext()) {
      IntegrationCell intCell = intCells.next();
      ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = dgs.next();
        dg.init();
      }
    }
    
  }

  /**
   * Return the integration domain condition with respect 
   * to the boundary of the physical domain of the problem; true if the 
   * integration domain is crossed, false otherwise.
   * @return the isCrossed
   */
  public boolean isCrossed() {
    return isCrossed;
  }

  /**
   * Set the condition of this integration domain with respect 
   * to the boundary of the physical domain of the problem.
   * @param isCrossed the isCrossed to set
   */
  public void setCrossed(boolean isCrossed) {
    this.isCrossed = isCrossed;
  }

  /**
   * Set the integration order of this integration domain.
   * @return the integrationOrder
   */
  public int[] getIntegrationOrder() {
    return integrationOrder;
  }

  /**
   * Returns the integration order of this integration domain. 
   * @param integrationOrder the integrationOrder to set
   */
  public void setIntegrationOrder(int[] integrationOrder) {
    this.integrationOrder = integrationOrder;
  }

  /**
   * Update all the variable of this integration domain.
   */
  public void update() {
    
    ListIterator<IntegrationCell> intCells = this.getIntegrationCells().listIterator();
    while (intCells.hasNext()) {
      IntegrationCell intCell = intCells.next();
      intCell.update();
    }
    
  }

  /**
   * Tells the degeneration that the non-linear analysis iteration has ended. Then, the degeneration makes what it is
   * supposed to do (default: does nothing).<br>
   */
  public void setIterationEnd() {
    ListIterator<IntegrationCell> intCells = this.getIntegrationCells().listIterator();
    while (intCells.hasNext()) {
      IntegrationCell intCell = intCells.next();
      intCell.setIterationEnd();
    }
  }
  
  

}
