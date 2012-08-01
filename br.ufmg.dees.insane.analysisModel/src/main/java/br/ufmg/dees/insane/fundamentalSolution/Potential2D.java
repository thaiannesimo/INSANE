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

	/** {@inheritDoc} */
	public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues) {

		IVector vDrDx = new  IVector(2);
		double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

		switch (key) {

		case FundamentalSolution.U:		
			double dc = matValues.get("CONDUCTIVITY");

			// Computation of the statU
			IMatrix statU = new IMatrix(1, 1);
			statU.setElement(0, 0, -Math.log(dR) / (2.0 * Math.PI * dc));

			return statU;	

		case FundamentalSolution.T:

			// Prepare necessary constants
			double aux1 = 2.0 * Math.PI * dR;		// auxiliary constant
			double aux2 = vNormal.dot(vDrDx);		// dot product of outward normal and distance vector

			// Computation of the statT
			IMatrix statT = new IMatrix(1, 1);
			statT.setElement(0, 0, -aux2 / aux1);

			return statT;

		default:
			throw new UnsupportedOperationException("Operation not supported");
		}

	}
	
	/** {@inheritDoc} */
	public double getKernelConstantFor1DWeaklyIntegration(int key, HashMap<String, Double> matValues) {
		
		double dc = matValues.get("CONDUCTIVITY");

		switch (key) {

		case FundamentalSolution.U + 101:	
			return 1;

		case FundamentalSolution.U + 102:			
			return 1 / (2 * Math.PI * dc);

		default:
			throw new UnsupportedOperationException("Operation not supported");
		}

	}
	
	/** {@inheritDoc} */
	public IMatrix getKernelPartFor1DWeaklyIntegration(int key,	HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public IMatrix getFreeTerm(int key, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** {@inheritDoc} */
	public IMatrix getKernelSize(int key) {
		
		IMatrix kernel = new IMatrix(0, 0);

		switch (key) {

		case FundamentalSolution.U:			
			kernel.setSize(1, 1);
			break;

		case FundamentalSolution.T:		
			kernel.setSize(1, 1);
			break;
			
		default:
			throw new UnsupportedOperationException("Operation not supported");	
		}
		
		kernel.setZero();		
		return kernel;

	}

	/** {@inheritDoc} */
	public IMatrix getRKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getVeKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermHe(HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getVKernel(IPoint3d nodeP, IPoint3d nodeQ,
			HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public IMatrix getNonLinearFreeTermH(HashMap<String, Double> matValues) {
		// TODO Auto-generated method stub
		return null;
	}

}