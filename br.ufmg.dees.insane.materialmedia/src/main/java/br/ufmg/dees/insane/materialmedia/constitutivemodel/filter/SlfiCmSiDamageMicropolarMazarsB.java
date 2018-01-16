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

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extention to the micropolar theory of the simplified Mazars scalar damage model (Mazars
 * damage model of Rene de Borst and Miguel A. Gutierrez, in International Journal of Fracture, vol 95, pp 261-277,
 * 1999).<br>
 * For the model "B", both the symmetric part of the strain tensor and the micro-curvature tensor are used for the
 * evaluation of the equivalent deformation.
 * @author Lapo Gori
 * @since July 2016
 */
public class SlfiCmSiDamageMicropolarMazarsB extends IsotropicConstitutiveModelFilter implements Serializable {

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

  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String GENERALIZED_STRESS_TENSOR = "GENERALIZED_STRESS_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /**
   * Constructor.
   */
  public SlfiCmSiDamageMicropolarMazarsB() {
    // TODO Auto-generated constructor stub
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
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
    double dwdk = ((Double) cv.get(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE));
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
    cv.put(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    // Eigenvalues decomposition of the strain tensor gamma
    Tensor symGammaEigVal = new Tensor(2, 3);
    IMatrix gammaMatrix = ((GeneralizedContinuum) am).getSubTensor(generalizedStrainTensor, 1).getTensor();
    IMatrix symGammaMatrix = (gammaMatrix.add2(gammaMatrix.transpose3())).scale2(0.5);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(symGammaMatrix);
    IMatrix values = r3.getD();
    symGammaEigVal.setTensor(values);
    cv.put(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, symGammaEigVal);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, eigenvectors);

    // Equivalent strain
    Tensor aux = new Tensor(2, 6);
    aux.setTensor(generalizedStrainTensor.getTensor());
    ((GeneralizedContinuum) am).setSubTensor(aux, symGammaEigVal, 1);
    double eqvs = this.getEquivalentStrain(aux, am);
    cv.put(SlfiCmMicropolarMazarsB.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    double hspot = this.getHardeningSofteningPotential(am, mat, cv).getValue();
    cv.put(SlfiCmSiDamageMicropolarMazarsB.HARDENING_SOFTENING_POTENTIAL, hspot);
    
    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSiDamageMicropolarMazarsB.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmSiDamageMicropolarMazarsB.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmSiDamageMicropolarMazarsB.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmSiDamageMicropolarMazarsB.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSiDamageMicropolarMazarsB.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSiDamageMicropolarMazarsB.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSiDamageMicropolarMazarsB.LOADING_FUNCTION));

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
      System.out.println("Loading/Unloading default case: SLFICMSIDamageMicropolarMazarsA");
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmSiDamageMicropolarMazarsB.LOADING_FUNCTION, f);
    cv.put(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE, curSDamage);
    cv.put(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmSiDamageMicropolarMazarsB.HARDENING_SOFTENING_POTENTIAL);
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
    labels[0] = SlfiCmSiDamageMicropolarMazarsB.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmSiDamageMicropolarMazarsB.SDAMAGE;
    labels[2] = SlfiCmSiDamageMicropolarMazarsB.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSiDamageMicropolarMazarsB.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE, new Double(0.0));

    previous.put(SlfiCmSiDamageMicropolarMazarsB.LOADING_FUNCTION, new Double(0.0));
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmSiDamageMicropolarMazarsB.KAPPA, k0);

    cv.put(SlfiCmSiDamageMicropolarMazarsB.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE, new Double(0.0));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, new Tensor(2, 6));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, new Tensor(2, 6));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, new Tensor(2, 3));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.STRESS_EIGENVALUES, new Tensor(2, 3));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, new IMatrix(3, 3));
    
    cv.put(SlfiCmSiDamageMicropolarMazarsB.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(SlfiCmSiDamageMicropolarMazarsB.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmSiDamageMicropolarMazarsB.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSiDamageMicropolarMazarsB.EQUIVALENT_STRAIN, cv.get(SlfiCmSiDamageMicropolarMazarsB.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE, cv.get(SlfiCmSiDamageMicropolarMazarsB.SDAMAGE));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE, cv.get(SlfiCmSiDamageMicropolarMazarsB.TDAMAGE));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVALUES, cv.get(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVALUES));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS, cv.get(SlfiCmSiDamageMicropolarMazarsB.SYM_STRAIN_EIGENVECTORS));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.STRESS_EIGENVALUES, cv.get(SlfiCmSiDamageMicropolarMazarsB.STRESS_EIGENVALUES));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRESS_TENSOR, cv.get(SlfiCmSiDamageMicropolarMazarsB.GENERALIZED_STRESS_TENSOR));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.LOADING_FUNCTION, cv.get(SlfiCmSiDamageMicropolarMazarsB.LOADING_FUNCTION));
    previous.put(SlfiCmSiDamageMicropolarMazarsB.KAPPA, cv.get(SlfiCmSiDamageMicropolarMazarsB.KAPPA));

  }

}