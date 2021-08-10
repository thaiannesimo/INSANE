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
 * Class representing StringPointValues.
 * 
 * @author Roque Pitangueira, Samir Saliba, Flavio Fonseca, Jamile Fuina, Marcos Fonseca,
 * Samuel Silva Penna
 * @since August 2005, last modified December 2020
 */
public class StringPointValues extends PointValues implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private final ArrayList<String> stringPointValue;

  /**
   * Constructs a StringPointValue.
   */
  public StringPointValues() {
    stringPointValue = new ArrayList<String>();
  }

  /**
   * Constructs a StringPointValues as a copy of the given one.
   * 
   * @param pv The StringPointValues to be copied.
   */
  public StringPointValues(StringPointValues pv) {
    ArrayList<String> aux = new ArrayList<String>();
    for (int i = 0; i < pv.getPointValue().size(); i++) {
      aux.add(i, pv.getStringPointValue(i));
    }
    stringPointValue = aux;
  }

  @Override
  public ArrayList<String> getPointValue() {
    return this.stringPointValue;
  }

  @Override
  public String getPointValue(int i) {
    return this.stringPointValue.get(i);
  }
  
  @Override
  public ArrayList<Double> getDoublePointValue() {
    return null;
  }

  @Override
  public double getDoublePointValue(int i) {
    return 0;
  }
  
  @Override
  public ArrayList<Integer> getIntPointValue() {
    return null;
  }

  @Override
  public int getIntPointValue(int i) {
    return 0;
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
  public ArrayList<String> getStringPointValue() {
    return this.stringPointValue;
  }

  @Override
  public String getStringPointValue(int i) {
    return this.stringPointValue.get(i);
  }

  @Override
  public void setPointValueAsDouble(ArrayList<Double> dpv) {
  }

  @Override
  public void setPointValueAsDouble(int i, double d) {
  }
  
  @Override
  public void setPointValueAsInt(ArrayList<Integer> ipv) {
  }

  @Override
  public void setPointValueAsInt(int i, int integer) {
  }

  @Override
  public void setPointValueAsBoolean(ArrayList<Boolean> bpv) {
  }

  @Override
  public void setPointValueAsBoolean(int i, boolean b) {
  }
  
  @Override
  public void setPointValueAsString(ArrayList<String> spv) {
    this.stringPointValue.addAll(spv);
  }

  @Override
  public void setPointValueAsString(int i, String s) {
    this.stringPointValue.set(i, s);
  }

  @Override
  public void addPointValue(double d) {
    Double aux = d;
    this.stringPointValue.add(aux.toString());
  }

  @Override
  public void addPointValue(int integer) {
    Integer aux = integer;
    this.stringPointValue.add(aux.toString());
  }

  @Override
  public void addPointValue(boolean b) {
    Boolean aux = b;
    this.stringPointValue.add(aux.toString());
  }

  @Override
  public void addPointValue(String s) {
    this.stringPointValue.add(s);
  }

  @Override
  public int getSize() {
    return this.stringPointValue.size();
  }
  
  @Override
  public Object clone() {
    ArrayList<String> array = new ArrayList<String>();
    for(int i=0;i<this.stringPointValue.size();i++) {
      array.add(i, this.stringPointValue.get(i));
    }

    double x = this.getPoint().getX();
    double y = this.getPoint().getY();
    double z = this.getPoint().getZ();
    IPoint3d point = new IPoint3d(x, y, z);
    
    StringPointValues ndpv = new StringPointValues();
    ndpv.setPoint(point);
    ndpv.setPointValueAsString(array);
    return ndpv;
  }

}
