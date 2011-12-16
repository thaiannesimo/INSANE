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

/**
 * A class containing the set of Kelvin's 3D Fundamental Solutions and methods to access them.
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro 
 * @since May 2011
 */

public class Kelvin3D implements Elasticity {

	/** {@inheritDoc} */
	public IMatrix getUKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));		// shear modulus

		IMatrix statUij = new IMatrix(3, 3);
		IVector vDrDx = new IVector(3);             // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants


		double c1	= 3.0 - 4.0 * dNu;					            // auxiliary constant
		double c	= 1.0 / (16.0 * Math.PI * dG * (1.0 - dNu));  // another auxiliary constant
		double conr	= c / dR;								              // (1/r)-part

		// computation of the U_ij
		statUij.getMatrix()[0][0]	= conr * (c1 + vDrDx.getVector()[0] * vDrDx.getVector()[0]);

		statUij.getMatrix()[0][1]	= conr * vDrDx.getVector()[0] * vDrDx.getVector()[1];

		statUij.getMatrix()[0][2]	= conr * vDrDx.getVector()[0] * vDrDx.getVector()[2];

		statUij.getMatrix()[1][0]	= statUij.getMatrix()[0][1];

		statUij.getMatrix()[1][1]	= conr * (c1 + vDrDx.getVector()[1] * vDrDx.getVector()[1]);

		statUij.getMatrix()[1][2]	= conr * vDrDx.getVector()[1] * vDrDx.getVector()[2];

		statUij.getMatrix()[2][0]	= statUij.getMatrix()[0][2];

		statUij.getMatrix()[2][1]	= statUij.getMatrix()[1][2];

		statUij.getMatrix()[2][2]	= conr * (c1 + vDrDx.getVector()[2] * vDrDx.getVector()[2]);

		return statUij;
	}

	/** {@inheritDoc} */		
	public double getUC1Kernel(HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public double getUC2Kernel(HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */		
	public  IMatrix getTKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vnormal, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IMatrix statTij = new IMatrix(3, 3);
		IVector vDrDx = new IVector(3);             // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants
		double c2	= 1.0 / (8.0 * Math.PI * (1.0 - dNu));		// auxiliary constant
		double c3	= 1.0 - 2.0 * dNu;					        // auxiliary constant
		double costh = vDrDx.dot(vnormal);					  // cos(theta)
		double conr	= c2 / (dR * dR);							      // (1/r**2)-part

		// computation of the U_ij
		statTij.getMatrix()[0][0]	= -conr * (c3 + 3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[0]) * costh;

		statTij.getMatrix()[0][1]	= -conr * (3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1] * costh - c3 * (vnormal.getVector()[1] * vDrDx.getVector()[0] - vnormal.getVector()[0] * vDrDx.getVector()[1]));

		statTij.getMatrix()[0][2]	= -conr * (3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2] * costh - c3 * (vnormal.getVector()[2] * vDrDx.getVector()[0] - vnormal.getVector()[0] * vDrDx.getVector()[2]));

		statTij.getMatrix()[1][0]	= -conr * (3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1] * costh - c3 * (vnormal.getVector()[0] * vDrDx.getVector()[1] - vnormal.getVector()[1] * vDrDx.getVector()[0]));

		statTij.getMatrix()[1][1]	= -conr * (c3 + 3.0 * vDrDx.getVector()[1] * vDrDx.getVector()[1]) * costh;

		statTij.getMatrix()[1][2]  = -conr * (3.0 * vDrDx.getVector()[1] * vDrDx.getVector()[2] * costh - c3 * (vnormal.getVector()[2] * vDrDx.getVector()[1] - vnormal.getVector()[1] * vDrDx.getVector()[2]));

		statTij.getMatrix()[2][0]  = -conr * (3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2] * costh - c3 * (vnormal.getVector()[0] * vDrDx.getVector()[2] - vnormal.getVector()[2] * vDrDx.getVector()[0]));

		statTij.getMatrix()[2][1] = -conr * (3.0 * vDrDx.getVector()[1] * vDrDx.getVector()[2] * costh - c3 * (vnormal.getVector()[1] * vDrDx.getVector()[2] - vnormal.getVector()[2] * vDrDx.getVector()[1]));

		statTij.getMatrix()[2][2]	= -conr * (c3 + 3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[2]) * costh;

		return statTij;
	}

	/** {@inheritDoc} */
	public IMatrix getDKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IMatrix statDijk = new IMatrix(6, 3);
		IVector vDrDx = new IVector(3);             // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);
		// prepare necessary constants
		double c1	= 1.0 - 2.0 * dNu;					        // auxiliary constant
		double c = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * Math.pow(dR, 2));								// auxiliary constant

		//computation of the D_ijk = D*B*U

		statDijk.getMatrix() [0][0] = c  *  (c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[0], 3));
		statDijk.getMatrix() [0][1] = c  *  (-c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1]);
		statDijk.getMatrix() [0][2] = c  *  (-c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2]);

		statDijk.getMatrix() [1][0] = c  *  (-c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0]);
		statDijk.getMatrix() [1][1] = c  *  (c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[1], 3));
		statDijk.getMatrix() [1][2] = c  *  (-c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2]);

		statDijk.getMatrix() [2][0] = c  *  (-c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0]);
		statDijk.getMatrix() [2][1] = c  *  (-c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1]);
		statDijk.getMatrix() [2][2] = c  *  (c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[2], 3));

		statDijk.getMatrix() [3][0] = c  *  (c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1]);
		statDijk.getMatrix() [3][1] = c  *  (c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0]);
		statDijk.getMatrix() [3][2] = c  *  (3 * vDrDx.getVector()[0]  *  vDrDx.getVector()[1]  *  vDrDx.getVector()[2]);

		statDijk.getMatrix() [4][0] = c  *  (3 * vDrDx.getVector()[0]  *  vDrDx.getVector()[1]  *  vDrDx.getVector()[2]);
		statDijk.getMatrix() [4][1] = c  *  (c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2]);
		statDijk.getMatrix() [4][2] = c  *  (c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1]);

		statDijk.getMatrix() [5][0] = c  *  (c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2]);
		statDijk.getMatrix() [5][1] = c  *  (3  *  vDrDx.getVector()[0]  *  vDrDx.getVector()[1]  *  vDrDx.getVector()[2]);
		statDijk.getMatrix() [5][2] = c  *  (c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0]);

		return statDijk;
	}

	/** {@inheritDoc} */		
	public IMatrix getEKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));		// shear modulus

		IMatrix statEijk = new IMatrix(3, 6);
		IVector vDrDx = new IVector(3);             // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		//prepare necessary constants
		double c = -1.0 / (16.0 * Math.PI * (1.0 - dNu) * dG * Math.pow(dR, 2));
		double c1 = 1.0 - 2.0 * dNu;

		//compute of the E_ijk
		statEijk.getMatrix()[0][0] = c  *  (c1 * 2 * vDrDx.getVector()[0] - vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[0], 3));
		statEijk.getMatrix()[0][1] = c  *  (-vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0]);
		statEijk.getMatrix()[0][2] = c  *  (-vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0]);
		statEijk.getMatrix()[0][3] = c  *  (c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1]);
		statEijk.getMatrix()[0][4] = c  *  (3 * vDrDx.getVector()[0] * vDrDx.getVector()[1] * vDrDx.getVector()[2]);
		statEijk.getMatrix()[0][5] = c  *  (c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2]);

		statEijk.getMatrix()[1][0] = c  *  (-vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1]);
		statEijk.getMatrix()[1][1] = c  *  (c1 * 2 * vDrDx.getVector()[1] - vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[1], 3));
		statEijk.getMatrix()[1][2] = c  *  (-vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1]);
		statEijk.getMatrix()[1][3] = c  *  (c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0]);
		statEijk.getMatrix()[1][4] = c  *  (c1 * vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2]);
		statEijk.getMatrix()[1][5] = statEijk.getMatrix()[0][4];

		statEijk.getMatrix()[2][0] = c  *  (-vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2]);
		statEijk.getMatrix()[2][1] = c  *  (-vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2]);
		statEijk.getMatrix()[2][2] = c  *  (c1 * 2 * vDrDx.getVector()[2] - vDrDx.getVector()[2] + 3 * Math.pow(vDrDx.getVector()[2], 3));
		statEijk.getMatrix()[2][3] = statEijk.getMatrix()[0][4];
		statEijk.getMatrix()[2][4] = c  *  (c1 * vDrDx.getVector()[1] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1]);
		statEijk.getMatrix()[2][5] = c  *  (c1 * vDrDx.getVector()[0] + 3 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0]);

		return statEijk;
	}

	/** {@inheritDoc} */		
	public IMatrix getSKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));		// shear modulus

		IMatrix statSijk = new IMatrix(6, 3);
		IVector vDrDx = new IVector(3);             // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);
		// prepare necessary constants
		double c2	= dG / (4.0  *  Math.PI  *  (1.0 - dNu) * Math.pow((dR), 3));		// auxiliary constant
		double c3	= 1.0 - 2.0  *  dNu;					        // auxiliary constant
		double c4 = 1.0 - 4.0  *  dNu;								// auxiliary constant
		double costh = vNormal.dot(vDrDx);					  // cos(theta)

		// computation of the S_kij


		statSijk.getMatrix()[0][0]	= c2  *  (3 * costh * (c3 * vDrDx.getVector()[0]  +  dNu  *  2  *  vDrDx.getVector()[0] - 5 *  Math.pow(vDrDx.getVector()[0], 3))
				+  3 * dNu * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[0], 2) * 2  +  c3 * (3 * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[0], 2) + 2 * vNormal.getVector()[0])
				- c4 * vNormal.getVector()[0]);
		statSijk.getMatrix()[0][1]	= c2  *  (3 * costh * (c3  *  vDrDx.getVector()[1]  -  5 *  Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1])
				+  3 * dNu * vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[1] * 2 + c3 * 3 * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[0], 2)
				- c4 * vNormal.getVector()[1]);
		statSijk.getMatrix()[0][2]	= c2  *  (3 * costh * (c3  *  vDrDx.getVector()[2]  -  5 *  Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2])
				+  3 * dNu * vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[2] * 2 + c3 * 3 * vNormal.getVector()[2] * Math.pow(vDrDx.getVector()[0], 2)
				- c4 * vNormal.getVector()[2]);
		statSijk.getMatrix()[1][0]	= c2  *  (3 * costh * (c3  *  vDrDx.getVector()[0]  -  5 *  Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0])
				+  3 * dNu * vNormal.getVector()[1] * vDrDx.getVector()[1] * vDrDx.getVector()[0] * 2 + c3 * (3 * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[1], 2))
				- c4 * vNormal.getVector()[0]);
		statSijk.getMatrix()[1][1]	= c2  *  (3 * costh * (c3 * vDrDx.getVector()[1]  +  dNu  *  2  *  vDrDx.getVector()[1]  -  5 *  Math.pow(vDrDx.getVector()[1], 3))
				+  3 * dNu * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[1], 2) * 2 + c3 * (3 * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[1], 2) + 2 * vNormal.getVector()[1])
				- c4 * vNormal.getVector()[1]);
		statSijk.getMatrix()[1][2]	= c2  *  (3 * costh * (c3 * vDrDx.getVector()[2]  +  0  -  5 *  Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2])
				+  3 * dNu * vNormal.getVector()[1] * vDrDx.getVector()[1] * vDrDx.getVector()[2] * 2 + c3 * (3 * vNormal.getVector()[2] * Math.pow(vDrDx.getVector()[1], 2))
				- c4 * vNormal.getVector()[2]);
		statSijk.getMatrix()[2][0]	= c2  *  (3 * costh * (c3 * vDrDx.getVector()[0]  +  0  -  5 *  Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0])
				+  3 * dNu * vNormal.getVector()[2] * vDrDx.getVector()[2] * vDrDx.getVector()[0] * 2 + c3 * (3 * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[2], 2))
				- c4 * vNormal.getVector()[0]);
		statSijk.getMatrix()[2][1]	= c2  *  (3 * costh * (c3 * vDrDx.getVector()[1]  -  5 *  Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1])
				+  3 * dNu * vNormal.getVector()[2] * vDrDx.getVector()[2] * vDrDx.getVector()[1] * 2 + c3 * (3 * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[2], 2))
				- c4 * vNormal.getVector()[1]);
		statSijk.getMatrix()[2][2]	= c2  *  (3 * costh * (c3 * vDrDx.getVector()[2]  +  dNu * 2 * vDrDx.getVector()[2] - 5 *  Math.pow(vDrDx.getVector()[2], 3))
				+  3 * dNu * vNormal.getVector()[2] * Math.pow(vDrDx.getVector()[2], 2) * 2  + c3 * (3 * vNormal.getVector()[2] * Math.pow(vDrDx.getVector()[2], 2)  + 2 * vNormal.getVector()[2])
				- c4 * vNormal.getVector()[2]);
		statSijk.getMatrix()[3][0]	= c2  *  (3 * costh * (0  + dNu * vDrDx.getVector()[1]  -  5 *  Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1])
				+ 3 * dNu * (vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[0], 2))
				+ c3 * (3 * vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[1]  + vNormal.getVector()[1])
				- 0);
		statSijk.getMatrix()[3][1]	= c2  *  (3 * costh * (0  + dNu * vDrDx.getVector()[0]  -  5 *  Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0])
				+ 3 * dNu * (vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[1], 2) + vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[1])
				+ c3 * (3 * vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[1]  + vNormal.getVector()[0])
				- 0);
		statSijk.getMatrix()[3][2]	= c2  *  (3 * costh * (0  + 0  -  5 * vDrDx.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[2])
				+ 3 * dNu * (vNormal.getVector()[0] * vDrDx.getVector()[1] * vDrDx.getVector()[2]  + vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[2])
				+ c3 * (3 * vNormal.getVector()[2] * vDrDx.getVector()[0] * vDrDx.getVector()[1]  + 0)
				- 0);
		statSijk.getMatrix()[4][0]	= c2  *  (3 * costh * (0  + 0  -  5 *  vDrDx.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[2])
				+ 3 * dNu * (vNormal.getVector()[0] * vDrDx.getVector()[1] * vDrDx.getVector()[2] + vNormal.getVector()[2] * vDrDx.getVector()[0] * vDrDx.getVector()[1])
				+ c3 * (3 * vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[2]  + 0)
				- 0);
		statSijk.getMatrix()[4][1]	= c2  *  (3 * costh * (0  + dNu * vDrDx.getVector()[2]  -  5 *  Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2])
				+ 3 * dNu * (vNormal.getVector()[1] * vDrDx.getVector()[2] * vDrDx.getVector()[1] + vNormal.getVector()[2] * Math.pow(vDrDx.getVector()[1], 2))
				+ c3 * (3 * vNormal.getVector()[1] * vDrDx.getVector()[2] * vDrDx.getVector()[1]  + vNormal.getVector()[2])
				- 0);
		statSijk.getMatrix()[4][2]	= c2  *  (3 * costh * (0  + dNu * vDrDx.getVector()[1]  -  5 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1])
				+ 3 * dNu * (vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[2], 2)  + vNormal.getVector()[2] * vDrDx.getVector()[2] * vDrDx.getVector()[1])
				+ c3 * (3 * vNormal.getVector()[2] * vDrDx.getVector()[2] * vDrDx.getVector()[1]  + vNormal.getVector()[1])
				- 0);
		statSijk.getMatrix()[5][0]	= c2  *  (3 * costh * (0  + dNu * vDrDx.getVector()[2]  -  5 *  Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2])
				+ 3 * dNu * (vNormal.getVector()[0] * vDrDx.getVector()[2] * vDrDx.getVector()[0] + vNormal.getVector()[2] * Math.pow(vDrDx.getVector()[0], 2))
				+ c3 * (3 * vNormal.getVector()[0] * vDrDx.getVector()[2] * vDrDx.getVector()[0]  + vNormal.getVector()[2])
				- 0);
		statSijk.getMatrix()[5][1]	= c2  *  (3 * costh * (0  + 0  -  5 *  vDrDx.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[2])
				+ 3 * dNu * (vNormal.getVector()[0] * vDrDx.getVector()[1] * vDrDx.getVector()[2] + vNormal.getVector()[2] * vDrDx.getVector()[0] * vDrDx.getVector()[1])
				+ c3 * (3 * vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[2]  + 0)
				- 0);
		statSijk.getMatrix()[5][2]	= c2  *  (3 * costh * (0  + dNu * vDrDx.getVector()[0]  -  5 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0])
				+ 3 * dNu * (vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[2], 2)  + vNormal.getVector()[2] * vDrDx.getVector()[0] * vDrDx.getVector()[2])
				+ c3 * (3 * vNormal.getVector()[2] * vDrDx.getVector()[0] * vDrDx.getVector()[2]  + vNormal.getVector()[0])
				- 0);

		return statSijk;
	}

	/** {@inheritDoc} */		
	public IMatrix getWKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IMatrix statWijkl = new IMatrix(6, 6);
		IVector vDrDx = new IVector(3);             // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants
		double c	= 1.0 / (8.0 * Math.PI * (1.0 - dNu) * Math.pow(dR, 3));		//  auxiliary constant
		double c1	= 1.0 - 2.0 * dNu;					            // another auxiliary constant

		// computation of the W_ijkl
		statWijkl.getMatrix()[0][0]	= c  *  (c1  * (1.0 + 3.0 * Math.pow(vDrDx.getVector()[0], 2))  +  12.0 * dNu * Math.pow(vDrDx.getVector()[0], 2) 
				+  3.0 * Math.pow(vDrDx.getVector()[0], 2)  -  15.0 * Math.pow(vDrDx.getVector()[0], 4));
		statWijkl.getMatrix()[0][1]	= c  *  (c1  * (-1.0 +  3.0 *  Math.pow(vDrDx.getVector()[1], 2))  +  3.0 * Math.pow(vDrDx.getVector()[0], 2) 
				-  15.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[1], 2));
		statWijkl.getMatrix()[0][2]	= c  *  (c1  * (-1.0 +  3.0 *  Math.pow(vDrDx.getVector()[2], 2))  +  3.0 * Math.pow(vDrDx.getVector()[0], 2) 
				-  15.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[2], 2));
		statWijkl.getMatrix()[0][3]	= c  *  (c1  *  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]  +  6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1] 
				-  15.0 * Math.pow(vDrDx.getVector()[0], 3) * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[0][4]	= c  *  (c1  *  3.0 * vDrDx.getVector()[1] * vDrDx.getVector()[2]  -  15.0 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1] * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[0][5]	= c  *  (c1  *  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2]  +  6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[2] 
				-  15.0 * Math.pow(vDrDx.getVector()[0], 3) * vDrDx.getVector()[2]);

		statWijkl.getMatrix()[1][0]	= c  *  (c1  * (-1 +  3.0 *  Math.pow(vDrDx.getVector()[0], 2))  +  3.0 * Math.pow(vDrDx.getVector()[1], 2) 
				-  15.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[1], 2));
		statWijkl.getMatrix()[1][1]	= c  *  (c1  * (1 +  3.0 *  Math.pow(vDrDx.getVector()[1], 2))  +  12.0 * dNu * Math.pow(vDrDx.getVector()[1], 2) 
				+  3.0 * Math.pow(vDrDx.getVector()[1], 2)  -  15.0 * Math.pow(vDrDx.getVector()[1], 4));
		statWijkl.getMatrix()[1][2]	= c  *  (c1  * (-1 +  3.0 *  Math.pow(vDrDx.getVector()[2], 2))  +  3.0 * Math.pow(vDrDx.getVector()[1], 2) 
				-  15.0 * Math.pow(vDrDx.getVector()[2], 2) * Math.pow(vDrDx.getVector()[1], 2));
		statWijkl.getMatrix()[1][3]	= c  *  (c1  *  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]  +  6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1] 
				-  15.0 * Math.pow(vDrDx.getVector()[1], 3) * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[1][4]	= c  *  (c1  *  3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[1]  +  6.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[1] 
				-  15.0 * Math.pow(vDrDx.getVector()[1], 3) * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[1][5]	= c  *  (c1  *  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2]  -  15.0 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0] * vDrDx.getVector()[2]);

		statWijkl.getMatrix()[2][0]	= c  *  (c1  * (-1 + 3.0 *  Math.pow(vDrDx.getVector()[0], 2))  +  3.0 * Math.pow(vDrDx.getVector()[2], 2) 
				-  15.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[2], 2));
		statWijkl.getMatrix()[2][1]	= c  *  (c1  * (-1 + 3.0 *  Math.pow(vDrDx.getVector()[1], 2))  +  3.0 * Math.pow(vDrDx.getVector()[2], 2) 
				-  15.0 * Math.pow(vDrDx.getVector()[1], 2) * Math.pow(vDrDx.getVector()[2], 2));
		statWijkl.getMatrix()[2][2]	= c  *  (c1  * (1 + 3.0 *  Math.pow(vDrDx.getVector()[2], 2))  +  12.0 * dNu * Math.pow(vDrDx.getVector()[2], 2) 
				+  3.0 * Math.pow(vDrDx.getVector()[2], 2)  -  15.0 * Math.pow(vDrDx.getVector()[2], 4));
		statWijkl.getMatrix()[2][3]	= c  *  (c1  *  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]  -  15.0 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0] * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[2][4]	= c  *  (c1  *  3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[1]  +  6.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[1] 
				-  15.0 * Math.pow(vDrDx.getVector()[2], 3) * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[2][5]		= c  *  (c1  *  3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[0]  +  6.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[0] 
				-  15.0 * Math.pow(vDrDx.getVector()[2], 3) * vDrDx.getVector()[0]);

		statWijkl.getMatrix()[3][0]	= c  *  (6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1]  +  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]
				-  15.0 * Math.pow(vDrDx.getVector()[0], 3) * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[3][1]	= c  *  (6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1]  +  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]
				-  15.0 * Math.pow(vDrDx.getVector()[1], 3) * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[3][2]	= c  *  (3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]  -  15.0 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[0] * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[3][3]	= c  *  (c1  +  3.0 * dNu * (Math.pow(vDrDx.getVector()[0], 2) + Math.pow(vDrDx.getVector()[1], 2))
				-  15.0 * Math.pow(vDrDx.getVector()[1], 2) * Math.pow(vDrDx.getVector()[0], 2));
		statWijkl.getMatrix()[3][4]	= c  *  (3.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[2]  -  15.0 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0] * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[3][5]	= c  *  (3.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[1]  -  15.0 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2] * vDrDx.getVector()[1]);

		statWijkl.getMatrix()[4][0]	= c  *  (3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[1]  -  15.0 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1] * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[4][1]	= c  *  (6.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[1]  +  3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[1]
				-  15.0 * Math.pow(vDrDx.getVector()[1], 3) * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[4][2]	= c  *  (6.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[1]  +  3.0 * vDrDx.getVector()[2] * vDrDx.getVector()[1]
				-  15.0 * Math.pow(vDrDx.getVector()[2], 3) * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[4][3]	= c  *  (3.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[0]  -  15.0 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[2] * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[4][4]	= c  *  (c1  +  3.0 * dNu * (Math.pow(vDrDx.getVector()[2], 2) + Math.pow(vDrDx.getVector()[1], 2))
				-  15.0 * Math.pow(vDrDx.getVector()[1], 2) * Math.pow(vDrDx.getVector()[2], 2));
		statWijkl.getMatrix()[4][5]	= c  *  (3.0 * dNu * vDrDx.getVector()[1] * vDrDx.getVector()[0]  -  15.0 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1] * vDrDx.getVector()[0]);

		statWijkl.getMatrix()[5][0]	= c  *  (6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[2]  +  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2]
				-  15.0 * Math.pow(vDrDx.getVector()[0], 3) * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[5][1]	= c  *  (3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2]  -  15.0 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0] * vDrDx.getVector()[2]);
		statWijkl.getMatrix()[5][2]	= c  *  (6.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[2]  +  3.0 * vDrDx.getVector()[0] * vDrDx.getVector()[2]
				-  15.0 * Math.pow(vDrDx.getVector()[2], 3) * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[5][3]	= c  *  (3.0 * dNu * vDrDx.getVector()[2] * vDrDx.getVector()[1]  -  15.0 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[2] * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[5][4]	= c  *  (3.0 * dNu * vDrDx.getVector()[1] * vDrDx.getVector()[0]  -  15.0 * Math.pow(vDrDx.getVector()[2], 2) * vDrDx.getVector()[1] * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[5][5]	= c  *  (c1  +  3.0 * dNu * (Math.pow(vDrDx.getVector()[2], 2) + Math.pow(vDrDx.getVector()[0], 2))
				-  15.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[2], 2));

		return statWijkl;

	}

	/** {@inheritDoc} */		
	public IMatrix getNonLinearFreeTermFs(HashMap<String, Double> matValues) {
		
		double dNu = matValues.get("POISSON");

		// auxiliary constants
		double c1 = -1.0 / (30.0 * (1.0 - dNu));
		double c2 = 7.0 - 5.0 * dNu;
		double c3 = 2.0 - 10.0 * dNu;

		// computation of the F_ijkl
		IMatrix statFsijkl = new IMatrix(6, 6);

		statFsijkl.getMatrix()[0][0] = c1 * (2 * c2 + c3);
		statFsijkl.getMatrix()[0][1] = c1 * c3;
		statFsijkl.getMatrix()[0][2] = statFsijkl.getElement(0, 1);	
		statFsijkl.getMatrix()[0][3] = 0;	
		statFsijkl.getMatrix()[0][4] = 0;	
		statFsijkl.getMatrix()[0][5] = 0;	
		statFsijkl.getMatrix()[1][0] = statFsijkl.getElement(0, 1);
		statFsijkl.getMatrix()[1][1] = statFsijkl.getElement(0, 0);
		statFsijkl.getMatrix()[1][2] = statFsijkl.getElement(0, 1);
		statFsijkl.getMatrix()[1][3] = 0;	
		statFsijkl.getMatrix()[1][4] = 0;	
		statFsijkl.getMatrix()[1][5] = 0;	
		statFsijkl.getMatrix()[2][0] = statFsijkl.getElement(0, 1);	
		statFsijkl.getMatrix()[2][1] = statFsijkl.getElement(0, 1);	
		statFsijkl.getMatrix()[2][2] = statFsijkl.getElement(0, 0);
		statFsijkl.getMatrix()[2][3] = 0;
		statFsijkl.getMatrix()[2][4] = 0;
		statFsijkl.getMatrix()[2][5] = 0;
		statFsijkl.getMatrix()[3][0] = 0;
		statFsijkl.getMatrix()[3][1] = 0;
		statFsijkl.getMatrix()[3][2] = 0;
		statFsijkl.getMatrix()[3][3] = c1 * c2;
		statFsijkl.getMatrix()[3][4] = 0;
		statFsijkl.getMatrix()[3][5] = 0;
		statFsijkl.getMatrix()[4][0] = 0;
		statFsijkl.getMatrix()[4][1] = 0;
		statFsijkl.getMatrix()[4][2] = 0;
		statFsijkl.getMatrix()[4][3] = 0;
		statFsijkl.getMatrix()[4][4] = statFsijkl.getElement(3, 3);
		statFsijkl.getMatrix()[4][5] = 0;
		statFsijkl.getMatrix()[5][0] = 0;
		statFsijkl.getMatrix()[5][1] = 0;
		statFsijkl.getMatrix()[5][2] = 0;
		statFsijkl.getMatrix()[5][3] = 0;
		statFsijkl.getMatrix()[5][4] = 0;
		statFsijkl.getMatrix()[5][5] = statFsijkl.getElement(3, 3);

		return statFsijkl;
		
	}
	
	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermFe(HashMap<String, Double> matValues) {
		
		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");

		// auxiliary constants
		double c1 = -1.0 / (30.0 * dE * (1.0 - dNu));
		double c2 = (1.0 + dNu) * (7.0 - 5.0 * dNu);
		double c3 = (1.0 + dNu) * (2.0 - 10.0 * dNu) - dNu * (20.0 - 40.0 * dNu);

		// computation of the F_ijkl
		IMatrix statFeijkl = new IMatrix(6, 6);

		statFeijkl.getMatrix()[0][0] = c1 * (2 * c2 + c3);
		statFeijkl.getMatrix()[0][1] = c1 * c3;
		statFeijkl.getMatrix()[0][2] = statFeijkl.getElement(0, 1);	
		statFeijkl.getMatrix()[0][3] = 0;	
		statFeijkl.getMatrix()[0][4] = 0;	
		statFeijkl.getMatrix()[0][5] = 0;	
		statFeijkl.getMatrix()[1][0] = statFeijkl.getElement(0, 1);
		statFeijkl.getMatrix()[1][1] = statFeijkl.getElement(0, 0);
		statFeijkl.getMatrix()[1][2] = statFeijkl.getElement(0, 1);
		statFeijkl.getMatrix()[1][3] = 0;	
		statFeijkl.getMatrix()[1][4] = 0;	
		statFeijkl.getMatrix()[1][5] = 0;	
		statFeijkl.getMatrix()[2][0] = statFeijkl.getElement(0, 1);	
		statFeijkl.getMatrix()[2][1] = statFeijkl.getElement(0, 1);	
		statFeijkl.getMatrix()[2][2] = statFeijkl.getElement(0, 0);
		statFeijkl.getMatrix()[2][3] = 0;
		statFeijkl.getMatrix()[2][4] = 0;
		statFeijkl.getMatrix()[2][5] = 0;
		statFeijkl.getMatrix()[3][0] = 0;
		statFeijkl.getMatrix()[3][1] = 0;
		statFeijkl.getMatrix()[3][2] = 0;
		statFeijkl.getMatrix()[3][3] = c1 * c2;
		statFeijkl.getMatrix()[3][4] = 0;
		statFeijkl.getMatrix()[3][5] = 0;
		statFeijkl.getMatrix()[4][0] = 0;
		statFeijkl.getMatrix()[4][1] = 0;
		statFeijkl.getMatrix()[4][2] = 0;
		statFeijkl.getMatrix()[4][3] = 0;
		statFeijkl.getMatrix()[4][4] = statFeijkl.getElement(3, 3);
		statFeijkl.getMatrix()[4][5] = 0;
		statFeijkl.getMatrix()[5][0] = 0;
		statFeijkl.getMatrix()[5][1] = 0;
		statFeijkl.getMatrix()[5][2] = 0;
		statFeijkl.getMatrix()[5][3] = 0;
		statFeijkl.getMatrix()[5][4] = 0;
		statFeijkl.getMatrix()[5][5] = statFeijkl.getElement(3, 3);

		return statFeijkl;
		
	}

	/** {@inheritDoc} */
	public IMatrix getDeKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getSeKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getWeKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	


}

