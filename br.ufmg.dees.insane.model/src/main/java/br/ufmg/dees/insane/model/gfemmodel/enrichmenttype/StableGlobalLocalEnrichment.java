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

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * A class representing a stable global-local enrichment.
 *
 * @author Felicio Barros, Mohammad Malekan
 * @since October 2014
 */
public class StableGlobalLocalEnrichment extends EnrichmentType {

  private GFemModel model;

  private Shape originalShape;

  public String label;

  public String getLabel() {
    return this.label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element localElement) {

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
                                                                                  // original
                                                                                  // local
                                                                                  // elements

    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();// creating
                                                                     // a
                                                                     // ArrayList
                                                                     // for
                                                                     // storing
                                                                     // a global
                                                                     // element

    //
    Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");// defining
                                                                                      // the
                                                                                      // global
                                                                                      // element
    // ***

    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));// adding
                                                                                      // the
                                                                                      // global
                                                                                      // element

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);// setting
                                                                                                                       // the
                                                                                                                       // global
                                                                                                                       // element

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

    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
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

    // ****************************************************************************************
    IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
    IVector nCgC = naturalCoordsInGlobalCoords;
    // transform global coordinate in local coordinate from father element -->
    // to get the partition of unity
    double[] natCoordInGlobalElement = globalElement
        .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
    IVector originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);

    int problemDimension = cN.getNumCol();

    double shapeIX = 0;
    double shapeIY = 0;
    double shapeIZ = 0;

    ArrayList<ElementNode> incidence = globalElement.getIncidence();
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the global
                                                                   // element

      double aNew = globalElement.getNode(contNode).getX();
      double bNew = globalElement.getNode(contNode).getY();
      double cNew = globalElement.getNode(contNode).getZ();

      double[] gNew = new double[3];
      gNew[0] = aNew;
      gNew[1] = bNew;
      gNew[2] = cNew;

      Node n = getNode(gNew);

      DoublePointValues dpv = (DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE);

      if (problemDimension == 2) {
        double newValue = originalShapeFunction.getElement(contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        shapeIX += newValue;
        newValue = originalShapeFunction.getElement(contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        shapeIY += newValue;
      }
      if (problemDimension == 3) {
        double newValue = originalShapeFunction.getElement(contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        shapeIX += newValue;
        newValue = originalShapeFunction.getElement(contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        shapeIY += newValue;
        newValue = originalShapeFunction.getElement(contNode) * dpv.getDoublePointValue(2);// functionDisplacementNew.getElement(2);
        shapeIZ += newValue;
      }
    }

    // all nodal dofs have the same multiplier, then:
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

  public Node getNode(double[] coords) {
    double x = coords[0];
    double y = coords[1];
    double z = coords[2];
    ArrayList<Node> nodesList = this.model.getNodesList();
    Iterator<Node> it = nodesList.iterator();
    while (it.hasNext()) {
      Node temp = it.next();
      if (temp.getCoords()[0] == x && temp.getCoords()[1] == y && temp.getCoords()[2] == z) {
        return temp;
      }
    }
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {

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
                                                                                  // original
                                                                                  // local
                                                                                  // elements

    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();// creating
                                                                     // a
                                                                     // ArrayList
                                                                     // for
                                                                     // storing
                                                                     // a global
                                                                     // element

    Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");// defining
                                                                                      // the
                                                                                      // global
                                                                                      // element
    //
    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));// adding
                                                                                      // the
                                                                                      // global
                                                                                      // element

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);// setting
                                                                                                                       // the
                                                                                                                       // global
                                                                                                                       // element

    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
    father.setElementValues(father.STEP_GL, 2);

    // --/--passing the coordinate of g from global to local
    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
    // --/--

    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord,
        localElement);

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
    father.setElementValues(father.STEP_GL, 3);
    // end dissimulation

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

    // Storing functionDisplacement in two Arrays (one array for each dimension)
    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
    xDerivedMult1.add(devFunctionDisplacement.getElement(0));
    xDerivedMult2.add(devFunctionDisplacement.getElement(1));

    // **************************************************************************************
    IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
    IVector nCgC = naturalCoordsInGlobalCoords;

    // find global coordinate in local coordinate from father element --> to get
    // the pu
    double[] natCoordInGlobalElement = globalElement
        .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);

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
        j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1)))
            - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1)))
            - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
        j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
        j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1)))
            - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

        j1.transpose();
        j1.setScale((1.0 / (jacobian.determinantLU())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0)
          + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    double newXDerivedShapeFunction0 = 0;
    double newYDerivedShapeFunction0 = 0;
    double newZDerivedShapeFunction0 = 0;

    ArrayList<ElementNode> incidence = globalElement.getIncidence();
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the global
                                                                   // element

      double aNew = globalElement.getNode(contNode).getX();
      double bNew = globalElement.getNode(contNode).getY();
      double cNew = globalElement.getNode(contNode).getZ();

      double[] gNew = new double[3];
      gNew[0] = aNew;
      gNew[1] = bNew;
      gNew[2] = cNew;

      Node n = getNode(gNew);

      DoublePointValues dpv = (DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE);

      if (problemDimension == 2) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        newXDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        newYDerivedShapeFunction0 += newValue;
      }
      if (problemDimension == 3) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        newXDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        newYDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * dpv.getDoublePointValue(2);// functionDisplacementNew.getElement(2);
        newZDerivedShapeFunction0 += newValue;
      }
    }

    // all nodal dofs have the same multiplier, then:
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
                                                                                  // original
                                                                                  // local
                                                                                  // elements

    //
    Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");// defining
                                                                                      // the
                                                                                      // global
                                                                                      // element
    //
    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();// creating
                                                                     // a
                                                                     // ArrayList
                                                                     // for
                                                                     // storing
                                                                     // a global
                                                                     // element

    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));// adding
                                                                                      // the
                                                                                      // global
                                                                                      // element

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);// setting
                                                                                                                       // the
                                                                                                                       // global
                                                                                                                       // element

    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
    father.setElementValues(father.STEP_GL, 2);

    // --/--passndo a coordenada g do global para o local
    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
    // --/--

    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord,
        localElement);

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
    father.setElementValues(father.STEP_GL, 3);
    // end dissimulation

    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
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

    // Storing functionDisplacement in two Arrays (one array for each dimension)
    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
    yDerivedMult1.add(devFunctionDisplacement.getElement(0));
    yDerivedMult2.add(devFunctionDisplacement.getElement(1));

    // **************************************************************************************
    IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
    IVector nCgC = naturalCoordsInGlobalCoords;

    // find global coordinate in local coordinate from father element --> to get
    // the pu
    double[] natCoordInGlobalElement = globalElement
        .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);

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
        j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1)))
            - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1)))
            - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
        j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
        j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1)))
            - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

        j1.transpose();
        j1.setScale((1.0 / (jacobian.determinantLU())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0)
          + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    double newXDerivedShapeFunction0 = 0;
    double newYDerivedShapeFunction0 = 0;
    double newZDerivedShapeFunction0 = 0;

    ArrayList<ElementNode> incidence = globalElement.getIncidence();
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the global
                                                                   // element

      double aNew = globalElement.getNode(contNode).getX();
      double bNew = globalElement.getNode(contNode).getY();
      double cNew = globalElement.getNode(contNode).getZ();

      double[] gNew = new double[3];
      gNew[0] = aNew;
      gNew[1] = bNew;
      gNew[2] = cNew;

      Node n = getNode(gNew);

      DoublePointValues dpv = (DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE);

      if (problemDimension == 2) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        newXDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        newYDerivedShapeFunction0 += newValue;
      }
      if (problemDimension == 3) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        newXDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        newYDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * dpv.getDoublePointValue(2);// functionDisplacementNew.getElement(2);
        newZDerivedShapeFunction0 += newValue;
      }
    }

    // all nodal dofs have the same multiplier, then:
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {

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
                                                                                  // original
                                                                                  // local
                                                                                  // elements

    Element globalElement = (Element) localElement.getElementValues("GLOBAL_ELEMENT");// defining
                                                                                      // the
                                                                                      // global
                                                                                      // element
    //
    ArrayList<Element> tempLocalElements2 = new ArrayList<Element>();// creating
                                                                     // a
                                                                     // ArrayList
                                                                     // for
                                                                     // storing
                                                                     // a global
                                                                     // element

    tempLocalElements2.add((Element) localElement.getElementValues("GLOBAL_ELEMENT"));// adding
                                                                                      // the
                                                                                      // global
                                                                                      // element

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements2);// setting
                                                                                                                       // the
                                                                                                                       // global
                                                                                                                       // element

    GFemElement father = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
    father.setElementValues(father.STEP_GL, 2);

    // --/--passndo a coordenada g do global para o local
    double[] natCoord = localElement.getNaturalCoords(new IPoint3d(a, b, c)).getCoords();
    // --/--

    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(natCoord,
        localElement);

    ((Element) localElement.getElementValues("GLOBAL_ELEMENT")).setElementValues("LOCAL_ELEMENTS", tempLocalElements);
    father.setElementValues(father.STEP_GL, 3);
    // end dissimulation

    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
    IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
    for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
      nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
      nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
    }

    // Function displacement on prescribed naturalCoordinate
    IVector zdev1 = derivedShapeFunction.getRow2(2).mul(nodalDisplacement.getColumn(0));
    IVector zdev2 = derivedShapeFunction.getRow2(3).mul(nodalDisplacement.getColumn(1));
    IVector devFunctionDisplacement = new IVector(2);
    devFunctionDisplacement.setElement(0, zdev1.getElement(0));
    devFunctionDisplacement.setElement(1, zdev2.getElement(0));
    //

    // Storing functionDisplacement in two Arrays (one array for each dimension)
    ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
    ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
    zDerivedMult1.add(devFunctionDisplacement.getElement(0));
    zDerivedMult2.add(devFunctionDisplacement.getElement(1));

    // **************************************************************************************
    IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
    IVector nCgC = naturalCoordsInGlobalCoords;

    // find global coordinate in local coordinate from father element --> to get
    // the pu
    double[] natCoordInGlobalElement = globalElement
        .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);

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
        j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1)))
            - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1)))
            - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
        j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2)))
            - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
        j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1)))
            - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));

        j1.transpose();
        j1.setScale((1.0 / (jacobian.determinantLU())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0)
          + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    double newXDerivedShapeFunction0 = 0;
    double newYDerivedShapeFunction0 = 0;
    double newZDerivedShapeFunction0 = 0;

    ArrayList<ElementNode> incidence = globalElement.getIncidence();
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the global
                                                                   // element

      double aNew = globalElement.getNode(contNode).getX();
      double bNew = globalElement.getNode(contNode).getY();
      double cNew = globalElement.getNode(contNode).getZ();

      double[] gNew = new double[3];
      gNew[0] = aNew;
      gNew[1] = bNew;
      gNew[2] = cNew;

      Node n = getNode(gNew);

      DoublePointValues dpv = (DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE);

      if (problemDimension == 2) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        newXDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        newYDerivedShapeFunction0 += newValue;
      }
      if (problemDimension == 3) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * dpv.getDoublePointValue(0);// functionDisplacementNew.getElement(0);
        newXDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * dpv.getDoublePointValue(1);// functionDisplacementNew.getElement(1);
        newYDerivedShapeFunction0 += newValue;

        newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * dpv.getDoublePointValue(2);// functionDisplacementNew.getElement(2);
        newZDerivedShapeFunction0 += newValue;
      }
    }

    // all nodal dofs have the same multiplier, then:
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

  public GFemModel getModel() {
    return model;
  }

  public void setModel(GFemModel model) {
    this.model = model;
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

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
}