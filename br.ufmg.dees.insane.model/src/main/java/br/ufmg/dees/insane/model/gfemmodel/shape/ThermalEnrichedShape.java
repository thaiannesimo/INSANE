package br.ufmg.dees.insane.model.gfemmodel.shape;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.model.femmodel.shape.Q4FlatTop;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class ThermalEnrichedShape extends EnrichedShape {

  private static final long serialVersionUID = 1L;

  private Shape originalShape;

  /**
   * Returns the GFEM shape function (classic GFEM and GFEMgl).
   * 
   * @param g
   *          natural coordinate --> gauss point where will be calculated
   *          discrete values
   * @param e
   *          element
   * @return GFEM shape function
   **/
  @SuppressWarnings("unchecked")
  public IMatrix getShapeFunction(double[] g, Element e) {

    Element elementSon = e;

    // verifying if is global-local step 3 analysis - if is step 3, now the
    // element is global - to verify if the element is in step 3, observe if
    // there is more than 1 element son
    if (((GFemElement) elementSon).isStep3()) {
      GFemElement elementFather = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
      e = elementFather;
    }

    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getGeometricShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);

    if (((GFemElement) elementSon).isStep3() || ((GFemElement) elementSon).isStep3SubLocal()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // transform global coordinate in local coordinate from father element -->
      // to get the partition of unity
      double[] natCoordInGlobalElement = e
          .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getGeometricShapeFunction(natCoordInGlobalElement, cN);
    }

    int problemDimension = e.getAnalysisModel().getDofLabels().getSize();

    ArrayList<ElementNode> incidence = e.getIncidence();
    ArrayList<Double> newShapeFunctionX = new ArrayList<Double>();
    ArrayList<Double> newShapeFunctionY = new ArrayList<Double>();
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();

    // looping nodes and storing multipliers --> multipliers will multiply the
    // PU
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop
                                                                   // number of
                                                                   // nodes -->
                                                                   // contNode=currentNode

      // 1 - Storing the partition of unity from the current node
      newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
      newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
      // 2 - Getting the enrichment associates with the current node
      enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); // storing
                                                                                                 // the
                                                                                                 // enrichment
                                                                                                 // matrix
      int numberOfEnrichmentTypes = enrichmentArray.size();

      // 3 - Create total multipliers --> will joint different partial
      // multipliers (each type of enrichment offers a partial multiplier)
      ArrayList<ArrayList<Double>> nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      //

      // 4 - Looping in different types of enrichment
      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) { // loop
                                                                                     // in
                                                                                     // types
                                                                                     // of
                                                                                     // enrichment
        // 4.1 - Get partial multipliers associated with current enrichment
        ArrayList<ArrayList<Double>> nodalParcialMultipliers = new ArrayList<ArrayList<Double>>();

        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
          nodalParcialMultipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
              incidence.get(contNode));

        }

        // 4.2 - Adding local multipliers in total multipliers
        if (nodalTotalMultipliers.size() > 0) {
          ArrayList<Double> tempX = new ArrayList<Double>();
          ArrayList<Double> tempY = new ArrayList<Double>();
          for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
            tempX.add(nodalTotalMultipliers.get(0).get(i));
            // tempY.add(nodalTotalMultipliers.get(1).get(i));
          }
          for (int i = 0; i < nodalParcialMultipliers.get(0).size(); i++) {
            tempX.add(nodalParcialMultipliers.get(0).get(i));
            // tempY.add(nodalParcialMultipliers.get(1).get(i));
          }
          nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
          nodalTotalMultipliers.add(0, tempX);
          // nodalTotalMultipliers.add(1, tempY);
        } else {
          nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
          // nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
        }
      }

      // 5 - Multiplying PU by multipliers
      double newValue = 0;
      if (nodalTotalMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalMultipliers.get(0).size(); countMultiplier++) {
          newValue = originalShapeFunction.getElement(contNode) * nodalTotalMultipliers.get(0).get(countMultiplier);
          newShapeFunctionX.add(newValue);
          // newValue = originalShapeFunction.getElement(contNode) *
          // nodalTotalMultipliers.get(1).get(countMultiplier);
          // newShapeFunctionY.add(newValue);
        }
      }
    }

    // Changing from ArrayList to IMatrix
    IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());

    for (int i = 0; i < newShapeFunctionX.size(); i++) {
      n.setElement(0, i, newShapeFunctionX.get(i));
      // n.setElement(1, i, newShapeFunctionY.get(i));
    }

    return n;
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evalueted in provided points (considering enrichment).
   * 
   * @param e
   *          Element.
   * @param g
   *          The array containing the natural coordinates in which the shape
   *          function will be evaluated. The IMatrix containing the values of
   *          shape function derived in and evaluated in provided points
   *          (considering enrichment).
   * @param element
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
    IVector originalShapeFunction = originalShape.getGeometricShapeFunction(g, cN);
    IVector nCgC = e.getCartesianPointCoords(g);
    IMatrix puLocalDerivedShapeFunction = originalShape.getGeometricDerivedShapeFunction(g, cN);

    if (((GFemElement) elementSon).isStep3()) {
      nCgC = elementSon.getCartesianPointCoords(g);
      // find global coordinate in local coordinate from father element --> to
      // get the pu
      double[] natCoordInGlobalElement = e
          .getNaturalCoords(new IPoint3d(nCgC.getElement(0), nCgC.getElement(1), nCgC.getElement(2))).getCoords();
      originalShapeFunction = originalShape.getGeometricShapeFunction(natCoordInGlobalElement, cN);
      puLocalDerivedShapeFunction = originalShape.getGeometricDerivedShapeFunction(natCoordInGlobalElement, cN);
    }

    int problemDimension = e.getAnalysisModel().getDofLabels().getSize();
    ArrayList<ElementNode> incidence = e.getIncidence();

    // calculating jacobian
    int jacobianNumRows = puLocalDerivedShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(puLocalDerivedShapeFunction, cN);

    IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

    // inverse of jacobian
    if (jacobianNumRows == jacobianNumCol) {
      j1.setElement(0, 0, jacobian.getElement(1, 1));
      j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
      j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
      j1.setElement(1, 1, jacobian.getElement(0, 0));
      j1.transpose();
      j1.setScale(1.0 / jacobian.determinantLu());
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0)
          + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
      problemDimension = 1;
    }

    // calculing PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(2, puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, puLocalDerivedShapeFunction);

    // creating new ArrayLists (final DerivedShapeFunction)
    ArrayList<Double> newXDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newXDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction0 = new ArrayList<Double>();
    ArrayList<Double> newYDerivedShapeFunction1 = new ArrayList<Double>();
    ArrayList<EnrichmentType> enrichmentArray = new ArrayList<EnrichmentType>();

    // loop nodes adding multipliers contribution of each node
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop in
                                                                   // nodes
                                                                   // (cont =
                                                                   // node
                                                                   // analyzed)

      // 1 - Storing PUx, PUy and PUz related to the derived of the PU
      newXDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(0, contNode));
      newYDerivedShapeFunction0.add(puGlobalDerivedShapeFunction.getElement(1, contNode));
      //

      // 2 - Getting the types of enrichment associated with the current node
      enrichmentArray = incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE"); // taking
                                                                                                 // all
                                                                                                 // types
                                                                                                 // of
                                                                                                 // enrichments
      int numberOfEnrichmentTypes = enrichmentArray.size();
      //

      // 3 - Creating total multipliers that will add the partial multipliers
      ArrayList<ArrayList<Double>> nodalTotalMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalXDevMultipliers = new ArrayList<ArrayList<Double>>();
      ArrayList<ArrayList<Double>> nodalTotalYDevMultipliers = new ArrayList<ArrayList<Double>>();
      //

      // 4 - Looping each node and multipling the partial multipliers
      for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes; contEnrich++) {

        // 4.1 - Getting partial multipliers associated with current node
        ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> xDevMultipliers = new ArrayList<ArrayList<Double>>();
        ArrayList<ArrayList<Double>> yDevMultipliers = new ArrayList<ArrayList<Double>>();

        if (enrichmentArray.get(contEnrich) instanceof PolynomialEnrichment) {
          multipliers = enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, incidence.get(contNode));
          xDevMultipliers = enrichmentArray.get(contEnrich).getXDerivedEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
          yDevMultipliers = enrichmentArray.get(contEnrich).getYDerivedEnrichmentMultipliers(nCgC,
              incidence.get(contNode));
        }

        // 4.2 - Adding partial multipliers in total multipliers
        if (nodalTotalMultipliers.size() > 0) {
          ArrayList<Double> tempX = new ArrayList<Double>();
          ArrayList<Double> tempY = new ArrayList<Double>();
          ArrayList<Double> tempDevX1 = new ArrayList<Double>();
          ArrayList<Double> tempDevX2 = new ArrayList<Double>();
          ArrayList<Double> tempDevY1 = new ArrayList<Double>();
          ArrayList<Double> tempDevY2 = new ArrayList<Double>();
          for (int i = 0; i < nodalTotalMultipliers.get(0).size(); i++) {
            tempX.add(nodalTotalMultipliers.get(0).get(i));
            // tempY.add(nodalTotalMultipliers.get(1).get(i));
            tempDevX1.add(nodalTotalXDevMultipliers.get(0).get(i));
            // tempDevX2.add(nodalTotalXDevMultipliers.get(1).get(i));
            tempDevY1.add(nodalTotalYDevMultipliers.get(0).get(i));
            // tempDevY2.add(nodalTotalYDevMultipliers.get(1).get(i));
          }
          for (int i = 0; i < xDevMultipliers.get(0).size(); i++) {
            tempX.add(multipliers.get(0).get(i));
            // tempY.add(multipliers.get(1).get(i)); // !
            tempDevX1.add(xDevMultipliers.get(0).get(i));
            // tempDevX2.add(xDevMultipliers.get(1).get(i));
            tempDevY1.add(yDevMultipliers.get(0).get(i));
            // tempDevY2.add(yDevMultipliers.get(1).get(i));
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
          // nodalTotalMultipliers.add(1, multipliers.get(1));
          nodalTotalXDevMultipliers.add(0, xDevMultipliers.get(0));
          // nodalTotalXDevMultipliers.add(1, xDevMultipliers.get(1));
          nodalTotalYDevMultipliers.add(0, yDevMultipliers.get(0));
          // nodalTotalYDevMultipliers.add(1, yDevMultipliers.get(1));
        }
      }

      // 5 - Multiplica a particao da unidade pelos multiplicadores
      if (nodalTotalXDevMultipliers.size() > 0 && nodalTotalYDevMultipliers.size() > 0) {
        for (int countMultiplier = 0; countMultiplier < nodalTotalXDevMultipliers.get(0).size(); countMultiplier++) {
          double a = originalShapeFunction.getElement(contNode); // Nu
          double b = nodalTotalXDevMultipliers.get(0).get(countMultiplier); // u,x
          double c = puGlobalDerivedShapeFunction.getElement(0, contNode); // Nu,x
          double d = nodalTotalMultipliers.get(0).get(countMultiplier); // u
          double nextXDevShapeValue = (a * b) + (c * d);

          a = originalShapeFunction.getElement(contNode); // Nu
          b = nodalTotalYDevMultipliers.get(0).get(countMultiplier); // u,y
          c = puGlobalDerivedShapeFunction.getElement(1, contNode); // Nu,y
          d = nodalTotalMultipliers.get(0).get(countMultiplier); // u
          double nextYDevShapeValue = (a * b) + (c * d);

          newXDerivedShapeFunction0.add(nextXDevShapeValue);
          newYDerivedShapeFunction0.add(nextYDevShapeValue);

          // a = originalShapeFunction.getElement(contNode); // Nv
          // b = nodalTotalXDevMultipliers.get(1).get(countMultiplier); // v,x
          // c = puGlobalDerivedShapeFunction.getElement(0, contNode); // Nv,x
          // d = nodalTotalMultipliers.get(1).get(countMultiplier); // v
          // nextXDevShapeValue = (a * b) + (c * d);
          //
          // a = originalShapeFunction.getElement(contNode); // Nv
          // b = nodalTotalYDevMultipliers.get(1).get(countMultiplier); // v,y
          // c = puGlobalDerivedShapeFunction.getElement(1, contNode); // Nv,y
          // d = nodalTotalMultipliers.get(1).get(countMultiplier); // v
          // nextYDevShapeValue = (a * b) + (c * d);
          //
          // newXDerivedShapeFunction1.add(nextXDevShapeValue);
          // newYDerivedShapeFunction1.add(nextYDevShapeValue);
        }
      }
    }

    IMatrix d = new IMatrix(2, newXDerivedShapeFunction0.size());

    for (int i = 0; i < newXDerivedShapeFunction0.size(); i++) {
      d.setElement(0, i, newXDerivedShapeFunction0.get(i));
      // d.setElement(1, i, newXDerivedShapeFunction1.get(i));
      d.setElement(1, i, newYDerivedShapeFunction0.get(i)); // mudei de 2 p 1
      // d.setElement(3, i, newYDerivedShapeFunction1.get(i));
    }
    return d;
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evalueted in provided points.
   * 
   * @param g
   *          The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN
   *          The matrix containing nodal coordinates in cartesian system.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    return this.originalShape.getDerivedShapeFunction(g, cN);
  }

  // public IMatrix getGeometricDerivedShapeFunction(double[] g, IMatrix cN) {
  // return this.originalShape.getDerivedShapeFunction(g, cN);
  // }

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
   * @param element
   *          The current element.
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
   * @param originalShape
   *          The PU shape to be set.
   */
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cn) {
    return this.originalShape.getShapeFunction(g, cn);
  }

  // @Override
  // public IVector getGeometricShapeFunction(double[] g, IMatrix cn) {
  // return this.originalShape.getShapeFunction(g, cn);
  // }

  /**
   * Returns the original shape (PU shape from original FEM shape).
   * 
   * @return The OriginalShape (PU shape from original FEM shape).
   */
  public Shape getOriginalShape() {
    return this.originalShape;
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

}
