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
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel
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
		throw new UnsupportedOperationException("Operation not supported");
	}

	/** {@inheritDoc} */
	public double getUC2Kernel(HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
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
	public IMatrix getDKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IVector vDrDx = new IVector(3); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r3 = vDrDx.getVector()[2];

		// computation of the D_kij
		IMatrix statDijk = new IMatrix(6, 3);

		statDijk.getMatrix()[0][0] = c1 * r1 * (3 * r1 * r1 + c2);
		statDijk.getMatrix()[1][0] = c1 * r1 * (3 * r2 * r2 - c2);
		statDijk.getMatrix()[2][0] = c1 * r1 * (3 * r3 * r3 - c2);
		statDijk.getMatrix()[3][0] = c1 * r2 * (3 * r1 * r1 + c2);
		statDijk.getMatrix()[4][0] = c1 * r3 * (3 * r1 * r1 + c2);
		statDijk.getMatrix()[5][0] = 3 * c1 * r1 * r2 * r3;

		statDijk.getMatrix()[0][1] = c1 * r2 * (3 * r1 * r1 - c2);
		statDijk.getMatrix()[1][1] = c1 * r2 * (3 * r2 * r2 + c2);
		statDijk.getMatrix()[2][1] = c1 * r2 * (3 * r3 * r3 - c2);
		statDijk.getMatrix()[3][1] = c1 * r1 * (3 * r2 * r2 + c2);
		statDijk.getMatrix()[4][1] = 3 * c1 * r1 * r2 * r3;
		statDijk.getMatrix()[5][1] = c1 * r3 * (3 * r2 * r2 + c2);

		statDijk.getMatrix()[0][2] = c1 * r3 * (3 * r1 * r1 - c2);
		statDijk.getMatrix()[1][2] = c1 * r3 * (3 * r2 * r2 - c2);
		statDijk.getMatrix()[2][2] = c1 * r3 * (3 * r3 * r3 + c2);
		statDijk.getMatrix()[3][2] = 3 * c1 * r1 * r2 * r3;
		statDijk.getMatrix()[4][2] = c1 * r1 * (3 * r3 * r3 + c2);
		statDijk.getMatrix()[5][2] = c1 * r2 * (3 * r3 * r3 + c2);

		return statDijk;
	}

	/** {@inheritDoc} */		
	public IMatrix getSKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));

		IVector vDrDx = new IVector(3); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = dG / (4.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;
		double c3 = 1.0 - 4.0 * dNu;	
		double co = vDrDx.dot(vNormal);

		double n1 = vNormal.getVector()[0];
		double n2 = vNormal.getVector()[1];
		double n3 = vNormal.getVector()[2];
		
		double c2n1 = c2 * n1;
		double c2n2 = c2 * n2;
		double c2n3 = c2 * n3;
		
		double c3n1 = c3 * n1;
		double c3n2 = c3 * n2;
		double c3n3 = c3 * n3;

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r3 = vDrDx.getVector()[2];
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r3r3 = r3 * r3;

		double r1r2 = r1 * r2;
		double r1r3 = r1 * r3;
		double r2r3 = r2 * r3;
		double r1r2r3 = r1 * r2 * r3;

		// computation of the S_kij
		IMatrix statSijk = new IMatrix(6, 3);

		statSijk.getMatrix()[0][0]	= c1 * (-c3n1 + 6 * dNu * n1 * r1r1 + c2n1 * (2 + 3 * r1r1)  + 3 * co * r1 * (c2 + 2 * dNu - 5 * r1r1));
		statSijk.getMatrix()[1][0]	= c1 * (-c3n1 + 6 * dNu * n2 * r1r2 + 3 * c2n1 * r2r2 + 3 * co * r1 * (c2 - 5 * r2r2));
		statSijk.getMatrix()[2][0]	= c1 * (-c3n1 + 6 * dNu * n3 * r1r3 + 3 * c2n1 * r3r3 + 3 * co * r1 * (c2 - 5 * r3r3));
		statSijk.getMatrix()[3][0]	= c1 * (3 * dNu * (n2 * r1r1 + n1 * r1r2) + c2n2 + 3 * c2n1 * r1r2 + 3 * co * r2 * (dNu - 5 * r1r1));
		statSijk.getMatrix()[4][0]	= c1 * (3 * dNu * (n3 * r1r1 + n1 * r1r3) + c2n3 + 3 * c2n1 * r1r3 + 3 * co * r3 * (dNu - 5 * r1r1));
		statSijk.getMatrix()[5][0]	= c1 * (3 * dNu * (n3 * r1r2 + n2 * r1r3) + 3 * c2n1 * r2r3 - 15 * co * r1r2r3);
		
		statSijk.getMatrix()[0][1]	= c1 * (-c3n2 + 6 * dNu * n1 * r1r2 + 3 * c2n2 * r1r1 + 3 * co * r2 * (c2 - 5 * r1r1));
		statSijk.getMatrix()[1][1]	= c1 * (-c3n2 + 6 * dNu * n2 * r2r2 + c2n2 * (2 + 3 * r2r2) + 3 * co * r2 * (c2 + 2 * dNu - 5 * r2r2));
		statSijk.getMatrix()[2][1]	= c1 * (-c3n2 + 6 * dNu * n3 * r2r3 + 3 * c2n2 * r3r3 + 3 * co * r2 * (c2 - 5 * r3r3));
		statSijk.getMatrix()[3][1]	= c1 * (3 * dNu * (n2 * r1r2 + n1 * r2r2) + c2n1 + 3 * c2n2 * r1r2 + 3 * co * r1 * (dNu - 5 * r2r2));
		statSijk.getMatrix()[4][1]	= c1 * (3 * dNu * (n3 * r1r2 + n1 * r2r3) + 3 * c2n2 * r1r3 - 15 * co * r1r2r3);
		statSijk.getMatrix()[5][1]	= c1 * (3 * dNu * (n3 * r2r2 + n2 * r2r3) + c2n3 + 3 * c2n2 * r2r3 + 3 * co * r3 * (dNu - 5 * r2r2));		
		
		statSijk.getMatrix()[0][2]	= c1 * (-c3n3 + 6 * dNu * n1 * r1r3 + 3 * c2n3 * r1r1 + 3 * co * r3 * (c2 - 5 * r1r1));
		statSijk.getMatrix()[1][2]	= c1 * (-c3n3 + 6 * dNu * n2 * r2r3 + 3 * c2n3 * r2r2 + 3 * co * r3 * (c2 - 5 * r2r2));
		statSijk.getMatrix()[2][2]	= c1 * (-c3n3 + 6 * dNu * n3 * r3r3 + c2n3 * (2 + 3 * r3r3) + 3 * co * r3 * (c2 + 2 * dNu - 5 * r3r3));
		statSijk.getMatrix()[3][2]	= c1 * (3 * dNu * (n2 * r1r3 + n1 * r2r3) + 3 * c2n3 * r1r2 - 15 * co * r1r2r3);
		statSijk.getMatrix()[4][2]	= c1 * (3 * dNu * (n3 * r1r3 + n1 * r3r3) + c2n1 + 3 * c2n3 * r1r3 + 3 * co * r1 * (dNu - 5 * r3r3));		
		statSijk.getMatrix()[5][2]	= c1 * (3 * dNu * (n3 * r2r3 + n2 * r3r3) + c2n2 + 3 * c2n3 * r2r3 + 3 * co * r2 * (dNu - 5 * r3r3));

		return statSijk;
	}

	/** {@inheritDoc} */		
	public IMatrix getWKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IVector vDrDx = new IVector(3); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r3 = vDrDx.getVector()[2];
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r3r3 = r3 * r3;

		// computation of the W_kijl
		IMatrix statWijkl = new IMatrix(6, 6);
		
		statWijkl.getMatrix()[0][0] = c1 * (c2 + 3 * r1r1 * (1 + c2 + 4 * dNu - 5 * r1r1));
		statWijkl.getMatrix()[1][0] = c1 * (c2 * (-1 + 3 * r1r1) + r2r2 * (3 - 15 * r1r1));
		statWijkl.getMatrix()[2][0] = c1 * (c2 * (-1 + 3 * r1r1) + r3r3 * (3 - 15 * r1r1));		
		statWijkl.getMatrix()[3][0] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r1r1);
		statWijkl.getMatrix()[4][0] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r1r1);
		statWijkl.getMatrix()[5][0] = c1 * (3 * r2 * r3 - 15 * r1r1 * r2 * r3);
		
		statWijkl.getMatrix()[0][1] = c1 * (c2 * (-1 + 3 * r2r2) + r1r1 * (3 - 15 * r2r2));
		statWijkl.getMatrix()[1][1] = c1 * (c2 + 3 * r2r2 * (1 + c2 + 4 * dNu - 5 * r2r2));
		statWijkl.getMatrix()[2][1] = c1 * (c2 * (-1 + 3 * r2r2) + r3r3 * (3 - 15 * r2r2));
		statWijkl.getMatrix()[3][1] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r2r2);
		statWijkl.getMatrix()[4][1] = c1 * (3 * r1 * r3 - 15 * r1 * r2r2 * r3);
		statWijkl.getMatrix()[5][1] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r2r2);		
		
		statWijkl.getMatrix()[0][2] = c1 * (c2 * (-1 + 3 * r3r3) + r1r1 * (3 - 15 * r3r3));
		statWijkl.getMatrix()[1][2] = c1 * (c2 * (-1 + 3 * r3r3) + r2r2 * (3 - 15 * r3r3));
		statWijkl.getMatrix()[2][2] = c1 * (c2 + 3 * r3r3 * (1 + c2 + 4 * dNu - 5 * r3r3));		
		statWijkl.getMatrix()[3][2] = c1 * (3 * r1 * r2 - 15 * r1 * r2 * r3r3);
		statWijkl.getMatrix()[4][2] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r3r3);
		statWijkl.getMatrix()[5][2] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r3r3);
		
		statWijkl.getMatrix()[0][3] = c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r1r1);
		statWijkl.getMatrix()[1][3] = c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r2r2);
		statWijkl.getMatrix()[2][3] = c1 * r1 * r2 * (3 * c2 - 15 * r3r3);
		statWijkl.getMatrix()[3][3] = c1 * (c2 + 3 * dNu * (r1r1 + r2r2) - 15 * r1r1 * r2r2);
		statWijkl.getMatrix()[4][3] = c1 * r2 * r3 * (3 * dNu - 15 * r1r1);
		statWijkl.getMatrix()[5][3] = c1 * r1 * r3 * (3 * dNu - 15 * r2r2);
		
		statWijkl.getMatrix()[0][4] = c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r1r1);
		statWijkl.getMatrix()[1][4] = c1 * r1 * r3 * (3 * c2 - 15 * r2r2);
		statWijkl.getMatrix()[2][4] = c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r3r3);		
		statWijkl.getMatrix()[3][4] = c1 * r2 * r3 * (3 * dNu - 15 * r1r1);
		statWijkl.getMatrix()[4][4] = c1 * (c2 + 3 * dNu * (r1r1 + r3r3) - 15 * r1r1 * r3r3);
		statWijkl.getMatrix()[5][4] = c1 * r1 * r2 * (3 * dNu - 15 * r3r3);
		
		statWijkl.getMatrix()[0][5] = c1 * r2 * r3 * (3 * c2 - 15 * r1r1);
		statWijkl.getMatrix()[1][5] = c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r2r2);		
		statWijkl.getMatrix()[2][5] = c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r3r3);
		statWijkl.getMatrix()[3][5] = c1 * r1 * r3 * (3 * dNu - 15 * r2r2);
		statWijkl.getMatrix()[4][5] = c1 * r1 * r2 * (3 * dNu - 15 * r3r3);
		statWijkl.getMatrix()[5][5] = c1 * (c2 + 3 * dNu * (r2r2 + r3r3) - 15 * r2r2 * r3r3);

		return statWijkl;
		
	}

	/** {@inheritDoc} */		
	public IMatrix getNonLinearFreeTermF(HashMap<String, Double> matValues) {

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
	public IMatrix getDeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));

		IVector vDrDx = new IVector(3); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1.0 / (16.0 * Math.PI * (1.0 - dNu) * dG * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r3 = vDrDx.getVector()[2];

		// computation of the D_kij
		IMatrix statDeijk = new IMatrix(6, 3);

		statDeijk.getMatrix()[0][0] = c1 * r1 * (3 * r1 * r1 - 1 + 2 * c2);
		statDeijk.getMatrix()[1][0] = c1 * r1 * (3 * r2 * r2 - 1);
		statDeijk.getMatrix()[2][0] = c1 * r1 * (3 * r3 * r3 - 1);
		statDeijk.getMatrix()[3][0] = c1 * r2 * (3 * r1 * r1 + c2);
		statDeijk.getMatrix()[4][0] = c1 * r3 * (3 * r1 * r1 + c2);
		statDeijk.getMatrix()[5][0] = 3 * c1 * r1 * r2 * r3;

		statDeijk.getMatrix()[0][1] = c1 * r2 * (3 * r1 * r1 - 1);
		statDeijk.getMatrix()[1][1] = c1 * r2 * (3 * r2 * r2 - 1 + 2 * c2);
		statDeijk.getMatrix()[2][1] = c1 * r2 * (3 * r3 * r3 - 1);
		statDeijk.getMatrix()[3][1] = c1 * r1 * (3 * r2 * r2 + c2);
		statDeijk.getMatrix()[4][1] = 3 * c1 * r1 * r2 * r3;
		statDeijk.getMatrix()[5][1] = c1 * r3 * (3 * r2 * r2 + c2);

		statDeijk.getMatrix()[0][2] = c1 * r3 * (3 * r1 * r1 - 1);
		statDeijk.getMatrix()[1][2] = c1 * r3 * (3 * r2 * r2 - 1);
		statDeijk.getMatrix()[2][2] = c1 * r3 * (3 * r3 * r3 - 1 + 2 * c2);
		statDeijk.getMatrix()[3][2] = 3 * c1 * r1 * r2 * r3;
		statDeijk.getMatrix()[4][2] = c1 * r1 * (3 * r3 * r3 + c2);
		statDeijk.getMatrix()[5][2] = c1 * r2 * (3 * r3 * r3 + c2);

		return statDeijk;
	}

	/** {@inheritDoc} */
	public IMatrix getSeKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IVector vDrDx = new IVector(3); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;
		double co = vDrDx.dot(vNormal);

		double n1 = vNormal.getVector()[0];
		double n2 = vNormal.getVector()[1];
		double n3 = vNormal.getVector()[2];

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r3 = vDrDx.getVector()[2];
		
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r3r3 = r3 * r3;

		double r1r2 = r1 * r2;
		double r1r3 = r1 * r3;
		double r2r3 = r2 * r3;
		double r1r2r3 = r1 * r2 * r3;

		// computation of the S_kij
		IMatrix statSekij = new IMatrix(6, 3);

		statSekij.getMatrix()[0][0]	= c1 * (6 * dNu * n1 * r1r1 + c2 * (n1 + 3 * n1 * r1r1) + 3 * co * r1 * (1 + 2 * dNu - 5 * r1r1));
		statSekij.getMatrix()[1][0]	= c1 * (6 * dNu * n2 * r1r2 + c2 * (-n1 + 3 * n1 * r2r2) + 3 * co * r1 * (1 - 5 * r2r2));
		statSekij.getMatrix()[2][0]	= c1 * (6 * dNu * n3 * r1r3 + c2 * (-n1 + 3 * n1 * r3r3) + 3 * co * r1 * (1 - 5 * r3r3));
		statSekij.getMatrix()[3][0]	= c1 * (3 * dNu * (n2 * r1r1 + n1 * r1r2) + c2 * (n2 + 3 * n1 * r1r2) + 3 * co * r2 * (dNu - 5 * r1r1));
		statSekij.getMatrix()[4][0]	= c1 * (3 * dNu * (n3 * r1r1 + n1 * r1r3) + c2 * (n3 + 3 * n1 * r1r3) + 3 * co * r3 * (dNu - 5 * r1r1));		
		statSekij.getMatrix()[5][0]	= c1 * (3 * dNu * (n3 * r1r2 + n2 * r1r3) + 3 * c2 * n1 * r2r3 - 15 * co * r1r2r3);		

		statSekij.getMatrix()[0][1]	= c1 * (6 * dNu * n1 * r1r2 + c2 * (-n2 + 3 * n2 * r1r1) + 3 * co * r2 * (1 - 5 * r1r1));
		statSekij.getMatrix()[1][1]	= c1 * (6 * dNu * n2 * r2r2 + c2 * (n2 + 3 * n2 * r2r2) + 3 * co * r2 * (1 + 2 * dNu - 5 * r2r2));
		statSekij.getMatrix()[2][1]	= c1 * (6 * dNu * n3 * r2r3 + c2 * (-n2 + 3 * n2 * r3r3) + 3 * co * r2 * (1 - 5 * r3r3));
		statSekij.getMatrix()[3][1]	= c1 * (3 * dNu * (n2 * r1r2 + n1 * r2r2) + c2 * (n1 + 3 * n2 * r1r2) + 3 * co * r1 * (dNu - 5 * r2r2));
		statSekij.getMatrix()[4][1]	= c1 * (3 * dNu * (n3 * r1r2 + n1 * r2r3) + 3 * c2 * n2 * r1r3 - 15 * co * r1r2r3);
		statSekij.getMatrix()[5][1]	= c1 * (3 * dNu * (n3 * r2r2 + n2 * r2r3) + c2 * (n3 + 3 * n2 * r2r3) + 3 * co * r3 * (dNu - 5 * r2r2));

		statSekij.getMatrix()[0][2]	= c1 * (6 * dNu * n1 * r1r3 + c2 * (-n3 + 3 * n3 * r1r1) + 3 * co * r3 * (1 - 5 * r1r1));
		statSekij.getMatrix()[1][2]	= c1 * (6 * dNu * n2 * r2r3 + c2 * (-n3 + 3 * n3 * r2r2) + 3 * co * r3 * (1 - 5 * r2r2));
		statSekij.getMatrix()[2][2]	= c1 * (6 * dNu * n3 * r3r3 + c2 * (n3 + 3 * n3 * r3r3) + 3 * co * r3 * (1 + 2 * dNu - 5 * r3r3));
		statSekij.getMatrix()[3][2]	= c1 * (3 * dNu * (n2 * r1r3 + n1 * r2r3) + 3 * c2 * n3 * r1r2 - 15 * co * r1r2r3);
		statSekij.getMatrix()[4][2]	= c1 * (3 * dNu * (n3 * r1r3 + n1 * r3r3) + c2 * (n1 + 3 * n3 * r1r3) + 3 * co * r1 * (dNu - 5 * r3r3));
		statSekij.getMatrix()[5][2]	= c1 * (3 * dNu * (n3 * r2r3 + n2 * r3r3) + c2 * (n2 + 3 * n3 * r2r3) + 3 * co * r2 * (dNu - 5 * r3r3));		

		return statSekij;
	}

	/** {@inheritDoc} */
	public IMatrix getWeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));

		IVector vDrDx = new IVector(3); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1.0 / (16.0 * Math.PI * dG * (1.0 - dNu) * dR * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r3 = vDrDx.getVector()[2];
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r3r3 = r3 * r3;

		// computation of the W_kijl
		IMatrix statWeijkl = new IMatrix(6, 6);

		statWeijkl.getMatrix()[0][0] = c1 * (-1 + 2 * c2 + r1r1 * (6 + 12 * dNu - 15 * r1r1));
		statWeijkl.getMatrix()[1][0] = c1 * (-1 - 15 * r1r1 * r2r2 + 3 * (r1r1 + r2r2));
		statWeijkl.getMatrix()[2][0] = c1 * (-1 - 15 * r1r1 * r3r3 + 3 * (r1r1 + r3r3));
		statWeijkl.getMatrix()[3][0] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r1r1);
		statWeijkl.getMatrix()[4][0] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r1r1);
		statWeijkl.getMatrix()[5][0] = c1 * r2 * r3 * (3 - 15 * r1r1);

		statWeijkl.getMatrix()[0][1] = statWeijkl.getElement(1, 0);
		statWeijkl.getMatrix()[1][1] = c1 * (-1 + 2 * c2 + r2r2 * (6 + 12 * dNu - 15 * r2r2));	
		statWeijkl.getMatrix()[2][1] = c1 * (-1 - 15 * r2r2 * r3r3 + 3 * (r2r2 + r3r3));		
		statWeijkl.getMatrix()[3][1] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r2r2);
		statWeijkl.getMatrix()[4][1] = c1 * r1 * r3 * (3 - 15 * r2r2);
		statWeijkl.getMatrix()[5][1] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r2r2);		

		statWeijkl.getMatrix()[0][2] = statWeijkl.getElement(2, 0);
		statWeijkl.getMatrix()[1][2] = statWeijkl.getElement(2, 1);
		statWeijkl.getMatrix()[2][2] = c1 * (-1 + 2 * c2 + r3r3 * (6 + 12 * dNu - 15 * r3r3));		
		statWeijkl.getMatrix()[3][2] = c1 * r1 * r2 * (3 - 15 * r3r3);
		statWeijkl.getMatrix()[4][2] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r3r3);
		statWeijkl.getMatrix()[5][2] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r3r3);

		statWeijkl.getMatrix()[0][3] = statWeijkl.getElement(3, 0);
		statWeijkl.getMatrix()[1][3] = statWeijkl.getElement(3, 1);
		statWeijkl.getMatrix()[2][3] = statWeijkl.getElement(3, 2);
		statWeijkl.getMatrix()[3][3] = c1 * (c2 - 15 * r1r1 * r2r2 + 3 * dNu * (r1r1 + r2r2));
		statWeijkl.getMatrix()[4][3] = c1 * r2 * r3 * (3 * dNu - 15 * r1r1);
		statWeijkl.getMatrix()[5][3] = c1 * r1 * r3 * (3 * dNu - 15 * r2r2);

		statWeijkl.getMatrix()[0][4] = statWeijkl.getElement(4, 0);
		statWeijkl.getMatrix()[1][4] = statWeijkl.getElement(4, 1);
		statWeijkl.getMatrix()[2][4] = statWeijkl.getElement(4, 2);
		statWeijkl.getMatrix()[3][4] = statWeijkl.getElement(4, 3);
		statWeijkl.getMatrix()[4][4] = c1 * (c2 - 15 * r1r1 * r3r3 + 3 * dNu * (r1r1 + r3r3));
		statWeijkl.getMatrix()[5][4] = c1 * r1 * r2 * (3 * dNu - 15 * r3r3);

		statWeijkl.getMatrix()[0][5] = statWeijkl.getElement(5, 0);
		statWeijkl.getMatrix()[1][5] = statWeijkl.getElement(5, 1);
		statWeijkl.getMatrix()[2][5] = statWeijkl.getElement(5, 2);
		statWeijkl.getMatrix()[3][5] = statWeijkl.getElement(5, 3);
		statWeijkl.getMatrix()[4][5] = statWeijkl.getElement(5, 4);
		statWeijkl.getMatrix()[5][5] = c1 * (c2 - 15 * r2r2 * r3r3 + 3 * dNu * (r2r2 + r3r3));

		return statWeijkl;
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

}

