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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.BidissipativeMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic damage model with two damage's surfaces.
 * 
 * @author Samuel Silva Penna
 * @since 24/11/2010
 */
public class MLFICMBiDissipativeDamageModelFilter extends MLFBiDissipativeConstitutiveModelFilter implements Serializable {

	protected static final long serialVersionUID = 1L;
	
	/** Constructs this Constitutive Model. */
	public MLFICMBiDissipativeDamageModelFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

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
						double value = 2.0 * m * (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k))) 
						+ (kp * hp + kn * hn - (2.0 / 3.0) * m) * delta.getValue(i, j) * delta.getValue(k, l);
						secantTensor.setValue(i, j, k, l, value);
					}
				}
			}
		}

		return secantTensor;
	}

	public Tensor getTangentOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor tangent = this.getSecantTensor(am, mat, cv);
		
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		
		Tensor identity3 = new Tensor(4);
		for(int i=1;i<=3;i++){
			for(int j=1;j<=3;j++){
				for(int k=1;k<=3;k++){
					for(int l=1;l<=3;l++){
						double value = 0.5*(delta.getValue(i, k)*delta.getValue(j, l)+delta.getValue(i, l)*delta.getValue(j, k)) - (1.0/3.0)*delta.getValue(i, j)*delta.getValue(k, l);
						identity3.setValue(i, j, k, l, value);
					}
				}
			}
		}
		
		Tensor r = new Tensor(2);
		r = identity3.klDOTklij(e);
		
		Tensor a = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 2.0 * m0 * (1 - wc) * r.getValue(i, j) + k0 * trp * delta.getValue(i, j);
				a.setValue(i, j, value);
			}
		}

		Tensor b = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 2.0 * m0 * (1 - wt) * r.getValue(i, j) + k0 * trn * delta.getValue(i, j);
				b.setValue(i, j, value);
			}
		}
		
		double dfcDc = this.getDfcDc(mat, cv);
		double dfcDt = this.getDfcDt(mat, cv);
		double dftDc = this.getDftDc(mat, cv);
		double dftDt = this.getDftDt(mat, cv);
		double h = dftDt*dfcDc-dftDc*dfcDt;
		
		Tensor dftDe = this.getDftDe(mat, cv);
		Tensor dfcDe = this.getDftDe(mat, cv);
		
		Tensor aux3 = dfcDe.scale(dftDc);
		Tensor aux4 = dftDe.scale(dfcDc);
		aux3.sub2(aux4);
		Tensor auxA = a.ijVEC3kl(aux3);
		auxA.scale(1.0/h);
		
		Tensor aux5 = dftDe.scale(dfcDt);
		Tensor aux6 = dfcDe.scale(dftDt);
		aux5.sub2(aux6);
		Tensor auxB = b.ijVEC3kl(aux5);
		auxB.scale(1.0/h);
		
		tangent.sub2(auxA);
		tangent.sub2(auxB);
		
		return tangent;
	}
	
	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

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
				ip.setValue(1, i, j, -a);
				double b = 2.0 * m0 * (1.0 - wt) * e.getValue(i, j) + k0 * trn * delta.getValue(i, j);
				ip.setValue(2, i, j, -b);
			}
		}

		return ip;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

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

		Tensor identity3 = new Tensor(4);
		for(int i=1;i<=3;i++){
			for(int j=1;j<=3;j++){
				for(int k=1;k<=3;k++){
					for(int l=1;l<=3;l++){
						double value = 0.5*(delta.getValue(i, k)*delta.getValue(j, l)+delta.getValue(i, l)*delta.getValue(j, k)) - (1.0/3.0)*delta.getValue(i, j)*delta.getValue(k, l);
						identity3.setValue(i, j, k, l, value);
					}
				}
			}
		}
		
		Tensor r = new Tensor(2);
		r = identity3.klDOTklij(e);
		
		Tensor lfp = new Tensor(3);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double dftde = 4.0 * (m * m) * e.getValue(i, j) + 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (kp * hp + kn * hn) * delta.getValue(i, j);
				lfp.setValue(1, i, j, dftde);
				double dfcde = 4.0 * (m * m) * e.getValue(i, j) + 3.0 * ( 6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (kp * hp + kn * hn) * delta.getValue(i, j);
				lfp.setValue(2, i, j, dfcde);
			}
		}

		return lfp;
	}
	
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		double dfcdDt = -8.0 * m * m0 * (1.0 - wc) * je - 3.0 * k0 * trp * (6.0 * ac * (kp * trp + kn * trn) + bc * rc);
		double dfcdDc = -8.0 * m * m0 * (1.0 - wt) * je - 3.0 * k0 * trn * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) 
		+ 3.0 * bc * drcdDc * (kp * trp + kn * trn) - 2.0 * kc * rc * drcdDc;
		
		double det = dftdDt * dfcdDc - dftdDc * dfcdDt;

		Tensor h = new Tensor(2);
		h.setElement(0, 0, dfcdDc / det);
		h.setElement(0, 1, -dftdDc / det);
		h.setElement(1, 0, -dfcdDt / det);
		h.setElement(1, 1, dftdDt / det);
		h.setElement(2, 2, 1.0);

		return h;
	}

	protected Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		
		Tensor stress = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 2.0 * m * e.getValue(i, j) + kp * trp * hp * delta.getValue(i, j) + kn * trn * hn * delta.getValue(i, j);
				stress.setValue(i, j, value);
			}
		}
		
		return stress;
	}
	
	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor strain = new Tensor(2);
		strain.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR, strain);
		
//		this.closestPointProjection(e, am, mat, cv, previous);
//		this.multisurfaceClosestPointProjection(e, am, mat, cv, previous);
		

		this.unLoadLaw(e, am, mat, cv, previous);
		
		Tensor stress = this.getSecantTensor(am, mat, cv).ijklDOTkl(strain);
		Tensor stress2 = this.computeStressTensor(am, mat, cv, previous);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, stress2);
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
		Tensor strain = (Tensor)cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		
		double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		double wt = ((BidissipativeMaterial) mat).getDamageS(trp);
		double wc = ((BidissipativeMaterial) mat).getDamageS(trn);
		IVector q = new IVector(2);
		q.setElement(0, 1.0 - wt);
		q.setElement(1, 1.0 - wc);
		cv.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, q);
		
		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);
		if (preMaxStrain <= trp) {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, trp);
		} else {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, preMaxStrain);
		}
	
	}
	
	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw3(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		IVector q = new IVector(2);
		
		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double trp = this.getPositiveTrace(strain);
		double trn = this.getNegativeTrace(strain);
		
		Tensor prevStrain = (Tensor) previous.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR);
		double prevTrp = this.getPositiveTrace(strain);
		double prevTrn = this.getNegativeTrace(strain);
		
		double k0 = mat.getMaterialValues(MicroplaneMaterial.A1);
		double kcur = (Double) cv.get(SLFOCMSODamageDeBorstFilter.KAPPA);
		double kprev = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);

		double ft =  this.getTensionLoadingFunction(am, mat, cv, previous);
		double kp = kcur - kprev;
		double fp = ft - ((Double) previous.get(MLFICMBiDissipativeDamageModelFilter.LOADING_FUNCTION_T));

		if (ft <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			q.setElement(0, 0.0);
			q.setElement(1, 0.0);
		} else if (ft == 0.0 && kp >= 0.0 && fp == 0.0 || ft == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			double wt = ((BidissipativeMaterial) mat).getDamageS(trp);
			double wc = ((BidissipativeMaterial) mat).getDamageS(trn);
			q.setElement(0, 1.0 - wt);
			q.setElement(1, 1.0 - wc);
		} else if (ft <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			double wt = ((BidissipativeMaterial) mat).getDamageS(trp);
			double wc = ((BidissipativeMaterial) mat).getDamageS(trn);
			q.setElement(0, 1.0 - wt);
			q.setElement(1, 1.0 - wc);
		} else if (ft <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			double wt = ((BidissipativeMaterial) mat).getDamageS(trp);
			double wc = ((BidissipativeMaterial) mat).getDamageS(trn);
			q.setElement(0, 1.0 - wt);
			q.setElement(1, 1.0 - wc);
		} else {
			//System.out.println("Tilt");
			double wt = ((BidissipativeMaterial) mat).getDamageS(trp);
			double wc = ((BidissipativeMaterial) mat).getDamageS(trn);
			q.setElement(0, 1.0 - wt);
			q.setElement(1, 1.0 - wc);
		}

		cv.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, q);
		
	}

	protected double getPositiveTrace(Tensor x) {
		double r = 0.0;
		double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
		r = 0.5 * (tr + Math.abs(tr));
		return r;
	}

	protected double getNegativeTrace(Tensor x) {
		double r = 0.0;
		double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
		r = 0.5 * (tr - Math.abs(tr));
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
		Tensor t = new Tensor(2);
		IVector v = new IVector(this.getNumberOfInternalVariables());
		previous.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, v);
		
		previous.put(MLFICMBiDissipativeDamageModelFilter.KAPPA, mat.getMaterialValues(MicroplaneMaterial.A1));
		
		previous.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS, t);
		previous.put(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES, v);
		
		previous.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER, v);
		previous.put(MLFICMBiDissipativeDamageModelFilter.LOADING_FUNCTION_T, -100000.0);

		cv.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, v);
		cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS, t);
		cv.put(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES, v);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR, t);
		cv.put(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR, t);
		cv.put(MLFICMBiDissipativeDamageModelFilter.LOADING_FUNCTION_T, -1000.0);
		
		cv.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER, v);
		
		cv.put(MLFICMBiDissipativeDamageModelFilter.KAPPA, mat.getMaterialValues(MicroplaneMaterial.A1));

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES, cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES));
		previous.put(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS, cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_STRAINS));
		previous.put(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES, cv.get(MLFICMBiDissipativeDamageModelFilter.INTERNAL_VARIABLES));
		previous.put(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR, cv.get(MLFICMBiDissipativeDamageModelFilter.STRAIN_TENSOR));
		previous.put(MLFICMBiDissipativeDamageModelFilter.KAPPA, cv.get(MLFICMBiDissipativeDamageModelFilter.KAPPA));
		previous.put(MLFICMBiDissipativeDamageModelFilter.LOADING_FUNCTION_T, cv.get(MLFICMBiDissipativeDamageModelFilter.LOADING_FUNCTION_T));
		
	}

	//**************************************************************************************************************************************
	//
	//
	// Methods for the return mapping algorithm
	//
	//
	//***************************************************************************************************************************************
	
	protected Tensor getInelasticStrainsIncrements(IVector vector, AnalysisModel am) {
		IVector incISV = new IVector(am.getNumberOfInternalVariables());
		for(int i=0;i<incISV.getSize();i++){
			incISV.setElement(i, vector.getElement(i));
		}
		Tensor dep = new Tensor(2);
		dep.setTensor(am.getActiveInternalVariablesTensor(incISV));
		return dep;
	}

	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
		int size = am.getNumberOfInternalVariables();
		IVector dalpha = new IVector(this.getNumberOfInternalVariables());
		for(int i = 0;i<dalpha.getSize();i++){
			dalpha.setElement(i, vector.getElement(i+size));
		}
		return dalpha;
	}
		
	@Override
	protected int getInelasticProcess(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		int jact = 0;
		double ft = this.getTensionLoadingFunction(am, mat, cv, previous);
		double fc = this.getCompressionLoadingFunction(am, mat, cv, previous);
		if (ft <= 0.0 && fc <= 0.0) {
			jact = 0;
		}
		if (ft > 0.0 && fc <= 0.0) {
			jact = 1;
		}
		if (ft <= 0.0 && fc > 0.0) {
			jact = 2;
		}
		if (ft > 0.0 && fc > 0.0) {
			jact = 3;
		}
		return jact;
	}

	protected IVector getDualInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d = getGeneralizedInelasticModulus(am, mat, cv, previous);
		IVector alpha = new IVector((IVector) cv.get(MLFBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
		IVector q = d.mul(alpha);
		q.scale(-1.0);
		return q;
	}
	
	protected IMatrix getGeneralizedInelasticModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d = new IMatrix(2, 2);
		d.setZero();

		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);
		double rt = ((BidissipativeMaterial) mat).getRt(wt);
		double rc = ((BidissipativeMaterial) mat).getRc(wc);
		
//		d = new IMatrix(this.getHardeningSofteningPotential(am, mat, cv).getTensor());
//		d.trim(2, 2);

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
		for (int j = 0; j < cIntVar.getSize(); j++) {
			curState.setElement(cIneStrains.getSize()+j, cIntVar.getElement(j));
			prevState.setElement(pIneStrains.getSize()+j, pIntVar.getElement(j));
		}
		curState.scale(-1.0);

		IVector dGamma = ((IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER));
		
		// summation over the first derivatives of loading function
		//Tension
		IVector deltaT = new IVector(size);
		IVector dFtde = am.getActiveDualInternalVariablesVector(this.getDftDe(mat, cv).getTensor());
		double dFtdDt = this.getDftDt(mat, cv);
		double dFtdDc = this.getDftDc(mat, cv);
		double lT = dGamma.getElement(0);
		for (i = 0; i < dFtde.getSize(); i++) {
			deltaT.setElement(i, dFtde.getElement(i));
		}
		deltaT.setElement(dFtde.getSize(), dFtdDt);
		deltaT.setElement(dFtde.getSize() + 1, dFtdDc);
		deltaT.scale(lT);

		//Compression
		IVector deltaC = new IVector(size);
		IVector dFcde = am.getActiveDualInternalVariablesVector(this.getDfcDe(mat, cv).getTensor());
		double dFcdDt = this.getDfcDt(mat, cv);
		double dFcdDc = this.getDfcDc(mat, cv);
		double lC = dGamma.getElement(1);
		for (i = 0; i < dFcde.getSize(); i++) {
			deltaC.setElement(i, dFcde.getElement(i));
		}
		deltaC.setElement(dFcde.getSize(), dFcdDt);
		deltaC.setElement(dFcde.getSize() + 1, dFcdDc);
		deltaC.scale(lC);
		
		IVector residualFlow = curState.add2(prevState);
		int jact = (Integer)cv.get(MLFICMBiDissipativeDamageModelFilter.J_ACT);
		if(jact==1){
			residualFlow.add(deltaT);
		} else if(jact==2){
			residualFlow.add(deltaC);
		} else if(jact==3){
			residualFlow.add(deltaT);
			residualFlow.add(deltaC);
		} else {
			
		}
		return residualFlow;
	}
	
	protected IMatrix getConsistentTangentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IMatrix compliance = am.reduceToMatrix(am.getComplianceTensor(mat.getPs()));
		IMatrix generalizedInelasticModulus = this.getGeneralizedInelasticModulus(am, mat, cv, previous).inverse();

		int size = compliance.getNumCol() + generalizedInelasticModulus.getNumCol();
		IMatrix algorModulus = new IMatrix(size, size);
		algorModulus.setZero();

		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				algorModulus.setElement(i, j, compliance.getElement(i, j));
			}
		}
		for (int n = 0; n < generalizedInelasticModulus.getNumRow(); n++) {
			for (int m = 0; m < generalizedInelasticModulus.getNumCol(); m++) {
				algorModulus.setElement(compliance.getNumRow() + n, compliance.getNumCol() + m, generalizedInelasticModulus.getElement(n, m));
			}
		}
		
		//summation over the second derivatives of loading function
		//Tension
		IMatrix deltaT = new IMatrix(size,size);
		IMatrix d2ftde2 = am.reduceToMatrix(this.getD2ftDe2(mat, cv));
		
		IVector d2ftdedDt = am.getActiveDualInternalVariablesVector(this.getD2ftDeDt(mat, cv).getTensor());
		IVector d2ftdedDc = am.getActiveDualInternalVariablesVector(this.getD2ftDeDc(mat, cv).getTensor());
		IMatrix d2ftdedq = new IMatrix(compliance.getNumRow(),generalizedInelasticModulus.getNumCol());
		for (int r = 0; r < d2ftdedq.getNumRow(); r++) {
			d2ftdedq.setElement(r, 0, d2ftdedDt.getElement(r));
			d2ftdedq.setElement(r, 1, d2ftdedDc.getElement(r));
		}
		IMatrix d2ftdqde = d2ftdedq.transpose3();
		
		IMatrix d2ftdq2 = new IMatrix(generalizedInelasticModulus.getNumRow(),generalizedInelasticModulus.getNumCol());
		double d2ftdDt2 = this.getD2ftDt2(mat, cv);
		double d2ftdDc2 = this.getD2ftDc2(mat, cv);
		double d2ftdDtdDc = this.getD2ftDtDc(mat, cv);
		d2ftdq2.setElement(0, 0, d2ftdDt2);
		d2ftdq2.setElement(0, 1, d2ftdDtdDc);
		d2ftdq2.setElement(1, 0, d2ftdDtdDc);
		d2ftdq2.setElement(1, 1, d2ftdDc2);
		
		for (int i = 0; i < d2ftde2.getNumRow(); i++) {
			for (int j = 0; j < d2ftde2.getNumCol(); j++) {
				deltaT.setElement(i, j, d2ftde2.getElement(i, j));
			}
		}
		for (int p = 0; p < compliance.getNumRow(); p++) {
			for (int q = 0; q < generalizedInelasticModulus.getNumCol(); q++) {
				deltaT.setElement(p, compliance.getNumCol()+q, d2ftdedq.getElement(p, q));
				deltaT.setElement(compliance.getNumRow() + q, p, d2ftdqde.getElement(q, p));
			}
		}
		for (int n = 0; n < d2ftdq2.getNumRow(); n++) {
			for (int m = 0; m < d2ftdq2.getNumCol(); m++) {
				deltaT.setElement(compliance.getNumRow() + n, compliance.getNumCol() + m, d2ftdq2.getElement(n, m));
			}
		}
		
		double lT = ((IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER)).getElement(0);
		deltaT.scale(lT);
		
		//Compression
		IMatrix deltaC = new IMatrix(size,size);
		IMatrix d2fcde = am.reduceToMatrix(this.getD2fcDe2(mat, cv));
		
		IVector d2fcdedDt = am.getActiveDualInternalVariablesVector(this.getD2fcDeDt(mat, cv).getTensor());
		IVector d2fcdedDc = am.getActiveDualInternalVariablesVector(this.getD2fcDeDc(mat, cv).getTensor());
		IMatrix d2fcdedq = new IMatrix(compliance.getNumRow(),generalizedInelasticModulus.getNumCol());
		for (int r = 0; r < d2fcdedq.getNumRow(); r++) {
			d2fcdedq.setElement(r, 0, d2fcdedDt.getElement(r));
			d2fcdedq.setElement(r, 1, d2fcdedDc.getElement(r));
		}
		IMatrix d2fcdqde = d2fcdedq.transpose3();
		
		IMatrix d2fcdq2 = new IMatrix(generalizedInelasticModulus.getNumRow(),generalizedInelasticModulus.getNumCol());
		double d2fcdDt = this.getD2fcDt2(mat, cv);
		double d2fcdDc = this.getD2fcDc2(mat, cv);
		double d2fcdDtdDc = this.getD2fcDtDc(mat, cv);
		d2fcdq2.setElement(0, 0, d2fcdDt);
		d2fcdq2.setElement(0, 1, d2fcdDtdDc);
		d2fcdq2.setElement(1, 0, d2fcdDtdDc);
		d2fcdq2.setElement(1, 1, d2fcdDc);
		
		for(int i=0;i<d2fcde.getNumCol();i++){
			for(int j=0;j<d2fcde.getNumCol();j++){
				deltaC.setElement(i, j, d2fcde.getElement(i, j));
			}
		}
		for (int p = 0; p < compliance.getNumRow(); p++) {
			for (int q = 0; q < generalizedInelasticModulus.getNumCol(); q++) {
				deltaC.setElement(p, compliance.getNumCol()+q, d2fcdedq.getElement(p, q));
				deltaC.setElement(compliance.getNumRow() + q, p, d2fcdqde.getElement(q, p));
			}
		}
		for (int n = 0; n < d2fcdq2.getNumRow(); n++) {
			for (int m = 0; m < d2fcdq2.getNumCol(); m++) {
				deltaC.setElement(compliance.getNumRow() + n, compliance.getNumCol() + m, d2fcdq2.getElement(n, m));
			}
		}
		double lC = ((IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.INELASTIC_MULTIPLIER)).getElement(1);
		deltaC.scale(lC);
		
		int jact = (Integer)cv.get(MLFICMBiDissipativeDamageModelFilter.J_ACT);
		if(jact==1){
			algorModulus.add(deltaT);
		} else if(jact==2){
			algorModulus.add(deltaC);
		} else if(jact==3){
			algorModulus.add(deltaT);
			algorModulus.add(deltaC);
		} else {
			
		}
		
		return algorModulus;
	}
	
	protected IMatrix getConsistencyParameterOperator(IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous){
		IMatrix der = this.getFirstDerivatives(am, mat, cv, previous);
		IMatrix derT = der.transpose3();
		IMatrix aux = a.mul2(derT);
		IMatrix g = der.mul2(aux);	
		return g;
	}
	
	protected IMatrix getFirstDerivatives(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix derivatives = new IMatrix(this.getNumberOfInternalVariables(), am.getNumberOfInternalVariables() + this.getNumberOfInternalVariables());
		// Tension
		IVector dFtde = am.getActiveDualInternalVariablesVector(this.getDftDe(mat, cv).getTensor());
		double dFtdDt = this.getDftDt(mat, cv);
		double dFtdDc = this.getDftDc(mat, cv);

		// Compression
		IVector dFcde = am.getActiveDualInternalVariablesVector(this.getDfcDe(mat, cv).getTensor());
		double dFcdDt = this.getDfcDt(mat, cv);
		double dFcdDc = this.getDfcDc(mat, cv);
		
		int jact = (Integer)cv.get(MLFICMBiDissipativeDamageModelFilter.J_ACT);
		if(jact==1){
			derivatives = new IMatrix(1, am.getNumberOfInternalVariables() + this.getNumberOfInternalVariables());
			for (int i = 0; i < dFcde.getSize(); i++) {
				derivatives.setElement(0, i, dFtde.getElement(i));
			}
			derivatives.setElement(0, dFtde.getSize(), dFtdDt);
			derivatives.setElement(0, dFtde.getSize() + 1, dFtdDc);
		} else if(jact==2){
			derivatives = new IMatrix(1, am.getNumberOfInternalVariables() + this.getNumberOfInternalVariables());
			for (int i = 0; i < dFcde.getSize(); i++) {
				derivatives.setElement(0, i, dFcde.getElement(i));
			}
			derivatives.setElement(0, dFcde.getSize(), dFcdDt);
			derivatives.setElement(0, dFcde.getSize() + 1, dFcdDc);
		} else if(jact==3){
			derivatives = new IMatrix(this.getNumberOfInternalVariables(), am.getNumberOfInternalVariables() + this.getNumberOfInternalVariables());
			for (int i = 0; i < dFcde.getSize(); i++) {
				derivatives.setElement(0, i, dFtde.getElement(i));
				derivatives.setElement(1, i, dFcde.getElement(i));
			}
			derivatives.setElement(0, dFtde.getSize(), dFtdDt);
			derivatives.setElement(0, dFtde.getSize() + 1, dFtdDc);
			derivatives.setElement(1, dFcde.getSize(), dFcdDt);
			derivatives.setElement(1, dFcde.getSize() + 1, dFcdDc);
		}
				
		return derivatives;
	}
	
	@Override
	protected IVector getConsistencyParameterIncrement(IMatrix invG, IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector dlb2 = new IVector(2);
		IVector dOp = this.getDeltaOperator(a, am, mat, cv, previous);
		IVector aux = invG.mul(dOp);
		for(int i = 0;i<aux.getSize();i++){
			dlb2.setElement(i, aux.getElement(i));
		}
		return dlb2;
	}
	
	protected IVector getDeltaOperator(IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector delta = new IVector(2);
		int jact = (Integer) cv.get(MLFICMBiDissipativeDamageModelFilter.J_ACT);

		if (jact == 0) {
			delta = new IVector(2);
		} else if (jact == 1) {
			delta = new IVector(1);
			IMatrix derivatives = this.getFirstDerivatives(am, mat, cv, previous);		
			IVector r = this.getResidualFlow(am, mat, cv, previous);
			IVector aux = a.mul(r);
			IVector aux1 = derivatives.mul(aux);
			double ft = this.getTensionLoadingFunction(am, mat, cv, previous);
			double v = ft - aux1.getElement(0);
			delta.setElement(0, v);
		} else if (jact == 2) {
			delta = new IVector(1);
			IMatrix derivatives = this.getFirstDerivatives(am, mat, cv, previous);
			IVector r = this.getResidualFlow(am, mat, cv, previous);
			IVector aux = a.mul(r);
			IVector aux1 = derivatives.mul(aux);
			double fc = this.getCompressionLoadingFunction(am, mat, cv, previous);
			double v = fc - aux1.getElement(0);
			delta.setElement(0, v);
		} else if (jact == 3) {
			IMatrix derivatives = this.getFirstDerivatives(am, mat, cv, previous);
			IVector r = this.getResidualFlow(am, mat, cv, previous);

			IVector derT = new IVector(derivatives.getNumCol());
			derivatives.getRow(0, derT);
			// Tension
			IVector auxT = a.mul(r);
			double aux1T = derT.dot(auxT);
			double ft = this.getTensionLoadingFunction(am, mat, cv, previous);
			double vt = ft - aux1T;
			delta.setElement(0, vt);
			// Compression
			IVector derC = new IVector(derivatives.getNumCol());
			derivatives.getRow(1, derC);
			IVector auxC = a.mul(r);
			double aux1C = derC.dot(auxC);
			double fc = this.getCompressionLoadingFunction(am, mat, cv, previous);
			double vc = fc - aux1C;
			delta.setElement(0, vc);
		}
		return delta;
	}
	
	protected IMatrix getConsistentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.reduceToMatrix(am.getComplianceTensor(mat.getPs()));
		IMatrix generalizedInelasticModulus = this.getGeneralizedInelasticModulus(am, mat, cv, previous).inverse();

		int size = compliance.getNumCol() + generalizedInelasticModulus.getNumCol();
		IMatrix consMod = new IMatrix(size, size);
		consMod.setZero();

		int i = 0;
		int j = 0;
		for (i = 0; i < compliance.getNumCol(); i++) {
			for (j = 0; j < compliance.getNumCol(); j++) {
				consMod.setElement(i, j, compliance.getElement(i, j));
			}
		}

		for (int n = 0; n < generalizedInelasticModulus.getNumCol(); n++) {
			for (int m = 0; m < generalizedInelasticModulus.getNumCol(); m++) {
				consMod.setElement(compliance.getNumRow() + n, compliance.getNumCol() + m, generalizedInelasticModulus.getElement(n, m));
			}
		}

		return consMod;
	}
	
	//**************************************************************************************************************************************
	//
	//
	// Tension Loading Function and derivatives
	//
	//
	//***************************************************************************************************************************************
	
	protected double getTensionLoadingFunctionStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

		Tensor strain = (Tensor) cv.get(MLFICMBiDissipativeDamageModelFilter.STRESS_TENSOR);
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

		double je = (e.ijDOTij(e)).scale(0.5).getElement(0, 0);
//		double j1e = 0.0;
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				j1e += 0.5 * e.getValue(i, j) * e.getValue(i, j);
//			}
//		}

		double ft = je - at*tre*tre + bt * rt * tre - kt * rt * rt * (1.0 - alpha * wc);

		return ft;
	}
	
	protected double getTensionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

		double je = (e.ijDOTij(e)).scale(0.5).getElement(0, 0);
//		double j1e = 0.0;
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				j1e += 0.5 * e.getValue(i, j) * e.getValue(i, j);
//			}
//		}

		double ft = 4.0 * m * m * je - 9.0 * at * (kp * trp + kn * trn) * (kp * trp + kn * trn) 
		+ 3.0 * bt * rt * (kp * trp + kn * trn) - kt * rt * rt * (1.0 - alpha * wc);

		return ft;
	}

	protected double getDftDt(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

		Tensor identity3 = new Tensor(4);
		for(int i=1;i<=3;i++){
			for(int j=1;j<=3;j++){
				for(int k=1;k<=3;k++){
					for(int l=1;l<=3;l++){
						double value = 0.5*(delta.getValue(i, k)*delta.getValue(j, l)+delta.getValue(i, l)*delta.getValue(j, k)) - (1.0/3.0)*delta.getValue(i, j)*delta.getValue(k, l);
						identity3.setValue(i, j, k, l, value);
					}
				}
			}
		}
		
		Tensor r = new Tensor(2);
		r = identity3.klDOTklij(e);

		Tensor dftdDe = new Tensor(2);
		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				double value = 4.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * (1.0 - wc) * r.getValue(i, j) 
				+ 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (kp * hp + kn * hn) * delta.getValue(i, j);
				dftdDe.setValue(i, j, value);
			}
		}
		
		return dftdDe;
	}

	protected double getD2ftDt2(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		
	protected Tensor getD2ftDe2(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

		Tensor d2ftde2 = new Tensor(4);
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
	
	protected Tensor getD2ftDeDt(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		
	//**************************************************************************************************************************************
	//
	//
	// Tension Loading Function and derivatives
	//
	//
	//***************************************************************************************************************************************
	protected double getCompressionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

		Tensor identity3 = new Tensor(4);
		for(int i=1;i<=3;i++){
			for(int j=1;j<=3;j++){
				for(int k=1;k<=3;k++){
					for(int l=1;l<=3;l++){
						double value = 0.5*(delta.getValue(i, k)*delta.getValue(j, l)+delta.getValue(i, l)*delta.getValue(j, k)) - (1.0/3.0)*delta.getValue(i, j)*delta.getValue(k, l);
						identity3.setValue(i, j, k, l, value);
					}
				}
			}
		}
		
		Tensor r = new Tensor(2);
		r = identity3.klDOTklij(e);

		Tensor dfcdDe = new Tensor(2);
		for (int i = 1; i < 3; i++) {
			for (int j = 1; j < 3; j++) {
				double value = 4.0 * m0 * m0 * (1.0 - wt) * (1.0 - wt) * (1.0 - wc) * (1.0 - wc) * r.getValue(i, j)
				+ 3.0 * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (kp * hp + kn * hn) * delta.getValue(i, j);
				dfcdDe.setValue(i, j, value);
			}
		}
		
		return dfcdDe;
	}

	protected double getD2fcDt2(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

	protected double getD2fcDc2(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
	
	protected double getD2fcDtDc(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
	
	protected Tensor getD2fcDe2(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

		Tensor d2fcde2 = new Tensor(4);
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
		
	protected Tensor getD2fcDeDt(Material mat, HashMap<Object, Object> cv) {
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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
		IVector q = (IVector) cv.get(MLFICMBiDissipativeDamageModelFilter.DUAL_INTERNAL_VARIABLES);
		double wt = q.getElement(0);
		double wc = q.getElement(1);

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

}
