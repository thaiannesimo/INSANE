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
 * 
 * @author Jamile Fuina, Anderson Renato Vobornik Wolenski
 * @since 08/10/2007
 * @version 30/10/2012, last modified October 2012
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
	 * 
	 * @param t The tensor.
	 * @return The values of a matrix allocated on a tensor.
	 */
	public IMatrix toMatrix(Tensor t) {
		IMatrix matrix = new IMatrix(t.getTensor());
		return matrix;
	}

	/**
	 * Places the matrix values into this tensor.
	 * 
	 * @param m The matrix.
	 * @return The values of a tensor allocated on a matrix.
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

//	/**
//	 * It returns the fourth order tensor in a matrix 6 x 6.
//	 * 
//	 * @param t The fourth order tensor.
//	 * @return the fourth order tensor in a matrix 6 x 6.
//	 */
//	public IMatrix getFourthOrderTensorToMatrix6x6(Tensor t) {
//		IMatrix m = new IMatrix(6, 6);
//		int[] omj = new int[6];
//		omj[0] = 0;
//		omj[1] = 3;
//		omj[2] = 4;
//		omj[3] = 1;
//		omj[4] = 5;
//		omj[5] = 2;
//		int auxL = -1;
//		for (int a = 0; a < 3; a++) {
//			for (int b = a; b < 3; b++) {
//				auxL = auxL + 1;
//				int auxC = -1;
//				for (int c = 0; c < 3; c++) {
//					for (int d = c; d < 3; d++) {
//						auxC = auxC + 1;
//						m.setElement(omj[auxL], omj[auxC], t.getElement(3 * a + c, 3 * b + d));
//					}
//				}
//			}
//		}
//		return m;
//	}
	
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