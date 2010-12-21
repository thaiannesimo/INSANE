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
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMMLFBidissipativeModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.BidissipativeMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic damage model with two damage's surfaces.
 * 
 * @author Samuel Silva Penna
 * @since 24/11/2010
 */
public class MLFICMBiDissipativeDamageModelFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	protected static final long serialVersionUID = 1L;

	public static final String W_T = "WT";
	public static final String W_C = "WC";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	public static final String STRESS_TENSOR = "STRESS_TENSOR";
	public static final String INELASTIC_STRAINS = "INELASTIC_STRAINS";
	public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
	public static final String INELASTIC_MULTIPLIER_T = "INELASTIC_MULTIPLIER_T";
	public static final String INELASTIC_MULTIPLIER_C = "INELASTIC_MULTIPLIER_C";
	public static final String J_ACT = "J_ACT";
	
	/** The tolerance used to verify plastification.*/ 
	private final double tol = 0.00000001; 
	/** The number maximum of iteractions.*/ 
	private final int maxIte = 1000;
	private boolean conv = false;

	/** Constructs this Constitutive Model. */
	public MLFICMBiDissipativeDamageModelFilter() {

	}
	
	public void multisurfaceClosestPointProjection(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws NoReturnException {
		// Simo and Hughes "Multisurface Closest Point" Algorithm (pags: 213,214 and 215)
		
		//Elastic Predictor
		//1. Compute the elastic preditor:
		Tensor totalStrain = new Tensor(2);
		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
		Tensor inelasticStrain = new Tensor((Tensor) previous.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS));
		Tensor trialStrain = totalStrain.sub3(inelasticStrain);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR, trialStrain);
		int jact = this.inelasticProcess(am, mat, cv, previous);
		IVector alpha;
		double[] dGamma;
		int k = 0;
		
		//2. Check for inelastic process
		if(jact==0){
			//setting variables
			cv.put(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES, INTERNAL_VARIABLES);
			cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS, inelasticStrain);
			cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T, 0.0);
			cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C, 0.0);
			return;
		} else{
			//initializing variables
			cv.put(MLFICMBiDissipativeDamageModelFilter.J_ACT, jact);
			inelasticStrain = new Tensor((Tensor) previous.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS));
			alpha = new IVector((IVector) previous.get(SLFEPCMVonMises.ALPHA));
			dGamma = new double[this.getNumberOfInternalVariables()];
		}
		
		
		//General Multisurface Closest Point Projection Iteration
		do {
			//3.Evaluate flow rule/hardening law residuals
			trialStrain = totalStrain.sub3(inelasticStrain);
			
			IMatrix d = getGeneralizedInelasticModulus(am, mat, cv, previous);
			IVector q = d.mul(alpha.scale2(-1.0));
			
			IVector r = this.getResidualFlow(am, mat, cv, previous);
			
			//4. Check convergence
			// checking the convergence of the process
			jact = this.inelasticProcess(am, mat, cv, previous);
			if (k == 0 && jact <= tol) {
				conv = true;
				break;
			} 
			else{
				conv = false;
			}
			if (k > maxIte) {
				conv = false;
				throw new NoReturnException(" Multiplesurface Closest Point ");
			} 
			if (Math.abs(jact) <= tol && r.norm() <= tol) {
				conv = true;
				break;
			}
			else{
				conv = false;
			}
			
			//5. Compute elastic moduli and consistent tangent moduli
			IMatrix invA = this.getConsistentTangetModulus(am, mat, cv, previous);
			IMatrix a = invA.inverse();
			IMatrix g = this.getConsistencyParameterOperator(am, mat, cv, previous);
			IMatrix invG = g.inverse();
			
			//6. Obtain increment to consistency parameter
			
			
		
		}while(!conv);
		
		Tensor stress = computeStressTensor(am, mat, cv, previous);
		
		
		
		
	}
	
	protected int inelasticProcess(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		int jact=0;
		double ft = this.getTensionLoadingFunction(mat, cv);
		double fc = this.getCompressionLoadingFunction(mat, cv);
		if(ft<=0.0 && fc<=0.0){
			jact=0;
		}
		if(ft>0.0 && fc<=0.0){
			jact=1;
		}
		if(ft<=0.0 && fc>0.0){
			jact=2;
		}
		if(ft>0.0 && fc>0.0){
			jact=3;
		}
		
		return jact;
	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor secantTensor = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 2 * m * (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k))) 
						+ (kp * hp + kn + hn - (2.0 / 3.0) * m) * delta.getValue(i, j) * delta.getValue(k, l);
						secantTensor.setValue(i, j, k, l, value);
					}
				}
			}
		}

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor ip = new Tensor(3);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double a = 2.0 * m0 * (1.0 - wc) * e.getValue(i, j) + k0 * trp * delta.getValue(i, j);
				ip.setValue(1, i, j, a);
				double b = 2.0 * m0 * (1.0 - wt) * e.getValue(i, j) + k0 * trn * delta.getValue(i, j);
				ip.setValue(2, i, j, b);
			}
		}

		return ip;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor lfp = new Tensor(3);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double dftde = 4.0 * (m * m) * e.getValue(i, j) + 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (kp * hp + kn * hn) * delta.getValue(i, j);
				lfp.setValue(1, i, j, dftde);
				double dfcdeb = 4.0 * (m * m) * e.getValue(i, j) + 3.0 * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (kp * hp + kn * hn) * delta.getValue(i, j);
				lfp.setValue(2, i, j, dfcdeb);
			}
		}

		return lfp;
	}

	protected Tensor getD2ftDeDt(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor dftdedDt = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = -8.0 * m0 * m0 * (1.0 - wt) * (1.0 - wc) * (1.0 - wc) * e.getValue(i, j) 
				+ 3.0 * (-6.0 * at * (-k0 * trp) + bt * drtdDt) * (kp * hp + kn * hn) * delta.getValue(i, j) 
				+ 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (-k0 * hp) * delta.getValue(i, j);
				dftdedDt.setValue(i, j, value);
			}
		}

		return dftdedDt;
	}

	protected Tensor getD2ftDeDc(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor dftdedDc = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = -8.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * e.getValue(i, j) 
				+ 3.0 * (-6.0 * at * (-k0 * trn)) * (kp * hp + kn * hn) * delta.getValue(i, j) 
				+ 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (-k0 * hn) * delta.getValue(i, j);
				dftdedDc.setValue(i, j, value);
			}
		}

		return dftdedDc;
	}

	protected Tensor getD2fcDeDt(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor dfcdedDt = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = -8.0 * m0 * m0 * (1.0 - wt) * (1.0 - wc) * (1.0 - wc) * e.getValue(i, j) 
				+ 3.0 * (6.0 * ac * (-k0 * trp)) * (kp * hp + kn * hn) * delta.getValue(i, j) 
				+ 3.0 * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (-k0 * hp) * delta.getValue(i, j);
				dfcdedDt.setValue(i, j, value);
			}
		}

		return dfcdedDt;
	}

	protected Tensor getD2fcDeDc(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor dfcdedDc = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = -8.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * e.getValue(i, j) 
				+ 3.0 * (6.0 * ac * (-k0 * trn) + bc * drcdDc) * (kp * hp + kn * hn) * delta.getValue(i, j) 
				+ 3.0 * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (-k0 * hn) * delta.getValue(i, j);
				dfcdedDc.setValue(i, j, value);
			}
		}

		return dfcdedDc;
	}

	protected Tensor getD2ftDe2(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor d2ftde2 = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 4.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * (1.0 - wc)
						* (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k)) 
						- (1.0 / 3.0) * delta.getValue(i, j) * delta.getValue(k, l))
						+ 3.0 * (-6.0 * at * (kp * hp+kn*hn)*delta.getValue(i, j))*delta.getValue(k,l);
						d2ftde2.setValue(i, j,k,l, value);
					}
				}
			}
		}

		return d2ftde2;
	}
	
	protected Tensor getD2fcDe2(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor d2fcde2 = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = 4.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * (1.0 - wc)
						* (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k)) 
						- (1.0 / 3.0) * delta.getValue(i, j) * delta.getValue(k, l))
						+ 3.0 * (6.0 * ac * (kp * hp+kn*hn)*delta.getValue(i, j))*delta.getValue(k,l);
						d2fcde2.setValue(i, j,k,l, value);
					}
				}
			}
		}

		return d2fcde2;
	}
	
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double dftdDt = -8.0 * m * m0 * (1.0 - wc) * je + 3.0 * k0 * trp * (6.0 * at * (kp * trp + kn * trn) - bt * rt) 
		+ 3.0 * bt * drtdDt * (kp * trp + kn * trn) - 2.0 * kt * rt * drtdDt * (1.0 - alpha * wc);
		double dftdDc = -8.0 * m * m0 * (1.0 - wt) * je 
		+ 3.0 * k0 * trn * (6.0 * at * (kp * trp + kn * trn) - bt * rt) + alpha * kt * rt * rt;
		double dfcdDt = -8.0 * m * m0 * (1.0 - wc) * je - k0 * trp * (2.0 * ac * (kp * trp + kn * trn) + bc * rc);
		double dfcdDc = -8.0 * m * m0 * (1.0 - wt) * je - 3.0 * k0 * trn * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) 
		+ 3.0 * bc * drcdDc * (kp * trp + kn * trn) - 2.0 * kc * rc * drcdDc;

		double det = dfcdDc * dftdDc - dfcdDt * dftdDc;

		Tensor h = new Tensor(2);
		h.setElement(0, 0, -dfcdDc / det);
		h.setElement(0, 1, +dftdDc / det);
		h.setElement(1, 0, +dfcdDt / det);
		h.setElement(1, 1, -dftdDt / det);
		h.setElement(2, 2, 1.0);

		return h;
	}

	protected double getTensionLoadingFunction(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double ft = 4.0 * m * m * je - 9.0 * at * (kp * trp + kn * trn) * (kp * trp + kn * trn) 
		+ 3.0 * bt * rt * (kp * trp + kn * trn) - kt * rt * rt * (1.0 - alpha * wc);

		return ft;
	}

	protected double getDftDt(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double dftdDt = -8.0 * m * m0 * (1.0 - wc) * je + 3.0 * k0 * trp * (6.0 * at * (kp * trp + kn * trn) - bt * rt) 
		+ 3.0 * bt * drtdDt * (kp * trp + kn * trn) - 2.0 * kt * rt * drtdDt * (1.0 - alpha * wc);

		return dftdDt;
	}

	protected double getDftDc(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double dftdDc = -8.0 * m * m0 * (1.0 - wt) * je 
		+ 3.0 * k0 * trn * (6.0 * at * (kp * trp + kn * trn) - bt * rt) + alpha * kt * (rt * rt);

		return dftdDc;
	}
	
	protected Tensor getDftDe(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor dftdDe = new Tensor(2);
		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				double value = 4.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * (1.0 - wc) * e.getValue(i, j) 
				+ 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (kp * hp + kn * hn) * delta.getValue(i, j);
				dftdDe.setValue(i, j, value);
			}
		}

		return dftdDe;
	}

	protected double getD2ftDt2(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);
		double d2rtdDt2 = ((BidissipativeMaterial) mat).getTensionSecondDerived(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double d2ftdDt2 = 8.0 * m0 * m0 * (1.0 - wc) * (1.0 - wc) * je + 3.0 * k0 * trp * (-6.0 * at * k0 * trp - bt * drtdDt) 
		+ 3.0 * bt * d2rtdDt2 * (kp * trp + kn * trn) - 3.0 * k0 * trp * bt * drtdDt - (2.0 * kt * drtdDt * drtdDt * (1.0 - alpha * wc) 
		+ 2.0 * kt * rt * d2rtdDt2 * (1.0 - alpha * wc));

		return d2ftdDt2;
	}

	protected double getD2ftDc2(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);
		double d2rtdDt2 = ((BidissipativeMaterial) mat).getTensionSecondDerived(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double d2ftdDc2 = 8.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * je + 3.0 * k0 * trn * (-6.0 * at * k0 * trn);

		return d2ftdDc2;
	}

	protected double getD2ftDtDc(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = mat.getMaterialValues(BidissipativeMaterial.at);
		double bt = mat.getMaterialValues(BidissipativeMaterial.bt);
		double kt = mat.getMaterialValues(BidissipativeMaterial.kat);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double drtdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wt);
		double d2rtdDt2 = ((BidissipativeMaterial) mat).getTensionSecondDerived(wt);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double d2ftdDtDc = 16.0 * m0 * m0 * (1.0 - wc) * (1.0 - wt) * je + 3.0 * k0 * trp * (-6.0 * at * k0 * trn) 
		+ 3.0 * bt * drtdDt * (-k0 * trn) + alpha * 2.0 * kt * rt * drtdDt;

		return d2ftdDtDc;
	}

	protected double getCompressionLoadingFunction(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double fc = 4.0 * m * m * je - 9.0 * ac * (kp * trp + kn * trn) * (kp * trp + kn * trn) 
		+ 3.0 * bc * rc * (kp * trp + kn * trn) - kc * rc * rc;

		return fc;
	}

	protected double getDfcDt(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double dfcdDt = -8.0 * m * m0 * (1.0 - wc) * je - 3.0 * k0 * trp * (6.0 * ac * (kp * trp + kn * trn) + bc * rc);

		return dfcdDt;
	}

	protected double getDfcDc(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double dfcdDc = -8.0 * m * m0 * (1.0 - wt) * je - 3.0 * k0 * trn * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) 
		+ 3.0 * bc * drcdDc * (kp * trp + kn * trn) - 2.0 * kc * rc * drcdDc;

		return dfcdDc;
	}
	
	protected Tensor getDfcDe(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDt = ((BidissipativeMaterial) mat).getTensionFisrtDerived(wc);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double hp = this.getHeavyside(tre);
		double hn = this.getHeavyside(-tre);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor dfcdDe = new Tensor(2);
		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				double value = 4.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * (1.0 - wc) * e.getValue(i, j) 
				+ 3.0 * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (kp * hp + kn * hn) * delta.getValue(i, j);
				dfcdDe.setValue(i, j, value);
			}
		}

		return dfcdDe;
	}

	protected double getD2fcDc2(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);
		double d2rcdDc2 = ((BidissipativeMaterial) mat).getCompressionSecondDerived(wc);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double d2fcdDc2 = 8.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * je - 3.0 * k0 * trn * (-6.0 * ac * k0 * trn + bc * drcdDc) 
		+ 3.0 * bc * d2rcdDc2 * (kp * trp + kn * trn) - 3.0 * bc * k0 * trn * drcdDc - (2.0 * kc * drcdDc * drcdDc + 2.0 * kc * rc * d2rcdDc2);

		return d2fcdDc2;
	}

	protected double getD2fcDt2(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);
		double d2rcdDc2 = ((BidissipativeMaterial) mat).getCompressionSecondDerived(wc);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double d2fcdDt2 = 8.0 * m0 * m0 * (1.0 - wc) * (1.0 - wc) * je - 3.0 * k0 * trp * (-6.0 * ac * k0 * trp);

		return d2fcdDt2;
	}

	protected double getD2fcDtDc(Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = mat.getMaterialValues(BidissipativeMaterial.ac);
		double bc = mat.getMaterialValues(BidissipativeMaterial.bc);
		double kc = mat.getMaterialValues(BidissipativeMaterial.kac);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		double drcdDc = ((BidissipativeMaterial) mat).getCompressionFisrtDerived(wc);
		double d2rcdDc2 = ((BidissipativeMaterial) mat).getCompressionSecondDerived(wc);

		double alpha = mat.getMaterialValues(BidissipativeMaterial.alpha);

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		double je = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				je = 0.5 * e.getValue(i, j) * e.getValue(i, j);
			}
		}

		double d2fcdDtDc = 16.0 * m0 * m0 * (1.0 - wc) * (1.0 - wt) * je 
		- 3.0 * k0 * trn * (-6.0 * ac * k0 * trp) + 3.0 * bc * drcdDc * (-k0 * trp);

		return d2fcdDtDc;
	}

	protected IMatrix getGeneralizedInelasticModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d = new IMatrix(2, 2);
		d.setZero();

		double wt = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double rc = ((BidissipativeMaterial) mat).getRt(wc);

		d.setElement(0, 0, rt);
		d.setElement(1, 1, rc);

		return d;
	}

	protected IVector getResidualFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// current state
		IVector cIneStrains = am.getActiveInternalVariablesVector(((Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS)).getTensor());
		IVector cIntVar = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES);
		int size = cIneStrains.getSize() + cIntVar.getSize();
		IVector curState = new IVector(size);

		// previous state
		IVector pIneStrains = am.getActiveInternalVariablesVector(((Tensor) previous.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS)).getTensor());
		IVector pIntVar = (IVector) previous.get(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES);
		IVector prevState = new IVector(size);

		int i;
		for (i = 0; i < cIneStrains.getSize(); i++) {
			curState.setElement(i, cIneStrains.getElement(i));
			prevState.setElement(i, pIneStrains.getElement(i));
		}
		i++;
		for (int j = 0; j < cIntVar.getSize(); j++) {
			curState.setElement(i, cIntVar.getElement(j));
			prevState.setElement(i, pIntVar.getElement(j));
			i++;
		}
		curState.scale(-1.0);

		// summation over the first derivatives of loading function
		//Tension
		IVector deltaT = new IVector(size);
		IVector dFtde = am.getActiveDualInternalVariablesVector(this.getDftDe(mat, cv).getTensor());
		double dFtdDt = this.getDftDt(mat, cv);
		double dFtdDc = this.getDftDc(mat, cv);
		double lT = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T);

		for (i = 0; i < dFtde.getSize(); i++) {
			deltaT.setElement(i, dFtde.getElement(i));
		}
		deltaT.setElement(i + 1, dFtdDt);
		deltaT.setElement(i + 2, dFtdDc);
		deltaT.scale(lT);

		//Compression
		IVector deltaC = new IVector(size);
		IVector dFcde = am.getActiveDualInternalVariablesVector(this.getDfcDe(mat, cv).getTensor());
		double dFcdDt = this.getDfcDt(mat, cv);
		double dFcdDc = this.getDfcDc(mat, cv);
		double lC = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C);
		for (i = 0; i < dFtde.getSize(); i++) {
			deltaC.setElement(i, dFcde.getElement(i));
		}
		deltaC.setElement(i + 1, dFcdDt);
		deltaC.setElement(i + 2, dFcdDc);
		deltaC.scale(lC);

		IVector residualFlow = curState.add2(prevState);
		residualFlow.add(deltaT);
		residualFlow.add(deltaC);

		return residualFlow;
	}

	protected IMatrix getConsistentTangetModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IMatrix compliance = am.reduceToMatrix(am.getComplianceTensor(mat.getPs()));
		IMatrix generalizedInelasticModulus = this.getGeneralizedInelasticModulus(am, mat, cv, previous).inverse();
		
		int size = compliance.getNumCol()+generalizedInelasticModulus.getNumCol();
		IMatrix heissian = new IMatrix(size,size);
		heissian.setZero();
		
		int i = 0;
		int j = 0;
		for(i=0;i<compliance.getNumCol();i++){
			for(j=0;j<compliance.getNumCol();j++){
				heissian.setElement(i, j, compliance.getElement(i, j));
			}
			
		}
		i++;
		j++;
		for(int l=0;l<generalizedInelasticModulus.getNumCol();l++){
			for(int m=0;m<generalizedInelasticModulus.getNumCol();m++){
				heissian.setElement(i, j, generalizedInelasticModulus.getElement(l, m));
				j++;
			}
			i++;
		}
		
		//summation over the second derivatives of loading function
		//Tension
		IMatrix deltaT = new IMatrix(size,size);
		IMatrix d2ftde = am.reduceToMatrix(this.getD2ftDe2(mat, cv));
		
		IVector d2ftdedDt = am.getActiveDualInternalVariablesVector(this.getD2fcDeDt(mat, cv).getTensor());
		IVector d2ftdedDc = am.getActiveDualInternalVariablesVector(this.getD2fcDeDt(mat, cv).getTensor());
		IMatrix d2ftdedq = new IMatrix(compliance.getNumRow(),heissian.getNumCol());
		for (int r = 0; r < d2ftdedq.getNumRow(); r++) {
			d2ftdedq.setElement(r, 0, d2ftdedDt.getElement(r));
			d2ftdedq.setElement(r, 1, d2ftdedDc.getElement(r));
		}
		IMatrix d2ftdqde = d2ftdedq.transpose3();
		
		IMatrix d2ftdq2 = new IMatrix(heissian.getNumRow(),heissian.getNumCol());
		double d2ftdDt = this.getD2ftDt2(mat, cv);
		double d2ftdDc = this.getD2ftDc2(mat, cv);
		double d2ftdDtdDc = this.getD2ftDtDc(mat, cv);
		d2ftdq2.setElement(0, 0, d2ftdDt);
		d2ftdq2.setElement(0, 1, d2ftdDtdDc);
		d2ftdq2.setElement(1, 0, d2ftdDtdDc);
		d2ftdq2.setElement(1, 1, d2ftdDc);
		
		double lT = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_T);
		
		i = 0;
		j = 0;
		for(i=0;i<d2ftde.getNumCol();i++){
			for(j=0;j<d2ftde.getNumCol();j++){
				deltaT.setElement(i, j, d2ftde.getElement(i, j));
			}
			
		}
		i++;
		j++;
		
		int cont = i;
		for (int l = 0; l < d2ftdedq.getNumRow(); l++) {
			deltaT.setElement(cont, 0, d2ftdedq.getElement(l, 0));
			deltaT.setElement(cont, 1, d2ftdedq.getElement(l, 1));
			deltaT.setElement(0,cont, d2ftdqde.getElement(0,l));
			deltaT.setElement(0,cont, d2ftdqde.getElement(1,l));
			cont++;
		}
		
		for(int l=0;l<d2ftdq2.getNumRow();l++){
			for(int m=0;m<d2ftdq2.getNumCol();m++){
				deltaT.setElement(i, j, d2ftdq2.getElement(l, m));
				j++;
			}
			i++;
		}
		
		deltaT.scale(lT);
		
		//Compression
		IMatrix deltaC = new IMatrix(size,size);
		IMatrix d2fcde = am.reduceToMatrix(this.getD2fcDe2(mat, cv));
		
		IVector d2fcdedDt = am.getActiveDualInternalVariablesVector(this.getD2fcDeDt(mat, cv).getTensor());
		IVector d2fcdedDc = am.getActiveDualInternalVariablesVector(this.getD2fcDeDt(mat, cv).getTensor());
		IMatrix d2fcdedq = new IMatrix(compliance.getNumRow(),heissian.getNumCol());
		for (int r = 0; r < d2fcdedq.getNumRow(); r++) {
			d2fcdedq.setElement(r, 0, d2fcdedDt.getElement(r));
			d2fcdedq.setElement(r, 1, d2fcdedDc.getElement(r));
		}
		IMatrix d2fcdqde = d2fcdedq.transpose3();
		
		IMatrix d2fcdq2 = new IMatrix(heissian.getNumRow(),heissian.getNumCol());
		double d2fcdDt = this.getD2fcDt2(mat, cv);
		double d2fcdDc = this.getD2fcDc2(mat, cv);
		double d2fcdDtdDc = this.getD2fcDtDc(mat, cv);
		d2fcdq2.setElement(0, 0, d2fcdDt);
		d2fcdq2.setElement(0, 1, d2fcdDtdDc);
		d2fcdq2.setElement(1, 0, d2fcdDtdDc);
		d2fcdq2.setElement(1, 1, d2fcdDc);
		
		double lC = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER_C);
		
		i = 0;
		j = 0;
		for(i=0;i<d2fcde.getNumCol();i++){
			for(j=0;j<d2fcde.getNumCol();j++){
				deltaC.setElement(i, j, d2fcde.getElement(i, j));
			}
			
		}
		i++;
		j++;
		
		cont = i;
		for (int l = 0; l < d2fcdedq.getNumRow(); l++) {
			deltaC.setElement(cont, 0, d2fcdedq.getElement(l, 0));
			deltaC.setElement(cont, 1, d2fcdedq.getElement(l, 1));
			deltaC.setElement(0,cont, d2fcdqde.getElement(0,l));
			deltaC.setElement(0,cont, d2fcdqde.getElement(1,l));
			cont++;
		}
		
		for(int l=0;l<d2fcdq2.getNumRow();l++){
			for(int m=0;m<d2fcdq2.getNumCol();m++){
				deltaC.setElement(i, j, d2fcdq2.getElement(l, m));
				j++;
			}
			i++;
		}
		
		deltaC.scale(lC);
		
		return heissian;
	}
	
	protected IMatrix getConsistencyParameterOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IMatrix invA = this.getConsistentTangetModulus(am, mat, cv, previous);
		IMatrix a  = invA.inverse();
		IMatrix der = this.getFirstDerivatives(am, mat, cv, previous);
		IMatrix derT = der.transpose3();
		IMatrix aux = a.mul2(derT);
		IMatrix g = der.mul2(aux);
		return g;
	}
	
	protected IMatrix getFirstDerivatives(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IMatrix derivatives = new IMatrix(this.getNumberOfInternalVariables(),am.getNumberOfInternalVariables());
		//Tension
		IVector dFtde = am.getActiveDualInternalVariablesVector(this.getDftDe(mat, cv).getTensor());
		double dFtdDt = this.getDftDt(mat, cv);
		double dFtdDc = this.getDftDc(mat, cv);
		
		//Compression
		IVector dFcde = am.getActiveDualInternalVariablesVector(this.getDfcDe(mat, cv).getTensor());
		double dFcdDt = this.getDfcDt(mat, cv);
		double dFcdDc = this.getDfcDc(mat, cv);
	
		int i = 0;
		for (i = 0; i < derivatives.getNumCol(); i++) {
			derivatives.setElement(0,i, dFtde.getElement(i));
			derivatives.setElement(1,i, dFcde.getElement(i));
		}
		
		derivatives.setElement(0, i+1, dFtdDt);
		derivatives.setElement(0, i+2, dFtdDc);
		derivatives.setElement(1, i+1, dFcdDt);
		derivatives.setElement(1, i+2, dFcdDc);
		
		return derivatives;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor strain = new Tensor(2);
		strain.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR, strain);

		Tensor stress = this.computeStressTensor(am, mat, cv, previous);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, stress);
	}
	

	protected Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double m = (1.0 - wt) * (1.0 - wc) * m0;
		double kp = (1.0 - wt) * k0;
		double kn = (1.0 - wc) * k0;

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}

		Tensor stress = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 2.0 * m * e.getValue(i, j) + kp * trp * delta.getValue(i, j) + kn * trn * delta.getValue(i, j);
				stress.setValue(i, j, value);
			}
		}
		return stress;
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

	}

	protected double getPositiveTrace(Tensor x) {
		double r = 0.0;
		for (int i = 1; i <= 3; i++) {
			double aux = x.getValue(i, i);
			if (aux > 0) {
				r += aux;
			}
		}
		return r;
	}

	protected double getNegativeTrace(Tensor x) {
		double r = 0.0;
		for (int i = 1; i <= 3; i++) {
			double aux = x.getValue(i, i);
			if (aux < 0) {
				r += aux;
			}
		}
		return r;
	}

	protected double getHeavyside(double x) {
		double r = 0;
		if (x >= 0.0) {
			r = 1.0;
		} else {
			r = 0.0;
		}
		return r;
	}

	protected Tensor getDeviatoricStrain(Tensor strain) {
		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		Tensor e = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
				e.setValue(i, j, value);
			}
		}
		return e;
	}

	/** {@inheritDoc} */
	public int getNumberOfInternalVariables() {
		return 2;
	}
	
	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(MLFICMBiDissipativeDamageModelFilter.W_T, new Double(0.0));
		previous.put(MLFICMBiDissipativeDamageModelFilter.W_C, new Double(0.0));

		cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, new Double(0.0));
		cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, new Double(0.0));
		Tensor t = new Tensor(2);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR, t);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, t);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MLFICMBiDissipativeDamageModelFilter.W_T, cv.get(MLFICMBiDissipativeDamageModelFilter.W_T));
		previous.put(MLFICMBiDissipativeDamageModelFilter.W_C, cv.get(MLFICMBiDissipativeDamageModelFilter.W_C));
	}

}


final class NoReturnException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructor.
	 * @param message message
	 */
	NoReturnException(String message) {
		super("Return not achieved with the " + message + " algorithm");
	}

}

// public Tensor returnMapping(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
//	
// // double pDt = (Double)previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
// // double pDc = (Double)previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
// double pDt = 0.0;
// double pDc = 0.0;
// double dt = pDt;
// double dc = pDc;
//	
// double lft = this.getTensionLoadingFunction(mat, pDt, pDc, cv);
// double lfc = this.getCompressionLoadingFunction(mat, pDt, pDc, cv);
//	
// // //test elastic behavior
// // if(lft<=0.0 && lfc<=0.0){
// // dt = 0.0;
// // dc = 0.0;
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// //
// // //test damage in tension
// // if (lft > 0.0 && lfc <= 0.0) {
// // dt = this.getDt(mat, cv, previous);
// // lfc = this.getCompressionLoadingFunction(mat, dt, dc, cv);
// // if (lfc <= 0.0) {
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// // }
// //
// // //test damage in compression
// // if (lft <= 0.0 && lfc > 0.0) {
// // dc = this.getDc(mat, cv, previous);
// // lft = this.getTensionLoadingFunction(mat, dt, dc, cv);
// // if (lft <= 0.0) {
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// // }
//	
// // //test damage in tension and compression
// // if (lft > 0.0 && lfc > 0.0) {
// // dt = this.getDc(mat, cv, previous);
// // double auxLFT = this.getTensionLoadingFunction(mat, dt, dc, cv);
// // if (auxLFT <= 0.0) {
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_T, dt);
// // cv.put(MLFICMBiDissipativeDamageModelFilter.W_C, dc);
// // }
// // }
//	
// Tensor stress = this.computeStressTensor(am, mat, cv, previous);
// return stress;
// }
//
// protected double getDt(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
// int numMaxIte = 1000;
// double tol = 0.000000001;
//
// // double pDt = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
// // double pDc = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
// double pDt = 0.0;
// double pDc = 0.0;
// double dt = pDt;
// double dc = pDc;
//	
// boolean conv = true;
// int cont = 0;
//
// double f = this.getTensionLoadingFunction(mat, dt, dc, cv);
// double fl = this.getDftDt(mat, dt, dc, cv);
// do {
// double delta = (f / fl);
// dt = pDt - delta;
// pDt = dt;
// f = this.getTensionLoadingFunction(mat, pDt, dc, cv);
// fl = this.getDftDt(mat, pDt, dc, cv);
//		
// if (Math.abs(delta) < tol && Math.abs(f) < tol) {
// break;
// }
//
// if (cont > numMaxIte) {
// break;
// } else {
// cont++;
// }
// } while (conv);
//
// return dt;
// }
//
// protected double getDc(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
// int numMaxIte = 1000;
// double tol = 0.000000001;
//
// double pDt = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_T);
// double pDc = (Double) previous.get(MLFICMBiDissipativeDamageModelFilter.W_C);
// double dt = pDt;
// double dc = pDc;
//
// boolean conv = false;
// int cont = 0;
//
// do {
// double f = this.getCompressionLoadingFunction(mat, dt, dc, cv);
// double fl = this.getDfcDc(mat, dt, dc, cv);
// double delta = (f / fl);
// dc += dc - delta;
//
// if (Math.abs(delta) < tol && Math.abs(f) < tol) {
// break;
// }
//
// if (cont > numMaxIte) {
// break;
// } else {
// cont++;
// }
// } while (conv);
//
// return dc;
// }
//
// protected double[] getVertexDamage(Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//	
// return null;
// }
