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
	
	/** Mounts the State Variable operator matrix accordingly to the AnalysisModel.
	*@param n2 The matrix containing second local derivates of shape functions.
	*@param n1 The vector containing first local derivates of shape functions.
	*@param c The matrix containing nodal coordinates in cartesian system.
	*@return The State Variable operator matrix accordingly to the AnalysisModel type.
	*/
	public abstract IMatrix getStateVariableOperator(IMatrix n2, IVector n1, IMatrix c);
	
	public int getDominion() {
		return 3;
	}
	
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		//Does not modify the specified IMatrix
		return e;
	}
	
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		return this.getInternalVariableOperator(d, d2, n, c);
	}
	
	public IMatrix expandTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector expandVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	public IMatrix getGeometricOperator(IVector n1) {
		// TODO Auto-generated method stub
		return null;
	}

	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return 0;
	}

	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	public double getJacobianTransformation(IMatrix dl, IMatrix cn) {
		// TODO Auto-generated method stub
		return 0;
	}

	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector reduceTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	public IVector reduceVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
}