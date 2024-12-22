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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing branch functions (functions with a singularity at r=0).
 * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
 * Estimator for the Stable Generalized/Extended Finite Element Method" by Lins,
 * Proença and Duarte (2019).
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

  private double lambda1 = 0.5;

  private double lambda2 = 0.5;

  private double q1 = 1.0 / 3.0;;

  private double q2 = -1.0;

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
   * Returns the functions g for mode I: g1_1, g2_1 and g3_1.
   * 
   * @see "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the Stable Generalized/Extended Finite Element Method",
   *      by Lins et al. 2019
   * @param d Indentifies the stress component: 1 for sigma_xx, 2 for sigma_yy
   *          and 3 for sigma_xy
   * @param cartesianCoords the cartesian coordinates of the gauss point.
   */
  public IVector getG1(IVector cartesianCoords, Node node) {

    IVector g1 = new IVector(3);

    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    // Correcting theta: necessary due to Java's sin and cos functions.
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Getting the coordinates of the current node:
    IVector coordinatesNode = new IVector(2);
    coordinatesNode.setElement(0, node.getX());
    coordinatesNode.setElement(1, node.getY());

    ArrayList<Double> polarCoordinatesNode = this.getPolarCoordinates(coordinatesNode);

    double rNode = polarCoordinatesNode.get(0);

    if (rNode == 0.0) { // Avoiding NaN
      rNode = 1E-9;
    }
    double thetaNode = polarCoordinatesNode.get(1);

    // thetaNode = thetaNode - this.theta0;
    if (thetaNode > Math.PI) {
      thetaNode = thetaNode - 2.0 * Math.PI;
    } else if (thetaNode < (-Math.PI)) {
      thetaNode = thetaNode + 2.0 * Math.PI;
    }

//    double lambda1 = 0.5;
//    double q1 = 1.0 / 3.0;

    // ---------------- Sigma_11 ---------------------------------

    double g1_1 = lambda1 * Math.pow(r, lambda1 - 1.0) * ((2.0 - q1 * (lambda1 + 1.0)) * Math.cos((lambda1 - 1.0) * theta) - (lambda1 - 1.0) * Math.cos((lambda1 - 3.0) * theta));
    double g1_1_Node = lambda1 * Math.pow(rNode, lambda1 - 1.0) * ((2.0 - q1 * (lambda1 + 1.0)) * Math.cos((lambda1 - 1.0) * thetaNode) - (lambda1 - 1.0) * Math.cos((lambda1 - 3.0) * thetaNode));

    // ---------------- Sigma_22 ---------------------------------

    double g2_1 = lambda1 * Math.pow(r, lambda1 - 1.0) * ((2.0 + q1 * (lambda1 + 1.0)) * Math.cos((lambda1 - 1.0) * theta) + (lambda1 - 1.0) * Math.cos((lambda1 - 3.0) * theta));
    double g2_1_Node = lambda1 * Math.pow(rNode, lambda1 - 1.0) * ((2.0 + q1 * (lambda1 + 1.0)) * Math.cos((lambda1 - 1.0) * thetaNode) + (lambda1 - 1.0) * Math.cos((lambda1 - 3.0) * thetaNode));

    // ---------------- Sigma_12 ---------------------------------

    double g3_1 = lambda1 * Math.pow(r, lambda1 - 1.0) * ((lambda1 - 1.0) * Math.sin((lambda1 - 3.0) * theta) + q1 * (lambda1 + 1.0) * Math.sin((lambda1 - 1.0) * theta));
    double g3_1_Node = lambda1 * Math.pow(rNode, lambda1 - 1.0) * ((lambda1 - 1.0) * Math.sin((lambda1 - 3.0) * thetaNode) + q1 * (lambda1 + 1.0) * Math.sin((lambda1 - 1.0) * thetaNode)); // Rodenas

   
    
//    -------------------------------------------
    IMatrix stressTensorLocal = new IMatrix(2, 2);
    stressTensorLocal.setElement(0, 0, g1_1);
    stressTensorLocal.setElement(1, 1, g2_1);
    stressTensorLocal.setElement(0, 1, g3_1);
    stressTensorLocal.setElement(1, 0, g3_1);
    
   
    double c = Math.cos(theta0);
    double s = Math.sin(theta0);

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, c);
    rotationMatrix.setElement(0, 1, s);
    rotationMatrix.setElement(1, 0, -s);
    rotationMatrix.setElement(1, 1, c);

    IMatrix rotationMatrixT = rotationMatrix.transpose3();
    
    
    IMatrix aux = new IMatrix(2, 2);
    aux.mul(rotationMatrixT, stressTensorLocal);
    IMatrix stressTensorGlobal = new IMatrix(2, 2);
    stressTensorGlobal.mul(aux, rotationMatrix);
    
//  -------------------------------------------
//    nodais:
    IMatrix stressTensorLocalNode = new IMatrix(2, 2);
    stressTensorLocalNode.setElement(0, 0, g1_1_Node);
    stressTensorLocalNode.setElement(1, 1, g2_1_Node);
    stressTensorLocalNode.setElement(0, 1, g3_1_Node);
    stressTensorLocalNode.setElement(1, 0, g3_1_Node);

    
    
    IMatrix auxNode = new IMatrix(2, 2);
    auxNode.mul(rotationMatrixT, stressTensorLocalNode);
    IMatrix stressTensorGlobalNode = new IMatrix(2, 2);
    stressTensorGlobalNode.mul(auxNode, rotationMatrix);
    
    double sigma_xx=stressTensorGlobal.getElement(0, 0);
    double sigma_yy=stressTensorGlobal.getElement(1, 1);
    double sigma_xy=stressTensorGlobal.getElement(0, 1);
    
    double sigma_xx_Node=stressTensorGlobalNode.getElement(0, 0);
    double sigma_yy_Node=stressTensorGlobalNode.getElement(1, 1);
    double sigma_xy_Node=stressTensorGlobalNode.getElement(0, 1);
    
//    &----------------------------------------------
    
    
//    // Stress rotation: from local to global
//    double auxTheta =  theta0;
//
//    double cos2T = Math.cos(2.0 * auxTheta);
//    double sin2T = Math.sin(2.0 * auxTheta);
//
//    double sigma_xx = 0.5 * (g1_1 + g2_1) + 0.5 * (g1_1 - g2_1) * cos2T + g3_1 * sin2T;
//    double sigma_xx_Node = 0.5 * (g1_1_Node + g2_1_Node) + 0.5 * (g1_1_Node - g2_1_Node) * cos2T + g3_1_Node * sin2T;
//
//    double sigma_yy = 0.5 * (g1_1 + g2_1) - 0.5 * (g1_1 - g2_1) * cos2T - g3_1 * sin2T;
//    double sigma_yy_Node = 0.5 * (g1_1_Node + g2_1_Node) - 0.5 * (g1_1_Node - g2_1_Node) * cos2T - g3_1_Node * sin2T;
//
//    double sigma_xy = -1.0 * 0.5 * (g1_1 - g2_1) * sin2T + g3_1 * cos2T;
//    double sigma_xy_Node = -1.0 * 0.5 * (g1_1_Node - g2_1_Node) * sin2T + g3_1_Node * cos2T;
    
    

    // Normalizing and making zero at the node:

    double aux_xx = sigma_xx;
    double aux_yy = sigma_yy;
    double aux_xy = sigma_xy;

    if (sigma_xx_Node != 0.0) {
      aux_xx = (aux_xx / sigma_xx_Node) - 1.0;
    }

    if (sigma_yy_Node != 0.0) {
      aux_yy = (aux_yy / sigma_yy_Node) - 1.0;
    }

    if (sigma_xy_Node != 0.0) {
      aux_xy = (aux_xy / sigma_xy_Node) - 1.0;
    }

    // Setting the vector with the g functions:
    g1.setElement(0, aux_xx);
    g1.setElement(1, aux_yy);
    g1.setElement(2, aux_xy);

    return g1;
  }

  /**
   * Returns the functions g for mode II: g1_2, g2_2 and g3_2.
   * 
   * @see "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the Stable Generalized/Extended Finite Element Method",
   *      by Lins et al. 2019
   * @param d Indentifies the stress component: 1 for sigma_xx, 2 for sigma_yy
   *          and 3 for sigma_xy
   * @param cartesianCoords the cartesian coordinates of the gauss point.
   */
  public IVector getG2(IVector cartesianCoords, Node node) {

    IVector g2 = new IVector(3);

//    double lambda2 = 0.5;
//    double q2 = -1.0;

    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoords);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    // theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Getting the coordinates of the current node:
    IVector coordinatesNode = new IVector(2);
    coordinatesNode.setElement(0, node.getX());
    coordinatesNode.setElement(1, node.getY());

    ArrayList<Double> polarCoordinatesNode = this.getPolarCoordinates(coordinatesNode);

    double rNode = polarCoordinatesNode.get(0);

    if (rNode == 0.0) {
      rNode = 1E-9; // Avoiding NaN
    }
    double thetaNode = polarCoordinatesNode.get(1);

    // thetaNode = thetaNode - this.theta0;
    if (thetaNode > Math.PI) {
      thetaNode = thetaNode - 2.0 * Math.PI;
    } else if (thetaNode < (-Math.PI)) {
      thetaNode = thetaNode + 2.0 * Math.PI;
    }

    // ---------------- Sigma_11 ---------------------------------

    double g1_2 = lambda2 * Math.pow(r, lambda2 - 1.0) * ((2.0 - q2 * (lambda2 + 1.0)) * Math.sin((lambda2 - 1.0) * theta) - (lambda2 - 1.0) * Math.sin((lambda2 - 3.0) * theta));
    double g1_2_Node = lambda2 * Math.pow(rNode, lambda2 - 1.0) * ((2.0 - q2 * (lambda2 + 1.0)) * Math.sin((lambda2 - 1.0) * thetaNode) - (lambda2 - 1.0) * Math.sin((lambda2 - 3.0) * thetaNode));

    // ---------------- Sigma_22 ---------------------------------

    double g2_2 = lambda2 * Math.pow(r, lambda2 - 1.0) * ((2.0 + q2 * (lambda2 + 1.0)) * Math.sin((lambda2 - 1.0) * theta) + (lambda2 - 1.0) * Math.sin((lambda2 - 3.0) * theta));
    double g2_2_Node = lambda2 * Math.pow(rNode, lambda2 - 1.0) * ((2.0 + q2 * (lambda2 + 1.0)) * Math.sin((lambda2 - 1.0) * thetaNode) + (lambda2 - 1.0) * Math.sin((lambda2 - 3.0) * thetaNode));
    // ---------------- Sigma_12 ---------------------------------

    double g3_2 = -1.0 * lambda2 * Math.pow(r, lambda2 - 1.0) * ((lambda2 - 1.0) * Math.cos((lambda2 - 3.0) * theta) + q2 * (lambda2 + 1.0) * Math.cos((lambda2 - 1.0) * theta));
    double g3_2_Node = -1.0 * lambda2 * Math.pow(rNode, lambda2 - 1.0) * ((lambda2 - 1.0) * Math.cos((lambda2 - 3.0) * thetaNode) + q2 * (lambda2 + 1.0) * Math.cos((lambda2 - 1.0) * thetaNode));

//    // Stress rotation: from local to global
//    double auxTheta =  theta0;
//
//    double cos2T = Math.cos(2.0 * auxTheta);
//    double sin2T = Math.sin(2.0 * auxTheta);
//
//    double sigma_xx = 0.5 * (g1_2 + g2_2) + 0.5 * (g1_2 - g2_2) * cos2T + g3_2 * sin2T;
//    double sigma_xx_Node = 0.5 * (g1_2_Node + g2_2_Node) + 0.5 * (g1_2_Node - g2_2_Node) * cos2T + g3_2_Node * sin2T;
//
//    double sigma_yy = 0.5 * (g1_2 + g2_2) - 0.5 * (g1_2 - g2_2) * cos2T - g3_2 * sin2T;
//    double sigma_yy_Node = 0.5 * (g1_2_Node + g2_2_Node) - 0.5 * (g1_2_Node - g2_2_Node) * cos2T - g3_2_Node * sin2T;
//
//    double sigma_xy = -1.0 * 0.5 * (g1_2 - g2_2) * sin2T + g3_2 * cos2T;
//    double sigma_xy_Node = -1.0 * 0.5 * (g1_2_Node - g2_2_Node) * sin2T + g3_2_Node * cos2T;
    
//    /    -------------------------------------------
    IMatrix stressTensorLocal = new IMatrix(2, 2);
    stressTensorLocal.setElement(0, 0, g1_2);
    stressTensorLocal.setElement(1, 1, g2_2);
    stressTensorLocal.setElement(0, 1, g3_2);
    stressTensorLocal.setElement(1, 0, g3_2);
    
   
    double c = Math.cos(theta0);
    double s = Math.sin(theta0);

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, c);
    rotationMatrix.setElement(0, 1, s);
    rotationMatrix.setElement(1, 0, -s);
    rotationMatrix.setElement(1, 1, c);

    IMatrix rotationMatrixT = rotationMatrix.transpose3();
    
    
    IMatrix aux = new IMatrix(2, 2);
    aux.mul(rotationMatrixT, stressTensorLocal);
    IMatrix stressTensorGlobal = new IMatrix(2, 2);
    stressTensorGlobal.mul(aux, rotationMatrix);
    
//  -------------------------------------------
//    nodais:
    IMatrix stressTensorLocalNode = new IMatrix(2, 2);
    stressTensorLocalNode.setElement(0, 0, g1_2_Node);
    stressTensorLocalNode.setElement(1, 1, g2_2_Node);
    stressTensorLocalNode.setElement(0, 1, g3_2_Node);
    stressTensorLocalNode.setElement(1, 0, g3_2_Node);

    
    
    IMatrix auxNode = new IMatrix(2, 2);
    auxNode.mul(rotationMatrixT, stressTensorLocalNode);
    IMatrix stressTensorGlobalNode = new IMatrix(2, 2);
    stressTensorGlobalNode.mul(auxNode, rotationMatrix);
    
    double sigma_xx=stressTensorGlobal.getElement(0, 0);
    double sigma_yy=stressTensorGlobal.getElement(1, 1);
    double sigma_xy=stressTensorGlobal.getElement(0, 1);
    
    double sigma_xx_Node=stressTensorGlobalNode.getElement(0, 0);
    double sigma_yy_Node=stressTensorGlobalNode.getElement(1, 1);
    double sigma_xy_Node=stressTensorGlobalNode.getElement(0, 1);

    // Normalizing and making zero at the node:

    double aux_xx = sigma_xx;
    double aux_yy = sigma_yy;
    double aux_xy = sigma_xy;

    if (sigma_xx_Node != 0.0) {
      aux_xx = (aux_xx / sigma_xx_Node) - 1.0;
    }

    if (sigma_yy_Node != 0.0) {
      aux_yy = (aux_yy / sigma_yy_Node) - 1.0;
    }

    if (sigma_xy_Node != 0.0) {
      aux_xy = (aux_xy / sigma_xy_Node) - 1.0;
    }
    // Setting the vector with the g functions:
    g2.setElement(0, aux_xx);
    g2.setElement(1, aux_yy);
    g2.setElement(2, aux_xy);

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
   * Returns the polar coordinates of the point. See Appendix A of the phd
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

    double r = Math.sqrt(Math.pow(xp, 2.0) + Math.pow(yp, 2.0));

    double theta;

    if (Math.abs(xp) < 1E-6) {
      theta = 0.0;
    } else {

      theta = Math.acos(xp / r);

    }

    // Correcting theta in the 3rd and 4th quadrants: necessary due to Java's
    // "acos" function.

    if (xp < 0.0 & yp < 0.0) { // 3rd quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (xp > 0.0 & yp < 0.0) { // 4th quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (Math.abs(xp) < 1E-9 & yp < 0.0) {

      theta = 3.0 * Math.PI / 2.0;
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

    double temp = Math.pow(lx, 2.0) + Math.pow(ly, 2.0);
    r = Math.sqrt(temp);

    if (r == 0.0) {
      theta = 0.0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0.0) {
        if (ly * lx < 0.0) {
          theta = 2.0 * Math.PI - theta; // 4th quadrant
        }
      } else if (lx < 0.0) {
        if (ly * lx > 0.0) {
          theta = 2.0 * Math.PI - theta; // 3rd quadrant
        }
      } else if (lx == 0.0) {
        if (ly < 0.0) {
          theta = 3.0 * Math.PI / 2.0;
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

  public double getLambda1() {
    return lambda1;
  }

  public void setLambda1(double lambda1) {
    this.lambda1 = lambda1;
  }

  public double getLambda2() {
    return lambda2;
  }

  public void setLambda2(double lambda2) {
    this.lambda2 = lambda2;
  }

  public double getQ1() {
    return q1;
  }

  public void setQ1(double q1) {
    this.q1 = q1;
  }

  public double getQ2() {
    return q2;
  }

  public void setQ2(double q2) {
    this.q2 = q2;
  }

} // end class
