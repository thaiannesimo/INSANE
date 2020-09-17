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

import br.ufmg.dees.insane.model.xfemmodel.geometrydescription.StandardDescription;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.List;

/**
 * Circle.
 * @author Kelson Wolff
 */
public class Circle extends GeometryEntity {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Constructor.
   */
  public Circle() {
    super();
    // TODO Auto-generated constructor stub
    this.setMyGeoDescription(new StandardDescription());
  }

  @Override
  /**
   * 
   */
  public boolean interactsWith(XfemElement e) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public boolean intersects(Segment s) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public List<IPoint3d> intersection(Segment s) {
    // TODO Auto-generated method stub
    return null;
  }

}