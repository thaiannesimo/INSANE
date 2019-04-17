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
public class SlfiCmSiDamageMazarsCrackCSDA extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRAINS = "STRAINS";
  
  public static final String LOCAL_STRAINS = "LOCAL_STRAINS";

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  /** Constructs this Constitutive Model. */
  public SlfiCmSiDamageMazarsCrackCSDA() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strains = new Tensor(((Tensor) cv.get(SlfiCmSiDamageMazarsCrackCSDA.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strains));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = this.getPositiveStrainsEigenvalues((Tensor) cv.get(SlfiCmSiDamageMazarsCrackCSDA.STRAIN_EIGENVALUES));
    double eqvs = (Double) cv.get(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN);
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
    double dwdk = ((Double) cv.get(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE));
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
    e = (IVector) cv.get("LOCAL_STRAINS");
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.STRAIN_EIGENVALUES, strainEigenvalues);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSiDamageMazarsCrackCSDA.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmSiDamageMazarsCrackCSDA.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmSiDamageMazarsCrackCSDA.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSiDamageMazarsCrackCSDA.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSiDamageMazarsCrackCSDA.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSiDamageMazarsCrackCSDA.LOADING_FUNCTION));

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

    cv.put(SlfiCmSiDamageMazarsCrackCSDA.LOADING_FUNCTION, f);
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE, curSDamage);
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE, curTDamage);

    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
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
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE, new Double(0.0));

    previous.put(SlfiCmSiDamageMazarsCrackCSDA.LOADING_FUNCTION, new Double(0.0));
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.KAPPA, k0);

    cv.put(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.STRAIN_TENSOR, strcv);
    Tensor evC = new Tensor(2);
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.STRAIN_EIGENVALUES, evC);

    cv.put(SlfiCmSiDamageMazarsCrackCSDA.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmSiDamageMazarsCrackCSDA.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN, cv.get(SlfiCmSiDamageMazarsCrackCSDA.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE, cv.get(SlfiCmSiDamageMazarsCrackCSDA.SDAMAGE));
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE, cv.get(SlfiCmSiDamageMazarsCrackCSDA.TDAMAGE));
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.LOADING_FUNCTION, cv.get(SlfiCmSiDamageMazarsCrackCSDA.LOADING_FUNCTION));
    previous.put(SlfiCmSiDamageMazarsCrackCSDA.KAPPA, cv.get(SlfiCmSiDamageMazarsCrackCSDA.KAPPA));
  }

}