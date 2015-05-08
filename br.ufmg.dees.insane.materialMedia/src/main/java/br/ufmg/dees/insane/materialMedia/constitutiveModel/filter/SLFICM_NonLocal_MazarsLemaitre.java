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
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a non local isotropic Mazars/Lemaitre constitutive model. 
 * @author Samuel Silva Penna
 * @since 23/04/2015
 */
public class SLFICM_NonLocal_MazarsLemaitre extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	/** Constructs this Constitutive Model. */
	public SLFICM_NonLocal_MazarsLemaitre() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
		Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR)));
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainTensor = new Tensor((Tensor) cv.get(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR));
		double eqvs = (Double) cv.get(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN);
		Tensor n;
		if (eqvs > 0) {
			n = new Tensor(strainTensor.scale(1.0 / eqvs));
		} else {
			n = new Tensor(2);
		}
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor strain
	 * @return eqv strain
	 */
	private double getEquivalentStrain(Tensor strainTensor) {
		Tensor eqvs = new Tensor(strainTensor.ijDOTij(strainTensor));
		double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
		return value;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

		double eqvs = this.getEquivalentStrain(strainTensor);
		cv.put(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR, strainTensor);
		cv.put(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN, eqvs);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICM_NonLocal_MazarsLemaitre.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICM_NonLocal_MazarsLemaitre.KAPPA, eqvs);
		} else {
			cv.put(SLFICM_NonLocal_MazarsLemaitre.KAPPA, preMaxStrain);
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
		double curEQVStrain = (Double) cv.get(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE);

		double k0 = ((MazarsLemaitreMaterial) mat).getDamageLaw().getKappa0();
		double kcur = (Double) cv.get(SLFICM_NonLocal_MazarsLemaitre.KAPPA);
		double kprev = (Double) previous.get(SLFICM_NonLocal_MazarsLemaitre.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICM_NonLocal_MazarsLemaitre.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			curSDAMAGE = 0.0;
			curTDAMAGE = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			curSDAMAGE = ((MazarsLemaitreMaterial) mat).getDamage(curEQVStrain);
			curTDAMAGE = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = 0.0;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = 0.0;
		} else {
			// System.out.println("Tilt");
		}

		cv.put(SLFICM_NonLocal_MazarsLemaitre.LOADING_FUNCTION, f);
		cv.put(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE, curSDAMAGE);
		cv.put(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE, curTDAMAGE);
		
		double[] dv = new double[1];
		dv[0] = curSDAMAGE;
		IVector dam = new IVector(dv);
		cv.put(Degeneration.DAMAGE_VALUES, dam);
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
		previous.put(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE, new Double(0.0));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR, strp);

		previous.put(SLFICM_NonLocal_MazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((MazarsLemaitreMaterial) mat).getDamageLaw().getKappa0();
		previous.put(SLFICM_NonLocal_MazarsLemaitre.KAPPA, k0);

		cv.put(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE, new Double(0.0));
		cv.put(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR, strcv);

		cv.put(SLFICM_NonLocal_MazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICM_NonLocal_MazarsLemaitre.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
		cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN, cv.get(SLFICM_NonLocal_MazarsLemaitre.EQUIVALENT_STRAIN));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE, cv.get(SLFICM_NonLocal_MazarsLemaitre.SDAMAGE));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE, cv.get(SLFICM_NonLocal_MazarsLemaitre.TDAMAGE));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR, cv.get(SLFICM_NonLocal_MazarsLemaitre.STRAIN_TENSOR));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.LOADING_FUNCTION, cv.get(SLFICM_NonLocal_MazarsLemaitre.LOADING_FUNCTION));
		previous.put(SLFICM_NonLocal_MazarsLemaitre.KAPPA, cv.get(SLFICM_NonLocal_MazarsLemaitre.KAPPA));
	}

}
