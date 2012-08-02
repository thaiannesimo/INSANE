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
package br.ufmg.dees.insane.util;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a new TensorTest.
 * @author Anderson Renato Vobornik Wolenski
 * @since 20/07/2012
 * @version 26/07/2012, last modified August 2012
 */
public class TensorTestNew extends TestCase {

	/** {@inheritDoc} */
	protected void setUp() {
	}

	/**
	 * Unit test (ijVECkl2) for tensorial product between a second order tensor with another second order tensor, resulting in a fourth order tensor.
	 */
	public void testTensorijVECkl2() {

		Tensor t1 = new Tensor(2);
		t1.setValue(1, 1, 1);		t1.setValue(1, 2, 1);		t1.setValue(1, 3, 1);
		t1.setValue(2, 1, 1);		t1.setValue(2, 2, 1);		t1.setValue(2, 3, 1);			
		t1.setValue(3, 1, 1);		t1.setValue(3, 2, 1);		t1.setValue(3, 3, 1);

		Tensor t2 = new Tensor(2);
		t2.setValue(1, 1, 2);		t2.setValue(1, 2, 0);		t2.setValue(1, 3, 0);
		t2.setValue(2, 1, 0);		t2.setValue(2, 2, 2);		t2.setValue(2, 3, 0);
		t2.setValue(3, 1, 0);		t2.setValue(3, 2, 0);		t2.setValue(3, 3, 2);

		Tensor result = t1.ijVECkl2(t2);

		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				for (int k = 1; k < 3; k++) {
					for (int l = 1; l < 3; l++) {
						if (i == j && k == l) {
							assertEquals("error", 2.0, result.getValue(i, j, k, l), 0.0);
						} else {
							if (i != j && k != l) {
								assertEquals("error", 0.0, result.getValue(i, j, k, l), 0.0);							
							}
						}
					}
				}
			}
		}
	}

	/**
	 * Unit test (pijDOTpkl) for contraction between a third order tensor with another third order tensor, resulting in a fourth order tensor.
	 */
	public void testTensorpijDOTpkl() {

		Tensor t1 = new Tensor(3);
		t1.setValue(1, 1, 1, 1);		t1.setValue(1, 1, 2, 1);		t1.setValue(1, 1, 3, 1);
		t1.setValue(1, 2, 1, 1);		t1.setValue(1, 2, 2, 1);		t1.setValue(1, 2, 3, 1);			
		t1.setValue(1, 3, 1, 1);		t1.setValue(1, 3, 2, 1);		t1.setValue(1, 3, 3, 1);

		t1.setValue(2, 1, 1, 1);		t1.setValue(2, 1, 2, 1);		t1.setValue(2, 1, 3, 1);
		t1.setValue(2, 2, 1, 1);		t1.setValue(2, 2, 2, 1);		t1.setValue(2, 2, 3, 1);			
		t1.setValue(2, 3, 1, 1);		t1.setValue(2, 3, 2, 1);		t1.setValue(2, 3, 3, 1);

		t1.setValue(3, 1, 1, 1);		t1.setValue(3, 1, 2, 1);		t1.setValue(3, 1, 3, 1);
		t1.setValue(3, 2, 1, 1);		t1.setValue(3, 2, 2, 1);		t1.setValue(3, 2, 3, 1);			
		t1.setValue(3, 3, 1, 1);		t1.setValue(3, 3, 2, 1);		t1.setValue(3, 3, 3, 1);

		Tensor t2 = new Tensor(3);
		t2.setValue(1, 1, 1, 2);		t2.setValue(1, 1, 2, 0);		t2.setValue(1, 1, 3, 0);
		t2.setValue(1, 2, 1, 0);		t2.setValue(1, 2, 2, 2);		t2.setValue(1, 2, 3, 0);
		t2.setValue(1, 3, 1, 0);		t2.setValue(1, 3, 2, 0);		t2.setValue(1, 3, 3, 2);

		t2.setValue(2, 1, 1, 2);		t2.setValue(2, 1, 2, 0);		t2.setValue(2, 1, 3, 0);
		t2.setValue(2, 2, 1, 0);		t2.setValue(2, 2, 2, 2);		t2.setValue(2, 2, 3, 0);
		t2.setValue(2, 3, 1, 0);		t2.setValue(2, 3, 2, 0);		t2.setValue(2, 3, 3, 2);

		t2.setValue(3, 1, 1, 2);		t2.setValue(3, 1, 2, 0);		t2.setValue(3, 1, 3, 0);
		t2.setValue(3, 2, 1, 0);		t2.setValue(3, 2, 2, 2);		t2.setValue(3, 2, 3, 0);
		t2.setValue(3, 3, 1, 0);		t2.setValue(3, 3, 2, 0);		t2.setValue(3, 3, 3, 2);

		Tensor result = t1.pijDOTpkl(t2);

		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				for (int k = 1; k < 3; k++) {
					for (int l = 1; l < 3; l++) {
						if (i == j && k == l) {
							assertEquals("error", 6.0, result.getValue(i, j, k, l), 0.0);
						} else {
							if (i != j && k != l) {
								assertEquals("error", 0.0, result.getValue(i, j, k, l), 0.0);
							}
						}
					}
				}
			}
		}
	}

	/**
	 * Unit test (pijDOTp) for contraction between a third order tensor with another firth order tensor, resulting in a second order tensor.
	 */
	public void testTensorpijDOTp() {

		Tensor t1 = new Tensor(3);
		t1.setValue(1, 1, 1, 1);		t1.setValue(1, 1, 2, 1);		t1.setValue(1, 1, 3, 1);
		t1.setValue(1, 2, 1, 1);		t1.setValue(1, 2, 2, 1);		t1.setValue(1, 2, 3, 1);			
		t1.setValue(1, 3, 1, 1);		t1.setValue(1, 3, 2, 1);		t1.setValue(1, 3, 3, 1);

		t1.setValue(2, 1, 1, 1);		t1.setValue(2, 1, 2, 1);		t1.setValue(2, 1, 3, 1);
		t1.setValue(2, 2, 1, 1);		t1.setValue(2, 2, 2, 1);		t1.setValue(2, 2, 3, 1);			
		t1.setValue(2, 3, 1, 1);		t1.setValue(2, 3, 2, 1);		t1.setValue(2, 3, 3, 1);

		t1.setValue(3, 1, 1, 1);		t1.setValue(3, 1, 2, 1);		t1.setValue(3, 1, 3, 1);
		t1.setValue(3, 2, 1, 1);		t1.setValue(3, 2, 2, 1);		t1.setValue(3, 2, 3, 1);			
		t1.setValue(3, 3, 1, 1);		t1.setValue(3, 3, 2, 1);		t1.setValue(3, 3, 3, 1);

		Tensor t2 = new Tensor(1);
		t2.setValue(1, 2); 		t2.setValue(2, 2); 		t2.setValue(3, 2);

		Tensor result = t1.pijDOTp(t2);

		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				if (i == j) {
					assertEquals("error", 6.0, result.getValue(i, j), 0.0);
				} else {
					if (i != j) {
						assertEquals("error", 6.0, result.getValue(i, j), 0.0);
					}
				}
			}
		}
	}

	/**
	 * Unit test (pDOTpkl) for contraction between a firth order tensor with another third order tensor, resulting in a second order tensor.
	 */
	public void testTensorpDOTpkl() {

		Tensor t1 = new Tensor(1);
		t1.setValue(1, 2); 		t1.setValue(2, 2); 		t1.setValue(3, 2);

		Tensor t2 = new Tensor(3);
		t2.setValue(1, 1, 1, 1);		t2.setValue(1, 1, 2, 1);		t2.setValue(1, 1, 3, 1);
		t2.setValue(1, 2, 1, 1);		t2.setValue(1, 2, 2, 1);		t2.setValue(1, 2, 3, 1);			
		t2.setValue(1, 3, 1, 1);		t2.setValue(1, 3, 2, 1);		t2.setValue(1, 3, 3, 1);

		t2.setValue(2, 1, 1, 1);		t2.setValue(2, 1, 2, 1);		t2.setValue(2, 1, 3, 1);
		t2.setValue(2, 2, 1, 1);		t2.setValue(2, 2, 2, 1);		t2.setValue(2, 2, 3, 1);			
		t2.setValue(2, 3, 1, 1);		t2.setValue(2, 3, 2, 1);		t2.setValue(2, 3, 3, 1);

		t2.setValue(3, 1, 1, 1);		t2.setValue(3, 1, 2, 1);		t2.setValue(3, 1, 3, 1);
		t2.setValue(3, 2, 1, 1);		t2.setValue(3, 2, 2, 1);		t2.setValue(3, 2, 3, 1);			
		t2.setValue(3, 3, 1, 1);		t2.setValue(3, 3, 2, 1);		t2.setValue(3, 3, 3, 1);

		Tensor result = t1.pDOTpkl(t2);

		for (int k = 1; k < 3; k++) {
			for (int l = 1; l < 3; l++) {
				if (k == l) {
					assertEquals("error", 6.0, result.getValue(k, l), 0.0);
				} else {
					if (k != l) {
						assertEquals("error", 6.0, result.getValue(k, l), 0.0);
					}
				}
			}
		}
	}

	/**
	 * Unit test (iDOTijkl) for contraction between a firth order tensor with another fourth order tensor, resulting in a third order tensor.
	 */
	public void testTensoriDOTijkl() {

		Tensor t1 = new Tensor(1);
		t1.setValue(1, 2); 		t1.setValue(2, 1); 		t1.setValue(3, 2);

		Tensor t2 = new Tensor(4);
		t2.setValue(1, 1, 1, 1, 1); t2.setValue(1, 1, 1, 2, 1);	t2.setValue(1, 1, 1, 3, 1);   t2.setValue(1, 1, 2, 1, 1); t2.setValue(1, 1, 2, 2, 1); t2.setValue(1, 1, 2, 3, 1);   t2.setValue(1, 1, 3, 1, 1);	t2.setValue(1, 1, 3, 2, 1);	t2.setValue(1, 1, 3, 3, 1);
		t2.setValue(1, 2, 1, 1, 1); t2.setValue(1, 2, 1, 2, 1);	t2.setValue(1, 2, 1, 3, 1);   t2.setValue(1, 2, 2, 1, 1); t2.setValue(1, 2, 2, 2, 1); t2.setValue(1, 2, 2, 3, 1);   t2.setValue(1, 2, 3, 1, 1);	t2.setValue(1, 2, 3, 2, 1);	t2.setValue(1, 2, 3, 3, 1);
		t2.setValue(1, 3, 1, 1, 1); t2.setValue(1, 3, 1, 2, 1);	t2.setValue(1, 3, 1, 3, 1);   t2.setValue(1, 3, 2, 1, 1); t2.setValue(1, 3, 2, 2, 1); t2.setValue(1, 3, 2, 3, 1);   t2.setValue(1, 3, 3, 1, 1);	t2.setValue(1, 3, 3, 2, 1);	t2.setValue(1, 3, 3, 3, 1);

		t2.setValue(2, 1, 1, 1, 1); t2.setValue(2, 1, 1, 2, 1);	t2.setValue(2, 1, 1, 3, 1);   t2.setValue(2, 1, 2, 1, 1); t2.setValue(2, 1, 2, 2, 1); t2.setValue(2, 1, 2, 3, 1);   t2.setValue(2, 1, 3, 1, 1);	t2.setValue(2, 1, 3, 2, 1);	t2.setValue(2, 1, 3, 3, 1);
		t2.setValue(2, 2, 1, 1, 1); t2.setValue(2, 2, 1, 2, 1);	t2.setValue(2, 2, 1, 3, 1);   t2.setValue(2, 2, 2, 1, 1); t2.setValue(2, 2, 2, 2, 1); t2.setValue(2, 2, 2, 3, 1);   t2.setValue(2, 2, 3, 1, 1);	t2.setValue(2, 2, 3, 2, 1);	t2.setValue(2, 2, 3, 3, 1);
		t2.setValue(2, 3, 1, 1, 1); t2.setValue(2, 3, 1, 2, 1);	t2.setValue(2, 3, 1, 3, 1);   t2.setValue(2, 3, 2, 1, 1); t2.setValue(2, 3, 2, 2, 1); t2.setValue(2, 3, 2, 3, 1);   t2.setValue(2, 3, 3, 1, 1);	t2.setValue(2, 3, 3, 2, 1);	t2.setValue(2, 3, 3, 3, 1);

		t2.setValue(3, 1, 1, 1, 1); t2.setValue(3, 1, 1, 2, 1);	t2.setValue(3, 1, 1, 3, 1);   t2.setValue(3, 1, 2, 1, 1); t2.setValue(3, 1, 2, 2, 1); t2.setValue(3, 1, 2, 3, 1);   t2.setValue(3, 1, 3, 1, 1);	t2.setValue(3, 1, 3, 2, 1);	t2.setValue(3, 1, 3, 3, 1);
		t2.setValue(3, 2, 1, 1, 1); t2.setValue(3, 2, 1, 2, 1);	t2.setValue(3, 2, 1, 3, 1);   t2.setValue(3, 2, 2, 1, 1); t2.setValue(3, 2, 2, 2, 1); t2.setValue(3, 2, 2, 3, 1);   t2.setValue(3, 2, 3, 1, 1);	t2.setValue(3, 2, 3, 2, 1);	t2.setValue(3, 2, 3, 3, 1);
		t2.setValue(3, 3, 1, 1, 1); t2.setValue(3, 3, 1, 2, 1);	t2.setValue(3, 3, 1, 3, 1);   t2.setValue(3, 3, 2, 1, 1); t2.setValue(3, 3, 2, 2, 1); t2.setValue(3, 3, 2, 3, 1);   t2.setValue(3, 3, 3, 1, 1);	t2.setValue(3, 3, 3, 2, 1);	t2.setValue(3, 3, 3, 3, 1);

		Tensor result = t1.iDOTijkl(t2);

		for (int j = 1; j < 3; j++) {
			for (int k = 1; k < 3; k++) {
				for (int l = 1; l < 3; l++) {
					if (j == k) {
						assertEquals("error", 5.0, result.getValue(j, k, l), 0.0);
					} else {
						if (k == l) {
							assertEquals("error", 5.0, result.getValue(j, k, l), 0.0);
						}
					}
				}
			}
		}
	}

	/**
	 * Unit test (ijklDOTl) for contraction between a fourth order tensor with another first order tensor, resulting in a third order tensor.
	 */
	public void testTensorijklDOTl() {

		Tensor t1 = new Tensor(4);
		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				for (int k = 1; k < 3; k++) {
					for (int l = 1; l < 3; l++) {
						if (i == j && k == l) {
							t1.setValue(i, j, k, l, 1);
						} else {
							t1.setValue(i, j, k, l, 1);
							//	System.out.println(t1.getValue(i, j, k, l));
						}
					}
				}
			}
		}

		Tensor t2 = new Tensor(1);
		t2.setValue(1, 2); 		t2.setValue(2, 1); 		t2.setValue(3, 2);

		Tensor result = t1.ijklDOTl(t2);

		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				for (int k = 1; k < 3; k++) {
					if (i == j) {
						assertEquals("error", 5.0, result.getValue(i, j, k), 0.0);
					} else { 
						if (j == k) {
							assertEquals("error", 5.0, result.getValue(i, j, k), 0.0);
						}
					}
				}
			}
		}
	}

	/**
	 * Unit test (ijVECkl) for tensorial product between a second order tensor with another second order tensor, resulting in a fourth order tensor.
	 */
	public void testTensorijVECkl() {

		Tensor t1 = new Tensor(2);
		t1.setValue(1, 1, 1);		t1.setValue(1, 2, 1);		t1.setValue(1, 3, 1);
		t1.setValue(2, 1, 1);		t1.setValue(2, 2, 1);		t1.setValue(2, 3, 1);			
		t1.setValue(3, 1, 1);		t1.setValue(3, 2, 1);		t1.setValue(3, 3, 1);

		Tensor t2 = new Tensor(2);
		t2.setValue(1, 1, 2);		t2.setValue(1, 2, 0);		t2.setValue(1, 3, 0);
		t2.setValue(2, 1, 0);		t2.setValue(2, 2, 2);		t2.setValue(2, 3, 0);
		t2.setValue(3, 1, 0);		t2.setValue(3, 2, 0);		t2.setValue(3, 3, 2);

		Tensor result1 = t1.ijVECkl2(t2);

		Tensor result2 = t1.ijVECkl(t2);

		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				for (int k = 1; k < 3; k++) {
					for (int l = 1; l < 3; l++) {
						if (i == j && k == l) {
							assertEquals("error", result1.getValue(i, j, k, l), result2.getValue(i, j, k, l), 0.0);
						} else {
							if (i != j && k != l) {
								assertEquals("error", result1.getValue(i, j, k, l), result2.getValue(i, j, k, l), 0.0);
							}
						}
					}
				}
			}
		}
	}


}