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

/** A test of class Kelvin2D EPT.
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel, Rodrigo Peixoto
 * @since May 2011 */
public class Kelvin2DPlaneStressTest extends TestCase {

	private static int iDoF = 2;
	private static int iDIV = 3;
	private static IVector vnormal = new IVector(iDoF);
	private static HashMap<String, Double> matValues = new HashMap<String, Double>();

	private static IVector arbitraryDisplacement = new IVector(iDoF);
	private static IVector arbitraryTraction = new IVector(iDoF);	

	private static IVector residualStress = new IVector(iDIV);
	private static IVector residualStrain = new IVector(iDIV);
	
	private static IVector dispDueInitialStress = new IVector(iDoF);
	private static IVector dispDueInitialStrain = new IVector(iDoF);
	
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
		
		double u11 = -0.210865142652858e-004;
		double u12 = -0.000522579998875e-004;
		
		double u21 = -0.000522579998875e-004;
		double u22 = -0.257032903861949e-004;
		
		System.out.print("2D - Plane Stress - Uij Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(u11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(u12 / m.getElement(0, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(u21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(u22 / m.getElement(1, 1)) + " ");
		System.out.print("\n\n");

		assertEquals("error", u11, m.getElement(0, 0), 1e-14);
		assertEquals("error", u12, m.getElement(0, 1), 1e-14);


		assertEquals("error", u21, m.getElement(1, 0), 1e-14);
		assertEquals("error", u22, m.getElement(1, 1), 1e-14);

	}
	
	/**  */
	public void testGetTKernel() {

		IMatrix m = mTij;
		
		double t11 = 0.005506064547558;
		double t12 = -0.004732313815658;
		
		double t21 = 0.004636682235195;
		double t22 = 0.001281739104244;
		
		System.out.print("2D - Plane Stress - Tij Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(t11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(t12 / m.getElement(0, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(t21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(t22 / m.getElement(1, 1)) + " ");
		System.out.print("\n\n");

		assertEquals("error", t11, m.getElement(0, 0), 1e-14);
		assertEquals("error", t12, m.getElement(0, 1), 1e-14);


		assertEquals("error", t21, m.getElement(1, 0), 1e-14);
		assertEquals("error", t22, m.getElement(1, 1), 1e-14);

	}
	
	/**  */
	public void testGetEKernel() {

		IMatrix m = mEijk;
		
		double e11 = 0.825898590869307e-006;
		double e12 = -0.373175815022203e-006;
		double e13 = -0.011009960250600e-006;
		
		double e21 = -0.004223493460235e-006;
		double e22 = -0.000900288966490e-006;
		double e23 = 0.226457000669325e-006;
		
		System.out.print("2D - Plane Stress - Eijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(e11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(e12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(e13 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(e21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(e22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(e23 / m.getElement(1, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", e11, m.getElement(0, 0), 1e-14);
		assertEquals("error", e12, m.getElement(0, 1), 1e-14);
		assertEquals("error", e13, m.getElement(0, 2), 1e-14);


		assertEquals("error", e21, m.getElement(1, 0), 1e-14);
		assertEquals("error", e22, m.getElement(1, 1), 1e-14);
		assertEquals("error", e23, m.getElement(1, 2), 1e-14);

	}
	
	/**  */
	public void testGetRKernel() {

		IMatrix m = mRijk;
		
		double r11 = 0.020870691059400;
		double r12 = -0.004854318662435;
		double r13 = -0.000236208306250;
		
		double r21 = -0.000126282389983;
		double r22 = -0.000054986173928;
		double r23 = 0.004858421224882;
		
		System.out.print("2D - Plane Stress - Rijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(r11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(r12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(r13 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(r21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(r22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(r23 / m.getElement(1, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", r11, m.getElement(0, 0), 1e-14);
		assertEquals("error", r12, m.getElement(0, 1), 1e-14);
		assertEquals("error", r13, m.getElement(0, 2), 1e-14);


		assertEquals("error", r21, m.getElement(1, 0), 1e-14);
		assertEquals("error", r22, m.getElement(1, 1), 1e-14);
		assertEquals("error", r23, m.getElement(1, 2), 1e-14);

	}
	
	/**  */
	public void testGetDKernel() {

		IMatrix m = mDkij;
		
		double d11 = -0.020870691059400;
		double d12 = 0.000126282389983;
		
		double d21 = 0.004854318662435;		
		double d22 = 0.000054986173928;
		
		double d31 = 0.000236208306250;
		double d32 = -0.004858421224882;
		
		System.out.print("2D - Plane Stress - Dijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(d11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(d12 / m.getElement(0, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(d21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(d22 / m.getElement(1, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(d31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(d32 / m.getElement(2, 1)) + " ");
		System.out.print("\n\n");

		assertEquals("error", d11, m.getElement(0, 0), 1e-14);
		assertEquals("error", d12, m.getElement(0, 1), 1e-14);
		
		assertEquals("error", d21, m.getElement(1, 0), 1e-14);
		assertEquals("error", d22, m.getElement(1, 1), 1e-14);
		
		assertEquals("error", d31, m.getElement(2, 0), 1e-14);
		assertEquals("error", d32, m.getElement(2, 1), 1e-14);

	}
	
	/**  */
	public void testGetSKernel() {

		IMatrix m = mSkij;
		
		double s11 = -10.533564700099360;
		double s12 =  13.599689121797185;
		
		double s21 = 3.509337211763338;		
		double s22 = 13.274895947037722;
		
		double s31 = 13.599689121797184;
		double s32 = 3.509337211763339;
		
		System.out.print("2D - Plane Stress - Sijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(s11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(s12 / m.getElement(0, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(s21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(s22 / m.getElement(1, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(s31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(s32 / m.getElement(2, 1)) + " ");
		System.out.print("\n\n");

		assertEquals("error", s11, m.getElement(0, 0), 1e-14);
		assertEquals("error", s12, m.getElement(0, 1), 1e-14);
		
		assertEquals("error", s21, m.getElement(1, 0), 1e-14);
		assertEquals("error", s22, m.getElement(1, 1), 1e-14);
		
		assertEquals("error", s31, m.getElement(2, 0), 1e-14);
		assertEquals("error", s32, m.getElement(2, 1), 1e-14);

	}
	
	/**  */
	public void testGetWKernel() {

		IMatrix m = mWijkl;
		
		double w11 = -0.001686438402240;
		double w12 = 0.000901454409677;
		double w13 = 0.000043948520054;
		
		double w21 = 0.000391994599935;		
		double w22 = 0.000392989392628;
		double w23 = -0.000014644502574;
		
		double w31 = 0.000038181866012;
		double w32 = -0.000020411156616;
		double w33 = 0.000646724504806;
		
		System.out.print("2D - Plane Stress - Wijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(w11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(w12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(w13 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(w21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(w22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(w23 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(w31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(w32 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(w33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", w11, m.getElement(0, 0), 1e-14);
		assertEquals("error", w12, m.getElement(0, 1), 1e-14);
		assertEquals("error", w13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", w21, m.getElement(1, 0), 1e-14);
		assertEquals("error", w22, m.getElement(1, 1), 1e-14);
		assertEquals("error", w23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", w31, m.getElement(2, 0), 1e-14);
		assertEquals("error", w32, m.getElement(2, 1), 1e-14);
		assertEquals("error", w33, m.getElement(2, 2), 1e-14);

	}
	
	/**  */
	public void testGetFreeTermMatrixF() {

		IMatrix m = mFijkl;
		
		double f11 = -0.344375000000000;
		double f12 = -0.033125000000000;
		double f13 = 0.0;
		
		double f21 = -0.033125000000000;		
		double f22 = -0.344375000000000;
		double f23 = 0.0;
		
		double f31 = 0.0;
		double f32 = 0.0;
		double f33 = -0.155625000000000;
		
		System.out.print("2D - Plane Stress - Fijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(f11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(f12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(f21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(f22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(2, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 1)) + " ");
		System.out.print(exp.format(f33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", f11, m.getElement(0, 0), 1e-14);
		assertEquals("error", f12, m.getElement(0, 1), 1e-14);
		assertEquals("error", f13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", f21, m.getElement(1, 0), 1e-14);
		assertEquals("error", f22, m.getElement(1, 1), 1e-14);
		assertEquals("error", f23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", f31, m.getElement(2, 0), 1e-14);
		assertEquals("error", f32, m.getElement(2, 1), 1e-14);
		assertEquals("error", f33, m.getElement(2, 2), 1e-14);

	}
	
	/**  */
	public void testGetVKernel() {

		IMatrix m = mVijkl;
		
		double v11 = -41.645934002764015;
		double v12 = 13.874863888130520;
		double v13 = 0.942874020239120;
		
		double v21 = 13.874863888130518;		
		double v22 = 13.896206226502954;
		double v23 = -0.314183981597624;
		
		double v31 = 0.942874020239120;
		double v32 = -0.314183981597624;
		double v33 = 13.874863888130523;
		
		System.out.print("2D - Plane Stress - Vijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(v11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(v12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(v13 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(v21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(v22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(v23 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(v31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(v32 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(v33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", v11, m.getElement(0, 0), 1e-13);
		assertEquals("error", v12, m.getElement(0, 1), 1e-14);
		assertEquals("error", v13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", v21, m.getElement(1, 0), 1e-14);
		assertEquals("error", v22, m.getElement(1, 1), 1e-14);
		assertEquals("error", v23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", v31, m.getElement(2, 0), 1e-14);
		assertEquals("error", v32, m.getElement(2, 1), 1e-14);
		assertEquals("error", v33, m.getElement(2, 2), 1e-14);

	}
	
	/**  */
	public void testGetFreeTermMatrixH() {

		IMatrix m = mHijkl;
		
		double h11 = -1.001636250000000e+004;
		double h12 = -0.333878750000000e+004;
		double h13 = 0.0;
		
		double h21 = -0.333878750000000e+004;		
		double h22 = -1.001636250000000e+004;
		double h23 = 0.0;
		
		double h31 = 0.0;
		double h32 = 0.0;
		double h33 = -0.333878750000000e+004;
		
		System.out.print("2D - Plane Stress - Hijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(h11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(h12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(h21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(h22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(2, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 1)) + " ");
		System.out.print(exp.format(h33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", h11, m.getElement(0, 0), 1e-14);
		assertEquals("error", h12, m.getElement(0, 1), 1e-10);
		assertEquals("error", h13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", h21, m.getElement(1, 0), 1e-10);
		assertEquals("error", h22, m.getElement(1, 1), 1e-14);
		assertEquals("error", h23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", h31, m.getElement(2, 0), 1e-14);
		assertEquals("error", h32, m.getElement(2, 1), 1e-14);
		assertEquals("error", h33, m.getElement(2, 2), 1e-10);

	}
	
	/**  */
	public void testGetDeKernel() {

		IMatrix m = mDekij;
		
		double de11 = -0.825898590869307e-006;
		double de12 = 0.004223493460235e-006;
		
		double de21 = 0.373175815022203e-006;		
		double de22 = 0.000900288966490e-006;
		
		double de31 = 0.011009960250600e-006;
		double de32 = -0.226457000669325e-006;
		
		System.out.print("2D - Plane Stress - Deijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(de11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(de12 / m.getElement(0, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(de21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(de22 / m.getElement(1, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(de31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(de32 / m.getElement(2, 1)) + " ");
		System.out.print("\n\n");

		assertEquals("error", de11, m.getElement(0, 0), 1e-14);
		assertEquals("error", de12, m.getElement(0, 1), 1e-14);
		
		assertEquals("error", de21, m.getElement(1, 0), 1e-14);
		assertEquals("error", de22, m.getElement(1, 1), 1e-14);
		
		assertEquals("error", de31, m.getElement(2, 0), 1e-14);
		assertEquals("error", de32, m.getElement(2, 1), 1e-14);

	}
	
	/**  */
	public void testGetSeKernel() {

		IMatrix m = mSekij;
		
		double se11 = -0.426552764925193e-003;
		double se12 = 0.387391366430663e-003;
		
		double se21 = 0.228004199252262e-003;		
		double se22 = 0.372252356289424e-003;
		
		double se31 = 0.633898269829897e-003;
		double se32 = 0.163574532245814e-003;
		
		System.out.print("2D - Plane Stress - Seijk Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(se11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(se12 / m.getElement(0, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(se21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(se22 / m.getElement(1, 1)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(se31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(se32 / m.getElement(2, 1)) + " ");
		System.out.print("\n\n");

		assertEquals("error", se11, m.getElement(0, 0), 1e-14);
		assertEquals("error", se12, m.getElement(0, 1), 1e-14);
		
		assertEquals("error", se21, m.getElement(1, 0), 1e-14);
		assertEquals("error", se22, m.getElement(1, 1), 1e-14);
		
		assertEquals("error", se31, m.getElement(2, 0), 1e-14);
		assertEquals("error", se32, m.getElement(2, 1), 1e-14);

	}
	
	/**  */
	public void testGetWeKernel() {

		IMatrix m = mWeijkl;
		
		double we11 = -0.667336974584411e-007;
		double we12 = 0.301446261735586e-007;
		double we13 = 0.017797038290279e-007;
		
		double we21 = 0.301446261735586e-007;		
		double we22 = 0.064444451113240e-007;
		double we23 = -0.009513891639827e-007;
		
		double we31 = 0.017797038290279e-007;
		double we32 = -0.009513891639827e-007;
		double we33 = 0.301446261735585e-007;
		
		System.out.print("2D - Plane Stress - Weijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(we11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(we12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(we13 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(we21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(we22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(we23 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(we31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(we32 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(we33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", we11, m.getElement(0, 0), 1e-14);
		assertEquals("error", we12, m.getElement(0, 1), 1e-14);
		assertEquals("error", we13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", we21, m.getElement(1, 0), 1e-14);
		assertEquals("error", we22, m.getElement(1, 1), 1e-14);
		assertEquals("error", we23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", we31, m.getElement(2, 0), 1e-14);
		assertEquals("error", we32, m.getElement(2, 1), 1e-14);
		assertEquals("error", we33, m.getElement(2, 2), 1e-14);

	}
	
	/**  */
	public void testGetFreeTermMatrixFe() {

		IMatrix m = mFeijkl;
		
		double fe11 = 0.248496132578069e-004;
		double fe12 = -0.072538730377420e-004;
		double fe13 = 0.0;
		
		double fe21 = -0.072538730377420e-004;		
		double fe22 = 0.248496132578069e-004;
		double fe23 = 0.0;
		
		double fe31 = 0.0;
		double fe32 = 0.0;
		double fe33 = 0.160517431477745e-004;
		
		System.out.print("2D - Plane Stress - Feijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(fe11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(fe12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(fe21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(fe22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(2, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 1)) + " ");
		System.out.print(exp.format(fe33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", fe11, m.getElement(0, 0), 1e-14);
		assertEquals("error", fe12, m.getElement(0, 1), 1e-14);
		assertEquals("error", fe13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", fe21, m.getElement(1, 0), 1e-14);
		assertEquals("error", fe22, m.getElement(1, 1), 1e-14);
		assertEquals("error", fe23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", fe31, m.getElement(2, 0), 1e-14);
		assertEquals("error", fe32, m.getElement(2, 1), 1e-14);
		assertEquals("error", fe33, m.getElement(2, 2), 1e-14);

	}
	
	/**  */
	public void testGetVeKernel() {

		IMatrix m = mVeijkl;
		
		double ve11 = -0.001686438402240;
		double ve12 = 0.000391994599935;
		double ve13 = 0.000038181866012;
		
		double ve21 = 0.000901454409677;		
		double ve22 = 0.000392989392628;
		double ve23 = -0.000020411156616;
		
		double ve31 = 0.000043948520054;
		double ve32 = -0.000014644502574;
		double ve33 = 0.000646724504806;
		
		System.out.print("2D - Plane Stress - Veijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(ve11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(ve12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(ve13 / m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(ve21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(ve22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(ve23 / m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(ve31 / m.getElement(2, 0)) + " ");
		System.out.print(exp.format(ve32 / m.getElement(2, 1)) + " ");
		System.out.print(exp.format(ve33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", ve11, m.getElement(0, 0), 1e-14);
		assertEquals("error", ve12, m.getElement(0, 1), 1e-14);
		assertEquals("error", ve13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", ve21, m.getElement(1, 0), 1e-14);
		assertEquals("error", ve22, m.getElement(1, 1), 1e-14);
		assertEquals("error", ve23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", ve31, m.getElement(2, 0), 1e-14);
		assertEquals("error", ve32, m.getElement(2, 1), 1e-14);
		assertEquals("error", ve33, m.getElement(2, 2), 1e-14);

	}
	
	/**  */
	public void testGetFreeTermMatrixHe() {

		IMatrix m = mHeijkl;
		
		double he11 = 0.655625000000000;
		double he12 = -0.033125000000000;
		double he13 = 0.0;
		
		double he21 = -0.033125000000000;		
		double he22 = 0.655625000000000;
		double he23 = 0.0;
		
		double he31 = 0.0;
		double he32 = 0.0;
		double he33 = 0.344375000000000;
		
		System.out.print("2D - Plane Stress - Heijkl Test:");
		
		DecimalFormat exp = new DecimalFormat("0.0000000E00");
		System.out.print("\n");
		
		System.out.print(exp.format(he11 / m.getElement(0, 0)) + " ");
		System.out.print(exp.format(he12 / m.getElement(0, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(0, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(he21 / m.getElement(1, 0)) + " ");
		System.out.print(exp.format(he22 / m.getElement(1, 1)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(1, 2)) + " ");
		System.out.print("\n");
		System.out.print(exp.format(1.0 + m.getElement(2, 0)) + " ");
		System.out.print(exp.format(1.0 + m.getElement(2, 1)) + " ");
		System.out.print(exp.format(he33 / m.getElement(2, 2)) + " ");
		System.out.print("\n\n");

		assertEquals("error", he11, m.getElement(0, 0), 1e-14);
		assertEquals("error", he12, m.getElement(0, 1), 1e-14);
		assertEquals("error", he13, m.getElement(0, 2), 1e-14);
		
		assertEquals("error", he21, m.getElement(1, 0), 1e-14);
		assertEquals("error", he22, m.getElement(1, 1), 1e-14);
		assertEquals("error", he23, m.getElement(1, 2), 1e-14);
		
		assertEquals("error", he31, m.getElement(2, 0), 1e-14);
		assertEquals("error", he32, m.getElement(2, 1), 1e-14);
		assertEquals("error", he33, m.getElement(2, 2), 1e-14);

	}

	/**  */
	public void testDijkDeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryTraction.getElement(j) * mDkij.getElement(i, j));				
				strain.addElement(i, arbitraryTraction.getElement(j) * mDekij.getElement(i, j));
			}			
		}
		System.out.print("2D Plane Stress - Dijk-Deijk:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
		System.out.print("\n");
	}

	/**  */
	public void testSijkSeijk() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDoF; j++) {
				stress.addElement(i, arbitraryDisplacement.getElement(j) * mSkij.getElement(i, j));
				strain.addElement(i, arbitraryDisplacement.getElement(j) * mSekij.getElement(i, j));	
			}			
		}
		System.out.print("2D Plane Stress - Sijk-Seijk:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
		System.out.print("\n");
	}
	
	/**  */
	public void testWijklWeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				stress.addElement(i, residualStress.getElement(k) * mWijkl.getElement(i, k));
				strain.addElement(i, residualStress.getElement(k) * mWeijkl.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Wijkl-Weijkl:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
		System.out.print("\n");
	}

	/**  */
	public void testFijklFeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
				strain.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				stress.addElement(i, residualStress.getElement(k) * mFijkl.getElement(i, k));
				strain.addElement(i, residualStress.getElement(k) * mFeijkl.getElement(i, k));				
			}
			stress.addElement(i, residualStress.getElement(i));
		}
		System.out.print("2D Plane Stress - Fijkl-Feijkl:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
		System.out.print("\n");
	}
	
	/**  */
	public void testVijklVeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStrain.getElement(j) * mVijkl.getElement(i, j));
				strain.addElement(i, residualStrain.getElement(j) * mVeijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				stress.addElement(i, residualStrain.getElement(k) * mVijkl.getElement(i, k));
				strain.addElement(i, residualStrain.getElement(k) * mVeijkl.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Vijkl-Veijkl:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
		System.out.print("\n");
	}
	
	/**  */
	public void testHijklHeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stress.addElement(i, residualStrain.getElement(j) * mHijkl.getElement(i, j));
				strain.addElement(i, residualStrain.getElement(j) * mHeijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				stress.addElement(i, residualStrain.getElement(k) * mHijkl.getElement(i, k));
				strain.addElement(i, residualStrain.getElement(k) * mHeijkl.getElement(i, k));				
			}
			stress.addElement(i, residualStress.getElement(i));
		}
		System.out.print("2D Plane Stress - Hijkl-Heijkl:");
		checkPlaneStressElasticStressStrainRelation(stress, strain);
		System.out.print("\n");
	}
//	
	/**  */
	public void testWeijklVeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(j) * mVeijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(k) * mWeijkl.getElement(i, k));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(k) * mVeijkl.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Weijkl-Veijkl:");
		assertVectors(strainDueInitialStress, strainDueInitialStrain);
		System.out.print("\n");
	}
	
	/**  */
	public void testWijklVijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(j) * mVijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(k) * mWijkl.getElement(i, k));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(k) * mVijkl.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Wijkl-Vijkl:");
		assertVectors(stressDueInitialStress, stressDueInitialStrain);
		System.out.print("\n");
	}

	/**  */
	public void testFeijklHeijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(j) * mHeijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				strainDueInitialStress.addElement(i, residualStress.getElement(k) * mFeijkl.getElement(i, k));
				strainDueInitialStrain.addElement(i, residualStrain.getElement(k) * mHeijkl.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Feijkl-Heijkl:");
		assertVectors(strainDueInitialStress, strainDueInitialStrain);
		System.out.print("\n");
	}
	
	/**  */
	public void testFijklHijkl() {
		for (int i = 0; i < iDIV; i++) {
			for (int j = 0; j < iDIV; j++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(j) * mHijkl.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				stressDueInitialStress.addElement(i, residualStress.getElement(k) * mFijkl.getElement(i, k));
				stressDueInitialStrain.addElement(i, residualStrain.getElement(k) * mHijkl.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Fijkl-Hijkl:");
		assertVectors(stressDueInitialStress, stressDueInitialStrain);
		System.out.print("\n");
	}

	/**  */
	public void testEijRijk() {
		for (int i = 0; i < iDoF; i++) {
			for (int j = 0; j < iDIV; j++) {
				dispDueInitialStress.addElement(i, residualStress.getElement(j) * mEijk.getElement(i, j));
				dispDueInitialStrain.addElement(i, residualStrain.getElement(j) * mRijk.getElement(i, j));				
			}
			for (int k = 2; k < iDIV; k++) {
				dispDueInitialStress.addElement(i, residualStress.getElement(k) * mEijk.getElement(i, k));
				dispDueInitialStrain.addElement(i, residualStrain.getElement(k) * mRijk.getElement(i, k));				
			}
		}
		System.out.print("2D Plane Stress - Eijk-Rijk:");
		assertVectors(dispDueInitialStress, dispDueInitialStrain);
		System.out.print("\n");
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
		
		// inverse aliabadi plane stress relations
		double dG = dE / (2.0 * (1.0 + dNu));
		double c3 = 2.0 * dG * dNu / (1.0 - dNu);
		double c4 = 2.0 * dG;
		System.out.print(exp.format(s11 / (c3 * (d11 + d22) + c4 * d11)) + " ");
		System.out.print(exp.format(s22 / (c3 * (d11 + d22) + c4 * d22)) + " ");
		System.out.print(exp.format(s12 / (c4 * d12)) + " ");
		System.out.print("\n\n");
		
		assertEquals("error", 1, s11 / (c3 * (d11 + d22) + c4 * d11), 1e-10);
		assertEquals("error", 1, s22 / (c3 * (d11 + d22) + c4 * d22), 1e-10);
		assertEquals("error", 1, s12 / (c4 * d12), 1e-10);
		
	}
}