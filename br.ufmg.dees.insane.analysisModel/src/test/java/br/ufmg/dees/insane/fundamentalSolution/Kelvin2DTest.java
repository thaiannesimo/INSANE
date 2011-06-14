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

package br.ufmg.dees.insane.fundamentalSolution;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/** A test of class Kelvin2D.
 * @author Luiza Franco, Carolina Barres, Filipe Emanuel
 * @since may/2011
 */

public class Kelvin2DTest extends TestCase {

	private Kelvin2D fundSol;
	private IPoint3d p1;
	private IPoint3d p2;
	private IVector vnormal;
	private IVector material;

	/**  */
	@Override
	public void setUp() {

		p1 = new IPoint3d(2.5, -1.68);
		p2 = new IPoint3d(-9.87, -1.54);

		fundSol = new Kelvin2D();

		material = new IVector(3);			// Material
		material.setElement(0, 26710.3);	// Young's Modulus Ration E
		material.setElement(1, 0.245);		// Poisson's Ration nu
		double auxg = material.getElement(0) / (2 * (1 + material.getElement(1)));
		material.setElement(2, auxg);		// Shear modulus

		vnormal = new IVector(2);			// Normal vector
		vnormal.setElement(0, 0.2747);
		vnormal.setElement(1, 0.9615);

	}

	/**  */
	public void testGetUKernelPointPointVector() {

		IMatrix m = new IMatrix(fundSol.getUKernel(p1, p2, material));

		assertEquals("error", -2.00499e-005, m.getElement(0, 0), 1e-8);
		assertEquals("error", -5.55951e-008, m.getElement(0, 1), 1e-11);
		assertEquals("error", -5.55951e-008, m.getElement(1, 0), 1e-11);
		assertEquals("error", -2.49615e-005, m.getElement(1, 1), 1e-8);

	}

	/**  */
	public void testGetTKernelPointPointVectorVector() {

		IMatrix m = new IMatrix(fundSol.getTKernel(p1, p2, vnormal, material));

		assertEquals("error", 0.00564094, m.getElement(0, 0), 1e-6);
		assertEquals("error", -0.00424208, m.getElement(0, 1), 1e-6);		
		assertEquals("error", 0.00414034, m.getElement(1, 0), 1e-6);
		assertEquals("error", 0.00114686, m.getElement(1, 1), 1e-6);

	}

	/**  */
	public void testGetDKernelPointPoint() {

		IMatrix m = new IMatrix(fundSol.getDKernel(p1, p2, material));

		assertEquals("error", -0.0213819, m.getElement(0, 0), 1e-5);
		assertEquals("error", 0.000143644, m.getElement(0, 1), 1e-7);
		assertEquals("error", 0.0043428, m.getElement(1, 0), 1e-6);
		assertEquals("error", 4.91999e-005, m.getElement(1, 1), 1e-8);
		assertEquals("error", 0.000241995, m.getElement(2, 0), 1e-7);
		assertEquals("error", -0.00434716, m.getElement(2, 1), 1e-6);

	}

	/**  */
	public void testGetSKernelPointPointVector() {

		IMatrix m = new IMatrix(fundSol.getSKernel(p1, p2, vnormal, material));

		assertEquals("error", -11.2062, m.getElement(0, 0), 1e-3);
		assertEquals("error", 14.4681, m.getElement(0, 1), 1e-3);		
		assertEquals("error", 3.73344, m.getElement(1, 0), 1e-4);
		assertEquals("error", 14.1226, m.getElement(1, 1), 1e-3);		
		assertEquals("error", 14.4681, m.getElement(2, 0), 1e-3);
		assertEquals("error", 3.73344, m.getElement(2, 1), 1e-4);

	}

	/**  */
	public void testGetEKernelPointPoint() {

		IMatrix m = new IMatrix(fundSol.getEKernel(p1, p2, material));

		assertEquals("error", 8.02056e-007, m.getElement(0, 0), 1e-11);
		assertEquals("error", -3.97006e-007, m.getElement(0, 1), 1e-11);
		assertEquals("error", -1.12797e-008, m.getElement(0, 2), 1e-12);		
		assertEquals("error", -4.4932e-009, m.getElement(1, 0), 1e-13);
		assertEquals("error", -9.10382e-011, m.getElement(1, 1), 1e-15);
		assertEquals("error", 2.02627e-007, m.getElement(1, 2), 1e-11);

	}

	/**  */
	public void testGetWKernelPointPoint() {

		IMatrix m = new IMatrix(fundSol.getWKernel(p1, p2, material));

		assertEquals("error", -0.00172774, m.getElement(0, 0), 1E-7);
		assertEquals("error", 0.00102541, m.getElement(0, 1), 1E-7);
		assertEquals("error", 4.6755e-005, m.getElement(0, 2), 1E-9);
		assertEquals("error", 0.000350632, m.getElement(1, 0), 1E-8);
		assertEquals("error", 0.000351691, m.getElement(1, 1), 1E-8);
		assertEquals("error", -1.55797e-005, m.getElement(1, 2), 1E-9);
		assertEquals("error", 3.9117e-005, m.getElement(2, 0), 1E-9);
		assertEquals("error", -2.32176e-005, m.getElement(2, 1), 1E-9);
		assertEquals("error", 0.000688023, m.getElement(2, 2), 1E-8);

	}

	/**  */
	public void testGetPlasticityFreeTermMatrix() {

		IMatrix m = new IMatrix(fundSol.getPlasticityFreeTerm(material));

		assertEquals("error", -0.334437, m.getElement(0, 0), 1E-4);	 
		assertEquals("error", -0.00331126	, m.getElement(0, 1), 1E-6);
		assertEquals("error", 0, m.getElement(0, 2), 1E-4);
		assertEquals("error", -0.00331126	, m.getElement(1, 0), 1E6);
		assertEquals("error", -0.334437, m.getElement(1, 1), 1E-4);
		assertEquals("error", 0, m.getElement(1, 2), 1E-4);
		assertEquals("error", 0, m.getElement(2, 0), 1E-4);
		assertEquals("error", 0, m.getElement(2, 1), 1E-4);
		assertEquals("error", -0.165563, m.getElement(2, 2), 1E-4);

	}
}