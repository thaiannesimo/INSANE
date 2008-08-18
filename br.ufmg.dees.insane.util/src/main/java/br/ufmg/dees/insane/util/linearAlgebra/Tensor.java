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
package br.ufmg.dees.insane.util.linearAlgebra;

import java.io.Serializable;

/**
 * Represented tensors as matrix.
 * Row and column numbering begins with zero. 
 * In the operations with tensors, the indices of the first tensor are ijkl and the indices of the second tensor are mnop.
 * 
 * @author Jamile Fuina
 * @since 22/04/2008
 */
public class Tensor implements Serializable {

	private static final long serialVersionUID = 1L;
	private int order;
	private IMatrix tensor;
	
	/**
	 * Constructs a new Tensor and copies the initial values from the parameter tensor.
	 * @param tensor the source of the initial values of the new Tensor
	 */
	public Tensor(Tensor tensor) {
		this.initTensor(tensor.getOrder());
	}

	/**
	 * Constructs a new Tensor with the indicated order.
	 * @param order the order of the constructed tensor.
	 */
	public Tensor(int order) {
		this.setOrder(order);
		this.initTensor(order);
	}
	
	/**
	 * Constructs a zero order Tensor with the parameter value.
	 * @param t0 the element of the constructed tensor.
	 */
	public Tensor(double t0) {
		this.initTensor(0);
		this.tensor.setElement(0, 0, t0);
	}
	
	/**
	 * Constructs a new Tensor with the indicated order.
	 * @param order the order of the constructed tensor.
	 */
	private void initTensor(int order) {
		switch (order) {
		case 0:
			this.tensor = new IMatrix(1, 1);
			this.tensor.setZero();
			break;
		case 1:
			this.tensor = new IMatrix(3, 1);
			this.tensor.setZero();
			break;
		case 2:
			this.tensor = new IMatrix(3, 3);
			this.tensor.setZero();
			break;
		case 3:
			this.tensor = new IMatrix(3, 9);
			this.tensor.setZero();
			break;
		case 4:
			this.tensor = new IMatrix(9, 9);
			this.tensor.setZero();
			break;
		default:
			break;
		}
		 
	}
	
	/**
	 * Returns the scalar product of a third order tensor with another one of third order, resulting in a fourth order tensor.
	 * PS: If some of the third order tensors will be transposed, these will not have to be transposed before calling the method.
	 * @param m2 The second third order tensor.
	 * @return the fourth order tensor.
	 */
	public Tensor ijkDOTimn(Tensor m2) {
		IMatrix m = new IMatrix(9, 9);
		m.setZero();
		int a = 1;
		int b = 1;
		int c = 0;
		int d = 0;
		for (int i = 1; i < 10; i++) {
			c = c + 1;
			if (c == 4) {
				c = 1;
				a = a + 1;
				if (a == 4) {
					a = 1;
				}
			}
			for (int j = 1; j < 10; j++) {
				d = d + 1;
				if (d == 4) {
					d = 1;
					b = b + 1;
					if (b == 4) {
						b = 1;
					}
				}
				double aux = 0.0;
				for (int k = 1; k < 4; k++) {
					aux = aux + this.getElement(a - 1, b - 1 + (k - 1) * 3) * m2.getElement(c - 1, d - 1 + (k - 1) * 3);
					
				}
				m.setElement(i - 1, j - 1, aux);
			}
		}
		return this.toTensor(m);
	}
	
	/**
	 * Returns the scalar product of a fourth order tensor with another one of second order, resulting in a second order tensor.
	 * @param m2 The second third order tensor.
	 * @return the second order tensor.
	 */
	public Tensor ijklDOTkl(Tensor m2) {
		IMatrix m = new IMatrix(3, 3);
		m.setZero();
		for (int a = 0; a < 3; a++) {
			for (int b = 0; b < 3; b++) {
				double aux = 0.0;
				for (int c = 0; c < 3; c++) {
					for (int d = 0; d < 3; d++) {
						aux = aux + this.getElement(3 * a + c, 3 * b + d) * m2.getElement(c, d);
					}
				}
				m.setElement(a, b, aux);
			}
		}
		return this.toTensor(m);
	}
	
	/**
	 * Returns the scalar product of a first order tensor with another one of fourth order, resulting in a third order tensor.
	 * @param m1 The first order tensor.
	 * @param m2 The fourth order tensor.
	 * @return the third order tensor.
	 */
	public Tensor iDOTimno(Tensor m1, Tensor m2) {
		IMatrix a = new IMatrix(3, 9);
		a.setZero();
		a.setElement(0, 0, m1.getElement(0, 0));
		a.setElement(1, 1, m1.getElement(0, 0));
		a.setElement(2, 2, m1.getElement(0, 0));
		a.setElement(0, 3, m1.getElement(1, 0));
		a.setElement(1, 4, m1.getElement(1, 0));
		a.setElement(2, 5, m1.getElement(1, 0));
		a.setElement(0, 6, m1.getElement(2, 0));
		a.setElement(1, 7, m1.getElement(2, 0));
		a.setElement(2, 8, m1.getElement(2, 0));
		IMatrix b = m2.toMatrix(m2);
		IMatrix ab = new IMatrix(3, 9);
		ab.setZero();
		ab.mul(a, b);	
		return this.toTensor(ab);
		
	}
	
	/**
	 * Returns the scalar product of a fourth order tensor with another one of first order, resulting in a third order tensor.
	 * @param m1 The fourth order tensor.
	 * @param m2 The first order tensor.
	 * @return the third order tensor.
	 */
	public Tensor ijklDOTl(Tensor m1, Tensor m2) {
		IMatrix b = new IMatrix(9, 3);
		b.setZero();
		b.setElement(0, 0, m2.getElement(0, 0));
		b.setElement(1, 0, m2.getElement(1, 0));
		b.setElement(2, 0, m2.getElement(2, 0));
		b.setElement(3, 1, m2.getElement(0, 0));
		b.setElement(4, 1, m2.getElement(1, 0));
		b.setElement(5, 1, m2.getElement(2, 0));
		b.setElement(6, 2, m2.getElement(0, 0));
		b.setElement(7, 2, m2.getElement(1, 0));
		b.setElement(8, 2, m2.getElement(2, 0));		
		IMatrix a = m1.toMatrix(m1);
		IMatrix ab = new IMatrix(9, 3);
		ab.setZero();
		ab.mul(a, b);
		IMatrix result = new IMatrix(3, 9);
		result.transpose(ab);		
		return this.toTensor(result);
		
	}
	
	/**
	 * Returns the scalar product of a third order tensor (this) with another one of first order, resulting in a second order tensor.
	 * @param m2 The first order tensor.
	 * @return the second order tensor.
	 */
	public Tensor ijkDOTi(Tensor m2) {
		IMatrix a = this.toMatrix(this);		
		IMatrix b = new IMatrix(9, 3);
		b.setZero();
		b.setElement(0, 0, m2.getElement(0, 0));
		b.setElement(1, 1, m2.getElement(0, 0));
		b.setElement(2, 2, m2.getElement(0, 0));
		b.setElement(3, 0, m2.getElement(1, 0));
		b.setElement(4, 1, m2.getElement(1, 0));
		b.setElement(5, 2, m2.getElement(1, 0));
		b.setElement(6, 0, m2.getElement(2, 0));
		b.setElement(7, 1, m2.getElement(2, 0));
		b.setElement(8, 2, m2.getElement(2, 0));
		IMatrix ab = new IMatrix(3, 3);
		ab.setZero();
		ab.mul(a, b);	
		return this.toTensor(ab);
	}
	
	/**
	 * Returns the scalar product of a first order tensor (this) with another one of third order, resulting in a second order tensor.
	 * @param m2 The third order tensor.
	 * @return the second order tensor.
	 */
	public Tensor iDOTijk(Tensor m2) {
		IMatrix a = this.toMatrix(m2);
		IMatrix b = new IMatrix(9, 3);
		b.setZero();
		b.setElement(0, 0, this.getElement(0, 0));
		b.setElement(1, 1, this.getElement(0, 0));
		b.setElement(2, 2, this.getElement(0, 0));
		b.setElement(3, 0, this.getElement(1, 0));
		b.setElement(4, 1, this.getElement(1, 0));
		b.setElement(5, 2, this.getElement(1, 0));
		b.setElement(6, 0, this.getElement(2, 0));
		b.setElement(7, 1, this.getElement(2, 0));
		b.setElement(8, 2, this.getElement(2, 0));
		IMatrix ab = new IMatrix(3, 3);
		ab.setZero();
		ab.mul(a, b);	
		return this.toTensor(ab);
	}
	
	/**
	 * Returns the scalar product of a first order tensor (this) with another one of first order, resulting in a zero order tensor.
	 * @param m2 The first order tensor.
	 * @return the zero order tensor.
	 */
	public Tensor iDOTi(Tensor m2) {
		IMatrix a = this.toMatrix(this);
		a.transpose();
		IMatrix b = this.toMatrix(m2);
		IMatrix ab = new IMatrix(1, 1);
		ab.setZero();
		ab.mul(a, b);	
		return this.toTensor(ab);
	}
	
	/**
	 * Returns the scalar product of a transpose third order tensor (this) with another one of first order, resulting in a second order tensor.
	 * PS: The third order tensor (this) does not have to be transposed.
	 * @param m2 The first order tensor.
	 * @return the second order tensor.
	 */
	public Tensor ijkTransposeDOTi(Tensor m2) {
		return m2.iDOTijk(this);
	}
	
	/**
	 * Returns the scalar product of a second order tensor (this) with another one of second order, resulting in a zero order tensor.
	 * @param m2 The second order tensor.
	 * @return the zero order tensor.
	 */
	public Tensor ijDOTij(Tensor m2) {
		IMatrix s = new IMatrix(3, 3);
		double sum = 0.0;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				s.setElement(i, j, this.getElement(i, j) * m2.getElement(i, j));
				sum = sum + s.getElement(i, j);
			}
		}
		Tensor result = new Tensor(0);
		result.setElement(0, 0, sum);
		return result;
		
	}
	
	/**
	 * Returns the scalar product of a third order tensor (this) with another one of second order, resulting in a first order tensor.
	 * @param m2 The second order tensor.
	 * @return the first order tensor.
	 */
	public Tensor ijkDOTij(Tensor m2) {
		Tensor result = new Tensor(1);
		Tensor aux1 = new Tensor(2);
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				aux1.setElement(i, j, this.getElement(i, j));
			}
		}
		result.setElement(0, 0, aux1.ijDOTij(m2).getElement(0, 0));
		aux1 = this.setZero(aux1);
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				aux1.setElement(i, j, this.getElement(i, j + 3));
			}
		}
		result.setElement(1, 0, aux1.ijDOTij(m2).getElement(0, 0));
		aux1 = this.setZero(aux1);
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				aux1.setElement(i, j, this.getElement(i, j + 6));
			}
		}
		result.setElement(2, 0, aux1.ijDOTij(m2).getElement(0, 0));
		return result;
	}

	/**
	 * Return the  order this tensor.
	 * @return order the order this tensor.
	 */
	public int getOrder() {
		return order;
	}

	/**
	 * @param order the order to set
	 */
	public void setOrder(int order) {
		this.order = order;
	}
	
	/**
	 * Retrieves the value at the specified row and column of this tensor.
	 * @param row the row number to be retrieved (zero indexed)
	 * @param column the column number to be retrieved (zero indexed)
	 * @return the value at the indexed element
	 */
	public final double getElement(int row, int column) {
		return this.tensor.getElement(row, column);
	}
	
	/**
	 * Modifies the value at the specified row and column of this tensor.
	 * @param row the row number to be modified (zero indexed)
	 * @param column the column number to be modified (zero indexed)
	 * @param value the new tensor element value
	 */
	public final void setElement(int row, int column, double value) {
		this.tensor.setElement(row, column, value);
	}
	
	/**
	 * Places the tensor values into this matrix.
	 * @param t the tensor.
	 * @return the matrix.
	 */
	private IMatrix toMatrix(Tensor t) {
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
	private Tensor toTensor(IMatrix m) {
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
		} else if (m.getNumRow() == 9 && m.getNumCol() == 1) {
			t = new Tensor(2);
			int cont = 0;
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					t.setElement(i, j, m.getElement(cont, 0));
					cont++;
				}
			}
		} else if (m.getNumRow() == 3 && m.getNumCol() == 9) {
			t = new Tensor(3);
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 9; j++) {
					t.setElement(i, j, m.getElement(i, j));
				}
			}
		} else if (m.getNumRow() == 9 && m.getNumCol() == 3) {
			t = new Tensor(3);
			m.transpose();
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
	
	/**
	 * Returns the fourth order symmetric identity tensor.
	 * @return the fourth order symmetric identity tensor.
	 */
	public Tensor symmetricIdentity() {
		Tensor iSym = new Tensor(4);
		iSym.setElement(0, 0, 1.0);
		iSym.setElement(0, 4, 0.5);
		iSym.setElement(0, 8, 0.5);
		iSym.setElement(1, 3, 0.5);
		iSym.setElement(2, 6, 0.5);
		iSym.setElement(3, 1, 0.5);
		iSym.setElement(4, 0, 0.5);
		iSym.setElement(4, 4, 1.0);
		iSym.setElement(4, 8, 0.5);
		iSym.setElement(5, 7, 0.5);
		iSym.setElement(6, 2, 0.5);
		iSym.setElement(7, 5, 0.5);
		iSym.setElement(8, 0, 0.5);
		iSym.setElement(8, 4, 0.5);
		iSym.setElement(8, 8, 1.0);
		return iSym;
		
	}
	
	/**
	 * Returns the fourth order antisymmetric identity tensor.
	 * @return the fourth order antisymmetric identity tensor.
	 */
	public Tensor antiSymmetricIdentity() {
		Tensor iAntiSym = new Tensor(4);
		iAntiSym.setElement(0, 4, 0.5);
		iAntiSym.setElement(0, 8, 0.5);
		iAntiSym.setElement(1, 3, -0.5);
		iAntiSym.setElement(2, 6, -0.5);
		iAntiSym.setElement(3, 1, -0.5);
		iAntiSym.setElement(4, 0, 0.5);
		iAntiSym.setElement(4, 8, 0.5);
		iAntiSym.setElement(5, 7, -0.5);
		iAntiSym.setElement(6, 2, -0.5);
		iAntiSym.setElement(7, 5, -0.5);
		iAntiSym.setElement(8, 0, 0.5);
		iAntiSym.setElement(8, 4, 0.5);
		return iAntiSym;
		
	}

	/**
	 * Returns the volumetric part of the fourth order identity tensor.
	 * @return the volumetric part of the fourth order identity tensor.
	 */
	public Tensor volumetricIdentity() {
		Tensor iVol = new Tensor(4);
		iVol.setElement(0, 0, 1.0 / 3.0);
		iVol.setElement(1, 1, 1.0 / 3.0);
		iVol.setElement(2, 2, 1.0 / 3.0);
		iVol.setElement(3, 3, 1.0 / 3.0);
		iVol.setElement(4, 4, 1.0 / 3.0);
		iVol.setElement(5, 5, 1.0 / 3.0);
		iVol.setElement(6, 6, 1.0 / 3.0);
		iVol.setElement(7, 7, 1.0 / 3.0);
		iVol.setElement(8, 8, 1.0 / 3.0);
		return iVol;
		
	}
	
	/**
	 * Returns the deviatoric part of the fourth order identity tensor.
	 * @return the deviatoric part of the fourth order identity tensor.
	 */
	public Tensor deviatoricIdentity() {
		Tensor iSym = this.symmetricIdentity();
		Tensor iVol = this.volumetricIdentity();
		return this.sub(iSym, iVol);
	}
	
	/**
	 * Returns the sum of this tensor and t2.
	 * @param t2 the second tensor
	 * @return the sum of this tensor and t2.
	 */
	public final Tensor add2(Tensor t2) {
		IMatrix aux1 = this.toMatrix(this);
		IMatrix aux2 = this.toMatrix(t2);
		IMatrix aux3 = new IMatrix(aux1.getNumRow(), aux1.getNumCol());
		aux3.add(aux1, aux2);
		return this.toTensor(aux3);
	}
	
	/**
	 * Returns the difference of this tensor and t2.
	 * @param t2 the second tensor
	 * @return the difference of this tensor and t2.
	 */
	public final Tensor sub3(Tensor t2) {
		IMatrix aux1 = this.toMatrix(this);
		IMatrix aux2 = this.toMatrix(t2);
		IMatrix aux3 = new IMatrix(aux1.getNumRow(), aux1.getNumCol());
		aux3.sub(aux1, aux2);
		return this.toTensor(aux3);
	}
	
	/**
	 *  Sets the value of this tensor to the sum of this tensor and t2.
	 * @param t2 the second tensor
	 */
	public final void add(Tensor t2) {
		IMatrix aux1 = this.toMatrix(this);
		IMatrix aux2 = this.toMatrix(t2);
		this.tensor.add(aux1, aux2);
	}
	
	/**
	 *  Sets the value of this tensor to the difference of this tensor and t2.
	 * @param t2 the second tensor
	 */
	public final void sub2(Tensor t2) {
		IMatrix aux1 = this.toMatrix(this);
		IMatrix aux2 = this.toMatrix(t2);
		this.tensor.sub(aux1, aux2);
	}
	
	/**
	 * Negates the value of this tensor: this = -this.
	 */
	public final void negate() {
		this.tensor.negate();
	}
	
	/**
	 * Sets the value of this tensor equal to the negation of the Tensor parameter.
	 * @param t1 The source tensor.
	 * @return the negation of the tensor t1.
	 */
	public final Tensor negate(Tensor t1) {
		IMatrix aux1 = this.toMatrix(t1);
		aux1.negate();
		return this.toTensor(aux1);
	}
	
	
	/**
	 * Returns the difference of tensors t1 and t2.
	 * @param t1 the first tensor
	 * @param t2 the second tensor
	 * @return the difference of tensors t1 and t2.
	 */
	public final Tensor sub(Tensor t1, Tensor t2) {
		IMatrix aux1 = this.toMatrix(t1);
		IMatrix aux2 = this.toMatrix(t2);
		IMatrix aux3 = new IMatrix(this.getNumRow(t1), this.getNumCol(t1));
		aux3.sub(aux1, aux2);
		return this.toTensor(aux3);
	}
	
	/**
	 * Returns the kronecker product between the this tensor and the tensor t2. The kronecker product creates higher dimensional objects.
	 * @param t2 The second tensor.
	 * @return The kronecker product.
	 */
	public Tensor kroneckerProduct(Tensor t2) {
		IMatrix aux1 = this.toMatrix(this);
		IMatrix aux2 = this.toMatrix(t2);
		IMatrix aux3 = aux1.kroneckerProduct(aux2);
		return this.toTensor(aux3);
	}
	
	/**
	 * Returns the number of colmuns of the tensor t1.
	 * @param t1 The tensor for which if it desires to know the number of columns when this is represented as a matrix.
	 * @return number of columns of the tensor t1.
	 */
	private int getNumCol(Tensor t1) {
		IMatrix aux1 = this.toMatrix(t1);
		return aux1.getNumCol();
	}

	/**
	 * Returns the number of rows of the tensor t1.
	 * * @param t1 The tensor for which if it desires to know the line number when this is represented as a matrix.
	 * @return number of rows of the tensor t1.
	 */
	private int getNumRow(Tensor t1) {
		IMatrix aux1 = this.toMatrix(t1);
		return aux1.getNumRow();
	}
	
	/**
	 * Returns the value of the scalar multiplication of the scale factor with the this tensor.
	 * @param s the scalar value
	 * @return the value of the scalar multiplication of the scale factor with the this tensor.
	 */
	public final Tensor scale(double s) {
		IMatrix aux1 = this.toMatrix(this);
		aux1.scale(s);
		return this.toTensor(aux1);
	}
	
	/**
	 * Returns all the values of the tensor t1 to zero.
	 * @param t1 the tensor that will be zeroed.
	 * @return all the values of the tensor t1 to zero.
	 */
	public final Tensor setZero(Tensor t1) {
		IMatrix aux1 = this.toMatrix(t1);
		aux1.setZero();
		return this.toTensor(aux1);
	}
	
	
	/**
	 * Returns the scalar product of a second order tensor (this) with another one of first order, resulting in a first order tensor.
	 * @param m2 The first order tensor.
	 * @return the first order tensor.
	 */
	public Tensor ijDOTj(Tensor m2) {
		IMatrix aux1 = this.toMatrix(this);
		IMatrix aux2 = this.toMatrix(m2);
		IMatrix aux3 = new IMatrix(3, 1);
		aux3.mul(aux1, aux2);		
		Tensor result = new Tensor(1);
		result.setElement(0, 0, aux3.getElement(0, 0));
		result.setElement(1, 0, aux3.getElement(1, 0));
		result.setElement(2, 0, aux3.getElement(2, 0));
		return result;
	}
	
}
