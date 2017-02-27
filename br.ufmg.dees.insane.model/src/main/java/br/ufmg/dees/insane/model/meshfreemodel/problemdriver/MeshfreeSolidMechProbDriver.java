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
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.problemdriver.SolidMech;
import br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain.QuadratureDomain;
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
public class MeshfreeSolidMechProbDriver extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "MeshfreeSolidMechProbDriver";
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

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver#getC(br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain)
   */
  @Override
  public IMatrix getC(SupportDomain sd, QuadratureDomain qd) throws Exception {
    
    //The number of DOFs of the support domain, defining the size of the stiffness matrix
    int numberOfDegreesOfFreedom = sd.getNumberOfDegreesOfFreedom();
    
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    
    //The shape functions and their derivatives
    IVector shapeFunctions = (IVector) sd.getDegeneration()
        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    IMatrix derivedShapeFunctions = (IMatrix) sd.getDegeneration()
        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE);
    IMatrix secondDerivedShapeFunctions = (IMatrix) sd.getDegeneration()
        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SECOND_DERIVATIVE);
    
    //The nodal cartesian coordinates of the support domain
    //TODO
//    IMatrix cartesianNodalCoordsMatrix = qd.getLocalCartesianNodalCoordsMatrix();
    IMatrix cartesianVerticesCoordsMatrix = qd.getGlobalCartesianVerticesCoordsMatrix();
    
    //The transformation matrix of the support domain between local and global axes
    //TODO
    IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(derivedShapeFunctions, cartesianVerticesCoordsMatrix);
    
    //The internal variables operator
    IMatrix matrixB = sd.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunctions, 
        secondDerivedShapeFunctions, shapeFunctions);
    //Modify the matrix B with proper material parameters, if necessary
    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
    matrixB.mul(matrixT);
    
    //The constitutive matrix
    IMatrix matrixC = sd.getDegeneration().mountC();
    
    IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
    k1.mulTransposeLeft(matrixB, matrixC);
    stiffnessMatrix.mul(k1, matrixB);
    
    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * (e.g., the thickness of a plane model).
     */
    double intFactor = sd.getAnalysisModel().getIntegrationFactor(shapeFunctions, cartesianVerticesCoordsMatrix,
        sd.getDegeneration().getGeometricProperties());
    
    //The integration weight of the degeneration associated to the support domain
    double weight = sd.getDegeneration().getRepresentation().getWeight();
    
    //The Jacobian of transformation of the quadrature cell
//    double jac = sd.getAnalysisModel().getJacobianTransformation(derivedShapeFunctions, cartesianNodalCoordsMatrix);
    double jac = qd.getJacobianTransformation();
    /*
     * The integration factor associated to the kind of integration cell. 
     * Is different from one only for triangular (1/2) and tetrahedral (1/6)
     * cells (i.e., the ones that use area or volume coordinates)?
     */
    double coeff = qd.getCoordIntegrationFactor();
    
    stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
    
    return stiffnessMatrix;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver#getE(br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain)
   */
  @Override
  public IVector getE(SupportDomain sd) {
    // TODO Auto-generated method stub
    return super.getE(sd);
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver#getF(br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain)
   */
  @Override
  public IVector getF(SupportDomain sd) {
    // TODO Auto-generated method stub
    return super.getF(sd);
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
