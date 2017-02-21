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
package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class to compute Interaction integral, I, aiming to calculate mode i & ii SIF for planes stress and
 * mode i, ii & iii for Reissner-Mindlin plates.
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 * @see An extended finite element library, Bordas et al., Int. J. Numer. Meth. Engng, 2006; n.2, pp. 1-33
 * @see An Object-Oriented approach to the XFEM with Applications to Fracture Mechanics, Nguyen Vinh Phu, 2005 
 * @see Modeling fracture in Mindlin–Reissner plates with the extended finite element method, Dolbow et al, 2000
 * @see An extended finite element method with discontinuous enrichment for applied mechanics, John Dolbow_PhD dissertation, 1999 
 */
public class computeInteractionIntegral {
  private Model model;
  //private crackData crackData;
  private double thetaCrack;
  private IPoint3d crackTipPoint;// = new ArrayList<Double>();
  private double integRadius;
  private int[] fractureModes;
  int firstOrLastPoint;
  
  public computeInteractionIntegral (IPoint3d crackTip, double theta, double integrationRadius, int[] fracModes, Model model) { 
    this.crackTipPoint = crackTip;
    this.thetaCrack = theta;
    this.integRadius = integrationRadius;
    this.fractureModes = fracModes;
    this.model = model;
  }
  
  public computeInteractionIntegral (IPoint3d crackTip, double theta, double integrationRadius, int[] fracModes, Model model, int firstOrLastPoint) {  
    this.crackTipPoint = crackTip;
    this.thetaCrack = theta;
    this.integRadius = integrationRadius;
    this.fractureModes = fracModes;
    this.model = model;
    this.firstOrLastPoint = firstOrLastPoint;
  }
  
  /**
   * compute the interaction integral for SIF calculation.
   * Steps:
   * 1- detection of the elements on which we integrate
   * 2- loop over these elements
   * 3- loop over Gauss points
   * 4- computation of stress, strain in "LOCAL COORDINATES"!
   * 5- computation of the auxiliary fields: AuxStress and AuxEps and AuxGradDisp
   * 6- computation of I1 (for K_I) and I2 (For K_II)
   * @throws Exception 
   */
  public ArrayList<Double> getInteractionIntegral() throws Exception {
    ArrayList<Double> InteractionIntegral = new ArrayList<Double>();
    double[] I = {0, 0};
    double dqdx1;
    double dqdx2;
    // inclination angle and rotation matrix
    IMatrix r = new IMatrix(2, 2);
    double alpha = thetaCrack;//this.getCrackData().getCrackDirectionAngle();
    r.setElement(0, 0, Math.cos(alpha));
    r.setElement(0, 1, Math.sin(alpha));
    r.setElement(1, 0, -Math.sin(alpha)); 
    r.setElement(1, 1, Math.cos(alpha));
    
    IMatrix rTranspose = r.transpose3();
    
      // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
    //radius of interaction integral domain
    double radius = this.integRadius * Math.sqrt(this.getMyArea(this.getCrackTipElement()));
    ListIterator<Element> elements = this.getElementsIntIntegral2(radius).listIterator();
  //  ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    while (elements.hasNext()) {
      Element element = elements.next();
      //Displacement
      IVector dispVecTemp = new IVector(element.getStateVariables());
      IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
      IVector dispVector = new IVector(cN.getNumCol() * cN.getNumRow());
      int cnt = 0;
      int cnt1 = 0;
      ArrayList<Double> q = new ArrayList<Double>();
      for (int i = 0; i < element.getIncidence().size(); i++) {
        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();
        double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
        if (rad <= radius) {
          q.add(1.0);
        } else {
          q.add(0.0);
        }
        if (element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() == cN.getNumCol()) {
          for (int j = 0; j < cN.getNumCol(); j++) {
            dispVector.addElement(cnt, dispVecTemp.getElement(cnt1));
            cnt++;
            cnt1++;
          }
        } else if (element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() > cN.getNumCol()) {
          for (int j = 0; j < cN.getNumCol(); j++) {
            dispVector.addElement(cnt, dispVecTemp.getElement(cnt1));
            cnt++;
            cnt1++;
          }
          int diff = element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() - cN.getNumCol();
          cnt1 += diff;
        }
        
      }
      
      //Loop over Element Gauss points
      ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
      //number of Gauss points in each element
      Shape shape = element.getShape();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//        IVector origShapeFunc = shape.getOriginalShape().getShapeFunction(naturalCoords, cN);
        IMatrix origDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN);
  //      IMatrix shapeFunction = ((EnrichedShape) shape).getShapeFunction(naturalCoords, element);
  //      IMatrix derivedShapeFunc = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, element);
  //      IMatrix shapeFunc = element.getAnalysisModel().getStateVariablesOperator(origDerivedShapeFunction, shapeFunction, cN);
  //      IMatrix derivedShapeFunction = element.getAnalysisModel().getInternalVariablesOperator(derivedShapeFunc, 
  //          origDerivedShapeFunction, origShapeFunc, cN);
  
        // calculating jacobian
        int jacobianNumRows = origDerivedShapeFunction.getNumRow();
        int jacobianNumCol = cN.getNumCol();
        IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
        jacobian.mul(origDerivedShapeFunction, cN);
  
  //      // inverse of jacobian
        IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
        j1.setElement(0, 0, jacobian.getElement(1, 1));
        j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
        j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
        j1.setElement(1, 1, jacobian.getElement(0, 0));
        j1.transpose();
        j1.setScale(1.0 / jacobian.determinantLU());
        
        // calculating PUGlobalDerived
        double jac = element.getAnalysisModel().getJacobianTransformation(origDerivedShapeFunction, cN);
        IMatrix puGlobalDerivedShapeFunc = new IMatrix(origDerivedShapeFunction.getNumRow(), origDerivedShapeFunction.getNumCol());
        puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);
  //      puGlobalDerivedShapeFunc.setScale(jac);
        
        
  //      IMatrix dU1dxTemp = new IMatrix(dispVector.getSize() / cN.getNumRow(), cN.getNumCol());
        IMatrix dU1dx = new IMatrix(2, 2);
        //Converting displacement vector to a matrix
        IMatrix disp = new IMatrix(cN.getNumRow(), cN.getNumCol());
        int count = 0;
        for (int j = 0; j < disp.getNumRow(); j++) {
          for (int k = 0; k < disp.getNumCol(); k++) {
            disp.setElement(j, k, dispVector.getElement(count));
            count++;
          }
        }
        dU1dx.mul(origDerivedShapeFunction, disp);
//        dU1dx.mul(puGlobalDerivedShapeFunc, disp);// dU1dx(1, 1) is du1/dx, dU1dx(1, 2) is du1/dy,
                                                  // dU1dx(2, 1) is du2/dx, dU1dx(2, 2) is du2/dy
        
        // COMPUTE DERIVATIVES OF WEIGHT FUNCTION Q 
        double dqdx = 0.0; 
        double dqdy = 0.0;
        for (int i = 0; i < element.getIncidence().size(); i++) {
          dqdx += puGlobalDerivedShapeFunc.getElement(0, i) * q.get(i);  // derivative of q w.r.t global x
          dqdy += puGlobalDerivedShapeFunc.getElement(1, i) * q.get(i);  // derivative of q w.r.t global y
        }
        dqdx1 =  dqdx * Math.cos(alpha) + dqdy * Math.sin(alpha);
        dqdx2 = -dqdx * Math.sin(alpha) + dqdy * Math.cos(alpha);
  
        // COMPUTE THE STRESS OF ELEM AT GAUSS POINT GP
        IVector sigma = element.getPointDualInternalVariables(naturalCoords);
//        IVector LocalSigma = element.getPointDualInternalVariables(naturalCoords);
  
        // TRANSFORM THESE TERMS OF STATE (1) TO LOCAL CRACK TIP COORDINATE SYSTEM
        // using formula : (rot_matrix)*H*(rot_matrix)' 
        IMatrix rdu1dx = r.mul2(dU1dx);                        
        IMatrix LocalGradDisp = rdu1dx.mul2(rTranspose); 
//        IMatrix LocalGradDisp = dU1dx;
  
        IVector LocalSigma = new IVector(3);
        double C2T = Math.cos(2 * alpha) ;
        double S2T = Math.sin(2 * alpha) ;
  
        LocalSigma.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 
            0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T + sigma.getElement(2) * S2T );
        LocalSigma.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 
            0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T - sigma.getElement(2) * S2T );
        LocalSigma.setElement(2, sigma.getElement(2) * C2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * S2T);
  
        // COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
        IVector AuxEps = new IVector(3);
        IVector AuxStress = new IVector(3);
        IMatrix AuxGradDisp = new IMatrix(2, 2);
        
        // loop on modes
        for (int k = 0; k < this.fractureModes.length; k++) {
          AuxEps = this.getAuxEps(element, naturalCoords, this.fractureModes[k]);
          AuxStress = this.getAuxStress(element, naturalCoords, this.fractureModes[k]);
          AuxGradDisp = this.getAuxGradDisp(element, naturalCoords, this.fractureModes[k]);
  
          // compute the interaction strain energy W(1,2)= sigma_{ij}*epsilon_{ij}    
          double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 
              2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + LocalSigma.getElement(1) * AuxEps.getElement(1);
          // computing terms in the interaction integral ...
          double I1 = (LocalSigma.getElement(0) * AuxGradDisp.getElement(0, 0) + LocalSigma.getElement(2) * AuxGradDisp.getElement(1, 0)) * dqdx1 + 
              (LocalSigma.getElement(2) * AuxGradDisp.getElement(0, 0) + LocalSigma.getElement(1) * AuxGradDisp.getElement(1, 0)) * dqdx2;
  
          double I2 = (AuxStress.getElement(0) * LocalGradDisp.getElement(0, 0) + AuxStress.getElement(2) * LocalGradDisp.getElement(1, 0)) * dqdx1 +
                (AuxStress.getElement(2) * LocalGradDisp.getElement(0, 0) + AuxStress.getElement(1) * LocalGradDisp.getElement(1, 0)) * dqdx2;
          
          I[k] += (I1 + I2 - W * dqdx1) * degeneration.getRepresentation().getWeight() * jac;
        }
      }
      
    } // end of loop over elements over integration circle
    double E = 0;
    if (this.getCrackTipElement().getAnalysisModel() instanceof GFemPlaneStress) {
      E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    } else if (this.getCrackTipElement().getAnalysisModel() instanceof GFemPlaneStrain) {
      E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase()) / 
          (1 - Math.pow(this.getCrackTipElement().getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"), 2));
    }
    for (int i = 0; i < I.length; i++) {
      if (i == 0) {
        InteractionIntegral.add(E * I[0] / 2);
      } else if (i == 1) {
        InteractionIntegral.add(E * I[1] / 2);
      }
    }
    return InteractionIntegral;
  }
  
   public ArrayList<Double> getInteractionIntegral_new() throws Exception {
      ArrayList<Double> InteractionIntegral = new ArrayList<Double>();
      double[] I = {0, 0};
      double dqdx1, dqdx2;
      // inclination angle and rotation matrix
      IMatrix r = new IMatrix(2, 2);
      double alpha = thetaCrack;//this.getCrackData().getCrackDirectionAngle();
      r.setElement(0, 0, Math.cos(alpha));
      r.setElement(0, 1, Math.sin(alpha));
      r.setElement(1, 0, -Math.sin(alpha)); 
      r.setElement(1, 1, Math.cos(alpha));
      
      IMatrix rTranspose = r.transpose3();
      
        // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
      //radius of interaction integral domain
      double radius = this.integRadius * Math.sqrt(this.getMyArea(this.getCrackTipElement()));
      ListIterator<Element> elements = this.getElementsIntIntegral2(radius).listIterator();
  //    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
      while (elements.hasNext()) {
        Element element = elements.next();
        ArrayList<Double> q = new ArrayList<Double>();
        for (int i = 0; i < element.getIncidence().size(); i++) {
          double xp = element.getIncidence().get(i).getX();
          double yp = element.getIncidence().get(i).getY();
          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
          if (rad <= radius) {
            q.add(1.0);
          } else {
            q.add(0.0);
          }
        }
        
        //Displacement
        IVector dispVector = new IVector(element.getStateVariables());
        //Loop over Element Gauss points
        ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
        //number of Gauss points in each element
        Shape shape = element.getShape();
        IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
        while (gns.hasNext()) {
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IMatrix origDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN);
  
          // calculating jacobian
          int jacobianNumRows = origDerivedShapeFunction.getNumRow();
          int jacobianNumCol = cN.getNumCol();
          IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
          jacobian.mul(origDerivedShapeFunction, cN);
  
          // inverse of jacobian
          IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
          j1.setElement(0, 0, jacobian.getElement(1, 1));
          j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
          j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
          j1.setElement(1, 1, jacobian.getElement(0, 0));
          j1.transpose();
          j1.setScale(1.0 / jacobian.determinantLU());
          
          // calculating PUGlobalDerived
          IMatrix puGlobalDerivedShapeFunc = new IMatrix(2, origDerivedShapeFunction.getNumCol());
          puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);
          
          
          IMatrix dU1dx = new IMatrix(2, 2);
          //Converting displacement vector to a matrix
          IMatrix disp = new IMatrix(4, 2);
          for (int j = 0; j < disp.getNumRow(); j++) {
            disp.setElement(j, 0, dispVector.getElement(2 * j));
            disp.setElement(j, 1, dispVector.getElement(2 * j + 1));
          }
          dU1dx.mul(puGlobalDerivedShapeFunc, disp);// dU1dx(1, 1) is du1/dx, dU1dx(1, 2) is du1/dy,
                                // dU1dx(2, 1) is du2/dx, dU1dx(2, 2) is du2/dy
          
          // COMPUTE DERIVATIVES OF WEIGHT FUNCTION Q 
          double dqdx = 0.0; 
          double dqdy = 0.0;
          for (int i = 0; i < element.getIncidence().size(); i++) {
            dqdx += puGlobalDerivedShapeFunc.getElement(0, i) * q.get(i);  // derivative of q w.r.t global x
            dqdy += puGlobalDerivedShapeFunc.getElement(1, i) * q.get(i);  // derivative of q w.r.t global y
          }
          dqdx1 =  dqdx * Math.cos(alpha) + dqdy * Math.sin(alpha);
          dqdx2 = -dqdx * Math.sin(alpha) + dqdy * Math.cos(alpha);
  
          // COMPUTE THE STRESS OF ELEM AT GAUSS POINT GP
  //        IVector epsilon = element.getPointInternalVariables(degeneration);//matrixB.mul(disp);
          IVector sigma = element.getPointDualInternalVariables(naturalCoords);//.getC().mul(epsilon);
  
          // TRANSFORM THESE TERMS OF STATE (1) TO LOCAL CRACK TIP COORDINATE SYSTEM
          // using formula : (rot_matrix)*H*(rot_matrix)' 
          IMatrix rdu1dx = r.mul2(dU1dx);                        
          IMatrix LocalGradDisp = rdu1dx.mul2(rTranspose);          
  
          IVector LocalSigma = new IVector(3);
          double C2T = Math.cos(2 * alpha) ;
          double S2T = Math.sin(2 * alpha) ;
  
          LocalSigma.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 
              0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T + sigma.getElement(2) * S2T );
          LocalSigma.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 
              0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T - sigma.getElement(2) * S2T );
          LocalSigma.setElement(2, sigma.getElement(2) * C2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * S2T);
  
          // COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
          IVector AuxEps = new IVector(3);
          IVector AuxStress = new IVector(3);
          IMatrix AuxGradDisp = new IMatrix(2, 2);
          
          // loop on modes
          for (int k = 0; k < this.fractureModes.length; k++) {
            AuxEps = this.getAuxEps_new(element, naturalCoords, this.fractureModes[k]);
            AuxStress = this.getAuxStress_new(element, naturalCoords, this.fractureModes[k]);
            AuxGradDisp = this.getAuxGradDisp_new(element, naturalCoords, this.fractureModes[k]);
  
            // compute the interaction strain energy W(1,2)= sigma_{ij}*epsilon_{ij}    
            double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 
                2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + LocalSigma.getElement(1)*AuxEps.getElement(1);
            // computing terms in the interaction integral ...
            double I1 = (LocalSigma.getElement(0) * AuxGradDisp.getElement(0, 0) + LocalSigma.getElement(2) * AuxGradDisp.getElement(1, 0)) * dqdx1 + 
                (LocalSigma.getElement(2) * AuxGradDisp.getElement(0, 0) + LocalSigma.getElement(1) * AuxGradDisp.getElement(1, 0)) * dqdx2;
  
            double I2 = (AuxStress.getElement(0) * LocalGradDisp.getElement(0, 0) + AuxStress.getElement(2) * LocalGradDisp.getElement(1, 0)) * dqdx1 +
                  (AuxStress.getElement(2) * LocalGradDisp.getElement(0, 0) + AuxStress.getElement(1) * LocalGradDisp.getElement(1, 0)) * dqdx2;
            
            I[k] += (I1 + I2 - W * dqdx1) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
          }
        }
        
      } // end of loop over elements over integration circle
      double E = 0;
      if (this.getCrackTipElement().getAnalysisModel() instanceof GFemPlaneStress) {
        E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
      } else if (this.getCrackTipElement().getAnalysisModel() instanceof GFemPlaneStrain) {
        E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase()) / 
            (1 - Math.pow(this.getCrackTipElement().getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"), 2));
      }
      for (int i = 0; i < I.length; i++) {
        if (i == 0) {
          InteractionIntegral.add(E * I[0] / 2);
        } else if (i == 1) {
          InteractionIntegral.add(E * I[1] / 2);
        }
      }
      return InteractionIntegral;
    }
  
  /**
   * compute the interaction integral for Reissner-Mindlin plate to calculate the SIF.
   * Steps:
   * 1- detection of the elements on which we integrate
   * 2- loop over these elements
   * 3- loop over Gauss points
   * 4- computation of the auxiliary fields: AuxEps and AuxGradDisp
   * 5- computation of I1 (for K_I), I2 (For K_II), and I3 (For K_III)
   * @throws Exception 
   */
  @SuppressWarnings("unchecked")
  public ArrayList<Double> getInteractionIntegralPlate() throws Exception {
    ArrayList<Double> InteractionIntegral = new ArrayList<Double>();
    double[] I = {0, 0, 0};
    double mult = 1.0;
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double thickness = this.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
    // Shear modulus
    double mu = E / (2 * (1 + nu));
    
    double dqdx1;
    double dqdx2;
    // inclination angle and rotation matrix
    IMatrix r = new IMatrix(3, 3);
    double alpha = thetaCrack;//this.getCrackData().getCrackDirectionAngle();
    r.setElement(0, 0, Math.pow(Math.cos(alpha), 2));
    r.setElement(0, 1, Math.pow(Math.sin(alpha), 2));
    r.setElement(0, 2, 2 * Math.sin(alpha) * Math.sin(alpha));
    r.setElement(1, 0, Math.pow(Math.sin(alpha), 2)); 
    r.setElement(1, 1, Math.pow(Math.cos(alpha), 2));
    r.setElement(1, 2, -2 * Math.sin(alpha) * Math.sin(alpha));
    r.setElement(2, 0, -Math.sin(alpha) * Math.sin(alpha));
    r.setElement(2, 1, Math.sin(alpha) * Math.sin(alpha));
    r.setElement(2, 2, Math.pow(Math.cos(alpha), 2) - Math.pow(Math.sin(alpha), 2));    
    
    IMatrix rTranspose = r.transpose3();
    
      // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
    //radius of interaction integral domain
    double radius = this.integRadius * Math.sqrt(this.getMyArea(this.getCrackTipElement()));
    ListIterator<Element> elements = this.getElementsIntIntegral2(radius).listIterator();
  //  ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    while (elements.hasNext()) {
      Element element = elements.next();
      //Displacement
      IVector dispVecTemp = new IVector(element.getStateVariables());
      IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
      IVector dispVector = new IVector(cN.getNumRow() * 3);
      int cnt = 0;
      int cnt1 = 0;
      ArrayList<Double> q = new ArrayList<Double>();
      for (int i = 0; i < element.getIncidence().size(); i++) {
        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();
        double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
        if (rad <= radius) {
          q.add(1.0);
        } else {
          q.add(0.0);
        }
  //      int dof = element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize();
        if (element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() == 3) {
          for (int j = 0; j < 3; j++) {
            dispVector.addElement(cnt, dispVecTemp.getElement(cnt1));
            cnt++;
            cnt1++;
          }
        } else if (element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() > 3) {
          for (int j = 0; j < 3; j++) {
            dispVector.addElement(cnt, dispVecTemp.getElement(cnt1));
            cnt++;
            cnt1++;
          }
          int diff = element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() - 3;
          cnt1 += diff;
        }
      }
      
      //Loop over Element Gauss points
      ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
      //number of Gauss points in each element
      Shape shape = element.getShape();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector origShapeFunc = shape.getOriginalShape().getShapeFunction(naturalCoords, cN);
        IMatrix origDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN);
  
        // calculating jacobian
        int jacobianNumRows = origDerivedShapeFunction.getNumRow();
        int jacobianNumCol = cN.getNumCol();
        IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
        jacobian.mul(origDerivedShapeFunction, cN);
  
        // inverse of jacobian
        IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
        j1.setElement(0, 0, jacobian.getElement(1, 1));
        j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
        j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
        j1.setElement(1, 1, jacobian.getElement(0, 0));
        j1.transpose();
        j1.setScale(1.0 / jacobian.determinantLU());
        
        // calculating PUGlobalDerived
        IMatrix puGlobalDerivedShapeFunc = new IMatrix(2, origDerivedShapeFunction.getNumCol());
        puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);
        
        IMatrix shapeFunc = ((EnrichedShape) shape).getShapeFunction(naturalCoords, element);
        IMatrix derviedShapeFunction = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, element);
        IMatrix derivedShapeFunc =  ((GFemAnalysisModel) element.getAnalysisModel()).getStateVariablesOperator(origDerivedShapeFunction, shapeFunc);
        
        IVector dUdx = new IVector(6); 
        dUdx.mul(derivedShapeFunc, dispVector);
        IMatrix dU1dx = new IMatrix(3, 2);// dU1dx(1, 1) is du1/dx, dU1dx(1, 2) is du1/dy,
                            // dU1dx(2, 1) is du2/dx, dU1dx(2, 2) is du2/dy
                            // dU1dx(3, 1) is du3/dx, dU1dx(3, 2) is du3/dy
        //Converting displacement vector to a matrix
        int count = 0;
        for (int j = 0; j < dU1dx.getNumRow(); j++) {
          dU1dx.setElement(j, 0, dUdx.getElement(count));
          count++;
          dU1dx.setElement(j, 1, dUdx.getElement(count));
          count++;
        }
        
        // COMPUTE WEIGHT FUNCTION Q FOR GAUSS POINT
        double qValue = 0.0; 
        for (int i = 0; i < element.getIncidence().size(); i++) {
          qValue += origShapeFunc.getElement(i) * q.get(i);
        }
        
        // COMPUTE DERIVATIVES OF WEIGHT FUNCTION Q 
        double dqdx = 0.0; 
        double dqdy = 0.0;
        for (int i = 0; i < element.getIncidence().size(); i++) {
          dqdx += puGlobalDerivedShapeFunc.getElement(0, i) * q.get(i);  // derivative of q w.r.t global x
          dqdy += puGlobalDerivedShapeFunc.getElement(1, i) * q.get(i);  // derivative of q w.r.t global y
        }
        dqdx1 =  dqdx * Math.cos(alpha) + dqdy * Math.sin(alpha);
        dqdx2 = -dqdx * Math.sin(alpha) + dqdy * Math.cos(alpha);
  
        // COMPUTE THE STRESS OF ELEM AT GAUSS POINT GP
//        IVector sigma = element.getPointDualInternalVariables(naturalCoords);//.getC().mul(epsilon);
        IVector LocalSigma = element.getPointDualInternalVariables(naturalCoords);//.getC().mul(epsilon);
  
        // TRANSFORM THESE TERMS OF STATE (1) TO LOCAL CRACK TIP COORDINATE SYSTEM
        // using formula : (rot_matrix)*H*(rot_matrix)' 
        IMatrix dU1dx_temp = new IMatrix(3, 3);
        for (int j = 0; j < dU1dx.getNumRow(); j++) {
          for (int k = 0; k < dU1dx.getNumCol(); k++) {
            dU1dx_temp.setElement(j, k, dU1dx.getElement(j, k));
          }
        }
//        IMatrix rdu1dx = r.mul2(dU1dx_temp);
//        IMatrix LocalGradDisp = rdu1dx.mul2(rTranspose);
        IMatrix LocalGradDisp = dU1dx;//rdu1dx.mul2(rTranspose);          
  
//        IVector LocalSigma = new IVector(5);
//        double C2T = Math.cos(2 * alpha) ;
//        double S2T = Math.sin(2 * alpha) ;
//  
//        LocalSigma.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 
//            0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T + sigma.getElement(2) * S2T );
//        LocalSigma.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 
//            0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T - sigma.getElement(2) * S2T );
//        LocalSigma.setElement(2, sigma.getElement(2) * C2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * S2T);
  
        // COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
        IVector AuxEps = new IVector(5);
        IVector AuxBending = new IVector(3);
        IVector AuxShear = new IVector(2);
        IMatrix AuxGradDispPlate = new IMatrix(3, 2);
        
        // loop on modes
        for (int k = 0; k < this.fractureModes.length; k++) {
          if (k < 2) {
            AuxEps = this.getAuxEpsPlate(element, naturalCoords, this.fractureModes[k]);
            AuxBending = this.getAuxBendingPlate(element, naturalCoords, this.fractureModes[k]);
            AuxShear = this.getAuxShearPlate(element, naturalCoords, this.fractureModes[k]);
            AuxGradDispPlate = this.getAuxGradDispPlate(element, naturalCoords, this.fractureModes[k]);
  
            // compute the interaction strain energy W_int= M*epsilon_b + Q.epsilon_s   
            double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + 
                LocalSigma.getElement(1) * AuxEps.getElement(1) + LocalSigma.getElement(3) * AuxEps.getElement(3) + 
                LocalSigma.getElement(4) * AuxEps.getElement(4);
            // computing terms in the interaction integral ...
            double I1 = (LocalSigma.getElement(0) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(2) * AuxGradDispPlate.getElement(2, 0)) * dqdx1 + 
                (LocalSigma.getElement(2) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(1) * AuxGradDispPlate.getElement(2, 0)) * dqdx2;
  
            double I2 = (AuxBending.getElement(0) * LocalGradDisp.getElement(1, 0) + AuxBending.getElement(2) * LocalGradDisp.getElement(2, 0)) * dqdx1 +
                  (AuxBending.getElement(2) * LocalGradDisp.getElement(1, 0) + AuxBending.getElement(1) * LocalGradDisp.getElement(2, 0)) * dqdx2;
            
            double I3 = (LocalSigma.getElement(3) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(4) * AuxGradDispPlate.getElement(2, 0)) * qValue;
            
            I[k] += (I1 + I2 - W * dqdx1 + I3) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
            
          } else if (k == 2) {
            AuxEps = this.getAuxEpsPlate(element, naturalCoords, 3);
            AuxShear = this.getAuxShearPlate(element, naturalCoords, 3);
            AuxGradDispPlate = this.getAuxGradDispPlate(element, naturalCoords, 3);
  
            // compute the interaction strain energy W_int= M*epsilon_b + Q.epsilon_s   
            double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + 
                LocalSigma.getElement(1) * AuxEps.getElement(1) + LocalSigma.getElement(3) * AuxEps.getElement(3) + 
                LocalSigma.getElement(4) * AuxEps.getElement(4);
            // computing terms in the interaction integral ...
            double I1 = (LocalSigma.getElement(3) * AuxGradDispPlate.getElement(0, 0) + 
                AuxShear.getElement(0) * LocalGradDisp.getElement(0, 0)) * dqdx1;
  
            double I2 = (LocalSigma.getElement(4) * AuxGradDispPlate.getElement(0, 0) + 
                AuxShear.getElement(1) * LocalGradDisp.getElement(0, 0)) * dqdx2;
            
            double I3 = (AuxShear.getElement(0) * LocalGradDisp.getElement(1, 0) + AuxShear.getElement(1) * LocalGradDisp.getElement(2, 0)) * qValue;;
            
            I[2] += (I1 + I2 - W * dqdx1 - I3) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
          } 
        }
        
      } // end of loop over elements over integration circle
    }
    for (int i = 0; i < I.length; i++) {
      if (i == 0) {
        InteractionIntegral.add(E * Math.pow(thickness, 3) * mult * I[0] / (24 * Math.PI)); 
      } else if (i == 1) {
        InteractionIntegral.add(E * Math.pow(thickness, 3) * mult * I[1] / (24 * Math.PI));
      } else if (i == 2) {
        InteractionIntegral.add(mu * thickness * mult * I[2] / (12 * Math.PI));
      }
    }
    return InteractionIntegral;
  }
  
  /**
   * compute the interaction integral for SIF calculation for crack with traction on its surfaces.
   * Steps:
   * 1- detection of the elements on which we integrate
   * 2- loop over these elements
   * 3- loop over Gauss points
   * 4- computation of stress, strain in "LOCAL COORDINATES"!
   * 5- computation of the auxiliary fields: AuxStress and AuxEps and AuxGradDisp
   * 6- computation of I1 (for K_I) and I2 (For K_II)
   * @throws Exception 
   */
  public ArrayList<Double> getInteractIntegTractionCrack() throws Exception {
    ArrayList<Double> InteractionIntegral = this.getInteractionIntegral();
    ArrayList<Double> InteracIntegTraction = new ArrayList<Double>();
    double[] I = {0, 0};
    
    // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
    //radius of interaction integral domain
    double radius = this.integRadius * Math.sqrt(this.getMyArea(this.getCrackTipElement()));
    ListIterator<Element> elements = this.getElementsIntIntegral(radius).listIterator();
    while (elements.hasNext()) {
      Element elem = elements.next();
      System.out.println(elem.getLabel());
      //Displacement
      IVector dispVecTemp = new IVector(elem.getStateVariables());
      IMatrix cN = elem.getLocalCartesianNodalCoordsMatrix();
      IVector dispVector = new IVector(cN.getNumCol() * cN.getNumRow());
      int cnt = 0;
      int cnt1 = 0;
      ArrayList<Double> q = new ArrayList<Double>();
      for (int i = 0; i < elem.getIncidence().size(); i++) {
        double xp = elem.getIncidence().get(i).getX();
        double yp = elem.getIncidence().get(i).getY();
        double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
        if (rad <= radius) {
          q.add(1.0);
        } else {
          q.add(0.0);
        }
        if (elem.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() == cN.getNumCol()) {
          for (int j = 0; j < cN.getNumCol(); j++) {
            dispVector.addElement(cnt, dispVecTemp.getElement(cnt1));
            cnt++;
            cnt1++;
          }
        } else if (elem.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() > cN.getNumCol()) {
          for (int j = 0; j < cN.getNumCol(); j++) {
            dispVector.addElement(cnt, dispVecTemp.getElement(cnt1));
            cnt++;
            cnt1++;
          }
          int diff = elem.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getSize() - cN.getNumCol();
          cnt1 += diff;
        }
        
      }
      ArrayList<String> keys = new ArrayList<String>();
      keys.addAll(((GFemElement) elem).getCracksIntegrationPoints().keySet());
      //If this element contains any crack surfaces, so we have to go inside of the following loop!
      for (int i = 0; i < keys.size(); i++) {
        IPoint3d pIni = null;
        IPoint3d pFin = null;
        if (((GFemElement) elem).getDiscontinuityType().equals(DiscontinuityByGfem.class.getSimpleName())) {
          pIni = (IPoint3d) elem.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) elem.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
        } else if (((GFemElement) elem).getDiscontinuityType().equals(LEFMcrackGrowthByGfem.class.getSimpleName())) {
          pIni = (IPoint3d) elem.getElementValues(keys.get(i) + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) elem.getElementValues(keys.get(i) + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
        }
        
        if (ComputationalGeometry.getCircleLineIntersectionPoint(pIni, pFin, this.crackTipPoint, radius) != null) {
          if (this.firstOrLastPoint == 1) {
            pFin = ComputationalGeometry.getCircleLineIntersectionPoint(pIni, pFin, this.crackTipPoint, radius);
          } else if (this.firstOrLastPoint == 2) {
            pIni = ComputationalGeometry.getCircleLineIntersectionPoint(pIni, pFin, this.crackTipPoint, radius);
          }
        }
        
        IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
        double scale = 1.0 / crackOrientation.norm();
        crackOrientation.scale(scale);
  
        // The transformation matrix of the global system (XYZ) to the crack local system (normal x tangential).
        int dominion = elem.getAnalysisModel().getDominion();
        IMatrix l = new IMatrix(dominion, dominion);
        if (dominion == 2) {
          double cos = crackOrientation.getElement(1);
          double sin = -crackOrientation.getElement(0);
          l.setElement(0, 0, cos);
          l.setElement(0, 1, sin);
          l.setElement(1, 0, -sin);
          l.setElement(1, 1, cos);
        } else {
          throw new UnsupportedOperationException("Operation not supported");
        }
        
        IMatrix lt = l.transpose3(); 
        //Loop over crack Gauss points
        ListIterator<Degeneration> gns = elem.getDegenerations().listIterator();
        gns = ((GFemElement) elem).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
        while (gns.hasNext()) {
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IPoint3d natCoordsInGlobalCrack = new IPoint3d(elem.getCartesianPointCoords(naturalCoords).getElement(0), elem.getCartesianPointCoords(naturalCoords).getElement(1), 0);
          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - natCoordsInGlobalCrack.getX()), 2) + Math.pow((this.crackTipPoint.getY() - natCoordsInGlobalCrack.getY()), 2));
          //If the crack Gauss point is inside of Integral domain, then do the calculation
          if (rad <= radius) {
            //opening displacement for the current Gauss point
            IVector crackOpening = ((GFemElement) elem).getCrackOpening(naturalCoords, keys.get(i), ((GFemElement) elem).getDiscontinuityType());
            Representation representation = degeneration.getRepresentation();
            IVector tLocal = representation.getCm().mountDualInternalVariableVector(crackOpening, elem.getAnalysisModel(), degeneration.getMaterial(), 
                representation.getConstitutiveVariables(), representation.getPreviousVariables());
            IVector tGlobal = lt.mul(tLocal);
            
            double distancePos = 10.0;
            double distanceNeg = 10.0;
            //for positive side of the crack
            double[] neighborGaussPositive = null;
            //for negative side of the crack
            double[] neighborGaussNegative = null;
            IPoint3d natCoordsInGlobal = null;
            //Loop over Element Gauss points
            ListIterator<Degeneration> gnsAux = elem.getDegenerations().listIterator();
            while (gnsAux.hasNext()) {
              degeneration = gnsAux.next();
              double[] natCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
              natCoordsInGlobal = new IPoint3d(elem.getCartesianPointCoords(natCoords).getElement(0), elem.getCartesianPointCoords(natCoords).getElement(1), 0);
              if (this.firstOrLastPoint == 1) {
                if (ComputationalGeometry.orientation(pFin, pIni, natCoordsInGlobal) == 2) {
                  if (natCoordsInGlobalCrack.distance(natCoordsInGlobal) < distancePos) {
                    neighborGaussPositive = natCoords;
                    distancePos = natCoordsInGlobalCrack.distance(natCoordsInGlobal);
                  }
                } else if (ComputationalGeometry.orientation(pFin, pIni, natCoordsInGlobal) == 1) {
                  if (natCoordsInGlobalCrack.distance(natCoordsInGlobal) < distanceNeg) {
                    neighborGaussNegative = natCoords;
                    distanceNeg = natCoordsInGlobalCrack.distance(natCoordsInGlobal);
                  }
                }
              } else if (this.firstOrLastPoint == 2) {
                if (ComputationalGeometry.orientation(pFin, pIni, natCoordsInGlobal) == 1) {
                  if (natCoordsInGlobalCrack.distance(natCoordsInGlobal) < distancePos) {
                    neighborGaussPositive = natCoords;
                    distancePos = natCoordsInGlobalCrack.distance(natCoordsInGlobal);
                  }
                } else if (ComputationalGeometry.orientation(pFin, pIni, natCoordsInGlobal) == 2) {
                  if (natCoordsInGlobalCrack.distance(natCoordsInGlobal) < distanceNeg) {
                    neighborGaussNegative = natCoords;
                    distanceNeg = natCoordsInGlobalCrack.distance(natCoordsInGlobal);
                  }
                }
              }
            }
       
          Shape shape = elem.getShape();
          //for positive side of the crack
          IVector origShapeFunc = shape.getOriginalShape().getShapeFunction(neighborGaussPositive, cN);
          IMatrix origDerivedShapeFunction = shape.getDerivedShapeFunction(neighborGaussPositive, cN);
  
          // calculating jacobian
          int jacobianNumRows = origDerivedShapeFunction.getNumRow();
          int jacobianNumCol = cN.getNumCol();
          IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
          jacobian.mul(origDerivedShapeFunction, cN);
    
          // inverse of jacobian
          IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
          j1.setElement(0, 0, jacobian.getElement(1, 1));
          j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
          j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
          j1.setElement(1, 1, jacobian.getElement(0, 0));
          j1.transpose();
          j1.setScale(1.0 / jacobian.determinantLU());
          
          // calculating PUGlobalDerived
          double jacPositive = elem.getAnalysisModel().getJacobianTransformation(origDerivedShapeFunction, cN);
          IMatrix puGlobalDerivedShapeFunc = new IMatrix(origDerivedShapeFunction.getNumRow(), origDerivedShapeFunction.getNumCol());
          puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);
          
          //Converting displacement vector to a matrix
          IMatrix disp = new IMatrix(cN.getNumRow(), cN.getNumCol());
          int count = 0;
          for (int j = 0; j < disp.getNumRow(); j++) {
            for (int k = 0; k < disp.getNumCol(); k++) {
              disp.setElement(j, k, dispVector.getElement(count));
              count++;
            }
          }
          IMatrix dUdxCplus = new IMatrix(2, 2);
          dUdxCplus.mul(puGlobalDerivedShapeFunc, disp);// dUdx(1, 1) is du1/dx, dUdx(1, 2) is du1/dy,
                                                        // dUdx(2, 1) is du2/dx, dUdx(2, 2) is du2/dy
          
          // COMPUTE WEIGHT FUNCTION Q FOR GAUSS POINT
          double qValuePositive = 0.0; 
          for (int m = 0; m < elem.getIncidence().size(); m++) {
            qValuePositive += origShapeFunc.getElement(m) * q.get(m);
          }
          
          //for negative side of the crack
          origShapeFunc = shape.getOriginalShape().getShapeFunction(neighborGaussNegative, cN);
          origDerivedShapeFunction = shape.getDerivedShapeFunction(neighborGaussNegative, cN);
  
          // calculating jacobian
          jacobian.mul(origDerivedShapeFunction, cN);
    
          // inverse of jacobian
          j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
          j1.setElement(0, 0, jacobian.getElement(1, 1));
          j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
          j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
          j1.setElement(1, 1, jacobian.getElement(0, 0));
          j1.transpose();
          j1.setScale(1.0 / jacobian.determinantLU());
          
          // calculating PUGlobalDerived
          double jacNegative = elem.getAnalysisModel().getJacobianTransformation(origDerivedShapeFunction, cN);
          puGlobalDerivedShapeFunc = new IMatrix(origDerivedShapeFunction.getNumRow(), origDerivedShapeFunction.getNumCol());
          puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);
          
          //Converting displacement vector to a matrix
          disp = new IMatrix(cN.getNumRow(), cN.getNumCol());
          count = 0;
          for (int j = 0; j < disp.getNumRow(); j++) {
            for (int k = 0; k < disp.getNumCol(); k++) {
              disp.setElement(j, k, dispVector.getElement(count));
              count++;
            }
          }
          IMatrix dUdxCminus = new IMatrix(2, 2);
          dUdxCminus.mul(puGlobalDerivedShapeFunc, disp);// dUdx(1, 1) is du1/dx, dUdx(1, 2) is du1/dy,
                                                         // dUdx(2, 1) is du2/dx, dUdx(2, 2) is du2/dy
          
          double m2Cplus = 1;
          double m2Cminus = -1;
          
          // COMPUTE WEIGHT FUNCTION Q FOR GAUSS POINT
          double qValueNegative = 0.0; 
          for (int m = 0; m < elem.getIncidence().size(); m++) {
            qValueNegative += origShapeFunc.getElement(m) * q.get(m);
          }
    
  //        IVector LocalSigma = tGlobal;
    
          // COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
          IVector AuxStress = new IVector(3);
  //        IMatrix AuxGradDisp = new IMatrix(2, 2);
          
          degeneration.getRepresentation().setCartesianCoords(natCoordsInGlobal);
          // loop on modes
          for (int k = 0; k < this.fractureModes.length; k++) {
            double I1 = 0;
            double I2 = 0;
            if (neighborGaussPositive != null) {
              AuxStress = this.getAuxStress(elem, neighborGaussPositive, this.fractureModes[k]);
              
              I1 = (AuxStress.getElement(2) * dUdxCplus.getElement(0, 0) * m2Cplus + AuxStress.getElement(1) * dUdxCplus.getElement(1, 0) * m2Cplus) * 
                  qValuePositive * degeneration.getRepresentation().getWeight() * jacPositive;
            }
            if (neighborGaussNegative != null) {
              AuxStress = this.getAuxStress(elem, neighborGaussNegative, this.fractureModes[k]);
              
              I2 = (AuxStress.getElement(2) * dUdxCminus.getElement(0, 0) * m2Cminus + AuxStress.getElement(1) * dUdxCminus.getElement(1, 0) * m2Cminus) * 
                  qValueNegative * degeneration.getRepresentation().getWeight() * jacNegative;
            }
  //          AuxGradDisp = this.getAuxGradDisp(elem, neighborGauss, this.fractureModes[k]);
    
  //          double I1 = (LocalSigma.getElement(1) * AuxGradDisp.getElement(0, 0) + LocalSigma.getElement(0) * AuxGradDisp.getElement(1, 0) 
  //              + AuxStress.getElement(2) * LocalGradDisp.getElement(0, 0) + AuxStress.getElement(1) * LocalGradDisp.getElement(1, 0)) * qValue;
            
            
            I[k] += I1 + I2;
          }
         }
        }// end of while loop over crack Gauss points
      
      } // end of loop over elements over integration circle
    }
    double E = 0;
    if (this.getCrackTipElement().getAnalysisModel() instanceof GFemPlaneStress) {
      E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    } else if (this.getCrackTipElement().getAnalysisModel() instanceof GFemPlaneStrain) {
      E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase()) / 
          (1 - Math.pow(this.getCrackTipElement().getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"), 2));
    }
    for (int i = 0; i < InteractionIntegral.size(); i++) {
      if (i == 0) {
        InteracIntegTraction.add(InteractionIntegral.get(0) - (E * I[0] / 2));
      } else if (i == 1) {
        InteracIntegTraction.add(InteractionIntegral.get(1) - (E * I[1] / 2));
      }
    }
    return InteracIntegTraction;
  }
  
  /**
   * compute the interaction integral for Reissner-Mindlin plate to calculate the SIF for crack with traction on its surfaces.
   * Steps:
   * 1- detection of the elements on which we integrate
   * 2- loop over these elements
   * 3- loop over Gauss points
   * 4- computation of stress, strain in "LOCAL COORDINATES"!
   * 5- computation of the auxiliary fields: AuxEps and AuxGradDisp
   * 6- computation of I1 (for K_I), I2 (For K_II), and I3 (For K_III)
   * @throws Exception 
   */
  @SuppressWarnings("unchecked")
  public ArrayList<Double> getInteractIntegPlateTractionCrack() throws Exception {
    ArrayList<Double> InteractionIntegral = new ArrayList<Double>();
    double[] I = {0, 0, 0};
    double dqdx1;
    double dqdx2;
    // inclination angle and rotation matrix
    IMatrix r = new IMatrix(2, 2);
    double alpha = thetaCrack;//this.getCrackData().getCrackDirectionAngle();
    r.setElement(0, 0, Math.cos(alpha));
    r.setElement(0, 1, Math.sin(alpha));
    r.setElement(1, 0, -Math.sin(alpha)); 
    r.setElement(1, 1, Math.cos(alpha));
    
    IMatrix rTranspose = r.transpose3();
    
      // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
    //radius of interaction integral domain
    double radius = this.integRadius * Math.sqrt(this.getMyArea(this.getCrackTipElement()));
    ListIterator<Element> elements = this.getElementsIntIntegral(radius).listIterator();
  //  ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    while (elements.hasNext()) {
      Element elem = elements.next();
      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) elem.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element element = le.next();
        ArrayList<Double> q = new ArrayList<Double>();
        for (int i = 0; i < element.getIncidence().size(); i++) {
          double xp = element.getIncidence().get(i).getX();
          double yp = element.getIncidence().get(i).getY();
          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
          if (rad <= radius) {
            q.add(1.0);
          } else {
            q.add(0.0);
          }
        }
        
        //Displacement
        IVector dispVector = new IVector(element.getStateVariables());
        //Loop over Element Gauss points
        ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
        //number of Gauss points in each element
        Shape shape = element.getShape();
        IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
        while (gns.hasNext()) {
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IVector origShapeFunc = shape.getOriginalShape().getShapeFunction(naturalCoords, cN);
          IMatrix origDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN);
  
          // calculating jacobian
          int jacobianNumRows = origDerivedShapeFunction.getNumRow();
          int jacobianNumCol = cN.getNumCol();
          IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
          jacobian.mul(origDerivedShapeFunction, cN);
  
          // inverse of jacobian
          IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
          j1.setElement(0, 0, jacobian.getElement(1, 1));
          j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
          j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
          j1.setElement(1, 1, jacobian.getElement(0, 0));
          j1.transpose();
          j1.setScale(1.0 / jacobian.determinantLU());
          
          // calculating PUGlobalDerived
          IMatrix puGlobalDerivedShapeFunc = new IMatrix(2, origDerivedShapeFunction.getNumCol());
          puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);
          IMatrix shapeFunc = element.getAnalysisModel().getStateVariablesOperator(puGlobalDerivedShapeFunc, origDerivedShapeFunction, cN);
          IMatrix derivedShapeFunc = element.getAnalysisModel().getInternalVariablesOperator(puGlobalDerivedShapeFunc, 
              origDerivedShapeFunction, origShapeFunc, cN);
          
          IMatrix dU1dx = new IMatrix(3, 3);
          //Converting displacement vector to a matrix
          IMatrix disp = new IMatrix(4, dispVector.getSize()/4);
          int count = 0;
          for (int j = 0; j < disp.getNumRow(); j++) {
            for (int k = 0; k < disp.getNumCol(); k++) {
              disp.setElement(j, k, dispVector.getElement(count));
              count++;
            }
          }
          dU1dx.mul(derivedShapeFunc, disp);// dU1dx(1, 1) is du1/dx, dU1dx(1, 2) is du1/dy,
                                // dU1dx(2, 1) is du2/dx, dU1dx(2, 2) is du2/dy
          
          // COMPUTE WEIGHT FUNCTION Q FOR GAUSS POINT
          double qValue = 0.0; 
          for (int i = 0; i < element.getIncidence().size(); i++) {
            qValue += origShapeFunc.getElement(i) * q.get(i);
          }
          
          // COMPUTE DERIVATIVES OF WEIGHT FUNCTION Q 
          double dqdx = 0.0; 
          double dqdy = 0.0;
          for (int i = 0; i < element.getIncidence().size(); i++) {
            dqdx += puGlobalDerivedShapeFunc.getElement(0, i) * q.get(i);  // derivative of q w.r.t global x
            dqdy += puGlobalDerivedShapeFunc.getElement(1, i) * q.get(i);  // derivative of q w.r.t global y
          }
          dqdx1 =  dqdx * Math.cos(alpha) + dqdy * Math.sin(alpha);
          dqdx2 = -dqdx * Math.sin(alpha) + dqdy * Math.cos(alpha);
  
          // COMPUTE THE STRESS OF ELEM AT GAUSS POINT GP
  //        IVector epsilon = element.getPointInternalVariables(degeneration);//matrixB.mul(disp);
          IVector sigma = ((GFemElement) elem).getPointDualInternalVariables(naturalCoords, element);//.getC().mul(epsilon);
  
          // TRANSFORM THESE TERMS OF STATE (1) TO LOCAL CRACK TIP COORDINATE SYSTEM
          // using formula : (rot_matrix)*H*(rot_matrix)' 
          IMatrix rdu1dx = r.mul2(dU1dx);                        
          IMatrix LocalGradDisp = rdu1dx.mul2(rTranspose);          
  
          IVector LocalSigma = new IVector(5);
          double C2T = Math.cos(2 * alpha) ;
          double S2T = Math.sin(2 * alpha) ;
  
          LocalSigma.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 
              0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T + sigma.getElement(2) * S2T );
          LocalSigma.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 
              0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T - sigma.getElement(2) * S2T );
          LocalSigma.setElement(2, sigma.getElement(2) * C2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * S2T);
  
          // COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
          IVector AuxEps = new IVector(5);
          IVector AuxBending = new IVector(3);
          IVector AuxShear = new IVector(2);
          IMatrix AuxGradDispPlate = new IMatrix(3, 2);
          
          // loop on modes
          for (int k = 0; k < this.fractureModes.length; k++) {
            if (k < 3) {
              AuxEps = this.getAuxEpsPlate(element, naturalCoords, this.fractureModes[k]);
              AuxBending = this.getAuxBendingPlate(element, naturalCoords, this.fractureModes[k]);
              AuxShear = this.getAuxShearPlate(element, naturalCoords, this.fractureModes[k]);
              AuxGradDispPlate = this.getAuxGradDispPlate(element, naturalCoords, this.fractureModes[k]);
    
              // compute the interaction strain energy W_int= M*epsilon_b + Q.epsilon_s   
              double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + 
                  LocalSigma.getElement(1) * AuxEps.getElement(1) + LocalSigma.getElement(3) * AuxEps.getElement(3) + 
                  LocalSigma.getElement(4) * AuxEps.getElement(4);
              // computing terms in the interaction integral ...
              double I1 = (LocalSigma.getElement(0) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(2) * AuxGradDispPlate.getElement(2, 0)) * dqdx1 + 
                  (LocalSigma.getElement(2) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(1) * AuxGradDispPlate.getElement(2, 0)) * dqdx2;
    
              double I2 = (AuxBending.getElement(0) * LocalGradDisp.getElement(1, 0) + AuxBending.getElement(2) * LocalGradDisp.getElement(2, 0)) * dqdx1 +
                    (AuxBending.getElement(2) * LocalGradDisp.getElement(1, 0) + AuxBending.getElement(1) * LocalGradDisp.getElement(2, 0)) * dqdx2;
              
              double I3 = (LocalSigma.getElement(3) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(4) * AuxGradDispPlate.getElement(2, 0)) * qValue;
              
              I[k] += (I1 + I2 - W * dqdx1 + I3) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
              
            } else if (k == 3) {
              AuxEps = this.getAuxEpsPlate(element, naturalCoords, 3);
              AuxShear = this.getAuxShearPlate(element, naturalCoords, 3);
              AuxGradDispPlate = this.getAuxGradDispPlate(element, naturalCoords, 3);
    
              // compute the interaction strain energy W_int= M*epsilon_b + Q.epsilon_s   
              double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + 
                  LocalSigma.getElement(1) * AuxEps.getElement(1) + LocalSigma.getElement(3) * AuxEps.getElement(3) + 
                  LocalSigma.getElement(4) * AuxEps.getElement(4);
              // computing terms in the interaction integral ...
              double I1 = (LocalSigma.getElement(3) * AuxGradDispPlate.getElement(0, 0) + 
                  AuxShear.getElement(0) * LocalGradDisp.getElement(0, 0)) * dqdx1;
    
              double I2 = (LocalSigma.getElement(4) * AuxGradDispPlate.getElement(0, 0) + 
                  AuxShear.getElement(1) * LocalGradDisp.getElement(0, 0)) * dqdx2;
              
              double I3 = (AuxShear.getElement(0) * LocalGradDisp.getElement(1, 0) + AuxShear.getElement(1) * LocalGradDisp.getElement(2, 0)) * qValue;;
              
              I[3] += (I1 + I2 - W * dqdx1 - I3) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
            } 
          }
        }
        
      } // end of loop over elements over integration circle
    }
    for (int i = 0; i < I.length; i++) {
      InteractionIntegral.add(I[i]);
    }
    return InteractionIntegral;
  }
  
  /**
   * Method to calculate auxiliary strain fields for plane stress/strain problems.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxEps(Element e, double[] g, int n) {
    IVector auxEpsilon = new IVector(3);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    double SQR = Math.sqrt(r);
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
  
    // derivatives of r and theta w.r.t local coordinate system
    double drdxL = CT;
    double drdyL = ST;
    double dtdxL = -ST / r;
    double dtdyL = CT / r;
    
    double drdx = drdxL;
    double drdy = drdyL;
    double dtdx = dtdxL;
    double dtdy = dtdyL;
  
    // derivatives of local x and y w.r.t global coordinate system
    double dxdX = Math.cos(this.thetaCrack);
    double dxdY = Math.sin(this.thetaCrack);
    double dydX = -Math.sin(this.thetaCrack);
    double dydY = Math.cos(this.thetaCrack);
    
    // derivatives of r and theta w.r.t global coordinate system
//    drdx = drdxL * dxdX + drdyL * dydX;
//    drdy = drdxL * dxdY + drdyL * dydY;
//    dtdx = dtdxL * dxdX + dtdyL * dydX;
//    dtdy = dtdxL * dxdY + dtdyL * dydY;
  
    // the Kolosov coefficient
    double K = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      K = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      K = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));
  
    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);
  
    double du1dr, du1dt, du2dr, du2dt;
    if (n == 1) {
      // mode I
      du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
      du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);
  
      du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
      du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);
  
      // compute strain vector of auxiliary field
      auxEpsilon.setElement(0, du1dr * drdx + du1dt * dtdx); // epsilon_xx
      auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
      auxEpsilon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) 
          + (du2dr * drdx + du2dt * dtdx))); // epsilon_xy
  
    } else if (n == 2) {
      // mode II
      du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
      du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);
  
      du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
      du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);
  
      // compute strain vector of auxiliary field
      auxEpsilon.setElement(0, du1dr * drdx + du1dt * dtdx); // epsilon_xx
      auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
      auxEpsilon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) 
          + (du2dr * drdx + du2dt * dtdx))); // epsilon_xy
    }
  
    return auxEpsilon;
  }
  
  /**
   * Method to calculate auxiliary stress fields for plane stress/strain problems.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxStress(Element e, double[] g, int n) {
    IVector auxStress = new IVector(3);
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
  
    double FACStress = 1 / (Math.sqrt(2 * (Math.PI) * r));
  
    if (n == 1) {
      // mode I
      // compute stress vector
      auxStress.setElement(0, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xx
      auxStress.setElement(1, FACStress * CT2 * (1. + ST2 * S3T2)); // sigma_yy
      auxStress.setElement(2, FACStress * ST2 * CT2 * C3T2); // sigma_xy
  
    } else if (n == 2) {
      // mode II
      auxStress.setElement(0, -FACStress * ST2 * (2. + CT2 * C3T2)); // sigma_xx
      auxStress.setElement(1, FACStress * ST2 * CT2 * C3T2); // sigma_yy
      auxStress.setElement(2, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xy
    }
  
    return auxStress;
  }
  
  /**
   * Method to calculate auxiliary displacement gradient for plane stress/strain problems.
   * @param e element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IMatrix getAuxGradDisp(Element e, double[] g, int n) {
    IMatrix auxGradDips = new IMatrix(2, 2);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQR = Math.sqrt(r);
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
  
    // derivatives of r and theta w.r.t local coordinate system
    double drdxL = CT;
    double drdyL = ST;
    double dtdxL = -ST / r;
    double dtdyL = CT / r;
  
    double drdx = drdxL;
    double drdy = drdyL;
    double dtdx = dtdxL;
    double dtdy = dtdyL;
  
    // derivatives of local x and y w.r.t global coordinate system
    double dxdX = Math.cos(this.thetaCrack);
    double dxdY = Math.sin(this.thetaCrack);
    double dydX = -Math.sin(this.thetaCrack);
    double dydY = Math.cos(this.thetaCrack);
    
    // derivatives of r and theta w.r.t global coordinate system
//    drdx = drdxL * dxdX + drdyL * dydX;
//    drdy = drdxL * dxdY + drdyL * dydY;
//    dtdx = dtdxL * dxdX + dtdyL * dydX;
//    dtdy = dtdxL * dxdY + dtdyL * dydY;
    
    // the Kolosov coefficient
    double K = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      K = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      K = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));
  
    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);
  
    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;
    
    if (n == 1) {
      // mode I
      du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
      du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);
  
      du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
      du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);
  
      // compute derivative of displacement field of auxiliary field
      auxGradDips.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDips.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDips.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDips.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
  
    } else if (n == 2) {
      // mode II
      du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
      du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);
  
      du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
      du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);
  
      // compute derivative of displacement field of auxiliary field
      auxGradDips.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDips.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDips.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDips.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
    }
    return auxGradDips;
  }
  
  /**
   * Method to calculate auxiliary strain fields for Mindlin-Reissner plate.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxEpsPlate(Element e, double[] g, int n) {
    IVector auxEpsilonPlate = new IVector(5);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double thickness = this.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQ2R = Math.sqrt(2 * r);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
  
    // Shear modulus
    double mu = E / (2 * (1 + nu));
  
    double multiplier = 12 * (1 - Math.pow(nu, 2)) / (E * Math.pow(thickness, 3));
    
    double determinant = (1 - nu) * (1 - Math.pow(nu, 2));
    double invDeter = 12 / (E * Math.pow(thickness, 3) * (1 - nu));
    double a11 = invDeter * (1 - nu);
    double a12 = invDeter * (nu - 1);
    double a13 = 0;
    double a21 = invDeter * (nu * (nu - 1));
    double a22 = invDeter * (1 - nu);
    double a23 = 0;
    double a31 = 0;
    double a32 = 0;
    double a33 = invDeter * (1 - Math.pow(nu, 2));
    
  //  IMatrix matrix = new IMatrix(3, 3);
  //  matrix.setElement(0, 0, 1 - nu);
  //  matrix.setElement(0, 1, nu - 1);
  //  matrix.setElement(0, 2, 0);
  //  matrix.setElement(1, 0, nu * (nu - 1));
  //  matrix.setElement(1, 0, 1 - nu);
  //  matrix.setElement(1, 0, 0);
  //  matrix.setElement(2, 0, 0);
  //  matrix.setElement(2, 0, 0);
  //  matrix.setElement(2, 0, 1 - Math.pow(nu, 2));
  //  matrix.scale(1 / determinant);
    
    // moments
    double M11;
    double M22;
    double M12;
    //shear fields
    double Q1;
    double Q2;
    if (n == 1) {
      // mode I
      M11 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M22 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M12 = ST2 * CT2 * C3T2 / SQ2R;
      Q1 = 0;
      Q2 = 0;
  
      // compute strain vector of auxiliary field
      auxEpsilonPlate.setElement(0, a11 * M11 + a12 * M22 + a13 * M12); // epsilonB_11
      auxEpsilonPlate.setElement(1, a21 * M11 + a22 * M22 + a23 * M12); // epsilonB_22
      auxEpsilonPlate.setElement(2, a31 * M11 + a32 * M22 + a33 * M12); // epsilonB_12
      auxEpsilonPlate.setElement(3, 0); // epsilonS_1
      auxEpsilonPlate.setElement(4, 0); // epsilonS_2
  
    } else if (n == 2) {
      // mode II
      M11 = -ST2 * (2 + CT2 * C3T2) / SQ2R;
      M22 = -ST2 * CT2 * C3T2 / SQ2R;
      M12 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      Q1 = 0;
      Q2 = 0;
  
      // compute strain vector of auxiliary field
      auxEpsilonPlate.setElement(0, a11 * M11 + a12 * M22 + a13 * M12); // epsilonB_11
      auxEpsilonPlate.setElement(1, a21 * M11 + a22 * M22 + a23 * M12); // epsilonB_22
      auxEpsilonPlate.setElement(2, a31 * M11 + a32 * M22 + a33 * M12); // epsilonB_12
      auxEpsilonPlate.setElement(3, 0); // epsilonS_1
      auxEpsilonPlate.setElement(4, 0); // epsilonS_2
      
    } else if (n == 3) {
      // mode III
      M11 = 0;
      M22 = 0;
      M12 = 0;
      Q1 = -ST2 / SQ2R;
      Q2 = CT2 / SQ2R;
      //correction factor
      double k = 5/6;
      // compute strain vector of auxiliary field
      auxEpsilonPlate.setElement(0, 0); // epsilonB_11
      auxEpsilonPlate.setElement(1, 0); // epsilonB_22
      auxEpsilonPlate.setElement(2, 0); // epsilonB_12
      auxEpsilonPlate.setElement(3, Q1 / (mu * k * thickness)); // epsilonS_1
      auxEpsilonPlate.setElement(4, Q2 / (mu * k * thickness)); // epsilonS_2
    }
  
    return auxEpsilonPlate;
  }
  
  /**
   * Method to calculate auxiliary bending for Mindlin-Reissner plate.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxBendingPlate(Element e, double[] g, int n) {
    IVector auxBendingPlate = new IVector(3);
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQ2R = Math.sqrt(2 * r);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
    
    // moments
    double M11;
    double M22;
    double M12;
    
    if (n == 1) {
      // mode I
      M11 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M22 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M12 = ST2 * CT2 * C3T2 / SQ2R;
  
      // compute bending vector of auxiliary field
      auxBendingPlate.setElement(0, M11); // M_11
      auxBendingPlate.setElement(1, M22); // M_22
      auxBendingPlate.setElement(2, M12); // M_12
  
    } else if (n == 2) {
      // mode II
      M11 = -ST2 * (2 + CT2 * C3T2) / SQ2R;
      M22 = -ST2 * CT2 * C3T2 / SQ2R;
      M12 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      
      // compute bending vector of auxiliary field
      auxBendingPlate.setElement(0, M11); // M_11
      auxBendingPlate.setElement(1, M22); // M_22
      auxBendingPlate.setElement(2, M12); // M_12
      
    } else if (n == 3) {
      // mode III
      M11 = 0;
      M22 = 0;
      M12 = 0;
      
      // compute bending vector of auxiliary field
      auxBendingPlate.setElement(0, M11); // M_11
      auxBendingPlate.setElement(1, M22); // M_22
      auxBendingPlate.setElement(2, M12); // M_12
    }
  
    return auxBendingPlate;
  }
  
  /**
   * Method to calculate auxiliary shear fields for Mindlin-Reissner plate.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxShearPlate(Element e, double[] g, int n) {
    IVector auxShearPlate = new IVector(2);
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQ2R = Math.sqrt(2 * r);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    
    //shear fields
    double Q1;
    double Q2;
    if (n == 1) {
      // mode I
      Q1 = 0;
      Q2 = 0;
      
      // compute shear vector of auxiliary field
      auxShearPlate.setElement(0, Q1); // Q_1
      auxShearPlate.setElement(1, Q2); // Q_2
  
    } else if (n == 2) {
      // mode II
      Q1 = 0;
      Q2 = 0;
  
      // compute shear vector of auxiliary field
      auxShearPlate.setElement(0, Q1); // Q_1
      auxShearPlate.setElement(1, Q2); // Q_2
      
    } else if (n == 3) {
      // mode III
      Q1 = -ST2 / SQ2R;
      Q2 = CT2 / SQ2R;
  
      // compute shear vector of auxiliary field
      auxShearPlate.setElement(0, Q1); // Q_1
      auxShearPlate.setElement(1, Q2); // Q_2
    }
  
    return auxShearPlate;
  }
  
  /**
   * Method to calculate auxiliary displacement gradient for Mindlin-Reissner plate.
   * @param e element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IMatrix getAuxGradDispPlate(Element e, double[] g, int n) {
    IMatrix auxGradDipsPlate = new IMatrix(3, 2);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double thickness = this.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
    double SQ2R = Math.sqrt(2 * r);
  
    // derivatives of r and theta w.r.t local coordinate system
    double drdxL = CT;
    double drdyL = ST;
    double dtdxL = -ST / r;
    double dtdyL = CT / r;
  
    // derivatives of local x and y w.r.t global coordinate system
    double dxdX = Math.cos(this.thetaCrack);
    double dxdY = Math.sin(this.thetaCrack);
    double dydX = -Math.sin(this.thetaCrack);
    double dydY = Math.cos(this.thetaCrack);
    
    // derivatives of r and theta w.r.t global coordinate system
    double drdx = drdxL * dxdX + drdyL * dydX;
    double drdy = drdxL * dxdY + drdyL * dydY;
    double dtdx = dtdxL * dxdX + dtdyL * dydX;
    double dtdy = dtdxL * dxdY + dtdyL * dydY;
  
    // Shear modulus
    double mu = E / (2 * (1 + nu));
    //multiplier
    double mult = E * Math.pow(thickness, 3);
  
    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;
    double du3dr;
    double du3dt;
    
    if (n == 1) {
      // mode I
      du1dr = 9 * SQ2R * ((7 + nu) * C3T2 / 3 - (1 - nu) * CT2) / mult;
      du1dt = 6 * SQ2R * r * ((-7 - nu) * S3T2 / 2 + (1 - nu) * ST2 / 2) / mult;
  
      du2dr = 6 * CT2 * (4 - (1 + nu) * (1 + CT)) / (mult * SQ2R);
      du2dt = 6 * SQ2R * ((-ST2 * (4 - (1 + nu) * (1 + CT)) / 2) + CT2 * (4 - (1 + nu) * (1 - ST))) / mult;
      
      du3dr = 6 * (4 * ST2 - (1 + nu) * (CT2 * ST)) / (mult * SQ2R);
      du3dt = 6 * SQ2R * (2 * CT2 - (1 + nu) * (-ST2 * ST / 2 + CT2 * CT)) / mult;
  
      // compute derivative of displacement field of auxiliary field
      auxGradDipsPlate.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDipsPlate.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDipsPlate.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDipsPlate.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
      auxGradDipsPlate.setElement(2, 0, du3dr * drdx + du3dt * dtdx);
      auxGradDipsPlate.setElement(2, 1, du3dr * drdy + du3dt * dtdy);
  
    } else if (n == 2) {
      // mode II
      du1dr = 9 * SQ2R * ((-5 - 3 * nu) * S3T2 / 3 + (1 - nu) * ST2) / mult;
      du1dt = 6 * SQ2R * r * ((-5 - 3 * nu) * C3T2 / 2 + (1 - nu) * CT2 / 2) / mult;
  
      du2dr = 6 * ST2 * (4 + (1 + nu) * (1 + CT)) / (mult * SQ2R);
      du2dt = 6 * SQ2R * ((CT2 * (4 + (1 + nu) * (1 + CT)) / 2) + ST2 * (4 + (1 + nu) * (1 - ST))) / mult;
      
      du3dr = 6 * (-2 * CT2 * (1 - nu) + (1 + nu) * ST2 * ST) / (mult * SQ2R);
      du3dt = 6 * SQ2R * (ST2 * (1 - nu) + (1 + nu) * (CT2 * ST / 2 + ST2 * CT)) / mult;
  
      // compute derivative of displacement field of auxiliary field
      auxGradDipsPlate.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDipsPlate.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDipsPlate.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDipsPlate.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
      auxGradDipsPlate.setElement(2, 0, du3dr * drdx + du3dt * dtdx);
      auxGradDipsPlate.setElement(2, 1, du3dr * drdy + du3dt * dtdy);
      
    } else if (n == 3) {
      // mode III
      du1dr = 6 * ST2 / (5 * thickness * mu * SQ2R);
      du1dt = 6 * SQ2R * CT2 / (2 * 5 * thickness * mu);
  
      du2dr = 9 * SQ2R * 8 * (-ST2 - (1 - 3 * nu) * CT2 * CT) / (15 * mult);
      du2dt = 6 * SQ2R * r * 8 * (-CT2 / 2 - (1 + 3 * nu) * (-ST2 * ST / 2 + CT2 * CT)) / (15 * mult);
      
      du3dr = 9 * SQ2R * 8 * CT2 * (1 + (1 + 3 * nu) * CT) / (15 * mult);
      du3dt = 6 * SQ2R * r * 8 * (-ST2  * (1 + (1 + 3 * nu) * CT) / 2 + CT2 * (1 - (1 + 3 * nu) * ST)) / (15 * mult);
  
      // compute derivative of displacement field of auxiliary field
      auxGradDipsPlate.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDipsPlate.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDipsPlate.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDipsPlate.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
      auxGradDipsPlate.setElement(2, 0, du3dr * drdx + du3dt * dtdx);
      auxGradDipsPlate.setElement(2, 1, du3dr * drdy + du3dt * dtdy);
    }
    
    return auxGradDipsPlate;
  }
  
  /**
   * A method to obtain the elements in circle for Interaction integral.
   * @return list of element(s)
   */
  public ArrayList<Element> getElementsIntIntegral(double radius) {
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elem = elements.next();
      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) elem.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element element = le.next();
        int nodeInsideCnt = 0;
        boolean elemOverCircle = false;
        for (int i = 0; i < element.getIncidence().size(); i++) {
          double xp = element.getIncidence().get(i).getX();
          double yp = element.getIncidence().get(i).getY();
          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
          if (rad <= radius) {
            elemOverCircle = true;
            if (rad < radius) {
              nodeInsideCnt++;
            }
          }
        }
        if (nodeInsideCnt > 0 && elemOverCircle && nodeInsideCnt < 4) {
          listOfElement.add(element);
        } 
      }
    }
    return listOfElement;
  }
  
  public ArrayList<Element> getElementsIntIntegral2(double radius) {
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elem = elements.next();
      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) elem.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element element = le.next();
        for (int i = 0; i < element.getIncidence().size(); i++) {
          double xp = element.getIncidence().get(i).getX();
          double yp = element.getIncidence().get(i).getY();
          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));
          if (rad <= radius) {
            listOfElement.add(element);
            break;
          }
        } 
      }
    }
    return listOfElement;
  }
  
  /**
   * A method to find an element that has the crackTip point.
   * @return element crackTipElement
   */
  public Element getCrackTipElement() {
    Element crackTipElem = null;
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(this.crackTipPoint.getX(), this.crackTipPoint.getY()), element.getVertices())) {
        crackTipElem = element;
          break;
        }
      }
    return crackTipElem;
  }
  
  /**
   * return r & theta of a point in relation to the crack tip.
   * 
   * @param coordinates
   *            coordinates.
   * @return list.
   */
  public ArrayList<Double> geometricProperties(double[] crackTip, double[] coordinates) {
  
    double r;
    double theta;
  
    double a = coordinates[0];
    double b = coordinates[1];
  
    double lx, ly;
  
    double x0 = crackTip[0];
    double y0 = crackTip[1];
  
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
          theta = 2 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx < 0) {
        if (ly * lx > 0) {
          theta = 2 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx == 0) {
        if (ly < 0) {
          theta = 3 * Math.PI / 2; // third quadrant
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
   * Gets the area of the Element.
   * @return Returns the area of this Element.
   */
  public double getMyArea(Element e) {
    ArrayList<ElementLine> elemEdges = e.getShape().getLines(e.getIncidence());
    IMatrix coordsVertices = new IMatrix(elemEdges.size() + 1, 2);
    for (int i = 0; i < elemEdges.size(); i++) {
      coordsVertices.addElement(i, 0, elemEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, elemEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(elemEdges.size(), 0, elemEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(elemEdges.size(), 1, elemEdges.get(0).getNodes().get(0).getY());
    
    double principalDiagonal = 0.0;
    double secondaryDiagonal = 0.0;
    for (int i = 0; i < elemEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secondaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }
      
    double area = Math.abs(principalDiagonal - secondaryDiagonal) / 2;
    
    return area;
  }
  
  public Model getModel() {
    return model;
  }
  
  public void setModel(Model model) {
    this.model = model;
  }
  
 public IVector getAuxEps_new(Element e, double[] g, int n) {
    IVector auxEpsilon = new IVector(3);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    double SQR = Math.sqrt(r);
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = CT;
    double drdy = ST;
    double dtdx = -ST / r;
    double dtdy = CT / r;
    // the Kolosov coefficient
    double K = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      K = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      K = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));

    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr, du1dt, du2dr, du2dt;
    if (n == 1) {
      // mode I
      du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
      du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);

      du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
      du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);

      // compute strain vector of auxiliary field
      auxEpsilon.setElement(0, du1dr * drdx + du1dt * dtdx); // epsilon_xx
      auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
      auxEpsilon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) 
          + (du2dr * drdx + du2dt * dtdx))); // epsilon_xy

    } else if (n == 2) {
      // mode II
      du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
      du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);

      du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
      du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);

      // compute strain vector of auxiliary field
      auxEpsilon.setElement(0, du1dr * drdx + du1dt * dtdx); // epsilon_xx
      auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
      auxEpsilon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) 
          + (du2dr * drdx + du2dt * dtdx))); // epsilon_xy
    }

    return auxEpsilon;
  }

  public IVector getAuxStress_new(Element e, double[] g, int n) {
    IVector auxStress = new IVector(3);
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);

    double FACStress = 1 / (Math.sqrt(2 * (Math.PI) * r));

    if (n == 1) {
      // mode I
      // compute stress vector
      auxStress.setElement(0, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xx
      auxStress.setElement(1, FACStress * CT2 * (1. + ST2 * S3T2)); // sigma_yy
      auxStress.setElement(2, FACStress * ST2 * CT2 * C3T2); // sigma_xy

    } else if (n == 2) {
      // mode II
      auxStress.setElement(0, -FACStress * ST2 * (2. + CT2 * C3T2)); // sigma_xx
      auxStress.setElement(1, FACStress * ST2 * CT2 * C3T2); // sigma_yy
      auxStress.setElement(2, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xy
    }

    return auxStress;
  }

  public IMatrix getAuxGradDisp_new(Element e, double[] g, int n) {
    IMatrix auxGradDips = new IMatrix(2, 2);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQR = Math.sqrt(r);
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = CT;
    double drdy = ST;
    double dtdx = -ST / r;
    double dtdy = CT / r;
    // the Kolosov coefficient
    double K = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      K = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      K = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));

    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr, du1dt, du2dr, du2dt;
    if (n == 1) {
      // mode I
      du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
      du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);

      du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
      du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);

      // compute derivative of displacement field of auxiliary field
      auxGradDips.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDips.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDips.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDips.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    } else if (n == 2) {
      // mode II
      du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
      du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);

      du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
      du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);

      // compute derivative of displacement field of auxiliary field
      auxGradDips.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDips.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDips.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDips.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
    }
    return auxGradDips;
  }
}