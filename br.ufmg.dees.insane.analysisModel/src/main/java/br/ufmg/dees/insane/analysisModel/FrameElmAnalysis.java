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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValueArray;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * A class representing an analysis model of a FrameElement.
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna
 * @since September 2003, last modified October 2007
 */
public abstract class FrameElmAnalysis  extends AnalysisModel implements Serializable {

	/**
	 * Returns the local stiffness matrix for the type of FrameAnalysisModel.
	 * @param properties The properties array for the element.
	 * @return The local stiffness matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalStiffnessMatrix(double[] properties);

	/**
	 * Returns the local geometrically non-linear stiffness matrix for the type of FrameAnalysisModel.
	 * @param properties The properties array for the element.
	 * @param u A vector containing nodal displacements in local coordinates.
	 * @param f A vector containing actions at extremities.
	 * @return The local geometrically non-linear stiffness matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u, IVector f);

	/**
	 * Returns the local mass matrix for the type of FrameAnalysisModel.
	 * @param properties The properties array for the element.
	 * @return The local mass matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalMassMatrix(double[] properties);

	/**
	 * Returns the local damp matrix for the type of FrameAnalysisModel.
	 * @param properties The properties array for the element.
	 * @return The local damp matrix for the type of FrameAnalysisModel.
	 */
	public abstract IMatrix getLocalDampingMatrix(double[] properties);

	/**
	 * Returns the local internal force vector for the type of FrameAnalysisModel.
	 * @param properties The properties array for the element.
	 * @param prevU A vector containing nodal displacements in global coordinates in previous iteration.
	 * @param u A vector containing nodal displacements in global coordinates.
	 * @param f A vector containing actions at extremities at previous iteration.
	 * @param prevF A vector containing actions at extremities.
	 * @return The local internal force vector for the type of FrameAnalysisModel.
	 */
	public abstract IVector getLocalInternalForceVector(double[] properties, IVector prevU, IVector u, IVector prevF, IVector f);

	/**
	 * Returns the transformation matrix for the type of FrameAnalysisModel.
	 * @param dl The matrix containing the values of shape function derived and evaluated in provided points.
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
	public abstract IMatrix getRotationMatrix(IMatrix dl, IMatrix cN);

	/** {@inheritDoc} */
	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		r.setElement(0, 0, point1.getX());
		r.setElement(1, 1, point1.getY());
		r.setElement(2, 2, point1.getZ());
		return r;
	}

	
	
//	/** {@inheritDoc} */
//	@Override
//	public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
//		double[] angles = { 0, 0, 0 };
//		//Calculating element length, cos and sin
//		IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
//		IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
//		//double l = point1.distance(point2);
//		double vx = point2.getX() - point1.getX();
//		double vy = point2.getY() - point1.getY();
//		double vz = point2.getZ() - point1.getZ();
//
//		double tol = 0.0000001;
//		if (Math.abs(vx) < tol) {
//			vx = 0.0;
//		}
//		if (Math.abs(vy) < tol) {
//			vy = 0.0;
//		}
//		if (Math.abs(vz) < tol) {
//			vz = 0.0;
//		}
//		
//		if (vz == 0) {
//			// In XY plane
//			angles[0] = 0;
//			angles[1] = 0;
//			if (vy > 0 && vx < 0) {
//				angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
//			} else if (vy < 0 && vx < 0) {
//				angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
//			} else if (vy < 0 && vx > 0) {
//				angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
//			} else {
//				angles[2] = Math.atan(vy / vx);
//			}
//		} else if (vy == 0) {
//			// In XZ plane
//			angles[0] = 0;
//			if (vz > 0.0 && vx < 0.0) {
//				angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
//			} else if (vz < 0.0 && vx < 0.0) {
//				angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vz / vx));
//			} else if (vz < 0.0 && vx > 0.0) {
//				angles[1] = Math.atan(Math.abs(vz / vx));
//			} else if (vx > 0.0 && vz == 0.0) {
//				angles[1] = 0.0;
//			} else if (vx < 0.0 && vz == 0.0) {
//				angles[1] = Math.PI;
//			} else if (vz < 0.0 && vx == 0.0) {
//				angles[1] = (Math.PI / 2.0);
//			} else if (vz > 0.0 && vx == 0.0) {
//				angles[1] =  3.0 * (Math.PI / 2.0);
//			} else {
//				angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
//			}
//			angles[2] = 0;
//		} else if (vx == 0) {
//			//In ZY plane
//			if (vy > 0 && vz < 0) {
//				angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
//			} else if (vy < 0 && vz < 0) {
//				angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
//			} else if (vy < 0 && vz > 0) {
//				angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
//			} else {
//				angles[0] = Math.atan(vz / vy);
//			}
//			angles[1] = 0;
//			angles[2] = 0;
//			
//		} else {
//			//in the space
//			//In ZY plane
//			if (vy > 0 && vz < 0) {
//				angles[0] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
//			} else if (vy < 0 && vz < 0) {
//				angles[0] = Math.PI + Math.atan(Math.abs(vz / vy));
//			} else if (vy < 0 && vz > 0) {
//				angles[0] = (Math.PI / 2.0) + Math.atan(Math.abs(vy / vz));
//			} else {
//				angles[0] = Math.atan(vz / vy);
//			}
//
//			// In XZ plane
//			if (vz > 0 && vx < 0) {
//				angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
//			} else if (vz < 0 && vx < 0) {
//				angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vz));
//			} else if (vz < 0 && vx > 0) {
//				angles[1] = Math.atan(Math.abs(vz / vx));
//			} else {
//				angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
//			}
//
//			// In XY plane
//			if (vy > 0 && vx < 0) {
//				angles[2] = (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
//			} else if (vy < 0 && vx < 0) {
//				angles[2] = Math.PI + Math.atan(Math.abs(vy / vx));
//			} else if (vy < 0 && vx > 0) {
//				angles[2] = 3.0 * (Math.PI / 2.0) + Math.atan(Math.abs(vx / vy));
//			} else {
//				angles[2] = Math.atan(vy / vx);
//			}
// 		}
//		
//		return angles;
//	}

	/** 
	 * Returns the nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	 * @param angle1 The angle of the initial node.
	 * @param angle2 The angle of the final node.
	 * @return The nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	 */
	public abstract IMatrix nodalRotationMatrix(double angle1, double angle2);

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		//Does not modify the specified IMatrix
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		return this.getInternalVariablesOperator(d, d2, n, c);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getGeometricOperator(IVector n1) {
		IMatrix geoOp = new IMatrix(3, 6);
		geoOp.setZero();
		geoOp.setElement(0, 0, n1.getElement(0));
		geoOp.setElement(1, 1, n1.getElement(0));
		geoOp.setElement(2, 2, n1.getElement(0));
		geoOp.setElement(0, 3, n1.getElement(3));
		geoOp.setElement(1, 4, n1.getElement(3));
		geoOp.setElement(2, 5, n1.getElement(3));
		return geoOp;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getI1(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public double getI2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public double getI3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public double getJ3(IVector s) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cn) {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPMatrix() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI1dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdI3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ2dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getdJ3dSIG(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getPrincipalDualInternalVariables(IVector s) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** 
	 * Returns the forces in a cross section of a bar, accordingly to this AnalysisModel type.
	 * @param x The position of the section, in local coordinate system.
	 * @param ifs The forces at the ends of the bar.
	 * @param pfs The point forces in the bar.
	 * @param lfs The line (only linear) forces in the bar.
	 * @return The forces in a cross section of a bar, accordingly to this AnalysisModel type.
	 */
	public abstract IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs, ArrayList<PointValueArray> lfs);

	
	/** 
	 * Returns the displacements at a section B of a bar, given the data at section A.
	 * @param dX The distance between the two sections.
	 * @param fA The forces at section A.
	 * @param fB The forces at section B.
	 * @param dN The displacements of the nodes
	 * @param dA The displacements at section A.
	 * @param ps The geometric and material properties of the bar
	 * @return The displacements at a section B of a bar, given the data at section A.
	 */
	public  abstract PointValues getLocalSectionDisplacements(double dX, PointValues fA, PointValues fB, IVector dN, PointValues dA, double[] ps);

	/** 
	 * Returns a list of points in it's final position.
	 * @param displacementDiagrams The displacements of a set of points.
	 * @return A list of points in it's final position.
	 */
	public abstract Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams);



}
