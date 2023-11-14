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
public class SlfiCmSiDamageMazars extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAINS = "STRAINS";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  private double tol = 0.000000001;
  
  /** Constructs this Constitutive Model. */
  public SlfiCmSiDamageMazars() {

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
    Tensor strainEigenvalues = this.getPositiveStrainsEigenvalues((Tensor) cv.get(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES));
    double eqvs = (Double) cv.get(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN);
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
    double dwdk = ((Double) cv.get(SlfiCmSiDamageMazars.TDAMAGE));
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
    cv.put(SlfiCmSiDamageMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES, strainEigenvalues);
       
    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, hspot);
    
    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSiDamageMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmSiDamageMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmSiDamageMazars.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSiDamageMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSiDamageMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSiDamageMazars.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSiDamageMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSiDamageMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSiDamageMazars.LOADING_FUNCTION));

    if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol) {
      // Elastic behavior
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
      // Loading with damage
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      //System.out.println("Loading/Unloading default case: SLFICMSIDamageMazars");
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmSiDamageMazars.SDAMAGE, curSDamage);
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, curSDamage);//test
    cv.put(SlfiCmSiDamageMazars.TDAMAGE, curTDamage);

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
    
    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[2] = (Double) cv.get(SlfiCmSiDamageMazars.HARDENING_SOFTENING_POTENTIAL);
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
    String[] labels = new String[2];
    labels[0] = SlfiCmSiDamageMazars.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmSiDamageMazars.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }
 
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getDamageVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = SlfiCmSiDamageMazars.SDAMAGE;
    return labels;
  }
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmSiDamageMazars.SDAMAGE, 0.0);
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    previous.put(SlfiCmSiDamageMazars.TDAMAGE, 0.0);

    previous.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, 0.0);
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmSiDamageMazars.KAPPA, k0);

    cv.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmSiDamageMazars.SDAMAGE, 0.0);
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    cv.put(SlfiCmSiDamageMazars.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSiDamageMazars.STRAIN_TENSOR, strcv);
    Tensor evC = new Tensor(2);
    cv.put(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES, evC);

    cv.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmSiDamageMazars.KAPPA, k0);
    
    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, cv.get(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSiDamageMazars.SDAMAGE, cv.get(SlfiCmSiDamageMazars.SDAMAGE));
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));//test
    previous.put(SlfiCmSiDamageMazars.TDAMAGE, cv.get(SlfiCmSiDamageMazars.TDAMAGE));
    previous.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, cv.get(SlfiCmSiDamageMazars.LOADING_FUNCTION));
    previous.put(SlfiCmSiDamageMazars.KAPPA, cv.get(SlfiCmSiDamageMazars.KAPPA));
  }

}