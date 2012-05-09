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
 * A class representing an outer boundary of an element with shape H8 (for strong singular integration).
 * @author Filipe Emanuel
 * @since April 2012
 */

public class BemAuxiliaryOuterBoundary3D4Nodes extends BemAuxiliaryOuterBoundary {

	/** Constructor.
	 * @param mOuterBoundaryNodesCoords An array of double[] with the outer boundary cell's nodes coords.
	 * */
	public BemAuxiliaryOuterBoundary3D4Nodes(ArrayList<double[]> mOuterBoundaryNodesCoords) {
		this.setmOuterBoundaryNodesCoords(mOuterBoundaryNodesCoords);	
	}

	/** {@inheritDoc} */
	public IVector getMappingFunctionValues(double [] rIntrCoords) {

		IVector vMappingFunctionValues = new IVector(4);

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1]; 

		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		vMappingFunctionValues.setElement(0, 0.25 * dMxs * dMet);
		vMappingFunctionValues.setElement(1, 0.25 * dPxs * dMet);
		vMappingFunctionValues.setElement(2, 0.25 * dPxs * dPet);
		vMappingFunctionValues.setElement(3, 0.25 * dMxs * dPet);

		return vMappingFunctionValues;
		
	}

	/** {@inheritDoc} */
	public IMatrix getMappingFunctionDeriv(double [] rIntrCoords) {

		IMatrix mMappingFunctionDeriv = new IMatrix(4, 2);
		mMappingFunctionDeriv.setZero();
		
		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1]; 
		
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		mMappingFunctionDeriv.setElement(0, 0, -0.25 * dMet);
		mMappingFunctionDeriv.setElement(1, 0,  0.25 * dMet);
		mMappingFunctionDeriv.setElement(2, 0,  0.25 * dPet);
		mMappingFunctionDeriv.setElement(3, 0, -0.25 * dPet);
		
		mMappingFunctionDeriv.setElement(0, 1, -0.25 * dMxs);
		mMappingFunctionDeriv.setElement(1, 1, -0.25 * dPxs);
		mMappingFunctionDeriv.setElement(2, 1,  0.25 * dPxs);
		mMappingFunctionDeriv.setElement(3, 1,  0.25 * dMxs); 

		return mMappingFunctionDeriv;

	}
	
	/** {@inheritDoc} */
	public double getJacobian(double [] rIntrCoords) {

		IMatrix tangentVectors = this.getTangentVectors(rIntrCoords);
		
		IVector vNormal = new IVector(3);
		IVector tg1 = new IVector(3); tangentVectors.getColumn(0, tg1);
		IVector tg2 = new IVector(3); tangentVectors.getColumn(1, tg2);
		vNormal.cross(tg1, tg2);
		
		return vNormal.norm();

	}

	/** {@inheritDoc} */
	public IVector getNormalVector(double[] rIntrCoords, int iFaceNumber) {
		
		IMatrix tangentVectors = this.getTangentVectors(rIntrCoords);

		IVector vNormal = new IVector(3);
		IVector tg1 = new IVector(3); tangentVectors.getColumn(0, tg1);
		IVector tg2 = new IVector(3); tangentVectors.getColumn(1, tg2);
		vNormal.cross(tg1, tg2);
		
		vNormal.scale(1 / vNormal.norm());
		
		return vNormal;
	}

	/** {@inheritDoc} */
	public int getSpaceDimension() {
		return 3;
	}

	/** {@inheritDoc} */
	public int getIntrinsicDimension() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getNumberOfOuterBoundaryNodes() {
		return 4;
	}



}
