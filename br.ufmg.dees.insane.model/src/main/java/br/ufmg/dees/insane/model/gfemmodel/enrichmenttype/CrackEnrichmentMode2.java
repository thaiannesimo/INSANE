/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */
package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a crack enrichment for mode II. For more information see
 * Felicio's PH thesis pg47 and "Finite Element Analysis" B. Szabo and I.
 * Babuska 1991, pg. 170.
 * 
 * @author Mohammad Malekan, Felicio Barros. Modified by Gabriela Fonseca
 *         (10/2020)
 * @since Aug 2015
 */
public class CrackEnrichmentMode2 extends EnrichmentType {

  // BEGIN ATTRIBUTES

  /**
   * The label of this enrichment.
   */
  private String label;

  /**
   * The crack tip coordinates.
   */
  private ArrayList<Double> initialPoint = new ArrayList<Double>();

  /**
   * Parameter of the enrichment function (see "Finite Element Analysis" B.
   * Szabo and I. Babuska 1991, pg. 170).
   */
  private double q;

  /**
   * Angle between the direction of the crack (in the way of crack growing) and
   * cartesian coordinate x.
   */
  private double theta0;

  /**
   * Parameter of the enrichment function (see "Finite Element Analysis" B.
   * Szabo and I. Babuska 1991, pg. 170).
   */
  private double lambda;

  // END ATTRIBUTES

  // BEGIN METHODS

  /**
   * Sets the discontinuity related to this enrichment function.
   */
  public void setDiscontinuity(NewLefmCrackGrowthByGfem crackGrowthByGFEM, IPoint3d crackTip, double Q, double lambda, double theta) {
    for (int i = 0; i < crackTip.getCoords().length; i++) {
      this.initialPoint.add(i, crackTip.getCoords()[i]);
    }
    this.setQ(Q);
    this.setLambda(lambda);
    this.setTheta0(theta);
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

    double temp = Math.pow(lx, 2.0) + Math.pow(ly, 2.0);
    r = Math.sqrt(temp);

    if (r == 0) {
      theta = 0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0) {
        if (ly * lx < 0) {
          theta = 2.0 * Math.PI - theta; // 4th quadrant
        }
      } else if (lx < 0) {
        if (ly * lx > 0) {
          theta = 2.0 * Math.PI - theta; // 3rd quadrant
        }
      } else if (lx == 0) {
        if (ly < 0) {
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

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3.0 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / (1.0 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
    } else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
      k = 3.0 - 4.0 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
    } else {
		k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		//k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
			//	(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
	}

    double cost = Math.cos(this.theta0);
    double sint = Math.sin(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    IVector coordinates = new IVector(2);
    coordinates.setElement(0, currentNode.getX());
    coordinates.setElement(1, currentNode.getY());

    double ri = this.geometricProperties(coordinates).get(0);
    double thetai = this.geometricProperties(coordinates).get(1);

    thetai = thetai - this.theta0;
    if (thetai > Math.PI) {
      thetai = thetai - 2.0 * Math.PI;
    } else if (thetai < (-Math.PI)) {
      thetai = thetai + 2.0 * Math.PI;
    }

    double phiEps = ((Math.pow(r, lambda)) / (2.0 * g)) * (((k - q * (lambda + 1.0)) * Math.sin(lambda * theta)) - lambda * Math.sin((lambda - 2.0) * theta));
    double phiIEps = ((Math.pow(ri, lambda)) / (2.0 * g)) * (((k - q * (lambda + 1.0)) * Math.sin(lambda * thetai)) - lambda * Math.sin((lambda - 2.0) * thetai));

    double phiEta = ((-1.0) * (Math.pow(r, lambda)) / (2.0 * g)) * (((k + q * (lambda + 1.0)) * Math.cos(lambda * theta)) + lambda * Math.cos((lambda - 2.0) * theta));
    double phiIEta = ((-1.0) * (Math.pow(ri, lambda)) / (2.0 * g)) * (((k + q * (lambda + 1.0)) * Math.cos(lambda * thetai)) + lambda * Math.cos((lambda - 2.0) * thetai));

    ArrayList<Double> multipliersX = new ArrayList<Double>();
    ArrayList<Double> multipliersY = new ArrayList<Double>();
    double phi;
    double phiI;

    // in x direction
    phi = phiEps * cost - phiEta * sint;
    phiI = phiIEps * cost - phiIEta * sint;
    if (phiI != 0) {
      phi = (phi / phiI) - 1.0; // !Normalizing ad make zero on the point
    }
    multipliersX.add(phi);

    // in y direction
    phi = phiEps * sint + phiEta * cost;
    phiI = phiIEps * sint + phiIEta * cost;
    if (phiI != 0) {
      phi = (phi / phiI) - 1.0; // !Normalizing ad make zero on the point
    }
    multipliersY.add(phi);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

    multipliers.add(multipliersX);
    multipliers.add(multipliersY);

    // For 3D problems
 	ArrayList<Double> multipliersZ = new ArrayList<Double>();
 	//double phiZeta = Math.pow(r, (1 / lambda)) * Math.cos(theta / lambda) / (2 * g);
 	double phiZeta = Math.pow(r, (2 * lambda)) * Math.cos(theta * 2 * lambda) / (2 * g);
 	//double phiZeta = Math.pow(r, (lambda)) * Math.sin(theta * 3 * lambda) / (2 * g);
 	if (localElement.getLocalCartesianNodalCoordsMatrix().getNumCol() == 3) {
 		multipliersZ.add(phiZeta);
 		multipliers.add(multipliersZ);
 	}

    return multipliers;
  }

  /** {@inheritDoc} */
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3.0 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / (1.0 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
    } else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
      k = 3.0 - 4.0 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
    } else {
		k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		//k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
		//		(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
	}

    double sint = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < ((-1.0) * Math.PI)) {
      theta = theta + 2.0 * Math.PI;
    }

    IVector nodalPointCoordsInGlobalCoords = new IVector(2);
    nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
    nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());

    double ri = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2.0 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2.0 * Math.PI;
    }

    double phiIEps = ((Math.pow(ri, lambda)) / (2.0 * g)) * (((k - q * (lambda + 1.0)) * Math.sin(lambda * thetaI)) - lambda * Math.sin((lambda - 2.0) * thetaI));

    double phiIEta = ((-1.0) * (Math.pow(ri, lambda)) / (2.0 * g)) * (((k + q * (lambda + 1.0)) * Math.cos(lambda * thetaI)) + lambda * Math.cos((lambda - 2.0) * thetaI));

    double dr = ((a - x0) * cost + (b - y0) * sint) / r; // derivatives with
                                                         // respect to epsilon
    double dtheta = -(-(a - x0) * sint + (b - y0) * cost) / Math.pow(r, 2.0);

    double dPHIepsDeps = 1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k - q * (lambda + 1.0)) * Math.sin(lambda * theta) - lambda * Math.sin((lambda - 2.0) * theta))
        + Math.pow(r, lambda) / (2.0 * g) * ((k - q * (lambda + 1.0)) * (lambda * Math.cos(lambda * theta)) - lambda * (lambda - 2.0) * Math.cos((lambda - 2.0) * theta)) * dtheta;

    double dPHIetaDeps = -1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k + q * (lambda + 1.0)) * Math.cos(lambda * theta) + lambda * Math.cos((lambda - 2.0) * theta))
        - Math.pow(r, lambda) / (2.0 * g) * ((k + q * (lambda + 1.0)) * (-lambda * Math.sin(lambda * theta)) - lambda * (lambda - 2.0) * Math.sin((lambda - 2.0) * theta)) * dtheta;

	double dPHIzetaDeps = 1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
	
    dr = (-(a - x0) * sint + (b - y0) * cost) / r; // derivatives with respect
                                                   // to eta
    dtheta = ((a - x0) * cost + (b - y0) * sint) / Math.pow(r, 2.0);

    double dPHIepsDeta = 1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k - q * (lambda + 1.0)) * Math.sin(lambda * theta) - lambda * Math.sin((lambda - 2.0) * theta))
        + Math.pow(r, lambda) / (2.0 * g) * ((k - q * (lambda + 1.0)) * (lambda * Math.cos(lambda * theta)) - lambda * (lambda - 2.0) * Math.cos((lambda - 2.0) * theta)) * dtheta;

    double dPHIetaDeta = -1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k + q * (lambda + 1.0)) * Math.cos(lambda * theta) + lambda * Math.cos((lambda - 2.0) * theta))
        - Math.pow(r, lambda) / (2.0 * g) * ((k + q * (lambda + 1.0)) * (-lambda * Math.sin(lambda * theta)) - lambda * (lambda - 2.0) * Math.sin((lambda - 2.0) * theta)) * dtheta;
    double dPHIzetaDeta = 1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;

    double phiI = 0.0;
    double dPHIdx = 0.0;

    // in X direction
    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
    dPHIdx = dPHIepsDeps * Math.pow(cost, 2.0) + dPHIetaDeta * Math.pow(sint, 2.0) - (dPHIepsDeta + dPHIetaDeps) * sint * cost;
    phiI = phiIEps * cost - phiIEta * sint;
    if (phiI != 0) {
      dPHIdx = dPHIdx / phiI; // !Normalizing ad make zero on the point x_i,y_i
    }
    xDerivedMult1.add(dPHIdx);

    // in Y direction
    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
    dPHIdx = (dPHIepsDeps - dPHIetaDeta) * (sint * cost) - dPHIepsDeta * Math.pow(sint, 2.0) + dPHIetaDeps * Math.pow(cost, 2.0);
    phiI = phiIEps * sint + phiIEta * cost;
    if (phiI != 0) {
      dPHIdx = dPHIdx / phiI; // !Normalizing ad make zero on the point x_i,y_i
    }
    xDerivedMult2.add(dPHIdx);
	
	// em Z
	ArrayList<Double> xDerivedMult3 = new ArrayList<Double>();
	dPHIdx = dPHIzetaDeps * cost - dPHIzetaDeta * sint ;
	//	if (phiIZeta != 0) {
	//		dPHIdx = dPHIdx / phiIZeta; 
	//	}
	xDerivedMult3.add(dPHIdx);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

    xDerivedMult.add(xDerivedMult1);
    xDerivedMult.add(xDerivedMult2);
	xDerivedMult.add(xDerivedMult3);

    return xDerivedMult;
  }

  /** {@inheritDoc} */
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3.0 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / (1.0 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
    } else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
      k = 3.0 - 4.0 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
    } else {
		k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		//k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
			//	(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
	}

    double sint = Math.sin(this.theta0);
    double cost = Math.cos(this.theta0);

    double r = this.geometricProperties(naturalCoordsInGlobalCoords).get(0);
    double theta = this.geometricProperties(naturalCoordsInGlobalCoords).get(1);

    theta = theta - this.theta0;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < ((-1.0) * Math.PI)) {
      theta = theta + 2.0 * Math.PI;
    }

    IVector nodalPointCoordsInGlobalCoords = new IVector(2);
    nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
    nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());

    double ri = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    thetaI = thetaI - this.theta0;
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2.0 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2.0 * Math.PI;
    }

    double phiIEps = ((Math.pow(ri, lambda)) / (2.0 * g)) * (((k - q * (lambda + 1.0)) * Math.sin(lambda * thetaI)) - lambda * Math.sin((lambda - 2.0) * thetaI));

    double phiIEta = (-1 * (Math.pow(ri, lambda)) / (2.0 * g)) * (((k + q * (lambda + 1.0)) * Math.cos(lambda * thetaI)) + lambda * Math.cos((lambda - 2.0) * thetaI));

    double dr = ((a - x0) * cost + (b - y0) * sint) / r; // derivatives with
                                                         // respect to epsilon
    double dtheta = -(-(a - x0) * sint + (b - y0) * cost) / Math.pow(r, 2.0);

    double dPHIepsDeps = 1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k - q * (lambda + 1.0)) * Math.sin(lambda * theta) - lambda * Math.sin((lambda - 2.0) * theta))
        + Math.pow(r, lambda) / (2.0 * g) * ((k - q * (lambda + 1.0)) * (lambda * Math.cos(lambda * theta)) - lambda * (lambda - 2.0) * Math.cos((lambda - 2.0) * theta)) * dtheta;

    double dPHIetaDeps = -1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k + q * (lambda + 1.0)) * Math.cos(lambda * theta) + lambda * Math.cos((lambda - 2.0) * theta))
        - Math.pow(r, lambda) / (2.0 * g) * ((k + q * (lambda + 1.0)) * (-lambda * Math.sin(lambda * theta)) - lambda * (lambda - 2.0) * Math.sin((lambda - 2.0) * theta)) * dtheta;

	double dPHIzetaDeps = 1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
	
    dr = (-(a - x0) * sint + (b - y0) * cost) / r; // derivatives with respect
                                                   // to eta
    dtheta = ((a - x0) * cost + (b - y0) * sint) / Math.pow(r, 2.0);

    double dPHIepsDeta = 1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k - q * (lambda + 1.0)) * Math.sin(lambda * theta) - lambda * Math.sin((lambda - 2.0) * theta))
        + Math.pow(r, lambda) / (2.0 * g) * ((k - q * (lambda + 1.0)) * (lambda * Math.cos(lambda * theta)) - lambda * (lambda - 2.0) * Math.cos((lambda - 2.0) * theta)) * dtheta;

    double dPHIetaDeta = -1.0 / (2.0 * g) * lambda * Math.pow(r, (lambda - 1.0)) * dr * ((k + q * (lambda + 1.0)) * Math.cos(lambda * theta) + lambda * Math.cos((lambda - 2.0) * theta))
        - Math.pow(r, lambda) / (2.0 * g) * ((k + q * (lambda + 1.0)) * (-lambda * Math.sin(lambda * theta)) - lambda * (lambda - 2.0) * Math.sin((lambda - 2.0) * theta)) * dtheta;
	double dPHIzetaDeta = 1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
	
    double phiI = 0.0;
    double dPHIdy = 0.0;

    // in X direction
    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
    dPHIdy = (dPHIepsDeps - dPHIetaDeta) * (sint * cost) - dPHIetaDeps * Math.pow(sint, 2.0) + dPHIepsDeta * Math.pow(cost, 2.0);
    phiI = phiIEps * cost - phiIEta * sint;
    if (phiI != 0) {
      dPHIdy = dPHIdy / phiI; // !Normalizing ad make zero on the point x_i,y_i
    }
    yDerivedMult1.add(dPHIdy);

    // in Y direction
    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
    dPHIdy = dPHIepsDeps * Math.pow(sint, 2.0) + dPHIetaDeta * Math.pow(cost, 2.0) + (dPHIepsDeta + dPHIetaDeps) * sint * cost;
    phiI = phiIEps * sint + phiIEta * cost;
    if (phiI != 0) {
      dPHIdy = dPHIdy / phiI; // !Normalizing ad make zero on the point x_i,y_i
    }
    yDerivedMult2.add(dPHIdy);

    // em Z	
 	ArrayList<Double> yDerivedMult3 = new ArrayList<Double>();
	dPHIdy = dPHIzetaDeps * sint + dPHIzetaDeta * cost ;
 	//	if (phiIZeta != 0) {
 	//		dPHIdx = dPHIdx / phiIZeta; 
 	//	}
 	yDerivedMult3.add(dPHIdy);

    // all nodal dofs have the same multiplier, then:
    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

    yDerivedMult.add(yDerivedMult1);
    yDerivedMult.add(yDerivedMult2);
	yDerivedMult.add(yDerivedMult3);

    return yDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    return null;
  }

  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

    ArrayList<Double> yDerivedMult = new ArrayList<Double>();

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

    IMatrix derivedShapeFunctionY = derivedShapeFunction.getRow2(1);

    IMatrix yDevMultMatrix = derivedShapeFunctionY.mul2(nodalDisplacement);

    for (int i = 0; i < yDevMultMatrix.getNumCol(); i++) {
      yDerivedMult.set(i, yDevMultMatrix.getElement(0, i));
    }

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

  // BEGIN GETTERS AND SETTERS
  /**
   * getQ.
   * 
   * @return q.
   */
  public double getQ() {
    return q;
  }

  /**
   * setQ.
   * 
   * @param q q.
   */
  public void setQ(double q) {
    this.q = q;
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
   * F /** getLambda.
   * 
   * @return lambda.
   */
  public double getLambda() {
    return lambda;
  }

  /**
   * setLambda.
   * 
   * @param lambda to set.
   */
  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public ArrayList<Double> getInitialPoint() {
    return initialPoint;
  }

  public void setInitialPoint(ArrayList<Double> crackTip) {
    this.initialPoint = crackTip;
  }

  // END GETTERS AND SETTERS

  // BEGIN METHODS FROM SUPER CLASS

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
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    return null;
  }

  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

    ArrayList<Double> xDerivedMult = new ArrayList<Double>();

    return xDerivedMult;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
	 double dPHIdz = 0;
	ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
	zDerivedMult1.add(dPHIdz);
	ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
	zDerivedMult2.add(dPHIdz);
	ArrayList<Double> zDerivedMult3 = new ArrayList<Double>();
	zDerivedMult3.add(dPHIdz);

	ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
		
	zDerivedMult.add(zDerivedMult1);
	zDerivedMult.add(zDerivedMult2);
	zDerivedMult.add(zDerivedMult3);

	return zDerivedMult;
    
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {

    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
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
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setOriginalShape(Shape originalShape) {
    // TODO Auto-generated method stub

  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

}
