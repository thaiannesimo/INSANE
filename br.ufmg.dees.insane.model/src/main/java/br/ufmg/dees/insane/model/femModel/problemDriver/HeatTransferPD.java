package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.HeatTransferAM;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class HeatTransferPD extends ProblemDriver {

	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return "HeatTransferPD";
	}
	
	public IMatrix getC(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		finalStiffnessMatrix.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, null, null, cartesianNodalCoordsMatrix);
			IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
			stiffnessMatrix.setZero();
			IMatrix matrixC = degeneration.mountC();
			IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			stiffnessMatrix.setScale(weight * jac * coeff);

			finalStiffnessMatrix.add(stiffnessMatrix);
		}
		return (finalStiffnessMatrix);

	}

	@Override
	public IMatrix getA(Element e) {
		return null;
	}

	@Override
	public IMatrix getB(Element e) {
		return null;
	}

	@Override
	public String getCoefficientALabel() {
		return "Mass";
	}

	@Override
	public String getCoefficientBLabel() {
		return "Damping";
	}

	@Override
	public String getCoefficientCLabel() {
		return "ThermalResistence";
	}

	@Override
	public String getDerivedStateVariableLabel() {
		// verificar se é a variável no tempo.
		return "ThermalGradient";
	}

	@Override
	public String getDualVariableLabel() {
		// olhar o nome no TG
		return "ThermalForce";
	}

	@Override
	public IVector getE(Element e) {
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		e1.zero();
		return e1;
	}

	@Override
	public IVector getF(Element e) throws Exception {
		return null;
	}

	@Override
	public IMatrix getIncrementalA(Element e) {
		return null;
	}

	@Override
	public IMatrix getIncrementalB(Element e) {
		return null;
	}

	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		return null;
	}

	@Override
	public String getInternalDualVariableLabel() {
		return "ThermalFlux";
	}

	@Override
	public String getInternalVariableLabel() {
		return "TemperatureGradient";
	}

	@Override
	public String getMPInternalDualVariableLabel() {
		return "ThermalFlux";
	}

	@Override
	public String getMPInternalVariableLabel() {
		return "TemperatureGradient";
	}

	@Override
	public String getSecondDerivedStateVariableLabel() {
		return "SecondThermalGradient";
	}

	@Override
	public String getStateVariableLabel() {
		return "Temperature";
	}

	@Override
	public IMatrix getTotalA(Element e) {
		return null;
	}

	@Override
	public IMatrix getTotalB(Element e) {
		return null;
	}

	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		return null;
	}

	@Override
	public String getUnknownDualVariableLabel() {
		return "ThermalFlux";
	}

	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof HeatTransferAM) {
			return true;
		} else {
			return false;
		}
	}

}
