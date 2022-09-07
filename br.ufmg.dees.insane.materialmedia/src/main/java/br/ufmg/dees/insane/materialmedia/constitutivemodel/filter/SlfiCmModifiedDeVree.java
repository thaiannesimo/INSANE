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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a modified isotropic de Vree constitutive model.
 * @author Guilherme Ribeiro Caetano, Samuel Silva Penna.
 * @since 20/03/2021
 */
public class SlfiCmModifiedDeVree extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  public static final String KAPPA_C = "KAPPA_C";
  public static final String KAPPA_T = "KAPPA_T";
  private double tol = 0.000000001;
  
  /** Constructs this Constitutive Model. */
  public SlfiCmModifiedDeVree() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmModifiedDeVree.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = (Tensor) cv.get(SlfiCmModifiedDeVree.STRAIN_TENSOR);
    double k = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(Material.POISSON);
    double tre = strainTensor.getValue(1, 1) + strainTensor.getValue(2, 2) + strainTensor.getValue(3, 3);

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strainTensor.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    // ao considerar je = eij eij e n�o 0.5 eij eij, e apenas as componentes de deformacao
    // energeticamente ativas, o equil�brio tangente fica mais estavel.
    // double je = e.ijDOTij(e).getValue();
    double je = 0.5 * e.ijdotij(e).getValue();

    Tensor dJeDe = e.scale(2.0);
    /*
     * depsDeps is the 4th order identity tensor: depsDeps = I(ijkl) = (1/2) * [d(ik) * d(jl) + d(il) * d(jk)] where
     * d(ij) is the Kronecker Delta
     */
    // Tensor depsDeps = new Tensor(4);
    // depsDeps.setValue(1, 1, 1, 1, 1.0);depsDeps.setValue(1, 2, 1, 2,
    // 1.0);depsDeps.setValue(1, 3, 1, 3, 1.0);
    // depsDeps.setValue(2, 1, 2, 1, 1.0);depsDeps.setValue(2, 2, 2, 2,
    // 1.0);depsDeps.setValue(2, 3, 2, 3, 1.0);
    // depsDeps.setValue(3, 1, 3, 1, 1.0);depsDeps.setValue(3, 2, 3, 2,
    // 1.0);depsDeps.setValue(3, 3, 3, 3, 1.0);

    Tensor depsDeps = delta.ikvecjl(delta).add2(delta.ilvecjk(delta)).scale2(0.5);
    Tensor deDeps1 = delta.ijveckl(delta).scale(1.0 / 3.0);
    /*
     * deDeps1 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl)
     */
    Tensor deDeps = depsDeps.sub3(deDeps1);

    Tensor dJeDeps = dJeDe.kldotklij(deDeps);

    Tensor n = new Tensor(2);
    if (je != 0.0 && tre != 0.0) {
      for (int i = 1; i <= 3; i++) {
        for (int j = 1; j <= 3; j++) {
          double value = ((k - 1.0) / (2.0 * k * (1.0 - v))) * delta.getValue(i, j)
              + 0.5 * (1.0 / (2.0 * k)) * (Math.pow(Math.pow(((k - 1.0) / (1.0 - 2.0 * v)) * tre, 2) + ((12.0 * k) / Math.pow(1.0 + v, 2)) * je, -0.5))
                  * (Math.pow(((k - 1.0) / (1.0 - 2.0 * v)), 2) * 2.0 * tre * delta.getValue(i, j) + ((12.0 * k) / (Math.pow(1.0 + v, 2))) * dJeDeps.getValue(i, j));
          n.setValue(i, j, value);
        }
      }
    }

    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmModifiedDeVree.TDAMAGE));
    h.setElement(0, 0, dwdk); // USING setValue.
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    double tre = strainTensor.getSecondOrderTrace();
    
    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strainTensor.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    double k = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(DeVreeMaterial.K_R);
    double v = ((DamageableMaterialBimodularBehavior) mat).getMaterialValues(Material.POISSON);
    
    // ao considerar je = eij eij e n�o 0.5 eij eij, e apenas as componentes de deformacao
    // energeticamente ativas, o equil�brio tangente fica mais estavel.
    // double je = e.ijDOTij(e).getValue();
    
    double je = 0.5 * e.ijdotij(e).getValue();
    double value = ((k - 1.0) / (2.0 * k * (1.0 - 2.0 * v))) * tre
        + ((1.0 / (2.0 * k)) * Math.sqrt(((Math.pow(k - 1.0, 2)) / (Math.pow(1.0 - 2.0 * v, 2))) * Math.pow(tre, 2) + ((12.0 * k) / (Math.pow(1.0 + v, 2))) * je));
    return value;
  }
  
  protected double getFirstInvariant(Tensor Strain) {
		double fInvariant = 0.0;
		for(int i = 0; i < 3; i++) {
			fInvariant = fInvariant + Strain.getElement(i, i);
		}
		return fInvariant;  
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
    cv.put(SlfiCmModifiedDeVree.STRAIN_TENSOR, strainTensor);
    
    IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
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
    
    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmModifiedDeVree.EQUIVALENT_STRAIN, eqvs);
    
    double fInvariant = this.getFirstInvariant(strainTensor);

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
    
   
    if(s1<=tol & s2<=tol) {
    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_C);
    	if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
    		cv.put(SlfiCmModifiedDeVree.KAPPA_C, Math.abs(eqvs));
    	} else {
    		cv.put(SlfiCmModifiedDeVree.KAPPA_C, Math.abs(preMaxStrain));
    	}
    }else {
    	double preMaxStrain = (Double) previous.get(SlfiCmModifiedMazarsDoubleEqvStrain2.KAPPA_T);
    	if (preMaxStrain <= eqvs) {
    		cv.put(SlfiCmModifiedDeVree.KAPPA_T, eqvs);
    	} else {
    		cv.put(SlfiCmModifiedDeVree.KAPPA_T, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmModifiedDeVree.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmModifiedDeVree.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmModifiedDeVree.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmModifiedDeVree.SDAMAGE);
    
    Tensor principalStress = new Tensor(2);
    principalStress = (Tensor) cv.get(SlfiCmModifiedMazarsDoubleEqvStrain2.STRESS_EIGENVALUES);
    double s1 = principalStress.getValue(1, 1);
    double s2 = principalStress.getValue(2, 2);
    
    if(s1>=-tol & s2>=-tol) {
	    double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
	    double kcur = (Double) cv.get(SlfiCmModifiedDeVree.KAPPA_T);
	    double kprev = (Double) previous.get(SlfiCmModifiedDeVree.KAPPA_T);

	    double f = curEqvStrain - kcur;
	    double kp = kcur - kprev;
	    double fp = f - ((Double) previous.get(SlfiCmModifiedDeVree.LOADING_FUNCTION));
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
	    cv.put(SlfiCmModifiedDeVree.LOADING_FUNCTION, f);
    }else if(s1<=tol & s2<=tol){
		 double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getCompressionDamageLaw()).getKappa0();
	     double kcur = (Double) cv.get(SlfiCmModifiedDeVree.KAPPA_C);
	     double kprev = (Double) previous.get(SlfiCmModifiedDeVree.KAPPA_C);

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
	     cv.put(SlfiCmModifiedDeVree.LOADING_FUNCTION, f);
    }else {
	    double k0 = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
	    double kcur = (Double) cv.get(SlfiCmModifiedDeVree.KAPPA_T);
	    double kprev = (Double) previous.get(SlfiCmModifiedDeVree.KAPPA_T);

	    double f = curEqvStrain - kcur;
	    double kp = kcur - kprev;
	    double fp = f - ((Double) previous.get(SlfiCmModifiedDeVree.LOADING_FUNCTION));
	    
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
	    cv.put(SlfiCmModifiedDeVree.LOADING_FUNCTION, f);
  }
    cv.put(SlfiCmModifiedDeVree.SDAMAGE, curSDamage);
    cv.put(SlfiCmModifiedDeVree.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmModifiedDeVree.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /**
   * Heavyside function.
   * @param x value
   * @return 0 or 1.
   */
  protected double getHeavyside(double x) {
    double r = 0;
    if (x >= 0.0) {
      r = 1.0;
    } else {
      r = 0.0;
    }
    return r;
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
    labels[0] = SlfiCmModifiedDeVree.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmModifiedDeVree.SDAMAGE;
    labels[2] = SlfiCmModifiedDeVree.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmModifiedDeVree.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmModifiedDeVree.SDAMAGE, 0.0);
    previous.put(SlfiCmModifiedDeVree.TDAMAGE, 0.0);

    previous.put(SlfiCmModifiedDeVree.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmModifiedDeVree.LOADING_FUNCTION, 0.0);
    double kt = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getTensionDamageLaw()).getKappa0();
    previous.put(SlfiCmModifiedDeVree.KAPPA_T, kt);
    double kc = ((InelasticLaw)((DamageableMaterialBimodularBehavior)mat).getCompressionDamageLaw()).getKappa0();
    previous.put(SlfiCmModifiedDeVree.KAPPA_C, kc);
    
    cv.put(SlfiCmModifiedDeVree.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmModifiedDeVree.SDAMAGE, 0.0);
    cv.put(SlfiCmModifiedDeVree.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmModifiedDeVree.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmModifiedDeVree.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmModifiedDeVree.KAPPA_T, kt);
    cv.put(SlfiCmModifiedDeVree.KAPPA_C, kc);
    cv.put(SlfiCmModifiedDeVree.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmModifiedDeVree.EQUIVALENT_STRAIN, cv.get(SlfiCmModifiedDeVree.EQUIVALENT_STRAIN));
    previous.put(SlfiCmModifiedDeVree.SDAMAGE, cv.get(SlfiCmModifiedDeVree.SDAMAGE));
    previous.put(SlfiCmModifiedDeVree.TDAMAGE, cv.get(SlfiCmModifiedDeVree.TDAMAGE));
    previous.put(SlfiCmModifiedDeVree.LOADING_FUNCTION, cv.get(SlfiCmModifiedDeVree.LOADING_FUNCTION));
    previous.put(SlfiCmModifiedDeVree.KAPPA_T, cv.get(SlfiCmModifiedDeVree.KAPPA_T));
    previous.put(SlfiCmModifiedDeVree.KAPPA_C, cv.get(SlfiCmModifiedDeVree.KAPPA_C));
    previous.put(SlfiCmModifiedDeVree.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmModifiedDeVree.HARDENING_SOFTENING_POTENTIAL));
  }

}