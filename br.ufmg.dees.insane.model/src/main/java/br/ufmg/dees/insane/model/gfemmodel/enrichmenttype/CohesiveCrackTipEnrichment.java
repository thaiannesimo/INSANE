package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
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
 * crack propagation using high-order XFEM and Irwin's crack closure integral.
 * Engineering Fracture Mechanics 199, p. 235-256, 2018.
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
   * subdivision. (provisory)
   */

  private IPoint3d crackIntersectionPoint;

  /**
   * Number of basis functions used to construct the enrichment
   */
  private int numberOfFunctions;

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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {

    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    ArrayList<Double> multipliersX = new ArrayList<Double>();
    ArrayList<Double> multipliersY = new ArrayList<Double>();

    // Restrained enrichment

    if (!this.discontinuity.isThisTheFirstCrackSegment() && !this.discontinuity.isThisTheLastCrackSegment()) {
      for (int i = 0; i < this.getAddedDofs(); i++) {
        multipliersX.add(0.0);
        multipliersY.add(0.0);
      }
      multipliers.add(multipliersX);
      multipliers.add(multipliersY);

      return multipliers;

    } else {

      double xi = currentNode.getX();
      double yi = currentNode.getY();

      double cost = Math.cos(this.theta0);
      double sent = Math.sin(this.theta0);

      ArrayList<Double> geoPropKink = this.geometricPropertiesForKinksTreatment(naturalCoordsInGlobalCoords, 1);

      if (geoPropKink.size() > 2) {
        this.checkReMapping(geoPropKink, null, null, null, null, null);
      }

      double r = geoPropKink.get(0);
      double theta = geoPropKink.get(1);

      if (theta > Math.PI) {
        theta = theta - 2 * Math.PI;
      } else if (theta < -Math.PI) {
        theta = theta + 2 * Math.PI;
      }

      IVector coordinates = new IVector(2);
      coordinates.setElement(0, xi);
      coordinates.setElement(1, yi);

      ArrayList<Double> geoPropKinkNode = this.geometricPropertiesForKinksTreatment(coordinates, 1);

      if (geoPropKinkNode.size() > 2) {
        this.checkReMapping(geoPropKinkNode, null, null, null, null, null);
      }

      double rI = geoPropKinkNode.get(0);
      double thetaI = geoPropKinkNode.get(1);

      // double rI = this.geometricProperties(coordinates).get(0);
      // double thetaI = this.geometricProperties(coordinates).get(1);
      //
      // thetaI = thetaI - this.theta0;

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
      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNode);

      this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersX);

      // Y Direction

      phiI = new ArrayList<Double>();
      phiIAtTheNode = new ArrayList<Double>();

      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, fI, phiI);
      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNode);

      this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersY);

      multipliers.add(multipliersX);
      multipliers.add(multipliersY);

      return multipliers;
    }
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();

    if (!this.discontinuity.isThisTheFirstCrackSegment() && !this.discontinuity.isThisTheLastCrackSegment()) {
      for (int i = 0; i < this.getAddedDofs(); i++) {
        xDerivedMult1.add(0.0);
        xDerivedMult2.add(0.0);
      }
      xDerivedMult.add(xDerivedMult1);
      xDerivedMult.add(xDerivedMult2);

      return xDerivedMult;

    } else {

      double x0 = initialPoint.get(0);
      double y0 = initialPoint.get(1);

      double xi = currentNode.getX();
      double yi = currentNode.getY();

      double cost = Math.cos(this.theta0);
      double sent = Math.sin(this.theta0);

      ArrayList<Double> alpha = new ArrayList<Double>();
      ArrayList<Double> theta_r = new ArrayList<Double>();
      ArrayList<Double> theta_bar = new ArrayList<Double>();
      ArrayList<Double> Ca = new ArrayList<Double>();
      ArrayList<Double> Cb = new ArrayList<Double>();

      ArrayList<Double> geoPropKink = this.geometricPropertiesForKinksTreatment(naturalCoordsInGlobalCoords, 1);

      if (geoPropKink.size() > 2) {
        alpha.add(geoPropKink.get(2));
        theta_r.add(geoPropKink.get(3));
        theta_bar.add(geoPropKink.get(4));
        Ca.add(geoPropKink.get(5));
        Cb.add(geoPropKink.get(6));
        alpha.trimToSize();
        theta_r.trimToSize();
        theta_bar.trimToSize();
        Ca.trimToSize();
        Cb.trimToSize();
        this.checkReMapping(geoPropKink, alpha, theta_r, theta_bar, Ca, Cb);
      }

      double r = geoPropKink.get(0);
      double theta = geoPropKink.get(1);

      if (theta > Math.PI) {
        theta = theta - 2 * Math.PI;
      } else if (theta < -Math.PI) {
        theta = theta + 2 * Math.PI;
      }

      IVector coordinates = new IVector(2);
      coordinates.setElement(0, xi);
      coordinates.setElement(1, yi);

      ArrayList<Double> geoPropKinkNode = this.geometricPropertiesForKinksTreatment(coordinates, 1);

      if (geoPropKinkNode.size() > 2) {
        this.checkReMapping(geoPropKinkNode, null, null, null, null, null);
      }

      double rI = geoPropKinkNode.get(0);
      double thetaI = geoPropKinkNode.get(1);

      // double rI = this.geometricProperties(coordinates).get(0);
      // double thetaI = this.geometricProperties(coordinates).get(1);
      //
      // thetaI = thetaI - this.theta0;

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

      double rAux = 0.0;

      // Preventing NaN

      if (r == 0) {
        rAux = 1e-10;
      } else {
        rAux = r;
      }

      double dr = ((a - x0) * cost + (b - y0) * sent) / rAux;
      double dTheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(rAux, 2);

      for (int i = 0; i < dfDr.size(); i++) {
        dfDksi.add(dfDr.get(i) * dr + dfDtheta.get(i) * dTheta);
      }

      dfDksi.trimToSize();

      // Derivatives related to eta

      dr = (-(a - x0) * sent + (b - y0) * cost) / rAux;
      dTheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(rAux, 2);

      for (int i = 0; i < dfDr.size(); i++) {
        dfDeta.add(dfDr.get(i) * dr + dfDtheta.get(i) * dTheta);
      }

      dfDeta.trimToSize();

      // CORRIGINDO--------------------------------------
      if (geoPropKink.size() > 2) {
        this.correctDerivativesForMapping(dfDksi, dfDeta, alpha, theta_r, theta_bar, Ca, Cb);
      }

      // ----------------------------------------------------------------------------

      ArrayList<Double> dPhiIDx = new ArrayList<Double>();
      ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

      // X Direction

      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNode);

      for (int i = 0; i < dfDksi.size(); i++) {
        dPhiIDx.add(dfDksi.get(i) * Math.pow(cost, 2) + dfDeta.get(i) * Math.pow(sent, 2) - (dfDeta.get(i) + dfDksi.get(i)) * sent * cost);
      }

      dPhiIDx.trimToSize();

      this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult1);

      // Y Direction

      dPhiIDx = new ArrayList<Double>();
      phiIAtTheNode = new ArrayList<Double>();

      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNode);

      for (int i = 0; i < dfDksi.size(); i++) {
        dPhiIDx.add((dfDksi.get(i) - dfDeta.get(i)) * (sent * cost) - dfDeta.get(i) * Math.pow(sent, 2) + dfDksi.get(i) * Math.pow(cost, 2));
      }

      dPhiIDx.trimToSize();

      this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult2);

      xDerivedMult.add(xDerivedMult1);
      xDerivedMult.add(xDerivedMult2);

      return xDerivedMult;
    }

  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();

    if (!this.discontinuity.isThisTheFirstCrackSegment() && !this.discontinuity.isThisTheLastCrackSegment()) {
      for (int i = 0; i < this.getAddedDofs(); i++) {
        yDerivedMult1.add(0.0);
        yDerivedMult2.add(0.0);
      }
      yDerivedMult.add(yDerivedMult1);
      yDerivedMult.add(yDerivedMult2);

      return yDerivedMult;

    } else {

      double x0 = initialPoint.get(0);
      double y0 = initialPoint.get(1);

      double xi = currentNode.getX();
      double yi = currentNode.getY();

      double cost = Math.cos(this.theta0);
      double sent = Math.sin(this.theta0);

      ArrayList<Double> alpha = new ArrayList<Double>();
      ArrayList<Double> theta_r = new ArrayList<Double>();
      ArrayList<Double> theta_bar = new ArrayList<Double>();
      ArrayList<Double> Ca = new ArrayList<Double>();
      ArrayList<Double> Cb = new ArrayList<Double>();

      ArrayList<Double> geoPropKink = this.geometricPropertiesForKinksTreatment(naturalCoordsInGlobalCoords, 1);

      if (geoPropKink.size() > 2) {
        alpha.add(geoPropKink.get(2));
        theta_r.add(geoPropKink.get(3));
        theta_bar.add(geoPropKink.get(4));
        Ca.add(geoPropKink.get(5));
        Cb.add(geoPropKink.get(6));
        alpha.trimToSize();
        theta_r.trimToSize();
        theta_bar.trimToSize();
        Ca.trimToSize();
        Cb.trimToSize();
        this.checkReMapping(geoPropKink, alpha, theta_r, theta_bar, Ca, Cb);
      }

      double r = geoPropKink.get(0);
      double theta = geoPropKink.get(1);

      if (theta > Math.PI) {
        theta = theta - 2 * Math.PI;
      } else if (theta < -Math.PI) {
        theta = theta + 2 * Math.PI;
      }

      IVector coordinates = new IVector(2);
      coordinates.setElement(0, xi);
      coordinates.setElement(1, yi);

      ArrayList<Double> geoPropKinkNode = this.geometricPropertiesForKinksTreatment(coordinates, 1);

      if (geoPropKinkNode.size() > 2) {
        this.checkReMapping(geoPropKinkNode, null, null, null, null, null);
      }

      double rI = geoPropKinkNode.get(0);
      double thetaI = geoPropKinkNode.get(1);

      // double rI = this.geometricProperties(coordinates).get(0);
      // double thetaI = this.geometricProperties(coordinates).get(1);
      //
      // thetaI = thetaI - this.theta0;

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

      double rAux = 0.0;

      // Preventing NaN

      if (r == 0) {
        rAux = 1e-10;
      } else {
        rAux = r;
      }

      double dr = ((a - x0) * cost + (b - y0) * sent) / rAux;
      double dTheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(rAux, 2);

      for (int i = 0; i < dfDr.size(); i++) {
        dfDksi.add(dfDr.get(i) * dr + dfDtheta.get(i) * dTheta);
      }

      dfDksi.trimToSize();

      // Derivatives related to eta

      dr = (-(a - x0) * sent + (b - y0) * cost) / rAux;
      dTheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(rAux, 2);

      for (int i = 0; i < dfDr.size(); i++) {
        dfDeta.add(dfDr.get(i) * dr + dfDtheta.get(i) * dTheta);
      }

      dfDeta.trimToSize();

      // CORRIGINDO--------------------------------------

      if (geoPropKink.size() > 2) {
        this.correctDerivativesForMapping(dfDksi, dfDeta, alpha, theta_r, theta_bar, Ca, Cb);
      }

      // ----------------------------------------------------------------------------

      ArrayList<Double> dPhiIDy = new ArrayList<Double>();
      ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

      // X Direction

      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNode);

      for (int i = 0; i < dfDksi.size(); i++) {
        dPhiIDy.add((dfDksi.get(i) - dfDeta.get(i)) * (sent * cost) - dfDksi.get(i) * Math.pow(sent, 2) + dfDeta.get(i) * Math.pow(cost, 2));
      }

      dPhiIDy.trimToSize();

      this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult1);

      // Y Direction

      dPhiIDy = new ArrayList<Double>();
      phiIAtTheNode = new ArrayList<Double>();

      this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNode);

      for (int i = 0; i < dfDksi.size(); i++) {
        dPhiIDy.add(dfDeta.get(i) * Math.pow(cost, 2) + dfDksi.get(i) * Math.pow(sent, 2) + (dfDeta.get(i) + dfDksi.get(i)) * sent * cost);
      }

      dPhiIDy.trimToSize();

      this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult2);

      yDerivedMult.add(yDerivedMult1);
      yDerivedMult.add(yDerivedMult2);

      return yDerivedMult;
    }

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
   * @param coordinates coordinates.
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

      double tolerance = 2.0E-6;

      // Preventing errors in adjustment due to zero representation

      if (Math.abs(lx) < tolerance) {
        lx = 0.0;
      }
      if (Math.abs(ly) < tolerance) {
        ly = 0.0;
      }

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

  public ArrayList<Double> geometricPropertiesForKinksTreatment(IVector naturalCoordsInGlobalCoords, int k) {

    double x, y, xt, yt, theta2, x2, y2;
    double m, aux1, aux = 0, alpha;
    IVector coordinates2 = new IVector(2);
    double r, theta, r_bar, l;
    ArrayList<Double> geoPropKink = new ArrayList<Double>();
    Element elmAux = new GFemElementDiscreteCrack();
    double theta_r, Ca, Cb, theta_bar;

    ArrayList<Element> elmDiscontinuity = this.discontinuity.getElemDiscontinuity();
    if (elmDiscontinuity.size() > 1) {
      if (this.discontinuity.isThisTheFirstCrackSegment()) {
        elmAux = elmDiscontinuity.get(0);
      } else if (this.discontinuity.isThisTheLastCrackSegment()) {
        elmAux = elmDiscontinuity.get(1);
      }
    } else {
      elmAux = elmDiscontinuity.get(0);
    }

    int size = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().size();

    if (size > 1) {

      x = naturalCoordsInGlobalCoords.getElement(0);
      y = naturalCoordsInGlobalCoords.getElement(1);
      xt = this.initialPoint.get(0);
      yt = this.initialPoint.get(1);

      double xn_1;
      double yn_1;

      if (((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - 1).isThisTheFirstCrackSegment()) {
        x2 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getLastPoint().getX();
        y2 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getLastPoint().getY();
        xn_1 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getFirstPoint().getX();
        yn_1 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getFirstPoint().getY();
      } else {
        x2 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getFirstPoint().getX();
        y2 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getFirstPoint().getY();
        xn_1 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getLastPoint().getX();
        yn_1 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k).getLastPoint().getY();
      }

      // x2 = this.previousInitialPoint.get(0);
      // y2 = this.previousInitialPoint.get(1);

      coordinates2.setElement(0, x2);
      coordinates2.setElement(1, y2);

      theta2 = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().get(size - k - 1).getTheta0();
      // theta2 = this.previousTheta0;
      m = (y - y2) / (x - x2);
      aux1 = Math.atan(m);

      if ((x - x2) > 0.0) {
        aux = aux1;
      } else if ((x - x2) < 0) {
        aux = aux1 + Math.PI;
      } else if ((x - x2) == 0.0) {
        if (y < y2) {
          aux = -Math.PI / 2.0;
        } else {
          aux = Math.PI;
        }
      }

      alpha = aux - theta0;

      if (alpha < 0.0) {
        alpha = alpha + 2.0 * Math.PI;
      }
      if (alpha > 2.0 * Math.PI) {
        alpha = alpha - 2.0 * Math.PI;
      }

      if (alpha >= (3.0 / 2.0) * Math.PI || alpha <= (Math.PI / 2.0)) {

        r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
        theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

        theta = theta - this.theta0;

        theta_r = Math.PI;
        Ca = 1;
        Cb = 1;
        theta_bar = (alpha - theta_r);
        r_bar = Math.pow((Math.pow((x2 - x), 2)) + (Math.pow((y2 - y), 2)), 0.5);
        l = Math.pow((Math.pow((x2 - xt), 2)) + (Math.pow((y2 - yt), 2)), 0.5);
        double l_Aux = Math.pow((Math.pow((xn_1 - x2), 2)) + (Math.pow((yn_1 - y2), 2)), 0.5);

        geoPropKink.add(r);
        geoPropKink.add(theta);
        geoPropKink.add(alpha);
        geoPropKink.add(theta_r);
        geoPropKink.add(theta_bar);
        geoPropKink.add(Ca);
        geoPropKink.add(Cb);
        geoPropKink.add(r_bar);
        geoPropKink.add(x);
        geoPropKink.add(y);
        geoPropKink.add(l_Aux);
        geoPropKink.add((double) size);
        geoPropKink.trimToSize();
      } else {

        // theta_r:

        theta_r = theta2 - theta0 + Math.PI;

        if (theta_r < 0) {
          theta_r = theta_r + 2 * Math.PI;
        }
        if (theta_r > 2 * Math.PI) {
          theta_r = theta_r - 2 * Math.PI;
        }

        // theta barra
        Ca = (Math.PI / 2) / (3 * Math.PI / 2 - theta_r);
        Cb = (Math.PI / 2) / (theta_r - Math.PI / 2);

        if (alpha > theta_r) {
          theta_bar = Ca * (alpha - theta_r);
        } else {
          theta_bar = Cb * (alpha - theta_r);
        }

        // l e r barra
        l = Math.pow((Math.pow((x2 - xt), 2)) + (Math.pow((y2 - yt), 2)), 0.5);
        r_bar = Math.pow((Math.pow((x2 - x), 2)) + (Math.pow((y2 - y), 2)), 0.5);
        double l_Aux = Math.pow((Math.pow((xn_1 - x2), 2)) + (Math.pow((yn_1 - y2), 2)), 0.5);

        // x* e y*
        double x_new, y_new;
        x_new = -l - r_bar * Math.cos(theta_bar);
        y_new = -r_bar * Math.sin(theta_bar);

        r = Math.pow((Math.pow(x_new, 2) + Math.pow(y_new, 2)), 0.5);
        double gamma = Math.atan(y_new / x_new);

        theta = gamma + Math.PI;

        geoPropKink.add(r);
        geoPropKink.add(theta);
        geoPropKink.add(alpha);
        geoPropKink.add(theta_r);
        geoPropKink.add(theta_bar);
        geoPropKink.add(Ca);
        geoPropKink.add(Cb);
        geoPropKink.add(r_bar);
        geoPropKink.add(x_new + x);
        geoPropKink.add(y_new + y);
        geoPropKink.add(l_Aux);
        geoPropKink.add((double) size);
        geoPropKink.trimToSize();
      }

    } else {

      r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
      theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

      theta = theta - this.theta0;

      geoPropKink.add(r);
      geoPropKink.add(theta);
      geoPropKink.trimToSize();
    }

    return geoPropKink;
  }

  public void checkReMapping(ArrayList<Double> geoPropKink, ArrayList<Double> alpha, ArrayList<Double> theta_r, ArrayList<Double> thetaBar, ArrayList<Double> Ca, ArrayList<Double> Cb) {
    boolean stop = false;
    double r_bar = geoPropKink.get(7);
    double theta_bar = geoPropKink.get(4);
    int k = 1;
    while (!stop) {
      if (Math.abs(r_bar * Math.cos(theta_bar)) < geoPropKink.get(10)) {
        stop = true;
        break;
      } else {
        k++;
        double size = geoPropKink.get(11);
        if (k == size) {
          stop = true;
          break;
        }
        IVector newCoords = new IVector(2);
        newCoords.setElement(0, geoPropKink.get(8));
        newCoords.setElement(1, geoPropKink.get(9));
        geoPropKink = this.geometricPropertiesForKinksTreatment(newCoords, k);
        r_bar = geoPropKink.get(7);
        theta_bar = geoPropKink.get(4);
        // For derivatives
        if (alpha != null) {
          alpha.add(geoPropKink.get(2));
          theta_r.add(geoPropKink.get(3));
          thetaBar.add(geoPropKink.get(4));
          Ca.add(geoPropKink.get(5));
          Cb.add(geoPropKink.get(6));
        }
      }
    }
  }

  public void correctDerivativesForMapping(ArrayList<Double> dfDksi, ArrayList<Double> dfDeta, ArrayList<Double> alpha, ArrayList<Double> theta_r, ArrayList<Double> thetaBar, ArrayList<Double> Ca,
      ArrayList<Double> Cb) {
    Element elmAux = new GFemElementDiscreteCrack();

    ArrayList<Element> elmDiscontinuity = this.discontinuity.getElemDiscontinuity();
    if (elmDiscontinuity.size() > 1) {
      if (this.discontinuity.isThisTheFirstCrackSegment()) {
        elmAux = elmDiscontinuity.get(0);
      } else if (this.discontinuity.isThisTheLastCrackSegment()) {
        elmAux = elmDiscontinuity.get(1);
      }
    } else {
      elmAux = elmDiscontinuity.get(0);
    }

    int size = ((GFemElementDiscreteCrack) elmAux).getListOfCracks().size();
    if (size > 1) {
      double Ck;
      double alphaI = alpha.get(0);
      double theta_rI = theta_r.get(0);
      double theta_barI = thetaBar.get(0);
      double CaI = Ca.get(0);
      double CbI = Cb.get(0);
      if (alphaI > theta_rI) {
        Ck = CaI;
      } else {
        Ck = CbI;
      }

      double mult1 = -Math.cos(theta_barI) * Math.cos(alphaI) - Ck * Math.sin(theta_barI) * Math.sin(alphaI);
      double mult2 = -Math.sin(theta_barI) * Math.cos(alphaI) + Ck * Math.cos(theta_barI) * Math.sin(alphaI);
      double mult3 = -Math.cos(theta_barI) * Math.sin(alphaI) + Ck * Math.sin(theta_barI) * Math.cos(alphaI);
      double mult4 = -Math.sin(theta_barI) * Math.sin(alphaI) - Ck * Math.cos(theta_barI) * Math.cos(alphaI);

      if (alpha.size() == 1) {

        for (int i = 0; i < dfDksi.size(); i++) {
          dfDksi.set(i, mult1 * dfDksi.get(i) + mult2 * dfDeta.get(i));
          dfDeta.set(i, mult3 * dfDksi.get(i) + mult4 * dfDeta.get(i));
        }
      } else {
        double[][] aux = { { mult1, mult2 }, { mult3, mult4 } };
        IMatrix correctionMatrix = new IMatrix(aux);
        for (int i = 1; i < alpha.size(); i++) {
          alphaI = alpha.get(i);
          theta_rI = theta_r.get(i);
          theta_barI = thetaBar.get(i);
          CaI = Ca.get(i);
          CbI = Cb.get(i);
          if (alphaI > theta_rI) {
            Ck = CaI;
          } else {
            Ck = CbI;
          }

          mult1 = -Math.cos(theta_barI) * Math.cos(alphaI) - Ck * Math.sin(theta_barI) * Math.sin(alphaI);
          mult2 = -Math.sin(theta_barI) * Math.cos(alphaI) + Ck * Math.cos(theta_barI) * Math.sin(alphaI);
          mult3 = -Math.cos(theta_barI) * Math.sin(alphaI) + Ck * Math.sin(theta_barI) * Math.cos(alphaI);
          mult4 = -Math.sin(theta_barI) * Math.sin(alphaI) - Ck * Math.cos(theta_barI) * Math.cos(alphaI);

          double[][] aux2 = { { mult1, mult2 }, { mult3, mult4 } };
          IMatrix correctionMatrixI = new IMatrix(aux2);
          correctionMatrix.mul(correctionMatrixI);
        }
        double finalMult1 = correctionMatrix.getElement(0, 0);
        double finalMult2 = correctionMatrix.getElement(0, 1);
        double finalMult3 = correctionMatrix.getElement(1, 0);
        double finalMult4 = correctionMatrix.getElement(1, 1);
        for (int i = 0; i < dfDksi.size(); i++) {
          dfDksi.set(i, finalMult1 * dfDksi.get(i) + finalMult2 * dfDeta.get(i));
          dfDeta.set(i, finalMult3 * dfDksi.get(i) + finalMult4 * dfDeta.get(i));
        }
      }
    }
  }

  /**
   * Evaluates the enrichment functions values at the crack local system
   * 
   * @param fI ArrayList to be filled with those values
   */

  public void fillEnrichmentFunctionsArray(ArrayList<Double> fI, double r, double theta) {

    if (this.getAddedDofs() == 1) {
      fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2));
    } else {
      fI.add(r * Math.sin(theta));
      fI.add(r * Math.cos(theta));
      fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2));
      fI.add(Math.pow(r, 1.5) * Math.cos(theta / 2));
      fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2) * Math.sin(theta));
      fI.add(Math.pow(r, 1.5) * Math.cos(theta / 2) * Math.sin(theta));
      if (this.getAddedDofs() == 9) { // If you would like to use the whole base
                                      // of functions, excluding the
        // singular ones

        fI.add(Math.pow(r, 2.0));
        fI.add(Math.pow(r, 2.0) * Math.sin(2 * theta));
        fI.add(Math.pow(r, 2.0) * Math.cos(2 * theta));
      }
    }

    fI.trimToSize();

  }

  /**
   * Computes the enrichment functions derivatives values at the crack local
   * system
   * 
   * @param dFdR derivatives respectively to r
   * @param dFdTheta derivatives respectively to theta
   */

  public void fillEnrichmentFunctionsDerivativesArrays(ArrayList<Double> dFdR, ArrayList<Double> dFdTheta, double r, double theta) {

    if (this.getAddedDofs() == 1) {
      dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2));
      dFdTheta.add((Math.pow(r, 1.5) / 2) * Math.cos(theta / 2));
    } else {
      dFdR.add(Math.sin(theta));
      dFdTheta.add(r * Math.cos(theta));
      dFdR.add(Math.cos(theta));
      dFdTheta.add(-r * Math.sin(theta));
      dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2));
      dFdTheta.add((Math.pow(r, 1.5) / 2) * Math.cos(theta / 2));
      dFdR.add(1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2));
      dFdTheta.add(-(Math.pow(r, 1.5) / 2) * Math.sin(theta / 2));
      dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * Math.sin(theta));
      dFdTheta.add(Math.pow(r, 1.5) * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) * Math.cos(theta / 2)));
      dFdR.add(1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * Math.sin(theta));
      dFdTheta.add(Math.pow(r, 1.5) * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) * Math.sin(theta / 2)));
      if (this.getAddedDofs() == 9) {
        // If you would like to use the whole base
        // of functions, excluding the
        // singular ones

        dFdR.add(2 * r);
        dFdTheta.add(0.0);
        dFdR.add(2 * r * Math.sin(2 * theta));
        dFdTheta.add(2 * Math.pow(r, 2) * Math.cos(2 * theta));
        dFdR.add(2 * r * Math.cos(2 * theta));
        dFdTheta.add(-2 * Math.pow(r, 2) * Math.sin(2 * theta));
      }
    }

    dFdR.trimToSize();
    dFdTheta.trimToSize();

  }

  /**
   * Evaluates the enrichment functions values at the node to be enriched
   * 
   * @param rI node polar coordinate, referred to the crack tip local system
   * @param thetaI node polar coordinate, referred to the crack tip local system
   */

  public void setFunctionAtTheNode(double rI, double thetaI) {

    if (this.getAddedDofs() == 1) {
      this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2));
    } else {
      this.functionAtTheNode.add(rI * Math.sin(thetaI));
      this.functionAtTheNode.add(rI * Math.cos(thetaI));
      this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2));
      this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.cos(thetaI / 2));
      this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2) * Math.sin(thetaI));
      this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.cos(thetaI / 2) * Math.sin(thetaI));
      if (this.getAddedDofs() == 9) {

        // If you would like to use the whole base
        // of functions, excluding the
        // singular ones

        this.functionAtTheNode.add(Math.pow(rI, 2.0));
        this.functionAtTheNode.add(Math.pow(rI, 2.0) * Math.sin(2 * thetaI));
        this.functionAtTheNode.add(Math.pow(rI, 2.0) * Math.cos(2 * thetaI));
      }
    }

    this.functionAtTheNode.trimToSize();

  }

  /**
   * This method makes the transformation of enrichment functions values from
   * local crack system to global cartesian system
   * 
   * @param direction 1, for X direction, 2 for Y direction
   * @param cost the cosine of theta0
   * @param sent the sine of theta0
   * @param localFunctionsValues ArrayList with the local value of enrichment
   * functions
   * @param globalFunctionsValues ArrayList with the global value of enrichment
   * functions
   */

  public void turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(int direction, double cost, double sent, ArrayList<Double> localFunctionsValues, ArrayList<Double> globalFunctionsValues) {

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
   * @param phiI ArrayList with enrichment functions values at the Gauss point
   * @param phiIAtTheNode ArrayList with enrichment functions values at the node
   * @param multipliers Enrichment multipliers
   */

  public void normalizeAndMakeFunctionZeroAtThetNode(ArrayList<Double> phiI, ArrayList<Double> phiIAtTheNode, ArrayList<Double> multipliers) {

    double phi = 0.0;
    for (int i = 0; i < phiI.size(); i++) {
      if (phiIAtTheNode.get(i) != 0) {
        // phi = (phiI.get(i) / phiIAtTheNode.get(i)) - 1;
        phi = phiI.get(i) - phiIAtTheNode.get(i);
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
   * @param dPhiI ArrayList with enrichment functions derivatives values at the
   * Gauss point
   * @param phiIAtTheNode ArrayList with enrichment functions values at the node
   * @param derivedMultipliers X or Y Derived Enrichment multipliers
   */

  public void normalizeDerivatives(ArrayList<Double> dPhiI, ArrayList<Double> phiIAtTheNode, ArrayList<Double> derivedMultipliers) {

    double dPhi = 0.0;
    for (int i = 0; i < dPhiI.size(); i++) {
      if (phiIAtTheNode.get(i) != 0) {
        // dPhi = (dPhiI.get(i) / phiIAtTheNode.get(i));
        dPhi = dPhiI.get(i);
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
   * @param theta0 theta0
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
   * @param initialPoint points.
   */
  public void setInitialPoint(ArrayList<Double> initialPoint) {
    this.initialPoint = initialPoint;
  }

  public void setInitialPoint(IPoint3d crackTip) {
    this.initialPoint = new ArrayList<Double>();
    this.initialPoint.add(crackTip.getX());
    this.initialPoint.add(crackTip.getY());
    this.initialPoint.add(crackTip.getZ());
    this.initialPoint.trimToSize();
  }

  @Override
  public int getAddedDofs() {
    int addedDofs = 0;
    if (this.numberOfFunctions == 1) {
      addedDofs = 1;
    } else if (this.numberOfFunctions == 6) {
      addedDofs = 6;
    } else if (this.numberOfFunctions == 9) {
      addedDofs = 9;
    }
    return addedDofs;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {

    ArrayList<Double> enrichmentJump = new ArrayList<Double>();

    if (!this.discontinuity.isThisTheFirstCrackSegment() && !this.discontinuity.isThisTheLastCrackSegment()) {
      for (int i = 0; i < this.getAddedDofs() * 2; i++) {
        enrichmentJump.add(0.0);
      }
      enrichmentJump.trimToSize();
      return enrichmentJump;

    } else {

      ArrayList<Double> geoPropKink = this.geometricPropertiesForKinksTreatment(naturalCoordsInGlobalCoords, 1);

      if (geoPropKink.size() > 2) {
        this.checkReMapping(geoPropKink, null, null, null, null, null);
      }

      double r = geoPropKink.get(0);
      double xi = currentNode.getX();
      double yi = currentNode.getY();

      double cost = Math.cos(this.theta0);
      double sent = Math.sin(this.theta0);

      IVector coordinates = new IVector(2);
      coordinates.setElement(0, xi);
      coordinates.setElement(1, yi);

      // ArrayList<Double> geoPropKinkNode =
      // this.geometricPropertiesForKinksTreatment(coordinates, 1);
      //
      // if (geoPropKinkNode.size() > 2) {
      // this.checkReMapping(geoPropKinkNode, null, null, null, null, null);
      // }
      //
      // double rI = geoPropKinkNode.get(0);
      // double thetaI = geoPropKinkNode.get(1);

      // double rI = this.geometricProperties(coordinates).get(0);
      // double thetaI = this.geometricProperties(coordinates).get(1);
      //
      // thetaI = thetaI - this.theta0;

      // if (thetaI > Math.PI) {
      // thetaI = thetaI - 2 * Math.PI;
      // } else if (thetaI < (-Math.PI)) {
      // thetaI = thetaI + 2 * Math.PI;
      // }
      //
      // this.functionAtTheNode = new ArrayList<Double>();
      // this.setFunctionAtTheNode(rI, thetaI);

      // ArrayList<Double> phiIAtTheNodeX = new ArrayList<Double>();
      // ArrayList<Double> phiIAtTheNodeY = new ArrayList<Double>();
      //
      // this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost,
      // sent, this.functionAtTheNode, phiIAtTheNodeX);
      //
      // this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost,
      // sent, this.functionAtTheNode, phiIAtTheNodeY);

      double localJump = 2 * Math.pow(r, 1.5);

      double globalJumpX = localJump * cost - localJump * sent;
      double globalJumpY = localJump * cost + localJump * sent;

      if (this.getAddedDofs() == 1) {
        enrichmentJump.add(globalJumpX);
        enrichmentJump.add(globalJumpY);
      } else {

        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(globalJumpX);
        enrichmentJump.add(globalJumpY);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        enrichmentJump.add(0.0);
        if (this.getAddedDofs() == 9) {
          enrichmentJump.add(0.0);
          enrichmentJump.add(0.0);
          enrichmentJump.add(0.0);
          enrichmentJump.add(0.0);
          enrichmentJump.add(0.0);
          enrichmentJump.add(0.0);
        }
      }
      enrichmentJump.trimToSize();
      return enrichmentJump;
    }
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    return true;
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

  public DiscontinuityByGfem getDiscontinuity() {
    return discontinuity;
  }

  public void setDiscontinuity(DiscontinuityByGfem discontinuity) {
    this.discontinuity = discontinuity;
    this.discontinuityType = "DiscontinuityByGfem";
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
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

  public int getNumberOfFunctions() {
    return numberOfFunctions;
  }

  public void setNumberOfFunctions(int numberOfFunctions) {
    this.numberOfFunctions = numberOfFunctions;
  }

  @Override
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

}
