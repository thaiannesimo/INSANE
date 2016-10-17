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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Lapo Gori
 * @since november 2015
 *
 */
public abstract class SubParametricTriangular extends SubParametricElement {

  /**
   * @param nNodes number of nodes
   */
  public SubParametricTriangular(int nNodes) {
    super(nNodes);
    // TODO Auto-generated constructor stub
  }

  private IVector xT3 = new IVector(3);
  private IVector yT3 = new IVector(3);

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.persistence.SubParametricElement#init()
   */
  @Override
  public void init() {

    for (int i = 0; i < 3; i++) {
      xT3.setElement(i, this.getNode(i).getX());
      yT3.setElement(i, this.getNode(i).getY());
    }

  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.persistence.SubParametricElement#
   * getGeometryInterpolation(double, double)
   */
  @Override
  public double[] getGeometryInterpolation(double a, double b) {

    double n0 = (1 - a - b);
    double n1 = (a);
    double n2 = (b);

    double[] coords = new double[2];
    coords[0] = n0 * this.xT3.getElement(0) + n1 * this.xT3.getElement(1) + n2 * this.xT3.getElement(2);
    coords[1] = n0 * this.yT3.getElement(0) + n1 * this.yT3.getElement(1) + n2 * this.yT3.getElement(2);

    return coords;
  }

}
