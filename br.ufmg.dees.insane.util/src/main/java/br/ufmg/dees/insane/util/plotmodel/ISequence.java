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

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * The ISequence class.
 * @author Samuel Penna
 */
public class ISequence implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The label of this Sequence. */
  private String label;

  /** An ArrayList containing all Points of this Sequence. */
  private List<IPoint3d> pointsList = new ArrayList<IPoint3d>();

  /** The max value of this sequence. */
  private double max;

  /** The min value of this sequence. */
  private double min;

  /** The inferior limit of this Sequence. */
  private IPoint3d infLimit;

  /** The superior limit of this Sequence. */
  private IPoint3d supLimit;

  /**
   * Constructs a Sequence , sets its label to aLabel and its inferior and
   * superior limits to iLimit and sLimit.
   * 
   * @param aLabel
   *          label
   * @param points
   *          sequence points
   * @param iLimit
   *          inferior limit
   * @param sLimit
   *          superior limit
   */
  public ISequence(String aLabel, List<IPoint3d> points, IPoint3d iLimit, IPoint3d sLimit) {
    label = aLabel;
    pointsList = points;
    infLimit = iLimit;
    supLimit = sLimit;
  }

  /**
   * Constructor method.
   */
  public ISequence() {
  }

  /**
   * Returns the label of this Sequence.
   * 
   * @return The label of this Sequence.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this Sequence.
   * 
   * @param newLabel
   *          The Label of this Sequence.
   */
  public void setLabel(String newLabel) {
    label = newLabel;
  }

  /**
   * Returns the list of points of this Sequence.
   * 
   * @return The list of points of this Sequence.
   */
  public List<IPoint3d> getPointsList() {
    return pointsList;
  }

  /**
   * Sets the list of points of this Sequence.
   * 
   * @param pts
   *          The list of points of this Sequence.
   */
  public void setPointsList(ArrayList<IPoint3d> pts) {
    pointsList = pts;
  }

  /**
   * Sets the pointsList.
   * @param pointsList the pointsList to set
   */
  public void setPointsList(List<IPoint3d> pointsList) {
    this.pointsList = pointsList;
  }
  
  /**
   * Returns the number of points of this Sequence.
   * 
   * @return The number of points of this Sequence.
   */
  public int getNumberOfPoints() {
    return (pointsList.size());
  }

  /**
   * Returns the inferior Limit of this Sequence.
   * 
   * @return The infLimit of this Sequence.
   */
  public IPoint3d getInfLimit() {
    return infLimit;
  }

  /**
   * Sets the inferior Limit of this Sequence.
   * 
   * @param newInfLimit
   *          The inferior Limit of this Sequence.
   */
  public void setInfLimit(IPoint3d newInfLimit) {
    infLimit = newInfLimit;
  }

  /**
   * Returns the superior Limit of this Sequence.
   * 
   * @return The supLimit of this Sequence.
   */
  public IPoint3d getSupLimit() {
    return supLimit;
  }

  /**
   * Sets the superior Limit of this Sequence.
   * 
   * @param newSupLimit
   *          The superior Limit of this Sequence.
   */
  public void setSupLimit(IPoint3d newSupLimit) {
    supLimit = newSupLimit;
  }

  /**
   * Add a point in this Sequence.
   * 
   * @param aPoint
   *          The point which will be add in this Sequence.
   */
  public void add(IPoint3d aPoint) {
    pointsList.add(aPoint);
  }

  /**
   * Add a point in specifeid positon in this Sequence.
   * 
   * @param aPoint
   *          The point which will be add in this Sequence.
   * @param index
   *          The position of the point which will be add.
   */
  public void add(int index, IPoint3d aPoint) {
    pointsList.add(index, aPoint);
  }

  /**
   * Remove a point of this Sequence.
   * 
   * @param aPoint
   *          The point which will be removed.
   */
  public void remove(IPoint3d aPoint) {
    IPoint3d pt;
    ListIterator<IPoint3d> pts = pointsList.listIterator();
    while (pts.hasNext()) {
      pt = pts.next();
      if (pt.equals(aPoint)) {
        pts.remove();
      }
    }
  }

  /**
   * Remove a point at the specified position in this Sequence.
   * 
   * @param index
   *          The position of the point which will be removed.
   */
  public void remove(int index) {
    pointsList.remove(index);
  }

  /**
   * Returns the point at the specified position in this Sequence.
   * 
   * @param index
   *          index
   * @return The point specified of this Sequence.
   */
  public IPoint3d getPoint(int index) {
    return pointsList.get(index);
  }

  /**
   * Sets the point at the specified position in this Sequence.
   * 
   * @param index
   *          The position of the point which will be set.
   * @param pt
   *          The point of this Sequence.
   */
  public void setPoint(int index, IPoint3d pt) {
    pointsList.set(index, pt);
  }

  /**
   * Returns the position of a specified point in this Sequence.
   * 
   * @param p
   *          The point of this Sequence.
   * @return the position of a specified point in this Sequence
   */
  public int indexOf(IPoint3d p) {
    int index = -1;
    IPoint3d pt;
    ListIterator<IPoint3d> pts = pointsList.listIterator();
    while (pts.hasNext()) {
      pt = pts.next();
      if (pt.equals(p)) {
        index = pointsList.indexOf(pt);
      }
    }
    return index;
  }

  /**
   * Removes all points from this list.
   */
  public void clearPoints() {
    pointsList.clear();
  }

  /**
   * The method return the max.
   * 
   * @return the max.
   */
  public IPoint3d computeMaxY() {
    int index = 0;
    double y = pointsList.get(0).getY();
    for (int i = 0; i < pointsList.size(); i++) {
      double aux = pointsList.get(i).getY();
      if (aux > y) {
        y = aux;
        index = i;
      }
    }
    return pointsList.get(index);
  }

  /**
   * The method return the max.
   * 
   * @return the max.
   */
  public IPoint3d computeMinY() {
    int index = 0;
    double y = pointsList.get(0).getY();
    for (int i = 0; i < pointsList.size(); i++) {
      double aux = pointsList.get(i).getY();
      if (aux < y) {
        y = aux;
        index = i;
      }
    }
    return pointsList.get(index);
  }

  /**
   * The method return the max.
   * 
   * @return the max.
   */
  public double computeMaxX() {
    double x = pointsList.get(0).getX();
    for (int i = 0; i < pointsList.size(); i++) {
      double aux = pointsList.get(i).getX();
      if (aux > x) {
        x = aux;
      }
    }
    return x;
  }

  /**
   * The method return the max.
   * 
   * @return the max.
   */
  public double computeMinX() {
    double x = pointsList.get(0).getX();
    for (int i = 0; i < pointsList.size(); i++) {
      double aux = pointsList.get(i).getX();
      if (aux < x) {
        x = aux;
      }
    }
    return x;
  }

  /**
   * The method return the max.
   * 
   * @return the max.
   */
  public double getMax() {
    return max;
  }

  /**
   * Set the max to max.
   * 
   * @param max
   *          the max to set
   */
  public void setMax(double max) {
    this.max = max;
  }

  /**
   * The method return the min.
   * 
   * @return the min.
   */
  public double getMin() {
    return min;
  }

  /**
   * Set the min to min.
   * 
   * @param min
   *          the min to set
   */
  public void setMin(double min) {
    this.min = min;
  }

}
