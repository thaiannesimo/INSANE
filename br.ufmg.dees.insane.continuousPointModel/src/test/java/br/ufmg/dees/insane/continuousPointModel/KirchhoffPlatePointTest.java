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
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A test of class KirchhoffPlatePoint.
 * @author Samir Silva
 * @since 16/10/2006
 */
public class KirchhoffPlatePointTest extends TestCase {

	private KirchhoffPlatePoint kPP;
	private IMatrix e;
	private IMatrix c;

	private final IVector iV = new IVector(5);
	private final IVector a = new IVector(6);
	private IMatrix a1;

	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {
		kPP = new KirchhoffPlatePoint();

		e = new IMatrix(6, 6);
		e.setZero();
		e.setElement(0, 0, 1092000);
		e.setElement(0, 1, 0.3);
		e.setElement(1, 0, 0.3);
		e.setElement(1, 1, 1092000);
		e.setElement(2, 2, 1092000);
		e.setElement(3, 3, 420000);
		e.setElement(4, 4, 420000);
		e.setElement(5, 5, 420000);

		c = new IMatrix(3, 1);
		c.setZero();
		c.setElement(0, 0, 0);
		c.setElement(1, 0, 0);
		c.setElement(2, 0, 0.1);

		iV.setElement(0, 1);
		iV.setElement(1, 2);
		iV.setElement(2, 3);
		iV.setElement(3, 4);
		iV.setElement(4, 5);

		a.setElement(0, 1);
		a.setElement(1, 2);
		a.setElement(2, 3);
		a.setElement(3, 4);
		a.setElement(4, 5);
		a.setElement(5, 0);

		a1 = new IMatrix(3, 3);
		a1.setZero();
		a1.setElement(0, 0, 1);
		a1.setElement(0, 1, 3);
		a1.setElement(0, 2, 4);
		a1.setElement(1, 0, 3);
		a1.setElement(1, 1, 2);
		a1.setElement(1, 2, 5);
		a1.setElement(2, 0, 4);
		a1.setElement(2, 1, 5);  

	}

	/**
	 * testGetInternalVariableOperator.
	 */
	public void testGetInternalVariableOperator() {
		IMatrix l = new IMatrix(3, 3);
		l.setZero();

		l.setElement(0, 0, 0.1);
		l.setElement(1, 1, 0.1);
		l.setElement(2, 2, 0.1);

		assertEquals(l, kPP.getInternalVariableOperator(null, null, null, c));
	}

	/**
	 * testGetDualInternalVariableOperator.
	 */
	public void testGetDualInternalVariableOperator() {
		IMatrix d = new IMatrix(3, 3);
		d.setZero();

		double elast = 1092000;
		double v = 0.3;
		double g = 420000;
		double cte = 1 / (1 - v * v);

		d.setElement(0, 0, (elast * cte));
		d.setElement(0, 1, (elast * v * cte));
		d.setElement(1, 0, (elast * v * cte));
		d.setElement(1, 1, (elast * cte));
		d.setElement(2, 2, g);

		for (int i = 0; i < d.getNumRow(); i++) {
			for (int j = 0; j < d.getNumCol(); j++) {
				assertEquals("error", d.getElement(i, j), kPP.getDualInternalVariableOperator(e).getElement(i, j), 0.001);
			}
		}
	}

	/**
	 * testGetNumberOfInternalVariables.
	 */
	public void testGetNumberOfInternalVariables() {
		assertEquals("error", 3, kPP.getNumberOfInternalVariables(), 0);
	}

	/**
	 * testGetNumberOfDualInternalVariables.
	 */
	public void testGetNumberOfDualInternalVariables() {
		assertEquals("error", 3, kPP.getNumberOfDualInternalVariables(), 0);
	}

	/**
	 * testGetInternalVariablesTensor.
	 */
	public void testGetInternalVariablesTensor() {
		IVector v = new IVector(6);

		v.setElement(0, 1);
		v.setElement(1, 2);
		v.setElement(2, 3); 

		assertEquals(v, kPP.getInternalVariablesTensor(iV, null));
	}

	/**
	 * testExpandVector.
	 */
	public void testExpandVector() {
		IVector v = new IVector(6);

		v.setElement(0, 1);
		v.setElement(1, 2);
		v.setElement(2, 3); 

		assertEquals(v, kPP.expandVector(iV));
	}

	/**
	 * testExpandTensor.
	 */
	public void testExpandTensor() {
		IMatrix m = new IMatrix(3, 3);
		m.setZero();

		m.setElement(0, 0, 1);
		m.setElement(0, 1, 3);
		m.setElement(1, 0, 3);
		m.setElement(1, 1, 2);

		assertEquals(m, kPP.toTensor(iV));
	}

	/**
	 * testReduceVector.
	 */
	public void testReduceVector() {
		IVector v = new IVector(3);

		v.setElement(0, 1);
		v.setElement(1, 2);
		v.setElement(2, 3);

		assertEquals(v, kPP.reducedVector(a));
	}

	/**
	 * testReduceTensor.
	 */
	public void testReduceTensor() {
		IVector v = new IVector(3);

		v.setElement(0, 1);
		v.setElement(1, 2);
		v.setElement(2, 3);

		assertEquals(v, kPP.toVector(a1));
	}
	
}
