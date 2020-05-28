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
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a Reissner-Minlin plate enrichment.
 * @author Mohammad Malekan
 * @since June 2020
 * @see Modeling fracture in Mindlin–Reissner plates with the XFEM. Dolbow et al., Int J. Solids Struct. 37 (2000) 7161–7183
 */
public class RmPlateBendingEnrichment extends EnrichmentType {
  
  private LefmCrackGrowthByGfem crackgrowthByGFEM;
  private String label;
  private ArrayList<Double> initialPoint = new ArrayList<Double>();
  private double theta0; // distance between direction of the crack (in the
  // way of crack growing) and cartesian coordinate x
  // --> more information see page 170 Finite Element Analysis B. Szabo and I. Babuska 1991

  /** {@inheritDoc} */
  public String getLabel() {
    return this.label;
  }

  /** {@inheritDoc} */
  public void setLabel(String label) {
    this.label = label;
  }
  
  public void setDiscontinuity(LEFMcrackGrowthByGfem crackGrowthByGfem, IPoint3d initialPoint, double theta) {
    for (int i = 0; i < initialPoint.getCoords().length; i++) {
      this.initialPoint.add(i, initialPoint.getCoords()[i]);
    }
    this.setTheta0(theta);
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

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

//    double xi = currentNode.getX();
//    double yi = currentNode.getY();

//    double cost = Math.cos(this.theta0);
//    double sint = Math.sin(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

//    IVector coordinates = new IVector(2);
//    coordinates.setElement(0, xi);
//    coordinates.setElement(1, yi);
//
//    double ri = this.geometricProperties(coordinates).get(0);
//    double thetai = this.geometricProperties(coordinates).get(1);
//
//    thetai = thetai - this.theta0;
//    if (thetai > Math.PI) {
//      thetai = thetai - 2 * Math.PI;
//    } else if (thetai < (-Math.PI)) {
//      thetai = thetai + 2 * Math.PI;
//    }

    double B1 = Math.sqrt(r) * Math.sin(theta / 2);
//    double B1IEps = Math.sqrt(ri) * Math.sin(thetai / 2);
    
    double B2 = Math.pow(r, 3/2) * Math.sin(theta / 2);
    double B3 = Math.pow(r, 3/2) * Math.cos(theta / 2);
    double B4 = Math.pow(r, 3/2) * Math.sin(3*theta / 2);
    double B5 = Math.pow(r, 3/2) * Math.cos(3*theta / 2);

    ArrayList<Double> multipliersBx = new ArrayList<Double>();
    ArrayList<Double> multipliersBy = new ArrayList<Double>();
    
//    double B1, B2, B3, B4;
//    B1 = B1Eps * cost - phiEta * sent;
//    phiI = phiIEps * cost - phiIEta * sent;
    multipliersBx.add(B1);
    multipliersBx.add(B2);
    multipliersBx.add(B3);
    multipliersBx.add(B4);
    multipliersBx.add(B5);
    
    multipliersBy.add(B1);
    multipliersBy.add(B2);
    multipliersBy.add(B3);
    multipliersBy.add(B4);
    multipliersBy.add(B5);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

    multipliers.add(multipliersBx);
    multipliers.add(multipliersBy);

    return multipliers;
  }

  /** {@inheritDoc} */
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

//    double x0 = initialPoint.get(0);
//    double y0 = initialPoint.get(1);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);
    
    double sint = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);
    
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

    // derivatives w.r.t the Epsilon
    double B1_I = Math.sqrt(ri) * Math.sin(thetaI / 2);
    double dB1Deps = -Math.pow(r, -1/2) * Math.sin(theta / 2) / 2;
    
    double B2_I = Math.pow(ri, 3/2) * Math.sin(thetaI / 2);
    double dB2Deps = 3 * Math.pow(r, 1/2) * Math.sin(theta / 2) / 2;
    
    double B3_I = Math.pow(ri, 3/2) * Math.cos(thetaI / 2);
    double dB3Deps = 3 * Math.pow(r, 1/2) * Math.cos(theta / 2) / 2;
        
    double B4_I = Math.pow(ri, 3/2) * Math.sin(3*thetaI / 2);
    double dB4Deps = 3 * Math.pow(r, 1/2) * Math.sin(3 * theta / 2) / 2;
    
    double B5_I = Math.pow(ri, 3/2) * Math.cos(3*thetaI / 2);
    double dB5Deps = 3 * Math.pow(r, 1/2) * Math.cos(3 * theta / 2) / 2;
    
    // derivatives w.r.t the eta
    double dB1Deta = Math.sqrt(r) * Math.cos(theta / 2) / 2;
    double dB2Deta = Math.pow(r, 3/2) * Math.cos(theta / 2) / 2;
    double dB3Deta = -Math.pow(r, 3/2) * Math.sin(theta / 2) / 2;
    double dB4Deta = 3 * Math.pow(r, 3/2) * Math.cos(3*theta / 2) / 2;
    double dB5Deta = -3 * Math.pow(r, 3/2) * Math.sin(3*theta / 2) / 2;
    
    double phiI = 0;
    double dBdx = 0;
    
    //w.r.t X
    ArrayList<Double> multipliersDBx = new ArrayList<Double>();
    //B1
    dBdx = dB1Deps * cost - dB1Deta * sint;
    phiI = B1_I * cost - B1_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI; // !Normalizing on the point (x_i, y_i)
    }
    multipliersDBx.add(dBdx);
    
    //B2
    dBdx = dB2Deps * cost - dB2Deta * sint;
    phiI = B2_I * cost - B2_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //B3
    dBdx = dB3Deps * cost - dB3Deta * sint;
    phiI = B3_I * cost - B3_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //B4
    dBdx = dB4Deps * cost - dB4Deta * sint;
    phiI = B4_I * cost - B4_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //B5
    dBdx = dB5Deps * cost - dB5Deta * sint;
    phiI = B5_I * cost - B5_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //w.r.t Y
    ArrayList<Double> multipliersDBy = new ArrayList<Double>();
    //B1
    dBdx = dB1Deps * sint + dB1Deta * cost;
    phiI = B1_I * sint + B1_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);
    
    //B2
    dBdx = dB2Deps * sint + dB2Deta * cost;
    phiI = B2_I * sint + B2_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    //B3
    dBdx = dB3Deps * sint + dB3Deta * cost;
    phiI = B3_I * sint + B3_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    //B4
    dBdx = dB4Deps * sint + dB4Deta * cost;
    phiI = B4_I * sint + B4_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);
    
    //B5
    dBdx = dB5Deps * sint + dB5Deta * cost;
    phiI = B5_I * sint + B5_I * cost;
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

  /** {@inheritDoc} */
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

//    double x0 = initialPoint.get(0);
//    double y0 = initialPoint.get(1);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    double sint = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);
    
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

    // derivatives w.r.t the Epsilon
    double B1_I = Math.sqrt(ri) * Math.sin(thetaI / 2);
    double dB1Deps = -Math.pow(r, -1/2) * Math.sin(theta / 2) / 2;
    
    double B2_I = Math.pow(ri, 3/2) * Math.sin(thetaI / 2);
    double dB2Deps = 3 * Math.pow(r, 1/2) * Math.sin(theta / 2) / 2;
    
    double B3_I = Math.pow(ri, 3/2) * Math.cos(thetaI / 2);
    double dB3Deps = 3 * Math.pow(r, 1/2) * Math.cos(theta / 2) / 2;
        
    double B4_I = Math.pow(ri, 3/2) * Math.sin(3*thetaI / 2);
    double dB4Deps = 3 * Math.pow(r, 1/2) * Math.sin(3 * theta / 2) / 2;
    
    double B5_I = Math.pow(ri, 3/2) * Math.cos(3*thetaI / 2);
    double dB5Deps = 3 * Math.pow(r, 1/2) * Math.cos(3 * theta / 2) / 2;
    
    // derivatives w.r.t the eta
    double dB1Deta = Math.pow(ri, 1/2) * Math.cos(theta / 2) / 2;
    double dB2Deta = Math.pow(ri, 3/2) * Math.cos(theta / 2) / 2;
    double dB3Deta = - Math.pow(ri, 3/2) * Math.sin(theta / 2) / 2;
    double dB4Deta = 3 * Math.pow(ri, 3/2) * Math.cos(3 * theta / 2) / 2;
    double dB5Deta = -3 * Math.pow(ri, 3/2) * Math.sin(3 * theta / 2) / 2;
    
    double phiI = 0;
    double dBdx = 0;
    
    //w.r.t X
    ArrayList<Double> multipliersDBx = new ArrayList<Double>();
    //B1
    dBdx = dB1Deps * cost - dB1Deta * sint;
    phiI = B1_I * cost - B1_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI; // !Normalizing on the point (x_i, y_i)
    }
    multipliersDBx.add(dBdx);
    
    //B2
    dBdx = dB2Deps * cost - dB2Deta * sint;
    phiI = B2_I * cost - B2_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //B3
    dBdx = dB3Deps * cost - dB3Deta * sint;
    phiI = B3_I * cost - B3_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //B4
    dBdx = dB4Deps * cost - dB4Deta * sint;
    phiI = B4_I * cost - B4_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //B5
    dBdx = dB5Deps * cost - dB5Deta * sint;
    phiI = B5_I * cost - B5_I * sint;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBx.add(dBdx);
    
    //w.r.t Y
    ArrayList<Double> multipliersDBy = new ArrayList<Double>();
    //B1
    dBdx = dB1Deps * sint + dB1Deta * cost;
    phiI = B1_I * sint + B1_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);
    
    //B2
    dBdx = dB2Deps * sint + dB2Deta * cost;
    phiI = B2_I * sint + B2_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    //B3
    dBdx = dB3Deps * sint + dB3Deta * cost;
    phiI = B3_I * sint + B3_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);

    //B4
    dBdx = dB4Deps * sint + dB4Deta * cost;
    phiI = B4_I * sint + B4_I * cost;
    if (phiI != 0) {
      dBdx = dBdx / phiI;
    }
    multipliersDBy.add(dBdx);
    
    //B5
    dBdx = dB5Deps * sint + dB5Deta * cost;
    phiI = B5_I * sint + B5_I * cost;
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
  
  public void setDiscontinuity(LefmCrackGrowthByGfem crackgrowthByGFEM, IPoint3d initialPoint) {
    this.crackgrowthByGFEM = crackgrowthByGFEM;
    for (int i = 0; i < initialPoint.getCoords().length; i++) {
      this.initialPoint.add(i, initialPoint.getCoords()[i]);
    }
  }

  @Override
  public int getAddedDofs() {
    return 10;
  }
  
  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      Element localElement) {

    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    return xDerivedMult;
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
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY,
      ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    return null;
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
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq,
      MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, double[] g,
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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode currentMfreeNode, Element element,
      ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode, Element element,
      ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode, Element element,
      ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }
}