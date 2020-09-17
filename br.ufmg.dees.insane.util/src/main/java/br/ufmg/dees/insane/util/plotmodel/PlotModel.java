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

package br.ufmg.dees.insane.util.plotmodel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * PlotModel.
 * @author Samuel Silva Penna.
 */
public class PlotModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The title of this graphic. */
  private String title;

  /** The title of the parent model. */
  private String parentModelTitle;

  /** An ArrayList containing all Sequences of this graphic. */
  private ArrayList<ISequence> sequencesList = new ArrayList<ISequence>();

  /** An ArrayList containing all Axis of this graphic. */
  private ArrayList<Axis> axisList = new ArrayList<Axis>();

  /**
   * Constructs a XYZPlot, sets its title to oneTitle.
   * 
   * @param parentModelTitle
   *          parentModelTitle
   * @param oneTitle
   *          title
   * @param axs
   *          axis list
   * @param seq
   *          sequences list
   */
  public PlotModel(String parentModelTitle, String oneTitle, ArrayList<Axis> axs, ArrayList<ISequence> seq) {
    this.parentModelTitle = parentModelTitle;
    title = oneTitle;
    axisList = axs;
    sequencesList = seq;
  }

  /**
   * Constructs a XYZPlot, sets its title to oneTitle.
   * 
   * @param oneTitle
   *          title
   * @param axs
   *          axis list
   * @param seq
   *          sequences list
   */
  public PlotModel(String oneTitle, ArrayList<Axis> axs, ArrayList<ISequence> seq) {
    this.parentModelTitle = oneTitle;
    title = oneTitle;
    axisList = axs;
    sequencesList = seq;
  }

  /**
   * Constructor method.
   */
  public PlotModel() {
  }

  /**
   * Returns the title of this graphic.
   * 
   * @return The tilte of this graphic.
   */
  public String getTitle() {
    return title;
  }

  /**
   * Sets the title of this graphic.
   * 
   * @param newTitle
   *          The title of this graphic.
   */
  public void setTitle(String newTitle) {
    title = newTitle;
  }

  /**
   * Returns the sequencesList of this graphic.
   * 
   * @return The sequencesList of this graphic.
   */
  public ArrayList<ISequence> getSequencesList() {
    return sequencesList;
  }

  /**
   * Sets the sequencesList of this graphic.
   * 
   * @param newSequencesList
   *          The sequncesList of this graphic.
   */
  public void setSequencesList(ArrayList<ISequence> newSequencesList) {
    sequencesList = newSequencesList;
  }

  /**
   * Adds a sequnce in this graphic.
   * 
   * @param newSequence
   *          The Sequence which will be add in this graphic.
   */
  public void add(ISequence newSequence) {
    sequencesList.add(newSequence);
  }

  /**
   * Adds an axis in this graphic.
   * 
   * @param newAxis The axis which will be add in this graphic.
   */
  public void add(Axis newAxis) {
    axisList.add(newAxis);
  }
  
  /**
   * Removes a sequence of this graphic.
   * 
   * @param sequence
   *          The Sequence which will be removed.
   */
  public void remove(ISequence sequence) {
    ISequence sqc;
    ListIterator<ISequence> seq = sequencesList.listIterator();
    while (seq.hasNext()) {
      sqc = seq.next();
      if (sqc.equals(sequence)) {
        seq.remove();
      }
    }
  }

  /**
   * Removes a sequence at the specified position in this graphic.
   * 
   * @param index
   *          The position of the sequence which will be removed.
   */
  public void remove(int index) {
    sequencesList.remove(index);
  }

  /**
   * Removes a axis of this graphic.
   * 
   * @param aAxis The Axis which will be removed.
   */
  public void remove(Axis aAxis) {
    Axis xyz;
    ListIterator<Axis> axs = axisList.listIterator();
    while (axs.hasNext()) {
      xyz = axs.next();
      if (xyz.equals(aAxis)) {
        axs.remove();
      }
    }
  }
  
  /**
   * Returns the sequence at the specified position in this sequencesList.
   * 
   * @param index
   *          index
   * @return The sequence specified.
   */
  public ISequence getSequence(int index) {
    return sequencesList.get(index);
  }

  /**
   * Sets the sequence at the specified position in this sequencesList.
   * 
   * @param index
   *          The position of the sequence which will be set.
   * @param seq
   *          The sequence of this Sequences list.
   */
  public void setSequence(int index, ISequence seq) {
    sequencesList.set(index, seq);
  }

  /**
   * Returns the position of a specified sequence in this sequencesList.
   * 
   * @param aSeq
   *          The sequence of this sequencesList.
   * @return the position of a specified sequence in this sequencesList
   */
  public int indexOf(ISequence aSeq) {
    int index = -1;
    ISequence sqc;
    ListIterator<ISequence> seq = sequencesList.listIterator();
    while (seq.hasNext()) {
      sqc = seq.next();
      if (sqc.equals(aSeq)) {
        index = sequencesList.indexOf(sqc);
      }
    }
    return index;
  }

  /**
   * Removes all sequences from this list.
   */
  public void clearSequences() {
    sequencesList.clear();
  }

  /**
   * Returns the axisList of this graphic.
   * 
   * @return The axisList of this graphic.
   */
  public ArrayList<Axis> getAxisList() {
    return axisList;
  }

  /**
   * Sets the AxisList of this graphic.
   * 
   * @param newAxisList
   *          The axisList of this graphic.
   */
  public void setAxisList(ArrayList<Axis> newAxisList) {
    axisList = newAxisList;
  }

  /**
   * Returns the axis at the specified position in this axisList.
   * 
   * @param index
   *          index
   * @return The axis specified.
   */
  public Axis getAxis(int index) {
    return axisList.get(index);
  }

  /**
   * Sets the axis at the specified position in this axisList.
   * 
   * @param index
   *          The position of the axis which will be set.
   * @param axs
   *          The axis of this axis list.
   */
  public void setAxis(int index, Axis axs) {
    axisList.set(index, axs);
  }

  /**
   * Removes all axis from this list.
   */
  public void clearAxis() {
    axisList.clear();
  }

  /**
   * Returns the parentModelTitle.
   * @return the parentModelTitle
   */
  public String getParentModelTitle() {
    return parentModelTitle;
  }

  /**
   * Sets the parentModelTitle.
   * @param parentModelTitle the parentModelTitle to set
   */
  public void setParentModelTitle(String parentModelTitle) {
    this.parentModelTitle = parentModelTitle;
    this.title = parentModelTitle;
  }

}
