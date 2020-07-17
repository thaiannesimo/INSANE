package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class constituting a trigonometric functions basis used to represent the
 * asymptotic field near to the crack tip in a cohesive model. Suitable for 2-D
 * problems
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since January 2020
 * @see WANG, Y. and WAISMAN, H. An arc-length method for controlled cohesive
 *      crack propagation using high-order XFEM and Irwin's crack closure
 *      integral. Engineering Fracture Mechanics 199, p. 235-256, 2018.
 */

public class CohesiveCrackTipEnrichment extends EnrichmentType {

  /** The label of this Enrichment. */
  private String label;

  /** The discontinuity represented by this discontinuous enrichment. */

  private DiscontinuityByGfem discontinuity;

  // String that is supposed to differ cohesive crack propagation from LEFM
  // propagation; not sure if it is necessary on present code

  private String discontinuityType;

  /**
   * Crack tip coordinates point
   */

  private ArrayList<Double> initialPoint = new ArrayList<Double>();

  /**
   * Distance between direction of the crack (in the way of crack growing) and
   * cartesian coordinate x --> more information see pag 170 Finite Element
   * Analysis B. Szabo and I. Babuska 1991
   */

  private double theta0;

  /**
   * Arraylist that saves the value of all enrichment functions at a node
   */

  private ArrayList<Double> functionAtTheNode;

  /**
   * IPoint3d used to represent the intersection point of the crack line with an
   * elements edge. Used to allow numerical integration with triangular
   * subdivision.
   */

  private IPoint3d crackIntersectionPoint;

  @Override
  public String getLabel() {
    return this.label;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {

    IPoint3d firstPoint = null;
    IPoint3d secondPoint = null;
    // this.setCrackTipCoordsByElementKeys(firstPoint, secondPoint, element,
    // currentNode);

    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    IVector coordinates = new IVector(2);
    coordinates.setElement(0, xi);
    coordinates.setElement(1, yi);

    double rI = this.geometricProperties(coordinates).get(0);
    double thetaI = this.geometricProperties(coordinates).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < (-Math.PI)) {
      thetaI = thetaI + 2 * Math.PI;
    }

    ArrayList<Double> fI = new ArrayList<Double>();
    this.fillEnrichmentFunctionsArray(fI, r, theta);
    this.functionAtTheNode = new ArrayList<Double>();
    this.setFunctionAtTheNode(rI, thetaI);

    ArrayList<Double> phiI = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, fI, phiI);
    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> multipliersX = new ArrayList<Double>();

    this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersX);

    // Y Direction

    phiI = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, fI, phiI);
    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> multipliersY = new ArrayList<Double>();

    this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersY);

    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

    multipliers.add(multipliersX);
    multipliers.add(multipliersY);

    return multipliers;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);
    
    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    IVector coordinates = new IVector(2);
    coordinates.setElement(0, xi);
    coordinates.setElement(1, yi);

    double rI = this.geometricProperties(coordinates).get(0);
    double thetaI = this.geometricProperties(coordinates).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < (-Math.PI)) {
      thetaI = thetaI + 2 * Math.PI;
    }

    this.functionAtTheNode = new ArrayList<Double>();
    this.setFunctionAtTheNode(rI, thetaI);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    ArrayList<Double> dfDr = new ArrayList<Double>();
    ArrayList<Double> dfDtheta = new ArrayList<Double>();

    this.fillEnrichmentFunctionsDerivativesArrays(dfDr, dfDtheta, r, theta);

    ArrayList<Double> dfDksi = new ArrayList<Double>();
    ArrayList<Double> dfDeta = new ArrayList<Double>();

    // Derivatives related to ksi

    double dr = ((a - x0) * cost + (b - y0) * sent) / r;
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    for (int i = 0; i < dfDr.size(); i++) {
      dfDksi.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDksi.trimToSize();

    // Derivatives related to eta

    dr = (-(a - x0) * sent + (b - y0) * cost) / r;
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    for (int i = 0; i < dfDr.size(); i++) {
      dfDeta.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDeta.trimToSize();

    ArrayList<Double> dPhiIDx = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDx.add(dfDksi.get(i) * Math.pow(cost, 2) + dfDeta.get(i) * Math.pow(sent, 2)
          - (dfDeta.get(i) + dfDksi.get(i)) * sent * cost);
    }

    dPhiIDx.trimToSize();

    this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult1);

    // Y Direction

    dPhiIDx = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDx.add((dfDksi.get(i) - dfDeta.get(i)) * (sent * cost) - dfDeta.get(i) * Math.pow(sent, 2)
          + dfDksi.get(i) * Math.pow(cost, 2));
    }

    dPhiIDx.trimToSize();

    this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult2);

    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

    xDerivedMult.add(xDerivedMult1);
    xDerivedMult.add(xDerivedMult2);

    return xDerivedMult;

  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);
    
    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    IVector coordinates = new IVector(2);
    coordinates.setElement(0, xi);
    coordinates.setElement(1, yi);

    double rI = this.geometricProperties(coordinates).get(0);
    double thetaI = this.geometricProperties(coordinates).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < (-Math.PI)) {
      thetaI = thetaI + 2 * Math.PI;
    }

    this.functionAtTheNode = new ArrayList<Double>();
    this.setFunctionAtTheNode(rI, thetaI);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    ArrayList<Double> dfDr = new ArrayList<Double>();
    ArrayList<Double> dfDtheta = new ArrayList<Double>();

    this.fillEnrichmentFunctionsDerivativesArrays(dfDr, dfDtheta, r, theta);

    ArrayList<Double> dfDksi = new ArrayList<Double>();
    ArrayList<Double> dfDeta = new ArrayList<Double>();

    // Derivatives related to ksi

    double dr = ((a - x0) * cost + (b - y0) * sent) / r;
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    for (int i = 0; i < dfDr.size(); i++) {
      dfDksi.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDksi.trimToSize();

    // Derivatives related to eta

    dr = (-(a - x0) * sent + (b - y0) * cost) / r;
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    for (int i = 0; i < dfDr.size(); i++) {
      dfDeta.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDeta.trimToSize();

    ArrayList<Double> dPhiIDy = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDy.add((dfDksi.get(i) - dfDeta.get(i)) * (sent * cost) - dfDksi.get(i) * Math.pow(sent, 2)
          + dfDeta.get(i) * Math.pow(cost, 2));
    }

    dPhiIDy.trimToSize();

    this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult1);

    // Y Direction

    dPhiIDy = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDy.add(dfDeta.get(i) * Math.pow(cost, 2) + dfDksi.get(i) * Math.pow(sent, 2)
          + (dfDeta.get(i) + dfDksi.get(i)) * sent * cost);
    }

    dPhiIDy.trimToSize();

    this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult2);

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

    yDerivedMult.add(yDerivedMult1);
    yDerivedMult.add(yDerivedMult2);

    return yDerivedMult;

  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

    ArrayList<Double> zDerivedMult = new ArrayList<Double>();

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);

    double[] g = new double[3];
    g[0] = a;
    g[1] = b;
    g[2] = c;

    IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(g, localElement);

    double[] nodalDisplacementOnDouble = localElement.getStateVariables();
    IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
    for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
      nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
      nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
    }

    IMatrix derivedShapeFunctionZ = derivedShapeFunction.getRow2(2);

    IMatrix zDevMultMatrix = derivedShapeFunctionZ.mul2(nodalDisplacement);

    for (int i = 0; i < zDevMultMatrix.getNumCol(); i++) {
      zDerivedMult.set(i, zDevMultMatrix.getElement(0, i));
    }

    return zDerivedMult;
  }

  /**
   * @param coordinates
   *          coordinates.
   * @return list.
   */
  public ArrayList<Double> geometricProperties(IVector coordinates) {

    double r;
    double theta;

    double a = coordinates.getElement(0);
    double b = coordinates.getElement(1);

    double lx, ly;

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    lx = a - x0;
    ly = b - y0;

    double temp = Math.pow(lx, 2) + Math.pow(ly, 2);
    r = Math.sqrt(temp);

    if (r == 0) {
      theta = 0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0) {
        if (ly * lx < 0) {
          theta = 2 * Math.PI - theta; // quarto quadrante
        }
      } else if (lx < 0) {
        if (ly * lx > 0) {
          theta = 2 * Math.PI - theta; // terceiro quadrante
        }
      } else if (lx == 0) {
        if (ly < 0) {
          theta = 3 * Math.PI / 2; // terceiro quadrante
        }
      }
    }

    // storing r and theta at ArrayList
    ArrayList<Double> geoProp = new ArrayList<Double>();
    geoProp.add(r);
    geoProp.add(theta);

    return geoProp;
  }

  /**
   * Evaluates the enrichment functions values at the crack local system
   * 
   * @param fI
   *          ArrayList to be filled with those values
   */

  public void fillEnrichmentFunctionsArray(ArrayList<Double> fI, double r, double theta) {
    fI.add(r * Math.sin(theta));
    fI.add(r * Math.cos(theta));
    fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2));
    fI.add(Math.pow(r, 1.5) * Math.cos(theta / 2));
    fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2) * Math.sin(theta));
    fI.add(Math.pow(r, 1.5) * Math.cos(theta / 2) * Math.sin(theta));

    // If you would like to use the whole base of functions, excluding the
    // singular ones, uncomment the following lines

    // fI.add(Math.pow(this.r, 2.0));
    // fI.add(Math.pow(this.r, 2.0) * Math.sin(2 * this.theta));
    // fI.add(Math.pow(this.r, 2.0) * Math.cos(2 * this.theta));

    fI.trimToSize();

  }

  /**
   * Computes the enrichment functions derivatives values at the crack local
   * system
   * 
   * @param dFdR
   *          derivatives respectively to r
   * @param dFdTheta
   *          derivatives respectively to theta
   */

  public void fillEnrichmentFunctionsDerivativesArrays(ArrayList<Double> dFdR, ArrayList<Double> dFdTheta, double r, double theta) {

    dFdR.add(Math.sin(theta));
    dFdTheta.add(r * Math.cos(theta));
    dFdR.add(Math.cos(theta));
    dFdTheta.add(-r * Math.sin(theta));
    dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2));
    dFdTheta.add((Math.pow(r, 1.5) / 2) * Math.cos(theta / 2));
    dFdR.add(1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2));
    dFdTheta.add(-(Math.pow(r, 1.5) / 2) * Math.sin(theta / 2));
    dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * Math.sin(theta));
    dFdTheta.add(Math.pow(r, 1.5)
        * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) * Math.cos(theta / 2)));
    dFdR.add(1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * Math.sin(theta));
    dFdTheta.add(Math.pow(r, 1.5)
        * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) * Math.sin(theta / 2)));

    // If you would like to use the whole base of functions, excluding the
    // singular ones, uncomment the following lines

    // dFdR.add(2 * this.r);
    // dFdTheta.add(0.0);
    // dFdR.add(2 *this. r * Math.sin(2 * this.theta));
    // dFdTheta.add(2 * Math.pow(this.r, 2) * Math.cos(2 * this.theta));
    // dFdR.add(2 * this.r * Math.cos(2 * this.theta));
    // dFdTheta.add(- 2 * Math.pow(this.r, 2) * Math.sin(2 * this.theta));

    dFdR.trimToSize();
    dFdTheta.trimToSize();

  }

  /**
   * Evaluates the enrichment functions values at the node to be enriched
   * 
   * @param rI
   *          node polar coordinate, referred to the crack tip local system
   * @param thetaI
   *          node polar coordinate, referred to the crack tip local system
   */

  public void setFunctionAtTheNode(double rI, double thetaI) {

    this.functionAtTheNode.add(rI * Math.sin(thetaI));
    this.functionAtTheNode.add(rI * Math.cos(thetaI));
    this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2));
    this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.cos(thetaI / 2));
    this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2) * Math.sin(thetaI));
    this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.cos(thetaI / 2) * Math.sin(thetaI));

    // If you would like to use the whole base of functions, excluding the
    // singular ones, uncomment the following lines

    // this.functionAtTheNode.add(Math.pow(rI, 2.0));
    // this.functionAtTheNode.add(Math.pow(rI, 2.0) * Math.sin(2 * thetaI));
    // this.functionAtTheNode.add(Math.pow(rI, 2.0) * Math.cos(2 * thetaI));

    this.functionAtTheNode.trimToSize();

  }

  /**
   * This method makes the transformation of enrichment functions values from
   * local crack system to global cartesian system
   * 
   * @param direction
   *          1, for X direction, 2 for Y direction
   * @param cost
   *          the cosine of theta0
   * @param sent
   *          the sine of theta0
   * @param localFunctionsValues
   *          ArrayList with the local value of enrichment functions
   * @param globalFunctionsValues
   *          ArrayList with the global value of enrichment functions
   */

  public void turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(int direction, double cost, double sent,
      ArrayList<Double> localFunctionsValues, ArrayList<Double> globalFunctionsValues) {

    if (direction == 1) {
      for (int i = 0; i < localFunctionsValues.size(); i++) {
        globalFunctionsValues.add(localFunctionsValues.get(i) * cost - localFunctionsValues.get(i) * sent);
      }
    } else if ((direction == 2)) {
      for (int i = 0; i < localFunctionsValues.size(); i++) {
        globalFunctionsValues.add(localFunctionsValues.get(i) * sent + localFunctionsValues.get(i) * cost);
      }
    }
    globalFunctionsValues.trimToSize();

  }

  /**
   * This method normalizes the enrichment functions multipliers respectively to
   * their nodal values and the subtraction ensures that the enrichment function
   * will be zero at the node. This allows the direct prescription of Dirichlet
   * Boundary Conditions.
   * 
   * @param phiI
   *          ArrayList with enrichment functions values at the Gauss point
   * @param phiIAtTheNode
   *          ArrayList with enrichment functions values at the node
   * @param multipliers
   *          Enrichment multipliers
   */

  public void normalizeAndMakeFunctionZeroAtThetNode(ArrayList<Double> phiI, ArrayList<Double> phiIAtTheNode,
      ArrayList<Double> multipliers) {

    double phi = 0.0;
    for (int i = 0; i < phiI.size(); i++) {
      if (phiIAtTheNode.get(i) != 0) {
        phi = (phiI.get(i) / phiIAtTheNode.get(i)) - 1;
      } else {
        phi = phiI.get(i);
      }
      multipliers.add(phi);
    }
  }

  /**
   * This method normalizes the derivatives of enrichment functions multipliers
   * respectively to their nodal values. This is done to maintain the
   * consistency with the normalizeAndMakeFunctionZeroAtThetNode method.
   * 
   * @param dPhiI
   *          ArrayList with enrichment functions derivatives values at the
   *          Gauss point
   * @param phiIAtTheNode
   *          ArrayList with enrichment functions values at the node
   * @param derivedMultipliers
   *          X or Y Derived Enrichment multipliers
   */

  public void normalizeDerivatives(ArrayList<Double> dPhiI, ArrayList<Double> phiIAtTheNode,
      ArrayList<Double> derivedMultipliers) {

    double dPhi = 0.0;
    for (int i = 0; i < dPhiI.size(); i++) {
      if (phiIAtTheNode.get(i) != 0) {
        dPhi = (dPhiI.get(i) / phiIAtTheNode.get(i));
      } else {
        dPhi = dPhiI.get(i);
      }
      derivedMultipliers.add(dPhi);
    }
  }

  /**
   * @return theta0
   */
  public double getTheta0() {
    return theta0;
  }

  /**
   * @param theta0
   *          theta0
   */
  public void setTheta0(double theta0) {
    this.theta0 = theta0;
  }

  /**
   * @return initialPoint
   */
  public ArrayList<Double> getInitialPoint() {
    return initialPoint;
  }

  /**
   * @param initialPoint
   *          points.
   */
  public void setInitialPoint(ArrayList<Double> initialPoint) {
    this.initialPoint = initialPoint;
  }

  public void setCrackTipCoordsByElementKeys(IPoint3d firstPoint, IPoint3d secondPoint, Element e,
      ElementNode currentNode) {
    if (this.discontinuityType.equals("DiscontinuityByGfem")) {
      if (this.discontinuity.getElemDiscontinuity().contains(e)) {
        firstPoint = (IPoint3d) e.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
        secondPoint = (IPoint3d) e.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      } else {
        for (int i = 0; i < this.discontinuity.getElemDiscontinuity().size(); i++) {
          if (this.discontinuity.getElemDiscontinuity().get(i).getIncidence().contains(currentNode)) {
            firstPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
            secondPoint = (IPoint3d) this.discontinuity.getElemDiscontinuity().get(i)
                .getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
            break;
          }
        }
      }
    }

    // Recording: initial point is actually the crack tip point; we invert this
    // meaning in order to get theta0 correctly

    ArrayList<Double> initialPoint = new ArrayList<>();
    initialPoint.set(0, firstPoint.getX());
    initialPoint.set(1, firstPoint.getY());
    initialPoint.set(2, firstPoint.getZ());
    initialPoint.trimToSize();
    this.setInitialPoint(initialPoint);
    double[] secondPointCoordinates = { secondPoint.getX(), secondPoint.getY(), secondPoint.getZ() };
    IVector secondPointCoords = null;
    secondPointCoords.setVector(secondPointCoordinates);
    this.setTheta0(this.geometricProperties(secondPointCoords).get(1));

    // Once theta0 is correct, we can now set the right value of initialPoint

    initialPoint.set(0, secondPoint.getX());
    initialPoint.set(1, secondPoint.getY());
    initialPoint.set(2, secondPoint.getZ());
    initialPoint.trimToSize();
    this.setInitialPoint(initialPoint);

  }

  @Override
  public int getAddedDofs() {
    return 12;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    ArrayList<Double> enrichmentJump = new ArrayList<Double>();
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(2 * Math.pow(r, 1.5));
    enrichmentJump.add(2 * Math.pow(r, 1.5));
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.add(0.0);
    enrichmentJump.trimToSize();
    return enrichmentJump;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    return false;
  }


  /**
   * Enrichment function values computed at a node, in order to normalize
   * enrichment multipliers
   * 
   * @return functionAtTheNode
   */

  public ArrayList<Double> getFunctionAtTheNode() {
    return functionAtTheNode;
  }

  public IPoint3d getCrackIntersectionPoint() {
    return crackIntersectionPoint;
  }

  public void setCrackIntersectionPoint(IPoint3d crackIntersectionPoint) {
    this.crackIntersectionPoint = crackIntersectionPoint;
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
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    return xDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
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
    // TODO Auto-generated method stub

  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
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
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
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

}
