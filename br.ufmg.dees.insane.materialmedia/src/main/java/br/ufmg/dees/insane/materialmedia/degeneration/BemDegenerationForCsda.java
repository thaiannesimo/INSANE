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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a BemNode Degeneration for Continuum Strong Discontinuity Approach.
 * 
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BemDegenerationForCsda extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;

  private boolean limitNormal = false;
  
  private boolean discontActive = false;
  
  private IVector displJump = new IVector(4);
  
  private IVector discontNormal = new IVector(2); 
  
  private IVector geometricGradientVector;
  
  private double discontBandwidth;
  
  private IMatrix mMatrix;
  
  private IMatrix mGradMatrix;
  
  private IMatrix MgradMatrix;
  
  private IMatrix jMatrix;
  
  private IMatrix dFdU;
  
  private double mFunction;
  
  private IMatrix mInterfaceEt;
  
  private IMatrix mInterfaceEt1;
  
  private IMatrix mInterfaceEt2;
  
  private boolean isNewNode = false;
  
  int incidenceNumber;
  
  private ArrayList<IMatrix> mInterfaceEtList = new ArrayList<IMatrix>();
  // --------------------------------------------------------------------
  
  public void setIncidenceNumber(int incidenceNumber) {
    this.incidenceNumber = incidenceNumber;
  }

  public int getIncidenceNumber() {
    return this.incidenceNumber;
  }
  
  public void setMinterfaceEtList(ArrayList<IMatrix> mInterfaceEtList) {
    this.mInterfaceEtList = mInterfaceEtList;
  }

  public ArrayList<IMatrix> getMinterfaceEtList() {
    return this.mInterfaceEtList;
  }
  
  // --------------------------------------------------------------------
  
  public void setIsNewNode(boolean isNewNode) {
    this.isNewNode = isNewNode;
  }
  
  public boolean getIsNewNode() {
    return this.isNewNode;
  }

  public void setMinterfaceEtmatrix(IMatrix mInterfaceEt) {
    this.mInterfaceEt = mInterfaceEt;
  }
  
  public IMatrix getMinterfaceEtmatrix() {
    return this.mInterfaceEt;
  }
  
  public void setMinterfaceEt1matrix(IMatrix mInterfaceEt1) {
    this.mInterfaceEt1 = mInterfaceEt1;
  }
  
  public IMatrix getMinterfaceEt1matrix() {
    return this.mInterfaceEt1;
  }
  
  public void setMinterfaceEt2matrix(IMatrix mInterfaceEt2) {
    this.mInterfaceEt2 = mInterfaceEt2;
  }
  
  public IMatrix getMinterfaceEt2matrix() {
    return this.mInterfaceEt2;
  }
  
  public void setGeometricGradientVector(IVector geometricGradientVector) {
    this.geometricGradientVector = geometricGradientVector;
  }
  
  public IVector getGeometricGradientVector() {
    return this.geometricGradientVector;
  }
  
  //--------------------------------------------------------------------------------------------
  
  public void setMmatrix(IMatrix mMatrix) {
    this.mMatrix = mMatrix;
  }
  
  public IMatrix getMmatrix() {
    return this.mMatrix;
  }
  
  public void setMgradMatrix(IMatrix mGradMatrix) {
    this.mGradMatrix = mGradMatrix;
  }
  
  public IMatrix getMgradMatrix() {
    return this.mGradMatrix;
  }
  
  public void setJmatrix(IMatrix jMatrix) {
    this.jMatrix = jMatrix;
  }
  
  public IMatrix getJmatrix() {
    return this.jMatrix;
  }
  //--------------------------------------------------------------------------------------------
  
  public void setDfDuMatrix(IMatrix dFdU) {
    this.dFdU = dFdU;
  }
  
  public IMatrix getDfDuMatrix() {
    return this.dFdU;
  }
  

  


  public void setMfunction(double mFunction) {
    this.mFunction = mFunction;
  }
  
  public double getMfunction() {
    return this.mFunction;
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
    ((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  // --------------------------------------------------------------------

  // (* Stresses and Tangent Operator. *)

 // @Override
  public IVector mountDualInternalVariableVector(IVector strain) throws Exception { //Original - 2 Points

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
      
      IVector displJumpAux = new IVector(2);
      
      if(incidenceNumber == 0){
        
        displJumpAux.setElement(0, displJump.getElement(0));
        displJumpAux.setElement(1, displJump.getElement(1));
        
      } else if (incidenceNumber == 1) {
        
        displJumpAux.setElement(0, displJump.getElement(2));
        displJumpAux.setElement(1, displJump.getElement(3));
        
      }
      
      //updateBandwidthFromInelasticLaw();
      //this.updateDiplacementJump(strain);
      

      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
      IVector regStrain = new IVector(strain);
      IMatrix mdPhi = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
      regStrain.add((mdPhi.mul(displJumpAux)).scale2(-1.0));
      IVector stress = matrixEo.mul(regStrain);
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);
      
      //------------------------------------------------------------------------------------------------ Original - 2 Points
//      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
//      IVector regStrain = new IVector(strain);
//      IMatrix mdPhi = ((BemAnalysisModel) am)
//          .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
//      IMatrix aux1 = mdPhi.mul2(mMatrix);
//      IMatrix aux2 = jMatrix.scale2(mFunction);
//      aux2.scale(-1.0);
//      IMatrix aux3 = aux1.add2(aux2);
//      IVector aux4 = aux3.mul(displJump);
//      aux4.scale(-1.0);
//      IVector totalStrain = regStrain.add2(aux4);
//      //-----------------------------------------------------------
///*      IMatrix matrixNc = ((BemAnalysisModel) am)
//          .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//      
//      IMatrix aux5 = matrixNc.mul2(mMatrix);
//      IMatrix aux6 = aux5.scale2(1/discontBandwidth);
//      IVector aux7 =  aux6.mul(displJump);
//      totalStrain.add(aux7);*/
//      //-----------------------------------------------------------
//      IVector stress = matrixEo.mul(totalStrain);
//      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
//      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
//      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);
      //------------------------------------------------------------------------------------------------  Original - 2 Points
      
      
      
      //------------------------------------------------------------------------------------------------  4 Points
/*      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs()); 
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix mdPhi = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector); 
      
      //-----------------------------------------------------------------------------------------------------
      
      IMatrix phiStrainAux = mdPhi.mul2(mMatrix);
      
      phiStrainAux.add((jMatrix.mul2(mGradMatrix)).scale2(-mFunction));
      
      IVector phiStrain = phiStrainAux.mul(displJump);
      
      //-----------------------------------------------------------------------------------------------------
      
      IVector regStrain = new IVector(strain); 
      
      regStrain.add(phiStrain.scale2(-1.0));
   
      IVector stress = matrixEo.mul(regStrain);
      
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);*/
      //------------------------------------------------------------------------------------------------  4 Points
      
      
    
      return stress;


      
    }

  }
  

  //@Override
  //public IMatrix mountCt() throws Exception {
    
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
    
    //Representation repr = this.getRepresentation();
    //AnalysisModel am = repr.getAnalysisModel();

    //IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());

    //if (this.getDiscontActiveStatus()) {
      
      //IMatrix matrixNc = ((BemAnalysisModel) am)
      //    .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
      
      //IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
      //mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());
      //mInterfaceEt.scale(-1.0);
      
      //IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
      //IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
      //mbNcT.transpose();
      
      //-------------------------------------------------------------------------------------------------------------------
      //IMatrix aux1 = ((mEo.mul2(mDPhi)).mul2(mMatrix)).scale2(-1.0);
      //aux1.add2(((mEo.mul2(jMatrix)).mul2(MgradMatrix)).scale2(mFunction));
      
      //IMatrix aux2 = (mDPhi.mul2(mMatrix)).scale2(-1.0);
      //aux2.add((jMatrix.mul2(MgradMatrix)).scale2(mFunction));
      //aux2.add((matrixNc.mul2(mMatrix)).scale2(1/discontBandwidth));

      //IMatrix aux3 = mInterfaceEt.mul2(aux2);
      
      //IMatrix aux4 = aux1.add2(aux3); 
      //-------------------------------------------------------------------------------------------------------------------
      
      //IMatrix dfdu = mbNcT.mul2(aux4);
      
      //IMatrix dfduT = dfdu.transpose3();
      
      //IMatrix AuxInv1 = dfdu.mul2(dfduT);
      
      //IMatrix AuxInv2 = AuxInv1.inverse();
      
      //IMatrix invDfDu = dfduT.mul2(AuxInv2);

      //-------------------------------------------------------------------------------------------------------------------
      //IMatrix dedu = mDPhi.mul2(mMatrix);
      //dedu.add((jMatrix.mul2(MgradMatrix)).scale2(-mFunction));
      //-------------------------------------------------------------------------------------------------------------------
      
      //-------------------------------------------------------------------------------------------------------------------

      //IMatrix dfde = mbNcT.mul2(mEo);
      //dfde.add2(mbNcT).mul2(mInterfaceEt);
      //-------------------------------------------------------------------------------------------------------------------
      
      //IMatrix mI = new IMatrix(mEo.getNumRow(), mEo.getNumCol());
      //mI.setIdentity();
      //mEo.mul(mI.add2(dedu.mul2(invDfDu).mul2(dfde).scale2(-1.0)));

    //}

    //return mEo;

  //}
  
 public IMatrix mountCt() throws Exception { //Original - 2 Points
    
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
      
      IMatrix dfdu = this.dFdU;
      IMatrix invDfDu = dfdu.inverse();
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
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
      
        //------------------------------------------------------------------------------------------------ Original - Tiago
/*        IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
        IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
        mbNcT.transpose();
        
        //IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
        //mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());

        IMatrix dEdU = mDPhi.mul2(mMatrix);
        dEdU.add(jMatrix.scale2(-mFunction));
        
        IMatrix dFdEaux1 = mEo.add2(mInterfaceEt1.scale2(-1.0));
        IMatrix dFdE1 = mbNcT.mul2(dFdEaux1);
        
        IMatrix dFdEaux2 = mEo.add2(mInterfaceEt2.scale2(-1.0));
        IMatrix dFdE2 = mbNcT.mul2(dFdEaux2);

        IMatrix dFdEtotal = new IMatrix(4,3);
        dFdEtotal.setElement(0, 0, dFdE1.getElement(0, 0));
        dFdEtotal.setElement(0, 1, dFdE1.getElement(0, 1));
        dFdEtotal.setElement(0, 2, dFdE1.getElement(0, 2));
        dFdEtotal.setElement(1, 0, dFdE1.getElement(1, 0));
        dFdEtotal.setElement(1, 1, dFdE1.getElement(1, 1));
        dFdEtotal.setElement(1, 2, dFdE1.getElement(1, 2));
        
        dFdEtotal.setElement(2, 0, dFdE2.getElement(0, 0));
        dFdEtotal.setElement(2, 1, dFdE2.getElement(0, 1));
        dFdEtotal.setElement(2, 2, dFdE2.getElement(0, 2));
        dFdEtotal.setElement(3, 0, dFdE2.getElement(1, 0));
        dFdEtotal.setElement(3, 1, dFdE2.getElement(1, 1));
        dFdEtotal.setElement(3, 2, dFdE2.getElement(1, 2));

        IMatrix aux = (dEdU.mul2(dFdU.inverse()));
        aux.mul(dFdEtotal);
        aux.scale(-1.0);
        IMatrix mI = new IMatrix(aux.getNumRow(), aux.getNumCol());
        mI.setIdentity();
        mEo.mul(mI.add2(aux));*/
        //------------------------------------------------------------------------------------------------ Original - Tiago
        
/*        IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
        IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
        mbNcT.transpose();
        
        //IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
        //mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());

        IMatrix dEdU = mDPhi.mul2(mMatrix);
        dEdU.add(jMatrix.scale2(-mFunction));
        
        IMatrix dFdEaux1 = mEo.add2(mInterfaceEt1.scale2(-1.0));
        IMatrix dFdE1 = mbNcT.mul2(dFdEaux1);
        
        IMatrix dFdEaux2 = mEo.add2(mInterfaceEt2.scale2(-1.0));
        IMatrix dFdE2 = mbNcT.mul2(dFdEaux2);

        IMatrix dFdEtotal = new IMatrix(4,3);
        dFdEtotal.setElement(0, 0, dFdE1.getElement(0, 0));
        dFdEtotal.setElement(0, 1, dFdE1.getElement(0, 1));
        dFdEtotal.setElement(0, 2, dFdE1.getElement(0, 2));
        dFdEtotal.setElement(1, 0, dFdE1.getElement(1, 0));
        dFdEtotal.setElement(1, 1, dFdE1.getElement(1, 1));
        dFdEtotal.setElement(1, 2, dFdE1.getElement(1, 2));
        
        dFdEtotal.setElement(2, 0, dFdE2.getElement(0, 0));
        dFdEtotal.setElement(2, 1, dFdE2.getElement(0, 1));
        dFdEtotal.setElement(2, 2, dFdE2.getElement(0, 2));
        dFdEtotal.setElement(3, 0, dFdE2.getElement(1, 0));
        dFdEtotal.setElement(3, 1, dFdE2.getElement(1, 1));
        dFdEtotal.setElement(3, 2, dFdE2.getElement(1, 2));

        IMatrix aux = (dEdU.mul2(dFdU.inverse()));
        aux.mul(dFdEtotal);
        aux.scale(-1.0);
        IMatrix mI = new IMatrix(aux.getNumRow(), aux.getNumCol());
        mI.setIdentity();
        mEo.mul(mI.add2(aux));

        //IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
        IMatrix invDfDu = this.dFdU.inverse();
        IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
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
        mEo.mul(mI.add2(mAux4));*/
        
        
        //-------------------------------------------------------------------------------------------------------------------- Original - 2 Points
        
//        IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
//        
//        IMatrix aux1 = mDPhi.mul2(mMatrix);
//        aux1.scale(-1.0);
//        IMatrix aux2 = jMatrix.scale2(mFunction);
//        IMatrix aux3 = aux1.add2(aux2);
//        
//        IMatrix aux5 = new IMatrix(aux3);
//        
//        IMatrix aux4 = mEo.mul2(aux3);
//        
//        IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//        mbNcT.transpose();
//        
//        IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
//        mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());
//        
//        IMatrix matrixNc = ((BemAnalysisModel) am)
//            .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//        IMatrix aux6 = matrixNc.mul2(mMatrix);
//        aux6.scale(1/discontBandwidth);
//        
//        IMatrix aux7 = aux5.add2(aux6);
//        IMatrix aux8 = mInterfaceEt.mul2(aux7);
//        aux8.scale(-1.0);
//        
//        IMatrix aux9 = aux4.add2(aux8);
//        IMatrix dfdu = mbNcT.mul2(aux9);
//        
//        IMatrix dfduT = dfdu.transpose3();
//        IMatrix aux10 = dfdu.mul2(dfduT);
//        IMatrix aux11 = aux10.inverse();
//        IMatrix dfduInv = dfduT.mul2(aux11);
//        
//        //------------------------------------------------------------------------------------------------------------------------------
//        
//        IMatrix dFdEaux1 = mInterfaceEt.scale2(-1.0);
//        IMatrix dFdEaux2 = mEo.add2(dFdEaux1);
//        IMatrix dFdE = mbNcT.mul2(dFdEaux2);
//
//        //------------------------------------------------------------------------------------------------------------------------------
//        
//        IMatrix dEdU = mDPhi.mul2(mMatrix);
//        IMatrix dEdUAux = jMatrix.scale2(mFunction);
//        dEdUAux.scale(-1.0);
//        dEdU.add(dEdUAux);
//        
//        IMatrix aux = (dEdU.mul2(dfduInv));
//        aux.mul(dFdE);
//        aux.scale(-1.0);
//        IMatrix mI = new IMatrix(aux.getNumRow(), aux.getNumCol());
//        mI.setIdentity();
//        mEo.mul(mI.add2(aux));
//        
        //-------------------------------------------------------------------------------------------------------------------- Original - 2 Points
        
        //-------------------------------------------------------------------------------------------------------------------- Original - 4 Points
        /*IMatrix mbNctTotal = new IMatrix(8,12);

        IMatrix derivedStressTotal = new IMatrix(12,3);
        
        IMatrix mbNcTmEoTotal = new IMatrix(8,3);
        
        IMatrix dfduInv = dFdU.inverse(); // Ok
        
        IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector); 
        IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
        mbNcT.transpose();
        
        IMatrix mbNcT_mEo = mbNcT.mul2(mEo);
        
        //IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables()); 
        //mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties()); 
        
        //-----------------------------------------------------------------------------------------------------
        
        IMatrix dEdU = mDPhi.mul2(mMatrix);
        
        dEdU.add((jMatrix.mul2(mGradMatrix)).scale2(-mFunction));

        //-----------------------------------------------------------------------------------------------------
        
        for(int i=0; i<4; i++){
          IMatrix mInterfaceEt = mInterfaceEtList.get(i);
          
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
        mEo.mul(mI.add2(aux));*/
        
        //-------------------------------------------------------------------------------------------------------------------- Original - 4 Points
        
/*        IMatrix mInterfaceEt = repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
        mInterfaceEt = am.modifyDualInternalVariablesOperator(mInterfaceEt, this.getGeometricProperties());
        mEo = mInterfaceEt;*/
        

    }

    return mEo;

  }
  
  
  // --------------------------------------------------------------------------------------------- 1 Collocation Point
  
  
  // (* Stresses and Tangent Operator. *)

  //@Override
/*  public IVector mountDualInternalVariableVector(IVector strain) throws Exception {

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
      
      //updateBandwidthFromInelasticLaw();
      //this.updateDiplacementJump(strain);
      IMatrix matrixEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());
      IVector regStrain = new IVector(strain);
      IMatrix mdPhi = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
      regStrain.add((mdPhi.mul(displJump)).scale2(-1.0));
      IVector stress = matrixEo.mul(regStrain);
      stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, strain);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, stress);

      return stress;
      
    }

  }*/
  
  
  
  
  //@Override
/*  public IMatrix mountCt() throws Exception {
    
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mEo = am.getDualInternalVariablesOperator(this.getMaterial().getPs());

    if (this.getDiscontActiveStatus()) {

      //IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      IMatrix dfdu = this.dFdU;
      IMatrix invDfDu = dfdu.inverse();
      IMatrix mDPhi = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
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

  }*/
  
  // --------------------------------------------------------------------------------------------- 1 Collocation Point
 

}
