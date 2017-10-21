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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.meshfreeequivalentvalues.MeshfreeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.problemdriver.SolidMech;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a solid mechanics problem driver 
 * for a meshfree model.
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class MeshfreeSolidMech extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "MeshfreeSolidMech";
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver#getA(br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain)
   */
  @Override
  public IMatrix getA(SupportDomain sd) {
    // TODO Auto-generated method stub
    return super.getA(sd);
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver#getB(br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain)
   */
  @Override
  public IMatrix getB(SupportDomain sd) {
    // TODO Auto-generated method stub
    return super.getB(sd);
  }

  @Override
  public IMatrix getC(SupportDomain sd, IntegrationCell intCell) throws Exception {

    //The number of DOFs of the support domain, defining the size of the stiffness matrix
    int numberOfDegreesOfFreedom = sd.getNumberOfDegreesOfFreedom();

    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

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
    IMatrix matrixC = sd.getDegeneration().mountC();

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
  public IVector getE(SupportDomain sd, DiscreteDomainValue domainValue, int ipCounter) {

    /*
     * Creating an instance of the class MeshfreeEquivalentNodalValue depending on the 
     * type of value defined by the variable domainValue.
     */
    MeshfreeEquivalentNodalValue eqNodalValue = MeshfreeEquivalentNodalValue.createInstance(domainValue.getNature());
    eqNodalValue.setSd(sd);
    eqNodalValue.setDomainValue(domainValue);
    eqNodalValue.setIpCounter(ipCounter);

    return eqNodalValue.getEquivalentNodalValues();
  }

  @Override
  public IVector getF(SupportDomain sd, IntegrationCell intCell) throws Exception {
    //Initialization of the vector 
    IVector internalForces = new IVector(sd.getNumberOfDegreesOfFreedom());
    
    //The shape functions matrix
    IMatrix shape = (IMatrix) sd.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    
    //The matrix of nodal coordinates
    IMatrix coords = sd.getLocalCartesianNodalCoordsMatrix();
    
    //The transformation matrix
//    IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(shape, intCell.getGlobalCartesianVerticesCoordsMatrix());
    
    //Mounting the internal variables operator
    IMatrix matrixB = sd.getAnalysisModel().getMeshfreeInternalVariablesOperator(shape, coords);
    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
//    matrixB.mul(matrixT);
    matrixB.transpose();
    
    //An auxiliary vector
    IVector f = new IVector(sd.getNumberOfDegreesOfFreedom());
    
    //Filling the vector f with the product between the transpose of the matrix B and the stress vector
    f.mul(matrixB, sd.getDegenerationDualInternalVariables());
    
    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * and on the analysis model (e.g., the thickness of a plane model).
     */
    //TODO Only the axisymmetric models use the nodes/vertices coordinates
    double intFactor = sd.getAnalysisModel().getMeshfreeIntegrationFactor(shape, 
        coords, sd.getDegeneration().getGeometricProperties());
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
    
    f.scale(intFactor * weight * jac * coeff);
    
    internalForces.add(f);
    
    return internalForces;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver#isCombinable(br.ufmg.dees.insane.analysismodel.AnalysisModel)
   */
  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

}
