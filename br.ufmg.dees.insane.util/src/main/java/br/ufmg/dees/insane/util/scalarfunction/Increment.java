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

package br.ufmg.dees.insane.util.scalarfunction;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Class to represents a deformed data strucuture.
 * 
 * @author Samuel Silva Penna
 */
public class Increment implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /** The label of this Sequence. */
  private String label;

  /** An ArrayList containing all Points of this Sequence. */
  private ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

  /** An ArrayList containing all Points of this Sequence. */
  private ArrayList<IPoint3d> deltaList = new ArrayList<IPoint3d>();

  /**
   * Constructs a deformed data structure.
   * 
   * @param aLabel
   *          label
   * @param points
   *          sequence points
   * @param deltaList
   *          delta values
   */
  public Increment(String aLabel, ArrayList<IPoint3d> points, ArrayList<IPoint3d> deltaList) {
    this.label = aLabel;
    this.pointsList = points;
    this.deltaList = deltaList;
  }

  /**
   * Constructs a Deformed data structure.
   */
  public Increment() {

  }

  /**
   * The method return the label.
   * 
   * @return the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label to label.
   * 
   * @param label
   *          the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method return the pointsList.
   * 
   * @return the pointsList.
   */
  public ArrayList<IPoint3d> getPointsList() {
    return pointsList;
  }

  /**
   * Set the pointsList to pointsList.
   * 
   * @param pointsList
   *          the pointsList to set
   */
  public void setPointsList(ArrayList<IPoint3d> pointsList) {
    this.pointsList = pointsList;
  }

  /**
   * The method return the deltaList.
   * 
   * @return the deltaList.
   */
  public ArrayList<IPoint3d> getDeltaList() {
    return deltaList;
  }

  /**
   * Set the deltaList to deltaList.
   * 
   * @param deltaList
   *          the deltaList to set
   */
  public void setDeltaList(ArrayList<IPoint3d> deltaList) {
    this.deltaList = deltaList;
  }

}
