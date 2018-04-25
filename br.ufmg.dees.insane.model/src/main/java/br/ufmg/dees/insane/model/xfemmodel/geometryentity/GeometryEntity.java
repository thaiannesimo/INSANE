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

package br.ufmg.dees.insane.model.xfemmodel.geometryentity;

import br.ufmg.dees.insane.model.xfemmodel.geometrydescription.GeometryDescription;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.List;

/**
 * GeometryEntity.
 * @author Kelson Wolff
 */
public abstract class GeometryEntity implements java.io.Serializable {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  private GeometryDescription myGeoDescription;
  private String label;

  /**
   * Constructor.
   */
  public GeometryEntity() {
    // TODO Auto-generated constructor stub
  }

  /**
   * getLabel.
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * setLabel.
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * getMyGeoDescription.
   * @return Returns the myGeoDescription.
   */
  public GeometryDescription getMyGeoDescription() {
    return myGeoDescription;
  }

  /**
   * setMyGeoDescription.
   * @param myGeoDescription The myGeoDescription to set.
   */
  public void setMyGeoDescription(GeometryDescription myGeoDescription) {
    this.myGeoDescription = myGeoDescription;
  }

  /**
   * Verifies the interaction between provided XFEMElement e and this GeometryEntity.
   * @param e The element that is tested for interaction with this GeometryEntity.
   * @return true if there is interaction between XFEMElement e and this GeometryEntity or false if there isn't
   *         interaction between XFEMElement e and this GeometryEntity.
   */
  public boolean interactsWith(XfemElement e) {
    return this.getMyGeoDescription().interactsWith(e, this);
  }

  /**
   * Verifies if provided Segment s intersects this GeometryEntity.
   * @param s The provided Segment s.
   * @return True if the Segment s intersects this GeometryEntity or false if there is no intersection between them.
   */
  public abstract boolean intersects(Segment s);

  /**
   * Returns the intersection(s) point(s) between provided Segment s and this GeometryEntity.
   * @param s The provided Segment s.
   * @return The intersection(s) point(s) between provided Segment s and this GeometryEntity.
   */
  public abstract List<IPoint3d> intersection(Segment s);

}