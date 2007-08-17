/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;

/**
*A class representing an analysis model of a FrameElement.
*
*@author Fonseca, Flavio & Pitangueira, Roque
*@version 1.1
*@since September 2003, modified August 2007
*/
public abstract class FrameElmAnalysis implements AnalysisModel, Serializable {
	
	/**
	 * Returns the local stiffness matrix for the type of FrameAnalysisModel.
	 * @param gp The GeometricProperties object for the element.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalStiffnessMatrix(double[] properties);
	
	/** Returns the nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*@param angle1 The angle of the initial node.
	*@param angle2 The angle of the final node.
	*@return The nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	public abstract IMatrix nodalRotationMatrix(double angle1, double angle2);
	
	/** Returns the Internal Variable Operator matrix related to 
	 * analysis model type (Ex: matrix B)
	*@param d The matrix containing local derivates of shape functions.
	*@param d2 The matrix containing local second derivates of shape functions.
	*@param d3 The matrix containing local third derivates of shape functions.
	*@param n The vector containing shape functions in natural coordinates.
	*@param c The matrix containing nodal coordinates in cartesian system.
	*@return The matrix representing the transformation between internal variable and state variable (B) 
	*/
	public abstract IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IMatrix d3, IVector n, IMatrix c);
	
	public int getDominion() {
		return 3;
	}
	
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		//Does not modify the specified IMatrix
		return e;
	}
	

	@Override
	public IVector modifyDualInternalVariableVector(IVector s, GeometricProperties gps) {
		//Does not modify the specified IMatrix
		return s;
	}
	
	@Override
	public IMatrix expandTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector expandVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cn) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector reduceTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector reduceVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
}