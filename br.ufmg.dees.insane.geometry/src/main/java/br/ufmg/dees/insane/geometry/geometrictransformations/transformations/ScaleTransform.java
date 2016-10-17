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
 * The class reprsents a scale transform.
 * 
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class ScaleTransform extends Transformation implements Serializable {

  private static final long serialVersionUID = 1L;

  private double sx;
  private double sy;
  private double sz;

  /**
   * The Constructor method for this class.
   * 
   * @param sx The scale fator x.
   * @param sy The scale fator y.
   * @param sz The scale fator z.
   */
  public ScaleTransform(double sx, double sy, double sz) {
    this.sx = sx;
    this.sy = sy;
    this.sz = sz;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMatrix() {
    IMatrix p = new IMatrix(4, 4);
    p.setElement(0, 0, sx);
    p.setElement(1, 1, sy);
    p.setElement(2, 2, sz);
    p.setElement(3, 3, 1.0);
    return p;
  }

  /**
   * The method return the getSx.
   * 
   * @return the sx
   */
  public double getSx() {
    return sx;
  }

  /**
   * The method sets the double.
   * 
   * @param sx the sx to set
   */
  public void setSx(double sx) {
    this.sx = sx;
  }

  /**
   * The method return the getSy.
   * 
   * @return the sy
   */
  public double getSy() {
    return sy;
  }

  /**
   * The method sets the double.
   * 
   * @param sy the sy to set
   */
  public void setSy(double sy) {
    this.sy = sy;
  }

  /**
   * The method return the getSz.
   * 
   * @return the sz
   */
  public double getSz() {
    return sz;
  }

  /**
   * The method sets the double.
   * 
   * @param sz the sz to set
   */
  public void setSz(double sz) {
    this.sz = sz;
  }

}
