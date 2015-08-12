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

/**
 * A class representing a polynomial enriched.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class GlobalLocalEnrichment extends EnrichmentType {

	private String label;

	/** {@inheritDoc} */
	public String getLabel() {
		return this.label;
	}

	/** {@inheritDoc} */
	public void setLabel(String label) {
		this.label = label;
	}

	@Override
	public int getNumberOfParameters() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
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
	public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub

	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		// test
//		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
//		double h = scf.getDoublePointValue(0);
//
//		double m = 0;
//		double n = 0;
//
//		if (currentNode.getNode().getLabel() == "1") {
//			m = -1;
//			n = -1;
//		}
//		if (currentNode.getNode().getLabel() == "2") {
//			m = -1;
//			n = 1;
//		}
//		if (currentNode.getNode().getLabel() == "3") {
//			m = 1;
//			n = -1;
//		}
//		if (currentNode.getNode().getLabel() == "4") {
//			m = 1;
//			n = 1;
//		}
		// finish test

	

		// dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = 
				((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); // storing the
																																	// original local elements
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating a ArrayList for
																			// storing a global element
		//
		Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element
//***
		
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(GFemElement.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoord, localElement);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(GFemElement.STEP_GL, 3);
		// end dissimulation

		// IMatrix shapeFunction = ((EnrichedShape)
		// localElement.getShape()).getShapeFunction(g, localElement);

		IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();				
		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		
		// Storing different dimensions in one multidimensional array
		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
		
		if (problemDimension == 2) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
			}
		
		

		// Function displacement on prescribed naturalCoordinate
		IVector functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);
		//

		// Storing functionDisplacement in two Arrays (one array for each dimension)
		ArrayList<Double> functionDisplacementX = new ArrayList<Double>();
		ArrayList<Double> functionDisplacementY = new ArrayList<Double>();
		functionDisplacementX.add(functionDisplacement.getElement(0));
		functionDisplacementY.add(functionDisplacement.getElement(1));
		//
		multipliers.add(functionDisplacementX);
		multipliers.add(functionDisplacementY);
		//

		} else if (problemDimension == 3) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
			
			// Function displacement on prescribed naturalCoordinate
			IVector functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);

			// Storing functionDisplacement in two Arrays (one array for each dimension)
			ArrayList<Double> functionDisplacementX = new ArrayList<Double>();
			ArrayList<Double> functionDisplacementY = new ArrayList<Double>();
			ArrayList<Double> functionDisplacementZ = new ArrayList<Double>();
			functionDisplacementX.add(functionDisplacement.getElement(0));
			functionDisplacementY.add(functionDisplacement.getElement(1));
			functionDisplacementZ.add(functionDisplacement.getElement(2));
			//
			multipliers.add(functionDisplacementX);
			multipliers.add(functionDisplacementY);
			multipliers.add(functionDisplacementZ);
			//
		}
		return multipliers;
	}

	// MODIFICADO PARA GLOBAL LOCAL
	// @Override
	// public ArrayList<Double> getEnrichmentMultipliers(IVector
	// naturalCoordsInGlobalCoords, ElementNode currentNode, Element
	// localElement) {
	//
	// ArrayList<Double> multipliers = new ArrayList<Double>();
	//
	// double a = naturalCoordsInGlobalCoords.getElement(0);
	// double b = naturalCoordsInGlobalCoords.getElement(1);
	// double c = naturalCoordsInGlobalCoords.getElement(2);
	//
	// double[] g = new double[3];
	// g[0] = a;
	// g[1] = b;
	// g[2] = c;
	//
	// //dissimulation for take shape with localElementPU
	// ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element)
	// localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));//storing
	// the original local elements
	// ArrayList<Element> tempLocalElements2 = new
	// ArrayList<Element>();//creating a ArrayList for storing a global element
	// tempLocalElements2.add((Element)
	// localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global
	// element
	// ((Element)
	// localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS",
	// tempLocalElements2);//setting the global element
	//
	// IVector shapeFunction = ((EnrichedShape)
	// localElement.getShape()).getShapeFunction(g, localElement);
	//
	// ((Element)
	// localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS",
	// tempLocalElements);
	// //end simulation
	//
	// double[] nodalDisplacementOnDouble = localElement.getStateVariables();
	// IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length
	// / 2, 2);
	// for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	// nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
	// nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
	// }
	//
	// IVector multip = new IVector(nodalDisplacement.getNumCol());
	// multip.mult(shapeFunction, nodalDisplacement);
	//
	// for (int i = 0; i < multip.getSize(); i++) {
	// multipliers.add(multip.getElement(i));
	// }
	//
	// return multipliers;
	// }

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {

		ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		// test
//		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
//		double h = scf.getDoublePointValue(0);
//
//		double m = 0;
//		double n = 0;
//
//		if (currentNode.getNode().getLabel() == "1") {
//			m = -1;
//			n = -1;
//		}
//		if (currentNode.getNode().getLabel() == "2") {
//			m = -1;
//			n = 1;
//		}
//		if (currentNode.getNode().getLabel() == "3") {
//			m = 1;
//			n = -1;
//		}
//		if (currentNode.getNode().getLabel() == "4") {
//			m = 1;
//			n = 1;
//		}
		// finish test

		// IMatrix derivedShapeFunction = ((EnrichedShape)
		// localElement.getShape()).getDerivedShapeFunction(g, localElement);

		// double[] nodalDisplacementOnDouble =
		// localElement.getStateVariables();
		// IMatrix nodalDisplacement = new
		// IMatrix(nodalDisplacementOnDouble.length / 2, 1);
		// for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
		// nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
		// }

		// IMatrix derivedShapeFunctionX = derivedShapeFunction.getRow2(0);

		// //dissimulation for take shape with localElementPU
		// ArrayList<Element> tempLocalElements = ((ArrayList<Element>)
		// ((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
		// //storing the original local elements
		// ArrayList<Element> tempLocalElements2 = new
		// ArrayList<Element>();//creating a ArrayList for storing a global
		// element
		// tempLocalElements2.add((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global
		// element
		// ((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS",
		// tempLocalElements2);//setting the global element
		//
		// //--/--passndo a coordenada g do global para o local
		// double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b,
		// c)).getCoords();
		// //--/--
		//
		// IMatrix derivedShapeFunction = ((EnrichedShape)
		// localElement.getShape()).getDerivedShapeFunction(natCoord,
		// localElement);
		//
		// ((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS",
		// tempLocalElements);
		// //end dissimulation

		// dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = 
				((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); // storing the
																																	// original local elements
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating a ArrayList for
																			// storing a global element
		//
		Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element
//***
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(GFemElement.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(GFemElement.STEP_GL, 3);
		// end dissimulation

		IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();				
		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		
		if (problemDimension == 2) {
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
	
			// Storing functionDisplacement in two Arrays (one array for each dimension)
			ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
			ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
			xDerivedMult1.add(devFunctionDisplacement.getElement(0));
			xDerivedMult2.add(devFunctionDisplacement.getElement(1));
			xDerivedMult.add(xDerivedMult1);
			xDerivedMult.add(xDerivedMult2);
			
		} else if (problemDimension == 3) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
	
			IVector xdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
			IVector xdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
			IVector xdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
			IVector devFunctionDisplacement = new IVector(3);
			devFunctionDisplacement.setElement(0, xdev1.getElement(0));
			devFunctionDisplacement.setElement(1, xdev2.getElement(0));
			devFunctionDisplacement.setElement(2, xdev3.getElement(0));
			//
	
			// Storing functionDisplacement in two Arrays (one array for each dimension)
			ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
			ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
			ArrayList<Double> xDerivedMult3 = new ArrayList<Double>();
			xDerivedMult1.add(devFunctionDisplacement.getElement(0));
			xDerivedMult2.add(devFunctionDisplacement.getElement(1));
			xDerivedMult3.add(devFunctionDisplacement.getElement(2));
			xDerivedMult.add(xDerivedMult1);
			xDerivedMult.add(xDerivedMult2);
			xDerivedMult.add(xDerivedMult3);
		}

		return xDerivedMult;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {

		ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

//		// test
//		PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
//		double h = scf.getDoublePointValue(0);
//
//		double m = 0;
//		double n = 0;
//
//		if (currentNode.getNode().getLabel() == "1") {
//			m = -1;
//			n = -1;
//		}
//		if (currentNode.getNode().getLabel() == "2") {
//			m = -1;
//			n = 1;
//		}
//		if (currentNode.getNode().getLabel() == "3") {
//			m = 1;
//			n = -1;
//		}
//		if (currentNode.getNode().getLabel() == "4") {
//			m = 1;
//			n = 1;
//		}
		// finish test

		// IMatrix derivedShapeFunction = ((EnrichedShape)
		// localElement.getShape()).getDerivedShapeFunction(g, localElement);

		// double[] nodalDisplacementOnDouble =
		// localElement.getStateVariables();
		// IMatrix nodalDisplacement = new
		// IMatrix(nodalDisplacementOnDouble.length / 2, 1);
		// for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
		// nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
		// }

		// IMatrix derivedShapeFunctionX = derivedShapeFunction.getRow2(0);

		// //dissimulation for take shape with localElementPU
		// ArrayList<Element> tempLocalElements = ((ArrayList<Element>)
		// ((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
		// //storing the original local elements
		// ArrayList<Element> tempLocalElements2 = new
		// ArrayList<Element>();//creating a ArrayList for storing a global
		// element
		// tempLocalElements2.add((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT"));//adding the global
		// element
		// ((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS",
		// tempLocalElements2);//setting the global element
		//
		// //--/--passndo a coordenada g do global para o local
		// double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b,
		// c)).getCoords();
		// //--/--
		//
		// IMatrix derivedShapeFunction = ((EnrichedShape)
		// localElement.getShape()).getDerivedShapeFunction(natCoord,
		// localElement);
		//
		// ((Element)
		// localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS",
		// tempLocalElements);
		// //end dissimulation

		// dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = 
				((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); // storing the
																																	// original local elements
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating a ArrayList for
																			// storing a global element
		//
		Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element
//***
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(GFemElement.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(GFemElement.STEP_GL, 3);
		// end dissimulation

		IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();				
		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		
		if (problemDimension == 2) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
			}
	
			// Function displacement on prescribed naturalCoordinate
			IVector ydev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
			IVector ydev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
			IVector devFunctionDisplacement = new IVector(2);
			devFunctionDisplacement.setElement(0, ydev1.getElement(0));
			devFunctionDisplacement.setElement(1, ydev2.getElement(0));
			//
	
			// Storing functionDisplacement in two Arrays (one array for each
			// dimension)
			ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
			ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
			yDerivedMult1.add(devFunctionDisplacement.getElement(0));
			yDerivedMult2.add(devFunctionDisplacement.getElement(1));
			yDerivedMult.add(yDerivedMult1);
			yDerivedMult.add(yDerivedMult2);
		
		} else if (problemDimension == 3) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
	
			IVector ydev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
			IVector ydev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
			IVector ydev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
			IVector devFunctionDisplacement = new IVector(3);
			devFunctionDisplacement.setElement(0, ydev1.getElement(0));
			devFunctionDisplacement.setElement(1, ydev2.getElement(0));
			devFunctionDisplacement.setElement(2, ydev3.getElement(0));
			//
	
			// Storing functionDisplacement in two Arrays (one array for each dimension)
			ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
			ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
			ArrayList<Double> yDerivedMult3 = new ArrayList<Double>();
			yDerivedMult1.add(devFunctionDisplacement.getElement(0));
			yDerivedMult2.add(devFunctionDisplacement.getElement(1));
			yDerivedMult3.add(devFunctionDisplacement.getElement(2));
			yDerivedMult.add(yDerivedMult1);
			yDerivedMult.add(yDerivedMult2);
			yDerivedMult.add(yDerivedMult3);
		}

		return yDerivedMult;
	}

	// @Override
	// public ArrayList<ArrayList<Double>>
	// getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
	// ElementNode currentNode, Element localElement) {
	//
	// ArrayList<ArrayList<Double>> yDerivedMult = new
	// ArrayList<ArrayList<Double>>();
	//
	// double a = naturalCoordsInGlobalCoords.getElement(0);
	// double b = naturalCoordsInGlobalCoords.getElement(1);
	// double c = naturalCoordsInGlobalCoords.getElement(2);
	//
	// double[] g = new double[3];
	// g[0] = a;
	// g[1] = b;
	// g[2] = c;
	//
	// //IMatrix derivedShapeFunction = ((EnrichedShape)
	// localElement.getShape()).getDerivedShapeFunction(g, localElement);
	//
	// double[] nodalDisplacementOnDouble = localElement.getStateVariables();
	// IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length
	// / 2, 2);
	// for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	// nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
	// nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
	// }
	//
	// //IMatrix derivedShapeFunctionY = derivedShapeFunction.getRow2(1);
	//
	// ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
	// ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
	// yDerivedMult1.add(1.0);
	// yDerivedMult2.add(1.0);
	// yDerivedMult.add(yDerivedMult1);
	// yDerivedMult.add(yDerivedMult2);
	//
	// return yDerivedMult;
	// }

	@SuppressWarnings("unused")
	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
			double[] integPoint, ElementNode currentNode, Element localElement) {

		ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		// dissimulation for take shape with localElementPU
		ArrayList<Element> tempLocalElements = 
				((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); // storing the
																																	// original local elements
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating a ArrayList for
																			// storing a global element
		//
		Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");//defining the global element
//***
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(GFemElement.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(GFemElement.STEP_GL, 3);
		// end dissimulation

		IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();				
		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		
		if (problemDimension == 2) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
			}
	
			// Function displacement on prescribed naturalCoordinate
			IVector ydev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
			IVector ydev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
			IVector devFunctionDisplacement = new IVector(2);
			devFunctionDisplacement.setElement(0, ydev1.getElement(0));
			devFunctionDisplacement.setElement(1, ydev2.getElement(0));
			//
	
			// Storing functionDisplacement in two Arrays (one array for each
			// dimension)
			ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
			ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
			zDerivedMult1.add(devFunctionDisplacement.getElement(0));
			zDerivedMult2.add(devFunctionDisplacement.getElement(1));
			zDerivedMult.add(zDerivedMult1);
			zDerivedMult.add(zDerivedMult2);
		
		} else if (problemDimension == 3) {
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
	
			IVector zdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
			IVector zdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
			IVector zdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
			IVector devFunctionDisplacement = new IVector(3);
			devFunctionDisplacement.setElement(0, zdev1.getElement(0));
			devFunctionDisplacement.setElement(1, zdev2.getElement(0));
			devFunctionDisplacement.setElement(2, zdev3.getElement(0));
			//
	
			// Storing functionDisplacement in two Arrays (one array for each dimension)
			ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
			ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
			ArrayList<Double> zDerivedMult3 = new ArrayList<Double>();
			zDerivedMult1.add(devFunctionDisplacement.getElement(0));
			zDerivedMult2.add(devFunctionDisplacement.getElement(1));
			zDerivedMult3.add(devFunctionDisplacement.getElement(2));
			zDerivedMult.add(zDerivedMult1);
			zDerivedMult.add(zDerivedMult2);
			zDerivedMult.add(zDerivedMult3);
		}

		return zDerivedMult;
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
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

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getOriginalShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setOriginalShape(Shape originalShape) {
		// TODO Auto-generated method stub
		
	}
}