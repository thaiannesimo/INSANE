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

public class Kelvin2DPlaneStressTest extends TestCase {

	private static int iDoF = 2;
	private static int iDIV = 3;
	private static IVector vnormal = new IVector(iDoF);
	private static HashMap<String, Double> matValues = new HashMap<String, Double>();

	private static IVector arbitraryDisplacement = new IVector(iDoF);
	private static IVector arbitraryTraction = new IVector(iDoF);	

	private static IVector residualStress = new IVector(iDIV);
	private static IVector residualStrain = new IVector(iDIV);
	
	static {

		vnormal.setElement(0, 0.2747);
		vnormal.setElement(1, 0.9615);

		matValues.put("ELASTICITY", 26710.3);
		matValues.put("POISSON", 0.245);

		arbitraryTraction.setElement(0, 31.9);
		arbitraryTraction.setElement(1, 19.1);
		
		arbitraryDisplacement.setElement(0, -4531.0);
		arbitraryDisplacement.setElement(1, 119.9);

		residualStress.setElement(0, 587.3);
		residualStress.setElement(1, 45.4);
		residualStress.setElement(2, 1283.8);
		
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double c1 = 1.0 / dE;
		double c2 = (1.0 + dNu) / dE;
		
		double s11 = residualStress.getElement(0);
		double s22 = residualStress.getElement(1);
		double s12 = residualStress.getElement(2);
				
		residualStrain.setElement(0, c1 * (s11 - dNu * s22));
		residualStrain.setElement(1, c1 * (s22 - dNu * s11));
		residualStrain.setElement(2, c2 * s12);
		
		System.out.print("2DPlaneStress-residualStress-residualStrain:");
		checkPlaneStressElasticStressStrainRelation(residualStress, residualStrain);
		
	}

	private FundamentalSolution fundSol = new Kelvin2DPlaneStress();
	private IPoint3d p1 = new IPoint3d(2.5, -1.68);
	private IPoint3d p2 = new IPoint3d(-9.87, -1.54);

	//-------------------------------------------------------------------------------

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
	public void testDijkDeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryTraction.getElement(j) * mDkij.getElement(i, j));				
				strain.addElement(i, arbitraryTraction.getElement(j) * mDekij.getElement(i, j));
			}			
		}
		System.out.print("2DPlaneStress-Dijk-Deijk:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testSijkSeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryDisplacement.getElement(j) * mSkij.getElement(i, j));
				strain.addElement(i, arbitraryDisplacement.getElement(j) * mSekij.getElement(i, j));	
			}			
		}
		System.out.print("2DPlaneStress-Sijk-Seijk:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testFijklFeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));				
			}			
		}
		System.out.print("2DPlaneStress-Fijkl-Feijkl:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testWijklWeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));				
			}			
		}
		System.out.print("2DPlaneStress-Wijkl-Weijkl:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
	}

	/** @param stress A vector containing the (3) stress components.
	 * @param strain A vector containing the (3) strain components.*/
	private static void checkPlaneStressElasticStressStrainRelation(IVector stress, IVector strain) {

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

		// mal plane stress relations
		double dMi	= dE / (2.0 * (1.0 + dNu));
		double dLambda	= (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));
		double dLambdaBarra	= (2.0 * dLambda * dMi) / (dLambda + 2.0 * dMi);
		System.out.print(exp.format(s11 / (dLambdaBarra * d22 + (dLambdaBarra + 2 * dMi) * d11)) + " ");
		System.out.print(exp.format(s22 / (dLambdaBarra * d11 + (dLambdaBarra + 2 * dMi) * d22)) + " ");
		System.out.print(exp.format(s12 / (2 * dMi * d12)) + " ");
		System.out.print("\n");
		
		assertEquals("error", 1, s11 / (dLambdaBarra * d22 + (dLambdaBarra + 2 * dMi) * d11), 1e-10);
		assertEquals("error", 1, s22 / (dLambdaBarra * d11 + (dLambdaBarra + 2 * dMi) * d22), 1e-10);
		assertEquals("error", 1, s12 / (2 * dMi * d12), 1e-10);
		
		// aliabadi plane stress relations
		double c1 = 1.0 / dE;
		double c2 = (1.0 + dNu) / dE;
		System.out.print(exp.format(d11 / (c1 * (s11 - dNu * s22))) + " ");
		System.out.print(exp.format(d22 / (c1 * (s22 - dNu * s11))) + " ");
		System.out.print(exp.format(d12 / (c2 * s12)) + " ");
		System.out.print("\n");
		
		assertEquals("error", 1, d11 / (c1 * (s11 - dNu * s22)), 1e-10);
		assertEquals("error", 1, d22 / (c1 * (s22 - dNu * s11)), 1e-10);
		assertEquals("error", 1, d12 / (c2 * s12), 1e-10);

	}
}