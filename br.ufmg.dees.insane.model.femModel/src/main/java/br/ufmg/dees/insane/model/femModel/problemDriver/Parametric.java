/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.ParametricAreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ParametricAxisymmetricAreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ParametricAxisymmetricLineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ParametricEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ParametricLineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ParametricVolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.MismatchedSizeException;

/** 
 * A class defining a parametric solid mech problem driver
 *
 * @author Flavio Fonseca, Roque Pitangueira, Marcos Fonseca 
 * @since September 2007
 */
public class Parametric extends SolidMech {

	private static final long serialVersionUID = 1L;

	@Override
	public IMatrix getC(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
		stiffnessMatrix.setZero();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
		finalStiffnessMatrix.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		while(gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariableOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			IMatrix matrixC = degeneration.mountC();
			IMatrix k1= new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1,matrixB);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
			double coeff = e.getElmCoefficient()*integrationFactor;
			stiffnessMatrix.setScale(weight*jac*coeff);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,cartesianNodalCoordsMatrix);
			stiffnessMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul(stiffnessMatrix);
			finalStiffnessMatrix.add(matrixT);
		}
		return(finalStiffnessMatrix);
	}

	@SuppressWarnings("unchecked")
	@Override
	public IVector getE(Element e) {
		IVector E = new IVector(e.getNumberOfDegreesOfFreedom());
		//add Line Equivalent Node Values
		if(e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)){
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()){
				ParametricEquivalentNodalValue equivalenteNodalValues;
				if (e.getAnalysisModel() instanceof Axisymmetric) {
					equivalenteNodalValues = new  ParametricAxisymmetricLineEquivalentNodalValue((NaturalCoordsShape)e.getShape());
				}else{
					equivalenteNodalValues = new ParametricLineEquivalentNodalValue((NaturalCoordsShape)e.getShape());	
				}
				ElementLoad el = it.next();
				equivalenteNodalValues.setElmLoads(el);
				E.add(this.putEquivalentNodalValueIntoE(e,equivalenteNodalValues.getEquivalentNodalValues(), el));
			}
		}

		//add Area Equivalent Node Values
		if(e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)){
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()){
				ParametricEquivalentNodalValue equivalenteNodalValues;
				if (e.getAnalysisModel() instanceof Axisymmetric) {
					equivalenteNodalValues = new  ParametricAxisymmetricAreaEquivalentNodalValue((NaturalCoordsShape)e.getShape());
				}else{
					equivalenteNodalValues = new ParametricAreaEquivalentNodalValue((NaturalCoordsShape)e.getShape());	
				}
				ElementLoad el = it.next();
				equivalenteNodalValues.setElmLoads(el);
				E.add(this.putEquivalentNodalValueIntoE(e,equivalenteNodalValues.getEquivalentNodalValues(), el));
			}
		}

		//add Volume Equivalent Node Values
		if(e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)){
			ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
			Iterator<ElementLoad> it = dualVariables.iterator();
			while (it.hasNext()){
				ParametricEquivalentNodalValue equivalenteNodalValues = new ParametricVolumeEquivalentNodalValue((NaturalCoordsShape)e.getShape());
				ElementLoad el = it.next();
				equivalenteNodalValues.setElmLoads(el);
				E.add(this.putEquivalentNodalValueIntoE(e,equivalenteNodalValues.getEquivalentNodalValues(), el));
			}
		}
		return E;

	}

	@Override
	public IVector getF(Element e) throws MismatchedSizeException, Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IVector internalForce = new IVector(numberOfDegreesOfFreedom);
		internalForce.zero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		while(gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector f = new IVector(numberOfDegreesOfFreedom);
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,degeneration.getGeometricProperties());
			IMatrix matrixB = analysisModel.getInternalVariableOperator(derivedShapeFunction, secondDerivedShapeFunction,shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			matrixB.transpose();
			f.mul(matrixB,((ParametricElement)e).getDegenerationDualInternalVariables(degeneration));
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
			double weight = degeneration.getRepresentation().getWeight();
			double integrationCoef = (weight*jac*intFactor*(e.getElmCoefficient()));
			f.scale(integrationCoef);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,cartesianNodalCoordsMatrix);
			matrixT.transpose();
			internalForce.add(matrixT.mul(f));
		}
		return internalForce;	
	}

	@Override
	public IMatrix getA(Element e) {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
		finalMassMatrix.setZero();
		AnalysisModel analysisModel = e.getAnalysisModel();
		NaturalCoordsShape shape = (NaturalCoordsShape)e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix ();
		IMatrix points = shape.getIntegrationPointsNaturalCoords();
		IVector weights = shape.getIntegrationPointsWeights();

		for(int i=0; i<weights.getSize(); i++) {
			double weight = weights.getElement(i);
			double[] naturalCoords = new double[points.getNumRow()];
			points.getColumn(i, naturalCoords);
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixN = analysisModel.getStateVariableOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			//calculating the {N.transpose() * N} product
			IMatrix massMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
			massMatrix.mulTransposeLeft(matrixN, matrixN);
			//rotating from local axis to global axis
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,cartesianNodalCoordsMatrix);
			massMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul (massMatrix);
			//scaling by jacobian, rho and weight
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
			double rho = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
			matrixT.scale(jac*rho*weight);
			//adding to element's matrix
			finalMassMatrix.add(matrixT);
		}
		return(finalMassMatrix);
	}

	@Override
	public IMatrix getB(Element e) {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalDampMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
		finalDampMatrix.setZero();
		AnalysisModel analysisModel = e.getAnalysisModel();
		NaturalCoordsShape shape = (NaturalCoordsShape)e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix ();
		IMatrix points = shape.getIntegrationPointsNaturalCoords();
		IVector weights = shape.getIntegrationPointsWeights();

		for(int i=0; i<weights.getSize(); i++) {
			double weight = weights.getElement(i);
			double[] naturalCoords = new double[points.getNumRow()];
			points.getColumn(i, naturalCoords);
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixN = analysisModel.getStateVariableOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			//calculating the {N.transpose() * N} product
			IMatrix dampMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
			dampMatrix.mulTransposeLeft(matrixN, matrixN);
			//rotating from local axis to global axis
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,cartesianNodalCoordsMatrix);
			dampMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul (dampMatrix);
			//scaling by jacobian, damp factor and weight
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
			double dampFactor = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DAMPING_FACTOR);
			matrixT.scale(jac*dampFactor*weight);
			//adding to element's matrix
			finalDampMatrix.add(matrixT);
		}
		return(finalDampMatrix);
	}

	@Override
	public IMatrix getIncrementalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalA(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalB(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	private IVector putEquivalentNodalValueIntoE(Element e, IMatrix loads, ElementLoad elmLoad){
		ArrayList<ElementNode> inc = e.getIncidence(); 
		IVector feq = new IVector(e.getNumberOfDegreesOfFreedom());
		feq.zero();


		for(int i=0;i<elmLoad.getNumberOfLoads();i++){
			int cont = 0;
			Iterator<ElementNode> it = inc.iterator();
			while(it.hasNext()){
				ElementNode n = it.next();
				int ndof = n.getNumberOfDegreesOfFreedom();
				IPoint3d p = n.getPoint();
				PointLoad pl = elmLoad.getPointLoadsList().get(i);
				if(pl.getCoord().x==p.x && pl.getCoord().y==p.y && pl.getCoord().z==p.z){
					ArrayList<Double> temp = loads.getRow(i);
					for(int j=0;j<ndof;j++){
						feq.setElement(cont, temp.get(j).doubleValue());
						cont++;
					}
					break;
				}else{
					cont = cont+ndof;
				}
			}
		}
		return feq;
	}
}