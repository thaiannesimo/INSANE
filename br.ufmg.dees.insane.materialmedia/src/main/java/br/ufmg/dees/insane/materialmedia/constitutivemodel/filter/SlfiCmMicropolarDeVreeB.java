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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMicropolarMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing a "de Vree" isotropic damage model for a micro-polar continuum.<br>
 * IT IS NOT VALID FOR A THREE-DIMENSIONAL PROBLEM.
 * @author Lapo Gori
 * @since May 2015
 */
public class SlfiCmMicropolarDeVreeB extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmMicropolarDeVreeB() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(generalizedStrainTensor)); // ijklDOTkl
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    /*
     * Generates the loading function potential, represented by a second-order tensor of dimension 6, composed as n = |
     * df/dgamma | | -------------------------- | | df/dkappa |
     */

    // The general strain tensor, second-order with dimension 6
    Tensor generalizedStrainTensor = (Tensor) cv.get(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR);

    double k = ((DeVreeMicropolarMaterial) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DeVreeMicropolarMaterial) mat).getMaterialValues(Material.POISSON);

    // The strain tensor and its deviatoric part
    Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
    Tensor gammaD = gamma.deviatoric();

    // The micro-curvature tensor and its deviatoric part
     Tensor kappa = generalizedStrainTensor.getMicropolarSubTensor(2);
     Tensor kappaD = kappa.deviatoric();

    // The trace of the strain and micro-curvature tensors
    double traceGamma = gamma.trace();
     double traceKappa = kappa.trace(); //It is zero for the plane problem
     double traceG = traceGamma + traceKappa;
//    double traceG = traceGamma;

    /*
     * The J2 invariants for the strain and micro-curvature tensors. They are calculated referring to a PLANE PROBLEM:
     * J2Gamma = 0.25 (gammaD . gammaD + gammaD . gammaDT) J2Kappa = 0.5 (kappaD . kappaD) J2 = J2Gamma + J2Kappa
     */
    Tensor taux1 = gammaD.ijdotij(gammaD).scale2(0.25);
    Tensor taux2 = gammaD.ijdotij(gammaD.transpose()).scale2(0.25);
    double j2Gamma = taux1.add2(taux2).getValue();
     double j2Kappa = ((kappaD.ijdotij(kappaD)).scale2(0.5)).getValue();
     double j2 = j2Gamma + j2Kappa;
//    double j2 = j2Gamma;

    Tensor n = new Tensor(2, 6);
    if (j2 != 0.0 && traceG != 0.0) { // Check if the J2 and the trace are different from zero

      /*
       * The derivatives of the J2 invariants. They are calculated referring to a PLANE PROBLEM: dJ2/dgamma = 0.5
       * (gammaD + gammaDT) dJ2/dkappa = kappaD
       */
      Tensor dJ2dgamma = (gammaD.add2(gammaD.transpose())).scale2(0.5);
       Tensor dJ2dkappa = kappaD;

      /*
       * The derivative of the loading function with respect to the strain tensor They are calculated referring to a
       * PLANE PROBLEM
       */
      double aux1 = (k - 1.0) / (2.0 * k * (1.0 - 2.0 * v));
      double aux2 = 1.0 / Math.sqrt(Math.pow((k - 1.0) * traceG / (1.0 - 2.0 * v), 2) + 12.0 * k * j2 / Math.pow(1.0 + v, 2));
      double aux3 = 2.0 * traceG * Math.pow((k - 1.0) / (1.0 - 2.0 * v), 2);
      double aux4 = 12.0 * k / Math.pow(1 + v, 2);
      Tensor aux5 = Tensor.secondOrdId(3).scale2(aux1);
      Tensor aux6 = Tensor.secondOrdId(3).scale2(aux3);
      Tensor aux7 = dJ2dgamma.scale2(aux4);
      Tensor dfdgamma = aux6.add2(aux7).scale2(aux2 / (4.0 * k)).add2(aux5);

      /*
       * The derivative of the loading function with respect to the micro-curvature tensor. Its calculated referring to
       * a PLANE PROBLEM
       */
//       Tensor dfdkappa = dJ2dkappa.scale2(aux2 * aux4 / (4.0 * k));
       Tensor aux8 = dJ2dkappa.scale2(aux4);
       Tensor dfdkappa = aux6.add2(aux8).scale2(aux2 / (4.0 * k)).add2(aux5);

      /*
       * Copy the tensors of the derivatives of the loading function with respect to the strain and micro-curvature and
       * compose the generalized derivative of the loading function.
       */
//       IMatrix nMat = new IMatrix(6, 6);
      n.setMicropolarSubTensor(dfdgamma, 1);
       n.setMicropolarSubTensor(dfdkappa, 2);

    }

    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMicropolarDeVreeB.TDAMAGE));
    h.setElement(0, 0, dwdk); // USING setValue.
    return h;
  }

  /**
   * Return the equivalent strain measure.
   * @param generalizedStrainTensor strain tensor
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  private double getEquivalentStrain(Tensor generalizedStrainTensor, AnalysisModel am, Material mat) {

    double k = ((DeVreeMicropolarMaterial) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DeVreeMicropolarMaterial) mat).getMaterialValues(Material.POISSON);

    // The strain tensor and its deviatoric part
    Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
    Tensor gammaD = gamma.deviatoric();

    // The micro-curvature tensor and its deviatoric part
     Tensor kappa = generalizedStrainTensor.getMicropolarSubTensor(2);
     Tensor kappaD = kappa.deviatoric();

    // The trace of the strain and micro-curvature tensors
    double traceGamma = gamma.trace();
     double traceKappa = kappa.trace(); //It is zero for the plane problem
     double traceG = traceGamma + traceKappa;
//    double traceG = traceGamma;

    /*
     * The J2 invariants for the strain and micro-curvature tensors. They are calculated referring to a PLANE PROBLEM:
     * J2Gamma = 0.25 (gammaD . gammaD + gammaD . gammaDT) J2Kappa = 0.5 (kappaD . kappaD) J2 = J2Gamma + J2Kappa
     */
    Tensor taux1 = gammaD.ijdotij(gammaD).scale2(0.25);
    Tensor taux2 = gammaD.ijdotij(gammaD.transpose()).scale2(0.25);
    double j2Gamma = taux1.add2(taux2).getValue();
     double j2Kappa = ((kappaD.ijdotij(kappaD)).scale2(0.5)).getValue();
     double j2 = j2Gamma + j2Kappa;
//    double j2 = j2Gamma;

    // The equivalent strain measure
    double aux1 = (k - 1.0) / (2.0 * k * (1.0 - 2.0 * v));
    double aux2 = Math.sqrt(Math.pow((k - 1.0) * traceG / (1.0 - 2.0 * v), 2) + 12.0 * k * j2 / Math.pow(1.0 + v, 2));
    double eqStrain = aux1 * traceG + aux2 / (2.0 * k);

    return eqStrain;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    // strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    generalizedStrainTensor.setTensor(am.getInternalVariablesTensor(e, mat.getPs()));
    cv.put(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor, am, mat);
    cv.put(SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMicropolarDeVreeB.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmMicropolarDeVreeB.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmMicropolarDeVreeB.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMicropolarDeVreeB.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMicropolarDeVreeB.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMicropolarDeVreeB.SDAMAGE);

    double k0 = ((DeVreeMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMicropolarDeVreeB.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMicropolarDeVreeB.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMicropolarDeVreeB.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((DeVreeMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeVreeMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((DeVreeMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeVreeMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      curSDamage = ((DeVreeMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DeVreeMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmMicropolarDeVreeB.LOADING_FUNCTION, f);
    cv.put(SlfiCmMicropolarDeVreeB.SDAMAGE, curSDamage);
    cv.put(SlfiCmMicropolarDeVreeB.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmMicropolarDeVreeB.SDAMAGE;
    labels[2] = SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMicropolarDeVreeB.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMicropolarDeVreeB.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 6);
    previous.put(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR, strp);
    previous.put(SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SlfiCmMicropolarDeVreeB.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((DeVreeMicropolarMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmMicropolarDeVreeB.KAPPA, k0);

    cv.put(SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMicropolarDeVreeB.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMicropolarDeVreeB.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 6);
    cv.put(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMicropolarDeVreeB.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMicropolarDeVreeB.KAPPA, k0);

    cv.put(SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN, cv.get(SlfiCmMicropolarDeVreeB.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMicropolarDeVreeB.SDAMAGE, cv.get(SlfiCmMicropolarDeVreeB.SDAMAGE));
    previous.put(SlfiCmMicropolarDeVreeB.TDAMAGE, cv.get(SlfiCmMicropolarDeVreeB.TDAMAGE));
    previous.put(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmMicropolarDeVreeB.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmMicropolarDeVreeB.LOADING_FUNCTION, cv.get(SlfiCmMicropolarDeVreeB.LOADING_FUNCTION));
    previous.put(SlfiCmMicropolarDeVreeB.KAPPA, cv.get(SlfiCmMicropolarDeVreeB.KAPPA));
    previous.put(SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMicropolarDeVreeB.HARDENING_SOFTENING_POTENTIAL));
  }

}