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
 * asymptotic field near to the crack tip in a cohesive model 
 * Suitable for 2-D problems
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

  private ArrayList<Double> initialPoint = new ArrayList<Double>();
  private double theta0; // distance between direction of the crack (in the
  // way of crack growing) and cartesian coordinate x
  // --> more information see pag 170 Finite Element
  // Analysis B. Szabo and I. Babuska 1991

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

    double f1 = r * Math.sin(theta);
    double f1I = rI * Math.sin(thetaI);
    double f2 = Math.pow(r, 1.5) * Math.sin(theta / 2);
    double f2I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2);
    double f3 = Math.pow(r, 2) * Math.sin(2 * theta);
    double f3I = Math.pow(rI, 2) * Math.sin(2 * thetaI);

    double phi1;
    double phi2;
    double phi3;
    double phiI1;
    double phiI2;
    double phiI3;

    // X Direction

    phi1 = f1 * cost - f1 * sent;
    phiI1 = f1I * cost - f1I * sent;
    phi2 = f2 * cost - f2 * sent;
    phiI2 = f2I * cost - f2I * sent;
    phi3 = f3 * cost - f3 * sent;
    phiI3 = f3I * cost - f3I * sent;

    ArrayList<Double> multipliersX = new ArrayList<Double>();

    // Normalizing and shifting respectively to nodal values

    if (phiI1 != 0) {
      phi1 = (phi1 / phiI1) - 1;
    }
    multipliersX.add(phi1);

    if (phiI2 != 0) {
      phi2 = (phi2 / phiI2) - 1;
    }
    multipliersX.add(phi2);

    if (phiI3 != 0) {
      phi3 = (phi3 / phiI3) - 1;
    }
    multipliersX.add(phi3);

    // Y Direction

    phi1 = f1 * sent + f1 * cost;
    phiI1 = f1I * sent + f1I * cost;
    phi2 = f2 * sent + f2 * cost;
    phiI2 = f2I * sent + f2I * cost;
    phi3 = f3 * sent + f3 * cost;
    phiI3 = f3I * sent + f3I * cost;

    ArrayList<Double> multipliersY = new ArrayList<Double>();

    // Normalizing and shifting respectively to nodal values

    if (phiI1 != 0) {
      phi1 = (phi1 / phiI1) - 1;
    }
    multipliersY.add(phi1);

    if (phiI2 != 0) {
      phi2 = (phi2 / phiI2) - 1;
    }
    multipliersY.add(phi2);

    if (phiI3 != 0) {
      phi3 = (phi3 / phiI3) - 1;
    }

    multipliersY.add(phi3);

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

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < ((-1) * Math.PI)) {
      theta = theta + 2 * Math.PI;
    }

    IVector nodalPointCoordsInGlobalCoords = new IVector(2);
    nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
    nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());

    double rI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2 * Math.PI;
    }

    // f1I, f2I, f3I --> function values at the nodes

    double f1I = rI * Math.sin(thetaI);
    double f2I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2);
    double f3I = Math.pow(rI, 2) * Math.sin(2 * thetaI);

    // Derivatives related to ksi

    double dr = ((a - x0) * cost + (b - y0) * sent) / r;
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    double df1Dksi = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    double df2Dksi = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
        + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    double df3Dksi = 2 * r * Math.sin(2 * theta) * dr + (Math.pow(r, 2) * 2) * Math.cos(2 * theta) * dtheta;

    // Derivatives related to eta

    dr = (-(a - x0) * sent + (b - y0) * cost) / r;
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    double df1Deta = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    double df2Deta = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
        + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    double df3Deta = 2 * r * Math.sin(2 * theta) * dr + (Math.pow(r, 2) * 2) * Math.cos(2 * theta) * dtheta;

    double phiI1 = 0;
    double phiI2 = 0;
    double phiI3 = 0;
    double dPHI1dx = 0;
    double dPHI2dx = 0;
    double dPHI3dx = 0;

    // X Direction

    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
    dPHI1dx = df1Dksi * Math.pow(cost, 2) + df1Deta * Math.pow(sent, 2) - (df1Deta + df1Dksi) * sent * cost;
    dPHI2dx = df2Dksi * Math.pow(cost, 2) + df2Deta * Math.pow(sent, 2) - (df2Deta + df2Dksi) * sent * cost;
    dPHI3dx = df3Dksi * Math.pow(cost, 2) + df3Deta * Math.pow(sent, 2) - (df3Deta + df3Dksi) * sent * cost;
    phiI1 = f1I * cost - f1I * sent;
    phiI2 = f2I * cost - f2I * sent;
    phiI3 = f3I * cost - f3I * sent;

    // Normalizing

    if (phiI1 != 0) {
      dPHI1dx = dPHI1dx / phiI1;
    }
    xDerivedMult1.add(dPHI1dx);

    if (phiI2 != 0) {
      dPHI2dx = dPHI2dx / phiI2;
    }
    xDerivedMult1.add(dPHI2dx);

    if (phiI3 != 0) {
      dPHI3dx = dPHI3dx / phiI3;
    }
    xDerivedMult1.add(dPHI3dx);

    // Y Direction

    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
    dPHI1dx = (df1Dksi - df1Deta) * (sent * cost) - df1Deta * Math.pow(sent, 2) + df1Dksi * Math.pow(cost, 2);
    dPHI2dx = (df2Dksi - df2Deta) * (sent * cost) - df2Deta * Math.pow(sent, 2) + df2Dksi * Math.pow(cost, 2);
    dPHI3dx = (df3Dksi - df3Deta) * (sent * cost) - df3Deta * Math.pow(sent, 2) + df3Dksi * Math.pow(cost, 2);
    phiI1 = phiI1 * sent + phiI1 * cost;
    phiI2 = phiI2 * sent + phiI2 * cost;
    phiI3 = phiI3 * sent + phiI3 * cost;

    // Normalizing

    if (phiI1 != 0) {
      dPHI1dx = dPHI1dx / phiI1;
    }
    xDerivedMult2.add(dPHI1dx);

    if (phiI2 != 0) {
      dPHI2dx = dPHI2dx / phiI2;
    }
    xDerivedMult2.add(dPHI2dx);

    if (phiI3 != 0) {
      dPHI3dx = dPHI3dx / phiI3;
    }
    xDerivedMult2.add(dPHI3dx);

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

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < ((-1) * Math.PI)) {
      theta = theta + 2 * Math.PI;
    }

    IVector nodalPointCoordsInGlobalCoords = new IVector(2);
    nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
    nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());

    double rI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2 * Math.PI;
    }

    // f1I, f2I, f3I --> function values at the nodes

    double f1I = rI * Math.sin(thetaI);
    double f2I = Math.pow(rI, 1.5) * Math.sin(thetaI / 2);
    double f3I = Math.pow(rI, 2) * Math.sin(2 * thetaI);

    // Derivatives related to ksi

    double dr = ((a - x0) * cost + (b - y0) * sent) / r;
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    double df1Dksi = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    double df2Dksi = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
        + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    double df3Dksi = 2 * r * Math.sin(2 * theta) * dr + (Math.pow(r, 2) * 2) * Math.cos(2 * theta) * dtheta;

    // Derivatives related to eta

    dr = (-(a - x0) * sent + (b - y0) * cost) / r;
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    double df1Deta = Math.sin(theta) * dr + (r) * Math.cos(theta) * dtheta;
    double df2Deta = 1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * dr
        + (Math.pow(r, 1.5) / 2) * Math.cos(theta / 2) * dtheta;
    double df3Deta = 2 * r * Math.sin(2 * theta) * dr + (Math.pow(r, 2) * 2) * Math.cos(2 * theta) * dtheta;

    double phiI1 = 0;
    double phiI2 = 0;
    double phiI3 = 0;
    double dPHI1dy = 0;
    double dPHI2dy = 0;
    double dPHI3dy = 0;

    // X Direction

    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();

    dPHI1dy = (df1Dksi - df1Deta) * (sent * cost) - df1Dksi * Math.pow(sent, 2) + df1Deta * Math.pow(cost, 2);
    dPHI2dy = (df2Dksi - df2Deta) * (sent * cost) - df2Dksi * Math.pow(sent, 2) + df2Deta * Math.pow(cost, 2);
    dPHI3dy = (df3Dksi - df3Deta) * (sent * cost) - df3Dksi * Math.pow(sent, 2) + df3Deta * Math.pow(cost, 2);

    phiI1 = f1I * cost - f1I * sent;
    phiI2 = f2I * cost - f2I * sent;
    phiI3 = f3I * cost - f3I * sent;

    // Normalizing

    if (phiI1 != 0) {
      dPHI1dy = dPHI1dy / phiI1;
    }
    yDerivedMult1.add(dPHI1dy);

    if (phiI2 != 0) {
      dPHI2dy = dPHI2dy / phiI2;
    }
    yDerivedMult1.add(dPHI2dy);

    if (phiI3 != 0) {
      dPHI3dy = dPHI3dy / phiI3;
    }
    yDerivedMult1.add(dPHI3dy);

    // Y Direction

    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();

    dPHI1dy = df1Deta * Math.pow(cost, 2) + df1Dksi * Math.pow(sent, 2) + (df1Deta + df1Dksi) * sent * cost;
    dPHI2dy = df2Deta * Math.pow(cost, 2) + df2Dksi * Math.pow(sent, 2) + (df2Deta + df2Dksi) * sent * cost;
    dPHI3dy = df3Deta * Math.pow(cost, 2) + df3Dksi * Math.pow(sent, 2) + (df3Deta + df3Dksi) * sent * cost;
    phiI1 = f1I * sent + f1I * cost;
    phiI2 = f2I * sent + f2I * cost;
    phiI3 = f3I * sent + f3I * cost;

    // Normalizing

    if (phiI1 != 0) {
      dPHI1dy = dPHI1dy / phiI1;
    }
    yDerivedMult2.add(dPHI1dy);

    if (phiI2 != 0) {
      dPHI2dy = dPHI2dy / phiI2;
    }
    yDerivedMult2.add(dPHI2dy);

    if (phiI3 != 0) {
      dPHI3dy = dPHI3dy / phiI3;
    }
    yDerivedMult2.add(dPHI3dy);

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

    // if (Math.abs(Math.abs(lx) - Math.abs(ly)) < 1E-10) {
    // if (ly >= 0) {
    // lx = Math.abs(lx);
    // } else {
    // lx = -Math.abs(lx);
    // }
    // //ly = lx;
    // }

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
    return 6;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    ArrayList<Double> enrichmentJump = new ArrayList<Double>();
    enrichmentJump.add(2 * r);
    enrichmentJump.add(2 * r);
    enrichmentJump.add(2 * Math.pow(r, 1.5));
    enrichmentJump.add(2 * Math.pow(r, 1.5));
    enrichmentJump.add(2 * Math.pow(r, 2));
    enrichmentJump.add(2 * Math.pow(r, 2));
    enrichmentJump.trimToSize();
    return enrichmentJump;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    return false;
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

}
