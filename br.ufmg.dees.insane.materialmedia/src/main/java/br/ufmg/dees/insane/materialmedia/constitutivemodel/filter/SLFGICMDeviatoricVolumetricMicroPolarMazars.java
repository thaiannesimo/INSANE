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
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricDamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing a mixed deviatoric-volumetric isotropic damage model for
 * micro-polar continua, based on the Mazars equivalent deformation. The
 * direction of degradation for the constitutive operator A^S is represented by
 * 
 * Ma = -3 * Bk * K0 * Pv - 2 * Bg * G0 * PdSym - 2 * Ba * a0 * PdSkew
 * 
 * where K0 is the volumetric modulus, G0 the shear modulus, a0 the Cosserat
 * shear modulus, Pv_ijkl = 1/3 id_ij id_kl the volumetric projector, PdSym_ijkl
 * = IDSym_ijkl - Pv_ijkl the deviatoric symmetric projector, and PdSkew_ijkl =
 * IDSkew_ijkl the deviatoric skew-symmetric projector. The factors Bk, Bg and
 * Ba are reduction factors, varying from 1 to 0, and are used to mitigate the
 * effect of the scalar damage variable on the different material moduli. The
 * direction of degradation of the constitutive operator C^S is represented by
 * 
 * Mc = - Bg C^0
 * 
 * @author Lapo Gori
 * @since May 2016
 *
 */
public class SLFGICMDeviatoricVolumetricMicroPolarMazars extends SLFGeneralIsotropicConstitutiveModelFilter {

  private static final long serialVersionUID = 1L;

  /**
   * The eigenvalues of the symmetric part of the strain tensor <b>gamma</b>, a
   * second-order tensor with dimension 2.
   */
  public static final String SYMMETRIC_STRAIN_EIGENVALUES = "SYMMETRIC_STRAIN_EIGENVALUES";

  /**
   * The eigenvectors of the symmetric part of the strain tensor <b>gamma</b>, a
   * second-order tensor with dimension 2.
   */
  public static final String SYMMETRIC_STRAIN_EIGENVECTORS = "SYMMETRIC_STRAIN_EIGENVECTORS";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /**
   * 
   */
  public SLFGICMDeviatoricVolumetricMicroPolarMazars() {
    // TODO Auto-generated constructor stub
  }

  /** {@inheritDoc} */
  public Tensor getSecantDegradation(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    // The elastic initial tensor C^0
    Tensor c0 = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs(), 2));

    // The elasticity modulus
    double e0 = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(Material.ELASTICITY);
    // The shear modulus
    // double g0 =
    // ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial)
    // mat).getMaterialValues(Material.SHEAR_MODULUS);
    double g0 = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getShearModulus();
    // The Cosserat's shear modulus
    double a0 = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(MicromorphicMaterial.ALPHA);
    // The volumetric modulus
    double k0 = mat.getBulkModulus(am);

    // The scaling factors for the damage variable
    double bK = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_VOLUMETRIC_DAMAGE_FACTOR);
    double bG = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_DEVIATORIC_DAMAGE_FACTOR);
    double bA = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_SHEAR_COSSERAT_DAMAGE_FACTOR);

    Tensor pV = am.getVolumetricProjector();
    Tensor pD = am.getDeviatoricProjector();
    Tensor pDSkw = am.getSkewDeviatoricProjector();

    // The direction of degradation of the secant tensor A^S
    Tensor aux1 = pV.scale2(-3.0 * bK * k0);
    Tensor aux2 = pD.scale2(-2.0 * bG * g0);
    Tensor aux3 = pDSkw.scale2(-2.0 * bA * a0);

    Tensor ma = aux1.add2(aux2.add2(aux3));

    // The direction of degradation of the secant tensor C^S
    Tensor mc = c0.scale2(-bG);

    // The generalized direction of degradation
    Tensor generalizedSecantDegradation = new Tensor(4, 6);
    ((GeneralizedContinuum) am).setSubTensor(generalizedSecantDegradation, ma, 1);
    ((GeneralizedContinuum) am).setSubTensor(generalizedSecantDegradation, mc, 2);

    return generalizedSecantDegradation;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.
   * SLFGeneralIsotropicConstitutiveModelFilter#getIsotropicScalingFunction(br.
   * ufmg.dees.insane.analysisModel.AnalysisModel,
   * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
   */
  @Override
  public double getIsotropicScalingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double damage = (Double) cv.get(SLFConstitutiveModelFilter.SDAMAGE);
    return damage;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.
   * UnifiedConstitutiveModelFilter#getLoadingFunctionPotential(br.ufmg.dees.
   * insane.analysisModel.AnalysisModel,
   * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    /*
     * The loading function considered in this filter is a Mazars-like loading
     * function. Only the symmetric part of the micro-deformation tensor is
     * considered.
     */

    /*
     * The eigenvalues of the symmetric part of the strain tensor, i.e., the
     * representation in the local principal system of the symmetric part of the
     * strain tensor.
     * 
     * gLocal = |g11 0 0 | | 0 g22 0 | | 0 0 g33|
     * 
     */
    Tensor symGammaEigenvalues = (Tensor) cv
        .get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVALUES);

    // The tensor containing only the positive eigenvalues
    Tensor pEv = this.getPositiveStrainsEigenvalues(symGammaEigenvalues);

    /*
     * The eigenvectors of the symmetric part of the strain tensor. The are used
     * as an input for the method "getGeneralizedStrainTransformationMatrix" of
     * the analysis model, that returns the transfomartion matrix between the
     * global system and the principal system of the symmetric part of the
     * strain tensor.
     */
    IMatrix symGammaEigVectors = (IMatrix) cv
        .get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVECTORS);

    // The equivalent deformation
    double eqvs = (Double) cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN);

    // The loading function potential tensor
    Tensor n = new Tensor(2, 6);

    if (eqvs != 0) {
      double c = 1.0 / eqvs;

      /*
       * The transformation matrix associated to the local system of the
       * symmetric part of the strain tensor.
       */
      IMatrix l = ((GeneralizedContinuum) am).getGeneralizedStrainTransformationMatrix(symGammaEigVectors, 1);
      l.transpose();

      /*
       * The vector containing the Voigt representation in the global system of
       * the positive symmetric part of the strain tensor.
       */
      IVector symGammaGlobalVec = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor(), 1));

      Tensor symGammaGlobal = new Tensor(2, 3);
      symGammaGlobal.setTensor(am.getActiveInternalVariablesTensor(symGammaGlobalVec, 1));
      ((GeneralizedContinuum) am).setSubTensor(n, symGammaGlobal.scale2(c), 1);

    }

    return n;
  }

  /**
   * Returns the positive part of the eigenvalues.
   * 
   * @param eigVal The eigenvalues tensor
   * @return The positive part of the eigenvalues tensor
   */
  protected Tensor getPositiveStrainsEigenvalues(Tensor eigVal) {
    Tensor aux = new Tensor(eigVal);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = eigVal.getElement(i, j);
        if (v < 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.
   * UnifiedConstitutiveModelFilter#getHardeningSofteningPotential(br.ufmg.dees.
   * insane.analysisModel.AnalysisModel,
   * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
   */
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFConstitutiveModelFilter.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * Return the equivalent strain. For this filter, it is represented by a
   * Mazars-like equivalent deformation. Such measure of deformation makes only
   * use of the symmetric part of the strain tensor.
   * 
   * 
   * @param t The principal representation of the symmetric part of the strain
   *          tensor
   * @return The equivalent strain
   */
  protected double getEquivalentStrain(Tensor t) {

    double es = 0.0;
    for (int i = 0; i < t.getTensor().getNumCol(); i++) {
      double aux = t.getTensor().getElement(i, i);
      if (aux > 0) {
        aux = Math.pow(t.getTensor().getElement(i, i), 2);
      } else {
        aux = 0.0;
      }
      es += aux;
    }

    es = Math.sqrt(es);
    return es;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.
   * UnifiedConstitutiveModelFilter#updateConstitutivesVariables(br.ufmg.dees.
   * insane.util.linearAlgebra.IVector,
   * br.ufmg.dees.insane.analysisModel.AnalysisModel,
   * br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap,
   * java.util.HashMap)
   */
  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {

    // The generalized strain tensor
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    // IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    generalizedStrainTensor.setTensor(acv);
    cv.put(SLFGeneralIsotropicConstitutiveModelFilter.STRAIN_TENSOR, generalizedStrainTensor);

    // Eigenvalues decomposition of the symmetric part of the strain tensor
    // gamma
    Tensor strainEigenvalues = new Tensor(2, 3);
    IMatrix gammaMatrix = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 1).getTensor();
    IMatrix symGammaMatrix = (gammaMatrix.add2(gammaMatrix.transpose3())).scale2(0.5);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(symGammaMatrix);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVECTORS, eigenvectors);

    // Equivalent strain
    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA);
    double curEQVS = eqvs;
    if (preMaxStrain <= curEQVS) {
      cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA, curEQVS);
    } else {
      cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);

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
    double curEQVStrain = (Double) cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE);

    double k0 = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA);
    double kprev = (Double) previous.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
          .getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
          .getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else {
      curSDAMAGE = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
          .getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.LOADING_FUNCTION, f);
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE, curSDAMAGE);
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[6];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    consVar[2] = (Double) cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL);
    consVar[3] = curSDAMAGE * ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_VOLUMETRIC_DAMAGE_FACTOR);
    consVar[4] = curSDAMAGE * ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_DEVIATORIC_DAMAGE_FACTOR);
    consVar[5] = curSDAMAGE * ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat)
        .getMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_SHEAR_COSSERAT_DAMAGE_FACTOR);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 6;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[6];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    labels[3] = "Dk";
    labels[4] = "Dg";
    labels[5] = "Da";
    return labels;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE, new Double(0.0));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 6);
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.STRAIN_TENSOR, strp);
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVALUES, new Tensor(2, 3));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA, k0);

    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE, new Double(0.0));
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 6);
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.STRAIN_TENSOR, strcv);
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVALUES, new Tensor(2, 3));
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA, k0);

    cv.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.EQUIVALENT_STRAIN));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SDAMAGE));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.TDAMAGE,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.TDAMAGE));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.STRAIN_TENSOR,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.STRAIN_TENSOR));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.LOADING_FUNCTION,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.LOADING_FUNCTION));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.KAPPA));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVALUES,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVALUES));
    previous.put(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVECTORS,
        cv.get(SLFGICMDeviatoricVolumetricMicroPolarMazars.SYMMETRIC_STRAIN_EIGENVECTORS));
  }

}
