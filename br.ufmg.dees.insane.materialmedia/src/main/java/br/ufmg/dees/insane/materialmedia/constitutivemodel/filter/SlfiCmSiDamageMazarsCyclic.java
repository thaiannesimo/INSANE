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
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a standard isotropic damage proposed by de Borst using Mazars equivalent strain.<br>
 * See article: A unified framework for concrete damage and fractuire models including size effects by Rene de Borst and
 * Miguel A. Gutierrez, in International Journal of Fracture, vol 95, pp 261-277, 1999.
 * @author Bruna Caroline and Lívia Ramos
 * @since 219/04/2020
 */
public class SlfiCmSiDamageMazarsCyclic extends SlfiCmSiDamageMazars implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Strain on the reload point. */
  public static final String STRAIN_RELOAD = "STRAIN_RELOAD";
  
  /** Loading function rate. */
  public static final String LOADING_FUNCTION_POINT = "LOADING_FUNCTION_POINT";
  
  private double tol = 0.000000001;
  
  /** Constructs this Constitutive Model. */
  public SlfiCmSiDamageMazarsCyclic() {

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
    // NEW
    double prevEqvStrain = (Double) previous.get(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN);
    //
    double curSDamage = (Double) cv.get(SlfiCmSiDamageMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSiDamageMazars.TDAMAGE);
    //double prevSDamage = (Double) previous.get(SlfiCmSiDamageMazars.SDAMAGE);
    
    IVector prevConsVar = (IVector) cv.get(Degeneration.CONSTITUTIVE_VARIABLES);
    double prevSDamage = prevConsVar.getElement(1);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSiDamageMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSiDamageMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSiDamageMazars.LOADING_FUNCTION));
    // NEW
    cv.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION_POINT, fp);
    if(mat.getDamageLaw().getInelasticLawValues() == null) {
      HashMap<String, Double> inelasticLawValues = new HashMap<String, Double>();
      mat.getDamageLaw().setInelasticLawValues(inelasticLawValues);
    }
    //
    
    double[] consVar = new double[3];
    consVar[1] = prevSDamage;
    
    if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol) {
      // Elastic behavior
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
      System.out.println("Elastic");
      if (curSDamage > prevSDamage) {
        consVar[1] = curSDamage;
      }
    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
      // Loading with damage
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
      if (curSDamage > prevSDamage) {
        consVar[1] = curSDamage;
      }
      System.out.println("Loading with damage");
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
      // NEW
      if (kcur > k0) {
        // Unloading with damage
        System.out.println("Unload - damage");
        curSDamage = mat.getDamageLaw().getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusUnload(curEqvStrain, kcur);
        
        cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        // Unloading elastic
        System.out.println("Unload - elastic");
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      }
      //
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol && Math.abs(prevEqvStrain) < Math.abs(curEqvStrain)) {
      // Reloading
      System.out.println("Reload");
      // NEW
      double reloadPrevEqvStrain = (Double) previous.get(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD);
      if (reloadPrevEqvStrain == 0.0) {
        curSDamage = mat.getDamageLaw().getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusUnload(curEqvStrain, kcur);
          
        cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        mat.getDamageLaw().getInelasticLawValues().put(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD, reloadPrevEqvStrain);
        curSDamage = mat.getDamageLaw().getAuxDamageReload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusReload(curEqvStrain, kcur);
      }
    //
    } else {
      System.out.println("Other");
      curSDamage = ((Damageable) mat).getDamage(curEqvStrain);
      curTDamage = ((Damageable) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmSiDamageMazars.SDAMAGE, curSDamage);
    cv.put(SlfiCmSiDamageMazars.TDAMAGE, curTDamage);

    consVar[0] = curEqvStrain;
    consVar[2] = (Double) cv.get(SlfiCmSiDamageMazars.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmSiDamageMazars.SDAMAGE, 0.0);
    previous.put(SlfiCmSiDamageMazars.TDAMAGE, 0.0);
    
    previous.put(SlfiCmSiDamageMazars.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, 0.0);
    previous.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION_POINT, 0.0);
    previous.put(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD, 0.0);
    
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmSiDamageMazars.KAPPA, k0);

    cv.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmSiDamageMazars.SDAMAGE, 0.0);
    cv.put(SlfiCmSiDamageMazars.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSiDamageMazars.STRAIN_TENSOR, strcv);
    Tensor evC = new Tensor(2);
    cv.put(SlfiCmSiDamageMazars.STRAIN_EIGENVALUES, evC);

    cv.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION_POINT, 0.0);
    cv.put(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD, 0.0);    
    cv.put(SlfiCmSiDamageMazars.KAPPA, k0);
    
    cv.put(SlfiCmSiDamageMazars.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN, cv.get(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSiDamageMazars.SDAMAGE, cv.get(SlfiCmSiDamageMazars.SDAMAGE));
    previous.put(SlfiCmSiDamageMazars.TDAMAGE, cv.get(SlfiCmSiDamageMazars.TDAMAGE));
    previous.put(SlfiCmSiDamageMazars.LOADING_FUNCTION, cv.get(SlfiCmSiDamageMazars.LOADING_FUNCTION));
    previous.put(SlfiCmSiDamageMazars.KAPPA, cv.get(SlfiCmSiDamageMazars.KAPPA));
    previous.put(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION_POINT, cv.get(SlfiCmSiDamageMazarsCyclic.LOADING_FUNCTION_POINT));
    previous.put(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD, cv.get(SlfiCmSiDamageMazarsCyclic.STRAIN_RELOAD));
  }

}