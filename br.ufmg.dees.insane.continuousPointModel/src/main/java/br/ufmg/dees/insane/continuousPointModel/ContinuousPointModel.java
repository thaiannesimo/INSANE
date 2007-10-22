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
package br.ufmg.dees.insane.continuousPointModel;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing an analysis model.
 * @author Roque Pitangueira, Marcos Fonseca, Jamile Fuina
 * @since September 2006, last modified October 2007
 */
public interface ContinuousPointModel {

	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c);

	public IMatrix getDualInternalVariableOperator(IMatrix e);

	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p);

	public int getNumberOfInternalVariables();

	public int getNumberOfDualInternalVariables();

	public String[] getInternalVariablesLabels();

	public String[] getDualInternalVariablesLabels();

	public IVector expandVector(IVector a);

	public IMatrix toTensor(IVector a);

	public IVector reducedVector(IVector a);

	public IVector toVector(IMatrix a);

	public String getLabel();

	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b);

}