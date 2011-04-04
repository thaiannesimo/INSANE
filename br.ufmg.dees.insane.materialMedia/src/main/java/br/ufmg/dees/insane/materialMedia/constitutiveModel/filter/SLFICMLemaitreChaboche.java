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
import br.ufmg.dees.insane.materialMedia.material.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic Simo/Ju constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMLemaitreChaboche extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	/** Constructs this Constitutive Model. */
	public SLFICMLemaitreChaboche() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
		Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMLemaitreChaboche.STRAIN_TENSOR)));
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainTensor = (Tensor) cv.get(SLFICMLemaitreChaboche.STRAIN_TENSOR);
		Tensor elastic = this.getElasticTensor(am, mat, null);
		double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		double eqv = this.getEquivalentStrain(strainTensor, am, mat);
		if (eqv != 0.0) {
			eqv = 0.5 * Math.pow(this.getEquivalentStrain(strainTensor, am, mat), -0.5);
		}

		Tensor id = new Tensor(4);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int p = 1; p <= 3; p++) {
					for (int q = 1; q <= 3; q++) {
						double value = 0.5 * (delta.getValue(i, p) * delta.getValue(j, q) + delta.getValue(i, q) * delta.getValue(j, p));
						id.setValue(i, j, p, q, value);
					}
				}
			}
		}

		Tensor n = new Tensor(2);
		double value = 0.0;
		for (int k = 1; k <= 3; k++) {
			for (int l = 1; l <= 3; l++) {
				for (int i = 1; i <= 3; i++) {
					for (int j = 1; j <= 3; j++) {
						for (int p = 1; p <= 3; p++) {
							for (int q = 1; q <= 3; q++) {
								value += (1. + 0 / e0) * id.getValue(i, j, k, l) * elastic.getValue(i, j, p, q) * id.getValue(p, q, k, l);
							}
						}
					}
				}
				n.setValue(k, l, eqv * value);
			}
		}

		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFICMLemaitreChaboche.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor strain
	 * @param am am
	 * @param mat mat
	 * @return eqv strain
	 */
	private double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
		Tensor elastic = this.getElasticTensor(am, mat, null);
		double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);

		double value = 0.0;
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						value += (1.0 / e0) * strainTensor.getValue(i, j) * elastic.getValue(i, j, k, l) * strainTensor.getValue(k, l);
					}
				}
			}
		}
		value = Math.sqrt(value);

		return value;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(SLFICMLemaitreChaboche.STRAIN_TENSOR, strainTensor);

		double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
		cv.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, eqvs);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICMLemaitreChaboche.KAPPA);
		double curEQVS = eqvs;
		if (preMaxStrain <= curEQVS) {
			cv.put(SLFICMLemaitreChaboche.KAPPA, curEQVS);
		} else {
			cv.put(SLFICMLemaitreChaboche.KAPPA, preMaxStrain);
		}

		this.unLoadLaw(e, am, mat, cv, previous);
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
		double curEQVStrain = (Double) cv.get(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFICMLemaitreChaboche.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFICMLemaitreChaboche.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICMLemaitreChaboche.SDAMAGE);

		double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
		double kcur = (Double) cv.get(SLFICMLemaitreChaboche.KAPPA);
		double kprev = (Double) previous.get(SLFICMLemaitreChaboche.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMLemaitreChaboche.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			curSDAMAGE = ((LemaitreChabocheMaterial) mat).getSecantDamage(curEQVStrain);
			curTDAMAGE = ((LemaitreChabocheMaterial) mat).getTangentDamage(curEQVStrain);
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			curSDAMAGE = ((LemaitreChabocheMaterial) mat).getSecantDamage(curEQVStrain);
			curTDAMAGE = ((LemaitreChabocheMaterial) mat).getTangentDamage(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else {
			curSDAMAGE = ((LemaitreChabocheMaterial) mat).getSecantDamage(curEQVStrain);
			curTDAMAGE = ((LemaitreChabocheMaterial) mat).getTangentDamage(curEQVStrain);
		}

		cv.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, f);
		cv.put(SLFICMLemaitreChaboche.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMLemaitreChaboche.TDAMAGE, curTDAMAGE);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMLemaitreChaboche.SDAMAGE, new Double(0.0));
		previous.put(SLFICMLemaitreChaboche.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMLemaitreChaboche.STRAIN_TENSOR, strp);

		previous.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
		previous.put(SLFICMLemaitreChaboche.KAPPA, k0);

		cv.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMLemaitreChaboche.SDAMAGE, new Double(0.0));
		cv.put(SLFICMLemaitreChaboche.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMLemaitreChaboche.STRAIN_TENSOR, strcv);

		cv.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMLemaitreChaboche.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, cv.get(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN));
		previous.put(SLFICMLemaitreChaboche.SDAMAGE, cv.get(SLFICMLemaitreChaboche.SDAMAGE));
		previous.put(SLFICMLemaitreChaboche.TDAMAGE, cv.get(SLFICMLemaitreChaboche.TDAMAGE));
		previous.put(SLFICMLemaitreChaboche.STRAIN_TENSOR, cv.get(SLFICMLemaitreChaboche.STRAIN_TENSOR));
		previous.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, cv.get(SLFICMLemaitreChaboche.LOADING_FUNCTION));
		previous.put(SLFICMLemaitreChaboche.KAPPA, cv.get(SLFICMLemaitreChaboche.KAPPA));
	}

}
