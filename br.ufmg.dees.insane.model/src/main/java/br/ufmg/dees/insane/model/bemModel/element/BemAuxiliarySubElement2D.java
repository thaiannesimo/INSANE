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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a bidimensional triangular parametric BEM SubCell.
 * @author Filipe Emanuel, Tatiana Ribeiro
 * @since October 2011
 */

public class BemAuxiliarySubElement2D extends BemAuxiliarySubElement  {

	/** Constructor.
	 * @param vSubCellNodes An array of Integers[] with the subcell's nodes information.
	 * */
	public BemAuxiliarySubElement2D(ArrayList<int[]> vSubCellNodes) {
		
		int nNodes = this.getNumberOfSubCellNodes();
		int nDim = this.getSpaceDimension();
		
		this.setvSubCellNodesNumbers(new ArrayList<Integer>(nNodes));
		this.setSubCellNodesCoords(new ArrayList<Integer[]>(nNodes));

		for (int j = 0; j < nNodes; j++) {
			
			int number = vSubCellNodes.get(j)[0];
			this.getvSubCellNodesNumbers().add(j, number);
			
			Integer[] coords = new Integer[nDim];
			for (int i = 0; i < nDim; i++) {
				coords[i] = vSubCellNodes.get(j)[1 + i];				
			}
			
			this.getSubCellNodesCoords().add(j, coords);
			
		}
	}


	/** {@inheritDoc} */
	public IVector getMappingFunctionValues(double [] rIntrCoords) {

		IVector vMappingFunctionValues = new IVector(3);		

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];

		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		vMappingFunctionValues.setElement(0, 0.25 * dPxs * dMet);
		vMappingFunctionValues.setElement(1, 0.25 * dPet * dPxs);
		vMappingFunctionValues.setElement(2, 0.50 * dMxs);

		return vMappingFunctionValues;

	}

	/** {@inheritDoc} */
	public IMatrix getMappingFunctionDeriv(double [] rIntrCoords) {

		IMatrix mMappingFunctionDeriv = new IMatrix(3, 2);
		mMappingFunctionDeriv.setZero();

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];

		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;

		mMappingFunctionDeriv.setElement(0, 0, 0.25 * dMet);
		mMappingFunctionDeriv.setElement(1, 0, 0.25 * dPet); 
		mMappingFunctionDeriv.setElement(2, 0, -0.5);

		mMappingFunctionDeriv.setElement(0, 1, -0.25 * dPxs);
		mMappingFunctionDeriv.setElement(1, 1, 0.25 * dPxs);
		mMappingFunctionDeriv.setElement(2, 1, 0.0);

		return mMappingFunctionDeriv;

	}

	/** {@inheritDoc} */
	public double getJacobian(double [] rIntrCoords) {

		IMatrix mTangentVectors = new IMatrix(getSpaceDimension(), 2);
		mTangentVectors.setZero();

		mTangentVectors = this.getTangentVectors(rIntrCoords);
		
		//Cross 2D
		double jac = mTangentVectors.getElement(0, 0) * mTangentVectors.getElement(1, 1) - mTangentVectors.getElement(0, 1) * mTangentVectors.getElement(1, 0);

		return jac;

	}

	/** {@inheritDoc} */
	public int getSpaceDimension() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getIntrinsicDimension() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getNumberOfSubCellNodes() {
		return 3;
	}



}
