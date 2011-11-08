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
 * An abstract class representing a cell's outer boundary, for strong singularity integration technique.
 * @author Filipe Emanuel, Tatiana Ribeiro
 * @since October 2011
 */

public abstract class BemCellOuterBoundary {

	/** An arraylist with the cell nodes numbers in this outer boundary. */
	private ArrayList<Integer> vCellNodesNumbers;

	/** An arraylist with the outer boundary's nodes Cartesian coordinates, where each elementData
	 * corresponds to a node. Each double corresponds to a global axis direction.  */
	private ArrayList<double[]> mOuterBoundaryNodesCoords;


	/** @return The space dimension. */	
	public abstract int getSpaceDimension();

	/** @return The intrinsic dimension. */
	public abstract int getIntrinsicDimension();

	/** @return The number of nodes in this outer boundary. */
	public abstract int getNumberOfOuterBoundaryNodes();

	/** Get the values of the mapping function for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The mapping function values.
	 * */
	public abstract IVector getMappingFunctionValues(double [] rIntrCoords);

	/** Get the values of the mapping function derivatives for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The mapping function derivative values.
	 * */
	public abstract IMatrix getMappingFunctionDeriv(double [] rIntrCoords);

	/** Get the values of the mapping function derivatives for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The mapping function derivative values.
	 * */
	public abstract double getJacobian(double [] rIntrCoords);	

	/** Get the normal vector for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @param iFaceNumber The face of the outer boundary.
	 * @return The normal vector.
	 * */
	public abstract IVector getNormalVector(double[] rIntrCoords, int iFaceNumber);


	/** Get the Cartesian coordinates for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return A double[] with the Cartesian coordinates.
	 * */	
	public double[] getCartesianCoords(double[] rIntrCoords) {

		int nDim = getSpaceDimension();
		int nNodes = getNumberOfOuterBoundaryNodes();
		double[] cartesianCoords = new double[3];
		IVector vMappingFunctionValues = getMappingFunctionValues(rIntrCoords);		

		for (int i = 0; i < nDim; i++) {
			for (int j = 0; j < nNodes; j++) {
				
				cartesianCoords[i] = cartesianCoords[i] + vMappingFunctionValues.getElement(j) * mOuterBoundaryNodesCoords.get(j)[i];

			}
		}
		return cartesianCoords;		
	}

	/** Get the tangent vectors for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The tangent vectors values.
	 * */

	public IMatrix getTangentVectors(double[] rIntrCoords) {

		int nNodes = this.getNumberOfOuterBoundaryNodes();
		int nDim = this.getSpaceDimension();
		int nIntr = this.getIntrinsicDimension();

		IMatrix mTangentVectors = new IMatrix(nDim, nIntr);
		mTangentVectors.setZero();

		IMatrix mMappingFunctionDeriv = this.getMappingFunctionDeriv(rIntrCoords);

		for (int i = 0; i < nDim; i++) {

			for (int j = 0; j < nIntr; j++) {

				double valueij = 0.0;				
				for (int k = 0; k < nNodes; k++) {
					valueij = valueij + getmOuterBoundaryNodesCoords().get(k)[i] * mMappingFunctionDeriv.getElement(k, j);			
				}

				mTangentVectors.setElement(i, j, valueij);

			}
		}

		return mTangentVectors;
	}	

	/** @return An arraylist with the cell nodes numbers in this outer boundary.*/
	public ArrayList<Integer> getvCellNodesNumbers() {
		return vCellNodesNumbers;
	}

	/** @param vCellNodesNumbers An arraylist with the cell nodes numbers in this outer boundary. */
	public void setvCellNodesNumbers(ArrayList<Integer> vCellNodesNumbers) {
		this.vCellNodesNumbers = vCellNodesNumbers;
	}

	/** @return An arraylist with the outer boundary's nodes Cartesian coordinates.*/
	public ArrayList<double[]> getmOuterBoundaryNodesCoords() {
		return mOuterBoundaryNodesCoords;
	}

	/** @param mOuterBoundaryNodesCoords An arraylist with the outer boundary's nodes Cartesian coordinates. */
	public void setmOuterBoundaryNodesCoords(ArrayList<double[]> mOuterBoundaryNodesCoords) {
		this.mOuterBoundaryNodesCoords = mOuterBoundaryNodesCoords;
	}	

}
