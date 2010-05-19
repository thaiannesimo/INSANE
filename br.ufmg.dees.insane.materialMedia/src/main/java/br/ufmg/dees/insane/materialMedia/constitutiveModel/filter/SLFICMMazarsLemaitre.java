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
import br.ufmg.dees.insane.materialMedia.material.DamageMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMMazarsLemaitre extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String SDAMAGE = "SDAMAGE";

	public static final String TDAMAGE = "TDAMAGE";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	public static final String HARDENING_SOFTENING_TENSOR = "HARDENING_SOFTENING_TENSOR";

	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";

	public static final String KAPPA = "KAPPA";

	/** Constructs this Constitutive Model. */
	public SLFICMMazarsLemaitre() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
		Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMMazarsLemaitre.STRAIN_TENSOR)));

		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainTensor = new Tensor((Tensor) cv.get(SLFICMMazarsLemaitre.STRAIN_TENSOR));
		double eqvs = (Double) cv.get(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN);
		Tensor n;
		if (eqvs > 0) {
			n = new Tensor(strainTensor);
			n.scale(1.0 / eqvs);
		}else{
			 n = new Tensor(2);
		}
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFICMMazarsLemaitre.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor
	 * @return
	 */
	private double getEquivalentStrain(Tensor strainTensor) {
//		Tensor temp = new Tensor(2);
//		for(int i=0;i<temp.getNumRow();i++){
//			for(int j=0;j<temp.getNumCol();j++){
//				double v = strainTensor.getElement(i, j);
//				if(v<0){
//					v = 0;
//				}
//				temp.setElement(i, j, v);
//			}
//		}
//		Tensor eqvs = new Tensor(temp.ijDOTij(temp));
		
		Tensor eqvs = new Tensor(strainTensor.ijDOTij(strainTensor));
		double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
		return value;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

		double eqvs = this.getEquivalentStrain(strainTensor);
		// double damage = ((DamageMaterial)mat).getDamageS(eqvs);
		double hs = ((DamageMaterial) mat).getDamageT(eqvs);
		cv.put(SLFICMMazarsLemaitre.TDAMAGE, hs);
		cv.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, strainTensor);
		cv.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, eqvs);

		Tensor hsTensor = new Tensor(0);
		hsTensor.setTensor(getHardeningSofteningPotential(am, mat, cv).getTensor());
		cv.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, hsTensor);

		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFICMMazarsLemaitre.KAPPA);
		double curEQVS = eqvs;
		if (preMaxStrain <= curEQVS) {
			cv.put(SLFICMMazarsLemaitre.KAPPA, curEQVS);
		} else {
			cv.put(SLFICMMazarsLemaitre.KAPPA, preMaxStrain);
		}

		this.unLoadLaw(e, am, mat, cv, previous);

	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double curEQVStrain = (Double) cv.get(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN);
		double curSDAMAGE = 0.0;
		double curTDAMAGE = 0.0;
		double prevSDAMAGE = (Double) previous.get(SLFICMMazarsLemaitre.SDAMAGE);

		double k0 = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);
		double kcur = (Double) cv.get(SLFICMMazarsLemaitre.KAPPA);
		double kprev = (Double) previous.get(SLFICMMazarsLemaitre.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMMazarsLemaitre.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			curSDAMAGE = 0.0;
			curTDAMAGE = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			curSDAMAGE = ((DamageMaterial) mat).getDamageS(curEQVStrain);
			curTDAMAGE = ((DamageMaterial) mat).getDamageT(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = 0.0;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = 0.0;
		} else {
			System.out.println("Tilt");
		}

		cv.put(SLFICMMazarsLemaitre.LOADING_FUNCTION, f);
		cv.put(SLFICMMazarsLemaitre.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMMazarsLemaitre.TDAMAGE, curTDAMAGE);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 7;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 7;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		previous.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMMazarsLemaitre.SDAMAGE, new Double(0.0));
		previous.put(SLFICMMazarsLemaitre.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, strp);
		Tensor hsp = new Tensor(0);
		previous.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, hsp);

		previous.put(SLFICMMazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);
		previous.put(SLFICMMazarsLemaitre.KAPPA, k0);

		cv.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMMazarsLemaitre.SDAMAGE, new Double(0.0));
		cv.put(SLFICMMazarsLemaitre.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, strcv);
		Tensor hscv = new Tensor(0);
		cv.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, hscv);

		cv.put(SLFICMMazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMMazarsLemaitre.KAPPA, k0);
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN, cv.get(SLFICMMazarsLemaitre.EQUIVALENT_STRAIN));
		previous.put(SLFICMMazarsLemaitre.SDAMAGE, cv.get(SLFICMMazarsLemaitre.SDAMAGE));
		previous.put(SLFICMMazarsLemaitre.TDAMAGE, cv.get(SLFICMMazarsLemaitre.TDAMAGE));
		previous.put(SLFICMMazarsLemaitre.STRAIN_TENSOR, cv.get(SLFICMMazarsLemaitre.STRAIN_TENSOR));
		previous.put(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR, cv.get(SLFICMMazarsLemaitre.HARDENING_SOFTENING_TENSOR));
		previous.put(SLFICMMazarsLemaitre.LOADING_FUNCTION, cv.get(SLFICMMazarsLemaitre.LOADING_FUNCTION));
		previous.put(SLFICMMazarsLemaitre.KAPPA, cv.get(SLFICMMazarsLemaitre.KAPPA));
	}

}
