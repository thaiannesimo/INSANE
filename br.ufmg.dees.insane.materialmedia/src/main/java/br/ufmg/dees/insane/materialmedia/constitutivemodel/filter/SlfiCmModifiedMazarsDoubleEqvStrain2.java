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
	
	  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

	  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

	  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	  
	  public static final String EQUIVALENT_STRAIN_P = "EQUIVALENT_STRAIN_P";
	  
	  public static final String EQUIVALENT_STRAIN_N = "EQUIVALENT_STRAIN_N";

	  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	  public static final String STRESS_TENSOR_TRIAL = "STRESS_TENSOR_TRIAL";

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
	  
	  /**
	   * getAlphaTension.
	   * @param tStrains tensor
	   * @param cStrains tensor
	   * @param cv cv
	   * @return weight
	   */
	  protected double getAlphaTension(Tensor tStrains, Tensor cStrains, HashMap<Object, Object> cv) {
		  double alphaT = 0.0;
		    IVector h = this.getActivationVector(tStrains, cStrains);
		    Tensor strainEigenvalues = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVALUES);
		    double es=0.0;
		    
		    for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
			      double aux = strainEigenvalues.getTensor().getElement(i, i);
			      if (aux > 0) {
			        aux = Math.pow(strainEigenvalues.getTensor().getElement(i, i), 2);
			      } else {
			        aux = 0.0;
			      }
			      es += aux;
			 }
		    
		    double eqvs = Math.sqrt(es);
		    if (eqvs != 0) {
		      for (int i = 0; i < 3; i++) {
		        alphaT += h.getElement(i) * (tStrains.getElement(i, i) * (tStrains.getElement(i, i) + cStrains.getElement(i, i))) * (1.0 / (eqvs * eqvs));
		      }
		    }
		    
		    return alphaT;
	  }
	  
	  /**
	   * getEquivalentStrain.
	   * @param strainTensor strain.
	   * @return eqv strain.
	   */
	  protected double getEquivalentStrain(Tensor strainTensor, HashMap<Object, Object> cv) {
	    double es = 0.0;
	    Tensor principalStress = new Tensor(2);
	    principalStress = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES);
	    double s1 = principalStress.getValue(1, 1);
	    double s2 = principalStress.getValue(2, 2);
	    
	    if(s1>=-tol & s2>=-tol) {
		    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
		      double aux = strainTensor.getTensor().getElement(i, i);
		      if (aux > 0) {
		        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
		      } else {
		        aux = 0.0;
		      }
		      es += aux;
		    }
	    }else if(s1<=tol & s2<=tol) {
	    	for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
			      double aux = strainTensor.getTensor().getElement(i, i);
			      if (aux < 0) {
			        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
			      } else {
			        aux = 0.0;
			      }
			      es += aux;
			    }
	    }else //if(fInvariant < 0 & s1<0 & s2>0 || fInvariant < 0 & s1>0 & s2<0) {
	    {
	    	double alphaTs = (Double) cv.get(SlfiCmModifiedMazars.ALPHA_T);
		    double alphaCs = (Double) cv.get(SlfiCmModifiedMazars.ALPHA_C);
		    double eqvStrainT = 0.0;
		    double eqvStrainC = 0.0;
		    
		    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
			      double aux = strainTensor.getTensor().getElement(i, i);
			      if (aux > 0) {
			        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
			      } else {
			        aux = 0.0;
			      }
			      eqvStrainT += aux;
			    }
		    
		    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
			      double aux = strainTensor.getTensor().getElement(i, i);
			      if (aux < 0) {
			        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
			      } else {
			        aux = 0.0;
			      }
			      eqvStrainC += aux;
			    }
		    es = alphaTs * eqvStrainT + alphaCs*eqvStrainC;
		    es = eqvStrainC + eqvStrainT;
	    }
	    es = Math.sqrt(es);
	    return es;
	  }
	  
	  /**
	   * getEquivalentStrain.
	   * @param strainTensor strain.
	   * @return eqv strain.
	   */
	  protected double getPositiveEquivalentStrain(Tensor strainTensor, HashMap<Object, Object> cv) {
	    double es = 0.0;
	    double fInvariant = this.getFirstInvariant(strainTensor);
	    Tensor principalStress = new Tensor(2);
	    principalStress = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES);
	    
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
	   * getEquivalentStrain.
	   * @param strainTensor strain.
	   * @return eqv strain.
	   */
	  protected double getNegativeEquivalentStrain(Tensor strainTensor, HashMap<Object, Object> cv) {
	    double es = 0.0;
	    double fInvariant = this.getFirstInvariant(strainTensor);
	    Tensor principalStress = new Tensor(2);
	    principalStress = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES);
	    
		    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
		      double aux = strainTensor.getTensor().getElement(i, i);
		      if (aux < 0) {
		        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
		      } else {
		        aux = 0.0;
		      }
		      es += aux;
		    }
	    es = Math.sqrt(es);
	    return es;
	  }
	  
	  @Override
	  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
	    Tensor strainTensor = new Tensor(2);
//	    IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs()); //Pq é diferente do simplificado?
	    IMatrix acv = am.getActiveInternalVariablesTensor(e); //tentativa
	    strainTensor.setTensor(acv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_TENSOR, strainTensor);
	    
	    
	    Tensor strainEigenvalues = new Tensor(2);
	    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
	    IMatrix values = r3.getD();
	    strainEigenvalues.setTensor(values);
	    
	    IVector active_principalStrains = new IVector(e.getSize());
	    active_principalStrains.addElement(0, strainEigenvalues.getValue(1, 1));
	    active_principalStrains.addElement(1, strainEigenvalues.getValue(2, 2));
	    IMatrix aux = am.getInternalVariablesTensor(active_principalStrains, mat.getPs());

	    strainEigenvalues.setTensor(aux);
	    
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVALUES, strainEigenvalues);

	    IMatrix eigenvectors = new IMatrix(3, 3);
	    eigenvectors = new IMatrix(r3.getV());
	    eigenvectors.transpose();
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_EIGENVECTORS, eigenvectors);

	    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
	    Tensor stress = elasticTensor.ijkldotkl(strainTensor);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_TENSOR_TRIAL, stress);

	    Tensor principalStress = new Tensor(2);
	    principalStress = elasticTensor.ijkldotkl(strainEigenvalues);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES, principalStress);
	    
	    double eqvs = this.getEquivalentStrain(strainEigenvalues, cv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN, eqvs);
	    
	    double eqvsP = this.getPositiveEquivalentStrain(strainEigenvalues, cv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN_P, eqvsP);
	    
	    double eqvsN = this.getNegativeEquivalentStrain(strainEigenvalues, cv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN_N, eqvsN);
	    
	    Tensor positiveStress = getDecomposedStress(principalStress, 1);
	    Tensor negativeStress = getDecomposedStress(principalStress, -1);

	    Tensor compliance = new Tensor(am.getComplianceTensor(mat.getPs()));
	    Tensor tStrains = compliance.ijkldotkl(positiveStress);
	    Tensor cStrains = compliance.ijkldotkl(negativeStress);
	    
	    double alphaT = this.getAlphaTension(tStrains, cStrains, cv);

	    if (alphaT > 1.0) {
	      alphaT = 1.0;
	    } else if (alphaT < 0) {
	      alphaT = 0.0;
	    }

	    double alphaC = 1.0 - alphaT;


	    cv.put(SlfiCmModifiedMazars.ALPHA_T, alphaT);
	    cv.put(SlfiCmModifiedMazars.ALPHA_C, alphaC);
	    
	    double s1 = principalStress.getValue(1, 1);
	    double s2 = principalStress.getValue(2, 2);
	    
	    double fInvariant = this.getFirstInvariant(strainTensor);
	   
	    if(s1<=tol & s2<=tol) {
	    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);
	    	if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, Math.abs(eqvs));
	    	} else {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, Math.abs(preMaxStrain));
	    	}
	    }else {
	    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);
	    	if (preMaxStrain <= eqvs) {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, eqvsP);
	    	} else {
	    		cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, preMaxStrain);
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
	    
	    Tensor principalStress = new Tensor(2);
	    principalStress = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES);
	    double s1 = principalStress.getValue(1, 1);
	    double s2 = principalStress.getValue(2, 2);
	    
	    
	   if(s1>=-tol & s2>=-tol) {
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
	   }else if(s1<=tol & s2<=tol) {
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
	   }else //if(fInvariant < 0 & s1<0 & s2>0 || fInvariant < 0 & s1>0 & s2<0) {
	   {
		   double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
		    double kcur = (Double) cv.get(SlfiCmModifiedMazars.KAPPA_T);
		    double kprev = (Double) previous.get(SlfiCmModifiedMazars.KAPPA_T);
		    
		    double f = curEqvStrain - kcur;
		    double kp = kcur - kprev;
		    double fp = f - ((Double) previous.get(SlfiCmModifiedMazars.LOADING_FUNCTION));
		    
		    double dSt = 0.0;
		    double dSc = 0.0;
		    double dTt = 0.0;
		    double dTc = 0.0;
		    double alphaTs = (Double) cv.get(SlfiCmModifiedMazars.ALPHA_T);
		    double alphaCs = (Double) cv.get(SlfiCmModifiedMazars.ALPHA_C);
		    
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
		    cv.put(SlfiCmModifiedMazars.LOADING_FUNCTION, f);
	   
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
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN_P, 0.0);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN_N, 0.0);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE, 0.0);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE, 0.0);

	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.LOADING_FUNCTION, 0.0);
	    double kt = ((DamageableMaterialBimodularBehavior) mat).getTensionDamageLaw().getKappa0();
	    double kc = ((DamageableMaterialBimodularBehavior) mat).getCompressionDamageLaw().getKappa0();
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C, kc);
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T, kt);
	    
	    previous.put(SlfiCmModifiedMazarsDoubleEqvStrain2.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN_P, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.EQUIVALENT_STRAIN_N, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.SDAMAGE, 0.0);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.TDAMAGE, 0.0);
	    Tensor strcv = new Tensor(2);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRAIN_TENSOR, strcv);
	    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_TENSOR_TRIAL, strcv);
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
	  }
}
