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

package br.ufmg.dees.insane.parser.transcriptor.modeldata;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * A class that represents the model's GFEM crack information to be used when importing VTK files.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2017
 */
public class CrackTranscription {
  
  private boolean withCrackPropagation;
  private boolean onlyOneCrack;
  private List<Integer> crackTipVerticesLabels;

  /**
  * The constructor of this class.
  */
  public CrackTranscription() {
    // TODO Auto-generated constructor stub
    this.crackTipVerticesLabels = new ArrayList<Integer>();
  }

  /**
   * Returns the withCrackPropagation.
   * @return the withCrackPropagation
   */
  public boolean isWithCrackPropagation() {
    return withCrackPropagation;
  }

  /**
   * Sets the withCrackPropagation.
   * @param withCrackPropagation the withCrackPropagation to set
   */
  public void setWithCrackPropagation(boolean withCrackPropagation) {
    this.withCrackPropagation = withCrackPropagation;
  }

  /**
   * Returns the onlyOneCrack.
   * @return the onlyOneCrack
   */
  public boolean isOnlyOneCrack() {
    return onlyOneCrack;
  }

  /**
   * Sets the onlyOneCrack.
   * @param onlyOneCrack the onlyOneCrack to set
   */
  public void setOnlyOneCrack(boolean onlyOneCrack) {
    this.onlyOneCrack = onlyOneCrack;
  }

  /**
   * Returns the labels of vertices that belongs to the tip of the crack (a discontinuous surface in 3D).
   * @return The labels of vertices that belongs to the tip of the crack.
   */
  public List<Integer> getCrackTipVerticesLabels() {
    return crackTipVerticesLabels;
  }

  /**
   * Sets the labels of vertices that belongs to the tip of the crack (a discontinuous surface in 3D).
   * @param crackTipVerticesLabels the crackTipVerticesLabels to set
   */
  public void setCrackTipVerticesLabels(List<Integer> crackTipVerticesLabels) {
    this.crackTipVerticesLabels = crackTipVerticesLabels;
  }
  
  /**
   * Adds the provided vertex label to the list of vertices that belongs to the tip of the crack (a discontinuous surface in 3D).
   * @param vtxLabel The provided vertex label to add.
   */
  public void addCrackTipVertexLabel(int vtxLabel) {
    this.crackTipVerticesLabels.add(vtxLabel);
  }
  
  /**
   * Returns the String containing the list of vertices that belongs to the tip of the crack.
   * @return The String containing the list of vertices that belongs to the tip of the crack.
   */
  public String printCrackTipVerticesLabels() {
    String s = "";
    ListIterator<Integer> verticesLabels = this.getCrackTipVerticesLabels().listIterator();
    while (verticesLabels.hasNext()) {
      int vtxLbl = verticesLabels.next();
      s += " " + vtxLbl;
    } 
    return s;
  }

}
