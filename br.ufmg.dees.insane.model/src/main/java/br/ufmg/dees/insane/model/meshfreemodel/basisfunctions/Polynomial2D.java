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

package br.ufmg.dees.insane.model.meshfreemodel.basisfunctions;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a set of two-dimensional polynomial basis functions.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Polynomial2D extends PolynomialBasisFunctions {

  @Override
  public IVector getBasisFunctions(IPoint3d x) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions#getDerivedBasisFunctions(br.ufmg.dees.insane.util.geometry.IPoint3d)
   */
  @Override
  public IMatrix getDerivedBasisFunctions(IPoint3d x) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  protected void computeNumberOfBasisFunctions() {
    this.getnBasisFunctions() = 
  }

  @Override
  protected void computePolynomialOrder() {
    // TODO Auto-generated method stub
    
  }
  
  

}
