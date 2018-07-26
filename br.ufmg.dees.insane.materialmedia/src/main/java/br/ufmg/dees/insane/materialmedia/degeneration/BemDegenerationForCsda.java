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
public class BemDegenerationForCsda extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;

  private boolean discontActive = false;

  private IVector displJump = new IVector(8); // modified from 2 to 8 (Tiago 22-05-2018)
  //private IVector displJump = new IVector(2); // modified from 2 to 8 (Tiago 22-05-2018)
  //private IVector geoGradCentroid;
  
  private ArrayList<IVector> geometricGradient = new ArrayList<>();
  
  private IVector geometricGradientVector = new IVector(2);

  //private IVector geometricGradient = new IVector(2);

  private double discontBandwidth;

  private IVector prevDiscontNormal = new IVector(2);

  private IVector discontNormal = new IVector(2);

  private double tolerance = 0.0001;

  private int maxIter = 1000; // original
  
  //private int maxIter = 10000;
  
  private boolean conv = false;

  private final double zero = 1e-10;

  private boolean limitNormal = false;
  
  // Two collocation points
  private ArrayList<IPoint3d> collPointsListNatCoord;
  
  //Two collocation points
  private ArrayList<IPoint3d> collPointsListCartCoord;
  
  //Initial and final discontinuities points
  private ArrayList<IPoint3d> iniFinDiscPointsCartCoord; // inserted variable (Tiago 28-05-2018)
  
  //m function values in 5 colocation points
  private ArrayList<Double> mFunctionValues;
  
  IMatrix matrixNodalCartCoords;
  
  //private ArrayList<IPoint3d>
  private ArrayList<IPoint3d> fourCollocPointsNatCoord; 
  
  private ArrayList<Representation> representationList;
  

  // --------------------------------------------------------------------
  
  public void setCollPointsListNatCoord(ArrayList<IPoint3d> collPointsListNatCoord){
    this.collPointsListNatCoord = collPointsListNatCoord;
  }
  
  public void setCollPointsListCartCoord(ArrayList<IPoint3d> collPointsListCartCoord){
    this.collPointsListCartCoord = collPointsListCartCoord;
  }
  
  public void setIniFinDiscPointsCartCoord(ArrayList<IPoint3d> iniFinDiscPointsCartCoord){
    this.iniFinDiscPointsCartCoord = iniFinDiscPointsCartCoord;
  }
  
  public void setMfunctionValues(ArrayList<Double> mFunctionValues){
    this.mFunctionValues = mFunctionValues;
  }
  
  public void setMatrixNodalCartCoords(IMatrix matrixNodalCartCoords){
    this.matrixNodalCartCoords = matrixNodalCartCoords;
  }
  
  public void setFourCollocPointsNatCoord(ArrayList<IPoint3d> fourCollocPointsNatCoord){
    this.fourCollocPointsNatCoord = fourCollocPointsNatCoord;
  }
  
  public void setRepresentationList(ArrayList<Representation> representationList){
    this.representationList = representationList;
  }
 
  // --------------------------------------------------------------------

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
  public void setGeometricGradientVectorList(ArrayList<IVector> dphiList) {
    this.geometricGradient = dphiList; // changed by Tiago
  }

  /** Get the geometric gradient vector.
   *  @return geometricGradient An IVector. */
  public ArrayList<IVector> getGeometricGradientVectorList() {
    return geometricGradient;
  }

  /** Set the geometric gradient vector.
   *  @param dphi An IVector. */
  public void setGeometricGradientVector(IVector dphi) {
    geometricGradientVector.setSize(dphi.getSize());
    geometricGradientVector.set(dphi);
  }

  /** Get the geometric gradient vector.
   *  @return geometricGradient An IVector. */
  public IVector getGeometricGradientVector() {
    return geometricGradientVector;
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
    //this.setDisplacementJumpVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDisplacementJumpVector(new IVector(8)); // modified Tiago 11-06-2018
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
    //this.setDisplacementJumpVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    this.setDisplacementJumpVector(new IVector(8)); // modified Tiago 11-06-2018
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

      IVector f = this.getResidualDiscontEquilibriumVector(e);
      
      f.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      double det = dfdu.determinantLU(); 
      if (Math.abs(det) < 1e-6) {
      System.out.print("Matrix singular!!! ..............................");

      }

      //System.out.println(dfdu.determinantLU()); 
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
    
    //System.out.println("Convergência Saltos! ....................................");

  }

  /**
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
  public IVector getResidualDiscontEquilibriumVector(IVector regStrain) throws Exception { // Verified in 27/06/2018
    
    Representation repr = this.getRepresentation();
    
    AnalysisModel am = repr.getAnalysisModel(); 
    
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    
    mbNcT.transpose(); 
    
    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    
    //-----------------------------------------------------------------------------------
    
    IPoint3d collPoint;
    
    double mFunctionValue;
    
    IVector graPhiVector;
    
    //-----------------------------------------------------------------------------------
    
    IVector aKvector = (mbNcT.mul2(matrixEo)).mul(regStrain);
    
    IVector aVectorTotal = new IVector(8);
    
    IMatrix cMatrixTotal = new IMatrix(8,8);
    
    IVector stressTotal = new IVector(12);

    IMatrix mbNctTotal = new IMatrix(8,12);
    
    //-----------------------------------------------------------------------------------
    
    for(int i=0; i<4; i++){
      
      collPoint = this.collPointsListNatCoord.get(i);
      
      mFunctionValue = this.mFunctionValues.get(i);
      
      graPhiVector = this.geometricGradient.get(i);
    
    //-----------------------------------------------------------------------------------
        
    IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
    IMatrix mMatrix = this.calcMmatrix(collPoint);
    
    IMatrix mGradMatrix = this.calcMgradMatrix(collPoint);
    
    IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(collPoint);
    
    //-----------------------------------------------------------------------------------
    
    IMatrix aKmatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
    
    IMatrix bKmatrix = (((mbNcT.mul2(matrixEo)).mul2(natCoordGradMatrix)).mul2(mGradMatrix)).scale2(mFunctionValue);
    
    IMatrix cKmatrix = bKmatrix.add2(aKmatrix.scale2(-1.0));
    
    //-----------------------------------------------------------------------------------
    
    IVector interfaceStrain = new IVector(regStrain);
    
    interfaceStrain.add(((gradPhiMatrix.mul2(mMatrix)).mul(this.displJump)).scale2(-1.0));
    
    interfaceStrain.add(((natCoordGradMatrix.mul2(mGradMatrix)).mul(this.displJump)).scale2(mFunctionValue));
    
    interfaceStrain.add(((matrixNc.mul2(mMatrix)).mul(this.displJump)).scale2(1/this.discontBandwidth));
    
    IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
        this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    
    interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
        this.getGeometricProperties());
    
    //-----------------------------------------------------------------------------------
    
    aVectorTotal.setElement(2*i, aKvector.getElement(0));
    aVectorTotal.setElement((2*i)+1, aKvector.getElement(1));
    
    for(int j=0; j<8; j++){
      cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
      cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
    }
    
    stressTotal.setElement(3*i,     interfaceStress.getElement(0));
    stressTotal.setElement((3*i)+1, interfaceStress.getElement(1));
    stressTotal.setElement((3*i)+2, interfaceStress.getElement(2));
    
    mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
    mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
    mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
    mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
    mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
    mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));

    }
    
    IVector resDiscontEqVector = new IVector(aVectorTotal);
    
    resDiscontEqVector.add(cMatrixTotal.mul(this.displJump));
    
    resDiscontEqVector.add((mbNctTotal.mul(stressTotal)).scale2(-1.0));

    return resDiscontEqVector;

  }
  
  //public IMatrix calcNcMatrixTotal(){
    
   // Representation repr = this.getRepresentation(); 
   // AnalysisModel am = repr.getAnalysisModel(); 
    
   // IMatrix matrixNc = ((BemAnalysisModel) am)
   //     .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
    
   // IMatrix matrixNcTotal = new IMatrix(3,8);
    
   // for(int i=0; i<4; i++){
    //  matrixNcTotal.setElement(0,  2*i,    matrixNc.getElement(0, 0));
    //  matrixNcTotal.setElement(0, (2*i)+1, matrixNc.getElement(0, 1));
    //  
    //  matrixNcTotal.setElement(1,  2*i,    matrixNc.getElement(1, 0));
      //matrixNcTotal.setElement(1, (2*i)+1, matrixNc.getElement(1, 1));
      
      //matrixNcTotal.setElement(2,  2*i,    matrixNc.getElement(2, 0));
      //matrixNcTotal.setElement(2, (2*i)+1, matrixNc.getElement(2, 1));
    //}
    
   // return matrixNcTotal;
    
  //}
  
  //public IMatrix calcNcBarTransposeMatrixTotal(){
    
  //  Representation repr = this.getRepresentation();
  //  AnalysisModel am = repr.getAnalysisModel(); 
    
  //  IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
    
  //  mbNcT.transpose();
    
  //  IMatrix matrixNcBarTranposeTotal = new IMatrix(8,3);
    
    //for(int i=0; i<4; i++){
    //  matrixNcBarTranposeTotal.setElement(2*i, 0, mbNcT.getElement(0, 0));
    //  matrixNcBarTranposeTotal.setElement(2*i, 1, mbNcT.getElement(0, 1));
    //  matrixNcBarTranposeTotal.setElement(2*i, 2, mbNcT.getElement(0, 2));
      
   //   matrixNcBarTranposeTotal.setElement((2*i)+1, 0, mbNcT.getElement(1, 0));
    //  matrixNcBarTranposeTotal.setElement((2*i)+1, 1, mbNcT.getElement(1, 1));
    //  matrixNcBarTranposeTotal.setElement((2*i)+1, 2, mbNcT.getElement(1, 2));
    //}
    
    //return matrixNcBarTranposeTotal;
    
  //}
  
  //public IMatrix calcGradPhiMatrixTotal(){
    
    //Representation repr = this.getRepresentation();
    //AnalysisModel am = repr.getAnalysisModel(); 
    //IMatrix gradPhiMatrix;
    //IMatrix gradPhiMatrixTotal = new IMatrix(3,8);
    //IVector gradPhiVector;
    
    //for(int i=0; i<4; i++){
      
    //  gradPhiVector = this.geometricGradient.get(i);
      //gradPhiMatrix = ((BemAnalysisModel) am)
      //    .getSymmetricPartOfAGradientVectorAsMatrix(gradPhiVector);
      
     // gradPhiMatrixTotal.setElement(0, 2*i, gradPhiMatrix.getElement(0, 0));
     // gradPhiMatrixTotal.setElement(1, 2*i, gradPhiMatrix.getElement(1, 0));
     // gradPhiMatrixTotal.setElement(2, 2*i, gradPhiMatrix.getElement(2, 0));
      
     // gradPhiMatrixTotal.setElement(0, (2*i)+1, gradPhiMatrix.getElement(0, 1));
     // gradPhiMatrixTotal.setElement(1, (2*i)+1, gradPhiMatrix.getElement(1, 1));
     // gradPhiMatrixTotal.setElement(2, (2*i)+1, gradPhiMatrix.getElement(2, 1));
      
    //}
    
    //return gradPhiMatrixTotal;
    
  //}
  
 // public IMatrix calcMmatrixTotal(){
    
 //   IPoint3d collocPoint;
 //   IMatrix mMatrix;
 //   IMatrix mMatrixTotal = new IMatrix(8,8);
    
   // for(int i=0; i<4; i++){
   //   collocPoint = this.collPointsListNatCoord.get(i);
    //  mMatrix = this.calcMmatrix(collocPoint);
      
    //  mMatrixTotal.setElement(2*i, 0, mMatrix.getElement(0, 0));
    //  mMatrixTotal.setElement(2*i, 1, mMatrix.getElement(0, 1));
    //  mMatrixTotal.setElement(2*i, 2, mMatrix.getElement(0, 2));
    //  mMatrixTotal.setElement(2*i, 3, mMatrix.getElement(0, 3));
    //  mMatrixTotal.setElement(2*i, 4, mMatrix.getElement(0, 4));
     // mMatrixTotal.setElement(2*i, 5, mMatrix.getElement(0, 5));
     // mMatrixTotal.setElement(2*i, 6, mMatrix.getElement(0, 6));
     // mMatrixTotal.setElement(2*i, 7, mMatrix.getElement(0, 7));
      
      //mMatrixTotal.setElement((2*i)+1, 0, mMatrix.getElement(1, 0));
     // mMatrixTotal.setElement((2*i)+1, 1, mMatrix.getElement(1, 1));
      //mMatrixTotal.setElement((2*i)+1, 2, mMatrix.getElement(1, 2));
      //mMatrixTotal.setElement((2*i)+1, 3, mMatrix.getElement(1, 3));
      //mMatrixTotal.setElement((2*i)+1, 4, mMatrix.getElement(1, 4));
      //mMatrixTotal.setElement((2*i)+1, 5, mMatrix.getElement(1, 5));
     // mMatrixTotal.setElement((2*i)+1, 6, mMatrix.getElement(1, 6));
     // mMatrixTotal.setElement((2*i)+1, 7, mMatrix.getElement(1, 7));
   // }
    
  //  return mMatrixTotal;
    
 // }
  
 // public IMatrix calcNatCoordGradMatrixTotal(){
    
   // IPoint3d collocPoint;
   // IMatrix natCoordGradMatrix;
   // IMatrix natCoordGradMatrixTotal = new IMatrix(3,16);
   // double mValue;
    
    //for(int i=0; i<4; i++){
    //  collocPoint = this.collPointsListNatCoord.get(i);
    //  mValue = this.mFunctionValues.get(i);
    //  natCoordGradMatrix = this.calcNatCoordGradMatrix(collocPoint);
     // natCoordGradMatrix.scale(mValue/2);
      
     // natCoordGradMatrixTotal.setElement(0,  4*i,    natCoordGradMatrix.getElement(0,0));
     // natCoordGradMatrixTotal.setElement(0, (4*i)+1, natCoordGradMatrix.getElement(0,1));
     // natCoordGradMatrixTotal.setElement(0, (4*i)+2, natCoordGradMatrix.getElement(0,2));
     // natCoordGradMatrixTotal.setElement(0, (4*i)+3, natCoordGradMatrix.getElement(0,3));
      
     // natCoordGradMatrixTotal.setElement(1,  4*i,    natCoordGradMatrix.getElement(1,0));
     // natCoordGradMatrixTotal.setElement(1, (4*i)+1, natCoordGradMatrix.getElement(1,1));
     // natCoordGradMatrixTotal.setElement(1, (4*i)+2, natCoordGradMatrix.getElement(1,2));
     // natCoordGradMatrixTotal.setElement(1, (4*i)+3, natCoordGradMatrix.getElement(1,3));
      
      //natCoordGradMatrixTotal.setElement(2,  4*i,    natCoordGradMatrix.getElement(2,0));
      //natCoordGradMatrixTotal.setElement(2, (4*i)+1, natCoordGradMatrix.getElement(2,1));
      //natCoordGradMatrixTotal.setElement(2, (4*i)+2, natCoordGradMatrix.getElement(2,2));
      //natCoordGradMatrixTotal.setElement(2, (4*i)+3, natCoordGradMatrix.getElement(2,3));

    //}
    
    //return natCoordGradMatrixTotal;
    
  //}
  
  //public IMatrix calcMgradMatrixTotal(){
    
   // IPoint3d collocPoint;
    //IMatrix mGradMatrix;
    //IMatrix mGradMatrixTotal = new IMatrix(16,8);
    
    //for(int i=0; i<4; i++){
      
    //  collocPoint = this.collPointsListNatCoord.get(i);
    //  mGradMatrix = this.calcMgradMatrix(collocPoint);
      
    //  mGradMatrixTotal.setElement(4*i,     0, mGradMatrix.getElement(0, 0));
    //  mGradMatrixTotal.setElement((4*i)+1, 0, mGradMatrix.getElement(1, 0));
    //  mGradMatrixTotal.setElement((4*i)+2, 0, mGradMatrix.getElement(2, 0));
    //  mGradMatrixTotal.setElement((4*i)+3, 0, mGradMatrix.getElement(3, 0));
      
    //  mGradMatrixTotal.setElement(4*i,     1, mGradMatrix.getElement(0, 1));
    //  mGradMatrixTotal.setElement((4*i)+1, 1, mGradMatrix.getElement(1, 1));
    //  mGradMatrixTotal.setElement((4*i)+2, 1, mGradMatrix.getElement(2, 1));
    //  mGradMatrixTotal.setElement((4*i)+3, 1, mGradMatrix.getElement(3, 1));
      
    //  mGradMatrixTotal.setElement(4*i,     2, mGradMatrix.getElement(0, 2));
    //  mGradMatrixTotal.setElement((4*i)+1, 2, mGradMatrix.getElement(1, 2));
    //  mGradMatrixTotal.setElement((4*i)+2, 2, mGradMatrix.getElement(2, 2));
    //  mGradMatrixTotal.setElement((4*i)+3, 2, mGradMatrix.getElement(3, 2));
      
     // mGradMatrixTotal.setElement(4*i,     3, mGradMatrix.getElement(0, 3));
     // mGradMatrixTotal.setElement((4*i)+1, 3, mGradMatrix.getElement(1, 3));
     // mGradMatrixTotal.setElement((4*i)+2, 3, mGradMatrix.getElement(2, 3));
     // mGradMatrixTotal.setElement((4*i)+3, 3, mGradMatrix.getElement(3, 3));
      
     // mGradMatrixTotal.setElement(4*i,     4, mGradMatrix.getElement(0, 4));
      //mGradMatrixTotal.setElement((4*i)+1, 4, mGradMatrix.getElement(1, 4));
     // mGradMatrixTotal.setElement((4*i)+2, 4, mGradMatrix.getElement(2, 4));
     // mGradMatrixTotal.setElement((4*i)+3, 4, mGradMatrix.getElement(3, 4));
      
     // mGradMatrixTotal.setElement(4*i,     5, mGradMatrix.getElement(0, 5));
     // mGradMatrixTotal.setElement((4*i)+1, 5, mGradMatrix.getElement(1, 5));
     // mGradMatrixTotal.setElement((4*i)+2, 5, mGradMatrix.getElement(2, 5));
     // mGradMatrixTotal.setElement((4*i)+3, 5, mGradMatrix.getElement(3, 5));
      
     // mGradMatrixTotal.setElement(4*i,     6, mGradMatrix.getElement(0, 6));
      //mGradMatrixTotal.setElement((4*i)+1, 6, mGradMatrix.getElement(1, 6));
    //  mGradMatrixTotal.setElement((4*i)+2, 6, mGradMatrix.getElement(2, 6));
      //mGradMatrixTotal.setElement((4*i)+3, 6, mGradMatrix.getElement(3, 6));
      
    //  mGradMatrixTotal.setElement(4*i,     7, mGradMatrix.getElement(0, 7));
     // mGradMatrixTotal.setElement((4*i)+1, 7, mGradMatrix.getElement(1, 7));
     // mGradMatrixTotal.setElement((4*i)+2, 7, mGradMatrix.getElement(2, 7));
     // mGradMatrixTotal.setElement((4*i)+3, 7, mGradMatrix.getElement(3, 7));
   // }
    
   // return mGradMatrixTotal;
    
 // }
  
  
  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { // Verified in 27/06/2018
    
    Representation repr = this.getRepresentation(); 
    
    AnalysisModel am = repr.getAnalysisModel(); 
    
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
    
    mbNcT.transpose();
    
    //---------------------------------------------------------------------------------------------
    
    //IMatrix matrixInterfaceEt1 = this.representationList.get(0).getCm()
      //  .mountCt(am, this.getMaterial(), this.representationList.get(0).getConstitutiveVariables()); 
    
   // matrixInterfaceEt1 = am
   //     .modifyDualInternalVariablesOperator(matrixInterfaceEt1, this.getGeometricProperties());
    
  //  IMatrix matrixInterfaceEt2 = this.representationList.get(1).getCm()
  //      .mountCt(am, this.getMaterial(), this.representationList.get(1).getConstitutiveVariables()); 
    
  //  matrixInterfaceEt2 = am
  //      .modifyDualInternalVariablesOperator(matrixInterfaceEt2, this.getGeometricProperties()); 
    
    
  //---------------------------------------------------------------------------------------------
    
    IMatrix matrixInterfaceEt = repr.getCm()
        .mountCt(am, this.getMaterial(), repr.getConstitutiveVariables()); 
    
    matrixInterfaceEt = am
        .modifyDualInternalVariablesOperator(matrixInterfaceEt, this.getGeometricProperties()); 
    
    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    
    //-----------------------------------------------------------------------------------
    
    IPoint3d collPoint;
    
    double mFunctionValue;
    
    IVector graPhiVector;
    
    //-----------------------------------------------------------------------------------
    
    IMatrix cMatrixTotal = new IMatrix(8,8);

    IMatrix mbNctTotal = new IMatrix(8,12);
    
    IMatrix residualDerivedStressTotal = new IMatrix(12,8);
    
    IMatrix derivedStressTotal = new IMatrix(12,12);
    
    //-----------------------------------------------------------------------------------
    
    for(int i=0; i<4; i++){
      
      collPoint = this.collPointsListNatCoord.get(i);
      
      mFunctionValue = this.mFunctionValues.get(i);
      
      graPhiVector = this.geometricGradient.get(i);
    
    //-----------------------------------------------------------------------------------
        
    IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
    IMatrix mMatrix = this.calcMmatrix(collPoint);
    
    IMatrix mGradMatrix = this.calcMgradMatrix(collPoint);
    
    IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(collPoint);
    
    //-----------------------------------------------------------------------------------
    
    IMatrix aKmatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
    
    IMatrix bKmatrix = (((mbNcT.mul2(matrixEo)).mul2(natCoordGradMatrix)).mul2(mGradMatrix)).scale2(mFunctionValue);
    
    IMatrix cKmatrix = bKmatrix.add2(aKmatrix.scale2(-1.0));
    
    //-----------------------------------------------------------------------------------
    
    for(int j=0; j<8; j++){
      cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
      cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
    }
    
    //-----------------------------------------------------------------------------------
    
    IMatrix residualDerivedStress = (natCoordGradMatrix.mul2(mGradMatrix)).scale2(mFunctionValue);
    
    residualDerivedStress.add((matrixNc.mul2(mMatrix)).scale2(1/this.discontBandwidth));
    
    residualDerivedStress.add((gradPhiMatrix.mul2(mMatrix)).scale2(-1.0));
    
    //------------------------------------------------------------------------------- 
    
    for(int j=0; j<8; j++){
      residualDerivedStressTotal.setElement(3*i, j,     residualDerivedStress.getElement(0, j));
      residualDerivedStressTotal.setElement((3*i)+1, j, residualDerivedStress.getElement(1, j));
      residualDerivedStressTotal.setElement((3*i)+2, j, residualDerivedStress.getElement(2, j));
    }
    
    //------------------------------------------------------------------------------- 

    derivedStressTotal.setElement(3*i, 3*i,     matrixInterfaceEt.getElement(0, 0));
    derivedStressTotal.setElement(3*i, (3*i)+1, matrixInterfaceEt.getElement(0, 1));
    derivedStressTotal.setElement(3*i, (3*i)+2, matrixInterfaceEt.getElement(0, 2));
    derivedStressTotal.setElement((3*i)+1, 3*i,     matrixInterfaceEt.getElement(1, 0));
    derivedStressTotal.setElement((3*i)+1, (3*i)+1, matrixInterfaceEt.getElement(1, 1));
    derivedStressTotal.setElement((3*i)+1, (3*i)+2, matrixInterfaceEt.getElement(1, 2));
    derivedStressTotal.setElement((3*i)+2, 3*i,     matrixInterfaceEt.getElement(2, 0));
    derivedStressTotal.setElement((3*i)+2, (3*i)+1, matrixInterfaceEt.getElement(2, 1));
    derivedStressTotal.setElement((3*i)+2, (3*i)+2, matrixInterfaceEt.getElement(2, 2));
    
    //------------------------------------------------------------------------------- 
    
    mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
    mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
    mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
    mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
    mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
    mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));
    
    }
    
    IMatrix tangOpFinal = new IMatrix(cMatrixTotal);
    
    tangOpFinal.add(((mbNctTotal.mul2(derivedStressTotal)).mul2(residualDerivedStressTotal)).scale2(-1.0));
    
    return tangOpFinal;

  }

  
  public IMatrix calcMmatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
    
    double m1, m2, m3, m4, e, n;
    
    e = pNatCoord.getX();
    n = pNatCoord.getY();
    
    m1 = (0.25)*(1-e)*(1-n);
    m2 = (0.25)*(1+e)*(1-n);
    m3 = (0.25)*(1+e)*(1+n);
    m4 = (0.25)*(1-e)*(1+n);
    
    IMatrix mMatrix = new IMatrix(2,8);
    
    mMatrix.setElement(0, 0, m1);
    mMatrix.setElement(1, 1, m1);
    mMatrix.setElement(0, 2, m2);
    mMatrix.setElement(1, 3, m2);
    mMatrix.setElement(0, 4, m3);
    mMatrix.setElement(1, 5, m3);
    mMatrix.setElement(0, 6, m4);
    mMatrix.setElement(1, 7, m4);
    
    return mMatrix;
    
  }
  
  public IMatrix calcMgradMatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
    
    double dM1dE, dM1dN, dM2dE, dM2dN, 
           dM3dE, dM3dN, dM4dE, dM4dN, e, n;
    
    e = pNatCoord.getX();
    n = pNatCoord.getY();
    
    dM1dE = (0.25)*(-1+n);
    dM1dN = (0.25)*(-1+e);   
    
    dM2dE = (0.25)*(1-n);
    dM2dN = (0.25)*(-1-e);
    
    dM3dE = (0.25)*(1+n);
    dM3dN = (0.25)*(1+e);
  
    dM4dE = (0.25)*(-1-n);
    dM4dN = (0.25)*(1-e);
    
    IMatrix mGradMatrix = new IMatrix(4,8);
    
    mGradMatrix.setElement(0, 0, dM1dE);
    mGradMatrix.setElement(1, 1, dM1dE);
    mGradMatrix.setElement(0, 2, dM2dE);
    mGradMatrix.setElement(1, 3, dM2dE);
    mGradMatrix.setElement(0, 4, dM3dE);
    mGradMatrix.setElement(1, 5, dM3dE);
    mGradMatrix.setElement(0, 6, dM4dE);
    mGradMatrix.setElement(1, 7, dM4dE);
    mGradMatrix.setElement(2, 0, dM1dN);
    mGradMatrix.setElement(3, 1, dM1dN);
    mGradMatrix.setElement(2, 2, dM2dN);
    mGradMatrix.setElement(3, 3, dM2dN);
    mGradMatrix.setElement(2, 4, dM3dN);
    mGradMatrix.setElement(3, 5, dM3dN);
    mGradMatrix.setElement(2, 6, dM4dN);
    mGradMatrix.setElement(3, 7, dM4dN);
    
    return mGradMatrix;
    
  }
  
  public IMatrix calcNatCoordGradMatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
    
    double dM1dE, dM1dN, dM2dE, dM2dN, 
    dM3dE, dM3dN, dM4dE, dM4dN, e, n;
    
    e = pNatCoord.getX();
    n = pNatCoord.getY();
    
    dM1dE = (0.25)*(-1+n);
    dM1dN = (0.25)*(-1+e);
    
    dM2dE = (0.25)*(1-n);
    dM2dN = (0.25)*(-1-e);
    
    dM3dE = (0.25)*(1+n);
    dM3dN = (0.25)*(1+e);
    
    dM4dE = (0.25)*(-1-n);
    dM4dN = (0.25)*(1-e);
    
    IMatrix shapeFunctionMatrix = new IMatrix(2,4);
    
    shapeFunctionMatrix.setElement(0, 0, dM1dE);
    shapeFunctionMatrix.setElement(0, 1, dM2dE);
    shapeFunctionMatrix.setElement(0, 2, dM3dE);
    shapeFunctionMatrix.setElement(0, 3, dM4dE);
    shapeFunctionMatrix.setElement(1, 0, dM1dN);
    shapeFunctionMatrix.setElement(1, 1, dM2dN);
    shapeFunctionMatrix.setElement(1, 2, dM3dN);
    shapeFunctionMatrix.setElement(1, 3, dM4dN);
    
    IMatrix jacobian = shapeFunctionMatrix.mul2(this.matrixNodalCartCoords);
    IMatrix invJacobian = jacobian.inverse();
    
    double dEdX, dEdY, dNdX, dNdY;
    
    dEdX = invJacobian.getElement(0, 0);
    dEdY = invJacobian.getElement(1, 0);
    dNdX = invJacobian.getElement(0, 1);
    dNdY = invJacobian.getElement(1, 1);
    
    IMatrix natCoordGrad = new IMatrix(3,4);
    
    natCoordGrad.setElement(0, 0, dEdX);
    natCoordGrad.setElement(2, 1, (0.5)*dEdX);
    natCoordGrad.setElement(0, 2, dNdX);
    natCoordGrad.setElement(2, 3, (0.5)*dNdX);
    natCoordGrad.setElement(1, 1, dEdY);
    natCoordGrad.setElement(2, 0, (0.5)*dEdY);
    natCoordGrad.setElement(1, 3, dNdY);
    natCoordGrad.setElement(2, 2, (0.5)*dNdY);

    return natCoordGrad;
    
  }
  
  // --------------------------------------------------------------------

  // (* Stresses and Tangent Operator. *)

  @Override
  public IVector mountDualInternalVariableVector(IVector strain) throws Exception { // Verified 28/06/2018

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
      
      //-----------------------------------------------------------------------------------------------------
      
      IVector centroidGradPhiVector = this.geometricGradient.get(4);
      
      IPoint3d centroidCollocPoint = this.collPointsListNatCoord.get(4);
      
      double centroidMfunctionValue = this.mFunctionValues.get(4);
      
      IMatrix mdPhi = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(centroidGradPhiVector); 
   
      IMatrix mMatrix = this.calcMmatrix(centroidCollocPoint); 
      
      IMatrix mGradMatrix = this.calcMgradMatrix(centroidCollocPoint);
      
      IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(centroidCollocPoint);
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix phiStrainAux = mdPhi.mul2(mMatrix);
      
      phiStrainAux.add((natCoordGradMatrix.mul2(mGradMatrix)).scale2(-centroidMfunctionValue));
      
      IVector phiStrain = phiStrainAux.mul(this.displJump);
      
      //-----------------------------------------------------------------------------------------------------
      
      IVector regStrain = new IVector(strain); 
      
      regStrain.add(phiStrain.scale2(-1.0));
   
      IVector stress = matrixEo.mul(regStrain);
      
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);

      return stress;
      
    }

  }
  

  @Override
  public IMatrix mountCt() throws Exception { // Verified in 19/06/2018
    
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
      
      IMatrix mbNctTotal = new IMatrix(8,12);

      IMatrix derivedStressTotal = new IMatrix(12,3);
      
      IMatrix mbNcTmEoTotal = new IMatrix(8,3);
      
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      IMatrix dfduInv = dfdu.inverse();
      
      IPoint3d centroidCollocPoint = this.collPointsListNatCoord.get(4);
      IVector centroidGradPhiVector = this.geometricGradient.get(4);
      double centroidMfunctionValue = this.mFunctionValues.get(4);
      
      IMatrix mMatrix = this.calcMmatrix(centroidCollocPoint);
      IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(centroidCollocPoint);
      IMatrix mGradMatrix = this.calcMgradMatrix(centroidCollocPoint);
      
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(centroidGradPhiVector); 
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
      mbNcT.transpose();
      
      IMatrix mbNcT_mEo = mbNcT.mul2(mEo);
      
      IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables()); 
      mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties()); 
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix dEdU = mDPhi.mul2(mMatrix);
      
      dEdU.add((natCoordGradMatrix.mul2(mGradMatrix)).scale2(-centroidMfunctionValue));

      //-----------------------------------------------------------------------------------------------------
      
      for(int i=0; i<4; i++){
        mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
        mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
        mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
        mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
        mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
        mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));
        
        derivedStressTotal.setElement(3*i, 0, mInterfaceEt.getElement(0, 0));
        derivedStressTotal.setElement(3*i, 1, mInterfaceEt.getElement(0, 1));
        derivedStressTotal.setElement(3*i, 2, mInterfaceEt.getElement(0, 2));
        derivedStressTotal.setElement((3*i)+1, 0, mInterfaceEt.getElement(1, 0));
        derivedStressTotal.setElement((3*i)+1, 1, mInterfaceEt.getElement(1, 1));
        derivedStressTotal.setElement((3*i)+1, 2, mInterfaceEt.getElement(1, 2));
        derivedStressTotal.setElement((3*i)+2, 0, mInterfaceEt.getElement(2, 0));
        derivedStressTotal.setElement((3*i)+2, 1, mInterfaceEt.getElement(2, 1));
        derivedStressTotal.setElement((3*i)+2, 2, mInterfaceEt.getElement(2, 2));
        
        mbNcTmEoTotal.setElement(2*i, 0, mbNcT_mEo.getElement(0, 0));
        mbNcTmEoTotal.setElement(2*i, 1, mbNcT_mEo.getElement(0, 1));
        mbNcTmEoTotal.setElement(2*i, 2, mbNcT_mEo.getElement(0, 2));
        mbNcTmEoTotal.setElement((2*i)+1, 0, mbNcT_mEo.getElement(1, 0));
        mbNcTmEoTotal.setElement((2*i)+1, 1, mbNcT_mEo.getElement(1, 1));
        mbNcTmEoTotal.setElement((2*i)+1, 2, mbNcT_mEo.getElement(1, 2));
      }

      //-----------------------------------------------------------------------------------------------------
      
      IMatrix dFdE = new IMatrix(mbNcTmEoTotal);
      
      dFdE.add((mbNctTotal.mul2(derivedStressTotal)).scale2(-1.0));
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix aux = ((dEdU.mul2(dfduInv)).mul2(dFdE)).scale2(-1.0);
      
      IMatrix mI = new IMatrix(3, 3);
      mI.setIdentity();
      mEo.mul(mI.add2(aux));

    }

    return mEo;

  }
  
public IMatrix getTangOpForInterfaceEquilibriumEqEvaluationNew() throws Exception { // Verified in 27/06/2018
    
    IMatrix tangOpFinalCollocPoint;

    Representation repr = this.getRepresentation();
    
    AnalysisModel am = repr.getAnalysisModel(); 
    
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
    
    mbNcT.transpose(); 
    
    IMatrix matrixInterfaceEt = repr.getCm()
        .mountCt(am, this.getMaterial(), repr.getConstitutiveVariables()); 
    
    matrixInterfaceEt = am
        .modifyDualInternalVariablesOperator(matrixInterfaceEt, this.getGeometricProperties()); 
    
    IVector graPhiVector;
    IPoint3d collPoint;
    IMatrix gradPhiMatrix;
    
    graPhiVector = this.geometricGradient.get(4);
    collPoint = this.collPointsListNatCoord.get(4);

    gradPhiMatrix = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
    //------------------------------------------------------------------------------- // Ok
    
    IMatrix mMatrix = this.calcMmatrix(collPoint);
    
    IMatrix matrixAux1 = gradPhiMatrix.mul2(mMatrix);
    
    matrixAux1.scale(-1.0);
    
    //------------------------------------------------------------------------------- // Ok
    
    IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(collPoint);
    
    IMatrix mGradMatrix = this.calcMgradMatrix(collPoint);
    
    IMatrix matrixAux2 = natCoordGradMatrix.mul2(mGradMatrix); // Ok
    
    matrixAux2.scale(this.mFunctionValues.get(4)/2); // Ok
    
    //------------------------------------------------------------------------------- // Ok

    IMatrix matrixAux3 = matrixNc.mul2(mMatrix);
    
    matrixAux3.scale2(1.0 / this.discontBandwidth);
    
    //------------------------------------------------------------------------------- // Ok
    
    IMatrix matrixAux4 = new IMatrix(matrixAux1);
    
    matrixAux4.add(matrixAux2);
    
    matrixAux4.add(matrixAux3);
    
    //------------------------------------------------------------------------------- // Ok

    IMatrix matrixAux5 = matrixInterfaceEt.mul2(matrixAux4);

    matrixAux5.scale(-1.0);
    
    //------------------------------------------------------------------------------- // Ok
   
    IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
    
    matrixAux5.add(matrixEo.mul2(matrixAux1));
    
    matrixAux5.add(matrixEo.mul2(matrixAux2));
    
    tangOpFinalCollocPoint = mbNcT.mul2(matrixAux5);
 

    return tangOpFinalCollocPoint;

  }
  
  public IMatrix fillsDfDeMatrix(IMatrix m){
    
    IMatrix DfDe = new IMatrix(8,3);
    
    for(int i=0; i<4; i++){
      DfDe.setElement(2*i,   0, m.getElement(0, 0));
      DfDe.setElement(2*i,   1, m.getElement(0, 1));
      DfDe.setElement(2*i,   2, m.getElement(0, 2));
      DfDe.setElement((2*i)+1, 0, m.getElement(1, 0));
      DfDe.setElement((2*i)+1, 1, m.getElement(1, 1));
      DfDe.setElement((2*i)+1, 2, m.getElement(1, 2));
    }
    
    return DfDe;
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
