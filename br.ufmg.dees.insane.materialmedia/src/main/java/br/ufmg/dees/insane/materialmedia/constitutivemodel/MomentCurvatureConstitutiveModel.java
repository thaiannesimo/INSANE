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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactAnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MomentCurvatureMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureAxialLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class representing constitutiveModel for moment cuvature models.
 * 
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureConstitutiveModel extends ConstitutiveModel {

  private static final String CURVATURES = "CURVATURES";
  private static final String TANGENT_MODULUS = "TANGENT_MODULUS";
  private static final String SECANT_MODULUS = "SECANT_MODULUS";

  public static final String KAPPA = "KAPPA";
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";

  /**
   * The constructor of this class..
   */
  public MomentCurvatureConstitutiveModel() {

  }

  @Override
  public String getLabel() {
    return MomentCurvatureConstitutiveModel.class.getSimpleName();
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    cv.put(MomentCurvatureConstitutiveModel.CURVATURES, e);

    IVector expanded = am.expandVector(e);

    // The xi(2x2) option was added by João Felipe in 07/05/2017, in order to account for
    // physically-geometrically nonlinear analysis of plane frames. A more robust solution
    // would be checking the generalized stress-strain laws that each element possess.
    
    IMatrix xi;
    
    if (expanded.getSize() == 2) {
      xi = new IMatrix(2, 2);
      xi.setElement(0, 0, expanded.getElement(0));
      xi.setElement(1, 1, expanded.getElement(1));
    } else {
      xi = new IMatrix(6, 6);
      xi.setElement(0, 0, expanded.getElement(0));
      xi.setElement(1, 1, expanded.getElement(1));
      xi.setElement(2, 2, expanded.getElement(2));
      xi.setElement(3, 3, expanded.getElement(3));
      xi.setElement(4, 4, expanded.getElement(4));
      xi.setElement(5, 5, expanded.getElement(5));
    }
    
    IMatrix matSecant = mat.getPs(xi);
    IMatrix matTangent = mat.getPt(xi);

    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, matSecant);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, matTangent);

    // computeHistoricalVariable(expanded, mat, cv, previous);
    // unLoadLaw(expanded, am, mat, cv, previous);

    IVector moment = am.getDualInternalVariablesOperator(matSecant).mul(e);

    return moment;
  }

  /**
   * @param e internal variable
   * @param mat material
   * @param cv current map
   * @param previous previous map
   */
  protected void computeHistoricalVariable(IVector e, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double prevMaxCurvatureEA = mkp.getElement(0, 0);
    double curCurvatureEA = e.getElement(0);
    if (curCurvatureEA >= 0) {
      if (prevMaxCurvatureEA <= curCurvatureEA) {
        mkc.setElement(0, 0, curCurvatureEA);
      } else {
        mkp.setElement(0, 0, prevMaxCurvatureEA);
      }
    } else {
      if (prevMaxCurvatureEA >= curCurvatureEA) {
        mkc.setElement(0, 0, curCurvatureEA);
      } else {
        mkp.setElement(0, 0, prevMaxCurvatureEA);
      }
    }

    double prevMaxCurvatureGAy = Math.abs(mkp.getElement(1, 1));
    double curCurvatureGAy = Math.abs(e.getElement(1));
    if (prevMaxCurvatureGAy <= curCurvatureGAy) {
      mkc.setElement(1, 1, curCurvatureGAy);
    } else {
      mkp.setElement(1, 1, prevMaxCurvatureGAy);
    }

    double prevMaxCurvatureGAz = Math.abs(mkp.getElement(2, 2));
    double curCurvatureGAz = Math.abs(e.getElement(2));
    if (prevMaxCurvatureGAz <= curCurvatureGAz) {
      mkc.setElement(2, 2, curCurvatureGAz);
    } else {
      mkp.setElement(2, 2, prevMaxCurvatureGAz);
    }

    double prevMaxCurvatureGJ = Math.abs(mkp.getElement(3, 3));
    double curCurvatureGJ = Math.abs(e.getElement(3));
    if (prevMaxCurvatureGJ <= curCurvatureGJ) {
      mkc.setElement(3, 3, curCurvatureGJ);
    } else {
      mkp.setElement(3, 3, prevMaxCurvatureGJ);
    }

    double prevMaxCurvatureEIy = Math.abs(mkp.getElement(4, 4));
    double curCurvatureEIy = Math.abs(e.getElement(4));
    if (prevMaxCurvatureEIy <= curCurvatureEIy) {
      mkc.setElement(4, 4, curCurvatureEIy);
    } else {
      mkp.setElement(4, 4, prevMaxCurvatureEIy);
    }

    double prevMaxCurvatureEIz = Math.abs(mkp.getElement(5, 5));
    double curCurvatureEIz = Math.abs(e.getElement(5));
    if (prevMaxCurvatureEIz <= curCurvatureEIz) {
      mkc.setElement(5, 5, curCurvatureEIz);
    } else {
      mkp.setElement(5, 5, prevMaxCurvatureEIz);
    }
  }

  @Override
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return am.getDualInternalVariablesOperator(mat.getPs());
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return am.getDualInternalVariablesOperator((IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS));

  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return am.getDualInternalVariablesOperator((IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS));
  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    this.unLoadLawEA(e.getElement(0), am, mat, cv, previous);
    this.unLoadLawGAy(e.getElement(1), am, mat, cv, previous);
    this.unLoadLawGAz(e.getElement(2), am, mat, cv, previous);
    this.unLoadLawGJ(e.getElement(3), am, mat, cv, previous);
    this.unLoadLawEIy(e.getElement(4), am, mat, cv, previous);
    this.unLoadLawEIz(e.getElement(5), am, mat, cv, previous);
  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLawEA(double e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix cs = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS);
    IMatrix ct = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS);
    IMatrix f = ((IMatrix) previous.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double curCurvature = Math.abs(e);
    double curSecantModulus = cs.getElement(0, 0);
    double curTangentModulus = ct.getElement(0, 0);
    double prevSecantModulus = cs.getElement(0, 0);

    double k0 = 0.0;
    if (e > 0.0) {
      k0 = Math.abs(((MomentCurvatureAxialLaw) ((MomentCurvatureMaterial) mat).getLawEA()).getKappa0t());
    }

    double kcur = Math.abs(mkc.getElement(0, 0));
    double kprev = Math.abs(mkp.getElement(0, 0));

    double fcurvature = curCurvature - kcur;
    double kp = kcur - kprev;
    double fp = fcurvature - f.getElement(0, 0);

    if (fcurvature <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEA().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEA().getTangentModulus(e);
    } else if (fcurvature == 0.0 && kp >= 0.0 && fp == 0.0 || fcurvature == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEA().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEA().getTangentModulus(e);
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else {
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEA().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEA().getTangentModulus(e);
    }

    f.setElement(0, 0, fcurvature);
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, f);

    cs.setElement(0, 0, curSecantModulus);
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cs);

    ct.setElement(0, 0, curTangentModulus);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, ct);

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLawGAy(double e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix cs = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS);
    IMatrix ct = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS);
    IMatrix f = ((IMatrix) previous.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double curCurvature = Math.abs(e);
    double curSecantModulus = cs.getElement(1, 1);
    double curTangentModulus = ct.getElement(1, 1);
    double prevSecantModulus = cs.getElement(1, 1);

    double k0 = Math.abs(((MomentCurvatureMaterial) mat).getLawGAy().getKappa0());
    double kcur = Math.abs(mkc.getElement(1, 1));
    double kprev = Math.abs(mkp.getElement(1, 1));

    double fcurvature = curCurvature - kcur;
    double kp = kcur - kprev;
    double fp = fcurvature - f.getElement(1, 1);

    if (fcurvature <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGAy().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGAy().getTangentModulus(e);
    } else if (fcurvature == 0.0 && kp >= 0.0 && fp == 0.0 || fcurvature == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGAy().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGAy().getTangentModulus(e);
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else {
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGAy().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGAy().getTangentModulus(e);
    }

    f.setElement(1, 1, fcurvature);
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, f);

    cs.setElement(1, 1, curSecantModulus);
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cs);

    ct.setElement(1, 1, curTangentModulus);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, ct);

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLawGAz(double e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix cs = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS);
    IMatrix ct = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS);
    IMatrix f = ((IMatrix) previous.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double curCurvature = Math.abs(e);
    double curSecantModulus = cs.getElement(2, 2);
    double curTangentModulus = ct.getElement(2, 2);
    double prevSecantModulus = cs.getElement(2, 2);

    double k0 = Math.abs(((MomentCurvatureMaterial) mat).getLawGAz().getKappa0());
    double kcur = Math.abs(mkc.getElement(2, 2));
    double kprev = Math.abs(mkp.getElement(2, 2));

    double fcurvature = curCurvature - kcur;
    double kp = kcur - kprev;
    double fp = fcurvature - f.getElement(2, 2);

    if (fcurvature <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGAz().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGAz().getTangentModulus(e);
    } else if (fcurvature == 0.0 && kp >= 0.0 && fp == 0.0 || fcurvature == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGAz().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGAz().getTangentModulus(e);
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else {
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGAz().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGAz().getTangentModulus(e);
    }

    f.setElement(2, 2, fcurvature);
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, f);

    cs.setElement(2, 2, curSecantModulus);
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cs);

    ct.setElement(2, 2, curTangentModulus);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, ct);

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLawGJ(double e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix cs = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS);
    IMatrix ct = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS);
    IMatrix f = ((IMatrix) previous.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double curCurvature = Math.abs(e);
    double curSecantModulus = cs.getElement(3, 3);
    double curTangentModulus = ct.getElement(3, 3);
    double prevSecantModulus = cs.getElement(3, 3);

    double k0 = Math.abs(((MomentCurvatureMaterial) mat).getLawGJ().getKappa0());
    double kcur = Math.abs(mkc.getElement(3, 3));
    double kprev = Math.abs(mkp.getElement(3, 3));

    double fcurvature = curCurvature - kcur;
    double kp = kcur - kprev;
    double fp = fcurvature - f.getElement(3, 3);

    if (fcurvature <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGJ().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGJ().getTangentModulus(e);
    } else if (fcurvature == 0.0 && kp >= 0.0 && fp == 0.0 || fcurvature == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGJ().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGJ().getTangentModulus(e);
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else {
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawGJ().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawGJ().getTangentModulus(e);
    }

    f.setElement(3, 3, fcurvature);
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, f);

    cs.setElement(3, 3, curSecantModulus);
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cs);

    ct.setElement(3, 3, curTangentModulus);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, ct);

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLawEIy(double e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix cs = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS);
    IMatrix ct = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS);
    IMatrix f = ((IMatrix) previous.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double curCurvature = Math.abs(e);
    double curSecantModulus = cs.getElement(4, 4);
    double curTangentModulus = ct.getElement(4, 4);
    double prevSecantModulus = cs.getElement(4, 4);

    double k0 = Math.abs(((MomentCurvatureMaterial) mat).getLawEIy().getKappa0());
    double kcur = Math.abs(mkc.getElement(4, 4));
    double kprev = Math.abs(mkp.getElement(4, 4));

    double fcurvature = curCurvature - kcur;
    double kp = kcur - kprev;
    double fp = fcurvature - f.getElement(4, 4);

    if (fcurvature <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEIy().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEIy().getTangentModulus(e);
    } else if (fcurvature == 0.0 && kp >= 0.0 && fp == 0.0 || fcurvature == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEIy().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEIy().getTangentModulus(e);
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else {
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEIy().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEIy().getTangentModulus(e);
    }

    f.setElement(4, 4, fcurvature);
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, f);

    cs.setElement(4, 4, curSecantModulus);
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cs);

    ct.setElement(4, 4, curTangentModulus);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, ct);

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLawEIz(double e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    IMatrix cs = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS);
    IMatrix ct = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS);
    IMatrix f = ((IMatrix) previous.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    IMatrix mkc = (IMatrix) cv.get(MomentCurvatureConstitutiveModel.KAPPA);
    IMatrix mkp = (IMatrix) previous.get(MomentCurvatureConstitutiveModel.KAPPA);

    double curCurvature = Math.abs(e);
    double curSecantModulus = cs.getElement(5, 5);
    double curTangentModulus = ct.getElement(5, 5);
    double prevSecantModulus = cs.getElement(5, 5);

    double k0 = Math.abs(((MomentCurvatureMaterial) mat).getLawEIz().getKappa0());
    double kcur = Math.abs(mkc.getElement(5, 5));
    double kprev = Math.abs(mkp.getElement(5, 5));

    double fcurvature = curCurvature - kcur;
    double kp = kcur - kprev;
    double fp = fcurvature - f.getElement(5, 5);

    if (fcurvature <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEIz().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEIz().getTangentModulus(e);
    } else if (fcurvature == 0.0 && kp >= 0.0 && fp == 0.0 || fcurvature == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEIz().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEIz().getTangentModulus(e);
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else if (fcurvature <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSecantModulus = prevSecantModulus;
      curTangentModulus = prevSecantModulus;
    } else {
      curSecantModulus = ((MomentCurvatureMaterial) mat).getLawEIz().getSecantModulus(e);
      curTangentModulus = ((MomentCurvatureMaterial) mat).getLawEIz().getTangentModulus(e);
    }

    f.setElement(5, 5, fcurvature);
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, f);

    cs.setElement(5, 5, curSecantModulus);
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, cs);

    ct.setElement(5, 5, curTangentModulus);
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, ct);

  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 3;
  }

  @Override
  public int getNumberOfVariables() {
    return 3;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    int nIV = 6;

    cv.put(MomentCurvatureConstitutiveModel.CURVATURES, new IVector(nIV));
    cv.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, new IMatrix(nIV, nIV));
    cv.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, new IMatrix(nIV, nIV));
    cv.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, new IMatrix(nIV, nIV));
    cv.put(MomentCurvatureConstitutiveModel.KAPPA, new IMatrix(nIV, nIV));

    previous.put(MomentCurvatureConstitutiveModel.CURVATURES, new IVector(nIV));
    previous.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS, new IMatrix(nIV, nIV));
    previous.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS, new IMatrix(nIV, nIV));
    previous.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION, new IMatrix(nIV, nIV));
    previous.put(MomentCurvatureConstitutiveModel.KAPPA, new IMatrix(nIV, nIV));

  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MomentCurvatureConstitutiveModel.CURVATURES, cv.get(MomentCurvatureConstitutiveModel.CURVATURES));
    previous.put(MomentCurvatureConstitutiveModel.TANGENT_MODULUS,
        cv.get(MomentCurvatureConstitutiveModel.TANGENT_MODULUS));
    previous.put(MomentCurvatureConstitutiveModel.SECANT_MODULUS,
        cv.get(MomentCurvatureConstitutiveModel.SECANT_MODULUS));
    previous.put(MomentCurvatureConstitutiveModel.LOADING_FUNCTION,
        cv.get(MomentCurvatureConstitutiveModel.LOADING_FUNCTION));
    previous.put(MomentCurvatureConstitutiveModel.KAPPA, cv.get(MomentCurvatureConstitutiveModel.KAPPA));
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof ContactAnalysisModel) {
      return true;
    }
    return true;
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof BondMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }

}
