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
 * @since April 2012
 */

public class BemAuxiliarySubElement3D extends BemAuxiliarySubElement  {

	/** Constructor.
	 * @param vSubCellNodes An array of Integers[] with the subcell's nodes information.
	 * */
	public BemAuxiliarySubElement3D(ArrayList<int[]> vSubCellNodes) {
		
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

		IVector vMappingFunctionValues = new IVector(5);		

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];
		double dZet = rIntrCoords[2];

		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPze = 1. + dZet;
		double dMze = 1. - dZet;

		vMappingFunctionValues.setElement(0, 0.125 * dPxs * dPet * dPze);
		vMappingFunctionValues.setElement(1, 0.125 * dPxs * dMet * dPze);
		vMappingFunctionValues.setElement(2, 0.125 * dPxs * dMet * dMze);
		vMappingFunctionValues.setElement(3, 0.125 * dPxs * dPet * dMze);
		vMappingFunctionValues.setElement(4, 0.125 * dMxs);

		return vMappingFunctionValues;

	}

	/** {@inheritDoc} */
	public IMatrix getMappingFunctionDeriv(double [] rIntrCoords) {

		IMatrix mMappingFunctionDeriv = new IMatrix(5, 3);
		mMappingFunctionDeriv.setZero();

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];
		double dZet = rIntrCoords[2];

		double dPxs = 1. + dXsi;
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPze = 1. + dZet;
		double dMze = 1. - dZet;

		mMappingFunctionDeriv.setElement(0, 0,  0.125 * dPet * dPze);
		mMappingFunctionDeriv.setElement(1, 0,  0.125 * dMet * dPze);
		mMappingFunctionDeriv.setElement(2, 0,  0.125 * dMet * dMze);
		mMappingFunctionDeriv.setElement(3, 0,  0.125 * dPet * dMze); 
		mMappingFunctionDeriv.setElement(4, 0, -0.125);

		mMappingFunctionDeriv.setElement(0, 1,  0.125 * dPxs * dPze);
		mMappingFunctionDeriv.setElement(1, 1, -0.125 * dPxs * dPze);
		mMappingFunctionDeriv.setElement(2, 1, -0.125 * dPxs * dMze);
		mMappingFunctionDeriv.setElement(3, 1,  0.125 * dPxs * dMze); 
		mMappingFunctionDeriv.setElement(4, 1,  0.0);
		
		mMappingFunctionDeriv.setElement(0, 2,  0.125 * dPxs * dPet);
		mMappingFunctionDeriv.setElement(1, 2,  0.125 * dPxs * dMet);
		mMappingFunctionDeriv.setElement(2, 2, -0.125 * dPxs * dMet);
		mMappingFunctionDeriv.setElement(3, 2, -0.125 * dPxs * dPet); 
		mMappingFunctionDeriv.setElement(4, 2,  0.0);

		return mMappingFunctionDeriv;

	}

	/** {@inheritDoc} */
	public double getJacobian(double [] rIntrCoords) {

		IMatrix mTangentVectors = new IMatrix(getSpaceDimension(), 2);
		mTangentVectors.setZero();

		mTangentVectors = this.getTangentVectors(rIntrCoords);
		
		double jac = mTangentVectors.determinantLU();
		
		return jac;

	}

	/** {@inheritDoc} */
	public int getSpaceDimension() {
		return 3;
	}

	/** {@inheritDoc} */
	public int getIntrinsicDimension() {
		return 3;
	}

	/** {@inheritDoc} */
	public int getNumberOfSubCellNodes() {
		return 5;
	}



}
