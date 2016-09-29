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

package br.ufmg.dees.insane.util.geometricproperties;

import java.util.ArrayList;

/**
 * A class representing GeometricProperties.
 * 
 * @author Marcos Fonseca, Pitangueira, Fuina
 * @since 20/11/2005
 */
public class PrescribedGeometricProperties implements GeometricProperties {

  private ArrayList<Double> properties;

  /**
   * Constructor.
   */
  public PrescribedGeometricProperties() {
  }

  /**
   * Constructor.
   * 
   * @param a
   *          properties
   */
  public PrescribedGeometricProperties(ArrayList<Double> a) {
    this.properties = a;
  }

  /**
   * @return Returns the properties.
   */
  public ArrayList<Double> getProperties() {
    return properties;
  }

  /**
   * @param properties
   *          The properties to set.
   */
  public void setProperties(ArrayList<Double> properties) {
    this.properties = properties;
  }

  /** {@inheritDoc} */
  public double getArea() {
    return properties.get(0);
  }

  /** {@inheritDoc} */
  public double getInertiaX() {
    return properties.get(1);
  }

  /** {@inheritDoc} */
  public double getInertiaY() {
    return properties.get(2);
  }

  /** {@inheritDoc} */
  public double getInertiaZ() {
    return properties.get(3);
  }

  /** {@inheritDoc} */
  public double getThickness() {
    return properties.get(4);
  }

  /** {@inheritDoc} */
  public double getFormFactorY() {
    return properties.get(5);
  }

  /** {@inheritDoc} */
  public double getFormFactorZ() {
    return properties.get(6);
  }
}