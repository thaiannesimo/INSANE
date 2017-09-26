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
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a solid mechanics problem driver 
 * for smoothed point interpolation methods in a plane 
 * problem.
 * 
 * <p>At the moment it works only for plane problems. 
 * //TODO
 * 
 * @author Lapo Gori
 * @since june 2017
 */
public class SmoothedPim extends MeshfreeSolidMech {

  private static final long serialVersionUID = 1L;
  
  @Override
  public IMatrix getC(SmoothingDomain smoothDom) throws Exception {
   
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    
    //The smoothed internal variables operator
    IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
    
    //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
    
//    //The number of DOFs of the support domain, defining the size of the stiffness matrix
//    int dofs = generalSd.getAnalysisModel().getDofLabels().getSize();
//    
//    //Initialization of the general internal variables operator
//    IMatrix smoothedB = new IMatrix(generalSd.getAnalysisModel().getNumberOfInternalVariables(), dofs * generalSd.getNodesList().size());
//    
//    //The smoothing area
//    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
//    
//    //Loop over the cells of the smoothing domain
//    ListIterator<IntegrationCell> cells = smoothDom.getIntegrationCells().listIterator();
//    IntegrationCell cell;
//    while (cells.hasNext()) {
//      //The current cell
//      cell = cells.next();
//      
//      //Loop over the integration points of this cell
//      ListIterator<Degeneration> dgs = cell.getDegenerations().listIterator();
//      Degeneration dg;
//      while (dgs.hasNext()) {
//        //The current degeneration
//        dg = dgs.next();
//        
//        //The current support domain
//        SupportDomain cellSd = (SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
//        
//        //The shape functions
//        IMatrix shape = (IMatrix) cellSd.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
//        
//        // The cartesian coordinates of the nodes of this support domain 
//        IMatrix coords = cellSd.getLocalCartesianNodalCoordsMatrix();
//        
//        //The components of the outward normal of this integration cell for the smoothing operation.
//        double[] outwardNormal = (double[]) cell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
//        
//        //The internal variables operator
//        IMatrix matrixB = cellSd.getAnalysisModel().getSmoothedInternalVariablesOperator(shape, coords, outwardNormal, smoothingArea);
//        
//        //Modify the matrix B with proper material parameters, if necessary
//        matrixB = cellSd.getDegeneration().internalVariableOperatorModifier(matrixB);
//        
//        /*
//         * The integration factor, depending on the geometrical properties of the degeneration 
//         * and on the analysis model (e.g., the thickness of a plane model).
//         */
//        double intFactor = cellSd.getAnalysisModel().getMeshfreeIntegrationFactor(shape, coords, cellSd.getDegeneration().getGeometricProperties());
//
//        //The integration weight of the degeneration associated to the support domain
//        double weight = cellSd.getDegeneration().getRepresentation().getWeight();
//
//        //The Jacobian of transformation of the integration cell
//        double jac = cell.getJacobianTransformation(cellSd.getDegeneration());
//        
//        /*
//         * The integration factor associated to the kind of integration cell. 
//         * Is different from one only for triangular (1/2) and tetrahedral (1/6)
//         * cells (i.e., the ones that use area or volume coordinates)?
//         */
//        double coeff = cell.getCoordIntegrationFactor();
//        
//        //Multiplication of the matrix with the integration factors
//        matrixB.scale(intFactor * weight * jac * coeff);
//        
//        /*
//         * Expanding matrixB to a matrix with the same dimension as the general one
//         */
//        //Auxiliary matrix with the same size as the general one
//        IMatrix aux = new IMatrix(generalSd.getAnalysisModel().getNumberOfInternalVariables(), dofs * generalSd.getNodesList().size());
//        //Loop over the nodes of the support domain
//        ListIterator<MeshfreeNode> nodes = cellSd.getNodesList().listIterator();
//        int counter = 0;
//        while (nodes.hasNext()) {
//          //The current node
//          MeshfreeNode node = nodes.next();
//          //The position of this node in the general support domain
//          int pos = generalSd.getNodesList().indexOf(node);
//          //Mapping the submatrix associated to the curent node
//          matrixB.copySubMatrix(0, counter * dofs, cellSd.getAnalysisModel().getNumberOfInternalVariables(), dofs, 0, pos * dofs, aux);
//          counter++;
//          //Add the auxiliary matrix to the smoothed matrix
//          smoothedB.add(aux);
//        }
//      } //End loop over the degenerations 
//    } //End loop over the cells
    
    //Mount the stiffnesss matrix
    
    //The constitutive matrix
    IMatrix matrixC = generalSd.getDegeneration().mountC();
    IMatrix stiffnessMatrix = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), generalSd.getNumberOfDegreesOfFreedom());

    IMatrix k1 = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
    k1.mulTransposeLeft(smoothedB, matrixC);
    stiffnessMatrix.mul(k1, smoothedB);
    stiffnessMatrix.scale(smoothingArea);
    
    return stiffnessMatrix;
  }

//  @Override
//  public IMatrix getC(SupportDomain sd, IntegrationCell intCell) throws Exception {
//
//    //The number of DOFs of the support domain, defining the size of the stiffness matrix
//    int numberOfDegreesOfFreedom = sd.getNumberOfDegreesOfFreedom();
//
//    //Initialization of the stiffness matrix
//    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
//
//    //The components of the outward normal of this integration cell for the smoothing operation.
//    double[] outwardNormal = (double[]) intCell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
//
//    //The shape functions and their derivatives
//    IMatrix shapeFunctions = (IMatrix) sd.getDegeneration()
//        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
//
//    // The cartesian coordinates of the nodes of this support domain 
//    IMatrix cartesianNodalCoordsMatrix = sd.getLocalCartesianNodalCoordsMatrix();
//
//    /*
//     * The transformation matrix of the integration cell between local and global axes. It 
//     * should be obtained calling the proper method in the analysis model of the integration 
//     * cell. 
//     */
//    //TODO See how to treat this matrix if necessary
////    IMatrix matrixT = intCell.getAnalysisModel().getTransformationMatrix(shapeFunctions, 
////        intCell.getGlobalCartesianVerticesCoordsMatrix());
//
//    //The internal variables operator
//    IMatrix matrixB = sd.getAnalysisModel().getSmoothedInternalVariablesOperator(shapeFunctions, 
//        cartesianNodalCoordsMatrix, outwardNormal, (double) intCell.getIntegrationDomain().getValues().get(IntegrationDomain.SMOOTHING_AREA));
//
//    //Modify the matrix B with proper material parameters, if necessary
//    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
//
//    //Matrix transformation
////    matrixB.mul(matrixT);
//
//    //The constitutive matrix
//    IMatrix matrixC = sd.getDegeneration().mountC();
//
//    IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
//    k1.mulTransposeLeft(matrixB, matrixC);
//    stiffnessMatrix.mul(k1, matrixB);
//
//    /*
//     * The integration factor, depending on the geometrical properties of the degeneration 
//     * and on the analysis model (e.g., the thickness of a plane model).
//     */
//    //TODO Only the axisymmetric models use the nodes/vertices coordinates
//    double intFactor = sd.getAnalysisModel().getMeshfreeIntegrationFactor(shapeFunctions, 
//        cartesianNodalCoordsMatrix, sd.getDegeneration().getGeometricProperties());
//    //    double intFactor = sd.getAnalysisModel().getIntegrationFactor(sd.getDegeneration()
//    //        .getGeometricProperties());
//
//    //The integration weight of the degeneration associated to the support domain
//    double weight = sd.getDegeneration().getRepresentation().getWeight();
//
//    //The Jacobian of transformation of the integration cell
//    double jac = intCell.getJacobianTransformation(sd.getDegeneration());
//    /*
//     * The integration factor associated to the kind of integration cell. 
//     * Is different from one only for triangular (1/2) and tetrahedral (1/6)
//     * cells (i.e., the ones that use area or volume coordinates)?
//     */
//    /* TODO Serve? */
//    double coeff = intCell.getCoordIntegrationFactor();
//
//    stiffnessMatrix.scale(weight * jac * intFactor * coeff);
//    
//    //Scaling the stiffness matrix with the area of the smoothing domain
//    stiffnessMatrix.setScale((double) intCell.getIntegrationDomain().getValues().get(IntegrationDomain.SMOOTHING_AREA));
//
//    return stiffnessMatrix;
//
//  }



}
