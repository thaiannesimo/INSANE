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
 * An abstract class representing a parametric BEM SubCell.
 * @author Filipe Emanuel, Tatiana Ribeiro
 * @since October 2011
 */

public abstract class BemAuxiliarySubElement  {
	
	/** An arraylist with the subcell's nodes relative numbers. */	
	private ArrayList<Integer> vSubCellNodesNumbers;
	
	/** An arraylist with the subcell's nodes relative intrinsic coordinates, where each elementData
	 * corresponds to a node. Each integer corresponds to a natural axis direction.  */	
	private ArrayList<Integer[]> mSubCellNodesCoords;
	
	
	/** @return The space dimension. */	
	public abstract int getSpaceDimension();
	
	/** @return The intrinsic dimension. */
	public abstract int getIntrinsicDimension();
	
	/** @return The number of nodes in this subcell. */
	public abstract int getNumberOfSubCellNodes();
	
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
	

	/** Get the transformed coordinates for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The transformed coordinates values.
	 * */
	public double[] getTransformedCoordinates(double[] rIntrCoords) {		
	
		double[] aNewIntrCoord = new double[this.getSpaceDimension()];

		IVector vMappingFunctionValues = this.getMappingFunctionValues(rIntrCoords);
		
		for (int i = 0; i < this.getSpaceDimension(); i++) {
			for (int j = 0; j < this.getNumberOfSubCellNodes(); j++) {				
				aNewIntrCoord[i] = aNewIntrCoord[i] + getSubCellNodesCoords().get(j)[i] * vMappingFunctionValues.getElement(j);
			}
		}

		return aNewIntrCoord;
	}

	/** Get the tangent vectors for the given point.
	 * @param rIntrCoords Intrinsic coordinates of the respective point.
	 * @return The tangent vectors values.
	 * */
	public IMatrix getTangentVectors(double[] rIntrCoords) {
		
		int nNodes = this.getNumberOfSubCellNodes();
		int nDim = this.getSpaceDimension();
		int nIntr = this.getIntrinsicDimension();
		
		IMatrix mTangentVectors = new IMatrix(nDim, nIntr);
		mTangentVectors.setZero();
		
		IMatrix mMappingFunctionDeriv = this.getMappingFunctionDeriv(rIntrCoords);

		for (int i = 0; i < nDim; i++) {
			
			for (int j = 0; j < nIntr; j++) {
				
				double valueij = 0.0;				
				for (int k = 0; k < nNodes; k++) {
					valueij = valueij + getSubCellNodesCoords().get(k)[i] * mMappingFunctionDeriv.getElement(k, j);			
				}
				
				mTangentVectors.setElement(i, j, valueij);
				
			}
		}
		
		return mTangentVectors;

	}

	/** @return An arraylist with the subcell's nodes numbers */
	public ArrayList<Integer> getvSubCellNodesNumbers() {
		return vSubCellNodesNumbers;
	}
	
	/** @param vSubCellNodesNumbers An arraylist with the subcell's nodes numbers */
	public void setvSubCellNodesNumbers(ArrayList<Integer> vSubCellNodesNumbers) {
		this.vSubCellNodesNumbers = vSubCellNodesNumbers;
	}

	/** @return An arraylist with the subcell's nodes coords.*/
	public ArrayList<Integer[]> getSubCellNodesCoords() {
		return mSubCellNodesCoords;
	}
	
	/** @param mSubCellNodesCoords An arraylist with the subcell's nodes coords */
	public void setSubCellNodesCoords(ArrayList<Integer[]> mSubCellNodesCoords) {
		this.mSubCellNodesCoords = mSubCellNodesCoords;
	}
	
	

	
	
	


}
