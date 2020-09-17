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
 * A class that represents a quadrilateral sub-parametric element.
 * @author Lapo Gori
 * @since december 2014
 */
public abstract class SubParametricQuadrilateral extends SubParametricElement {

  private IVector xQ4 = new IVector(4);
  private IVector yQ4 = new IVector(4);

  /**
   * Constructor.
   * @param nNodes number of nodes
   */
  public SubParametricQuadrilateral(int nNodes) {
    super(nNodes);
    // TODO Auto-generated constructor stub
  }

  @Override
  public void init() {

    for (int i = 0; i < 4; i++) {
      xQ4.setElement(i, this.getNode(i).getX());
      yQ4.setElement(i, this.getNode(i).getY());
    }
  }

  @Override
  public double[] getGeometryInterpolation(double a, double b) {

    double n0 = 0.25 * (1 - a) * (1 - b);
    double n1 = 0.25 * (1 + a) * (1 - b);
    double n2 = 0.25 * (1 + a) * (1 + b);
    double n3 = 0.25 * (1 - a) * (1 + b);

    double[] coords = new double[2];
    coords[0] = n0 * this.xQ4.getElement(0) + n1 * this.xQ4.getElement(1) + n2 * this.xQ4.getElement(2) + n3 * this.xQ4.getElement(3);
    coords[1] = n0 * this.yQ4.getElement(0) + n1 * this.yQ4.getElement(1) + n2 * this.yQ4.getElement(2) + n3 * this.yQ4.getElement(3);

    return coords;
  }

}