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

package br.ufmg.dees.insane.model.xfemmodel.geometrydescription;

import br.ufmg.dees.insane.model.xfemmodel.geometryentity.GeometryEntity;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;

/**
 * GeometryDescription.
 * @author Kelson Wolff
 */
public abstract class GeometryDescription implements java.io.Serializable {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Constructor.
   */
  public GeometryDescription() {
    // TODO Auto-generated constructor stub
  }

  /**
   * Returns true if the provided element e interacts with provided geometry gE and false if there is no interaction
   * between them.
   * @param e The provided XFEMElement.
   * @param gE The provided GeometryEntity.
   * @return True if the provided element e interacts with provided geometry gE and false if there is no interaction
   *         between them.
   */
  public abstract boolean interactsWith(XfemElement e, GeometryEntity gE);

}