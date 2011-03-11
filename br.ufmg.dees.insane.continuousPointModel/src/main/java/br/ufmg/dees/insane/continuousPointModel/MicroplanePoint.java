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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** 
 * A class representing MicroplanePointModel.
 * @author Jamile Fuina
 * @since 26/09/2007, last modified October 2007
 */
public abstract class MicroplanePoint extends ContinuousPointModel implements Serializable {

	private static final long serialVersionUID = 1L;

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
	public IVector reducedVector(IVector a) {
		return a;
	}
	
	/**
	 * Places the tensor values into this matrix.
	 * @param t the tensor.
	 * @return the matrix.
	 */
	public IMatrix toMatrix(Tensor t) {
		IMatrix matrix = null;
		switch (t.getOrder()) {
		case 0:
			matrix = new IMatrix(1, 1);
			matrix.setElement(0, 0, t.getElement(0, 0));		
			break;
		case 1:
			matrix = new IMatrix(3, 1);
			matrix.setElement(0, 0, t.getElement(0, 0));
			matrix.setElement(1, 0, t.getElement(1, 0));
			matrix.setElement(2, 0, t.getElement(2, 0));
			break;
		case 2:
			matrix = new IMatrix(3, 3);
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					matrix.setElement(i, j, t.getElement(i, j));
				}
			}
			break;
		case 3:
			matrix = new IMatrix(3, 9);
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 9; j++) {
					matrix.setElement(i, j, t.getElement(i, j));
				}
			}
			break;
		case 4:
			matrix = new IMatrix(9, 9);
			for (int i = 0; i < 9; i++) {
				for (int j = 0; j < 9; j++) {
					matrix.setElement(i, j, t.getElement(i, j));
				}
			}
			break;
		default:
			break;
		}
		return matrix;
	}
	
	/**
	 * Places the matrix values into this tensor.
	 * @param m the matrix.
	 * @return the tensor.
	 */
	public Tensor toTensor(IMatrix m) {
		Tensor t = null;
		if (m.getNumRow() == 1 && m.getNumCol() == 1) {
			t = new Tensor(0);
			t.setElement(0, 0, m.getElement(0, 0));
		} else if (m.getNumRow() == 3 && m.getNumCol() == 1) {
			t = new Tensor(1);
			t.setElement(0, 0, m.getElement(0, 0));
			t.setElement(1, 0, m.getElement(1, 0));
			t.setElement(2, 0, m.getElement(2, 0));
		} else if (m.getNumRow() == 3 && m.getNumCol() == 3) {
			t = new Tensor(2);
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					t.setElement(i, j, m.getElement(i, j));
				}
			}
		} else if (m.getNumRow() == 3 && m.getNumCol() == 9) {
			t = new Tensor(3);
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 9; j++) {
					t.setElement(i, j, m.getElement(i, j));
				}
			}
		} else if (m.getNumRow() == 9 && m.getNumCol() == 9) {
			t = new Tensor(4);
			for (int i = 0; i < 9; i++) {
				for (int j = 0; j < 9; j++) {
					t.setElement(i, j, m.getElement(i, j));
				}
			}
		}
		return t;
		
	}

	
	/** {@inheritDoc} */ 
	@Override
	public abstract int getNumberOfInternalVariables();
	
	/** {@inheritDoc} */ 
	@Override
	public abstract int getNumberOfDualInternalVariables();
	
	/** {@inheritDoc} */ 
	@Override
	public abstract String[] getInternalVariablesLabels();
	
	/** {@inheritDoc} */ 
	@Override
	public abstract String[] getDualInternalVariablesLabels();
	
	/** {@inheritDoc} */ 
	@Override
	public abstract String getLabel();
	
	
	
	
	
}
