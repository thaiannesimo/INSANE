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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamage;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmMazars extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final String ALPHA_T = "ALPHA_S_T";

  public static final String ALPHA_C = "ALPHA_S_C";

  public static final String D_ALPHA_T = "ALPHA_T_T";

  public static final String D_ALPHA_C = "ALPHA_T_C";
  
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  private double tol = 0.000000001;
  
  /** Constructs this Constitutive Model. */
  public SlfiCmMazars() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strains = new Tensor(((Tensor) cv.get(SlfiCmMazars.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strains));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = (Tensor) cv.get(SlfiCmMazars.STRAIN_EIGENVALUES);
    Tensor pEv = this.getPositiveStrainsEigenvalues(strainEigenvalues);
    IMatrix eigenVectors = (IMatrix) cv.get(SlfiCmMazars.STRAIN_EIGENVECTORS);
    double eqvs = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs != 0) {
      double c = 1.0 / eqvs;
      Tensor rot = new Tensor(2);
      IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
      l.transpose();
      IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
      rot.setTensor(am.getActiveInternalVariablesTensor(eg));
      n = rot.scale(c);
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMazars.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain.
   * @return eqv strain.
   */
  protected double getEquivalentStrain(Tensor strainTensor) {
    double es = 0.0;
    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
      double aux = strainTensor.getTensor().getElement(i, i);
      if (aux > 0) {
        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
      } else {
        aux = 0.0;
      }
      es += aux;
    }
    es = Math.sqrt(es);
    return es;
  }

  /**
   * getPositiveStrainsEigenvalues.
   * @param strainEigenvalues strain.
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
   * @param stress stress.
   * @param sign 1 or -1.
   * @return tensor
   */
  protected Tensor getDecomposedStress(Tensor stress, int sign) {
    Tensor decomposed = new Tensor(2);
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
    double eqvs = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }

    return alphaT;
  }

  /**
   * getAlphaTensioTangent.
   * @param tStrains tesnion strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaTensioTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i)));
      }
      alphaT = (-2.0 / (eqvs * eqvs)) * alphaT;
    }

    return alphaT;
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
    double eqvs = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaC += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }
    return alphaC;
  }

  /**
   * getAlphaCompressionTangent.
   * @param tStrains tension strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaCompressionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SlfiCmMazars.STRAIN_EIGENVALUES));
    for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
      if (strainEigenvalues.getTensor().getElement(i, i) < 0) {
        strainEigenvalues.getTensor().setElement(i, i, 0);
      }
    }

    double alphaTt = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaTt += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }
    alphaTt = -2.0 * alphaTt;
    return alphaTt;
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
    Tensor strainTensor = new Tensor(2);
    //IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs()); Pq é diferente do simplificado?
    IMatrix acv = am.getActiveInternalVariablesTensor(e); //tentativa
    strainTensor.setTensor(acv);
    cv.put(SlfiCmMazars.STRAIN_TENSOR, strainTensor);

    
    acv.trim(am.getNumberOfInternalVariables()-1, am.getNumberOfInternalVariables()-1);
    
    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmMazars.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmMazars.EQUIVALENT_STRAIN, eqvs);

    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor stress = elasticTensor.ijkldotkl(strainTensor);
    cv.put(SlfiCmMazars.STRESS_TENSOR, stress);

    Tensor principalStress = new Tensor(2);
    principalStress = elasticTensor.ijkldotkl(strainEigenvalues);
    cv.put(SlfiCmMazars.STRESS_EIGENVALUES, principalStress);

    Tensor positiveStress = getDecomposedStress(principalStress, 1);
    Tensor negativeStress = getDecomposedStress(principalStress, -1);

    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
    Tensor tStrains = compliance.ijkldotkl(positiveStress);
    Tensor cStrains = compliance.ijkldotkl(negativeStress);

    double alphaT = this.getAlphaTension(tStrains, cStrains, cv);
    double dAlphaT = this.getAlphaTensioTangent(tStrains, cStrains, cv);
    if (alphaT > 1.0) {
      alphaT = 1.0;
      dAlphaT = 0.0;
    } else if (alphaT < 0) {
      alphaT = 0.0;
      dAlphaT = 0.0;
    }

    double alphaC = 1.0 - alphaT;
    double dAlphaC = -dAlphaT;

    cv.put(SlfiCmMazars.ALPHA_T, alphaT);
    cv.put(SlfiCmMazars.ALPHA_C, alphaC);
    cv.put(SlfiCmMazars.D_ALPHA_T, dAlphaT);
    cv.put(SlfiCmMazars.D_ALPHA_C, dAlphaC);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMazars.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMazars.SDAMAGE);

    double dSt = 0.0;
    double dSc = 0.0;
    double dTt = 0.0;
    double dTc = 0.0;
    double alphaTs = (Double) cv.get(SlfiCmMazars.ALPHA_T);
    double alphaCs = (Double) cv.get(SlfiCmMazars.ALPHA_C);

    double aT = mat.getMaterialValues(MazarsDamage.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsDamage.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsDamage.BETHA_T);
    double bC = mat.getMaterialValues(MazarsDamage.BETHA_C);
    double koT = mat.getMaterialValues(MazarsDamage.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsDamage) mat).getMaterialValues(MazarsDamage.KAPPA_0);
    double kcur = (Double) cv.get(SlfiCmMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazars.LOADING_FUNCTION));

    if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
      // Loading with damage
      dSt = ((MazarsDamage) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamage) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamage) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamage) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      dSt = ((MazarsDamage) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamage) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamage) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamage) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    }

    cv.put(SlfiCmMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazars.SDAMAGE, curSDamage);
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, curSDamage);//test //avaliar 
    cv.put(SlfiCmMazars.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }
  
  /*  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMazars.SDAMAGE);

    double dSt = 0.0;
    double dSc = 0.0;
    double dTt = 0.0;
    double dTc = 0.0;
    double alphaTs = (Double) cv.get(SlfiCmMazars.ALPHA_T);
    double alphaCs = (Double) cv.get(SlfiCmMazars.ALPHA_C);

    double aT = mat.getMaterialValues(MazarsDamage.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsDamage.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsDamage.BETHA_T);
    double bC = mat.getMaterialValues(MazarsDamage.BETHA_C);
    double koT = mat.getMaterialValues(MazarsDamage.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsDamage) mat).getMaterialValues(MazarsDamage.KAPPA_0);
    double kcur = (Double) cv.get(SlfiCmMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      dSt = ((MazarsDamage) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamage) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamage) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamage) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      dSt = ((MazarsDamage) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamage) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamage) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamage) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    }

    cv.put(SlfiCmMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazars.SDAMAGE, curSDamage);
    cv.put(SlfiCmMazars.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }*/

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 17;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = SlfiCmMazars.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmMazars.SDAMAGE;
    labels[2] = SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMazars.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmMazars.SDAMAGE, 0.0);
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    previous.put(SlfiCmMazars.TDAMAGE, 0.0);

    previous.put(SlfiCmMazars.LOADING_FUNCTION, 0.0);
    double k0 = ((MazarsDamage) mat).getMaterialValues(MazarsDamage.KAPPA_0);
    previous.put(SlfiCmMazars.KAPPA, k0);
    
    previous.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(SlfiCmMazars.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmMazars.SDAMAGE, 0.0);
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    cv.put(SlfiCmMazars.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMazars.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmMazars.STRESS_TENSOR, strcv);
    cv.put(SlfiCmMazars.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmMazars.STRESS_EIGENVALUES, strcv);
    cv.put(SlfiCmMazars.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmMazars.ALPHA_T, 0.0);
    cv.put(SlfiCmMazars.ALPHA_C, 0.0);
    cv.put(SlfiCmMazars.D_ALPHA_T, 0.0);
    cv.put(SlfiCmMazars.D_ALPHA_C, 0.0);

    cv.put(SlfiCmMazars.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmMazars.KAPPA, k0);
    
    cv.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMazars.EQUIVALENT_STRAIN, cv.get(SlfiCmMazars.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMazars.SDAMAGE, cv.get(SlfiCmMazars.SDAMAGE));
    //previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(SlfiCmMazars.SDAMAGE)); //avaliar a melhor opção
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));//test
    previous.put(SlfiCmMazars.TDAMAGE, cv.get(SlfiCmMazars.TDAMAGE));
    previous.put(SlfiCmMazars.LOADING_FUNCTION, cv.get(SlfiCmMazars.LOADING_FUNCTION));
    previous.put(SlfiCmMazars.KAPPA, cv.get(SlfiCmMazars.KAPPA));
    previous.put(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMazars.HARDENING_SOFTENING_POTENTIAL));
  }

}