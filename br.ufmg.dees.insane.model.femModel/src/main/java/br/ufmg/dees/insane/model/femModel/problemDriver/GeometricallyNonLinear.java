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
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class defining a parametric geometrically non-linear solid mech problem driver
 *
 * @author Flavio, Fonseca, Roque Pitangueira
 * @since October 2005
 */
public class GeometricallyNonLinear extends Parametric {

	private static final long serialVersionUID = 1L;
	
	@Override
	public IMatrix getC(Element e) throws Exception {
		IMatrix cLinear = this.getLinearC(e);
		IMatrix cNonLinear = this.getNonLinearC(e);
		cLinear.add(cNonLinear);
		return cLinear;
	}
	
	/**
	 * Mounts the linear contribution to matrix C
	 * @param e The element for which the matrix will be mounted
	 * @return The linear contribution to matrix C
	 */
	private IMatrix getLinearC(Element e) throws Exception {
		//For Updated Lagrangean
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
	
	private IMatrix getNonLinearC(Element e) throws Exception{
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
			IMatrix matrixB = analysisModel.getNonLinearInternalVariableOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.nonLinearInternalVariableOperatorModifier(matrixB);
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
	
	@Override
	public IMatrix getIncrementalA(Element e) {
        return null;
    }

    @Override
	public IMatrix getIncrementalB(Element e) {
        return null;
    }

    @Override
	public IMatrix getIncrementalC(Element e) {
        return null;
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
	public IMatrix getTotalC(Element e) {
        return null;
    }

}