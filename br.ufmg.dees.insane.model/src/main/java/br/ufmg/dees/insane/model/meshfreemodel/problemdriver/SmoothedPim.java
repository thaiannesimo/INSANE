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
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * <p>
 * A class representing a solid mechanics problem driver 
 * for smoothed point interpolation methods in a plane 
 * problem. 
 * 
 * <p>
 * //TODO This class should be generalized, since it currently works only for plane problems
 * 
 * @author Lapo Gori
 * @since june 2017
 */
public class SmoothedPim extends MeshfreeSolidMech {

	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return "SmoothedPim";
	}

	@Override
	public IMatrix getC(SmoothingDomain smoothingDomain) throws Exception {

		//The general support domain of the smoothing domain
		SupportDomain generalSupportDomain = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

		//The shape functions associated to the central degeneration (evaluated for the local support domain)
		IMatrix shapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

		//The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
		IMatrix smoothedShapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);

		//The coordinates of the nodes of the general support domain
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();

		//The smoothed internal variables operator
		IMatrix smoothedBMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(
				shapeFunctions, smoothedShapeFunctions, nodalCoordinates);

		//The smoothing area
		double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);

		//The integration factor
		double intFactor = generalSupportDomain.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
				null, generalSupportDomain.getDegeneration().getGeometricProperties());

		//The constitutive matrix
		IMatrix matrixC = generalSupportDomain.getDegeneration().mountC();

		//The stiffness matrix
		IMatrix stiffnessMatrix = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), generalSupportDomain.getNumberOfDegreesOfFreedom());
		IMatrix k1 = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
		k1.mulTransposeLeft(smoothedBMatrix, matrixC);
		stiffnessMatrix.mul(k1, smoothedBMatrix);
		stiffnessMatrix.scale(smoothingArea * intFactor);

		return stiffnessMatrix;
	}

	@Override
	public IVector getF(SmoothingDomain smoothingDomain) throws Exception {
	
		//The general support domain of the smoothing domain
		SupportDomain generalSupportDomain = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
	
		//The shape functions associated to the central degeneration (evaluated for the local support domain)
		IMatrix shapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
	
		//The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
		IMatrix smoothedShapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);
	
		//The coordinates of the nodes of the general support domain
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();
	
		//The smoothed internal variables operator
		IMatrix smoothedBMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(
				shapeFunctions, smoothedShapeFunctions, nodalCoordinates);
		IMatrix transposedSmoothedB = smoothedBMatrix.transpose3();
	
		//The smoothing area
		double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);
	
		//The integration factor
		double intFactor = generalSupportDomain.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
				null, generalSupportDomain.getDegeneration().getGeometricProperties());
	
		//Initialization of the vector 
		IVector internalForces = new IVector(generalSupportDomain.getNumberOfDegreesOfFreedom());
	
		//Filling the vector f with the product between the transpose of the matrix B and the stress vector
		internalForces.mul(transposedSmoothedB, smoothingDomain.getPointDualInternalVariables());
	
		internalForces.scale(smoothingArea * intFactor);
	
		return internalForces;
	}


	//  @Override
	//  public IMatrix getC(SmoothingDomain smoothDom) throws Exception {
	//   
	//    //The general support domain of the smoothing domain
	//    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
	//    
	//    //The smoothed internal variables operator
	//    IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
	//    
	//    //The smoothing area
	//    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
	//    
	//    //The integration factor
	//    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
	//        null, generalSd.getDegeneration().getGeometricProperties());
	//    
	//    //Mount the stiffnesss matrix
	//    
	//    //The constitutive matrix
	//    IMatrix matrixC = generalSd.getDegeneration().mountC();
	//    IMatrix stiffnessMatrix = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), generalSd.getNumberOfDegreesOfFreedom());
	//
	//    IMatrix k1 = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
	//    k1.mulTransposeLeft(smoothedB, matrixC);
	//    stiffnessMatrix.mul(k1, smoothedB);
	//    stiffnessMatrix.scale(smoothingArea * intFactor);
	//    
	//    return stiffnessMatrix;
	//  }

}
