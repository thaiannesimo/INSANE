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

package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a BemAnalysisModel for Plane problems.
 * Temporary.
 * @author Filipe Emanuel
 * @since September 2011
 */

public class BemPlane extends BemAnalysisModel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {		
		IMatrix tangentVectors = derivedShapeFunction.multMatrixByMatrix(cartesianNodalCoordsMatrix);
		IVector vNormal = new IVector(2);
		vNormal.setElement(0, tangentVectors.getElement(0, 1));
		vNormal.setElement(1, -tangentVectors.getElement(0, 0));
		vNormal.scale(1 / vNormal.norm());
		return vNormal;		
	}

	/** {@inheritDoc}*/
	@Override
	public double getBoundaryElementJacobianTransformation(IMatrix dl, IMatrix cN) {
		
		IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
		jacobian.mul(dl, cN);
		double j = 0;

		for (int i = 0; i < jacobian.getNumCol(); i++) {
			j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
		}

		return Math.sqrt(j);
	}
	
	/** {@inheritDoc}*/
	@Override
	public double getDomainCellJacobianTransformation(IMatrix dl, IMatrix cN) {
		
		IMatrix jacobian = new IMatrix(2, 2);
		jacobian.setZero();
		jacobian.mul(dl, cN);
		double detJ = jacobian.determinantLU();
		return detJ;
		
	}
	
	/** {@inheritDoc}*/
	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}
	
	/** {@inheritDoc} */
	public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
		return s;
	}
	
	/** {@inheritDoc}*/
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
		return e;
	}

	/** {@inheritDoc}*/
	public IMatrix getDisplacementGradientReducedStressRelationMatrix(HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/** {@inheritDoc}*/
	public IMatrix getDisplacementGradientExpandedStressRelationMatrix(HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/** {@inheritDoc}*/
	public IMatrix getDisplacementGradientReducedStrainRelationMatrix() {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/** {@inheritDoc}*/
	public IMatrix getDisplacementGradientExpandedStrainRelationMatrix() {
		throw new UnsupportedOperationException("Operation not supported");
	}

}
