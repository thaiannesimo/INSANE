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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a set of loadings.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since 2006, last modified October 2007
 */
public class FEMLoading implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private HashMap<Node, PointValues> nodalLoads;
  private ArrayList<InitialEquivalentNodalLoad> iniEqNodalLoads;
  private HashMap<Element, ArrayList<PointLoad>> elmPointLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmLineLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmAreaLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmVolumeLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmLineIniIntVarLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmAreaIniIntVarLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmVolumeIniIntVarLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmLineTempVarLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmAreaTempVarLoads;
  private HashMap<Element, ArrayList<ElementLoad>> elmVolumeTempVarLoads;
  private HashMap<Element, DoublePointValues> elmThermalLoad;

  /**
   * Constructor method.
   */
  public FEMLoading() {
    this.nodalLoads = new HashMap<Node, PointValues>(2);
    this.iniEqNodalLoads = new ArrayList<InitialEquivalentNodalLoad>(2);
    this.elmPointLoads = new HashMap<Element, ArrayList<PointLoad>>(2);
    this.elmLineLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmAreaLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmVolumeLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmLineIniIntVarLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmAreaIniIntVarLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmVolumeIniIntVarLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmLineTempVarLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmAreaTempVarLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmVolumeTempVarLoads = new HashMap<Element, ArrayList<ElementLoad>>(2);
    this.elmThermalLoad = new HashMap<Element, DoublePointValues>(2);
  }

  /**
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns The nodalValues.
   */
  public HashMap<Node, PointValues> getNodalValues() {
    return this.nodalLoads;
  }

  /**
   * The method set the field nodalValues from the parameter nodalValues.
   * 
   * @param nodalValues The nodalValues to set.
   */
  public void setNodalValues(HashMap<Node, PointValues> nodalValues) {
    this.nodalLoads = nodalValues;
  }

  /**
   * Returns the node point values.
   * 
   * @param key A node.
   * @return The node point values.
   */
  public PointValues getNodalValues(Node key) {
    return nodalLoads.get(key);
  }

  /**
   * Returns true if the nodalValues has the node as key.
   * 
   * @param key A node.
   * @return True if the map has the node as key.
   */
  public boolean nodalValuesContainsKey(Node key) {
    return nodalLoads.containsKey(key);
  }

  /**
   * Sets a point value at a key of nodalValues.
   * 
   * @param key A node.
   * @param pv The node point values to set.
   */
  public void setNodalValues(Node key, PointValues pv) {
    this.nodalLoads.put(key, pv);
  }

  /**
   * The method returns the iniEqNodalLoads.
   * 
   * @return Returns The iniEqNodalLoads.
   */
  public ArrayList<InitialEquivalentNodalLoad> getIniEqNodalLoad() {
    return this.iniEqNodalLoads;
  }

  /**
   * The method set the field iniEqNodalLoads from the parameter
   * iniEqNodalLoads.
   * 
   * @param iniEqNodalLoads The iniEqNodalLoads to set.
   */
  public void setIniEqNodalLoad(ArrayList<InitialEquivalentNodalLoad> iniEqNodalLoads) {
    this.iniEqNodalLoads = iniEqNodalLoads;
  }

  /**
   * Adds an initial equivalent nodal load to list.
   * 
   * @param pv The Initial Equivalent Nodal Load to set.
   */
  public void addInitialEquivalentNodalLoad(InitialEquivalentNodalLoad pv) {
    this.iniEqNodalLoads.add(pv);
  }

  /**
   * The method returns the elmPointLoads.
   * 
   * @return Returns the elmPointLoads.
   */
  public HashMap<Element, ArrayList<PointLoad>> getElmPointLoads() {
    return this.elmPointLoads;
  }

  /**
   * The method set the field elmPointLoads from the parameter elmPointLoads.
   * 
   * @param elmPointLoads The elmPointLoads to set.
   */
  public void setElmPointLoads(HashMap<Element, ArrayList<PointLoad>> elmPointLoads) {
    this.elmPointLoads = elmPointLoads;
  }

  /**
   * Returns the element point loads list.
   * 
   * @param key An element.
   * @return The corresponding point loads list.
   */
  public ArrayList<PointLoad> getElmPointLoad(Element key) {
    return elmPointLoads.get(key);
  }

  /**
   * Returns true if the elmPointLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmPointLoadContainsKey(Element key) {
    return elmPointLoads.containsKey(key);
  }

  /**
   * Sets an ArrayList of PointLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of PointLoad to set.
   */
  public void setElmPointLoad(Element key, ArrayList<PointLoad> obj) {
    this.elmPointLoads.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addPointLoad(Element key, PointLoad value) {
    ArrayList<PointLoad> list;
    if (elmPointLoads.containsKey(key)) {
      list = elmPointLoads.get(key);
    } else {
      list = new ArrayList<PointLoad>();
    }
    list.add(value);
    elmPointLoads.put(key, list);
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmLineLoads() {
    return this.elmLineLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmAreaLoads() {
    return this.elmAreaLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmVolumeLoads() {
    return this.elmVolumeLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmLineIniIntVarLoads() {
    return this.elmLineIniIntVarLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmAreaIniIntVarLoads() {
    return this.elmAreaIniIntVarLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmVolumeIniIntVarLoads() {
    return this.elmVolumeIniIntVarLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmLineTempVarLoads() {
    return this.elmLineTempVarLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmAreaTempVarLoads() {
    return this.elmAreaTempVarLoads;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementLoad>> getElmVolumeTempVarLoads() {
    return this.elmVolumeTempVarLoads;
  }

  /**
   * The method set the field elmLineLoads from the parameter elmLineLoads.
   * 
   * @param elmLineLoads The elmLineLoads to set.
   */
  public void setElmLineLoads(HashMap<Element, ArrayList<ElementLoad>> elmLineLoads) {
    this.elmLineLoads = elmLineLoads;
  }

  /**
   * Returns the element line loads list.
   * 
   * @param key An element.
   * @return The corresponding line loads list.
   */
  public ArrayList<ElementLoad> getElmLineLoad(Element key) {
    return elmLineLoads.get(key);
  }

  /**
   * Returns true if the elmLineLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmLineLoadContainsKey(Element key) {
    return elmLineLoads.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setElmLineLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmLineLoads.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addLineLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmLineLoads.containsKey(key)) {
      list = elmLineLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmLineLoads.put(key, list);
  }

  /**
   * The method set the field elmAreaLoads from the parameter elmLineLoads.
   * 
   * @param elmAreaLoads The elmAreaLoads to set.
   */
  public void setElmAreaLoads(HashMap<Element, ArrayList<ElementLoad>> elmAreaLoads) {
    this.elmAreaLoads = elmAreaLoads;
  }

  /**
   * Returns the element Area loads list.
   * 
   * @param key An element.
   * @return The corresponding Area loads list.
   */
  public ArrayList<ElementLoad> getElmAreaLoad(Element key) {
    return elmAreaLoads.get(key);
  }

  /**
   * Returns true if the elmAreaLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmAreaLoadContainsKey(Element key) {
    return elmAreaLoads.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setElmAreaLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmAreaLoads.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addAreaLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmAreaLoads.containsKey(key)) {
      list = elmAreaLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmAreaLoads.put(key, list);
  }

  /**
   * The method set the field elmVolumeLoads from the parameter elmVolumeLoads.
   * 
   * @param elmVolumeLoads The elmVolumeLoads to set.
   */
  public void setElmVolumeLoads(HashMap<Element, ArrayList<ElementLoad>> elmVolumeLoads) {
    this.elmVolumeLoads = elmVolumeLoads;
  }

  /**
   * Returns the element Volume loads list.
   * 
   * @param key An element.
   * @return The corresponding Volume loads list.
   */
  public ArrayList<ElementLoad> getElmVolumeLoad(Element key) {
    return elmVolumeLoads.get(key);
  }

  /**
   * Returns true if the elmVolumeLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmVolumeLoadContainsKey(Element key) {
    return elmVolumeLoads.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setElmVolumeLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmVolumeLoads.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addVolumeLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmVolumeLoads.containsKey(key)) {
      list = elmVolumeLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmVolumeLoads.put(key, list);
  }

  /**
   * The method set the field elmIniIntVarLoads from the parameter
   * elmIniIntVarLoads.
   * 
   * @param elmIniIntVarLoads The elmIniIntVarLoads to set.
   */
  public void setElmLineIniIntVarLoads(HashMap<Element, ArrayList<ElementLoad>> elmLineIniIntVarLoads) {
    this.elmLineIniIntVarLoads = elmLineIniIntVarLoads;
  }

  /**
   * The method set the field elmIniIntVarLoads from the parameter
   * elmIniIntVarLoads.
   * 
   * @param elmIniIntVarLoads The elmIniIntVarLoads to set.
   */
  public void setElmAreaIniIntVarLoads(HashMap<Element, ArrayList<ElementLoad>> elmAreaIniIntVarLoads) {
    this.elmAreaIniIntVarLoads = elmAreaIniIntVarLoads;
  }

  /**
   * The method set the field elmIniIntVarLoads from the parameter
   * elmIniIntVarLoads.
   * 
   * @param elmIniIntVarLoads The elmIniIntVarLoads to set.
   */
  public void setElmVolumeIniIntVarLoads(HashMap<Element, ArrayList<ElementLoad>> elmVolumeIniIntVarLoads) {
    this.elmVolumeIniIntVarLoads = elmVolumeIniIntVarLoads;
  }

  /**
   * Returns the element Initial Internal Variable loads list.
   * 
   * @param key An element.
   * @return The corresponding Volume loads list.
   */
  public ArrayList<ElementLoad> getElmLineIniIntVarLoads(Element key) {
    return elmLineIniIntVarLoads.get(key);
  }

  /**
   * Returns the element Initial Internal Variable loads list.
   * 
   * @param key An element.
   * @return The corresponding Volume loads list.
   */
  public ArrayList<ElementLoad> getElmAreaIniIntVarLoads(Element key) {
    return elmAreaIniIntVarLoads.get(key);
  }

  /**
   * Returns the element Initial Internal Variable loads list.
   * 
   * @param key An element.
   * @return The corresponding Volume loads list.
   */
  public ArrayList<ElementLoad> getElmVolumeIniIntVarLoads(Element key) {
    return elmVolumeIniIntVarLoads.get(key);
  }

  /**
   * Returns true if the elmIniIntVarLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmLineIniIntVarLoadsContainsKey(Element key) {
    return elmLineIniIntVarLoads.containsKey(key);
  }

  /**
   * Returns true if the elmIniIntVarLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmAreaIniIntVarLoadsContainsKey(Element key) {
    return elmAreaIniIntVarLoads.containsKey(key);
  }

  /**
   * Returns true if the elmIniIntVarLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmVolumeIniIntVarLoadsContainsKey(Element key) {
    return elmVolumeIniIntVarLoads.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setLineIniIntVarLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmLineIniIntVarLoads.put(key, obj);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setAreaIniIntVarLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmAreaIniIntVarLoads.put(key, obj);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setVolumeIniIntVarLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmVolumeIniIntVarLoads.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addLineIniIntVarLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmLineIniIntVarLoads.containsKey(key)) {
      list = elmLineIniIntVarLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmLineIniIntVarLoads.put(key, list);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addAreaIniIntVarLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmAreaIniIntVarLoads.containsKey(key)) {
      list = elmAreaIniIntVarLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmAreaIniIntVarLoads.put(key, list);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addVolumeIniIntVarLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmVolumeIniIntVarLoads.containsKey(key)) {
      list = elmVolumeIniIntVarLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmVolumeIniIntVarLoads.put(key, list);
  }

  /**
   * The method set the field elmElmTempVarLoads from the parameter
   * elmElmTempVarLoads.
   * 
   * @param elmIniIntVarLoads The elmIniIntVarLoads to set.
   */
  public void setLineElmTempVarLoads(HashMap<Element, ArrayList<ElementLoad>> elmLineIniIntVarLoads) {
    this.elmLineTempVarLoads = elmLineIniIntVarLoads;
  }

  /**
   * The method set the field elmElmTempVarLoads from the parameter
   * elmElmTempVarLoads.
   * 
   * @param elmIniIntVarLoads The elmIniIntVarLoads to set.
   */
  public void setAreaElmTempVarLoads(HashMap<Element, ArrayList<ElementLoad>> elmAreaIniIntVarLoads) {
    this.elmAreaTempVarLoads = elmAreaIniIntVarLoads;
  }

  /**
   * The method set the field elmElmTempVarLoads from the parameter
   * elmElmTempVarLoads.
   * 
   * @param elmIniIntVarLoads The elmIniIntVarLoads to set.
   */
  public void setVolumeElmTempVarLoads(HashMap<Element, ArrayList<ElementLoad>> elmVolumeIniIntVarLoads) {
    this.elmVolumeTempVarLoads = elmVolumeIniIntVarLoads;
  }

  /**
   * Returns the element Temperature Variation loads list.
   * 
   * @param key An element.
   * @return The corresponding Temperature Variation loads list.
   */
  public ArrayList<ElementLoad> getElmLineTempVarLoads(Element key) {
    return elmLineTempVarLoads.get(key);
  }

  /**
   * Returns the element Temperature Variation loads list.
   * 
   * @param key An element.
   * @return The corresponding Temperature Variation loads list.
   */
  public ArrayList<ElementLoad> getElmAreaTempVarLoads(Element key) {
    return elmAreaTempVarLoads.get(key);
  }

  /**
   * Returns the element Temperature Variation loads list.
   * 
   * @param key An element.
   * @return The corresponding Temperature Variation loads list.
   */
  public ArrayList<ElementLoad> getElmVolumeTempVarLoads(Element key) {
    return elmVolumeTempVarLoads.get(key);
  }

  /**
   * Returns true if the elmTempVarLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmLineTempVarLoadsContainsKey(Element key) {
    return elmLineTempVarLoads.containsKey(key);
  }

  /**
   * Returns true if the elmTempVarLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmAreaTempVarLoadsContainsKey(Element key) {
    return elmAreaTempVarLoads.containsKey(key);
  }

  /**
   * Returns true if the elmTempVarLoads has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmVolumeTempVarLoadsContainsKey(Element key) {
    return elmVolumeTempVarLoads.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setLineTempVarLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmLineTempVarLoads.put(key, obj);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setAreaTempVarLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmAreaTempVarLoads.put(key, obj);
  }

  /**
   * Sets an ArrayList of ElementLoad at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementLoad to set.
   */
  public void setVolumeTempVarLoad(Element key, ArrayList<ElementLoad> obj) {
    this.elmVolumeTempVarLoads.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addLineTempVarLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmLineTempVarLoads.containsKey(key)) {
      list = elmLineTempVarLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmLineTempVarLoads.put(key, list);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addAreaTempVarLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmAreaTempVarLoads.containsKey(key)) {
      list = elmAreaTempVarLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmAreaTempVarLoads.put(key, list);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addVolumeTempVarLoad(Element key, ElementLoad value) {
    ArrayList<ElementLoad> list;
    if (elmVolumeTempVarLoads.containsKey(key)) {
      list = elmVolumeTempVarLoads.get(key);
    } else {
      list = new ArrayList<ElementLoad>();
    }
    list.add(value);
    elmVolumeTempVarLoads.put(key, list);
  }

  /**
   * The method returns the elmThermalLoad.
   * 
   * @return Returns the elmThermalLoad.
   */
  public HashMap<Element, DoublePointValues> getThermalLoads() {
    return this.elmThermalLoad;
  }

  /**
   * The method set the field elmThermalLoad from the parameter elmThermalLoad.
   * 
   * @param elmThermalLoad The elmThermalLoad to set.
   */
  public void setElmThermalLoad(HashMap<Element, DoublePointValues> elmThermalLoad) {
    this.elmThermalLoad = elmThermalLoad;
  }

  /**
   * Returns the element thermal load.
   * 
   * @param key An element.
   * @return The corresponding line loads list.
   */
  public DoublePointValues getElmThermalLoad(Element key) {
    return elmThermalLoad.get(key);
  }

  /**
   * Returns true if the elmThermalLoad has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmThermalLoadContainsKey(Element key) {
    return elmThermalLoad.containsKey(key);
  }

  /**
   * Sets an DoublePointValues at a key of elmThermalLoad.
   * 
   * @param key An element.
   * @param obj The DoublePointValues to set.
   */
  public void setElmThermalLoad(Element key, DoublePointValues obj) {
    this.elmThermalLoad.put(key, obj);
  }

}
