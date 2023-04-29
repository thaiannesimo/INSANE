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

package br.ufmg.dees.insane.util.pointvalues;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * Class representing DoublePointValues.
 * 
 * @author Roque Pitangueira, Samir Saliba, Flavio Fonseca, Jamile Fuina, Marcos
 *         FonsecaSamuel Silva Penna
 * @since August 2005, last modified December 2020
 */
public class DoublePointValues extends PointValues implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private ArrayList<Double> doublePointValue;

  /**
   * Constructs a DoublePointValues.
   */
  public DoublePointValues() {
    doublePointValue = new ArrayList<Double>();
  }

  /**
   * Constructs a DoublePointValues as a copy of the given one.
   * 
   * @param pv
   *          The DoublePointValues to be copied.
   */
  public DoublePointValues(DoublePointValues pv) {
    ArrayList<Double> aux = new ArrayList<Double>();
    for (int i = 0; i < pv.getPointValue().size(); i++) {
      aux.add(i, pv.getDoublePointValue(i));
    }
    doublePointValue = aux;
  }


  @Override
  public ArrayList<Double> getPointValue() {
    return this.doublePointValue;
  }

  @Override
  public Double getPointValue(int i) {
    return this.doublePointValue.get(i);
  }

  @Override
  public ArrayList<Double> getDoublePointValue() {
    return this.doublePointValue;
  }

  @Override
  public double getDoublePointValue(int i) {
    return this.doublePointValue.get(i);
  }
  
  @Override
  public ArrayList<Integer> getIntPointValue() {
    ArrayList<Integer> aux = new ArrayList<Integer>();
    for (int i = 0; i < doublePointValue.size(); i++) {
      aux.set(i, this.getIntPointValue(i));
    }
    return aux;
  }

  @Override
  public int getIntPointValue(int i) {
    return doublePointValue.get(i).intValue();
  }
  
  @Override
  public ArrayList<Boolean> getBooleanPointValue() {
    return null;
  }

  @Override
  public boolean getBooleanPointValue(int i) {
    return false;
  }

  @Override
  public void setPointValueAsDouble(ArrayList<Double> dpv) {
    this.doublePointValue = dpv;
  }


  @Override
  public void setPointValueAsDouble(int i, double d) {
    this.doublePointValue.set(i, d);
  }

  @Override
  public void setPointValueAsInt(ArrayList<Integer> ipv) {
    ArrayList<Double> aux = new ArrayList<Double>();
    for (int i = 0; i < doublePointValue.size(); i++) {
      aux.set(i, (double) ipv.get(i));
    }
    this.doublePointValue = aux;
  }

  @Override
  public void setPointValueAsInt(int i, int integer) {
    this.doublePointValue.set(i, (double) integer);
  }
  
  @Override
  public void setPointValueAsBoolean(ArrayList<Boolean> bpv) {
  }

  @Override
  public void setPointValueAsBoolean(int i, boolean b) {
  }

  /**
   * Adds a double at position i of the double[] of Point Values.
   * 
   * @param i
   *          position
   * @param d
   *          The double to add.
   */
  public void addDoublePointValue(int i, double d) {
    this.doublePointValue.add(i, d);
  }

  @Override
  public ArrayList<String> getStringPointValue() {
    return null;
  }

  @Override
  public String getStringPointValue(int i) {
    return null;
  }

  @Override
  public void setPointValueAsString(ArrayList<String> spv) {
  }

  @Override
  public void setPointValueAsString(int i, String s) {
  }

  @Override
  public void addPointValue(double d) {
    this.doublePointValue.add(d);
  }

  @Override
  public void addPointValue(int integer) {
    this.doublePointValue.add((double) integer);
  }

  @Override
  public void addPointValue(boolean b) {
  }

  @Override
  public void addPointValue(String s) {
    Double aux = Double.parseDouble(s);
    this.doublePointValue.add(aux);
  }

  @Override
  public int getSize() {
    return this.doublePointValue.size();
  }

  /**
   * Returns an array of double corresponding to this DoublePointValues.
   * 
   * @return an array of double corresponding to this DoublePointValues
   */
  public double[] toArray() {
    double[] array = new double[this.doublePointValue.size()];
    for (int i = 0; i < array.length; i++) {
      array[i] = this.doublePointValue.get(i);
    }
    return array;
  }

  /**
   * Sums this DoublePointValues to the given one.
   * 
   * @param dpv
   *          the DoublePointValues to be added.
   */
  public void add(DoublePointValues dpv) {
    for (int i = 0; i < this.getDoublePointValue().size(); i++) {
      double pv = this.getDoublePointValue(i);
      pv += dpv.getDoublePointValue(i);
      this.setPointValueAsDouble(i, pv);
    }
  }

  /**
   * Sets the values of this DoublePointValues.
   * 
   * @param dpv
   *          the DoublePointValues containing the values to set.
   */
  public void set(DoublePointValues dpv) {
    for (int i = 0; i < this.getDoublePointValue().size(); i++) {
      double pv = dpv.getDoublePointValue(i);
      this.setPointValueAsDouble(i, pv);
    }
  }

  /**
   * Scales this DoublePointValues.
   * 
   * @param a
   *          the scaling factor
   */
  public void scale(double a) {
    for (int i = 0; i < this.getDoublePointValue().size(); i++) {
      double pv = this.getDoublePointValue(i);
      pv = pv * a;
      this.setPointValueAsDouble(i, pv);
    }
  }
  
  @Override
  public Object clone() {
    ArrayList<Double> array = new ArrayList<Double>();
    for(int i=0;i<this.doublePointValue.size();i++) {
      array.add(i, this.doublePointValue.get(i));
    }

    double x = this.getPoint().getX();
    double y = this.getPoint().getY();
    double z = this.getPoint().getZ();
    IPoint3d point = new IPoint3d(x, y, z);
    
    DoublePointValues ndpv = new DoublePointValues();
    ndpv.setPoint(point);
    ndpv.setPointValueAsDouble(array);
    return ndpv;
  }

}
