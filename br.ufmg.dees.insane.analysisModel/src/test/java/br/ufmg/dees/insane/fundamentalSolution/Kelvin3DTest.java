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

/** A test of class Kelvin3D.
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel
 * @since May 2011
 */

public class Kelvin3DTest extends TestCase {

	private static int iDoF = 3;
	private static int iDIV = 6;
	private static IVector vnormal = new IVector(iDoF);
	private static HashMap<String, Double> matValues = new HashMap<String, Double>();

	private static IVector arbitraryTraction = new IVector(iDoF);
	private static IVector arbitraryDisplacement = new IVector(iDoF);	

	private static IVector residualStress = new IVector(iDIV);
	private static IVector residualStrain = new IVector(iDIV);

	static {

		vnormal.setElement(0, 0.2691);
		vnormal.setElement(1, 0.9417);
		vnormal.setElement(2, -0.2018);

		matValues.put("ELASTICITY", 26710.3);
		matValues.put("POISSON", 0.245);

		arbitraryDisplacement.setElement(0, 31.9);
		arbitraryDisplacement.setElement(1, 19.1);
		arbitraryDisplacement.setElement(2, -27.7);

		arbitraryTraction.setElement(0, -4531.0);
		arbitraryTraction.setElement(1, 119.9);
		arbitraryTraction.setElement(2, 0.0127);

		residualStress.setElement(0, 5659.590009444433);
		residualStress.setElement(1, -1009.736126861031);
		residualStress.setElement(2, -855.3297406029038);
		residualStress.setElement(3, -2997.1297561462316);
		residualStress.setElement(4, -1081.0171282508047);
		residualStress.setElement(5, 341.44962766929075);

		residualStrain.setElement(0, 0.22899522457527977);
		residualStrain.setElement(1, -0.08187028572225717);
		residualStrain.setElement(2, -0.07467321377280814);
		residualStrain.setElement(3, -0.1396999115098691);
		residualStrain.setElement(4, -0.05038754056196494);
		residualStrain.setElement(5, 0.01591538793829598);
		
		System.out.print("3D-residualStress-residualStrain:");
		check3DElasticStressStrainRelation(residualStress, residualStrain);

	}

	private FundamentalSolution fundSol = new Kelvin3D();
	private IPoint3d p1 = new IPoint3d(2.5, -1.68, 1.43);
	private IPoint3d p2 = new IPoint3d(-9.87, -1.54, 3.88);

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

		assertEquals("error", 5.8087e-007, m.getElement(0, 0), 1e-10);
		assertEquals("error", -2.12103e-009, m.getElement(0, 1), 1e-12);
		assertEquals("error", -3.7118e-008, m.getElement(0, 2), 1e-11);

		assertEquals("error", -2.12103e-009, m.getElement(1, 0), 1e-12);
		assertEquals("error", 3.93486e-007, m.getElement(1, 1), 1e-10);
		assertEquals("error", 4.2009e-010, m.getElement(1, 2), 1e-13);

		assertEquals("error", -3.7118e-008, m.getElement(2, 0), 1e-11);
		assertEquals("error", 4.2009e-010, m.getElement(2, 1), 1e-13);
		assertEquals("error", 4.00814e-007, m.getElement(2, 2), 1e-10);

	}

	/**  */
	public void testGetTKernel() {

		IMatrix m = mTij;

		assertEquals("error", 0.000329428, m.getElement(0, 0), 1e-7);
		assertEquals("error", -0.000159776, m.getElement(0, 1), 1e-7);
		assertEquals("error", -3.08325e-005, m.getElement(0, 2), 1e-8);

		assertEquals("error", 0.000153439, m.getElement(1, 0), 1e-7);
		assertEquals("error", 4.95024e-005, m.getElement(1, 1), 1e-8);
		assertEquals("error", -3.06687e-005, m.getElement(1, 2), 1e-8);

		assertEquals("error", -8.00659e-005, m.getElement(2, 0), 1e-8);
		assertEquals("error", 3.19238e-005, m.getElement(2, 1), 1e-8);
		assertEquals("error", 6.04488e-005, m.getElement(2, 2), 1e-8);

	}

	/**  */
	public void testGetEKernel() {

		IMatrix m = mEijk;

		assertEquals("error", 4.40326e-008, m.getElement(0, 0), 1e-12);
		assertEquals("error", -1.51446e-008, m.getElement(0, 1), 1e-12);
		assertEquals("error", -1.34348e-008, m.getElement(0, 2), 1e-12); 

		assertEquals("error", -5.82365e-010, m.getElement(0, 3), 1e-14);
		assertEquals("error", 9.80234e-011, m.getElement(0, 4), 1e-15);
		assertEquals("error", -1.01914e-008, m.getElement(0, 5), 1e-12);


		assertEquals("error", -3.23453e-010, m.getElement(1, 0), 1e-14);
		assertEquals("error", -3.4927e-012, m.getElement(1, 1), 1e-16);
		assertEquals("error", 1.52051e-010, m.getElement(1, 2), 1e-14);

		assertEquals("error", 7.7322e-009, m.getElement(1, 3), 1e-13);
		assertEquals("error", -1.53144e-009, m.getElement(1, 4), 1e-13);
		assertEquals("error", 9.80234e-011, m.getElement(1, 5), 1e-15);

		assertEquals("error", -5.66042e-009, m.getElement(2, 0), 1e-13);
		assertEquals("error", 2.99953e-009, m.getElement(2, 1), 1e-13);
		assertEquals("error", -3.99767e-010, m.getElement(2, 2), 1e-14);

		assertEquals("error", 9.80234e-011, m.getElement(2, 3), 1e-15);
		assertEquals("error", -1.06862e-010, m.getElement(2, 4), 1e-14);
		assertEquals("error", 9.44201e-009, m.getElement(2, 5), 1e-13);

	}

	/**  */
	public void testGetDKernel() {

		IMatrix m = mDkij;

		assertEquals("error", -0.00110394, m.getElement(0, 0), 1e-6);
		assertEquals("error", 8.7419e-006, m.getElement(0, 1), 1e-9);
		assertEquals("error", 0.000152983, m.getElement(0, 2), 1e-7);

		assertEquals("error", 0.000165647, m.getElement(1, 0), 1e-7);
		assertEquals("error", 1.87746e-006, m.getElement(1, 1), 1e-9);
		assertEquals("error", -3.28079e-005, m.getElement(1, 2), 1e-8);

		assertEquals("error", 0.000128964, m.getElement(2, 0), 1e-7);
		assertEquals("error", -1.45958e-006, m.getElement(2, 1), 1e-9);
		assertEquals("error", 4.01208e-005, m.getElement(2, 2), 1e-10);

		assertEquals("error", 1.24941e-005, m.getElement(3, 0), 1e-8);
		assertEquals("error", -0.000165887, m.getElement(3, 1), 1e-7);
		assertEquals("error", -2.103e-006, m.getElement(3, 2), 1e-9);

		assertEquals("error", 0.000218647, m.getElement(4, 0), 1e-8);
		assertEquals("error", -2.103e-006, m.getElement(4, 1), 1e-10);
		assertEquals("error", -0.000202569, m.getElement(4, 2), 1e-8);

		assertEquals("error", -2.103e-006, m.getElement(5, 0), 1e-9);
		assertEquals("error", 3.28555e-005, m.getElement(5, 1), 1e-8);
		assertEquals("error", 2.29262e-006, m.getElement(5, 2), 1e-9);

	}

	/**  */
	public void testGetSKernel() {

		IMatrix m = mSkij;

		assertEquals("error", -1.26073, m.getElement(0, 0), 1e-4);
		assertEquals("error", 0.792049, m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.20591, m.getElement(0, 2), 1e-5);

		assertEquals("error", 0.235831, m.getElement(1, 0), 1e-5);
		assertEquals("error", 0.525564, m.getElement(1, 1), 1e-5);
		assertEquals("error", -0.0450501, m.getElement(1, 2), 1e-5);

		assertEquals("error", 0.193596, m.getElement(2, 0), 1e-5);
		assertEquals("error", 0.0179114, m.getElement(2, 1), 1e-5);
		assertEquals("error", -0.204661, m.getElement(2, 2), 1e-5);

		assertEquals("error", 0.667494, m.getElement(3, 0), 1e-5);
		assertEquals("error", 0.182949, m.getElement(3, 1), 1e-5);
		assertEquals("error", -0.0774534, m.getElement(3, 2), 1e-6);

		assertEquals("error", 0.235135, m.getElement(4, 0), 1e-5);
		assertEquals("error", -0.158861, m.getElement(4, 1), 1e-5);
		assertEquals("error", 0.158006, m.getElement(4, 2), 1e-5);

		assertEquals("error", -0.0781781, m.getElement(5, 0), 1e-5);
		assertEquals("error", -0.0789366, m.getElement(5, 1), 1e-6);
		assertEquals("error",  0.2846, m.getElement(5, 2), 1e-5);

	}

	/**  */
	public void testGetWKernel() {

		IMatrix m = mWijkl;

		assertEquals("error", -0.000162606, m.getElement(0, 0), 1E-8);
		assertEquals("error", 6.24004e-005, m.getElement(0, 1), 1E-9);
		assertEquals("error", 4.96471E-005, m.getElement(0, 2), 1E-9);
		assertEquals("error", 3.27096e-006, m.getElement(0, 3), 1E-10);		
		assertEquals("error", 5.72417e-005, m.getElement(0, 4), 1E-9);
		assertEquals("error", -7.31149e-007, m.getElement(0, 5), 1E-11);

		assertEquals("error", 2.52421E-005, m.getElement(1, 0), 1E-9);
		assertEquals("error", 1.34249e-005, m.getElement(1, 1), 1E-9);
		assertEquals("error", -1.18755e-005, m.getElement(1, 2), 1E-9);
		assertEquals("error", -8.57838e-007, m.getElement(1, 3), 1E-11);		
		assertEquals("error", -7.65167e-006, m.getElement(1, 4), 1E-10);
		assertEquals("error", 1.69903e-007, m.getElement(1, 5), 1E-11);

		assertEquals("error", 1.39419e-005, m.getElement(2, 0), 1E-9);
		assertEquals("error", -1.04225e-005, m.getElement(2, 1), 1E-9);
		assertEquals("error", 2.02474e-005, m.getElement(2, 2), 1E-9);
		assertEquals("error", -2.75783e-007, m.getElement(2, 3), 1E-11);		
		assertEquals("error", -1.21867e-005, m.getElement(2, 4), 1E-9);
		assertEquals("error", 1.37926e-007, m.getElement(2, 5), 1E-11);

		assertEquals("error", 2.85036e-006, m.getElement(3, 0), 1E-10);
		assertEquals("error", -1.27844e-006, m.getElement(3, 1), 1E-10);
		assertEquals("error", -6.96383e-007, m.getElement(3, 2), 1E-11);
		assertEquals("error", 3.19379e-005, m.getElement(3, 3), 1E-9);		
		assertEquals("error", -7.76201E-007, m.getElement(3, 4), 1E-11);
		assertEquals("error", -3.67099e-006, m.getElement(3, 5), 1E-10);

		assertEquals("error", -6.47845e-007, m.getElement(5, 0), 1E-11);
		assertEquals("error", 2.53207e-007, m.getElement(5, 1), 1E-11);
		assertEquals("error", 2.2123e-007, m.getElement(5, 2), 1E-11);
		assertEquals("error", -3.67099e-006, m.getElement(5, 3), 1E-10);
		assertEquals("error", -4.83161E-008, m.getElement(5, 4), 1E-12);
		assertEquals("error", 1.41302e-005, m.getElement(5, 5), 1E-9);

		assertEquals("error", 4.98812e-005, m.getElement(4, 0), 1E-9);
		assertEquals("error", -1.50122e-005, m.getElement(4, 1), 1E-9);
		assertEquals("error", -1.95472e-005, m.getElement(4, 2), 1E-9);
		assertEquals("error", -7.76201E-007, m.getElement(4, 3), 1E-11);
		assertEquals("error", 1.83987e-005, m.getElement(4, 4), 1E-9);
		assertEquals("error", -4.83161E-008, m.getElement(4, 5), 1E-12);

	}

	/**  */
	public void testGetFreeTermMatrixF() {

		IMatrix m = mFijkl;

		assertEquals("error", -0.490066, m.getElement(0, 0), 1E-4);	 
		assertEquals("error", 0.0198675, m.getElement(0, 1), 1E-5);
		assertEquals("error", 0.0198675, m.getElement(0, 2), 1E-5);

		assertEquals("error", 0.0198675, m.getElement(1, 0), 1E-5);
		assertEquals("error", -0.490066, m.getElement(1, 1), 1E-4);
		assertEquals("error", 0.0198675, m.getElement(1, 2), 1E-5);

		assertEquals("error", 0.0198675, m.getElement(2, 0), 1E-5);
		assertEquals("error", 0.0198675, m.getElement(2, 1), 1E-5);
		assertEquals("error", -0.490066, m.getElement(2, 2), 1E-4);

		assertEquals("error", -0.254967, m.getElement(3, 3), 1E-4);
		assertEquals("error", 0, m.getElement(3, 4), 1E-3);
		assertEquals("error", 0, m.getElement(3, 5), 1E-3);

		assertEquals("error", 0, m.getElement(4, 3), 1E-3);
		assertEquals("error", -0.254967, m.getElement(4, 4), 1E-4);
		assertEquals("error", 0, m.getElement(4, 5), 1E-3);

		assertEquals("error", 0, m.getElement(5, 3), 1E-3);
		assertEquals("error", 0, m.getElement(5, 4), 1E-3);
		assertEquals("error", -0.254967, m.getElement(5, 5), 1E-4);

		for (int i = 0; i < 3; i++) {
			for (int j = 3; j < 6; j++) {
				assertEquals("error", 0, m.getElement(i, j), 1E-10);
			}

		}
		for (int i = 3; i < 6; i++) {
			for (int j = 0; j < 3; j++) {
				assertEquals("error", 0, m.getElement(i, j), 1E-10);
			}

		}

	}

	/**  */
	public void testDijkDeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryTraction.getElement(j) * mDkij.getElement(i, j));				
				strain.addElement(i, arbitraryTraction.getElement(j) * mDekij.getElement(i, j));
			}			
		}
		System.out.print("3D-Dijk-Deijk:");
		check3DElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testSijkSeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryDisplacement.getElement(j) * mSkij.getElement(i, j));
				strain.addElement(i, arbitraryDisplacement.getElement(j) * mSekij.getElement(i, j));	
			}			
		}
		System.out.print("3D-Sijk-Seijk:");
		check3DElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testFijklFeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));				
			}			
		}
		System.out.print("3D-Fijkl-Feijkl:");
		check3DElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testWijklWeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));				
			}			
		}
		System.out.print("3D-Wijkl-Weijkl:");
		check3DElasticStressStrainRelation(stress, strain);
	}

	/** @param stress A vector containing the (6) stress components.
	 * @param strain A vector containing the (6) strain components.*/
	private static void check3DElasticStressStrainRelation(IVector stress, IVector strain) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double c1 = (1 + dNu) / dE;
		double c2 = dNu / dE;

		double s11 = stress.getElement(0);
		double s22 = stress.getElement(1);
		double s33 = stress.getElement(2);
		double s12 = stress.getElement(3);
		double s13 = stress.getElement(4);
		double s23 = stress.getElement(5);		
		double dI1 = s11 + s22 + s33;

		double d11 = strain.getElement(0);
		double d22 = strain.getElement(1);
		double d33 = strain.getElement(2);
		double d12 = strain.getElement(3);
		double d13 = strain.getElement(4);
		double d23 = strain.getElement(5);

		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(d11 / (c1 * s11 - c2 * dI1)) + " ");
		System.out.print(exp.format(d22 / (c1 * s22 - c2 * dI1)) + " ");
		System.out.print(exp.format(d33 / (c1 * s33 - c2 * dI1)) + " ");
		System.out.print(exp.format(d12 / (c1 * s12)) + " ");
		System.out.print(exp.format(d13 / (c1 * s13)) + " ");
		System.out.print(exp.format(d23 / (c1 * s23)) + " ");
		System.out.print("\n");

		assertEquals("error", 1, d11 / (c1 * s11 - c2 * dI1), 1e-10);
		assertEquals("error", 1, d22 / (c1 * s22 - c2 * dI1), 1e-10);
		assertEquals("error", 1, d33 / (c1 * s33 - c2 * dI1), 1e-10);
		assertEquals("error", 1, d12 / (c1 * s12), 1e-10);
		assertEquals("error", 1, d13 / (c1 * s13), 1e-10);
		assertEquals("error", 1, d23 / (c1 * s23), 1e-10);

	}
}