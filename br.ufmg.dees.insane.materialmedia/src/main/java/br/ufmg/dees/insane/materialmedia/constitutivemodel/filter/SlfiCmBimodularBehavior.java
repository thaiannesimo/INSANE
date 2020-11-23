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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScalarDamageConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.SiDamageBimodularBehavior;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic bimodular behavior constitutive model. '
 * @author Guilherme Ribeiro Caetano
 * @since 18/11/2020
 */
public class SlfiCmBimodularBehavior extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  public static final String KAPPA_C = "KAPPA_C";
  
  public static final String KAPPA_T = "KAPPA_T";
  
  private static final double tol = 0.0000000001;

  /** Constructs this Constitutive Model. */
  public SlfiCmBimodularBehavior() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmBimodularBehavior.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    
	  Tensor n = new Tensor(2);
    
	  for(int i = 0; i<2; i++) {
		 n.setElement(i, i, 1);  
	  }    
	  
	  return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmBimodularBehavior.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor) {
	  double value = 0.0;
	  
	  for(int i = 0; i<2; i++) {
			value =  value + strainTensor.getTensor().getElement(i, i);
	  }
   
	return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);

    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

    double eqvs = this.getEquivalentStrain(strainTensor);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmBimodularBehavior.HARDENING_SOFTENING_POTENTIAL, hspot);

    cv.put(SlfiCmBimodularBehavior.STRAIN_TENSOR, strainTensor);
    cv.put(SlfiCmBimodularBehavior.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    /*double preMaxStrain = (Double) previous.get(SlfiCmBimodularBehavior.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmBimodularBehavior.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmBimodularBehavior.KAPPA, preMaxStrain);
    }*/
    
   // System.out.println("teste");
    
    if(eqvs > 0) {
    	double preMaxStrain = (Double) previous.get(SlfiCmBimodularBehavior.KAPPA_T);
    	if (preMaxStrain <= eqvs) {
    		cv.put(SlfiCmBimodularBehavior.KAPPA_T, eqvs);
    	} else {
    		cv.put(SlfiCmBimodularBehavior.KAPPA_T, preMaxStrain);
    	}
    }else {
    	double preMaxStrain = (Double) previous.get(SlfiCmBimodularBehavior.KAPPA_C);
    	if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
    		cv.put(SlfiCmBimodularBehavior.KAPPA_C, Math.abs(eqvs));
    	} else {
    		cv.put(SlfiCmBimodularBehavior.KAPPA_C, Math.abs(preMaxStrain));
    	}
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
    double curEqvStrain = (Double) cv.get(SlfiCmBimodularBehavior.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmBimodularBehavior.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmBimodularBehavior.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmBimodularBehavior.SDAMAGE);

   /* double k0 = ((MazarsLemaitreMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmBimodularBehavior.KAPPA);
    double kprev = (Double) previous.get(SlfiCmBimodularBehavior.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmBimodularBehavior.LOADING_FUNCTION));*/
    
    if(curEqvStrain > 0) {
	    double k0 = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_T);
	    double kcur = (Double) cv.get(SlfiCmBimodularBehavior.KAPPA_T);
	    double kprev = (Double) previous.get(SlfiCmBimodularBehavior.KAPPA_T);

	    double f = curEqvStrain - kcur;
	    double kp = kcur - kprev;
	    double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

	    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
	      // Elastic behavior
	      curSDamage = 0.0;
	      curTDamage = 0.0;
	    } else if (f <= tol && kp >= -tol && Math.abs(fp) <= tol || Math.abs(f) <= tol  && kp >= -tol && fp > tol) {
	      // Loading with damage
	      curSDamage = ((LinearExponentialDamage) mat).getDamage(curEqvStrain);
	      curTDamage = ((LinearExponentialDamage) mat).getInelasticModulus(curEqvStrain);
	      //System.out.println(curEqvStrain);
	    } else if (f <= tol && Math.abs(kp) <= tol && fp < -tol) {
	      // Unloading
	      curSDamage = prevSDamage;
	      curTDamage = 0.0;
	    } else if (f <= tol && Math.abs(kp) <= tol && fp > tol && Math.abs(kcur - k0) > tol) {
	      // Reloading
	      curSDamage = prevSDamage;
	      curTDamage = 0.0;
	    } else {
	      System.out.println("Tilt");
	    }
	    
	    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, f);
	    
	  }else {
		  
		  	double k0 = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_C);
		    double kcur = (Double) cv.get(SlfiCmBimodularBehavior.KAPPA_C);
		    double kprev = (Double) previous.get(SlfiCmBimodularBehavior.KAPPA_C);

		    double f = Math.abs(curEqvStrain) - kcur;
		    double kp = kcur - kprev;
		    double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

		    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
		      // Elastic behavior
		      curSDamage = 0.0;
		      curTDamage = 0.0;
		    } else if (f <= tol && kp >= -tol && Math.abs(fp) <= tol || Math.abs(f) <= tol  && kp >= -tol && fp > tol) {
		      // Loading with damage
		      curSDamage = ((LinearExponentialDamage) mat).getDamage(curEqvStrain);
		      curTDamage = ((LinearExponentialDamage) mat).getInelasticModulus(curEqvStrain);
		      //System.out.println(curEqvStrain);
		    } else if (f <= tol && Math.abs(kp) <= tol && fp < -tol) {
		      // Unloading
		      curSDamage = prevSDamage;
		      curTDamage = 0.0;
		    } else if (f <= tol && Math.abs(kp) <= tol && fp > tol && Math.abs(kcur - k0) > tol) {
		      // Reloading
		      curSDamage = prevSDamage;
		      curTDamage = 0.0;
		    } else {
		      System.out.println("Tilt");
		    }
		    
		    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, f);
	  }
    /*if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((MazarsLemaitreMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((MazarsLemaitreMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      System.out.println("Loading/Unloading default case: SLFICMMazarsLemaitre");
      curSDamage = ((MazarsLemaitreMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEqvStrain);
    }*/

   // cv.put(SlfiCmBimodularBehavior.LOADING_FUNCTION, f);
    
    cv.put(SlfiCmBimodularBehavior.SDAMAGE, curSDamage);
    cv.put(SlfiCmBimodularBehavior.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmBimodularBehavior.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmBimodularBehavior.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmBimodularBehavior.SDAMAGE, 0.0);
    previous.put(SlfiCmBimodularBehavior.TDAMAGE, 0.0);

    previous.put(SlfiCmBimodularBehavior.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmBimodularBehavior.LOADING_FUNCTION, 0.0);
    double kt = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_T);
    double kc = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_C);
    previous.put(SlfiCmBimodularBehavior.KAPPA_C, kt);
    previous.put(SlfiCmBimodularBehavior.KAPPA_T, kc);
    
    cv.put(SlfiCmBimodularBehavior.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmBimodularBehavior.SDAMAGE, 0.0);
    cv.put(SlfiCmBimodularBehavior.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmBimodularBehavior.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmBimodularBehavior.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmBimodularBehavior.KAPPA_T, kt);
    cv.put(SlfiCmBimodularBehavior.KAPPA_C, kc);

    cv.put(SlfiCmBimodularBehavior.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmBimodularBehavior.EQUIVALENT_STRAIN, cv.get(SlfiCmBimodularBehavior.EQUIVALENT_STRAIN));
    previous.put(SlfiCmBimodularBehavior.SDAMAGE, cv.get(SlfiCmBimodularBehavior.SDAMAGE));
    previous.put(SlfiCmBimodularBehavior.TDAMAGE, cv.get(SlfiCmBimodularBehavior.TDAMAGE));
    previous.put(SlfiCmBimodularBehavior.LOADING_FUNCTION, cv.get(SlfiCmBimodularBehavior.LOADING_FUNCTION));
    previous.put(SlfiCmBimodularBehavior.KAPPA_T, cv.get(SlfiCmBimodularBehavior.KAPPA_T));
    previous.put(SlfiCmBimodularBehavior.KAPPA_C, cv.get(SlfiCmBimodularBehavior.KAPPA_C));
  }

}