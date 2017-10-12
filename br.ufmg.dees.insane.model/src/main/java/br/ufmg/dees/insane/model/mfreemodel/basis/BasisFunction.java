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

package br.ufmg.dees.insane.model.mfreemodel.basis;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a basis function used along with the mesh free methods.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2008, last modified June 2008
 *
 */

public abstract class BasisFunction {

  /**
   * Returns the IVector containing the values of the basis function evaluated
   * at node xq.
   * 
   * @param xq The node at which the basis function will evaluated.
   * @return The IVector containing the values of the basis function evaluated
   *         in provided points.
   */
  public abstract IVector computeBasis(IPoint3d xq);

  /**
   * Returns the IMatrix containing the values of the basis function first
   * derivative evaluated at node xq.
   * 
   * @param xq The node at which the basis function will evaluated.
   * @return The IVector containing the values of the basis function evaluated
   *         in provided points.
   */
  public abstract IMatrix computeBasisFirstDerivative(IPoint3d xq);
}
