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
 * A class representing an outer boundary of an element with shape H20type2 (for strong singular integration).
 * @author Filipe Emanuel
 * @since April 2012
 */

public class BemAuxiliaryOuterBoundary3D8Nodes extends BemAuxiliaryOuterBoundary {

	/** Constructor.
	 * @param mOuterBoundaryNodesCoords An array of double[] with the outer boundary cell's nodes coords.
	 * */
	public BemAuxiliaryOuterBoundary3D8Nodes(ArrayList<double[]> mOuterBoundaryNodesCoords) {
		this.setmOuterBoundaryNodesCoords(mOuterBoundaryNodesCoords);
	}

	/** {@inheritDoc} */
	public IVector getMappingFunctionValues(double [] rIntrCoords) {

		IVector vMappingFunctionValues = new IVector(8);

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1]; 

		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		vMappingFunctionValues.setElement(4, 0.50 * dPxs * dMxs * dMet);
		vMappingFunctionValues.setElement(5, 0.50 * dPet * dMet * dPxs);
		vMappingFunctionValues.setElement(6, 0.50 * dPxs * dMxs * dPet);
		vMappingFunctionValues.setElement(7, 0.50 * dPet * dMet * dMxs);
		
		vMappingFunctionValues.setElement(0, (0.25 * dMxs * dMet) - 0.5 * (vMappingFunctionValues.getElement(4) + vMappingFunctionValues.getElement(7)));
		vMappingFunctionValues.setElement(1, (0.25 * dPxs * dMet) - 0.5 * (vMappingFunctionValues.getElement(4) + vMappingFunctionValues.getElement(5)));
		vMappingFunctionValues.setElement(2, (0.25 * dPxs * dPet) - 0.5 * (vMappingFunctionValues.getElement(5) + vMappingFunctionValues.getElement(6)));
		vMappingFunctionValues.setElement(3, (0.25 * dMxs * dPet) - 0.5 * (vMappingFunctionValues.getElement(6) + vMappingFunctionValues.getElement(7)));

		return vMappingFunctionValues;
		
	}

	/** {@inheritDoc} */
	public IMatrix getMappingFunctionDeriv(double [] rIntrCoords) {

		IMatrix mMappingFunctionDeriv = new IMatrix(8, 2);
		mMappingFunctionDeriv.setZero();
		
		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1]; 
		
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		mMappingFunctionDeriv.setElement(4, 0, -dXsi * dMet);
		mMappingFunctionDeriv.setElement(5, 0,  0.50 * dMet * dPet);
		mMappingFunctionDeriv.setElement(6, 0, -dXsi * dPet);
		mMappingFunctionDeriv.setElement(7, 0, -0.50 * dMet * dPet);
		
		mMappingFunctionDeriv.setElement(0, 0, -0.25 * dMet - 0.5 * (mMappingFunctionDeriv.getElement(4, 0) + mMappingFunctionDeriv.getElement(7, 0)));
		mMappingFunctionDeriv.setElement(1, 0,  0.25 * dMet - 0.5 * (mMappingFunctionDeriv.getElement(4, 0) + mMappingFunctionDeriv.getElement(5, 0)));
		mMappingFunctionDeriv.setElement(2, 0,  0.25 * dPet - 0.5 * (mMappingFunctionDeriv.getElement(5, 0) + mMappingFunctionDeriv.getElement(6, 0)));
		mMappingFunctionDeriv.setElement(3, 0, -0.25 * dPet - 0.5 * (mMappingFunctionDeriv.getElement(6, 0) + mMappingFunctionDeriv.getElement(7, 0)));	
		
		
		mMappingFunctionDeriv.setElement(4, 1, -0.50 * dMxs * dPxs);
		mMappingFunctionDeriv.setElement(5, 1, -dEta * dPxs);
		mMappingFunctionDeriv.setElement(6, 1,  0.50 * dMxs * dPxs);
		mMappingFunctionDeriv.setElement(7, 1, -dEta * dMxs);
		
		mMappingFunctionDeriv.setElement(0, 1, -0.25 * dMxs - 0.5 * (mMappingFunctionDeriv.getElement(4, 1) + mMappingFunctionDeriv.getElement(7, 1)));
		mMappingFunctionDeriv.setElement(1, 1, -0.25 * dPxs - 0.5 * (mMappingFunctionDeriv.getElement(4, 1) + mMappingFunctionDeriv.getElement(5, 1)));
		mMappingFunctionDeriv.setElement(2, 1,  0.25 * dPxs - 0.5 * (mMappingFunctionDeriv.getElement(5, 1) + mMappingFunctionDeriv.getElement(6, 1)));
		mMappingFunctionDeriv.setElement(3, 1,  0.25 * dMxs - 0.5 * (mMappingFunctionDeriv.getElement(6, 1) + mMappingFunctionDeriv.getElement(7, 1)));	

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
		return 8;
	}



}
