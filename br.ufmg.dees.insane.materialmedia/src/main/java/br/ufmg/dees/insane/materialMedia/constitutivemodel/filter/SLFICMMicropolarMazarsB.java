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

package br.ufmg.dees.insane.materialMedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GeneralizedContinuum;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsMicropolarDamage;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extention of the scalar Mazars' constitutive model
 * to the micro-polar continuum theory.
 * 
 * @author Lapo Gori
 * @since September 2015
 */
public class SLFICMMicropolarMazarsB extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The eigenvalues of the strain tensor <b>gamma</b>, a second-order tensor
   * with dimension 2.
   */
  public static final String SYM_STRAIN_EIGENVALUES = "SYM_STRAIN_EIGENVALUES";

  /**
   * The eigenvectors of the strain tensor <b>gamma</b>, a second-order tensor
   * with dimension 2.
   */
  public static final String SYM_STRAIN_EIGENVECTORS = "SYM_STRAIN_EIGENVECTORS";

  /**
   * The eigenvalues of the stress tensor <b>sigma</b>, a second-order tensor
   * with dimension 2.
   */
  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /**
   * The generalized strain tensor <b>Gamma</b>, a second-order order tensor
   * with dimension 6.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  /**
   * The generalized stress tensor <b>Sigma</b>, a second-order order tensor
   * with dimension 6.
   */
  public static final String GENERALIZED_STRESS_TENSOR = "GENERALIZED_STRESS_TENSOR";

  public static final String ALPHA_T = "ALPHA_S_T";

  public static final String ALPHA_C = "ALPHA_S_C";

  public static final String D_ALPHA_T = "ALPHA_T_T";

  public static final String D_ALPHA_C = "ALPHA_T_C";

  /** Constructs this Constitutive Model. */
  public SLFICMMicropolarMazarsB() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijklDOTkl(generalizedStrainTensor)); // ijklDOTkl
                                                                                        // replaced
                                                                                        // by
                                                                                        // cont
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    /*
     * The representation of the symmetric part of the strain tensor gamma in
     * its local principal system
     */
    Tensor symGammaEigVal = (Tensor) cv.get(SLFICMMicropolarMazarsA.SYM_STRAIN_EIGENVALUES);

    /*
     * The positive part of the previous tensor
     */
    Tensor pEv = this.getPositiveStrainsEigenvalues(symGammaEigVal);
    IMatrix symGammaEigVec = (IMatrix) cv.get(SLFICMMicropolarMazarsA.SYM_STRAIN_EIGENVECTORS);

    double eqvs = (Double) cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN);

    Tensor n = new Tensor(2, 6);
    if (eqvs != 0) {

      double c = 1.0 / eqvs;

      /*
       * The transformation matrix of the strain vector gamma, from the global
       * system to the local one
       */
      IMatrix l = ((GeneralizedContinuum) am).getGeneralizedStrainTransformationMatrix(symGammaEigVec, 1);
      l.transpose();

      /*
       * The vector containing the Voigt representation in the global system of
       * the positive symmetric part of the strain tensor.
       */
      IVector symGammaGlobalVec = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor(), 1));

      Tensor symGammaGlobal = new Tensor(2, 3);
      symGammaGlobal.setTensor(am.getActiveInternalVariablesTensor(symGammaGlobalVec, 1));
      ((GeneralizedContinuum) am).setSubTensor(n, symGammaGlobal.scale2(c), 1);

      /*
       * Derivative of the loading function wrs to the micro-curvature tensor
       * kappa
       */
      Tensor kappa = ((GeneralizedContinuum) am)
          .getSubTensor((Tensor) cv.get(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR), 2);
      Tensor nC = kappa.scale2(c);
      ((GeneralizedContinuum) am).setSubTensor(n, nC, 2);

    }
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMMicropolarMazarsB.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * @param t generalized tensor containing the eigenvalues strain tensor in the
   *          first sub-tensor, and the micro-curvature tensor in the second
   *          sub-tensor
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

    es = es + (kappa.ijDOTij(kappa)).getElement(0, 0);
    es = Math.sqrt(es);
    return es;
  }

  /**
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
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaTension(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i)
            * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)))
            * (1.0 / (eqvs * eqvs));
      }
    }

    return alphaT;
  }

  /**
   * @param tStrains tension strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaTensionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaTT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaTT += h.getElement(i)
            * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
      }
      alphaTT = (-2.0 / (eqvs * eqvs * eqvs)) * alphaTT;
    }

    return alphaTT;
  }

  /**
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaCompression(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaC = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaC += h.getElement(i)
            * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)))
            * (1.0 / (eqvs * eqvs));
      }
    }
    return alphaC;
  }

  /**
   * @param tStrains tesnion strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaCompressionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {

    double alphaCT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaCT += h.getElement(i)
            * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
      }
    }
    alphaCT = (-2.0 / (eqvs * eqvs * eqvs)) * alphaCT;
    return alphaCT;
  }

  /**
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

  /**
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {

    // The generalized strain tensor
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    // IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    generalizedStrainTensor.setTensor(acv);
    cv.put(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    // Eigenvalues decomposition of the strain tensor gamma
    Tensor symGammaEigVal = new Tensor(2, 3);
    IMatrix gammaMatrix = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 1).getTensor();
    IMatrix symGammaMatrix = (gammaMatrix.add2(gammaMatrix.transpose3())).scale2(0.5);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(symGammaMatrix);
    IMatrix values = r3.getD();
    symGammaEigVal.setTensor(values);
    cv.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, symGammaEigVal);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, eigenvectors);

    // Equivalent strain
    Tensor aux = new Tensor(2, 6);
    aux.setTensor(generalizedStrainTensor.getTensor());
    ((GeneralizedContinuum) am).setSubTensor(aux, symGammaEigVal, 1);
    double eqvs = this.getEquivalentStrain(aux, am);
    cv.put(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN, eqvs);

    // The generalized stress tensor
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor generalizedStressTensor = elasticTensor.ijklDOTkl(generalizedStrainTensor);
    cv.put(SLFICMMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, generalizedStressTensor);

    // The stress tensor and its decomposition
    Tensor principalStress = new Tensor(2, 3);
    principalStress = ((GeneralizedContinuum) am).getSubTensor(elasticTensor, 1).ijklDOTkl(symGammaEigVal);
    cv.put(SLFICMMicropolarMazarsB.STRESS_EIGENVALUES, principalStress);

    Tensor positiveStress = getDecomposedStress(principalStress, 1);
    Tensor negativeStress = getDecomposedStress(principalStress, -1);

    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
    Tensor complianceA = ((GeneralizedContinuum) am).getSubTensor(compliance, 1);
    Tensor tStrains = complianceA.ijklDOTkl(positiveStress);
    Tensor cStrains = complianceA.ijklDOTkl(negativeStress);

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

    cv.put(SLFICMMicropolarMazarsB.ALPHA_T, alphaT);
    cv.put(SLFICMMicropolarMazarsB.ALPHA_C, alphaC);
    cv.put(SLFICMMicropolarMazarsB.D_ALPHA_T, dAlphaT);
    cv.put(SLFICMMicropolarMazarsB.D_ALPHA_C, dAlphaC);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMMicropolarMazarsB.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SLFICMMicropolarMazarsB.KAPPA, eqvs);
    } else {
      cv.put(SLFICMMicropolarMazarsB.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMMicropolarMazarsB.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMMicropolarMazarsB.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMMicropolarMazarsB.SDAMAGE);

    double dST = 0.0;
    double dSC = 0.0;
    double dTT = 0.0;
    double dTC = 0.0;
    double alphaTS = (Double) cv.get(SLFICMMicropolarMazarsB.ALPHA_T);
    double alphaCS = (Double) cv.get(SLFICMMicropolarMazarsB.ALPHA_C);

    double aT = mat.getMaterialValues(MazarsMicropolarDamage.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsMicropolarDamage.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsMicropolarDamage.BETHA_T);
    double bC = mat.getMaterialValues(MazarsMicropolarDamage.BETHA_C);
    double koT = mat.getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsMicropolarDamage) mat).getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
    double kcur = (Double) cv.get(SLFICMMicropolarMazarsB.KAPPA);
    double kprev = (Double) previous.get(SLFICMMicropolarMazarsB.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMMicropolarMazarsB.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = 0.0;
      curTDAMAGE = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      dST = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aT, bT, koT);
      dSC = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aC, bC, koC);
      dTT = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aT, bT, koT);
      dTC = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aC, bC, koC);
      curSDAMAGE = alphaTS * dST + alphaCS * dSC;
      curTDAMAGE = alphaTS * dTT + alphaCS * dTC; // (ver Alvares,1993
                                                  // pag.52-diss. mestrado USP
                                                  // S�o Carlos)
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else {
      dST = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aT, bT, koT);
      dSC = ((MazarsMicropolarDamage) mat).getDamageS(curEQVStrain, aC, bC, koC);
      dTT = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aT, bT, koT);
      dTC = ((MazarsMicropolarDamage) mat).getDamageT(curEQVStrain, aC, bC, koC);
      curSDAMAGE = alphaTS * dST + alphaCS * dSC;
      curTDAMAGE = alphaTS * dTT + alphaCS * dTC; // (ver Alvares,1993
                                                  // pag.52-diss. mestrado USP
                                                  // S�o Carlos)
    }

    cv.put(SLFICMMicropolarMazarsB.LOADING_FUNCTION, f);
    cv.put(SLFICMMicropolarMazarsB.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMMicropolarMazarsB.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[2];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 10;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 10;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[2];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    return labels;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMMicropolarMazarsB.SDAMAGE, new Double(0.0));
    previous.put(SLFICMMicropolarMazarsB.TDAMAGE, new Double(0.0));
    // Tensor strp = new Tensor(2);
    previous.put(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
    previous.put(SLFICMMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
    previous.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, new Tensor(2, 3));
    previous.put(SLFICMMicropolarMazarsB.STRESS_EIGENVALUES, new Tensor(2, 3));
    previous.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    previous.put(SLFICMMicropolarMazarsB.ALPHA_T, 0.0);
    previous.put(SLFICMMicropolarMazarsB.ALPHA_C, 0.0);
    previous.put(SLFICMMicropolarMazarsB.D_ALPHA_T, 0.0);
    previous.put(SLFICMMicropolarMazarsB.D_ALPHA_C, 0.0);

    previous.put(SLFICMMicropolarMazarsB.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsMicropolarDamage) mat).getMaterialValues(MazarsMicropolarDamage.KAPPA_0);
    previous.put(SLFICMMicropolarMazarsB.KAPPA, k0);

    cv.put(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMMicropolarMazarsB.SDAMAGE, new Double(0.0));
    cv.put(SLFICMMicropolarMazarsB.TDAMAGE, new Double(0.0));
    // Tensor strcv = new Tensor(2);
    cv.put(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
    cv.put(SLFICMMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
    cv.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, new Tensor(2, 3));
    cv.put(SLFICMMicropolarMazarsB.STRESS_EIGENVALUES, new Tensor(2, 3));
    cv.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SLFICMMicropolarMazarsB.ALPHA_T, 0.0);
    cv.put(SLFICMMicropolarMazarsB.ALPHA_C, 0.0);
    cv.put(SLFICMMicropolarMazarsB.D_ALPHA_T, 0.0);
    cv.put(SLFICMMicropolarMazarsB.D_ALPHA_C, 0.0);

    cv.put(SLFICMMicropolarMazarsB.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMMicropolarMazarsB.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN, cv.get(SLFICMMicropolarMazarsB.EQUIVALENT_STRAIN));
    previous.put(SLFICMMicropolarMazarsB.SDAMAGE, cv.get(SLFICMMicropolarMazarsB.SDAMAGE));
    previous.put(SLFICMMicropolarMazarsB.TDAMAGE, cv.get(SLFICMMicropolarMazarsB.TDAMAGE));
    previous.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVALUES,
        cv.get(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVALUES));
    previous.put(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS,
        cv.get(SLFICMMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS));
    previous.put(SLFICMMicropolarMazarsB.STRESS_EIGENVALUES, cv.get(SLFICMMicropolarMazarsB.STRESS_EIGENVALUES));
    previous.put(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR,
        cv.get(SLFICMMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR));
    previous.put(SLFICMMicropolarMazarsB.GENERALIZED_STRESS_TENSOR,
        cv.get(SLFICMMicropolarMazarsB.GENERALIZED_STRESS_TENSOR));
    previous.put(SLFICMMicropolarMazarsB.LOADING_FUNCTION, cv.get(SLFICMMicropolarMazarsB.LOADING_FUNCTION));
    previous.put(SLFICMMicropolarMazarsB.KAPPA, cv.get(SLFICMMicropolarMazarsB.KAPPA));
  }

}
