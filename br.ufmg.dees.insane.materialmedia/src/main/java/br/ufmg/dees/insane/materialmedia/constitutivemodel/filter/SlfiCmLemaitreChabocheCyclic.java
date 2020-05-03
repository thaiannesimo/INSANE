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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Lemaitre/Chaboche constitutive model with a cyclic loading law. '
 * @author Bruna Caroline Campos
 * @since 25/03/2020
 */
public class SlfiCmLemaitreChabocheCyclic extends SlfiCmLemaitreChaboche implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String LOADING_FUNCTION_POINT = "LOADING_FUNCTION_POINT";
  
  public static final String STRAIN_RELOAD = "STRAIN_RELOAD";
  
  private double tol = 0.000000001;
  
  /** Constructs this Constitutive Model. */
  public SlfiCmLemaitreChabocheCyclic() {
    this.setSymmetrized(true);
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
    double curEqvStrain = (Double) cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    // NEW
    double prevEqvStrain = (Double) previous.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    //
    double curSDamage = (Double) cv.get(SlfiCmLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmLemaitreChaboche.TDAMAGE);
    //double prevSDamage = (Double) previous.get(SlfiCmLemaitreChaboche.SDAMAGE);

    IVector prevConsVar = (IVector) cv.get(Degeneration.CONSTITUTIVE_VARIABLES);
    double prevSDamage = prevConsVar.getElement(1);
    
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION));
    // NEW
    cv.put(SlfiCmLemaitreChabocheCyclic.LOADING_FUNCTION_POINT, fp);
    if(mat.getDamageLaw().getInelasticLawValues() == null) {
      HashMap<String, Double> inelasticLawValues = new HashMap<String, Double>();
      mat.getDamageLaw().setInelasticLawValues(inelasticLawValues);
    }
    //
    double[] consVar = new double[3];
    consVar[1] = prevSDamage;

    if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && (fp > 0.0 || Math.abs(fp) < tol) && Math.abs(kcur - k0) < tol) {
      // Elastic behavior
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
      if (curSDamage > prevSDamage) {
        consVar[1] = curSDamage;
      }
      System.out.println("Elastic");
    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
      // Loading with damage
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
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
        
        cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, curEqvStrain);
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
      double reloadPrevEqvStrain = (Double) previous.get(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD);
      if (reloadPrevEqvStrain == 0.0) {
        curSDamage = mat.getDamageLaw().getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusUnload(curEqvStrain, kcur);
        
        cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, curEqvStrain);
      } else {
        mat.getDamageLaw().getInelasticLawValues().put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, reloadPrevEqvStrain);
        curSDamage = mat.getDamageLaw().getAuxDamageReload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusReload(curEqvStrain, kcur);
      }
      //    
    } else {
      System.out.println("Other");
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, curSDamage);
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, curTDamage);

    consVar[0] = curEqvStrain;
    consVar[2] = (Double) cv.get(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmLemaitreChaboche.SDAMAGE, 0.0);
    previous.put(SlfiCmLemaitreChaboche.TDAMAGE, 0.0);

    previous.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, 0.0);
    previous.put(SlfiCmLemaitreChabocheCyclic.LOADING_FUNCTION_POINT, 0.0); // NEW
    previous.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, 0.0); // NEW
    
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmLemaitreChaboche.KAPPA, k0);

    cv.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmLemaitreChaboche.SDAMAGE, 0.0);
    cv.put(SlfiCmLemaitreChaboche.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmLemaitreChaboche.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, 0.0); 
    cv.put(SlfiCmLemaitreChabocheCyclic.LOADING_FUNCTION_POINT, 0.0); // NEW
    cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, 0.0); // NEW
    
    cv.put(SlfiCmLemaitreChaboche.KAPPA, k0); 

    cv.put(SlfiCmLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN, cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN));
    previous.put(SlfiCmLemaitreChaboche.SDAMAGE, cv.get(SlfiCmLemaitreChaboche.SDAMAGE));
    previous.put(SlfiCmLemaitreChaboche.TDAMAGE, cv.get(SlfiCmLemaitreChaboche.TDAMAGE));
    previous.put(SlfiCmLemaitreChaboche.LOADING_FUNCTION, cv.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION)); //TESTE LIVIA ORIGINAL
    previous.put(SlfiCmLemaitreChaboche.KAPPA, cv.get(SlfiCmLemaitreChaboche.KAPPA)); //TESTE LIVIA ORIGINAL
    previous.put(SlfiCmLemaitreChabocheCyclic.LOADING_FUNCTION_POINT, cv.get(SlfiCmLemaitreChabocheCyclic.LOADING_FUNCTION_POINT)); // NEW
    previous.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, cv.get(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD)); // NEW
  }

}