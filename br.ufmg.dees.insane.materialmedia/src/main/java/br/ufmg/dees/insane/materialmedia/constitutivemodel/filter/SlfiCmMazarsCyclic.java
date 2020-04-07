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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamageCyclic;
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
public class SlfiCmMazarsCyclic extends SlfiCmMazars implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_RELOAD = "STRAIN_RELOAD";
  
  public static final String LOADING_FUNCTION_POINT = "LOADING_FUNCTION_POINT";
  
  private double tol = 0.000000001;

  /** Constructs this Constitutive Model. */
  public SlfiCmMazarsCyclic() {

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
    double curEqvStrain = (Double) cv.get(SlfiCmMazarsCyclic.EQUIVALENT_STRAIN);
    // NEW
    double prevEqvStrain = (Double) previous.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    //
    double e0 = mat.getMaterialValues(MazarsDamageCyclic.E0);
    double curSDamage = (Double) cv.get(SlfiCmMazarsCyclic.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazarsCyclic.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMazarsCyclic.SDAMAGE);

    double dSt = 0.0;
    double dSc = 0.0;
    double dTt = 0.0;
    double dTc = 0.0;
    double alphaTs = (Double) cv.get(SlfiCmMazarsCyclic.ALPHA_T);
    double alphaCs = (Double) cv.get(SlfiCmMazarsCyclic.ALPHA_C);
    ((MazarsDamageCyclic) mat).setMaterialValues(MazarsDamageCyclic.ALPHA_TS, alphaTs);
    ((MazarsDamageCyclic) mat).setMaterialValues(MazarsDamageCyclic.ALPHA_CS, alphaCs);

    double aT = mat.getMaterialValues(MazarsDamageCyclic.ALPHA_T);
    double aC = mat.getMaterialValues(MazarsDamageCyclic.ALPHA_C);
    double bT = mat.getMaterialValues(MazarsDamageCyclic.BETHA_T);
    double bC = mat.getMaterialValues(MazarsDamageCyclic.BETHA_C);
    double koT = mat.getMaterialValues(MazarsDamageCyclic.KAPPA_0);
    double koC = koT;

    double k0 = ((MazarsDamageCyclic) mat).getMaterialValues(MazarsDamageCyclic.KAPPA_0);
    double kcur = (Double) cv.get(SlfiCmMazarsCyclic.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazarsCyclic.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazarsCyclic.LOADING_FUNCTION));
    // NEW
    cv.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, fp);
    //

    if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
      ((MazarsDamageCyclic) mat).setEps0(curEqvStrain);
      ((MazarsDamageCyclic) mat).setSigma0(curEqvStrain * e0);
      System.out.println("Elastic");
    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
      // Loading with damage
      System.out.println("Loading with damage");
      dSt = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
      // Unloading
      if (kcur > k0) {
        // Unloading with damage
        System.out.println("Unload - damage");
        curSDamage = ((MazarsDamageCyclic) mat).getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = ((MazarsDamageCyclic) mat).getAuxInelasticModulusUnload(curEqvStrain, kcur);        
        cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        // Unloading elastic
        System.out.println("Unload - elastic");
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      }
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol && Math.abs(prevEqvStrain) < Math.abs(curEqvStrain)) {
      // Reloading
      System.out.println("Reload");
      // NEW
      double reloadPrevEqvStrain = (Double) previous.get(SlfiCmMazarsCyclic.STRAIN_RELOAD);
      if (reloadPrevEqvStrain == 0.0) {
        curSDamage = ((MazarsDamageCyclic) mat).getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = ((MazarsDamageCyclic) mat).getAuxInelasticModulusUnload(curEqvStrain, kcur);
        
        cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        // HashMap<String, Double> inelasticLawValues = mat.getDamageLaw().getInelasticLawValues();
        cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, reloadPrevEqvStrain);
        curSDamage = ((MazarsDamageCyclic) mat).getAuxDamageReload(curEqvStrain, kcur);
        curTDamage = ((MazarsDamageCyclic) mat).getAuxInelasticModulusReload(curEqvStrain, kcur);
      }
    } else {
      dSt = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aT, bT, koT);
      dSc = ((MazarsDamageCyclic) mat).getDamageS(curEqvStrain, aC, bC, koC);
      dTt = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aT, bT, koT);
      dTc = ((MazarsDamageCyclic) mat).getDamageT(curEqvStrain, aC, bC, koC);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc; // (ver Alvares,1993 pag.52-diss. mestrado USP Sao Carlos)
    }

    cv.put(SlfiCmMazarsCyclic.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazarsCyclic.SDAMAGE, curSDamage);
    cv.put(SlfiCmMazarsCyclic.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMazarsCyclic.HARDENING_SOFTENING_POTENTIAL);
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
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = SlfiCmMazarsCyclic.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmMazarsCyclic.SDAMAGE;
    labels[2] = SlfiCmMazarsCyclic.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMazarsCyclic.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmMazarsCyclic.SDAMAGE, 0.0);
    previous.put(SlfiCmMazarsCyclic.TDAMAGE, 0.0);

    previous.put(SlfiCmMazarsCyclic.LOADING_FUNCTION, 0.0);
    double k0 = ((MazarsDamageCyclic) mat).getMaterialValues(MazarsDamageCyclic.KAPPA_0);
    previous.put(SlfiCmMazarsCyclic.KAPPA, k0);
    previous.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, 0.0); // NEW
    previous.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, 0.0); // NEW
    
    previous.put(SlfiCmMazarsCyclic.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(SlfiCmMazarsCyclic.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmMazarsCyclic.SDAMAGE, 0.0);
    cv.put(SlfiCmMazarsCyclic.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMazarsCyclic.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmMazarsCyclic.STRESS_TENSOR, strcv);
    cv.put(SlfiCmMazarsCyclic.STRAIN_EIGENVALUES, strcv);
    cv.put(SlfiCmMazarsCyclic.STRESS_EIGENVALUES, strcv);
    cv.put(SlfiCmMazarsCyclic.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

    cv.put(SlfiCmMazarsCyclic.ALPHA_T, 0.0);
    cv.put(SlfiCmMazarsCyclic.ALPHA_C, 0.0);
    cv.put(SlfiCmMazarsCyclic.D_ALPHA_T, 0.0);
    cv.put(SlfiCmMazarsCyclic.D_ALPHA_C, 0.0);

    cv.put(SlfiCmMazarsCyclic.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmMazarsCyclic.KAPPA, k0);
    cv.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, 0.0); // NEW
    cv.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, 0.0); // NEW
    
    cv.put(SlfiCmMazarsCyclic.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMazarsCyclic.EQUIVALENT_STRAIN, cv.get(SlfiCmMazarsCyclic.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMazarsCyclic.SDAMAGE, cv.get(SlfiCmMazarsCyclic.SDAMAGE));
    previous.put(SlfiCmMazarsCyclic.TDAMAGE, cv.get(SlfiCmMazarsCyclic.TDAMAGE));
    previous.put(SlfiCmMazarsCyclic.LOADING_FUNCTION, cv.get(SlfiCmMazarsCyclic.LOADING_FUNCTION));
    previous.put(SlfiCmMazarsCyclic.KAPPA, cv.get(SlfiCmMazarsCyclic.KAPPA));
    previous.put(SlfiCmMazarsCyclic.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMazarsCyclic.HARDENING_SOFTENING_POTENTIAL));
    previous.put(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT, cv.get(SlfiCmMazarsCyclic.LOADING_FUNCTION_POINT)); // NEW
    previous.put(SlfiCmMazarsCyclic.STRAIN_RELOAD, cv.get(SlfiCmMazarsCyclic.STRAIN_RELOAD)); // NEW
  }

}