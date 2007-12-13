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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class defining a parametric geometrically non-linear solid mech 
 * problem driver for updated Lagrangean formulation.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since October 2005, last modified November 2007
 */
public class GeometricallyNonLinearUL extends Parametric {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		IMatrix cLinear = this.getLinearIncrementalC(e);
		IMatrix cNonLinear = this.getNonLinearIncrementalC(e);
		cLinear.add(cNonLinear);
		return cLinear;
	}

	/**
	 * Mounts the linear contribution to matrix incremental C.
	 * @param e The element for which the matrix will be mounted
	 * @return The linear contribution to matrix incremental C
	 * @throws Exception An Exception can be thrown
	 */
	private IMatrix getLinearIncrementalC(Element e) throws Exception {
		int ndf = e.getNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
		stiffnessMatrix.setZero();
		IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
		finalStiffnessMatrix.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		IMatrix updatedCartesianNodalCoordsMatrix = e.getUpdatedCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, updatedCartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			IMatrix matrixC = degeneration.mountC();
			IMatrix k1 = new IMatrix(ndf, matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			double weight = degeneration.getRepresentation().getWeight();
			//double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, updatedCartesianNodalCoordsMatrix);
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			//double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, updatedCartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			stiffnessMatrix.setScale(weight * jac * coeff);
			//IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, updatedCartesianNodalCoordsMatrix);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			stiffnessMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul(stiffnessMatrix);
			finalStiffnessMatrix.add(matrixT);
		}
		return finalStiffnessMatrix;
	}

	/**
	 * Mounts the non-linear contribution to matrix incremental C.
	 * @param e The element for which the matrix will be mounted
	 * @return The non-linear contribution to matrix incremental C
	 * @throws Exception An Exception can be thrown
	 */
	private IMatrix getNonLinearIncrementalC(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		stiffnessMatrix.setZero();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		finalStiffnessMatrix.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		IMatrix updatedCartesianNodalCoordsMatrix = e.getUpdatedCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getNonLinearInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, updatedCartesianNodalCoordsMatrix);
			matrixB = degeneration.nonLinearInternalVariableOperatorModifier(matrixB);
			IMatrix matrixC = analysisModel.getNonLinearDualInternalVariablesMatrix(((ParametricElement) e).getDegenerationCauchyDualInternalVariables(degeneration));
			IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			double weight = degeneration.getRepresentation().getWeight();
			//double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, updatedCartesianNodalCoordsMatrix);
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			//double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, updatedCartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			stiffnessMatrix.setScale(weight * jac * coeff);
			//IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, updatedCartesianNodalCoordsMatrix);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			stiffnessMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul(stiffnessMatrix);
			finalStiffnessMatrix.add(matrixT);
		}
		return finalStiffnessMatrix;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getF(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IVector internalForce = new IVector(numberOfDegreesOfFreedom);
		internalForce.zero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		IMatrix updatedCartesianNodalCoordsMatrix = e.getUpdatedCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, updatedCartesianNodalCoordsMatrix);
			IVector f = new IVector(numberOfDegreesOfFreedom);
			//double intFactor = analysisModel.getIntegrationFactor(shapeFunction, updatedCartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, updatedCartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			matrixB.transpose();
			f.mul(matrixB, ((ParametricElement) e).getDegenerationCauchyDualInternalVariables(degeneration));
			//double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, updatedCartesianNodalCoordsMatrix);
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double weight = degeneration.getRepresentation().getWeight();
			double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
			f.scale(integrationCoef);
			//IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, updatedCartesianNodalCoordsMatrix);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			matrixT.transpose();
			internalForce.add(matrixT.mul(f));
		}
		return internalForce;	
	}

}

