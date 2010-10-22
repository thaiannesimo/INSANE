package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.HeatTransferAM;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

/**
 * @author guilherme
 *
 */
public class HeatTransferPD extends Parametric {

	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return "HeatTransferPD";
	}
	
	@SuppressWarnings("unchecked")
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
		
		EquivalentNodalValue equivalenteNodalValues = null;
		if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
			IMatrix ConvStiff = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
			ConvStiff.setZero();
			
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
			ElementLoad el = it.next();
			equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
			
			IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords(); 
			IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights(); 

			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
				double [] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); //natural coordinates in the parent element system
				IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
	            double h = this.getConvectionCoef(naturalCoords, el); //Load vector as an interpolation of the load function 
				double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); //The transformation factor between global and load natural system
				
				IMatrix ConvStiff_i = new IMatrix(n);
				ConvStiff_i.transpose();
				ConvStiff_i.mul(n);			
				ConvStiff_i.scale(h);
				ConvStiff_i.scale(integrationPointsWeights.getElement(i) * (j));
				
				ConvStiff.add(ConvStiff_i); //adds the contribution of each Gauss point
				}
			}
			finalStiffnessMatrix.add(ConvStiff);	
		}
		
		if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
			IMatrix ConvStiff = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
			ConvStiff.setZero();	
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
			ElementLoad el = it.next();
			
			equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
			
			IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords(); 
			IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights(); 

			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
				double [] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); //natural coordinates in the parent element system
				IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
	            double h = this.getConvectionCoef(naturalCoords, el); //Load vector as an interpolation of the load function 
				double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); //The transformation factor between global and load natural system
				
				IMatrix ConvStiff_i = new IMatrix(n);
				ConvStiff_i.transpose();
				ConvStiff_i.mul(n);			
				ConvStiff_i.scale(h);
				ConvStiff_i.scale(integrationPointsWeights.getElement(i) * (j));
				ConvStiff.add(ConvStiff_i); //adds the contribution of each Gauss point
				}
			}
			finalStiffnessMatrix.add(ConvStiff);	
		}
		
		return (finalStiffnessMatrix);	
	}
	
	@Override
	public String getCoefficientCLabel() {
		return "ThermalStiffness";
	}

	@Override
	public String getDerivedStateVariableLabel() {

		return "TemperatureFirstTimeDerivate";
	}

	@Override
	public String getDualVariableLabel() {
		// olhar o nome no TG
		return "ThermalForce";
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
		return "TemperatureSecondTimeDerivate";
	}

	@Override
	public String getStateVariableLabel() {
		return "Temperature";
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
	
	/**
	 * Mounts the dual variable vector using an interpolation function. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the dual variable vector using an interpolation function
	 */ 
	private double getConvectionCoef(double[] naturalCoords,  ElementLoad el) {
		IVector loadFunction  = (el.getShape()).getShapeFunction(naturalCoords, null);
		int nloads = loadFunction.getSize();
			IVector tnodal = new IVector(nloads); //for each DOF, stores the values of  all point loads
			ListIterator<PointLoad> pfs = el.getPointLoadsList().listIterator();
			int k = 0;
			while (pfs.hasNext()) {
				PointLoad pf; pf = pfs.next();
				tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(1))); // for all point loads, puts in k position of tNi the values associated with DOF i
				k++;
			}
			double ti = loadFunction.dot(tnodal);
		return ti;	
	}
}
