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
 * Class representing BooleanPointValues.
 * 
 * @author Roque Pitangueira, Samir Saliba, Flavio Fonseca, Jamile Fuina, Marcos
 *         Fonseca, Samuel Silva Penna
 * @since August 2005, last modified December 2020
 */
public class BooleanPointValues extends PointValues implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private ArrayList<Boolean> booleanPointValue;

  /**
   * Constructs a BooleanPointValue.
   */
  public BooleanPointValues() {
    booleanPointValue = new ArrayList<Boolean>();
  }

  /**
   * Constructs a BooleanPointValues as a copy of the given one.
   * 
   * @param pv
   *          The BooleanPointValues to be copied.
   */
  public BooleanPointValues(BooleanPointValues pv) {
    ArrayList<Boolean> aux = new ArrayList<Boolean>();
    for (int i = 0; i < pv.getPointValue().size(); i++) {
      aux.add(i, pv.getBooleanPointValue(i));
    }
    booleanPointValue = aux;
  }

  @Override
  public ArrayList<Boolean> getPointValue() {
    return this.booleanPointValue;
  }

  @Override
  public Boolean getPointValue(int i) {
    return this.booleanPointValue.get(i);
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
    return this.booleanPointValue;
  }


  @Override
  public boolean getBooleanPointValue(int i) {
    return this.booleanPointValue.get(i);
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
    this.booleanPointValue =  bpv;
//    for (int i = 0; i < bpv.size(); i++) {
//      this.booleanPointValue.set(i, bpv.get(i));
//    }
  }

  @Override
  public void setPointValueAsBoolean(int i, boolean b) {
    this.booleanPointValue.set(i, b);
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
  }

  @Override
  public void addPointValue(int integer) {
  }

  @Override
  public void addPointValue(boolean b) {
    this.booleanPointValue.add(b);
  }

  @Override
  public void addPointValue(String s) {
  }

  @Override
  public int getSize() {
    return this.booleanPointValue.size();
  }

  @Override
  public Object clone() {
    ArrayList<Boolean> array = new ArrayList<Boolean>();
    for(int i=0;i<this.booleanPointValue.size();i++) {
      array.add(i, this.booleanPointValue.get(i));
    }
    
    double x = this.getPoint().getX();
    double y = this.getPoint().getY();
    double z = this.getPoint().getZ();
    IPoint3d point = new IPoint3d(x, y, z);

    BooleanPointValues ndpv = new BooleanPointValues();
    ndpv.setPoint(point);
    ndpv.setPointValueAsBoolean(array);
    return ndpv;
  }
  
}
