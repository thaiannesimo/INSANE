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
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;

/**
*A class representing an analysis model of a FrameElement.
*
*@author Flavio Fonseca, Roque Pitangueira, Samuel Penna
*@since September 2003, last modified October 2007
*/
public abstract class FrameElmAnalysis implements AnalysisModel, Serializable {
	
	/**
	 * Returns the local stiffness matrix for the type of FrameAnalysisModel.
	 * @param gp The properties array for the element.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalStiffnessMatrix(double[] properties);
	
	/**
	 * Returns the local mass matrix for the type of FrameAnalysisModel.
	 * @param gp The properties array for the element.
	 * @return The local mass matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalMassMatrix(double[] properties);
	
	/**
	 * Returns the local damp matrix for the type of FrameAnalysisModel.
	 * @param gp The properties array for the element.
	 * @return The local damp matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalDampingMatrix(double[] properties);
	
	/**
	 * Returns the transformation matrix for the type of FrameAnalysisModel.
	 * @param dl The matrix containing the values of shape function derived and evalueted in provided points.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN);
	
	/**
	 * Returns the rotation matrix for a Frame in the space.
	 * @param dl The matrix containing the values of shape function derived and evalueted in provided points.
	 * @param cN The matrix containing nodal coordinates in cartesian system.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN){
		//Calculating element length, cx, cy, cz and cxz
		IPoint3d point1 = new IPoint3d(cN.getElement(0,0), cN.getElement(0,1), cN.getElement(0,2));
		IPoint3d point2 = new IPoint3d(cN.getElement(1,0), cN.getElement(1,1), cN.getElement(1,2));
		double l = point1.distance(point2);
		double cx = (cN.getElement(1,0) - cN.getElement(0,0)) / l;
		double cy = (cN.getElement(1,1) - cN.getElement(0,1)) / l;
		double cz = (cN.getElement(1,2) - cN.getElement(0,2)) / l;
		double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);
		
		//"Default" rotation matrix
		IMatrix r = new IMatrix(3,3);
		//Setting the value of the matrix for a non-vertical element
		if (cy!=1 && cy!=-1) {
			r.setElement(0, 0, cx);
			r.setElement(0, 1, cy);
			r.setElement(0, 2, cz);
			r.setElement(1, 0, -cx * cy / cxz);
			r.setElement(1, 1, cxz);
			r.setElement(1, 2, -cy * cz / cxz);
			r.setElement(2, 0, -cz / cxz);
			r.setElement(2, 2, cx / cxz);
		}
		//Setting the value of the matrix for a vertical element
		else {
			r.setElement(0, 1, cy);
			r.setElement(1, 0, -cy);
			r.setElement(2, 2, 1);
		}
		
		return r;
	}
	
	/** Returns the nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*@param angle1 The angle of the initial node.
	*@param angle2 The angle of the final node.
	*@return The nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	public abstract IMatrix nodalRotationMatrix(double angle1, double angle2);
	
	@Override
	public int getDominion() {
		return 3;
	}
	
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix p) {
		//Does not modify the specified IMatrix
		return e;
	}
	
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		return this.getInternalVariableOperator(d, d2, n, c);
	}
	
	/** 
	 * Mounts the Geometric operator matrix accordingly to the AnalysisModel.
	 * The geometric operator is a matrix that transforms the nodal coordinates into a given point coordinates
	 * @param n1 A IVector containing the shape functions values.
	 * @return The Geometric operator matrix accordingly to the AnalysisModel type.
	 */
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix geoOp = new IMatrix(3,6);
		geoOp.setZero();
		geoOp.setElement(0, 0, n1.getElement(0));
		geoOp.setElement(1, 1, n1.getElement(0));
		geoOp.setElement(2, 2, n1.getElement(0));
		geoOp.setElement(0, 3, n1.getElement(3));
		geoOp.setElement(1, 4, n1.getElement(3));
		geoOp.setElement(2, 5, n1.getElement(3));
		return geoOp;
	}
	
	@Override
	public IMatrix toTensor(IVector a) {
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
	public IVector toVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector reducedVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public IMatrix expandTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix reducedTensor(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}
	
}