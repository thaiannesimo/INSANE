package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import no.uib.cipr.matrix.io.VectorSize;

public class StableEnrichmentType extends EnrichmentType {

  private Shape originalShape;
  private String label;
  private EnrichmentType enrich;

  public StableEnrichmentType(String label, EnrichmentType enrich) {
    this.label = label;
    this.enrich = enrich;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element element) {

    ArrayList<ArrayList<Double>> originalMultipliers = this.enrich.getEnrichmentMultipliers(naturalCoordsInGlobalCoords,
        currentNode, element);
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);
    int originalDofs = currentNode.getNumberOfOnlyFemDOFs();
    ArrayList<ElementNode> incidence = element.getIncidence();
    int problemDimension = cN.getNumCol();

    // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

    ArrayList<Double> originalMultipliersAux = new ArrayList<Double>();
    ArrayList<Double> originalMultipliersAuxX = new ArrayList<Double>();
    ArrayList<Double> originalMultipliersAuxY = new ArrayList<Double>();
    ArrayList<Double> originalMultipliersAuxZ = new ArrayList<Double>();

    if (this.enrich.sameMultipliers()) {
      for (int i = 0; i < originalMultipliers.get(0).size(); i++) {
        originalMultipliersAux.add(originalMultipliers.get(0).get(i));
      }
      originalMultipliersAux.trimToSize();
    } else {
      if (problemDimension == 2) {
        for (int i = 0; i < originalMultipliers.get(0).size(); i++) {
          originalMultipliersAuxX.add(originalMultipliers.get(0).get(i));
        }
        for (int i = 0; i < originalMultipliers.get(1).size(); i++) {
          originalMultipliersAuxY.add(originalMultipliers.get(1).get(i));
        }
        originalMultipliersAuxX.trimToSize();
        originalMultipliersAuxY.trimToSize();
      }
      if (problemDimension == 3) {
        for (int i = 0; i < originalMultipliers.get(0).size(); i++) {
          originalMultipliersAuxX.add(originalMultipliers.get(0).get(i));
        }
        for (int i = 0; i < originalMultipliers.get(1).size(); i++) {
          originalMultipliersAuxY.add(originalMultipliers.get(1).get(i));
        }
        for (int i = 0; i < originalMultipliers.get(2).size(); i++) {
          originalMultipliersAuxZ.add(originalMultipliers.get(2).get(i));
        }
        originalMultipliersAuxX.trimToSize();
        originalMultipliersAuxY.trimToSize();
        originalMultipliersAuxZ.trimToSize();
      }
    }

    // Piecewise linear/bi-linear FE interpolant
    ArrayList<Double> shapeAux = new ArrayList<Double>();
    for (int i = 0; i < originalMultipliersAux.size(); i++) {
      shapeAux.add(0.0);
    }

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
      // nodes of
      // the local
      // element

      IVector nodeCoords = new IVector(currentNode.getCoords());
      ArrayList<ArrayList<Double>> multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode,
          element);

      // Transforming the ArrayList<ArrayList<Double>> into a ArrayList<Double>

      ArrayList<Double> multipliersNewAux = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxX = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxY = new ArrayList<Double>();
      ArrayList<Double> multipliersNewAuxZ = new ArrayList<Double>();
            
      if (this.enrich.sameMultipliers()) {
        for (int i = 0; i < multipliersNew.get(0).size(); i++) {
          multipliersNewAux.add(multipliersNew.get(0).get(i));
        }
      } else {
        if (problemDimension == 2) {
          for (int i = 0; i < multipliersNew.get(0).size(); i++) {
            multipliersNewAuxX.add(multipliersNew.get(0).get(i));
          }
          for (int i = 0; i < multipliersNew.get(1).size(); i++) {
            multipliersNewAuxY.add(multipliersNew.get(1).get(i));
          }
          multipliersNewAuxX.trimToSize();
          multipliersNewAuxY.trimToSize();
        }
        if (problemDimension == 3) {
          for (int i = 0; i < multipliersNew.get(0).size(); i++) {
            multipliersNewAuxX.add(multipliersNew.get(0).get(i));
          }
          for (int i = 0; i < multipliersNew.get(1).size(); i++) {
            multipliersNewAuxY.add(multipliersNew.get(1).get(i));
          }
          for (int i = 0; i < multipliersNew.get(2).size(); i++) {
            multipliersNewAuxZ.add(multipliersNew.get(2).get(i));
          }
          multipliersNewAuxX.trimToSize();
          multipliersNewAuxY.trimToSize();
          multipliersNewAuxZ.trimToSize();
        }
      }
      multipliersNewAux.trimToSize();

      ArrayList<Double> value = new ArrayList<Double>(originalMultipliersAux.size());
      for (int i = 0; i < originalMultipliersAux.size(); i++) {
        value.add(originalShapeFunction.getElement(contNode) * multipliersNewAux.get(i));
        shapeAux.set(i, value.get(i) + shapeAux.get(i));
      }
    }

    // If all nodal dofs have the same multiplier, then

    ArrayList<ArrayList<Double>> generalMul = new ArrayList<ArrayList<Double>>();

    for (int i = 0; i < originalDofs; i++) {
      ArrayList<Double> stableMultiplyFunc = new ArrayList<Double>();

      for (int j = 0; j < originalMultipliersAux.size(); j++) {
        if (Math.abs(originalMultipliersAux.get(j) - shapeAux.get(j)) <= 1.0E-15) {
          stableMultiplyFunc.add(0.0);
        } else {
          stableMultiplyFunc.add(originalMultipliersAux.get(j) - shapeAux.get(j));

        }
      }
      generalMul.add(stableMultiplyFunc);
    }

    return generalMul;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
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
  public boolean sameMultipliers() {
    // TODO Auto-generated method stub
    return false;
  }

}
