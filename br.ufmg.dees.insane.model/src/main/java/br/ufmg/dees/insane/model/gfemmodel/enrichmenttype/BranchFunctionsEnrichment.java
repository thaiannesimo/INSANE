package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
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

  public double getG1(int d, IVector cartesianCoords) {

    double g1 = 0.0;

    // calculando duas vezes. corrigir

    ArrayList<Double> geometricCoords = this.geometricProperties(cartesianCoords);

    double r = geometricCoords.get(0);

    double theta = geometricCoords.get(1);

    double lambda1 = 0.5;
    double Q1 = 1 / 3;

    // Correcting the value of theta:

    theta = theta - this.theta0;
    
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    // ---------------- Sigma_11 ---------------------------------
    if (d == 1) {


      double g1_1 = lambda1 * Math.pow(r, lambda1 - 1) * ((2 - Q1 * (lambda1 + 1)) * Math.cos((lambda1 - 1) * theta) - (lambda1 - 1) * Math.cos((lambda1 - 3) * theta));
      g1 = g1_1;

    }

    // ---------------- Sigma_22 ---------------------------------
    else if (d == 2) {

      double g2_1 = lambda1 * Math.pow(r, lambda1 - 1) * ((2 + Q1 * (lambda1 + 1)) * Math.cos((lambda1 - 1) * theta) + (lambda1 - 1) * Math.cos((lambda1 - 3) * theta));
      g1 = g2_1;

    }
    // ---------------- Sigma_12 ---------------------------------
    else if (d == 3) {

      double g3_1 = lambda1 * Math.pow(r, lambda1 - 1) * ( (lambda1 - 1) * Math.sin((lambda1 - 3) * theta) + Q1*(lambda1 + 1) * Math.sin((lambda1 - 1) * theta)); // Rodenas
                                                                                                                 // ou
                                                                                                                 // Prange?
      g1 = g3_1;

    }

    return g1;
  }

  public double getG2(int d, IVector naturalCoordsInGlobalCoords) {

    double g2 = 0.0;
    
    double lambda2 = 0.5;
    double Q2 = -1.0;

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);

    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    // Correcting the value of theta:

    theta = theta - this.theta0;
    
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    // ---------------- Sigma_11 ---------------------------------
    if (d == 1) {

      double g1_2 = lambda2 * Math.pow(r, lambda2 - 1) * ((2 - Q2 * (lambda2 + 1)) * Math.sin((lambda2 - 1) * theta) - (lambda2 - 1) * Math.sin((lambda2 - 3) * theta));
      g2 = g1_2;

    }

    // ---------------- Sigma_22 ---------------------------------
    else if (d == 2) {

      double g2_2 = lambda2 * Math.pow(r, lambda2 - 1) * ((2 + Q2 * (lambda2 + 1)) * Math.sin((lambda2 - 1) * theta) + (lambda2 - 1) * Math.sin((lambda2 - 3) * theta));
      g2 = g2_2;

    }
    // ---------------- Sigma_12 ---------------------------------
    else if (d == 3) {

      double g3_2 = -1.0 * lambda2 * Math.pow(r, lambda2 - 1) * ( (lambda2 - 1) * Math.cos((lambda2 - 3) * theta) + Q2*(lambda2 + 1) * Math.cos((lambda2 - 1) * theta));

      g2 = g3_2;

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
   * Returns the polar coordinates of the vector. Method from
   * CrackEnrichmentMode1 class.
   * 
   * @param coordinates vector in global cartesian coordinates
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
          theta = 2 * Math.PI - theta; // terceiro quadrante // GMF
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
