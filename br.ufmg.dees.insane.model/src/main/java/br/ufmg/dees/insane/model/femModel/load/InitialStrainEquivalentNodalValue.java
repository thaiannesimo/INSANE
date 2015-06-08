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
package br.ufmg.dees.insane.model.femModel.load;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.ContactPointPlane;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Bar;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * A class to obtain the equivalente nodal values associated with a dual value
 * prescribed in an element.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since May 2015, last modified October 2015
 * @see Element
 * @see ElementLoad
 */
public class InitialStrainEquivalentNodalValue extends EquivalentNodalValue{

	/**
	 * Constructor.
	 * 
	 * @param element The element that contains the prescribed dual value
	 * @param load The dual value prescribed in the element
	 */
	public InitialStrainEquivalentNodalValue(Element element, ElementLoad load) {
		super(element,load);
	}

	/**
	 * Obtains the equivalente nodal values based on the integration of the
	 * state variable shape function matrix times the prescribed dual value
	 * vector.
	 * 
	 * @return A vector with the Equivalente Nodal value
	 * @throws Exception 
	 */
	public IVector getEquivalentNodalValues(){
		Element e = super.getElement();
		int numberOfDegreesOfFreedom =e.getNumberOfDegreesOfFreedom();
		IVector feq = new IVector(numberOfDegreesOfFreedom);
		IVector feqActiveGaussPoint = new IVector(numberOfDegreesOfFreedom);
		feq.zero();
		feqActiveGaussPoint.zero();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();		
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			Material material = degeneration.getMaterial();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixT;
			if (analysisModel instanceof ContactPointPlane) {
				double angle = ((Bar) e).getOrietation();
				matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle , cartesianNodalCoordsMatrix);
			} else {
				matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			}
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			matrixB.mul(matrixT);
			IMatrix matrixC;

			try { //TODO: Avaliar se há um melhor tratamento possível de ser dado à exceção lançada pelo método mountC()
				matrixC = degeneration.mountC();
				IMatrix matrizBtransposeC = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
				matrizBtransposeC.mulTransposeLeft(matrixB, matrixC);				
				//Calculate the initial strain at the active Gauss Point:
				IVector initialStrain = this.getInitrialStrainAtNaturalCoordinate(analysisModel, material, shapeFunction);
				feqActiveGaussPoint.mul(matrizBtransposeC, initialStrain);			
				double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
				double weight = degeneration.getRepresentation().getWeight();
				double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
				double coeff = e.getElmCoefficient();			
				feqActiveGaussPoint.scale(weight * jac * intFactor * coeff);
				feq.add(feqActiveGaussPoint);
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
		return (feq);
	}


	protected IVector getInitrialStrainAtNaturalCoordinate(AnalysisModel analysisModel, Material material, IVector shapeFunction){
		int numInternalVariables = analysisModel.getNumberOfInternalVariables();		
		DoublePointValues initialStrain = new DoublePointValues();
		//Initialize the DoublePointValues to the desired size with zeros:
		for(int i=0; i<numInternalVariables;i++)
			initialStrain.addPointValue(0.0);
		//Get the DoublePointValues associated with this ElementValue:
		ElementLoad elementLoad = super.getElmLoad();
		//Iterate the PointLoads adding the contribution of each node scaled by the shape function
		ListIterator<PointLoad> pointLoadsList = elementLoad.getPointLoadsList().listIterator();
		int k = 0;
		while (pointLoadsList.hasNext()) {
			PointLoad pl = pointLoadsList.next();
			DoublePointValues loadValues = new  DoublePointValues(pl.getLoads());
			loadValues.scale(shapeFunction.getElement(k));
			initialStrain.add(loadValues);			
			k++;
		}
		//Convert to IVector:
		IVector initialStrainVector = new IVector(initialStrain.toArray());		
		return initialStrainVector; 
	}

}
