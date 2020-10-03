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
  
  public static final String STRAIN_VECTOR = "STRAIN_VECTOR";
  
  public static final String SINAL_STRAIN_CHANGE = "SINAL_STRAIN_CHANGE";
  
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
	  
	// getting the current and the previous strain vectors
	IVector curStrain = e;
	cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_VECTOR, curStrain);
	IVector prevStrain = (IVector) previous.get(SlfiCmLemaitreChabocheCyclic.STRAIN_VECTOR);
	
	//Asking if the sign strain changes between current and previous iterations
	if (curStrain.getElement(0) * prevStrain.getElement(0) < 0.0) {
		cv.put(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE, true);
	} 
	
	//getting current and previous equivalent strain
    double curEqvStrain = (Double) cv.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    double prevEqvStrain = (Double) previous.get(SlfiCmLemaitreChaboche.EQUIVALENT_STRAIN);
    
    //getting maximum secant and tangent damage
    double curSDamage = (Double) cv.get(SlfiCmLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmLemaitreChaboche.TDAMAGE);

    //getting previous constitutive variables and previous secant damage
    IVector prevConsVar = (IVector) cv.get(Degeneration.CONSTITUTIVE_VARIABLES);
    double prevSDamage = prevConsVar.getElement(1);
    
    //getting historical parameter (initial, current and previous)
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SlfiCmLemaitreChaboche.KAPPA);
    
    //getting current load function
    double f = curEqvStrain - kcur;
    
    //getting the variation of the historical variable and load function
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmLemaitreChaboche.LOADING_FUNCTION));
    cv.put(SlfiCmLemaitreChabocheCyclic.LOADING_FUNCTION_POINT, fp);
    
    //Creating inelastic values
    if(mat.getDamageLaw().getInelasticLawValues() == null) {
      HashMap<String, Double> inelasticLawValues = new HashMap<String, Double>();
      mat.getDamageLaw().setInelasticLawValues(inelasticLawValues);
    }
    
    //this double array will help us to define if the previous damage must be replace for the current damage or not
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
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) { // unload conditions
      if (kcur > k0) {
    	  if ((Boolean) cv.get(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE) == true) {
    			if (curStrain.getElement(0) * prevStrain.getElement(0) < 0.0) {
    		        System.out.println("Reload - damage");
    				cv.put(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE, false);
    				//Reload damage (here we put the curEqvStrain with positive sign because we have SINA_STRAIN_CHANGE == false) --> 3th quadrant
    	    	      curSDamage = mat.getDamageLaw().getAuxDamageReload(curEqvStrain, kcur);
    	    	      curTDamage = mat.getDamageLaw().getAuxInelasticModulusReload(curEqvStrain, kcur);
    			} else {
    				//Reload damage (here we put the curEqvStrain with negative sinal because we have SINA_STRAIN_CHANGE == true) --> 4th quadrant
    				System.out.println("Reload - damage");
    	    	    curSDamage = mat.getDamageLaw().getAuxDamageReload(-curEqvStrain, kcur);
    	    	    curTDamage = mat.getDamageLaw().getAuxInelasticModulusReload(-curEqvStrain, kcur);
    			}
    	  } else {
        // Unloading with damage --> 1st and 3rd quadrant
        System.out.println("Unload - damage");
        curSDamage = mat.getDamageLaw().getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusUnload(curEqvStrain, kcur);        
        cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, curEqvStrain);
        }
      } else {
        // Unloading elastic
        System.out.println("Unload - elastic");
        curSDamage = prevSDamage;
        curTDamage = prevSDamage;
      }
      //
    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol && Math.abs(prevEqvStrain) < Math.abs(curEqvStrain)) { //reload conditions
      double reloadPrevEqvStrain = (Double) previous.get(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD);
      if (reloadPrevEqvStrain == 0.0) {
    	  //If STRAIN_RELOAD = 0.0 --> Go back to unload and get a new STRAIN_RELOAD --> removing numerical instabilities 
        curSDamage = mat.getDamageLaw().getAuxDamageUnload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusUnload(curEqvStrain, kcur);        
        cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, curEqvStrain);
      } else if ((Boolean) cv.get(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE) == true) {
    	  System.out.println("Unload - damage");
    	  // Unload damage (here we put the curEqvStrain with negative sinal because we have SINA_STRAIN_CHANGE == true) --> 4th quadrant
         curSDamage = mat.getDamageLaw().getAuxDamageUnload(-curEqvStrain, kcur);
         curTDamage = mat.getDamageLaw().getAuxInelasticModulusUnload(-curEqvStrain, kcur);
      } else {
          // Reload --> 1st and 3rd quadrant
          System.out.println("Reload - damage");
        mat.getDamageLaw().getInelasticLawValues().put(SlfiCmLemaitreChabocheCyclic.STRAIN_RELOAD, reloadPrevEqvStrain);
        curSDamage = mat.getDamageLaw().getAuxDamageReload(curEqvStrain, kcur);
        curTDamage = mat.getDamageLaw().getAuxInelasticModulusReload(curEqvStrain, kcur);
      }
      //    
    } else {
    	//if any other load regime was identified
      System.out.println("Other");
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    // setting load function and damage variables into the current map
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
    previous.put(SlfiCmLemaitreChabocheCyclic.STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables())); // NEW NEW 03/07/2020
    previous.put(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE, false); // NEW NEW 03/07/2020
    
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
    cv.put(SlfiCmLemaitreChabocheCyclic.STRAIN_VECTOR, new IVector (am.getNumberOfInternalVariables())); // NEW NEW 03/07/2020
    cv.put(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE, false); // NEW NEW 03/07/2020
    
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
    previous.put(SlfiCmLemaitreChabocheCyclic.STRAIN_VECTOR, cv.get(SlfiCmLemaitreChabocheCyclic.STRAIN_VECTOR)); // NEW NEW 03/07/2020
    previous.put(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE, cv.get(SlfiCmLemaitreChabocheCyclic.SINAL_STRAIN_CHANGE)); // NEW NEW 03/07/2020
  }

}