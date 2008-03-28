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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing MicroplanePointModel.
 * @author Jamile Fuina
 * @since 26/09/2007, last modified October 2007
 */
public class MicroplanePointModelOzboltPTV extends MicroplanePointModel {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Microplane Point Analysis Model.
	 */
	public MicroplanePointModelOzboltPTV() {
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(5, 5);
		d.setZero();
		d.setElement(0, 0, (e.getElement(0, 0)) * e.getElement(0, 1));
		d.setElement(1, 1, (e.getElement(1, 0)) * e.getElement(1, 1));
		d.setElement(2, 2, (e.getElement(2, 0)) * e.getElement(2, 1));
		d.setElement(3, 3, (e.getElement(2, 0)) * e.getElement(2, 1));
		d.setElement(4, 4, (e.getElement(2, 0)) * e.getElement(2, 1));
		return d;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfDualInternalVariables() {
		return 4;
	}

	}
