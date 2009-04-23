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

import br.ufmg.dees.insane.analysisModel.PlaneStressWithDrillingRotation;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing PlaneStressWithDrillingRotation.
 * @author Flavio Ajeje, Roque Pitangueira
 * @since 29/11/2008
 */
public class MembraneWithDrilling extends Parametric {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IMatrix getC(Element e) throws Exception {
		IMatrix matrixK = super.getC(e);
		IMatrix matrixP = this.getP(e);
		matrixK.add(matrixP);
		return matrixK;
	}

	/** 
	 * Returns the PMatrix matrix according to this analysis model.
	 * @param e The element for which the matrix will be mounted
	 * @return The PMatrix matrix according to this analysis model.
	 * @throws Exception 
	 */	
/*	private IMatrix getK(Element e) throws Exception {
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		finalStiffnessMatrix.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
			stiffnessMatrix.setZero();
			IMatrix matrixC = degeneration.mountC();
			IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
			double coeff = e.getElmCoefficient() * integrationFactor;
			stiffnessMatrix.setScale(weight * jac * coeff);

			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			stiffnessMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul(stiffnessMatrix);
			finalStiffnessMatrix.add(matrixT);
		}
		return (finalStiffnessMatrix);

	}*/	


	/** 
	 * Returns the PMatrix matrix according to this analysis model.
	 * @param e The element for which the matrix will be mounted
	 * @return The PMatrix matrix according to this analysis model.
	 */	
	private IMatrix getP(Element e) {

/*		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix matrixP = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		matrixP.setZero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		PlaneStressWithDrillingRotation analysisModel = (PlaneStressWithDrillingRotation) e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		double ro =  e.getDegenerations().get(0).getMaterial().getShearModulus() / 1000.0;
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getb(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			IMatrix p = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
			p.setZero();
			p.mulTransposeLeft(matrixB, matrixB);
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties()); 
			double coeff = e.getElmCoefficient() * integrationFactor;
			p.setScale(weight * jac * coeff * ro);
			matrixP.add(p);
		}
		return (matrixP);*/


		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix matrixP = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		matrixP.setZero();
		PlaneStressWithDrillingRotation analysisModel = (PlaneStressWithDrillingRotation) e.getAnalysisModel();
		Shape shape = e.getShape();    
		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		double ro =  e.getDegenerations().get(0).getMaterial().getShearModulus() / 1000.0;
		double[] naturalCoords = {0.0, 0.0, 0.0};
		IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
		IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
		IMatrix matrixB = analysisModel.getb(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
		IMatrix p = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
		p.setZero();
		p.mulTransposeLeft(matrixB, matrixB);
		double weight = 4.0;
		double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
		double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties()); 
		double coeff = e.getElmCoefficient() * integrationFactor;
		p.setScale(weight * jac * coeff * ro);
		matrixP.add(p);
		return (matrixP);

	}	
}

