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

package br.ufmg.dees.insane.materialmedia.degeneration;

import java.util.ArrayList;

import javax.swing.text.html.HTMLDocument.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSimoJu;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;


/**
 * A class representing a BemNode Degeneration for Continuum Strong Discontinuity Approach.
 * 
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BemDegenerationForCsdaLinearDisplacements extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;

  private boolean discontActive = false;

  private IVector displJump = new IVector(8); // modified from 2 to 8 (Tiago 22-05-2018)
  
  private ArrayList<IVector> geometricGradient = new ArrayList<>();

  //private IVector geometricGradient = new IVector(2);

  private double discontBandwidth;

  private IVector prevDiscontNormal = new IVector(2);

  private IVector discontNormal = new IVector(2);

  private double tolerance = 0.0001;

  private int maxIter = 1000;

  private boolean conv = false;

  private final double zero = 1e-10;

  private boolean limitNormal = false;
  
  private IPoint3d initialDiscontPoint; // inserted variable (Tiago 22-05-2018)
  
  private IPoint3d finalDiscontPoint; // inserted variable (Tiago 22-05-2018)
  

  
  private IMatrix shapeFunctions; // inserted variable (Tiago 22-05-2018)
  
  private IMatrix shapeFunctionsGrad; // inserted variable (Tiago 22-05-2018)
  
  private IMatrix gradPhi; // inserted variable (Tiago 22-05-2018)
  
  private double mFunction; // inserted variable (Tiago 22-05-2018)
  
  ArrayList<Integer> geomIncAffectedByDispJump;
  
  IMatrix matrixNodalCartCoords = new IMatrix(4,2);

  // --------------------------------------------------------------------
  
  public void setInitialDiscontPoint(IPoint3d initialDiscontPoint){
    this.initialDiscontPoint = initialDiscontPoint;
  }
  
  public void setFinalDiscontPoint(IPoint3d finalDiscontPoint){
    this.finalDiscontPoint = finalDiscontPoint;
  }

  /**
   * Set the discontActive status.
   * @param active A boolean.
   */
  public void setDiscontActiveStatus(boolean active) {
    discontActive = active;
  }

  /**
   * Get the discontActive status.
   * @return discontActive A boolean.
   */
  public boolean getDiscontActiveStatus() {
    return discontActive;
  }

  /** Set the displacement jump vector.
   *  @param ujump An IVector. */
  public void setDisplacementJumpVector(IVector ujump) {
    displJump.setSize(ujump.getSize());
    displJump.set(ujump);
  }

  /** Get the displacement jump vector.
   *  @return displJump An IVector. */
  public IVector getDisplacementJumpVector() {
    return displJump;
  }

  /** Set the geometric gradient vector.
   *  @param dphi An IVector. */
  public void setGeometricGradientVector(ArrayList<IVector> dphi) {
    
    geometricGradient = dphi;
    
    //geometricGradient.setSize(dphi.getSize());
    //geometricGradient.set(dphi);
  }

  /** Get the geometric gradient vector.
   *  @return geometricGradient An IVector. */
  public ArrayList<IVector> getGeometricGradientVector() {
    return geometricGradient;
  }

  /** Set the discontinuity bandwidth where the dissipative effects are distributed.
   *  @param k A double. */
  public void setDiscontinuityBandwidth(double k) {
    discontBandwidth = k;
  }

  /** Get the discontinuity bandwidth where the dissipative effects are distributed.
   *  @return discontBandwidth A double. */
  public double getDiscontinuityBandwidth() {
    return discontBandwidth;
  }

  /** Set the previous normal vector to the discontinuity surface.
   *  @param normal An IVector. */
  public void setPrevDiscontinuityNormalVector(IVector normal) {
    prevDiscontNormal.setSize(normal.getSize());
    prevDiscontNormal.set(normal);
  }

  /** Get the previous normal vector to the discontinuity surface.
   *  @return prevDiscontNormal An IVector. */
  public IVector getPrevDiscontinuityNormalVector() {
    return prevDiscontNormal;
  }

  /** Set the normal vector to the discontinuity surface.
   *  @param normal An IVector. */
  public void setDiscontinuityNormalVector(IVector normal) {
    discontNormal.setSize(normal.getSize());
    discontNormal.set(normal);
  }

  /** Get the normal vector to the discontinuity surface.
   *  @return discontNormal An IVector. */
  public IVector getDiscontinuityNormalVector() {
    return discontNormal;
  }

  /** Set the tolerance for displacement jump evaluation.
   *  @param tol A double. */
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  /** Get the tolerance for displacement jump evaluation.
   *  @return tolerance A double. */
  public double getTolerance() {
    return tolerance;
  }

  /** Set the maximum number of iterations for displacement jump evaluation.
   *  @param iter An integer. */
  public void setMaximumNumberOfIterations(int iter) {
    maxIter = iter;
  }

  /** Get the maximum number of iterations for displacement jump evaluation.
   *  @return maxIter An integer. */
  public int getMaximumNumberOfIterations() {
    return maxIter;
  }

  /** Set the convergence status for displacement jump evaluation.
   *  @param convergence A boolean. */
  public void setConvergence(boolean convergence) {
    conv = convergence;
  }

  /** Get the convergence status for displacement jump evaluation.
   *  @return conv A boolean. */
  public boolean getConvergence() {
    return conv;
  }

  /** Set the limit normal boolean.
   *  @param ln A boolean. */
  public void setLimitNormal(boolean ln) {
    limitNormal = ln;
  }

  /** Get the limit normal boolean.
   *  @return limitNormal A boolean. */
  public boolean getLimitNormal() {
    return limitNormal;
  }

  // --------------------------------------------------------------------

  // (* Initialization methods. *)

  /** 
   * Initialization defining the parameters:
   * 
   * <p>uJump: displacement jump components,
   * 
   * <p>dPhi: Grad Phi components,
   * 
   * <p>k: localization bandwidth,
   * 
   * <p>normal: normal vector to the discontinuity direction.
   * 
   * @param uJump An IVector.
   * @param dPhi An IVector.
   * @param k a double.
   * @param normal An IVector.
   */
  public void init(IVector uJump, IVector dPhi, double k, IVector normal) {
    this.setDiscontActiveStatus(true);
    this.setDisplacementJumpVector(uJump);
    this.setGeometricGradientVector(dPhi);
    this.setDiscontinuityBandwidth(k);
    this.setDiscontinuityNormalVector(normal);
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  /** 
   * Initialization defining the parameters:
   * 
   * <p>dPhi: Grad Phi components,
   * 
   * <p>k: localization bandwidth,
   * 
   * @param dPhi An IVector.
   * @param k a double.
   */
  public void init(IVector dPhi, double k) {
    this.setGeometricGradientVector(dPhi);
    this.setDiscontinuityBandwidth(k);
    this.setDisplacementJumpVector(new IVector(
        this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityNormalVector(new IVector(
        this.getRepresentation().getAnalysisModel().getDominion()));
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  /** 
   * Initialization defining the parameter:
   * 
   * <p>k: localization bandwidth,
   * 
   * @param k a double.
   */
  public void init(double k) {
    this.setGeometricGradientVector(new IVector(
        this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityBandwidth(k);
    this.setDisplacementJumpVector(new IVector(
        this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDiscontinuityNormalVector(new IVector(
        this.getRepresentation().getAnalysisModel().getDominion()));
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  // --------------------------------------------------------------------

  // (* Methods to evaluate the displacement jump. *)

  /**
   * A method to evaluates the displacement jump components using Newton's iterative method.
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
  public void updateDiplacementJump(IVector e) throws Exception {

    int j = 0;
    IVector duJump = new IVector(displJump.getSize());
    this.setConvergence(false);

    do {
      j++;
      if (j > maxIter) {
        System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
        break;
      }
      
      //IVector f = new IVector(8);
      
      IVector f = this.getResidualDiscontEquilibriumVector(e);
      
     // for(int k=0; k<4; k++){
       //  = 
        //for(int l=0){
          
        //}
        
     // }

      
      f.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
      displJump.add(duJump);

      if (displJump.norm() > zero) {
        if ((duJump.norm() / displJump.norm()) < tolerance) {
          this.setConvergence(true);
        }
      } else {
        if ((duJump.norm() / zero) < tolerance) {
          this.setConvergence(true);
        }
      }
    } while (!conv);

  }

  /**
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
  public IVector getResidualDiscontEquilibriumVector(IVector regStrain) throws Exception {
    
    Representation repr = this.getRepresentation(); // Ok
    
    AnalysisModel am = repr.getAnalysisModel(); // Ok
   
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); // Ok
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
    
    mbNcT.transpose(); // Ok
    
    ArrayList<IPoint3d> collocationPointsList = this.calculateCollocationPoints();
    
    IVector resDiscontEqVector = new IVector(8);
    
    for (IPoint3d collocationPoint : collocationPointsList) {
      
      IMatrix phiGradMatrix = this.calcGradPhiMatrix(collocationPoint);

      IMatrix phiGradMatrixM = phiGradMatrix.mul2(this.calcShapeFunctInCollocPoint(collocationPoint));

      IMatrix natCoordGrad = this.calcNatCoordGrad(collocationPoint);
      
      IMatrix natCoordGradMg = natCoordGrad.mul2(this.calcShapeFunctGradInCollocPoint(collocationPoint)).scale2(this.calcMfunction(collocationPoint)/2);
      
      IMatrix phiMg = phiGradMatrixM.add2(natCoordGradMg.scale2(-1.0));
      
      IVector phiMgJumpU = phiMg.mul(displJump);
     
      IVector interfaceStrain = new IVector(regStrain); // Ok
      
      interfaceStrain.add(phiMgJumpU.scale2(-1.0)); // Ok
      
      interfaceStrain.add(matrixNc.mul(this.calcShapeFunctInCollocPoint(collocationPoint).mul(displJump)).scale2(1.0 / discontBandwidth));
      
      IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
          this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables()); // Ok
      interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
          this.getGeometricProperties()); // Ok

      IVector resid = new IVector(interfaceStress.scale2(-1.0)); // Ok
      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs()); // Ok
      resid.add(matrixEo.mul(regStrain)); // Ok
      resid.add((matrixEo.mul(phiMgJumpU)).scale2(-1.0)); // Ok

      IVector resDiscontEqVectorColllocPoint = mbNcT.mul(resid); // Ok
      
      int j = collocationPointsList.indexOf(collocationPoint);
      
      for(int i=0; i<resDiscontEqVectorColllocPoint.getSize(); i++){
        
        resDiscontEqVector.setElement((2*j)+i, resDiscontEqVectorColllocPoint.getElement(i));
        
      }
      
    }

    return resDiscontEqVector;

  }

  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mdPhi = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
    
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    mbNcT.transpose();

    IMatrix matrixInterfaceEt = repr.getCm()
        .mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
    matrixInterfaceEt = am
        .modifyDualInternalVariablesOperator(matrixInterfaceEt, this.getGeometricProperties());

    IMatrix matrixAux1 = mdPhi.scale2(-1.0);
    matrixAux1.add(matrixNc.scale2(1.0 / discontBandwidth));
    IMatrix matrixAux2 = new IMatrix(matrixInterfaceEt.mul2(matrixAux1));
    matrixAux2.scale(-1.0);
    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    IMatrix matrixAux3 = new IMatrix(matrixEo.mul2(mdPhi));
    matrixAux3.scale(-1.0);
    matrixAux3.add(matrixAux2);

    return mbNcT.mul2(matrixAux3);

  }
  
  // inserted method (Tiago 22-05-2018)
  
  public ArrayList<IPoint3d> calculateCollocationPoints(){
    
    IPoint3d initialCollocationPoint = new IPoint3d(); 
    
    IPoint3d finalCollocationPoint = new IPoint3d(); 
    
    initialCollocationPoint.setX(((this.finalDiscontPoint.getX() 
        - this.initialDiscontPoint.getX()) / 3) + this.initialDiscontPoint.getX());
    initialCollocationPoint.setY(((this.finalDiscontPoint.getY() 
        - this.initialDiscontPoint.getY()) / 3) + this.initialDiscontPoint.getY());
    
    finalCollocationPoint.setX(((this.finalDiscontPoint.getX() 
        - this.initialDiscontPoint.getX()) * (2 / 3)) + this.initialDiscontPoint.getX());
    finalCollocationPoint.setY(((this.finalDiscontPoint.getY() 
        - this.initialDiscontPoint.getY()) * (2 / 3)) + this.initialDiscontPoint.getY());
    
    ArrayList<IPoint3d> collocationPoints = new ArrayList<IPoint3d>();
    collocationPoints.add(initialCollocationPoint);
    collocationPoints.add(finalCollocationPoint);
    
    return collocationPoints;
    
  }
  
  public IMatrix calcShapeFunctInCollocPoint(IPoint3d p){
    
    IMatrix shapeFunctionValues = new IMatrix(2,8);
    
    shapeFunctionValues.setElement(0, 0, (0.25*(1-p.getX())*(1-p.getY())));
    shapeFunctionValues.setElement(1, 1, (0.25*(1-p.getX())*(1-p.getY())));
    shapeFunctionValues.setElement(0, 2, (0.25*(1+p.getX())*(1-p.getY())));
    shapeFunctionValues.setElement(1, 3, (0.25*(1+p.getX())*(1-p.getY())));
    shapeFunctionValues.setElement(0, 4, (0.25*(1+p.getX())*(1+p.getY())));
    shapeFunctionValues.setElement(1, 5, (0.25*(1+p.getX())*(1+p.getY())));
    shapeFunctionValues.setElement(0, 6, (0.25*(1-p.getX())*(1+p.getY())));
    shapeFunctionValues.setElement(1, 7, (0.25*(1-p.getX())*(1+p.getY())));
    
    return shapeFunctionValues;
    
  }
  
  public IMatrix calcShapeFunctGradInCollocPoint(IPoint3d p){
    
    IMatrix shapeFunctionGradValues = new IMatrix(4,8);
    
    shapeFunctionGradValues.setElement(0, 0, (0.25*(-1+p.getY())));
    shapeFunctionGradValues.setElement(1, 1, (0.25*(-1+p.getY())));
    shapeFunctionGradValues.setElement(0, 2, (0.25*(1-p.getY())));
    shapeFunctionGradValues.setElement(1, 3, (0.25*(1-p.getY())));
    shapeFunctionGradValues.setElement(0, 4, (0.25*(1+p.getY())));
    shapeFunctionGradValues.setElement(1, 5, (0.25*(1+p.getY())));
    shapeFunctionGradValues.setElement(0, 6, (0.25*(-1-p.getY())));
    shapeFunctionGradValues.setElement(1, 7, (0.25*(-1-p.getY())));
    shapeFunctionGradValues.setElement(2, 0, (0.25*(-1+p.getX())));
    shapeFunctionGradValues.setElement(3, 1, (0.25*(-1+p.getX())));
    shapeFunctionGradValues.setElement(2, 2, (0.25*(-1-p.getX())));
    shapeFunctionGradValues.setElement(3, 3, (0.25*(-1-p.getX())));
    shapeFunctionGradValues.setElement(2, 4, (0.25*(1+p.getX())));
    shapeFunctionGradValues.setElement(3, 5, (0.25*(1+p.getX())));
    shapeFunctionGradValues.setElement(2, 6, (0.25*(1-p.getX())));
    shapeFunctionGradValues.setElement(3, 7, (0.25*(1-p.getX())));
    
    return shapeFunctionGradValues;
    
  }
  
  public IMatrix calcNatCoordGrad(IPoint3d p){
    
    IMatrix jacobian = new IMatrix(2,4);
    IMatrix natCoordGrad = new IMatrix(3,4);
    
    jacobian.setElement(0, 0, 0.25*(-1+p.getY()));
    jacobian.setElement(0, 1, 0.25*(1-p.getY()));
    jacobian.setElement(0, 2, 0.25*(1+p.getY()));
    jacobian.setElement(0, 3, 0.25*(-1-p.getY()));
    jacobian.setElement(1, 0, 0.25*(-1+p.getX()));
    jacobian.setElement(1, 1, 0.25*(-1-p.getX()));
    jacobian.setElement(1, 2, 0.25*(1+p.getX()));
    jacobian.setElement(1, 2, 0.25*(1-p.getX()));
    
    jacobian.mul(this.matrixNodalCartCoords);
    IMatrix invJacobian = jacobian.inverse();
    
    natCoordGrad.setElement(0, 0, 2*invJacobian.getElement(0, 0));
    natCoordGrad.setElement(2, 1, invJacobian.getElement(0, 0));
    natCoordGrad.setElement(0, 2, 2*invJacobian.getElement(0, 1));
    natCoordGrad.setElement(2, 3, invJacobian.getElement(0, 1));
    natCoordGrad.setElement(1, 1, 2*invJacobian.getElement(1, 1));
    natCoordGrad.setElement(2, 0, invJacobian.getElement(1, 1));
    natCoordGrad.setElement(1, 3, 2*invJacobian.getElement(1, 0));
    natCoordGrad.setElement(2, 2, invJacobian.getElement(1, 0));

    return natCoordGrad;
    
  }
  
  public double calcMfunction(IPoint3d p){
    
    double d = ((this.finalDiscontPoint.getX() - this.initialDiscontPoint.getX())*
               (p.getY() - this.initialDiscontPoint.getY())) - 
               ((this.finalDiscontPoint.getY() - this.initialDiscontPoint.getY())*
               (p.getX() - this.initialDiscontPoint.getX()));
    
    double mFunction = 0.0;

    for (Integer value : this.geomIncAffectedByDispJump) {    
      if(value == 1){
        mFunction += 0.25*(1-p.getX())*(1-p.getY());
      }else if(value == 2){
        mFunction += 0.25*(1+p.getX())*(1-p.getY());
      }else if(value == 3){
        mFunction += 0.25*(1+p.getX())*(1+p.getY());
      }else if(value == 4){
        mFunction += 0.25*(1-p.getX())*(1+p.getY());
      }
    }
      
    if(d<0){
      mFunction = mFunction - 1; 
    }
     
      return mFunction;
              
  }
  
  
  public IMatrix calcGradPhiMatrix(IPoint3d p) {
    
    IMatrix gradPhiMatrix = new IMatrix(3,2);
    
    return gradPhiMatrix;
    
  }
  
  // --------------------------------------------------------------------

  // (* Stresses and Tangent Operator. *)

  @Override
  public IVector mountDualInternalVariableVector(IVector strain) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    if (!discontActive) {
      
      IVector stress = repr.getCm().mountDualInternalVariableVector(strain, am,
          this.getMaterial(),repr.getConstitutiveVariables(), repr.getPreviousVariables());
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);
      
      return stress;
      
    } else {
      
      updateBandwidthFromInelasticLaw();
      this.updateDiplacementJump(strain);
      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
      IVector regStrain = new IVector(strain);
      IMatrix mdPhi = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
      regStrain.add((mdPhi.mul(displJump)).scale2(-1.0));
      IVector stress = matrixEo.mul(regStrain);
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);

      return stress;
      
    }

  }

  @Override
  public IMatrix mountCt() throws Exception {
    
    // * October, 20th - 2016:
    //    If this.getDiscontActiveStatus() = false, this method was returning
    //    the linear elastic constitutive operator, which is valid only for
    //    the "direct discontinuity case". For bifurcation analysis, it needs
    //    to return the appropriate tangent operator. Modifications done. - R. Peixoto.    

//    Representation repr = this.getRepresentation();
//    AnalysisModel am = repr.getAnalysisModel();
//    
//    IMatrix et = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
//    et = am.modifyDualInternalVariablesOperator(et, this.getGeometricProperties());
//
//    if (!this.getDiscontActiveStatus()) {
//      
//      return et;
//      
//    } else {
//
//      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
//      
//      // -----
//      
//      double det = dfdu.determinantLU();
//      
//      if (Math.abs(det) < 1e-6) {
//        System.out.print(
//            "\n\n Singularity in matrix [dfdu] \n"
//            + "Determinant = " + det + "\n\n");
//        throw new UnsupportedOperationException();
//      }
//      
//      // -----      
//      
//      IMatrix invDfDu = dfdu.inverse();
//      
//      IMatrix mdPhi = ((BemAnalysisModel) am)
//          .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
//      
//      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//      mbNcT.transpose(); 
//      
//      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
//      
//      et.scale(-1.0);
//      
//      IMatrix matrixAux1 = new IMatrix(matrixEo.add2(et));
//      IMatrix matrixAux2 = new IMatrix(mbNcT.mul2(matrixAux1));
//      IMatrix matrixAux3 = new IMatrix(invDfDu.mul2(matrixAux2));
//      IMatrix matrixAux4 = new IMatrix(mdPhi.mul2(matrixAux3));
//      matrixAux4.scale(-1.0);
//      IMatrix matrixI = new IMatrix(matrixAux4.getNumRow(), matrixAux4.getNumCol());
//      matrixI.setIdentity();
//      matrixEo.mul(matrixI.add2(matrixAux4));
//      
//      return matrixEo;
//
//    }
    
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());

    if (this.getDiscontActiveStatus()) {

      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      IMatrix invDfDu = dfdu.inverse();
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradient);
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
      mbNcT.transpose();
      IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
      mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());

      mInterfaceEt.scale(-1.0);
      IMatrix mAux1 = new IMatrix(mEo.add2(mInterfaceEt));
      IMatrix mAux2 = new IMatrix(mbNcT.mul2(mAux1));
      IMatrix mAux3 = new IMatrix(invDfDu.mul2(mAux2));
      IMatrix mAux4 = new IMatrix(mDPhi.mul2(mAux3));
      mAux4.scale(-1.0);
      IMatrix mI = new IMatrix(mAux4.getNumRow(), mAux4.getNumCol());
      mI.setIdentity();
      mEo.mul(mI.add2(mAux4));

    }

    return mEo;

  }

  // --------------------------------------------------------------------

  /**
   * A method that verifies if the discontinuity initiation condition was achieved.
   * If true, the discontinuity is activated.
   * @throws Exception An Exception can be thrown.
   */
  public void checkAndActivateDiscontinuity() throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    if (repr.getCm() instanceof UnifiedConstitutiveModel) {
      if (((UnifiedConstitutiveModel) repr.getCm())
          .getFilter() instanceof IsotropicConstitutiveModelFilter) {

        double dam = (Double) repr
            .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);

        if (dam != 0.0) {

          double ddamagedr = (Double) repr
              .getConstitutiveVariables(IsotropicConstitutiveModelFilter.TDAMAGE);
          
          double r = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
          IVector strain = (IVector) repr.getConstitutiveVariables().get(Degeneration.IVAR);
          IVector stress = (IVector) repr.getConstitutiveVariables().get(Degeneration.DIVAR);

          if (((DamageLawExponentialForCsda) this.getMaterial()
              .getDamageLaw()).getDirectStrongDiscontRegime()) {

            IMatrix aux = am.getActiveDualInternalVariablesTensor(stress);
            IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
            IMatrix eigenvectors = new IMatrix(ievd.getV());
            IMatrix eigenvalues = new IMatrix(ievd.getD());

            int maxEingevaluePos = 0;
            if (eigenvalues.getElement(0, 0) < eigenvalues.getElement(1, 1)) {
              maxEingevaluePos = 1;
            }

            IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
            firstPrincipalDir.setSize(am.getDominion());
            firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

            this.setDiscontActiveStatus(true);
            this.evaluateDiscontNormalOrientation(firstPrincipalDir, 0.0);
            this.updateBandwidthFromInelasticLaw();

          } else {

            if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SLFICMOliver) {

              IMatrix aux = am.getActiveInternalVariablesTensor(strain);
              IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
              IMatrix eigenvalues = new IMatrix(ievd.getD());

              // e1 > e2: principal strains.
              int maxEingevaluePos = 0;
              double e1 = 0.0;
              double e2 = 0.0;
              if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
                e1 = eigenvalues.getElement(0, 0);
                e2 = eigenvalues.getElement(1, 1);
              } else {
                maxEingevaluePos = 1;
                e1 = eigenvalues.getElement(1, 1);
                e2 = eigenvalues.getElement(0, 0);
              }

              // e1p = <e1>, e2p = <e2>.
              double e1p = 0.0;
              if (e1 > 0.0) {
                e1p = e1;
              }
              double e2p = 0.0;
              if (e2 > 0.0) {
                e2p = e2;
              }
              
              IMatrix eigenvectors = new IMatrix(ievd.getV());

              IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
              firstPrincipalDir.setSize(am.getDominion());
              firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

              double sin2Theta = -1.0 * ((e2 * (e1p - e2p)) 
                  + (e2p * (e1 - e2))) / (2.0 * (e1 - e2) * (e1p - e2p));
              double theta = 0.0;
              if (sin2Theta > 1.0) {
                theta = 1.0;
              } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
                double sinTheta = Math.sqrt(sin2Theta);
                theta = Math.asin(sinTheta);
                if (prevDiscontNormal.norm() > 1e-3) {
                  double alpha = Math
                      .atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                  if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                    theta = Math.PI - theta;
                  }
                  if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                    theta = -1.0 * theta;
                  }
                  if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                    theta = theta - Math.PI;
                  }
                }
              }

              double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

              double ettp = (e1p - e2p) * Math.sin(theta) * Math.sin(theta) + e2p;

              double gamma = 0.0;
              if (am instanceof BemPlaneStress) {
                gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY);
              } else if (am instanceof BemPlaneStrain) {
                double nu = this.getMaterial().getMaterialValues(Material.POISSON);
                gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
              }
              
              double h = 1.0 - dam - (r * ddamagedr);

              double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ettp)));

              if (hcrit >= h) {
                // Bifurcation condition achieved.
                ((DamageLawExponentialForCsda) this.getMaterial()
                    .getDamageLaw()).setBifurcation(hcrit, r);
                this.setDiscontActiveStatus(true);
                this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta);
                this.updateBandwidthFromInelasticLaw();
              }

            }

            if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SLFICMSimoJu) {

              IMatrix aux = am.getActiveInternalVariablesTensor(strain);
              IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
              IMatrix eigenvectors = new IMatrix(ievd.getV());
              IMatrix eigenvalues = new IMatrix(ievd.getD());

              int maxEingevaluePos = 0;
              double e1 = 0.0;
              double e2 = 0.0;
              if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
                e1 = eigenvalues.getElement(0, 0);
                e2 = eigenvalues.getElement(1, 1);
              } else {
                maxEingevaluePos = 1;
                e1 = eigenvalues.getElement(1, 1);
                e2 = eigenvalues.getElement(0, 0);
              }

              IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
              firstPrincipalDir.setSize(am.getDominion());
              firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

              double sin2Theta = -1.0 * e2 / (e1 - e2);
              double theta = 0.0;
              if (sin2Theta > 1.0) {
                theta = 1.0;
              } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
                double sinTheta = Math.sqrt(sin2Theta);
                theta = Math.asin(sinTheta);
                if (prevDiscontNormal.norm() > 1e-3) {
                  double alpha = Math
                      .atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                  if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                    theta = Math.PI - theta;
                  }
                  if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                    theta = -1.0 * theta;
                  }
                  if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                    theta = theta - Math.PI;
                  }
                }
              }

              double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

              double gamma = 0.0;
              if (am instanceof BemPlaneStress) {
                gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY);
              } else if (am instanceof BemPlaneStrain) {
                double nu = this.getMaterial().getMaterialValues(Material.POISSON);
                gamma = this.getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
              }
              
              double h = 1.0 - dam - (r * ddamagedr);

              double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ett)));

              if (hcrit >= h) {
                // Bifurcation condition achieved.
                ((DamageLawExponentialForCsda) this.getMaterial()
                    .getDamageLaw()).setBifurcation(hcrit, r);
                this.setDiscontActiveStatus(true);
                this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta);
                this.updateBandwidthFromInelasticLaw();
              }

            }

          }

        }

      }
    }

  }

  /**
   * A method to evaluate the normal vector to the discontinuity surface.
   * @param firstPrincipalStrainDir An IVector with the
   *        first principal strain direction at the bifurcation time.
   * @param theta A double with the angle (in rad) between the
   *        first principal strain direction and the normal vector
   */
  public void evaluateDiscontNormalOrientation(IVector firstPrincipalStrainDir, double theta) {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    double n1 = (firstPrincipalStrainDir.getElement(0) * Math.cos(theta)) 
        - (firstPrincipalStrainDir.getElement(1) * Math.sin(theta));
    
    double n2 = (firstPrincipalStrainDir.getElement(1) * Math.cos(theta)) 
        + (firstPrincipalStrainDir.getElement(0) * Math.sin(theta));
    
    IVector normal = new IVector(am.getDominion());
    normal.setElement(0, n1);
    normal.setElement(1, n2);

    normal.scale(1.0 / normal.norm());

    this.setDiscontinuityNormalVector(normal);

  }

  // --------------------------------------------------------------------

  /**
   * A method to update the bandwidth from the inelastic law.
   */
  public void updateBandwidthFromInelasticLaw() {

    Material mat = this.getMaterial();

    if (mat instanceof SimoJuMaterial
        && mat.getDamageLaw() instanceof DamageLawExponentialForCsda) {
      
      this.setDiscontinuityBandwidth(((DamageLawExponentialForCsda) mat.getDamageLaw()).getH());
      
    }

  }
}
