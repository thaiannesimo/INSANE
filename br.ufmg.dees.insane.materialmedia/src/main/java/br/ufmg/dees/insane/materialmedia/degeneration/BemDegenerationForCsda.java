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

  private boolean limitNormal = false;
  
  private IVector displJump = new IVector(2);
  
  private boolean discontActive = false;
  
  private IVector geometricGradient = new IVector(2);
  
  private IVector discontNormal = new IVector(2);
  
  private double discontBandwidth;

  // --------------------------------------------------------------------
  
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
  
  /** Set the geometric gradient vector.
   *  @param dphi An IVector. */
  public void setGeometricGradientVector(IVector dphi) {
    geometricGradient.setSize(dphi.getSize());
    geometricGradient.set(dphi);
  }

  /** Get the geometric gradient vector.
   *  @return geometricGradient An IVector. */
  public IVector getGeometricGradientVector() {
    return geometricGradient;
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
    //this.setDiscontActiveStatus(true);
    //this.setDisplacementJumpVector(uJump);
    //this.setGeometricGradientVector(dPhi);
    //this.setDiscontinuityBandwidth(k);
    //this.setDiscontinuityNormalVector(normal);
    //((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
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
    //this.setGeometricGradientVector(dPhi);
    //this.setDiscontinuityBandwidth(k);
    //this.setDisplacementJumpVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    //this.setDiscontinuityNormalVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    //((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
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
    //this.setGeometricGradientVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    //this.setDiscontinuityBandwidth(k);
    //this.setDisplacementJumpVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    //this.setDiscontinuityNormalVector(new IVector(
    //    this.getRepresentation().getAnalysisModel().getDominion()));
    //((DamageLawExponentialForCsda) this.getMaterial().getDamageLaw()).setL(k);
    super.init();
  }

  // --------------------------------------------------------------------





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
      
      //updateBandwidthFromInelasticLaw();
      //this.updateDiplacementJump(strain);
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

    if (discontActive) {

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


  // --------------------------------------------------------------------


}
