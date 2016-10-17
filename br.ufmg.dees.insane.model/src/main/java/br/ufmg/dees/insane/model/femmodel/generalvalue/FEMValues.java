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

package br.ufmg.dees.insane.model.femmodel.generalvalue;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a set of values.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 */
public class FEMValues implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private HashMap<Node, PointValues> nodalValues;
  private ArrayList<InitialEquivalentNodalValue> iniEqNodalValues;
  private HashMap<Element, ArrayList<PointValue>> elmPointValues;
  private HashMap<Element, ArrayList<ElementValue>> elmLineValues;
  private HashMap<Element, ArrayList<ElementValue>> elmAreaValues;
  private HashMap<Element, ArrayList<ElementValue>> elmVolumeValues;
  private HashMap<Element, DoublePointValues> elmThermalValue;

  private HashMap<String, ArrayList<ElementValue>> restLineValues;
  private HashMap<String, ArrayList<ElementValue>> restAreaValues;
  private HashMap<String, ArrayList<ElementValue>> restVolumeValues;

  /**
   * Constructor method.
   */
  public FEMValues() {
    this.nodalValues = new HashMap<Node, PointValues>(2);
    this.iniEqNodalValues = new ArrayList<InitialEquivalentNodalValue>(2);
    this.elmPointValues = new HashMap<Element, ArrayList<PointValue>>(2);
    this.elmLineValues = new HashMap<Element, ArrayList<ElementValue>>(2);
    this.elmAreaValues = new HashMap<Element, ArrayList<ElementValue>>(2);
    this.elmVolumeValues = new HashMap<Element, ArrayList<ElementValue>>(2);
    this.elmThermalValue = new HashMap<Element, DoublePointValues>(2);

    this.restLineValues = new HashMap<String, ArrayList<ElementValue>>(2);
    this.restAreaValues = new HashMap<String, ArrayList<ElementValue>>(2);
    this.restVolumeValues = new HashMap<String, ArrayList<ElementValue>>(2);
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
    return this.nodalValues;
  }

  /**
   * The method set the field nodalValues from the parameter nodalValues.
   * 
   * @param nodalValues The nodalValues to set.
   */
  public void setNodalValues(HashMap<Node, PointValues> nodalValues) {
    this.nodalValues = nodalValues;
  }

  /**
   * Returns the node point values.
   * 
   * @param key A node.
   * @return The node point values.
   */
  public PointValues getNodalValues(Node key) {
    return nodalValues.get(key);
  }

  /**
   * Returns true if the nodalValues has the node as key.
   * 
   * @param key A node.
   * @return True if the map has the node as key.
   */
  public boolean nodalValuesContainsKey(Node key) {
    return nodalValues.containsKey(key);
  }

  /**
   * Sets a point value at a key of nodalValues.
   * 
   * @param key A node.
   * @param pv The node point values to set.
   */
  public void setNodalValues(Node key, PointValues pv) {
    this.nodalValues.put(key, pv);
  }

  /**
   * The method returns the iniEqNodalValues.
   * 
   * @return Returns The iniEqNodalValues.
   */
  public ArrayList<InitialEquivalentNodalValue> getIniEqNodalValue() {
    return this.iniEqNodalValues;
  }

  /**
   * The method set the field iniEqNodalValues from the parameter
   * iniEqNodalValues.
   * 
   * @param iniEqNodalValues The iniEqNodalValues to set.
   */
  public void setIniEqNodalValue(ArrayList<InitialEquivalentNodalValue> iniEqNodalValues) {
    this.iniEqNodalValues = iniEqNodalValues;
  }

  /**
   * Adds an initial equivalent nodal load to list.
   * 
   * @param pv The Initial Equivalent Nodal Value to set.
   */
  public void addInitialEquivalentNodalValue(InitialEquivalentNodalValue pv) {
    this.iniEqNodalValues.add(pv);
  }

  /**
   * The method returns the elmPointValues.
   * 
   * @return Returns the elmPointValues.
   */
  public HashMap<Element, ArrayList<PointValue>> getElmPointValues() {
    return this.elmPointValues;
  }

  /**
   * The method set the field elmPointValues from the parameter elmPointValues.
   * 
   * @param elmPointValues The elmPointValues to set.
   */
  public void setElmPointValues(HashMap<Element, ArrayList<PointValue>> elmPointValues) {
    this.elmPointValues = elmPointValues;
  }

  /**
   * Returns the element point loads list.
   * 
   * @param key An element.
   * @return The corresponding point loads list.
   */
  public ArrayList<PointValue> getElmPointValue(Element key) {
    return elmPointValues.get(key);
  }

  /**
   * Returns true if the elmPointValues has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmPointValueContainsKey(Element key) {
    return elmPointValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of PointValue at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of PointValue to set.
   */
  public void setElmPointValue(Element key, ArrayList<PointValue> obj) {
    this.elmPointValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addPointValue(Element key, PointValue value) {
    ArrayList<PointValue> list;
    if (elmPointValues.containsKey(key)) {
      list = elmPointValues.get(key);
    } else {
      list = new ArrayList<PointValue>();
    }
    list.add(value);
    elmPointValues.put(key, list);
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementValue>> getElmLineValues() {
    return this.elmLineValues;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementValue>> getElmAreaValues() {
    return this.elmAreaValues;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<Element, ArrayList<ElementValue>> getElmVolumeValues() {
    return this.elmVolumeValues;
  }

  /**
   * The method set the field elmLineValues from the parameter elmLineValues.
   * 
   * @param elmLineValues The elmLineValues to set.
   */
  public void setElmLineValues(HashMap<Element, ArrayList<ElementValue>> elmLineValues) {
    this.elmLineValues = elmLineValues;
  }

  /**
   * Returns the element line loads list.
   * 
   * @param key An element.
   * @return The corresponding line loads list.
   */
  public ArrayList<ElementValue> getElmLineValue(Element key) {
    return elmLineValues.get(key);
  }

  /**
   * Returns true if the elmLineValues has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmLineValueContainsKey(Element key) {
    return elmLineValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementValue at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementValue to set.
   */
  public void setElmLineValue(Element key, ArrayList<ElementValue> obj) {
    this.elmLineValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addLineValue(Element key, ElementValue value) {
    ArrayList<ElementValue> list;
    if (elmLineValues.containsKey(key)) {
      list = elmLineValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(value);
    elmLineValues.put(key, list);
  }

  /**
   * The method set the field elmAreaValues from the parameter elmLineValues.
   * 
   * @param elmAreaValues The elmAreaValues to set.
   */
  public void setElmAreaValues(HashMap<Element, ArrayList<ElementValue>> elmAreaValues) {
    this.elmAreaValues = elmAreaValues;
  }

  /**
   * Returns the element Area loads list.
   * 
   * @param key An element.
   * @return The corresponding Area loads list.
   */
  public ArrayList<ElementValue> getElmAreaValue(Element key) {
    return elmAreaValues.get(key);
  }

  /**
   * Returns true if the elmAreaValues has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmAreaValueContainsKey(Element key) {
    return elmAreaValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementValue at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementValue to set.
   */
  public void setElmAreaValue(Element key, ArrayList<ElementValue> obj) {
    this.elmAreaValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addAreaValue(Element key, ElementValue value) {
    ArrayList<ElementValue> list;
    if (elmAreaValues.containsKey(key)) {
      list = elmAreaValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(value);
    elmAreaValues.put(key, list);
  }

  /**
   * The method set the field elmVolumeValues from the parameter
   * elmVolumeValues.
   * 
   * @param elmVolumeValues The elmVolumeValues to set.
   */
  public void setElmVolumeValues(HashMap<Element, ArrayList<ElementValue>> elmVolumeValues) {
    this.elmVolumeValues = elmVolumeValues;
  }

  /**
   * Returns the element Volume loads list.
   * 
   * @param key An element.
   * @return The corresponding Volume loads list.
   */
  public ArrayList<ElementValue> getElmVolumeValue(Element key) {
    return elmVolumeValues.get(key);
  }

  /**
   * Returns true if the elmVolumeValues has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmVolumeValueContainsKey(Element key) {
    return elmVolumeValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementValue at a key of elmValues.
   * 
   * @param key An element.
   * @param obj The ArrayList of ElementValue to set.
   */
  public void setElmVolumeValue(Element key, ArrayList<ElementValue> obj) {
    this.elmVolumeValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addVolumeValue(Element key, ElementValue value) {
    ArrayList<ElementValue> list;
    if (elmVolumeValues.containsKey(key)) {
      list = elmVolumeValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(value);
    elmVolumeValues.put(key, list);
  }

  /**
   * The method returns the elmThermalValue.
   * 
   * @return Returns the elmThermalValue.
   */
  public HashMap<Element, DoublePointValues> getThermalValues() {
    return this.elmThermalValue;
  }

  /**
   * The method set the field elmThermalValue from the parameter
   * elmThermalValue.
   * 
   * @param elmThermalValue The elmThermalValue to set.
   */
  public void setElmThermalValue(HashMap<Element, DoublePointValues> elmThermalValue) {
    this.elmThermalValue = elmThermalValue;
  }

  /**
   * Returns the element thermal load.
   * 
   * @param key An element.
   * @return The corresponding line loads list.
   */
  public DoublePointValues getElmThermalValue(Element key) {
    return elmThermalValue.get(key);
  }

  /**
   * Returns true if the elmThermalValue has the element as key.
   * 
   * @param key An element.
   * @return True if the map has the element as key.
   */
  public boolean elmThermalValueContainsKey(Element key) {
    return elmThermalValue.containsKey(key);
  }

  /**
   * Sets an DoublePointValues at a key of elmThermalValue.
   * 
   * @param key An element.
   * @param obj The DoublePointValues to set.
   */
  public void setElmThermalValue(Element key, DoublePointValues obj) {
    this.elmThermalValue.put(key, obj);
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<String, ArrayList<ElementValue>> getRestLineValues() {
    return this.restLineValues;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<String, ArrayList<ElementValue>> getRestAreaValues() {
    return this.restAreaValues;
  }

  /**
   * The method returns the nodalValues.
   * 
   * @return Returns the nodalValues.
   */
  public HashMap<String, ArrayList<ElementValue>> getRestVolumeValues() {
    return this.restVolumeValues;
  }

  /**
   * The method set the field restLineValues from the parameter restLineValues.
   * 
   * @param restLineValues The restLineValues to set.
   */
  public void setRestLineValues(HashMap<String, ArrayList<ElementValue>> restLineValues) {
    this.restLineValues = restLineValues;
  }

  /**
   * Returns the restraint line loads list.
   * 
   * @param key A String.
   * @return The corresponding line loads list.
   */
  public ArrayList<ElementValue> getRestLineValue(String key) {
    return restLineValues.get(key);
  }

  /**
   * Returns true if the restLineValues has the String as key.
   * 
   * @param key A String.
   * @return True if the map has the String as key.
   */
  public boolean restLineValueContainsKey(String key) {
    return restLineValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementValue at a key of restValues.
   * 
   * @param key A String.
   * @param obj The ArrayList of ElementValue to set.
   */
  public void setRestLineValue(String key, ArrayList<ElementValue> obj) {
    this.restLineValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addLineValue(String key, ElementValue value) {
    ArrayList<ElementValue> list;
    if (restLineValues.containsKey(key)) {
      list = restLineValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(value);
    restLineValues.put(key, list);
  }

  /**
   * The method set the field restAreaValues from the parameter restAreaValues.
   * 
   * @param restAreaValues The restAreaValues to set.
   */
  public void setRestAreaValues(HashMap<String, ArrayList<ElementValue>> restAreaValues) {
    this.restAreaValues = restAreaValues;
  }

  /**
   * Returns the restraint Area loads list.
   * 
   * @param key A String.
   * @return The corresponding Area loads list.
   */
  public ArrayList<ElementValue> getRestAreaValue(String key) {
    return restAreaValues.get(key);
  }

  /**
   * Returns true if the restAreaValues has the String as key.
   * 
   * @param key A String.
   * @return True if the map has the String as key.
   */
  public boolean restAreaValueContainsKey(String key) {
    return restAreaValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementValue at a key of restValues.
   * 
   * @param key A String.
   * @param obj The ArrayList of ElementValue to set.
   */
  public void setRestAreaValue(String key, ArrayList<ElementValue> obj) {
    this.restAreaValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addAreaValue(String key, ElementValue value) {
    ArrayList<ElementValue> list;
    if (restAreaValues.containsKey(key)) {
      list = restAreaValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(value);
    restAreaValues.put(key, list);
  }

  /**
   * The method set the field restVolumeValues from the parameter
   * restVolumeValues.
   * 
   * @param restVolumeValues The restVolumeValues to set.
   */
  public void setRestVolumeValues(HashMap<String, ArrayList<ElementValue>> restVolumeValues) {
    this.restVolumeValues = restVolumeValues;
  }

  /**
   * Returns the restraint Volume loads list.
   * 
   * @param key A String.
   * @return The corresponding Volume loads list.
   */
  public ArrayList<ElementValue> getRestVolumeValue(String key) {
    return restVolumeValues.get(key);
  }

  /**
   * Returns true if the restVolumeValues has the String as key.
   * 
   * @param key A String.
   * @return True if the map has the String as key.
   */
  public boolean restVolumeValueContainsKey(String key) {
    return restVolumeValues.containsKey(key);
  }

  /**
   * Sets an ArrayList of ElementValue at a key of restValues.
   * 
   * @param key A String.
   * @param obj The ArrayList of ElementValue to set.
   */
  public void setRestVolumeValue(String key, ArrayList<ElementValue> obj) {
    this.restVolumeValues.put(key, obj);
  }

  /**
   * This method adds an object to an ArrayList stored in the HashMap
   * ElementValues.
   * 
   * @param key The key corresponding to the ArrayList in ElementValues.
   * @param value The object to be added to the ArrayList.
   */
  public void addVolumeValue(String key, ElementValue value) {
    ArrayList<ElementValue> list;
    if (restVolumeValues.containsKey(key)) {
      list = restVolumeValues.get(key);
    } else {
      list = new ArrayList<ElementValue>();
    }
    list.add(value);
    restVolumeValues.put(key, list);
  }

}
