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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;

/**
 * A class representing a shape function for triangular constant elements.
 * 
 * @author Rodrigo Peixoto, Filipe Emanuel
 * @since May 2013
 */
public class BT1 extends BT3 implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return "BT1";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    IVector n = new IVector(1);

    n.setElement(0, 1.0);

    return (n);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    return getShapeFunction(g, cN);

  }

  @Override
  public int getNumberOfNodes() {
    return 1;
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return null;
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return null;
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return null;
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return 2;
  }

}
