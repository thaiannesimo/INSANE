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

public class StableEnrichmentType extends EnrichmentType {

  private Shape originalShape;
  private String label;
  private EnrichmentType enrich;

  
  public StableEnrichmentType() {
    
  }

  public StableEnrichmentType(EnrichmentType enrich) {
    this.enrich = enrich;
    this.label = this.enrich.getLabel();
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element element) {
    
    
    //Karla Doutorado
    Element elementSon = element;
    
    //Karla Doutorado
    
   // ArrayList<ArrayList<Double>> originalMultipliers = this.enrich.getEnrichmentMultipliers(naturalCoordsInGlobalCoords,
 //       currentNode, element);
    
     ArrayList<ArrayList<Double>> originalMultipliers = this.enrich.getEnrichmentMultipliers(naturalCoordsInGlobalCoords,
           currentNode, elementSon);
   
     
     
   //Karla Doutorado
     
     GFemElement elementFather = new GFemElement();
     if (((GFemElement) elementSon).isStep3()) {
       elementFather = ((GFemElement) element.getElementValues("GLOBAL_ELEMENT"));
     //  e = elementFather;
//       globalLocalType = "GlobalLocal";
     }else {
       elementFather=(GFemElement) elementSon;
     }
     
     IMatrix cN = elementFather.getLocalCartesianNodalCoordsMatrix(); 
     IVector originalShapeFunction = new IVector(0);
     
     if (((GFemElement) elementSon).isStep3() || ((GFemElement) elementSon).isStep3SubLocal()) {
             // transform global coordinate in local coordinate from father
       // element --> to get the partition of unity
       double[] natCoordInGlobalElement = elementFather.getNaturalCoords(new IPoint3d(naturalCoordsInGlobalCoords.getElement(0), naturalCoordsInGlobalCoords.getElement(1),naturalCoordsInGlobalCoords.getElement(2))).getCoords();
     originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);
     }else {
       originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);
     }
     //Karla Doutorado
     
 //   IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    
   
    
   // IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);
    
    
    
    //ArrayList<ElementNode> incidence = element.getIncidence();
    ArrayList<ElementNode> incidence = elementFather.getIncidence();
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
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
      // nodes of
      // the local
      // element

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());
      
      ArrayList<ArrayList<Double>> multipliersNew = null;

      // GMF
      if (this.enrich instanceof GlobalLocalEnrichment) {

        ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
       
        Element auxLocalElement = new GFemElement();
        
        

        for (int i=0; i<tempLocalElements.size();i++) {
          
          Element aux = tempLocalElements.get(i);

          ArrayList<ElementNode> incidence2 = aux.getIncidence();
          for (int j=0; j< incidence2.size(); j++) {
            Node auxLocalNode = incidence2.get(j).getNode();
            if (auxLocalNode.getPoint().isTheSame(currentNodeNew.getNode().getPoint())) {
              auxLocalElement = aux;
            }
        
          }
        }
        
   //     Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {

        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, elementSon);

      }
      
      //ArrayList<ArrayList<Double>> multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode,
     //     elementSon);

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
      double[] integPoint, ElementNode currentNode, Element localElement) {

    //Karla Doutorado
    Element elementSon = localElement;
    
    //Karla Doutorado
    
    
    //ArrayList<ArrayList<Double>> originalXDerived = this.enrich
      //  .getXDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, localElement);
    ArrayList<ArrayList<Double>> originalXDerived = this.enrich
      .getXDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, elementSon);
    
    
  //Karla Doutorado
    
    GFemElement elementFather = new GFemElement();
    if (((GFemElement) elementSon).isStep3()) {
      elementFather = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
    //  e = elementFather;
//      globalLocalType = "GlobalLocal";
    }else {
      elementFather=(GFemElement) elementSon;
    }
    
    //Karla Doutorado
    
    
  //  IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix cN = elementFather.getLocalCartesianNodalCoordsMatrix();
    
    IMatrix derivedOrigShapeFunction = new IMatrix();
    
    //Karla Doutorado
    
    if (((GFemElement) elementSon).isStep3() || ((GFemElement) elementSon).isStep3SubLocal()) {
      // transform global coordinate in local coordinate from father
      // element --> to get the partition of unity
      double[] natCoordInGlobalElement = elementFather.getNaturalCoords(new IPoint3d(naturalCoordsInGlobalCoords.getElement(0), naturalCoordsInGlobalCoords.getElement(1),naturalCoordsInGlobalCoords.getElement(2))).getCoords();
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }else {
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
    }
    
    //karla Doutorado
    
    //IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
   
    // ArrayList<ElementNode> incidence = localElement.getIncidence();
    ArrayList<ElementNode> incidence = elementFather.getIncidence();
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
      xDerivedShape3.add(0.0);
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

        ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
       
        Element auxLocalElement = new GFemElement();
        
        

        for (int i=0; i<tempLocalElements.size();i++) {
          
          Element aux = tempLocalElements.get(i);

          ArrayList<ElementNode> incidence2 = aux.getIncidence();
          for (int j=0; j< incidence2.size(); j++) {
            Node auxLocalNode = incidence2.get(j).getNode();
            if (auxLocalNode.getPoint().isTheSame(currentNodeNew.getNode().getPoint())) {
              auxLocalElement = aux;
            }
        
          }
        }
        
   //     Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {

        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, elementSon);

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
      double[] integPoint, ElementNode currentNode, Element localElement) {

    //Karla Doutorado
    Element elementSon = localElement;
    
    //Karla Doutorado
    
 //   ArrayList<ArrayList<Double>> originalYDerived = this.enrich
 //       .getYDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, localElement);
    
    ArrayList<ArrayList<Double>> originalYDerived = this.enrich
           .getYDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, elementSon);
    
 //Karla Doutorado
    
    GFemElement elementFather = new GFemElement();
    if (((GFemElement) elementSon).isStep3()) {
      elementFather = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
    //  e = elementFather;
//      globalLocalType = "GlobalLocal";
    }else {
      elementFather=(GFemElement) elementSon;
    }
    
    //Karla Doutorado
    
    

   // IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    
    IMatrix cN = elementFather.getLocalCartesianNodalCoordsMatrix();
    
  IMatrix derivedOrigShapeFunction = new IMatrix();
    
    //Karla Doutorado
    
    if (((GFemElement) elementSon).isStep3() || ((GFemElement) elementSon).isStep3SubLocal()) {
      // transform global coordinate in local coordinate from father
      // element --> to get the partition of unity
      double[] natCoordInGlobalElement = elementFather.getNaturalCoords(new IPoint3d(naturalCoordsInGlobalCoords.getElement(0), naturalCoordsInGlobalCoords.getElement(1),naturalCoordsInGlobalCoords.getElement(2))).getCoords();
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }else {
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
    }
    
    //karla Doutorado
    
  //  IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
  //  ArrayList<ElementNode> incidence = localElement.getIncidence();
    ArrayList<ElementNode> incidence = elementFather.getIncidence();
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

        ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
       
        Element auxLocalElement = new GFemElement();
        
        

        for (int i=0; i<tempLocalElements.size();i++) {
          
          Element aux = tempLocalElements.get(i);

          ArrayList<ElementNode> incidence2 = aux.getIncidence();
          for (int j=0; j< incidence2.size(); j++) {
            Node auxLocalNode = incidence2.get(j).getNode();
            if (auxLocalNode.getPoint().isTheSame(currentNodeNew.getNode().getPoint())) {
              auxLocalElement = aux;
            }
        
          }
        }
        
   //     Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {

        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, elementSon);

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
      double[] integPoint, ElementNode currentNode, Element localElement) {

    //Karla Doutorado
    Element elementSon = localElement;
    
    //Karla Doutorado
    
  //  ArrayList<ArrayList<Double>> originalZDerived = this.enrich
    //    .getZDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, localElement);

    ArrayList<ArrayList<Double>> originalZDerived = this.enrich
           .getZDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, currentNode, elementSon);
    
//Karla Doutorado
    
    GFemElement elementFather = new GFemElement();
    if (((GFemElement) elementSon).isStep3()) {
      elementFather = ((GFemElement) localElement.getElementValues("GLOBAL_ELEMENT"));
    //  e = elementFather;
//      globalLocalType = "GlobalLocal";
    }else {
      elementFather=(GFemElement) elementSon;
    }
    
    //Karla Doutorado
    
 //   IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix cN = elementFather.getLocalCartesianNodalCoordsMatrix();
    
   IMatrix derivedOrigShapeFunction = new IMatrix();
    
    //Karla Doutorado
    
    if (((GFemElement) elementSon).isStep3() || ((GFemElement) elementSon).isStep3SubLocal()) {
      // transform global coordinate in local coordinate from father
      // element --> to get the partition of unity
      double[] natCoordInGlobalElement = elementFather.getNaturalCoords(new IPoint3d(naturalCoordsInGlobalCoords.getElement(0), naturalCoordsInGlobalCoords.getElement(1),naturalCoordsInGlobalCoords.getElement(2))).getCoords();
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }else {
      derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
    }
    
    //karla Doutorado
    
 //   IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
 //   ArrayList<ElementNode> incidence = localElement.getIncidence();
    
    ArrayList<ElementNode> incidence = elementFather.getIncidence();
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

        ArrayList<Element> tempLocalElements = ((ArrayList<Element>) ((Element) elementSon.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS"));
       
        Element auxLocalElement = new GFemElement();
        
        

        for (int i=0; i<tempLocalElements.size();i++) {
          
          Element aux = tempLocalElements.get(i);

          ArrayList<ElementNode> incidence2 = aux.getIncidence();
          for (int j=0; j< incidence2.size(); j++) {
            Node auxLocalNode = incidence2.get(j).getNode();
            if (auxLocalNode.getPoint().isTheSame(currentNodeNew.getNode().getPoint())) {
              auxLocalElement = aux;
            }
        
          }
        }
        
   //     Element auxLocalElement = this.getLocalElement(currentNodeNew.getNode().getPoint());
        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, auxLocalElement);

      } else {

        multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, currentNode, elementSon);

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
  
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    return null;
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
  
/*  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers2(IVector naturalCoordsInGlobalCoords, double[] integPoint,
      ElementNode currentNode, Element element) {
    
    ArrayList<ArrayList<Double>> originalMultipliers = this.enrich.getEnrichmentMultipliers(naturalCoordsInGlobalCoords, integPoint,
        currentNode, element);

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);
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
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over
      // nodes of
      // the local
      // element

      ElementNode currentNodeNew = incidence.get(contNode);
      IVector nodeCoords = new IVector(currentNodeNew.getCoords());
      ArrayList<ArrayList<Double>> multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, integPoint, currentNode,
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
  
  
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers2(IVector naturalCoordsInGlobalCoords,
      double[] integPoint, ElementNode currentNode, Element localElement) {

    ArrayList<ArrayList<Double>> originalXDerived = this.enrich
        .getXDerivedEnrichmentMultipliers(naturalCoordsInGlobalCoords, integPoint, currentNode, localElement);

    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
    ArrayList<ElementNode> incidence = localElement.getIncidence();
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
      xDerivedShape3.add(0.0);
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
      ArrayList<ArrayList<Double>> multipliersNew = this.enrich.getEnrichmentMultipliers(nodeCoords, integPoint, currentNode,
          localElement);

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
  }*/
  


}
