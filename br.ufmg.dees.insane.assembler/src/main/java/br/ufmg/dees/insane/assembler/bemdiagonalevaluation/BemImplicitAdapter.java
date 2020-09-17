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

package br.ufmg.dees.insane.assembler.bemdiagonalevaluation;

import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * The BemImplicitAdapter abstract class.
 * @since January 2014
 */
public abstract class BemImplicitAdapter {

  /**
   * evaluateStrainSolutionVectorDueToP.
   * @param assembler A BemImplicit.
   * @param c A IMatrix.
   * @param p A IVector.
   * @return A IVector.
   */
  public abstract IVector evaluateStrainSolutionVectorDueToP(BemImplicit assembler, IMatrix c, IVector p);

  /**
   * evaluateStrainSolutionVectorDueToQ.
   * @param assembler A BemImplicit.
   * @param c A IMatrix.
   * @param deq A IVector.
   * @return A IVector.
   */
  public abstract IVector evaluateStrainSolutionVectorDueToQ(BemImplicit assembler, IMatrix c, IVector deq);

  /**
   * getInitalStressDueToP.
   * @param assembler A BemImplicit.
   * @param iCuu A IMatrix.
   * @param ep A IVector.
   * @return A IVector.
   */
  public abstract IVector getInitalStressDueToP(BemImplicit assembler, IMatrix iCuu, IVector ep);

}
