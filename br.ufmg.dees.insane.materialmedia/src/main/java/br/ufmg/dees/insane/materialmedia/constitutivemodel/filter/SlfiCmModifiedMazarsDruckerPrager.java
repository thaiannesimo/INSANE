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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMisesDruckerPragerMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents an isotropic Mazars-Drucker-Prager constitutive model.
 * @author Rodrigo Garcia Ribeiro
 * @since 04/09/2018
 */
public class SlfiCmModifiedMazarsDruckerPrager extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmModifiedMazarsDruckerPrager() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strains = new Tensor(((Tensor) cv.get(SlfiCmSiDamageMazars.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strains));
    m.scale(-1.0);
    return m;
  }

  // editado a partir daqui por Rodrigo Garcia

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = (Tensor) cv.get(SlfiCmModifiedMazarsDruckerPrager.STRAIN_TENSOR);
    Tensor strainEigenvalues = (Tensor) cv.get(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVALUES);
    Tensor pEv = this.getPositiveStrainsEigenvalues(strainEigenvalues);
    IMatrix eigenVectors = (IMatrix) cv.get(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVECTORS);
    double eqvs = this.getMazarsEquivalentStrain(strainEigenvalues);
    Tensor n;
    if (eqvs != 0) {
      Tensor rot = new Tensor(2);
      IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
      l.transpose();
      IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
      rot.setTensor(am.getActiveInternalVariablesTensor(eg));

      double k = mat.getMaterialValues(MazarsMisesDruckerPragerMaterial.K);
      double x = -strainTensor.trace();
      double heaviside = 0.0;
      if (x >= 0.0) {
        heaviside = 1.0;
      } else {
        heaviside = 0.0;
      }
      double c = 1.0 / eqvs;
      n = rot.scale(c).add2(Tensor.secondOrdId().scale(k).scale(heaviside));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * 
   * @param strainTensor strain.
   * @return eqv strain.
   */
  protected double getEquivalentStrain(Tensor strainTensor, Material mat, HashMap<Object, Object> cv) {
    double es = this.getMazarsEquivalentStrain(strainTensor);
    double k = mat.getMaterialValues(MazarsMisesDruckerPragerMaterial.K);
    Tensor strainEigenvalues = (Tensor) cv.get(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVALUES);
    Tensor negativeEigenvalues = new Tensor(2);
    negativeEigenvalues = getNegativeStrainsEigenvalues(strainEigenvalues);
    double eq = es + k * negativeEigenvalues.trace();
    return eq;
  }

  protected double getMazarsEquivalentStrain(Tensor strainTensor) {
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

    double eq = Math.sqrt(es);
    return eq;
  }

  /**
   * getPositiveStrainsEigenvalues.
   * 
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

  protected Tensor getNegativeStrainsEigenvalues(Tensor strainEigenvalues) {
    Tensor aux = new Tensor(strainEigenvalues);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = strainEigenvalues.getElement(i, j);
        if (v > 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  /**
   * getDecomposedStress.
   * 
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
   * 
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaTension(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }

    return alphaT;
  }

  /**
   * getAlphaTensioTangent.
   * 
   * @param tStrains tesnion strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaTensioTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaT = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN);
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
   * 
   * @param tStrains tensor
   * @param cStrains tensor
   * @param cv cv
   * @return weight
   */
  protected double getAlphaCompression(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    double alphaC = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN);
    if (eqvs != 0) {
      for (int i = 0; i < 3; i++) {
        alphaC += h.getElement(i) * (cStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
      }
    }
    return alphaC;
  }

  /**
   * getAlphaCompressionTangent.
   * 
   * @param tStrains tension strains
   * @param cStrains compression strains
   * @param cv cv
   * @return alpha
   */
  protected double getAlphaCompressionTangent(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES));
    for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
      if (strainEigenvalues.getTensor().getElement(i, i) < 0) {
        strainEigenvalues.getTensor().setElement(i, i, 0);
      }
    }

    double alphaTt = 0.0;
    IVector h = this.getActivationVector(tStrains, cStrains);
    double eqvs = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN);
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
   * 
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
    IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    strainTensor.setTensor(acv);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues, mat, cv);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDruckerPrager.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmModifiedMazarsDruckerPrager.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmModifiedMazarsDruckerPrager.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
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
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE);

    double k0 = ((MazarsMisesDruckerPragerMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.KAPPA);
    double kprev = (Double) previous.get(SlfiCmModifiedMazarsDruckerPrager.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmModifiedMazarsDruckerPrager.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((MazarsMisesDruckerPragerMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsMisesDruckerPragerMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((MazarsMisesDruckerPragerMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsMisesDruckerPragerMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      System.out.println("Loading/Unloading default case: SlfiCmMazarsDruckerPrager");
      curSDamage = ((MazarsMisesDruckerPragerMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsMisesDruckerPragerMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmModifiedMazarsDruckerPrager.LOADING_FUNCTION, f);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE, curSDamage);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmModifiedMazarsDruckerPrager.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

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
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE, new Double(0.0));

    previous.put(SlfiCmModifiedMazarsDruckerPrager.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsMisesDruckerPragerMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmModifiedMazarsDruckerPrager.KAPPA, k0);

    cv.put(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE, new Double(0.0));
    cv.put(SlfiCmModifiedMazarsDruckerPrager.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmModifiedMazarsDruckerPrager.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmModifiedMazarsDruckerPrager.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmModifiedMazarsDruckerPrager.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN, cv.get(SlfiCmModifiedMazarsDruckerPrager.EQUIVALENT_STRAIN));
    previous.put(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE, cv.get(SlfiCmModifiedMazarsDruckerPrager.SDAMAGE));
    previous.put(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE, cv.get(SlfiCmModifiedMazarsDruckerPrager.TDAMAGE));
    previous.put(SlfiCmModifiedMazarsDruckerPrager.LOADING_FUNCTION, cv.get(SlfiCmModifiedMazarsDruckerPrager.LOADING_FUNCTION));
    previous.put(SlfiCmModifiedMazarsDruckerPrager.KAPPA, cv.get(SlfiCmModifiedMazarsDruckerPrager.KAPPA));
  }

}