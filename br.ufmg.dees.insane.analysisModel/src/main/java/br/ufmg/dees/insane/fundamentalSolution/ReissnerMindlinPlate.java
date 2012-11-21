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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class containing the ReissnerMindlinPlate set of fundamental solutions.
 * @author Adimar Fernandes Maia.
 * @since September 2012. */
public class ReissnerMindlinPlate extends FundamentalSolution {

	public static final int U1 = 21;
	public static final int U2 = 22;
	public static final int T_D = 23;
	public static final int U3 = 24;
	public static final int IPTU = 25;
	public static final int IPTT = 26;

	@Override
	public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		IVector vDrDx = new  IVector(2);

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dTh = matValues.get("THICKNESS");

		double alamb = Math.sqrt(10) / dTh;
		double z = alamb * dR;
		double[] values = BesselEquation.getBesselValues(z);
		double aZ = values[0];
		double bZ = values[1];
		double k1z = values[2];
		double k0z = values[3];

		double dM = dE * Math.pow(dTh, 3) / (12.0 * (1.0 - (Math.pow(dNu, 2))));
		double cons1 = 1.0 / (8.0 * Math.PI * dM);
		double cons2 = 1.0 - dNu;
		double cons0 = cons2 / (8.0 * Math.PI);
		double cons3 = cons1 / (Math.pow(alamb, 2) * cons2);
		double cons4 = 2.0 * cons2;
		double cons5 = cons1 / cons2;
		double cons6 = 1.0 / (4.0 * Math.PI);
		double cons7 = Math.pow(alamb, 2) / (2.0 * Math.PI);
		double cons8 = 2.0 * (1.0 + dNu) / cons2;
		double cons9 = 2.0 * cons6;

		double n1 = vNormal.getVector()[0];
		double n2 = vNormal.getVector()[1];

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];

		double dRN = r1 * n1 + r2 * n2;

		switch (key) {

		case FundamentalSolution.U:

			IMatrix statUij = new IMatrix(3, 3);

			statUij.getMatrix()[0][0] = cons5 * ((8.0 * bZ - cons2 * (2.0 * Math.log(z) - 1.0)) - (8.0 * aZ + cons4) * r1 * r1);
			statUij.getMatrix()[0][1] = -cons5 * (8.0 * aZ + cons4) * r1 * r2;
			statUij.getMatrix()[0][2] = cons1 * (2.0 * Math.log(z) - 1.0) * dR * r1;
			statUij.getMatrix()[1][0] = -cons5 * (8.0 * aZ + cons4) * r1 * r2;
			statUij.getMatrix()[1][1] = cons5 * ((8.0 * bZ - cons2 * (2.0 * Math.log(z) - 1.0)) - (8.0 * aZ + cons4) * r2 * r2);
			statUij.getMatrix()[1][2] = cons1 * (2.0 * Math.log(z) - 1.0) * dR * r2;
			statUij.getMatrix()[2][0] = -cons1 * (2.0 * Math.log(z) - 1.0) * dR * r1;
			statUij.getMatrix()[2][1] = -cons1 * (2.0 * Math.log(z) - 1.0) * dR * r2;
			statUij.getMatrix()[2][2] = cons3 * (cons2 * Math.pow(z, 2) * (Math.log(z) - 1.0) - 8.0 * Math.log(z));

			return transformLocalSystem(statUij, vNormal);

		case FundamentalSolution.T:

			IMatrix statTij = new IMatrix(3, 3);

			statTij.getMatrix()[0][0] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * (dRN + r1 * n1) + (4.0 * aZ + 1.0 + dNu) * r1 * n1 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r1 * r1 * dRN);
			statTij.getMatrix()[0][1] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * r2 * n1 + (4.0 * aZ + 1.0 + dNu) * r1 * n2 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r1 * r2 * dRN);
			statTij.getMatrix()[0][2] = cons7 * (bZ * n1 - aZ * r1 * dRN);
			statTij.getMatrix()[1][0] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * r1 * n2 + (4.0 * aZ + 1.0 + dNu) * r2 * n1 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r1 * r2 * dRN);
			statTij.getMatrix()[1][1] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * (dRN + r2 * n2) + (4.0 * aZ + 1.0 + dNu) * r2 * n2 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r2 * r2 * dRN);
			statTij.getMatrix()[1][2] = cons7 * (bZ * n2 - aZ * r2 * dRN);
			statTij.getMatrix()[2][0] = -cons0 * ((cons8 * Math.log(z) - 1.0) * n1 + 2.0 * r1 * dRN);
			statTij.getMatrix()[2][1] = -cons0 * ((cons8 * Math.log(z) - 1.0) * n2 + 2.0 * r2 * dRN);
			statTij.getMatrix()[2][2] = -cons9 / dR * dRN;

			return transformLocalSystem(statTij, vNormal);

		case ReissnerMindlinPlate.T_D:

			IMatrix mTij = new IMatrix(3, 3);

			mTij.getMatrix()[0][0] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * (dRN + r1 * n1) + (4.0 * aZ + 1.0 + dNu) * r1 * n1 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r1 * r1 * dRN);
			mTij.getMatrix()[0][1] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * r2 * n1 + (4.0 * aZ + 1.0 + dNu) * r1 * n2 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r1 * r2 * dRN);
			mTij.getMatrix()[0][2] = cons7 * (bZ * n1 - aZ * r1 * dRN);
			mTij.getMatrix()[1][0] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * r1 * n2 + (4.0 * aZ + 1.0 + dNu) * r2 * n1 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r1 * r2 * dRN);
			mTij.getMatrix()[1][1] = -cons6 / dR * ((4.0 * aZ + 2.0 * z * k1z + cons2) * (dRN + r2 * n2) + (4.0 * aZ + 1.0 + dNu) * r2 * n2 - (16.0 * aZ + 4.0 * z * k1z + cons4) * r2 * r2 * dRN);
			mTij.getMatrix()[1][2] = cons7 * (bZ * n2 - aZ * r2 * dRN);
			mTij.getMatrix()[2][0] = -cons0 * ((cons8 * Math.log(z) - 1.0) * n1 + 2.0 * r1 * dRN);
			mTij.getMatrix()[2][1] = -cons0 * ((cons8 * Math.log(z) - 1.0) * n2 + 2.0 * r2 * dRN);
			mTij.getMatrix()[2][2] = -cons9 / dR * dRN;

			IMatrix d = new IMatrix(3, 3);

			double dx = nodeP.getX() - nodeQ.getX();
			double dy = nodeP.getY() - nodeQ.getY();

			d.getMatrix()[0][0] = 1;
			d.getMatrix()[0][1] = 0;
			d.getMatrix()[0][2] = 0;
			d.getMatrix()[1][0] = 0;
			d.getMatrix()[1][1] = 1;
			d.getMatrix()[1][2] = 0;
			d.getMatrix()[2][0] = dx;
			d.getMatrix()[2][1] = dy;
			d.getMatrix()[2][2] = 1;

			IMatrix statTijD = new IMatrix(3, 3);

			statTijD.mul(mTij, d);

			return statTijD;

		case ReissnerMindlinPlate.U1:	

			IMatrix statU1ij = new IMatrix(3, 3);

			if (z <= 1.0) {
				statU1ij.getMatrix()[0][0] = cons5 * (2.0 * dNu - 6.0);
				statU1ij.getMatrix()[1][1] = cons5 * (2.0 * dNu - 6.0);
			} else {
				statU1ij.getMatrix()[0][0] = 0.0;
				statU1ij.getMatrix()[1][1] = 0.0;
			}

			statU1ij.getMatrix()[0][1] = 0.0;
			statU1ij.getMatrix()[0][2] = 0.0;
			statU1ij.getMatrix()[1][0] = 0.0;
			statU1ij.getMatrix()[1][2] = 0.0;
			statU1ij.getMatrix()[2][0] = 0.0;
			statU1ij.getMatrix()[2][1] = 0.0;
			statU1ij.getMatrix()[2][2] = -8.0 * cons3;

			return transformLocalSystem(statU1ij, vNormal);

		case ReissnerMindlinPlate.U2:	

			IMatrix statU22ij = new IMatrix(3, 3);

			if (z <= 1.0) {
				double t = z / 3.75;
				double z2 = z / 2.0;

				double zI0 = 1.0 + 3.5156229 * Math.pow(t, 2) + 3.0899424 * Math.pow(t, 4) + 1.2067492 * Math.pow(t, 6) + 0.2659732 * Math.pow(t, 8) 
						+ 0.0360768 * Math.pow(t, 10) + 0.0045813 * Math.pow(t, 12);
				double zI11 = 0.5 + 0.87890594 * Math.pow(t, 2) + 0.51498869 * Math.pow(t, 4) + 0.15084934 * Math.pow(t, 6) + 0.02658733 * Math.pow(t, 8) 
						+ 0.00301532 * Math.pow(t, 10) + 0.00032411 * Math.pow(t, 12);

				statU22ij.getMatrix()[0][0] = cons5 * ((8.0 * (Math.log(z2) * (-zI0 + zI11 + 0.5) + 0.5 * Math.log(2.0) + 0.125 * (2.0 * dNu - 6.0) 
						* Math.log(alamb) - 0.5386078 + 0.254587753 * Math.pow(z2, 2) + 0.185305318 * Math.pow(z2, 4) + 0.030087395 * Math.pow(z2, 6) 
						+ 0.00235097 * Math.pow(z2, 8) + 0.000095785 * Math.pow(z2, 10) + 0.0000074 * Math.pow(z2, 12)) + cons2) - (8.0 * aZ + cons4) * r1 * r1);
				statU22ij.getMatrix()[1][1] = cons5 * ((8.0 * (Math.log(z2) * (-zI0 + zI11 + 0.5) + 0.5 * Math.log(2.0) + 0.125 * (2.0 * dNu - 6.0) 
						* Math.log(alamb) - 0.5386078 + 0.254587753 * Math.pow(z2, 2) + 0.185305318 * Math.pow(z2, 4) + 0.030087395 * Math.pow(z2, 6) 
						+ 0.00235097 * Math.pow(z2, 8) + 0.000095785 * Math.pow(z2, 10) + 0.0000074 * Math.pow(z2, 12)) + cons2) - (8.0 * aZ + cons4) * r2 * r2);
			} else {
				statU22ij.getMatrix()[0][0] = cons5 * ((8.0 * bZ - cons2 * (2.0 * Math.log(z) - 1.0)) - (8.0 * aZ + cons4) * r1 * r1);
				statU22ij.getMatrix()[1][1] = cons5 * ((8.0 * bZ - cons2 * (2.0 * Math.log(z) - 1.0)) - (8.0 * aZ + cons4) * r2 * r2);
			}

			statU22ij.getMatrix()[0][1] = cons5 * (-(8.0 * aZ + cons4) * r1 * r2);
			statU22ij.getMatrix()[0][2] = cons1 * (2.0 * Math.log(z) - 1.0) * dR * r1;
			statU22ij.getMatrix()[1][0] = cons5 * (-(8.0 * aZ + cons4) * r1 * r2);
			statU22ij.getMatrix()[1][2] = cons1 * (2.0 * Math.log(z) - 1.0) * dR * r2;			
			statU22ij.getMatrix()[2][0] = -cons1 * (2.0 * Math.log(z) - 1.0) * dR * r1;
			statU22ij.getMatrix()[2][1] = -cons1 * (2.0 * Math.log(z) - 1.0) * dR * r2;
			statU22ij.getMatrix()[2][2] = cons3 * (cons2 * Math.pow(z, 2) * (Math.log(z) - 1.0) - 8.0 * Math.log(alamb));

			return transformLocalSystem(statU22ij, vNormal);

		case ReissnerMindlinPlate.U3:

			IMatrix statU3 = getKernel(FundamentalSolution.U, nodeP, nodeQ, vNormal, matValues);
			IMatrix statBCC = new IMatrix(3, 3);

			double c1 = -cons6 / (dM * cons2 * dR);
			double c2 = 4.0 * aZ + 4.0 * z * k1z + cons2;
			double c3 = 16.0 * aZ + 4.0 * z * k1z + cons4;
			double c4 = 4.0 * aZ + cons2; 
			double c5 = dNu / (cons2 * Math.pow(alamb, 2));

			double u111u122 = c1 * (c2 * r1 - c3 * (r1 * r1 * r1 + r1 * r2 * r2) + c4 * 3.0 * r1);
			double u211u222 = c1 * (c2 * r2 - c3 * (r2 * r1 * r1 + r2 * r2 * r2) + c4 * 3.0 * r2);
			double u311u322 = -cons1 * (2.0 * (2.0 * Math.log(z) - 1.0) + 2.0 * (r1 * r1 + r2 * r2));

			statBCC.getMatrix()[0][0] = 0.0;
			statBCC.getMatrix()[0][1] = 0.0;
			statBCC.getMatrix()[0][2] = statU3.getMatrix()[0][2] - c5 * u111u122;
			statBCC.getMatrix()[1][0] = 0.0;
			statBCC.getMatrix()[1][1] = 0.0;
			statBCC.getMatrix()[1][2] = statU3.getMatrix()[1][2] - c5 * u211u222;
			statBCC.getMatrix()[2][0] = 0.0;
			statBCC.getMatrix()[2][1] = 0.0;
			statBCC.getMatrix()[2][2] = statU3.getMatrix()[2][2] - c5 * u311u322;

			return statBCC;

		case ReissnerMindlinPlate.IPTU:

			IMatrix statIPTU = new IMatrix(5, 3);

			statIPTU.getMatrix()[0][0] = cons6 / dR * ((4 * aZ + 2.0 * z * k1z + cons2) * (2.0 * r1) - 2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2) * Math.pow(r1, 3) + (4.0 * aZ + 1 + dNu) * r1);
			statIPTU.getMatrix()[0][1] = cons6 / dR * ((-2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2) * r1 * r1 * r2) + (4.0 * aZ + 1 + dNu) * r2);
			statIPTU.getMatrix()[0][2] = -cons0 * ((cons8 * Math.log(z) - 1.0) + 2.0 * r1 * r1);
			statIPTU.getMatrix()[1][0] = (cons6 / dR) * ((4 * aZ + 2.0 * z * k1z + cons2) * r2 - 2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2) * r1 * r2 * r1);
			statIPTU.getMatrix()[1][1] = (cons6 / dR) * ((4 * aZ + 2.0 * z * k1z + cons2) * r1 - 2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2) * r1 * r2 * r2);
			statIPTU.getMatrix()[1][2] = -cons0 * (2.0 * r1 * r2);
			statIPTU.getMatrix()[2][0] = (cons6 / dR) * (-2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2) * r2 * r2 * r1 + (4.0 * aZ + 1 + dNu) * r1);
			statIPTU.getMatrix()[2][1] = (cons6 / dR) * ((4 * aZ + 2.0 * z * k1z + cons2) * (2.0 * r2) - 2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2) *  Math.pow(r2, 3) + (4.0 * aZ + 1 + dNu) * r2);
			statIPTU.getMatrix()[2][2] = -cons0 * ((cons8 * Math.log(z) - 1.0) + 2.0 * r2 * r2);
			statIPTU.getMatrix()[3][0] = cons7 * (bZ - aZ * r1 * r1);
			statIPTU.getMatrix()[3][1] = cons7 * (-aZ * r2 * r1);
			statIPTU.getMatrix()[3][2] = cons9 / dR * r1;
			statIPTU.getMatrix()[4][0] = cons7 * (-aZ * r1 * r2);
			statIPTU.getMatrix()[4][1] = cons7 * (bZ - aZ * r2 * r2);
			statIPTU.getMatrix()[4][2] = cons9 / dR * r2;
			
			return transformLocalSystemIP(statIPTU, vNormal);

		case ReissnerMindlinPlate.IPTT:

			double con13 = dM * cons2 * cons6;
			double con14 = 1.0 + 3.0 * dNu;
			double con15 = 2.0 * cons2;
			double con16 = con13 * Math.pow(alamb, 2);
			double con17 = 2.0 + 2.0 * dNu; 
			
			IMatrix statIPTT = new IMatrix(5, 3);

			statIPTT.getMatrix()[0][0] = con13 / Math.pow(dR, 2) * ((4 * aZ + 2.0 * z * k1z + cons2) * (n1 + n1) + (4.0 * aZ + con14) * n1 - (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15) * ((n1 * r1 + n1 * r1) * r1 + (r1 + r1) * dRN) - (16.0 * aZ + 4.0 * z * k1z + con17) * (r1 * dRN + n1 * r1 * r1) + (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2) * r1 * r1 * r1 * dRN);
			statIPTT.getMatrix()[0][1] = con13 / Math.pow(dR, 2) * ((4.0 * aZ + con14) * n2 - (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15) * ((n1 * r1 + n1 * r1) * r2) - (16.0 * aZ + 4.0 * z * k1z + con17) * (r2 * dRN + n2 * r1 * r1) + (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2) * r1 * r1 * r2 * dRN);
			statIPTT.getMatrix()[0][2] = con16 / dR * ((2.0 * aZ + z * k1z) * (r1 * n1 + r1 * n1) - (8.0 * aZ + 2.0 * z * k1z) * r1 * r1 * dRN + 2.0 * aZ * dRN);
			statIPTT.getMatrix()[1][0] = con13 / Math.pow(dR, 2) * ((4 * aZ + 2.0 * z * k1z + cons2) * n2 - (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15) * ((n1 * r2 + n2 * r1) * r1 + r2 * dRN) - (16.0 * aZ + 4.0 * z * k1z + con17) * (n1 * r1 * r2) + (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2) * r1 * r2 * r1 * dRN);
			statIPTT.getMatrix()[1][1] = con13 / Math.pow(dR, 2) * ((4 * aZ + 2.0 * z * k1z + cons2) * n1 - (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15) * ((n1 * r2 + n2 * r1) * r2 + r1 * dRN) - (16.0 * aZ + 4.0 * z * k1z + con17) * (n2 * r1 * r2) + (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2) * r1 * r2 * r2 * dRN);
			statIPTT.getMatrix()[1][2] = con16 / dR * ((2.0 * aZ + z * k1z) * (r2 * n1 + r1 * n2) - (8.0 * aZ + 2.0 * z * k1z) * r1 * r2 * dRN);
			statIPTT.getMatrix()[2][0] = con13 / Math.pow(dR, 2) * ((4.0 * aZ + con14) * n1 - (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15) * ((n2 * r2 + n2 * r2) * r1) - (16.0 * aZ + 4.0 * z * k1z + con17) * (r1 * dRN + n1 * r2 * r2) + (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2) * r2 * r2 * r1 * dRN);
			statIPTT.getMatrix()[2][1] = con13 / Math.pow(dR, 2) * ((4 * aZ + 2.0 * z * k1z + cons2) * (n2 + n2) + (4.0 * aZ + con14) * n2 - (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15) * ((n2 * r2 + n2 * r2) * r2 + (r2 + r2) * dRN) - (16.0 * aZ + 4.0 * z * k1z + con17) * (r2 * dRN + n2 * r2 * r2) + (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2) * r2 * r2 * r2 * dRN);
			statIPTT.getMatrix()[2][2] = con16 / dR * ((2.0 * aZ + z * k1z) * (r2 * n2 + r2 * n2) - (8.0 * aZ + 2.0 * z * k1z) * r2 * r2 * dRN + 2.0 * aZ * dRN);
			statIPTT.getMatrix()[3][0] = -con16 / dR * ((2.0 * aZ + z * k1z) * (dRN + r1 * n1) + 2.0 * aZ * r1 * n1 - (8.0 * aZ + 2.0 * z *  k1z) * r1 * r1 * dRN);
			statIPTT.getMatrix()[3][1] = -con16 / dR * ((2.0 * aZ + z * k1z) * (r2 * n1) + 2.0 * aZ * r1 * n2 - (8.0 * aZ + 2.0 * z *  k1z) * r2 * r1 * dRN);
			statIPTT.getMatrix()[3][2] = con16 / Math.pow(dR, 2) * ((z * z * bZ + 1.0) * n1 - (z * z * aZ + 2.0) * r1 * dRN);
			statIPTT.getMatrix()[4][0] = -con16 / dR * ((2.0 * aZ + z * k1z) * (r1 * n2) + 2.0 * aZ * r2 * n1 - (8.0 * aZ + 2.0 * z *  k1z) * r1 * r2 * dRN);
			statIPTT.getMatrix()[4][1] = -con16 / dR * ((2.0 * aZ + z * k1z) * (dRN + r2 * n2) + 2.0 * aZ * r2 * n2 - (8.0 * aZ + 2.0 * z *  k1z) * r2 * r2 * dRN);
			statIPTT.getMatrix()[4][2] = con16 / Math.pow(dR, 2) * ((z * z * bZ + 1.0) * n2 - (z * z * aZ + 2.0) * r2 * dRN);

			return transformLocalSystemIP(statIPTT, vNormal);

		default:
			throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
		}
	}

	@Override
	public IMatrix getKernelSize(int key) {

		IMatrix kernel = new IMatrix(0, 0);
		switch (key) {
		case FundamentalSolution.U:	kernel.setSize(3, 3); break;
		case FundamentalSolution.T:	kernel.setSize(3, 3); break;
		case ReissnerMindlinPlate.T_D: kernel.setSize(3, 3); break;
		case ReissnerMindlinPlate.U3: kernel.setSize(3, 3); break;
		case ReissnerMindlinPlate.IPTU: kernel.setSize(5, 3); break;
		case ReissnerMindlinPlate.IPTT: kernel.setSize(5, 3); break;
		default: throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
		}
		kernel.setZero();
		return kernel;

	}

	@Override
	public int getKernelSingularityOrder(int key) {

		int kernel = 0;
		switch (key) {
		case FundamentalSolution.U:	kernel = 1; break;
		case FundamentalSolution.T:	kernel = 2; break;
		case ReissnerMindlinPlate.T_D: kernel = 2; break;
		case ReissnerMindlinPlate.U3: kernel = 2; break;
		default: throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
		}
		return kernel;

	}

	@Override
	public IMatrix getKernelRegularPartFor1DWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues, double dNonSing) {

		switch (key) {

		case FundamentalSolution.U:			
			IMatrix statU1 = getKernel(ReissnerMindlinPlate.U1, nodeP, nodeQ, vNormal, matValues);
			statU1.scale(dNonSing);
			IMatrix statU2 = getKernel(ReissnerMindlinPlate.U2, nodeP, nodeQ, vNormal, matValues);
			return statU1.add2(statU2);

		default:
			throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
		}

	}

	@Override
	public IMatrix getKernelSingularPartFor1DWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		switch (key) {
		case FundamentalSolution.U:
			IMatrix statU1 = getKernel(ReissnerMindlinPlate.U1, nodeP, nodeQ, vNormal, matValues);
			return statU1;

		default:
			throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
		}

	}

	@Override
	public IMatrix getKernelPartFor1DStronglyIntegration(int key, HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("TO DO.");
	}

	/** Transforms the kernel considering the local system.
	 * @param kernel The kernel.
	 * @param vNormal The outward normal
	 * @return */
	private IMatrix transformLocalSystem(IMatrix kernel, IVector vNormal) {

		double n1 = vNormal.getVector()[0];
		double n2 = vNormal.getVector()[1];

		double a1 = +kernel.getMatrix()[0][0] * n1 + kernel.getMatrix()[0][1] * n2;
		double a2 = -kernel.getMatrix()[0][0] * n2 + kernel.getMatrix()[0][1] * n1;

		double a3 = +kernel.getMatrix()[1][0] * n1 + kernel.getMatrix()[1][1] * n2;
		double a4 = -kernel.getMatrix()[1][0] * n2 + kernel.getMatrix()[1][1] * n1;

		double a5 = +kernel.getMatrix()[2][0] * n1 + kernel.getMatrix()[2][1] * n2;
		double a6 = -kernel.getMatrix()[2][0] * n2 + kernel.getMatrix()[2][1] * n1;

		kernel.getMatrix()[0][0] = a1;
		kernel.getMatrix()[0][1] = a2;
		kernel.getMatrix()[1][0] = a3;
		kernel.getMatrix()[1][1] = a4;
		kernel.getMatrix()[2][0] = a5;
		kernel.getMatrix()[2][1] = a6;

		return kernel;

	}

	/** Transforms the kernel considering the local system.
	 * @param kernel The kernel.
	 * @param vNormal The outward normal
	 * @return */
	private IMatrix transformLocalSystemIP(IMatrix kernel, IVector vNormal) {

		double n1 = vNormal.getVector()[0];
		double n2 = vNormal.getVector()[1];

		double a1 = +kernel.getMatrix()[0][0] * n1 + kernel.getMatrix()[0][1] * n2;
		double a2 = -kernel.getMatrix()[0][0] * n2 + kernel.getMatrix()[0][1] * n1;

		double a3 = +kernel.getMatrix()[1][0] * n1 + kernel.getMatrix()[1][1] * n2;
		double a4 = -kernel.getMatrix()[1][0] * n2 + kernel.getMatrix()[1][1] * n1;

		double a5 = +kernel.getMatrix()[2][0] * n1 + kernel.getMatrix()[2][1] * n2;
		double a6 = -kernel.getMatrix()[2][0] * n2 + kernel.getMatrix()[2][1] * n1;
		
		double a7 = +kernel.getMatrix()[3][0] * n1 + kernel.getMatrix()[3][1] * n2;
		double a8 = -kernel.getMatrix()[3][0] * n2 + kernel.getMatrix()[3][1] * n1;
		
		double a9 = +kernel.getMatrix()[4][0] * n1 + kernel.getMatrix()[4][1] * n2;
		double a0 = -kernel.getMatrix()[4][0] * n2 + kernel.getMatrix()[4][1] * n1;

		kernel.getMatrix()[0][0] = a1;
		kernel.getMatrix()[0][1] = a2;
		kernel.getMatrix()[1][0] = a3;
		kernel.getMatrix()[1][1] = a4;
		kernel.getMatrix()[2][0] = a5;
		kernel.getMatrix()[2][1] = a6;
		kernel.getMatrix()[3][0] = a7;
		kernel.getMatrix()[3][1] = a8;
		kernel.getMatrix()[4][0] = a9;
		kernel.getMatrix()[4][1] = a0;

		return kernel;

	}
}