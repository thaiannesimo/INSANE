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

package br.ufmg.dees.insane.geometry.geometrictransformations.transformations;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;

/**
 * The class represents a rotation in y axis.
 * 
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class RotationInY extends Transformation implements Serializable {

  private static final long serialVersionUID = 1L;

  private double angle;

  /**
   * The Constructor method for this class.
   * 
   * @param angle The rotation angle.
   */
  public RotationInY(double angle) {
    this.angle = angle;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMatrix() {
    IMatrix t = new IMatrix(4, 4);
    t.setElement(0, 0, Math.cos(Math.toRadians(angle)));
    t.setElement(0, 2, -Math.sin(Math.toRadians(angle)));
    t.setElement(1, 1, 1.0);
    t.setElement(2, 0, Math.sin(Math.toRadians(angle)));
    t.setElement(2, 2, Math.cos(Math.toRadians(angle)));
    t.setElement(3, 3, 1.0);

    return t;
  }

}
