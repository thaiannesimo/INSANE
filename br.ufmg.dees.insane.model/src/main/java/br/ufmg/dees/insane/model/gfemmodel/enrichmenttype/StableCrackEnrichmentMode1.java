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
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a Stable crack enrichment for mode I, based on crack
 * enrichment class for SGFEM analysis.
 * 
 * @author Felicio Barros, Mohammad Malekan
 * @since August 2014
 */
public class StableCrackEnrichmentMode1 extends EnrichmentType {

 private Shape originalShape;
  
  private String label;
  private ArrayList<Double> initialPoint = new ArrayList<Double>();
  private double q;
  private double theta0; // distance between direction of the crack (in the way of crack growing) and cartesian coordinate x
                                    
              // --> more information see page 170 Finite Element Analysis B. Szabo and I. Babuska 1991
         
  private double lambda;

  /** {@inheritDoc} */
  public String getLabel() {
    return this.label;
  }

  /** {@inheritDoc} */
  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
                            

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / (1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
                                                  
    } else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
      k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
    }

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
    coordinates.setElement(0, currentNode.getX());
    coordinates.setElement(1, currentNode.getY());

    double r_i = this.geometricProperties(coordinates).get(0);
    double theta_i = this.geometricProperties(coordinates).get(1);

    theta_i = theta_i - this.theta0;
    if (theta_i > Math.PI) {
      theta_i = theta_i - 2 * Math.PI;
    } else if (theta_i < (-Math.PI)) {
      theta_i = theta_i + 2 * Math.PI;
    }
    
                           
    double phiEps = ((Math.pow(r, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.cos(lambda * theta)) - lambda * Math.cos((lambda - 2) * theta));
                            
    double phiIEps = ((Math.pow(r_i, lambda)) / (2 * g))* (((k - q * (lambda + 1)) * Math.cos(lambda * theta_i)) - lambda* Math.cos((lambda - 2) * theta_i));
                           
    double phiEta = ((Math.pow(r, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.sin(lambda * theta)) + lambda * Math.sin((lambda - 2) * theta));
                            
    double phiIEta = ((Math.pow(r_i, lambda)) / (2 * g))* (((k + q * (lambda + 1)) * Math.sin(lambda * theta_i)) + lambda* Math.sin((lambda - 2) * theta_i));

    // Original Enrichment Functions in X and Y directions
    ArrayList<Double> multipliersX = new ArrayList<Double>();
    ArrayList<Double> multipliersY = new ArrayList<Double>();
    double phi;
    double phiI;

    // in x
    phi = phiEps * cost - phiEta * sent;
    phiI = phiIEps * cost - phiIEta * sent;
//    if (phiI != 0) {
//      phi = (phi / phiI) - 1;
//    }
    multipliersX.add(phi);

    // in y
    phi = phiEps * sent + phiEta * cost;
    phiI = phiIEps * sent + phiIEta * cost;
//    if (phiI != 0) {
//      phi = (phi / phiI) - 1;
//    }
    multipliersY.add(phi);
    
    //------------------------------------------------------------------------------------------
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = originalShape.getShapeFunction(integPoint, cN);
        
    int problemDimension = cN.getNumCol();
    ArrayList<ElementNode> incidence = localElement.getIncidence();
    
    // Piecewise linear/bi-linear FE interpolant
    double shapeIX = 0;
    double shapeIY = 0;
    double shapeIZ = 0;

    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element
                                        
                                         
                                       
      
      IVector natCoordInGlobCoord = new IVector(2);
      natCoordInGlobCoord.setElement(0, localElement.getNode(contNode).getX());
      natCoordInGlobCoord.setElement(1, localElement.getNode(contNode).getY());
            
      double rNew = this.geometricProperties(natCoordInGlobCoord).get(0);
      double thetaNew = this.geometricProperties(natCoordInGlobCoord).get(1);

      thetaNew = thetaNew - this.theta0;
      if (thetaNew > Math.PI) {
        thetaNew = thetaNew - 2 * Math.PI;
      } else if (thetaNew < -Math.PI) {
        thetaNew = thetaNew + 2 * Math.PI;
      }
      
      double phiEpsNew = ((Math.pow(rNew, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.cos(lambda * thetaNew)) - lambda * Math.cos((lambda - 2) * thetaNew));
      double phiEtaNew = ((Math.pow(rNew, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.sin(lambda * thetaNew)) + lambda * Math.sin((lambda - 2) * thetaNew));
                               
                                                          

      double phiNewX;
      double phiNewY;     

      // in x
      phiNewX = phiEpsNew * cost - phiEtaNew * sent;
      phiI = phiIEps * cost - phiIEta * sent;
//      if (phiI != 0) {
//        phiNewX = (phiNewX / phiI) - 1;
//      }
      
      // in y
      phiNewY = phiEpsNew * sent + phiEtaNew * cost;
      phiI = phiIEps * sent +  phiIEta * cost;
//      if (phiI != 0) {
//        phiNewY = (phiNewY / phiI) - 1;
//      }

      if (problemDimension == 2) {
        double newValue = originalShapeFunction.getElement(contNode) * phiNewX;
        shapeIX += newValue;
        newValue = originalShapeFunction.getElement(contNode) * phiNewY;
        shapeIY += newValue;
      }
      if (problemDimension == 3) {
        double newValue = originalShapeFunction.getElement(contNode) * phiNewX;
        shapeIX += newValue;
        newValue = originalShapeFunction.getElement(contNode) * phiNewY;
        shapeIY += newValue;
        newValue = originalShapeFunction.getElement(contNode) * phiNewX;
        shapeIZ += newValue;
      }
    }
          
    // all nodal dofs have the same multiplier, then:
    // modified SGFEM enrichment functions
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    
    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
    
    if (problemDimension == 2) {
      stableMultiplyFuncX.add(multipliersX.get(0) - shapeIX);
      multipliers.add(stableMultiplyFuncX);
      stableMultiplyFuncY.add(multipliersY.get(0) - shapeIY);
      multipliers.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      stableMultiplyFuncX.add(multipliersX.get(0) - shapeIX);
      multipliers.add(stableMultiplyFuncX);
      stableMultiplyFuncY.add(multipliersY.get(0) - shapeIY);
      multipliers.add(stableMultiplyFuncY);
      stableMultiplyFuncZ.add(multipliersX.get(0) - shapeIZ);
      multipliers.add(stableMultiplyFuncZ);
    }
    
    return multipliers;
  }

  /** {@inheritDoc} */
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
                                       

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / (1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
                                                  
    } else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
      k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
    }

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

    double r_i = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double theta_i = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    theta_i = theta_i - this.theta0;
    if (theta_i > Math.PI) {
      theta_i = theta_i - 2 * Math.PI;
    } else if (theta_i < (-Math.PI)) {
      theta_i = theta_i + 2 * Math.PI;
    }
    
                            
    double phiIEps = ((Math.pow(r_i, lambda)) / (2 * g))* (((k - q * (lambda + 1)) * Math.cos(lambda * theta_i)) - lambda* Math.cos((lambda - 2) * theta_i));
                            
    double phiIEta = ((Math.pow(r_i, lambda)) / (2 * g))* (((k + q * (lambda + 1)) * Math.sin(lambda * theta_i)) + lambda* Math.sin((lambda - 2) * theta_i));
    
    double dr = ((a - x0) * cost + (b - y0) * sent) / r; // derivadas com relacao epsilon
                                       
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);
    
                            
    double PHI_i_eps = (Math.pow(r, lambda))/(2*g) * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) - lambda * Math.cos((lambda - 2) * theta));
                            
    double PHI_i_eta = (Math.pow(r, lambda))/(2*g) * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) + lambda * Math.sin((lambda - 2) * theta));

    double dPHIepsDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) 
        - lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) 
                                                    
            + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
    
    double dPHIetaDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) 
        + lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) 
                                                     
            + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

    dr = (-(a - x0) * sent + (b - y0) * cost) / r; // derivadas com relacao a eta
                             
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    double dPHIepsDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) 
        - lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) 
                                                    
            + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
    
    double dPHIetaDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) 
        + lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) 
                                                     
            + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

    double phiI = 0;
    double dPHIdx = 0;

    // Original Gradient of the Enrichment Functions in X direction
    ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
    dPHIdx = dPHIepsDeps * Math.pow(cost, 2) + dPHIetaDeta * Math.pow(sent, 2) - (dPHIepsDeta + dPHIetaDeps) * sent * cost;
                          
    phiI = PHI_i_eps * cost - PHI_i_eta * sent;
//    if (phiI != 0) {
//      dPHIdx = dPHIdx / phiI; // ! Normalizando e zerando no ponto
//                    // x_i,y_i
//    }
    xDerivedMult1.add(dPHIdx);

    // Original Gradient of the Enrichment Functions in Y direction
    ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
    dPHIdx = (dPHIepsDeps - dPHIetaDeta) * (sent * cost) - dPHIepsDeta * Math.pow(sent, 2) + dPHIetaDeps * Math.pow(cost, 2);
                      
    phiI = PHI_i_eps * sent + PHI_i_eta * cost;
//    if (phiI != 0) {
//      dPHIdx = dPHIdx / phiI; // ! Normalizando e zerando no ponto x_i, y_i
//    }
    xDerivedMult2.add(dPHIdx);
    
    //**************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
        
    int problemDimension = cN.getNumCol();

    ArrayList<ElementNode> incidence = localElement.getIncidence();
    
    // calculating jacobian
    int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(derivedOrigShapeFunction, cN);

    IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

    // inverse of jacobian
    if (jacobianNumRows == jacobianNumCol) {
      if (problemDimension == 1) {
        j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
      } else if (problemDimension == 2) {
        j1.setElement(0, 0, jacobian.getElement(1, 1));
        j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
        j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
        j1.setElement(1, 1, jacobian.getElement(0, 0));
        j1.transpose();
        j1.setScale(1.0 / jacobian.determinantLU());
      } else if (problemDimension == 3) {
        j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
        j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
        j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));
                                      
                                                 
                                      
                                            
                                      
                                                 
                                      
                                            
                                      

        j1.transpose();
        j1.setScale((1.0 / (jacobian.determinantLU())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
                                                   
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);
    
    // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    double newXDerivedShapeFunction0 = 0;
    double newYDerivedShapeFunction0 = 0;
    double newZDerivedShapeFunction0 = 0;
        
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element
                                        
                                         
                                       
      
      IVector natCoordInGlobCoord = new IVector(2);
      natCoordInGlobCoord.setElement(0, localElement.getNode(contNode).getX());
      natCoordInGlobCoord.setElement(1, localElement.getNode(contNode).getY());
            
      double rNew = this.geometricProperties(natCoordInGlobCoord).get(0);
      double thetaNew = this.geometricProperties(natCoordInGlobCoord).get(1);

      thetaNew = thetaNew - this.theta0;
      if (thetaNew > Math.PI) {
        thetaNew = thetaNew - 2 * Math.PI;
      } else if (thetaNew < -Math.PI) {
        thetaNew = thetaNew + 2 * Math.PI;
      }
      
      double phiEpsNew = ((Math.pow(rNew, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.cos(lambda * thetaNew)) - lambda * Math.cos((lambda - 2) * thetaNew));
      double phiEtaNew = ((Math.pow(rNew, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.sin(lambda * thetaNew)) + lambda * Math.sin((lambda - 2) * thetaNew));
                               
                                                          

      double phiNewX;
      double phiNewY;     

      // in x
      phiNewX = phiEpsNew * cost - phiEtaNew * sent;
      phiI = phiIEps * cost - phiIEta * sent;
//      if (phiI != 0) {
//        phiNewX = (phiNewX / phiI) - 1;
//      }
      
      // in y
      phiNewY = phiEpsNew * sent + phiEtaNew * cost;
      phiI = phiIEps * sent +  phiIEta * cost;
//      if (phiI != 0) {
//        phiNewY = (phiNewY / phiI) - 1;
//      }

      if (problemDimension == 2) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * phiNewX;
        newXDerivedShapeFunction0 += newValue;
        
        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * phiNewY;
        newYDerivedShapeFunction0 += newValue;
      }
      if (problemDimension == 3) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * phiNewX;
        newXDerivedShapeFunction0 += newValue;
        
        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * phiNewY;
        newYDerivedShapeFunction0 += newValue;
        
        newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * phiNewY;
        newZDerivedShapeFunction0 += newValue;
      }
      }

    
    // all nodal dofs have the same multiplier, then:
    // modified SGFEM X-derived enrichment functions
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    
    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
    
    if (problemDimension == 2) {
      stableMultiplyFuncX.add(xDerivedMult1.get(0) - newXDerivedShapeFunction0);
      xDerivedMult.add(stableMultiplyFuncX);
      stableMultiplyFuncY.add(xDerivedMult2.get(0) - newYDerivedShapeFunction0);
      xDerivedMult.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      stableMultiplyFuncX.add(xDerivedMult1.get(0) - newXDerivedShapeFunction0);
      xDerivedMult.add(stableMultiplyFuncX);
      stableMultiplyFuncY.add(xDerivedMult2.get(0) - newYDerivedShapeFunction0);
      xDerivedMult.add(stableMultiplyFuncY);
      stableMultiplyFuncZ.add(xDerivedMult2.get(0) - newZDerivedShapeFunction0);
      xDerivedMult.add(stableMultiplyFuncZ);
    }

    return xDerivedMult;
  }

  /** {@inheritDoc} */
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] integPoint, ElementNode currentNode, Element localElement) {
                                       

    double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / (1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
                                                  
    }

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

    double r_i = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
    double theta_i = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

    theta_i = theta_i - this.theta0;
    if (theta_i > Math.PI) {
      theta_i = theta_i - 2 * Math.PI;
    } else if (theta_i < (-Math.PI)) {
      theta_i = theta_i + 2 * Math.PI;
    }
    
                            
    double phiIEps = ((Math.pow(r_i, lambda)) / (2 * g))* (((k - q * (lambda + 1)) * Math.cos(lambda * theta_i)) - lambda* Math.cos((lambda - 2) * theta_i));
                            
    double phiIEta = ((Math.pow(r_i, lambda)) / (2 * g))* (((k + q * (lambda + 1)) * Math.sin(lambda * theta_i)) + lambda* Math.sin((lambda - 2) * theta_i));

                            
    double PHI_i_eps = (Math.pow(r, lambda))/(2*g) * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) - lambda * Math.cos((lambda - 2) * theta));
                            
    double PHI_i_eta = (Math.pow(r, lambda))/(2*g) * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) + lambda * Math.sin((lambda - 2) * theta));
    
    double dr = ((a - x0) * cost + (b - y0) * sent) / r; // derivadas com relacao a epsilon
                                       
    double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

    double dPHIepsDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) 
        - lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) 
                                                    
            + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
    
    double dPHIetaDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) 
        + lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) 
                                                     
            + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

    dr = (-(a - x0) * sent + (b - y0) * cost) / r; // derivadas com relacao a eta
                             
    dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

    double dPHIepsDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) 
        - lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) 
                                                    
            + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
    
    double dPHIetaDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) 
        + lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) 
                                                     
            + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

    double phiI = 0;
    double dPHIdy = 0;

    // Original Gradient of the Enrichment Functions in X direction
    ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
    dPHIdy = (dPHIepsDeps - dPHIetaDeta) * (sent * cost) - dPHIetaDeps * Math.pow(sent, 2) + dPHIepsDeta * Math.pow(cost, 2);
                      
    phiI = PHI_i_eps * cost - PHI_i_eta * sent;
//    if (phiI != 0) {
//      dPHIdy = dPHIdy / phiI; // ! Normalizando e zerando no ponto x_i,y_i
//    }
    yDerivedMult1.add(dPHIdy);

    // Original Gradient of the Enrichment Functions in Y direction
    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
    dPHIdy = dPHIepsDeps * Math.pow(sent, 2) + dPHIetaDeta * Math.pow(cost, 2) + (dPHIepsDeta + dPHIetaDeps) * sent * cost;
                          
    phiI = PHI_i_eps * sent + PHI_i_eta * cost;
//    if (phiI != 0) {
//      dPHIdy = dPHIdy / phiI; // ! Normalizando e zerando no ponto x_i,y_i
//    }
    yDerivedMult2.add(dPHIdy);

    //**************************************************************************************
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedOrigShapeFunction = originalShape.getDerivedShapeFunction(integPoint, cN);
        
    int problemDimension = cN.getNumCol();

    ArrayList<ElementNode> incidence = localElement.getIncidence();
    
    // calculating jacobian
    int jacobianNumRows = derivedOrigShapeFunction.getNumRow();
    int jacobianNumCol = cN.getNumCol();
    IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
    jacobian.mul(derivedOrigShapeFunction, cN);

    IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);

    // inverse of jacobian
    if (jacobianNumRows == jacobianNumCol) {
      if (problemDimension == 1) {
        j1.setElement(0, 0, (1 / jacobian.getElement(0, 0)));
      } else if (problemDimension == 2) {
        j1.setElement(0, 0, jacobian.getElement(1, 1));
        j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
        j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
        j1.setElement(1, 1, jacobian.getElement(0, 0));
        j1.transpose();
        j1.setScale(1.0 / jacobian.determinantLU());
      } else if (problemDimension == 3) {
        j1.setElement(0, 0, (((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(0, 1, (-1) * (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(1, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(0, 2, (((jacobian.getElement(1, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(1, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 0, (-1) * (((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 1)))));
        j1.setElement(1, 1, (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(2, 0)))));
        j1.setElement(1, 2, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(2, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(2, 0)))));
        j1.setElement(2, 0, (((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 1)))));
        j1.setElement(2, 1, (-1) * (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 2))) - ((jacobian.getElement(0, 2)) * (jacobian.getElement(1, 0)))));
        j1.setElement(2, 2, (((jacobian.getElement(0, 0)) * (jacobian.getElement(1, 1))) - ((jacobian.getElement(0, 1)) * (jacobian.getElement(1, 0)))));
                                      
                                                 
                                      
                                            
                                      
                                                 
                                      
                                            
                                      

        j1.transpose();
        j1.setScale((1.0 / (jacobian.determinantLU())));
      }
    } else {
      j1 = new IMatrix(1, 1);
      j1.setElement(0, 0, 1 / (Math.sqrt(Math.pow(jacobian.getElement(0, 0), 2.0) + Math.pow(jacobian.getElement(0, 1), 2.0) + Math.pow(jacobian.getElement(0, 2), 2.0))));
                                                   
      problemDimension = 1;
    }

    // calculating PUGlobalDerived
    IMatrix puGlobalDerivedShapeFunction = new IMatrix(problemDimension, derivedOrigShapeFunction.getNumCol());
    puGlobalDerivedShapeFunction.mul(j1, derivedOrigShapeFunction);
    
    // creating new ArrayLists (final DerivedShapeFunction)
    // Gradient of the piecewise linear/bi-linear FE interpolant
    double newXDerivedShapeFunction0 = 0;
    double newYDerivedShapeFunction0 = 0;
    double newZDerivedShapeFunction0 = 0;
        
    int numberOfNodes = incidence.size();
    for (int contNode = 0; contNode < numberOfNodes; contNode++) { // loop over nodes of the local element
                                        
                                         
                                       
      
      IVector natCoordInGlobCoord = new IVector(2);
      natCoordInGlobCoord.setElement(0, localElement.getNode(contNode).getX());
      natCoordInGlobCoord.setElement(1, localElement.getNode(contNode).getY());
            
      double rNew = this.geometricProperties(natCoordInGlobCoord).get(0);
      double thetaNew = this.geometricProperties(natCoordInGlobCoord).get(1);

      thetaNew = thetaNew - this.theta0;
      if (thetaNew > Math.PI) {
        thetaNew = thetaNew - 2 * Math.PI;
      } else if (thetaNew < -Math.PI) {
        thetaNew = thetaNew + 2 * Math.PI;
      }
      
      double phiEpsNew = ((Math.pow(rNew, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.cos(lambda * thetaNew)) - lambda * Math.cos((lambda - 2) * thetaNew));
      double phiEtaNew = ((Math.pow(rNew, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.sin(lambda * thetaNew)) + lambda * Math.sin((lambda - 2) * thetaNew));
                               
                                                          

      double phiNewX;
      double phiNewY;     

      // in x
      phiNewX = phiEpsNew * cost - phiEtaNew * sent;
      phiI = phiIEps * cost - phiIEta * sent;
//      if (phiI != 0) {
//        phiNewX = (phiNewX / phiI) - 1;
//      }
      
      // in y
      phiNewY = phiEpsNew * sent + phiEtaNew * cost;
      phiI = phiIEps * sent + phiIEta * cost;
//      if (phiI != 0) {
//        phiNewY = (phiNewY / phiI) - 1;
//      }

      if (problemDimension == 2) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * phiNewX;
        newXDerivedShapeFunction0 += newValue;
        
        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * phiNewY;
        newYDerivedShapeFunction0 += newValue;
      }
      if (problemDimension == 3) {
        double newValue = puGlobalDerivedShapeFunction.getElement(0, contNode) * phiNewX;
        newXDerivedShapeFunction0 += newValue;
        
        newValue = puGlobalDerivedShapeFunction.getElement(1, contNode) * phiNewY;
        newYDerivedShapeFunction0 += newValue;
        
        newValue = puGlobalDerivedShapeFunction.getElement(2, contNode) * phiNewY;
        newZDerivedShapeFunction0 += newValue;
      }
      }

    
    // all nodal dofs have the same multiplier, then:
    // modified SGFEM Y-derived enrichment functions
    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    
    ArrayList<Double> stableMultiplyFuncX = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncY = new ArrayList<Double>();
    ArrayList<Double> stableMultiplyFuncZ = new ArrayList<Double>();
    
    if (problemDimension == 2) {
      stableMultiplyFuncX.add(yDerivedMult1.get(0) - newXDerivedShapeFunction0);
      yDerivedMult.add(stableMultiplyFuncX);
      stableMultiplyFuncY.add(yDerivedMult2.get(0) - newYDerivedShapeFunction0);
      yDerivedMult.add(stableMultiplyFuncY);
    }
    if (problemDimension == 3) {
      stableMultiplyFuncX.add(yDerivedMult1.get(0) - newXDerivedShapeFunction0);
      yDerivedMult.add(stableMultiplyFuncX);
      stableMultiplyFuncY.add(yDerivedMult2.get(0) - newYDerivedShapeFunction0);
      yDerivedMult.add(stableMultiplyFuncY);
      stableMultiplyFuncZ.add(yDerivedMult2.get(0) - newZDerivedShapeFunction0);
      yDerivedMult.add(stableMultiplyFuncZ);
    }

    return yDerivedMult;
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
   * @return q.
   */
  public double getQ() {
    return q;
  }

  /**
   * @param q double.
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
   * @return initialPoint
   */
  public ArrayList<Double> getInitialPoint() {
    return initialPoint;
  }                   
            
   

   
  /** @param initialPoint points.
   */
  public void setInitialPoint(ArrayList<Double> initialPoint) {
    this.initialPoint = initialPoint;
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

  /**
   * @return lambda.
   */
  public double getLambda() {
    return lambda;
  }

  /**
   * @param lambda to set.
   */
  public void setLambda(double lambda) {
    this.lambda = lambda;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, 
      double[] integPoint, ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  

  /**
   * @return the original shape
   */
  public Shape getOriginalShape() {
    return originalShape;
  }

   
  /** Set the original shape.
   
   * @param originalShape original shape.
   */
  public void setOriginalShape(Shape originalShape) {
    this.originalShape = originalShape;
  }

  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
      Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
      Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
      Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
      IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
      Element localElement) {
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
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode) {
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
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
      IVector coordsOfxq, MfreeNode mfreeNode, Element element,
      ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
}