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

package br.ufmg.dees.insane.model.physicalmodel;

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteValues;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

/**
 * A class representing a generic physical model, composed by 
 * a geometry and a set of attributes.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PhysicalModel {
  
  /**
   * The half-edge data structure representing the geometry 
   * of this physical model.
   */
  private HalfEdgeDataStructure domainTopology;
  
//  /**
//   * The half-edge data structure representing the geometry 
//   * of the boundary of this physical model.
//   */
//  private HalfEdgeDataStructure boundaryTopology;
  
  /**
   * The half-edge data structure representing the interfaces 
   * of this physical model.
   */
  private HalfEdgeDataStructure interfaces;
  
  /**
   * The list of loadings.
   */
  private final ArrayList<DiscreteValues> loadings = new ArrayList<DiscreteValues>();
  
  /**
   * The list of restraints.
   */
  private final  ArrayList<DiscreteValues> restraints = new ArrayList<DiscreteValues>();
  
  /** 
   * This Model's loadCombination list. 
   */
  private final ArrayList<LoadCombination> loadCombinations = new ArrayList<LoadCombination>();

  /**
   * This Model's scalarFunction list. 
   */
  private final ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();

  /**
   * Constructs an empty physical model.
   */
  public PhysicalModel() {
    
  }

  /**
   * Returns the half-edge data structure representing the 
   * geometry of this physical model.
   * @return the half-edge data structure representing the geometry of this physical model
   */
  public HalfEdgeDataStructure getDomainTopology() {
    return domainTopology;
  }

  /**
   * Set the half-edge data structure representing the geometry of this physical model
   * @param heds the half-edge data structure to set
   */
  public void setDomainTopology(HalfEdgeDataStructure heds) {
    this.domainTopology = heds;
  }

  /**
   * Returns the list of loadings.
   * @return the loadings
   */
  public ArrayList<DiscreteValues> getLoadings() {
    return loadings;
  }
  
  /**
   * Add a loading to the list
   * @param values the loading to add
   */
  public void addLoading(DiscreteValues values) {
    this.loadings.add(values);
  }

  /**
   * Returns the list of restraints.
   * @return the restraints
   */
  public ArrayList<DiscreteValues> getRestraints() {
    return restraints;
  }
  
  /**
   * Add a set of restraints.
   * @param values the restraints to add
   */
  public void addRestraints(DiscreteValues values) {
    this.restraints.add(values);
  }

  /**
   * Returns the list of load combinations.
   * @return the load combinations
   */
  public ArrayList<LoadCombination> getLoadCombinations() {
    return loadCombinations;
  }
  
  /**
   * Add a load combination to the list.
   * @param lc a load combination
   */
  public void addLoadCombination(LoadCombination lc) {
    this.loadCombinations.add(lc);
  }

  /**
   * Returns the list of scalar functions.
   * @return the scalar functions
   */
  public ArrayList<ScalarFunction> getScalarFunctions() {
    return scalarFunctions;
  }
  
  /**
   * Add a scalar function to the list.
   * @param sf a scalar function
   */
  public void addScalarFunction(ScalarFunction sf) {
    this.scalarFunctions.add(sf);
  }

}
