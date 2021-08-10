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
public class IntPointValues extends PointValues implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private ArrayList<Integer> intPointValue;

  /**
   * Constructs a IntPointValues.
   */
  public IntPointValues() {
    intPointValue = new ArrayList<Integer>();
  }

  /**
   * Constructs a IntPointValues as a copy of the given one.
   * 
   * @param pv
   *          The IntPointValues to be copied.
   */
  public IntPointValues(IntPointValues pv) {
    ArrayList<Integer> aux = new ArrayList<Integer>();
    for (int i = 0; i < pv.getPointValue().size(); i++) {
      aux.add(i, pv.getIntPointValue(i));
    }
    intPointValue = aux;
  }

  @Override
  public ArrayList<Integer> getPointValue() {
    return this.intPointValue;
  }

  @Override
  public Integer getPointValue(int i) {
    return this.intPointValue.get(i);
  }
  
  @Override
  public ArrayList<Double> getDoublePointValue() {
    ArrayList<Double> aux = new ArrayList<Double>();
    for (int i = 0; i < intPointValue.size(); i++) {
      aux.set(i, this.getDoublePointValue(i));
    }
    return aux;
  }

  @Override
  public double getDoublePointValue(int i) {
    return this.intPointValue.get(i);
  }
  
  @Override
  public ArrayList<Integer> getIntPointValue() {
    return this.intPointValue;
  }

  @Override
  public int getIntPointValue(int i) {
    return intPointValue.get(i);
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
    ArrayList<Integer> aux = new ArrayList<Integer>();
    for (int i = 0; i < intPointValue.size(); i++) {
      aux.set(i, dpv.get(i).intValue());
    }
    this.intPointValue = aux;
  }

  @Override
  public void setPointValueAsDouble(int i, double d) {
    this.intPointValue.set(i, (int) d);
  }
  
  @Override
  public void setPointValueAsInt(ArrayList<Integer> ipv) {
    this.intPointValue = ipv;
  }

  @Override
  public void setPointValueAsInt(int i, int integer) {
    this.intPointValue.set(i, integer);
  }
  
  @Override
  public void setPointValueAsBoolean(ArrayList<Boolean> bpv) {
  }

  @Override
  public void setPointValueAsBoolean(int i, boolean b) {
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
    this.intPointValue.add((int) d);
  }

  @Override
  public void addPointValue(int integer) {
    this.intPointValue.add(integer);
  }

  @Override
  public void addPointValue(boolean b) {
  }

  @Override
  public void addPointValue(String s) {
    Integer aux = Integer.parseInt(s);
    this.intPointValue.add(aux);
  }

  @Override
  public int getSize() {
    return this.intPointValue.size();
  }

  @Override
  public Object clone() {
    ArrayList<Integer> array = new ArrayList<Integer>();
    for(int i=0;i<this.intPointValue.size();i++) {
      array.add(i, this.intPointValue.get(i));
    }

    double x = this.getPoint().getX();
    double y = this.getPoint().getY();
    double z = this.getPoint().getZ();
    IPoint3d point = new IPoint3d(x, y, z);
    
    IntPointValues ndpv = new IntPointValues();
    ndpv.setPoint(point);
    ndpv.setPointValueAsInt(array);
    return ndpv;
  }
  
}
