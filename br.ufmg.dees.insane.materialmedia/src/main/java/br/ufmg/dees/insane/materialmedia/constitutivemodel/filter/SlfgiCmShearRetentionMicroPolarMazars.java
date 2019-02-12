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
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;


/**
 * A micropolar scalar damage model with shear retention factor.
 * @author Lapo Gori
 * @since january 2019
 *
 */
public class SlfgiCmShearRetentionMicroPolarMazars extends SlfGeneralIsotropicConstitutiveModelFilter {


  private static final long serialVersionUID = 1L;
  

  public static final String SYM_STRAIN_EIGENVALUES = "SYM_STRAIN_EIGENVALUES";
  public static final String SYM_STRAIN_EIGENVECTORS = "SYM_STRAIN_EIGENVECTORS";
  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  public static final String GENERALIZED_STRESS_TENSOR = "GENERALIZED_STRESS_TENSOR";
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  @Override
  public Tensor getSecantDegradation(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    
    //Initially isotropic plane stress only!
    
    //Material parameters
    double youngMod = mat.getPs().getElement(0, 0);
    double shearMod = mat.getPs().getElement(3, 3);
    double poisson = mat.getPs().getElement(0, 1);
    double cosseratShear = mat.getPs().getElement(3, 1);
    
    double k = youngMod / (1.0 - poisson * poisson);
    
    //Retention factors
    double shearRet = 1.0;
//    double eqvs = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN);
//    double refDef = 0.00014125;
//    double shearRet = eqvs / refDef;
//    if (shearRet > 1.0) {
//      shearRet = 1.0;
//    }
//    System.out.println(shearRet);
//    double microRotationRet = 1.0;
    double eqvs = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN);
    double refDef = 0.000565;
    double microRotationRet = eqvs / refDef;
    if (microRotationRet > 1.0) {
      microRotationRet = 1.0;
    }
    
    
   
    // The generalized direction of degradation  
    Tensor secantDegradationTensor = new Tensor(4, 6);
    
    secantDegradationTensor.setValue(1, 1, 1, 1, -k);
    secantDegradationTensor.setValue(1, 1, 2, 2, -poisson * k);
    secantDegradationTensor.setValue(1, 2, 1, 2, -shearRet * (shearMod + cosseratShear));
    secantDegradationTensor.setValue(1, 2, 2, 1, -shearRet * (shearMod - cosseratShear));
    secantDegradationTensor.setValue(2, 1, 1, 2, -shearRet * (shearMod - cosseratShear));
    secantDegradationTensor.setValue(2, 1, 2, 1, -shearRet * (shearMod + cosseratShear));
    secantDegradationTensor.setValue(2, 2, 2, 2, -k);
    secantDegradationTensor.setValue(2, 2, 1, 1, -poisson * k);
    secantDegradationTensor.setValue(4, 6, 4, 6, -2.0 * shearMod * microRotationRet);
    secantDegradationTensor.setValue(5, 6, 5, 6, -2.0 * shearMod * microRotationRet);

    return secantDegradationTensor;
  }

  @Override
  public double getIsotropicScalingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double damage = (Double) cv.get(SlfConstitutiveModelFilter.SDAMAGE);
    return damage;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    /*
     * The representation of the symmetric part of the strain tensor gamma in its local principal system
     */
    Tensor symGammaEigVal = (Tensor) cv.get(SlfgiCmShearRetentionMicroPolarMazars.SYM_STRAIN_EIGENVALUES);

    /*
     * The positive part of the previous tensor
     */
    Tensor pEv = this.getPositiveStrainsEigenvalues(symGammaEigVal);
    IMatrix symGammaEigVec = (IMatrix) cv.get(SlfgiCmShearRetentionMicroPolarMazars.SYM_STRAIN_EIGENVECTORS);

    double eqvs = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN);
    Tensor n = new Tensor(2, 6);

    if (eqvs != 0) {
      double c = 1.0 / eqvs;

      /*
       * The transformation matrix associated to the local system of the symmetric part of the strain tensor.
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
    }

    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * Return the equivalent strain. For this filter, it is represented by a Mazars-like equivalent deformation. Such
   * measure of deformation makes only use of the symmetric part of the strain tensor.
   * @param t The principal representation of the symmetric part of the strain tensor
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

  /**
   * Returns the positive part of the eigenvalues.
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

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    // The generalized strain tensor
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    generalizedStrainTensor.setTensor(acv);
    cv.put(SlfGeneralIsotropicConstitutiveModelFilter.STRAIN_TENSOR, generalizedStrainTensor);

    // Eigenvalues decomposition of the strain tensor gamma
    Tensor symGammaEigVal = new Tensor(2, 3);
    IMatrix gammaMatrix = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 1).getTensor();
    IMatrix symGammaMatrix = (gammaMatrix.add2(gammaMatrix.transpose3())).scale2(0.5);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(symGammaMatrix);
    IMatrix values = r3.getD();
    symGammaEigVal.setTensor(values);
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.SYM_STRAIN_EIGENVALUES, symGammaEigVal);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.SYM_STRAIN_EIGENVECTORS, eigenvectors);

    // Equivalent strain
    double eqvs = this.getEquivalentStrain(symGammaEigVal);
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN, eqvs);
    
    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfgiCmShearRetentionMicroPolarMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfgiCmShearRetentionMicroPolarMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfgiCmShearRetentionMicroPolarMazars.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.KAPPA);
    double kprev = (Double) previous.get(SlfgiCmShearRetentionMicroPolarMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfgiCmShearRetentionMicroPolarMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      System.out.println("Loading/Unloading default case: SlfgiCmShearRetentionMicroPolarMazars");
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfgiCmShearRetentionMicroPolarMazars.LOADING_FUNCTION, f);
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE, curSDamage);
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfgiCmShearRetentionMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL);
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
    String[] labels = new String[3];
    labels[0] = SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN;
    labels[1] = SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE;
    labels[2] = SlfgiCmShearRetentionMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE, new Double(0.0));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE, new Double(0.0));

    previous.put(SlfgiCmShearRetentionMicroPolarMazars.LOADING_FUNCTION, new Double(0.0));
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.KAPPA, k0);

    cv.put(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE, new Double(0.0));
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE, new Double(0.0));
    previous.put(SlfGeneralIsotropicConstitutiveModelFilter.STRAIN_TENSOR, new Tensor(2, 6));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.SYM_STRAIN_EIGENVALUES, new Tensor(2, 3));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.STRESS_EIGENVALUES, new Tensor(2, 3));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.SYM_STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfgiCmShearRetentionMicroPolarMazars.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.KAPPA, k0);
    
    cv.put(SlfgiCmShearRetentionMicroPolarMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN, cv.get(SlfgiCmShearRetentionMicroPolarMazars.EQUIVALENT_STRAIN));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE, cv.get(SlfgiCmShearRetentionMicroPolarMazars.SDAMAGE));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE, cv.get(SlfgiCmShearRetentionMicroPolarMazars.TDAMAGE));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.LOADING_FUNCTION, cv.get(SlfgiCmShearRetentionMicroPolarMazars.LOADING_FUNCTION));
    previous.put(SlfgiCmShearRetentionMicroPolarMazars.KAPPA, cv.get(SlfgiCmShearRetentionMicroPolarMazars.KAPPA));
  }
}
