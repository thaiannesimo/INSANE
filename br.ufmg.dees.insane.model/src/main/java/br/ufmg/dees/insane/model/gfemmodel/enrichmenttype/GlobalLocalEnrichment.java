/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a polynomial enriched.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira, Mohammad Malekan
 * @since October 2010, last modified July 2016
 */
public class GlobalLocalEnrichment extends EnrichmentType {
  private String label;
  private Shape originalShape;

  /** {@inheritDoc} */
  public String getLabel() {
    return this.label;
  }

  /** {@inheritDoc} */
  public void setLabel(String label) {
    this.label = label;
  }

  @SuppressWarnings("unchecked")
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {


	    double a = naturalCoordsInGlobalCoords.getElement(0);
	    double b = naturalCoordsInGlobalCoords.getElement(1);
	    double c = naturalCoordsInGlobalCoords.getElement(2);

	    double[] g = new double[3];
	    g[0] = a;
	    g[1] = b;
	    g[2] = c;

	    // dissimulation for take shape with localElementPU
	    // storing the original local elements
	    ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement
	        .getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
	    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating
	                                                                      // a
	                                                                      // ArrayList
	                                                                      // for
	    // storing a global element
	    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding
	                                                                                       // the
	    // global element
	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting
	                                                                                                                        // the
	    // global element
	    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
	    father.setElementValues(father.STEP_GL, 2);

	    // --/--passing the coordinate of g from global to local
	    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
	    // --/--

	    // 4x2 -GMF
	    IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoord, localElement);

	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
	    father.setElementValues(father.STEP_GL, 3);
	    // end dissimulation

	    // IMatrix shapeFunction = ((EnrichedShape)
	    // localElement.getShape()).getShapeFunction(g, localElement);

	    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
	    int problemDimension = cN.getNumCol();
	    double[] nodalDisplacementOnDouble = localElement.getStateVariables();

	    // Storing different dimensions in one multidimensional array
	    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
	    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
	    // 8x2 - GMF
	    IMatrix shapeFunc = localElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);

	    // Storing functionDisplacement in two Arrays (one array for each dimension)
	    ArrayList<Double> functionDisplacementX = new ArrayList<Double>();
	    ArrayList<Double> functionDisplacementY = new ArrayList<Double>();
	    ArrayList<Double> functionDisplacementZ = new ArrayList<Double>();

	    IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
	    // Function displacement on prescribed naturalCoordinate
	    IVector functionDisplacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);

	    if (problemDimension == 2) {
	      if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
	        functionDisplacementX.add(functionDisplacement.getElement(0));
	        functionDisplacementY.add(functionDisplacement.getElement(1));
	        functionDisplacementZ.add(functionDisplacement.getElement(2));
	        //
	        multipliers.add(functionDisplacementX);
	        multipliers.add(functionDisplacementY);
	        multipliers.add(functionDisplacementZ);
	        //
	      } else {
	        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
	        for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	          nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
	          nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
	        }
	        functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);

	        // IVector nodalDisplacementOnDoubleVec = new
	        // IVector(nodalDisplacementOnDouble);
	        // Function displacement on prescribed naturalCoordinate
	        // IVector functionDisplacement =
	        // shapeFunc.mul(nodalDisplacementOnDoubleVec);

	        functionDisplacementX.add(functionDisplacement.getElement(0));
	        functionDisplacementY.add(functionDisplacement.getElement(1));
	        //
	        multipliers.add(functionDisplacementX);
	        multipliers.add(functionDisplacementY);
	        //
	      }

	    } else if (problemDimension == 3) {
	      // IMatrix nodalDisplacement = new
	      // IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	      // for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
	      // nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	      // nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i +
	      // 1]);
	      // nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i +
	      // 2]);
	      // }
	      // IVector nodalDisplacementOnDoubleVec = new
	      // IVector(nodalDisplacementOnDouble);
	      // // Function displacement on prescribed naturalCoordinate
	      // IVector functionDisplacement =
	      // shapeFunc.mul(nodalDisplacementOnDoubleVec);
	    	
	    	//Inicio Karla Novo
	        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	        for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	          nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	          nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
	          nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
	        }
	        functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);
	        //Fim Karla Novo

	      functionDisplacementX.add(functionDisplacement.getElement(0));
	      functionDisplacementY.add(functionDisplacement.getElement(1));
	      functionDisplacementZ.add(functionDisplacement.getElement(2));
	      multipliers.add(functionDisplacementX);
	      multipliers.add(functionDisplacementY);
	      multipliers.add(functionDisplacementZ);
	      //
	    }
	    return multipliers;

  }

  @SuppressWarnings("unchecked")
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {

	  ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

	    double a = naturalCoordsInGlobalCoords.getElement(0);
	    double b = naturalCoordsInGlobalCoords.getElement(1);
	    double c = naturalCoordsInGlobalCoords.getElement(2);

	    double[] g = new double[3];
	    g[0] = a;
	    g[1] = b;
	    g[2] = c;

	    // dissimulation for take shape with localElementPU
	    ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement
	        .getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); // storing
	                                                                                  // the
	    // original local elements
	    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating
	                                                                      // a
	                                                                      // ArrayList
	                                                                      // for
	    // storing a global element
	    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding
	                                                                                       // the
	    // global element
	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting
	                                                                                                                        // the
	    // global element
	    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
	    father.setElementValues(father.STEP_GL, 2);

	    // --/--passing the coordinate of g from global to local
	    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
	    // --/--

	    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord,
	        localElement);
	    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
	    IVector origShapeFunc = originalShape.getShapeFunction(natCoord, cN);

	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
	    father.setElementValues(father.STEP_GL, 3);
	    // end dissimulation

	    int problemDimension = cN.getNumCol();
	    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
	    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));

	    // IMatrix derivShapeFun =
	    // localElement.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunction,
	    // localDerivates, origShapeFunc, cN);

	    // Storing functionDisplacement in two Arrays (one array for each dimension)
	    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
	    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
	    ArrayList<Double> xDerivedMult3 = new ArrayList<Double>();

	    if (problemDimension == 2) {
	      if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
	        // IMatrix derivShapeFun = ((GFemAnalysisModel)
	        // localElement.getAnalysisModel())
	        // .getStateVariablesOperator(derivedShapeFunction, localDerivates);
	        // IVector nodalDisplacementOnDoubleVec = new
	        // IVector(nodalDisplacementOnDouble);
	        // IVector devFunctionDisplacement =
	        // derivShapeFun.mul(nodalDisplacementOnDoubleVec);
	        //
	        // devFunctionDisplacement =
	        // derivShapeFun.mul(nodalDisplacementOnDoubleVec);
	        //
	        // xDerivedMult1.add(devFunctionDisplacement.getElement(0));
	        // xDerivedMult2.add(devFunctionDisplacement.getElement(2));
	        // xDerivedMult3.add(devFunctionDisplacement.getElement(4));
	        // xDerivedMult.add(xDerivedMult1);
	        // xDerivedMult.add(xDerivedMult2);
	        // xDerivedMult.add(xDerivedMult3);

	      } else {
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
	        // IVector nodalDisplacementOnDoubleVec = new
	        // IVector(nodalDisplacementOnDouble);
	        //
	        // IVector devFunctionDisplacement =
	        // derivShapeFun.mul(nodalDisplacementOnDoubleVec);

	        xDerivedMult1.add(devFunctionDisplacement.getElement(0));
	        xDerivedMult2.add(devFunctionDisplacement.getElement(1));
	        xDerivedMult.add(xDerivedMult1);
	        xDerivedMult.add(xDerivedMult2);
	      }

	    } else if (problemDimension == 3) {
	      // IMatrix nodalDisplacement = new
	      // IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	      // for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
	      // nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	      // nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i +
	      // 1]);
	      // nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i +
	      // 2]);
	      // }
	      //
	      // IVector xdev1 =
	      // derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
	      // IVector xdev2 =
	      // derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
	      // IVector xdev3 =
	      // derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
	      IVector devFunctionDisplacement = new IVector(3);
	      // devFunctionDisplacement.setElement(0, xdev1.getElement(0));
	      // devFunctionDisplacement.setElement(1, xdev2.getElement(0));
	      // devFunctionDisplacement.setElement(2, xdev3.getElement(0));
	      //
	      //Inicio Karla Novo
	      IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	      for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	        nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	        nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
	        nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
	      }
	  
	      IVector xdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
	      IVector xdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
	      IVector xdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
	    
	      devFunctionDisplacement.setElement(0, xdev1.getElement(0));
	      devFunctionDisplacement.setElement(1, xdev2.getElement(0));
	      devFunctionDisplacement.setElement(2, xdev3.getElement(0));
	      //Fim Karla Novo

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
      ElementNode currentNode, Element localElement) {

	  ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

	    double a = naturalCoordsInGlobalCoords.getElement(0);
	    double b = naturalCoordsInGlobalCoords.getElement(1);
	    double c = naturalCoordsInGlobalCoords.getElement(2);

	    double[] g = new double[3];
	    g[0] = a;
	    g[1] = b;
	    g[2] = c;

	    // dissimulation for take shape with localElementPU
	    ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement
	        .getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); // storing
	                                                                                  // the
	    // original local elements
	    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating
	                                                                      // a
	                                                                      // ArrayList
	                                                                      // for

	    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding
	                                                                                       // the
	    // global element
	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting
	                                                                                                                        // the
	    // global element
	    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
	    father.setElementValues(father.STEP_GL, 2);

	    // --/--passing the coordinate of g from global to local
	    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
	    // --/--

	    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord,
	        localElement);
	    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
	    IVector origShapeFunc = originalShape.getShapeFunction(natCoord, cN);

	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
	    father.setElementValues(father.STEP_GL, 3);
	    // end dissimulation

	    int problemDimension = cN.getNumCol();
	    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
	    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
	    // derivShapeFun =
	    // localElement.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunction,
	    // localDerivates, origShapeFunc, cN);

	    // Storing functionDisplacement in two Arrays (one array for each dimension)
	    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
	    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
	    ArrayList<Double> yDerivedMult3 = new ArrayList<Double>();

	    if (problemDimension == 2) {
	      if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
	        // IMatrix derivShapeFun = ((GFemAnalysisModel)
	        // localElement.getAnalysisModel())
	        // .getStateVariablesOperator(derivedShapeFunction, localDerivates);
	        // IVector nodalDisplacementOnDoubleVec = new
	        // IVector(nodalDisplacementOnDouble);
	        // IVector devFunctionDisplacement =
	        // derivShapeFun.mul(nodalDisplacementOnDoubleVec);
	        //
	        // devFunctionDisplacement =
	        // derivShapeFun.mul(nodalDisplacementOnDoubleVec);
	        //
	        // yDerivedMult1.add(devFunctionDisplacement.getElement(1));
	        // yDerivedMult2.add(devFunctionDisplacement.getElement(3));
	        // yDerivedMult3.add(devFunctionDisplacement.getElement(5));
	        // yDerivedMult.add(yDerivedMult1);
	        // yDerivedMult.add(yDerivedMult2);
	        // yDerivedMult.add(yDerivedMult3);

	      } else {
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
	        // IVector nodalDisplacementOnDoubleVec = new
	        // IVector(nodalDisplacementOnDouble);
	        //
	        // IVector devFunctionDisplacement =
	        // derivShapeFun.mul(nodalDisplacementOnDoubleVec);

	        yDerivedMult1.add(devFunctionDisplacement.getElement(0));
	        yDerivedMult2.add(devFunctionDisplacement.getElement(1));
	        yDerivedMult.add(yDerivedMult1);
	        yDerivedMult.add(yDerivedMult2);
	      }

	    } else if (problemDimension == 3) {
	      // IMatrix nodalDisplacement = new
	      // IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	      // for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
	      // nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	      // nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i +
	      // 1]);
	      // nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i +
	      // 2]);
	      // }
	      //
	      // IVector ydev1 =
	      // derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
	      // IVector ydev2 =
	      // derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
	      // IVector ydev3 =
	      // derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
	      IVector devFunctionDisplacement = new IVector(3);
	      // devFunctionDisplacement.setElement(0, ydev1.getElement(0));
	      // devFunctionDisplacement.setElement(1, ydev2.getElement(0));
	      // devFunctionDisplacement.setElement(2, ydev3.getElement(0));
	      //
	    //Inicio Karla Novo
	      IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	      for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	        nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	        nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
	        nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
	      }
	  
	      // Function displacement on prescribed naturalCoordinate
	      IVector ydev1 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(0));
	      IVector ydev2 = derivedShapeFunction.getRow2(4).mul(nodalDisplacement.getColumn(1));
	      IVector ydev3 = derivedShapeFunction.getRow2(5).mul(nodalDisplacement.getColumn(2));
	    
	      devFunctionDisplacement.setElement(0, ydev1.getElement(0));
	      devFunctionDisplacement.setElement(1, ydev2.getElement(0));
	      devFunctionDisplacement.setElement(2, ydev3.getElement(0));
	      //Fim Karla Novo

	      yDerivedMult1.add(devFunctionDisplacement.getElement(0));
	      yDerivedMult2.add(devFunctionDisplacement.getElement(1));
	      yDerivedMult3.add(devFunctionDisplacement.getElement(2));
	      yDerivedMult.add(yDerivedMult1);
	      yDerivedMult.add(yDerivedMult2);
	      yDerivedMult.add(yDerivedMult3);
	    }

	    return yDerivedMult;
  }

  @SuppressWarnings("unused")
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {

	    //branch karla inicio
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
	    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
	                                              // global element
	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
	                                                              // global element
	    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
	    father.setElementValues(father.STEP_GL, 2);

	    // --/--passing the coordinate of g from global to local
	    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
	    // --/--

	    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
	    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
	    IVector origShapeFunc = originalShape.getShapeFunction(natCoord, cN);

	    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
	    father.setElementValues(father.STEP_GL, 3);
	    // end dissimulation

	    int problemDimension = cN.getNumCol();
	    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
	    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
	    IMatrix derivShapeFun = localElement.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunction, localDerivates, origShapeFunc, cN);
	    
	    // Storing functionDisplacement in two Arrays (one array for each dimension)
	    ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
	    ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
	    ArrayList<Double> zDerivedMult3 = new ArrayList<Double>();
	    
	    IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
	    IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);
	    
	    if (problemDimension == 2) {
	      if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
	        zDerivedMult1.add(devFunctionDisplacement.getElement(0));
	        zDerivedMult2.add(devFunctionDisplacement.getElement(1));
	        zDerivedMult3.add(devFunctionDisplacement.getElement(2));
	        zDerivedMult.add(zDerivedMult1);
	        zDerivedMult.add(zDerivedMult2);
	        zDerivedMult.add(zDerivedMult3);
	      } else {
	        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
	        for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	          nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
	          nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
	        }
	    
	        // Function displacement on prescribed naturalCoordinate
	        IVector ydev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
	        IVector ydev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
//	        IVector devFunctionDisplacement = new IVector(2);
	        devFunctionDisplacement.setElement(0, ydev1.getElement(0));
	        devFunctionDisplacement.setElement(1, ydev2.getElement(0));
	        //
//	        IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
//	        
//	        IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);

	        zDerivedMult1.add(devFunctionDisplacement.getElement(0));
	        zDerivedMult2.add(devFunctionDisplacement.getElement(1));
	        zDerivedMult.add(zDerivedMult1);
	        zDerivedMult.add(zDerivedMult2);
	      }
	    
	    } else if (problemDimension == 3) {
//	      IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
//	      for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
//	        nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
//	        nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
//	        nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
//	      }
	//  
//	      IVector zdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
//	      IVector zdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
//	      IVector zdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
//	      IVector devFunctionDisplacement = new IVector(3);
//	      devFunctionDisplacement.setElement(0, zdev1.getElement(0));
//	      devFunctionDisplacement.setElement(1, zdev2.getElement(0));
//	      devFunctionDisplacement.setElement(2, zdev3.getElement(0));
	      //
	      
	      //Inicio Karla Novo
	      IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
	      for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
	        nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
	        nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
	        nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
	      }
	  
	      // Function displacement on prescribed naturalCoordinate
	      IVector ydev1 = derivedShapeFunction.getRow2(6).mul(nodalDisplacement.getColumn(0));
	      IVector ydev2 = derivedShapeFunction.getRow2(7).mul(nodalDisplacement.getColumn(1));
	      IVector ydev3 = derivedShapeFunction.getRow2(8).mul(nodalDisplacement.getColumn(2));
//	      IVector devFunctionDisplacement = new IVector(2);
	      devFunctionDisplacement.setElement(0, ydev1.getElement(0));
	      devFunctionDisplacement.setElement(1, ydev2.getElement(0));
	      devFunctionDisplacement.setElement(2, ydev3.getElement(0));
	      //Fim Karla Novo

	      zDerivedMult1.add(devFunctionDisplacement.getElement(0));
	      zDerivedMult2.add(devFunctionDisplacement.getElement(1));
	      zDerivedMult3.add(devFunctionDisplacement.getElement(2));
	      zDerivedMult.add(zDerivedMult1);
	      zDerivedMult.add(zDerivedMult2);
	      zDerivedMult.add(zDerivedMult3);
	    }

	    return zDerivedMult;
	    //branch karla fim
  }


  /**
   * @return the original shape
   */
  public Shape getOriginalShape() {
    return originalShape;
  }

  /**
   * Set the original shape.
   * 
   * @param originalShape original shape.
   */
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode,
      Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  // @Override
  // public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector
  // naturalCoordsInGlobalCoords,
  // ElementNode currentNode, Element element) {
  // // TODO Auto-generated method stub
  // return null;
  // }

  // @Override
  // public ArrayList<ArrayList<Double>>
  // getXDerivedEnrichmentMultipliers(IVector
  // naturalCoordsInGlobalCoords,
  // ElementNode currentNode, Element localElement) {
  // // TODO Auto-generated method stub
  // return null;
  // }

  // @Override
  // public ArrayList<ArrayList<Double>>
  // getYDerivedEnrichmentMultipliers(IVector
  // naturalCoordsInGlobalCoords,
  // ElementNode currentNode, Element localElement) {
  // // TODO Auto-generated method stub
  // return null;
  // }

  // @Override
  // public ArrayList<ArrayList<Double>>
  // getZDerivedEnrichmentMultipliers(IVector
  // naturalCoordsInGlobalCoords,
  // ElementNode currentNode, Element localElement) {
  // // TODO Auto-generated method stub
  // return null;
  // }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
	  //karla branch inicio
	  	double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		// dissimulation for take shape with localElementPU
	  // storing the original local elements
		ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")); 
		ArrayList<Element> tempLocalElements2 = new ArrayList<Element>(); // creating a ArrayList for
																			// storing a global element
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(natCoord, localElement);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL, 3);
		// end dissimulation

		// IMatrix shapeFunction = ((EnrichedShape)
		// localElement.getShape()).getShapeFunction(g, localElement);

		IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();				
		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		
		// Storing different dimensions in one multidimensional array
		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
		IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
		IMatrix shapeFunc = localElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
		
		// Storing functionDisplacement in two Arrays (one array for each dimension)
		ArrayList<Double> functionDisplacementX = new ArrayList<Double>();
		ArrayList<Double> functionDisplacementY = new ArrayList<Double>();
		ArrayList<Double> functionDisplacementZ = new ArrayList<Double>();
		
		IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
		// Function displacement on prescribed naturalCoordinate
		IVector functionDisplacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
		
		if (problemDimension == 2) {
			if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
				functionDisplacementX.add(functionDisplacement.getElement(0));
				functionDisplacementY.add(functionDisplacement.getElement(1));
				functionDisplacementZ.add(functionDisplacement.getElement(2));
				//
				multipliers.add(functionDisplacementX);
				multipliers.add(functionDisplacementY);
				multipliers.add(functionDisplacementZ);
				//
			} else {
				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
					nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
					nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
				}
				functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);
				
//				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
				// Function displacement on prescribed naturalCoordinate
//				IVector functionDisplacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
				
				functionDisplacementX.add(functionDisplacement.getElement(0));
				functionDisplacementY.add(functionDisplacement.getElement(1));
				//
				multipliers.add(functionDisplacementX);
				multipliers.add(functionDisplacementY);
				//
			}

		} else if (problemDimension == 3) {
//			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
//			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
//				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
//				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
//				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
//			}
//			IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
//			// Function displacement on prescribed naturalCoordinate
//			IVector functionDisplacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);

			//Inicio Karla Novo
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
			functionDisplacement = shapeFunction.mulDiagonal(nodalDisplacement);
			//Fim Karla Novo
			
			
			functionDisplacementX.add(functionDisplacement.getElement(0));
			functionDisplacementY.add(functionDisplacement.getElement(1));
			functionDisplacementZ.add(functionDisplacement.getElement(2));
			multipliers.add(functionDisplacementX);
			multipliers.add(functionDisplacementY);
			multipliers.add(functionDisplacementZ);
			//
		}
		return multipliers;
		//branch karla fim
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element localElement) {
    //karla branch inicio
	  ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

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
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
		IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
		IVector origShapeFunc = originalShape.getShapeFunction(natCoord, cN);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL, 3);
		// end dissimulation
				
		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
		
//		IMatrix derivShapeFun = localElement.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunction, localDerivates, origShapeFunc, cN);
		
		// Storing functionDisplacement in two Arrays (one array for each dimension)
		ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
		ArrayList<Double> xDerivedMult3 = new ArrayList<Double>();
		
		if (problemDimension == 2) {
			if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
			  IMatrix derivShapeFun = ((GFemAnalysisModel) localElement.getAnalysisModel()).getStateVariablesOperator(derivedShapeFunction, localDerivates);
			  IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
		    IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);
		    
		    devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);
				
				xDerivedMult1.add(devFunctionDisplacement.getElement(0));
				xDerivedMult2.add(devFunctionDisplacement.getElement(2));
				xDerivedMult3.add(devFunctionDisplacement.getElement(4));
				xDerivedMult.add(xDerivedMult1);
				xDerivedMult.add(xDerivedMult2);
				xDerivedMult.add(xDerivedMult3);
				
			} else {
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
//				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
//				
//				IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);

				xDerivedMult1.add(devFunctionDisplacement.getElement(0));
				xDerivedMult2.add(devFunctionDisplacement.getElement(1));
				xDerivedMult.add(xDerivedMult1);
				xDerivedMult.add(xDerivedMult2);
			}
			
		} else if (problemDimension == 3) {
//			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
//			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
//				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
//				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
//				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
//			}
//	
//			IVector xdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
//			IVector xdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
//			IVector xdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
			IVector devFunctionDisplacement = new IVector(3);
//			devFunctionDisplacement.setElement(0, xdev1.getElement(0));
//			devFunctionDisplacement.setElement(1, xdev2.getElement(0));
//			devFunctionDisplacement.setElement(2, xdev3.getElement(0));
			//
			
			//Inicio Karla Novo
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
	
			IVector xdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
			IVector xdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
			IVector xdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
		
			devFunctionDisplacement.setElement(0, xdev1.getElement(0));
			devFunctionDisplacement.setElement(1, xdev2.getElement(0));
			devFunctionDisplacement.setElement(2, xdev3.getElement(0));
			//Fim Karla Novo

			xDerivedMult1.add(devFunctionDisplacement.getElement(0));
			xDerivedMult2.add(devFunctionDisplacement.getElement(1));
			xDerivedMult3.add(devFunctionDisplacement.getElement(2));
			xDerivedMult.add(xDerivedMult1);
			xDerivedMult.add(xDerivedMult2);
			xDerivedMult.add(xDerivedMult3);
		}

		return xDerivedMult;
		//fim karla branch
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element localElement) {
    //karla inicio branch
	  ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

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

		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
		IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
		IVector origShapeFunc = originalShape.getShapeFunction(natCoord, cN);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL, 3);
		// end dissimulation

		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
//		 derivShapeFun = localElement.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunction, localDerivates, origShapeFunc, cN);
		
		// Storing functionDisplacement in two Arrays (one array for each dimension)
		ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
		ArrayList<Double> yDerivedMult3 = new ArrayList<Double>();
		
		if (problemDimension == 2) {
			if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
			  IMatrix derivShapeFun = ((GFemAnalysisModel) localElement.getAnalysisModel()).getStateVariablesOperator(derivedShapeFunction, localDerivates);
				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
		    IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);
		    
		    devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);
				
				yDerivedMult1.add(devFunctionDisplacement.getElement(1));
				yDerivedMult2.add(devFunctionDisplacement.getElement(3));
				yDerivedMult3.add(devFunctionDisplacement.getElement(5));
				yDerivedMult.add(yDerivedMult1);
				yDerivedMult.add(yDerivedMult2);
				yDerivedMult.add(yDerivedMult3);
				
			} else {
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
//				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
//				
//				IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);

				yDerivedMult1.add(devFunctionDisplacement.getElement(0));
				yDerivedMult2.add(devFunctionDisplacement.getElement(1));
				yDerivedMult.add(yDerivedMult1);
				yDerivedMult.add(yDerivedMult2);
			}
		
		} else if (problemDimension == 3) {
//			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
//			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
//				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
//				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
//				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
//			}
//	
//			IVector ydev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
//			IVector ydev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
//			IVector ydev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
			IVector devFunctionDisplacement = new IVector(3);
//			devFunctionDisplacement.setElement(0, ydev1.getElement(0));
//			devFunctionDisplacement.setElement(1, ydev2.getElement(0));
//			devFunctionDisplacement.setElement(2, ydev3.getElement(0));
			//
			
			//Inicio Karla Novo
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
	
			// Function displacement on prescribed naturalCoordinate
			IVector ydev1 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(0));
			IVector ydev2 = derivedShapeFunction.getRow2(4).mul(nodalDisplacement.getColumn(1));
			IVector ydev3 = derivedShapeFunction.getRow2(5).mul(nodalDisplacement.getColumn(2));
		
			devFunctionDisplacement.setElement(0, ydev1.getElement(0));
			devFunctionDisplacement.setElement(1, ydev2.getElement(0));
			devFunctionDisplacement.setElement(2, ydev3.getElement(0));
			//Fim Karla Novo

			yDerivedMult1.add(devFunctionDisplacement.getElement(0));
			yDerivedMult2.add(devFunctionDisplacement.getElement(1));
			yDerivedMult3.add(devFunctionDisplacement.getElement(2));
			yDerivedMult.add(yDerivedMult1);
			yDerivedMult.add(yDerivedMult2);
			yDerivedMult.add(yDerivedMult3);
		}

		return yDerivedMult;
		//fim karla branch
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element localElement) {
		//karla branch inicio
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
		tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT")); // adding the
																							// global element
		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2); // setting the
																															// global element
		GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
		father.setElementValues(father.STEP_GL, 2);

		// --/--passing the coordinate of g from global to local
		double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
		// --/--

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord, localElement);
		IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
		IVector origShapeFunc = originalShape.getShapeFunction(natCoord, cN);

		((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
		father.setElementValues(father.STEP_GL, 3);
		// end dissimulation

		int problemDimension = cN.getNumCol();
		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
		IMatrix derivShapeFun = localElement.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunction, localDerivates, origShapeFunc, cN);
		
		// Storing functionDisplacement in two Arrays (one array for each dimension)
		ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
		ArrayList<Double> zDerivedMult3 = new ArrayList<Double>();
		
		IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
		IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);
		
		if (problemDimension == 2) {
			if (father.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
				zDerivedMult1.add(devFunctionDisplacement.getElement(0));
				zDerivedMult2.add(devFunctionDisplacement.getElement(1));
				zDerivedMult3.add(devFunctionDisplacement.getElement(2));
				zDerivedMult.add(zDerivedMult1);
				zDerivedMult.add(zDerivedMult2);
				zDerivedMult.add(zDerivedMult3);
			} else {
				IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
				for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
					nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
					nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
				}
		
				// Function displacement on prescribed naturalCoordinate
				IVector ydev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
				IVector ydev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
//				IVector devFunctionDisplacement = new IVector(2);
				devFunctionDisplacement.setElement(0, ydev1.getElement(0));
				devFunctionDisplacement.setElement(1, ydev2.getElement(0));
				//
//				IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
//				
//				IVector devFunctionDisplacement = derivShapeFun.mul(nodalDisplacementOnDoubleVec);

				zDerivedMult1.add(devFunctionDisplacement.getElement(0));
				zDerivedMult2.add(devFunctionDisplacement.getElement(1));
				zDerivedMult.add(zDerivedMult1);
				zDerivedMult.add(zDerivedMult2);
			}
		
		} else if (problemDimension == 3) {
//			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
//			for (int i = 0; i < nodalDisplacement.getNumCol(); i++) {
//				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
//				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
//				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
//			}
//	
//			IVector zdev1 = derivedShapeFunction.getRow2(0).mul(nodalDisplacement.getColumn(0));
//			IVector zdev2 = derivedShapeFunction.getRow2(1).mul(nodalDisplacement.getColumn(1));
//			IVector zdev3 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(2));
//			IVector devFunctionDisplacement = new IVector(3);
//			devFunctionDisplacement.setElement(0, zdev1.getElement(0));
//			devFunctionDisplacement.setElement(1, zdev2.getElement(0));
//			devFunctionDisplacement.setElement(2, zdev3.getElement(0));
			//
			
			//Inicio Karla Novo
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 3, 3);
			for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
				nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[3 * i]);
				nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[3 * i + 1]);
				nodalDisplacement.setElement(i, 2, nodalDisplacementOnDouble[3 * i + 2]);
			}
	
			// Function displacement on prescribed naturalCoordinate
			IVector ydev1 = derivedShapeFunction.getRow2(6).mul(nodalDisplacement.getColumn(0));
			IVector ydev2 = derivedShapeFunction.getRow2(7).mul(nodalDisplacement.getColumn(1));
			IVector ydev3 = derivedShapeFunction.getRow2(8).mul(nodalDisplacement.getColumn(2));
//			IVector devFunctionDisplacement = new IVector(2);
			devFunctionDisplacement.setElement(0, ydev1.getElement(0));
			devFunctionDisplacement.setElement(1, ydev2.getElement(0));
			devFunctionDisplacement.setElement(2, ydev3.getElement(0));
			//Fim Karla Novo

			zDerivedMult1.add(devFunctionDisplacement.getElement(0));
			zDerivedMult2.add(devFunctionDisplacement.getElement(1));
			zDerivedMult3.add(devFunctionDisplacement.getElement(2));
			zDerivedMult.add(zDerivedMult1);
			zDerivedMult.add(zDerivedMult2);
			zDerivedMult.add(zDerivedMult3);
		}

		return zDerivedMult;
		//karla branch fim
  }
}