package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a stable enrichment function (namely, a SGFEM
 * enrichment), as proposed by Babuška and Banerjee (2012).
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since August 2017
 * @see BABUŠKA, I.; BANERJEE, U.Stable Generalized Finite Element Method
 *      (SGFEM). Computer Methods in Applied Mechanics and Engineering, 2012;
 *      201-204:91-111. doi:10.1016/j.cma.2011.09.012.
 * @see GUPTA; V.; DUARTE, C. A.; BABUŠKA, I.; BANERJEE, U. A stable and
 *      optimally convergent generalized FEM (SGFEM) for linear elastic fracture
 *      mechanics. Computer Methods in Applied Mechanics and Engineering 266, p.
 *      23-39, 2013.
 * @version August 2019
 */

public class StableEnrichmentType extends EnrichmentType {

  private Shape originalShape;
  private String label;
  private EnrichmentType enrich;
  private double k = 1.0;
  
  /** The local model - GFEMgl analysis. */
  private Model localModel;

  public StableEnrichmentType() {

  }

  public StableEnrichmentType(EnrichmentType enrich) {
    this.enrich = enrich;
    this.label = this.enrich.getLabel();
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element element) {

    ArrayList<ArrayList<Double>> originalMultipliers = this.enrich.getEnrichmentMultipliers(naturalCoordsInGlobalCoords,
        currentNode, element);

    // GMF
    GFemElement elementSon = (GFemElement) element;
    GFemElement globalElement = new GFemElement();

    if (((GFemElement) elementSon).isStep3()) {
      globalElement = ((GFemElement) elementSon.getElementValues(GFemElement.GLOBAL_ELEMENT));
      element = globalElement;

    }

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);

    // GMF
    if (((GFemElement) elementSon).isStep3()) {

      IVector nCgC = naturalCoordsInGlobalCoords;
      double[] natCoordInGlobalElement = element.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);
    }
    
    ArrayList<ElementNode> incidence = element.getIncidence();
    int problemDimension = cN.getNumCol();

    // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

    ArrayList<Double> originalMultipliersAuxX = new ArrayList<Double>();
    ArrayList<Double> originalMultipliersAuxY = new ArrayList<Double>();
    ArrayList<Double> originalMultipliersAuxZ = new ArrayList<Double>();

    if (problemDimension == 1) {
      originalMultipliersAuxX = originalMultipliers.get(0);
    }
    if (problemDimension == 2) {
      originalMultipliersAuxX = originalMultipliers.get(0);
      originalMultipliersAuxY = originalMultipliers.get(1);
    }
    if (problemDimension == 3) {
      originalMultipliersAuxX = originalMultipliers.get(0);
      originalMultipliersAuxY = originalMultipliers.get(1);
      originalMultipliersAuxZ = originalMultipliers.get(2);
    }

    // Piecewise linear/bi-linear FE interpolant

    // FE Interpolant ArrayLists

    ArrayList<Double> shapeIX = new ArrayList<Double>();
    ArrayList<Double> shapeIY = new ArrayList<Double>();
    ArrayList<Double> shapeIZ = new ArrayList<Double>();

    for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
      shapeIX.add(0.0);
    }
    for (int i = 0; i < originalMultipliersAuxY.size(); i++) {
      shapeIY.add(0.0);
    }
    for (int i = 0; i < originalMultipliersAuxZ.size(); i++) {
      shapeIZ.add(0.0);
    }

    int numberOfNodes = incidence.size();

    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of
                                                                    // the local element

      ElementNode currentNodeNew = incidence.get(contNode);
      
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());
      
      ArrayList<ArrayList<Double>> multipliersNew = null;
      
      // GMF
      if (this.enrich instanceof GlobalLocalEnrichment) {
      
        Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);
      
      } else {
      
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, element);
      
      }
      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>
      
      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();
      
      if (problemDimension == 1) {
        multipliersNewAuxX = multipliersNew.get(0);
      }
      if (problemDimension == 2) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
      }
      if (problemDimension == 3) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
        multipliersNewAuxZ = multipliersNew.get(2);
      }
      
      if (problemDimension == 1) {
        for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxX.get(i);
          shapeIX.set(i, newValue + shapeIX.get(i));
        }
      }
      if (problemDimension == 2) {
        for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxX.get(i);
          shapeIX.set(i, newValue + shapeIX.get(i));
        }
        for (int i = 0; i < originalMultipliersAuxY.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxY.get(i);
          shapeIY.set(i, newValue + shapeIY.get(i));
        }
      }
      if (problemDimension == 3) {
        for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxX.get(i);
          shapeIX.set(i, newValue + shapeIX.get(i));
        }
        for (int i = 0; i < originalMultipliersAuxY.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxY.get(i);
          shapeIY.set(i, newValue + shapeIY.get(i));
        }
        for (int i = 0; i < originalMultipliersAuxZ.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxZ.get(i);
          shapeIZ.set(i, newValue + shapeIZ.get(i));
        }
      }
    }

    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    
    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
    
    // Calculating the modified enrichment for SGFEM
    
    if (problemDimension == 1) {
      for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
        stableMultiplyFuncX.add(originalMultipliersAuxX.get(i) - shapeIX.get(i));
      }
      multipliers.add(stableMultiplyFuncX);
    }
    if (problemDimension == 2) {
      for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
        stableMultiplyFuncX.add(originalMultipliersAuxX.get(i) - shapeIX.get(i));
      }
      multipliers.add(stableMultiplyFuncX);
      for (int i = 0; i < originalMultipliersAuxY.size(); i++) {
        stableMultiplyFuncY.add(originalMultipliersAuxY.get(i) - shapeIY.get(i));
      }
      multipliers.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      for (int i = 0; i < originalMultipliersAuxX.size(); i++) {
        stableMultiplyFuncX.add(originalMultipliersAuxX.get(i) - shapeIX.get(i));
      }
      multipliers.add(stableMultiplyFuncX);
      for (int i = 0; i < originalMultipliersAuxY.size(); i++) {
        stableMultiplyFuncY.add(originalMultipliersAuxY.get(i) - shapeIY.get(i));
      }
      multipliers.add(stableMultiplyFuncY);
      for (int i = 0; i < originalMultipliersAuxZ.size(); i++) {
        stableMultiplyFuncZ.add(originalMultipliersAuxZ.get(i) - shapeIZ.get(i));
      }
      multipliers.add(stableMultiplyFuncZ);
    }
    
    return multipliers;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element element) {

    ArrayList<ArrayList<Double>> originalXDerived = this.enrich
        .getXDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, element);

    // GMF
    GFemElement elementSon = (GFemElement) element;
    GFemElement globalElement = new GFemElement();

    if (((GFemElement) elementSon).isStep3()) {
      globalElement = ((GFemElement) elementSon.getElementValues(GFemElement.GLOBAL_ELEMENT));
      element = globalElement;
    }

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    // GMF
    if (((GFemElement) elementSon).isStep3()) {
      IVector nCgC = naturalCoordsInGlobalCoords;
      double[] natCoordInGlobalElement = element
          .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }

    ArrayList<ElementNode> incidence = element.getIncidence();
    int problemDimension = cN.getNumCol();

    // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

    ArrayList<Double> originalXDerived1 = new ArrayList<Double>();
    ArrayList<Double> originalXDerived2 = new ArrayList<Double>();
    ArrayList<Double> originalXDerived3 = new ArrayList<Double>();

    if (problemDimension == 1) {
      originalXDerived1 = originalXDerived.get(0);
    }
    if (problemDimension == 2) {
      originalXDerived1 = originalXDerived.get(0);
      originalXDerived2 = originalXDerived.get(1);
    }
    if (problemDimension == 3) {
      originalXDerived1 = originalXDerived.get(0);
      originalXDerived2 = originalXDerived.get(1);
      originalXDerived3 = originalXDerived.get(2);
    }

    // Calculating PU gradient
    // Calculating jacobian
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
        j1.setScale(1.0 / jacobian.determinantLu());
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
        j1.setScale((1.0 / (jacobian.determinantLu())));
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

    ArrayList<Double> xDerivedShape1 = new ArrayList<Double>();
    ArrayList<Double> xDerivedShape2 = new ArrayList<Double>();
    ArrayList<Double> xDerivedShape3 = new ArrayList<Double>();

    for (int i = 0; i < originalXDerived1.size(); i++) {
      xDerivedShape1.add(0.0);
    }
    for (int i = 0; i < originalXDerived2.size(); i++) {
      xDerivedShape2.add(0.0);
    }
    for (int i = 0; i < originalXDerived3.size(); i++) {
//      xDerivedShape3.add(0.0);
    }

    // Gradient of the piecewise linear/bi-linear FE interpolant

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element

      // Calculating the enrichment function in the node coords

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());

      ArrayList<ArrayList<Double>> multipliersNew = null;

      // GMF
      if (this.enrich instanceof GlobalLocalEnrichment) {

        Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {

        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, element);
      }

      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();

      if (problemDimension == 1) {
        multipliersNewAuxX = multipliersNew.get(0);
      }
      if (problemDimension == 2) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
      }
      if (problemDimension == 3) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
        multipliersNewAuxZ = multipliersNew.get(2);
      }
      // Interpolant gradient
      if (problemDimension == 1) {
        for (int i = 0; i < originalXDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNewAuxX.get(i);
          xDerivedShape1.set(i, newValue + xDerivedShape1.get(i));
        }
      }
      if (problemDimension == 2) {
        for (int i = 0; i < originalXDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNewAuxX.get(i);
          xDerivedShape1.set(i, newValue + xDerivedShape1.get(i));
        }
        for (int i = 0; i < originalXDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNewAuxY.get(i);
          xDerivedShape2.set(i, newValue + xDerivedShape2.get(i));
        }
      }
      if (problemDimension == 3) {
        for (int i = 0; i < originalXDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNewAuxX.get(i);
          xDerivedShape1.set(i, newValue + xDerivedShape1.get(i));
        }
        for (int i = 0; i < originalXDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNewAuxY.get(i);
          xDerivedShape2.set(i, newValue + xDerivedShape2.get(i));
        }
        for (int i = 0; i < originalXDerived3.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * multipliersNewAuxZ.get(i);
          xDerivedShape3.set(i, newValue + xDerivedShape3.get(i));
        }
      }

    }

    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();

    // Calculating the gradient of modified enrichment for SGFEM

    if (problemDimension == 1) {
      for (int i = 0; i < originalXDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalXDerived1.get(i) - xDerivedShape1.get(i));
      }
      xDerivedMult.add(stableMultiplyFuncX);
    }
    if (problemDimension == 2) {
      for (int i = 0; i < originalXDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalXDerived1.get(i) - xDerivedShape1.get(i));
      }
      xDerivedMult.add(stableMultiplyFuncX);
      for (int i = 0; i < originalXDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalXDerived2.get(i) - xDerivedShape2.get(i));
      }
      xDerivedMult.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      for (int i = 0; i < originalXDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalXDerived1.get(i) - xDerivedShape1.get(i));
      }
      xDerivedMult.add(stableMultiplyFuncX);
      for (int i = 0; i < originalXDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalXDerived2.get(i) - xDerivedShape2.get(i));
      }
      xDerivedMult.add(stableMultiplyFuncY);
      for (int i = 0; i < originalXDerived3.size(); i++) {
        stableMultiplyFuncZ.add(originalXDerived3.get(i) - xDerivedShape3.get(i));
      }
      xDerivedMult.add(stableMultiplyFuncZ);
    }

    return xDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element element) {

    ArrayList<ArrayList<Double>> originalYDerived = this.enrich
        .getYDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, element);

    // GMF
    GFemElement elementSon = (GFemElement) element;
    GFemElement globalElement = new GFemElement();

    if (((GFemElement) elementSon).isStep3()) {
      globalElement = ((GFemElement) elementSon.getElementValues(GFemElement.GLOBAL_ELEMENT));
      element = globalElement;
    }

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    // GMF
    if (((GFemElement) elementSon).isStep3()) {
      IVector nCgC = naturalCoordsInGlobalCoords;
      double[] natCoordInGlobalElement = element
          .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }

    ArrayList<ElementNode> incidence = element.getIncidence();
    int problemDimension = cN.getNumCol();

    // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

    ArrayList<Double> originalYDerived1 = new ArrayList<Double>();
    ArrayList<Double> originalYDerived2 = new ArrayList<Double>();
    ArrayList<Double> originalYDerived3 = new ArrayList<Double>();

    if (problemDimension == 2) {
      originalYDerived1 = originalYDerived.get(0);
      originalYDerived2 = originalYDerived.get(1);
    }
    if (problemDimension == 3) {
      originalYDerived1 = originalYDerived.get(0);
      originalYDerived2 = originalYDerived.get(1);
      originalYDerived3 = originalYDerived.get(2);
    }

    // Calculating PU gradient
    // Calculating jacobian
    int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(derivedOrigShapeFunction, cN);

    IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

    // inverse of jacobian
    if (jacobianNumRows == jacobianNumCol) {
      if (problemDimension == 2) {
        j1.setElement(0, 0, jacobian.getElement(1, 1));
        j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
        j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
        j1.setElement(1, 1, jacobian.getElement(0, 0));
        j1.transpose();
        j1.setScale(1.0 / jacobian.determinantLu());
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
        j1.setScale((1.0 / (jacobian.determinantLu())));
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

    ArrayList<Double> yDerivedShape1 = new ArrayList<Double>();
    ArrayList<Double> yDerivedShape2 = new ArrayList<Double>();
    ArrayList<Double> yDerivedShape3 = new ArrayList<Double>();

    for (int i = 0; i < originalYDerived1.size(); i++) {
      yDerivedShape1.add(0.0);
    }
    for (int i = 0; i < originalYDerived2.size(); i++) {
      yDerivedShape2.add(0.0);
    }
    for (int i = 0; i < originalYDerived3.size(); i++) {
      yDerivedShape3.add(0.0);
    }

    // Gradient of the piecewise linear/bi-linear FE interpolant

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element

      // Calculating the enrichment function in the node coords

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());

      ArrayList<ArrayList<Double>> multipliersNew = null;

      // GMF
      if (this.enrich instanceof GlobalLocalEnrichment) {

        Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, element);

      }

      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();

      if (problemDimension == 2) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
      }
      if (problemDimension == 3) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
        multipliersNewAuxZ = multipliersNew.get(2);
      }
      // Interpolant gradient

      if (problemDimension == 2) {
        for (int i = 0; i < originalYDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNewAuxX.get(i);
          yDerivedShape1.set(i, newValue + yDerivedShape1.get(i));
        }
        for (int i = 0; i < originalYDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNewAuxY.get(i);
          yDerivedShape2.set(i, newValue + yDerivedShape2.get(i));
        }
      }
      if (problemDimension == 3) {
        for (int i = 0; i < originalYDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNewAuxX.get(i);
          yDerivedShape1.set(i, newValue + yDerivedShape1.get(i));
        }
        for (int i = 0; i < originalYDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNewAuxY.get(i);
          yDerivedShape2.set(i, newValue + yDerivedShape2.get(i));
        }
        for (int i = 0; i < originalYDerived3.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * multipliersNewAuxZ.get(i);
          yDerivedShape3.set(i, newValue + yDerivedShape3.get(i));
        }
      }

    }

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();

    // Calculating the gradient of modified enrichment for SGFEM

    if (problemDimension == 2) {
      for (int i = 0; i < originalYDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalYDerived1.get(i) - yDerivedShape1.get(i));
      }
      yDerivedMult.add(stableMultiplyFuncX);
      for (int i = 0; i < originalYDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalYDerived2.get(i) - yDerivedShape2.get(i));
      }
      yDerivedMult.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      for (int i = 0; i < originalYDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalYDerived1.get(i) - yDerivedShape1.get(i));
      }
      yDerivedMult.add(stableMultiplyFuncX);
      for (int i = 0; i < originalYDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalYDerived2.get(i) - yDerivedShape2.get(i));
      }
      yDerivedMult.add(stableMultiplyFuncY);
      for (int i = 0; i < originalYDerived3.size(); i++) {
        stableMultiplyFuncZ.add(originalYDerived3.get(i) - yDerivedShape3.get(i));
      }
      yDerivedMult.add(stableMultiplyFuncZ);
    }

    return yDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element element) {

    ArrayList<ArrayList<Double>> originalZDerived = this.enrich
        .getZDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, element);

    // GMF
    GFemElement elementSon = (GFemElement) element;
    GFemElement globalElement = new GFemElement();

    if (((GFemElement) elementSon).isStep3()) {
      globalElement = ((GFemElement) elementSon.getElementValues(GFemElement.GLOBAL_ELEMENT));
      element = globalElement;
    }

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);

    // GMF
    if (((GFemElement) elementSon).isStep3()) {
      IVector nCgC = naturalCoordsInGlobalCoords;
      double[] natCoordInGlobalElement = element
          .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }

    ArrayList<ElementNode> incidence = element.getIncidence();
    int problemDimension = cN.getNumCol();

    // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

    ArrayList<Double> originalZDerived1 = new ArrayList<Double>();
    ArrayList<Double> originalZDerived2 = new ArrayList<Double>();
    ArrayList<Double> originalZDerived3 = new ArrayList<Double>();

    if (problemDimension == 3) {
      originalZDerived1 = originalZDerived.get(0);
      originalZDerived2 = originalZDerived.get(1);
      originalZDerived3 = originalZDerived.get(2);
    }

    // Calculating PU gradient
    // Calculating jacobian
    int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(derivedOrigShapeFunction, cN);

    IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

    // inverse of jacobian
    if (jacobianNumRows == jacobianNumCol) {
      if (problemDimension == 3) {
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
        j1.setScale((1.0 / (jacobian.determinantLu())));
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

    ArrayList<Double> zDerivedShape1 = new ArrayList<Double>();
    ArrayList<Double> zDerivedShape2 = new ArrayList<Double>();
    ArrayList<Double> zDerivedShape3 = new ArrayList<Double>();

    for (int i = 0; i < originalZDerived1.size(); i++) {
      zDerivedShape1.add(0.0);
    }
    for (int i = 0; i < originalZDerived2.size(); i++) {
      zDerivedShape2.add(0.0);
    }
    for (int i = 0; i < originalZDerived3.size(); i++) {
      zDerivedShape3.add(0.0);
    }

    // Gradient of the piecewise linear/bi-linear FE interpolant

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
                                                                   // nodes of
                                                                   // the local
                                                                   // element

      // Calculating the enrichment function in the node coords

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());

      ArrayList<ArrayList<Double>> multipliersNew = null;

      // GMF
      if (this.enrich instanceof GlobalLocalEnrichment) {
        Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {

        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, element);
      }

      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();

      if (problemDimension == 2) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
      }
      if (problemDimension == 3) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
        multipliersNewAuxZ = multipliersNew.get(2);
      }
      // Interpolant gradient

      if (problemDimension == 3) {
        for (int i = 0; i < originalZDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * multipliersNewAuxX.get(i);
          zDerivedShape1.set(i, newValue + zDerivedShape1.get(i));
        }
        for (int i = 0; i < originalZDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * multipliersNewAuxY.get(i);
          zDerivedShape2.set(i, newValue + zDerivedShape2.get(i));
        }
        for (int i = 0; i < originalZDerived3.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * multipliersNewAuxZ.get(i);
          zDerivedShape3.set(i, newValue + zDerivedShape3.get(i));
        }
      }

    }

    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();

    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();

    // Calculating the gradient of modified enrichment for SGFEM

    if (problemDimension == 3) {
      for (int i = 0; i < originalZDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalZDerived1.get(i) - zDerivedShape1.get(i));
      }
      zDerivedMult.add(stableMultiplyFuncX);
      for (int i = 0; i < originalZDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalZDerived2.get(i) - zDerivedShape2.get(i));
      }
      zDerivedMult.add(stableMultiplyFuncY);
      for (int i = 0; i < originalZDerived3.size(); i++) {
        stableMultiplyFuncZ.add(originalZDerived3.get(i) - zDerivedShape3.get(i));
      }
      zDerivedMult.add(stableMultiplyFuncZ);
    }

    return zDerivedMult;
  }
  
  /**
   * Returns the local element that contains a node with the same coordinates of
   * the global node.
   * 
   * @author Gabriela Fonseca
   * 
   * @param globalNodeCoords The coordinates of the global node.
   * 
   * @return A local element.
   */
  public Element getLocalElement(IPoint3d globalNodeCoords) {

    Element localElement = new GFemElement();

    for (Element auxLocalElement : this.getLocalModel().getElementsList()) {

      ArrayList<ElementNode> incidence = auxLocalElement.getIncidence();
      for (ElementNode elmNode : incidence) {
        Node auxLocalNode = elmNode.getNode();
        if (auxLocalNode.getPoint().isTheSame(globalNodeCoords)) {
          localElement = auxLocalElement;
        }
      }

    }
    return localElement;
  }
  
  public Model getLocalModel() {
    return localModel;
  }

  public void setLocalModel(Model localModel) {
    this.localModel = localModel;
  }

  /**
   * Method to compute FE interpolant in order to get modified enrichment in
   * SGFEM.
   * 
   * @param shapeIX  FE interpolant value in x direction to be setted
   * @param shapeIY  FE interpolant value in y direction to be setted
   * @param shapeIZ  FE interpolant value in z direction to be setted
   * @param numberOfNodes  number of nodes of element
   * @param incidence  nodes incidence of finite element
   * @param currentNode  node to be enriched
   * @param element  element in analysis
   * @param originalShapeFunction  FE original Shape Function
   * @param problemDimension  dimension of the problem (1, 2 or 3)
   * @param originalMultipliersX  original enrichment from G/XFEM in x direction
   * @param originalMultipliersY  original enrichment from G/XFEM in y direction
   * @param originalMultipliersZ  original enrichment from G/XFEM in z direction
   */

  public void setFeInterpolant(ArrayList<Double> shapeIX, ArrayList<Double> shapeIY, ArrayList<Double> shapeIZ,
      int numberOfNodes, ArrayList<ElementNode> incidence, ElementNode currentNode, Element element,
      IVector originalShapeFunction, int problemDimension, ArrayList<Double> originalMultipliersX,
      ArrayList<Double> originalMultipliersY, ArrayList<Double> originalMultipliersZ) {

    for (int contNode = 0; contNode < numberOfNodes; contNode++) {

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());

      // Getting original enrichment value (from G/XFEM) at the nodes of the
      // element

      ArrayList<ArrayList<Double>> multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode,
          element);

      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();

      if (problemDimension == 1) {
        multipliersNewAuxX = multipliersNew.get(0);
      }
      if (problemDimension == 2) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
      }
      if (problemDimension == 3) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
        multipliersNewAuxZ = multipliersNew.get(2);
      }

      // Computing interpolant

      if (problemDimension == 1) {
        for (int i = 0; i < originalMultipliersX.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxX.get(i);
          shapeIX.set(i, newValue + shapeIX.get(i));
        }
      }
      if (problemDimension == 2) {
        for (int i = 0; i < originalMultipliersX.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxX.get(i);
          shapeIX.set(i, newValue + shapeIX.get(i));
        }
        for (int i = 0; i < originalMultipliersY.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxY.get(i);
          shapeIY.set(i, newValue + shapeIY.get(i));
        }
      }
      if (problemDimension == 3) {
        for (int i = 0; i < originalMultipliersX.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxX.get(i);
          shapeIX.set(i, newValue + shapeIX.get(i));
        }
        for (int i = 0; i < originalMultipliersY.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxY.get(i);
          shapeIY.set(i, newValue + shapeIY.get(i));
        }
        for (int i = 0; i < originalMultipliersZ.size(); i++) {
          double newValue = originalShapeFunction.getElement(contNode) * multipliersNewAuxZ.get(i);
          shapeIZ.set(i, newValue + shapeIZ.get(i));
        }
      }

    }

  }

  /**
   * Method to compute SGFEM modified enrichment, setting the resulting values
   * at the ArrayList multipliers
   * 
   * @param problemDimension  dimension of the problem (1, 2 or 3)
   * @param originalMultipliersX  original enrichment from G/XFEM in x direction
   * @param originalMultipliersY  original enrichment from G/XFEM in y direction
   * @param originalMultipliersZ  original enrichment from G/XFEM in z direction
   * @param shapeIX  FE interpolant value in x direction
   * @param shapeIY  FE interpolant value in y direction
   * @param shapeIZ  FE interpolant value in z direction
   * @param multipliers  final values of SGFEM enrichment
   * @param currentNode  node to be enriched
   * @param element  finite element in analysis
   */

  public void setSgfemModifiedEnrichment(int problemDimension, ArrayList<Double> originalMultipliersX,
      ArrayList<Double> originalMultipliersY, ArrayList<Double> originalMultipliersZ, ArrayList<Double> shapeIX,
      ArrayList<Double> shapeIY, ArrayList<Double> shapeIZ, ArrayList<ArrayList<Double>> multipliers,
      ElementNode currentNode, Element element) {

    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();

    // Doing shifting for Standard Heaviside [new approach based on Wu, J-Y and
    // Li, F-B. An improved stable XFEM (Is-XFEM) with a novel enrichment
    // function for the computational modeling of cohesive cracks. Comput.
    // Methods Appl. Mech. Engrg. 295 (2015)]

    IVector currentNodeCoords = new IVector(currentNode.getCoords());

    // Getting original Standard Heaviside enrichment value, according G/XFEM
    // approach, at the nodes

    ArrayList<ArrayList<Double>> multipliersToShift = this.enrich.getEnrichmentMultipliers(currentNodeCoords,
        currentNode, element);

    // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

    ArrayList<Double> multipliersToShiftX = new ArrayList<Double>();
    ArrayList<Double> multipliersToShiftY = new ArrayList<Double>();
    ArrayList<Double> multipliersToShiftZ = new ArrayList<Double>();

    if (problemDimension == 1) {
      multipliersToShiftX = multipliersToShift.get(0);
    }
    if (problemDimension == 2) {
      multipliersToShiftX = multipliersToShift.get(0);
      multipliersToShiftY = multipliersToShift.get(1);
    }
    if (problemDimension == 3) {
      multipliersToShiftX = multipliersToShift.get(0);
      multipliersToShiftY = multipliersToShift.get(1);
      multipliersToShiftZ = multipliersToShift.get(2);
    }

    // End of shifting variables for Discontinuous (Standard Heaviside)
    // Enrichment

    // Calculating the modified enrichment for SGFEM

    if (problemDimension == 1) {
      for (int i = 0; i < originalMultipliersX.size(); i++) {
        stableMultiplyFuncX.add(originalMultipliersX.get(i) - shapeIX.get(i));
      }
      multipliers.add(stableMultiplyFuncX);
    }
    if (problemDimension == 2) {
      for (int i = 0; i < originalMultipliersX.size(); i++) {
        if (this.enrich instanceof DiscontinuousEnrichment) {
          stableMultiplyFuncX
              .add(originalMultipliersX.get(i) - k * shapeIX.get(i) - (1 - k) * multipliersToShiftX.get(i));
        } else {
          stableMultiplyFuncX.add(originalMultipliersX.get(i) - shapeIX.get(i));
        }
      }
      multipliers.add(stableMultiplyFuncX);
      for (int i = 0; i < originalMultipliersY.size(); i++) {
        if (this.enrich instanceof DiscontinuousEnrichment) {
          stableMultiplyFuncY
              .add(originalMultipliersY.get(i) - k * shapeIY.get(i) - (1 - k) * multipliersToShiftY.get(i));
        } else {
          stableMultiplyFuncY.add(originalMultipliersY.get(i) - shapeIY.get(i));
        }
        multipliers.add(stableMultiplyFuncY);
      }
    }
    if (problemDimension == 3) {
      for (int i = 0; i < originalMultipliersX.size(); i++) {
        if (this.enrich instanceof DiscontinuousEnrichment) {
          stableMultiplyFuncX
              .add(originalMultipliersX.get(i) - k * shapeIX.get(i) - (1 - k) * multipliersToShiftX.get(i));
        } else {
          stableMultiplyFuncX.add(originalMultipliersX.get(i) - shapeIX.get(i));
        }
      }
      multipliers.add(stableMultiplyFuncX);
      for (int i = 0; i < originalMultipliersY.size(); i++) {
        if (this.enrich instanceof DiscontinuousEnrichment) {
          stableMultiplyFuncY
              .add(originalMultipliersY.get(i) - k * shapeIY.get(i) - (1 - k) * multipliersToShiftY.get(i));
        } else {
          stableMultiplyFuncY.add(originalMultipliersY.get(i) - shapeIY.get(i));
        }
      }
      multipliers.add(stableMultiplyFuncY);
      for (int i = 0; i < originalMultipliersZ.size(); i++) {
        if (this.enrich instanceof DiscontinuousEnrichment) {
          stableMultiplyFuncZ
              .add(originalMultipliersZ.get(i) - k * shapeIZ.get(i) - (1 - k) * multipliersToShiftZ.get(i));
        } else {
          stableMultiplyFuncZ.add(originalMultipliersZ.get(i) - shapeIZ.get(i));
        }
      }
      multipliers.add(stableMultiplyFuncZ);
    }
  }

  /**
   * Sets the Jacobian inverse for computing the derivatives of enrichment
   * 
   * @param jacobianNumRows
   *          number of rows of original matrix of derivatives of shape
   *          functions from FEM
   * @param jacobianNumCol
   *          number of colums of local nodal cartesian matrix of the element
   * @param derivedOrigShapeFunction
   *          original matrix of derivatives of shape functions from FEM
   * @param cN
   *          local nodal cartesian matrix of the element
   * @param j1
   *          inverse of Jacobian
   * @param problemDimension
   *          dimension of the problem (1, 2 or 3)
   */

  public void setJacobianInverse(int jacobianNumRows, int jacobianNumCol, IMatrix derivedOrigShapeFunction, IMatrix cN,
      IMatrix j1, int problemDimension) {

    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(derivedOrigShapeFunction, cN);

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
        j1.setScale((1.0 / (jacobian.determinantLu())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0)
          + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));

      problemDimension = 1;
    }
  }

  /**
   * Method to compute FE interpolant gradient in order to get modified
   * enrichment derivatives in SGFEM.
   * 
   * @param derivedShape1  FE interpolant gradient value in x direction to be setted
   * @param derivedShape2  FE interpolant gradient value in y direction to be setted
   * @param derivedShape3  FE interpolant gradient value in z direction to be setted
   * @param numberOfNodes  number of nodes of the element
   * @param incidence  nodes incidence of finite element
   * @param currentNode  node to be enriched
   * @param element  element in analysis
   * @param puGlobalDerivedShapeFunction  matrix of gradients of FEM shape functions
   * @param problemDimension  dimension of the problem (1, 2 or 3)
   * @param originalDerived1  original derivatives of enrichment from G/XFEM in x direction
   * @param originalDerived2  original derivatives of enrichment from G/XFEM in y direction
   * @param originalDerived3  original derivatives of enrichment from G/XFEM in z direction
   * @param direction  direction of derivative (0 for x, 1 for y, 2 for z)
   */

  public void setFeInterpolantGradient(ArrayList<Double> derivedShape1, ArrayList<Double> derivedShape2,
      ArrayList<Double> derivedShape3, int numberOfNodes, ArrayList<ElementNode> incidence, ElementNode currentNode,
      Element element, IMatrix puGlobalDerivedShapeFunction, int problemDimension, ArrayList<Double> originalDerived1,
      ArrayList<Double> originalDerived2, ArrayList<Double> originalDerived3, int direction) {

    for (int contNode = 0; contNode < numberOfNodes; contNode++) {

      // Calculating the enrichment function in the node coords

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());
      ArrayList<ArrayList<Double>> multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode,
          element);

      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();

      if (problemDimension == 1) {
        multipliersNewAuxX = multipliersNew.get(0);
      }
      if (problemDimension == 2) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
      }
      if (problemDimension == 3) {
        multipliersNewAuxX = multipliersNew.get(0);
        multipliersNewAuxY = multipliersNew.get(1);
        multipliersNewAuxZ = multipliersNew.get(2);
      }

      // Interpolant gradient

      if (problemDimension == 1) {
        for (int i = 0; i < originalDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(direction, contNode) * multipliersNewAuxX.get(i);
          derivedShape1.set(i, newValue + derivedShape1.get(i));
        }
      }
      if (problemDimension == 2) {
        for (int i = 0; i < originalDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(direction, contNode) * multipliersNewAuxX.get(i);
          derivedShape1.set(i, newValue + derivedShape1.get(i));
        }
        for (int i = 0; i < originalDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(direction, contNode) * multipliersNewAuxY.get(i);
          derivedShape2.set(i, newValue + derivedShape2.get(i));
        }
      }
      if (problemDimension == 3) {
        for (int i = 0; i < originalDerived1.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(direction, contNode) * multipliersNewAuxX.get(i);
          derivedShape1.set(i, newValue + derivedShape1.get(i));
        }
        for (int i = 0; i < originalDerived2.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(direction, contNode) * multipliersNewAuxY.get(i);
          derivedShape2.set(i, newValue + derivedShape2.get(i));
        }
        for (int i = 0; i < originalDerived3.size(); i++) {
          double newValue = puGlobalDerivedShapeFunction.getElement(direction, contNode) * multipliersNewAuxZ.get(i);
          derivedShape3.set(i, newValue + derivedShape3.get(i));
        }
      }

    }
  }

  /**
   * Method to compute SGFEM modified enrichment derivatives, setting the
   * resulting values at the ArrayList derivedMultipliers
   * 
   * @param problemDimension  dimension of the problem (1, 2 or 3)
   * @param originalDerived1  original enrichment derivative from G/XFEM in x direction
   * @param originalDerived2  original enrichment derivative from G/XFEM in y direction
   * @param originalDerived3  original enrichment derivative from G/XFEM in z direction
   * @param derivedShape1  FE interpolant gradient value in x direction
   * @param derivedShape2  FE interpolant gradient value in y direction
   * @param derivedShape3  FE interpolant gradient value in z direction
   * @param derivedMultipliers  final values of SGFEM enrichment
   */

  public void setSgfemModifiedEnrichmentDerivatives(int problemDimension, ArrayList<Double> originalDerived1,
      ArrayList<Double> originalDerived2, ArrayList<Double> originalDerived3, ArrayList<Double> derivedShape1,
      ArrayList<Double> derivedShape2, ArrayList<Double> derivedShape3,
      ArrayList<ArrayList<Double>> derivedMultipliers) {

    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();

    // Calculating the gradient of modified enrichment for SGFEM

    if (problemDimension == 1) {
      for (int i = 0; i < originalDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalDerived1.get(i) - derivedShape1.get(i));
      }
      derivedMultipliers.add(stableMultiplyFuncX);
    }
    if (problemDimension == 2) {
      for (int i = 0; i < originalDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalDerived1.get(i) - k * derivedShape1.get(i));
      }
      derivedMultipliers.add(stableMultiplyFuncX);
      for (int i = 0; i < originalDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalDerived2.get(i) - k * derivedShape2.get(i));
      }
      derivedMultipliers.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      for (int i = 0; i < originalDerived1.size(); i++) {
        stableMultiplyFuncX.add(originalDerived1.get(i) - k * derivedShape1.get(i));
      }
      derivedMultipliers.add(stableMultiplyFuncX);
      for (int i = 0; i < originalDerived2.size(); i++) {
        stableMultiplyFuncY.add(originalDerived2.get(i) - k * derivedShape2.get(i));
      }
      derivedMultipliers.add(stableMultiplyFuncY);
      for (int i = 0; i < originalDerived3.size(); i++) {
        stableMultiplyFuncZ.add(originalDerived3.get(i) - k * derivedShape3.get(i));
      }
      derivedMultipliers.add(stableMultiplyFuncZ);
    }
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
   * @param originalShape
   *          original shape.
   */
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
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
  public int getAddedDofs() {
    return this.enrich.getAddedDofs();
  }

  /**
   * @return the enrichment passed as a paremeter
   */

  public EnrichmentType getEnrich() {
    return enrich;
  }

  /**
   * @param enrich
   *          new enrichment
   */

  public void setEnrich(EnrichmentType enrich) {
    this.enrich = enrich;
  }

  /**
   * @return the string that identifies the approach of enrichment strategy used
   */

  public String getApproach() {
    return "Stable";
  }

  /**
   * @return k stabilization parameter
   */

  public double getK() {
    return k;
  }

  /**
   * 
   * @param k
   *          stabilization parameter
   */

  public void setK(double k) {
    this.k = k;
  }
  
  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    return this.enrich.getJumpAtEnrichmentFunctionOnCrack(naturalCoordsInGlobalCoords, currentNode);
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    return this.enrich.isThisACohesiveCrackEnrichment();
  }

  // BRUNA BEGIN
  public void setStableEnrichment(EnrichmentType enrich) {
    this.enrich = ((StableEnrichmentType) enrich);
  }

  public EnrichmentType getStableEnrichment() {
    return this.enrich;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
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
  // BRUNA END
}
