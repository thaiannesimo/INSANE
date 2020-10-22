package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing branch functions (functions with a singularity at r=0).
 * See "Error estimation for crack simulations using the XFEM" by Prange et al
 * (2012).
 * 
 * @author Gabriela Fonseca
 * @since October 2020
 */
public class BranchFunctionsEnrichment extends EnrichmentType {

  // BEGIN ATTRIBUTES

  /**
   * The label of this enrichment function
   */
  private String label;

  /**
   * The crack tip coordinates
   */
  private IPoint3d crackTip = new IPoint3d();

  /**
   * Angle between the direction of the crack and cartesian coordinate x (see
   * "Finite Element Analysis" by B. Szabo and I. Babuska (1991)
   */
  private double theta0;

  // END ATTRIBUTES

  // BEGIN CONSTRUCTORS

  /**
   * The default constructor
   */
  public BranchFunctionsEnrichment() {

  }

  /**
   * The constructor
   */
  public BranchFunctionsEnrichment(IPoint3d crackTip, double theta0) {
    this.crackTip = crackTip;
    this.theta0 = theta0;

  }

  // END CONSTRUCTORS

  // BEGIN METHODS

  /**
   * Returns the function g for mode I.
   * 
   * @see "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the Stable Generalized/Extended Finite Element Method",
   *      by Lins et al. 2019
   * @param d Indentifies the stress component: 1 for sigma_xx, 2 for sigma_yy
   *          and 3 for sigma_xy
   * @param cartesianCoords the cartesian coordinates of the gauss point.
   */
  public double getG1(int d, IVector cartesianCoords, Node node) {

    double g1 = 0.0;

    // ArrayList<Double> polarCoordinates =
    // this.getPolarCoordinates(cartesianCoords);
    ArrayList<Double> polarCoordinates = this.geometricProperties(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    // Getting the coordinates of the current node:
    IVector coordinatesNode = new IVector(2);
    coordinatesNode.setElement(0, node.getX());
    coordinatesNode.setElement(1, node.getY());

    // ArrayList<Double> polarCoordinatesNode =
    // this.getPolarCoordinates(coordinatesNode);
    ArrayList<Double> polarCoordinatesNode = this.geometricProperties(coordinatesNode);

    double rNode = polarCoordinatesNode.get(0);
    double thetaNode = polarCoordinatesNode.get(1);

    thetaNode = thetaNode - this.theta0;
    if (thetaNode > Math.PI) {
      thetaNode = thetaNode - 2 * Math.PI;
    } else if (thetaNode < (-Math.PI)) {
      thetaNode = thetaNode + 2 * Math.PI;
    }

    double lambda1 = 0.5;
    double Q1 = 1 / 3;

    // ---------------- Sigma_11 ---------------------------------

    double g1_1 = lambda1 * Math.pow(r, lambda1 - 1) * ((2 - Q1 * (lambda1 + 1)) * Math.cos((lambda1 - 1) * theta) - (lambda1 - 1) * Math.cos((lambda1 - 3) * theta));
    double g1_1_Node = lambda1 * Math.pow(rNode, lambda1 - 1) * ((2 - Q1 * (lambda1 + 1)) * Math.cos((lambda1 - 1) * thetaNode) - (lambda1 - 1) * Math.cos((lambda1 - 3) * thetaNode));

    // ---------------- Sigma_22 ---------------------------------

    double g2_1 = lambda1 * Math.pow(r, lambda1 - 1) * ((2 + Q1 * (lambda1 + 1)) * Math.cos((lambda1 - 1) * theta) + (lambda1 - 1) * Math.cos((lambda1 - 3) * theta));
    double g2_1_Node = lambda1 * Math.pow(rNode, lambda1 - 1) * ((2 + Q1 * (lambda1 + 1)) * Math.cos((lambda1 - 1) * thetaNode) + (lambda1 - 1) * Math.cos((lambda1 - 3) * thetaNode));

    // ---------------- Sigma_12 ---------------------------------

    double g3_1 = lambda1 * Math.pow(r, lambda1 - 1) * ((lambda1 - 1) * Math.sin((lambda1 - 3) * theta) + Q1 * (lambda1 + 1) * Math.sin((lambda1 - 1) * theta)); // Rodenas
    double g3_1_Node = lambda1 * Math.pow(rNode, lambda1 - 1) * ((lambda1 - 1) * Math.sin((lambda1 - 3) * thetaNode) + Q1 * (lambda1 + 1) * Math.sin((lambda1 - 1) * thetaNode)); // Rodenas

    // Stress rotation: from local to global
    double auxTheta = 2 * Math.PI - theta0;

    double cos2T = Math.cos(2 * auxTheta);
    double sin2T = Math.sin(2 * auxTheta);

    double sigma_xx = 0.5 * (g1_1 + g2_1) + 0.5 * (g1_1 - g2_1) * cos2T + g3_1 * sin2T;
    double sigma_xx_Node = 0.5 * (g1_1_Node + g2_1_Node) + 0.5 * (g1_1_Node - g2_1_Node) * cos2T + g3_1_Node * sin2T;

    double sigma_yy = 0.5 * (g1_1 + g2_1) - 0.5 * (g1_1 - g2_1) * cos2T - g3_1 * sin2T;
    double sigma_yy_Node = 0.5 * (g1_1_Node + g2_1_Node) - 0.5 * (g1_1_Node - g2_1_Node) * cos2T - g3_1_Node * sin2T;

    double sigma_xy = -1.0 * 0.5 * (g1_1 - g2_1) * sin2T + g3_1 * cos2T;
    double sigma_xy_Node = -1.0 * 0.5 * (g1_1_Node - g2_1_Node) * sin2T + g3_1_Node * cos2T;

    if (d == 1) {

      g1 = sigma_xx;

      if (sigma_xx_Node != 0) {
        g1 = (g1 / sigma_xx_Node) - 1; // !Normalizing ad make zero on the point
      }

    } else if (d == 2) {

      g1 = sigma_yy;

      if (sigma_yy_Node != 0) {
        g1 = (g1 / sigma_yy_Node) - 1; // !Normalizing and making zero in the
                                       // point
      }
    } else if (d == 3) {

      g1 = sigma_xy;

      if (sigma_xy_Node != 0) {
        g1 = (g1 / sigma_xy_Node) - 1; // !Normalizing ad make zero on the point
      }

    }

    return g1;
  }

  /**
   * Returns the function g for mode II.
   * 
   * @see "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the Stable Generalized/Extended Finite Element Method",
   *      by Lins et al. 2019
   * @param d Indentifies the stress component: 1 for sigma_xx, 2 for sigma_yy
   *          and 3 for sigma_xy
   * @param cartesianCoords the cartesian coordinates of the gauss point.
   */
  public double getG2(int d, IVector cartesianCoords, Node node) {

    double g2 = 0.0;

    double lambda2 = 0.5;
    double Q2 = -1.0;

    // ArrayList<Double> polarCoordinates =
    // this.getPolarCoordinates(cartesianCoords);
    ArrayList<Double> polarCoordinates = this.geometricProperties(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    // Getting the coordinates of the current node:
    IVector coordinatesNode = new IVector(2);
    coordinatesNode.setElement(0, node.getX());
    coordinatesNode.setElement(1, node.getY());

    // ArrayList<Double> polarCoordinatesNode =
    // this.getPolarCoordinates(coordinatesNode);
    ArrayList<Double> polarCoordinatesNode = this.geometricProperties(coordinatesNode);

    double rNode = polarCoordinatesNode.get(0);
    double thetaNode = polarCoordinatesNode.get(1);

    thetaNode = thetaNode - this.theta0;
    if (thetaNode > Math.PI) {
      thetaNode = thetaNode - 2 * Math.PI;
    } else if (thetaNode < (-Math.PI)) {
      thetaNode = thetaNode + 2 * Math.PI;
    }

    // ---------------- Sigma_11 ---------------------------------

    double g1_2 = lambda2 * Math.pow(r, lambda2 - 1) * ((2 - Q2 * (lambda2 + 1)) * Math.sin((lambda2 - 1) * theta) - (lambda2 - 1) * Math.sin((lambda2 - 3) * theta));
    double g1_2_Node = lambda2 * Math.pow(rNode, lambda2 - 1) * ((2 - Q2 * (lambda2 + 1)) * Math.sin((lambda2 - 1) * thetaNode) - (lambda2 - 1) * Math.sin((lambda2 - 3) * thetaNode));

    // ---------------- Sigma_22 ---------------------------------

    double g2_2 = lambda2 * Math.pow(r, lambda2 - 1) * ((2 + Q2 * (lambda2 + 1)) * Math.sin((lambda2 - 1) * theta) + (lambda2 - 1) * Math.sin((lambda2 - 3) * theta));
    double g2_2_Node = lambda2 * Math.pow(rNode, lambda2 - 1) * ((2 + Q2 * (lambda2 + 1)) * Math.sin((lambda2 - 1) * thetaNode) + (lambda2 - 1) * Math.sin((lambda2 - 3) * thetaNode));
    // ---------------- Sigma_12 ---------------------------------

    double g3_2 = -1.0 * lambda2 * Math.pow(r, lambda2 - 1) * ((lambda2 - 1) * Math.cos((lambda2 - 3) * theta) + Q2 * (lambda2 + 1) * Math.cos((lambda2 - 1) * theta));
    double g3_2_Node = -1.0 * lambda2 * Math.pow(rNode, lambda2 - 1) * ((lambda2 - 1) * Math.cos((lambda2 - 3) * thetaNode) + Q2 * (lambda2 + 1) * Math.cos((lambda2 - 1) * thetaNode));

    // Stress rotation: from local to global
    double auxTheta = 2 * Math.PI - theta0;

    double cos2T = Math.cos(2 * auxTheta);
    double sin2T = Math.sin(2 * auxTheta);

    double sigma_xx = 0.5 * (g1_2 + g2_2) + 0.5 * (g1_2 - g2_2) * cos2T + g3_2 * sin2T;
    double sigma_xx_Node = 0.5 * (g1_2_Node + g2_2_Node) + 0.5 * (g1_2_Node - g2_2_Node) * cos2T + g3_2_Node * sin2T;

    double sigma_yy = 0.5 * (g1_2 + g2_2) - 0.5 * (g1_2 - g2_2) * cos2T - g3_2 * sin2T;
    double sigma_yy_Node = 0.5 * (g1_2_Node + g2_2_Node) - 0.5 * (g1_2_Node - g2_2_Node) * cos2T - g3_2_Node * sin2T;

    double sigma_xy = -1.0 * 0.5 * (g1_2 - g2_2) * sin2T + g3_2 * cos2T;
    double sigma_xy_Node = -1.0 * 0.5 * (g1_2_Node - g2_2_Node) * sin2T + g3_2_Node * cos2T;

    if (d == 1) {

      g2 = sigma_xx;

      if (sigma_xx_Node != 0) {
        g2 = (g2 / sigma_xx_Node) - 1; // !Normalizing ad make zero on the point
      }

    } else if (d == 2) {

      g2 = sigma_yy;

      if (sigma_yy_Node != 0) {
        g2 = (g2 / sigma_yy_Node) - 1; // !Normalizing and making zero in the
                                       // point
      }
    } else if (d == 3) {

      g2 = sigma_xy;

      if (sigma_xy_Node != 0) {
        g2 = (g2 / sigma_xy_Node) - 1; // !Normalizing ad make zero on the point
      }

    }

    return g2;
  }

  /**
   * Sets the crack informations. Method from CrackEnrichmentMode1 class.
   */
  public void setDiscontinuity(NewLefmCrackGrowthByGfem crackGrowthByGFEM, IPoint3d crackTip, double theta) {
    this.setCrackTip(crackTip);
    this.setTheta0(theta);
  }

  /**
   * Returns the polar coordinates of the vector. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates) {

    double Xp = cartesianCoordinates.getElement(0);
    double Yp = cartesianCoordinates.getElement(1);

    double cosTheta0 = Math.cos(this.getTheta0());
    double sinTheta0 = Math.sin(this.getTheta0());

    double XcrackTip = crackTip.getX();
    double YcrackTip = crackTip.getY();

    // 1) Local coordinates x and y from global coordinates X and Y:

    double xp = (Xp - XcrackTip) * cosTheta0 + (Yp - YcrackTip) * sinTheta0;
    double yp = -(Xp - XcrackTip) * sinTheta0 + (Yp - YcrackTip) * cosTheta0;

    // 2) Polar coordinates r and theta from local coordinates x and y:

    double r = Math.sqrt(Math.pow(xp, 2) + Math.pow(yp, 2));

    double theta = Math.acos(xp / r);

    // Correcting theta in the 3rd and 4th quadrants:

    if (xp < 0 & yp < 0) { // 3rd quadrant

      theta = 2 * Math.PI - theta;

    } else if (xp > 0 & yp < 0) { // 4th quadrant

      theta = 2 * Math.PI - theta;

    } else if (Math.abs(xp) < 1E-9 & yp < 0) {

      theta = 3 * Math.PI / 2;
    }

    // Storing r and theta
    ArrayList<Double> polarCoords = new ArrayList<Double>();
    polarCoords.add(r);
    polarCoords.add(theta);

    return polarCoords;
  }

  /**
   * Returns the polar coordinates (with origin at the crack tip) of the point.
   */
  public ArrayList<Double> geometricProperties(IVector coordinates) {

    double r;
    double theta;

    double a = coordinates.getElement(0);
    double b = coordinates.getElement(1);

    double lx, ly;

    double x0 = crackTip.getX();
    double y0 = crackTip.getY();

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
          theta = 2 * Math.PI - theta; // 4th quadrant
        }
      } else if (lx < 0) {
        if (ly * lx > 0) {
          theta = 2 * Math.PI - theta; // 3rd quadrant
        }
      } else if (lx == 0) {
        if (ly < 0) {
          theta = 3 * Math.PI / 2;
        }
      }
    }

    // storing r and theta at ArrayList
    ArrayList<Double> geoProp = new ArrayList<Double>();
    geoProp.add(r);
    geoProp.add(theta);

    return geoProp;
  }

  // BEGIN GETTERS AND SETTERS

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public double getTheta0() {
    return theta0;
  }

  public void setTheta0(double theta0) {
    this.theta0 = theta0;
  }

  public IPoint3d getCrackTip() {
    return crackTip;
  }

  public void setCrackTip(IPoint3d crackTip) {
    this.crackTip = crackTip;
  }

  // END GETTERS AND SETTERS

  // BEGIN METHODS FROM THE SUPERCLASS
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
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

} // end class
