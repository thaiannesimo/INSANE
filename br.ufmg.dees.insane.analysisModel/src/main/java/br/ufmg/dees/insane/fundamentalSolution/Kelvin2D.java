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
 * A class containing the set of Kelvin's 2D Fundamental Solutions and methods to access them.
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro 
 * @since May 2011
 */

public class Kelvin2D implements Elasticity {

	/** {@inheritDoc} */
	public IMatrix getUKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");

		IMatrix statUij = new IMatrix(2, 2);
		IVector vDrDx = new  IVector(2);  // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx); // Radius dR

		// Prepare necessary constants

		double dG	= dE / (2.0 * (1.0 + dNu));						// shear modulus
		double c1	= 3.0 - 4.0 * dNu;								// auxiliary constant
		double c2	= 1.0 / (8.0 * Math.PI * dG * (1.0 - dNu));		// another auxiliary constant
		double clog	= -c1 * Math.log(dR);							// (1/r)-part

		// Computation of the statUij

		statUij.setElement(0, 0, c2 * (clog + vDrDx.getVector()[0] * vDrDx.getVector()[0]));
		statUij.setElement(0, 1, c2 * vDrDx.getVector()[0] * vDrDx.getVector()[1]);
		statUij.setElement(1, 0, statUij.getMatrix()[0][1]);
		statUij.setElement(1, 1, c2 * (clog + vDrDx.getVector()[1] * vDrDx.getVector()[1]));

		return statUij;

	}

	/** {@inheritDoc} */	
	public double getUC1Kernel(HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");
		return (3.0 - 4.0 * dNu);

	}

	/** {@inheritDoc} */
	public double getUC2Kernel(HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG	= dE / (2.0 * (1.0 + dNu));	// shear modulus
		return 1.0 / (8.0 * Math.PI * dG * (1.0 - dNu));

	}

	/** {@inheritDoc} */
	public IMatrix getTKernel(IPoint3d nodeP, IPoint3d nodeQ,
			IVector vNormal, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IMatrix statTij = new IMatrix(2, 2);		
		IVector vDrDx = new  IVector(2);  // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx); // Radius dR

		// Prepare necessary constants

		double c2	= 1.0 / (4.0 * Math.PI * (1.0 - dNu));		// auxiliary constant
		double c3	= 1.0 - 2.0 * dNu;							// auxiliary constant
		double costh = vDrDx.dot(vNormal);						// cosine(theta)
		double conr	= c2 / dR;									// (1/r)-part

		// Computation of the statTij

		statTij.setElement(0, 0, -conr * (c3 + 2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[0]) * costh);
		statTij.setElement(0, 1, -conr * (2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1] * costh	- c3 * (vNormal.getVector()[1] * vDrDx.getVector()[0] - vNormal.getVector()[0] * vDrDx.getVector()[1])));
		statTij.setElement(1, 0, -conr * (2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1] * costh	- c3 * (vNormal.getVector()[0] * vDrDx.getVector()[1] - vNormal.getVector()[1] * vDrDx.getVector()[0])));
		statTij.setElement(1, 1, -conr * (c3 + 2.0 * vDrDx.getVector()[1] * vDrDx.getVector()[1]) * costh);

		return statTij;

	}

	/** {@inheritDoc} */	
	public IMatrix getEKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");

		IMatrix statEijk = new IMatrix(2, 3);
		IVector vDrDx = new IVector(2);   // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants
		double dG	= dE / (2.0 * (1.0 + dNu));								// shear modulus
		double c1	= 1.0 - 2.0 * dNu;					            		// auxiliary constant
		double c	= -1.0 / (8.0 * Math.PI * (1.0 - dNu) * dG * dR);		// another auxiliary constant

		// computation of the E_kij
		statEijk.getMatrix()[0][0]	= c * (c1 * 2 * vDrDx.getVector()[0] - vDrDx.getVector()[0] + 2 * Math.pow(vDrDx.getVector()[0], 3));
		statEijk.getMatrix()[0][1]	= c * (-vDrDx.getVector()[0] + 2 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0]);
		statEijk.getMatrix()[0][2]	= c * (c1 * vDrDx.getVector()[1] + 2 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1]);
		statEijk.getMatrix()[1][0]	= c * (-vDrDx.getVector()[1] + 2 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1]);
		statEijk.getMatrix()[1][1]	= c * (c1 * 2 * vDrDx.getVector()[1] - vDrDx.getVector()[1] + 2 * Math.pow(vDrDx.getVector()[1], 3));
		statEijk.getMatrix()[1][2]	= c * (c1 * vDrDx.getVector()[0] + 2 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0]);

		return statEijk;
	}

	/** {@inheritDoc} */
	public IMatrix getDKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IMatrix statDijk = new IMatrix(3, 2);
		IVector vDrDx = new IVector(2);  // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants
		double c1	= 1.0 - 2.0 * dNu;					            // auxiliary constant
		double c	= 1.0 / (4.0 * Math.PI * (1.0 - dNu) * dR);		// another auxiliary constant

		// computation of the D_kij
		statDijk.getMatrix()[0][0]	 = c * (c1 * vDrDx.getVector()[0] + 2 * Math.pow((vDrDx.getVector()[0]), 3));
		statDijk.getMatrix()[0][1]	 = c * (-c1 * vDrDx.getVector()[1]  + 2 * Math.pow((vDrDx.getVector()[0]), 2) * vDrDx.getVector()[1]);
		statDijk.getMatrix()[1][0]	 = c * (-c1 * vDrDx.getVector()[0]  + 2 * Math.pow((vDrDx.getVector()[1]), 2) * vDrDx.getVector()[0]);
		statDijk.getMatrix()[1][1]	 = c * (c1 * vDrDx.getVector()[1]  + 2 * Math.pow((vDrDx.getVector()[1]), 3));
		statDijk.getMatrix()[2][0]	 = c * (c1 * vDrDx.getVector()[1]  + 2 * Math.pow((vDrDx.getVector()[0]), 2) * vDrDx.getVector()[1]);
		statDijk.getMatrix()[2][1]	 = c * (c1 * vDrDx.getVector()[0]  + 2 * Math.pow((vDrDx.getVector()[1]), 2) * vDrDx.getVector()[0]);

		return statDijk;
	}

	/** {@inheritDoc} */
	public IMatrix getSKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");

		IMatrix statSkij = new IMatrix(3, 2);
		IVector vDrDx = new IVector(2);   // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants
		double dG	= dE / (2.0 * (1.0 + dNu));									// shear modulus
		double c2	= dG / (2.0 * Math.PI * (1.0 - dNu) * Math.pow((dR), 2));	// auxiliary constant
		double c3	= 1.0 - 2.0 * dNu;					    				    // auxiliary constant
		double c4 = 1.0 - 4.0 * dNu;											// auxiliary constant
		double costh = vDrDx.dot(vNormal);								        // cos(theta)

		// computation of the S_kij
		statSkij.getMatrix()[0][0]	= c2 * (2 * costh * (c3 * vDrDx.getVector()[0] + dNu * 2 * vDrDx.getVector()[0] - 4 * Math.pow(vDrDx.getVector()[0], 3))
				+ 4 * dNu * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[0], 2) + c3 * (2 * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[0], 2) + 2 * vNormal.getVector()[0])
				- c4 * vNormal.getVector()[0]);
		statSkij.getMatrix()[0][1]	= c2 * (2 * costh * (c3 * vDrDx.getVector()[1] - 4 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1])
				+ 4 * dNu * vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + c3 * 2 * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[0], 2)
				- c4 * vNormal.getVector()[1]);
		statSkij.getMatrix()[1][0]	= c2 * (2 * costh * (c3 * vDrDx.getVector()[0] - 4 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0])
				+ 4 * dNu * vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + c3 * 2 * vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[1], 2)
				- c4 * vNormal.getVector()[0]);
		statSkij.getMatrix()[1][1]	= c2 * (2 * costh * (c3 * vDrDx.getVector()[1] + dNu * 2 * vDrDx.getVector()[1] - 4 * Math.pow(vDrDx.getVector()[1], 3))
				+ 4 * dNu * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[1], 2) + c3 * (2 * vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[1], 2) + 2 * vNormal.getVector()[1])
				- c4 * vNormal.getVector()[1]);
		statSkij.getMatrix()[2][0]	= c2 * (2 * costh * (dNu * vDrDx.getVector()[1] - 4 * Math.pow(vDrDx.getVector()[0], 2) * vDrDx.getVector()[1])
				+ 2 * dNu * (vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + vNormal.getVector()[1] * Math.pow(vDrDx.getVector()[0], 2))
				+ c3 * (2 * vNormal.getVector()[0] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + vNormal.getVector()[1]));
		statSkij.getMatrix()[2][1]	= c2 * (2 * costh * (dNu * vDrDx.getVector()[0] - 4 * Math.pow(vDrDx.getVector()[1], 2) * vDrDx.getVector()[0])
				+ 2 * dNu * (vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + vNormal.getVector()[0] * Math.pow(vDrDx.getVector()[1], 2))
				+ c3 * (2 * vNormal.getVector()[1] * vDrDx.getVector()[0] * vDrDx.getVector()[1] + vNormal.getVector()[0]));

		return statSkij;
	}

	/** {@inheritDoc} */
	public IMatrix getWKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");	

		IMatrix statWijkl = new IMatrix(3, 3);
		IVector vDrDx = new IVector(2);   // rDirectionCos vDrDx

		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// prepare necessary constants
		double c1	= 1.0 - 2.0 * dNu;					     	       // auxiliary constant
		double c	= 1.0 / (4.0 * Math.PI * (1.0 - dNu) * Math.pow(dR, 2));		// another auxiliary constant

		// computation of the W_ijkl
		statWijkl.getMatrix()[0][0]	= c * (c1 * (1.0 + 2.0 * Math.pow(vDrDx.getVector()[0], 2)) + 8.0 * dNu * Math.pow(vDrDx.getVector()[0], 2) 
				+ 2.0 * Math.pow(vDrDx.getVector()[0], 2) - 8.0 * Math.pow(vDrDx.getVector()[0], 4));
		statWijkl.getMatrix()[0][1]	= c * (c1 * (-1.0 + 2.0 * Math.pow(vDrDx.getVector()[1], 2)) + 2.0 * Math.pow(vDrDx.getVector()[0], 2) 
				- 8.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[1], 2));
		statWijkl.getMatrix()[0][2]	= c * (c1 * 2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1] + 4.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1] 
				- 8.0 * Math.pow(vDrDx.getVector()[0], 3) * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[1][0]	= c * (c1 * (-1.0 + 2.0 * Math.pow(vDrDx.getVector()[0], 2)) + 2.0 * Math.pow(vDrDx.getVector()[1], 2) 
				- 8.0 * Math.pow(vDrDx.getVector()[0], 2) * Math.pow(vDrDx.getVector()[1], 2));
		statWijkl.getMatrix()[1][1]	= c * (c1 * (1.0 + 2.0 * Math.pow(vDrDx.getVector()[1], 2)) + 8.0 * dNu * Math.pow(vDrDx.getVector()[1], 2) 
				+ 2.0 * Math.pow(vDrDx.getVector()[1], 2) - 8.0 * Math.pow(vDrDx.getVector()[1], 4));
		statWijkl.getMatrix()[1][2]	= c * (c1 * 2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1] + 4.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1]
				- 8.0 * Math.pow(vDrDx.getVector()[1], 3) * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[2][0]	= c * (4.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1] + 2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]
				- 8.0 * Math.pow(vDrDx.getVector()[0], 3) * vDrDx.getVector()[1]);
		statWijkl.getMatrix()[2][1]	= c * (4.0 * dNu * vDrDx.getVector()[0] * vDrDx.getVector()[1] + 2.0 * vDrDx.getVector()[0] * vDrDx.getVector()[1]
				- 8.0 * Math.pow(vDrDx.getVector()[1], 3) * vDrDx.getVector()[0]);
		statWijkl.getMatrix()[2][2]	= c * (c1 + 2.0 * dNu * (Math.pow(vDrDx.getVector()[0], 2) + Math.pow(vDrDx.getVector()[1], 2)) 
				- 8.0 * Math.pow(vDrDx.getVector()[1], 2) * Math.pow(vDrDx.getVector()[0], 2));

		return statWijkl;
	}

	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermF(HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");

		IMatrix statFijkl = new IMatrix(3, 3);

		// prepare necessary constant
		double c	= -1.0 / (8.0 * (1.0 - dNu));		// auxiliary constant

		// computation of the F_ijkl
		statFijkl.getMatrix()[0][0]  = c * (3.0 - 4.0 * dNu);
		statFijkl.getMatrix()[0][1]  = c * (1.0 - 4.0 * dNu);
		statFijkl.getMatrix()[0][2]  = 0;	
		statFijkl.getMatrix()[1][0]  = statFijkl.getMatrix()[0][1];
		statFijkl.getMatrix()[1][1]  = statFijkl.getMatrix()[0][0];
		statFijkl.getMatrix()[1][2]  = 0;	
		statFijkl.getMatrix()[2][0]  = 0;	
		statFijkl.getMatrix()[2][1]  = 0;
		statFijkl.getMatrix()[2][2]  = c;

		return statFijkl;
	}

	/** {@inheritDoc} */
	public IMatrix getDeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));
		
		IVector vDrDx = new IVector(2); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dG * dR);
		double c2 = 1.0 - 2.0 * dNu;		

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r1r1r1 = r1r1 * r1;
		double r2r2r2 = r2r2 * r2;

		double c2r1 = c2 * r1;
		double c2r2 = c2 * r2;

		// computation of the D_kij
		IMatrix statDeijk = new IMatrix(3, 2);
		
		statDeijk.getMatrix()[0][0]	 = c1 * (-r1 + 2 * c2r1 + 2 * r1r1r1);
		statDeijk.getMatrix()[0][1]	 = c1 * (-r2  + 2 * r1r1 * r2);
		statDeijk.getMatrix()[1][0]	 = c1 * (-r1  + 2 * r1 * r2r2);
		statDeijk.getMatrix()[1][1]	 = c1 * (-r2 + 2 * c2r2  + 2 * r2r2r2);
		statDeijk.getMatrix()[2][0]	 = c1 * (c2r2  + 2 * r1r1 * r2);
		statDeijk.getMatrix()[2][1]	 = c1 * (c2r1  + 2 * r1 * r2r2);

		return statDeijk;
	}

	/** {@inheritDoc} */
	public IMatrix getSeKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,	HashMap<String, Double> matValues) {

		double dNu = matValues.get("POISSON");
		
		IVector vDrDx = new IVector(2); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1 / (4.0 * Math.PI * (1.0 - dNu) * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;
		double co = 2 * vDrDx.dot(vNormal);

		double n1 = vNormal.getVector()[0];
		double n2 = vNormal.getVector()[1];

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r1r1r1 = r1r1 * r1;
		double r2r2r2 = r2r2 * r2;
		double r1r2 = r1 * r2;

		// computation of the S_kij
		IMatrix statSekij = new IMatrix(3, 2);
		
		statSekij.getMatrix()[0][0]	= c1 * (co * ((2 * dNu + 1) * r1 - 4 * r1r1r1) + c2 * (n1 + 2 * r1r1 * n1) + 4 * dNu * (r1r1 * n1));
		statSekij.getMatrix()[0][1]	= c1 * (co * (r2 - 4 * r1r1 * r2) + c2 * (-n2 + 2 * r1r1 * n2) + 4 * dNu * (r1r2 * n1));
		statSekij.getMatrix()[1][0]	= c1 * (co * (r1 - 4 * r2r2 * r1) + c2 * (-n1 + 2 * r2r2 * n1) + 4 * dNu * (r1r2 * n2));
		statSekij.getMatrix()[1][1]	= c1 * (co * ((2 * dNu + 1) * r2 - 4 * r2r2r2) + c2 * (n2 + 2 * r2r2 * n2) + 4 * dNu * (r2r2 * n2));
		statSekij.getMatrix()[2][0]	= c1 * (co * (dNu * r2 - 4 * r1r1 * r2) + c2 * (n2 + 2 * r1r2 * n1) + 2 * dNu * (r1r1 * n2 + r1r2 * n1));
		statSekij.getMatrix()[2][1]	= c1 * (co * (dNu * r1 - 4 * r2r2 * r1) + c2 * (n1 + 2 * r1r2 * n2) + 2 * dNu * (r2r2 * n1 + r1r2 * n2));

		return statSekij;
	}

	/** {@inheritDoc} */
	public IMatrix getWeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));
		
		IVector vDrDx = new IVector(2); // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		// auxiliary constants
		double c1 = 1.0 / (8.0 * Math.PI * dG * (1.0 - dNu) * dR * dR);
		double c2 = 1.0 - 2.0 * dNu;

		double r1 = vDrDx.getVector()[0];
		double r2 = vDrDx.getVector()[1];
		double r1r1 = r1 * r1;
		double r2r2 = r2 * r2;
		double r1r1r1 = r1r1 * r1;
		double r2r2r2 = r2r2 * r2;
		double r1r1r1r1 = r1r1r1 * r1;
		double r2r2r2r2 = r2r2r2 * r2;

		// computation of the W_kijl
		IMatrix statWeijkl = new IMatrix(3, 3);
		
		statWeijkl.getMatrix()[0][0]	 = c1 * (-1 + 2 * c2 + 4 * r1r1 + 8 * dNu * r1r1 - 8 * r1r1r1r1);
		statWeijkl.getMatrix()[0][1]	 = c1 * (-1 - 8 * r1r1 * r2r2 + 2 * (r1r1 + r2r2));
		statWeijkl.getMatrix()[0][2]	 = c1 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1r1r1 * r2);	
		statWeijkl.getMatrix()[1][0]	 = c1 * (-1 - 8 * r1r1 * r2r2 + 2 * (r1r1 + r2r2));
		statWeijkl.getMatrix()[1][1]	 = c1 * (-1 + 2 * c2 + 4 * r2r2 + 8 * dNu * r2r2 - 8 * r2r2r2r2);
		statWeijkl.getMatrix()[1][2]	 = c1 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1 * r2r2r2);		
		statWeijkl.getMatrix()[2][0]	 = c1 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1r1r1 * r2);
		statWeijkl.getMatrix()[2][1]	 = c1 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1 * r2r2r2);
		statWeijkl.getMatrix()[2][2]	 = c1 * (c2 - 8 * r1r1 * r2r2 + 2 * dNu * (r1r1 + r2r2));

		return statWeijkl;
	}

	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermFe(HashMap<String, Double> matValues) {
		
		// in need to re-check equation!

		double dE = matValues.get("ELASTICITY");
		double dNu = matValues.get("POISSON");
		double dG = dE / (2.0 * (1.0 + dNu));

		// auxiliary constants
		double c1 = -1.0 / (16.0 * (1.0 - dNu) * dG);
		double c2 = 3.0 - 4.0 * dNu;

		// computation of the F_ijkl
		IMatrix statFeijkl = new IMatrix(3, 3);
		
		statFeijkl.getMatrix()[0][0]  = c1 * (1 - 2 * c2);
		statFeijkl.getMatrix()[0][1]  = -c1 * c2;
		statFeijkl.getMatrix()[0][2]  = 0;	
		statFeijkl.getMatrix()[1][0]  = -c1 * c2;
		statFeijkl.getMatrix()[1][1]  = c1 * (1 - 2 * c2);
		statFeijkl.getMatrix()[1][2]  = 0;	
		statFeijkl.getMatrix()[2][0]  = 0;	
		statFeijkl.getMatrix()[2][1]  = 0;
		statFeijkl.getMatrix()[2][2]  = -c1 * c2;

		return statFeijkl;
	}

}