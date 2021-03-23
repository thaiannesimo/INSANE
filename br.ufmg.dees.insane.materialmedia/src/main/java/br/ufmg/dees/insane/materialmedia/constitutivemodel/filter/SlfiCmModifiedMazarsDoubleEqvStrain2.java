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
	  }

}