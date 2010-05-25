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
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMSIDamage extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
	
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";


	/** Constructs this Constitutive Model. */
	public SLFICMSIDamage() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
		Tensor strainEigenvalues = new Tensor(((Tensor) cv.get(SLFICMSIDamage.STRAIN_EIGENVALUES)));
		
		for(int i = 0;i<strainEigenvalues.getTensor().getNumCol();i++){
			if(strainEigenvalues.getTensor().getElement(i,i)<0){
				strainEigenvalues.getTensor().setElement(i, i,0);
			}
		}
		
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainEigenvalues));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainEingenvalues = new Tensor((Tensor) cv.get(SLFICMSIDamage.STRAIN_EIGENVALUES));
		double eqvs = (Double) cv.get(SLFICMSIDamage.EQUIVALENT_STRAIN);
		Tensor n;
		if (eqvs > 0) {
			n = new Tensor(strainEingenvalues.scale(1.0 / eqvs));
		}else{
			 n = new Tensor(2);
		}
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFICMSIDamage.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}
	
	/**
	 * @param strainTensor
	 * @return
	 */
	private double getEquivalentStrain(Tensor strainTensor) {
		double es = 0.0;
		for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
			double aux = strainTensor.getTensor().getElement(i,i);
			if (aux > 0) {
				aux = Math.pow(strainTensor.getTensor().getElement(i,i), 2);
			} else {
				aux = 0.0;
			}
			es += aux;
		}
		es = Math.sqrt(es);
		return es;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(SLFICMSIDamage.STRAIN_TENSOR, strainTensor);
		
		Tensor strainEigenvalues = new Tensor(2);
		IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
		IMatrix values = r3.getD();
		strainEigenvalues.setTensor(values);
		cv.put(SLFICMSIDamage.STRAIN_EIGENVALUES, strainEigenvalues);
		
		double eqvs = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFICMSIDamage.EQUIVALENT_STRAIN, eqvs);

		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFICMSIDamage.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICMSIDamage.KAPPA, eqvs);
		} else {
			cv.put(SLFICMSIDamage.KAPPA, preMaxStrain);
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
		double curEQVStrain = (Double) cv.get(SLFICMSIDamage.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double)cv.get(SLFICMSIDamage.SDAMAGE);
		double curTDAMAGE = (Double)cv.get(SLFICMSIDamage.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICMSIDamage.SDAMAGE);

		double k0 = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);
		double kcur = (Double) cv.get(SLFICMSIDamage.KAPPA);
		double kprev = (Double) previous.get(SLFICMSIDamage.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMSIDamage.LOADING_FUNCTION));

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

		cv.put(SLFICMSIDamage.LOADING_FUNCTION, f);
		cv.put(SLFICMSIDamage.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMSIDamage.TDAMAGE, curTDAMAGE);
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
		previous.put(SLFICMSIDamage.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMSIDamage.SDAMAGE, new Double(0.0));
		previous.put(SLFICMSIDamage.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMSIDamage.STRAIN_TENSOR, strp);
		Tensor evP = new Tensor(2);
		previous.put(SLFICMSIDamage.STRAIN_EIGENVALUES, evP);

		previous.put(SLFICMSIDamage.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((DamageMaterial) mat).getMaterialValues(DamageMaterial.KAPPA_0);
		previous.put(SLFICMSIDamage.KAPPA, k0);

		cv.put(SLFICMSIDamage.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMSIDamage.SDAMAGE, new Double(0.0));
		cv.put(SLFICMSIDamage.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMSIDamage.STRAIN_TENSOR, strcv);
		Tensor evC = new Tensor(2);
		cv.put(SLFICMSIDamage.STRAIN_EIGENVALUES, evC);

		cv.put(SLFICMSIDamage.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMSIDamage.KAPPA, k0);
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMSIDamage.EQUIVALENT_STRAIN, cv.get(SLFICMSIDamage.EQUIVALENT_STRAIN));
		previous.put(SLFICMSIDamage.SDAMAGE, cv.get(SLFICMSIDamage.SDAMAGE));
		previous.put(SLFICMSIDamage.TDAMAGE, cv.get(SLFICMSIDamage.TDAMAGE));
		previous.put(SLFICMSIDamage.STRAIN_TENSOR, cv.get(SLFICMSIDamage.STRAIN_TENSOR));
		previous.put(SLFICMSIDamage.STRAIN_EIGENVALUES, cv.get(SLFICMSIDamage.STRAIN_EIGENVALUES));
		previous.put(SLFICMSIDamage.LOADING_FUNCTION, cv.get(SLFICMSIDamage.LOADING_FUNCTION));
		previous.put(SLFICMSIDamage.KAPPA, cv.get(SLFICMSIDamage.KAPPA));
	}

}
