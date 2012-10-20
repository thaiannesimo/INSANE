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

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** 
 * A test of class MicroplanePointLeukartTest.
 * @author Anderson Renato Vobornik Wolenski
 * @since 31/08/2012
 * @version 17/10/2012, last modified October 2012
 */
public class MicroplanePointLeukartTest extends TestCase {

	private MicroplanePointLeukart micPointLeukart;
	private IVector v3;
	private Tensor t4;

	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {

		micPointLeukart = new MicroplanePointLeukart();

		t4 = new Tensor(4);
		t4.setZero();
		t4.setValue(1, 1, 1, 1, (1.0 / 9.0));  t4.setValue(2, 2, 1, 1, (1.0 / 9.0));   t4.setValue(3, 3, 1, 1, (1.0 / 9.0));
		t4.setValue(1, 1, 2, 2, (1.0 / 9.0));  t4.setValue(2, 2, 2, 2, (1.0 / 9.0));   t4.setValue(3, 3, 2, 2, (1.0 / 9.0));
		t4.setValue(1, 1, 3, 3, (1.0 / 9.0));  t4.setValue(2, 2, 3, 3, (1.0 / 9.0));   t4.setValue(3, 3, 3, 3, (1.0 / 9.0));

		v3 = new IVector(3);
		v3.setElement(0, 1);
		v3.setElement(1, 1);
		v3.setElement(2, 1);
	}
	
	/**
	 * Test getNumberOfInternalVariables.
	 */
	public void testGetNumberOfInternalVariables() {
		assertEquals("error", 4, micPointLeukart.getNumberOfInternalVariables(), 0);
	}

	/**
	 * Test getNumberOfDualInternalVariables.
	 */
	public void testGetNumberOfDualInternalVariables() {
		assertEquals("error", 4, micPointLeukart.getNumberOfDualInternalVariables(), 0);
	}
	
	/**
	 * Test getDevInternalVariableOperator. Its Method by Fuina. // Excluir!
	 */
	public void testGetDevInternalVariableOperator() {
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					if (i == j & j == k & i == k) {
						assertEquals("error", 2.0 / 3.0, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.00001);
					} else {
						if (i != j && j == k) {
							assertEquals("error", -1.0 / 3.0, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.00001);								
						} else {
							if (i == j & i != k | i == k & i != j) {
								assertEquals("error", 0.5, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.00001);
							} else {
								assertEquals("error", 0.0, micPointLeukart.getDevInternalVariableOperator(v3).getValue(i, j, k), 0.00001);								
							}
						}
					}
				}
			}
		}
	}
	
//	/**
//	 * Test getDevInternalVariableOperator2.
//	 */
//	public void testGetDevInternalVariableOperator2() {
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				for (int k = 1; k <= 3; k++) {
//					if (i == j & j == k & i == k) {
//						assertEquals("error", 2.0 / 3.0, micPointLeukart.getDevInternalVariableOperator2(v3).getValue(i, j, k), 0.00001);
//					} else {
//						if (i != j & j == k) {
//							assertEquals("error", -1.0 / 3.0, micPointLeukart.getDevInternalVariableOperator2(v3).getValue(i, j, k), 0.00001);								
//						} else {
//							if (i == j & i != k | i == k & i != j) {
//								assertEquals("error", 0.5, micPointLeukart.getDevInternalVariableOperator2(v3).getValue(i, j, k), 0.00001);
//							} else {
//								assertEquals("error", 0.0, micPointLeukart.getDevInternalVariableOperator2(v3).getValue(i, j, k), 0.00001);								
//							}
//						}
//					}
//				}
//			}
//		}
//	}

	/**
	 * Test getVolInternalVariableOperator.
	 */
	public void testGetVolInternalVariableOperator() {
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				if (i == j) {
					assertEquals("error", 1.0 / 3.0, micPointLeukart.getVolInternalVariableOperator().getValue(i, j), 0.0);
				} else {
					assertEquals("error", 0.0, micPointLeukart.getVolInternalVariableOperator().getValue(i, j), 0.0);						
				}
			}
		}
	}

	/**
	 * Test getVolFourthOrderInternalVariableOperator.
	 */
	public void testGetVolFourthOrderInternalVariableOperator() {
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						if (i == j && k == l) {
							assertEquals("error", 1.0 / 9.0, micPointLeukart.getVolFourthOrderInternalVariableOperator().getValue(i, j, k, l), 0.0);
						} else {
							assertEquals("error", 0.0, micPointLeukart.getVolFourthOrderInternalVariableOperator().getValue(i, j, k, l), 0.0);
						}
					}
				}
			}
		}
	}
	
//	/**
//	 * Test getDeviatoricFourthOrderOperator. See!!!!!!!!
//	 */
//	public void testGetDeviatoricFourthOrderOperator() {
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				for (int k = 1; k <= 3; k++) {
//					for (int l = 1; l <= 3; l++) {
//						if (i == j & k == l & j == k) {
//							assertEquals("error", 2.0 / 3.0, micPointLeukart.getDeviatoricFourthOrderOperator(v3).getValue(i, j, k, l), 0.00001);
//							System.out.println(micPointLeukart.getDeviatoricFourthOrderOperator(v3).getValue(i, j, k, l));
//						} else {
//							if (i == j & k == l & j != k) {
//								assertEquals("error", -1.0 / 3.0, micPointLeukart.getDeviatoricFourthOrderOperator(v3).getValue(i, j, k, l), 0.00001);
//								System.out.println(micPointLeukart.getDeviatoricFourthOrderOperator(v3).getValue(i, j, k, l));
//							} else {
//								if (i == k & j == l | i == l & j == k) {
//									assertEquals("error", 1.0 / 2.0, micPointLeukart.getDeviatoricFourthOrderOperator(v3).getValue(i, j, k, l), 0.00001);
//									System.out.println(micPointLeukart.getDeviatoricFourthOrderOperator(v3).getValue(i, j, k, l));
//								}
//							}
//						}
//					}
//				}
//			}
//		}
//	}
	
}