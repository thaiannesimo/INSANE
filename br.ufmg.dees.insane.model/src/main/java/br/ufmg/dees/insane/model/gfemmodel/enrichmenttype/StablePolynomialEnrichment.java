/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2010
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
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;

/**
 * A class representing a stable polynomial enrichment.
 * @author Mohammad Malekan, Felicio Barros, Phillipe Alves
 * @since October 2014
 */
public class StablePolynomialEnrichment extends EnrichmentType {

  private Shape originalShape;

  public ArrayList<Integer> enrichmentParametersX;
  public ArrayList<Integer> enrichmentParametersY;
  public ArrayList<Integer> enrichmentParametersZ;

  public String label;

  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    this.enrichmentParametersX = parX;
    this.enrichmentParametersY = parY;
    this.enrichmentParametersZ = parZ;
  }

  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    this.enrichmentParametersX = parX;
  }

  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    this.enrichmentParametersY = parY;
  }

  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    this.enrichmentParametersZ = parZ;
  }

  public String getLabel() {
    return this.label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    // Original Enrichment Function
    ArrayList<Double> multipliers = new ArrayList<Double>(); // for each nodal Dof (in this case all the nodal dofs have the same multiplier)

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // runs through the enrichment column

      double mult = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
          * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
      multipliers.add(mult);
    }

    // *********************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);

    ArrayList<ElementNode> incidence = localElement.getIncidence();

    ArrayList<Double> shapeIx = new ArrayList<Double>();
    
    // Piecewise linear/bi-linear FE interpolant
    for (int i = 0; i < enrichmentParametersX.size(); i++) {
      shapeIx.add(0.0);
    }

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element

      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each nodal Dof (in this case all the nodal dofs have the same multiplier)

      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // runs through the enrichment column

        double multNew = Math.pow(((aNew - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((bNew - yi) / h), enrichmentParametersY.get(contParameter))
            * Math.pow(((cNew - zi) / h), enrichmentParametersZ.get(contParameter));

        multipliersNew.add(multNew);
      }

      ArrayList<Double> value = new ArrayList<Double>(enrichmentParametersX.size());
      for (int i = 0; i < enrichmentParametersX.size(); i++) {
        value.add(originalShapeFunction.getElement(contNode) * multipliersNew.get(i));
        shapeIx.set(i, value.get(i) + shapeIx.get(i));
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM enrichment functions
    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();
    for (int i = 0; i < originalDofs; i++) {
      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < enrichmentParametersX.size(); j++) {
        if (Math.abs(multipliers.get(j)) <= 1.0E-15) {
          stableMultiplyFunc.add(0.0);
        } else {
          stableMultiplyFunc.add(multipliers.get(j) - shapeIx.get(j));
        }

      }
      generalMul.add(stableMultiplyFunc);
    }

    return generalMul;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) { // percorre a coluna de enriquecimento
      double yDev;
      if (b == yi && enrichmentParametersY.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gp
        yDev = 0;
      } else {
        yDev = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * enrichmentParametersY.get(contParameter) * (Math.pow((1 / h), enrichmentParametersY.get(contParameter)))
            * Math.pow(((b - yi)), (enrichmentParametersY.get(contParameter) - 1)) * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
      }
      yDerivedMult.add(yDev);
    }

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();

    for (int i = 0; i < originalDofs; i++) {
      generalXDerivedMult.add(yDerivedMult);
    }

    return generalXDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    // Original Gradient of the Enrichment Function in X direction
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // runs through the enrichment column
      double xDev;
      if (a == xi && enrichmentParametersX.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gauss points
        xDev = 0;
      } else {
        xDev = ((enrichmentParametersX.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersX.get(contParameter))) * (Math.pow(((a - xi)), (enrichmentParametersX.get(contParameter) - 1))))
            * (Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))) * (Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter)));
      }
      xDerivedMult.add(xDev);
    }

    // **************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    int problemDimension = cN.getNumCol();

    // calculating jacobian
    int jacobianNumRows = puLocalDerivedShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(puLocalDerivedShapeFunction, cN);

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
        j1.setScale(1.0 / jacobian.determinantLu());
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
        j1.setScale((1.0 / (jacobian.determinantLu())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    ArrayList<Double> newXDerivedShapeFunction0 = new ArrayList<Double>();
    for (int i = 0; i < enrichmentParametersX.size(); i++) {
      newXDerivedShapeFunction0.add(0.0);
    }

    ArrayList<ElementNode> incidence = localElement.getIncidence();

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element

      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each nodal Dof (in this case all the nodal dofs have the same multiplier)

      for (int contParameter = 0; contParameter < enrichmentParametersX.size(); contParameter++) { // runs through the enrichment column
        double multNew = Math.pow(((aNew - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((bNew - yi) / h), enrichmentParametersY.get(contParameter))
            * Math.pow(((cNew - zi) / h), enrichmentParametersZ.get(contParameter));
        multipliersNew.add(multNew);
      }

      ArrayList<Double> newValue = new ArrayList<Double>();
      for (int i = 0; i < enrichmentParametersX.size(); i++) {
        newValue.add(puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNew.get(i));
        newXDerivedShapeFunction0.set(i, newValue.get(i) + newXDerivedShapeFunction0.get(i));
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM X-derived enrichment functions
    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();
    for (int i = 0; i < originalDofs; i++) {

      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < enrichmentParametersX.size(); j++) {
        if (Math.abs(xDerivedMult.get(j)) <= 1.0E-15) {
          stableMultiplyFunc.add(0.0);
        } else {
          stableMultiplyFunc.add(xDerivedMult.get(j) - newXDerivedShapeFunction0.get(j));
        }

      }
      generalXDerivedMult.add(stableMultiplyFunc);
    }

    return generalXDerivedMult;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    // Original Gradient of the Enrichment Function in Y direction
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) { // runs through the enrichment column
      double yDev;
      if (b == yi && enrichmentParametersY.get(contParameter) == 0) { // condition added in case of Q8 with a odd number of gp
        yDev = 0;
      } else {
        yDev = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * enrichmentParametersY.get(contParameter) * (Math.pow((1 / h), enrichmentParametersY.get(contParameter)))
            * Math.pow(((b - yi)), (enrichmentParametersY.get(contParameter) - 1)) * Math.pow(((c - zi) / h), enrichmentParametersZ.get(contParameter));
      }
      yDerivedMult.add(yDev);
    }

    // **************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    int problemDimension = cN.getNumCol();

    // calculating jacobian
    int jacobianNumRows = puLocalDerivedShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(puLocalDerivedShapeFunction, cN);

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
        j1.setScale(1.0 / jacobian.determinantLu());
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
        j1.setScale((1.0 / (jacobian.determinantLu())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    ArrayList<Double> newYDerivedShapeFunction0 = new ArrayList<Double>();
    for (int i = 0; i < enrichmentParametersY.size(); i++) {
      newYDerivedShapeFunction0.add(0.0);
    }

    ArrayList<ElementNode> incidence = localElement.getIncidence();

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element

      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each nodal Dof (in this case all the nodal dofs have the same multiplier)

      for (int contParameter = 0; contParameter < enrichmentParametersY.size(); contParameter++) { // runs through the enrichment column
        double multNew = Math.pow(((aNew - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((bNew - yi) / h), enrichmentParametersY.get(contParameter))
            * Math.pow(((cNew - zi) / h), enrichmentParametersZ.get(contParameter));
        multipliersNew.add(multNew);
      }

      if (problemDimension == 1) {
        ArrayList<Double> newValue = new ArrayList<Double>();
        for (int i = 0; i < enrichmentParametersY.size(); i++) {
          newValue.add(0 * multipliersNew.get(i));
          newYDerivedShapeFunction0.set(i, newValue.get(i) + newYDerivedShapeFunction0.get(i));
        }
      }
      if (problemDimension == 2) {
        ArrayList<Double> newValue = new ArrayList<Double>();
        for (int i = 0; i < enrichmentParametersX.size(); i++) {
          newValue.add(puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNew.get(i));
          newYDerivedShapeFunction0.set(i, newValue.get(i) + newYDerivedShapeFunction0.get(i));
        }
      }
      if (problemDimension == 3) {
        ArrayList<Double> newValue = new ArrayList<Double>();
        for (int i = 0; i < enrichmentParametersX.size(); i++) {
          newValue.add(puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNew.get(i));
          newYDerivedShapeFunction0.set(i, newValue.get(i) + newYDerivedShapeFunction0.get(i));
        }
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM Y-derived enrichment functions
    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();
    for (int i = 0; i < originalDofs; i++) {

      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < enrichmentParametersY.size(); j++) {
        if (Math.abs(yDerivedMult.get(j)) <= 1.0E-15) {
          stableMultiplyFunc.add(0.0);
        } else {
          stableMultiplyFunc.add(yDerivedMult.get(j) - newYDerivedShapeFunction0.get(j));
        }

      }
      generalYDerivedMult.add(stableMultiplyFunc);
    }

    return generalYDerivedMult;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    // Original Gradient of the Enrichment Function in Z direction
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    double xi = currentNode.getX();
    double yi = currentNode.getY();
    double zi = currentNode.getZ();

    PointValues scf = currentNode.getNode().getNodeValues("SCALING_FACTOR");
    double h = scf.getDoublePointValue(0);

    for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) { // runs through the enrichment column
      double zDev;
      if (c == zi && enrichmentParametersZ.get(contParameter) == 0) {
        zDev = 0;
      } else {
        zDev = Math.pow(((a - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((b - yi) / h), enrichmentParametersY.get(contParameter))
            * ((enrichmentParametersZ.get(contParameter)) * (Math.pow((1 / h), enrichmentParametersZ.get(contParameter))) * (Math.pow(((c - zi)), (enrichmentParametersZ.get(contParameter) - 1))));
      }
      zDerivedMult.add(zDev);
    }

    // **************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    int problemDimension = cN.getNumCol();

    // calculating jacobian
    int jacobianNumRows = puLocalDerivedShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(puLocalDerivedShapeFunction, cN);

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
        j1.setScale(1.0 / jacobian.determinantLu());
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
        j1.setScale((1.0 / (jacobian.determinantLu())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    ArrayList<Double> newZDerivedShapeFunction0 = new ArrayList<Double>();
    for (int i = 0; i < enrichmentParametersZ.size(); i++) {
      newZDerivedShapeFunction0.add(0.0);
    }

    ArrayList<ElementNode> incidence = localElement.getIncidence();

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element

      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each nodal Dof (in this case all the nodal dofs have the same multiplier)

      for (int contParameter = 0; contParameter < enrichmentParametersZ.size(); contParameter++) { // runs through the enrichment column
        double multNew = Math.pow(((aNew - xi) / h), enrichmentParametersX.get(contParameter)) * Math.pow(((bNew - yi) / h), enrichmentParametersY.get(contParameter))
            * Math.pow(((cNew - zi) / h), enrichmentParametersZ.get(contParameter));
        multipliersNew.add(multNew);
      }

      if (problemDimension == 1) {
        ArrayList<Double> newValue = new ArrayList<Double>();
        for (int i = 0; i < enrichmentParametersX.size(); i++) {
          newValue.add(0 * multipliersNew.get(i));
          newZDerivedShapeFunction0.set(i, newValue.get(i) + newZDerivedShapeFunction0.get(i));
        }
      }
      if (problemDimension == 2) {
        ArrayList<Double> newValue = new ArrayList<Double>();
        for (int i = 0; i < enrichmentParametersX.size(); i++) {
          newValue.add(0 * multipliersNew.get(i));
          newZDerivedShapeFunction0.set(i, newValue.get(i) + newZDerivedShapeFunction0.get(i));
        }
      }
      if (problemDimension == 3) {
        ArrayList<Double> newValue = new ArrayList<Double>();
        for (int i = 0; i < enrichmentParametersX.size(); i++) {
          newValue.add(puGlobalDerivedShapeFunction.getElement(2, contNode) * multipliersNew.get(i));
          newZDerivedShapeFunction0.set(i, newValue.get(i) + newZDerivedShapeFunction0.get(i));
        }
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM Z-derived enrichment functions
    ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDofs();
    for (int i = 0; i < originalDofs; i++) {

      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < enrichmentParametersY.size(); j++) {
        if (Math.abs(zDerivedMult.get(j)) <= 1.0E-15) {
          stableMultiplyFunc.add(0.0);
        } else {
          stableMultiplyFunc.add(zDerivedMult.get(j) - newZDerivedShapeFunction0.get(j));
        }

      }
      generalZDerivedMult.add(stableMultiplyFunc);
    }

    return generalZDerivedMult;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  public int getNumberOfParameters() {
    return enrichmentParametersX.size();
  }

  public ArrayList<Integer> getEnrichmentParametersX() {
    return enrichmentParametersX;
  }

  public ArrayList<Integer> getEnrichmentParametersY() {
    return enrichmentParametersY;
  }

  public ArrayList<Integer> getEnrichmentParametersZ() {
    return enrichmentParametersZ;
  }

  /**
   * Returns the original shape.
   * @return the original shape
   */
  public Shape getOriginalShape() {
    return originalShape;
  }

  /**
   * Set the original shape.
   * @param originalShape original shape.
   */
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
  }

  @Override
  public int getAddedDofs() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

}