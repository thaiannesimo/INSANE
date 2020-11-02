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
 * A problem driver for geometrically nonlinear smoothed point interpolation 
 * models, with a Total Lagrangian representation.
 * 
 * <p>
 * //TODO This class should be generalized, since it currently works only for plane problems
 * 
 * @author Lapo Gori
 * @since october 2020
 *
 */
public class GeometricallyNonlinearTotalLagrangianSmoothedPim extends SmoothedPim {

	private static final long serialVersionUID = 1L;

	public GeometricallyNonlinearTotalLagrangianSmoothedPim() {}

	@Override
	public String getLabel() {
		return "GeometricallyNonlinearTotalLagrangianSmoothedPim";
	}

	@Override
	public IMatrix getIncrementalC(SmoothingDomain smoothingDomain) throws Exception {
		IMatrix materialTangentStiffness = this.getMaterialTangentStiffness(smoothingDomain);
		IMatrix geometricTangentStiffness = this.getGeometricTangentStiffness(smoothingDomain);
		materialTangentStiffness.add(geometricTangentStiffness);
		return materialTangentStiffness;
	}

	/**
	 * 
	 * @param smoothingDomain
	 * @return
	 * @throws Exception
	 */
	private IMatrix getMaterialTangentStiffness(SmoothingDomain smoothingDomain) throws Exception {
		//The general support domain of the smoothing domain
		SupportDomain generalSupportDomain = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

		//The shape functions associated to the central degeneration (evaluated for the local support domain)
		IMatrix shapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

		//The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
		IMatrix smoothedShapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(
				Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);

		//The coordinates of the nodes of the general support domain
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();

		//The nodal values of the field variables
		IVector nodalFieldVariables = generalSupportDomain.getStateVariables();

		//The smoothed internal variables operator
		IMatrix smoothedBMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(shapeFunctions, smoothedShapeFunctions, 
				nodalCoordinates, nodalFieldVariables);

		//The smoothing area
		double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);

		//The integration factor
		double intFactor = generalSupportDomain.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
				null, generalSupportDomain.getDegeneration().getGeometricProperties());

		//The constitutive matrix
		IMatrix matrixC = generalSupportDomain.getDegeneration().mountCt();

		//The stiffness matrix
		IMatrix materialTangentStiffnessMatrix = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), 
				generalSupportDomain.getNumberOfDegreesOfFreedom());
		IMatrix k1 = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
		k1.mulTransposeLeft(smoothedBMatrix, matrixC);
		materialTangentStiffnessMatrix.mul(k1, smoothedBMatrix);
		materialTangentStiffnessMatrix.scale(smoothingArea * intFactor);

		return materialTangentStiffnessMatrix;
	}

	/**
	 * 
	 * @param smoothingDomain
	 * @return
	 * @throws Exception
	 */
	private IMatrix getGeometricTangentStiffness(SmoothingDomain smoothingDomain) throws Exception {

		SupportDomain generalSupportDomain =  (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
		IMatrix shapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
		IMatrix smoothedShapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(
				Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();
		IMatrix smoothedDerivativesMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(shapeFunctions, 
				smoothedShapeFunctions, nodalCoordinates);

		IVector dualInternalVariablesVector = smoothingDomain.getPointDualInternalVariables();
		//		IVector dualInternalVariablesVector = generalSupportDomain.getDegenerationDualInternalVariables();
		IMatrix dualInternalVariablesMatrix = generalSupportDomain.getAnalysisModel().getNonLinearDualInternalVariablesMatrix(dualInternalVariablesVector);

		double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);
		double intFactor = generalSupportDomain.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
				null, generalSupportDomain.getDegeneration().getGeometricProperties());

		IMatrix geometricStiffnessMatrix = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), 
				generalSupportDomain.getNumberOfDegreesOfFreedom());
		IMatrix k1 = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), dualInternalVariablesMatrix.getNumCol());
		k1.mulTransposeLeft(smoothedDerivativesMatrix, dualInternalVariablesMatrix);
		geometricStiffnessMatrix.mul(k1, smoothedDerivativesMatrix);
		geometricStiffnessMatrix.scale(smoothingArea * intFactor);

		return geometricStiffnessMatrix;
	}

	@Override
	public IMatrix getTotalC(SmoothingDomain sd) throws Exception {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IVector getF(SmoothingDomain smoothingDomain) throws Exception {
		//The general support domain of the smoothing domain
		SupportDomain generalSupportDomain = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

		//The shape functions associated to the central degeneration (evaluated for the local support domain)
		IMatrix shapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

		//The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
		IMatrix smoothedShapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(
				Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);

		//The coordinates of the nodes of the general support domain
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();

		//The nodal values of the field variables
		IVector nodalFieldVariables = generalSupportDomain.getStateVariables();

		//The smoothed internal variables operator
		IMatrix smoothedBMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(
				shapeFunctions, smoothedShapeFunctions, nodalCoordinates, nodalFieldVariables);
		IMatrix transposedSmoothedB = smoothedBMatrix.transpose3();

		//The smoothing area
		double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);

		//The integration factor
		double intFactor = generalSupportDomain.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
				null, generalSupportDomain.getDegeneration().getGeometricProperties());

		//Initialization of the vector 
		IVector internalForces = new IVector(generalSupportDomain.getNumberOfDegreesOfFreedom());

		//Filling the vector f with the product between the transpose of the matrix B and the stress vector
//		internalForces.mul(transposedSmoothedB, smoothingDomain.getPointDualInternalVariables());
		internalForces.mul(transposedSmoothedB, smoothingDomain.getSecondPiolaKirchhoffDualInternalVariables());

		internalForces.scale(smoothingArea * intFactor);

		return internalForces;
	}






}
