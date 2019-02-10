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

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * Class representing a load combination.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since 2006
 */
public class LoadCombination implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private final ArrayList<LoadCase> loadCases = new ArrayList<LoadCase>();

  /**
   * This default constructor.
   */
  public LoadCombination() {

  }

  /**
   * This constructor.
   * 
   * @param label the load combination label
   */
  public LoadCombination(String label) {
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
   * Returns number of load cases.
   * @return number of load cases
   */
  public int getNumberOfLoadCases() {
    return (loadCases.size());
  }

  /**
   * Returns load cases list.
   * @return load cases list
   */
  public ArrayList<LoadCase> getLoadCasesList() {
    return (loadCases);
  }

  /**
   * Returns load case with specified label.
   * @param a LoadCase label
   * @return load case with specified label
   */
  public LoadCase getLoadCase(String a) {
    LoadCase lc;
    ListIterator<LoadCase> lcs = loadCases.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a)) {
        return (lc);
      }
    }
    return (null);
  }

  /**
   * Adds LoadCase.
   * @param lc LoadCase to add
   */
  public void add(LoadCase lc) {
    loadCases.add(lc);
  }

  /**
   * Removes LoadCase.
   * @param l LoadCase to remove
   */
  public void remove(LoadCase l) {
    LoadCase lc;
    ListIterator<LoadCase> lcs = loadCases.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(l.getLabel())) {
        loadCases.remove(lc);
      }
    }
  }
  
  /**Serialize load combination in to bytes.
   * @param dS DataOutputStream
   * @throws IOException Exception in IO
   */
  public void serialize(DataOutputStream dS) throws IOException {
    //Writing LoadCombination's Label
    dS.writeUTF(this.getLabel());
    
    //Writing LoadCombination's LoadCases
    dS.writeInt(this.getNumberOfLoadCases());
    for (LoadCase loadCase : this.getLoadCasesList()) {
      loadCase.serialize(dS);
    }
  }
  
  /**LoadCombination deserialization.
   * @param dS DataInputStream
   * @return a new LoadCombination
   * @throws IOException Exception in I/O
   */
  public static LoadCombination deserialize(DataInputStream dS) throws IOException {
    LoadCombination loadCombination = new LoadCombination();
    loadCombination.setLabel(dS.readUTF());
    int loadCaseSize = dS.readInt();
    for (int i = 0; i < loadCaseSize; i++) {
      loadCombination.add(LoadCase.deserialize(dS));
    }
    return loadCombination;
  }

}
