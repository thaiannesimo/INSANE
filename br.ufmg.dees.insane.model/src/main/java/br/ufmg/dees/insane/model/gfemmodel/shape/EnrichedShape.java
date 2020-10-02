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

package br.ufmg.dees.insane.model.gfemmodel.shape;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichment3DModeI;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichment3DModeII;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentModeI;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentModeII;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NearTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableCrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableCrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StablePolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.TrigonometricEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a general enriched shape.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010, last modified Aug 2015
 */
public class EnrichedShape extends Shape implements Serializable {

  private static final long serialVersionUID = 1L;

  private Shape originalShape;

  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl).
   * 
   * @param g natural coordinate --> gauss point where will be calculated
   *          discrete values
   * @param e element
   * @return GFEM shape function
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunction(double[] g, Element e) {

    /*
     * Element elementSon = e; // verifying if is global-local step 3 analysis -
     * if is step 3, now the // element is global - to verify if the element is
     * in step 3, observe if // there is more than 1 element son if
     * (((GFemElement) elementSon).isStep3()) { GFemElement elementFather =
     * ((GFemElement) e.getElementValues("GLOBAL_ELEMENT")); e = elementFather;
     * } IMatrix cN = e.getLocalCartesianNodalCoordsMatrix(); IVector
     * originalShapeFunction = originalShape.getShapeFunction(g, cN); IVector
     * nCgC = e.getCartesianPointCoords(g); if (((GFemElement)
     * elementSon).isStep3()) { nCgC = elementSon.getCartesianPointCoords(g); //
     * transform global coordinate in local coordinate from father // element
     * --> to get the partition of unity double[] natCoordInGlobalElement =
     * e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1),
     * nCgC.getElement(2))).getCoords(); originalShapeFunction =
     * originalShape.getShapeFunction(natCoordInGlobalElement, cN); } int
     * problemDimension = cN.getNumCol(); ArrayList<ElementNode> incidence =
     * e.getIncidence(); // ArrayList<ElementNode> incidence =
     * elementSon.getIncidence(); ArrayList<Double> newShapeFunctionX = new
     * ArrayList<Double>(); ArrayList<Double> newShapeFunctionY = new
     * ArrayList<Double>(); ArrayList<Double> newShapeFunctionZ = new
     * ArrayList<Double>(); ArrayList<EnrichmentType> enrichmentArray = new
     * ArrayList<EnrichmentType>(); // looping nodes and storing multipliers -->
     * multipliers will multiply // the PU int numberOfNodes = incidence.size();
     * for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop //
     * number of // nodes --> // contNode=currentNode // 1 - Storing the
     * partition of unity from the current node if (problemDimension == 1) {
     * newShapeFunctionX.add(originalShapeFunction.getElement(contNode)); } if
     * (problemDimension == 2) {
     * newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
     * newShapeFunctionY.add(originalShapeFunction.getElement(contNode)); } if
     * (problemDimension == 3) {
     * newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
     * newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
     * newShapeFunctionZ.add(originalShapeFunction.getElement(contNode)); } //
     * // 2 - Getting the enrichment associates with the current node
     * enrichmentArray =
     * incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");
     * // storing // the // enrichment // matrix int numberOfEnrichmentTypes =
     * enrichmentArray.size(); // // 3 - Create total multipliers --> will joint
     * different partial // multipliers (each type of enrichment offers a
     * partial multiplier) ArrayList<ArrayList<Double>> nodalTotalMultipliers =
     * new ArrayList<ArrayList<Double>>(); // // 4 - Looping in different types
     * of enrichment for (int contEnrich = 0; contEnrich <
     * numberOfEnrichmentTypes; contEnrich++) { // loop // in // types // of //
     * enrichment // 4.1 - Get partial multipliers associated with current //
     * enrichment ArrayList<ArrayList<Double>> nodalParcialMultipliers = new
     * ArrayList<ArrayList<Double>>(); if (enrichmentArray.get(contEnrich)
     * instanceof PolynomialEnrichment) { nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); } else if (enrichmentArray.get(contEnrich)
     * instanceof CrackEnrichmentModeI) { nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StablePolynomialEnrichment) {
     * ((StablePolynomialEnrichment)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode1) {
     * ((StableCrackEnrichmentMode1)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentModeII) {
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode2) {
     * ((StableCrackEnrichmentMode2)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof TrigonometricEnrichment) {
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), e); } else if (enrichmentArray.get(contEnrich)
     * instanceof DiscontinuousEnrichment) { nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof NearTipEnrichment) {
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeI) {
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeII) {
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
     * ((StableEnrichmentType)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else { // nodalParcialMultipliers
     * = // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, //
     * incidence.get(contNode), elementSon); // if
     * (globalLocalType.equals("GlobalLocal")) { // Getting the local enricher
     * from current node ElementNode currentNode = incidence.get(contNode);
     * String localEnricher =
     * currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0); if
     * (localEnricher.equalsIgnoreCase("0")) {
     * (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals(
     * "Standard")) { // Getting twins from son element (when there are not //
     * twins, the twin will be the own element) ArrayList<Element> twinElements
     * = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS"); for
     * (int i = 0; i < twinElements.size(); i++) { // Looking for the element
     * that will be the local // enricher if
     * (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))
     * ) { Element elementEnricher = twinElements.get(i);
     * (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * nodalParcialMultipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementEnricher); } } } else if
     * (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals(
     * "Stable")) { // Getting twins from son element (when there are not //
     * twins, the twin will be the own element) StableEnrichmentType aux = new
     * StableEnrichmentType(enrichmentArray.get(contEnrich)); ArrayList<Element>
     * twinElements = (ArrayList<Element>)
     * elementSon.getElementValues("LOCAL_TWINS"); for (int i = 0; i <
     * twinElements.size(); i++) { // Looking for the element that will be the
     * local // enricher if
     * (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))
     * ) { Element elementEnricher = twinElements.get(i);
     * aux.setOriginalShape(originalShape);
     * aux.getEnrich().setOriginalShape(originalShape); nodalParcialMultipliers
     * = aux.getEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
     * elementEnricher); } } } } // 4.2 - Adding local multipliers in total
     * multipliers if (problemDimension == 1) { if (nodalTotalMultipliers.size()
     * > 0) { ArrayList<Double> tempX = new ArrayList<Double>(); for (int i = 0;
     * i < nodalTotalMultipliers.get(0).size(); i++) {
     * tempX.add(nodalTotalMultipliers.get(0).get(i)); } for (int i = 0; i <
     * nodalParcialMultipliers.size(); i++) {
     * tempX.add(nodalParcialMultipliers.get(0).get(i)); } nodalTotalMultipliers
     * = new ArrayList<ArrayList<Double>>(); nodalTotalMultipliers.add(0,
     * tempX); } else { nodalTotalMultipliers.add(0,
     * nodalParcialMultipliers.get(0)); } } if (problemDimension == 2) { if
     * (nodalTotalMultipliers.size() > 0) { ArrayList<Double> tempX = new
     * ArrayList<Double>(); ArrayList<Double> tempY = new ArrayList<Double>();
     * for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
     * tempX.add(nodalTotalMultipliers.get(0).get(i));
     * tempY.add(nodalTotalMultipliers.get(1).get(i)); } for (int i = 0; i <
     * nodalParcialMultipliers.get(0).size(); i++) {
     * tempX.add(nodalParcialMultipliers.get(0).get(i));
     * tempY.add(nodalParcialMultipliers.get(1).get(i)); } nodalTotalMultipliers
     * = new ArrayList<ArrayList<Double>>(); nodalTotalMultipliers.add(0,
     * tempX); nodalTotalMultipliers.add(1, tempY); } else {
     * nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
     * nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1)); } } if
     * (problemDimension == 3) { if (nodalTotalMultipliers.size() > 0) {
     * ArrayList<Double> tempX = new ArrayList<Double>(); ArrayList<Double>
     * tempY = new ArrayList<Double>(); ArrayList<Double> tempZ = new
     * ArrayList<Double>(); for (int i = 0; i <
     * nodalTotalMultipliers.get(0).size(); i++) {
     * tempX.add(nodalTotalMultipliers.get(0).get(i));
     * tempY.add(nodalTotalMultipliers.get(1).get(i));
     * tempZ.add(nodalTotalMultipliers.get(2).get(i)); } for (int i = 0; i <
     * nodalParcialMultipliers.get(0).size(); i++) {
     * tempX.add(nodalParcialMultipliers.get(0).get(i));
     * tempY.add(nodalParcialMultipliers.get(1).get(i));
     * tempZ.add(nodalParcialMultipliers.get(2).get(i)); } nodalTotalMultipliers
     * = new ArrayList<ArrayList<Double>>(); nodalTotalMultipliers.add(0,
     * tempX); nodalTotalMultipliers.add(1, tempY); nodalTotalMultipliers.add(2,
     * tempZ); } else { nodalTotalMultipliers.add(0,
     * nodalParcialMultipliers.get(0)); nodalTotalMultipliers.add(1,
     * nodalParcialMultipliers.get(1)); nodalTotalMultipliers.add(2,
     * nodalParcialMultipliers.get(2)); } } // } // // 5 - Multiplying PU by
     * multipliers if (problemDimension == 1 && nodalTotalMultipliers.size() >
     * 0) { for (int countMultiplier = 0; countMultiplier <
     * nodalTotalMultipliers.get(0).size(); countMultiplier++) { double newValue
     * = originalShapeFunction.getElement(contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier);
     * newShapeFunctionX.add(newValue); } } if (problemDimension == 2 &&
     * nodalTotalMultipliers.size() > 0) { for (int countMultiplier = 0;
     * countMultiplier < nodalTotalMultipliers.get(0).size(); countMultiplier++)
     * { double newValue = originalShapeFunction.getElement(contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier);
     * newShapeFunctionX.add(newValue); newValue =
     * originalShapeFunction.getElement(contNode) *
     * nodalTotalMultipliers.get(1).get(countMultiplier);
     * newShapeFunctionY.add(newValue); } } if (problemDimension == 3 &&
     * nodalTotalMultipliers.size() > 0) { for (int countMultiplier = 0;
     * countMultiplier < nodalTotalMultipliers.get(0).size(); countMultiplier++)
     * { double newValue = originalShapeFunction.getElement(contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier);
     * newShapeFunctionX.add(newValue); newValue =
     * originalShapeFunction.getElement(contNode) *
     * nodalTotalMultipliers.get(1).get(countMultiplier);
     * newShapeFunctionY.add(newValue); newValue =
     * originalShapeFunction.getElement(contNode) *
     * nodalTotalMultipliers.get(2).get(countMultiplier);
     * newShapeFunctionZ.add(newValue); } } // } // Changing from ArrayList to
     * IMatrix IMatrix n = new IMatrix(problemDimension,
     * newShapeFunctionX.size()); if (problemDimension == 1) { for (int i = 0; i
     * < newShapeFunctionX.size(); i++) { n.setElement(0, i,
     * newShapeFunctionX.get(i)); } } if (problemDimension == 2) { for (int i =
     * 0; i < newShapeFunctionX.size(); i++) { n.setElement(0, i,
     * newShapeFunctionX.get(i)); n.setElement(1, i, newShapeFunctionY.get(i));
     * } } if (problemDimension == 3) { for (int i = 0; i <
     * newShapeFunctionX.size(); i++) { n.setElement(0, i,
     * newShapeFunctionX.get(i)); n.setElement(1, i, newShapeFunctionY.get(i));
     * n.setElement(2, i, newShapeFunctionZ.get(i)); } } return n;
     */
    
    Element elementSon = e;

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
//    String globalLocalType = "";
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
//      globalLocalType = "GlobalLocal";
    }
//    else if (((GFemElement) elementSon).isStep3SubLocal()) {
//      GFemElement elementFather = ((GFemElement) e.getElementValues("SUB_GLOBAL_ELEMENT"));
//      e = elementFather;
//      globalLocalType = "GlobalLocalThreeScale";
//    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3() || ((GFemElement) elementSon).isStep3SubLocal()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // transform global coordinate in local coordinate from father
      // element --> to get the partition of unity
      double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);
    }

    int problemDimension = cN.getNumCol();

    ArrayList<ElementNode> incidence = e.getIncidence();
    // ArrayList<ElementNode> incidence = elementSon.getIncidence();
    ArrayList<Double> newShapeFunctionX = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionY = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionZ = new ArrayList<Double>();
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();

    // looping nodes and storing multipliers --> multipliers will multiply
    // the PU
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop number of nodes --> contNode=currentNode

      // 1 - Storing the partition of unity from the current node
      if (problemDimension == 1) {
        newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
      }
      if (problemDimension == 2) {
        newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
        newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
      }
      if (problemDimension == 3) {
        newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
        newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
        newShapeFunctionZ.add(originalShapeFunction.getElement(contNode));
      }
      //

      // 2 - Getting the enrichment associates with the current node
      enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); // storing the enrichment matrix
      int numberOfEnrichmentTypes = enrichmentArray.size();
      //

      // 3 - Create total multipliers --> will joint different partial
      // multipliers (each type of enrichment offers a partial multiplier)
      ArrayList<ArrayList<Double>> nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      //

      // 4 - Looping in different types of enrichment
      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) { // loop in types of enrichment

        // 4.1 - Get partial multipliers associated with current
        // enrichment
        ArrayList<ArrayList<Double>> nodalParcialMultipliers = new ArrayList<ArrayList<Double>>();
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentModeI) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StablePolynomialEnrichment) {
          ((StablePolynomialEnrichment) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode1) {
          ((StableCrackEnrichmentMode1) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentModeII) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode2) {
          ((StableCrackEnrichmentMode2) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof TrigonometricEnrichment) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), e);
        } else if (enrichmentArray.get(contEnrich) instanceof DiscontinuousEnrichment) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof NearTipEnrichment) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } 
        
        
      //Karla doutorado
        
       else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
        nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
 
    
    

        
        
        
       }  else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeI) {
         nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
       } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeII) {
         nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
       }
       
       else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
         ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
         nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
             incidence.get(contNode), elementSon);
       } 
       
         //Karla doutorado 
       
       else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);
          
//          if (globalLocalType.equals("GlobalLocal")) {
            // Getting the local enricher from current node
            ElementNode currentNode = incidence.get(contNode);
            String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);
  
            if (localEnricher.equalsIgnoreCase("0")) {
              (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
              nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            } else if (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals("Standard")){
              // Getting twins from son element (when there are not
              // twins, the twin will be the own element)
              ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
              for (int i = 0; i < twinElements.size(); i++) {
                // Looking for the element that will be the local
                // enricher
                if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                  Element elementEnricher = twinElements.get(i);
                  (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
                  nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
                }
              }
            }else if (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals("Stable")){
              // Getting twins from son element (when there are not
              // twins, the twin will be the own element)
              
        StableEnrichmentType aux = new StableEnrichmentType(enrichmentArray.get(contEnrich));     
              
              ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
              for (int i = 0; i < twinElements.size(); i++) {
                // Looking for the element that will be the local
                // enricher
                if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                  Element elementEnricher = twinElements.get(i);
                  
           aux.setOriginalShape(originalShape);
           aux.getEnrich().setOriginalShape(originalShape);
                  
                  nodalParcialMultipliers = aux.getEnrichmentMultipliers(nCgC, g,
                      incidence.get(contNode), elementEnricher);
                

                
                }
              }
            }
            
            
            
            
/*            else {
              // Getting twins from son element (when there are not
              // twins, the twin will be the own element)
              ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
              for (int i = 0; i < twinElements.size(); i++) {
                // Looking for the element that will be the local
                // enricher
                if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                  Element elementEnricher = twinElements.get(i);
                  (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
                  nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
                }
              }
            }*/
            
            
            
            
            
            
            
//          } else if (globalLocalType.equals("GlobalLocalThreeScale")) {
//            // Getting the local enricher from current node
//            ElementNode currentNode = incidence.get(contNode);
//            String localEnricher = currentNode.getNodeValues("SUB_LOCAL_ENRICHER").getStringPointValue(0);
//  
//            if (localEnricher.equalsIgnoreCase("0")) {
//              (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
//              nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
//            } else {
//              // Getting twins from son element (when there are not
//              // twins, the twin will be the own element)
//              ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
//              for (int i = 0; i < twinElements.size(); i++) {
//                // Looking for the element that will be the local
//                // enricher
//                if (localEnricher.equals(twinElements.get(i).getElementValues("SUB_LOCAL_NAME"))) {
//                  Element elementEnricher = twinElements.get(i);
//                  (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
//                  nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
//                }
//              }
//            }
//          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 1) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
              tempX.add(nodalTotalMultipliers.get(0).get(i));
            }
            for (int i = 0; i < nodalParcialMultipliers.size(); i++) {
              tempX.add(nodalParcialMultipliers.get(0).get(i));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
          } else {
            nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          }
        }
        if (problemDimension == 2) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempY = new ArrayList<Double>();
            for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
              tempX.add(nodalTotalMultipliers.get(0).get(i));
              tempY.add(nodalTotalMultipliers.get(1).get(i));
            }
            for (int i = 0; i < nodalParcialMultipliers.get(0).size(); i++) {
              tempX.add(nodalParcialMultipliers.get(0).get(i));
              tempY.add(nodalParcialMultipliers.get(1).get(i));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalMultipliers.add(1, tempY);
          } else {
            nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
            nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          }
        }
        if (problemDimension == 3) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempY = new ArrayList<Double>();
            ArrayList<Double> tempZ = new ArrayList<Double>();
            for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
              tempX.add(nodalTotalMultipliers.get(0).get(i));
              tempY.add(nodalTotalMultipliers.get(1).get(i));
              tempZ.add(nodalTotalMultipliers.get(2).get(i));
            }
            for (int i = 0; i < nodalParcialMultipliers.get(0).size(); i++) {
              tempX.add(nodalParcialMultipliers.get(0).get(i));
              tempY.add(nodalParcialMultipliers.get(1).get(i));
              tempZ.add(nodalParcialMultipliers.get(2).get(i));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalMultipliers.add(1, tempY);
            nodalTotalMultipliers.add(2, tempZ);
          } else {
            nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
            nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
            nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
          }
        }
        //
      }
      //

      // 5 - Multiplying PU by multipliers
      if (problemDimension == 1 && nodalTotalMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalMultipliers.get(0).size(); countMultiplier++) {
          double newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(0).get(countMultiplier);
          newShapeFunctionX.add(newValue);
        }
      }
      if (problemDimension == 2 && nodalTotalMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalMultipliers.get(0).size(); countMultiplier++) {
          double newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(0).get(countMultiplier);
          newShapeFunctionX.add(newValue);
          newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(1).get(countMultiplier);
          newShapeFunctionY.add(newValue);
        }
      }
      if (problemDimension == 3 && nodalTotalMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalMultipliers.get(0).size(); countMultiplier++) {
          double newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(0).get(countMultiplier);
          newShapeFunctionX.add(newValue);
          newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(1).get(countMultiplier);
          newShapeFunctionY.add(newValue);
          newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(2).get(countMultiplier);
          newShapeFunctionZ.add(newValue);
        }
      }
      //

    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 1) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
      }
    }
    if (problemDimension == 2) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
      }
    }
    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cn) {
    IVector shapeFunc = this.originalShape.getShapeFunction(g, cn);
    return shapeFunc;
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evalueted in provided points (considering enrichment).
   * 
   * @param e Element.
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated. The IMatrix containing the values of
   *          shape function derived in and evaluated in provided points
   *          (considering enrichment).
   * @return IMatrix.
   */
  @SuppressWarnings("unchecked")
  public IMatrix getDerivedShapeFunction(double[] g, Element e) {

    /*
     * Element elementSon = e; e = (GFemElement) elementSon; // Verifing if the
     * element is global local step 3 - if the element is in // step 3, now the
     * element is global - to verify if the element is step // 3, look if the
     * element has more than 1 element son if (((GFemElement)
     * elementSon).isStep3()) { GFemElement elementFather = ((GFemElement)
     * e.getElementValues("GLOBAL_ELEMENT")); e = elementFather; } IMatrix cN =
     * e.getLocalCartesianNodalCoordsMatrix(); IVector originalShapeFunction =
     * originalShape.getShapeFunction(g, cN); IVector nCgC =
     * e.getCartesianPointCoords(g); IMatrix puLocalDerivedShapeFunction =
     * originalShape.getDerivedShapeFunction(g, cN); if (((GFemElement)
     * elementSon).isStep3()) { nCgC = elementSon.getCartesianPointCoords(g); //
     * find global coordinate in local coordinate from father element // --> to
     * get the pu double[] natCoordInGlobalElement = e.getNaturalCoords(new
     * IPoint3d(nCgC.getElement(0), nCgC.getElement(1),
     * nCgC.getElement(2))).getCoords(); originalShapeFunction =
     * originalShape.getShapeFunction(natCoordInGlobalElement, cN);
     * puLocalDerivedShapeFunction =
     * originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN); } int
     * problemDimension = cN.getNumCol(); // calculating jacobian int
     * jacobianNumRows = puLocalDerivedShapeFunction.getNumRow(); int
     * jacobianNumCol = cN.getNumCol(); IMatrix jacobian = new
     * IMatrix(jacobianNumRows, jacobianNumCol);
     * jacobian.mul(puLocalDerivedShapeFunction, cN); IMatrix j1 = new
     * IMatrix(jacobianNumRows, jacobianNumCol); // inverse of jacobian if
     * (jacobianNumRows == jacobianNumCol) { if (problemDimension == 1) {
     * j1.setElement(0, 0, (1 / jacobian.getElement(0, 0))); } else if
     * (problemDimension == 2) { j1.setElement(0, 0, jacobian.getElement(1, 1));
     * j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0)); j1.setElement(1,
     * 0, -1.0 * jacobian.getElement(0, 1)); j1.setElement(1, 1,
     * jacobian.getElement(0, 0)); j1.transpose(); j1.setScale(1.0 /
     * jacobian.determinantLu()); } else if (problemDimension == 3) {
     * j1.setElement(0, 0, (((jacobian.getElement(1, 1)) *
     * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) *
     * (jacobian.getElement(2, 1))))); j1.setElement(0, 1, (-1) *
     * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) -
     * ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
     * j1.setElement(0, 2, (((jacobian.getElement(1, 0)) *
     * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) *
     * (jacobian.getElement(2, 0))))); j1.setElement(1, 0, (-1) *
     * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) -
     * ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
     * j1.setElement(1, 1, (((jacobian.getElement(0, 0)) *
     * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) *
     * (jacobian.getElement(2, 0))))); j1.setElement(1, 2, (-1) *
     * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) -
     * ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
     * j1.setElement(2, 0, (((jacobian.getElement(0, 1)) *
     * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) *
     * (jacobian.getElement(1, 1))))); j1.setElement(2, 1, (-1) *
     * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) -
     * ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
     * j1.setElement(2, 2, (((jacobian.getElement(0, 0)) *
     * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) *
     * (jacobian.getElement(1, 0))))); j1.transpose(); j1.setScale((1.0 /
     * (jacobian.determinantLu()))); } } else { j1 = new IMatrix(1, 1);
     * j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0),
     * 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) +
     * Math.pow(jacobian.getElement(0, 2), 2.0)))); problemDimension = 1; } //
     * calculing PUGlobalDerived IMatrix puGlobalDerivedShapeFunction = new
     * IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
     * puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction); //
     * creating new ArrayLists (final DerivedShapeFunction) ArrayList<Double>
     * newXDerivedShapeFunction0 = new ArrayList<Double>(); ArrayList<Double>
     * newXDerivedShapeFunction1 = new ArrayList<Double>(); ArrayList<Double>
     * newXDerivedShapeFunction2 = new ArrayList<Double>(); ArrayList<Double>
     * newYDerivedShapeFunction0 = new ArrayList<Double>(); ArrayList<Double>
     * newYDerivedShapeFunction1 = new ArrayList<Double>(); ArrayList<Double>
     * newYDerivedShapeFunction2 = new ArrayList<Double>(); ArrayList<Double>
     * newZDerivedShapeFunction0 = new ArrayList<Double>(); ArrayList<Double>
     * newZDerivedShapeFunction1 = new ArrayList<Double>(); ArrayList<Double>
     * newZDerivedShapeFunction2 = new ArrayList<Double>();
     * ArrayList<EnrichmentType> enrichmentArray = new
     * ArrayList<EnrichmentType>(); // loop nodes adding multipliers
     * contribution of each node ArrayList<ElementNode> incidence =
     * e.getIncidence(); int numberOfNodes = incidence.size(); for (int contNode
     * = 0; contNode < numberOfNodes; contNode++) { // loop // in // nodes //
     * (cont // = // node // analyzed) // 1 - Storing PUx, PUy and PUz related
     * to the derived of the PU if (problemDimension == 1) {
     * newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0,
     * contNode)); } else if (problemDimension == 2) {
     * newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0,
     * contNode));
     * newXDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(0,
     * contNode));
     * newYDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(1,
     * contNode));
     * newYDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(1,
     * contNode)); } else if (problemDimension == 3) {
     * newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0,
     * contNode));
     * newXDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(0,
     * contNode));
     * newXDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(0,
     * contNode));
     * newYDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(1,
     * contNode));
     * newYDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(1,
     * contNode));
     * newYDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(1,
     * contNode));
     * newZDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(2,
     * contNode));
     * newZDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(2,
     * contNode));
     * newZDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(2,
     * contNode)); } // // 2 - Getting the types of enrichment associated with
     * the current node enrichmentArray =
     * incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");
     * // taking // all // types // of // enrichments int
     * numberOfEnrichmentTypes = enrichmentArray.size(); // // 3 - Creating
     * total multipliers that will add the partial multipliers
     * ArrayList<ArrayList<Double>> nodalTotalMultipliers = new
     * ArrayList<ArrayList<Double>>(); ArrayList<ArrayList<Double>>
     * nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
     * ArrayList<ArrayList<Double>> nodalTotalYDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); ArrayList<ArrayList<Double>>
     * nodalTotalZDevMultipliers = new ArrayList<ArrayList<Double>>(); // // 4 -
     * Looping each node and multiplying the partial multipliers for (int
     * contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) { //
     * 4.1 - Getting partial multipliers associated with current node
     * ArrayList<ArrayList<Double>> multipliers = new
     * ArrayList<ArrayList<Double>>(); ArrayList<ArrayList<Double>>
     * xDevMultipliers = new ArrayList<ArrayList<Double>>();
     * ArrayList<ArrayList<Double>> yDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); ArrayList<ArrayList<Double>>
     * zDevMultipliers = new ArrayList<ArrayList<Double>>(); if
     * (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); } else if (enrichmentArray.get(contEnrich)
     * instanceof CrackEnrichmentModeI) { multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StablePolynomialEnrichment) {
     * ((StablePolynomialEnrichment)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode1) {
     * ((StableCrackEnrichmentMode1)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentModeII) {
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode2) {
     * ((StableCrackEnrichmentMode2)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof TrigonometricEnrichment) {
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), e); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), e); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), e); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), e); } else if (enrichmentArray.get(contEnrich)
     * instanceof DiscontinuousEnrichment) { multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode)); } else if (enrichmentArray.get(contEnrich)
     * instanceof NearTipEnrichment) { multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeI) {
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeII) {
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC,
     * incidence.get(contNode), elementSon); } else if
     * (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
     * ((StableEnrichmentType)
     * enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else { // multipliers = //
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, //
     * incidence.get(contNode), // elementSon); // xDevMultipliers = //
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, //
     * incidence.get(contNode), elementSon); // yDevMultipliers = //
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, //
     * incidence.get(contNode), elementSon); // Getting current node and
     * verifying what is his localEnricher ElementNode currentNode =
     * incidence.get(contNode); String localEnricher =
     * currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0); if
     * (localEnricher.equalsIgnoreCase("0")) { if (problemDimension == 3) {
     * (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } else {
     * (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } } else if
     * (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals(
     * "Standard")) { // Getting twins from element son (if there are not //
     * twins the twin is the own element) if (problemDimension == 3) {
     * ArrayList<Element> twinElements = (ArrayList<Element>)
     * elementSon.getElementValues("LOCAL_TWINS"); for (int i = 0; i <
     * twinElements.size(); i++) { // Looking for the element that will be the
     * local // enricher if
     * (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))
     * ) { Element elementEnricher = twinElements.get(i);
     * (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementEnricher); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); zDevMultipliers =
     * enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } } } else { // Getting twins from
     * element son (if there are not twins the twin // is the own element)
     * ArrayList<Element> twinElements = (ArrayList<Element>)
     * elementSon.getElementValues("LOCAL_TWINS"); for (int i = 0; i <
     * twinElements.size(); i++) { // Looking for the element that will be the
     * local enricher if
     * (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))
     * ) { Element elementEnricher = twinElements.get(i);
     * (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
     * multipliers =
     * enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementEnricher); xDevMultipliers =
     * enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); yDevMultipliers =
     * enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
     * incidence.get(contNode), elementSon); } } } } else if
     * (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals(
     * "Stable")) { // Getting twins from element son (if there are not // twins
     * the twin is the own element) StableEnrichmentType aux = new
     * StableEnrichmentType(enrichmentArray.get(contEnrich)); if
     * (problemDimension == 3) { ArrayList<Element> twinElements =
     * (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS"); for (int
     * i = 0; i < twinElements.size(); i++) { // Looking for the element that
     * will be the local // enricher if
     * (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))
     * ) { Element elementEnricher = twinElements.get(i);
     * aux.getEnrich().setOriginalShape(originalShape);
     * aux.setOriginalShape(originalShape); multipliers =
     * aux.getEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
     * elementEnricher); xDevMultipliers =
     * aux.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
     * elementSon); yDevMultipliers = aux.getYDerivedEnrichmentMultipliers(nCgC,
     * g, incidence.get(contNode), elementSon); zDevMultipliers =
     * aux.getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
     * elementSon); } } } else { ArrayList<Element> twinElements =
     * (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS"); for (int
     * i = 0; i < twinElements.size(); i++) { // Looking for the element that
     * will be the local // enricher if
     * (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))
     * ) { Element elementEnricher = twinElements.get(i);
     * aux.setOriginalShape(originalShape);
     * aux.getEnrich().setOriginalShape(originalShape); multipliers =
     * aux.getEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
     * elementEnricher); xDevMultipliers =
     * aux.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
     * elementSon); yDevMultipliers = aux.getYDerivedEnrichmentMultipliers(nCgC,
     * g, incidence.get(contNode), elementSon); } } } } } // 4.2 - Adding
     * partial multipliers in total multipliers if (problemDimension == 1) { if
     * (nodalTotalMultipliers.size() > 0) { ArrayList<Double> tempX = new
     * ArrayList<Double>(); ArrayList<Double> tempDevX = new
     * ArrayList<Double>(); for (int i = 0; i <
     * nodalTotalMultipliers.get(0).size(); i++) {
     * tempX.add(nodalTotalMultipliers.get(0).get(i));
     * tempDevX.add(nodalTotalXDevMultipliers.get(0).get(i)); } for (int i = 0;
     * i < xDevMultipliers.get(0).size(); i++) {
     * tempX.add(multipliers.get(0).get(i));
     * tempDevX.add(xDevMultipliers.get(0).get(i)); } nodalTotalMultipliers =
     * new ArrayList<ArrayList<Double>>(); nodalTotalXDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); nodalTotalMultipliers.add(0, tempX);
     * nodalTotalXDevMultipliers.add(0, tempDevX); } else {
     * nodalTotalMultipliers.add(0, multipliers.get(0));
     * nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0)); } } if
     * (problemDimension == 2) { if (nodalTotalMultipliers.size() > 0) {
     * ArrayList<Double> tempX = new ArrayList<Double>(); ArrayList<Double>
     * tempY = new ArrayList<Double>(); ArrayList<Double> tempDevX1 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevX2 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevY1 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevY2 = new
     * ArrayList<Double>(); for (int i = 0; i <
     * nodalTotalMultipliers.get(0).size(); i++) {
     * tempX.add(nodalTotalMultipliers.get(0).get(i));
     * tempY.add(nodalTotalMultipliers.get(1).get(i));
     * tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(i));
     * tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(i));
     * tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(i));
     * tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(i)); } for (int i = 0;
     * i < xDevMultipliers.get(0).size(); i++) {
     * tempX.add(multipliers.get(0).get(i));
     * tempY.add(multipliers.get(1).get(i)); // !
     * tempDevX1.add(xDevMultipliers.get(0).get(i));
     * tempDevX2.add(xDevMultipliers.get(1).get(i));
     * tempDevY1.add(yDevMultipliers.get(0).get(i));
     * tempDevY2.add(yDevMultipliers.get(1).get(i)); } nodalTotalMultipliers =
     * new ArrayList<ArrayList<Double>>(); nodalTotalXDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); nodalTotalYDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); nodalTotalMultipliers.add(0, tempX);
     * nodalTotalMultipliers.add(1, tempY); nodalTotalXDevMultipliers.add(0,
     * tempDevX1); nodalTotalXDevMultipliers.add(1, tempDevX2);
     * nodalTotalYDevMultipliers.add(0, tempDevY1);
     * nodalTotalYDevMultipliers.add(1, tempDevY2); } else {
     * nodalTotalMultipliers.add(0, multipliers.get(0));
     * nodalTotalMultipliers.add(1, multipliers.get(1));
     * nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
     * nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
     * nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
     * nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1)); } } if
     * (problemDimension == 3) { if (nodalTotalMultipliers.size() > 0) {
     * ArrayList<Double> tempX = new ArrayList<Double>(); ArrayList<Double>
     * tempY = new ArrayList<Double>(); ArrayList<Double> tempZ = new
     * ArrayList<Double>(); ArrayList<Double> tempDevX1 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevX2 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevX3 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevY1 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevY2 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevY3 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevZ1 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevZ2 = new
     * ArrayList<Double>(); ArrayList<Double> tempDevZ3 = new
     * ArrayList<Double>(); for (int i = 0; i <
     * nodalTotalMultipliers.get(0).size(); i++) {
     * tempX.add(nodalTotalMultipliers.get(0).get(i));
     * tempY.add(nodalTotalMultipliers.get(1).get(i));
     * tempZ.add(nodalTotalMultipliers.get(2).get(i));
     * tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(i));
     * tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(i));
     * tempDevX3.add(nodalTotalXDevMultipliers.get(2).get(i));
     * tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(i));
     * tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(i));
     * tempDevY3.add(nodalTotalYDevMultipliers.get(2).get(i));
     * tempDevZ1.add(nodalTotalZDevMultipliers.get(0).get(i));
     * tempDevZ2.add(nodalTotalZDevMultipliers.get(1).get(i));
     * tempDevZ3.add(nodalTotalZDevMultipliers.get(2).get(i)); } for (int i = 0;
     * i < xDevMultipliers.get(0).size(); i++) {
     * tempX.add(multipliers.get(0).get(i));
     * tempY.add(multipliers.get(1).get(i));
     * tempZ.add(multipliers.get(2).get(i));
     * tempDevX1.add(xDevMultipliers.get(0).get(i));
     * tempDevX2.add(xDevMultipliers.get(1).get(i));
     * tempDevX3.add(xDevMultipliers.get(2).get(i));
     * tempDevY1.add(yDevMultipliers.get(0).get(i));
     * tempDevY2.add(yDevMultipliers.get(1).get(i));
     * tempDevY3.add(yDevMultipliers.get(2).get(i));
     * tempDevZ1.add(zDevMultipliers.get(0).get(i));
     * tempDevZ2.add(zDevMultipliers.get(1).get(i));
     * tempDevZ3.add(zDevMultipliers.get(2).get(i)); } nodalTotalMultipliers =
     * new ArrayList<ArrayList<Double>>(); nodalTotalXDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); nodalTotalYDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); nodalTotalZDevMultipliers = new
     * ArrayList<ArrayList<Double>>(); nodalTotalMultipliers.add(0, tempX);
     * nodalTotalMultipliers.add(1, tempY); nodalTotalMultipliers.add(2, tempZ);
     * nodalTotalXDevMultipliers.add(0, tempDevX1);
     * nodalTotalXDevMultipliers.add(1, tempDevX2);
     * nodalTotalXDevMultipliers.add(2, tempDevX3);
     * nodalTotalYDevMultipliers.add(0, tempDevY1);
     * nodalTotalYDevMultipliers.add(1, tempDevY2);
     * nodalTotalYDevMultipliers.add(2, tempDevY3);
     * nodalTotalZDevMultipliers.add(0, tempDevZ1);
     * nodalTotalZDevMultipliers.add(1, tempDevZ2);
     * nodalTotalZDevMultipliers.add(2, tempDevZ3); } else {
     * nodalTotalMultipliers.add(0, multipliers.get(0));
     * nodalTotalMultipliers.add(1, multipliers.get(1));
     * nodalTotalMultipliers.add(2, multipliers.get(2));
     * nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
     * nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
     * nodalTotalXDevMultipliers.add(2, xDevMultipliers.get(2));
     * nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
     * nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
     * nodalTotalYDevMultipliers.add(2, yDevMultipliers.get(2));
     * nodalTotalZDevMultipliers.add(0, zDevMultipliers.get(0));
     * nodalTotalZDevMultipliers.add(1, zDevMultipliers.get(1));
     * nodalTotalZDevMultipliers.add(2, zDevMultipliers.get(2)); } } } // // //
     * 5 - Multiplica a particao da unidade pelos multiplicadores if
     * (problemDimension == 1 && nodalTotalXDevMultipliers.size() > 0) { for
     * (int countMultiplier = 0; countMultiplier <
     * nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) { double
     * nextXDevShapeValue = (originalShapeFunction.getElement(contNode) *
     * nodalTotalXDevMultipliers.get(0).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(0, contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier));
     * newXDerivedShapeFunction0.add(nextXDevShapeValue); } } if
     * (problemDimension == 2 && nodalTotalXDevMultipliers.size() > 0 &&
     * nodalTotalYDevMultipliers.size() > 0) { for (int countMultiplier = 0;
     * countMultiplier < nodalTotalXDevMultipliers.get(0).size();
     * countMultiplier++) { // test double a =
     * originalShapeFunction.getElement(contNode); // Nu double b =
     * nodalTotalXDevMultipliers.get(0).get(countMultiplier); // u,x double c =
     * puGlobalDerivedShapeFunction.getElement(0, contNode); // Nu,x double d =
     * nodalTotalMultipliers.get(0).get(countMultiplier); // u // double
     * nextXDevShapeValue = // (originalShapeFunction.getElement(contNode) * //
     * nodalTotalXDevMultipliers.get(0).get(countMultiplier)) + //
     * (puGlobalDerivedShapeFunction.getElement(0, // contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier)); double
     * nextXDevShapeValue = (a * b) + (c * d);
     * newXDerivedShapeFunction0.add(nextXDevShapeValue); // test a =
     * originalShapeFunction.getElement(contNode); // Nu b =
     * nodalTotalYDevMultipliers.get(0).get(countMultiplier); // u,y c =
     * puGlobalDerivedShapeFunction.getElement(1, contNode); // Nu,y d =
     * nodalTotalMultipliers.get(0).get(countMultiplier); // u // double
     * nextYDevShapeValue = // (originalShapeFunction.getElement(contNode) * //
     * nodalTotalYDevMultipliers.get(0).get(countMultiplier)) + //
     * (puGlobalDerivedShapeFunction.getElement(1, contNode) * //
     * nodalTotalMultipliers.get(0).get(countMultiplier)); double
     * nextYDevShapeValue = (a * b) + (c * d);
     * newYDerivedShapeFunction0.add(nextYDevShapeValue); // test a =
     * originalShapeFunction.getElement(contNode); // Nv b =
     * nodalTotalXDevMultipliers.get(1).get(countMultiplier); // v,x c =
     * puGlobalDerivedShapeFunction.getElement(0, contNode); // Nv,x d =
     * nodalTotalMultipliers.get(1).get(countMultiplier); // v //
     * nextXDevShapeValue = // (originalShapeFunction.getElement(contNode) * //
     * nodalTotalXDevMultipliers.get(1).get(countMultiplier)) + //
     * (puGlobalDerivedShapeFunction.getElement(0, contNode) * //
     * nodalTotalMultipliers.get(1).get(countMultiplier)); nextXDevShapeValue =
     * (a * b) + (c * d); // test a =
     * originalShapeFunction.getElement(contNode); // Nv b =
     * nodalTotalYDevMultipliers.get(1).get(countMultiplier); // v,y c =
     * puGlobalDerivedShapeFunction.getElement(1, contNode); // Nv,y d =
     * nodalTotalMultipliers.get(1).get(countMultiplier); // v //
     * nextYDevShapeValue = // (originalShapeFunction.getElement(contNode) * //
     * nodalTotalYDevMultipliers.get(1).get(countMultiplier)) + //
     * (puGlobalDerivedShapeFunction.getElement(1, contNode) * //
     * nodalTotalMultipliers.get(1).get(countMultiplier)); nextYDevShapeValue =
     * (a * b) + (c * d); newXDerivedShapeFunction1.add(nextXDevShapeValue);
     * newYDerivedShapeFunction1.add(nextYDevShapeValue); } } if
     * (problemDimension == 3 && nodalTotalXDevMultipliers.size() > 0 &&
     * nodalTotalYDevMultipliers.size() > 0 && nodalTotalZDevMultipliers.size()
     * > 0) { for (int countMultiplier = 0; countMultiplier <
     * nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) { double
     * nextXDevShapeValue = (originalShapeFunction.getElement(contNode) *
     * nodalTotalXDevMultipliers.get(0).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(0, contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier)); double
     * nextYDevShapeValue = (originalShapeFunction.getElement(contNode) *
     * nodalTotalYDevMultipliers.get(0).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(1, contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier)); double
     * nextZDevShapeValue = (originalShapeFunction.getElement(contNode) *
     * nodalTotalZDevMultipliers.get(0).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(2, contNode) *
     * nodalTotalMultipliers.get(0).get(countMultiplier));
     * newXDerivedShapeFunction0.add(nextXDevShapeValue);
     * newYDerivedShapeFunction0.add(nextYDevShapeValue);
     * newZDerivedShapeFunction0.add(nextZDevShapeValue); nextXDevShapeValue =
     * (originalShapeFunction.getElement(contNode) *
     * nodalTotalXDevMultipliers.get(1).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(0, contNode) *
     * nodalTotalMultipliers.get(1).get(countMultiplier)); nextYDevShapeValue =
     * (originalShapeFunction.getElement(contNode) *
     * nodalTotalYDevMultipliers.get(1).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(1, contNode) *
     * nodalTotalMultipliers.get(1).get(countMultiplier)); nextZDevShapeValue =
     * (originalShapeFunction.getElement(contNode) *
     * nodalTotalZDevMultipliers.get(1).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(2, contNode) *
     * nodalTotalMultipliers.get(1).get(countMultiplier));
     * newXDerivedShapeFunction1.add(nextXDevShapeValue);
     * newYDerivedShapeFunction1.add(nextYDevShapeValue);
     * newZDerivedShapeFunction1.add(nextZDevShapeValue); nextXDevShapeValue =
     * (originalShapeFunction.getElement(contNode) *
     * nodalTotalXDevMultipliers.get(2).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(0, contNode) *
     * nodalTotalMultipliers.get(2).get(countMultiplier)); nextYDevShapeValue =
     * (originalShapeFunction.getElement(contNode) *
     * nodalTotalYDevMultipliers.get(2).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(1, contNode) *
     * nodalTotalMultipliers.get(2).get(countMultiplier)); nextZDevShapeValue =
     * (originalShapeFunction.getElement(contNode) *
     * nodalTotalZDevMultipliers.get(2).get(countMultiplier)) +
     * (puGlobalDerivedShapeFunction.getElement(2, contNode) *
     * nodalTotalMultipliers.get(2).get(countMultiplier));
     * newXDerivedShapeFunction2.add(nextXDevShapeValue);
     * newYDerivedShapeFunction2.add(nextYDevShapeValue);
     * newZDerivedShapeFunction2.add(nextZDevShapeValue); } } } IMatrix d = new
     * IMatrix(problemDimension * problemDimension,
     * newXDerivedShapeFunction0.size()); for (int i = 0; i <
     * newXDerivedShapeFunction0.size(); i++) { if (problemDimension == 1) {
     * d.setElement(0, i, newXDerivedShapeFunction0.get(i)); } else if
     * (problemDimension == 2) { d.setElement(0, i,
     * newXDerivedShapeFunction0.get(i)); d.setElement(1, i,
     * newXDerivedShapeFunction1.get(i)); d.setElement(2, i,
     * newYDerivedShapeFunction0.get(i)); d.setElement(3, i,
     * newYDerivedShapeFunction1.get(i)); } else if (problemDimension == 3) {
     * d.setElement(0, i, newXDerivedShapeFunction0.get(i)); d.setElement(1, i,
     * newXDerivedShapeFunction1.get(i)); d.setElement(2, i,
     * newXDerivedShapeFunction2.get(i)); d.setElement(3, i,
     * newYDerivedShapeFunction0.get(i)); d.setElement(4, i,
     * newYDerivedShapeFunction1.get(i)); d.setElement(5, i,
     * newYDerivedShapeFunction2.get(i)); d.setElement(6, i,
     * newZDerivedShapeFunction0.get(i)); d.setElement(7, i,
     * newZDerivedShapeFunction1.get(i)); d.setElement(8, i,
     * newZDerivedShapeFunction2.get(i)); } } return d;
     */
    
    Element elementSon = e;

    e = (GFemElement) elementSon;

    // Verifing if the element is global local step 3 - if the element is in
    // step 3, now the element is global - to verify if the element is step
    // 3, look if the element has more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);
    IMatrix puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(g, cN);

    if (((GFemElement) elementSon).isStep3()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // find global coordinate in local coordinate from father element
      // --> to get the pu
      double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);
      puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }

    int problemDimension = cN.getNumCol();
    ArrayList<ElementNode> incidence = e.getIncidence();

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

    // calculing PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    ArrayList<Double> newXDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newZDerivedShapeFunction2 = new ArrayList<Double>();
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();

    // loop nodes adding multipliers contribution of each node
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop                                    // in
                                    // nodes
                                    // (cont
                                    // =
                                    // node
                                    // analyzed)

      // 1 - Storing PUx, PUy and PUz related to the derived of the PU
      if (problemDimension == 1) {
        newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
      } else if (problemDimension == 2) {
        newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
        newXDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
        newYDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
        newYDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
      } else if (problemDimension == 3) {
        newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
        newXDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
        newXDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
        newYDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
        newYDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
        newYDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
        newZDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
        newZDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
        newZDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
      }
      //

      // 2 - Getting the types of enrichment associated with the current
      // node
      enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); // taking
                                                    // all
                                                    // types
                                                    // of
                                                    // enrichments
      int numberOfEnrichmentTypes = enrichmentArray.size();
      //

      // 3 - Creating total multipliers that will add the partial
      // multipliers
      ArrayList<ArrayList<Double>> nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalZDevMultipliers = new ArrayList<ArrayList<Double>>();
      //

      // 4 - Looping each node and multipling the partial multipliers
      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {

        // 4.1 - Getting partial multipliers associated with current
        // node
        ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> xDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> yDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> zDevMultipliers = new ArrayList<ArrayList<Double>>();

        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentModeI) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StablePolynomialEnrichment) {
          ((StablePolynomialEnrichment) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode1) {
          ((StableCrackEnrichmentMode1) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentModeII) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode2) {
          ((StableCrackEnrichmentMode2) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof TrigonometricEnrichment) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), e);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), e);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), e);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), e);
        } else if (enrichmentArray.get(contEnrich) instanceof DiscontinuousEnrichment) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof NearTipEnrichment) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        }
        
        
//Karla doutorado
        
        else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D){
          
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          
          
          
        }  else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeI){
          
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          
          
          
        }  else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichment3DModeII){
          
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          
          
          
        }
        
        
        
        
        else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode),
              elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } 
        
        
        
        
        //karla doutorado
        
        
        
        
        
        
        
        
        else {
          // multipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);
          // xDevMultipliers =
          // enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);
          // yDevMultipliers =
          // enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting current node and verifying what is his
          // localEnricher
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            
            // In�cio Karla Novo
            
            if( problemDimension == 3){
              
              (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
              multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
              xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
              yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
              zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
              
            } else{
              
            // Fim Karla Novo
              
              (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
              multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
              xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
              yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            }
            
          } else if (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals("Standard")) {
            // Getting twins from element son (if there are not
            // twins the twin is the own element)
            
            // In�cio Karla novo
            
            if( problemDimension == 3){
              
              ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
              for (int i = 0; i < twinElements.size(); i++) {
                // Looking for the element that will be the local
                // enricher
                if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                  Element elementEnricher = twinElements.get(i);
                  (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
                  multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
                  xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                  yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                  zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                  
                } 
              } 
              
            } else{
            
            // Fim Karla novo 
              
            ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
            for (int i = 0; i < twinElements.size(); i++) {
              // Looking for the element that will be the local
              // enricher
              if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                Element elementEnricher = twinElements.get(i);
                (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
                multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
                xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                }
              }
            } 
          } else if (currentNode.getNodeValues("APPROACH").getStringPointValue(0).equals("Stable")) {
              // Getting twins from element son (if there are not
              // twins the twin is the own element)
              
              // In�cio Karla novo
              
            StableEnrichmentType aux = new StableEnrichmentType(enrichmentArray.get(contEnrich));
            
              if( problemDimension == 3){
                
                ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
                for (int i = 0; i < twinElements.size(); i++) {
                  // Looking for the element that will be the local
                  // enricher
                  if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                    Element elementEnricher = twinElements.get(i);
                    aux.getEnrich().setOriginalShape(originalShape);
                    aux.setOriginalShape(originalShape);
                    
                    
                    multipliers = aux.getEnrichmentMultipliers(nCgC, g,
                        incidence.get(contNode), elementEnricher);
               
                        
                    xDevMultipliers = aux.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                    yDevMultipliers = aux.getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                    zDevMultipliers = aux.getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                    
                  } 
                } 
                
              } else{
              
              // Fim Karla novo 
                
              ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
              for (int i = 0; i < twinElements.size(); i++) {
                // Looking for the element that will be the local
                // enricher
                if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                  Element elementEnricher = twinElements.get(i);
                  aux.setOriginalShape(originalShape);
                  aux.getEnrich().setOriginalShape(originalShape);
                  multipliers = aux.getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
                  xDevMultipliers = aux.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                  yDevMultipliers =aux.getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                  }
                }
              }
            
        }
      }

        // 4.2 - Adding partial multipliers in total multipliers

        if (problemDimension == 1) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempDevX = new ArrayList<Double>();
            for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
              tempX.add(nodalTotalMultipliers.get(0).get(i));
              tempDevX.add(nodalTotalXDevMultipliers.get(0).get(i));
            }
            for (int i = 0; i < xDevMultipliers.get(0).size(); i++) {
              tempX.add(multipliers.get(0).get(i));
              tempDevX.add(xDevMultipliers.get(0).get(i));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalXDevMultipliers.add(0, tempDevX);
          } else {
            nodalTotalMultipliers.add(0, multipliers.get(0));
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
            for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
              tempX.add(nodalTotalMultipliers.get(0).get(i));
              tempY.add(nodalTotalMultipliers.get(1).get(i));
              tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(i));
              tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(i));
              tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(i));
              tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(i));
            }
            for (int i = 0; i < xDevMultipliers.get(0).size(); i++) {
              tempX.add(multipliers.get(0).get(i));
              tempY.add(multipliers.get(1).get(i)); // !
              tempDevX1.add(xDevMultipliers.get(0).get(i));
              tempDevX2.add(xDevMultipliers.get(1).get(i));
              tempDevY1.add(yDevMultipliers.get(0).get(i));
              tempDevY2.add(yDevMultipliers.get(1).get(i));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalMultipliers.add(1, tempY);
            nodalTotalXDevMultipliers.add(0, tempDevX1);
            nodalTotalXDevMultipliers.add(1, tempDevX2);
            nodalTotalYDevMultipliers.add(0, tempDevY1);
            nodalTotalYDevMultipliers.add(1, tempDevY2);
          } else {
            nodalTotalMultipliers.add(0, multipliers.get(0));
            nodalTotalMultipliers.add(1, multipliers.get(1));
            nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
            nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
            nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
            nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
          }
        }
        if (problemDimension == 3) {
          if (nodalTotalMultipliers.size() > 0) {
            ArrayList<Double> tempX = new ArrayList<Double>();
            ArrayList<Double> tempY = new ArrayList<Double>();
            ArrayList<Double> tempZ = new ArrayList<Double>();
            ArrayList<Double> tempDevX1 = new ArrayList<Double>();
            ArrayList<Double> tempDevX2 = new ArrayList<Double>();
            ArrayList<Double> tempDevX3 = new ArrayList<Double>();
            ArrayList<Double> tempDevY1 = new ArrayList<Double>();
            ArrayList<Double> tempDevY2 = new ArrayList<Double>();
            ArrayList<Double> tempDevY3 = new ArrayList<Double>();
            ArrayList<Double> tempDevZ1 = new ArrayList<Double>();
            ArrayList<Double> tempDevZ2 = new ArrayList<Double>();
            ArrayList<Double> tempDevZ3 = new ArrayList<Double>();
            for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
              tempX.add(nodalTotalMultipliers.get(0).get(i));
              tempY.add(nodalTotalMultipliers.get(1).get(i));
              tempZ.add(nodalTotalMultipliers.get(2).get(i));
              tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(i));
              tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(i));
              tempDevX3.add(nodalTotalXDevMultipliers.get(2).get(i));
              tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(i));
              tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(i));
              tempDevY3.add(nodalTotalYDevMultipliers.get(2).get(i));
              tempDevZ1.add(nodalTotalZDevMultipliers.get(0).get(i));
              tempDevZ2.add(nodalTotalZDevMultipliers.get(1).get(i));
              tempDevZ3.add(nodalTotalZDevMultipliers.get(2).get(i));
            }
            for (int i = 0; i < xDevMultipliers.get(0).size(); i++) {
              tempX.add(multipliers.get(0).get(i));
              tempY.add(multipliers.get(1).get(i));
              tempZ.add(multipliers.get(2).get(i));
              tempDevX1.add(xDevMultipliers.get(0).get(i));
              tempDevX2.add(xDevMultipliers.get(1).get(i));
              tempDevX3.add(xDevMultipliers.get(2).get(i));
              tempDevY1.add(yDevMultipliers.get(0).get(i));
              tempDevY2.add(yDevMultipliers.get(1).get(i));
              tempDevY3.add(yDevMultipliers.get(2).get(i));
              tempDevZ1.add(zDevMultipliers.get(0).get(i));
              tempDevZ2.add(zDevMultipliers.get(1).get(i));
              tempDevZ3.add(zDevMultipliers.get(2).get(i));
            }
            nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalZDevMultipliers = new ArrayList<ArrayList<Double>>();
            nodalTotalMultipliers.add(0, tempX);
            nodalTotalMultipliers.add(1, tempY);
            nodalTotalMultipliers.add(2, tempZ);
            nodalTotalXDevMultipliers.add(0, tempDevX1);
            nodalTotalXDevMultipliers.add(1, tempDevX2);
            nodalTotalXDevMultipliers.add(2, tempDevX3);
            nodalTotalYDevMultipliers.add(0, tempDevY1);
            nodalTotalYDevMultipliers.add(1, tempDevY2);
            nodalTotalYDevMultipliers.add(2, tempDevY3);
            nodalTotalZDevMultipliers.add(0, tempDevZ1);
            nodalTotalZDevMultipliers.add(1, tempDevZ2);
            nodalTotalZDevMultipliers.add(2, tempDevZ3);
          } else {
            nodalTotalMultipliers.add(0, multipliers.get(0));
            nodalTotalMultipliers.add(1, multipliers.get(1));
            nodalTotalMultipliers.add(2, multipliers.get(2)); 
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
      }
      //
      //

      // 5 - Multiplica a particao da unidade pelos multiplicadores
      if (problemDimension == 1 && nodalTotalXDevMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
          double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          newXDerivedShapeFunction0.add(nextXDevShapeValue);
        }
      }
      if (problemDimension == 2 && nodalTotalXDevMultipliers.size() > 0 && nodalTotalYDevMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
          // test
          double a = originalShapeFunction.getElement(contNode); // Nu
          double b = nodalTotalXDevMultipliers.get(0).get(countMultiplier); // u,x
          double c = puGlobalDerivedShapeFunction.getElement(0, contNode); // Nu,x
          double d = nodalTotalMultipliers.get(0).get(countMultiplier); // u
          // double nextXDevShapeValue =
          // (originalShapeFunction.getElement(contNode) *
          // nodalTotalXDevMultipliers.get(0).get(countMultiplier)) +
          // (puGlobalDerivedShapeFunction.getElement(0, contNode) *
          // nodalTotalMultipliers.get(0).get(countMultiplier));
          double nextXDevShapeValue = (a * b) + (c * d);

          // test
          a = originalShapeFunction.getElement(contNode); // Nu
          b = nodalTotalYDevMultipliers.get(0).get(countMultiplier); // u,y
          c = puGlobalDerivedShapeFunction.getElement(1, contNode); // Nu,y
          d = nodalTotalMultipliers.get(0).get(countMultiplier); // u
          // double nextYDevShapeValue =
          // (originalShapeFunction.getElement(contNode) *
          // nodalTotalYDevMultipliers.get(0).get(countMultiplier)) +
          // (puGlobalDerivedShapeFunction.getElement(1, contNode) *
          // nodalTotalMultipliers.get(0).get(countMultiplier));
          double nextYDevShapeValue = (a * b) + (c * d);

          newXDerivedShapeFunction0.add(nextXDevShapeValue);
          newYDerivedShapeFunction0.add(nextYDevShapeValue);

          // test
          a = originalShapeFunction.getElement(contNode); // Nv
          b = nodalTotalXDevMultipliers.get(1).get(countMultiplier); // v,x
          c = puGlobalDerivedShapeFunction.getElement(0, contNode); // Nv,x
          d = nodalTotalMultipliers.get(1).get(countMultiplier); // v
          // nextXDevShapeValue =
          // (originalShapeFunction.getElement(contNode) *
          // nodalTotalXDevMultipliers.get(1).get(countMultiplier)) +
          // (puGlobalDerivedShapeFunction.getElement(0, contNode) *
          // nodalTotalMultipliers.get(1).get(countMultiplier));
          nextXDevShapeValue = (a * b) + (c * d);

          // test
          a = originalShapeFunction.getElement(contNode); // Nv
          b = nodalTotalYDevMultipliers.get(1).get(countMultiplier); // v,y
          c = puGlobalDerivedShapeFunction.getElement(1, contNode); // Nv,y
          d = nodalTotalMultipliers.get(1).get(countMultiplier); // v
          // nextYDevShapeValue =
          // (originalShapeFunction.getElement(contNode) *
          // nodalTotalYDevMultipliers.get(1).get(countMultiplier)) +
          // (puGlobalDerivedShapeFunction.getElement(1, contNode) *
          // nodalTotalMultipliers.get(1).get(countMultiplier));
          nextYDevShapeValue = (a * b) + (c * d);

          newXDerivedShapeFunction1.add(nextXDevShapeValue);
          newYDerivedShapeFunction1.add(nextYDevShapeValue);
        }
      }
      if (problemDimension == 3 && nodalTotalXDevMultipliers.size() > 0 && nodalTotalYDevMultipliers.size() > 0 && nodalTotalZDevMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
          
          /*double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
          double nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));*/
          double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          double nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          newXDerivedShapeFunction0.add(nextXDevShapeValue);
          newYDerivedShapeFunction0.add(nextYDevShapeValue);
          newZDerivedShapeFunction0.add(nextZDevShapeValue);
          
          /*nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(1).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(1).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
          nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(1).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));*/
          nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(1).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
          nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(1).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
          nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(1).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
          newXDerivedShapeFunction1.add(nextXDevShapeValue);
          newYDerivedShapeFunction1.add(nextYDevShapeValue);
          newZDerivedShapeFunction1.add(nextZDevShapeValue);
          
          /*nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(2).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
          nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(2).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
          nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(2).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));*/
          nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(2).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
          nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(2).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
          nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(2).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
          newXDerivedShapeFunction2.add(nextXDevShapeValue);
          newYDerivedShapeFunction2.add(nextYDevShapeValue);
          newZDerivedShapeFunction2.add(nextZDevShapeValue);
        }
      }
    }

    IMatrix d = new IMatrix(problemDimension * problemDimension, newXDerivedShapeFunction0.size());

    for (int i = 0; i < newXDerivedShapeFunction0.size(); i++) {
      if (problemDimension == 1) {
        d.setElement(0, i, newXDerivedShapeFunction0.get(i));
      } else if (problemDimension == 2) {
        d.setElement(0, i, newXDerivedShapeFunction0.get(i));
        d.setElement(1, i, newXDerivedShapeFunction1.get(i));
        d.setElement(2, i, newYDerivedShapeFunction0.get(i));
        d.setElement(3, i, newYDerivedShapeFunction1.get(i));
      } else if (problemDimension == 3) {
        d.setElement(0, i, newXDerivedShapeFunction0.get(i));
        d.setElement(1, i, newXDerivedShapeFunction1.get(i));
        d.setElement(2, i, newXDerivedShapeFunction2.get(i));
        d.setElement(3, i, newYDerivedShapeFunction0.get(i));
        d.setElement(4, i, newYDerivedShapeFunction1.get(i));
        d.setElement(5, i, newYDerivedShapeFunction2.get(i));
        d.setElement(6, i, newZDerivedShapeFunction0.get(i));
        d.setElement(7, i, newZDerivedShapeFunction1.get(i));
        d.setElement(8, i, newZDerivedShapeFunction2.get(i));
      }
    }
    return d;
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evalueted in provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    return this.originalShape.getDerivedShapeFunction(g, cN);
  }

  /**
   * Return the IMatrix containing nodal coordinates of this shape in natural
   * system.
   * 
   * @return The IMatrix with nodal coordinates of this shape in natural system.
   */
  public IMatrix getNaturalNodalCoords() {
    return originalShape.getNaturalNodalCoords();
  }

  /**
   * Returns the type of this PU shape function.
   * 
   * @return The type of this PU shape function.
   */
  public String getType() {
    return "originalShape.getType()";
  }

  /**
   * Returns the number of points in one direction to exact integration of PU
   * shape function times itself (element with same iO in all coodinates is
   * necessary).
   * 
   * @param element The current element.
   * @return The number of points to exact integration
   */
  public int getIntegrationOrder(Element element) {
    int[] io = ((ParametricElement) element).getIntegrationOrder();
    return io[0];
  }

  /**
   * Returns the number of points in one direction to exact integration of PU
   * shape function times itself.
   * 
   * @return The number of points to exact integration
   */
  public int getIntegrationOrder() {
    return originalShape.getIntegrationOrder();
  }

  /**
   * Returns the integration order to exact integration of the derived of PU
   * shape function times itself.
   * 
   * @return An array of 3 positions with the integration orders.
   */
  public int[] getDerivedIntegrationOrder() {
    return originalShape.getDerivedIntegrationOrder();
  }

  /**
   * Returns the number of nodes of PU shape.
   * 
   * @return The number of nodes of PU shape.
   */
  public int getNumberOfNodes() {
    return originalShape.getNumberOfNodes();
  }

  /**
   * Sets the PU shape (for GFem model).
   * 
   * @param originalShape The PU shape to be set.
   */
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
  }

  @Override
  public Shape getAreaShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Element getElement() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Shape getLineShape() {
    return this.originalShape.getLineShape();
  }

  @Override
  public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
    return this.originalShape.getLines(incidence);
  }

  @Override
  public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cn) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Shape getVolumeShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(Element a) {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * Returns the original shape (PU shape from original FEM shape).
   * 
   * @return The OriginalShape (PU shape from original FEM shape).
   */
  public Shape getOriginalShape() {
    return this.originalShape;
  }

}