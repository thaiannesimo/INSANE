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

package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A problem driver for a physically non-linear meshfree problem.
 * @author Lapo Gori
 * @since september 2017
 *
 */
public class PhysicallyNonlinearMeshfreeSolidMech extends MeshfreeSolidMech {

  private static final long serialVersionUID = 1L;

  /**
   * Default constructor.
   */
  public PhysicallyNonlinearMeshfreeSolidMech() {
    super();
  }

  @Override
  public String getLabel() {
    return "PhysicallyNonlinearMeshfreeSolidMech";
  }

  @Override
  public IMatrix getIncrementalC(SupportDomain sd, IntegrationCell intCell) throws Exception {

    //The number of DOFs of the support domain, defining the size of the stiffness matrix
    int numberOfDegreesOfFreedom = sd.getNumberOfDegreesOfFreedom();

    //The shape functions and their derivatives
    IMatrix shapeFunctions = (IMatrix) sd.getDegeneration()
        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

    /*
     * The cartesian coordinates of the nodes of this support domain 
     */
    IMatrix cartesianNodalCoordsMatrix = sd.getLocalCartesianNodalCoordsMatrix();

    /*
     * The transformation matrix of the integration cell between local and global axes. It 
     * should be obtained calling the proper method in the analysis model of the integration 
     * cell. 
     */
//    IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(shapeFunctions, 
//        intCell.getGlobalCartesianVerticesCoordsMatrix());

    //The internal variables operator
    IMatrix matrixB = sd.getAnalysisModel().getMeshfreeInternalVariablesOperator(shapeFunctions, 
        cartesianNodalCoordsMatrix);

    //Modify the matrix B with proper material parameters, if necessary
    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
//    matrixB.mul(matrixT);

    //The constitutive matrix
    IMatrix matrixC = sd.getDegeneration().mountCt();
    
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
    k1.mulTransposeLeft(matrixB, matrixC);
    stiffnessMatrix.mul(k1, matrixB);

    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * and on the analysis model (e.g., the thickness of a plane model).
     */
    //TODO Only the axisymmetric models use the nodes/vertices coordinates
    double intFactor = sd.getAnalysisModel().getMeshfreeIntegrationFactor(shapeFunctions, 
        cartesianNodalCoordsMatrix, sd.getDegeneration().getGeometricProperties());
    //    double intFactor = sd.getAnalysisModel().getIntegrationFactor(sd.getDegeneration()
    //        .getGeometricProperties());

    //The integration weight of the degeneration associated to the support domain
    double weight = sd.getDegeneration().getRepresentation().getWeight();

    //The Jacobian of transformation of the integration cell
    double jac = intCell.getJacobianTransformation(sd.getDegeneration());
    /*
     * The integration factor associated to the kind of integration cell. 
     * Is different from one only for triangular (1/2) and tetrahedral (1/6)
     * cells (i.e., the ones that use area or volume coordinates)?
     */
    double coeff = intCell.getCoordIntegrationFactor();

    stiffnessMatrix.scale(weight * jac * intFactor * coeff);

    return stiffnessMatrix;
  }

  @Override
  public IMatrix getTotalC(SupportDomain sd, IntegrationCell intCell) throws Exception {

    //The number of DOFs of the support domain, defining the size of the stiffness matrix
    int numberOfDegreesOfFreedom = sd.getNumberOfDegreesOfFreedom();

    //The shape functions and their derivatives
    IMatrix shapeFunctions = (IMatrix) sd.getDegeneration()
        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

    /*
     * The cartesian coordinates of the nodes of this support domain 
     */
    IMatrix cartesianNodalCoordsMatrix = sd.getLocalCartesianNodalCoordsMatrix();

    /*
     * The transformation matrix of the integration cell between local and global axes. It 
     * should be obtained calling the proper method in the analysis model of the integration 
     * cell. 
     */
//    IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(shapeFunctions, 
//        intCell.getGlobalCartesianVerticesCoordsMatrix());

    //The internal variables operator
    IMatrix matrixB = sd.getAnalysisModel().getMeshfreeInternalVariablesOperator(shapeFunctions, 
        cartesianNodalCoordsMatrix);

    //Modify the matrix B with proper material parameters, if necessary
    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
//    matrixB.mul(matrixT);

    //The constitutive matrix
    IMatrix matrixC = sd.getDegeneration().mountCs();

    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    
    IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
    k1.mulTransposeLeft(matrixB, matrixC);
    stiffnessMatrix.mul(k1, matrixB);

    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * and on the analysis model (e.g., the thickness of a plane model).
     */
    //TODO Only the axisymmetric models use the nodes/vertices coordinates
    double intFactor = sd.getAnalysisModel().getMeshfreeIntegrationFactor(shapeFunctions, 
        cartesianNodalCoordsMatrix, sd.getDegeneration().getGeometricProperties());
    //    double intFactor = sd.getAnalysisModel().getIntegrationFactor(sd.getDegeneration()
    //        .getGeometricProperties());

    //The integration weight of the degeneration associated to the support domain
    double weight = sd.getDegeneration().getRepresentation().getWeight();

    //The Jacobian of transformation of the integration cell
    double jac = intCell.getJacobianTransformation(sd.getDegeneration());
    /*
     * The integration factor associated to the kind of integration cell. 
     * Is different from one only for triangular (1/2) and tetrahedral (1/6)
     * cells (i.e., the ones that use area or volume coordinates)?
     */
    double coeff = intCell.getCoordIntegrationFactor();

    stiffnessMatrix.scale(weight * jac * intFactor * coeff);

    return stiffnessMatrix;
  }

}
