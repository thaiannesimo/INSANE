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

package br.ufmg.dees.insane.geometry.geometrictransformations.projections;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;

/**
 * The class represents an orthogrphics projection in XY plane.
 * 
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class OrthographicsXY extends Orthographics implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private double tz;

  /**
   * The Constructor method for this class.
   * 
   * @param tz The factor tz.
   */
  public OrthographicsXY(double tz) {
    this.tz = tz;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMatrix() {
    IMatrix t = new IMatrix(4, 4);
    t.setElement(0, 0, 1.0);
    t.setElement(1, 1, 1.0);
    t.setElement(3, 2, tz);
    t.setElement(3, 3, 1.0);

    return t;
  }

  /**
   * The method return the getTz.
   * 
   * @return the tz
   */
  public double getTz() {
    return tz;
  }

  /**
   * The method sets the double.
   * 
   * @param tz the tz to set
   */
  public void setTz(double tz) {
    this.tz = tz;
  }

}
