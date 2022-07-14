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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Modified Lemaitre and Chaboche constitutive model. '
 * @author Guilherme Ribeiro Caetano, Samuel Silva Penna
 * @since 30/04/2021
 */
public class SlfiCmModifiedLemaitreChabocheDbEqvStrain extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  
  public static final String KAPPA_C = "KAPPA_C";
  
  public static final String KAPPA_T = "KAPPA_T";
  
  public static final String F_INVARIANT = "F_INVARIANT";
  
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
  
  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";
  
  private double tol = 0.000000001;
  
  /** Constructs this Constitutive Model. */
  public SlfiCmModifiedLemaitreChabocheDbEqvStrain() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = am.getDualInternalVariablesOperatorTensor(mat.getPs());
    double fInvariant = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.F_INVARIANT);
    Tensor strainEigenvalues = ((Tensor) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVALUES));
    IMatrix eigenVectors = (IMatrix) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVECTORS);
    Tensor stressTensor = null;
    if(fInvariant >= 0) {
    	Tensor pEv = this.getPositiveTensor(strainEigenvalues);
    	Tensor rot = new Tensor(2);
        IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
        l.transpose();
        IVector eg = l.mul(am.getActiveInternalVariablesVector(pEv.getTensor()));
        rot.setTensor(am.getActiveInternalVariablesTensor(eg));
    	stressTensor = elasticTensor.ijkldotkl(rot);
    }else {
    	Tensor nEv = this.getNegativeTensor(strainEigenvalues);
    	Tensor rot = new Tensor(2);
        IMatrix l = am.getStrainTransformationMatrix(eigenVectors);
        l.transpose();
        IVector eg = l.mul(am.getActiveInternalVariablesVector(nEv.getTensor()));
        rot.setTensor(am.getActiveInternalVariablesTensor(eg));
    	stressTensor = elasticTensor.ijkldotkl(rot);
    }
    double eqvs = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN);
    double e0 = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(Material.E0).doubleValue();
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(stressTensor);
      n.scale(1.0 / (eqvs * e0));
    } else {
      n = new Tensor(2);
    }
    return n;
  }
  

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getPositiveEquivalentStrain.
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return positive eqv strain
   */
  protected double getPositiveEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double e0 = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(Material.E0).doubleValue();
    Tensor pStrainTensor = this.getPositiveTensor(strainTensor);
    Tensor delta = elasticTensor.ijkldotkl(pStrainTensor);
    Tensor deltaL = pStrainTensor.ijdotij(delta);
    double value = Math.sqrt((1.0 / e0) * deltaL.getTensor().getElement(0, 0));
    return value;
  }
  
  /**
   * getNegativeEquivalentStrain.
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return negative eqv strain
   */
  protected double getNegativeEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double e0 = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(Material.E0).doubleValue();
    Tensor nStrainTensor = this.getNegativeTensor(strainTensor);
    Tensor delta = elasticTensor.ijkldotkl(nStrainTensor);
    Tensor deltaL = nStrainTensor.ijdotij(delta);
    double value = Math.sqrt((1.0 / e0) * deltaL.getTensor().getElement(0, 0));
    return value;
  }
  
  /**
   * getFirstInvariant
   * @param Strain tensor strains
   * @return First Invariant.
   */
  
  protected double getFirstInvariant(Tensor Strain) {
	double fInvariant = 0.0;
	for(int i = 0; i < 3; i++) {
		fInvariant = fInvariant + Strain.getElement(i, i);
	}
	return fInvariant;  
  }
  
  /**
   * getPositiveTensor.
   * @param tensorGeneric tensor.
   * @return tensor.
   */
  protected Tensor getPositiveTensor(Tensor tensorGeneric) {
    Tensor aux = new Tensor(tensorGeneric);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = tensorGeneric.getElement(i, j);
        if (v < 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }
  
  /**
   * getNegativeTensor.
   * @param tensorGeneric tensor.
   * @return tensor.
   */
  protected Tensor getNegativeTensor(Tensor tensorGeneric) {
    Tensor aux = new Tensor(tensorGeneric);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = tensorGeneric.getElement(i, j);
        if (v > 0) {
          aux.setElement(i, j, 0.0);
        }
      }
    }
    return aux;
  }
  
  /**
   * getActivationVector.
   * @param tStrains tension strains
   * @param cStrains copmpression strains
   * @return vector.
   */
  protected IVector getActivationVector(Tensor tStrains, Tensor cStrains) {
    IVector h = new IVector(3);
    for (int i = 0; i < 3; i++) {
      double e = tStrains.getElement(i, i) + cStrains.getElement(i, i);
      if (e > 0) {
        h.setElement(i, 1.0);
      } else {
        h.setElement(i, 0.0);
      }
    }
    return h;
  }
  
  /**
   * getDecomposedStress.
   * @param stress stress.
   * @param sign 1 or -1.
   * @return tensor
   */
  protected Tensor getDecomposedStress(Tensor stress, int sign) {
    Tensor decomposed = new Tensor(2);
    IMatrix aux = stress.getTensor();
    for (int i = 0; i < aux.getNumRow(); i++) {
      for (int j = 0; j < aux.getNumCol(); j++) {
        if (sign > 0) {
          double v = aux.getElement(i, j);
          if (v > 0) {
            decomposed.setElement(i, j, v);
          } else {
            decomposed.setElement(i, j, 0.0);
          }
        } else {
          double v = aux.getElement(i, j);
          if (v < 0) {
            decomposed.setElement(i, j, v);
          } else {
            decomposed.setElement(i, j, 0.0);
          }
        }
      }
    }
    return decomposed;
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

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    //strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    strainTensor.setTensor(am.getInternalVariablesTensor(e, mat.getPs()));
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_TENSOR, strainTensor);
    
    Tensor strainEigenvalues = new Tensor(2);
    //IMatrix acv = am.getActiveInternalVariablesTensor(e);
    IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVALUES, strainEigenvalues);
    
    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVECTORS, eigenvectors);
    
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor stress = elasticTensor.ijkldotkl(strainTensor);
    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain.STRESS_TENSOR_TRIAL, stress);

    Tensor principalStress = new Tensor(2);
    principalStress = elasticTensor.ijkldotkl(strainEigenvalues);
    cv.put(SlfiCmModifiedMazarsDoubleEqvStrain.STRESS_EIGENVALUES, principalStress);
    
    double fInvariant = this.getFirstInvariant(strainTensor);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.F_INVARIANT, fInvariant);
    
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
    
    double eqvs = 0.0;
    double eqvsT = 0.0;
    double eqvsC = 0.0;
    if(s1<=tol & s2<=tol) {
    	eqvs = this.getNegativeEquivalentStrain(strainEigenvalues, am, mat);
    }else if(s1>=-tol & s2>=-tol){
    	eqvs = this.getPositiveEquivalentStrain(strainEigenvalues, am, mat);
    }else {
    	eqvsT = this.getPositiveEquivalentStrain(strainEigenvalues, am, mat);
    	eqvsC = this.getNegativeEquivalentStrain(strainEigenvalues, am, mat);
    	eqvs = Math.sqrt(Math.pow(eqvsT, 2) + Math.pow(eqvsC, 2));
    }
    
	cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN, eqvs);
    
    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.HARDENING_SOFTENING_POTENTIAL, hspot);
    
 // Computing the historical variable.
    if(s1<=tol & s2<=tol) {
    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C);
    	if (preMaxStrain <= eqvs) {
    		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, eqvs);
    	} else {
    		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, preMaxStrain);
    	}
    }else {
    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T);
    	if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
    		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, Math.abs(eqvs));
    	} else {
    		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, Math.abs(preMaxStrain));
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
	    double curEqvStrain = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN);
	    double curSDamage = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE);
	    double curTDamage = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE);
	    double prevSDamage = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE);
	    double fInvariant = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.F_INVARIANT);
	    
	    Tensor principalStress = new Tensor(2);
	    principalStress = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain.STRESS_EIGENVALUES);
	    double s1 = principalStress.getValue(1, 1);
	    double s2 = principalStress.getValue(2, 2);
	    
	    if(s1>=-tol & s2>=-tol) {
		    double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
		    double kcur = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T);
		    double kprev = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T);

		    double f = curEqvStrain - kcur;
		    double kp = kcur - kprev;
		    double fp = f - ((Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION));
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
		    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION, f);
	    }else if(s1<=tol & s2<=tol){
			 double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getCompressionDamageLaw()).getKappa0();
		     double kcur = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C);
		     double kprev = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C);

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
		     cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION, f);
	  }else {
		  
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
	    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE, curSDamage);
	    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE, curTDamage);

	    double[] consVar = new double[3];
	    consVar[0] = curEqvStrain;
	    consVar[1] = curSDamage;
	    consVar[2] = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.HARDENING_SOFTENING_POTENTIAL);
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
    labels[0] = SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE;
    labels[2] = SlfiCmModifiedLemaitreChabocheDbEqvStrain.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE, 0.0);
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE, 0.0);

    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION, 0.0);
    double kt = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, kt);
    double kc = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getCompressionDamageLaw()).getKappa0();
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, kc);

    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE, 0.0);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION, 0.0); 
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, kt);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, kc);

    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.HARDENING_SOFTENING_POTENTIAL, 0.0);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.F_INVARIANT, 0.0);
    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN, cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN));
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE, cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.SDAMAGE));
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE, cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.TDAMAGE));
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION, cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.LOADING_FUNCTION));
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T));
    previous.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C));
  }

}