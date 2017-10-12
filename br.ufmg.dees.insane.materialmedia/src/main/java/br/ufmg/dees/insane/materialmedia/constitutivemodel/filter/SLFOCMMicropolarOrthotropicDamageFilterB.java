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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GeneralizedContinuum;
import br.ufmg.dees.insane.materialmedia.material.OrthotropicDamageMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.DeBorstMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * Class representing an orthotropic damage model for micropolar media 
 * based on a single loading function. 
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class SLFOCMMicropolarOrthotropicDamageFilterB extends SLFConstitutiveModelFilter implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  /**
   * The generalized strain tensor <b>Gamma</b>, a second-order 
   * order tensor with dimension 6.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";
  /**
   * The strain tensor <b>gamma</b> the local system, i.e., the 
   * principal system of its symmetric part.
   */
  public static final String LOCAL_STRAIN_TENSOR = "LOCAL_STRAIN_TENSOR";
  /**
   * The micro-curvature tensor <b>kappa</b> in the local system, i.e., 
   * the principal system of the symmetric part of the strain tensor.
   */
  public static final String LOCAL_MICROCURVATURE_TENSOR = "LOCAL_MICROCURVATURE_TENSOR";
  /**
   * The value of the maximum positive eigenvalue inside the eigenvalue matrix. 
   */
  public static final String MAX_EIGENVALUE = "MAX_EIGENVALUE";
  /**
   * The position of the maximum positive eigenvalue inside the eigenvalue matrix. 
   * The numbering starts from 1.
   */
  public static final String MAX_EIGENVALUE_POSITION = "MAX_EIGENVALUE_POSITION";
  /**
   * The angle correspondent to the direction of the maximum positive eigenvalue with respect to the 
   * x axis. 
   */
  public static final String MAX_EIGENVALUE_ANGLE = "MAX_EIGENVALUE_ANGLE";

  /**
   * Defines if the medium is in a damaged state of not. 
   */
  public static final String IS_MAX_EIGENVALUE_POSITIVE = "IS_MAX_EIGENVALUE_POSITIVE";

  /**
   * 
   */
  public SLFOCMMicropolarOrthotropicDamageFilterB() {
    // TODO Auto-generated constructor stub
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getSecantTensor(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    if (!(boolean) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      return new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    } else {
      //Scalar damage variable
      double damage = (Double) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE);
      double w1 = Math.sqrt(1.0 - damage);
      //Micropolar elastic tensors
      Tensor elasticTensorA = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 1));
      Tensor elasticTensorC = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 2));
      /*
       * The second-order squared integrity tensor 
       * 
       * w = | sqrt(1 - D)  0  0 |
       *     |     0        1  0 |
       *     |     0        0  1 |
       * 
       * The damage is supposed to develop in the direction of the maximum 
       * positive eigenvalue of the symmetric part of the deformation tensor. 
       */
      int position = (int) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION);
      Tensor w = Tensor.secondOrdId();
      if (position != 0) {
        w.setValue(position, position, w1); 
      }

      /*
       * The fourth-order integrity tensor, obtained as a 
       * product-type symmetrization of the stress tensor 
       * using a second-order integrity tensor as:
       * 
       * alpha_ijkl = w_ik w_lj
       */
      Tensor alpha = w.ikveclj(w);

      Tensor secantTensor = new Tensor(4, 6);
      Tensor secantTensorA = new Tensor(4, 3);

      /*
       * Secant tensor as: 
       * 
       * As = alpha * A0 * alphaT, As_ijkl = alpha_ijmn A0_mnrs alpha_klrs
       * 
       */
      secantTensorA = alpha.ijmndotmnkl(elasticTensorA.ijmndotklmn(alpha));

      ((GeneralizedContinuum) am).setSubTensor(secantTensor, secantTensorA, 1);
      ((GeneralizedContinuum) am).setSubTensor(secantTensor, elasticTensorC, 2);

      return secantTensor;
    }
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getInelasticPotential(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    if (!(boolean) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      return new Tensor(2, 6);
    } else {
      // Scalar damage variable
      double damage = (double) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE);
      //Micropolar elastic tensors
      Tensor elasticTensorA = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 1));
      //Micropolar deformation operators
      Tensor gamma = (Tensor) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR);

      /*
       * The second-order squared integrity tensor 
       * 
       * w = | sqrt(1 - D)  0  0 |
       *     |     0        1  0 |
       *     |     0        0  1 |
       * 
       * The damage is supposed to develop in the direction of the maximum 
       * positive eigenvalue of the symmetric part of the deformation tensor. 
       */
      int position = (int) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION);
      Tensor w = Tensor.secondOrdId();
      if (position != 0) {
        w.setValue(position, position, Math.sqrt(1.0) - damage); 
      }

      /*
       * Derivative with respect to the damage variable of the 
       * second-order squared integrity tensor:
       * 
       * dw = | - 1 / (2 sqrt(1 - D))  0  0  |
       *      |            0           0  0  |
       *      |            0           0  0  |
       * 
       * The damage is supposed to develop in the direction of the maximum 
       * positive eigenvalue of the symmetric part of the deformation tensor. 
       */
      Tensor dw = new Tensor(2, 3);
      if (position != 0) {
        dw.setValue(position, position, - 1.0 / (2.0 * Math.sqrt(1.0 - damage)));
      }

      /*
       * The fourth-order integrity tensor, obtained as a 
       * product-type symmetrization of the stress tensor 
       * using a second-order integrity tensor as:
       * 
       * alpha_ijkl = w_ik w_lj
       */
      Tensor alpha = w.ikveclj(w);

      /*
       * The derivative of the tensor alpha
       * 
       * dalpha_ijkl = dw_ik w_lj + w_ik dw_lj
       * 
       */
      Tensor dalpha = dw.ikveclj(w);
      dalpha.add(w.ikveclj(dw));

      /*
       * Directions of degradation of the constitutive operators:
       * 
       * Ma* = dalpha * A0 * alphaT + alpha * A0 * dalphaT, 
       * Ma*_ijkl = dalpha_ijmn A0_mnrs * alpha_klrs + alpha_ijmn A0_mnrs * dalpha_klrs
       * 
       */
      Tensor Ma = new Tensor(4, 3);
      Ma = dalpha.ijmndotmnkl(elasticTensorA.ijmndotklmn(alpha));
      Ma.add(alpha.ijmndotmnkl(elasticTensorA.ijmndotklmn(dalpha)));

      /*
       * The directions of degradation of the degrading part 
       * of the stress and couple-stress tensors:
       * 
       * ma* = Ma* * gamma, mc* = Mc* * kappa
       * 
       */
      Tensor ma = Ma.ijkldotkl(gamma);

      Tensor m = new Tensor(2, 6);

      ((GeneralizedContinuum) am).setSubTensor(m, ma, 1);

      return m; 
    }
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getLoadingFunctionPotential(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    if (!(boolean) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      return new Tensor(2, 6);
    } else {
      Tensor n = new Tensor(2, 6);
      int position = (int) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION);
      n.setValue(position, position, 1.0);
      return n;
    }
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getHardeningSofteningPotential(br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = (double) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.TDAMAGE);
    h.setValue(dwdk);
    return h;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#updateConstitutivesVariables(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material, java.util.HashMap, java.util.HashMap)
   */
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {

    //Generalized strain tensor
    Tensor generalizeStrainTensor = new Tensor(2, 6);
    generalizeStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    //Strain tensor
    Tensor gamma = ((GeneralizedContinuum) am).getSubTensor(generalizeStrainTensor, 1);
    //The symmetric part of the strain tensor
    IMatrix aux = gamma.getTensor();
    aux = (aux.add2(aux.transpose3())).scale2(0.5);
    /*
     * Eigenvalues analysis of the symmetric part of the 
     * strain tensor.
     */
    IEigenvalueDecomposition eigDec = new IEigenvalueDecomposition(aux);

    /*
     * The maximum positive eigenvalue. If the maximum eigenvalue is 
     * negative, the value MAX_EIGENVALUE_POSITION is set to zero. 
     */
    IMatrix eigValMatrix = eigDec.getD();
    double maxEig = eigValMatrix.getElement(0, 0);
    int maxEigPos = 1;
    for (int i = 1; i < eigValMatrix.getNumCol(); i++) {
      double aux2 = eigValMatrix.getElement(i, i);
      if (aux2 >= maxEig && aux2 > 0.0) {
        maxEig = aux2;
        maxEigPos = i + 1;
      }
    }
    if (maxEig < 0.0) {
      maxEigPos = 0;
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, false);
    } else {
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, true);
    }
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, maxEigPos);
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, maxEig);

    //Transformation matrix
    if ((boolean) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      IMatrix eigVecMatrix = eigDec.getV();
      eigVecMatrix.transpose();
      IMatrix transfMatrix = ((GeneralizedContinuum) am).getGeneralizedStrainTransformationMatrix(eigVecMatrix);
      cv.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX, transfMatrix);
      //Local deformation tensors
      IVector localGeneralizedStrainVec = ((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)).mul(e);
      Tensor localGeneralizedStrainTensor = new Tensor(2, 6);
      localGeneralizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(localGeneralizedStrainVec));
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, ((GeneralizedContinuum) am).getSubTensor(localGeneralizedStrainTensor, 1));
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, ((GeneralizedContinuum) am).getSubTensor(localGeneralizedStrainTensor, 2));
      //The angle of the maximum positive eigenvalue 
      double vx = eigVecMatrix.getElement(maxEigPos, 1);
      double vy = eigVecMatrix.getElement(maxEigPos, 2);
      double angle = Math.toDegrees(Math.atan(vy / vx));
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, angle);
    } else {
      int nIntVar = am.getNumberOfInternalVariables();
      IMatrix transfMatrix = new IMatrix(nIntVar, nIntVar);
      transfMatrix.setIdentity();
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, transfMatrix);
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, ((GeneralizedContinuum) am).getSubTensor(generalizeStrainTensor, 1));
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, ((GeneralizedContinuum) am).getSubTensor(generalizeStrainTensor, 2));
    }

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA);
    if (preMaxStrain <= maxEig) {
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA, maxEig);
    } else {
      cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);

  }

  /**
   * 
   * @param e
   * @param am
   * @param mat
   * @param cv
   * @param previous
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    /*
     * In this model the loading function relates the maximum positive 
     * eigenvalue of the symmetric part of the strain tensor with an 
     * hystorical variable of the material 
     * 
     * f = maxPosEig - K0
     * 
     */

    double curMaxPosEigVal = (double) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE);
    double curSDAMAGE = 0.0;
    double curTDamage = 0.0;
    double prevSDAMAGE = (Double) previous.get(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE);

    double k0 = ((OrthotropicDamageMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA);
    double kprev = (Double) previous.get(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA);

    double f = curMaxPosEigVal - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFOCMMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && Math.abs(kcur - k0) < UnifiedConstitutiveModelFilter.ZERO) {
      // Elastic behavior
      curSDAMAGE = ((OrthotropicDamageMicropolarMaterial) mat).getDamage(curMaxPosEigVal);
      curTDamage = ((OrthotropicDamageMicropolarMaterial) mat).getInelasticModulus(curMaxPosEigVal);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((OrthotropicDamageMicropolarMaterial) mat).getDamage(curMaxPosEigVal);
      curTDamage = ((OrthotropicDamageMicropolarMaterial) mat).getInelasticModulus(curMaxPosEigVal);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDamage = 0.0;
    } else {
      // Loading with damage
      curSDAMAGE = ((OrthotropicDamageMicropolarMaterial) mat).getDamage(curMaxPosEigVal);
      curTDamage = ((OrthotropicDamageMicropolarMaterial) mat).getInelasticModulus(curMaxPosEigVal);
    }

    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, f);
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE, curSDAMAGE);
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curMaxPosEigVal;
    consVar[1] = curSDAMAGE;
    consVar[2] = (double) cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 14;
  }

  @Override
  public int getNumberOfVariables() {
    return 14;
  }

  @Override
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "MaxEigenvalue";
    labels[1] = "Damage";
    labels[2] = "Angle";
    return labels;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysismodel.AnalysisModel, br.ufmg.dees.insane.materialmedia.material.Material)
   */
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    //Previous values
    int nIntVar = am.getNumberOfInternalVariables();
    IMatrix transMatrixPrevious = new IMatrix(nIntVar, nIntVar);
    transMatrixPrevious.setIdentity();
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, transMatrixPrevious);
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, new Tensor(2, 3));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, new Tensor(2, 3));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE, new Double(0.0));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.TDAMAGE, new Double(0.0));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, new Double(0.0));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA, ((OrthotropicDamageMicropolarMaterial) mat).getDamageLaw().getKappa0());
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, new Double(0.0));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, new Integer(0));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, false);
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, 0.0);

    //Current values
    IMatrix transMatrixCurrent = new IMatrix(nIntVar, nIntVar);
    transMatrixCurrent.setIdentity();
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, transMatrixCurrent);
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, new Tensor(2, 3));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, new Tensor(2, 3));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE, new Double(0.0));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.TDAMAGE, new Double(0.0));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA, ((OrthotropicDamageMicropolarMaterial) mat).getDamageLaw().getKappa0());
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, new Double(0.0));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, new Integer(0));
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, false);
    cv.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, 0.0);
    
    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#update(java.util.HashMap, java.util.HashMap)
   */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.SDAMAGE));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.TDAMAGE, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.TDAMAGE));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.KAPPA));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE));
    previous.put(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, 
        cv.get(SLFOCMMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE));
  }
















}
