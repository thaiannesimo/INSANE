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

package br.ufmg.dees.insane.model.gfemModel.enrichmentType;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a stable global-local enrichment.
 *
 * @author Felicio Barros, Mohammad Malekan
 * @since October 2014
 */
public class StableGlobalLocalEnrichment extends EnrichmentType {

	private Shape originalShape;

	public String label;
	
	public String getLabel(){
		return this.label;
	}
	
	public void setLabel(String label){
		this.label = label;
	}

		
	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {
		
		Element elementSon = localElement;
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
		
		//dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements
		
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();//creating a ArrayList for storing a global element
		
		Element elementFather = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element
		
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
		
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);//setting the global element
		
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL , 2);
		
		//--/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		//--/--
		
		IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoord, localElement);
		
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL , 3);
		//end dissimulation
				
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
	   
		//Function displacement on prescribed naturalCoordinate
		IVector functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);
		
		// Storing functionDisplacement in two Arrays (one array for each dimension)
		// Original Enrichment Functions
		ArrayList<Double> functionDisplacementX = new ArrayList<Double>();
		ArrayList<Double> functionDisplacementY = new ArrayList<Double>();
		functionDisplacementX.add(functionDisplacement.getElement(0));
		functionDisplacementY.add(functionDisplacement.getElement(1));
		
		//****************************************************************************************
		GFemElement e = (GFemElement) elementSon;

		// Verifing if the element is global local step 3 - if the element is in step 3, now the element is global -
		// to verify if the element is step 3, look if the element has more than 1 element son
		if (((GFemElement) elementSon).isStep3()) {
			e = (GFemElement) elementFather;	
		}
		
		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		IVector originalShapeFunction = ((Shape) elementSon.getShape()).getShapeFunction(integPoint, cN);
		IVector nCgC = naturalCoordsInGlobalCoords;
		
		if (((GFemElement) elementSon).isStep3()) {
			//transform global coordinate in local coordinate from father element --> to get the partition of unity
			double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
			originalShapeFunction = ((Shape) e.getShape()).getShapeFunction(natCoordInGlobalElement, cN);
		}
				
		int problemDimension = cN.getNumCol();
		ArrayList<ElementNode> incidence = elementFather.getIncidence();
		
		// Piecewise linear/bi-linear FE interpolant
		double shapeIX = 0;
		double shapeIY = 0;
		double shapeIZ = 0;

		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element
		
			double aNew = elementFather.getNode(contNode).getX();
			double bNew = elementFather.getNode(contNode).getY();
			double cNew = elementFather.getNode(contNode).getZ();
			
			double[] gNew = new double[3];
			gNew[0] = aNew;
			gNew[1] = bNew;
			gNew[2] = cNew;
			
			//dissimulation for take shape with localElementPU
			ArrayList<Element> tempLocalElementsNew = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements
			
			ArrayList<Element> tempLocalElements2New = new ArrayList<Element>();//creating a ArrayList for storing a global element
			
			tempLocalElements2New.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
			
			((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2New);//setting the global element
			
			GFemElement fatherNew = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
			fatherNew.setElementValues(fatherNew.STEP_GL , 2);
			
			//--/--passing coordinate g from global to the local
			double[] natCoordNew = localElement.getNaturalCoords(new IPoint3d(aNew, bNew, cNew)).getCoords();
			//--/--
			
			IMatrix shapeFunctionNew = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoordNew, localElement);
			
			((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElementsNew);
			fatherNew.setElementValues(fatherNew.STEP_GL , 3);
			//end dissimulation
			
			//IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(g, localElement);
			
			double[] nodalDisplacementOnDoubleNew = localElement.getStateVariables();
			IMatrix nodalDisplacementNew = new IMatrix(nodalDisplacementOnDoubleNew.length / 2, 2);
			for (int i = 0; i < nodalDisplacementNew.getNumRow(); i++) {
				nodalDisplacementNew.setElement(i, 0, nodalDisplacementOnDoubleNew[2 * i]);
				nodalDisplacementNew.setElement(i, 1, nodalDisplacementOnDoubleNew[2 * i + 1]);
			}
		   
			//Function displacement on prescribed naturalCoordinate
			IVector functionDisplacementNew = shapeFunctionNew.mulDiagonal(nodalDisplacementNew);
			
			//Storing functionDisplacement in two Arrays (one array for each dimension)
			ArrayList<Double> functionDisplacementXNew = new ArrayList<Double>();
			ArrayList<Double> functionDisplacementYNew = new ArrayList<Double>();
			functionDisplacementXNew.add(functionDisplacementNew.getElement(0));
			functionDisplacementYNew.add(functionDisplacementNew.getElement(1));
			//
			
			if (problemDimension == 2) {
				double newValue = originalShapeFunction.getElement(contNode) * functionDisplacementNew.getElement(0);
				shapeIX += newValue;
				newValue = originalShapeFunction.getElement(contNode) * functionDisplacementNew.getElement(1);
				shapeIY += newValue;
			}
			if (problemDimension == 3) {
				double newValue = originalShapeFunction.getElement(contNode) * functionDisplacementNew.getElement(0);
				shapeIX += newValue;
				newValue = originalShapeFunction.getElement(contNode) * functionDisplacementNew.getElement(1);
				shapeIY += newValue;
				newValue = originalShapeFunction.getElement(contNode) * functionDisplacementNew.getElement(2);
				shapeIZ += newValue;
			}
			}
					
		// all nodal dofs have the same multiplier, then:
		// modified SGFEM enrichment functions
		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
		
		ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
		
		if (problemDimension == 2) {
			stableMultiplyFuncX.add(functionDisplacementX.get(0) - shapeIX);
			multipliers.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(functionDisplacementY.get(0) - shapeIY);
			multipliers.add(stableMultiplyFuncY);
		}
		if (problemDimension == 3) {
			stableMultiplyFuncX.add(functionDisplacementX.get(0) - shapeIX);
			multipliers.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(functionDisplacementY.get(0) - shapeIY);
			multipliers.add(stableMultiplyFuncY);
			stableMultiplyFuncZ.add(functionDisplacementX.get(0) - shapeIZ);
			multipliers.add(stableMultiplyFuncZ);
		}
		
		return multipliers;
	}
	
	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {
		
		Element elementSon = localElement;
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
				
		//dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements
		
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();//creating a ArrayList for storing a global element
		
		Element elementFather = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element

		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
		
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);//setting the global element
		
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL , 2);
				
		//--/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		//--/--
				
		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
				
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL , 3);
		//end dissimulation		
								
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
		
		IVector xdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
		IVector xdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
		IVector devFunctionDisplacement = new IVector(2);
		devFunctionDisplacement.setElement(0, xdev1.getElement(0));
		devFunctionDisplacement.setElement(1, xdev2.getElement(0));
		//		
				
		//Storing functionDisplacement in two Arrays (one array for each dimension)	
		ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
		xDerivedMult1.add(devFunctionDisplacement.getElement(0));
		xDerivedMult2.add(devFunctionDisplacement.getElement(1));
		
		
		//**************************************************************************************
		GFemElement e = (GFemElement) elementSon;

		// Verifing if the element is global local step 3 - if the element is in step 3, now the element is global -
		// to verify if the element is step 3, look if the element has more than 1 element son
		if (((GFemElement) elementSon).isStep3()) {
			e = (GFemElement) elementFather;	
		}
		
		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		IVector nCgC = naturalCoordsInGlobalCoords;
		IMatrix derivedOrigShapeFunction = ((Shape) elementSon.getShape()).getDerivedShapeFunction(integPoint, cN);
		
		if (((GFemElement) elementSon).isStep3()) {
			//find global coordinate in local coordinate from father element --> to get the pu
			double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
			derivedOrigShapeFunction = ((Shape) e.getShape()).getDerivedShapeFunction(natCoordInGlobalElement, cN);
		}
				
		int problemDimension = cN.getNumCol();
		
		// calculating jacobian
		int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
		int jacobianNumCol = cN.getNumCol();
		IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
		jacobian.mul(derivedOrigShapeFunction, cN);

		IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

		// inverse of jacobian
		if (jacobianNumRows == jacobianNumCol) {
			if (problemDimension == 1) {
				j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
			} else if (problemDimension == 2) {
				j1.setElement(0, 0, jacobian.getElement(1, 1));
				j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
				j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
				j1.setElement(1, 1, jacobian.getElement(0, 0));
				j1.transpose();
				j1.setScale(1.0 / jacobian.determinantLU());
			} else if (problemDimension == 3) {
				j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
				j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
				j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

				j1.transpose();
				j1.setScale((1.0 / (jacobian.determinantLU())));
			}
		} else {
			j1 = new IMatrix(1, 1);
			j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
			problemDimension = 1;
		}

		// calculating PUGlobalDerived
		IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
		puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);
		
		// creating new ArrayLists (final DerivedShapeFunction)
		double newXDerivedShapeFunction0 = 0;
		double newYDerivedShapeFunction0 = 0;
		double newZDerivedShapeFunction0 = 0;
		
		ArrayList<ElementNode> incidence = elementFather.getIncidence();
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element

			double aNew = elementFather.getNode(contNode).getX();
			double bNew = elementFather.getNode(contNode).getY();
			double cNew = elementFather.getNode(contNode).getZ();
			
			double[] gNew = new double[3];
			gNew[0] = aNew;
			gNew[1] = bNew;
			gNew[2] = cNew;

			//dissimulation for take shape with localElementPU
			ArrayList<Element> tempLocalElementsNew = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements
			
			ArrayList<Element> tempLocalElements2New = new ArrayList<Element>();//creating a ArrayList for storing a global element
			
			tempLocalElements2New.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
			
			((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2New);//setting the global element
			
			GFemElement fatherNew = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
			fatherNew.setElementValues(fatherNew.STEP_GL , 2);
			
			//--/--passing coordinate g from global to the local
			double[] natCoordNew = localElement.getNaturalCoords(new IPoint3d(aNew, bNew, cNew)).getCoords();
			//--/--
			
			IMatrix shapeFunctionNew = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoordNew, localElement);
			
			((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElementsNew);
			fatherNew.setElementValues(fatherNew.STEP_GL , 3);
			//end dissimulation
						
			double[] nodalDisplacementOnDoubleNew = localElement.getStateVariables();
			IMatrix nodalDisplacementNew = new IMatrix(nodalDisplacementOnDoubleNew.length / 2, 2);
			for (int i = 0; i < nodalDisplacementNew.getNumRow(); i++) {
				nodalDisplacementNew.setElement(i, 0, nodalDisplacementOnDoubleNew[2 * i]);
				nodalDisplacementNew.setElement(i, 1, nodalDisplacementOnDoubleNew[2 * i + 1]);
			}
		   
			//Function displacement on prescribed naturalCoordinate
			IVector functionDisplacementNew = shapeFunctionNew.mulDiagonal(nodalDisplacementNew);
			
			if (problemDimension == 2) {
				double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * functionDisplacementNew.getElement(0);
				newXDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * functionDisplacementNew.getElement(1);
				newYDerivedShapeFunction0 += newValue;
			}
			if (problemDimension == 3) {
				double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * functionDisplacementNew.getElement(0);
				newXDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * functionDisplacementNew.getElement(1);
				newYDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * functionDisplacementNew.getElement(2);
				newZDerivedShapeFunction0 += newValue;
			}
			}

		
		// all nodal dofs have the same multiplier, then:
		// modified SGFEM X-derived enrichment functions
		ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
		
		ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
		
		if (problemDimension == 2) {
			stableMultiplyFuncX.add(xDerivedMult1.get(0) - newXDerivedShapeFunction0);
			xDerivedMult.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(xDerivedMult2.get(0) - newYDerivedShapeFunction0);
			xDerivedMult.add(stableMultiplyFuncY);
		}
		if (problemDimension == 3) {
			stableMultiplyFuncX.add(xDerivedMult1.get(0) - newXDerivedShapeFunction0);
			xDerivedMult.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(xDerivedMult2.get(0) - newYDerivedShapeFunction0);
			xDerivedMult.add(stableMultiplyFuncY);
			stableMultiplyFuncZ.add(xDerivedMult2.get(0) - newZDerivedShapeFunction0);
			xDerivedMult.add(stableMultiplyFuncZ);
		}

		return xDerivedMult;
	}
	
	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {
		
		Element elementSon = localElement;
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
				
		//dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements

		Element elementFather = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element

		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();//creating a ArrayList for storing a global element
		
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
		
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);//setting the global element
		
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL , 2);
				
		//--/--passndo a coordenada g do global para o local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		//--/--
				
		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
				
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL , 3);
		//end dissimulation
				
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
		
		//Function displacement on prescribed naturalCoordinate
		IVector ydev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
		IVector ydev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
		IVector devFunctionDisplacement = new IVector(2);
		devFunctionDisplacement.setElement(0, ydev1.getElement(0));
		devFunctionDisplacement.setElement(1, ydev2.getElement(0));
		//		
				
		//Storing functionDisplacement in two Arrays (one array for each dimension)	
		ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
		yDerivedMult1.add(devFunctionDisplacement.getElement(0));
		yDerivedMult2.add(devFunctionDisplacement.getElement(1));
		
		
		//**************************************************************************************		
		GFemElement e = (GFemElement) elementSon;

		// Verifing if the element is global local step 3 - if the element is in step 3, now the element is global -
		// to verify if the element is step 3, look if the element has more than 1 element son
		if (((GFemElement) elementSon).isStep3()) {
			e = (GFemElement) elementFather;	
		}
		
		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		IVector nCgC = naturalCoordsInGlobalCoords;
		IMatrix derivedOrigShapeFunction = ((Shape) elementSon.getShape()).getDerivedShapeFunction(integPoint, cN);
		
		if (((GFemElement) elementSon).isStep3()) {
			//find global coordinate in local coordinate from father element --> to get the pu
			double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
			derivedOrigShapeFunction = ((Shape) e.getShape()).getDerivedShapeFunction(natCoordInGlobalElement, cN);
		}
				
		int problemDimension = cN.getNumCol();
		
		// calculating jacobian
		int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
		int jacobianNumCol = cN.getNumCol();
		IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
		jacobian.mul(derivedOrigShapeFunction, cN);

		IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

		// inverse of jacobian
		if (jacobianNumRows == jacobianNumCol) {
			if (problemDimension == 1) {
				j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
			} else if (problemDimension == 2) {
				j1.setElement(0, 0, jacobian.getElement(1, 1));
				j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
				j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
				j1.setElement(1, 1, jacobian.getElement(0, 0));
				j1.transpose();
				j1.setScale(1.0 / jacobian.determinantLU());
			} else if (problemDimension == 3) {
				j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
				j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
				j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

				j1.transpose();
				j1.setScale((1.0 / (jacobian.determinantLU())));
			}
		} else {
			j1 = new IMatrix(1, 1);
			j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
			problemDimension = 1;
		}

		// calculating PUGlobalDerived
		IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
		puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);
		
		// creating new ArrayLists (final DerivedShapeFunction)
		double newXDerivedShapeFunction0 = 0;
		double newYDerivedShapeFunction0 = 0;
		double newZDerivedShapeFunction0 = 0;
		
		ArrayList<ElementNode> incidence = elementFather.getIncidence();
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element

			double aNew = elementFather.getNode(contNode).getX();
			double bNew = elementFather.getNode(contNode).getY();
			double cNew = elementFather.getNode(contNode).getZ();
			
			double[] gNew = new double[3];
			gNew[0] = aNew;
			gNew[1] = bNew;
			gNew[2] = cNew;

			//dissimulation for take shape with localElementPU
			ArrayList<Element> tempLocalElementsNew = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements
			
			ArrayList<Element> tempLocalElements2New = new ArrayList<Element>();//creating a ArrayList for storing a global element
			
			tempLocalElements2New.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
			
			((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2New);//setting the global element
			
			GFemElement fatherNew = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
			fatherNew.setElementValues(fatherNew.STEP_GL , 2);
			
			//--/--passing coordinate g from global to the local
			double[] natCoordNew = localElement.getNaturalCoords(new IPoint3d(aNew, bNew, cNew)).getCoords();
			//--/--
			
			IMatrix shapeFunctionNew = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoordNew, localElement);
			
			((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElementsNew);
			fatherNew.setElementValues(fatherNew.STEP_GL , 3);
			//end dissimulation
			
			//IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(g, localElement);
			
			double[] nodalDisplacementOnDoubleNew = localElement.getStateVariables();
			IMatrix nodalDisplacementNew = new IMatrix(nodalDisplacementOnDoubleNew.length / 2, 2);
			for (int i = 0; i < nodalDisplacementNew.getNumRow(); i++) {
				nodalDisplacementNew.setElement(i, 0, nodalDisplacementOnDoubleNew[2 * i]);
				nodalDisplacementNew.setElement(i, 1, nodalDisplacementOnDoubleNew[2 * i + 1]);
			}
		   
			//Function displacement on prescribed naturalCoordinate
			IVector functionDisplacementNew = shapeFunctionNew.mulDiagonal(nodalDisplacementNew);
			
			if (problemDimension == 2) {
				double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * functionDisplacementNew.getElement(0);
				newXDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * functionDisplacementNew.getElement(1);
				newYDerivedShapeFunction0 += newValue;
			}
			if (problemDimension == 3) {
				double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * functionDisplacementNew.getElement(0);
				newXDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * functionDisplacementNew.getElement(1);
				newYDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * functionDisplacementNew.getElement(2);
				newZDerivedShapeFunction0 += newValue;
			}
			}
		
		// all nodal dofs have the same multiplier, then:
		// modified SGFEM Y-derived enrichment functions
		ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
		
		ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
		
		if (problemDimension == 2) {
			stableMultiplyFuncX.add(yDerivedMult1.get(0) - newXDerivedShapeFunction0);
			yDerivedMult.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(yDerivedMult2.get(0) - newYDerivedShapeFunction0);
			yDerivedMult.add(stableMultiplyFuncY);
		}
		if (problemDimension == 3) {
			stableMultiplyFuncX.add(yDerivedMult1.get(0) - newXDerivedShapeFunction0);
			yDerivedMult.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(yDerivedMult2.get(0) - newYDerivedShapeFunction0);
			yDerivedMult.add(stableMultiplyFuncY);
			stableMultiplyFuncZ.add(yDerivedMult2.get(0) - newZDerivedShapeFunction0);
			yDerivedMult.add(stableMultiplyFuncZ);
		}
		
		return yDerivedMult;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
		
		Element elementSon = localElement;
		
		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;
		
		//dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements

		Element elementFather = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element

		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();//creating a ArrayList for storing a global element
		
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global element
		
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);//setting the global element
		
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL , 2);
				
		//--/--passndo a coordenada g do global para o local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		//--/--
				
		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
				
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL , 3);
		//end dissimulation
				
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}
		
		//Function displacement on prescribed naturalCoordinate
		IVector zdev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
		IVector zdev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
		IVector devFunctionDisplacement = new IVector(2);
		devFunctionDisplacement.setElement(0, zdev1.getElement(0));
		devFunctionDisplacement.setElement(1, zdev2.getElement(0));
		//		
				
		//Storing functionDisplacement in two Arrays (one array for each dimension)	
		ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
		zDerivedMult1.add(devFunctionDisplacement.getElement(0));
		zDerivedMult2.add(devFunctionDisplacement.getElement(1));

		//**************************************************************************************
		GFemElement e = (GFemElement) elementSon;

		// Verifing if the element is global local step 3 - if the element is in step 3, now the element is global -
		// to verify if the element is step 3, look if the element has more than 1 element son
		if (((GFemElement) elementSon).isStep3()) {
			e = (GFemElement) elementFather;	
		}
		
		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		IVector nCgC = naturalCoordsInGlobalCoords;
		IMatrix derivedOrigShapeFunction = ((Shape) elementSon.getShape()).getDerivedShapeFunction(integPoint, cN);
		
		if (((GFemElement) elementSon).isStep3()) {
			//find global coordinate in local coordinate from father element --> to get the pu
			double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
			derivedOrigShapeFunction = ((Shape) elementFather.getShape()).getDerivedShapeFunction(natCoordInGlobalElement, cN);
		}
				
		int problemDimension = cN.getNumCol();

		ArrayList<ElementNode> incidence = elementFather.getIncidence();
		
		// calculating jacobian
		int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
		int jacobianNumCol = cN.getNumCol();
		IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
		jacobian.mul(derivedOrigShapeFunction, cN);

		IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

		// inverse of jacobian
		if (jacobianNumRows == jacobianNumCol) {
			if (problemDimension == 1) {
				j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
			} else if (problemDimension == 2) {
				j1.setElement(0, 0, jacobian.getElement(1, 1));
				j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
				j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
				j1.setElement(1, 1, jacobian.getElement(0, 0));
				j1.transpose();
				j1.setScale(1.0 / jacobian.determinantLU());
			} else if (problemDimension == 3) {
				j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
				j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
				j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
				j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
				j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
				j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

				j1.transpose();
				j1.setScale((1.0 / (jacobian.determinantLU())));
			}
		} else {
			j1 = new IMatrix(1, 1);
			j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
			problemDimension = 1;
		}

		// calculating PUGlobalDerived
		IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
		puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);
		
		// creating new ArrayLists (final DerivedShapeFunction)
		double newXDerivedShapeFunction0 = 0;
		double newYDerivedShapeFunction0 = 0;
		double newZDerivedShapeFunction0 = 0;
				
		int numberOfNodes = incidence.size();
		for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element
			
			double aNew = elementFather.getNode(contNode).getX();
			double bNew = elementFather.getNode(contNode).getY();
			double cNew = elementFather.getNode(contNode).getZ();
			
			double[] gNew = new double[3];
			gNew[0] = aNew;
			gNew[1] = bNew;
			gNew[2] = cNew;

			//dissimulation for take shape with localElementPU
			ArrayList<Element> tempLocalElementsNew = ((ArrayList<Element>) ((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); //storing the original local elements
			
			ArrayList<Element> tempLocalElements2New = new ArrayList<Element>();//creating a ArrayList for storing a global element
			
			tempLocalElements2New.add((Element) elementSon.getElementValues("GLOBAL_ELEMENT"));//adding the global element
			
			((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2New);//setting the global element
			
			GFemElement fatherNew = ((GFemElement) elementSon.getElementValues("GLOBAL_ELEMENT"));
			fatherNew.setElementValues(fatherNew.STEP_GL , 2);
			
			//--/--passing coordinate g from global to the local
			double[] natCoordNew = elementSon.getNaturalCoords(new IPoint3d(aNew, bNew, cNew)).getCoords();
			//--/--
			
			IMatrix shapeFunctionNew = ((EnrichedShape) elementSon.getShape()).getShapeFunction(natCoordNew, elementSon);
			
			((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElementsNew);
			fatherNew.setElementValues(fatherNew.STEP_GL , 3);
			//end dissimulation
			
			//IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(g, localElement);
			
			double[] nodalDisplacementOnDoubleNew = elementSon.getStateVariables();
			IMatrix nodalDisplacementNew = new IMatrix(nodalDisplacementOnDoubleNew.length / 2, 2);
			for (int i = 0; i < nodalDisplacementNew.getNumRow(); i++) {
				nodalDisplacementNew.setElement(i, 0, nodalDisplacementOnDoubleNew[2 * i]);
				nodalDisplacementNew.setElement(i, 1, nodalDisplacementOnDoubleNew[2 * i + 1]);
			}
		   
			//Function displacement on prescribed naturalCoordinate
			IVector functionDisplacementNew = shapeFunctionNew.mulDiagonal(nodalDisplacementNew);

			if (problemDimension == 2) {
				double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * functionDisplacementNew.getElement(0);
				newXDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * functionDisplacementNew.getElement(1);
				newYDerivedShapeFunction0 += newValue;
			}
			if (problemDimension == 3) {
				double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * functionDisplacementNew.getElement(0);
				newXDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * functionDisplacementNew.getElement(1);
				newYDerivedShapeFunction0 += newValue;
				
				newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * functionDisplacementNew.getElement(2);
				newZDerivedShapeFunction0 += newValue;
			}
			}
		
		// all nodal dofs have the same multiplier, then:
		// modified SGFEM Z-derived enrichment functions
		ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
		
		ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
		ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
		
		if (problemDimension == 2) {
			stableMultiplyFuncX.add(zDerivedMult1.get(0) - newXDerivedShapeFunction0);
			zDerivedMult.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(zDerivedMult2.get(0) - newYDerivedShapeFunction0);
			zDerivedMult.add(stableMultiplyFuncY);
		}
		if (problemDimension == 3) {
			stableMultiplyFuncX.add(zDerivedMult1.get(0) - newXDerivedShapeFunction0);
			zDerivedMult.add(stableMultiplyFuncX);
			stableMultiplyFuncY.add(zDerivedMult2.get(0) - newYDerivedShapeFunction0);
			zDerivedMult.add(stableMultiplyFuncY);
			stableMultiplyFuncZ.add(zDerivedMult2.get(0) - newZDerivedShapeFunction0);
			zDerivedMult.add(stableMultiplyFuncZ);
		}
		
		return zDerivedMult;
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * @return the original shape
	 */
	public Shape getOriginalShape() {
		return originalShape;
	}

	/** Set the original shape.
	 * @param originalShape original shape.
	 */
	public void setOriginalShape(Shape originalShape) {
		this.originalShape = originalShape;
	}
	
	@Override
	public int getNumberOfParameters() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setEnrichmentParameterX(ArrayList<Integer> parX) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEnrichmentParameterY(ArrayList<Integer> parY) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setEnrichmentParameters(ArrayList<Integer> parX,
			ArrayList<Integer> parY, ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode currentMfreeNode, Element element,
			ParametricElement parametricElement, AnalysisModel analysisModel) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode, Element element,
			ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode, Element element,
			ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode, Element element,
			ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}
}