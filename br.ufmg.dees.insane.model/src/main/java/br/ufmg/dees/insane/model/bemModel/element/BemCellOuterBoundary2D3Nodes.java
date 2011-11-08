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
 * An abstract class representing a 4 nodes 2D cell's outer boundary with 2 nodes, for strong singularity integration technique.
 * @author Filipe Emanuel, Tatiana Ribeiro
 * @since October 2011
 */

public class BemCellOuterBoundary2D3Nodes extends BemCellOuterBoundary {

	/** Constructor.
	 * @param vCellNodesNumbers An array of Integers with the outer boundary cell's nodes numbers.
	 * @param mOuterBoundaryNodesCoords An array of double[] with the outer boundary cell's nodes coords.
	 * */

	public BemCellOuterBoundary2D3Nodes(ArrayList<Integer> vCellNodesNumbers, ArrayList<double[]> mOuterBoundaryNodesCoords) {

		this.setvCellNodesNumbers(vCellNodesNumbers);
		this.setmOuterBoundaryNodesCoords(mOuterBoundaryNodesCoords);	

	}

	/** {@inheritDoc} */
	public IVector getMappingFunctionValues(double [] rIntrCoords) {

		IVector vMappingFunctionValues = new IVector(3);

		double dXsi = rIntrCoords[0];

		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		vMappingFunctionValues.setElement(0, -0.5 * dMxs * dXsi);
		vMappingFunctionValues.setElement(1, 0.5 * dPxs * dXsi);
		vMappingFunctionValues.setElement(2, dPxs * dMxs);

		return vMappingFunctionValues;

	}

	/** {@inheritDoc} */
	public IMatrix getMappingFunctionDeriv(double [] rIntrCoords) {

		IMatrix mMappingFunctionDeriv = new IMatrix(3, 1);
		mMappingFunctionDeriv.setZero();
		
		double dXsi = rIntrCoords[0];

		mMappingFunctionDeriv.setElement(0, 0, dXsi - 0.5);
		mMappingFunctionDeriv.setElement(1, 0, dXsi + 0.5);
		mMappingFunctionDeriv.setElement(2, 0, -2.0 * dXsi); 

		return mMappingFunctionDeriv;

	}
	
	/** {@inheritDoc} */
	public double getJacobian(double [] rIntrCoords) {

		IMatrix tangentVectors = this.getTangentVectors(rIntrCoords);

		IVector vNormal = new IVector(2);

		vNormal.setElement(0, tangentVectors.getElement(1, 0));
		vNormal.setElement(1, -tangentVectors.getElement(0, 0));

		return vNormal.norm();

	}

	/** {@inheritDoc} */
	public IVector getNormalVector(double[] rIntrCoords, int iFaceNumber) {
		
		IMatrix tangentVectors = this.getTangentVectors(rIntrCoords);

		IVector vNormal = new IVector(2);

		vNormal.setElement(0, tangentVectors.getElement(1, 0));
		vNormal.setElement(1, -tangentVectors.getElement(0, 0));
		
		vNormal.scale(1 / vNormal.norm());
		
		return vNormal;
	}

	/** {@inheritDoc} */
	public int getSpaceDimension() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getIntrinsicDimension() {
		return 1;
	}

	/** {@inheritDoc} */
	public int getNumberOfOuterBoundaryNodes() {
		return 3;
	}



}
