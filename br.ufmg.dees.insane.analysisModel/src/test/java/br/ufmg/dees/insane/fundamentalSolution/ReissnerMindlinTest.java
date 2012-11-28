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

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of the class ReissnerMindlinPlate.
 * @author Adimar Fernandes Maia.
 * @since September 2012. */
public class ReissnerMindlinTest extends TestCase {

	private FundamentalSolution fundSol;
	private IPoint3d p1, p2, p3, p4, p5, p6;
	private IVector vnormal;
	private HashMap<String, Double> matValues;

	/**  */
	public void setUp() {

		// z value lower than 1.0
		p1 = new IPoint3d(1.00, 2.00);
		p2 = new IPoint3d(1.01, 1.98);

		// z value between 1.0 and 172.0
		p3 = new IPoint3d(3.15, 1.73);
		p4 = new IPoint3d(1.31, 0.82);

		// z value greater than 172.0
		p5 = new IPoint3d(1.15, 2.13);
		p6 = new IPoint3d(10.8, 20.2);		

		fundSol = new ReissnerMindlinPlate();

		matValues = new HashMap<String, Double>();

		matValues.put("ELASTICITY", 26710.3);
		matValues.put("POISSON", 0.25);
		matValues.put("THICKNESS", 0.1);

		vnormal = new IVector(2);			// Normal vector
		vnormal.setElement(0, 0.2747);
		vnormal.setElement(1, 0.9615);
	}

	/**  */
	public void testGetUKernel() {


		IMatrix m1 = fundSol.getKernel(FundamentalSolution.U, p1, p2, vnormal, matValues);
		
		assertEquals("error", 1, -1.19017295417276e-4 / m1.getElement(0, 0), 1e-3);
		assertEquals("error", 1, -5.98984374786728e-2 / m1.getElement(0, 1), 1e-5);
		assertEquals("error", 1, -2.83745304677087e-4 / m1.getElement(0, 2), 1e-5);
		assertEquals("error", 1, +7.46925077874883e-2 / m1.getElement(1, 0), 1e-5);
		assertEquals("error", 1, +3.85715733688592e-2 / m1.getElement(1, 1), 1e-5);
		assertEquals("error", 1, +5.67490609354174e-4 / m1.getElement(1, 2), 1e-5);
		assertEquals("error", 1, -4.67697385699243e-4 / m1.getElement(2, 0), 1e-5);
		assertEquals("error", 1, -4.28710780836611e-4 / m1.getElement(2, 1), 1e-5);
		assertEquals("error", 1, +5.06693325831608e-5 / m1.getElement(2, 2), 1e-5);

		IMatrix m2 = fundSol.getKernel(FundamentalSolution.U, p3, p4, vnormal, matValues);

		assertEquals("error", 1, -5.39821330664591e-2 / m2.getElement(0, 0), 1e-5);
		assertEquals("error", 1, +1.40588548550624e-1 / m2.getElement(0, 1), 1e-5);
		assertEquals("error", 1, -2.26520956926232e-1 / m2.getElement(0, 2), 1e-5);
		assertEquals("error", 1, -1.28376956627413e-1 / m2.getElement(1, 0), 1e-5);
		assertEquals("error", 1, -2.28611579084831e-2 / m2.getElement(1, 1), 1e-5);
		assertEquals("error", 1, -1.12029380244181e-1 / m2.getElement(1, 2), 1e-5);
		assertEquals("error", 1, +1.69941555972416e-1 / m2.getElement(2, 0), 1e-5);
		assertEquals("error", 1, -1.87025429331496e-1 / m2.getElement(2, 1), 1e-5);
		assertEquals("error", 1, +2.23319156831106e-1 / m2.getElement(2, 2), 1e-5);

		IMatrix m3 = fundSol.getKernel(FundamentalSolution.U, p5, p6, vnormal, matValues);

		assertEquals("error", 1, -7.04332289394797e-2 / m3.getElement(0, 0), 1e-5);
		assertEquals("error", 1, +1.95833543456138e-1 / m3.getElement(0, 1), 1e-5);
		assertEquals("error", 1, +1.93208518257609e+0 / m3.getElement(0, 2), 1e-5);
		assertEquals("error", 1, -2.21408474909551e-1 / m3.getElement(1, 0), 1e-5);
		assertEquals("error", 1, -4.87725770356162e-2 / m3.getElement(1, 1), 1e-5);
		assertEquals("error", 1, +3.61790463479649e+0 / m3.getElement(1, 2), 1e-5);
		assertEquals("error", 1, -4.00935910601048e+0 / m3.getElement(2, 0), 1e-5);
		assertEquals("error", 1, +8.63861499868315e-1 / m3.getElement(2, 1), 1e-5);
		assertEquals("error", 1, +3.84926029518707e+1 / m3.getElement(2, 2), 1e-5);
	}

	/**  */
	public void testGetTKernel() {

		IMatrix m1 = fundSol.getKernel(FundamentalSolution.T, p1, p2, vnormal, matValues);
		
		assertEquals("error", 1, -5.18568288847495e-1 / m1.getElement(0, 0), 1e-5);
		assertEquals("error", 1, -2.80705443757317e+0 / m1.getElement(0, 1), 1e-5);
		assertEquals("error", 1, -1.68833054436286e+1 / m1.getElement(0, 2), 1e-5);
		assertEquals("error", 1, +5.29327989511961e+0 / m1.getElement(1, 0), 1e-5);
		assertEquals("error", 1, +5.24319064907957e+0 / m1.getElement(1, 1), 1e-5);
		assertEquals("error", 1, +6.18866390424354e+1 / m1.getElement(1, 2), 1e-5);
		assertEquals("error", 1, +3.18817299918965e-2 / m1.getElement(2, 0), 1e-5);
		assertEquals("error", 1, -2.97271560509235e-2 / m1.getElement(2, 1), 1e-5);
		assertEquals("error", 1, +5.24670683242116e+0 / m1.getElement(2, 2), 1e-5);

		IMatrix m2 = fundSol.getKernel(FundamentalSolution.T, p3, p4, vnormal, matValues);

		assertEquals("error", 1, +3.06304781237615e-2 / m2.getElement(0, 0), 1e-5);
		assertEquals("error", 1, +1.16204849394539e-3 / m2.getElement(0, 1), 1e-5);
		assertEquals("error", 1, +3.51598109042227e-2 / m2.getElement(0, 2), 1e-5);
		assertEquals("error", 1, +4.73533950049817e-2 / m2.getElement(1, 0), 1e-5);
		assertEquals("error", 1, -2.51489275934724e-3 / m2.getElement(1, 1), 1e-5);
		assertEquals("error", 1, -1.37963953217035e-2 / m2.getElement(1, 2), 1e-5);
		assertEquals("error", 1, -4.12227199747693e-1 / m2.getElement(2, 0), 1e-5);
		assertEquals("error", 1, +2.97034467806661e-2 / m2.getElement(2, 1), 1e-5);
		assertEquals("error", 1, +5.21393373241561e-2 / m2.getElement(2, 2), 1e-5);

		IMatrix m3 = fundSol.getKernel(FundamentalSolution.T, p5, p6, vnormal, matValues);

		assertEquals("error", 1, -1.22907278162184e-3 / m3.getElement(0, 0), 1e-5);
		assertEquals("error", 1, +2.34174491830736e-3 / m3.getElement(0, 1), 1e-5);
		assertEquals("error", 1, +2.45106165145509e-4 / m3.getElement(0, 2), 1e-5);
		assertEquals("error", 1, -4.84819751274754e-3 / m3.getElement(1, 0), 1e-5);
		assertEquals("error", 1, -1.25053760419100e-3 / m3.getElement(1, 1), 1e-5);
		assertEquals("error", 1, +2.89399103368797e-4 / m3.getElement(1, 2), 1e-5);
		assertEquals("error", 1, -6.71094479132758e-1 / m3.getElement(2, 0), 1e-5);
		assertEquals("error", 1, +1.22881861421301e-2 / m3.getElement(2, 1), 1e-5);
		assertEquals("error", 1, -7.59471653179731e-3 / m3.getElement(2, 2), 1e-5);
	}

//	/**  */
//	public void testGetU1Kernel() {
//
//		IMatrix m1 = fundSol.getKernel(ReissnerMindlinPlate.U1, p1, p2, vnormal, matValues);
//
//		assertEquals("error", 1, -3.37593427119485e-2 / m1.getElement(0, 0), 1e-6);
//		assertEquals("error", 1, +1.18163844257512e-1 / m1.getElement(0, 1), 1e-6);
//		assertEquals("error", 1, -1.18163844257512e-1 / m1.getElement(1, 0), 1e-6);
//		assertEquals("error", 1, -3.37593427119485e-2 / m1.getElement(1, 1), 1e-6);
//		assertEquals("error", 1, -1.78756820131442e-4 / m1.getElement(2, 2), 1e-6);
//
//		IMatrix m2 = fundSol.getKernel(ReissnerMindlinPlate.U1, p3, p4, vnormal, matValues);
//
//		assertEquals("error", 1, -1.78756820131442e-4 / m2.getElement(2, 2), 1e-6);
//
//		IMatrix m3 = fundSol.getKernel(ReissnerMindlinPlate.U1, p5, p6, vnormal, matValues);
//
//		assertEquals("error", 1, -1.78756820131442e-4 / m3.getElement(2, 2), 1e-6);
//	}
//	
//	/**  */
//	public void testGetU2Kernel() {
//
//		IMatrix m1 = fundSol.getKernel(ReissnerMindlinPlate.U2, p1, p2, vnormal, matValues);
//
//		assertEquals("error", 1, -1.28419785013285e-1 / m1.getElement(0, 0), 1e-6);
//		assertEquals("error", 1, +3.89177602422056e-1 / m1.getElement(0, 1), 1e-6);
//		assertEquals("error", 1, -2.83745304677087e-4 / m1.getElement(0, 2), 1e-6);
//		assertEquals("error", 1, -3.74383532113240e-1 / m1.getElement(1, 0), 1e-6);
//		assertEquals("error", 1, -8.97291943490089e-2 / m1.getElement(1, 1), 1e-6);
//		assertEquals("error", 1, +5.67490609354174e-4 / m1.getElement(1, 2), 1e-6);
//		assertEquals("error", 1, -4.67697385699243e-4 / m1.getElement(2, 0), 1e-6);
//		assertEquals("error", 1, -4.28710780836611e-4 / m1.getElement(2, 1), 1e-6);
//		assertEquals("error", 1, -6.28687414791208e-4 / m1.getElement(2, 2), 1e-6);
//
//		IMatrix m2 = fundSol.getKernel(ReissnerMindlinPlate.U2, p3, p4, vnormal, matValues);
//
//		assertEquals("error", 1, -5.39821330664591e-2 / m2.getElement(0, 0), 1e-6);
//		assertEquals("error", 1, +1.40588548550624e-1 / m2.getElement(0, 1), 1e-6);
//		assertEquals("error", 1, -2.26520956926232e-1 / m2.getElement(0, 2), 1e-6);
//		assertEquals("error", 1, -1.28376956627413e-1 / m2.getElement(1, 0), 1e-6);
//		assertEquals("error", 1, -2.28611579084831e-2 / m2.getElement(1, 1), 1e-6);
//		assertEquals("error", 1, -1.12029380244181e-1 / m2.getElement(1, 2), 1e-6);
//		assertEquals("error", 1, +1.69941555972416e-1 / m2.getElement(2, 0), 1e-6);
//		assertEquals("error", 1, -1.87025429331496e-1 / m2.getElement(2, 1), 1e-6);
//		assertEquals("error", 1, +2.23447713486608e-1 / m2.getElement(2, 2), 1e-6);
//
//		IMatrix m3 = fundSol.getKernel(ReissnerMindlinPlate.U2, p5, p6, vnormal, matValues);
//
//		assertEquals("error", 1, -7.04332289394797e-2 / m3.getElement(0, 0), 1e-6);
//		assertEquals("error", 1, +1.95833543456138e-1 / m3.getElement(0, 1), 1e-6);
//		assertEquals("error", 1, +1.93208518257609e+0 / m3.getElement(0, 2), 1e-6);
//		assertEquals("error", 1, -2.21408474909551e-1 / m3.getElement(1, 0), 1e-6);
//		assertEquals("error", 1, -4.87725770356162e-2 / m3.getElement(1, 1), 1e-6);
//		assertEquals("error", 1, +3.61790463479649e+0 / m3.getElement(1, 2), 1e-6);
//		assertEquals("error", 1, -4.00935910601048e+0 / m3.getElement(2, 0), 1e-6);
//		assertEquals("error", 1, +8.63861499868315e-1 / m3.getElement(2, 1), 1e-6);
//		assertEquals("error", 1, +3.84931427451723e+1 / m3.getElement(2, 2), 1e-6);
//	}
	
	/**  */
	public void testGetSKernel() {
		
		IMatrix m1 = fundSol.getKernel(ReissnerMindlinPlate.U3, p1, p2, vnormal, matValues);
		
		assertEquals("error", 1, 1.631467456515160e-4 / m1.getElement(0, 2), 1e-6);
		assertEquals("error", 1, -3.26293491303033e-4 / m1.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 4.292528346566270e-5 / m1.getElement(2, 2), 1e-5);
		
		IMatrix m2 = fundSol.getKernel(ReissnerMindlinPlate.U3, p3, p4, vnormal, matValues);

		assertEquals("error", 1, -2.26530714163014e-1 / m2.getElement(0, 2), 1e-6);
		assertEquals("error", 1, -1.12034205834111e-1 / m2.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 2.234123590822050e-1 / m2.getElement(2, 2), 1e-6);
		
		IMatrix m3 = fundSol.getKernel(ReissnerMindlinPlate.U3, p5, p6, vnormal, matValues);
		
		assertEquals("error", 1, 1.932085696401300e+0 / m3.getElement(0, 2), 1e-6);
		assertEquals("error", 1, 3.617905596954170e+0 / m3.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 3.849274742162460e+1 / m3.getElement(2, 2), 1e-6);
	}
	
	/**  */
	public void testGetIPTUKernel() {
		
		IMatrix m1 = fundSol.getKernel(ReissnerMindlinPlate.IPTU, p1, p2, vnormal, matValues);
		
		assertEquals("error", 1, 0.393169999500774914 / m1.getElement(0, 0), 1e-6);
		assertEquals("error", 1, 2.744696886345606046 / m1.getElement(1, 0), 1e-6);
		assertEquals("error", 1, -6.95154713445657535 / m1.getElement(2, 0), 1e-6);
		assertEquals("error", 1, -16.8833135987217133 / m1.getElement(3, 0), 1e-6);
		assertEquals("error", 1, 61.88658082887383927 / m1.getElement(4, 0), 1e-6);		
		assertEquals("error", 1, -1.71314368340338463 / m1.getElement(0, 1), 1e-6);
		assertEquals("error", 1, 4.071057446932728752 / m1.getElement(1, 1), 1e-6);
		assertEquals("error", 1, -4.29853623724499023 / m1.getElement(2, 1), 1e-6);
		assertEquals("error", 1, -38.0571729547302553 / m1.getElement(3, 1), 1e-6);
		assertEquals("error", 1, 45.43718688458343991 / m1.getElement(4, 1), 1e-6);		
		assertEquals("error", 1, 0.052379242164104757 / m1.getElement(0, 2), 1e-6);
		assertEquals("error", 1, 0.023873240799450853 / m1.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 0.016569380964928479 / m1.getElement(2, 2), 1e-6);
		assertEquals("error", 1, 3.183098773260110370 / m1.getElement(3, 2), 1e-6);
		assertEquals("error", 1, -6.36619754652022074 / m1.getElement(4, 2), 1e-6);		
		
/**		IMatrix m2 = fundSol.getKernel(ReissnerMindlinPlate.IPTU, p3, p4, vnormal, matValues);

		assertEquals("error", 1, 1 / m1.getElement(0, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 0), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 1), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 2), 1e-6);	
		
		IMatrix m3 = fundSol.getKernel(ReissnerMindlinPlate.IPTU, p5, p6, vnormal, matValues);
		
		assertEquals("error", 1, 1 / m1.getElement(0, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 0), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 1), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 2), 1e-6); **/
	}
	
	/**  */
	public void testGetIPTTUKernel() {
		
		IMatrix m1 = fundSol.getKernel(ReissnerMindlinPlate.IPTT, p1, p2, vnormal, matValues);
		
		assertEquals("error", 1, -30.094293233214056 / m1.getElement(0, 0), 1e-4);
		assertEquals("error", 1, 483.909475262605383 / m1.getElement(1, 0), 1e-4);
		assertEquals("error", 1, -31.414414995377399 / m1.getElement(2, 0), 1e-4);
		assertEquals("error", 1, -807.90537535737155 / m1.getElement(3, 0), 1e-4);
		assertEquals("error", 1, 111.775939546291966 / m1.getElement(4, 0), 1e-4);		
		assertEquals("error", 1, -103.48304971503937 / m1.getElement(0, 1), 1e-4);
		assertEquals("error", 1, 290.452952920007760 / m1.getElement(1, 1), 1e-4);
		assertEquals("error", 1, -602.30569501215575 / m1.getElement(2, 1), 1e-4);
		assertEquals("error", 1, -2314.6849843486652 / m1.getElement(3, 1), 1e-4);
		assertEquals("error", 1, 4760.44493844845692 / m1.getElement(4, 1), 1e-4);		
		assertEquals("error", 1, 1985.04747868920208 / m1.getElement(0, 2), 1e-4);
		assertEquals("error", 1, 3407.12695189281340 / m1.getElement(1, 2), 1e-4);
		assertEquals("error", 1, -1985.0474786892009 / m1.getElement(2, 2), 1e-4);
		assertEquals("error", 1, 249671.260264980840 / m1.getElement(3, 2), 1e-4);
		assertEquals("error", 1, -46114.466665396925 / m1.getElement(4, 2), 1e-4);		
		
		//IMatrix m2 = fundSol.getKernel(ReissnerMindlinPlate.IPTT, p3, p4, vnormal, matValues);

/**		assertEquals("error", 1, 1 / m1.getElement(0, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 0), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 1), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 2), 1e-6);
		
		IMatrix m3 = fundSol.getKernel(ReissnerMindlinPlate.IPTT, p5, p6, vnormal, matValues);
		
		assertEquals("error", 1, 1 / m1.getElement(0, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 0), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 0), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 1), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 1), 1e-6);		
		assertEquals("error", 1, 1 / m1.getElement(0, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(1, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(2, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(3, 2), 1e-6);
		assertEquals("error", 1, 1 / m1.getElement(4, 2), 1e-6); **/
	}
}
