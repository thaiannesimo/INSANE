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
   * Polar coordinate r of an analysis point, measured relatively to the crack
   * tip.
   */

  private double r;

  /**
   * Polar coordinate theta of an analysis point, measured relatively to the
   * crack tip.
   */

  private double theta;

  /**
   * Arraylist that saves the value of all enrichment functions at a node
   */

  private ArrayList<Double> functionAtTheNode;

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

    double rP = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double thetaP = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    thetaP = thetaP - this.theta0;
    if (thetaP > Math.PI) {
      thetaP = thetaP - 2 * Math.PI;
    } else if (thetaP < -Math.PI) {
      thetaP = thetaP + 2 * Math.PI;
    }

    this.setR(rP);
    this.setTheta(thetaP);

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
    this.fillEnrichmentFunctionsArray(fI);
    this.functionAtTheNode = new ArrayList<Double>();
    this.setFunctionAtTheNode(rI, thetaI);

    // double f1 = r * Math.sin(theta);
    // double f1I = rI * Math.sin(thetaI);
    // double f2 = r * Math.cos(theta);
    // double f2I = rI * Math.cos(thetaI);
    // double f3 = Math.pow(r, 1.5) * Math.sin(theta / 2);
    // double f3I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2);
    // double f4 = Math.pow(r, 1.5) * Math.cos(theta / 2);
    // double f4I = Math.pow(rI, 1.5) * Math.cos(thetaI / 2);
    // double f5 = Math.pow(r, 1.5) * Math.sin(theta / 2) * Math.sin(theta);
    // double f5I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2) * Math.sin(thetaI);
    // double f6 = Math.pow(r, 1.5) * Math.cos(theta / 2) * Math.sin(theta);
    // double f6I = Math.pow(rI, 1.5) * Math.cos(thetaI / 2) * Math.sin(thetaI);
    // double f7 = Math.pow(r, 2.0);
    // double f7I = Math.pow(rI, 2.0);
    // double f8 = Math.pow(r, 2.0) * Math.sin(2 * theta);
    // double f8I = Math.pow(rI, 2.0) * Math.sin(2 * thetaI);
    // double f9 = Math.pow(r, 2.0) * Math.cos(2 * theta);
    // double f9I = Math.pow(rI, 2.0) * Math.cos(2 * thetaI);

    // double phi1;
    // double phi2;
    // double phi3;
    // double phi4;
    // double phi5;
    // double phi6;
    // double phi7;
    // double phi8;
    // double phi9;
    // double phiI1;
    // double phiI2;
    // double phiI3;
    // double phiI4;
    // double phiI5;
    // double phiI6;
    // double phiI7;
    // double phiI8;
    // double phiI9;

    ArrayList<Double> phiI = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    // phi1 = f1 * cost - f1 * sent;
    // phiI1 = f1I * cost - f1I * sent;
    // phi2 = f2 * cost - f2 * sent;
    // phiI2 = f2I * cost - f2I * sent;
    // phi3 = f3 * cost - f3 * sent;
    // phiI3 = f3I * cost - f3I * sent;
    // phi4 = f4 * cost - f4 * sent;
    // phiI4 = f4I * cost - f4I * sent;
    // phi5 = f5 * cost - f5 * sent;
    // phiI5 = f5I * cost - f5I * sent;
    // phi6 = f6 * cost - f6 * sent;
    // phiI6 = f6I * cost - f6I * sent;
    // phi7 = f7 * cost - f7 * sent;
    // phiI7 = f7I * cost - f7I * sent;
    // phi8 = f8 * cost - f8 * sent;
    // phiI8 = f8I * cost - f8I * sent;
    // phi9 = f9 * cost - f9 * sent;
    // phiI9 = f9I * cost - f9I * sent;

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, fI, phiI);
    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> multipliersX = new ArrayList<Double>();

    this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersX);

    // Normalizing and shifting respectively to nodal values

    // if (phiI1 != 0) {
    // phi1 = (phi1 / phiI1) - 1;
    // }
    // multipliersX.add(phi1);
    //
    // if (phiI2 != 0) {
    // phi2 = (phi2 / phiI2) - 1;
    // }
    // multipliersX.add(phi2);
    //
    // if (phiI3 != 0) {
    // phi3 = (phi3 / phiI3) - 1;
    // }
    // multipliersX.add(phi3);
    //
    // if (phiI4 != 0) {
    // phi4 = (phi4 / phiI4) - 1;
    // }
    // multipliersX.add(phi4);
    //
    // if (phiI5 != 0) {
    // phi5 = (phi5 / phiI5) - 1;
    // }
    // multipliersX.add(phi5);
    //
    // if (phiI6 != 0) {
    // phi6 = (phi6 / phiI6) - 1;
    // }
    // multipliersX.add(phi6);
    //
    // if (phiI7 != 0) {
    // phi7 = (phi7 / phiI7) - 1;
    // }
    // multipliersX.add(phi7);
    //
    // if (phiI8 != 0) {
    // phi8 = (phi8 / phiI8) - 1;
    // }
    // multipliersX.add(phi8);
    //
    // if (phiI9 != 0) {
    // phi9 = (phi9 / phiI9) - 1;
    // }
    // multipliersX.add(phi9);

    // Y Direction

    // phi1 = f1 * sent + f1 * cost;
    // phiI1 = f1I * sent + f1I * cost;
    // phi2 = f2 * sent + f2 * cost;
    // phiI2 = f2I * sent + f2I * cost;
    // phi3 = f3 * sent + f3 * cost;
    // phiI3 = f3I * sent + f3I * cost;
    // phi4 = f4 * sent + f4 * cost;
    // phiI4 = f4I * sent + f4I * cost;
    // phi5 = f5 * sent + f5 * cost;
    // phiI5 = f5I * sent + f5I * cost;
    // phi6 = f6 * sent + f6 * cost;
    // phiI6 = f6I * sent + f6I * cost;
    // phi7 = f7 * sent + f7 * cost;
    // phiI7 = f7I * sent + f7I * cost;
    // phi8 = f8 * sent + f8 * cost;
    // phiI8 = f8I * sent + f8I * cost;
    // phi9 = f9 * sent + f9 * cost;
    // phiI9 = f9I * sent + f9I * cost;

    phiI = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, fI, phiI);
    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode,
        phiIAtTheNode);

    ArrayList<Double> multipliersY = new ArrayList<Double>();

    this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersY);

    // Normalizing and shifting respectively to nodal values

    // if (phiI1 != 0) {
    // phi1 = (phi1 / phiI1) - 1;
    // }
    // multipliersY.add(phi1);
    //
    // if (phiI2 != 0) {
    // phi2 = (phi2 / phiI2) - 1;
    // }
    // multipliersY.add(phi2);
    //
    // if (phiI3 != 0) {
    // phi3 = (phi3 / phiI3) - 1;
    // }
    // multipliersY.add(phi3);
    //
    // if (phiI4 != 0) {
    // phi4 = (phi4 / phiI4) - 1;
    // }
    // multipliersY.add(phi4);
    //
    // if (phiI5 != 0) {
    // phi5 = (phi5 / phiI5) - 1;
    // }
    // multipliersY.add(phi5);
    //
    // if (phiI6 != 0) {
    // phi6 = (phi6 / phiI6) - 1;
    // }
    //
    // multipliersY.add(phi6);
    //
    // if (phiI7 != 0) {
    // phi7 = (phi7 / phiI7) - 1;
    // }
    // multipliersY.add(phi7);
    //
    // if (phiI8 != 0) {
    // phi8 = (phi8 / phiI8) - 1;
    // }
    // multipliersY.add(phi8);
    //
    // if (phiI9 != 0) {
    // phi9 = (phi9 / phiI9) - 1;
    // }
    // multipliersY.add(phi9);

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

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    double sent = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);

    // double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    // double theta =
    // this.geometricProperties(naturalCoordsInGlobalCoords).get(1);
    //
    // theta = theta - this.theta0;
    // if (theta > Math.PI) {
    // theta = theta - 2 * Math.PI;
    // } else if (theta < ((-1) * Math.PI)) {
    // theta = theta + 2 * Math.PI;
    // }
    //
//     IVector nodalPointCoordsInGlobalCoords = new IVector(2);
//     nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
//     nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());
//    
//     double rI =
//     this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
//     double thetaI =
//     this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);
//    
//     thetaI = thetaI - this.theta0;
//     if (thetaI > Math.PI) {
//     thetaI = thetaI - 2 * Math.PI;
//     } else if (thetaI < -Math.PI) {
//     thetaI = thetaI + 2 * Math.PI;
//     }
//    
//    
//    this.functionAtTheNode = new ArrayList<Double>();
//    this.setFunctionAtTheNode(rI, thetaI);
//    
    // // f1I, f2I, f3I, f4I, f5I, f6I --> function values at the nodes
    //
    // double f1I = rI * Math.sin(thetaI);
    // double f2I = rI * Math.cos(thetaI);
    // double f3I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2);
    // double f4I = Math.pow(rI, 1.5) * Math.cos(thetaI / 2);
    // double f5I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2) * Math.sin(thetaI);
    // double f6I = Math.pow(rI, 1.5) * Math.cos(thetaI / 2) * Math.sin(thetaI);
    // double f7I = Math.pow(rI, 2.0);
    // double f8I = Math.pow(rI, 2.0) * Math.sin(2 * thetaI);
    // double f9I = Math.pow(rI, 2.0) * Math.cos(2 * thetaI);

    ArrayList<Double> dfDr = new ArrayList<Double>();
    ArrayList<Double> dfDtheta = new ArrayList<Double>();

    this.fillEnrichmentFunctionsDerivativesArrays(dfDr, dfDtheta);

    ArrayList<Double> dfDksi = new ArrayList<Double>();
    ArrayList<Double> dfDeta = new ArrayList<Double>();

    // Derivatives related to ksi

    double dr = ((a - x0) * cost + (b - y0) * sent) / r;
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    // double df1Dksi = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    // double df2Dksi = Math.cos(theta) * dr - (r) * Math.sin(theta) * dtheta;
    // double df3Dksi = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
    // + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    // double df4Dksi = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * dr
    // - (Math.pow(r, 1.5) / 2) * Math.sin(theta / 2) * dtheta;
    // double df5Dksi = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) *
    // Math.cos(theta / 2)) * dtheta;
    // double df6Dksi = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) *
    // Math.sin(theta / 2)) * dtheta;
    // double df7Dksi = 2 * r * dr;
    // double df8Dksi = 2 * r * Math.sin(2 * theta) * dr + 2 * Math.pow(r, 2) *
    // Math.cos(2 * theta) * dtheta;
    // double df9Dksi = 2 * r * Math.cos(2 * theta) * dr - 2 * Math.pow(r, 2) *
    // Math.sin(2 * theta) * dtheta;

    for (int i = 0; i < dfDr.size(); i++) {
      dfDksi.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDksi.trimToSize();

    // Derivatives related to eta

    dr = (-(a - x0) * sent + (b - y0) * cost) / r;
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    // double df1Deta = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    // double df2Deta = Math.cos(theta) * dr - (r) * Math.sin(theta) * dtheta;
    // double df3Deta = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
    // + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    // double df4Deta = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * dr
    // - (Math.pow(r, 1.5) / 2) * Math.sin(theta / 2) * dtheta;
    // double df5Deta = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) *
    // Math.cos(theta / 2)) * dtheta;
    // double df6Deta = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) *
    // Math.sin(theta / 2)) * dtheta;
    // double df7Deta = 2 * r * dr;
    // double df8Deta = 2 * r * Math.sin(2 * theta) * dr + 2 * Math.pow(r, 2) *
    // Math.cos(2 * theta) * dtheta;
    // double df9Deta = 2 * r * Math.cos(2 * theta) * dr - 2 * Math.pow(r, 2) *
    // Math.sin(2 * theta) * dtheta;

    for (int i = 0; i < dfDr.size(); i++) {
      dfDeta.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDeta.trimToSize();

    // double phiI1 = 0;
    // double phiI2 = 0;
    // double phiI3 = 0;
    // double phiI4 = 0;
    // double phiI5 = 0;
    // double phiI6 = 0;
    // double phiI7 = 0;
    // double phiI8 = 0;
    // double phiI9 = 0;
    // double dPHI1dx = 0;
    // double dPHI2dx = 0;
    // double dPHI3dx = 0;
    // double dPHI4dx = 0;
    // double dPHI5dx = 0;
    // double dPHI6dx = 0;
    // double dPHI7dx = 0;
    // double dPHI8dx = 0;
    // double dPHI9dx = 0;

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

    // dPHI1dx = df1Dksi * Math.pow(cost, 2) + df1Deta * Math.pow(sent, 2) -
    // (df1Deta + df1Dksi) * sent * cost;
    // dPHI2dx = df2Dksi * Math.pow(cost, 2) + df2Deta * Math.pow(sent, 2) -
    // (df2Deta + df2Dksi) * sent * cost;
    // dPHI3dx = df3Dksi * Math.pow(cost, 2) + df3Deta * Math.pow(sent, 2) -
    // (df3Deta + df3Dksi) * sent * cost;
    // dPHI4dx = df4Dksi * Math.pow(cost, 2) + df4Deta * Math.pow(sent, 2) -
    // (df4Deta + df4Dksi) * sent * cost;
    // dPHI5dx = df5Dksi * Math.pow(cost, 2) + df5Deta * Math.pow(sent, 2) -
    // (df5Deta + df5Dksi) * sent * cost;
    // dPHI6dx = df6Dksi * Math.pow(cost, 2) + df6Deta * Math.pow(sent, 2) -
    // (df6Deta + df6Dksi) * sent * cost;
    // dPHI7dx = df7Dksi * Math.pow(cost, 2) + df7Deta * Math.pow(sent, 2) -
    // (df7Deta + df7Dksi) * sent * cost;
    // dPHI8dx = df8Dksi * Math.pow(cost, 2) + df8Deta * Math.pow(sent, 2) -
    // (df8Deta + df8Dksi) * sent * cost;
    // dPHI9dx = df9Dksi * Math.pow(cost, 2) + df9Deta * Math.pow(sent, 2) -
    // (df9Deta + df9Dksi) * sent * cost;
    // phiI1 = f1I * cost - f1I * sent;
    // phiI2 = f2I * cost - f2I * sent;
    // phiI3 = f3I * cost - f3I * sent;
    // phiI4 = f4I * cost - f4I * sent;
    // phiI5 = f5I * cost - f5I * sent;
    // phiI6 = f6I * cost - f6I * sent;
    // phiI7 = f7I * cost - f7I * sent;
    // phiI8 = f8I * cost - f8I * sent;
    // phiI9 = f9I * cost - f9I * sent;

    this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult1);

    // Normalizing

    // if (phiI1 != 0) {
    // dPHI1dx = dPHI1dx / phiI1;
    // }
    // xDerivedMult1.add(dPHI1dx);
    //
    // if (phiI2 != 0) {
    // dPHI2dx = dPHI2dx / phiI2;
    // }
    // xDerivedMult1.add(dPHI2dx);
    //
    // if (phiI3 != 0) {
    // dPHI3dx = dPHI3dx / phiI3;
    // }
    // xDerivedMult1.add(dPHI3dx);
    //
    // if (phiI4 != 0) {
    // dPHI4dx = dPHI4dx / phiI4;
    // }
    // xDerivedMult1.add(dPHI4dx);
    //
    // if (phiI5 != 0) {
    // dPHI5dx = dPHI5dx / phiI5;
    // }
    // xDerivedMult1.add(dPHI5dx);
    //
    // if (phiI6 != 0) {
    // dPHI6dx = dPHI6dx / phiI6;
    // }
    // xDerivedMult1.add(dPHI6dx);
    //
    // if (phiI7 != 0) {
    // dPHI7dx = dPHI7dx / phiI7;
    // }
    // xDerivedMult1.add(dPHI7dx);
    //
    // if (phiI8 != 0) {
    // dPHI8dx = dPHI8dx / phiI8;
    // }
    // xDerivedMult1.add(dPHI8dx);
    //
    // if (phiI9 != 0) {
    // dPHI9dx = dPHI9dx / phiI9;
    // }
    // xDerivedMult1.add(dPHI9dx);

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

    // dPHI1dx = (df1Dksi - df1Deta) * (sent * cost) - df1Deta * Math.pow(sent,
    // 2) + df1Dksi * Math.pow(cost, 2);
    // dPHI2dx = (df2Dksi - df2Deta) * (sent * cost) - df2Deta * Math.pow(sent,
    // 2) + df2Dksi * Math.pow(cost, 2);
    // dPHI3dx = (df3Dksi - df3Deta) * (sent * cost) - df3Deta * Math.pow(sent,
    // 2) + df3Dksi * Math.pow(cost, 2);
    // dPHI4dx = (df4Dksi - df4Deta) * (sent * cost) - df4Deta * Math.pow(sent,
    // 2) + df4Dksi * Math.pow(cost, 2);
    // dPHI5dx = (df5Dksi - df5Deta) * (sent * cost) - df5Deta * Math.pow(sent,
    // 2) + df5Dksi * Math.pow(cost, 2);
    // dPHI6dx = (df6Dksi - df6Deta) * (sent * cost) - df6Deta * Math.pow(sent,
    // 2) + df6Dksi * Math.pow(cost, 2);
    // dPHI7dx = (df7Dksi - df7Deta) * (sent * cost) - df7Deta * Math.pow(sent,
    // 2) + df7Dksi * Math.pow(cost, 2);
    // dPHI8dx = (df8Dksi - df8Deta) * (sent * cost) - df8Deta * Math.pow(sent,
    // 2) + df8Dksi * Math.pow(cost, 2);
    // dPHI9dx = (df9Dksi - df9Deta) * (sent * cost) - df9Deta * Math.pow(sent,
    // 2) + df9Dksi * Math.pow(cost, 2);
    // phiI1 = f1I * sent + f1I * cost;
    // phiI2 = f2I * sent + f2I * cost;
    // phiI3 = f3I * sent + f3I * cost;
    // phiI4 = f4I * sent + f4I * cost;
    // phiI5 = f5I * sent + f5I * cost;
    // phiI6 = f6I * sent + f6I * cost;
    // phiI7 = f7I * sent + f7I * cost;
    // phiI8 = f8I * sent + f8I * cost;
    // phiI9 = f9I * sent + f9I * cost;

    this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult2);

    // Normalizing

    // if (phiI1 != 0) {
    // dPHI1dx = dPHI1dx / phiI1;
    // }
    // xDerivedMult2.add(dPHI1dx);
    //
    // if (phiI2 != 0) {
    // dPHI2dx = dPHI2dx / phiI2;
    // }
    // xDerivedMult2.add(dPHI2dx);
    //
    // if (phiI3 != 0) {
    // dPHI3dx = dPHI3dx / phiI3;
    // }
    // xDerivedMult2.add(dPHI3dx);
    //
    // if (phiI4 != 0) {
    // dPHI4dx = dPHI4dx / phiI4;
    // }
    // xDerivedMult2.add(dPHI4dx);
    //
    // if (phiI5 != 0) {
    // dPHI5dx = dPHI5dx / phiI5;
    // }
    // xDerivedMult2.add(dPHI5dx);
    //
    // if (phiI6 != 0) {
    // dPHI6dx = dPHI6dx / phiI6;
    // }
    // xDerivedMult2.add(dPHI6dx);
    //
    // if (phiI7 != 0) {
    // dPHI7dx = dPHI7dx / phiI7;
    // }
    // xDerivedMult2.add(dPHI7dx);
    //
    // if (phiI8 != 0) {
    // dPHI8dx = dPHI8dx / phiI8;
    // }
    // xDerivedMult2.add(dPHI8dx);
    //
    // if (phiI9 != 0) {
    // dPHI9dx = dPHI9dx / phiI9;
    // }
    // xDerivedMult2.add(dPHI9dx);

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

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    double sent = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);

    // double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    // double theta =
    // this.geometricProperties(naturalCoordsInGlobalCoords).get(1);
    //
    // theta = theta - this.theta0;
    // if (theta > Math.PI) {
    // theta = theta - 2 * Math.PI;
    // } else if (theta < ((-1) * Math.PI)) {
    // theta = theta + 2 * Math.PI;
    // }
    //
//    IVector nodalPointCoordsInGlobalCoords = new IVector(2);
//    nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
//    nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());
//   
//    double rI =
//    this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
//    double thetaI =
//    this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);
//   
//    thetaI = thetaI - this.theta0;
//    if (thetaI > Math.PI) {
//    thetaI = thetaI - 2 * Math.PI;
//    } else if (thetaI < -Math.PI) {
//    thetaI = thetaI + 2 * Math.PI;
//    }
//   
//   
//   this.functionAtTheNode = new ArrayList<Double>();
//   this.setFunctionAtTheNode(rI, thetaI);
   
    // // f1I, f2I, f3I, f4I, f5I, f6I --> function values at the nodes
    //
    // double f1I = rI * Math.sin(thetaI);
    // double f2I = rI * Math.cos(thetaI);
    // double f3I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2);
    // double f4I = Math.pow(rI, 1.5) * Math.cos(thetaI / 2);
    // double f5I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2) * Math.sin(thetaI);
    // double f6I = Math.pow(rI, 1.5) * Math.cos(thetaI / 2) * Math.sin(thetaI);
    // double f7I = Math.pow(rI, 2.0);
    // double f8I = Math.pow(rI, 2.0) * Math.sin(2 * thetaI);
    // double f9I = Math.pow(rI, 2.0) * Math.cos(2 * thetaI);

    ArrayList<Double> dfDr = new ArrayList<Double>();
    ArrayList<Double> dfDtheta = new ArrayList<Double>();

    this.fillEnrichmentFunctionsDerivativesArrays(dfDr, dfDtheta);

    ArrayList<Double> dfDksi = new ArrayList<Double>();
    ArrayList<Double> dfDeta = new ArrayList<Double>();

    // Derivatives related to ksi

    double dr = ((a - x0) * cost + (b - y0) * sent) / r;
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    // double df1Dksi = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    // double df2Dksi = Math.cos(theta) * dr - (r) * Math.sin(theta) * dtheta;
    // double df3Dksi = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
    // + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    // double df4Dksi = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * dr
    // - (Math.pow(r, 1.5) / 2) * Math.sin(theta / 2) * dtheta;
    // double df5Dksi = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) *
    // Math.cos(theta / 2)) * dtheta;
    // double df6Dksi = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) *
    // Math.sin(theta / 2)) * dtheta;
    // double df7Dksi = 2 * r * dr;
    // double df8Dksi = 2 * r * Math.sin(2 * theta) * dr + 2 * Math.pow(r, 2) *
    // Math.cos(2 * theta) * dtheta;
    // double df9Dksi = 2 * r * Math.cos(2 * theta) * dr - 2 * Math.pow(r, 2) *
    // Math.sin(2 * theta) * dtheta;

    for (int i = 0; i < dfDr.size(); i++) {
      dfDksi.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDksi.trimToSize();

    // Derivatives related to eta

    dr = (-(a - x0) * sent + (b - y0) * cost) / r;
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    // double df1Deta = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    // double df2Deta = Math.cos(theta) * dr - (r) * Math.sin(theta) * dtheta;
    // double df3Deta = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
    // + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    // double df4Deta = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * dr
    // - (Math.pow(r, 1.5) / 2) * Math.sin(theta / 2) * dtheta;
    // double df5Deta = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) *
    // Math.cos(theta / 2)) * dtheta;
    // double df6Deta = 1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) *
    // Math.sin(theta) * dr + Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) *
    // Math.sin(theta / 2)) * dtheta;
    // double df7Deta = 2 * r * dr;
    // double df8Deta = 2 * r * Math.sin(2 * theta) * dr + 2 * Math.pow(r, 2) *
    // Math.cos(2 * theta) * dtheta;
    // double df9Deta = 2 * r * Math.cos(2 * theta) * dr - 2 * Math.pow(r, 2) *
    // Math.sin(2 * theta) * dtheta;

    for (int i = 0; i < dfDr.size(); i++) {
      dfDeta.add(dfDr.get(i) * dr + dfDtheta.get(i) * dtheta);
    }

    dfDeta.trimToSize();

    // double phiI1 = 0;
    // double phiI2 = 0;
    // double phiI3 = 0;
    // double phiI4 = 0;
    // double phiI5 = 0;
    // double phiI6 = 0;
    // double phiI7 = 0;
    // double phiI8 = 0;
    // double phiI9 = 0;
    // double dPHI1dy = 0;
    // double dPHI2dy = 0;
    // double dPHI3dy = 0;
    // double dPHI4dy = 0;
    // double dPHI5dy = 0;
    // double dPHI6dy = 0;
    // double dPHI7dy = 0;
    // double dPHI8dy = 0;
    // double dPHI9dy = 0;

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

    // dPHI1dy = (df1Dksi - df1Deta) * (sent * cost) - df1Dksi * Math.pow(sent,
    // 2) + df1Deta * Math.pow(cost, 2);
    // dPHI2dy = (df2Dksi - df2Deta) * (sent * cost) - df2Dksi * Math.pow(sent,
    // 2) + df2Deta * Math.pow(cost, 2);
    // dPHI3dy = (df3Dksi - df3Deta) * (sent * cost) - df3Dksi * Math.pow(sent,
    // 2) + df3Deta * Math.pow(cost, 2);
    // dPHI4dy = (df4Dksi - df4Deta) * (sent * cost) - df4Dksi * Math.pow(sent,
    // 2) + df4Deta * Math.pow(cost, 2);
    // dPHI5dy = (df5Dksi - df5Deta) * (sent * cost) - df5Dksi * Math.pow(sent,
    // 2) + df5Deta * Math.pow(cost, 2);
    // dPHI6dy = (df6Dksi - df6Deta) * (sent * cost) - df6Dksi * Math.pow(sent,
    // 2) + df6Deta * Math.pow(cost, 2);
    // dPHI7dy = (df7Dksi - df7Deta) * (sent * cost) - df7Dksi * Math.pow(sent,
    // 2) + df7Deta * Math.pow(cost, 2);
    // dPHI8dy = (df8Dksi - df8Deta) * (sent * cost) - df8Dksi * Math.pow(sent,
    // 2) + df8Deta * Math.pow(cost, 2);
    // dPHI9dy = (df9Dksi - df9Deta) * (sent * cost) - df9Dksi * Math.pow(sent,
    // 2) + df9Deta * Math.pow(cost, 2);

    // phiI1 = f1I * cost - f1I * sent;
    // phiI2 = f2I * cost - f2I * sent;
    // phiI3 = f3I * cost - f3I * sent;
    // phiI4 = f4I * cost - f4I * sent;
    // phiI5 = f5I * cost - f5I * sent;
    // phiI6 = f6I * cost - f6I * sent;
    // phiI7 = f7I * cost - f7I * sent;
    // phiI8 = f8I * cost - f8I * sent;
    // phiI9 = f9I * cost - f9I * sent;

    this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult1);

    // Normalizing

    // if (phiI1 != 0) {
    // dPHI1dy = dPHI1dy / phiI1;
    // }
    // yDerivedMult1.add(dPHI1dy);
    //
    // if (phiI2 != 0) {
    // dPHI2dy = dPHI2dy / phiI2;
    // }
    // yDerivedMult1.add(dPHI2dy);
    //
    // if (phiI3 != 0) {
    // dPHI3dy = dPHI3dy / phiI3;
    // }
    // yDerivedMult1.add(dPHI3dy);
    //
    // if (phiI4 != 0) {
    // dPHI4dy = dPHI4dy / phiI4;
    // }
    // yDerivedMult1.add(dPHI4dy);
    //
    // if (phiI5 != 0) {
    // dPHI5dy = dPHI5dy / phiI5;
    // }
    // yDerivedMult1.add(dPHI5dy);
    //
    // if (phiI6 != 0) {
    // dPHI6dy = dPHI6dy / phiI6;
    // }
    // yDerivedMult1.add(dPHI6dy);
    //
    // if (phiI7 != 0) {
    // dPHI7dy = dPHI7dy / phiI7;
    // }
    // yDerivedMult1.add(dPHI7dy);
    //
    // if (phiI8 != 0) {
    // dPHI8dy = dPHI8dy / phiI8;
    // }
    // yDerivedMult1.add(dPHI8dy);
    //
    // if (phiI9 != 0) {
    // dPHI9dy = dPHI9dy / phiI9;
    // }
    // yDerivedMult1.add(dPHI9dy);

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

    // dPHI1dy = df1Deta * Math.pow(cost, 2) + df1Dksi * Math.pow(sent, 2) +
    // (df1Deta + df1Dksi) * sent * cost;
    // dPHI2dy = df2Deta * Math.pow(cost, 2) + df2Dksi * Math.pow(sent, 2) +
    // (df2Deta + df2Dksi) * sent * cost;
    // dPHI3dy = df3Deta * Math.pow(cost, 2) + df3Dksi * Math.pow(sent, 2) +
    // (df3Deta + df3Dksi) * sent * cost;
    // dPHI4dy = df4Deta * Math.pow(cost, 2) + df4Dksi * Math.pow(sent, 2) +
    // (df4Deta + df4Dksi) * sent * cost;
    // dPHI5dy = df5Deta * Math.pow(cost, 2) + df5Dksi * Math.pow(sent, 2) +
    // (df5Deta + df5Dksi) * sent * cost;
    // dPHI6dy = df6Deta * Math.pow(cost, 2) + df6Dksi * Math.pow(sent, 2) +
    // (df6Deta + df6Dksi) * sent * cost;
    // dPHI7dy = df7Deta * Math.pow(cost, 2) + df7Dksi * Math.pow(sent, 2) +
    // (df7Deta + df7Dksi) * sent * cost;
    // dPHI8dy = df8Deta * Math.pow(cost, 2) + df8Dksi * Math.pow(sent, 2) +
    // (df8Deta + df8Dksi) * sent * cost;
    // dPHI9dy = df9Deta * Math.pow(cost, 2) + df9Dksi * Math.pow(sent, 2) +
    // (df9Deta + df9Dksi) * sent * cost;
    // phiI1 = f1I * sent + f1I * cost;
    // phiI2 = f2I * sent + f2I * cost;
    // phiI3 = f3I * sent + f3I * cost;
    // phiI4 = f4I * sent + f4I * cost;
    // phiI5 = f5I * sent + f5I * cost;
    // phiI6 = f6I * sent + f6I * cost;
    // phiI7 = f7I * sent + f7I * cost;
    // phiI8 = f8I * sent + f8I * cost;
    // phiI9 = f9I * sent + f9I * cost;
    
    this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult2);

    // Normalizing

//    if (phiI1 != 0) {
//      dPHI1dy = dPHI1dy / phiI1;
//    }
//    yDerivedMult2.add(dPHI1dy);
//
//    if (phiI2 != 0) {
//      dPHI2dy = dPHI2dy / phiI2;
//    }
//    yDerivedMult2.add(dPHI2dy);
//
//    if (phiI3 != 0) {
//      dPHI3dy = dPHI3dy / phiI3;
//    }
//    yDerivedMult2.add(dPHI3dy);
//
//    if (phiI4 != 0) {
//      dPHI4dy = dPHI4dy / phiI4;
//    }
//    yDerivedMult2.add(dPHI4dy);
//
//    if (phiI5 != 0) {
//      dPHI5dy = dPHI5dy / phiI5;
//    }
//    yDerivedMult2.add(dPHI5dy);
//
//    if (phiI6 != 0) {
//      dPHI6dy = dPHI6dy / phiI6;
//    }
//    yDerivedMult2.add(dPHI6dy);
//
//    if (phiI7 != 0) {
//      dPHI7dy = dPHI7dy / phiI7;
//    }
//    yDerivedMult2.add(dPHI7dy);
//
//    if (phiI8 != 0) {
//      dPHI8dy = dPHI8dy / phiI8;
//    }
//    yDerivedMult2.add(dPHI8dy);
//
//    if (phiI9 != 0) {
//      dPHI9dy = dPHI9dy / phiI9;
//    }
//    yDerivedMult2.add(dPHI9dy);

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

  public void fillEnrichmentFunctionsArray(ArrayList<Double> fI) {
    fI.add(this.r * Math.sin(this.theta));
    fI.add(this.r * Math.cos(this.theta));
    fI.add(Math.pow(this.r, 1.5) * Math.sin(this.theta / 2));
    fI.add(Math.pow(this.r, 1.5) * Math.cos(this.theta / 2));
    fI.add(Math.pow(this.r, 1.5) * Math.sin(this.theta / 2) * Math.sin(this.theta));
    fI.add(Math.pow(this.r, 1.5) * Math.cos(this.theta / 2) * Math.sin(this.theta));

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

  public void fillEnrichmentFunctionsDerivativesArrays(ArrayList<Double> dFdR, ArrayList<Double> dFdTheta) {

    dFdR.add(Math.sin(this.theta));
    dFdTheta.add(this.r * Math.cos(this.theta));
    dFdR.add(Math.cos(this.theta));
    dFdTheta.add(-this.r * Math.sin(this.theta));
    dFdR.add(1.5 * Math.pow(this.r, 0.5) * Math.sin(this.theta / 2));
    dFdTheta.add((Math.pow(this.r, 1.5) / 2) * Math.cos(this.theta / 2));
    dFdR.add(1.5 * Math.pow(this.r, 0.5) * Math.cos(this.theta / 2));
    dFdTheta.add(-(Math.pow(this.r, 1.5) / 2) * Math.sin(this.theta / 2));
    dFdR.add(1.5 * Math.pow(this.r, 0.5) * Math.sin(this.theta / 2) * Math.sin(this.theta));
    dFdTheta.add(Math.pow(this.r, 1.5)
        * (Math.cos(this.theta) * Math.sin(this.theta / 2) + (0.5) * Math.sin(this.theta) * Math.cos(this.theta / 2)));
    dFdR.add(1.5 * Math.pow(this.r, 0.5) * Math.cos(this.theta / 2) * Math.sin(this.theta));
    dFdTheta.add(Math.pow(this.r, 1.5)
        * (Math.cos(this.theta) * Math.cos(this.theta / 2) - (0.5) * Math.sin(this.theta) * Math.sin(this.theta / 2)));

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
    return 18;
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
   * @return r polar coordinate
   */

  public double getR() {
    return r;
  }

  /**
   * Set r polar coordinate value
   * 
   * @param r
   *          polar coordinate
   */

  public void setR(double r) {
    this.r = r;
  }

  /**
   * @return theta polar coordinate
   */

  public double getTheta() {
    return theta;
  }

  /**
   * Set theta polar coordinate value
   * 
   * @param theta
   *          polar coordinate angle
   */

  public void setTheta(double theta) {
    this.theta = theta;
  }

  public ArrayList<Double> getFunctionAtTheNode() {
    return functionAtTheNode;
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
