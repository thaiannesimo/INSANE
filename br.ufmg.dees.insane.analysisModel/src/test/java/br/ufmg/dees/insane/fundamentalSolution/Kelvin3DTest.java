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
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel, Rodrigo Peixoto
 * @since May 2011 */
public class Kelvin3DTest extends TestCase {

	private static int iDoF = 3;
	private static int iDIV = 6;
	private static IVector vnormal = new IVector(iDoF);
	private static HashMap<String, Double> matValues = new HashMap<String, Double>();

	private static IVector arbitraryTraction = new IVector(iDoF);
	private static IVector arbitraryDisplacement = new IVector(iDoF);	

	private static IVector residualStress = new IVector(iDIV);
	private static IVector residualStrain = new IVector(iDIV);
	
	private static IVector dispDueInitialStress = new IVector(iDoF);
	private static IVector dispDueInitialStrain = new IVector(iDoF);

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
		
		System.out.print("3D-residualStress-residualStrain 02:");
		check3DElasticStressStrainRelation02(residualStress, residualStrain);

	}

	private FundamentalSolution fundSol = new Kelvin3D();
	private IPoint3d p1 = new IPoint3d(2.5, -1.68, 1.43);
	private IPoint3d p2 = new IPoint3d(-9.87, -1.54, 3.88);

	//-------------------------------------------------------------------------------

	// Displacement BIE Fundamental Solutions.
	private IMatrix mUij = fundSol.getKernel(FundamentalSolution.U, p1, p2, vnormal, matValues);
	private IMatrix mTij = fundSol.getKernel(FundamentalSolution.T, p1, p2, vnormal, matValues);
	private IMatrix mEijk = fundSol.getKernel(FundamentalSolution.E, p1, p2, vnormal, matValues);	
	private IMatrix mRijk = fundSol.getKernel(FundamentalSolution.R, p1, p2, vnormal, matValues);

	// Stress BIE Fundamental Solutions.
	private IMatrix mDkij = fundSol.getKernel(FundamentalSolution.D, p1, p2, vnormal, matValues);
	private IMatrix mSkij = fundSol.getKernel(FundamentalSolution.S, p1, p2, vnormal, matValues);	
	private IMatrix mWijkl = fundSol.getKernel(FundamentalSolution.W, p1, p2, vnormal, matValues);
	private IMatrix mVijkl = fundSol.getKernel(FundamentalSolution.V, p1, p2, vnormal, matValues);
	private IMatrix mFijkl = fundSol.getSecondBIEFreeTerm(FundamentalSolution.F, matValues);
	private IMatrix mHijkl = fundSol.getSecondBIEFreeTerm(FundamentalSolution.H, matValues);

	// Strain BIE Fundamental Solutions.
	private IMatrix mDekij = fundSol.getKernel(FundamentalSolution.DE, p1, p2, vnormal, matValues);
	private IMatrix mSekij = fundSol.getKernel(FundamentalSolution.SE, p1, p2, vnormal, matValues);
	private IMatrix mWeijkl = fundSol.getKernel(FundamentalSolution.WE, p1, p2, vnormal, matValues);
	private IMatrix mFeijkl = fundSol.getSecondBIEFreeTerm(FundamentalSolution.FE, matValues);
	private IMatrix mVeijkl = fundSol.getKernel(FundamentalSolution.VE, p1, p2, vnormal, matValues);
	private IMatrix mHeijkl = fundSol.getSecondBIEFreeTerm(FundamentalSolution.HE, matValues);

	//-------------------------------------------------------------------------------

	private IVector stress = new IVector(iDIV);
	private IVector strain = new IVector(iDIV);
	
	private IVector strainDueInitialStress = new IVector(iDIV);
	private IVector strainDueInitialStrain = new IVector(iDIV);
	
	private IVector stressDueInitialStress = new IVector(iDIV);
	private IVector stressDueInitialStrain = new IVector(iDIV);

	/**  */
	public void testGetUKernel() {

		IMatrix m = mUij;
		
		System.out.print("3D-Uij Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(0.580870304884292e-006 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(-0.002121026306891e-006 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(-0.037117960370592e-006 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.002121026306891e-006 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.393486485630744e-006 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(0.000420090093119e-006 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.037117960370592e-006 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.000420090093119e-006 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.400814057112150e-006 / m.getElement(2, 2)) + " ");
		System.out.print("\n");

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
		
		System.out.print("3D-Tij Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(0.329428314337286e-003 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(-0.159775998321707e-003 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(-0.030832450903264e-003 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.153438950058679e-003 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.049502435421410e-003 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.030668695928821e-003 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.080065893699733e-003 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.031923810580755e-003 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.060448828207203e-003 / m.getElement(2, 2)) + " ");
		System.out.print("\n");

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
		
		System.out.print("3D-Eijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(4.40325566574039e-008 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(-1.51445865692778e-008 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(-1.34347784236345e-008 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(-5.823654666462e-010 / m.getElement(0, 3)) + " ");
		System.out.print(exp.format(-1.0191395666308e-008 / m.getElement(0, 4)) + " ");
		System.out.print(exp.format(9.80233990131e-011 / m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-3.234527970095e-010 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(-3.4927011584e-012 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(1.520508471551e-010 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(7.7321971693322e-009 / m.getElement(1, 3)) + " ");
		System.out.print(exp.format(9.80233990131e-011 / m.getElement(1, 4)) + " ");
		System.out.print(exp.format(-1.5314375961895e-009 / m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-5.6604239476665e-009 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(2.999534122452e-009 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(-3.997665675101e-010 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(9.80233990131e-011 / m.getElement(2, 3)) + " ");
		System.out.print(exp.format(9.4420053149755e-009 / m.getElement(2, 4)) + " ");
		System.out.print(exp.format(-1.068618224815e-010 / m.getElement(2, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", 4.40326e-008, m.getElement(0, 0), 1e-12);
		assertEquals("error", -1.51446e-008, m.getElement(0, 1), 1e-12);
		assertEquals("error", -1.34348e-008, m.getElement(0, 2), 1e-12); 

		assertEquals("error", -5.82365e-010, m.getElement(0, 3), 1e-14);
		assertEquals("error", 9.80234e-011, m.getElement(0, 5), 1e-15);
		assertEquals("error", -1.01914e-008, m.getElement(0, 4), 1e-12);


		assertEquals("error", -3.23453e-010, m.getElement(1, 0), 1e-14);
		assertEquals("error", -3.4927e-012, m.getElement(1, 1), 1e-16);
		assertEquals("error", 1.52051e-010, m.getElement(1, 2), 1e-14);

		assertEquals("error", 7.7322e-009, m.getElement(1, 3), 1e-13);
		assertEquals("error", -1.53144e-009, m.getElement(1, 5), 1e-13);
		assertEquals("error", 9.80234e-011, m.getElement(1, 4), 1e-15);

		assertEquals("error", -5.66042e-009, m.getElement(2, 0), 1e-13);
		assertEquals("error", 2.99953e-009, m.getElement(2, 1), 1e-13);
		assertEquals("error", -3.99767e-010, m.getElement(2, 2), 1e-14);

		assertEquals("error", 9.80234e-011, m.getElement(2, 3), 1e-15);
		assertEquals("error", -1.06862e-010, m.getElement(2, 5), 1e-14);
		assertEquals("error", 9.44201e-009, m.getElement(2, 4), 1e-13);

	}
	
	/**  */
	public void testGetRKernel() {

		IMatrix m = mRijk;
		
		System.out.print("3D-Rijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(0.001103943108003 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(-0.000165646650011 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(-0.000128964329921 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(-0.000012494101465 / m.getElement(0, 3)) + " ");
		System.out.print(exp.format(-0.000218646775635 / m.getElement(0, 4)) + " ");
		System.out.print(exp.format(0.000002102999514 / m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.000008741901789 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(-0.000001877459902 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(0.000001459580128 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(0.000165886992813 / m.getElement(1, 3)) + " ");
		System.out.print(exp.format(0.000002102999514 / m.getElement(1, 4)) + " ");
		System.out.print(exp.format(-0.000032855548294 / m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.000152983281301 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.000032807946041 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(-0.000040120842087 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(0.000002102999514 / m.getElement(2, 3)) + " ");
		System.out.print(exp.format(0.000202569312903 / m.getElement(2, 4)) + " ");
		System.out.print(exp.format(-0.000002292619548 / m.getElement(2, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", 0.001103943108003, m.getElement(0, 0), 1e-12);
		assertEquals("error", -0.000165646650011, m.getElement(0, 1), 1e-12);
		assertEquals("error", -0.000128964329921, m.getElement(0, 2), 1e-12); 

		assertEquals("error", -0.000012494101465, m.getElement(0, 3), 1e-14);
		assertEquals("error", -0.000218646775635, m.getElement(0, 4), 1e-15);
		assertEquals("error", 0.000002102999514, m.getElement(0, 5), 1e-12);


		assertEquals("error", -0.000008741901789, m.getElement(1, 0), 1e-14);
		assertEquals("error", -0.000001877459902, m.getElement(1, 1), 1e-15);
		assertEquals("error", 0.000001459580128, m.getElement(1, 2), 1e-14);

		assertEquals("error", 0.000165886992813, m.getElement(1, 3), 1e-13);
		assertEquals("error", 0.000002102999514, m.getElement(1, 4), 1e-13);
		assertEquals("error", -0.000032855548294, m.getElement(1, 5), 1e-15);

		assertEquals("error", -0.000152983281301, m.getElement(2, 0), 1e-13);
		assertEquals("error", 0.000032807946041, m.getElement(2, 1), 1e-13);
		assertEquals("error", -0.000040120842087, m.getElement(2, 2), 1e-14);

		assertEquals("error", 0.000002102999514, m.getElement(2, 3), 1e-15);
		assertEquals("error", 0.000202569312903, m.getElement(2, 4), 1e-14);
		assertEquals("error", -0.000002292619548, m.getElement(2, 5), 1e-13);

	}

	/**  */
	public void testGetDKernel() {

		IMatrix m = mDkij;
		
		System.out.print("3D-Dijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.001103943108003 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.000008741901789 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.000152983281301 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.000165646650011 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.000001877459902 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.000032807946041 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.000128964329921 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.000001459580128 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.000040120842087 / m.getElement(2, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.000012494101465 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(-0.000165886992813 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.000002102999514 / m.getElement(3, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.000218646775635 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.000002102999514 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(-0.000202569312903 / m.getElement(4, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.000002102999514 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(0.000032855548294 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.000002292619548 / m.getElement(5, 2)) + " ");
		System.out.print("\n");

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
	public void testGetDeKernel() {

		IMatrix m = mDekij;
		
		System.out.print("3D-Deijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.440325566574039e-007  / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.003234527970095e-007 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.056604239476665e-007 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.151445865692778e-007 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.000034927011584e-007 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.029995341224520e-007 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.134347784236345e-007 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.001520508471551e-007 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.003997665675101e-007 / m.getElement(2, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.005823654666462e-007 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(-0.077321971693322e-007 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.000980233990131e-007 / m.getElement(3, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.101913956663080e-007 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.000980233990131e-007 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(-0.094420053149755e-007 / m.getElement(4, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.000980233990131e-007 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(0.015314375961895e-007 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.001068618224815e-007 / m.getElement(5, 2)) + " ");
		System.out.print("\n");

		assertEquals("error", -0.440325566574039e-007, m.getElement(0, 0), 1e-6);
		assertEquals("error", 0.003234527970095e-007, m.getElement(0, 1), 1e-9);
		assertEquals("error", 0.056604239476665e-007, m.getElement(0, 2), 1e-7);

		assertEquals("error", 0.151445865692778e-007, m.getElement(1, 0), 1e-7);
		assertEquals("error", 0.000034927011584e-007, m.getElement(1, 1), 1e-9);
		assertEquals("error", -0.029995341224520e-007, m.getElement(1, 2), 1e-8);

		assertEquals("error", 0.134347784236345e-007, m.getElement(2, 0), 1e-7);
		assertEquals("error", -0.001520508471551e-007, m.getElement(2, 1), 1e-9);
		assertEquals("error", 0.003997665675101e-007, m.getElement(2, 2), 1e-10);

		assertEquals("error", 0.005823654666462e-007, m.getElement(3, 0), 1e-8);
		assertEquals("error", -0.077321971693322e-007, m.getElement(3, 1), 1e-7);
		assertEquals("error", -0.000980233990131e-007, m.getElement(3, 2), 1e-9);

		assertEquals("error", 0.101913956663080e-007, m.getElement(4, 0), 1e-8);
		assertEquals("error", -0.000980233990131e-007, m.getElement(4, 1), 1e-10);
		assertEquals("error", -0.094420053149755e-007, m.getElement(4, 2), 1e-8);

		assertEquals("error", -0.000980233990131e-007, m.getElement(5, 0), 1e-9);
		assertEquals("error", 0.015314375961895e-007, m.getElement(5, 1), 1e-8);
		assertEquals("error", 0.001068618224815e-007, m.getElement(5, 2), 1e-9);

	}

	/**  */
	public void testGetSKernel() {

		IMatrix m = mSkij;
		
		System.out.print("3D-Sijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-1.260729853616634 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.792048624723948 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.205910269120213 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.235830969159837 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.525563941879696 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.045050138391908 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.193595907988868 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.017911434893405 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(-0.204661065632462 / m.getElement(2, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.667494384941600 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(0.182948578094621 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.077453361660211 / m.getElement(3, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.235135234005240 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.158860929128628 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(0.158006295534404 / m.getElement(4, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.078178066191643 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(-0.078936648557899 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.284599755156363 / m.getElement(5, 2)) + " ");
		System.out.print("\n");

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
	public void testGetSeKernel() {

		IMatrix m = mSekij;
		
		System.out.print("3D-Seijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.511390526694970e-004 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.246682799300097e-004 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.099994951051162e-004 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.186174915983212e-004 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.122471004546353e-004 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.016980787653604e-004 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.166488633478764e-004 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.114152085122401e-004 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(-0.091377407839260e-004 / m.getElement(2, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.311127358828726e-004 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(0.085274586855184e-004 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.036101966382617e-004 / m.getElement(3, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.109599430308355e-004 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.074047036822926e-004 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(0.073648681572402e-004 / m.getElement(4, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.036439760095767e-004 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(-0.036793344685228e-004 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.132655453203323e-004 / m.getElement(5, 2)) + " ");
		System.out.print("\n");

		assertEquals("error", -0.511390526694970e-004, m.getElement(0, 0), 1e-10);
		assertEquals("error", 0.246682799300097e-004 , m.getElement(0, 1), 1e-10);
		assertEquals("error", 0.099994951051162e-004, m.getElement(0, 2), 1e-10);

		assertEquals("error", 0.186174915983212e-004, m.getElement(1, 0), 1e-10);
		assertEquals("error", 0.122471004546353e-004, m.getElement(1, 1), 1e-10);
		assertEquals("error", -0.016980787653604e-004, m.getElement(1, 2), 1e-10);

		assertEquals("error", 0.166488633478764e-004, m.getElement(2, 0), 1e-10);
		assertEquals("error", -0.114152085122401e-004, m.getElement(2, 1), 1e-10);
		assertEquals("error", -0.091377407839260e-004, m.getElement(2, 2), 1e-10);

		assertEquals("error", 0.311127358828726e-004, m.getElement(3, 0), 1e-10);
		assertEquals("error", 0.085274586855184e-004, m.getElement(3, 1), 1e-10);
		assertEquals("error", -0.036101966382617e-004, m.getElement(3, 2), 1e-10);

		assertEquals("error", 0.109599430308355e-004, m.getElement(4, 0), 1e-10);
		assertEquals("error", -0.074047036822926e-004, m.getElement(4, 1), 1e-10);
		assertEquals("error", 0.073648681572402e-004, m.getElement(4, 2), 1e-10);

		assertEquals("error", -0.036439760095767e-004, m.getElement(5, 0), 1e-10);
		assertEquals("error", -0.036793344685228e-004, m.getElement(5, 1), 1e-10);
		assertEquals("error",  0.132655453203323e-004, m.getElement(5, 2), 1e-10);

	}

	/**  */
	public void testGetWKernel() {

		IMatrix m = mWijkl;
		
		System.out.print("3D-Wijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.162605725875615e-003 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.062400375697099e-003 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.049647050299901e-003 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(0.003270955851621e-003 / m.getElement(0, 3)) + " ");
		System.out.print(exp.format(0.057241727403369e-003 / m.getElement(0, 4)) + " ");
		System.out.print(exp.format(-0.000731148876170e-003 / m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.025242130228780e-003 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.013424896859361e-003 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.011875509869438e-003 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(-0.000857838221738e-003 / m.getElement(1, 3)) + " ");
		System.out.print(exp.format(-0.007651670582179e-003 / m.getElement(1, 4)) + " ");
		System.out.print(exp.format(0.000169903285631e-003 / m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.013941863590216e-003 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.010422451110804e-003 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.020247370180500e-003 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(-0.000275783430160e-003 / m.getElement(2, 3)) + " ");
		System.out.print(exp.format(-0.012186708326043e-003 / m.getElement(2, 4)) + " ");
		System.out.print(exp.format(0.000137925559066e-003 / m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.002850355948864e-003 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(-0.001278438124495e-003 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.000696383332917e-003 / m.getElement(3, 2)) + " ");
		System.out.print(exp.format(0.031937861632983e-003 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(-0.000776201008034e-003 / m.getElement(3, 4)) + " ");
		System.out.print(exp.format(-0.003670992931089e-003 / m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.049881229105127e-003 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.015012168880421e-003 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(-0.019547206624285e-003 / m.getElement(4, 2)) + " ");
		System.out.print(exp.format(-0.000776201008034e-003 / m.getElement(4, 3)) + " ");
		System.out.print(exp.format(0.018398698335708e-003 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(-0.000048316135812e-003 / m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.000647844934234e-003 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(0.000253207227568e-003 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.000221229501002e-003 / m.getElement(5, 2)) + " ");
		System.out.print(exp.format(-0.003670992931089e-003 / m.getElement(5, 3)) + " ");
		System.out.print(exp.format(-0.000048316135812e-003 / m.getElement(5, 4)) + " ");
		System.out.print(exp.format(0.014130169449186e-003 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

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
	public void testGetWeKernel() {

		IMatrix m = mWeijkl;
		
		System.out.print("3D-Weijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.644716848411546e-008 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.230865158716684e-008 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.178193223302213e-008 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(0.013285860347268e-008 / m.getElement(0, 3)) + " ");
		System.out.print(exp.format(0.232502556077182e-008 / m.getElement(0, 4)) + " ");
		System.out.print(exp.format(-0.003019685076997e-008 / m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.230865158716684e-008 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.002584416257842e-008 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.108571011509180e-008 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(-0.005958957649282e-008 / m.getElement(1, 3)) + " ");
		System.out.print(exp.format(-0.069973569207847e-008 / m.getElement(1, 4)) + " ");
		System.out.print(exp.format(0.001180230092218e-008 / m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.178193223302213e-008 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.108571011509180e-008 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.041157691134268e-008 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(-0.003245928534990e-008 / m.getElement(2, 3)) + " ");
		System.out.print(exp.format(-0.091111939016913e-008 / m.getElement(2, 4)) + " ");
		System.out.print(exp.format(0.001031177967855e-008 / m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.013285860347268e-008 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(-0.005958957649282e-008 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.003245928534990e-008 / m.getElement(3, 2)) + " ");
		System.out.print(exp.format(0.148866309000887e-008 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(-0.003617968555209e-008 / m.getElement(3, 4)) + " ");
		System.out.print(exp.format(-0.017110950454339e-008 / m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.232502556077182e-008 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.069973569207847e-008 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(-0.091111939016913e-008 / m.getElement(4, 2)) + " ");
		System.out.print(exp.format(-0.003617968555209e-008 / m.getElement(4, 3)) + " ");
		System.out.print(exp.format(0.085758600345021e-008 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(-0.000225207463361e-008 / m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.003019685076997e-008 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(0.001180230092218e-008 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.001031177967855e-008 / m.getElement(5, 2)) + " ");
		System.out.print(exp.format(-0.017110950454339e-008 / m.getElement(5, 3)) + " ");
		System.out.print(exp.format(-0.000225207463361e-008 / m.getElement(5, 4)) + " ");
		System.out.print(exp.format(0.065862461163810e-008 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", -0.644716848411546e-008, m.getElement(0, 0), 1E-8);
		assertEquals("error", 0.230865158716684e-008, m.getElement(0, 1), 1E-9);
		assertEquals("error", 0.178193223302213e-008, m.getElement(0, 2), 1E-9);
		assertEquals("error", 0.013285860347268e-008, m.getElement(0, 3), 1E-10);		
		assertEquals("error", 0.232502556077182e-008, m.getElement(0, 4), 1E-9);
		assertEquals("error", -0.003019685076997e-008, m.getElement(0, 5), 1E-11);

		assertEquals("error", 0.230865158716684e-008, m.getElement(1, 0), 1E-9);
		assertEquals("error", 0.002584416257842e-008, m.getElement(1, 1), 1E-9);
		assertEquals("error", -0.108571011509180e-008, m.getElement(1, 2), 1E-9);
		assertEquals("error", -0.005958957649282e-008, m.getElement(1, 3), 1E-11);		
		assertEquals("error", -0.069973569207847e-008, m.getElement(1, 4), 1E-10);
		assertEquals("error", 0.001180230092218e-008, m.getElement(1, 5), 1E-11);

		assertEquals("error", 0.178193223302213e-008, m.getElement(2, 0), 1E-9);
		assertEquals("error", -0.108571011509180e-008, m.getElement(2, 1), 1E-9);
		assertEquals("error", 0.041157691134268e-008, m.getElement(2, 2), 1E-9);
		assertEquals("error", -0.003245928534990e-008, m.getElement(2, 3), 1E-11);		
		assertEquals("error", -0.091111939016913e-008, m.getElement(2, 4), 1E-9);
		assertEquals("error", 0.001031177967855e-008, m.getElement(2, 5), 1E-11);

		assertEquals("error", 0.013285860347268e-008, m.getElement(3, 0), 1E-10);
		assertEquals("error", -0.005958957649282e-008, m.getElement(3, 1), 1E-10);
		assertEquals("error", -0.003245928534990e-008, m.getElement(3, 2), 1E-11);
		assertEquals("error", 0.148866309000887e-008, m.getElement(3, 3), 1E-9);		
		assertEquals("error", -0.003617968555209e-008, m.getElement(3, 4), 1E-11);
		assertEquals("error", -0.017110950454339e-008, m.getElement(3, 5), 1E-10);

		assertEquals("error", 0.232502556077182e-008, m.getElement(4, 0), 1E-11);
		assertEquals("error", -0.069973569207847e-008, m.getElement(4, 1), 1E-11);
		assertEquals("error", -0.091111939016913e-008, m.getElement(4, 2), 1E-11);
		assertEquals("error", -0.003617968555209e-008, m.getElement(4, 3), 1E-10);
		assertEquals("error", 0.085758600345021e-008, m.getElement(4, 4), 1E-12);
		assertEquals("error", -0.000225207463361e-008, m.getElement(4, 5), 1E-9);

		assertEquals("error", -0.003019685076997e-008, m.getElement(5, 0), 1E-9);
		assertEquals("error", 0.001180230092218e-008, m.getElement(5, 1), 1E-9);
		assertEquals("error", 0.001031177967855e-008, m.getElement(5, 2), 1E-9);
		assertEquals("error", -0.017110950454339e-008, m.getElement(5, 3), 1E-11);
		assertEquals("error", -0.000225207463361e-008, m.getElement(5, 4), 1E-9);
		assertEquals("error", 0.065862461163810e-008, m.getElement(5, 5), 1E-12);

	}

	/**  */
	public void testGetVeKernel() {

		IMatrix m = mVeijkl;
		
		System.out.print("3D-Veijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.162605725875615e-003 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.025242130228780e-003 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.013941863590216e-003 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(0.002850355948864e-003 / m.getElement(0, 3)) + " ");
		System.out.print(exp.format(0.049881229105127e-003 / m.getElement(0, 4)) + " ");
		System.out.print(exp.format(-0.000647844934234e-003 / m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.062400375697099e-003 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.013424896859361e-003 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.010422451110804e-003 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(-0.001278438124495e-003 / m.getElement(1, 3)) + " ");
		System.out.print(exp.format(-0.015012168880421e-003 / m.getElement(1, 4)) + " ");
		System.out.print(exp.format(0.000253207227568e-003 / m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.049647050299901e-003 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.011875509869438e-003 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.020247370180500e-003 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(-0.000696383332917e-003 / m.getElement(2, 3)) + " ");
		System.out.print(exp.format(-0.019547206624285e-003 / m.getElement(2, 4)) + " ");
		System.out.print(exp.format(0.000221229501002e-003 / m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.003270955851621e-003 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(-0.000857838221738e-003 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.000275783430160e-003 / m.getElement(3, 2)) + " ");
		System.out.print(exp.format(0.031937861632983e-003 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(-0.000776201008034e-003 / m.getElement(3, 4)) + " ");
		System.out.print(exp.format(-0.003670992931089e-003 / m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.057241727403369e-003 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.007651670582179e-003 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(-0.012186708326043e-003 / m.getElement(4, 2)) + " ");
		System.out.print(exp.format(-0.000776201008034e-003 / m.getElement(4, 3)) + " ");
		System.out.print(exp.format(0.018398698335708e-003 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(-0.000048316135812e-003 / m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.000731148876170e-003 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(0.000169903285631e-003 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.000137925559066e-003 / m.getElement(5, 2)) + " ");
		System.out.print(exp.format(-0.003670992931089e-003 / m.getElement(5, 3)) + " ");
		System.out.print(exp.format(-0.000048316135812e-003 / m.getElement(5, 4)) + " ");
		System.out.print(exp.format(0.014130169449186e-003 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", -0.162605725875615e-003, m.getElement(0, 0), 1E-8);
		assertEquals("error", 0.025242130228780e-003, m.getElement(0, 1), 1E-9);
		assertEquals("error", 0.013941863590216e-003, m.getElement(0, 2), 1E-9);
		assertEquals("error", 0.002850355948864e-003, m.getElement(0, 3), 1E-10);		
		assertEquals("error", 0.049881229105127e-003, m.getElement(0, 4), 1E-9);
		assertEquals("error", -0.000647844934234e-003, m.getElement(0, 5), 1E-11);

		assertEquals("error", 0.062400375697099e-003, m.getElement(1, 0), 1E-9);
		assertEquals("error", 0.013424896859361e-003, m.getElement(1, 1), 1E-9);
		assertEquals("error", -0.010422451110804e-003, m.getElement(1, 2), 1E-9);
		assertEquals("error", -0.001278438124495e-003, m.getElement(1, 3), 1E-11);		
		assertEquals("error", -0.015012168880421e-003, m.getElement(1, 4), 1E-10);
		assertEquals("error", 0.000253207227568e-003, m.getElement(1, 5), 1E-11);

		assertEquals("error", 0.049647050299901e-003, m.getElement(2, 0), 1E-9);
		assertEquals("error", -0.011875509869438e-003, m.getElement(2, 1), 1E-9);
		assertEquals("error", 0.020247370180500e-003, m.getElement(2, 2), 1E-9);
		assertEquals("error", -0.000696383332917e-003, m.getElement(2, 3), 1E-11);		
		assertEquals("error", -0.019547206624285e-003, m.getElement(2, 4), 1E-9);
		assertEquals("error", 0.000221229501002e-003, m.getElement(2, 5), 1E-11);

		assertEquals("error", 0.003270955851621e-003, m.getElement(3, 0), 1E-10);
		assertEquals("error", -0.000857838221738e-003, m.getElement(3, 1), 1E-10);
		assertEquals("error", -0.000275783430160e-003, m.getElement(3, 2), 1E-11);
		assertEquals("error", 0.031937861632983e-003, m.getElement(3, 3), 1E-9);		
		assertEquals("error", -0.000776201008034e-003, m.getElement(3, 4), 1E-11);
		assertEquals("error", -0.003670992931089e-003, m.getElement(3, 5), 1E-10);

		assertEquals("error", 0.057241727403369e-003, m.getElement(4, 0), 1E-11);
		assertEquals("error", -0.007651670582179e-003, m.getElement(4, 1), 1E-11);
		assertEquals("error", -0.012186708326043e-003, m.getElement(4, 2), 1E-11);
		assertEquals("error", -0.000776201008034e-003, m.getElement(4, 3), 1E-10);
		assertEquals("error", 0.018398698335708e-003, m.getElement(4, 4), 1E-12);
		assertEquals("error", -0.000048316135812e-003, m.getElement(4, 5), 1E-9);

		assertEquals("error", -0.000731148876170e-003, m.getElement(5, 0), 1E-9);
		assertEquals("error", 0.000169903285631e-003, m.getElement(5, 1), 1E-9);
		assertEquals("error", 0.000137925559066e-003, m.getElement(5, 2), 1E-9);
		assertEquals("error", -0.003670992931089e-003, m.getElement(5, 3), 1E-11);
		assertEquals("error", -0.000048316135812e-003, m.getElement(5, 4), 1E-9);
		assertEquals("error", 0.014130169449186e-003, m.getElement(5, 5), 1E-12);

	}
	
	/**  */
	public void testGetVKernel() {

		IMatrix m = mVijkl;
		
		System.out.print("3D-Vijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-4.009624442321405 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.817669111765066 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.544058551639148 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(0.070175270749844 / m.getElement(0, 3)) + " ");
		System.out.print(exp.format(1.228067238122262 / m.getElement(0, 4)) + " ");
		System.out.print(exp.format(-0.015686109098128 / m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.817669111765066 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.564141522634791 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(0.021345174162310 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(-0.018404109441042 / m.getElement(1, 3)) + " ");
		System.out.print(exp.format(-0.164159370884471 / m.getElement(1, 4)) + " ");
		System.out.print(exp.format(0.003645114642729 / m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.544058551639148 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.021345174162310 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.679337244553563 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(-0.005916673216549 / m.getElement(2, 3)) + " ");
		System.out.print(exp.format(-0.261454325623377 / m.getElement(2, 4)) + " ");
		System.out.print(exp.format(0.002959062699052 / m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.070175270749844 / m.getElement(3, 0)) + " ");
		System.out.print(exp.format(-0.018404109441042 / m.getElement(3, 1)) + " ");
		System.out.print(exp.format(-0.005916673216549 / m.getElement(3, 2)) + " ");
		System.out.print(exp.format(0.685196679177082 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(-0.016652660068181 / m.getElement(3, 4)) + " ");
		System.out.print(exp.format(-0.078757688744784 / m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.228067238122262 / m.getElement(4, 0)) + " ");
		System.out.print(exp.format(-0.164159370884471 / m.getElement(4, 1)) + " ");
		System.out.print(exp.format(-0.261454325623377 / m.getElement(4, 2)) + " ");
		System.out.print(exp.format(-0.016652660068181 / m.getElement(4, 3)) + " ");
		System.out.print(exp.format(0.394726708559239 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(-0.001036577094282 / m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.015686109098128 / m.getElement(5, 0)) + " ");
		System.out.print(exp.format(0.003645114642729 / m.getElement(5, 1)) + " ");
		System.out.print(exp.format(0.002959062699052 / m.getElement(5, 2)) + " ");
		System.out.print(exp.format(-0.078757688744784 / m.getElement(5, 3)) + " ");
		System.out.print(exp.format(-0.001036577094282 / m.getElement(5, 4)) + " ");
		System.out.print(exp.format(0.303149449830204 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", -4.009624442321405, m.getElement(0, 0), 1E-8);
		assertEquals("error", 0.817669111765066, m.getElement(0, 1), 1E-9);
		assertEquals("error", 0.544058551639148, m.getElement(0, 2), 1E-9);
		assertEquals("error", 0.070175270749844, m.getElement(0, 3), 1E-10);		
		assertEquals("error", 1.228067238122262, m.getElement(0, 4), 1E-9);
		assertEquals("error", -0.015686109098128, m.getElement(0, 5), 1E-11);

		assertEquals("error", 0.817669111765066, m.getElement(1, 0), 1E-9);
		assertEquals("error", 0.564141522634791, m.getElement(1, 1), 1E-9);
		assertEquals("error", 0.021345174162310, m.getElement(1, 2), 1E-9);
		assertEquals("error", -0.018404109441042, m.getElement(1, 3), 1E-11);		
		assertEquals("error", -0.164159370884471, m.getElement(1, 4), 1E-10);
		assertEquals("error", 0.003645114642729, m.getElement(1, 5), 1E-11);

		assertEquals("error", 0.544058551639148, m.getElement(2, 0), 1E-9);
		assertEquals("error", 0.021345174162310, m.getElement(2, 1), 1E-9);
		assertEquals("error", 0.679337244553563, m.getElement(2, 2), 1E-9);
		assertEquals("error", -0.005916673216549, m.getElement(2, 3), 1E-11);		
		assertEquals("error", -0.261454325623377, m.getElement(2, 4), 1E-9);
		assertEquals("error", 0.002959062699052, m.getElement(2, 5), 1E-11);

		assertEquals("error", 0.070175270749844, m.getElement(3, 0), 1E-10);
		assertEquals("error", -0.018404109441042, m.getElement(3, 1), 1E-10);
		assertEquals("error", -0.005916673216549, m.getElement(3, 2), 1E-11);
		assertEquals("error", 0.685196679177082, m.getElement(3, 3), 1E-9);		
		assertEquals("error", -0.016652660068181, m.getElement(3, 4), 1E-11);
		assertEquals("error", -0.078757688744784, m.getElement(3, 5), 1E-10);

		assertEquals("error", 1.228067238122262, m.getElement(4, 0), 1E-11);
		assertEquals("error", -0.164159370884471, m.getElement(4, 1), 1E-11);
		assertEquals("error", -0.261454325623377, m.getElement(4, 2), 1E-11);
		assertEquals("error", -0.016652660068181, m.getElement(4, 3), 1E-10);
		assertEquals("error", 0.394726708559239, m.getElement(4, 4), 1E-12);
		assertEquals("error", -0.001036577094282, m.getElement(4, 5), 1E-9);

		assertEquals("error", -0.015686109098128, m.getElement(5, 0), 1E-9);
		assertEquals("error", 0.003645114642729, m.getElement(5, 1), 1E-9);
		assertEquals("error", 0.002959062699052, m.getElement(5, 2), 1E-9);
		assertEquals("error", -0.078757688744784, m.getElement(5, 3), 1E-11);
		assertEquals("error", -0.001036577094282, m.getElement(5, 4), 1E-9);
		assertEquals("error", 0.303149449830204, m.getElement(5, 5), 1E-12);

	}
	
	/**  */
	public void testGetFreeTermMatrixF() {

		IMatrix m = mFijkl;
		
		System.out.print("3D-Fijkl free trem Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-0.490066225165563 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.019867549668874 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(-0.490066225165563 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.019867549668874 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(-0.490066225165563 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(3, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 2)) + " ");
		System.out.print(exp.format(-0.254966887417219 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(4, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 3)) + " ");
		System.out.print(exp.format(-0.254966887417219 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(5, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 4)) + " ");
		System.out.print(exp.format(-0.254966887417219 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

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
	public void testGetFreeTermMatrixFe() {

		IMatrix m = mFeijkl;
		
		System.out.print("3D-Feijkl free trem Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(0.187268085905695e-004 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(-0.041157821078175e-004 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(-0.041157821078175e-004 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.041157821078175e-004 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.187268085905695e-004 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.041157821078175e-004 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.041157821078175e-004 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.041157821078175e-004 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.187268085905695e-004 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(3, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 2)) + " ");
		System.out.print(exp.format(0.114212953491935e-004 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(4, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 3)) + " ");
		System.out.print(exp.format(0.114212953491935e-004 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(5, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 4)) + " ");
		System.out.print(exp.format(0.114212953491935e-004 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", 0.187268085905695e-004, m.getElement(0, 0), 1E-10);	 
		assertEquals("error", -0.041157821078175e-004, m.getElement(0, 1), 1E-10);
		assertEquals("error", -0.041157821078175e-004, m.getElement(0, 2), 1E-10);

		assertEquals("error", -0.041157821078175e-004, m.getElement(1, 0), 1E-10);
		assertEquals("error", 0.187268085905695e-004, m.getElement(1, 1), 1E-10);
		assertEquals("error", -0.041157821078175e-004, m.getElement(1, 2), 1E-10);

		assertEquals("error", -0.041157821078175e-004, m.getElement(2, 0), 1E-10);
		assertEquals("error", -0.041157821078175e-004, m.getElement(2, 1), 1E-10);
		assertEquals("error", 0.187268085905695e-004, m.getElement(2, 2), 1E-10);

		assertEquals("error", 0.114212953491935e-004, m.getElement(3, 3), 1E-10);
		assertEquals("error", 0, m.getElement(3, 4), 1E-3);
		assertEquals("error", 0, m.getElement(3, 5), 1E-3);

		assertEquals("error", 0, m.getElement(4, 3), 1E-3);
		assertEquals("error", 0.114212953491935e-004, m.getElement(4, 4), 1E-10);
		assertEquals("error", 0, m.getElement(4, 5), 1E-3);

		assertEquals("error", 0, m.getElement(5, 3), 1E-3);
		assertEquals("error", 0, m.getElement(5, 4), 1E-3);
		assertEquals("error", 0.114212953491935e-004, m.getElement(5, 5), 1E-10);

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
	public void testGetFreeTermMatrixHe() {

		IMatrix m = mHeijkl;
		
		System.out.print("3D-Heijkl free trem Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(0.509933774834437 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.019867549668874 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(0.509933774834437 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(0.019867549668874 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(0.019867549668874 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(0.509933774834437 / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(3, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 2)) + " ");
		System.out.print(exp.format(0.245033112582781 / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(4, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 3)) + " ");
		System.out.print(exp.format(0.245033112582781 / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(5, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 4)) + " ");
		System.out.print(exp.format(0.245033112582781 / m.getElement(5, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", 0.509933774834437, m.getElement(0, 0), 1E-10);	 
		assertEquals("error", 0.019867549668874, m.getElement(0, 1), 1E-10);
		assertEquals("error", 0.019867549668874, m.getElement(0, 2), 1E-10);

		assertEquals("error", 0.019867549668874, m.getElement(1, 0), 1E-10);
		assertEquals("error", 0.509933774834437, m.getElement(1, 1), 1E-10);
		assertEquals("error", 0.019867549668874, m.getElement(1, 2), 1E-10);

		assertEquals("error", 0.019867549668874, m.getElement(2, 0), 1E-10);
		assertEquals("error", 0.019867549668874, m.getElement(2, 1), 1E-10);
		assertEquals("error", 0.509933774834437, m.getElement(2, 2), 1E-10);

		assertEquals("error", 0.245033112582781, m.getElement(3, 3), 1E-10);
		assertEquals("error", 0, m.getElement(3, 4), 1E-3);
		assertEquals("error", 0, m.getElement(3, 5), 1E-3);

		assertEquals("error", 0, m.getElement(4, 3), 1E-3);
		assertEquals("error", 0.245033112582781, m.getElement(4, 4), 1E-10);
		assertEquals("error", 0, m.getElement(4, 5), 1E-3);

		assertEquals("error", 0, m.getElement(5, 3), 1E-3);
		assertEquals("error", 0, m.getElement(5, 4), 1E-3);
		assertEquals("error", 0.245033112582781, m.getElement(5, 5), 1E-10);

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
	public void testGetFreeTermMatrixH() {

		IMatrix m = mHijkl;
		
		System.out.print("3D-Hijkl free trem Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(-1.515518320522709e+004 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(-0.421503532895378e+004  / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(-0.421503532895378e+004  / m.getElement(0, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.421503532895378e+004  / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(-1.51551832052270e+004  / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(-0.421503532895378e+004  / m.getElement(1, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(-0.421503532895378e+004  / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(-0.421503532895378e+004  / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(-1.515518320522709e+004  / m.getElement(2, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(3, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 2)) + " ");
		System.out.print(exp.format(-0.547007393813665e+004  / m.getElement(3, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(3, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(4, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 3)) + " ");
		System.out.print(exp.format(-0.547007393813665e+004  / m.getElement(4, 4)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(4, 5)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(5, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 2)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 3)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(5, 4)) + " ");
		System.out.print(exp.format(-0.547007393813665e+004  / m.getElement(5, 5)) + " ");
		System.out.print("\n");

		assertEquals("error", -1.515518320522709e+004, m.getElement(0, 0), 1E-10);	 
		assertEquals("error", -0.421503532895378e+004, m.getElement(0, 1), 1E-10);
		assertEquals("error", -0.421503532895378e+004, m.getElement(0, 2), 1E-10);

		assertEquals("error", -0.421503532895378e+004, m.getElement(1, 0), 1E-10);
		assertEquals("error", -1.515518320522709e+004, m.getElement(1, 1), 1E-10);
		assertEquals("error", -0.421503532895378e+004, m.getElement(1, 2), 1E-10);

		assertEquals("error", -0.421503532895378e+004, m.getElement(2, 0), 1E-10);
		assertEquals("error", -0.421503532895378e+004, m.getElement(2, 1), 1E-10);
		assertEquals("error", -1.515518320522709e+004, m.getElement(2, 2), 1E-10);

		assertEquals("error", -0.547007393813665e+004, m.getElement(3, 3), 1E-10);
		assertEquals("error", 0, m.getElement(3, 4), 1E-3);
		assertEquals("error", 0, m.getElement(3, 5), 1E-3);

		assertEquals("error", 0, m.getElement(4, 3), 1E-3);
		assertEquals("error", -0.547007393813665e+004, m.getElement(4, 4), 1E-10);
		assertEquals("error", 0, m.getElement(4, 5), 1E-3);

		assertEquals("error", 0, m.getElement(5, 3), 1E-3);
		assertEquals("error", 0, m.getElement(5, 4), 1E-3);
		assertEquals("error", -0.547007393813665e+004, m.getElement(5, 5), 1E-10);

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
			for (int k = 3; k < iDIV; k++) {
				stress.addElement(i, residualStress.getElement(k) * mFijkl.getElement(i, k));
				strain.addElement(i, residualStress.getElement(k) * mFeijkl.getElement(i, k));				
			}
			stress.addElement(i, residualStress.getElement(i));
			//strain.addElement(i, -residualStrain.getElement(i));
		}
		System.out.print("3D-Fijkl-Feijkl:");
		check3DElasticStressStrainRelation(stress, strain);
	}
	
	/**  */
	public void testHijklHeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStrain.getElement(j) * mHijkl.getElement(i, j));
				strain.addElement(i, residualStrain.getElement(j) * mHeijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				stress.addElement(i, residualStrain.getElement(k) * mHijkl.getElement(i, k));
				strain.addElement(i, residualStrain.getElement(k) * mHeijkl.getElement(i, k));				
			}
			//stress.addElement(i, residualStress.getElement(i));
			strain.addElement(i, -residualStrain.getElement(i));
		}
		System.out.print("3D-Hijkl-Heijkl:");
		check3DElasticStressStrainRelation(stress, strain);
	}

	/**  */
	public void testWijklWeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				stress.addElement(i, residualStress.getElement(k) * mWijkl.getElement(i, k));
				strain.addElement(i, residualStress.getElement(k) * mWeijkl.getElement(i, k));				
			}
		}
		System.out.print("3D-Wijkl-Weijkl:");
		check3DElasticStressStrainRelation(stress, strain);
	}
	
	/**  */
	public void testVijklVeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStrain.getElement(j) * mVijkl.getElement(i, j));
				strain.addElement(i, residualStrain.getElement(j) * mVeijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				stress.addElement(i, residualStrain.getElement(k) * mVijkl.getElement(i, k));
				strain.addElement(i, residualStrain.getElement(k) * mVeijkl.getElement(i, k));				
			}
		}
		System.out.print("3D-Vijkl-Veijkl:");
		check3DElasticStressStrainRelation(stress, strain);
	}
	
	/**  */
	public void testWeijklVeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(j) * mVeijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(k) * mWeijkl.getElement(i, k));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(k) * mVeijkl.getElement(i, k));				
			}
		}
		System.out.print("3D-Weijkl-Veijkl:");
		assertVectors(strainDueInitialStress, strainDueInitialStrain);
	}
	
	/**  */
	public void testWijklVijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(j) * mVijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(k) * mWijkl.getElement(i, k));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(k) * mVijkl.getElement(i, k));				
			}
		}
		System.out.print("3D-Wijkl-Vijkl:");
		assertVectors(stressDueInitialStress, stressDueInitialStrain);
	}

	/**  */
	public void testFeijklHeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(j) * mHeijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(k) * mFeijkl.getElement(i, k));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(k) * mHeijkl.getElement(i, k));				
			}
		}
		System.out.print("3D-Feijkl-Heijkl:");
		assertVectors(strainDueInitialStress, strainDueInitialStrain);
	}
	
	/**  */
	public void testFijklHijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(j) * mHijkl.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(k) * mFijkl.getElement(i, k));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(k) * mHijkl.getElement(i, k));				
			}
		}
		System.out.print("3D-Fijkl-Hijkl:");
		assertVectors(stressDueInitialStress, stressDueInitialStrain);
	}

	/**  */
	public void testEijRijk() {
		for (int i = 0; i < iDoF; i++) {
			for (int j = 0; j < iDIV; j++) {
				dispDueInitialStress.addElement(i, residualStress.getElement(j) * mEijk.getElement(i, j));
				dispDueInitialStrain.addElement(i, residualStrain.getElement(j) * mRijk.getElement(i, j));				
			}
			for (int k = 3; k < iDIV; k++) {
				dispDueInitialStress.addElement(i, residualStress.getElement(k) * mEijk.getElement(i, k));
				dispDueInitialStrain.addElement(i, residualStrain.getElement(k) * mRijk.getElement(i, k));				
			}
		}
		System.out.print("3D-Eijk-Rijk:");
		assertVectors(dispDueInitialStress, dispDueInitialStrain);
	}
	
	/** @param v1 The first vector.
	 * @param v2 The second vector. */
	private void assertVectors(IVector v1, IVector v2) {

		assertEquals("error", v1.getSize(), v2.getSize());

		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		for (int i = 0; i < v1.getSize(); i++) {
			System.out.print(exp.format(v1.getElement(i) / v2.getElement(i)) + " ");
		}
		System.out.print("\n");

		for (int i = 0; i < v1.getSize(); i++) {
			assertEquals("error", 1, v1.getElement(i) / v2.getElement(i), 1e-10);			
		}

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
	
	/** @param stress A vector containing the (6) stress components.
	 * @param strain A vector containing the (6) strain components.*/
	private static void check3DElasticStressStrainRelation02(IVector stress, IVector strain) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));
		double c1 = 2.0 * dG;
		double c2 = c1 * dNu / (1.0 - (2.0 * dNu));

		double s11 = stress.getElement(0);
		double s22 = stress.getElement(1);
		double s33 = stress.getElement(2);
		double s12 = stress.getElement(3);
		double s13 = stress.getElement(4);
		double s23 = stress.getElement(5);		

		double d11 = strain.getElement(0);
		double d22 = strain.getElement(1);
		double d33 = strain.getElement(2);
		double d12 = strain.getElement(3);
		double d13 = strain.getElement(4);
		double d23 = strain.getElement(5);
		double dI1 = d11 + d22 + d33;

		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(s11 / (c1 * d11 + c2 * dI1)) + " ");
		System.out.print(exp.format(s22 / (c1 * d22 + c2 * dI1)) + " ");
		System.out.print(exp.format(s33 / (c1 * d33 + c2 * dI1)) + " ");
		System.out.print(exp.format(s12 / (c1 * d12)) + " ");
		System.out.print(exp.format(s13 / (c1 * d13)) + " ");
		System.out.print(exp.format(s23 / (c1 * d23)) + " ");
		System.out.print("\n");

		assertEquals("error", 1, s11 / (c1 * d11 + c2 * dI1), 1e-10);
		assertEquals("error", 1, s22 / (c1 * d22 + c2 * dI1), 1e-10);
		assertEquals("error", 1, s33 / (c1 * d33 + c2 * dI1), 1e-10);
		assertEquals("error", 1, s12 / (c1 * d12), 1e-10);
		assertEquals("error", 1, s13 / (c1 * d13), 1e-10);
		assertEquals("error", 1, s23 / (c1 * d23), 1e-10);

	}
}