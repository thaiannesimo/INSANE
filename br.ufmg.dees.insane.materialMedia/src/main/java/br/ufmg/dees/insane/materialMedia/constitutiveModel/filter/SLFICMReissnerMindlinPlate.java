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
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.materialMedia.material.ExponentialDamage;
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
public class SLFICMReissnerMindlinPlate extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** Constructs this Constitutive Model. */
	public SLFICMReissnerMindlinPlate() {

	}

	/**
	 * @param cpm The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		IMatrix e = mat.getPs();
		double e1 = e.getElement(0, 0);
		double e2 = e.getElement(1, 1);
		double v = e.getElement(0, 1);
		double g12 = e.getElement(3, 3);
		double g13 = e.getElement(4, 4);
		double g23 = e.getElement(5, 5);
		double k = (1.0 / (1.0 - (v * v)));

		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, (k * e1));
		secantTensor.setElement(1, 1, (k * v * e1));
		secantTensor.setElement(3, 3, (k * v * e1));
		secantTensor.setElement(4, 4, (k * e2));
		secantTensor.setElement(0, 4, (k * (1.0 - (v * v)) * g12));
		secantTensor.setElement(0, 8, (5 * g13 / 6));
		secantTensor.setElement(4, 8, (5 * g23 / 6));
		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
		double damage = (Double) cv.get(SLFICMReissnerMindlinPlate.SDAMAGE);
		Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(this.getElasticTensor(new KirchhoffPlatePoint(), mat, cv));
		Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES)));
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES));
		for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
			if (strainEigenvalues.getTensor().getElement(i, i) < 0) {
				strainEigenvalues.getTensor().setElement(i, i, 0);
			}
		}

		double eqvs = (Double) cv.get(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN);
		Tensor n;
		if (eqvs > 0) {
			n = new Tensor(strainEigenvalues.scale(1.0 / eqvs));
		} else {
			n = new Tensor(2);
		}
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFICMReissnerMindlinPlate.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor strain
	 * @return eqv strain.
	 */
	private double getEquivalentStrain(Tensor strainTensor) {
		double es = 0.0;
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

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(e));
		cv.put(SLFICMReissnerMindlinPlate.STRAIN_TENSOR, strainTensor);

		Tensor strainEigenvalues = new Tensor(2);
		IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(strainTensor.getTensor());
		IMatrix values = r3.getD();
		strainEigenvalues.setTensor(values);
		cv.put(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES, strainEigenvalues);

		double eqvs = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFICMReissnerMindlinPlate.EQUIVALENT_STRAIN, eqvs);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICMReissnerMindlinPlate.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICMReissnerMindlinPlate.KAPPA, eqvs);
		} else {
			cv.put(SLFICMReissnerMindlinPlate.KAPPA, preMaxStrain);
		}
		this.unLoadLaw(e, null, mat, cv, previous);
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
		double curEQVStrain = (Double) cv.get(SLFICMReissnerMindlinPlate.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFICMReissnerMindlinPlate.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFICMReissnerMindlinPlate.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICMReissnerMindlinPlate.SDAMAGE);

		double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
		double kcur = (Double) cv.get(SLFICMReissnerMindlinPlate.KAPPA);
		double kprev = (Double) previous.get(SLFICMReissnerMindlinPlate.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMReissnerMindlinPlate.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			curSDAMAGE = 0.0;
			curTDAMAGE = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			curSDAMAGE = ((ExponentialDamage) mat).getDamageS(curEQVStrain);
			curTDAMAGE = ((ExponentialDamage) mat).getDamageT(curEQVStrain);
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

		cv.put(SLFICMReissnerMindlinPlate.LOADING_FUNCTION, f);
		cv.put(SLFICMReissnerMindlinPlate.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMReissnerMindlinPlate.TDAMAGE, curTDAMAGE);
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
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
		previous.put(SLFICMReissnerMindlinPlate.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMReissnerMindlinPlate.SDAMAGE, new Double(0.0));
		previous.put(SLFICMReissnerMindlinPlate.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMReissnerMindlinPlate.STRAIN_TENSOR, strp);
		previous.put(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES, strp);

		previous.put(SLFICMReissnerMindlinPlate.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
		previous.put(SLFICMReissnerMindlinPlate.KAPPA, k0);

		cv.put(SLFICMReissnerMindlinPlate.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMReissnerMindlinPlate.SDAMAGE, new Double(0.0));
		cv.put(SLFICMReissnerMindlinPlate.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMReissnerMindlinPlate.STRAIN_TENSOR, strcv);
		cv.put(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES, strp);

		cv.put(SLFICMReissnerMindlinPlate.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMReissnerMindlinPlate.KAPPA, k0);
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMReissnerMindlinPlate.EQUIVALENT_STRAIN, cv.get(SLFICMReissnerMindlinPlate.EQUIVALENT_STRAIN));
		previous.put(SLFICMReissnerMindlinPlate.SDAMAGE, cv.get(SLFICMReissnerMindlinPlate.SDAMAGE));
		previous.put(SLFICMReissnerMindlinPlate.TDAMAGE, cv.get(SLFICMReissnerMindlinPlate.TDAMAGE));
		previous.put(SLFICMReissnerMindlinPlate.STRAIN_TENSOR, cv.get(SLFICMReissnerMindlinPlate.STRAIN_TENSOR));
		previous.put(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES, cv.get(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES));
		previous.put(SLFICMReissnerMindlinPlate.LOADING_FUNCTION, cv.get(SLFICMReissnerMindlinPlate.LOADING_FUNCTION));
		previous.put(SLFICMReissnerMindlinPlate.KAPPA, cv.get(SLFICMReissnerMindlinPlate.KAPPA));
	}

}
