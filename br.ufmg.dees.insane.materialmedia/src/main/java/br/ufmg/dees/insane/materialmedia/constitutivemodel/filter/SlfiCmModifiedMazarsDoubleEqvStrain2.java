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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterialBimodularBehavior;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsModifiedDamage;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a modified isotropic Mazars/Lemaitre constitutive model with double equivalent strain. '
 * @author Guilherme Ribeiro Caetano, Samuel Silva Penna
 * @since 13/03/2021
 */
public class SlfiCmModifiedMazarsDoubleEqvStrain2 extends SlfiCmModifiedMazarsDoubleEqvStrain implements Serializable {

	private static final long serialVersionUID = 1L;

<<<<<<< HEAD
	  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

	  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

	  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	  public static final String STRESS_TENSOR = "STRESS_TENSOR";

	  public static final String ALPHA_T = "ALPHA_S_T";

	  public static final String ALPHA_C = "ALPHA_S_C";

	  public static final String D_ALPHA_T = "ALPHA_T_T";

	  public static final String D_ALPHA_C = "ALPHA_T_C";
	  
	  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
	  
	  public static final String KAPPA_C = "KAPPA_C";
	  
	  public static final String KAPPA_T = "KAPPA_T";

	  private double tol = 0.000000001;
	  
	  /** Constructs this Constitutive Model. */
	  public SlfiCmModifiedMazarsDoubleEqvStrain2() {

	  }

	  @Override
	  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
	    Tensor strainTensor = new Tensor(2);
	    //IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs()); Pq é diferente do simplificado?
	    IMatrix acv = am.getActiveInternalVariablesTensor(e); //tentativa
	    strainTensor.setTensor(acv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_TENSOR, strainTensor);

	    Tensor strainEigenvalues = new Tensor(2);
	    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
	    IMatrix values = r3.getD();
	    strainEigenvalues.setTensor(values);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVALUES, strainEigenvalues);

	    IMatrix eigenvectors = new IMatrix(3, 3);
	    eigenvectors = new IMatrix(r3.getV());
	    eigenvectors.transpose();
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVECTORS, eigenvectors);

	    double eqvs = this.getEquivalentStrain(strainEigenvalues);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN, eqvs);

	    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
	    Tensor stress = elasticTensor.ijkldotkl(strainTensor);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_TENSOR, stress);

	    Tensor principalStress = new Tensor(2);
	    principalStress = elasticTensor.ijkldotkl(strainEigenvalues);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES, principalStress);

	    Tensor positiveStress = getDecomposedStress(principalStress, 1);
	    Tensor negativeStress = getDecomposedStress(principalStress, -1);

	    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
	       
	    double fInvariant = this.getFirstInvariant(strainTensor);
	    
	 // Computing the historical variable.
	    if(fInvariant >= 0) {
	    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);
	    	if (preMaxStrain <= eqvs) {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, eqvs);
	    	} else {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, preMaxStrain);
	    	}
	    }else {
	    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);
	    	if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, Math.abs(eqvs));
	    	} else {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, Math.abs(preMaxStrain));
	    	}
	    }
	    this.unLoadLaw(e, am, mat, cv, previous, fInvariant);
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
	  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous, double fInvariant) {
	    double curEqvStrain = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN);
	    double curSDamage = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE);
	    double curTDamage = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE);
	    double prevSDamage = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE);
	    
	   if(fInvariant >= 0) {
	    double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
	    double kcur = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);
	    double kprev = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);

	    double f = curEqvStrain - kcur;
	    double kp = kcur - kprev;
	    double fp = f - ((Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION));

	    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
	      // Elastic behavior
	    	curSDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
		    curTDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
	      // Loading with damage
	    	curSDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
		    curTDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
	      // Unloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	    } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
	      // Reloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	    } else {
	    	curSDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
		    curTDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    }
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, f);
	   }else {
		 double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getCompressionDamageLaw()).getKappa0();
	     double kcur = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);
	     double kprev = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);

	     double f = curEqvStrain - kcur;
	     double kp = kcur - kprev;
	     double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

	     if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
	      // Elastic behavior
	      	curSDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
		    curTDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	     } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
	      // Loading with damage
	    	curSDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
		    curTDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	     } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
	      // Unloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	     } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
	      // Reloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	     } else {
	    	curSDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
		    curTDamage = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    }
	     cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, f);
	   }
	    
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE, curSDamage);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE, curTDamage);

	    double[] consVar = new double[3];
	    consVar[0] = curEqvStrain;
	    consVar[1] = curSDamage;
	    consVar[2] = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.HARDENING_SOFTENING_POTENTIAL);
	    IVector aux = new IVector(consVar);
	    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
	  }

	  @Override
	  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN, 0.0);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE, 0.0);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE, 0.0);

	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, 0.0);
	    double kt = ((DamageableMaterialBimodularBehavior) mat).getTensionDamageLaw().getKappa0();
	    double kc = ((DamageableMaterialBimodularBehavior) mat).getCompressionDamageLaw().getKappa0();
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, kc);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, kt);
	    
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE, 0.0);
	    Tensor strcv = new Tensor(2);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_TENSOR, strcv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_TENSOR, strcv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVALUES, strcv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES, strcv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, kt);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, kc);
	    
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

	    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
	    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
	    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
=======
	  /** Constructs this Constitutive Model. */
	  public SlfiCmModifiedMazarsDoubleEqvStrain2() {

	  }

	  /**
	   * The method computes the unload law.
	   * @param e strain eigenvalues.
	   * @param am analysis model.
	   * @param mat material.
	   * @param cv constitutive variables.
	   * @param previous constitutive variables.
	   */
	  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous, double fInvariant) {
	    double curEqvStrain = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN);
	    double curSDamage = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE);
	    double curTDamage = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE);
	    double prevSDamage = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE);
	    
	    double dSt = 0.0;
	    double dSc = 0.0;
	    double dTt = 0.0;
	    double dTc = 0.0;
	    double alphaTs = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.ALPHA_T);
	    double alphaCs = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.ALPHA_C);
	    
	   if(fInvariant >= 0) {
	    double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
	    double kcur = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);
	    double kprev = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);

	    double f = curEqvStrain - kcur;
	    double kp = kcur - kprev;
	    double fp = f - ((Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION));

	    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
	      // Elastic behavior
	    	dSt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
	    	dSc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
	    	dTt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    	dTc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    	curSDamage = alphaTs * dSt + alphaCs * dSc;
		    curTDamage = alphaTs * dTt + alphaCs * dTc;
	    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
	      // Loading with damage
	    	dSt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
	    	dSc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
	    	dTt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    	dTc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    	curSDamage = alphaTs * dSt + alphaCs * dSc;
		    curTDamage = alphaTs * dTt + alphaCs * dTc;
	    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
	      // Unloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	    } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
	      // Reloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	    } else {
	    	dSt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
	    	dSc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
	    	dTt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    	dTc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    	curSDamage = alphaTs * dSt + alphaCs * dSc;
		    curTDamage = alphaTs * dTt + alphaCs * dTc;
	    }
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, f);
	   }else {
		 double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getCompressionDamageLaw()).getKappa0();
	     double kcur = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);
	     double kprev = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);

	     double f = curEqvStrain - kcur;
	     double kp = kcur - kprev;
	     double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

	     if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
	      // Elastic behavior
	    	dSt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
	    	dSc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
	    	dTt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    	dTc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    	curSDamage = alphaTs * dSt + alphaCs * dSc;
		    curTDamage = alphaTs * dTt + alphaCs * dTc;
	     } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
	      // Loading with damage
	    	dSt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
	    	dSc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
	    	dTt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    	dTc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    	curSDamage = alphaTs * dSt + alphaCs * dSc;
		    curTDamage = alphaTs * dTt + alphaCs * dTc;
	     } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
	      // Unloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	     } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
	      // Reloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	     } else {
	    	dSt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionDamage(curEqvStrain));
	    	dSc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionDamage(curEqvStrain));
	    	dTt = ((double)((DamageableMaterialBimodularBehavior)mat).getTensionInelasticModulus(curEqvStrain));
	    	dTc = ((double)((DamageableMaterialBimodularBehavior)mat).getCompressionInelasticModulus(curEqvStrain));
	    	curSDamage = alphaTs * dSt + alphaCs * dSc;
		    curTDamage = alphaTs * dTt + alphaCs * dTc;
	    }
	     cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, f);
	   }
	    
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE, curSDamage);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE, curTDamage);

	    double[] consVar = new double[3];
	    consVar[0] = curEqvStrain;
	    consVar[1] = curSDamage;
	    consVar[2] = (Double) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.HARDENING_SOFTENING_POTENTIAL);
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
>>>>>>> branch 'FirstInvariantConstitutiveModel' of https://git.insane.dees.ufmg.br/insane/insane.git
	  }

}