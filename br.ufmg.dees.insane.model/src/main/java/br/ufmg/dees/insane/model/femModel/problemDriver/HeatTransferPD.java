package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.HeatTransferAM;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

public class HeatTransferPD extends ProblemDriver {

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
		
		if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
			IMatrix ConvStiff = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
			ConvStiff.setZero();
			
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
			ElementLoad el = it.next();
			
			IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords(); 
			IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights(); 

			for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
				double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
				double [] rst = getParentElementNaturalCoords(naturalCoords, e, el); //natural coordinates in the parent element system
				IMatrix n = this.getStateVariableFunctionMatrix(rst, e);
	            double load = this.getLoadVector(naturalCoords, el); //Load vector as an interpolation of the load function 
				double j = this.getTransformationFactor(naturalCoords); //The transformation factor between global and load natural system
				if (e.getAnalysisModel() instanceof Axisymmetric) {
					j *= this.getAxisymmetricFactor(naturalCoords, el);
				}
				IMatrix ConvStiff_i = new IMatrix(n);
				ConvStiff_i.transpose();
				ConvStiff_i.mul(n);			
				ConvStiff_i.scale(load);
				ConvStiff_i.scale(integrationPointsWeights.getElement(i) * (j));
				ConvStiff.add(ConvStiff_i); //adds the contribution of each Gauss point
				}
			}
			finalStiffnessMatrix.add(ConvStiff);	
		}
		return (finalStiffnessMatrix);	
	}
	
	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	@Override
	public IVector getE(Element e) {
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		//add Point Equivalent Node Values
		if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
			ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
			Iterator<PointLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
				PointLoad el = it.next();
				EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
				e1.add(equivalenteNodalValues.getEquivalentNodalValues());
			}
		}
		
		//add Line Equivalent Node Values
		if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
				ElementLoad el = it.next();
				EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
				e1.add(equivalenteNodalValues.getEquivalentNodalValues());
			}
		}

		//add Area Equivalent Node Values
		if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
				ElementLoad el = it.next();
				EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
				e1.add(equivalenteNodalValues.getEquivalentNodalValues());
			}
		}

		//add Volume Equivalent Node Values
		if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()) {
				ElementLoad el = it.next();
				EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(e, el);
				e1.add(equivalenteNodalValues.getEquivalentNodalValues());
			}
		}
		return e1;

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
	
	/**
	 * Obtains the natural coordinates of a point in the parent element system. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the natural coordinates of a point in the parent element system
	 */
	private double[] getParentElementNaturalCoords(double[] naturalCoords, Element e, ElementLoad el) {
		double x, y, z;
		PointLoad pf;
		IVector n = new IVector(el.getPointLoadsList().size());
		IVector xp = new IVector(el.getPointLoadsList().size());
		IVector yp = new IVector(el.getPointLoadsList().size());
		IVector zp = new IVector(el.getPointLoadsList().size());

		n.zero();
		n = (el.getShape()).getShapeFunction(naturalCoords, null);
		ListIterator<PointLoad> pfs = el.getPointLoadsList().listIterator();
		int i = 0;
		while (pfs.hasNext()) {
			pf = pfs.next();
			xp.setElement(i, ((pf.getCoord()).getX()));
			yp.setElement(i, ((pf.getCoord()).getY()));
			zp.setElement(i, ((pf.getCoord()).getZ()));
			i++;
		}
		x = n.dot(xp);
		y = n.dot(yp);
		z = n.dot(zp);

		return e.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
	}

	/**
	 * Mounts the state variable function matrix.
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the state variable function matrix
	 */
	protected IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, Element e) {
		IMatrix cN = null;
		IMatrix localDerivates = e.getShape().getDerivedShapeFunction(naturalCoords, cN);
		IVector shape = e.getShape().getShapeFunction(naturalCoords, cN);
		IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
		return n;	
	}

	/**
	 * Mounts the dual variable vector using an interpolation function. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the dual variable vector using an interpolation function
	 */ 
	private double getLoadVector(double[] naturalCoords,  ElementLoad el) {
		IVector loadFunction  = (el.getShape()).getShapeFunction(naturalCoords, null);
		int nloads = loadFunction.getSize();
			IVector tnodal = new IVector(nloads); //for each DOF, stores the values of  all point loads
			ListIterator<PointLoad> pfs = el.getPointLoadsList().listIterator();
			int k = 0;
			while (pfs.hasNext()) {
				PointLoad pf; pf = pfs.next();
				tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(0))); // for all point loads, puts in k position of tNi the values associated with DOF i
				k++;
			}
			double ti = loadFunction.dot(tnodal);
		return ti;	
	}

	/**
	 * Returns the transformation factor to the natural system and cartesian system.
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the transformation factor to the natural system and cartesian system.
	 */
	protected  double getTransformationFactor(double[] naturalCoords) {
		return 1.0;
	}

	/**
	 * 
	 * @param naturalCoords natural coords
	 * @return axisymetric factor
	 */
	private double getAxisymmetricFactor(double[] naturalCoords, ElementLoad el) {
		int nLoads = el.getPointLoadsList().size();
		IVector vectorX = new IVector(nLoads);
		PointLoad pf;
		ListIterator<PointLoad> pointforces = el.getPointLoadsList().listIterator();
		int a = 0;
		while (pointforces.hasNext()) {
			pf = pointforces.next();
			vectorX.setElement(a, pf.getCoord().getX());
			a++;
		}
		
		IVector n = el.getShape().getShapeFunction(naturalCoords, null);
		double x = n.dot(vectorX);
		return x;
	}

}
