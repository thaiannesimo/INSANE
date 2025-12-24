package br.ufmg.dees.insane.model.gfemmodel.shape;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3DforCohesiveCracks;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3DforCohesiveCracks4;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NearTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichmentForTetrahedron3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.ShiftedHeaviside3D;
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
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

public class EnrichedShape3D extends EnrichedShape implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) with blending elements treatment.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @return GFEM shape function with blending elements treatment
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunction(double[] g, Element e) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
      if (enrichmentArray.size() >= 2) {
        enrichmentArray.get(0);
        enrichmentArray.get(1);
      }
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
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentMode1) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StablePolynomialEnrichment) {
          ((StablePolynomialEnrichment) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode1) {
          ((StableCrackEnrichmentMode1) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentMode2) {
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
        } else if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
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
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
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
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) with blending elements treatment.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return GFEM shape function with blending elements treatment
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunction(double[] g, Element e, Integer pointIsAbove) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the IMatrix containing the values of shape function derived and evaluated in provided points (considering
   * enrichment).
   * @param e Element.
   * @param g The array containing the natural coordinates in which the shape function will be evaluated. The IMatrix
   *          containing the values of shape function derived in and evaluated in provided points (considering
   *          enrichment).
   * @return IMatrix.
   */
  @SuppressWarnings("unchecked")
  public IMatrix getDerivedShapeFunction(double[] g, Element e) {
    
    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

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
    IVector branchShapeFunction = null;
    IVector blendBranchShapeFunction = null;

    if (((GFemElement) elementSon).isStep3()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // find global coordinate in local coordinate from father element
      // --> to get the pu
      double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);
      puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }
    
    int problemDimension = cN.getNumCol();
    
    if (((GFemElement) elementSon).getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      if (e.getElementValues("mBranchEnrichedVertexIds") != null) {
        Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) e.getElementValues("mBranchEnrichedVertexIds");
        if (!mBranchEnrichedVertexIds.isEmpty()) {
          branchShapeFunction = this.getShapeFunctionForBranchEnrichment3D(nCgC, e);
        } 
      }
      if (treatBlendingElements) {
        if (e.getElementValues("mBlendBranchEnrichedVertexIds") != null) {
          Vector<Integer> mBlendBranchEnrichedVertexIds = (Vector<Integer>) e.getElementValues("mBlendBranchEnrichedVertexIds");
          if (!mBlendBranchEnrichedVertexIds.isEmpty()) {
            blendBranchShapeFunction = this.getShapeFunctionForBranchEnrichment3D(nCgC, e);
          } 
        }
      }
    }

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

    // calculing PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(3, puLocalDerivedShapeFunction.getNumCol());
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
    
    ArrayList<ArrayList<Double>> nodalTotalMultipliers = null;
    ArrayList<ArrayList<Double>> nodalTotalXDevMultipliers = null;
    ArrayList<ArrayList<Double>> nodalTotalYDevMultipliers = null;
    ArrayList<ArrayList<Double>> nodalTotalZDevMultipliers = null;

    // loop nodes adding multipliers contribution of each node
    Vector<Integer> signIdsVector = null;
    List<Integer> signIdsList = new ArrayList<Integer>();
    if (e.elementValuesContainsKey("mSignEnrichedVertexIds")) {
      signIdsVector = ((Vector<Integer>) e.getElementValues("mSignEnrichedVertexIds"));
      signIdsList.addAll(signIdsVector);
    }
    Vector<Integer> branchIdsVector = null;
    List<Integer> branchIdsList = new ArrayList<Integer>();
    if (e.elementValuesContainsKey("mBranchEnrichedVertexIds")) {
      branchIdsVector = ((Vector<Integer>) e.getElementValues("mBranchEnrichedVertexIds"));
      branchIdsList.addAll(branchIdsVector);
    }
    Vector<Integer> blendBranchIdsVector = null;
    List<Integer> blendBranchIdsList = new ArrayList<Integer>();
    if (treatBlendingElements) {
      blendBranchIdsVector = ((Vector<Integer>) e.getElementValues("mBlendBranchEnrichedVertexIds"));
      blendBranchIdsList.addAll(blendBranchIdsVector);
    }
    
    ArrayList<ElementNode> incidence = e.getIncidence();
    Vector<Integer> numberOfNodes = new Vector<Integer>();
    int nNodes = incidence.size();
    for (int contNode = 0; contNode < nNodes; contNode++) {
      numberOfNodes.add(contNode);
    }
    ListIterator<Integer> nodesIds = numberOfNodes.listIterator();
    while (nodesIds.hasNext()) {
      int contNode = nodesIds.next();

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


      // 2 - Getting the types of enrichment associated with the current node
      enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); // taking all types of enrichments
      
      // 3 - Creating total multipliers that will add the partial multipliers
      nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
      nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
      nodalTotalZDevMultipliers = new ArrayList<ArrayList<Double>>();
 
      // 4 - Looping each node and multiplying the partial multipliers
      int numberOfEnrichmentTypes = enrichmentArray.size();
      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {

        // 4.1 - Getting partial multipliers associated with current node
        ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> xDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> yDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> zDevMultipliers = new ArrayList<ArrayList<Double>>();

        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentMode1) {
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
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentMode2) {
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
        } else if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            multipliers = ((ShiftedHeaviside3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC, incidence.get(contNode), elementSon, contNode);
          } else {
            multipliers = ((ShiftedHeaviside3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          }
          xDevMultipliers = ((ShiftedHeaviside3D) enrichmentArray.get(contEnrich)).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          yDevMultipliers = ((ShiftedHeaviside3D) enrichmentArray.get(contEnrich)).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          zDevMultipliers = ((ShiftedHeaviside3D) enrichmentArray.get(contEnrich)).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            multipliers = ((SignEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC, incidence.get(contNode), elementSon, contNode);
          } else {
            multipliers = ((SignEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          }
          xDevMultipliers = ((SignEnrichment3D) enrichmentArray.get(contEnrich)).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          yDevMultipliers = ((SignEnrichment3D) enrichmentArray.get(contEnrich)).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          zDevMultipliers = ((SignEnrichment3D) enrichmentArray.get(contEnrich)).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          BranchEnrichment3D enr = (BranchEnrichment3D)enrichmentArray.get(contEnrich);
          if (treatBlendingElements) {
            multipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            xDevMultipliers = enr.getXDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enr.getYDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            zDevMultipliers = enr.getZDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
          } else {
            multipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
            xDevMultipliers = enr.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enr.getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            zDevMultipliers = enr.getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          BranchEnrichment3DforCohesiveCracks4 enr = (BranchEnrichment3DforCohesiveCracks4)enrichmentArray.get(contEnrich);
          if (treatBlendingElements) {
            multipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            xDevMultipliers = enr.getXDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enr.getYDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            zDevMultipliers = enr.getZDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
          } else {
            multipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
            xDevMultipliers = enr.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enr.getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            zDevMultipliers = enr.getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          BranchEnrichment3DforCohesiveCracks enr = (BranchEnrichment3DforCohesiveCracks)enrichmentArray.get(contEnrich);
          if (treatBlendingElements) {
            multipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            xDevMultipliers = enr.getXDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enr.getYDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
            zDevMultipliers = enr.getZDerivedEnrichmentMultipliersBlended(nCgC, g, incidence.get(contNode), elementSon);
          } else {
            multipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
            xDevMultipliers = enr.getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enr.getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            zDevMultipliers = enr.getZDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode),
          // elementSon);
          // xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);
          // yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting current node and verifying what is his localEnricher
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
            yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
            // Getting twins from element son (if there are not twins the twin is the own element)
            ArrayList<Element> twinElements = (ArrayList<Element>) elementSon.getElementValues("LOCAL_TWINS");
            for (int i = 0; i < twinElements.size(); i++) {
              // Looking for the element that will be the local enricher
              if (localEnricher.equals(twinElements.get(i).getElementValues("LOCAL_NAME"))) {
                Element elementEnricher = twinElements.get(i);
                (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
                multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementEnricher);
                xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
                yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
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
        
        // loop nodes adding multipliers contribution of each node
        // 5 - Multiplies the PU by multipliers
        if (problemDimension == 1 && nodalTotalXDevMultipliers.size() > 0) {
          for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
            double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier))
                + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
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
            // double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) *
            // nodalTotalXDevMultipliers.get(0).get(countMultiplier)) + (puGlobalDerivedShapeFunction.getElement(0,
            // contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
            double nextXDevShapeValue = (a * b) + (c * d);
            newXDerivedShapeFunction0.add(nextXDevShapeValue);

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

          if (signIdsList.contains(contNode)) {
            for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
              double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              double nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction0.add(nextXDevShapeValue);
              newYDerivedShapeFunction0.add(nextYDevShapeValue);
              newZDerivedShapeFunction0.add(nextZDevShapeValue);
              nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction1.add(nextXDevShapeValue);
              newYDerivedShapeFunction1.add(nextYDevShapeValue);
              newZDerivedShapeFunction1.add(nextZDevShapeValue);
              nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction2.add(nextXDevShapeValue);
              newYDerivedShapeFunction2.add(nextYDevShapeValue);
              newZDerivedShapeFunction2.add(nextZDevShapeValue);
            }
          } else if (branchIdsList.contains(contNode)) {
            for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
              double nextXDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              double nextYDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              double nextZDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction0.add(nextXDevShapeValue);
              newYDerivedShapeFunction0.add(nextYDevShapeValue);
              newZDerivedShapeFunction0.add(nextZDevShapeValue);
              nextXDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction1.add(nextXDevShapeValue);
              newYDerivedShapeFunction1.add(nextYDevShapeValue);
              newZDerivedShapeFunction1.add(nextZDevShapeValue);
              nextXDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (branchShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction2.add(nextXDevShapeValue);
              newYDerivedShapeFunction2.add(nextYDevShapeValue);
              newZDerivedShapeFunction2.add(nextZDevShapeValue);
            }
          } else if (blendBranchIdsList.contains(contNode)) {
            for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
              double nextXDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              double nextYDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              double nextZDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction0.add(nextXDevShapeValue);
              newYDerivedShapeFunction0.add(nextYDevShapeValue);
              newZDerivedShapeFunction0.add(nextZDevShapeValue);
              nextXDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction1.add(nextXDevShapeValue);
              newYDerivedShapeFunction1.add(nextYDevShapeValue);
              newZDerivedShapeFunction1.add(nextZDevShapeValue);
              nextXDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (blendBranchShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction2.add(nextXDevShapeValue);
              newYDerivedShapeFunction2.add(nextYDevShapeValue);
              newZDerivedShapeFunction2.add(nextZDevShapeValue);
            }
          } else {
            for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
              double nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              double nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              double nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(0).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction0.add(nextXDevShapeValue);
              newYDerivedShapeFunction0.add(nextYDevShapeValue);
              newZDerivedShapeFunction0.add(nextZDevShapeValue);
              nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(1).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction1.add(nextXDevShapeValue);
              newYDerivedShapeFunction1.add(nextYDevShapeValue);
              newZDerivedShapeFunction1.add(nextZDevShapeValue);
              nextXDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalXDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(0, contNode) * nodalTotalMultipliers.get(0).get(countMultiplier));
              nextYDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalYDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(1, contNode) * nodalTotalMultipliers.get(1).get(countMultiplier));
              nextZDevShapeValue = (originalShapeFunction.getElement(contNode) * nodalTotalZDevMultipliers.get(2).get(countMultiplier))
                  + (puGlobalDerivedShapeFunction.getElement(2, contNode) * nodalTotalMultipliers.get(2).get(countMultiplier));
              newXDerivedShapeFunction2.add(nextXDevShapeValue);
              newYDerivedShapeFunction2.add(nextYDevShapeValue);
              newZDerivedShapeFunction2.add(nextZDevShapeValue);
            }
          } 
        }
      }  
    }
    
    IMatrix d = new IMatrix(3 * 3, newXDerivedShapeFunction0.size());

    for (int i = 0; i < newXDerivedShapeFunction0.size(); i++) {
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
    return d;
  }
  
  @SuppressWarnings("unchecked")
  private IVector getShapeFunctionForBranchEnrichment3D(IVector gIp, Element e) {

    IMatrix xGlobalIp = new IMatrix(gIp.getSize(), 1);
    for (int i = 0; i < gIp.getSize(); i++) {
      xGlobalIp.setElement(i, 0, gIp.getElement(i));
    }
    Vector<Double> currentShapeFunctionGlobaliP = new Vector<Double>();
    Vector<IMatrix> mPoints = (Vector<IMatrix>)e.getElementValues("mPoints");
    IMatrix mGlobalToLocal = (IMatrix)e.getElementValues("mGlobalToLocal");
    SurfaceDiscontinuityByGfem discontinuity = (SurfaceDiscontinuityByGfem)e.getElementValues("mSurfaceDiscontinuity");
    discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGlobaliP, mPoints, mGlobalToLocal);
    IVector result = new IVector(currentShapeFunctionGlobaliP.size());
    for (int i = 0; i < currentShapeFunctionGlobaliP.size(); i++) {
      result.addElement(i, currentShapeFunctionGlobaliP.get(i));
    }
    return result;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for a provided point located on surface discontinuity.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @param phi the angle, in local system of the surface discontinuity tip, measured from the provided point to the surface discontinuity tip.
   * @return GFEM shape function
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunctionForDisplacedMesh(double[] g, Element e, Integer pointIsAbove, double r, double phi) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }
    
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    double phiCCWAboveFactor = sD.getPhiCCWAboveFactor();

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            /*nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);*/
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForDisplacedMesh(nCgC,
                incidence.get(contNode), elementSon, r, phi);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            /*nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);*/
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r, phiCCWAboveFactor);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForDisplacedMesh(nCgC,
                incidence.get(contNode), elementSon, r, phi);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            /*nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);*/
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForDisplacedMesh(nCgC,
                incidence.get(contNode), elementSon, r, phi);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for a provided point located on cohesive surface discontinuity.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return GFEM shape function
   **/
  /*@SuppressWarnings("unchecked")
  public IMatrix getShapeFunctionOnCohesiveSurfaceDiscontinuity(double[] g, Element e, double r) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
        newShapeFunctionX.add(0.0);
      }
      if (problemDimension == 2) {
        newShapeFunctionX.add(0.0);
        newShapeFunctionY.add(0.0);
      }
      if (problemDimension == 3) {
        newShapeFunctionX.add(0.0);
        newShapeFunctionY.add(0.0);
        newShapeFunctionZ.add(0.0);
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
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentMode1) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StablePolynomialEnrichment) {
          ((StablePolynomialEnrichment) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof StableCrackEnrichmentMode1) {
          ((StableCrackEnrichmentMode1) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof CrackEnrichmentMode2) {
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
        } else if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } 
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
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
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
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
  } */
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for a provided point located on cohesive surface discontinuity tip.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return GFEM shape function
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunctionOnCohesiveSurfaceDiscontinuity(double[] g, Element e, double r, double phiCCWAboveFactor) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
      if (problemDimension == 3) {
        newShapeFunctionX.add(0.0);
        newShapeFunctionY.add(0.0);
        newShapeFunctionZ.add(0.0);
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForCohesiveCrack(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            /*nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);*/
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityTip(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            /*nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);*/
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityTip(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r, phiCCWAboveFactor);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            /*nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);*/
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTip(nCgC,
                incidence.get(contNode), elementSon, r);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          nodalParcialMultipliers = null;
          EnrichmentType originalEnrich = ((StableEnrichmentType) enrichmentArray.get(contEnrich)).getEnrich();
          if (originalEnrich instanceof ShiftedHeaviside3D) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)originalEnrich).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode); 
          } else if (originalEnrich instanceof SignEnrichment3D) {
            nodalParcialMultipliers = ((SignEnrichment3D)originalEnrich).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, contNode); 
          } else if (originalEnrich instanceof BranchEnrichment3D) {
            nodalParcialMultipliers = ((BranchEnrichment3D) originalEnrich).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          } else if (originalEnrich instanceof BranchEnrichment3DforCohesiveCracks4) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) originalEnrich).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r, phiCCWAboveFactor);
          } else if (originalEnrich instanceof BranchEnrichment3DforCohesiveCracks) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) originalEnrich).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          }
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());
    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for a provided point located on/above cohesive surface discontinuity tip.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return GFEM shape function
   **/
  public IMatrix getShapeFunctionOnSurfaceDiscontinuityTipAbove(double[] g, Element e, double r) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // transform global coordinate in local coordinate from father element --> to get the partition of unity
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityAbove(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityAbove(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(nCgC,
                incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipAbove(nCgC,
                incidence.get(contNode), elementSon);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for a provided point located on/below cohesive surface discontinuity tip.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param r the radius, in local system of the crack tip, measured from the provided point to the crack tip.
   * @return GFEM shape function
   **/
  public IMatrix getShapeFunctionOnSurfaceDiscontinuityTipBelow(double[] g, Element e, double r) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // transform global coordinate in local coordinate from father element --> to get the partition of unity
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(nCgC,
                incidence.get(contNode), elementSon, contNode);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityBelow(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityBelow(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(nCgC,
                incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTipBelow(nCgC,
                incidence.get(contNode), elementSon);
          } 
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for points located on surface discontinuity
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return GFEM shape function with blending elements treatment
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunctionOnSurfaceDiscontinuity(double[] g, Element e, Integer pointIsAbove, double r) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }
    
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    double phiCCWAboveFactor = sD.getPhiCCWAboveFactor();

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r, phiCCWAboveFactor);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for points located on surface discontinuity. 
   * This method is used only for integration over a cohesive crack surface.
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return GFEM shape function with blending elements treatment
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunctionOnSurfaceDiscontinuityForCohesiveCrack(double[] g, Element e, Integer pointIsAbove) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
      if (problemDimension == 3) {
        newShapeFunctionX.add(0.0);
        newShapeFunctionY.add(0.0);
        newShapeFunctionZ.add(0.0);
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForCohesiveCrack(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForCohesiveCrack(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForCohesiveCrack(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityForCohesiveCrack(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuityForCohesiveCrack(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityForCohesiveCrack(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl) for points located on surface discontinuity
   * @param g natural coordinate --> gauss point where will be calculated discrete values
   * @param e element
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity
   * @return GFEM shape function with blending elements treatment
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunctionOnSurfaceDiscontinuityForDisplacementJump(double[] g, Element e, Integer pointIsAbove, double r) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }
    
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    double phiCCWAboveFactor = sD.getPhiCCWAboveFactor();

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
      if (problemDimension == 3) {
        newShapeFunctionX.add(0.0);
        newShapeFunctionY.add(0.0);
        newShapeFunctionZ.add(0.0);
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersForCohesiveCrack(nCgC,
              incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliersShifted(nCgC,
            incidence.get(contNode), elementSon, contNode, pointIsAbove);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode, pointIsAbove);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, r, phiCCWAboveFactor);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersBlended(nCgC, g,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getEnrichmentMultipliersOnCohesiveSurfaceDiscontinuity(nCgC,
                incidence.get(contNode), elementSon, pointIsAbove);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          ((StableEnrichmentType) enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g,
              incidence.get(contNode), elementSon);
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  public IMatrix getStandardShapeFunctionForCohesiveCrack(double[] g, Element e) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
      if (problemDimension == 3) {
        //newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
        newShapeFunctionX.add(0.0);
        //newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
        newShapeFunctionY.add(0.0);
        //newShapeFunctionZ.add(originalShapeFunction.getElement(contNode));
        newShapeFunctionZ.add(0.0);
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
              incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC, 
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          nodalParcialMultipliers = null;
          EnrichmentType originalEnrich = ((StableEnrichmentType) enrichmentArray.get(contEnrich)).getEnrich();
          if (originalEnrich instanceof ShiftedHeaviside3D) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode); 
          } else if (originalEnrich instanceof SignEnrichment3D) {
            nodalParcialMultipliers = ((SignEnrichment3D) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode); 
          } else if (originalEnrich instanceof BranchEnrichment3D) {
            nodalParcialMultipliers = ((BranchEnrichment3D) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          } else if (originalEnrich instanceof BranchEnrichment3DforCohesiveCracks4) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          } else if (originalEnrich instanceof BranchEnrichment3DforCohesiveCracks) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(0, i, newShapeFunctionX.get(i));
        n.setElement(1, i, newShapeFunctionY.get(i));
        n.setElement(2, i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
  public IVector getStandardShapeFunctionAsVector(double[] g, Element e) {

    Element elementSon = e;
    boolean treatBlendingElements = false;
    if (e.elementValuesContainsKey("mTreatBlendingElements")) {
      treatBlendingElements = (boolean) e.getElementValues("mTreatBlendingElements");
    }

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3()) {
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
        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichmentForTetrahedron3D) {
          nodalParcialMultipliers = ((PolynomialEnrichmentForTetrahedron3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
              incidence.get(contNode), elementSon);
        } else if (enrichmentArray.get(contEnrich) instanceof ShiftedHeaviside3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((ShiftedHeaviside3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon, contNode);
          } else {
            nodalParcialMultipliers = ((SignEnrichment3D)enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode);
          }  
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3D) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks4) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC, 
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3DforCohesiveCracks) {
          if (treatBlendingElements) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
            incidence.get(contNode), elementSon);
          } else {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) enrichmentArray.get(contEnrich)).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else if (enrichmentArray.get(contEnrich) instanceof StableEnrichmentType) {
          nodalParcialMultipliers = null;
          EnrichmentType originalEnrich = ((StableEnrichmentType) enrichmentArray.get(contEnrich)).getEnrich();
          if (originalEnrich instanceof ShiftedHeaviside3D) {
            nodalParcialMultipliers = ((ShiftedHeaviside3D) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode); 
          } else if (originalEnrich instanceof SignEnrichment3D) {
            nodalParcialMultipliers = ((SignEnrichment3D) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon, contNode); 
          } else if (originalEnrich instanceof BranchEnrichment3D) {
            nodalParcialMultipliers = ((BranchEnrichment3D) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          } else if (originalEnrich instanceof BranchEnrichment3DforCohesiveCracks4) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks4) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          } else if (originalEnrich instanceof BranchEnrichment3DforCohesiveCracks) {
            nodalParcialMultipliers = ((BranchEnrichment3DforCohesiveCracks) originalEnrich).getStandardEnrichmentMultipliers(nCgC,
                incidence.get(contNode), elementSon);
          }
        } else {
          // nodalParcialMultipliers =
          // enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
          // incidence.get(contNode), elementSon);

          // Getting the local enricher from current node
          ElementNode currentNode = incidence.get(contNode);
          String localEnricher = currentNode.getNodeValues("LOCAL_ENRICHER").getStringPointValue(0);

          if (localEnricher.equalsIgnoreCase("0")) {
            (enrichmentArray.get(contEnrich)).setOriginalShape(originalShape);
            nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, g, incidence.get(contNode), elementSon);
          } else {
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
          }
        }

        // 4.2 - Adding local multipliers in total multipliers
        if (problemDimension == 3) {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
          nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
        }
        //
        // 5 - Multiplying PU by multipliers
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
      //
    }

    // Changing from ArrayList to IMatrix
    IVector n = new IVector(newShapeFunctionX.size());

    if (problemDimension == 3) {
      for (int i = 0; i < newShapeFunctionX.size(); i++) {
        n.setElement(i, newShapeFunctionX.get(i));
        n.setElement(i, newShapeFunctionY.get(i));
        n.setElement(i, newShapeFunctionZ.get(i));
      }
    }

    return n;
  }
  
}
