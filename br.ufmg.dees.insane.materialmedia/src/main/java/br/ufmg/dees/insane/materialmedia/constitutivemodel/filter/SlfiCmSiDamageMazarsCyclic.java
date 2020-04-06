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
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a standard isotropic damage proposed by de Borst using Mazars equivalent strain.<br>
 * See article: A unified framework for concrete damage and fractuire models including size effects by Rene de Borst and
 * Miguel A. Gutierrez, in International Journal of Fracture, vol 95, pp 261-277, 1999.
 * @author Samuel Silva Penna
 * @since 25/05/2010
 */
public class SlfiCmSiDamageMazarsCyclic extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAINS = "STRAINS";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmSiDamageMazarsCyclic() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strains = new Tensor(((Tensor) cv.get(SlfiCmSiDamageMazarsCyclic.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strains));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = this.getPositiveStrainsEigenvalues((Tensor) cv.get(SlfiCmSiDamageMazarsCyclic.STRAIN_EIGENVALUES));
    double eqvs = (Double) cv.get(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(strainEigenvalues.scale(1.0 / eqvs));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmSiDamageMazarsCyclic.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @return eqv strain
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
   * @param strainEigenvalues ev
   * @return tensor
   */
  private Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
    Tensor aux = new Tensor(2);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = strainEigenvalues.getElement(i, j);
        if (v > 0) {
          aux.setElement(i, j, v);
        } else {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_EIGENVALUES, strainEigenvalues);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, hspot);
    
    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSiDamageMazarsCyclic.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmSiDamageMazarsCyclic.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmSiDamageMazarsCyclic.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSiDamageMazarsCyclic.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSiDamageMazarsCyclic.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSiDamageMazarsCyclic.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSiDamageMazarsCyclic.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSiDamageMazarsCyclic.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION));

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
      //System.out.println("Loading/Unloading default case: SLFICMSIDamageMazars");
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION, f);
    cv.put(SlfiCmSiDamageMazarsCyclic.SDAMAGE, curSDamage);
    cv.put(SlfiCmSiDamageMazarsCyclic.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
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
    labels[0] = SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmSiDamageMazarsCyclic.SDAMAGE;
    labels[2] = SlfiCmSiDamageMazarsCyclic.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmSiDamageMazarsCyclic.SDAMAGE, 0.0);
    previous.put(SlfiCmSiDamageMazarsCyclic.TDAMAGE, 0.0);

    previous.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION, 0.0);
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmSiDamageMazarsCyclic.KAPPA, k0);

    cv.put(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmSiDamageMazarsCyclic.SDAMAGE, 0.0);
    cv.put(SlfiCmSiDamageMazarsCyclic.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_TENSOR, strcv);
    Tensor evC = new Tensor(2);
    cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_EIGENVALUES, evC);

    cv.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmSiDamageMazarsCyclic.KAPPA, k0);
    
    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN, cv.get(SlfiCmSiDamageMazarsCyclic.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSiDamageMazarsCyclic.SDAMAGE, cv.get(SlfiCmSiDamageMazarsCyclic.SDAMAGE));
    previous.put(SlfiCmSiDamageMazarsCyclic.TDAMAGE, cv.get(SlfiCmSiDamageMazarsCyclic.TDAMAGE));
    previous.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION, cv.get(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION));
    previous.put(SlfiCmSiDamageMazarsCyclic.KAPPA, cv.get(SlfiCmSiDamageMazarsCyclic.KAPPA));
  }

}