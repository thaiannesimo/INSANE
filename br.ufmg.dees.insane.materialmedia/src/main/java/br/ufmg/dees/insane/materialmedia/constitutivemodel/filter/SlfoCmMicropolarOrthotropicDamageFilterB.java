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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GeneralizedContinuum;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.OrthotropicDamageMicropolarMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * Class representing an orthotropic damage model for micropolar media based on a single loading function.
 * @author Lapo Gori
 * @since february 2017
 */
public class SlfoCmMicropolarOrthotropicDamageFilterB extends SlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;
  /**
   * The generalized strain tensor <b>Gamma</b>, a second-order order tensor with dimension 6.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";
  /**
   * The strain tensor <b>gamma</b> the local system, i.e., the principal system of its symmetric part.
   */
  public static final String LOCAL_STRAIN_TENSOR = "LOCAL_STRAIN_TENSOR";
  /**
   * The micro-curvature tensor <b>kappa</b> in the local system, i.e., the principal system of the symmetric part of
   * the strain tensor.
   */
  public static final String LOCAL_MICROCURVATURE_TENSOR = "LOCAL_MICROCURVATURE_TENSOR";
  /**
   * The value of the maximum positive eigenvalue inside the eigenvalue matrix.
   */
  public static final String MAX_EIGENVALUE = "MAX_EIGENVALUE";
  /**
   * The position of the maximum positive eigenvalue inside the eigenvalue matrix. The numbering starts from 1.
   */
  public static final String MAX_EIGENVALUE_POSITION = "MAX_EIGENVALUE_POSITION";
  /**
   * The angle correspondent to the direction of the maximum positive eigenvalue with respect to the x axis.
   */
  public static final String MAX_EIGENVALUE_ANGLE = "MAX_EIGENVALUE_ANGLE";

  /**
   * Defines if the medium is in a damaged state of not.
   */
  public static final String IS_MAX_EIGENVALUE_POSITIVE = "IS_MAX_EIGENVALUE_POSITIVE";

  /**
   * Constructor.
   */
  public SlfoCmMicropolarOrthotropicDamageFilterB() {
    // TODO Auto-generated constructor stub
  }

  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    if (!(boolean) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      return new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    } else {
      // Scalar damage variable
      double damage = (Double) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE);
      double w1 = Math.sqrt(1.0 - damage);
      // Micropolar elastic tensors
      final Tensor elasticTensorA = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 1));
      final Tensor elasticTensorC = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 2));
      /*
       * The second-order squared integrity tensor w = | sqrt(1 - D) 0 0 | | 0 1 0 | | 0 0 1 | The damage is supposed to
       * develop in the direction of the maximum positive eigenvalue of the symmetric part of the deformation tensor.
       */
      int position = (int) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION);
      Tensor w = Tensor.secondOrdId();
      if (position != 0) {
        w.setValue(position, position, w1);
      }

      /*
       * The fourth-order integrity tensor, obtained as a product-type symmetrization of the stress tensor using a
       * second-order integrity tensor as: alpha_ijkl = w_ik w_lj
       */
      Tensor alpha = w.ikveclj(w);

      Tensor secantTensor = new Tensor(4, 6);
      Tensor secantTensorA = new Tensor(4, 3);

      /*
       * Secant tensor as: As = alpha * A0 * alphaT, As_ijkl = alpha_ijmn A0_mnrs alpha_klrs
       */
      secantTensorA = alpha.ijmndotmnkl(elasticTensorA.ijmndotklmn(alpha));

      ((GeneralizedContinuum) am).setSubTensor(secantTensor, secantTensorA, 1);
      ((GeneralizedContinuum) am).setSubTensor(secantTensor, elasticTensorC, 2);

      return secantTensor;
    }
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    if (!(boolean) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      return new Tensor(2, 6);
    } else {
      // Scalar damage variable
      double damage = (double) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE);
      // Micropolar elastic tensors
      final Tensor elasticTensorA = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 1));
      // Micropolar deformation operators
      final Tensor gamma = (Tensor) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR);

      /*
       * The second-order squared integrity tensor w = | sqrt(1 - D) 0 0 | | 0 1 0 | | 0 0 1 | The damage is supposed to
       * develop in the direction of the maximum positive eigenvalue of the symmetric part of the deformation tensor.
       */
      int position = (int) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION);
      Tensor w = Tensor.secondOrdId();
      if (position != 0) {
        w.setValue(position, position, Math.sqrt(1.0) - damage);
      }

      /*
       * Derivative with respect to the damage variable of the second-order squared integrity tensor: dw = | - 1 / (2
       * sqrt(1 - D)) 0 0 | | 0 0 0 | | 0 0 0 | The damage is supposed to develop in the direction of the maximum
       * positive eigenvalue of the symmetric part of the deformation tensor.
       */
      Tensor dw = new Tensor(2, 3);
      if (position != 0) {
        dw.setValue(position, position, -1.0 / (2.0 * Math.sqrt(1.0 - damage)));
      }

      /*
       * The fourth-order integrity tensor, obtained as a product-type symmetrization of the stress tensor using a
       * second-order integrity tensor as: alpha_ijkl = w_ik w_lj
       */
      Tensor alpha = w.ikveclj(w);

      /*
       * The derivative of the tensor alpha dalpha_ijkl = dw_ik w_lj + w_ik dw_lj
       */
      Tensor dalpha = dw.ikveclj(w);
      dalpha.add(w.ikveclj(dw));

      /*
       * Directions of degradation of the constitutive operators: Ma* = dalpha * A0 * alphaT + alpha * A0 * dalphaT,
       * Ma*_ijkl = dalpha_ijmn A0_mnrs * alpha_klrs + alpha_ijmn A0_mnrs * dalpha_klrs
       */
      Tensor mA = new Tensor(4, 3);
      mA = dalpha.ijmndotmnkl(elasticTensorA.ijmndotklmn(alpha));
      mA.add(alpha.ijmndotmnkl(elasticTensorA.ijmndotklmn(dalpha)));

      /*
       * The directions of degradation of the degrading part of the stress and couple-stress tensors: ma* = Ma* * gamma,
       * mc* = Mc* * kappa
       */
      Tensor ma = mA.ijkldotkl(gamma);

      Tensor m = new Tensor(2, 6);

      ((GeneralizedContinuum) am).setSubTensor(m, ma, 1);

      return m;
    }
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    if (!(boolean) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      return new Tensor(2, 6);
    } else {
      Tensor n = new Tensor(2, 6);
      int position = (int) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION);
      n.setValue(position, position, 1.0);
      return n;
    }
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = (double) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.TDAMAGE);
    h.setValue(dwdk);
    return h;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    // Generalized strain tensor
    Tensor generalizeStrainTensor = new Tensor(2, 6);
    generalizeStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    // Strain tensor
    Tensor gamma = ((GeneralizedContinuum) am).getSubTensor(generalizeStrainTensor, 1);
    // The symmetric part of the strain tensor
    IMatrix aux = gamma.getTensor();
    aux = (aux.add2(aux.transpose3())).scale2(0.5);
    /*
     * Eigenvalues analysis of the symmetric part of the strain tensor.
     */
    IEigenvalueDecomposition eigDec = new IEigenvalueDecomposition(aux);

    /*
     * The maximum positive eigenvalue. If the maximum eigenvalue is negative, the value MAX_EIGENVALUE_POSITION is set
     * to zero.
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
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, false);
    } else {
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, true);
    }
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, maxEigPos);
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, maxEig);

    // Transformation matrix
    if ((boolean) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE)) {
      IMatrix eigVecMatrix = eigDec.getV();
      eigVecMatrix.transpose();
      IMatrix transfMatrix = ((GeneralizedContinuum) am).getGeneralizedStrainTransformationMatrix(eigVecMatrix);
      cv.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX, transfMatrix);
      // Local deformation tensors
      IVector localGeneralizedStrainVec = ((IMatrix) cv.get(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX)).mul(e);
      Tensor localGeneralizedStrainTensor = new Tensor(2, 6);
      localGeneralizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(localGeneralizedStrainVec));
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, ((GeneralizedContinuum) am).getSubTensor(localGeneralizedStrainTensor, 1));
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, ((GeneralizedContinuum) am).getSubTensor(localGeneralizedStrainTensor, 2));
      // The angle of the maximum positive eigenvalue
      double vx = eigVecMatrix.getElement(maxEigPos, 1);
      double vy = eigVecMatrix.getElement(maxEigPos, 2);
      double angle = Math.toDegrees(Math.atan(vy / vx));
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, angle);
    } else {
      int nIntVar = am.getNumberOfInternalVariables();
      IMatrix transfMatrix = new IMatrix(nIntVar, nIntVar);
      transfMatrix.setIdentity();
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, transfMatrix);
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, ((GeneralizedContinuum) am).getSubTensor(generalizeStrainTensor, 1));
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, ((GeneralizedContinuum) am).getSubTensor(generalizeStrainTensor, 2));
    }

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA);
    if (preMaxStrain <= maxEig) {
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA, maxEig);
    } else {
      cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);

  }

  /**
   * unLoadLaw.
   * @param e e
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    /*
     * In this model the loading function relates the maximum positive eigenvalue of the symmetric part of the strain
     * tensor with an historical variable of the material f = maxPosEig - K0
     */

    double curMaxPosEigVal = (double) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE);
    double curSDamage = 0.0;
    double curTDamage = 0.0;
    double prevSDamage = (Double) previous.get(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE);

    double k0 = ((OrthotropicDamageMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA);
    double kprev = (Double) previous.get(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA);

    double f = curMaxPosEigVal - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfoCmMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && Math.abs(kcur - k0) < UnifiedConstitutiveModelFilter.ZERO) {
      // Elastic behavior
      curSDamage = ((OrthotropicDamageMicropolarMaterial) mat).getDamage(curMaxPosEigVal);
      curTDamage = ((OrthotropicDamageMicropolarMaterial) mat).getInelasticModulus(curMaxPosEigVal);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((OrthotropicDamageMicropolarMaterial) mat).getDamage(curMaxPosEigVal);
      curTDamage = ((OrthotropicDamageMicropolarMaterial) mat).getInelasticModulus(curMaxPosEigVal);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      // Loading with damage
      curSDamage = ((OrthotropicDamageMicropolarMaterial) mat).getDamage(curMaxPosEigVal);
      curTDamage = ((OrthotropicDamageMicropolarMaterial) mat).getInelasticModulus(curMaxPosEigVal);
    }

    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, f);
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE, curSDamage);
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curMaxPosEigVal;
    consVar[1] = curSDamage;
    consVar[2] = (double) cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE);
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
    labels[0] = SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE;
    labels[1] = SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE;
    labels[2] = SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

    // Previous values
    int nIntVar = am.getNumberOfInternalVariables();
    IMatrix transMatrixPrevious = new IMatrix(nIntVar, nIntVar);
    transMatrixPrevious.setIdentity();
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, transMatrixPrevious);
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, new Tensor(2, 3));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, new Tensor(2, 3));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE, new Double(0.0));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.TDAMAGE, new Double(0.0));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, new Double(0.0));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA, ((OrthotropicDamageMicropolarMaterial) mat).getDamageLaw().getKappa0());
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, new Double(0.0));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, new Integer(0));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, false);
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, 0.0);

    // Current values
    IMatrix transMatrixCurrent = new IMatrix(nIntVar, nIntVar);
    transMatrixCurrent.setIdentity();
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, transMatrixCurrent);
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, new Tensor(2, 3));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, new Tensor(2, 3));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE, new Double(0.0));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.TDAMAGE, new Double(0.0));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA, ((OrthotropicDamageMicropolarMaterial) mat).getDamageLaw().getKappa0());
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, new Double(0.0));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, new Integer(0));
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, false);
    cv.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.TRANSFORMATION_MATRIX));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_STRAIN_TENSOR));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.LOCAL_MICROCURVATURE_TENSOR));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.SDAMAGE));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.TDAMAGE, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.TDAMAGE));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.LOADING_FUNCTION));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.KAPPA));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_POSITION));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.IS_MAX_EIGENVALUE_POSITIVE));
    previous.put(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE, cv.get(SlfoCmMicropolarOrthotropicDamageFilterB.MAX_EIGENVALUE_ANGLE));
  }

}