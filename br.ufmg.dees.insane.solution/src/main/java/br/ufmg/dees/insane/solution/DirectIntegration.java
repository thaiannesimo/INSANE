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
package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a direct integration solution.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since April October 2008
 */
public abstract class DirectIntegration extends DynamicEquilibriumPath {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  protected IMatrix getRayleighDampingMatrix() {
    IMatrix aux = new IMatrix(this.getAuu());
    aux.scale(this.getRayleighCoefficientA());
    IMatrix aux1 = new IMatrix(this.getCuu());
    aux1.scale(this.getRayleighCoefficientB());
    aux.add(aux1);
    return aux;
  }

}
