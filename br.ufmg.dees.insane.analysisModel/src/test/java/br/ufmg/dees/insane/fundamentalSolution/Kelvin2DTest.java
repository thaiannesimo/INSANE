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

import java.text.DecimalFormat;
import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of class Kelvin2D.
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel
 * @since May 2011
 */

public class Kelvin2DTest extends TestCase {

	private Kelvin2D fundSol;
	private IPoint3d p1;
	private IPoint3d p2;
	private IVector vnormal;
	private HashMap<String, Double> matValues;

	/**  */
	@Override
	public void setUp() {

		p1 = new IPoint3d(2.5, -1.68);
		p2 = new IPoint3d(-9.87, -1.54);
		
		fundSol = new Kelvin2D();
		
		matValues = new HashMap<String, Double>();
		
		matValues.put("ELASTICITY", 26710.3);
		matValues.put("POISSON", 0.245);

		vnormal = new IVector(2);			// Normal vector
		vnormal.setElement(0, 0.2747);
		vnormal.setElement(1, 0.9615);

	}

	/**  */
	public void testGetUKernelPointPointMat() {

		IMatrix m = new IMatrix(fundSol.getUKernel(p1, p2, matValues));

		assertEquals("error", -2.00499e-005, m.getElement(0, 0), 1e-8);
		assertEquals("error", -5.55951e-008, m.getElement(0, 1), 1e-11);
		assertEquals("error", -5.55951e-008, m.getElement(1, 0), 1e-11);
		assertEquals("error", -2.49615e-005, m.getElement(1, 1), 1e-8);

	}

	/**  */
	public void testGetTKernelPointPointVectorMat() {

		IMatrix m = new IMatrix(fundSol.getTKernel(p1, p2, vnormal, matValues));

		assertEquals("error", 0.00564094, m.getElement(0, 0), 1e-6);
		assertEquals("error", -0.00424208, m.getElement(0, 1), 1e-6);		
		assertEquals("error", 0.00414034, m.getElement(1, 0), 1e-6);
		assertEquals("error", 0.00114686, m.getElement(1, 1), 1e-6);

	}

	/**  */
	public void testGetDKernelPointPointMat() {

		IMatrix m = new IMatrix(fundSol.getDKernel(p1, p2, matValues));

		assertEquals("error", -0.0213819, m.getElement(0, 0), 1e-5);
		assertEquals("error", 0.000143644, m.getElement(0, 1), 1e-7);
		assertEquals("error", 0.0043428, m.getElement(1, 0), 1e-6);
		assertEquals("error", 4.91999e-005, m.getElement(1, 1), 1e-8);
		assertEquals("error", 0.000241995, m.getElement(2, 0), 1e-7);
		assertEquals("error", -0.00434716, m.getElement(2, 1), 1e-6);

	}

	/**  */
	public void testGetSKernelPointPointVectorMat() {

		IMatrix m = new IMatrix(fundSol.getSKernel(p1, p2, vnormal, matValues));

		assertEquals("error", -11.2062, m.getElement(0, 0), 1e-3);
		assertEquals("error", 14.4681, m.getElement(0, 1), 1e-3);		
		assertEquals("error", 3.73344, m.getElement(1, 0), 1e-4);
		assertEquals("error", 14.1226, m.getElement(1, 1), 1e-3);		
		assertEquals("error", 14.4681, m.getElement(2, 0), 1e-3);
		assertEquals("error", 3.73344, m.getElement(2, 1), 1e-4);

	}

	/**  */
	public void testGetEKernelPointPointMat() {

		IMatrix m = new IMatrix(fundSol.getEKernel(p1, p2, matValues));

		assertEquals("error", 8.02056e-007, m.getElement(0, 0), 1e-11);
		assertEquals("error", -3.97006e-007, m.getElement(0, 1), 1e-11);
		assertEquals("error", -1.12797e-008, m.getElement(0, 2), 1e-12);		
		assertEquals("error", -4.4932e-009, m.getElement(1, 0), 1e-13);
		assertEquals("error", -9.10382e-011, m.getElement(1, 1), 1e-15);
		assertEquals("error", 2.02627e-007, m.getElement(1, 2), 1e-11);

	}

	/**  */
	public void testGetWKernelPointPointMat() {

		IMatrix m = new IMatrix(fundSol.getWKernel(p1, p2, matValues));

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

		IMatrix m = new IMatrix(fundSol.getNonLinearFreeTermF(matValues));

		assertEquals("error", -0.334437, m.getElement(0, 0), 1E-4);	 
		assertEquals("error", -0.00331126	, m.getElement(0, 1), 1E-6);
		assertEquals("error", 0, m.getElement(0, 2), 1E-8);
		assertEquals("error", -0.00331126	, m.getElement(1, 0), 1E6);
		assertEquals("error", -0.334437, m.getElement(1, 1), 1E-4);
		assertEquals("error", 0, m.getElement(1, 2), 1E-8);
		assertEquals("error", 0, m.getElement(2, 0), 1E-8);
		assertEquals("error", 0, m.getElement(2, 1), 1E-8);
		assertEquals("error", -0.165563, m.getElement(2, 2), 1E-4);

	}
	
	/**  */
	public void testPlasticityFreeTermsMatrices() {
		
		IVector residualStress = new IVector(3);
		residualStress.setElement(0, 31.0);
		residualStress.setElement(1, 19.0);
		residualStress.setElement(2, -27.0);
		
		IMatrix mFSijkl = new IMatrix(fundSol.getNonLinearFreeTermF(matValues));		
		IMatrix mFEijkl = new IMatrix(fundSol.getNonLinearFreeTermFe(matValues));
		
		IVector actualStress = new IVector(3);
		IVector actualStrain = new IVector(3);
		
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				double dResidual = residualStress.getElement(j);
				actualStress.addElement(i, dResidual * mFSijkl.getElement(i, j));
				actualStrain.addElement(i, dResidual * mFEijkl.getElement(i, j));				
			}			
		}
		
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double c1 = (1 - dNu * dNu) / dE;
		double c2 = dNu / (1 - dNu);
		double c3 = (1 + dNu) / dE;
		
		double s11 = actualStress.getElement(0);
		double s22 = actualStress.getElement(1);
		double s12 = actualStress.getElement(2);
		
		double d11 = actualStrain.getElement(0);
		double d22 = actualStrain.getElement(1);
		double d12 = actualStrain.getElement(2);
		
		assertEquals("error", 1, d11 / (c1 * s11 - c1 * c2 * s22), 1e-4);
		assertEquals("error", 1, d22 / (c1 * s22 - c1 * c2 * s11), 1e-4);
		assertEquals("error", 1, d12 / (c3 * s12), 1e-4);


	}
	
	/**  */
	public void testDijkSijkWijklStressStrainRelation() {
		
		int iDIV = 3;
		int iDoF = 2;		
		IVector stress = new IVector(iDIV);
		IVector strain = new IVector(iDIV);
		
		//--------------------------------

		IVector arbitraryDisplacement = new IVector(iDoF);
		arbitraryDisplacement.setElement(0, 31.9);
		arbitraryDisplacement.setElement(1, 19.1);
		
		IMatrix mDijk = new IMatrix(fundSol.getDKernel(p1, p2, matValues));
		IMatrix mDeijk = new IMatrix(fundSol.getDeKernel(p1, p2, matValues));	

		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryDisplacement.getElement(j) * mDijk.getElement(i, j));				
				strain.addElement(i, arbitraryDisplacement.getElement(j) * mDeijk.getElement(i, j));
			}			
		}

		System.out.print("2D-Dijk:");
		checkElasticStressStrainRelation(stress, strain);
		
		//--------------------------------

		IVector arbitraryTraction = new IVector(iDoF);
		arbitraryTraction.setElement(0, -4531.0);
		arbitraryTraction.setElement(1, 119.9);

		IMatrix mSijk = new IMatrix(fundSol.getSKernel(p1, p2, vnormal, matValues));		
		IMatrix mSeijk = new IMatrix(fundSol.getSeKernel(p1, p2, vnormal, matValues));

		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryTraction.getElement(j) * mSijk.getElement(i, j));
				strain.addElement(i, arbitraryTraction.getElement(j) * mSeijk.getElement(i, j));	
			}			
		}

		System.out.print("2D-Sijk:");
		checkElasticStressStrainRelation(stress, strain);
		
		//--------------------------------

		IVector arbitraryResidualStress = new IVector(iDIV);
		arbitraryResidualStress.setElement(0, 301.0);
		arbitraryResidualStress.setElement(1, 19.7);
		arbitraryResidualStress.setElement(2, -27.2);

		IMatrix mFijkl = new IMatrix(fundSol.getNonLinearFreeTermF(matValues));		
		IMatrix mFeijkl = new IMatrix(fundSol.getNonLinearFreeTermFe(matValues));

		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, arbitraryResidualStress.getElement(j) * mFijkl.getElement(i, j));
				strain.addElement(i, arbitraryResidualStress.getElement(j) * mFeijkl.getElement(i, j));				
			}			
		}

		System.out.print("2D-Fijkl:");
		checkElasticStressStrainRelation(stress, strain);
		
		//--------------------------------
		
		arbitraryResidualStress.setElement(0, 301.0);
		arbitraryResidualStress.setElement(1, 277.33);
		arbitraryResidualStress.setElement(2, 0.058889);	
		
		IMatrix mWijk = new IMatrix(fundSol.getWKernel(p1, p2, matValues));		
		IMatrix mWeijk = new IMatrix(fundSol.getWeKernel(p1, p2, matValues));
		
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, arbitraryResidualStress.getElement(j) * mWijk.getElement(i, j));
				strain.addElement(i, arbitraryResidualStress.getElement(j) * mWeijk.getElement(i, j));				
			}			
		}
		
		System.out.print("2D-Wijkl:");
		checkElasticStressStrainRelation(stress, strain);

	}

	/** @param stress A vector containing the (3) stress components.
	 * @param strain A vector containing the (3) strain components.*/
	private void checkElasticStressStrainRelation(IVector stress, IVector strain) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double c1 = (1 + dNu) / dE;

		double s11 = stress.getElement(0);
		double s22 = stress.getElement(1);
		double s12 = stress.getElement(2);
		double dI1 = s11 + s22;

		double d11 = strain.getElement(0);
		double d22 = strain.getElement(1);
		double d12 = strain.getElement(2);

		DecimalFormat exp = new DecimalFormat("0.000000E00");
		System.out.print(exp.format(d11 / (c1 * (s11 - dNu * dI1))) + " ");
		System.out.print(exp.format(d22 / (c1 * (s22 - dNu * dI1))) + " ");
		System.out.print(exp.format(d12 / (c1 * s12)) + " ");

		assertEquals("error", 1, d11 / (c1 * (s11 - dNu * dI1)), 1e-10);
		assertEquals("error", 1, d22 / (c1 * (s22 - dNu * dI1)), 1e-10);
		assertEquals("error", 1, d12 / (c1 * s12), 1e-10);
		
		System.out.println("Ok!");

	}
}