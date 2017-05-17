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
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityBySGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing an enrichment function of the discontinuity type under
 * the approach of Stable Generalized Finite Element Method (SGFEM).
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since May 2017
 */
public class StableDiscontinuousEnrichment extends EnrichmentType {

  /** The label of this Enrichment. */
  private String label;

  /** The discontinuity represented by this discontinuous enrichment. */
  private CrackGrowthByGfem discontinuityCrack;
  private DiscontinuityBySGfem discontinuity;
  private String discontinuityType;

  /**
   * Original FEM Shape used to built the interpolant in SGFEM
   */
  private Shape originalShape;
  
  /**
   * String that identifies the discontinuity that belongs to StableDiscontinuousEnrichment 
   */
  private String discontinuityLabel;

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element element) {
    ArrayList<Double> multipliers = new ArrayList<Double>();

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d analysisPoint = null;
    if (this.discontinuityType.equals("DiscontinuityBySGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(element)) {
        firstPoint = (IPoint3d) element.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) element.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel.trim() + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel.trim() + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }
    }

    IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(),
        secondPoint.getZ() - firstPoint.getZ());
    IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(),
        analysisPoint.getZ() - firstPoint.getZ());

    double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

    if (abxac < 0) { // On the right of the vector ab.
      multipliers.add(1.0);
    } else { // On the left or on the vector ab.
      multipliers.add(0.0);
    }

    // *********************************************************************************
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);

    ArrayList<ElementNode> incidence = element.getIncidence();

    // Piecewise linear/bi-linear FE interpolant
    ArrayList<Double> shapeAux = new ArrayList<Double>();
    for (int i = 0; i < multipliers.size(); i++) {
      shapeAux.add(0.0);
    }
    
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element
      
      double aNew = element.getNode(contNode).getX();
      double bNew = element.getNode(contNode).getY();
      double cNew = element.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each
                                                                  // nodal Dof
                                                                  // (in this
                                                                  // case all
                                                                  // the nodal
                                                                  // dofs have
                                                                  // the same
                                                                  // multiplier)

      for (int contParameter = 0; contParameter < multipliers.size(); contParameter++) {// runs
                                                                                                  // through
                                                                                                  // the
                                                                                                  // enrichment
                                                                                                  // column
        IPoint3d ad = new IPoint3d(aNew - firstPoint.getX(), bNew - firstPoint.getY(),
            cNew - firstPoint.getZ());

        double abxad = ab.getX() * ad.getY() - ab.getY() * ad.getX();

        if (abxad < 0) { // On the right of the vector ab.
          multipliersNew.add(1.0);
        } else { // On the left or on the vector ab.
          multipliersNew.add(0.0);
        }
      }
      ArrayList<Double> value = new ArrayList<Double>(multipliers.size());
      for (int i = 0; i < multipliers.size(); i++) {
        value.add(originalShapeFunction.getElement(contNode) * multipliersNew.get(i));
        shapeAux.set(i, value.get(i) + shapeAux.get(i));
      }
    }

    // all nodal dofs have the same multiplier, then:

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDOFs();

    for (int i = 0; i < originalDofs; i++) {
      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < multipliers.size(); j++) {
        stableMultiplyFunc.add(multipliers.get(j) - shapeAux.get(j));

      }
      generalMul.add(stableMultiplyFunc);
    }

    return generalMul;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    xDerivedMult.add(0.0);

    // **************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    int problemDimension = cN.getNumCol();

    ArrayList<ElementNode> incidence = localElement.getIncidence();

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
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);
    
    //Calculating the enrichment function at the nodes
    
    ArrayList<Double> multipliers = new ArrayList<Double>();

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d analysisPoint = null;
    if (this.discontinuityType.equals("DiscontinuityBySGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(localElement)) {
        firstPoint = (IPoint3d) localElement.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) localElement.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }
    }

    IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(),
        secondPoint.getZ() - firstPoint.getZ());
    IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(),
        analysisPoint.getZ() - firstPoint.getZ());

    double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

    if (abxac < 0) { // On the right of the vector ab.
      multipliers.add(1.0);
    } else { // On the left or on the vector ab.
      multipliers.add(0.0);
    }
    
 // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    ArrayList<Double> newXDerivedShapeFunction = new ArrayList<Double>();
    for (int i = 0; i < multipliers.size(); i++) {
      newXDerivedShapeFunction.add(0.0);
    }
    
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element
      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each
                                                                  // nodal Dof
                                                                  // (in this
                                                                  // case all
                                                                  // the nodal
                                                                  // dofs have
                                                                  // the same
                                                                  // multiplier)

      for (int contParameter = 0; contParameter < multipliers.size(); contParameter++) {// runs
                                                                                                  // through
                                                                                                  // the
                                                                                                  // enrichment
                                                                                                  // column
        IPoint3d ad = new IPoint3d(aNew - firstPoint.getX(), bNew - firstPoint.getY(),
            cNew - firstPoint.getZ());

        double abxad = ab.getX() * ad.getY() - ab.getY() * ad.getX();

        if (abxad < 0) { // On the right of the vector ab.
          multipliersNew.add(1.0);
        } else { // On the left or on the vector ab.
          multipliersNew.add(0.0);
        }
      }
      ArrayList<Double> newValue = new ArrayList<Double>();
      for (int i = 0; i < multipliers.size(); i++) {
        newValue.add(puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNew.get(i));
        newXDerivedShapeFunction.set(i, newValue.get(i) + newXDerivedShapeFunction.get(i));
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM X-derived enrichment functions
    ArrayList<ArrayList<Double>> generalXDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
    for (int i = 0; i < originalDofs; i++) {

      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < multipliers.size(); j++) {
           stableMultiplyFunc.add(xDerivedMult.get(j) - newXDerivedShapeFunction.get(j));
        }
      generalXDerivedMult.add(stableMultiplyFunc);
      }
     
     return generalXDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double [] integPoint,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

    yDerivedMult.add(0.0);

    // **************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    int problemDimension = cN.getNumCol();

    ArrayList<ElementNode> incidence = localElement.getIncidence();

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
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);
    
    //Calculating the enrichment function at the nodes
    
    ArrayList<Double> multipliers = new ArrayList<Double>();

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d analysisPoint = null;
    if (this.discontinuityType.equals("DiscontinuityBySGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(localElement)) {
        firstPoint = (IPoint3d) localElement.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) localElement.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }
    }

    IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(),
        secondPoint.getZ() - firstPoint.getZ());
    IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(),
        analysisPoint.getZ() - firstPoint.getZ());

    double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

    if (abxac < 0) { // On the right of the vector ab.
      multipliers.add(1.0);
    } else { // On the left or on the vector ab.
      multipliers.add(0.0);
    }
    
 // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    ArrayList<Double> newXDerivedShapeFunction = new ArrayList<Double>();
    for (int i = 0; i < multipliers.size(); i++) {
      newXDerivedShapeFunction.add(0.0);
    }
    
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element
      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each
                                                                  // nodal Dof
                                                                  // (in this
                                                                  // case all
                                                                  // the nodal
                                                                  // dofs have
                                                                  // the same
                                                                  // multiplier)

      for (int contParameter = 0; contParameter < multipliers.size(); contParameter++) {// runs
                                                                                                  // through
                                                                                                  // the
                                                                                                  // enrichment
                                                                                                  // column
        IPoint3d ad = new IPoint3d(aNew - firstPoint.getX(), bNew - firstPoint.getY(),
            cNew - firstPoint.getZ());

        double abxad = ab.getX() * ad.getY() - ab.getY() * ad.getX();

        if (abxad < 0) { // On the right of the vector ab.
          multipliersNew.add(1.0);
        } else { // On the left or on the vector ab.
          multipliersNew.add(0.0);
        }
      }
      ArrayList<Double> newValue = new ArrayList<Double>();
      for (int i = 0; i < multipliers.size(); i++) {
        newValue.add(puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNew.get(i));
        newXDerivedShapeFunction.set(i, newValue.get(i) + newXDerivedShapeFunction.get(i));
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM X-derived enrichment functions
    ArrayList<ArrayList<Double>> generalYDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
    for (int i = 0; i < originalDofs; i++) {

      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < multipliers.size(); j++) {
           stableMultiplyFunc.add(yDerivedMult.get(j) - newXDerivedShapeFunction.get(j));
        }
      generalYDerivedMult.add(stableMultiplyFunc);
      }
     
     return generalYDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double [] integPoint,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    zDerivedMult.add(0.0);

    // **************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    int problemDimension = cN.getNumCol();

    ArrayList<ElementNode> incidence = localElement.getIncidence();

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
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);
    
    //Calculating the enrichment function at the nodes
    
    ArrayList<Double> multipliers = new ArrayList<Double>();

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    IPoint3d analysisPoint = null;
    if (this.discontinuityType.equals("DiscontinuityBySGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(localElement)) {
        firstPoint = (IPoint3d) localElement.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) localElement.getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
        analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(discontinuityLabel + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
            break;
          }
        }
        analysisPoint = currentNode.getPoint();
      }
    }

    IPoint3d ab = new IPoint3d(secondPoint.getX() - firstPoint.getX(), secondPoint.getY() - firstPoint.getY(),
        secondPoint.getZ() - firstPoint.getZ());
    IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(),
        analysisPoint.getZ() - firstPoint.getZ());

    double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

    if (abxac < 0) { // On the right of the vector ab.
      multipliers.add(1.0);
    } else { // On the left or on the vector ab.
      multipliers.add(0.0);
    }
    
 // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    ArrayList<Double> newXDerivedShapeFunction = new ArrayList<Double>();
    for (int i = 0; i < multipliers.size(); i++) {
      newXDerivedShapeFunction.add(0.0);
    }
    
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element
      double aNew = localElement.getNode(contNode).getX();
      double bNew = localElement.getNode(contNode).getY();
      double cNew = localElement.getNode(contNode).getZ();

      ArrayList<Double> multipliersNew = new ArrayList<Double>(); // for each
                                                                  // nodal Dof
                                                                  // (in this
                                                                  // case all
                                                                  // the nodal
                                                                  // dofs have
                                                                  // the same
                                                                  // multiplier)

      for (int contParameter = 0; contParameter < multipliers.size(); contParameter++) {// runs
                                                                                                  // through
                                                                                                  // the
                                                                                                  // enrichment
                                                                                                  // column
        IPoint3d ad = new IPoint3d(aNew - firstPoint.getX(), bNew - firstPoint.getY(),
            cNew - firstPoint.getZ());

        double abxad = ab.getX() * ad.getY() - ab.getY() * ad.getX();

        if (abxad < 0) { // On the right of the vector ab.
          multipliersNew.add(1.0);
        } else { // On the left or on the vector ab.
          multipliersNew.add(0.0);
        }
      }
      ArrayList<Double> newValue = new ArrayList<Double>();
      for (int i = 0; i < multipliers.size(); i++) {
        newValue.add(puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNew.get(i));
        newXDerivedShapeFunction.set(i, newValue.get(i) + newXDerivedShapeFunction.get(i));
      }
    }

    // all nodal dofs have the same multiplier, then:
    // modified SGFEM X-derived enrichment functions
    ArrayList<ArrayList<Double>> generalZDerivedMult = new ArrayList<ArrayList<Double>>();

    int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
    for (int i = 0; i < originalDofs; i++) {

      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < multipliers.size(); j++) {
           stableMultiplyFunc.add(zDerivedMult.get(j) - newXDerivedShapeFunction.get(j));
        }
      generalZDerivedMult.add(stableMultiplyFunc);
      }
     
     return generalZDerivedMult;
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
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public String getLabel() {
    return this.label;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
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

    @Override
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
  }

  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * @param discontinuity
   *          the discontinuity to set
   */
  public void setDiscontinuity(CrackGrowthByGfem discontinuity) {
    this.discontinuityCrack = discontinuity;
    this.discontinuityType = "crackgrowthByGFEM";

  }

  /**
   * @param discontinuity
   *          the discontinuity to set
   */
  public void setDiscontinuity(DiscontinuityBySGfem discontinuity) {
    this.discontinuity = discontinuity;
    this.discontinuityType = "DiscontinuityBySGfem";
  }
  
  

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /**
   * 
   * @return discontinuityLabel
   */

  public String getDiscontinuityLabel() {
    return discontinuityLabel;
  }
  
  /**
   * @param discontinuityLabel Label of discontinuity used
   */

  public void setDiscontinuityLabel(String discontinuityLabel) {
    this.discontinuityLabel = discontinuityLabel;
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

}
