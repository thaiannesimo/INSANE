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

package br.ufmg.dees.insane.model.hpcloudmodel.shape;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.ODCrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * This Class representing a enriched shape function for h-p cloud method.
 * 
 * @author Hudson
 *
 */
public class HpCloudEnrichedShape extends MfreeShape implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private MfreeShape originalShape;
  private Element element;
  private ParametricElement parametricElement;

  @Override
  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem) {
    IMatrix q = null;
    System.out
        .println("o getShapeFunction foi alterado para receber um parametric element. V� em HpCLoudEnrichedShape");
    return q;
  }

  @Override
  public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem,
      ParametricElement parametric, AnalysisModel analysisModel) {

    IMatrix originalShapeFunction = originalShape.getShapeFunction(xq, nodesOfInfluenceDomain, null);
    // element.getCartesianNodalCoordsMatrix();

    // int problemDimension = 3;
    //
    // if (elem == null) {
    // if (element instanceof Quadrilateral) {
    // problemDimension = 2;
    // } else if (element instanceof Bar) {
    // problemDimension = 1;
    // }
    // } else {
    // problemDimension = elem.getCartesianNodalCoordsMatrix().getNumCol();
    //
    // }
    int problemDimension = (originalShapeFunction.getNumRow() - 1);

    IVector coordsOfxq = new IVector(xq.getCoords());
    IVector phi = new IVector(originalShapeFunction.getNumCol()); // fun��es de
                                                                  // forma n�o
                                                                  // enriquecidas
    IMatrix dphi = new IMatrix(originalShapeFunction.getNumRow() - 1, originalShapeFunction.getNumCol()); // derivada
                                                                                                          // das
                                                                                                          // fun��es
                                                                                                          // de
                                                                                                          // foma
                                                                                                          // n�o
                                                                                                          // enriquecidas
    originalShapeFunction.getRow(0, phi);
    originalShapeFunction.copySubMatrix(1, 0, originalShapeFunction.getNumRow() - 1, originalShapeFunction.getNumCol(),
        0, 0, dphi);
    // ArrayList<MfreeNode> incid = (ArrayList<MfreeNode>)
    // nodesOfInfluenceDomain;
    // ListIterator<MfreeNode> nodeIter = nodesOfInfluenceDomain.listIterator();
    ArrayList<Double> newShapeFunctionX = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionY = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionZ = new ArrayList<Double>();
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();

    ArrayList<Double> newXDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction2 = new ArrayList<Double>();

    int numberOfNodes = nodesOfInfluenceDomain.size();
    // int numberOfNodes = incid.size();

    for (int contNode = 0; contNode < numberOfNodes; contNode++) {

      if (problemDimension == 1) {
        // new shape functions
        newShapeFunctionX.add(phi.getElement(contNode));
        // new derived shape functions
        newXDerivedShapeFunction0.add(dphi.getElement(0, contNode));
      }
      if (problemDimension == 2) {
        // new shape functions
        newShapeFunctionX.add(phi.getElement(contNode));
        newShapeFunctionY.add(phi.getElement(contNode));
        // new derived shape functions
        newXDerivedShapeFunction0.add(dphi.getElement(0, contNode));
        newXDerivedShapeFunction1.add(dphi.getElement(0, contNode));
        newYDerivedShapeFunction0.add(dphi.getElement(1, contNode));
        newYDerivedShapeFunction1.add(dphi.getElement(1, contNode));
      }

      if (problemDimension == 3) {
        // new shape functions
        newShapeFunctionX.add(phi.getElement(contNode));
        newShapeFunctionY.add(phi.getElement(contNode));
        newShapeFunctionZ.add(phi.getElement(contNode));
        // new derived shape functions
        newXDerivedShapeFunction0.add(dphi.getElement(0, contNode));
        newXDerivedShapeFunction1.add(dphi.getElement(0, contNode));
        newXDerivedShapeFunction2.add(dphi.getElement(0, contNode));
        newYDerivedShapeFunction0.add(dphi.getElement(1, contNode));
        newYDerivedShapeFunction1.add(dphi.getElement(1, contNode));
        newYDerivedShapeFunction2.add(dphi.getElement(1, contNode));
        newZDerivedShapeFunction0.add(dphi.getElement(2, contNode));
        newZDerivedShapeFunction1.add(dphi.getElement(2, contNode));
        newZDerivedShapeFunction2.add(dphi.getElement(2, contNode));
      }
      // enrichmentArray =
      // incid.get(contNode).getArrayNodeValues("ENRICHMENT_TYPE");
      enrichmentArray = nodesOfInfluenceDomain.get(contNode).getArrayNodeValues("ENRICHMENT_TYPE");

      int numberOfEnrichmentTypes = enrichmentArray.size();

      ArrayList<ArrayList<Double>> nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalZDevMultipliers = new ArrayList<ArrayList<Double>>();

      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {

        ArrayList<ArrayList<Double>> nodalPartialMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> xDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> yDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> zDevMultipliers = new ArrayList<ArrayList<Double>>();

        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
          nodalPartialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));

        } else if (enrichmentArray.get(contEnrich) instanceof ODCrackEnrichmentMode1) {
          nodalPartialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode), elem, parametric, analysisModel);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode), elem, parametric);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode), elem, parametric);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode), elem, parametric);
        } else {

          // // nodalParcialMultipliers =
          //
          // ElementNode currentNode = incidence.get(contNode);
          // String localEnricher =
          // currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);
          //
          // if (localEnricher.equalsIgnoreCase("0")) {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);
          // } else {
          // // Getting twins from son element (when there are not
          // // twins, the twin will be the own element)
          // ArrayList<Element> twinElements = (ArrayList<Element>)
          // elementSon.getElementValues("LOCAL_TWINS");
          // for (int i = 0; i < twinElements.size(); i++) {
          // // Looking for the element that will be the local
          // // enricher
          // if
          // (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME")))
          // {
          // Element elementEnricher = twinElements.get(i);
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementEnricher);
          // }
          // }
          // }
          //
          // }
        }
        if (problemDimension == 1) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempDevX = new ArrayList<Double>();

            for (int k = 0; k < nodalTotalMultipliers.get(0).size(); k++) {
              tempX.add(nodalTotalMultipliers.get(0).get(k));
              // tempXaux.add(nodalTotalMultipliers.get(0).get(k));
              tempDevX.add(nodalTotalXDevMultipliers.get(0).get(k));
            }
            for (int k = 0; k < nodalPartialMultipliers.get(0).size(); k++) {
              tempX.add(nodalPartialMultipliers.get(0).get(k));
              tempDevX.add(xDevMultipliers.get(0).get(k));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalXDevMultipliers.add(0, tempDevX);
          } else {
            nodalTotalMultipliers.add(0, nodalPartialMultipliers.get(0));
            nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
          }
        }
        if (problemDimension == 2) {
          if (nodalTotalMultipliers.size() > 0) {

            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempY = new ArrayList<Double>();
            ArrayList<Double> tempDevX1 = new ArrayList<Double>();
            ArrayList<Double> tempDevX2 = new ArrayList<Double>();
            ArrayList<Double> tempDevY1 = new ArrayList<Double>();
            ArrayList<Double> tempDevY2 = new ArrayList<Double>();

            for (int k = 0; k < nodalTotalMultipliers.get(0).size(); k++) {
              tempX.add(nodalTotalMultipliers.get(0).get(k));
              tempY.add(nodalTotalMultipliers.get(1).get(k));
              tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(k));
              tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(k));
              tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(k));
              tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(k));

            }
            for (int k = 0; k < nodalPartialMultipliers.get(0).size(); k++) {
              tempX.add(nodalPartialMultipliers.get(0).get(k));
              tempY.add(nodalPartialMultipliers.get(1).get(k));
              tempDevX1.add(xDevMultipliers.get(0).get(k));
              tempDevX2.add(xDevMultipliers.get(1).get(k));
              tempDevY1.add(yDevMultipliers.get(0).get(k));
              tempDevY2.add(yDevMultipliers.get(1).get(k));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalMultipliers.add(1, tempY);
            nodalTotalXDevMultipliers.add(0, tempDevX1);
            nodalTotalXDevMultipliers.add(1, tempDevX2);
            nodalTotalYDevMultipliers.add(0, tempDevX1);
            nodalTotalYDevMultipliers.add(1, tempDevX2);

          } else {
            nodalTotalMultipliers.add(0, nodalPartialMultipliers.get(0));
            nodalTotalMultipliers.add(1, nodalPartialMultipliers.get(1));
            nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
            nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
            nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
            nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
          }
        }
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalPartialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalPartialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalPartialMultipliers.get(2));

          nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
          nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
          nodalTotalXDevMultipliers.add(2, xDevMultipliers.get(2));

          nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
          nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
          nodalTotalYDevMultipliers.add(2, yDevMultipliers.get(2));

          nodalTotalZDevMultipliers.add(0, zDevMultipliers.get(0));
          nodalTotalZDevMultipliers.add(1, zDevMultipliers.get(1));
          nodalTotalZDevMultipliers.add(2, zDevMultipliers.get(2));
        }
      }
      // Multiplicando a Parti��o da Unidade por multiplicadores

      if (problemDimension == 1 && nodalTotalMultipliers.size() > 0) {
        // enriquecimento das fun��es de forma
        for (int j = 0; j < nodalTotalMultipliers.get(0).size(); j++) {
          double newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(0).get(j);
          newShapeFunctionX.add(newValue);
          // enriquecimento das derivadas das fun��es de forma
          double nextXDevShapeFunction = (phi.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(j))
              + dphi.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(j);
          newXDerivedShapeFunction0.add(nextXDevShapeFunction);
        }
      } else if (problemDimension == 2 && nodalTotalMultipliers.size() > 0) {
        for (int j = 0; j < nodalTotalMultipliers.get(0).size(); j++) {
          // enriquecimento das fun��es de forma
          double newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(0).get(j);
          newShapeFunctionX.add(newValue);
          newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(1).get(j);
          newShapeFunctionY.add(newValue);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 0
          double a = phi.getElement(contNode);
          double b = nodalTotalXDevMultipliers.get(0).get(j);
          double c = dphi.getElement(0, contNode);
          double d = nodalTotalMultipliers.get(0).get(j);
          double nextXDevShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Y no arraylist 0
          a = phi.getElement(contNode);
          b = nodalTotalYDevMultipliers.get(0).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(0).get(j);
          double nextYDevShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction0.add(nextXDevShapeFunction);
          newYDerivedShapeFunction0.add(nextYDevShapeFunction);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(0, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextXDevShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Y no arraylist 1
          a = phi.getElement(contNode);
          b = nodalTotalYDevMultipliers.get(1).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextYDevShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction1.add(nextXDevShapeFunction);
          newYDerivedShapeFunction1.add(nextYDevShapeFunction);

        }
      } else if (problemDimension == 3 && nodalTotalMultipliers.size() > 0) {
        for (int j = 0; j < nodalTotalMultipliers.get(0).size(); j++) {

          // enriquecimento das fun��es de forma
          double newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(0).get(j);
          newShapeFunctionX.add(newValue);
          newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(1).get(j);
          newShapeFunctionY.add(newValue);
          newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(2).get(j);
          newShapeFunctionZ.add(newValue);

          // enriquecimento das derivadas das fun��es de forma em X no arryList
          // 0
          double a = phi.getElement(contNode);
          double b = nodalTotalXDevMultipliers.get(0).get(j);
          double c = dphi.getElement(0, contNode);
          double d = nodalTotalMultipliers.get(0).get(j);
          double nextXDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Y no arraylist 0
          a = phi.getElement(contNode);
          b = nodalTotalYDevMultipliers.get(0).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          double nextYDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Z no arrayList 0
          a = phi.getElement(contNode);
          b = nodalTotalZDevMultipliers.get(0).get(j);
          c = dphi.getElement(2, contNode);
          d = nodalTotalMultipliers.get(2).get(j);
          double nextZDerivedShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction0.add(nextXDerivedShapeFunction);
          newYDerivedShapeFunction0.add(nextYDerivedShapeFunction);
          newZDerivedShapeFunction0.add(nextZDerivedShapeFunction);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(0, contNode);
          d = nodalTotalMultipliers.get(0).get(j);
          nextXDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Y no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextYDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Z no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(2, contNode);
          d = nodalTotalMultipliers.get(2).get(j);
          nextZDerivedShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction1.add(nextXDerivedShapeFunction);
          newYDerivedShapeFunction1.add(nextYDerivedShapeFunction);
          newZDerivedShapeFunction1.add(nextZDerivedShapeFunction);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 2
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(2).get(j);
          c = dphi.getElement(0, contNode);
          d = nodalTotalMultipliers.get(0).get(j);
          nextXDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Y no arraylist
          // 2
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(2).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextYDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Z no arraylist
          // 2
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(2).get(j);
          c = dphi.getElement(2, contNode);
          d = nodalTotalMultipliers.get(2).get(j);
          nextZDerivedShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction2.add(nextXDerivedShapeFunction);
          newYDerivedShapeFunction2.add(nextYDerivedShapeFunction);
          newZDerivedShapeFunction2.add(nextZDerivedShapeFunction);

        }
      }
    }
    // ***************** inicio Teste***************************
    // Mudando de arrayList para IMatrix
    IMatrix n = new IMatrix(problemDimension * problemDimension + problemDimension, newShapeFunctionX.size());
    if (problemDimension == 1) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newXDerivedShapeFunction0.get(i));
      }
    }
    if (problemDimension == 2) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newXDerivedShapeFunction0.get(i));
        n.setElement(3, i, newXDerivedShapeFunction1.get(i));
        n.setElement(4, i, newYDerivedShapeFunction0.get(i));
        n.setElement(5, i, newYDerivedShapeFunction1.get(i));
      }
    }
    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
        n.setElement(3, i, newXDerivedShapeFunction0.get(i));
        n.setElement(4, i, newXDerivedShapeFunction1.get(i));
        n.setElement(5, i, newXDerivedShapeFunction2.get(i));
        n.setElement(6, i, newYDerivedShapeFunction0.get(i));
        n.setElement(7, i, newYDerivedShapeFunction1.get(i));
        n.setElement(8, i, newYDerivedShapeFunction2.get(i));
        n.setElement(9, i, newZDerivedShapeFunction0.get(i));
        n.setElement(10, i, newZDerivedShapeFunction1.get(i));
        n.setElement(11, i, newZDerivedShapeFunction2.get(i));
      }
    }
    // IMatrix d = new IMatrix(problemDimension * problemDimension,
    // newXDerivedShapeFunction0.size());
    //
    // if (problemDimension == 1) {
    // for (int j = 0; j < newShapeFunctionX.size(); j++) {
    // //Fun��es de forma
    // n.setElement(0, j, newShapeFunctionX.get(j));
    // //Derivadas das fun��es de forma
    // d.setElement(0, j, newXDerivedShapeFunction0.get(j));
    // }
    // } else if (problemDimension == 2) {
    // for (int j = 0; j < newShapeFunctionX.size(); j++) {
    // //Fun��es de forma
    // n.setElement(0, j, newShapeFunctionX.get(j));
    // n.setElement(1, j, newShapeFunctionY.get(j));
    // //Derivada das fun��es de forma
    // d.setElement(0, j, newXDerivedShapeFunction0.get(j));
    // d.setElement(1, j, newXDerivedShapeFunction1.get(j));
    // d.setElement(2, j, newYDerivedShapeFunction0.get(j));
    // d.setElement(3, j, newYDerivedShapeFunction1.get(j));
    // }
    // } else if (problemDimension == 3) {
    // for (int j = 0; j < newShapeFunctionX.size(); j++) {
    // //Fun��es de forma
    // n.setElement(0, j, newShapeFunctionX.get(j));
    // n.setElement(1, j, newShapeFunctionY.get(j));
    // n.setElement(2, j, newShapeFunctionZ.get(j));
    // //Derivada das fun��es de forma
    // d.setElement(0, j, newXDerivedShapeFunction0.get(j));
    // d.setElement(1, j, newXDerivedShapeFunction1.get(j));
    // d.setElement(2, j, newXDerivedShapeFunction2.get(j));
    //
    // d.setElement(3, j, newYDerivedShapeFunction0.get(j));
    // d.setElement(4, j, newYDerivedShapeFunction1.get(j));
    // d.setElement(5, j, newYDerivedShapeFunction2.get(j));
    //
    // d.setElement(6, j, newZDerivedShapeFunction0.get(j));
    // d.setElement(7, j, newZDerivedShapeFunction1.get(j));
    // d.setElement(8, j, newZDerivedShapeFunction2.get(j));
    // }
    // }

    // ******************************fim teste******************************
    ///////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////////////////////////////////
    // if (problemDimension == 1) {
    // finalMatrix = new IMatrix(2, newShapeFunctionX.size());
    // } else if (problemDimension == 2) {
    // finalMatrix = new IMatrix(3, newShapeFunctionX.size());
    // }
    IMatrix finalMatrix = new IMatrix(problemDimension + 1, newShapeFunctionX.size());

    if (problemDimension == 1) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        finalMatrix.setElement(0, i, newShapeFunctionX.get(i));
        finalMatrix.setElement(1, i, newXDerivedShapeFunction0.get(i));
      }
    } else if (problemDimension == 2) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        finalMatrix.setElement(0, i, newShapeFunctionX.get(i));
        finalMatrix.setElement(1, i, newXDerivedShapeFunction0.get(i));
        finalMatrix.setElement(2, i, newYDerivedShapeFunction0.get(i));
      }
    } else if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        finalMatrix.setElement(0, i, newShapeFunctionX.get(i));
        finalMatrix.setElement(1, i, newXDerivedShapeFunction0.get(i));
        finalMatrix.setElement(2, i, newYDerivedShapeFunction0.get(i));
        finalMatrix.setElement(3, i, newZDerivedShapeFunction0.get(i));
      }
    }
    // } else { System.out.println("Error fill enrichment. Dimension no have
    // match. See class HpCloudEnrichedShape");

    // }
    return n;
    // return finalMatrix;
  }

  @Override
  public double getShapeFunctionOnly(IPoint3d xq, MfreeNode node) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public IVector getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodes, Element couplingElement) {
    // TODO Auto-generated method stub
    System.out.println("m�todo alterado, v� para a classe HpCloudEnrichedShape");
    return null;
  }

  @Override
  public IMatrix getShapeFunctionOnly(IPoint3d xq, ArrayList<MfreeNode> nodes, Element elem,
      ParametricElement parametric, AnalysisModel analysisModel) {
    IMatrix aux = this.getShapeFunction(xq, nodes, elem, parametric, analysisModel);
    // atualmente este m�todo funciona para problemas bidimensionais
    int dOF = analysisModel.getNumberOfDOF(1);
    IMatrix phi = new IMatrix(dOF, aux.getNumCol());
    aux.copySubMatrix(0, 0, dOF, aux.getNumCol(), 0, 0, phi);
    return phi;
  }

  // /**
  // *
  // * @param originalShape
  // */
  // public void setOriginalShape(MfreeShape originalShape) {
  // this.originalShape = originalShape;
  // }
  // public MfreeShape getOriginalShape() {
  // return this.originalShape;
  // }
  /**
   * Gets the element.
   * 
   * @return element
   */
  public Element getElement() {
    return element;
  }

  /**
   * Gets the element.
   * 
   * @return element
   */
  public Element getParametricElement() {
    return parametricElement;
  }

  @Override
  public MfreeShape getOriginalShape() {
    return this.originalShape;
  }

  @Override
  public void setOriginalShape(MfreeShape originalShape) {
    this.originalShape = originalShape;
  }

  /**
   * Sets the element.
   * 
   * @param element element
   */
  public void setElement(Element element) {
    this.element = element;
  }

  /**
   * Sets the element. * @param parametric parametric element
   */
  public void setParametricElement(ParametricElement parametric) {
    this.parametricElement = parametric;
  }

  /**
   * Test for verified the influence of enrichment parameter.
   * 
   * @param xq gauss point
   * @param nodesOfInfluenceDomain nodes of influence domain
   * @param elem null for h-p Cloud method
   * @return enriched shape function
   */
  public IMatrix getShapeFunctionModifiedTest(IPoint3d xq, ArrayList<MfreeNode> nodesOfInfluenceDomain, Element elem) {

    IMatrix originalShapeFunction = originalShape.getShapeFunction(xq, nodesOfInfluenceDomain, elem);
    // element.getCartesianNodalCoordsMatrix();

    // int problemDimension = 3;
    //
    // if (elem == null) {
    // if (element instanceof Quadrilateral) {
    // problemDimension = 2;
    // } else if (element instanceof Bar) {
    // problemDimension = 1;
    // }
    // } else {
    // problemDimension = elem.getCartesianNodalCoordsMatrix().getNumCol();
    //
    // }
    int problemDimension = (originalShapeFunction.getNumRow() - 1);

    IVector coordsOfxq = new IVector(xq.getCoords());
    IVector phi = new IVector(originalShapeFunction.getNumCol()); // fun��es de
                                                                  // forma n�o
                                                                  // enriquecidas
    IMatrix dphi = new IMatrix(originalShapeFunction.getNumRow() - 1, originalShapeFunction.getNumCol()); // derivada
                                                                                                          // das
                                                                                                          // fun��es
                                                                                                          // de
                                                                                                          // foma
                                                                                                          // n�o
                                                                                                          // enriquecidas
    originalShapeFunction.getRow(0, phi);
    originalShapeFunction.copySubMatrix(1, 0, originalShapeFunction.getNumRow() - 1, originalShapeFunction.getNumCol(),
        0, 0, dphi);
    // ArrayList<MfreeNode> incid = (ArrayList<MfreeNode>)
    // nodesOfInfluenceDomain;
    // ListIterator<MfreeNode> nodeIter = nodesOfInfluenceDomain.listIterator();
    ArrayList<Double> newShapeFunctionX = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionY = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionZ = new ArrayList<Double>();
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();

    ArrayList<Double> newXDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction2 = new ArrayList<Double>();

    int numberOfNodes = nodesOfInfluenceDomain.size();
    // int numberOfNodes = incid.size();

    for (int contNode = 0; contNode < numberOfNodes; contNode++) {

      if (problemDimension == 1) {
        // new shape functions
        newShapeFunctionX.add(phi.getElement(contNode));
        // new derived shape functions
        newXDerivedShapeFunction0.add(dphi.getElement(0, contNode));
      }
      if (problemDimension == 2) {
        // new shape functions
        newShapeFunctionX.add(phi.getElement(contNode));
        newShapeFunctionY.add(phi.getElement(contNode));
        // new derived shape functions
        newXDerivedShapeFunction0.add(dphi.getElement(0, contNode));
        newXDerivedShapeFunction1.add(dphi.getElement(0, contNode));
        newYDerivedShapeFunction0.add(dphi.getElement(1, contNode));
        newYDerivedShapeFunction1.add(dphi.getElement(1, contNode));
      }

      if (problemDimension == 3) {
        // new shape functions
        newShapeFunctionX.add(phi.getElement(contNode));
        newShapeFunctionY.add(phi.getElement(contNode));
        newShapeFunctionZ.add(phi.getElement(contNode));
        // new derived shape functions
        newXDerivedShapeFunction0.add(dphi.getElement(0, contNode));
        newXDerivedShapeFunction1.add(dphi.getElement(0, contNode));
        newXDerivedShapeFunction2.add(dphi.getElement(0, contNode));
        newYDerivedShapeFunction0.add(dphi.getElement(1, contNode));
        newYDerivedShapeFunction1.add(dphi.getElement(1, contNode));
        newYDerivedShapeFunction2.add(dphi.getElement(1, contNode));
        newZDerivedShapeFunction0.add(dphi.getElement(2, contNode));
        newZDerivedShapeFunction1.add(dphi.getElement(2, contNode));
        newZDerivedShapeFunction2.add(dphi.getElement(2, contNode));
      }
      // enrichmentArray =
      // incid.get(contNode).getArrayNodeValues("ENRICHMENT_TYPE");
      enrichmentArray = nodesOfInfluenceDomain.get(contNode).getArrayNodeValues("ENRICHMENT_TYPE");

      int numberOfEnrichmentTypes = enrichmentArray.size();

      ArrayList<ArrayList<Double>> nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalZDevMultipliers = new ArrayList<ArrayList<Double>>();

      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {

        ArrayList<ArrayList<Double>> nodalPartialMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> xDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> yDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> zDevMultipliers = new ArrayList<ArrayList<Double>>();

        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {

          nodalPartialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));

        } else if (enrichmentArray.get(contEnrich) instanceof ODCrackEnrichmentMode1) {
          nodalPartialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(coordsOfxq,
              nodesOfInfluenceDomain.get(contNode));
        } else {

          // // nodalParcialMultipliers =
          //
          // ElementNode currentNode = incidence.get(contNode);
          // String localEnricher =
          // currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);
          //
          // if (localEnricher.equalsIgnoreCase("0")) {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);
          // } else {
          // // Getting twins from son element (when there are not
          // // twins, the twin will be the own element)
          // ArrayList<Element> twinElements = (ArrayList<Element>)
          // elementSon.getElementValues("LOCAL_TWINS");
          // for (int i = 0; i < twinElements.size(); i++) {
          // // Looking for the element that will be the local
          // // enricher
          // if
          // (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME")))
          // {
          // Element elementEnricher = twinElements.get(i);
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementEnricher);
          // }
          // }
          // }
          //
          // }
        }
        if (problemDimension == 1) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempDevX = new ArrayList<Double>();

            for (int k = 0; k < nodalTotalMultipliers.get(0).size(); k++) {
              tempX.add(nodalTotalMultipliers.get(0).get(k));
              // tempXaux.add(nodalTotalMultipliers.get(0).get(k));
              tempDevX.add(nodalTotalXDevMultipliers.get(0).get(k));
            }
            for (int k = 0; k < nodalPartialMultipliers.get(0).size(); k++) {
              tempX.add(nodalPartialMultipliers.get(0).get(k));
              tempDevX.add(xDevMultipliers.get(0).get(k));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalXDevMultipliers.add(0, tempDevX);
          } else {
            nodalTotalMultipliers.add(0, nodalPartialMultipliers.get(0));
            nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
          }
        }
        if (problemDimension == 2) {
          if (nodalTotalMultipliers.size() > 0) {

            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempY = new ArrayList<Double>();
            ArrayList<Double> tempDevX1 = new ArrayList<Double>();
            ArrayList<Double> tempDevX2 = new ArrayList<Double>();
            ArrayList<Double> tempDevY1 = new ArrayList<Double>();
            ArrayList<Double> tempDevY2 = new ArrayList<Double>();

            for (int k = 0; k < nodalTotalMultipliers.get(0).size(); k++) {
              tempX.add(nodalTotalMultipliers.get(0).get(k));
              tempY.add(nodalTotalMultipliers.get(1).get(k));
              tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(k));
              tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(k));
              tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(k));
              tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(k));

            }
            for (int k = 0; k < nodalPartialMultipliers.get(0).size(); k++) {
              tempX.add(nodalPartialMultipliers.get(0).get(k));
              tempY.add(nodalPartialMultipliers.get(1).get(k));
              tempDevX1.add(xDevMultipliers.get(0).get(k));
              tempDevX2.add(xDevMultipliers.get(1).get(k));
              tempDevY1.add(yDevMultipliers.get(0).get(k));
              tempDevY2.add(yDevMultipliers.get(1).get(k));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalMultipliers.add(1, tempY);
            nodalTotalXDevMultipliers.add(0, tempDevX1);
            nodalTotalXDevMultipliers.add(1, tempDevX2);
            nodalTotalYDevMultipliers.add(0, tempDevX1);
            nodalTotalYDevMultipliers.add(1, tempDevX2);

          } else {
            nodalTotalMultipliers.add(0, nodalPartialMultipliers.get(0));
            nodalTotalMultipliers.add(1, nodalPartialMultipliers.get(1));
            nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
            nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
            nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
            nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
          }
        }
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalPartialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalPartialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalPartialMultipliers.get(2));

          nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
          nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
          nodalTotalXDevMultipliers.add(2, xDevMultipliers.get(2));

          nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
          nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
          nodalTotalYDevMultipliers.add(2, yDevMultipliers.get(2));

          nodalTotalZDevMultipliers.add(0, zDevMultipliers.get(0));
          nodalTotalZDevMultipliers.add(1, zDevMultipliers.get(1));
          nodalTotalZDevMultipliers.add(2, zDevMultipliers.get(2));
        }
      }
      // Multiplicando a Parti��o da Unidade por multiplicadores

      if (problemDimension == 1 && nodalTotalMultipliers.size() > 0) {
        // enriquecimento das fun��es de forma
        for (int j = 0; j < nodalTotalMultipliers.get(0).size(); j++) {
          double newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(0).get(j);
          newShapeFunctionX.add(newValue);
          // enriquecimento das derivadas das fun��es de forma
          double nextXDevShapeFunction = (phi.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(j))
              + dphi.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(j);
          newXDerivedShapeFunction0.add(nextXDevShapeFunction);
        }
      } else if (problemDimension == 2 && nodalTotalMultipliers.size() > 0) {
        for (int j = 0; j < nodalTotalMultipliers.get(0).size(); j++) {
          // enriquecimento das fun��es de forma
          double newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(0).get(j);
          newShapeFunctionX.add(newValue);
          newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(1).get(j);
          newShapeFunctionY.add(newValue);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 0
          double a = phi.getElement(contNode);
          double b = nodalTotalXDevMultipliers.get(0).get(j);
          double c = dphi.getElement(0, contNode);
          double d = nodalTotalMultipliers.get(0).get(j);
          double nextXDevShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Y no arraylist 0
          a = phi.getElement(contNode);
          b = nodalTotalYDevMultipliers.get(0).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(0).get(j);
          double nextYDevShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction0.add(nextXDevShapeFunction);
          newYDerivedShapeFunction0.add(nextYDevShapeFunction);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(0, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextXDevShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Y no arraylist 1
          a = phi.getElement(contNode);
          b = nodalTotalYDevMultipliers.get(1).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextYDevShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction1.add(nextXDevShapeFunction);
          newYDerivedShapeFunction1.add(nextYDevShapeFunction);

        }
      } else if (problemDimension == 3 && nodalTotalMultipliers.size() > 0) {
        for (int j = 0; j < nodalTotalMultipliers.get(0).size(); j++) {

          // enriquecimento das fun��es de forma
          double newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(0).get(j);
          newShapeFunctionX.add(newValue);
          newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(1).get(j);
          newShapeFunctionY.add(newValue);
          newValue = phi.getElement(contNode) * nodalTotalMultipliers.get(2).get(j);
          newShapeFunctionZ.add(newValue);

          // enriquecimento das derivadas das fun��es de forma em X no arryList
          // 0
          double a = phi.getElement(contNode);
          double b = nodalTotalXDevMultipliers.get(0).get(j);
          double c = dphi.getElement(0, contNode);
          double d = nodalTotalMultipliers.get(0).get(j);
          double nextXDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Y no arraylist 0
          a = phi.getElement(contNode);
          b = nodalTotalYDevMultipliers.get(0).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          double nextYDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das fun��es de forma em Z no arrayList 0
          a = phi.getElement(contNode);
          b = nodalTotalZDevMultipliers.get(0).get(j);
          c = dphi.getElement(2, contNode);
          d = nodalTotalMultipliers.get(2).get(j);
          double nextZDerivedShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction0.add(nextXDerivedShapeFunction);
          newYDerivedShapeFunction0.add(nextYDerivedShapeFunction);
          newZDerivedShapeFunction0.add(nextZDerivedShapeFunction);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(0, contNode);
          d = nodalTotalMultipliers.get(0).get(j);
          nextXDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Y no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextYDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Z no arraylist
          // 1
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(1).get(j);
          c = dphi.getElement(2, contNode);
          d = nodalTotalMultipliers.get(2).get(j);
          nextZDerivedShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction1.add(nextXDerivedShapeFunction);
          newYDerivedShapeFunction1.add(nextYDerivedShapeFunction);
          newZDerivedShapeFunction1.add(nextZDerivedShapeFunction);

          // enriquecimento das derivadas das fun��es de forma em X no arraylist
          // 2
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(2).get(j);
          c = dphi.getElement(0, contNode);
          d = nodalTotalMultipliers.get(0).get(j);
          nextXDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Y no arraylist
          // 2
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(2).get(j);
          c = dphi.getElement(1, contNode);
          d = nodalTotalMultipliers.get(1).get(j);
          nextYDerivedShapeFunction = (a * b) + (c * d);

          // enriquecimento das derivadas das fun��es de forma em Z no arraylist
          // 2
          a = phi.getElement(contNode);
          b = nodalTotalXDevMultipliers.get(2).get(j);
          c = dphi.getElement(2, contNode);
          d = nodalTotalMultipliers.get(2).get(j);
          nextZDerivedShapeFunction = (a * b) + (c * d);

          newXDerivedShapeFunction2.add(nextXDerivedShapeFunction);
          newYDerivedShapeFunction2.add(nextYDerivedShapeFunction);
          newZDerivedShapeFunction2.add(nextZDerivedShapeFunction);

        }
      }
    }

    // Mudando de arrayList para IMatrix
    // IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());
    // IMatrix d = new IMatrix(problemDimension * problemDimension,
    // newXDerivedShapeFunction0.size());
    //
    // if (problemDimension == 1) {
    // for (int j = 0; j < newShapeFunctionX.size(); j++) {
    // //Fun��es de forma
    // n.setElement(0, j, newShapeFunctionX.get(j));
    // //Derivadas das fun��es de forma
    // d.setElement(0, j, newXDerivedShapeFunction0.get(j));
    // }
    // } else if (problemDimension == 2) {
    // for (int j = 0; j < newShapeFunctionX.size(); j++) {
    // //Fun��es de forma
    // n.setElement(0, j, newShapeFunctionX.get(j));
    // n.setElement(1, j, newShapeFunctionY.get(j));
    // //Derivada das fun��es de forma
    // d.setElement(0, j, newXDerivedShapeFunction0.get(j));
    // d.setElement(1, j, newXDerivedShapeFunction1.get(j));
    // d.setElement(2, j, newYDerivedShapeFunction0.get(j));
    // d.setElement(3, j, newYDerivedShapeFunction1.get(j));
    // }
    // } else if (problemDimension == 3) {
    // for (int j = 0; j < newShapeFunctionX.size(); j++) {
    // //Fun��es de forma
    // n.setElement(0, j, newShapeFunctionX.get(j));
    // n.setElement(1, j, newShapeFunctionY.get(j));
    // n.setElement(2, j, newShapeFunctionZ.get(j));
    // //Derivada das fun��es de forma
    // d.setElement(0, j, newXDerivedShapeFunction0.get(j));
    // d.setElement(1, j, newXDerivedShapeFunction1.get(j));
    // d.setElement(2, j, newXDerivedShapeFunction2.get(j));
    //
    // d.setElement(3, j, newYDerivedShapeFunction0.get(j));
    // d.setElement(4, j, newYDerivedShapeFunction1.get(j));
    // d.setElement(5, j, newYDerivedShapeFunction2.get(j));
    //
    // d.setElement(6, j, newZDerivedShapeFunction0.get(j));
    // d.setElement(7, j, newZDerivedShapeFunction1.get(j));
    // d.setElement(8, j, newZDerivedShapeFunction2.get(j));
    // }
    // }

    ///////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////////////////////////////////
    // if (problemDimension == 1) {
    // finalMatrix = new IMatrix(2, newShapeFunctionX.size());
    // } else if (problemDimension == 2) {
    // finalMatrix = new IMatrix(3, newShapeFunctionX.size());
    // }
    IMatrix finalMatrix = new IMatrix(problemDimension + 1, newShapeFunctionX.size());

    // if (newShapeFunctionX.size() == newShapeFunctionY.size() &&
    // newShapeFunctionX.size() == newShapeFunctionZ.size()) {

    if (problemDimension == 1) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        finalMatrix.setElement(0, i, newShapeFunctionX.get(i));
        finalMatrix.setElement(1, i, newXDerivedShapeFunction0.get(i));
      }
    } else if (problemDimension == 2) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        finalMatrix.setElement(0, i, newShapeFunctionX.get(i));
        finalMatrix.setElement(1, i, newXDerivedShapeFunction0.get(i));
        finalMatrix.setElement(2, i, newYDerivedShapeFunction0.get(i));
      }
    } else if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        finalMatrix.setElement(0, i, newShapeFunctionX.get(i));
        finalMatrix.setElement(1, i, newXDerivedShapeFunction0.get(i));
        finalMatrix.setElement(2, i, newYDerivedShapeFunction0.get(i));
        finalMatrix.setElement(3, i, newZDerivedShapeFunction0.get(i));
      }
    }

    // } else { System.out.println("Error fill enrichment. Dimension no have
    // match. See class HpCloudEnrichedShape");

    // }
    return finalMatrix;
  }

}
