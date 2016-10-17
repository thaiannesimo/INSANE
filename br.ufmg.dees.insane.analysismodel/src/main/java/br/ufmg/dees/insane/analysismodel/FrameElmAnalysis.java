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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing an analysis model of a FrameElement.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna, Jamile Fuina
 * @since September 2003, last modified June 2008
 */
public abstract class FrameElmAnalysis extends AnalysisModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Returns the local stiffness matrix for the type of FrameAnalysisModel.
   * 
   * @param properties The properties array for the element.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  public abstract IMatrix getLocalStiffnessMatrix(double[] properties);

  /**
   * Returns the local geometrically non-linear stiffness matrix for the type of
   * FrameAnalysisModel.
   * 
   * @param properties The properties array for the element.
   * @param u A vector containing nodal displacements in local coordinates.
   * @param f A vector containing actions at extremities.
   * @return The local geometrically non-linear stiffness matrix for the type of
   *         FrameAnalysisModel.
   */
  public IMatrix getLocalGeoNonLinearStiffnessMatrix(double[] properties, IVector u, IVector f) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the local mass matrix for the type of FrameAnalysisModel.
   * 
   * @param properties The properties array for the element.
   * @return The local mass matrix for the type of FrameAnalysisModel.
   */
  public abstract IMatrix getLocalMassMatrix(double[] properties);

  /**
   * Returns the local damp matrix for the type of FrameAnalysisModel.
   * 
   * @param properties The properties array for the element.
   * @return The local damp matrix for the type of FrameAnalysisModel.
   */
  public abstract IMatrix getLocalDampingMatrix(double[] properties);

  /**
   * Returns the local internal force vector for the type of FrameAnalysisModel.
   * 
   * @param properties The properties array for the element.
   * @param prevU A vector containing nodal displacements in global coordinates
   *          in previous iteration.
   * @param u A vector containing nodal displacements in global coordinates.
   * @param f A vector containing actions at extremities at previous iteration.
   * @param prevF A vector containing actions at extremities.
   * @return The local internal force vector for the type of FrameAnalysisModel.
   */
  public IVector getLocalInternalForceVector(double[] properties, IVector prevU, IVector u, IVector prevF, IVector f) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the transformation matrix for the type of FrameAnalysisModel.
   * 
   * @param dl The matrix containing the values of shape function derived and
   *          evaluated in provided points.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  public abstract IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN);

  /**
   * Returns the rotation matrix for a Frame in the space.
   * 
   * @param dl The matrix containing the values of shape function derived and
   *          evalueted in provided points.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  public abstract IMatrix getRotationMatrix(IMatrix dl, IMatrix cN);

  /** {@inheritDoc} */
  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IMatrix r = new IMatrix(3, 3);
    r.setElement(0, 0, point1.getX());
    r.setElement(1, 1, point1.getY());
    r.setElement(2, 2, point1.getZ());
    return r;
  }

  /**
   * Returns the nodal rotation matrix of the specified FrameElement,
   * accordingly to this AnalysisModel type.
   * 
   * @param angle1 The angle of the initial node.
   * @param angle2 The angle of the final node.
   * @return The nodal rotation matrix of the specified FrameElement,
   *         accordingly to this AnalysisModel type.
   */
  public abstract IMatrix nodalRotationMatrix(double angle1, double angle2);

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    // Does not modify the specified IMatrix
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
    geoOp.setElement(0, 0, n1.getElement(0));
    geoOp.setElement(1, 1, n1.getElement(0));
    geoOp.setElement(2, 2, n1.getElement(0));
    geoOp.setElement(0, 3, n1.getElement(3));
    geoOp.setElement(1, 4, n1.getElement(3));
    geoOp.setElement(2, 5, n1.getElement(3));
    return geoOp;
  }

  /**
   * Returns the forces in a cross section of a bar, accordingly to this
   * AnalysisModel type.
   * 
   * @param x The position of the section, in local coordinate system.
   * @param ifs The forces at the ends of the bar.
   * @param pfs The point forces in the bar.
   * @param lfs The line (only linear) forces in the bar.
   * @return The forces in a cross section of a bar, accordingly to this
   *         AnalysisModel type.
   */
  public abstract IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs);

  /**
   * Returns the displacements at a section B of a bar, given the data at
   * section A.
   * 
   * @param dX The distance between the two sections.
   * @param fA The forces at section A.
   * @param fB The forces at section B.
   * @param dN The displacements of the nodes
   * @param dA The displacements at section A.
   * @param ps The geometric and material properties of the bar
   * @return The displacements at a section B of a bar, given the data at
   *         section A.
   */
  public PointValues getLocalSectionDisplacements(double dX, PointValues fA, PointValues fB, IVector dN, PointValues dA,
      double[] ps) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns a list of points in it's final position.
   * 
   * @param displacementDiagrams The displacements of a set of points.
   * @return A list of points in it's final position.
   */
  public abstract Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams);

}
