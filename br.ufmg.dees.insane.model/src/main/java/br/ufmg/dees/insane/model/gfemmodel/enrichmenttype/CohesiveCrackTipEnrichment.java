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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {

    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

    double r = 0.0;
    double theta = 0.0;

    // For kinks treatment

    double x, y, xt, yt, theta2, x2, y2;
    double m, aux1, aux = 0, alpha;
    IVector coordinates2 = new IVector(2);
    int size = ((GFemElementDiscreteCrack) element).getListOfCracks().size();

    if (size > 1) {

      x = naturalCoordsInGlobalCoords.getElement(0);
      y = naturalCoordsInGlobalCoords.getElement(1);
      xt = this.initialPoint.get(0);
      yt = this.initialPoint.get(1);

      if (((GFemElementDiscreteCrack) element).getListOfCracks().get(size - 1).isThisTheFirstCrackSegment()) {
        x2 = ((GFemElementDiscreteCrack) element).getListOfCracks().get(size - 1).getLastPoint().getX();
        y2 = ((GFemElementDiscreteCrack) element).getListOfCracks().get(size - 1).getLastPoint().getY();
      } else {
        x2 = ((GFemElementDiscreteCrack) element).getListOfCracks().get(size - 1).getFirstPoint().getX();
        y2 = ((GFemElementDiscreteCrack) element).getListOfCracks().get(size - 1).getFirstPoint().getY();
      }

      coordinates2.setElement(0, x2);
      coordinates2.setElement(1, y2);

      theta2 = ((GFemElementDiscreteCrack) element).getListOfCracks().get(size - 2).getTheta0();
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
      } else {

        double theta_r;

        // theta_r:

        theta_r = theta2 - theta0 + Math.PI;

        if (theta_r < 0) {
          theta_r = theta_r + 2 * Math.PI;
        }
        if (theta_r > 2 * Math.PI) {
          theta_r = theta_r - 2 * Math.PI;
        }

        // theta barra
        double theta_bar, Ca, Cb;
        Ca = (Math.PI / 2) / (3 * Math.PI / 2 - theta_r);
        Cb = (Math.PI / 2) / (theta_r - Math.PI / 2);

        if (alpha > theta_r) {
          theta_bar = Ca * (alpha - theta_r);
        } else {
          theta_bar = Cb * (alpha - theta_r);
        }

        // l e r barra
        double r_bar, l;
        l = Math.pow((Math.pow((x2 - xt), 2)) + (Math.pow((y2 - yt), 2)), 0.5);
        r_bar = Math.pow((Math.pow((x2 - x), 2)) + (Math.pow((y2 - y), 2)), 0.5);

        // x* e y*
        double x_new, y_new;
        x_new = -l - r_bar * Math.cos(theta_bar);
        y_new = -r_bar * Math.sin(theta_bar);

        r = Math.pow((Math.pow(x_new, 2) + Math.pow(y_new, 2)), 0.5);
        double gamma = Math.atan(y_new / x_new);

        theta = gamma + Math.PI;
      }

    } else {

      r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
      theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

      theta = theta - this.theta0;
    }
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
    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNode);

    ArrayList<Double> multipliersX = new ArrayList<Double>();

    this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersX);

    // Y Direction

    phiI = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, fI, phiI);
    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNode);

    ArrayList<Double> multipliersY = new ArrayList<Double>();

    this.normalizeAndMakeFunctionZeroAtThetNode(phiI, phiIAtTheNode, multipliersY);

    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

    multipliers.add(multipliersX);
    multipliers.add(multipliersY);

    return multipliers;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

    double r = 0.0;
    double theta = 0.0;

    double a, b, xt, yt, theta2, x2, y2;
    double m, aux1, aux = 0, alpha = 0.0, theta_bar = 0.0, Ca = 0.0, Cb = 0.0, theta_r = 0.0;
    IVector coordinates2 = new IVector(2);
    int size = ((GFemElementDiscreteCrack) localElement).getListOfCracks().size();

    if (size > 1) {

      a = naturalCoordsInGlobalCoords.getElement(0);
      b = naturalCoordsInGlobalCoords.getElement(1);
      xt = this.initialPoint.get(0);
      yt = this.initialPoint.get(1);

      if (((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).isThisTheFirstCrackSegment()) {
        x2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getLastPoint().getX();
        y2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getLastPoint().getY();
      } else {
        x2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getFirstPoint().getX();
        y2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getFirstPoint().getY();
      }

      coordinates2.setElement(0, x2);
      coordinates2.setElement(1, y2);

      theta2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 2).getTheta0();

      m = (b - y2) / (a - x2);
      aux1 = Math.atan(m);

      if ((a - x2) > 0.0) {
        aux = aux1;
      } else if ((a - x2) < 0) {
        aux = aux1 + Math.PI;
      } else if ((a - x2) == 0.0) {
        if (b < y2) {
          aux = -Math.PI / 2.0;
        } else {
          aux = Math.PI;
        }
      }

      alpha = aux - theta0;

      // r e theta:

      if (alpha >= (3.0 / 2.0) * Math.PI || alpha <= (Math.PI / 2.0)) { // SEM
                                                                        // CORRIGIR

        r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
        theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

        theta = theta - this.theta0;

        theta_r = Math.PI;
        Ca = 1;
        Cb = 1;
        theta_bar = (alpha - theta_r);

      } else { // CORRIGIDO:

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
        double r_bar, l;
        l = Math.pow((Math.pow((x2 - x0), 2)) + (Math.pow((y2 - y0), 2)), 0.5);
        r_bar = Math.pow((Math.pow((x2 - a), 2)) + (Math.pow((y2 - b), 2)), 0.5);

        // x* e y*
        double x_new, y_new;
        x_new = -l - r_bar * Math.cos(theta_bar);
        y_new = -r_bar * Math.sin(theta_bar);

        r = Math.pow((Math.pow(x_new, 2) + Math.pow(y_new, 2)), 0.5);
        double gamma = Math.atan(y_new / x_new);

        theta = gamma + Math.PI;

        // --------------------------------------------------------------------------------

      }
    } else {

      r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
      theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

      theta = theta - this.theta0;
    }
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

    a = naturalCoordsInGlobalCoords.getElement(0);
    b = naturalCoordsInGlobalCoords.getElement(1);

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
    if (size > 1) {
      double Ck;
      if (alpha > theta_r) {
        Ck = Ca;
      } else {
        Ck = Cb;
      }

      double mult1 = -Math.cos(theta_bar) * Math.cos(alpha) - Ck * Math.sin(theta_bar) * Math.sin(alpha);
      double mult2 = -Math.sin(theta_bar) * Math.cos(alpha) + Ck * Math.cos(theta_bar) * Math.sin(alpha);
      double mult3 = -Math.cos(theta_bar) * Math.sin(alpha) + Ck * Math.sin(theta_bar) * Math.cos(alpha);
      double mult4 = -Math.sin(theta_bar) * Math.sin(alpha) - Ck * Math.cos(theta_bar) * Math.cos(alpha);

      for (int i = 0; i < dfDksi.size(); i++) {
        dfDksi.set(i, mult1 * dfDksi.get(i) + mult2 * dfDeta.get(i));
        dfDeta.set(i, mult3 * dfDksi.get(i) + mult4 * dfDeta.get(i));
      }
    }

    // ----------------------------------------------------------------------------

    ArrayList<Double> dPhiIDx = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNode);

    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDx.add(dfDksi.get(i) * Math.pow(cost, 2) + dfDeta.get(i) * Math.pow(sent, 2) - (dfDeta.get(i) + dfDksi.get(i)) * sent * cost);
    }

    dPhiIDx.trimToSize();

    this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult1);

    // Y Direction

    dPhiIDx = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNode);

    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDx.add((dfDksi.get(i) - dfDeta.get(i)) * (sent * cost) - dfDeta.get(i) * Math.pow(sent, 2) + dfDksi.get(i) * Math.pow(cost, 2));
    }

    dPhiIDx.trimToSize();

    this.normalizeDerivatives(dPhiIDx, phiIAtTheNode, xDerivedMult2);

    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

    xDerivedMult.add(xDerivedMult1);
    xDerivedMult.add(xDerivedMult2);

    return xDerivedMult;

  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

    double r = 0.0;
    double theta = 0.0;

    double a, b, xt, yt, theta2, x2, y2;
    double m, aux1, aux = 0, alpha = 0.0, theta_bar = 0.0, Ca = 0.0, Cb = 0.0, theta_r = 0.0;
    IVector coordinates2 = new IVector(2);
    int size = ((GFemElementDiscreteCrack) localElement).getListOfCracks().size();

    if (size > 1) {

      a = naturalCoordsInGlobalCoords.getElement(0);
      b = naturalCoordsInGlobalCoords.getElement(1);
      xt = this.initialPoint.get(0);
      yt = this.initialPoint.get(1);

      if (((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).isThisTheFirstCrackSegment()) {
        x2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getLastPoint().getX();
        y2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getLastPoint().getY();
      } else {
        x2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getFirstPoint().getX();
        y2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 1).getFirstPoint().getY();
      }

      coordinates2.setElement(0, x2);
      coordinates2.setElement(1, y2);

      theta2 = ((GFemElementDiscreteCrack) localElement).getListOfCracks().get(size - 2).getTheta0();

      m = (b - y2) / (a - x2);
      aux1 = Math.atan(m);

      if ((a - x2) > 0.0) {
        aux = aux1;
      } else if ((a - x2) < 0) {
        aux = aux1 + Math.PI;
      } else if ((a - x2) == 0.0) {
        if (b < y2) {
          aux = -Math.PI / 2.0;
        } else {
          aux = Math.PI;
        }
      }

      alpha = aux - theta0;

      // r e theta:

      if (alpha >= (3.0 / 2.0) * Math.PI || alpha <= (Math.PI / 2.0)) { // SEM
                                                                        // CORRIGIR

        r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
        theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

        theta = theta - this.theta0;

        theta_r = Math.PI;
        Ca = 1;
        Cb = 1;
        theta_bar = (alpha - theta_r);

      } else { // CORRIGIDO:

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
        double r_bar, l;
        l = Math.pow((Math.pow((x2 - x0), 2)) + (Math.pow((y2 - y0), 2)), 0.5);
        r_bar = Math.pow((Math.pow((x2 - a), 2)) + (Math.pow((y2 - b), 2)), 0.5);

        // x* e y*
        double x_new, y_new;
        x_new = -l - r_bar * Math.cos(theta_bar);
        y_new = -r_bar * Math.sin(theta_bar);

        r = Math.pow((Math.pow(x_new, 2) + Math.pow(y_new, 2)), 0.5);
        double gamma = Math.atan(y_new / x_new);

        theta = gamma + Math.PI;

        // --------------------------------------------------------------------------------

      }
    } else {

      r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
      theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

      theta = theta - this.theta0;
    }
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

    a = naturalCoordsInGlobalCoords.getElement(0);
    b = naturalCoordsInGlobalCoords.getElement(1);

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
    if (size > 1) {
      double Ck;
      if (alpha > theta_r) {
        Ck = Ca;
      } else {
        Ck = Cb;
      }

      double mult1 = -Math.cos(theta_bar) * Math.cos(alpha) - Ck * Math.sin(theta_bar) * Math.sin(alpha);
      double mult2 = -Math.sin(theta_bar) * Math.cos(alpha) + Ck * Math.cos(theta_bar) * Math.sin(alpha);
      double mult3 = -Math.cos(theta_bar) * Math.sin(alpha) + Ck * Math.sin(theta_bar) * Math.cos(alpha);
      double mult4 = -Math.sin(theta_bar) * Math.sin(alpha) - Ck * Math.cos(theta_bar) * Math.cos(alpha);

      for (int i = 0; i < dfDksi.size(); i++) {
        dfDksi.set(i, mult1 * dfDksi.get(i) + mult2 * dfDeta.get(i));
        dfDeta.set(i, mult3 * dfDksi.get(i) + mult4 * dfDeta.get(i));
      }
    }

    // ----------------------------------------------------------------------------

    ArrayList<Double> dPhiIDy = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNode = new ArrayList<Double>();

    // X Direction

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNode);

    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDy.add((dfDksi.get(i) - dfDeta.get(i)) * (sent * cost) - dfDksi.get(i) * Math.pow(sent, 2) + dfDeta.get(i) * Math.pow(cost, 2));
    }

    dPhiIDy.trimToSize();

    this.normalizeDerivatives(dPhiIDy, phiIAtTheNode, yDerivedMult1);

    // Y Direction

    dPhiIDy = new ArrayList<Double>();
    phiIAtTheNode = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNode);

    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();

    for (int i = 0; i < dfDksi.size(); i++) {
      dPhiIDy.add(dfDeta.get(i) * Math.pow(cost, 2) + dfDksi.get(i) * Math.pow(sent, 2) + (dfDeta.get(i) + dfDksi.get(i)) * sent * cost);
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

  /**
   * Evaluates the enrichment functions values at the crack local system
   * 
   * @param fI ArrayList to be filled with those values
   */

  public void fillEnrichmentFunctionsArray(ArrayList<Double> fI, double r, double theta) {
    // fI.add(r * Math.sin(theta));
    // fI.add(r * Math.cos(theta));
    fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2));
    // fI.add(Math.pow(r, 1.5) * Math.cos(theta / 2));
    // fI.add(Math.pow(r, 1.5) * Math.sin(theta / 2) * Math.sin(theta));
    // fI.add(Math.pow(r, 1.5) * Math.cos(theta / 2) * Math.sin(theta));

    // If you would like to use the whole base of functions, excluding the
    // singular ones, uncomment the following lines

    // fI.add(Math.pow(r, 2.0));
    // fI.add(Math.pow(r, 2.0) * Math.sin(2 * theta));
    // fI.add(Math.pow(r, 2.0) * Math.cos(2 * theta));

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

    // dFdR.add(Math.sin(theta));
    // dFdTheta.add(r * Math.cos(theta));
    // dFdR.add(Math.cos(theta));
    // dFdTheta.add(-r * Math.sin(theta));
    dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2));
    dFdTheta.add((Math.pow(r, 1.5) / 2) * Math.cos(theta / 2));
    // dFdR.add(1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2));
    // dFdTheta.add(-(Math.pow(r, 1.5) / 2) * Math.sin(theta / 2));
    // dFdR.add(1.5 * Math.pow(r, 0.5) * Math.sin(theta / 2) * Math.sin(theta));
    // dFdTheta.add(Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.sin(theta / 2) + (0.5) * Math.sin(theta) *
    // Math.cos(theta / 2)));
    // dFdR.add(1.5 * Math.pow(r, 0.5) * Math.cos(theta / 2) * Math.sin(theta));
    // dFdTheta.add(Math.pow(r, 1.5)
    // * (Math.cos(theta) * Math.cos(theta / 2) - (0.5) * Math.sin(theta) *
    // Math.sin(theta / 2)));

    // If you would like to use the whole base of functions, excluding the
    // singular ones, uncomment the following lines

    // dFdR.add(2 * r);
    // dFdTheta.add(0.0);
    // dFdR.add(2 * r * Math.sin(2 * theta));
    // dFdTheta.add(2 * Math.pow(r, 2) * Math.cos(2 * theta));
    // dFdR.add(2 * r * Math.cos(2 * theta));
    // dFdTheta.add(- 2 * Math.pow(r, 2) * Math.sin(2 * theta));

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

    // this.functionAtTheNode.add(rI * Math.sin(thetaI));
    // this.functionAtTheNode.add(rI * Math.cos(thetaI));
    this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2));
    // this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.cos(thetaI / 2));
    // this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.sin(thetaI / 2) *
    // Math.sin(thetaI));
    // this.functionAtTheNode.add(Math.pow(rI, 1.5) * Math.cos(thetaI / 2) *
    // Math.sin(thetaI));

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
   * @param dPhiI ArrayList with enrichment functions derivatives values at the
   * Gauss point
   * @param phiIAtTheNode ArrayList with enrichment functions values at the node
   * @param derivedMultipliers X or Y Derived Enrichment multipliers
   */

  public void normalizeDerivatives(ArrayList<Double> dPhiI, ArrayList<Double> phiIAtTheNode, ArrayList<Double> derivedMultipliers) {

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
    // return 9;
    // return 6;
    return 1;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double xi = currentNode.getX();
    double yi = currentNode.getY();

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);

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

    ArrayList<Double> phiIAtTheNodeX = new ArrayList<Double>();
    ArrayList<Double> phiIAtTheNodeY = new ArrayList<Double>();

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(1, cost, sent, this.functionAtTheNode, phiIAtTheNodeX);

    this.turnLocalValuesofEnrichmentFunctionsIntoGlobalCoordinates(2, cost, sent, this.functionAtTheNode, phiIAtTheNodeY);

    double localJump = 2 * Math.pow(r, 1.5);

    double globalJumpX = localJump * cost - localJump * sent;
    double globalJumpY = localJump * cost + localJump * sent;

    ArrayList<Double> enrichmentJump = new ArrayList<Double>();
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    enrichmentJump.add(globalJumpX / phiIAtTheNodeX.get(0));
    enrichmentJump.add(globalJumpY / phiIAtTheNodeY.get(0));
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);

    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    // enrichmentJump.add(0.0);
    enrichmentJump.trimToSize();
    return enrichmentJump;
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

}
