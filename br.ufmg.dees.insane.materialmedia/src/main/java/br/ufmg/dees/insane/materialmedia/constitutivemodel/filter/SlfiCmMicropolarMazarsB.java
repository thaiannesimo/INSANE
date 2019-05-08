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
import br.ufmg.dees.insane.materialmedia.material.MazarsMicropolarDamage;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extention of the scalar Mazars' constitutive model to the micro-polar continuum theory.
 * @author Lapo Gori
 * @since September 2015
 */
public class SlfiCmMicropolarMazarsB extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The eigenvalues of the strain tensor <b>gamma</b>, a second-order tensor with dimension 2.
   */
  public static final String SYM_STRAIN_EIGENVALUES = "SYM_STRAIN_EIGENVALUES";

  /**
   * The eigenvectors of the strain tensor <b>gamma</b>, a second-order tensor with dimension 2.
   */
  public static final String SYM_STRAIN_EIGENVECTORS = "SYM_STRAIN_EIGENVECTORS";

  /**
   * The eigenvalues of the stress tensor <b>sigma</b>, a second-order tensor with dimension 2.
   */
  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /**
   * The generalized strain tensor <b>Gamma</b>, a second-order order tensor with dimension 6.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  /**
   * The generalized stress tensor <b>Sigma</b>, a second-order order tensor with dimension 6.
   */
  public static final String GENERALIZED_STRESS_TENSOR = "GENERALIZED_STRESS_TENSOR";

  public static final String ALPHA_T = "ALPHA_S_T";

  public static final String ALPHA_C = "ALPHA_S_C";

  public static final String D_ALPHA_T = "ALPHA_T_T";

  public static final String D_ALPHA_C = "ALPHA_T_C";

  /** Constructs this Constitutive Model. */
  public SlfiCmMicropolarMazarsB() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor)); // ijklDOTkl replaced by cont
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    /*
     * The representation of the symmetric part of the strain tensor gamma in its local principal system
     */
    Tensor symGammaEigVal = (Tensor) cv.get(SlfiCmMicropolarMazarsA.SYM_STRAIN_EIGENVALUES);

    /*
     * The positive part of the previous tensor
     */
    Tensor pEv = this.getPositiveStrainsEigenvalues(symGammaEigVal);
    IMatrix symGammaEigVec = (IMatrix) cv.get(SlfiCmMicropolarMazarsA.SYM_STRAIN_EIGENVECTORS);

    double eqvs = (Double) cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN);

    Tensor n = new Tensor(2, 6);
    if (eqvs != 0) {

      double c = 1.0 / eqvs;

      /*
       * The transformation matrix of the strain vector gamma, from the global system to the local one
       */
      IMatrix l = ((GeneralizedContinuum) am).getGeneralizedStrainTransformationMatrix(symGammaEigVec, 1);
      l.transpose();

      /*
       * The vector containing the Voigt representation in the global system of the positive symmetric part of the
       * strain tensor.
       */
      IVector symGammaGlobalVec = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor(), 1));

      Tensor symGammaGlobal = new Tensor(2, 3);
      symGammaGlobal.setTensor(am.getActiveInternalVariablesTensor(symGammaGlobalVec, 1));
      ((GeneralizedContinuum) am).setSubTensor(n, symGammaGlobal.scale2(c), 1);

      /*
       * Derivative of the loading function wrs to the micro-curvature tensor kappa
       */
      Tensor kappa = ((GeneralizedContinuum) am).getSubTensor((Tensor) cv.get(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR), 2);
      Tensor nC = kappa.scale2(c);
      ((GeneralizedContinuum) am).setSubTensor(n, nC, 2);

    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMicropolarMazarsB.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param t generalized tensor containing the eigenvalues strain tensor in the first sub-tensor, and the
   *          micro-curvature tensor in the second sub-tensor
   * @param am The analysis model
   * @return eqv strain.
   */
  protected double getEquivalentStrain(Tensor t, AnalysisModel am) {

    Tensor strainEigenvalues = ((GeneralizedContinuum) am).getSubTensor(t, 1);
    Tensor kappa = ((GeneralizedContinuum) am).getSubTensor(t, 2);

    double es = 0.0;
    for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
      double aux = strainEigenvalues.getTensor().getElement(i, i);
      if (aux > 0) {
        aux = Math.pow(strainEigenvalues.getTensor().getElement(i, i), 2);
      } else {
        aux = 0.0;
      }
      es += aux;
    }

    es = es + (kappa.ijdotij(kappa)).getElement(0, 0);
    es = Math.sqrt(es);
    return es;
  }

  /**
   * getPositiveStrainsEigenvalues.
   * @param strainEigenvalues strain tensor gamma in the local principal system
   * @return tensor.
   */
  protected Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
    Tensor aux = new Tensor(strainEigenvalues);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = strainEigenvalues.getElement(i, j);
        if (v < 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  /**
   * getDecomposedStress.
   * @param stress the stress tensor in the local principal system
   * @param sign 1 or -1.
   * @return tensor
   */
  protected Tensor getDecomposedStress(Tensor stress, int sign) {
    Tensor decomposed = new Tensor(2, 3);
    IMatrix aux = stress.getTensor();
    for (int i = 0; i < aux.getNumRow(); i++) {
      for (int j = 0; j < aux.getNumCol(); j++) {
        if (sign > 0) {
          double v = aux.getElement(i, j);
          if (v > 0) {
            decomposed.setElement(i, j, v);
          } else {
            decomposed.setElement(i, j, 0.0);
          }
        } else {
          double v = aux.getElement(i, j);
          if (v < 0) {
            decomposed.setElement(i, j, v);
          } else {
            decomposed.setElement(i, j, 0.0);
          }
        }
      }
    }
    return decomposed;
  }

  /**
   * getAlphaTension.
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaTension(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }

    return alphaT;
  }

  /**
   * getAlphaTensionTangent.
   * @param tStrains tension strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaTensionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaTt = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaTt += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
      }
      alphaTt = (-2.0 / (eqvs * eqvs * eqvs)) * alphaTt;
    }

    return alphaTt;
  }

  /**
   * getAlphaCompression.
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaCompression(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaC = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaC += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }
    return alphaC;
  }

  /**
   * getAlphaCompressionTangent.
   * @param tStrains tesnion strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaCompressionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {

    double alphaCt = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaCt += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
      }
    }
    alphaCt = (-2.0 / (eqvs * eqvs * eqvs)) * alphaCt;
    return alphaCt;
  }

  /**
   * getActivationVector.
   * @param tStrains tension strains
   * @param cStrains copmpression strains
   * @return vector.
   */
  protected IVector getActivationVector(Tensor tStrains, Tensor cStrains) {
    IVector h = new IVector(3);
    for (int i = 0; i < 3; i++) {
      double e = tStrains.getElement(i, i) + cStrains.getElement(i, i);
      if (e > 0) {
        h.setElement(i, 1.0);
      } else {
        h.setElement(i, 0.0);
      }
    }
    return h;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    // The generalized strain tensor
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    // IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    generalizedStrainTensor.setTensor(acv);
    cv.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    // Eigenvalues decomposition of the strain tensor gamma
    Tensor symGammaEigVal = new Tensor(2, 3);
    IMatrix gammaMatrix = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 1).getTensor();
    IMatrix symGammaMatrix = (gammaMatrix.add2(gammaMatrix.transpose3())).scale2(0.5);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(symGammaMatrix);
    IMatrix values = r3.getD();
    symGammaEigVal.setTensor(values);
    cv.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, symGammaEigVal);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, eigenvectors);

    // Equivalent strain
    Tensor aux = new Tensor(2, 6);
    aux.setTensor(generalizedStrainTensor.getTensor());
    ((GeneralizedContinuum) am).setSubTensor(aux, symGammaEigVal, 1);
    double eqvs = this.getEquivalentStrain(aux, am);
    cv.put(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN, eqvs);

    // The generalized stress tensor
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor generalizedStressTensor = elasticTensor.ijkldotkl(generalizedStrainTensor);
    cv.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, generalizedStressTensor);

    // The stress tensor and its decomposition
    Tensor principalStress = new Tensor(2, 3);
    principalStress = ((GeneralizedContinuum) am).getSubTensor(elasticTensor, 1).ijkldotkl(symGammaEigVal);
    cv.put(SlfiCmMicropolarMazarsB.STRESS_EIGENVALUES, principalStress);

    Tensor positiveStress = getDecomposedStress(principalStress, 1);
    Tensor negativeStress = getDecomposedStress(principalStress, -1);

    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
    Tensor complianceA = ((GeneralizedContinuum) am).getSubTensor(compliance, 1);
    Tensor tStrains = complianceA.ijkldotkl(positiveStress);
    Tensor cStrains = complianceA.ijkldotkl(negativeStress);

    double alphaT = this.getAlphaTension(tStrains, cStrains, cv);
    double dAlphaT = this.getAlphaTensionTangent(tStrains, cStrains, cv);
    if (alphaT > 1.0) {
      alphaT = 1.0;
      dAlphaT = 0.0;
    } else if (alphaT < 0) {
      alphaT = 0.0;
      dAlphaT = 0.0;
    }

    double alphaC = 1.0 - alphaT;
    double dAlphaC = -dAlphaT;

    cv.put(SlfiCmMicropolarMazarsB.ALPHA_T, alphaT);
    cv.put(SlfiCmMicropolarMazarsB.ALPHA_C, alphaC);
    cv.put(SlfiCmMicropolarMazarsB.D_ALPHA_T, dAlphaT);
    cv.put(SlfiCmMicropolarMazarsB.D_ALPHA_C, dAlphaC);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMicropolarMazarsB.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMicropolarMazarsB.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMicropolarMazarsB.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMicropolarMazarsB.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMicropolarMazarsB.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMicropolarMazarsB.SDAMAGE);

    double dSt = 0.0;
    double dSc = 0.0;
    double dTt = 0.0;
    double dTc = 0.0;
    double alphaTs = (Double) cv.get(SlfiCmMicropolarMazarsB.ALPHA_T);
    double alphaCs = (Double) cv.get(SlfiCmMicropolarMazarsB.ALPHA_C);

    double aT = mat.getMaterialValues(MazarsMicropolarDamage.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsMicropolarDamage.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsMicropolarDamage.BETHA_T);
    double bC = mat.getMaterialValues(MazarsMicropolarDamage.BETHA_C);
    double koT = mat.getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsMicropolarDamage) mat).getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
    double kcur = (Double) cv.get(SlfiCmMicropolarMazarsB.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMicropolarMazarsB.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMicropolarMazarsB.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      dSt = ((MazarsMicropolarDamage) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsMicropolarDamage) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsMicropolarDamage) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsMicropolarDamage) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP S�o Carlos)
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      dSt = ((MazarsMicropolarDamage) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsMicropolarDamage) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsMicropolarDamage) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsMicropolarDamage) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP S�o Carlos)
    }

    cv.put(SlfiCmMicropolarMazarsB.LOADING_FUNCTION, f);
    cv.put(SlfiCmMicropolarMazarsB.SDAMAGE, curSDamage);
    cv.put(SlfiCmMicropolarMazarsB.TDAMAGE, curTDamage);

    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 10;
  }

  @Override
  public int getNumberOfVariables() {
    return 10;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[2];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMicropolarMazarsB.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMicropolarMazarsB.TDAMAGE, new Double(0.0));
    // Tensor strp = new Tensor(2);
    previous.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
    previous.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
    previous.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, new Tensor(2, 3));
    previous.put(SlfiCmMicropolarMazarsB.STRESS_EIGENVALUES, new Tensor(2, 3));
    previous.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    previous.put(SlfiCmMicropolarMazarsB.ALPHA_T, 0.0);
    previous.put(SlfiCmMicropolarMazarsB.ALPHA_C, 0.0);
    previous.put(SlfiCmMicropolarMazarsB.D_ALPHA_T, 0.0);
    previous.put(SlfiCmMicropolarMazarsB.D_ALPHA_C, 0.0);

    previous.put(SlfiCmMicropolarMazarsB.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsMicropolarDamage) mat).getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
    previous.put(SlfiCmMicropolarMazarsB.KAPPA, k0);

    cv.put(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMicropolarMazarsB.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMicropolarMazarsB.TDAMAGE, new Double(0.0));
    // Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
    cv.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
    cv.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, new Tensor(2, 3));
    cv.put(SlfiCmMicropolarMazarsB.STRESS_EIGENVALUES, new Tensor(2, 3));
    cv.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmMicropolarMazarsB.ALPHA_T, 0.0);
    cv.put(SlfiCmMicropolarMazarsB.ALPHA_C, 0.0);
    cv.put(SlfiCmMicropolarMazarsB.D_ALPHA_T, 0.0);
    cv.put(SlfiCmMicropolarMazarsB.D_ALPHA_C, 0.0);

    cv.put(SlfiCmMicropolarMazarsB.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMicropolarMazarsB.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN, cv.get(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMicropolarMazarsB.SDAMAGE, cv.get(SlfiCmMicropolarMazarsB.SDAMAGE));
    previous.put(SlfiCmMicropolarMazarsB.TDAMAGE, cv.get(SlfiCmMicropolarMazarsB.TDAMAGE));
    previous.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, cv.get(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVALUES));
    previous.put(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, cv.get(SlfiCmMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS));
    previous.put(SlfiCmMicropolarMazarsB.STRESS_EIGENVALUES, cv.get(SlfiCmMicropolarMazarsB.STRESS_EIGENVALUES));
    previous.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, cv.get(SlfiCmMicropolarMazarsB.GENERALIZED_STRESS_TENSOR));
    previous.put(SlfiCmMicropolarMazarsB.LOADING_FUNCTION, cv.get(SlfiCmMicropolarMazarsB.LOADING_FUNCTION));
    previous.put(SlfiCmMicropolarMazarsB.KAPPA, cv.get(SlfiCmMicropolarMazarsB.KAPPA));
  }

}