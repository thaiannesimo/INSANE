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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterialBimodularBehavior;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsHamonGrangeDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsModifiedDamage;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialMazarsHamonGrange;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars, Hamon Grange constitutive model. '
 * @author Guilherme Ribeiro Caetano, Samuel Silva Penna
 * @since 30/03/2021
 */
public class SlfiCmMazarsHamonGrange extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	  public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

	  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

	  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	  
	  public static final String EQUIVALENT_STRAIN_T = "EQUIVALENT_STRAIN_T";
	  
	  public static final String EQUIVALENT_STRAIN_C = "EQUIVALENT_STRAIN_C";

	  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	  public static final String STRESS_TENSOR = "STRESS_TENSOR";

	  public static final String ALPHA_T = "ALPHA_S_T";

	  public static final String ALPHA_C = "ALPHA_S_C";

	  public static final String D_ALPHA_T = "ALPHA_T_T";

	  public static final String D_ALPHA_C = "ALPHA_T_C";
	  
	  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
	  
	  public static final String KAPPA_C = "KAPPA_C";
	  
	  public static final String KAPPA_T = "KAPPA_T";
	  
	  public static final String TRIAXIAL_FACTOR = "TRIAXIAL_FACTOR";
	  
	  public static final String FIRST_INVARIANT = "FIRST_INVARIANT";

	  private double tol = 0.000000001;
	  
	  /** Constructs this Constitutive Model. */
	  public SlfiCmMazarsHamonGrange() {

	  }

	  @Override
	  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
	    Tensor strains = new Tensor(((Tensor) cv.get(SlfiCmMazarsHamonGrange.STRAIN_TENSOR)));
	    Tensor m = new Tensor(elasticTensor.ijkldotkl(strains));
	    m.scale(-1.0);
	    return m;
	  }

	  @Override
	  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    double fInvariant = ((Double) cv.get(SlfiCmMazarsHamonGrange.FIRST_INVARIANT));
	    Tensor n = new Tensor(2);
	    Tensor strainTensor = (Tensor) cv.get(SlfiCmMazarsHamonGrange.STRAIN_TENSOR);
	    double v = ((DamageableMaterial) mat).getMaterialValues(Material.POISSON);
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
	    
	    double je = 0.5 * e.ijdotij(e).getValue();
	    double jeR = Math.pow(je, 0.5);
	    
	    Tensor sp = new Tensor(2);
	    
	    for(int i = 0; i<=2; i++) {
	    	for(int j = 0; j<=2; j++) {
	    		sp.setElement(i, j, 1 - 1 / 3 * tre);
	    	}
	    }
	    
	    Tensor aux = new Tensor(2);
	    
	    if(fInvariant>=0) {
	    	delta.scale(1 / (2 * (1 - 2 * v)));
	    	if(jeR > 0) {
	    	 e.scale(1 / (4 * jeR * (1 + v)));
	    	}
	    	for(int i = 0; i<=2; i++) {
		    	for(int j = 0; j<=2; j++) {
		    		double value = e.getElement(i, j) * sp.getElement(i, j);
		    		aux.setElement(i, j, value);
		    	}
		    }
	    	
	    	for(int i = 0; i<=2; i++) {
		    	for(int j = 0; j<=2; j++) {
		    		double value2 = delta.getElement(i, j) + aux.getElement(i, j);
		    		n.setElement(i, j, value2);
		    	}
		    }
	    	
	    }else if(fInvariant<0) {
	    	delta.scale(1 / (5 * (1 - 2 * v)));
	    	if(jeR > 0) {
	    	 e.scale(6 / (10 * jeR * (1 + v)));
	    	}
	    	for(int i = 0; i<=2; i++) {
		    	for(int j = 0; j<=2; j++) {
		    		double value = e.getElement(i, j) * sp.getElement(i, j);
		    		aux.setElement(i, j, value);
		    	}
		    }
	    	
	    	for(int i = 0; i<=2; i++) {
		    	for(int j = 0; j<=2; j++) {
		    		double value2 = delta.getElement(i, j) + aux.getElement(i, j);
		    		n.setElement(i, j, value2);
		    	}
		    }
	    }
		
	    return n;
	  }

	  @Override
	  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
	    Tensor h = new Tensor(0);
	    double dwdk = ((Double) cv.get(SlfiCmMazarsHamonGrange.TDAMAGE));
	    h.setElement(0, 0, dwdk);
	    return h;
	  }

	  /**
	   * getTensionEquivalentStrain.
	   * @param strainTensor strain mat Material.
	   * @return tension eqv strain.
	   */
	  protected double getTensionEquivalentStrain(Tensor strainTensor, Material mat) {
	    double fInvariant = this.getFirstInvariant(strainTensor);
	    double sInvariant = this.getSecondInvariantDeviatoric(strainTensor);
		double v = ((DamageableMaterial) mat).getMaterialValues(Material.POISSON);
	    double es = fInvariant /(2 * (1 - 2 * v)) + Math.pow(sInvariant, 0.5) / (2 * (1 + v));
	    
	    return es;
	  }
	  
	  /**
	   * getCompressionEquivalentStrain.
	   * @param strainTensor strain mat Material.
	   * @return compression eqv strain.
	   */
	  protected double getCompressionEquivalentStrain(Tensor strainTensor, Material mat) {
	    double fInvariant = this.getFirstInvariant(strainTensor);
	    double sInvariant = this.getSecondInvariantDeviatoric(strainTensor);
		double v = ((DamageableMaterial) mat).getMaterialValues(Material.POISSON);
	    double es = fInvariant / (5 * (1 - 2 * v)) + 6 * Math.pow(sInvariant, 0.5) / (5 * (1 + v));
	    
	    return es;
	  }
	  
	  /**
	   * getTriaxialFactor
	   * @param principalStress strain.
	   * @return triaxial factor.
	   */
	  
	  protected double getTriaxialFactor(Tensor principalStress) {
		  
		  double r1 = 0.0;
		  double r2 = 0.0;
		  for(int i=1; i<=3; i++) {
			 double eii = principalStress.getValue(i, i);
			 if(eii > 0) {
				 r1 = r1 + eii;
			 }
			
			r2 = r2 + Math.abs(eii);
		  }
		  
		  double value = r1 / r2;
			
		  return value;
	 }
	  
	  /**
	   * getTotalEquivalentStrain.
	   * @param strainTensor strain, mat Material.
	   * @return total eqv strain.
	   */
	  protected double getTotalEquivalentStrain(Tensor strainTensor, Material mat) {
	    double r = this.getTriaxialFactor(strainTensor);
	    double esP = this.getTensionEquivalentStrain(strainTensor, mat);
	    double esN = this.getCompressionEquivalentStrain(strainTensor, mat);
	    double es = r * esP + (1 - r) * esN;
	    return es;
	  }
	  
	  /**
	   * getFirstInvariant
	   * @param Strain tensor strain.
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
	   * getSecondInvariantDeviatoric
	   * @param Strain tensor strain.
	   * @return Second Invariant of deviatoric strain tensor.
	   */
	  
	  protected double getSecondInvariantDeviatoric(Tensor Strain) {
		  double tre = this.getFirstInvariant(Strain);
		  Tensor delta = new Tensor(2);
	      delta.setElement(0, 0, 1.0);
	      delta.setElement(1, 1, 1.0);
	      delta.setElement(2, 2, 1.0);
		  Tensor e = new Tensor(2);
		    for (int i = 1; i <= 3; i++) {
		      for (int j = 1; j <= 3; j++) {
		        double value = Strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
		        e.setValue(i, j, value);
		      }
		    }
		    
		   double je = 0.5 * e.ijdotij(e).getValue();
		   
		   return je;
	  }

	  @Override
	  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
	    Tensor strainTensor = new Tensor(2);
	    IMatrix acv = am.getActiveInternalVariablesTensor(e);
	    strainTensor.setTensor(acv);
	    cv.put(SlfiCmMazarsHamonGrange.STRAIN_TENSOR, strainTensor);
	    
	    
	   /* acv.trim(getNumberOfVariables()-1, getNumberOfVariables()-1);
	    Tensor strainEigenvalues = new Tensor(2);
	    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
	    IMatrix values = r3.getD();
	    strainEigenvalues.setTensor(values);
	    cv.put(SlfiCmMazars.STRAIN_EIGENVALUES, strainEigenvalues);
	    
	    Tensor secantTensor = this.getSecantTensor(am, mat, cv);
	    Tensor stress = secantTensor.ijkldotkl(strainEigenvalues);
	    double r = this.getTriaxialFactor(stress);*/
	    
	    Tensor stress = computeStress(am, mat, cv);
	    IMatrix MStress = new IMatrix(3,3);
	    for(int i = 0; i <= stress.getNumRow() - 1; i++) {
	    	for(int j = 0; j <= stress.getNumCol() - 1; j++) {
	    		MStress.setElement(i, j, stress.getElement(i, j));
	    	}
	    }
	    MStress.trim(am.getNumberOfInternalVariables() - 1, am.getNumberOfInternalVariables() - 1);
	    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(MStress);
	    IMatrix values = r3.getD();
	    Tensor stressEigenvalues = new Tensor(2);
	    stressEigenvalues.setTensor(values);
	    double r = this.getTriaxialFactor(stressEigenvalues);
	    
	    double eqvs = this.getTotalEquivalentStrain(strainTensor, mat);
	    cv.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN, eqvs);
	    double eqvsT = this.getTensionEquivalentStrain(strainTensor, mat);
	    cv.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_T, eqvsT);
	    double eqvsC = this.getCompressionEquivalentStrain(strainTensor, mat);
	    cv.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_C, eqvsC);
	    
	    double fInvariant = this.getFirstInvariant(strainTensor);
	    cv.put(SlfiCmMazarsHamonGrange.FIRST_INVARIANT, fInvariant);
	    
	 // Computing the historical variable.
	    if(fInvariant >= 0) {
	    	double preMaxStrain = (Double) previous.get(SlfiCmMazarsHamonGrange.KAPPA_T);
	    	if (preMaxStrain <= eqvsT) {
	    		cv.put(SlfiCmMazarsHamonGrange.KAPPA_T, eqvsT);
	    	} else {
	    		cv.put(SlfiCmMazarsHamonGrange.KAPPA_T, preMaxStrain);
	    	}
	    }else {
	    	double preMaxStrain = (Double) previous.get(SlfiCmMazarsHamonGrange.KAPPA_C);
	    	if (Math.abs(preMaxStrain) <= Math.abs(eqvsC)) {
	    		cv.put(SlfiCmMazarsHamonGrange.KAPPA_C, Math.abs(eqvsC));
	    	} else {
	    		cv.put(SlfiCmMazarsHamonGrange.KAPPA_C, Math.abs(preMaxStrain));
	    	}
	    }
	    this.unLoadLaw(e, am, mat, cv, previous, fInvariant, r);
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
	  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous, double fInvariant, double r) {
	    double curEqvStrain = (Double) cv.get(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN);
	    double curSDamage = (Double) cv.get(SlfiCmMazarsHamonGrange.SDAMAGE);
	    double curTDamage = (Double) cv.get(SlfiCmMazarsHamonGrange.TDAMAGE);
	    double prevSDamage = (Double) previous.get(SlfiCmMazarsHamonGrange.SDAMAGE);
	    ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).setR(r);
	    
	   if(fInvariant >= 0) {
	    double k0 = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getKappa_t();
	    double kcur = (Double) cv.get(SlfiCmMazarsHamonGrange.KAPPA_T);
	    double kprev = (Double) previous.get(SlfiCmMazarsHamonGrange.KAPPA_T);
	    double et = (Double) cv.get(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_T);
	
	    double f = et - kcur;
	    double kp = kcur - kprev;
	    double fp = f - ((Double) previous.get(SlfiCmMazarsHamonGrange.LOADING_FUNCTION));

	    
	    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
	      // Elastic behavior
	    	curSDamage = 0.0;
		    curTDamage = 0.0;
	    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
	      // Loading with damage
	    	curSDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getDamage(curEqvStrain);
	    	curTDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getInelasticModulus(curEqvStrain);
		    /*System.out.println("dano:" + curSDamage);*/
	    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
	      // Unloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	    } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
	      // Reloading
	    	curSDamage = prevSDamage;
	    	curTDamage = prevSDamage;
	    } else {
	    	curSDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getDamage(curEqvStrain);
		    curTDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getInelasticModulus(curEqvStrain);
	    }
	    cv.put(SlfiCmMazarsHamonGrange.LOADING_FUNCTION, f);
	   }else {
		 double k0 = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getKappa_c();
	     double kcur = (Double) cv.get(SlfiCmMazarsHamonGrange.KAPPA_C);
	     double kprev = (Double) previous.get(SlfiCmMazarsHamonGrange.KAPPA_C);
	     double ec = (Double) cv.get(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_C);
	     double f = ec - kcur;
	     double kp = kcur - kprev;
	     double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

	     if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
		      // Elastic behavior
		    	curSDamage = 0.0;
			    curTDamage = 0.0;
		    } else if (Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && Math.abs(fp) < tol || Math.abs(f) < tol && (kp > 0.0 || Math.abs(kp) < tol) && fp > 0.0) {
		      // Loading with damage
		    	curSDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getDamage(curEqvStrain);
			    curTDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getInelasticModulus(curEqvStrain);
		    } else if ((f < 0.0 || Math.abs(f) < tol) && Math.abs(kp) < tol && fp < 0.0) {
		      // Unloading
		    	curSDamage = prevSDamage;
		    	curTDamage = prevSDamage;
		    } else if (f <= 0.0 && Math.abs(kp) < tol && fp > 0.0 && Math.abs(kcur - k0) > tol) {
		      // Reloading
		    	curSDamage = prevSDamage;
		    	curTDamage = prevSDamage;
		    } else {
		    	curSDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getDamage(curEqvStrain);
			    curTDamage = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getInelasticModulus(curEqvStrain);
		    }
	     cv.put(SlfiCmMazarsHamonGrange.LOADING_FUNCTION, f);
	   }
	    
	    cv.put(SlfiCmMazarsHamonGrange.SDAMAGE, curSDamage);
	    cv.put(SlfiCmMazarsHamonGrange.TDAMAGE, curTDamage);

	    double[] consVar = new double[3];
	    consVar[0] = curEqvStrain;
	    consVar[1] = curSDamage;
	    consVar[2] = (Double) cv.get(SlfiCmMazarsHamonGrange.HARDENING_SOFTENING_POTENTIAL);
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
	    labels[0] = SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN;
	    labels[1] = SlfiCmMazarsHamonGrange.SDAMAGE;
	    labels[2] = SlfiCmMazarsHamonGrange.HARDENING_SOFTENING_POTENTIAL;
	    return labels;
	  }

	  @Override
	  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
	    previous.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN, 0.0);
	    previous.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_T, 0.0);
	    previous.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_C, 0.0);
	    previous.put(SlfiCmMazarsHamonGrange.SDAMAGE, 0.0);
	    previous.put(SlfiCmMazarsHamonGrange.TDAMAGE, 0.0);

	    previous.put(SlfiCmMazarsHamonGrange.LOADING_FUNCTION, 0.0);
	    double kt = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getKappa_t();
	    double kc = ((DamageLawExponentialMazarsHamonGrange) ((DamageableMaterial) mat).getDamageLaw()).getKappa_c();
	    previous.put(SlfiCmMazarsHamonGrange.KAPPA_C, kc);
	    previous.put(SlfiCmMazarsHamonGrange.KAPPA_T, kt);
	    
	    previous.put(SlfiCmMazarsHamonGrange.HARDENING_SOFTENING_POTENTIAL, 0.0);

	    cv.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_T, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_C, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.SDAMAGE, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.TDAMAGE, 0.0);
	    Tensor strcv = new Tensor(2);
	    cv.put(SlfiCmMazarsHamonGrange.STRAIN_TENSOR, strcv);
	    cv.put(SlfiCmMazarsHamonGrange.STRESS_TENSOR, strcv);
	    cv.put(SlfiCmMazarsHamonGrange.STRAIN_EIGENVALUES, strcv);
	    cv.put(SlfiCmMazarsHamonGrange.STRESS_EIGENVALUES, strcv);
	    cv.put(SlfiCmMazarsHamonGrange.STRAIN_EIGENVECTORS, new IMatrix(3, 3));

	    cv.put(SlfiCmMazarsHamonGrange.ALPHA_T, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.ALPHA_C, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.D_ALPHA_T, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.D_ALPHA_C, 0.0);

	    cv.put(SlfiCmMazarsHamonGrange.LOADING_FUNCTION, 0.0);
	    cv.put(SlfiCmMazarsHamonGrange.KAPPA_T, kt);
	    cv.put(SlfiCmMazarsHamonGrange.KAPPA_C, kc);
	    
	    cv.put(SlfiCmMazarsHamonGrange.HARDENING_SOFTENING_POTENTIAL, 0.0);

	    cv.put(Degeneration.IVAR, new IVector(am.getInternalVariablesLabels().length));
	    cv.put(Degeneration.DIVAR, new IVector(am.getDualInternalVariablesLabels().length));
	    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
	  }

	  @Override
	  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	    previous.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN, cv.get(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN));
	    previous.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_T, cv.get(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_T));
	    previous.put(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_C, cv.get(SlfiCmMazarsHamonGrange.EQUIVALENT_STRAIN_C));
	    previous.put(SlfiCmMazarsHamonGrange.SDAMAGE, cv.get(SlfiCmMazarsHamonGrange.SDAMAGE));
	    previous.put(SlfiCmMazarsHamonGrange.TDAMAGE, cv.get(SlfiCmMazarsHamonGrange.TDAMAGE));
	    previous.put(SlfiCmMazarsHamonGrange.LOADING_FUNCTION, cv.get(SlfiCmMazarsHamonGrange.LOADING_FUNCTION));
	    previous.put(SlfiCmMazarsHamonGrange.KAPPA_T, cv.get(SlfiCmMazarsHamonGrange.KAPPA_T));
	    previous.put(SlfiCmMazarsHamonGrange.KAPPA_C, cv.get(SlfiCmMazarsHamonGrange.KAPPA_C));
	    previous.put(SlfiCmMazarsHamonGrange.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMazarsHamonGrange.HARDENING_SOFTENING_POTENTIAL));
	  }

}