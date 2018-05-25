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

package br.ufmg.dees.insane.predefinedmodels.geometry;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;

/**
 * GeometryCorner class.
 **/
public class GeometryCorner extends Geometry {

  private IPoint3d p = new IPoint3d();

  /**
   * Constructor.
   * @param p A IPoint3d
   **/
  public GeometryCorner(IPoint3d p) {
    setPoint(p);
  }

  /**
   * Constructor.
   * @param label A String.
   * @param bpv A BooleanPointValues.
   * @param p A IPoint3d.
   */
  public GeometryCorner(String label, BooleanPointValues bpv, IPoint3d p) {
    setLabel(label);
    setPrescribedDisplacement(bpv);
    setPoint(p);
    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());
  }

  /**
   * Constructor.
   * @param label A String.
   * @param p A IPoint3d.
   */
  public GeometryCorner(String label, IPoint3d p) {
    setLabel(label);
    setPoint(p);
    setNodesList(new ArrayList<Node>());
    setElementsList(new ArrayList<Element>());

    setInternal(true);

  }

  /**
   * getPoint.
   * @return The p.
   **/
  public IPoint3d getPoint() {
    return p;
  }

  /**
   * setPoint.
   * @param p The p to be set.
   **/
  public void setPoint(IPoint3d p) {
    this.p = p;
  }

  @Override
  public String toString() {
    String s = "\n";

    s += getLabel();

    s += "\nCoordinates:\t";
    for (int i = 0; i < p.getCoords().length; i++) {
      s += p.getCoords()[i] + "   ";
    }
    return s;
  }

}