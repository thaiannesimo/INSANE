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
  
  private IVector displJump = new IVector(8); 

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
  
  private boolean discontActive = false;
  
  IMatrix dFdU;
  
  IMatrix mMatrixCentroid;
  
  IMatrix mGradMatrixCentroid;
  
  IMatrix natCoordGradMatrixCentroid;
  
  IVector gradPhiVectorCentroid;
  
  double mFunctionCentroid;
  
  private IVector discontNormal = new IVector(2);

  // --------------------------------------------------------------------
  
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
  
  public void setMfunctionCentroid(double mFunctionCentroid) {
    this.mFunctionCentroid = mFunctionCentroid;
  }

  public double getMfunctionCentroid() {
    return mFunctionCentroid;
  }
  
  public void setGradPhiVectorCentroid(IVector gradPhiVectorCentroid) {
    this.gradPhiVectorCentroid = gradPhiVectorCentroid;
  }

  public IVector getGradPhiVectorCentroid() {
    return gradPhiVectorCentroid;
  }
  
  public void setMmatrixCentroid(IMatrix mMatrixCentroid) {
    this.mMatrixCentroid = mMatrixCentroid;
  }

  public IMatrix getMmatrixCentroid() {
    return mMatrixCentroid;
  }
  
  public void setMgradMatrixCentroid(IMatrix mGradMatrixCentroid) {
    this.mGradMatrixCentroid = mGradMatrixCentroid;
  }

  public IMatrix getMgradMatrixCentroid() {
    return mGradMatrixCentroid;
  }
  
  public void setNatCoordGradMatrixCentroid(IMatrix natCoordGradMatrixCentroid) {
    this.natCoordGradMatrixCentroid = natCoordGradMatrixCentroid;
  }

  public IMatrix getNatCoordGradMatrixCentroid() {
    return natCoordGradMatrixCentroid;
  }
  
  /**
   * Set the dFdU matrix.
   * @param dFdU A matrix.
   */
  public void setDfDu(IMatrix dFdU) {
    this.dFdU = dFdU;
  }

  /**
   * Get the dFdU matrix.
   * @return dFdU A matrix.
   */
  public IMatrix getDfDu() {
    return dFdU;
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

      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs()); 
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix mdPhi = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(gradPhiVectorCentroid); 
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix phiStrainAux = mdPhi.mul2(mMatrixCentroid);
      
      phiStrainAux.add((natCoordGradMatrixCentroid.mul2(mGradMatrixCentroid)).scale2(-mFunctionCentroid));
      
      IVector phiStrain = phiStrainAux.mul(displJump);
      
      //-----------------------------------------------------------------------------------------------------
      
      IVector regStrain = new IVector(strain); 
      
      regStrain.add(phiStrain.scale2(-1.0));
   
      IVector stress = matrixEo.mul(regStrain);
      
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);
      
      this.representationList.get(0).getConstitutiveVariables().put(Degeneration.IVAR, strain); //
      this.representationList.get(0).getConstitutiveVariables().put(Degeneration.DIVAR, stress); //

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

    if (this.discontActive) {
      
      IMatrix mbNctTotal = new IMatrix(8,12);

      IMatrix derivedStressTotal = new IMatrix(12,3);
      
      IMatrix mbNcTmEoTotal = new IMatrix(8,3);
      
      IMatrix dfdu = this.dFdU;
      IMatrix dfduInv = dfdu.inverse();
      
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(this.gradPhiVectorCentroid); 
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
      mbNcT.transpose();
      
      IMatrix mbNcT_mEo = mbNcT.mul2(mEo);
      
      IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables()); 
      mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties()); 
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix dEdU = mDPhi.mul2(this.mMatrixCentroid);
      
      dEdU.add((this.natCoordGradMatrixCentroid.mul2(this.mGradMatrixCentroid)).scale2(-this.mFunctionCentroid));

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

}
