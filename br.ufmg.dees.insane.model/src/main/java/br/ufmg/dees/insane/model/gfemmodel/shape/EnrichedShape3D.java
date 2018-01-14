package br.ufmg.dees.insane.model.gfemmodel.shape;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Vector;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class EnrichedShape3D extends EnrichedShape implements Serializable {

  private static final long serialVersionUID = 1L;
  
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

    if (((GFemElement) elementSon).isStep3()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // find global coordinate in local coordinate from father element
      // --> to get the pu
      double[] natCoordInGlobalElement = e.getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getShapeFunction(natCoordInGlobalElement, cN);
      puLocalDerivedShapeFunction = originalShape.getDerivedShapeFunction(natCoordInGlobalElement, cN);
    }
    
    if (((GFemElement) elementSon).getDiscontinuityType().equals("SurfaceDiscontinuityByGfem")) {
      if (e.getElementValues("mBranchEnrichedVertexIds") != null) {
        Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) e.getElementValues("mBranchEnrichedVertexIds");
        if (!mBranchEnrichedVertexIds.isEmpty()) {
          branchShapeFunction = this.getShapeFunctionForBranchEnrichment3D(nCgC, e);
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
    Vector<Integer> signIdsVector = ((Vector<Integer>) e.getElementValues("mSignEnrichedVertexIds"));
    Vector<Integer> branchIdsVector = ((Vector<Integer>) e.getElementValues("mBranchEnrichedVertexIds"));
    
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

      newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
      newXDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
      newXDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
      newYDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
      newYDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
      newYDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
      newZDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
      newZDerivedShapeFunction1.add(puGlobalDerivedShapeFunction.getElement(2, contNode));
      newZDerivedShapeFunction2.add(puGlobalDerivedShapeFunction.getElement(2, contNode));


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

        if (enrichmentArray.get(contEnrich) instanceof SignEnrichment3D) {
          multipliers = ((SignEnrichment3D) enrichmentArray.get(contEnrich)).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode);
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
          zDevMultipliers = enrichmentArray.get(contEnrich).getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode));
        } else if (enrichmentArray.get(contEnrich) instanceof BranchEnrichment3D) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon);
          BranchEnrichment3D enr = (BranchEnrichment3D)enrichmentArray.get(contEnrich);
          xDevMultipliers = enr.getXDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode, g);
          yDevMultipliers = enr.getYDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode, g);
          zDevMultipliers = enr.getZDerivedEnrichmentMultipliers(nCgC, incidence.get(contNode), elementSon, contNode, g);
        }

        // 4.2 - Adding partial multipliers in total multipliers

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
      
      if (signIdsVector.contains(contNode)) {
        if (nodalTotalXDevMultipliers.size() > 0 && nodalTotalYDevMultipliers.size() > 0 && nodalTotalZDevMultipliers.size() > 0) {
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
      
      if (branchIdsVector.contains(contNode)) {
        if (nodalTotalXDevMultipliers.size() > 0 && nodalTotalYDevMultipliers.size() > 0 && nodalTotalZDevMultipliers.size() > 0) {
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

}
