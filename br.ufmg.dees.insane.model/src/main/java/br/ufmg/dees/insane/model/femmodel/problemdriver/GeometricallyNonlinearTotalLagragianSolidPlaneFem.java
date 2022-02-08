/**
 * 
 */
package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Lapo Gori
 * @since november 2020
 *
 */
public class GeometricallyNonlinearTotalLagragianSolidPlaneFem extends Parametric {

	private static final long serialVersionUID = 1L;

	public GeometricallyNonlinearTotalLagragianSolidPlaneFem() {}

	@Override
	public String getLabel() {
		return "GeometricallyNonlinearTotalLagragianSolidPlaneFem";
	}

	@Override
	public IMatrix getC(Element e) throws Exception {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IMatrix getIncrementalC(Element element) throws Exception {
		IMatrix materialTangentStiffness = this.getMaterialTangentStiffness(element);
		IMatrix geometricTangentStiffness = this.getGeometricTangentStiffness(element);
		materialTangentStiffness.add(geometricTangentStiffness);
		return materialTangentStiffness;
	}

	private IMatrix getMaterialTangentStiffness(Element element) throws Exception {

		int numberOfDegreesOfFreedom = element.getNumberOfDegreesOfFreedom();
		IMatrix materialTangetStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		AnalysisModel analysisModel = element.getAnalysisModel();
		Shape shape = element.getShape();
		IMatrix nodalCoordinates = element.getLocalCartesianNodalCoordsMatrix();
		IMatrix nodalDisplacements = element.getCartesianNodalDisplacementsMatrix();

		for (Degeneration degeneration : element.getDegenerations()) {

			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, nodalCoordinates);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, nodalCoordinates);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, nodalCoordinates);

			IMatrix bMatrix = analysisModel.getInternalVariablesOperator(derivedShapeFunction, 
					secondDerivedShapeFunction, shapeFunction, 
					nodalCoordinates, nodalDisplacements);
			bMatrix = degeneration.internalVariableOperatorModifier(bMatrix);

			//The constitutive matrix
			IMatrix matrixC = degeneration.mountCt();

			IMatrix auxK1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
			IMatrix auxK2 = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
			auxK1.mulTransposeLeft(bMatrix, matrixC);
			auxK2.mul(auxK1, bMatrix);
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, nodalCoordinates, degeneration.getGeometricProperties());
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, nodalCoordinates);
			double coeff = element.getElmCoefficient();
			auxK2.setScale(weight * jac * intFactor * coeff);
			materialTangetStiffnessMatrix.add(auxK2);

		}
		return materialTangetStiffnessMatrix;
	}

	private IMatrix getGeometricTangentStiffness(Element element) throws Exception {
		int numberOfDegreesOfFreedom = element.getNumberOfDegreesOfFreedom();
		IMatrix geometricTangetStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		AnalysisModel analysisModel = element.getAnalysisModel();
		Shape shape = element.getShape();
		IMatrix nodalCoordinates = element.getLocalCartesianNodalCoordsMatrix();
		//		IMatrix nodalDisplacements = element.getCartesianNodalDisplacementsMatrix();

		for (Degeneration degeneration : element.getDegenerations()) {

			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, nodalCoordinates);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, nodalCoordinates);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, nodalCoordinates);

			IMatrix shapeFunctionsDerivativesMatrix = analysisModel.getNonLinearInternalVariablesOperator(derivedShapeFunction, 
					secondDerivedShapeFunction, shapeFunction, nodalCoordinates);
			shapeFunctionsDerivativesMatrix = degeneration.nonLinearInternalVariableOperatorModifier(shapeFunctionsDerivativesMatrix);

			IVector dualInternalVariablesVector = ((ParametricElement) element).getDegenerationPiolaDualInternalVariables(degeneration);
			IMatrix dualInternalVariablesMatrix = analysisModel.getNonLinearDualInternalVariablesMatrix(dualInternalVariablesVector);			

			IMatrix auxK1 = new IMatrix(numberOfDegreesOfFreedom, dualInternalVariablesMatrix.getNumCol());
			IMatrix auxK2 = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
			auxK1.mulTransposeLeft(shapeFunctionsDerivativesMatrix, dualInternalVariablesMatrix);
			auxK2.mul(auxK1, shapeFunctionsDerivativesMatrix);

			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, nodalCoordinates);
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, nodalCoordinates, degeneration.getGeometricProperties());
			double coeff = element.getElmCoefficient() * integrationFactor;

			auxK2.scale(weight * jac * coeff);

			geometricTangetStiffnessMatrix.add(auxK2);

		}
		return geometricTangetStiffnessMatrix;
	}

	@Override
	public IVector getF(Element element) throws Exception {

		int numberOfDegreesOfFreedom = element.getNumberOfDegreesOfFreedom();
		IVector internalForces = new IVector(numberOfDegreesOfFreedom);
		AnalysisModel analysisModel = element.getAnalysisModel();
		Shape shape = element.getShape();
		IMatrix nodalCoordinates = element.getLocalCartesianNodalCoordsMatrix();
		IMatrix nodalDisplacements = element.getCartesianNodalDisplacementsMatrix();

		for (Degeneration degeneration : element.getDegenerations()) {

			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, nodalCoordinates);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, nodalCoordinates);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, nodalCoordinates);

			IMatrix bMatrix = analysisModel.getInternalVariablesOperator(derivedShapeFunction, 
					secondDerivedShapeFunction, shapeFunction, 
					nodalCoordinates, nodalDisplacements);
			bMatrix = degeneration.internalVariableOperatorModifier(bMatrix);
			bMatrix.transpose();
			
			IVector aux = new IVector(numberOfDegreesOfFreedom);
			aux.mul(bMatrix, ((ParametricElement) element).getDegenerationPiolaDualInternalVariables(degeneration));
			
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, nodalCoordinates);
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, nodalCoordinates, degeneration.getGeometricProperties());
			double coeff = element.getElmCoefficient();
			
			aux.scale(weight * jac * integrationFactor * coeff); 
			internalForces.add(aux);
		}
		return internalForces;
	}





}
