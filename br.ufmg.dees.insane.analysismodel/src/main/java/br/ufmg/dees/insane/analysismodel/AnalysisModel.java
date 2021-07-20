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

import br.ufmg.dees.insane.analysismodel.meshfree.MicroPolarPlaneStrainMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.MicroPolarPlaneStressMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressPhaseFieldMonolithicSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshfree;
import br.ufmg.dees.insane.analysismodel.nonlinear.GFemMarguerrePlaneShell;
import br.ufmg.dees.insane.analysismodel.nonlinear.MarguerrePlaneShell;
import br.ufmg.dees.insane.analysismodel.nonlinear.MarguerrePlate;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing an analysis model.
 * @author Flavio Fonseca, Marcelo Lucas, Roque Pitangueira, Luciana Camara, Marcos Fonseca, Jamile Fuina, Samuel Penna,
 *         Leandro Lopes
 * @since September 2003, last modified June 2015
 */

public abstract class AnalysisModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Returns the IVector containing dual internal variables of the point.
   * @param s The IVector containing dual internal variables of the point.
   * @return The IVector containing deviatoric dual internal variables of the point.
   */
  public IVector getDeviatoricDualInternalVariable(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Internal Variable Operator matrix related to analysis model type (Ex: matrix B).
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The matrix representing the transformation between internal
   *         variable and state variable (usually indicated as B)
   */
  public abstract IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c);

  /**
   * Returns the Internal Variable operator matrix related to analysis model type.
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return The matrix representing the transformation between internal
   *         variable and state variable (usually indicated as B)
   */
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the matrix representing the internal variables operator 
   * according to the analysis model (the matrix B). This method receives 
   * as input a matrix containing the shape functions and their derivatives, 
   * and a matrix containing cartesian nodal coordinates.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the internal variables operator matrix
   */
  public IMatrix getMeshfreeInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the matrix representing the internal variables operator 
   * according to the analysis model (the matrix B). This method receives 
   * as input a matrix containing the shape functions and their derivatives, 
   * a matrix containing cartesian nodal coordinates, and a doubles array 
   * containing the components of the outward normal vector of the integration 
   * cell which this analysis model is associated to.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @param outwardNormal the array containing the components of the outward normal
   * @param smoothingArea the smoothing area of the integration domain
   * @return the matrix representing the transformation between internal
   *         variable and state variable (usually indicated as B)
   */
  @Deprecated
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shape, IMatrix coords, double[] outwardNormal, double smoothingArea) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the matrix representing the smoothed internal variables operator of 
   * a smoothing domain. This method receives as input three matrices, containing 
   * the shape functions, the smoothed shape functions, and the coordinates 
   * associated to the support nodes of the smoothing domain.
   * @param shapes an instance of the class {@link IMatrix} containing the shape functions of the nodes of the smoothing domain
   * @param smoothedShapes an instance of the class {@link IMatrix} containing the smoothed shape functions of the nodes of the smoothing domain
   * @param coords an instance of the class {@link IMatrix} containing the coordinates of the support nodes of the smoothing domain
   * @return an instance of the class {@link IMatrix}
   */
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes,
      IMatrix coords) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the matrix representing the smoothed internal variables operator of 
   * a smoothing domain. This method receives as input four matrices, containing 
   * the shape functions, the smoothed shape functions, the coordinates 
   * associated to the support nodes of the smoothing domain, and the nodal values 
   * of the field variables.
   * @param shapes an instance of the class {@link IMatrix} containing the shape functions of the nodes of the smoothing domain
   * @param smoothedShapes an instance of the class {@link IMatrix} containing the smoothed shape functions of the nodes of the smoothing domain
   * @param coords an instance of the class {@link IMatrix} containing the coordinates of the support nodes of the smoothing domain
   * @param nodalFieldVariables an instance of the class {@link IVector} containing the nodal values of the field variables
   * @return an instance of the class {@link IMatrix}
   */
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, 
		  IMatrix coords, IVector nodalFieldVariables) {
	  throw new UnsupportedOperationException("Operation not supported");
  }
  
  public IVector getSmoothedGreenLagrangeStrainTensor(IMatrix shapeFunctions, IMatrix smoothedShapeFunctions,
			IMatrix nodalCoordinates, IVector nodalFieldVariables) {
	  throw new UnsupportedOperationException("Operation not supported");
	}

  /**
   * Mounts the matrix of the material properties for the analysis model type.
   * @param e The matrix of material properties.
   * @return The matrix representing the transformation between dual internal variable and the internal variable (D)
   */
  public abstract IMatrix getDualInternalVariablesOperator(IMatrix e);

  /**
   * Mounts the constitutive operator for the analysis model type, using the informed matrix of material properties. The
   * operator is represented by a fourth-order tensor for a classic continuum. In case of a generalized continuum, the
   * dimension of the tensor depends on the peculiar continuum model.
   * @param e The matrix of material properties.
   * @return The tensor representing the transformation between the dual internal variables tensor and the internal
   *         variables tensor.
   */
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * METHOD FOR GENERALIZED CONTINUA Mounts one of the constitutive operators for the analysis model type, using the
   * informed matrix of material properties. The operator is represented by a fourth-order tensor, with dimension
   * dependent on the specific operator of the peculiar generalized continuum considered.
   * @param e The matrix of material properties.
   * @param n The index that identifies the constitutive operator.
   * @return The tensor representing the transformation between one of the dual internal variables tensors and the
   *         correspondent internal variables tensor.
   */
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * METHOD FOR EXPANDED (WITH ENERGETICALLY INACTIVE TERMS) ELASTIC TENSOR Mounts the constitutive operator for the analysis model type, using the informed matrix of material properties. The
   * operator is represented by a fourth-order tensor for a classic continuum. In case of a generalized continuum, the
   * dimension of the tensor depends on the peculiar continuum model.
   * @param s Elastic tensor.
   * @return The tensor representing the transformation between the dual internal variables tensor and the internal
   *         variables tensor.
   */
  public Tensor getDualInternalVariablesOperatorTensorExpanded(Tensor s) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Mounts the matrix of the material properties for the analysis model type.
   * @param tensor The tensor to be reduced.
   * @return The matrix representing the transformation between dual internal variable and the internal variable (D)
   */
  public IMatrix reduceToMatrix(Tensor tensor) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduce the generalized constitutive operator to a matrix, according to this constitutive model.
   * @param tn The generalized tensor representing the constitutive operator
   * @param n The index that identifies which one of the matrices must be mounted
   * @return On of the constitutive matrices of the considered generalized continuum.
   */
  public IMatrix reduceToMatrix(Tensor tn, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the compliance matrix of the material properties for the analysis model type.
   * @param e The matrix of material properties.
   * @return The matrix representing the transformation between dual internal variable and the internal variable (D)
   */
  public IMatrix getCompliance(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * METHOD FOR GENERALIZED CONTINUA Mounts one of the compliance matrix for the analysis model type, using the informed
   * matrix of material properties. The dimension of the matrices depends on the peculiar continuum model and on the
   * peculiar analysis model.
   * @param e The matrix of material properties.
   * @param n The index that identifies the compliance sub-matrix.
   * @return The tensor representing the transformation between one of the internal variables tensors and the
   *         correspondent dual internal variables tensor.
   */
  public IMatrix getCompliance(IMatrix e, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Mounts the compliance matrix of the material properties for the analysis model type.
   * @param e The matrix of material properties.
   * @return The matrix representing the transformation between dual internal variable and the internal variable (D)
   */
  public Tensor getComplianceTensor(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * METHOD FOR GENERALIZED CONTINUA Mounts one of the compliance constitutive operators for the analysis model type,
   * using the informed matrix of material properties. The operator is represented by a fourth-order tensor, with
   * dimension dependent on the specific operator of the peculiar generalized continuum considered.
   * @param e The matrix of material properties.
   * @param n The index that identifies the constitutive operator.
   * @return The tensor representing the transformation between one of the internal variables tensors and the
   *         correspondent dual internal variables tensor.
   */
  public IMatrix getComplianceTensor(IMatrix e, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Modifies matrix of the Internal Variable Operator for the analysis model type.
   * @param e The matrix representing the transformation between internal variable and state variable (B).
   * @param p The matrix of material properties.
   * @return The matrix B modified.
   */
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Modifies vector of the Internal Variable for the analysis model type.
   * @param e The vector representing the internal variables.
   * @param p The matrix of material properties.
   * @return The modified vector of the Internal Variable.
   */
  public IVector modifyInternalVariablesVector(IVector e, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Modifies matrix of the Dual Internal Variable Operator for the analysis model type.
   * @param e The matrix representing the transformation between dual internal variable and the internal variable (D).
   * @param gps The GeometricProperties of Degeneration.
   * @return The Dual Internal Variable Operator modified.
   */
  public abstract IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps);

  /**
   * Modifies vector of the Dual Internal Variable Operator for the analysis model type.
   * @param s The Dual Internal Variable Vector.
   * @param gps The GeometricProperties of Degeneration.
   * @return The Dual Internal Variable Vector modified.
   */
  public abstract IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps);

  /**
   * Mounts the State Variable operator matrix accordingly to the AnalysisModel.
   * @param d The matrix containing local derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The State Variable operator matrix accordingly to the AnalysisModel type.
   */
  public abstract IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c);

  /**
   * getStateVariablesOperator.
   * @param d IMatrix
   * @param n IMatrix
   * @param c IMatrix
   * @return IMatrix
   */
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the state variables operator matrix according to this analysis model. This method 
   * should be used by meshfree methods, for which the shape functions and their derivatives 
   * are stored inside the same matrix.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param coords a matrix containing cartesian nodal coordinates
   * @return the state variables operator matrix
   */
  public IMatrix getMeshfreeStateVariablesOperator(IMatrix shape, IMatrix coords) {

    //Shape functions
    IVector phi = new IVector(shape.getNumCol());
    shape.getRow(0, phi);

    //The matrix containing the shapes derivatives
    IMatrix dphi;
    
    //Shape functions derivatives
    if (shape.getNumRow() > 1) {
      dphi = new IMatrix(shape.getNumRow() - 1, shape.getNumCol());
      shape.copySubMatrix(1, 0, shape.getNumRow() - 1, shape.getNumCol(), 0, 0, dphi);
    } else {
      dphi = null;
    }

    return this.getStateVariablesOperator(dphi, phi, coords);
  }

  /**
   * Mounts the Geometric operator matrix accordingly to the AnalysisModel. The geometric operator is a matrix that
   * multiplies the nodal coordinates to obtain the coordinates of a given point.
   * @param n A IVector containing the shape functions values at the given point.
   * @return The Geometric operator matrix accordingly to the AnalysisModel type.
   */
  public IMatrix getGeometricOperator(IVector n) {
    IMatrix matrixN = new IMatrix(3, 3 * n.getSize());
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  /**
   * Returns the number of internal variables according to this Analysis model type.
   * @return the number of internal variables according to this Analysis model type.
   */
  public abstract int getNumberOfInternalVariables();

  /**
   * Returns the number of dual internal variables according to this Analysis model type.
   * @return the number of dual internal variables according to this Analysis model type.
   */
  public abstract int getNumberOfDualInternalVariables();

  /**
   * Returns the String representing the non zero internal variables labels of this Analysis Model.
   * @return The string containing the label of non zero internal labels direction of this Analysis Model.
   */
  public abstract String[] getInternalVariablesLabels();

  /**
   * Returns the String representing the non zero internal dual variables labels of this Analysis Model.
   * @return The string containing the label of non zero internal dual variables labels of this Analysis Model.
   */
  public abstract String[] getDualInternalVariablesLabels();

  /**
   * Returns the type of this Analysis Model.
   * @return The type of this Analysis Model.
   */
  public abstract String getLabel();

  /**
   * Returns the Dominion of this Analysis Model.
   * @return The Dominion of this Analysis Model.
   */
  public abstract int getDominion();

  /**
   * Returns the geometric Domain of this Analysis Model.
   * @return The Dominion of this Analysis Model.
   */
  public int getGeometricDominion() {
    return this.getDominion();
  }

  /**
   * Returns the integration factor according to analysis model type.
   * @param n The vector containing the shape functions.
   * @param cN The matrix containing the nodal coordinates in cartesian system.
   * @param gps The GeometricProperties of Degeneration.
   * @return The integration factor according to analysis model type.
   */
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the integration factor according to analysis model type.
   * 
   * @param gps The GeometricProperties of Degeneration
   * @return The integration factor according to analysis model type
   */
  public double getIntegrationFactor(GeometricProperties gps) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the integration factor according to the analysis model type. This method 
   * should be used with meshfree models, for which the shape functions and their 
   * derivatives are collected in a single matrix.
   * @param shape a matrix containing the shape functions and their derivatives
   * @param cartesianNodalCoordsMatrix a matrix containing cartesian nodal coordinates
   * @param geometricProperties the geometric properties of the degeneration at which the 
   *        integration factor must be evaluated
   * @return the integration factor
   */
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix,
      GeometricProperties geometricProperties) {

    //Shape functions
    IVector phi = new IVector(shape.getNumCol());
    shape.getRow(0, phi);

    return this.getIntegrationFactor(phi, cartesianNodalCoordsMatrix, geometricProperties);
  }

  /**
   * Returns the jacobian transformation according to analysis model type.
   * @param dl The matrix containing local derivates of shape functions.
   * @param cN The matrix containing the nodal coordinates in cartesian system.
   * @return The jacobian transformation according to analysis model type.
   */
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the transformation matrix between local and global axis accordingly to this AnalysisModel type.
   * @param dl the matrix containing the natural derivates in a point.
   * @param cN The matrix containing the nodal coordinates in cartesian system.
   * @return The transformation matrix between local and global axis accordingly to this AnalysisModel type.
   */
  public abstract IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN);

  /**
   * Returns the transformation matrix between local and global axis accordingly to this AnalysisModel type. [ l1 m1 n1
   * ] eigenvectors = [ l2 m2 n2 ] [ l3 m3 n3 ]
   * @param eigenVectors the matrix containing the eigenVectors.
   * @return The transformation matrix between local and global axis accordingly to this AnalysisModel type.
   */
  public IMatrix getStressTransformationMatrix(IMatrix eigenVectors) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Return an IVector containing the stress or strain principal values.
   * @param s The values.
   * @return the principal values.
   */
  public IVector getPrincipalValues(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Return the angle of principal direction in plane case.
   * @param s The values of stress or strain.
   * @return the angle.
   */
  public double getPrincipalDirection(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Return the strain transformation matrix in plane case.
   * @param angle The angle of the transform direction.
   * @return the transformation matrix.
   */
  public IMatrix getStrainTransformationMatrix(double angle) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the transformation matrix between local and global axis accordingly to this AnalysisModel type.
   * @param eigenVectors the matrix containing the eigenVectors.
   * @return The transformation matrix between local and global axis accordingly to this AnalysisModel type.
   */
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Analogous of the method <tt>getStrainTransformationMatrix(IMatrix eigenVectors)</tt> adapted to enhanced tensorial
   * formulations. While the aforementioned method is used to get the transformation matrix of a whole generalized
   * tensor, this method returns the trasformation matrix of one of its sub-tensors, from the global system to a local
   * system, identified by a set of eigenvectors.
   * @param eigenVectors the eigenvectors matrix
   * @param n the sub-matrix index
   * @return the transformation matrix between global and local system
   */
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the rotation matrix for a frame in the space.
   * @param dl The matrix containing the values of shape function derived and evalueted in provided points.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the translation matrix for a frame in the space.
   * @param dl The matrix containing the values of shape function derived and evalueted in provided points.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the angles necessaries to rotate the element local values in the space.
   * @param dl The matrix containing the values of shape function derived and evalueted in provided points.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    return new double[3];
  }

  /**
   * Returns the labels of this analysis model degrees of freedom.
   * @return the labels of this analysis model degrees of freedom.
   */
  public abstract StringPointValues getDofLabels();

  /**
   * Returns the labels of this analysis model degrees of freedom.
   * @param n The number of nodes.
   * @return the labels of this analysis model degrees of freedom.
   */
  public abstract ArrayList<StringPointValues> getDofLabels(int n);

  /**
   * Returns the number of degrees of freedom.
   * @param n The number of nodes.
   * @return the number of degrees of freedom.
   */
  public abstract int getNumberOfDof(int n);

  /**
   * Returns the number of degrees of freedom.
   * @param s The DOF label string.
   * @param nDof The number of DOF of an specified node (elements which have different dofs per nodes. ex: Heterosis
   *          elements).
   * @return the index of the DOF label.
   */
  public abstract int getDofIndex(String s, int nDof);

  /**
   * Checks if the analysismodel contains a DOF label.
   * @param d The dof label to be checked.
   * @return Returns true if the analysis model contains the DOf label
   */
  public abstract boolean containsDofLabel(String d);

  // Methods for invariants

  /**
   * Returns the Lame's First Parameter.
   * @param e elastic modulus
   * @param v Poisson
   * @return Lame's First Parameter
   */
  public double getLamesFirstParameter(double e, double v) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the shear modulus (Lame's Second Parameter).
   * @param e elastic modulus
   * @param v Poisson
   * @return Lame's Second Parameter
   */
  public double getLamesSecondParameter(double e, double v) {
    double g = e / (2 * (1.0 + v));
    return g;
  }

  /**
   * Returns the second invariant of deviatoric stress of a given stress tensor.
   * @param s The stress tensor.
   * @return the second invariant of deviatoric stress of a given stress tensor.
   */
  public double getJ2(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the derivative of the second invariant of deviatoric stresses w.r.t. the stress components.
   * @param s The stress tensor.
   * @return The derivative of the second invariant of deviatoric stresses.
   */
  public IVector getdJ2dSig(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the third invariant of deviatoric stress of a given stress tensor.
   * @param s The stress tensor.
   * @return the third invariant of deviatoric stress of a given stress tensor.
   */
  public double getJ3(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the derivative of the third invariant of deviatoric stresses w.r.t. the stress components.
   * @param s The stress tensor.
   * @return The derivative of the third invariant of deviatoric stresses.
   */
  public IVector getdJ3dSig(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the first invariant of stress of a given stress tensor.
   * @param s The stress tensor.
   * @return the first invariant of stress of a given stress tensor.
   */
  public double getI1(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the derivative of the first invariant of stresses w.r.t. the stress components.
   * @param s The stress tensor.
   * @return The derivative of the first invariant of stresses.
   */
  public IVector getdI1dSig(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the second invariant of stress of a given stress tensor.
   * @param s The stress tensor.
   * @return the first invariant of stress of a given stress tensor.
   */
  public double getI2(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the derivative of the second invariant of stresses w.r.t. the stress components.
   * @param s The stress tensor.
   * @return The derivative of the second invariant of stresses.
   */
  public IVector getdI2dSig(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the third invariant of stress of a given stress tensor.
   * @param s The stress tensor.
   * @return the third invariant of stress of a given stress tensor.
   */
  public double getI3(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the derivative of the third invariant of stresses w.r.t. the stress components.
   * @param s The stress tensor.
   * @return The derivative of the third invariant of stresses.
   */
  public IVector getdI3dSig(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Principal Dual Internal Variables.
   * @param s The vector containing the dual internal variables.
   * @return the Principal Dual Internal Variables.
   */
  public IVector getPrincipalDualInternalVariables(IVector s) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  // Methods for tensorial analysis

  /**
   * Returns the non zero internal variables tensor that performs in one point.
   * @param a The IVector containing internal variables of the point.
   * @param b The Material that will be used to obtain material properties.
   * @return The internal variable tensor.
   */
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the vector containing the internal variables to one of the tensors of internal variables. The generalized
   * tensor of internal variables is represented by a second-order tensor, with dimension dependent on the considered
   * generalized continuum.
   * @param a The IVector containing the internal variables.
   * @param b The matrix of material properties.
   * @param n The index that identifies the internal variables tensor.
   * @return The IMatrix representing the tensor of internal variables.
   */
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the non zero internal dual variables tensor that performs in one point.
   * @param a The IVector containing dual internal variables of the point.
   * @param b The Material that will be used to obtain material properties.
   * @return The IVector according this Analysis Model.
   */
  public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the vector containing the dual internal variables to one of the tensors of dual internal variables. The
   * generalized tensor of dual internal variables is represented by a second-order tensor, with dimension dependent on
   * the considered generalized continuum.
   * @param a The IVector containing the dual internal variables.
   * @param n The index that identifies the dual internal variables tensor.
   * @return The IMatrix representing the tensor of dual internal variables.
   */
  public IMatrix getDualInternalVariablesTensor(IVector a, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the vector containing internal variables to a vector(6).
   * @param a The IVector containing internal variables of the point.
   * @return The IVector(6) according this Analysis Model.
   */
  public IVector expandVector(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the vector(6) to the vector containing internal variables.
   * @param a The IVector(6) containing internal variables of the point.
   * @return The IVector according this Analysis Model.
   */
  public IVector reducedVector(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands a matrix with the lines and columns corresponding to the dual internal variables of this analysis model to
   * a matrix 6x6 (solid case with symmetry).
   * @param a The matrix with the lines and columns corresponding to the dual internal variables.
   * @return The matrix 6x6 (solid case with symmetry).
   */
  public IMatrix expandMatrix(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands a matrix with the lines and columns corresponding to the dual internal variables of this analysis model to
   * a matrix 6x6 (solid case with symmetry).
   * @param a The matrix with the lines and columns corresponding to the dual internal variables.
   * @return The Tensor (solid case with symmetry).
   */

  public Tensor expandToTensor(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the matrix 6x6 (solid case with symmetry) to a matrix with the lines and columns corresponding to the dual
   * internal variables.
   * @param a The matrix(6x6).
   * @return The matrix according this Analysis Model.
   */
  public IMatrix reducedMatrix(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the dual internal variables operator in accordance with the Analysis Model to a matrix(6x6).
   * @param a The dual internal variables operator corresponding to the Analysis Model.
   * @return The dual internal variables operator represented in a matrix(6x6).
   */
  public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the matrix(6x6) representing to the dual internal variables operator.
   * @param a The matrix(6x6) representing to the dual internal variables operator.
   * @return The dual internal variables operator according this Analysis Model.
   */
  public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the vector containing the active internal variables to a tensor, containing only the energetically active
   * variables. The tensor of active internal variables is represented by a second-order tensor, with dimension
   * dependent on the considered continuum model (3 for a classic continuum).
   * @param a The IVector containing the active internal variables.
   * @return The IMatrix representing the tensor of active internal variables.
   */
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * METHOD FOR GENERALIZED CONTINUA Expands the vector containing the active internal variables to one of the tensors
   * of energetically active internal variables of the considered generalized continuum. Such object is represented by a
   * second order tensor with dimension dependent on the specific operator of the considered generalized continuum.
   * @param a The IVector containing the active internal variables.
   * @param n The index that identifies the internal variables tensor.
   * @return The IMatrix representing one of the tensors of active internal variables of the considered generalized
   *         continuum.
   */
  public IMatrix getActiveInternalVariablesTensor(IVector a, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the vector containing internal dual variables to a tensor(3x3), only with the energetically active
   * variables.
   * @param a The IVector containing internal dual variables of the point.
   * @return The IMatrix(3x3) according this Analysis Model.
   */
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Expands the vector containing the active dual internal variables to one of the tensors of energetically active dual
   * internal variables of the considered generalized continuum. Such object is represented by a second order tensor
   * with dimension dependent on the specific operator of the considered generalized continuum.
   * @param a The IVector containing the active dual internal variables.
   * @param n The index that identifies the dual internal variables tensor.
   * @return The IMatrix representing one of the tensors of active dual internal variables of the considered generalized
   *         continuum.
   */
  public IMatrix getActiveDualInternalVariablesTensor(IVector a, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the tensor(3x3) to a vector containing internal variables, only with the energetically active variables.
   * For the enhanced tensorial formulations it reduces the generalized tensor to a vector, according to the analysis
   * model.
   * @param a The IMatrix containing internal variables of the point.
   * @return The IVector according this Analysis Model.
   */
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * METHOD FOR GENERALIZED CONTINUA Reduces the generalized tensor containing the internal variables to one of the
   * vectors containing only the energetically active internal variables, according to the analysis model.
   * @param a The IMatrix representing the generalized tensor of internal variables.
   * @param n The index that identifies the considered vector.
   * @return The IVector containing the energetically active internal variables of this analysis model.
   */
  public IVector getActiveInternalVariablesVector(IMatrix a, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the tensor(3x3) to a vector containing dual internal variables, only with the energetically active
   * variables.
   * @param a The IMatrix containing internal dual variables of the point.
   * @return The IVector according this Analysis Model.
   */
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the generalized tensor containing the dual internal variables to one of the vectors containing only the
   * energetically active dual internal variables, according to the analysis model.
   * @param a The IMatrix representing the generalized tensor of dual internal variables.
   * @param n The index that identifies the considered vector.
   * @return The IVector containing the energetically active dual internal variables of this analysis model.
   */
  public IVector getActiveDualInternalVariablesVector(IMatrix a, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Transforms the Tensor(3x3) into a vector(6) containing internal variables, also the energetically inactive ones.
   * @param a The IMatrix(3x3) containing internal variables of the point.
   * @param b The Material that will be used to obtain material properties.
   * @return The IVector(6) according this Analysis Model.
   */
  public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Reduces the generalized tensor containing the internal variables to one of the vectors containing the internal
   * variables, according to the analysis model.
   * @param a The IMatrix representing the generalized tensor of internal variables.
   * @param b The matrix of material properties.
   * @param n The index that identifies the considered vector.
   * @return The IVector containing the internal variables of this analysis model.
   */
  public IVector getGeneralizedInternalVariablesVector(IMatrix a, IMatrix b, int n) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Transforms the Tensor(2) into a vector(6) containing dual internal variables, also the energetically inactive ones.
   * @param a The IMatrix(3x3) containing dual internal variables of the point.
   * @param b The Material that will be used to obtain material properties.
   * @return The IVector(6) according this Analysis Model.
   */
  public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  // Methods for nonlinear analysis
  /**
   * Returns the Non-Linear Internal Variable Operator matrix related to analysis model type (Ex: matrix B).
   * @param d The matrix containing local derivates of shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions in natural coordinates.
   * @param c The matrix containing nodal coordinates in cartesian system.
   * @return The matrix representing the transformation between internal variable and state variable (B)
   */
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Modifies matrix of the Non-Linear Internal Variable Operator for the analysis model type.
   * @param e The matrix representing the transformation between internal variable and state variable (B).
   * @param p The matrix of material properties.
   * @return The matrix B modified.
   */
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the dual internal variables matrix for a point used in non-linear analysis.
   * @param a The IVector containing dual internal variables in the point.
   * @return The dual internal variables matrix for a point used in non-linear analysis.
   */
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Almansi Internal Variables.
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return the Almansi Internal Variables
   */
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Almansi Internal Variables.
   * @param d The matrix containing derivates of the shape functions.
   * @param d2 The matrix containing local second derivates of shape functions.
   * @param n The vector containing shape functions.
   * @param c The matrix containing nodal coordinates.
   * @param u The vector containing the nodal state variables
   * @return the Almansi Internal Variables
   */
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the local Cartesian nodal coordinates matrix.
   * @param cn The Global Cartesian nodal coordinates matrix
   * @return The local Cartesian nodal coordinates matrix.
   */
  public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
    return cn;
  }

  /**
   * Checks if an given analysismodel is combinable with this analysis model.
   * @param am The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this analysis model.
   */
  public boolean isCombinable(AnalysisModel am) {
    boolean b = false;
    StringPointValues dofLables = this.getDofLabels();
    for (int i = 0; i < dofLables.getSize(); i++) {
      String dof = dofLables.getStringPointValue(i);
      b = false;
      if (am.containsDofLabel(dof)) {
        b = true;
      } else {
        return false;
      }
    }
    return b;
  }

  /**
   * Generates a list of the analysis models that combine with a given analysis model.
   * @param am The given analysis model
   * @return An array with the analysis models that combine with the given analysis model
   */
  public static ArrayList<AnalysisModel> getCombinables(AnalysisModel am) {
    ArrayList<AnalysisModel> amModelList = new ArrayList<AnalysisModel>();
    ArrayList<AnalysisModel> all = AnalysisModel.getInstanciables();
    amModelList.add(am); // the fist one is the AnalysisModel am
    for (int i = 0; i < all.size(); i++) {
      AnalysisModel a = all.get(i);
      if (a.isCombinable(am) && !(a.getLabel().equals(am.getLabel()))) {
        amModelList.add(a);
      }
    }
    return amModelList;
  }

  /**
   * Generates a list of the INSANE solid analysis models.
   * @return An array with the INSANE solid analysis models
   */
  public static ArrayList<AnalysisModel> getSolids() {
    ArrayList<AnalysisModel> amModelList = new ArrayList<AnalysisModel>();
    amModelList.add(new Solid());
    return amModelList;
  }

  /**
   * Generates a list of the INSANE plane analysis models.
   * @return An array with the INSANE plane analysis models
   */
  public static ArrayList<AnalysisModel> getPlanes() {
    ArrayList<AnalysisModel> amModelList = new ArrayList<AnalysisModel>();
    amModelList.add(new Axisymmetric());
    amModelList.add(new BfsKirchhoffPlate());
    amModelList.add(new CkzKirchhoffPlate());
    amModelList.add(new CowperKirchhoffPlate());
    amModelList.add(new Heterosis());
    amModelList.add(new MzcKirchhoffPlate());
    amModelList.add(new MicroPolarPlaneStress());
    amModelList.add(new ContactPlanePlane());
    amModelList.add(new ContactPlaneSolid());
    amModelList.add(new PlaneStrain());
    amModelList.add(new PlaneStress());
    amModelList.add(new PolarPlaneStrain());
    amModelList.add(new PolarPlaneStress());
    amModelList.add(new ReissnerMindlinPlate());
    return amModelList;
  }

  /**
   * Generates a list of the INSANE line analysis models.
   * @return An array with the INSANE line analysis models
   */
  public static ArrayList<AnalysisModel> getLines() {
    ArrayList<AnalysisModel> amModelList = new ArrayList<AnalysisModel>();
    amModelList.add(new Beam());
    amModelList.add(new EulerSpaceFrame());
    amModelList.add(new Grid());
    amModelList.add(new Line1D());
    amModelList.add(new Line2D());
    amModelList.add(new Line3D());
    amModelList.add(new ContactPointLine());
    amModelList.add(new ContactPointPlane());
    amModelList.add(new ContactPointSolid());
    amModelList.add(new ContactLinePlane());
    amModelList.add(new ContactLineSolid());
    amModelList.add(new PlaneFrame());
    amModelList.add(new PlaneTruss());
    amModelList.add(new SpaceFrame());
    amModelList.add(new SpaceTruss());
    amModelList.add(new TimoshenkoSpaceFrame());
    return amModelList;
  }

  /**
   * Returns a list with all instanciable analysis models.
   * @return A list with all instanciable analysis models.
   */
  public static ArrayList<AnalysisModel> getInstanciables() {
    ArrayList<AnalysisModel> iams = new ArrayList<AnalysisModel>();
    iams.add(new Axisymmetric());
    iams.add(new Beam());
    iams.add(new BfsKirchhoffPlate());
    iams.add(new CkzKirchhoffPlate());
    iams.add(new CowperKirchhoffPlate());
    iams.add(new EulerSpaceFrame());
    iams.add(new Grid());
    iams.add(new Heterosis());
    iams.add(new Line1D());
    iams.add(new Line2D());
    iams.add(new Line2DPlaneStressMfree());
    iams.add(new Line3D());
    iams.add(new ContactPointLine());
    iams.add(new ContactPointPlane());
    iams.add(new ContactPointSolid());
    iams.add(new ContactLinePlane());
    iams.add(new ContactLineSolid());
    iams.add(new ContactPlanePlane());
    iams.add(new ContactPlaneSolid());
    iams.add(new MzcKirchhoffPlate());
    iams.add(new MicroPolarPlaneStress());
    iams.add(new PlaneFrame());
    iams.add(new PlaneStrain());
    iams.add(new PlaneStress());
    iams.add(new PlaneTruss());
    iams.add(new PolarPlaneStrain());
    iams.add(new PolarPlaneStress());
    iams.add(new ReissnerMindlinPlate());
    iams.add(new Solid());
    iams.add(new SpaceFrame());
    iams.add(new SpaceTruss());
    iams.add(new TimoshenkoSpaceFrame());
    return iams;
  }

  /**
   * The method is a factory of the INSANE analysis models.
   * @param s an string Identifying an analysis model.
   * @return a instance of an specified analysis model.
   */
  public static AnalysisModel createInstance(String s) {
    if (s.equals(PlaneStressPhaseFieldStaggeredSolver.class.getSimpleName())) {
      return new PlaneStressPhaseFieldStaggeredSolver();
    }
    if (s.equals(PlaneStrainPhaseFieldStaggeredSolver.class.getSimpleName())) {
      return new PlaneStrainPhaseFieldStaggeredSolver();
    }
    if (s.equals(PlaneStressPhaseFieldMonolithicSolver.class.getSimpleName())) {
      return new PlaneStressPhaseFieldMonolithicSolver();
    }
    if (s.equals(PlaneStrainPhaseFieldMonolithicSolver.class.getSimpleName())) {
        return new PlaneStrainPhaseFieldMonolithicSolver();
      }
    if (s.equals(Axisymmetric.class.getSimpleName())) {
      return new Axisymmetric();
    }
    if (s.equals(AxisymmetricMfree.class.getSimpleName())) {
      return new AxisymmetricMfree();
    }
    if (s.equals(Beam.class.getSimpleName())) {
      return new Beam();
    }
    if (s.equals(BemHeatTransfer2D.class.getSimpleName())) {
      return new BemHeatTransfer2D();
    }
    if (s.equals(BemPlaneStrain.class.getSimpleName())) {
      return new BemPlaneStrain();
    }
    if (s.equals(BemPlaneStress.class.getSimpleName())) {
      return new BemPlaneStress();
    }
    if (s.equals(BemSolidElasticity.class.getSimpleName())) {
      return new BemSolidElasticity();
    }
    if (s.equals(BemPlateReissnerMindlin.class.getSimpleName())) {
      return new BemPlateReissnerMindlin();
    }
    if (s.equals(BfsKirchhoffPlate.class.getSimpleName())) {
      return new BfsKirchhoffPlate();
    }
    if (s.equals(ContactPointLine.class.getSimpleName())) {
      return new ContactPointLine();
    }
    if (s.equals(ContactPointPlane.class.getSimpleName())) {
      return new ContactPointPlane();
    }
    if (s.equals(ContactPointSolid.class.getSimpleName())) {
      return new ContactPointSolid();
    }
    if (s.equals(ContactLinePlane.class.getSimpleName())) {
      return new ContactLinePlane();
    }
    if (s.equals(ContactLineSolid.class.getSimpleName())) {
      return new ContactLineSolid();
    }
    if (s.equals(ContactPlanePlane.class.getSimpleName())) {
      return new ContactPlanePlane();
    }
    if (s.equals(ContactPlaneSolid.class.getSimpleName())) {
      return new ContactPlaneSolid();
    }
    if (s.equals(CkzKirchhoffPlate.class.getSimpleName())) {
      return new CkzKirchhoffPlate();
    }
    if (s.equals(CkzPlaneShell.class.getSimpleName())) {
      return new CkzPlaneShell();
    }
    if (s.equals(CowperKirchhoffPlate.class.getSimpleName())) {
      return new CowperKirchhoffPlate();
    }
    if (s.equals(DiscreteKirchhoffQuadrilateralPlate.class.getSimpleName())) {
      return new DiscreteKirchhoffQuadrilateralPlate();
    }
    if (s.equals(DiscreteKirchhoffQuadrilateralShell.class.getSimpleName())) {
      return new DiscreteKirchhoffQuadrilateralShell();
    }
    if (s.equals(DiscreteKirchhoffTriangularPlate.class.getSimpleName())) {
      return new DiscreteKirchhoffTriangularPlate();
    }
    if (s.equals(DiscreteKirchhoffTriangularShell.class.getSimpleName())) {
      return new DiscreteKirchhoffTriangularShell();
    }
    if (s.equals(EulerSpaceFrame.class.getSimpleName())) {
      return new EulerSpaceFrame();
    }
    if (s.equals(GFemLine1D.class.getSimpleName())) {
      return new GFemLine1D();
    }
    if (s.equals(GFemPlaneStrain.class.getSimpleName())) {
      return new GFemPlaneStrain();
    }
    if (s.equals(GFemPlaneStress.class.getSimpleName())) {
      return new GFemPlaneStress();
    }
    if (s.equals(GFemReissnerMindlinPlate.class.getSimpleName())) {
      return new GFemReissnerMindlinPlate();
    }
    if (s.equals(GFemMarguerrePlaneShell.class.getSimpleName())) {
      return new GFemMarguerrePlaneShell();
    }
    if (s.equals(GFemSolid.class.getSimpleName())) {
      return new GFemSolid();
    }
    if (s.equals(GFemTimoSpaceFrame.class.getSimpleName())) {
      return new GFemTimoSpaceFrame();
    }
    if (s.equals(Grid.class.getSimpleName())) {
      return new Grid();
    }
    if (s.equals(HeatTransfer1D.class.getSimpleName())) {
      return new HeatTransfer1D();
    }
    if (s.equals(HeatTransfer2D.class.getSimpleName())) {
      return new HeatTransfer2D();
    }
    if (s.equals(HeatTransfer3D.class.getSimpleName())) {
      return new HeatTransfer3D();
    }
    if (s.equals(HeatTransferAxisymmetric.class.getSimpleName())) {
      return new HeatTransferAxisymmetric();
    }
    if (s.equals(Heterosis.class.getSimpleName())) {
      return new Heterosis();
    }
    if (s.equals(Line1D.class.getSimpleName())) {
      return new Line1D();
    }
    if (s.equals(Line2D.class.getSimpleName())) {
      return new Line2D();
    }
    if (s.equals(Line2DPlaneStressMfree.class.getSimpleName())) {
      return new Line2DPlaneStressMfree();
    }
    if (s.equals(Line3D.class.getSimpleName())) {
      return new Line3D();
    }
    if (s.equals(LineStretch.class.getSimpleName())) {
      return new LineStretch();
    }
    if (s.equals(MarguerrePlaneShell.class.getSimpleName())) {
      return new MarguerrePlaneShell();
    }
    if (s.equals(MarguerrePlate.class.getSimpleName())) {
      return new MarguerrePlate();
    }
    if (s.equals(MzcKirchhoffPlate.class.getSimpleName())) {
      return new MzcKirchhoffPlate();
    }
    if (s.equals(MzcPlaneShell.class.getSimpleName())) {
      return new MzcPlaneShell();
    }
    if (s.equals(MicromorphicMediaPlaneStrain.class.getSimpleName())) {
      return new MicromorphicMediaPlaneStrain();
    }
    if (s.equals(MicromorphicMediaPlaneStress.class.getSimpleName())) {
      return new MicromorphicMediaPlaneStress();
    }
    if (s.equals(MicromorphicMediaSolid.class.getSimpleName())) {
      return new MicromorphicMediaSolid();
    }
    if (s.equals(MicroPolarPlaneStress.class.getSimpleName())) {
      return new MicroPolarPlaneStress();
    }
    if (s.equals(MicroPolarPlaneStressMfree.class.getSimpleName())) {
      return new MicroPolarPlaneStressMfree();
    }
    if (s.equals(MicroPolarPlaneStressMeshfree.class.getSimpleName())) {
      return new MicroPolarPlaneStressMeshfree();
    }
    if (s.equals(MicroPolarPlaneStrain.class.getSimpleName())) {
      return new MicroPolarPlaneStrain();
    }
    if (s.equals(MicroPolarPlaneStrainMeshfree.class.getSimpleName())) {
      return new MicroPolarPlaneStrainMeshfree();
    }
    if (s.equals(PlaneStressPhaseFieldMonolithicSolverMeshfree.class.getSimpleName())) {
      return new PlaneStressPhaseFieldMonolithicSolverMeshfree();
    }
    if (s.equals(PlaneStressPhaseFieldStaggeredSolverMeshfree.class.getSimpleName())) {
      return new PlaneStressPhaseFieldStaggeredSolverMeshfree();
    }
    if (s.equals(PlaneStrainPhaseFieldStaggeredSolverMeshfree.class.getSimpleName())) {
      return new PlaneStrainPhaseFieldStaggeredSolverMeshfree();
    }
    if (s.equals(PlaneFrame.class.getSimpleName())) {
      return new PlaneFrame();
    }
    if (s.equals(PlaneStrain.class.getSimpleName())) {
      return new PlaneStrain();
    }
    if (s.equals(PlaneStrainMfree.class.getSimpleName())) {
      return new PlaneStrainMfree();
    }
    if (s.equals(PlaneStrainMeshfree.class.getSimpleName())) {
      return new PlaneStrainMeshfree();
    }
    if (s.equals(PlaneStrainSmearedCracking.class.getSimpleName())) {
      return new PlaneStrainSmearedCracking();
    }
    if (s.equals(PlaneStress.class.getSimpleName())) {
      return new PlaneStress();
    }
    if (s.equals(PlaneStressMfree.class.getSimpleName())) {
      return new PlaneStressMfree();
    }
    if (s.equals(PlaneStressMeshfree.class.getSimpleName())) {
      return new PlaneStressMeshfree();
    }
    if (s.equals(HpCloudPlaneStrain.class.getSimpleName())) {
      return new HpCloudPlaneStrain();
    }
    if (s.equals(HpCloudPlaneStress.class.getSimpleName())) {
      return new HpCloudPlaneStress();
    }
    if (s.equals(PlaneStressMicroplane.class.getSimpleName())) {
      return new PlaneStressMicroplane();
    }
    if (s.equals(PlaneTruss.class.getSimpleName())) {
      return new PlaneTruss();
    }
    if (s.equals(PolarPlaneStrain.class.getSimpleName())) {
      return new PolarPlaneStrain();
    }
    if (s.equals(PolarPlaneStrainMicroplane.class.getSimpleName())) {
      return new PolarPlaneStrainMicroplane();
    }
    if (s.equals(PolarPlaneStress.class.getSimpleName())) {
      return new PolarPlaneStress();
    }
    if (s.equals(PolarPlaneStressMicroplane.class.getSimpleName())) {
      return new PolarPlaneStressMicroplane();
    }
    if (s.equals(ReissnerMindlinPlaneShell.class.getSimpleName())) {
      return new ReissnerMindlinPlaneShell();
    }
    if (s.equals(ReissnerMindlinPlate.class.getSimpleName())) {
      return new ReissnerMindlinPlate();
    }
    if (s.equals(Solid.class.getSimpleName())) {
      return new Solid();
    }
    if (s.equals(SolidMfree.class.getSimpleName())) {
      return new SolidMfree();
    }
    if (s.equals(HpCloudSolid.class.getSimpleName())) {
      return new HpCloudSolid();
    }
    if (s.equals(SpaceFrame.class.getSimpleName())) {
      return new SpaceFrame();
    }
    if (s.equals(SpaceTruss.class.getSimpleName())) {
      return new SpaceTruss();
    }
    if (s.equals(StretchPolarPlaneStrain.class.getSimpleName())) {
      return new StretchPolarPlaneStrain();
    }
    if (s.equals(StretchPolarPlaneStrainMicroplane.class.getSimpleName())) {
      return new StretchPolarPlaneStrainMicroplane();
    }
    if (s.equals(StretchPolarPlaneStress.class.getSimpleName())) {
      return new StretchPolarPlaneStress();
    }
    if (s.equals(StretchPolarPlaneStressMicroplane.class.getSimpleName())) {
      return new StretchPolarPlaneStressMicroplane();
    }
    if (s.equals(TimoshenkoSpaceFrame.class.getSimpleName())) {
      return new TimoshenkoSpaceFrame();
    }
    if (s.equals(EmbeddedBond.class.getSimpleName())) {
      return new EmbeddedBond();
    }
    if (s.equals(PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain.class.getSimpleName())) {
        return new PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain();
    }
    if (s.equals(PlaneStrainTotalLagrangianGreenLagrangeStrain.class.getSimpleName())) {
        return new PlaneStrainTotalLagrangianGreenLagrangeStrain();
    }
    if (s.equals("CompositeReinforcedConcrete_PlaneStress")) {
      CompositeReinforcedConcrete am = new CompositeReinforcedConcrete();
      am.setParentAnalysisModel(new PlaneStress());
      am.setLabel(s);
      return am;

    }

    if (s.equals("CompositeReinforcedConcrete_PlaneStrain")) {
      CompositeReinforcedConcrete am = new CompositeReinforcedConcrete();
      am.setParentAnalysisModel(new PlaneStrain());
      am.setLabel(s);
      return am;
    }
    if (s.equals("CompositeReinforcedConcrete_Solid")) {
      CompositeReinforcedConcrete am = new CompositeReinforcedConcrete();
      am.setParentAnalysisModel(new Solid());
      am.setLabel(s);
      return am;
    }

    return null;
  }

  /**
   * Get temperature affected internal variables.
   * @return boolean point values
   */
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    return null;
  }

  /**
   * The method checks, by singularity of acoustical tensor, if the strain localization phenomenon occurs in a provided
   * point.
   * @param ct The tangent constitutive matrix in a provided point.
   * @return True if the strain localization phenomenon occurs in a provided point.
   */
  public boolean checksStrainLocalization(IMatrix ct) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Return the bulk modulus of a material accoding to this analysis model. The present method referes to a general
   * three-dimensional case, with K = E / 3(1-2V) This method must be overrided in case of reduced analysis models.
   * @param elasticity The elastic modulus of the material
   * @param poisson the Poisson's modulus of the material
   * @return The bulk modulus of the material
   */
  public double getBulkModulus(double elasticity, double poisson) {
    double k = elasticity / 3.0 / (1.0 - 2.0 * poisson);
    return k;
  }

  /**
   * Returns the fourth-order volumetric projection tensor, according to the analysis model.
   * @return The fourth-order volumetric projection tensor
   */
  public Tensor getVolumetricProjector() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the fourth-order deviatoric projection tensor, according to the analysis model.
   * @return The fourth-order deviatoric projection tensor
   */
  public Tensor getDeviatoricProjector() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the fourth-order skew-symmetric deviatoric projection tensor, according to the analysis model.
   * @return The fourth-order skew-symmetric deviatoric projection tensor
   */
  public Tensor getSkewDeviatoricProjector() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  public IMatrix getFsInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }

  public IMatrix getActiveGradDeformationTensor(IVector a) {
    // TODO Auto-generated method stub
    return null;
  }
}

