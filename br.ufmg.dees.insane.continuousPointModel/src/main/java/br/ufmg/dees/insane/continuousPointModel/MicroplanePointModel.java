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

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing MicroplanePointModel.
 * @author Jamile Fuina
 * @since 26/09/2007, last modified October 2007
 */
public abstract class MicroplanePointModel implements ContinuousPointModel, Serializable {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		return null;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		return null;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
		return e;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		return this.toTensor(a); 
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector expandVector(IVector a) {
		return a;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix toTensor(IVector a) {
		return null;
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector reducedVector(IVector a) {
		return a;
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector toVector(IMatrix a) {
		return null;
	}

	/** 
	 * Returns the volumetric projection vector.
	 * @return The volumetric projection vector.
	 */
	public IVector getVolInternalVariableOperator() {
		IVector v = new IVector(6);
		v.setElement(0, 1.0 / 3.0); //s11
		v.setElement(1, 1.0 / 3.0); //s22
		v.setElement(2, 1.0 / 3.0); //s33
		return v;
	}
	
	/** 
	 * Returns the deviatoric projection vector.
	 * @param normal A vector representing the normal to microplane.
	 * @return The deviatoric projection vector.
	 */
	public IVector getDevInternalVariableOperator(IVector normal) {
		IVector d = new IVector(6);
		d.setElement(0, normal.getElement(0) * normal.getElement(0) - 1.0 / 3.0); //s11
		d.setElement(1, normal.getElement(1) * normal.getElement(1) - 1.0 / 3.0); //s22
		d.setElement(2, normal.getElement(2) * normal.getElement(2) - 1.0 / 3.0); //s33
		d.setElement(3, normal.getElement(0) * normal.getElement(1)); //s12
		d.setElement(4, normal.getElement(0) * normal.getElement(2)); //s13
		d.setElement(5, normal.getElement(1) * normal.getElement(2)); //s23
		return d;
	}
	
}
