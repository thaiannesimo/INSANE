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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing a generic BemAnalysisModel.
 * Temporary.
 * @author Filipe Emanuel
 * @since September 2011
 */

public abstract class BemAnalysisModel extends AnalysisModel {
	
	private static final long serialVersionUID = 1L;

	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2,
			IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix modifyDualInternalVariablesOperator(IMatrix e,
			GeometricProperties gps) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector modifyDualInternalVariablesVector(IVector s,
			GeometricProperties gps) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public String[] getInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getDominion() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public StringPointValues getDOFLabels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfDOF(int n) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getDOFindex(String s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean containsDOFlabel(String d) {
		// TODO Auto-generated method stub
		return false;
	}
	
	/**
	 * Get the value of the outward normal of the boundary of the corresponding point considering an element.
	 * @param derivedShapeFunction The derivative of the shape function on the corresponding point.
	 * @param cartesianNodalCoordsMatrix The coordinates of the nodal point of the considered element.
	 * @return A IVector containing the values of the outward normal. 
	 */ 
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {
		throw new UnsupportedOperationException("Operation not supported");	
	}
	
	/** Get the matrix which relates the displacement gradient to the reduced stress vector.
	 * @param matValues A map containing the material properties values.
	 * @return The correspondent matrix. */ 
	public IMatrix getDisplacementGradientReducedStressRelationMatrix(HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Get the matrix which relates the displacement gradient to the stress tensor.
	 * @param matValues A map containing the material properties values.
	 * @return The correspondent matrix. */ 
	public IMatrix getDisplacementGradientExpandedStressRelationMatrix(HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Get the matrix which relates the displacement gradient to the reduced strain vector.
	 * @return The correspondent matrix. */ 
	public IMatrix getDisplacementGradientReducedStrainRelationMatrix() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Get the matrix which relates the displacement gradient to the strain tensor.
	 * @return The correspondent matrix. */ 
	public IMatrix getDisplacementGradientExpandedStrainRelationMatrix() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Returns the stress recovery terms due to prescribed initial stresses. Used for the local recovery approach.
	 * (YET TO EVALUATE THE POSSIBILITY OF A BETTER WAY)
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the stress recovery terms coefficients. */	
	public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Returns the stress recovery terms due to prescribed initial strains. Used for the local recovery approach.
	 * (YET TO EVALUATE THE POSSIBILITY OF A BETTER WAY)
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the stress recovery terms coefficients. */	
	public IMatrix getStressRecoveryInitialStrainTerms(IVector vNormal, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Returns the strain recovery terms due to prescribed initial stresses. Used for the local recovery approach.
	 * (YET TO EVALUATE THE POSSIBILITY OF A BETTER WAY)
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the stress recovery terms coefficients. */	
	public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Returns the strain recovery terms due to prescribed initial strains. Used for the local recovery approach.
	 * (YET TO EVALUATE THE POSSIBILITY OF A BETTER WAY)
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the stress recovery terms coefficients. */	
	public IMatrix getStrainRecoveryInitialStrainTerms(IVector vNormal, HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * Get the displacement gradient Akmi matrix for special local coordinates.
	 * @param matValues A map containing the material properties values.
	 * @return The displacement gradient Akmi matrix. 
	 */ 
	public IMatrix getDisplacementGradientMatrixAkmi(HashMap<String, Double> matValues) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * Get the displacement gradient Bkmi matrix for special local coordinates.
	 * @param matValues A map containing the material properties values.
	 * @param dl The matrix containing local derivatives of shape functions.
	 * @param cN The matrix containing the nodal coordinates in Cartesian system.
	 * @return The displacement gradient Bkmi matrix. 
	 */ 
	public IMatrix getDisplacementGradientMatrixBkmia(HashMap<String, Double> matValues, IMatrix dl, IMatrix cN) {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** Reduce the given tensor to the vector format.
	 * @param e The tensor to be reduced.
	 * @return A vector. */
	public IVector reduceToVector(Tensor e) {
		throw new UnsupportedOperationException("Operation not supported");
	}

}
