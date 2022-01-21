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
 * This class represents an isotropic Mazars-Mises-Drucker-Prager constitutive
 * model. '
 * 
 * @author Rodrigo Garcia Ribeiro
 * @since 04/09/2018
 */
public class SlfiCmMazarsMisesDruckerPrager extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmMazarsMisesDruckerPrager() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strains = new Tensor(((Tensor) cv.get(SlfiCmSiDamageMazars.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strains));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = (Tensor) cv.get(SlfiCmMazarsMisesDruckerPrager.STRAIN_TENSOR);
    Tensor strainEigenvalues = (Tensor) cv.get(SlfiCmMazarsMisesDruckerPrager.STRAIN_EIGENVALUES);
    Tensor pEv = this.getPositiveStrainsEigenvalues(strainEigenvalues);
    IMatrix eigenVectors = (IMatrix) cv.get(SlfiCmMazarsMisesDruckerPrager.STRAIN_EIGENVECTORS);
    double eqvs = this.getMazarsEquivalentStrain(strainEigenvalues);
    Tensor n;
    if (eqvs != 0) {
      Tensor rot = new Tensor(2);
      IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
      l.transpose();
      IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
      rot.setTensor(am.getActiveInternalVariablesTensor(eg));
      Tensor deviatoricSecondInvariant = new Tensor(0);
      deviatoricSecondInvariant = strainTensor.deviatoric().ijdotij(strainTensor.deviatoric()).scale(0.5);
      double j2 = deviatoricSecondInvariant.getElement(0, 0);
      double k = mat.getMaterialValues(MazarsMisesDruckerPragerMaterial.K);
      double cte = (1.0 / (2.0 * Math.sqrt(2.0 * j2)));
      double c = 1.0 / eqvs;
      Tensor e = new Tensor(2);
      e = strainTensor.sub3(Tensor.secondOrdId().scale((1.0 / 3.0) * strainTensor.trace()));
      n = rot.scale(c).add2(Tensor.secondOrdId().scale(k)).add2(e.scale(cte));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMazarsMisesDruckerPrager.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * 
   * @param strainTensor strain.
   * @return eqv strain.
   */
  protected double getEquivalentStrain(Tensor strainTensor, Material mat) {
    double es = this.getMazarsEquivalentStrain(strainTensor);
    Tensor deviatoricSecondInvariant = new Tensor(0);
    deviatoricSecondInvariant = strainTensor.deviatoric().ijdotij(strainTensor.deviatoric()).scale(0.5);
    double j2 = deviatoricSecondInvariant.getElement(0, 0);
    double k = mat.getMaterialValues(MazarsMisesDruckerPragerMaterial.K);
    double eq = es + strainTensor.trace() * k + (1.0 / Math.sqrt(2) * (Math.sqrt(j2)));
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
    double eqvs = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN);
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
    double eqvs = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN);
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
    double eqvs = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN);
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
    double eqvs = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN);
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
    cv.put(SlfiCmMazarsMisesDruckerPrager.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmMazarsMisesDruckerPrager.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmMazarsMisesDruckerPrager.STRAIN_EIGENVECTORS, eigenvectors);

    double eqvs = this.getEquivalentStrain(strainEigenvalues, mat);
    cv.put(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMazarsMisesDruckerPrager.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMazarsMisesDruckerPrager.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMazarsMisesDruckerPrager.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMazarsMisesDruckerPrager.SDAMAGE);

    double k0 = ((MazarsMisesDruckerPragerMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazarsMisesDruckerPrager.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazarsMisesDruckerPrager.LOADING_FUNCTION));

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

    cv.put(SlfiCmMazarsMisesDruckerPrager.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazarsMisesDruckerPrager.SDAMAGE, curSDamage);
    cv.put(SlfiCmMazarsMisesDruckerPrager.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMazarsMisesDruckerPrager.HARDENING_SOFTENING_POTENTIAL);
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
    labels[0] = SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN; //"EquivalentStrain";
    labels[1] = SlfiCmMazarsMisesDruckerPrager.SDAMAGE; //"Damage";
    labels[2] = SlfiCmMazarsMisesDruckerPrager.HARDENING_SOFTENING_POTENTIAL; //"HardeningSofteningPotential";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMazarsMisesDruckerPrager.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMazarsMisesDruckerPrager.TDAMAGE, new Double(0.0));

    previous.put(SlfiCmMazarsMisesDruckerPrager.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsMisesDruckerPragerMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmMazarsMisesDruckerPrager.KAPPA, k0);

    cv.put(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMazarsMisesDruckerPrager.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMazarsMisesDruckerPrager.TDAMAGE, new Double(0.0));
    cv.put(SlfiCmModifiedMazarsDruckerPrager.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMazarsMisesDruckerPrager.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmMazarsMisesDruckerPrager.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmMazarsMisesDruckerPrager.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmMazarsMisesDruckerPrager.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMazarsMisesDruckerPrager.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN, cv.get(SlfiCmMazarsMisesDruckerPrager.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMazarsMisesDruckerPrager.SDAMAGE, cv.get(SlfiCmMazarsMisesDruckerPrager.SDAMAGE));
    previous.put(SlfiCmMazarsMisesDruckerPrager.TDAMAGE, cv.get(SlfiCmMazarsMisesDruckerPrager.TDAMAGE));
    previous.put(SlfiCmMazarsMisesDruckerPrager.LOADING_FUNCTION, cv.get(SlfiCmMazarsMisesDruckerPrager.LOADING_FUNCTION));
    previous.put(SlfiCmMazarsMisesDruckerPrager.KAPPA, cv.get(SlfiCmMazarsMisesDruckerPrager.KAPPA));
  }

}