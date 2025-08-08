/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a near tip enrichment.
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 * @see Enriched element-free galerkin methods for crack tip fields, Fleming et al., Int. J. Numer. Meth. Engng,
 *      40(8):1483-1504, 1997.
 */
public class NearTipEnrichment extends EnrichmentType {

  private String label;
  private ArrayList<Double> initialPoint = new ArrayList<Double>();
  private double theta0; // distance between direction of the crack (in the
  // way of crack growing) and cartesian coordinate x
  // --> more information see pag 170 Finite Element Analysis B. Szabo and I.
  // Babuska 1991

  @Override
  public String getLabel() {
    return this.label;
  }

  @Override
  public void setLabel(String label) {
    this.label = label;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    // double cost = Math.cos(this.theta0);
    // double sint = Math.sin(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    // IVector coordinates = new IVector(2);
    // coordinates.setElement(0, xi);
    // coordinates.setElement(1, yi);
    //
    // double ri = this.geometricProperties(coordinates).get(0);
    // double thetai = this.geometricProperties(coordinates).get(1);
    //
    // thetai = thetai - this.theta0;
    // if (thetai > Math.PI) {
    // thetai = thetai - 2 * Math.PI;
    // } else if (thetai < (-Math.PI)) {
    // thetai = thetai + 2 * Math.PI;
    // }

    double b1 = Math.sqrt(r) * Math.sin(theta / 2);
    // double B1IEps = Math.sqrt(ri) * Math.sin(thetai / 2);

    double b2 = Math.sqrt(r) * Math.cos(theta / 2);
    // double B2IEps = Math.sqrt(ri) * Math.cos(thetai / 2);

    double b3 = Math.sqrt(r) * Math.sin(theta / 2) * Math.sin(theta);
    // double B3IEps = Math.sqrt(ri) * Math.sin(thetai / 2) * Math.sin(thetai);

    double b4 = Math.sqrt(r) * Math.cos(theta / 2) * Math.sin(theta);
    // double B4IEps = Math.sqrt(ri) * Math.cos(thetai / 2) * Math.sin(thetai);

    ArrayList<Double> multipliersBx = new ArrayList<Double>();
    // ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    // ArrayList<Double> multipliersB4 = new ArrayList<Double>();

    // double B1, B2, B3, B4;
    // B1 = B1Eps * cost - phiEta * sent;
    // phiI = phiIEps * cost - phiIEta * sent;
    multipliersBx.add(b1);
    multipliersBx.add(b2);
    multipliersBx.add(b3);
    multipliersBx.add(b4);

    ArrayList<Double> multipliersBy = new ArrayList<Double>();
    multipliersBy.add(b1);
    multipliersBy.add(b2);
    multipliersBy.add(b3);
    multipliersBy.add(b4);
    // multipliersB3.add(B3);
    // multipliersB4.add(B4);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

    multipliers.add(multipliersBx);
    multipliers.add(multipliersBy);
    // multipliers.add(multipliersB3);
    // multipliers.add(multipliersB4);

    return multipliers;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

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

    double ri = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2 * Math.PI;
    }

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    // derivatives w.r.t the Epsilon
    double b1I = Math.sqrt(ri) * Math.sin(thetaI / 2);
    double dB1Deps = -Math.pow(r, -1 / 2) * Math.sin(theta / 2) / 2;

    double dB1Deta = Math.pow(r, -1 / 2) * Math.cos(theta / 2) / 2;

    double phiI = 0;
    double dBdx = 0;

    double sint = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);

    // w.r.t X
    // B1
    dBdx = dB1Deps * cost - dB1Deta * sint;
    phiI = b1I * cost - b1I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI; // !Normalizing on the point (x_i, y_i)
    }
    ArrayList<Double> multipliersDBx = new ArrayList<Double>();
    multipliersDBx.add(dBdx);

    // B2
    double b2I = Math.sqrt(ri) * Math.cos(thetaI / 2);
    double dB2Deps = Math.pow(r, -1 / 2) * Math.cos(theta / 2) / 2;
    double dB2Deta = Math.pow(r, -1 / 2) * Math.sin(theta / 2) / 2;
    dBdx = dB2Deps * cost - dB2Deta * sint;
    phiI = b2I * cost - b2I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);

    // B3
    double b3I = Math.sqrt(ri) * Math.sin(thetaI / 2) * Math.sin(thetaI);
    double dB3Deps = -Math.pow(r, -1 / 2) * Math.sin(3 * theta / 2) * Math.sin(theta) / 2;
    double dB3Deta = Math.pow(r, -1 / 2) * (Math.sin(theta / 2) + Math.sin(3 * theta / 2) * Math.cos(theta)) / 2;
    dBdx = dB3Deps * cost - dB3Deta * sint;
    phiI = b3I * cost - b3I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);

    // B4
    double b4I = Math.sqrt(ri) * Math.cos(thetaI / 2) * Math.sin(thetaI);
    double dB4Deps = -Math.pow(r, -1 / 2) * Math.cos(3 * theta / 2) * Math.sin(theta) / 2;
    double dB4Deta = Math.pow(r, -1 / 2) * (Math.cos(theta / 2) + Math.cos(3 * theta / 2) * Math.cos(theta)) / 2;
    dBdx = dB4Deps * cost - dB4Deta * sint;
    phiI = b4I * cost - b4I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);

    // w.r.t Y
    // B1
    dBdx = dB1Deps * sint + dB1Deta * cost;
    phiI = b1I * sint + b1I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    ArrayList<Double> multipliersDBy = new ArrayList<Double>();
    multipliersDBy.add(dBdx);

    // B2
    dBdx = dB2Deps * sint + dB2Deta * cost;
    phiI = b2I * sint + b2I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    // B3
    dBdx = dB3Deps * sint + dB3Deta * cost;
    phiI = b3I * sint + b3I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    // B4
    dBdx = dB4Deps * sint + dB4Deta * cost;
    phiI = b4I * sint + b4I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

    xDerivedMult.add(multipliersDBx);
    xDerivedMult.add(multipliersDBy);

    return xDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {
    ArrayList<Double> xDerivedMult = new ArrayList<Double>();
    return xDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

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

    double ri = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2 * Math.PI;
    }

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);

    double phiI = 0;
    double dBdx = 0;

    double sint = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);

    // w.r.t X
    // B1
    double b1I = Math.sqrt(ri) * Math.sin(thetaI / 2);
    double dB1Deps = -Math.pow(r, -1 / 2) * Math.sin(theta / 2) / 2;
    double dB1Deta = Math.pow(r, -1 / 2) * Math.cos(theta / 2) / 2;
    dBdx = dB1Deps * cost - dB1Deta * sint;
    phiI = b1I * cost - b1I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI; // !Normalizing on the point (x_i, y_i)
    }
    ArrayList<Double> multipliersDBx = new ArrayList<Double>();
    multipliersDBx.add(dBdx);

    // B2
    double b2I = Math.sqrt(ri) * Math.cos(thetaI / 2);
    double dB2Deps = Math.pow(r, -1 / 2) * Math.cos(theta / 2) / 2;
    double dB2Deta = Math.pow(r, -1 / 2) * Math.sin(theta / 2) / 2;
    dBdx = dB2Deps * cost - dB2Deta * sint;
    phiI = b2I * cost - b2I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);

    // B3
    double b3I = Math.sqrt(ri) * Math.sin(thetaI / 2) * Math.sin(thetaI);
    double dB3Deps = -Math.pow(r, -1 / 2) * Math.sin(3 * theta / 2) * Math.sin(theta) / 2;
    double dB3Deta = Math.pow(r, -1 / 2) * (Math.sin(theta / 2) + Math.sin(3 * theta / 2) * Math.cos(theta)) / 2;
    dBdx = dB3Deps * cost - dB3Deta * sint;
    phiI = b3I * cost - b3I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);

    // B4
    double b4I = Math.sqrt(ri) * Math.cos(thetaI / 2) * Math.sin(thetaI);
    double dB4Deps = -Math.pow(r, -1 / 2) * Math.cos(3 * theta / 2) * Math.sin(theta) / 2;
    double dB4Deta = Math.pow(r, -1 / 2) * (Math.cos(theta / 2) + Math.cos(3 * theta / 2) * Math.cos(theta)) / 2;
    dBdx = dB4Deps * cost - dB4Deta * sint;
    phiI = b4I * cost - b4I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);

    // w.r.t Y
    // B1
    dBdx = dB1Deps * sint + dB1Deta * cost;
    phiI = b1I * sint + b1I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    ArrayList<Double> multipliersDBy = new ArrayList<Double>();
    multipliersDBy.add(dBdx);

    // B2
    dBdx = dB2Deps * sint + dB2Deta * cost;
    phiI = b2I * sint + b2I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    // B3
    dBdx = dB3Deps * sint + dB3Deta * cost;
    phiI = b3I * sint + b3I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    // B4
    dBdx = dB4Deps * sint + dB4Deta * cost;
    phiI = b4I * sint + b4I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

    yDerivedMult.add(multipliersDBx);
    yDerivedMult.add(multipliersDBy);

    return yDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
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
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * geometricProperties.
   * @param coordinates coordinates.
   * @return list.
   */
  public ArrayList<Double> geometricProperties(IVector coordinates) {

    double r;
    double theta;

    double a = coordinates.getElement(0);
    double b = coordinates.getElement(1);

    double lx;
    double ly;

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
   * Returns theta0.
   * @return theta0
   */
  public double getTheta0() {
    return theta0;
  }

  /**
   * Sets theta0.
   * @param theta0 theta0
   */
  public void setTheta0(double theta0) {
    this.theta0 = theta0;
  }

  /**
   * Returns initialPoint.
   * @return initialPoint
   */
  public ArrayList<Double> getInitialPoint() {
    return initialPoint;
  }

  /**
   * Sets initialPoint.
   * @param initialPoint points.
   */
  public void setInitialPoint(ArrayList<Double> initialPoint) {
    this.initialPoint = initialPoint;
  }

  /**
   * setDiscontinuity.
   * @param crackgrowthByGfem crackgrowthByGfem
   * @param initialPoint initialPoint
   */
  public void setDiscontinuity(CrackGrowthByGfem crackgrowthByGfem, IPoint3d initialPoint) {
    for (int i = 0; i < initialPoint.getCoords().length; i++) {
      this.initialPoint.add(i, initialPoint.getCoords()[i]);
    }
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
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
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setOriginalShape(Shape originalShape) {
    // TODO Auto-generated method stub

  }

  @Override
  public int getAddedDofs() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

}