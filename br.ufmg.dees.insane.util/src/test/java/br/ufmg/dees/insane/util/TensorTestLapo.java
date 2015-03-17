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

import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import junit.framework.TestCase;

/**
 * Test of the new methods introduced with the extended formulation
 * of tensor.
 * @author Lapo Gori
 * @since january 2015
 *
 */
public class TensorTestLapo extends TestCase {
	
	private double zero = 0.000001;
	
	/*
	 * Tensors used to test the identity tensors
	 * generation.
	 */
	private Tensor idSecond;
	private Tensor idFourth;
	private Tensor idFourthT;
	private Tensor a = new Tensor(2, 3);
	private Tensor aT;
	private Tensor aTTest = new Tensor(2, 3);
	private double trA;
	private Tensor aDev;
	private Tensor aDevTest = new Tensor(2, 3);
	
	/*
	 * Tensors used to test the tensor product
	 */
	private Tensor b = new Tensor(2, 2);
	private Tensor c = new Tensor(2, 2);
	private Tensor bTensC = new Tensor(4, 2); 
	
	/*
	 * Tensors used to test the tensor contraction
	 */
	private Tensor firstOrd = new Tensor(1, 2);
	private Tensor secondOrd = new Tensor(2, 2);
	private Tensor thirdOrd = new Tensor(3, 2);
	private Tensor fourthOrd = new Tensor(4, 2);
	
	/**
	 * @throws Exception 
	 * 
	 */
	protected void setUp() throws Exception {
		super.setUp();
		
		//Test of identity methods
		idSecond = Tensor.secondOrdId(3);
		idFourth = Tensor.fourthOrdId(3);
		idFourthT = Tensor.fourthOrdIdT(3);
		
		a.setValue(1, 1, 3.0); a.setValue(1, 2, 5.0); a.setValue(1, 3, 9.0);
		a.setValue(2, 1, 2.0); a.setValue(2, 2, 0.0); a.setValue(2, 3, 1.0);
		a.setValue(3, 1, 8.0); a.setValue(3, 2, 7.0); a.setValue(3, 3, 6.0);
		
		aTTest.setValue(1, 1, 3.0); aTTest.setValue(1, 2, 2.0); aTTest.setValue(1, 3, 8.0);
		aTTest.setValue(2, 1, 5.0); aTTest.setValue(2, 2, 0.0); aTTest.setValue(2, 3, 7.0);
		aTTest.setValue(3, 1, 9.0); aTTest.setValue(3, 2, 1.0); aTTest.setValue(3, 3, 6.0);
		
		aDevTest.setValue(1, 1, 0.0); aDevTest.setValue(1, 2, 5.0); aDevTest.setValue(1, 3, 9.0);
		aDevTest.setValue(2, 1, 2.0); aDevTest.setValue(2, 2, -3.0); aDevTest.setValue(2, 3, 1.0);
		aDevTest.setValue(3, 1, 8.0); aDevTest.setValue(3, 2, 7.0); aDevTest.setValue(3, 3, 3.0);
		
		this.trA = a.trace();
		this.aT = a.transpose();
		this.aDev = a.deviatoric();
		
		//Test of tensorial product
		b.setValue(1, 1, 2.0); b.setValue(1, 2, 3.0);
		b.setValue(2, 1, 5.0); b.setValue(2, 2, 8.0);
		
		c.setValue(1, 1, 4.0); c.setValue(1, 2, 1.0);
		c.setValue(2, 1, 2.0); c.setValue(2, 2, 6.0);
		
		bTensC.setValue(1, 1, 1, 1, 8.0); bTensC.setValue(1, 1, 1, 2, 2.0);
		bTensC.setValue(1, 1, 2, 1, 4.0); bTensC.setValue(1, 1, 2, 2, 12.0);
		
		bTensC.setValue(1, 2, 1, 1, 12.0); bTensC.setValue(1, 2, 1, 2, 3.0);
		bTensC.setValue(1, 2, 2, 1, 6.0); bTensC.setValue(1, 2, 2, 2, 18.0);
		
		bTensC.setValue(2, 1, 1, 1, 20.0); bTensC.setValue(2, 1, 1, 2, 5.0);
		bTensC.setValue(2, 1, 2, 1, 10.0); bTensC.setValue(2, 1, 2, 2, 30.0);
		
		bTensC.setValue(2, 2, 1, 1, 32.0); bTensC.setValue(2, 2, 1, 2, 8.0);
		bTensC.setValue(2, 2, 2, 1, 16.0); bTensC.setValue(2, 2, 2, 2, 48.0);
		
		//Test of tensor contraction
		firstOrd.setValue(1, 5.0); firstOrd.setValue(2, 6.0);
		
		secondOrd.setValue(1, 1, 4.0); secondOrd.setValue(1, 2, 2.0);
		secondOrd.setValue(2, 1, 1.0); secondOrd.setValue(2, 2, 9.0);
		
		thirdOrd.setValue(1, 1, 1, 2.0); thirdOrd.setValue(1, 1, 2, 4.0);  thirdOrd.setValue(2, 1, 1, 6.0); thirdOrd.setValue(2, 1, 2, 5.0);
		thirdOrd.setValue(1, 2, 1, 1.0); thirdOrd.setValue(1, 2, 2, 7.0);  thirdOrd.setValue(2, 2, 1, 2.0); thirdOrd.setValue(2, 2, 2, 9.0);
	
		fourthOrd.setValue(1, 1, 1, 1, 7.0); fourthOrd.setValue(1, 1, 1, 2, 5.0); fourthOrd.setValue(1, 2, 1, 1, 2.0); fourthOrd.setValue(1, 2, 1, 2, 9.0);
		fourthOrd.setValue(1, 1, 2, 1, 2.0); fourthOrd.setValue(1, 1, 2, 2, 1.0); fourthOrd.setValue(1, 2, 2, 1, 4.0); fourthOrd.setValue(1, 2, 2, 2, 6.0);
		fourthOrd.setValue(2, 1, 1, 1, 3.0); fourthOrd.setValue(2, 1, 1, 2, 2.0); fourthOrd.setValue(2, 2, 1, 1, 2.0); fourthOrd.setValue(2, 2, 1, 2, 7.0);
		fourthOrd.setValue(2, 1, 2, 1, 1.0); fourthOrd.setValue(2, 1, 2, 2, 5.0); fourthOrd.setValue(2, 2, 2, 1, 4.0); fourthOrd.setValue(2, 2, 2, 2, 9.0);
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#deviatoric()}.
	 */
	public void testDeviatoric() {
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				assertEquals("error", aDev.getValue(i, j), aDevTest.getValue(i, j), zero);
			}
		}
		//fail("Not yet implemented");
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#secondOrdId(int)}.
	 */
	public void testIdentityInt() {
		Tensor aux = this.a.cont(idSecond);
		double trace = aux.getValue(1, 1);
		assertEquals("error", this.trA, trace, zero);
		
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#fourthOrdId(int)}.
	 */
	public void testFourthOrdIdInt() {
		Tensor aux = idFourth.cont(a);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				assertEquals("error", a.getValue(i, j), aux.getValue(i, j), zero);
			}
		}
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#fourthOrdIdT(int)}.
	 */
	public void testFourthOrdIdTInt() {
		Tensor aux = idFourthT.cont(a);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				assertEquals("error", aT.getValue(i, j), aux.getValue(i, j), zero);
			}
		}
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#trace()}.
	 */
	public void testTrace() {
		assertEquals("error", this.trA, 9, zero);
	}
	
	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#transpose()}.
	 */
	public void testTranspose() {
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				assertEquals("error", aT.getValue(i, j), aTTest.getValue(i, j), zero);
			}
		}
	}
	
	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#tensProd()}.
	 */
	public void testTensProd() {
		Tensor aux = this.b.tensProd(c);
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				for (int k = 1; k <= 2; k++) {
					for (int l = 1; l <= 2; l++) {
						assertEquals("error", bTensC.getValue(i, j, k, l), aux.getValue(i, j, k, l), zero);
					}
				}
			}
		}
	}
	
	/**
	 * Test method for {@link br.ufmg.dees.insane.util.linearAlgebra.Tensor#cont()}.
	 */
	public void testCont() {
		
		//contraction Ai Bi
		Tensor aux1 = firstOrd.cont(firstOrd);
		Tensor aux1Test = new Tensor(0);
		aux1Test.setValue(61.0);
		assertEquals("error", aux1Test.getValue(), aux1.getValue(), zero);
		
		//contraction Ai Bij
		Tensor aux2 = firstOrd.cont(secondOrd);
		Tensor aux2Test = new Tensor(1, 2);
		aux2Test.setValue(1, 26.0); aux2Test.setValue(2, 64.0); 
		for (int i = 1; i <= 2; i++) {
			assertEquals("error", aux2Test.getValue(i), aux2.getValue(i), zero);
		}
		
		//Contraction Ai Bijh
		Tensor aux3 = firstOrd.cont(thirdOrd);
		Tensor aux3Test = new Tensor(2, 2);
		aux3Test.setValue(1, 1, 46.0); aux3Test.setValue(1, 2, 50.0);
		aux3Test.setValue(2, 1, 17.0); aux3Test.setValue(2, 2, 89.0);
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				assertEquals("error", aux3Test.getValue(i, j), aux3.getValue(i, j), zero);
			}
		}
		
		//Contraction Ai Bijkl
		Tensor aux4 = firstOrd.cont(fourthOrd);
		Tensor aux4Test = new Tensor(3, 2);
		aux4Test.setValue(1, 1, 1, 53.0); aux4Test.setValue(1, 1, 2, 37.0);		aux4Test.setValue(2, 1, 1, 22.0); aux4Test.setValue(2, 1, 2, 87.0); 
		aux4Test.setValue(1, 2, 1, 16.0); aux4Test.setValue(1, 2, 2, 35.0);		aux4Test.setValue(2, 2, 1, 44.0); aux4Test.setValue(2, 2, 2, 84.0); 
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				for (int k = 1; k <= 2; k++) {
					assertEquals("error", aux4Test.getValue(i, j, k), aux4.getValue(i, j, k), zero);
				}
			}
		}
		
		//Contraction Aij Bj
		Tensor aux5 = secondOrd.cont(firstOrd);
		Tensor aux5Test = new Tensor(1, 2);
		aux5Test.setValue(1, 32.0); aux5Test.setValue(2, 59.0);
		for (int i = 1; i <= 2; i++) { 
			assertEquals("error", aux5Test.getValue(i), aux5.getValue(i), zero);
		}
		
		//Contraction Aij Bij
		Tensor aux6 = secondOrd.cont(secondOrd);
		Tensor aux6Test = new Tensor(0);
		aux6Test.setValue(102.0);
		assertEquals("error", aux6Test.getValue(), aux6.getValue(), zero);
		
		//Contraction Aij Bijk
		Tensor aux7 = secondOrd.cont(thirdOrd);
		Tensor aux7Test = new Tensor(1, 2);
		aux7Test.setValue(1, 34.0); aux7Test.setValue(2, 116.0);
		for (int i = 1; i <= 2; i++) { 
			assertEquals("error", aux7Test.getValue(i), aux7.getValue(i), zero);
		}
		
		//Contraction Aij Bijhk
		Tensor aux8 = secondOrd.cont(fourthOrd);
		Tensor aux8Test = new Tensor(2, 2);
		aux8Test.setValue(1, 1, 53.0); aux8Test.setValue(1, 2, 103.0);
		aux8Test.setValue(2, 1, 53.0); aux8Test.setValue(2, 2, 102.0);
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				assertEquals("error", aux8Test.getValue(i, j), aux8.getValue(i, j), zero);
			}
		}
		
		//Contraction Aijk Bk
		Tensor aux9 = thirdOrd.cont(firstOrd);
		Tensor aux9Test = new Tensor(2, 2);
		aux9Test.setValue(1, 1, 34.0); aux9Test.setValue(1, 2, 47.0);
		aux9Test.setValue(2, 1, 60.0); aux9Test.setValue(2, 2, 64.0);
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				assertEquals("error", aux9Test.getValue(i, j), aux9.getValue(i, j), zero);
			}
		}
		
		//Contraction Aijk Bjk
		Tensor aux10 = thirdOrd.cont(secondOrd);
		Tensor aux10Test = new Tensor(1, 2);
		aux10Test.setValue(1, 80.0); aux10Test.setValue(2, 117.0);
		for (int i = 1; i <= 2; i++) { 
			assertEquals("error", aux10Test.getValue(i), aux10.getValue(i), zero);
		}
		
		//Contraction Aijk Bijk
		Tensor aux11 = thirdOrd.cont(thirdOrd);
		Tensor aux11Test = new Tensor(0);
		aux11Test.setValue(216);
		assertEquals("error", aux11Test.getValue(), aux11.getValue(), zero);
		
		//Contraction Aijk Bijkl
		Tensor aux12 = thirdOrd.cont(fourthOrd);
		Tensor aux12Test = new Tensor(1, 2);
		aux12Test.setValue(1, 115.0); aux12Test.setValue(2, 197.0);
		for (int i = 1; i <= 2; i++) { 
			assertEquals("error", aux12Test.getValue(i), aux12.getValue(i), zero);
		}
		
		//Contraction Aijhk Bk
		Tensor aux13 = fourthOrd.cont(firstOrd);
		Tensor aux13Test = new Tensor(3, 2);
		aux13Test.setValue(1, 1, 1, 65.0); aux13Test.setValue(1, 1, 2, 16.0);		aux13Test.setValue(2, 1, 1, 27.0); aux13Test.setValue(2, 1, 2, 35.0); 
		aux13Test.setValue(1, 2, 1, 64.0); aux13Test.setValue(1, 2, 2, 56.0);		aux13Test.setValue(2, 2, 1, 52.0); aux13Test.setValue(2, 2, 2, 74.0); 
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				for (int k = 1; k <= 2; k++) {
					assertEquals("error", aux13Test.getValue(i, j, k), aux13.getValue(i, j, k), zero);
				}
			}
		}
		
		//Contraction Aijhk Bhk
		Tensor aux14 = fourthOrd.cont(secondOrd);
		Tensor aux14Test = new Tensor(2, 2);
		aux14Test.setValue(1, 1, 49.0); aux14Test.setValue(1, 2, 84.0);
		aux14Test.setValue(2, 1, 62.0); aux14Test.setValue(2, 2, 107.0);
		for (int i = 1; i <= 2; i++) {
			for (int j = 1; j <= 2; j++) {
				assertEquals("error", aux14Test.getValue(i, j), aux14.getValue(i, j), zero);
			}
		}
		
		//Contraction Aijhk Bjhk
		Tensor aux15 = fourthOrd.cont(thirdOrd);
		Tensor aux15Test = new Tensor(1, 2);
		aux15Test.setValue(1, 162.0); aux15Test.setValue(2, 186.0);
		for (int i = 1; i <= 2; i++) { 
			assertEquals("error", aux15Test.getValue(i), aux15.getValue(i), zero);
		}
		
		//Contraction Aijhk Bijhk
		Tensor aux16 = fourthOrd.cont(fourthOrd);
		Tensor aux16Test = new Tensor(0);
		aux16Test.setValue(405);
		assertEquals("error", aux16Test.getValue(), aux16.getValue(), zero);
		
	} //End of the test on cont()

}
