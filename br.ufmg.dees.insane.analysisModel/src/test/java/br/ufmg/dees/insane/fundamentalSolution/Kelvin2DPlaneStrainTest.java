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

public class Kelvin2DPlaneStrainTest extends TestCase {

	private static int iDoF = 2;
	private static int iDIV = 3;
	private static IVector vnormal = new IVector(iDoF);
	private static HashMap<String, Double> matValues = new HashMap<String, Double>();

	private static IVector arbitraryTraction = new IVector(iDoF);
	private static IVector arbitraryDisplacement = new IVector(iDoF);	

	private static IVector residualStress = new IVector(iDIV);
	private static IVector residualStrain = new IVector(iDIV);
	
	static {

		vnormal.setElement(0, 0.2747);
		vnormal.setElement(1, 0.9615);

		matValues.put("ELASTICITY", 26710.3);
		matValues.put("POISSON", 0.245);

		arbitraryDisplacement.setElement(0, 31.9);
		arbitraryDisplacement.setElement(1, 19.1);
		
		arbitraryTraction.setElement(0, -4531.0);
		arbitraryTraction.setElement(1, 119.9);

		residualStress.setElement(0, 587.3);
		residualStress.setElement(1, 45.4);
		residualStress.setElement(2, 1283.8);
		
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double c1 = (1 + dNu) / dE;
		
		double s11 = residualStress.getElement(0);
		double s22 = residualStress.getElement(1);
		double s12 = residualStress.getElement(2);
				
		residualStrain.setElement(0, c1 * (s11 - dNu * (s11 + s22)));
		residualStrain.setElement(1, c1 * (s22 - dNu * (s11 + s22)));
		residualStrain.setElement(2, c1 * s12);
		
		System.out.print("2DPlaneStrain-residualStress-residualStrain:");
		checkPlaneStrainElasticStressStrainRelation(residualStress, residualStrain);		
		
	}

	private FundamentalSolution fundSol = new Kelvin2DPlaneStrain();
	private IPoint3d p1 = new IPoint3d(2.5, -1.68);
	private IPoint3d p2 = new IPoint3d(-9.87, -1.54);

	//-------------------------------------------------------------------------------

	// Displacement BIE Fundamental Solutions.
	private IMatrix mUij = fundSol.getKernel(FundamentalSolution.U, p1, p2, vnormal, matValues);
	private IMatrix mTij = fundSol.getKernel(FundamentalSolution.T, p1, p2, vnormal, matValues);
	private IMatrix mEijk = fundSol.getKernel(FundamentalSolution.E, p1, p2, vnormal, matValues);	

	// Stress BIE Fundamental Solutions.
	private IMatrix mDkij = fundSol.getKernel(FundamentalSolution.D, p1, p2, vnormal, matValues);
	private IMatrix mSkij = fundSol.getKernel(FundamentalSolution.S, p1, p2, vnormal, matValues);	
	private IMatrix mWijkl = fundSol.getKernel(FundamentalSolution.W, p1, p2, vnormal, matValues);
	private IMatrix mFijkl = fundSol.getFreeTerm(FundamentalSolution.F, matValues);

	// Strain BIE Fundamental Solutions.
	private IMatrix mDekij = fundSol.getKernel(FundamentalSolution.DE, p1, p2, vnormal, matValues);
	private IMatrix mSekij = fundSol.getKernel(FundamentalSolution.SE, p1, p2, vnormal, matValues);
	private IMatrix mWeijkl = fundSol.getKernel(FundamentalSolution.WE, p1, p2, vnormal, matValues);
	private IMatrix mFeijkl = fundSol.getFreeTerm(FundamentalSolution.FE, matValues);

	//-------------------------------------------------------------------------------

	private IVector stress = new IVector(iDIV);
	private IVector strain = new IVector(iDIV);

	/**  */
	public void testGetUKernel() {

		IMatrix m = mUij;

		assertEquals("error", -2.00499e-005, m.getElement(0, 0), 1e-8);
		assertEquals("error", -5.55951e-008, m.getElement(0, 1), 1e-11);
		assertEquals("error", -5.55951e-008, m.getElement(1, 0), 1e-11);
		assertEquals("error", -2.49615e-005, m.getElement(1, 1), 1e-8);

	}

	/**  */
	public void testGetTKernel() {

		IMatrix m = mTij;

		assertEquals("error", 0.00564094, m.getElement(0, 0), 1e-6);
		assertEquals("error", -0.00424208, m.getElement(0, 1), 1e-6);		
		assertEquals("error", 0.00414034, m.getElement(1, 0), 1e-6);
		assertEquals("error", 0.00114686, m.getElement(1, 1), 1e-6);

	}

	/**  */
	public void testGetEKernel() {

		IMatrix m = mEijk;

		assertEquals("error", 8.02056e-007, m.getElement(0, 0), 1e-11);
		assertEquals("error", -3.97006e-007, m.getElement(0, 1), 1e-11);
		assertEquals("error", -1.12797e-008, m.getElement(0, 2), 1e-12);		
		assertEquals("error", -4.4932e-009, m.getElement(1, 0), 1e-13);
		assertEquals("error", -9.10382e-011, m.getElement(1, 1), 1e-15);
		assertEquals("error", 2.02627e-007, m.getElement(1, 2), 1e-11);

	}

	/**  */
	public void testGetDKernel() {

		IMatrix m = mDkij;

		assertEquals("error", -0.0213819, m.getElement(0, 0), 1e-5);
		assertEquals("error", 0.000143644, m.getElement(0, 1), 1e-7);
		assertEquals("error", 0.0043428, m.getElement(1, 0), 1e-6);
		assertEquals("error", 4.91999e-005, m.getElement(1, 1), 1e-8);
		assertEquals("error", 0.000241995, m.getElement(2, 0), 1e-7);
		assertEquals("error", -0.00434716, m.getElement(2, 1), 1e-6);

	}

	/**  */
	public void testGetSKernel() {

		IMatrix m = mSkij;

		assertEquals("error", -11.2062, m.getElement(0, 0), 1e-3);
		assertEquals("error", 14.4681, m.getElement(0, 1), 1e-3);		
		assertEquals("error", 3.73344, m.getElement(1, 0), 1e-4);
		assertEquals("error", 14.1226, m.getElement(1, 1), 1e-3);		
		assertEquals("error", 14.4681, m.getElement(2, 0), 1e-3);
		assertEquals("error", 3.73344, m.getElement(2, 1), 1e-4);

	}

	/**  */
	public void testGetWKernel() {

		IMatrix m = mWijkl;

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
	public void testGetFreeTermMatrixF() {

		IMatrix m = mFijkl;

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
	public void testDijkDeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryTraction.getElement(j) * mDkij.getElement(i, j));				
				strain.addElement(i, arbitraryTraction.getElement(j) * mDekij.getElement(i, j));
			}			
		}
		System.out.print("2DPlaneStrain-Dijk-Deijk:");
		checkPlaneStrainElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testSijkSeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryTraction.getElement(j) * mSkij.getElement(i, j));
				strain.addElement(i, arbitraryTraction.getElement(j) * mSekij.getElement(i, j));	
			}			
		}
		System.out.print("2DPlaneStrain-Sijk-Seijk:");
		checkPlaneStrainElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testFijklFeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));				
			}			
		}
		System.out.print("2DPlaneStrain-Fijkl-Feijkl:");
		checkPlaneStrainElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testWijklWeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));				
			}			
		}
		System.out.print("2DPlaneStrain-Wijkl-Weijkl:");
		checkPlaneStrainElasticStressStrainRelation(stress, strain);
	}

	/** @param stress A vector containing the (3) stress components.
	 * @param strain A vector containing the (3) strain components.*/
	private static void checkPlaneStrainElasticStressStrainRelation(IVector stress, IVector strain) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		double s11 = stress.getElement(0);
		double s22 = stress.getElement(1);
		double s12 = stress.getElement(2);

		double d11 = strain.getElement(0);
		double d22 = strain.getElement(1);
		double d12 = strain.getElement(2);

		// boresi plane strain relations
		double c1 = (1 + dNu) / dE;
		System.out.print(exp.format(d11 / (c1 * (s11 - dNu * (s11 + s22)))) + " ");
		System.out.print(exp.format(d22 / (c1 * (s22 - dNu * (s11 + s22)))) + " ");
		System.out.print(exp.format(d12 / (c1 * s12)) + " ");
		System.out.print("\n");

		assertEquals("error", 1, d11 / (c1 * (s11 - dNu * (s11 + s22))), 1e-10);
		assertEquals("error", 1, d22 / (c1 * (s22 - dNu * (s11 + s22))), 1e-10);
		assertEquals("error", 1, d12 / (c1 * s12), 1e-10);
		
		// aliabadi plane strain relations
		double c2 = (1 - dNu * dNu) / dE;
		double c3 = dNu / (1 - dNu);
		System.out.print(exp.format(d11 / (c2 * (s11 - c3 * s22))) + " ");
		System.out.print(exp.format(d22 / (c2 * (s22 - c3 * s11))) + " ");
		System.out.print(exp.format(d12 / (c1 * s12)) + " ");
		System.out.print("\n");

		assertEquals("error", 1, d11 / (c2 * (s11 - c3 * s22)), 1e-10);
		assertEquals("error", 1, d22 / (c2 * (s22 - c3 * s11)), 1e-10);
		assertEquals("error", 1, d12 / (c1 * s12), 1e-10);

	}
}