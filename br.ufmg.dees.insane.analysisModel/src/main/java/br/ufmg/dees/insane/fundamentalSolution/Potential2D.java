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
 * A class containing the set of Potential's 2D Fundamental Solutions.
 * @author Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro
 * @since July 2011
 */

public class Potential2D implements FundamentalSolution {


	/** 
	 * Returns the PHI Kernel of the Potential Boundary Integral Equation).
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param matValues A map containing the material properties values
	 * @return The unit matrix representing PHI.
	 */

	public IMatrix getUKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

		double dc = matValues.get("CONDUCTIVITY");
		double dR = nodeP.distance(nodeQ); // Radius dR

		// Computation of the statU
		IMatrix statU = new IMatrix(1, 1);
		statU.setElement(0, 0, -Math.log(dR) / (2.0 * Math.PI * dc));

		return statU;	

	}

	/** {@inheritDoc} */	
	public double getUC1Kernel(HashMap<String, Double> matValues) {
		return 1;
	}

	/** {@inheritDoc} */
	public double getUC2Kernel(HashMap<String, Double> matValues) {
		double dc = matValues.get("CONDUCTIVITY");
		return 1 / (2 * Math.PI * dc);
	}

	/** 
	 * Returns the Q Kernel of the Potential Boundary Integral Equation).
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values
	 * @return The unit matrix representing Q.
	 */

	public IMatrix getTKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		IVector vDrDx = new  IVector(2);  // rDirectionCos vDrDx
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx); // Radius dR

		// Prepare necessary constants
		double aux1 = 2.0 * Math.PI * dR;		// auxiliary constant
		double aux2 = vNormal.dot(vDrDx);		// dot product of outward normal and distance vector

		// Computation of the statT
		IMatrix statT = new IMatrix(1, 1);
		statT.setElement(0, 0, -aux2 / aux1);

		return statT;

	}

	/** {@inheritDoc} */	
	public IMatrix getDKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getSKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getEKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getWKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermFs(HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getDeKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getSeKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getWeKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermFe(HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return new IMatrix(1, 1);
	}

}