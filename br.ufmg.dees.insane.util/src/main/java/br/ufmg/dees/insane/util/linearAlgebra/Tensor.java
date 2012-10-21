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
 * Represented tensors as matrix. The tensor representation follows <P>
 *
 * Second order: Tij    <P>
 *<P>
 *       [ t11 t12 t13 ]<P>
 *       [ t21 t22 t23 ]<P>
 *       [ t31 t32 t33 ]<P>
 *<P>
 * Third order: Tijk <P>
 *<P>
 *       [ t111 t112 t113 | t211 t212 t213 | t311 t312 t313 ] <P>
 *       [ t121 t122 t123 | t221 t222 t223 | t321 t322 t323 ] <P>
 *       [ t131 t132 t133 | t231 t232 t233 | t331 t332 t333 ] <P>
 *<P>
 * Fourth order: Tijkl <P>
 *<P>
 *       [ t1111 t1112 t1113 | t1211 t1212 t1213 | t1311 t1312 t1313 ] <P>
 *       [ t1121 t1122 t1123 | t1221 t1222 t1223 | t1321 t1322 t1323 ] <P>
 *       [ t1131 t1132 t1133 | t1231 t1232 t1233 | t1331 t1332 t1333 ] <P>
 *       [-------------------|-------------------|-------------------] <P>
 *       [ t2111 t2112 t2113 | t2211 t2212 t2213 | t2311 t2312 t2313 ] <P>
 *       [ t2121 t2122 t2123 | t2221 t2222 t2223 | t2321 t2322 t2323 ] <P>
 *       [ t2131 t2132 t2133 | t2231 t2232 t2233 | t2331 t2332 t2333 ] <P>
 *       [-------------------|-------------------|-------------------] <P>
 *       [ t3111 t3112 t3113 | t3211 t3212 t3213 | t3311 t3312 t3313 ] <P>
 *       [ t3121 t3122 t3123 | t3221 t3222 t3223 | t3321 t3322 t3323 ] <P>
 *       [ t3131 t3132 t3133 | t3231 t3232 t3233 | t3331 t3332 t3333 ] <P>
 *<P>
 *<P>
 * Row and column numbering begins with zero.<P>
 * In the operations with tensors, the indices of the first tensor are ijkl and the indices of the second tensor are mnop.<P>
 *
 * @author Jamile Fuina, Samuel Penna, Anderson Renato Vobornik Wolenski
 * @since 22/04/2008
 * @version 19/10/2012, last modified October 2012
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
		this.setOrder(tensor.getOrder());
		this.tensor = new IMatrix(tensor.getTensor());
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
			break;
		case 1:
			this.tensor = new IMatrix(3, 1);
			break;
		case 2:
			this.tensor = new IMatrix(3, 3);
			break;
		case 3:
			this.tensor = new IMatrix(3, 9);
			break;
		case 4:
			this.tensor = new IMatrix(9, 9);
			break;
		case 5:
			this.tensor = new IMatrix(9, 27);
			break;
		case 6:
			this.tensor = new IMatrix(27, 27);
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
		Tensor m = new Tensor(4);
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
		return m;
	}

	/**
	 * Returns the scalar product of a first order tensor with another one of fourth order, resulting in a third order tensor.
	 * 
	 * @param m1 The first order tensor.
	 * @param m2 The fourth order tensor.
	 * @return the third order tensor.
	 */
	public Tensor iDOTimno(Tensor m1, Tensor m2) {
		IMatrix a = new IMatrix(3, 9);
		a.setElement(0, 0, m1.getElement(0, 0));
		a.setElement(1, 1, m1.getElement(0, 0));
		a.setElement(2, 2, m1.getElement(0, 0));
		a.setElement(0, 3, m1.getElement(1, 0));
		a.setElement(1, 4, m1.getElement(1, 0));
		a.setElement(2, 5, m1.getElement(1, 0));
		a.setElement(0, 6, m1.getElement(2, 0));
		a.setElement(1, 7, m1.getElement(2, 0));
		a.setElement(2, 8, m1.getElement(2, 0));
		IMatrix b = new IMatrix(m2.getTensor());
		IMatrix ab = new IMatrix(3, 9);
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
		b.setElement(0, 0, m2.getElement(0, 0));
		b.setElement(1, 0, m2.getElement(1, 0));
		b.setElement(2, 0, m2.getElement(2, 0));
		b.setElement(3, 1, m2.getElement(0, 0));
		b.setElement(4, 1, m2.getElement(1, 0));
		b.setElement(5, 1, m2.getElement(2, 0));
		b.setElement(6, 2, m2.getElement(0, 0));
		b.setElement(7, 2, m2.getElement(1, 0));
		b.setElement(8, 2, m2.getElement(2, 0));		
		IMatrix a = new IMatrix(m1.getTensor());
		IMatrix ab = new IMatrix(9, 3);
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
		IMatrix a = new IMatrix(this.tensor);		
		IMatrix b = new IMatrix(9, 3);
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
		ab.mul(a, b);	
		return this.toTensor(ab);
	}

	/**
	 * Returns the scalar product of a first order tensor (this) with another one of third order, resulting in a second order tensor.
	 * @param m2 The third order tensor.
	 * @return the second order tensor.
	 */
	public Tensor iDOTijk(Tensor m2) {
		IMatrix a = new IMatrix(m2.getTensor());
		IMatrix b = new IMatrix(9, 3);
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
	 * Return the  order this tensor.
	 * 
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

//	/**
//	 * Places the tensor values into this matrix.
//	 * @param t the tensor.
//	 * @return the matrix.
//	 */
//	private IMatrix toMatrix(Tensor t) {
//		IMatrix matrix = new IMatrix(this.tensor);
//		return matrix;
//	}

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
	 * 
	 * The Unit Testing was performed in this method. (OK!!!!)
	 * @return the fourth order symmetric identity tensor.
	 */
	public Tensor symmetricIdentity() {
		Tensor iSym = new Tensor(4);
		iSym.setZero();
		iSym.setValue(1, 1, 1, 1, 1.0);			iSym.setValue(2, 2, 2, 2, 1.0);			 iSym.setValue(3, 3, 3, 3, 1.0);
		iSym.setValue(1, 2, 2, 1, 0.5);			iSym.setValue(2, 1, 1, 2, 0.5);			 iSym.setValue(3, 1, 1, 3, 0.5);
		iSym.setValue(1, 2, 1, 2, 0.5);			iSym.setValue(2, 1, 2, 1, 0.5);  		 iSym.setValue(3, 1, 3, 1, 0.5);
		iSym.setValue(1, 3, 1, 3, 0.5);			iSym.setValue(2, 3, 2, 3, 0.5);  		 iSym.setValue(3, 2, 3, 2, 0.5);
		iSym.setValue(1, 3, 3, 1, 0.5);			iSym.setValue(2, 3, 3, 2, 0.5);  		 iSym.setValue(3, 2, 2, 3, 0.5);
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
	 * 
	 * The Unit Testing was performed in this method. (OK!!!!)
	 * @return The volumetric part of the fourth order identity tensor.
	 */
	public Tensor volumetricIdentity() {
		Tensor iVol = new Tensor(4);
		iVol.setZero();
		iVol.setValue(1, 1, 1, 1, 1.0 / 3.0);
		iVol.setValue(1, 1, 2, 2, 1.0 / 3.0);
		iVol.setValue(1, 1, 3, 3, 1.0 / 3.0);
		iVol.setValue(2, 2, 1, 1, 1.0 / 3.0);
		iVol.setValue(2, 2, 2, 2, 1.0 / 3.0);
		iVol.setValue(2, 2, 3, 3, 1.0 / 3.0);
		iVol.setValue(3, 3, 1, 1, 1.0 / 3.0);
		iVol.setValue(3, 3, 2, 2, 1.0 / 3.0);
		iVol.setValue(3, 3, 3, 3, 1.0 / 3.0);
		return iVol;
	}

	/**
	 * Returns the sum of this tensor and t2.
	 * 
	 * @param t2 the second tensor
	 * @return the sum of this tensor and t2.
	 */
	public final Tensor add2(Tensor t2) {
		IMatrix aux1 = new IMatrix(this.tensor);
		IMatrix aux2 = new IMatrix(t2.getTensor());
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
		Tensor r = new Tensor(t2.getOrder());
		for (int i = 0; i < r.getNumRow(); i++) {
			for (int j = 0; j < r.getNumCol(); j++) {
				double value = this.getElement(i, j) - t2.getElement(i, j);
				r.setElement(i, j, value);
			}
		}
		return r;
	}

	/**
	 *  Sets the value of this tensor to the sum of this tensor and t2.
	 * @param t2 the second tensor
	 */
	public final void add(Tensor t2) {
		IMatrix aux1 = new IMatrix(this.getTensor());
		IMatrix aux2 = new IMatrix(t2.getTensor());
		this.tensor.add(aux1, aux2);
	}

	/**
	 *  Sets the value of this tensor to the difference of this tensor and t2.
	 * @param t2 the second tensor
	 */
	public final void sub2(Tensor t2) {
		IMatrix aux1 = new IMatrix(this.tensor);
		IMatrix aux2 = new IMatrix(t2.getTensor());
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
		IMatrix aux1 = new IMatrix(t1.getTensor());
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
		IMatrix aux1 = new IMatrix(t1.getTensor());
		IMatrix aux2 = new IMatrix(t2.getTensor());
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
		IMatrix aux1 = new IMatrix(this.tensor);
		IMatrix aux2 = new IMatrix(t2.getTensor());
		IMatrix aux3 = aux1.kroneckerProduct(aux2);
		return this.toTensor(aux3);
	}

	/**
	 * Returns the number of colmuns of the tensor t1.
	 * @param t1 The tensor for which if it desires to know the number of columns when this is represented as a matrix.
	 * @return number of columns of the tensor t1.
	 */
	private int getNumCol(Tensor t1) {
		return t1.getTensor().getNumCol();
	}

	/**
	 * Returns the number of rows of the tensor t1.
	 * * @param t1 The tensor for which if it desires to know the line number when this is represented as a matrix.
	 * @return number of rows of the tensor t1.
	 */
	private int getNumRow(Tensor t1) {
		return t1.getTensor().getNumRow();
	}

	/**
	 * Returns the number of colmuns of this tensor.
	 * @return number of columns of this tensor.
	 */
	public int getNumCol() {
		return this.tensor.getNumCol();
	}

	/**
	 * Returns the number of rows of this tensor.
	 * @return number of rows of this tensor.
	 */
	public int getNumRow() {
		return this.tensor.getNumRow();
	}

	/**
	 * Returns the value of the scalar multiplication of the scale factor with the this tensor.
	 * 
	 * @param s The scalar value
	 * @return The value of the scalar multiplication of the scale factor with the this tensor.
	 */
	public final Tensor scale(double s) {
		this.tensor.scale(s);
		return this;
	}

	/**
	 * Returns the value of the scalar multiplication of the scale factor with the this tensor.
	 * 
	 * @param s The scalar value
	 * @return The value of the scalar multiplication of the scale factor with the this tensor.
	 */
	public final Tensor scale2(double s) {
		Tensor r = new Tensor(this.getOrder());
		r.setTensor(this.getTensor());
		r.scale(s);
		return r;
	}

	/**
	 * Returns all the values of the tensor t1 to zero.
	 * 
	 * @param t1 the tensor that will be zeroed.
	 * @return all the values of the tensor t1 to zero.
	 */
	public final Tensor setZero(Tensor t1) {
		t1.getTensor().setZero();
		return t1;
	}

	/**
	 * Returns all the values of the tensor t1 to zero.
	 */
	public final void setZero() {
		this.getTensor().setZero();
	}

	/**
	 * Returns the scalar product of a second order tensor (this) with another one of first order, resulting in a first order tensor.
	 * @param m2 The first order tensor.
	 * @return the first order tensor.
	 */
	public Tensor ijDOTj(Tensor m2) {
		IMatrix aux1 = new IMatrix(this.tensor);
		IMatrix aux2 = new IMatrix(m2.getTensor());
		IMatrix aux3 = new IMatrix(3, 1);
		aux3.mul(aux1, aux2);		
		Tensor result = new Tensor(1);
		result.setElement(0, 0, aux3.getElement(0, 0));
		result.setElement(1, 0, aux3.getElement(1, 0));
		result.setElement(2, 0, aux3.getElement(2, 0));
		return result;
	}

	/**
	 * This method return the result of a product between two second order tensor resulting in a fourth order tensor: Rijkl = Pij x Qkl.
	 * @param m2 a second order tensor.
	 * @return a fourth order tensor.
	 */
	public Tensor ijVECklSYM(Tensor m2) {
		Tensor r = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 0.5 * (this.getValue(i, k) * m2.getValue(j, l) + this.getValue(i, l) * m2.getValue(j, k));
						r.setValue(i, j, k, l, value);
					}
				}
			}
		}
		return r;
	}

	/**
	 * This method return the result of a product between two second order tensor resulting in a fourth order tensor: Rijkl = Pij x Qkl.
	 * @param m2 a second order tensor.
	 * @return a fourth order tensor.
	 */
	public Tensor ikDOTkj(Tensor m2) {
		Tensor r = new Tensor(2);
		for (int i = 0; i < this.getNumRow(); i++) {
			for (int j = 0; j < this.getNumCol(); j++) {
				for (int k = 0; k < this.getNumRow(); k++) {
					r.setElement(i, j, r.getElement(i, j) + this.getElement(i, k) * m2.getElement(k, j));
				}
			}
		}
		return r;
	}

	/**
	 * This method return the result of a product between two fourth order tensor resulting in a fourth order tensor: Rijkl = Pijnm x Qnmkl.
	 * @param t a fourth order tensor.
	 * @return a fourth order tensor.
	 */
	public Tensor ijnmDOTnmkl(Tensor t) {
		Tensor r = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 0.0;
						for (int n = 1; n <= 3; n++) {
							for (int m = 1; m <= 3; m++) {
								value += this.getValue(i, j, n, m) * t.getValue(n, m, k, l);
							}
						}
						r.setValue(i, j, k, l, value);
					}
				}
			}
		}
		return r;
	}


	/**
	 * This method return the result of a dot product between a fifth order tensor and a second
	 * order tensor resulting in a third order tensor: Rmij = Pmijkl x Qkl.
	 * @param m2 a third order tensor.
	 * @return a third order tensor.
	 */
	public Tensor mijklDOTkl(Tensor m2) {
		Tensor r = new Tensor(3);
		IMatrix aux = new IMatrix(3, 9);
		aux.setZero();
		for (int a = 0; a < 3; a++) {
			for (int b = 0; b < 3; b++) {
				double v1 = 0.0;
				double v2 = 0.0;
				double v3 = 0.0;
				for (int c = 0; c < 3; c++) {
					for (int d = 0; d < 3; d++) {
						v1 = v1 + this.getElement(3 * a + c, 3 * b + d) * m2.getElement(c, d);
						v2 = v2 + this.getElement(3 * a + c, 3 * b + d + 9) * m2.getElement(c, d);
						v3 = v3 + this.getElement(3 * a + c, 3 * b + d + 18) * m2.getElement(c, d);
					}
				}
				aux.setElement(a, b, v1);
				aux.setElement(a, b + 3, v2);
				aux.setElement(a, b + 6, v3);
			}
		}
		r.setTensor(aux);
		return r;
	}

	/**
	 * This method return the result of a product between two third order tensors resulting in a
	 * sixth order tensor: Rnmijkl = Pmij x Qnkl.
	 * @param m2 a third order tensor.
	 * @return a sixth order tensor.
	 */
	public Tensor mijVECnkl(Tensor m2) {
		Tensor r = new Tensor(6);
		IMatrix p1 = this.thirdOrderToVector(1);
		IMatrix p2 = this.thirdOrderToVector(2);
		IMatrix p3 = this.thirdOrderToVector(3);

		IMatrix q1 = m2.thirdOrderToVector(1);
		IMatrix q2 = m2.thirdOrderToVector(2);
		IMatrix q3 = m2.thirdOrderToVector(3);
		q1.transpose();
		q2.transpose();
		q3.transpose();

		IMatrix aux = new IMatrix(27, 27);
		aux.setZero();
		int l = 0;
		int c = 0;
		int contC = 0;
		int contL = 0;
		for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 9; j++) {
				aux.setElement(l + 3 * contL, c + 3 * contC, p1.getElement(i, 0) * q1.getElement(0, j));
				aux.setElement(l + 3 * contL, c + 3 * contC + 9, p1.getElement(i, 0) * q2.getElement(0, j));
				aux.setElement(l + 3 * contL, c + 3 * contC + 18, p1.getElement(i, 0) * q3.getElement(0, j));

				aux.setElement(l + 3 * contL + 9, c + 3 * contC, p2.getElement(i, 0) * q1.getElement(0, j));
				aux.setElement(l + 3 * contL + 9, c + 3 * contC + 9, p2.getElement(i, 0) * q2.getElement(0, j));
				aux.setElement(l + 3 * contL + 9, c + 3 * contC + 18, p2.getElement(i, 0) * q3.getElement(0, j));

				aux.setElement(l + 3 * contL + 18, c + 3 * contC, p3.getElement(i, 0) * q1.getElement(0, j));
				aux.setElement(l + 3 * contL + 18, c + 3 * contC + 9, p3.getElement(i, 0) * q2.getElement(0, j));
				aux.setElement(l + 3 * contL + 18, c + 3 * contC + 18, p3.getElement(i, 0) * q3.getElement(0, j));

				if (c == 2) {
					c = 0;
					if (l == 2) {
						l = 0;
					} else {
						l += 1;
					}
				} else {
					c += 1;
				}
			}
			if (contC == 2) {
				contC = 0;
				if (contL == 2) {
					contL = 0;
				} else {
					contL++;
				}
			} else {
				contC++;
			}
		}
		r.setTensor(aux);

		return r;
	}

	/**
	 * This method return the result of a dot product between a second order tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl = Pnm x Qnmijkl.
	 * @param m2 a sixth order tensor.
	 * @return a sixth order tensor.
	 */
	public Tensor ijklpqDOTmpq(Tensor m2) {
		Tensor r = new Tensor(5);

		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						for (int n = 1; n <= 3; n++) {
							double value = 0.0;
							for (int p = 1; p <= 3; p++) {
								for (int q = 1; q <= 3; q++) {
									value += this.getValue(i, j, k, l) * m2.getValue(n, p, q);
								}
							}
							r.setValue(n, i, j, k, l, value);
						}
					}
				}
			}
		}
		return r;
	}

	/**
	 * This method return the result of a dot product between a second order tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl = Pnm x Qnmijkl.
	 * @param m2 a sixth order tensor.
	 * @return a sixth order tensor.
	 */
	public Tensor nmDOTnmijkl(Tensor m2) {
		Tensor r = new Tensor(4);
		int p = 0;
		int q = 0;
		for (int n = 0; n < 9; n++) {
			p = n;
			for (int m = 0; m < 9; m++) {
				q = m;
				for (int i = 0; i < 3; i++) {
					for (int j = 0; j < 3; j++) {
						double aux1 = r.getElement(n, m);
						double aux2 = this.getElement(i, j);
						double aux3 = m2.getElement(p, q);
						r.setElement(n, m, aux1 + aux2 * aux3);
						q += 9;
					}
					p += 9;
					q = m;
				}
				p = n;
			}
			p = 0;
		}
		return r;
	}

	/**
	 * This method return the result of a dot product between a second order tensor and a sixth order tensor resulting in a fourth order tensor: Rijkl = Pnm x Qnmijkl.
	 * @param m2 a sixth order tensor.
	 * @return a sixth order tensor.
	 */
	public Tensor pqijklDOTpq(Tensor m2) {
		Tensor r = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 0.0;
						for (int p = 1; p <= 3; p++) {
							for (int q = 1; q <= 3; q++) {
								value += this.getValue(p, q, i, j, k, l) * m2.getValue(p, q);
								r.setValue(i, j, k, l, value);
							}
						}
					}
				}
			}
		}
		return r;
	}

	/**
	 * This method return the result of a kronecker product between a fourth order tensor and a second order tensor resulting in a sixth order tensor: Rnmijkl = Qijkl x Pnm.
	 * @param p a second order tensor.
	 * @return r sixth order tensor.
	 */
	public Tensor ijklVECnm(Tensor p) {
		Tensor r = new Tensor(6);
		int row = 0;
		int col = 0;
		for (int n = 0; n < 3; n++) {
			for (int m = 0; m < 3; m++) {
				for (int i = 0; i < this.getNumRow(); i++) {
					for (int j = 0; j < this.getNumCol(); j++) {
						r.setElement(i + row, j + col, this.getElement(i, j) * p.getElement(n, m));
					}
				}
				col += 9;
				if (col == r.getNumCol()) {
					col = 0;
				}
			}
			row += 9;
		}
		return r;
	}


	/**
	 * @param p tensor
	 * @return tensor.
	 */
	public Tensor ikVECjl(Tensor p) {
		Tensor r = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int k = 1; k <= 3; k++) {
				for (int j = 1; j <= 3; j++) {
					for (int l = 1; l <= 3; l++) {
						r.setValue(i, j, k, l, this.getValue(i, k) * p.getValue(j, l));
					}
				}
			}
		}
		return r;
	}

	/**
	 * This method return the result of a kronecker product between two tensors.
	 * @param p a second order tensor.
	 * @return r the result tensor.
	 */
	public Tensor kronecker(Tensor p) {
		Tensor r = new Tensor(this.getOrder() * p.getOrder());
		int row = 0;
		int col = 0;
		for (int n = 0; n < p.getNumRow(); n++) {
			for (int m = 0; m < p.getNumCol(); m++) {
				for (int i = 0; i < this.getNumRow(); i++) {
					for (int j = 0; j < this.getNumCol(); j++) {
						r.setElement(i + row, j + col, this.getElement(i, j) * p.getElement(n, m));
					}
				}
				col += this.getNumCol();
				if (col == r.getNumCol()) {
					col = 0;
				}
			}
			row += 9;
		}
		return r;
	}


	/**
	 * This method transform a second order tensor in a column matrix in accordance with the tensor definition.
	 * Enter the tensor T:
	 *     [t11 t12 t13]
	 * T = [t21 t22 t23]
	 *     [t31 t32 t33]
	 * returns the column matrix v:
	 *     [t11]
	 *     [t12]
	 *     [t13]
	 *     [t21]
	 * v = [t22]
	 *     [t23]
	 *     [t31]
	 *     [t32]
	 *     [t33]
	 * 
	 * @return a column matrix.
	 */
	public IMatrix secondOrderToVector() {
		IMatrix r = new IMatrix(9, 1);
		r.setZero();
		if (this.order == 2) {
			r.setElement(0, 0, this.getElement(0, 0));
			r.setElement(1, 0, this.getElement(0, 1));
			r.setElement(2, 0, this.getElement(0, 2));
			r.setElement(3, 0, this.getElement(1, 0));
			r.setElement(4, 0, this.getElement(1, 1));
			r.setElement(5, 0, this.getElement(1, 2));
			r.setElement(6, 0, this.getElement(2, 0));
			r.setElement(7, 0, this.getElement(2, 1));
			r.setElement(8, 0, this.getElement(2, 2));
		} else {
			return null;
		}
		return r;
	}

	/**                                                                                                                                           
	 * This method transform a "sub" second order tensor of a third order tensor in a column matrix in accordance with the tensor definition.    
	 * Enter the tensor third order Tmij:                                                                                                        
	 *                                                                                                                                           
	 *             n=1              n=2             n=3                                                                                          
	 *       ______________   ______________   ______________                                                                                    
	 *     [ t111 t112 t113 | t211 t212 t213 | t311 t312 t313 ]                                                                                  
	 * T = [ t121 t122 t123 | t221 t222 t223 | t321 t322 t323 ]                                                                                  
	 *     [ t131 t132 t133 | t231 t232 t233 | t331 t332 t333 ]                                                                                  
	 *                                                                                                                                           
	 *                                                                                                                                           
	 * returns the column matrix v respective to the parameter n:                                                                                
	 *                                                                                                                                           
	 *    if  n = 1         if  n = 2        if  n = 3                                                                                           
	 *     [t111]            [t211]           [t311]                                                                                             
	 *     [t112]            [t212]           [t312]                                                                                             
	 *     [t113]            [t213]           [t313]                                                                                             
	 *     [t121]            [t221]           [t321]                                                                                             
	 * v = [t122]  ;     v = [t222]  ;    v = [t322]  ;                                                                                         
	 *     [t123]            [t223]           [t323]                                                                                             
	 *     [t131]            [t231]           [t331]                                                                                             
	 *     [t132]            [t232]           [t332]                                                                                             
	 *     [t133]            [t233]           [t333]                                                                                             
	 *                                                                                                                                           
	 * @param n index
	 * @return a column matrix. 
	 */
	public IMatrix thirdOrderToVector(int n) {
		IMatrix r = new IMatrix(9, 1);
		r.setZero();
		if (this.order == 3) {
			r.setElement(0, 0, this.getElement(0, 0 + 3 * n - 3));
			r.setElement(1, 0, this.getElement(0, 1 + 3 * n - 3));
			r.setElement(2, 0, this.getElement(0, 2 + 3 * n - 3));
			r.setElement(3, 0, this.getElement(1, 0 + 3 * n - 3));
			r.setElement(4, 0, this.getElement(1, 1 + 3 * n - 3));
			r.setElement(5, 0, this.getElement(1, 2 + 3 * n - 3));
			r.setElement(6, 0, this.getElement(2, 0 + 3 * n - 3));
			r.setElement(7, 0, this.getElement(2, 1 + 3 * n - 3));
			r.setElement(8, 0, this.getElement(2, 2 + 3 * n - 3));
		} else {
			return null;
		}
		return r;
	}

	/**
	 * Return the IMatrix.
	 * @return the tensor the IMatrix.
	 */
	public IMatrix getTensor() {
		return tensor;
	}

	/**
	 * Set the IMatrix to tensor.
	 * @param tensor the tensor to set
	 */
	public void setTensor(IMatrix tensor) {
		int numRow = tensor.getNumRow();
		int numCol = tensor.getNumCol();
		for (int i = 0; i < numRow; i++) {
			for (int j = 0; j < numCol; j++) {
				this.tensor.setElement(i, j, tensor.getElement(i, j));
			}
		}
	}

	/** Set a value in a zero order tensor: T = [...].
	 * @param value the value to be set
	 */
	public void setValue(double value) {
		this.tensor.setElement(0, 0, value);
	}


	/** Set a value in a specified position in a first order tensor: Ti = [...|...|...].
	 * @param i position i=1,2,3;
	 * @param value value
	 */
	public void setValue(int i, double value) {
		this.tensor.setElement(i - 1, 0, value);
	}

	/** Set a value in a specified position in a second order tensor (Tij).
	 * @param i position i = 1,2,3;
	 * @param j position j = 1,2,3;
	 * @param value value.
	 */
	public void setValue(int i, int j, double value) {
		this.tensor.setElement(i - 1, j - 1, value);
	}

	/** Set a value in a specified position in a third order tensor (Tnij).
	 * @param n position n = 1,2,3;
	 * @param i position i = 1,2,3;
	 * @param j position j = 1,2,3;
	 * @param value value.
	 */
	public void setValue(int n, int i, int j, double value) {
		int contN = 0;
		if (n == 1) {
			contN = 0;
		} else if (n == 2) {
			contN = 3;
		} else if (n == 3) {
			contN = 6;
		}
		this.tensor.setElement(i - 1, (j - 1) + contN, value);
	}

	/** Set a value in a specified position in a fourth order tensor (Tijkl).
	 * @param i position i = 1,2,3;
	 * @param j position j = 1,2,3;
	 * @param k position k = 1,2,3;
	 * @param l position l = 1,2,3;
	 * @param value value.
	 */
	public void setValue(int i, int j, int k, int l, double value) {
		int contI = 0;
		if (i == 1) {
			contI = 0;
		} else if (i == 2) {
			contI = 3;
		} else if (i == 3) {
			contI = 6;
		}
		int contJ = 0;
		if (j == 1) {
			contJ = 0;
		} else if (j == 2) {
			contJ = 3;
		} else if (j == 3) {
			contJ = 6;
		}
		this.tensor.setElement((k - 1) + contI, (l - 1) + contJ, value);
	}

	/** Set a value in a specified position in a fifth order tensor (Tnijkl).
	 * @param n index.
	 * @param i position n = 1,2,3;
	 * @param j position j = 1,2,3;
	 * @param k position k = 1,2,3;
	 * @param l position l = 1,2,3;
	 * @param value value.
	 */
	public void setValue(int n, int i, int j, int k, int l, double value) {
		int contN = 0;
		if (n == 1) {
			contN = 0;
		} else if (n == 2) {
			contN = 9;
		} else if (n == 3) {
			contN = 18;
		}
		int contI = 0;
		if (i == 1) {
			contI = 0;
		} else if (i == 2) {
			contI = 3;
		} else if (i == 3) {
			contI = 6;
		}
		int contJ = 0;
		if (j == 1) {
			contJ = 0;
		} else if (j == 2) {
			contJ = 3;
		} else if (j == 3) {
			contJ = 6;
		}
		this.tensor.setElement((k - 1) + contI, (l - 1) + contJ + contN, value);
	}

	/** Set a value in a specified position in a sixth order tensor (Tnmijkl).
	 * @param n position n = 1,2,3;
	 * @param m position m = 1,2,3;
	 * @param i position i = 1,2,3;
	 * @param j position j = 1,2,3;
	 * @param k position k = 1,2,3;
	 * @param l position l = 1,2,3;
	 * @param value value.
	 */
	public void setValue(int n, int m, int i, int j, int k, int l, double value) {
		int contN = 0;
		if (n == 1) {
			contN = 0;
		} else if (n == 2) {
			contN = 9;
		} else if (n == 3) {
			contN = 18;
		}
		int contM = 0;
		if (m == 1) {
			contM = 0;
		} else if (m == 2) {
			contM = 9;
		} else if (m == 3) {
			contM = 18;
		}
		int contI = 0;
		if (i == 1) {
			contI = 0;
		} else if (i == 2) {
			contI = 3;
		} else if (i == 3) {
			contI = 6;
		}
		int contJ = 0;
		if (j == 1) {
			contJ = 0;
		} else if (j == 2) {
			contJ = 3;
		} else if (j == 3) {
			contJ = 6;
		}
		this.tensor.setElement((k - 1) + contI + contM, (l - 1) + contJ + contN, value);
	}

	/** Return a value of an order zero tensor.
	 * @return value.
	 */
	public double getValue() {
		return this.tensor.getElement(0, 0);
	}

	/**
	 * Return a value in a specified position.
	 * @param i index
	 * @return value
	 */
	public double getValue(int i) {
		return this.tensor.getElement(i - 1, 0);
	}

	/**Return a value in a specified position.
	 * @param i index
	 * @param j index
	 * @return value.
	 */
	public double getValue(int i, int j) {
		return this.tensor.getElement(i - 1, j - 1);
	}

	/**
	 * Return a value in a specified position.
	 * @param n index
	 * @param i index
	 * @param j index
	 * @return value.
	 */
	public double getValue(int n, int i, int j) {
		int contN = 0;
		if (n == 1) {
			contN = 0;
		} else if (n == 2) {
			contN = 3;
		} else if (n == 3) {
			contN = 6;
		}
		return this.tensor.getElement(i - 1, (j - 1) + contN);
	}

	/**Return a value in a specified position.
	 * @param i index
	 * @param j index
	 * @param k index
	 * @param l index
	 * @return value.
	 */
	public double getValue(int i, int j, int k, int l) {
		int contI = 0;
		if (i == 1) {
			contI = 0;
		} else if (i == 2) {
			contI = 3;
		} else if (i == 3) {
			contI = 6;
		}
		int contJ = 0;
		if (j == 1) {
			contJ = 0;
		} else if (j == 2) {
			contJ = 3;
		} else if (j == 3) {
			contJ = 6;
		}
		return this.tensor.getElement((k - 1) + contI, (l - 1) + contJ);
	}

	/**Return a value in a specified position.
	 * @param n index
	 * @param i index
	 * @param j index
	 * @param k index
	 * @param l index
	 * @return value
	 */
	public double getValue(int n, int i, int j, int k, int l) {
		int contN = 0;
		if (n == 1) {
			contN = 0;
		} else if (n == 2) {
			contN = 9;
		} else if (n == 3) {
			contN = 18;
		}
		int contI = 0;
		if (i == 1) {
			contI = 0;
		} else if (i == 2) {
			contI = 3;
		} else if (i == 3) {
			contI = 6;
		}
		int contJ = 0;
		if (j == 1) {
			contJ = 0;
		} else if (j == 2) {
			contJ = 3;
		} else if (j == 3) {
			contJ = 6;
		}
		return this.tensor.getElement((k - 1) + contI, (l - 1) + contJ + contN);
	}

	/**
	 * Return a value in a specified position.
	 * @param n index
	 * @param m index
	 * @param i index
	 * @param j index
	 * @param k index
	 * @param l index
	 * @return value.
	 */
	public double getValue(int n, int m, int i, int j, int k, int l) {
		int contN = 0;
		if (n == 1) {
			contN = 0;
		} else if (n == 2) {
			contN = 9;
		} else if (n == 3) {
			contN = 18;
		}
		int contM = 0;
		if (m == 1) {
			contM = 0;
		} else if (m == 2) {
			contM = 9;
		} else if (m == 3) {
			contM = 18;
		}
		int contI = 0;
		if (i == 1) {
			contI = 0;
		} else if (i == 2) {
			contI = 3;
		} else if (i == 3) {
			contI = 6;
		}
		int contJ = 0;
		if (j == 1) {
			contJ = 0;
		} else if (j == 2) {
			contJ = 3;
		} else if (j == 3) {
			contJ = 6;
		}
		return this.tensor.getElement((k - 1) + contI + contM, (l - 1) + contJ + contN);
	}


	//------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	// New tensorial operations used for Microplanes Unified Models. The Unit Test went to realized in all methods.
	//------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	/**
	 * Returns the contractions between a third order tensor with another third order tensor, resulting in a fourth order tensor.
	 * 
	 * The Unit Testing was performed in this method. (1-OK!!!!)
	 * @param t3 The third order tensor.
	 * @return The fourth order tensor.
	 */
	public Tensor pijDOTpkl(Tensor t3) {
		Tensor t4 = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {		
						double value = 0.0;
						for (int p = 1; p <= 3; p++) {
							value += this.getValue(p, i, j) * t3.getValue(p, k, l);
						}
						t4.setValue(i, j, k, l, value);
					}
				}
			}
		}
		return t4;
	}

	/**
	 * Returns the contractions between a third order tensor with another first order tensor, resulting in a second order tensor.
	 * 
	 * Unit testing performed in this method. (2-OK!!!!)
	 * @param t1 The first order tensor.
	 * @return The second order tensor.
	 */
	public Tensor pijDOTp(Tensor t1) {
		Tensor t2 = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 0.0;
				for (int p = 1; p <= 3; p++) {
					value +=  this.getValue(p, i, j) * t1.getValue(p);
				}
				t2.setValue(i, j, value);
			}
		}
		return t2;
	}

	/**
	 * Returns the contractions between a first order tensor with another third order tensor, resulting in a second order tensor.
	 * 
	 * Unit testing performed in this method. (OK!!!!) VER!!!!!!
	 * @param t3 The third order tensor.
	 * @return The second order tensor.
	 */
	public Tensor pDOTpkl(Tensor t3) {
		Tensor t2 = new Tensor(2);
		for (int k = 1; k <= 3; k++) {
			for (int l = 1; l <= 3; l++) {
				double value = 0.0;
				for (int p = 1; p <= 3; p++) {
					value +=  this.getValue(p) * t3.getValue(p, k, l);
				}
				t2.setValue(k, l, value);
			}
		}
		return t2;
	}

	/**
	 * Returns the contractions between a fourth order tensor with another first order tensor, resulting in a third order tensor.
	 * 
	 * Unit testing performed in this method. (3-OK!!!!)
	 * @param t4 The fourth order tensor.
	 * @return The third order tensor.
	 */
	public Tensor iDOTijkl(Tensor t4) {
		Tensor t3 = new Tensor(3);
		for (int j = 1; j <= 3; j++) {
			for (int k = 1; k <= 3; k++) {
				for (int l = 1; l <= 3; l++) {
					double value = 0.0;
					for (int i = 1; i <= 3; i++) {
						value +=  this.getValue(i) * t4.getValue(i, j, k, l);
					}
					t3.setValue(j, k, l, value);
				}
			}
		}
		return t3;
	}

	/**
	 * Returns the contractions between a fourth order tensor with another first order tensor, resulting in a transpose third order tensor.
	 * 
	 * The Unit Testing was performed in this method. (4-OK!!!!)
	 * @param t1 The first order tensor.
	 * @return The transpose third order tensor.
	 */
	public Tensor ijklDOTl(Tensor t1) {
		Tensor t3 = new Tensor(3);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					double value = 0.0;
					for (int l = 1; l <= 3; l++) {
						value +=  this.getValue(i, j, k, l) * t1.getValue(l);
					}
					t3.setValue(i, j, k, value);
				}
			}
		}
		return t3;
	}

	/**
	 * Returns the contractions between a first order tensor with another first order tensor, resulting in a zero order tensor.
	 * 
	 * The Unit Testing was performed in this method. (5-OK!!!!) Its method is equal the method iDOTi
	 * @param t1 The first order tensor.
	 * @return The zero order tensor.
	 */
	public Tensor pDOTp(Tensor t1) {
		Tensor t0 = new Tensor(0);
		double value = 0.0;
		for (int p = 1; p <= 3; p++) {
			value +=  this.getValue(p) * t1.getValue(p);
		}
		t0.setValue(value);
		return t0;
	}

	/**
	 * Returns the contractions between a second order tensor with another second order tensor, resulting in a first order tensor.
	 * 
	 * The Unit Testing was performed in this method. (6-OK!!!!) Its method is equal the method ijDOTij
	 * @param t2 The second order tensor.
	 * @return The zero order tensor.
	 */
	public Tensor ijDOTji(Tensor t2) {
		Tensor t0 = new Tensor(0);
		double value = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				value +=  this.getValue(i, j) * t2.getValue(j, i);
			}
		}
		t0.setValue(value);
		return t0;
	}
	
	/**
	 * Returns the contractions between a third order tensor with another second order tensor, resulting in a first order tensor.
	 * 
	 * The Unit Testing was performed in this method. (7-OK!!!!) Its method is equal the method ijkDOTij
	 * @param t2 The second order tensor.
	 * @return The first order tensor.
	 */
	public Tensor ijkDOTji(Tensor t2) {
		Tensor t1 = new Tensor(1);
		for (int k = 1; k <= 3; k++) {
			double value = 0.0;
			for (int j = 1; j <= 3; j++) {
				for (int i = 1; i <= 3; i++) {
					value +=  this.getValue(i, j, k) * t2.getValue(j, i);
				}
			}
			t1.setValue(k, value);
		}
		return t1;
	}

	/**
	 * Returns the Deviatoric part of the Fourth Order Tensor.
	 * 
	 * The Unit Testing was performed in this method. (8-OK!!!!) Its method is equal the method "deviatoricIdentity()"
	 * @return The Deviatoric part of the the Fourth Order Tensor.
	 */
	public Tensor deviatoricFourOrderTensor() {
		Tensor iDev = new Tensor(4);
		iDev.setZero();
		iDev.setValue(1, 1, 1, 1, +2.0 / 3.0);  iDev.setValue(2, 2, 1, 1, -1.0 / 3.0);   iDev.setValue(3, 3, 1, 1, -1.0 / 3.0);
		iDev.setValue(1, 1, 2, 2, -1.0 / 3.0);  iDev.setValue(2, 2, 2, 2, +2.0 / 3.0);   iDev.setValue(3, 3, 2, 2, -1.0 / 3.0);
		iDev.setValue(1, 1, 3, 3, -1.0 / 3.0);  iDev.setValue(2, 2, 3, 3, -1.0 / 3.0);   iDev.setValue(3, 3, 3, 3, +2.0 / 3.0);
		iDev.setValue(1, 2, 1, 2, 0.5);			iDev.setValue(2, 1, 1, 2, 0.5);   		iDev.setValue(3, 1, 1, 3, 0.5);
		iDev.setValue(1, 2, 2, 1, 0.5); 		iDev.setValue(2, 1, 2, 1, 0.5);   		iDev.setValue(3, 1, 3, 1, 0.5);
		iDev.setValue(1, 3, 1, 3, 0.5); 		iDev.setValue(2, 3, 2, 3, 0.5);   		iDev.setValue(3, 2, 2, 3, 0.5);
		iDev.setValue(1, 3, 3, 1, 0.5);  		iDev.setValue(2, 3, 3, 2, 0.5);   		iDev.setValue(3, 2, 3, 2, 0.5);
		return iDev;
	}
	
//	/**
//	 * Returns the Deviatoric part of the Fourth Order Tensor.
//	 * 
//	 * The Unit Testing was performed in this method. (8-OK!!!!) Its method is equal the method "deviatoricIdentity()"
//	 * @return The Deviatoric part of the the Fourth Order Tensor.
//	 */
//	public Tensor deviatoricFourOrderTensor() {
//		Tensor iDev = new Tensor(4);
//		iDev.setZero();
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				for (int k = 1; k <= 3; k++) {
//					for (int l = 1; l <= 3; l++) {
//						if (i == j & k == l & j == k) {
//							iDev.setValue(i, j, k, l, +2.0 / 3.0);
//						} else {
//							if (i == j & k == l & j != k) {
//								iDev.setValue(i, j, k, l, -1.0 / 3.0);
//							} else {
//								if (i == k & j == l | i == l & j == k) {
//									iDev.setValue(i, j, k, l, 0.5);
//								}
//							}
//						}
//					}
//				}
//			}
//		}
//		return iDev;
//	}
	
	//------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	// The Unit Test didn't went to realized in next methods.
	//------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	/**
	 * This method return the result of a product between two second order tensor resulting in a fourth order tensor: Rijkl = Pij x Qkl.
	 * 
	 * The Unit Testing was performed in this method. (OK!!!!) Its method is equal the method "ijVECkl" ! Excluded ijVECkl.
	 * @param m2 The second order tensor.
	 * @return The fourth order tensor.
	 */
	public Tensor ijVECkl2(Tensor m2) {
		Tensor r = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = this.getValue(i, j) * m2.getValue(k, l);
						r.setValue(i, j, k, l, value);
					}
				}
			}
		}
		return r;
	}

	/**
	 * Returns the scalar product of a fourth order tensor with another one of second order, resulting in a second order tensor.
	 * 
	 * @param m2 The second third order tensor.
	 * @return The second order tensor.
	 */
	public Tensor ijklDOTkl(Tensor m2) {
		Tensor m = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 0.0;
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						value += this.getValue(i, j, k, l) * m2.getValue(k, l);
					}
				}
				m.setValue(i, j, value);
			}
		}
		return m;
	}
	
	/**
	 * Returns the scalar product of a fourth order tensor with another one of second order, resulting in a second order tensor.
	 * 
	 * @param m2 The second third order tensor.
	 * @return the second order tensor.
	 */
	public Tensor klDOTklij(Tensor m2) {
		Tensor m = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 0.0;
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						value += this.getValue(i, j, k, l) * m2.getValue(i, j);
					}
				}
				m.setValue(i, j, value);
			}
		}
		return m;
	}

	//------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	// The next methods are duplicated.
	//------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	/**
	 * Returns the scalar product of a first order tensor (this) with another one of first order, resulting in a zero order tensor.
	 * @param m2 The first order tensor.
	 * @return the zero order tensor.
	 */
	public Tensor iDOTi(Tensor m2) {
		IMatrix a = new IMatrix(this.tensor);
		a.transpose();
		IMatrix b = new IMatrix(m2.getTensor());
		IMatrix ab = new IMatrix(1, 1);
		ab.mul(a, b);	
		Tensor res = new Tensor(0);
		res.setTensor(ab);
		return res;
	}
	
	/**
	 * Returns the scalar product of a second order tensor (this) with another one of second order, resulting in a zero order tensor.
	 * @param m2 The second order tensor.
	 * @return the zero order tensor.
	 */
	public Tensor ijDOTij(Tensor m2) {
		double sum = 0.0;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				sum = sum + this.getElement(i, j) * m2.getElement(i, j);
			}
		}
		Tensor result = new Tensor(0);
		result.setElement(0, 0, sum);
		return result;
	}
	
	/**
	 * Returns the scalar product of a third order tensor (this) with another one of second order, resulting in a first order tensor.
	 * 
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
	 * This method return the result of a product between two second order tensor resulting in a fourth order tensor: Rijkl = Pij x Qkl.
	 * 
	 * @param m2 a second order tensor.
	 * @return a fourth order tensor.
	 */
	public Tensor ijVECkl(Tensor m2) { // Its method is equal the ijVECkl2. Excluded!
		Tensor r = new Tensor(4);
		IMatrix p = this.secondOrderToVector();
		IMatrix q = m2.secondOrderToVector();
		q.transpose();

		IMatrix aux = new IMatrix(p.getNumRow(), q.getNumCol());
		aux.setZero();
		int l = 0;
		int c = 0;
		int contC = 0;
		int contL = 0;
		for (int i = 0; i < p.getNumRow(); i++) {
			for (int j = 0; j < q.getNumCol(); j++) {
				aux.setElement(l + 3 * contL, c + 3 * contC, p.getElement(i, 0) * q.getElement(0, j));
				if (c == 2) {
					c = 0;
					if (l == 2) {
						l = 0;
					} else {
						l += 1;
					}
				} else {
					c += 1;
				}
			}
			if (contC == 2) {
				contC = 0;
				if (contL == 2) {
					contL = 0;
				} else {
					contL++;
				}
			} else {
				contC++;
			}
		}
		r.setTensor(aux);
		return r;
	}

	/**
	 * Returns the deviatoric part of the fourth order identity tensor.
	 * 
	 * The Unit Testing was performed in this method. (OK!!!!) Its method is equal the method "deviatoricFourOrderTensor()". Excluir!
	 * @return the deviatoric part of the fourth order identity tensor.
	 */
	public Tensor deviatoricIdentity() {
		Tensor iSym = this.symmetricIdentity();
		Tensor iVol = this.volumetricIdentity();
		return this.sub(iSym, iVol);
	}

	@Override
	public String toString() {
		String s = "\n";
		s += "Order: " + order + "\n";
		s += tensor.toString() + "\n";
		return s;
	}
}