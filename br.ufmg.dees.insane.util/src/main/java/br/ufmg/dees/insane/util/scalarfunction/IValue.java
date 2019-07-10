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

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The IValue class.
 * @author Samuel Silva Penna
 */
public class IValue implements Serializable {

  private static final long serialVersionUID = 1L;
  private String label;
  private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
  private ArrayList<Double> values = new ArrayList<Double>();

  /**
   * Constructor.
   * 
   * @param label
   *          label
   * @param points
   *          points
   * @param values
   *          values
   */
  public IValue(String label, ArrayList<IPoint3d> points, ArrayList<Double> values) {
    this.label = label;
    this.points = points;
    this.values = values;
  }

  /**
   * Constructor.
   */
  public IValue() {
  }

  /**
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the points.
   * @return the points
   */
  public ArrayList<IPoint3d> getPoints() {
    return points;
  }

  /**
   * Sets the points.
   * @param points the points to set
   */
  public void setPoints(ArrayList<IPoint3d> points) {
    this.points = points;
  }

  /**
   * Returns the values.
   * @return the values
   */
  public ArrayList<Double> getValues() {
    return values;
  }

  /**
   * Sets the values.
   * @param values the values to set
   */
  public void setValues(ArrayList<Double> values) {
    this.values = values;
  }

  /**
   * The PontualValue class.
   * @author Samuel Silva Penna
   */
  public static class PontualValue extends IValue implements Serializable {

    private static final long serialVersionUID = 1L;
    private String label;
    private IPoint3d point;
    private double value;

    /**
     * Constructor.
     * 
     * @param label
     *          label
     * @param point
     *          point
     * @param value
     *          value
     */
    public PontualValue(String label, IPoint3d point, double value) {
      this.label = label;
      this.point = point;
      this.value = value;
    }

    @Override
    public String getLabel() {
      return label;
    }

    @Override
    public void setLabel(String label) {
      this.label = label;
    }

    /**
     * Returns Point.
     * 
     * @return point
     */
    public IPoint3d getPoint() {
      return point;
    }

    /**
     * Sets point.
     * 
     * @param point
     *          point
     */
    public void setPoint(IPoint3d point) {
      this.point = point;
    }

    /**
     * Returns values.
     * 
     * @return value
     */
    public double getValue() {
      return value;
    }

    /**
     * Sets value.
     * 
     * @param value
     *          values
     */
    public void setValue(double value) {
      this.value = value;
    }

  }

}
