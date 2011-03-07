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
public class SLFICMKirchhoffPlate extends IsotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** Constructs this Constitutive Model. */
	public SLFICMKirchhoffPlate() {

	}

	/**
	 * @param cpm The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		double e0 = mat.getMaterialValues(ExponentialDamage.E0);
		double v = mat.getMaterialValues(ExponentialDamage.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));

		double coef = 1.0 / (1.0 - ((e0 * e0 * v * v) / (e0 * e0)));

		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, e0);
		secantTensor.setElement(1, 1, v * e0);
		secantTensor.setElement(3, 3, v * e0);
		secantTensor.setElement(4, 4, e0);
		secantTensor.setElement(0, 4, (1 - ((e0 * e0 * v * v) / (e0 * e0))) * g0);
		secantTensor.setElement(1, 3, (1 - ((e0 * e0 * v * v) / (e0 * e0))) * g0);
		secantTensor.setElement(4, 0, (1 - ((e0 * e0 * v * v) / (e0 * e0))) * g0);
		secantTensor.setElement(3, 1, (1 - ((e0 * e0 * v * v) / (e0 * e0))) * g0);
		secantTensor.scale(coef);

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
		double damage = (Double) cv.get(SLFICMKirchhoffPlate.SDAMAGE);
		Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(this.getElasticTensor(new KirchhoffPlatePoint(), mat, cv));
		Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES)));
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES));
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
		double dwdk = ((Double) cv.get(SLFICMKirchhoffPlate.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor strain.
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
		cv.put(SLFICMKirchhoffPlate.STRAIN_TENSOR, strainTensor);

		Tensor strainEigenvalues = new Tensor(2);
		IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(strainTensor.getTensor());
		IMatrix values = r3.getD();
		strainEigenvalues.setTensor(values);
		cv.put(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES, strainEigenvalues);

		double eqvs = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFICMKirchhoffPlate.EQUIVALENT_STRAIN, eqvs);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICMKirchhoffPlate.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICMKirchhoffPlate.KAPPA, eqvs);
		} else {
			cv.put(SLFICMKirchhoffPlate.KAPPA, preMaxStrain);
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
		double curEQVStrain = (Double) cv.get(SLFICMKirchhoffPlate.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFICMKirchhoffPlate.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFICMKirchhoffPlate.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICMKirchhoffPlate.SDAMAGE);

		double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
		double kcur = (Double) cv.get(SLFICMKirchhoffPlate.KAPPA);
		double kprev = (Double) previous.get(SLFICMKirchhoffPlate.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMKirchhoffPlate.LOADING_FUNCTION));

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
			curTDAMAGE = prevSDAMAGE;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			curSDAMAGE = prevSDAMAGE;
			curTDAMAGE = prevSDAMAGE;
		} else {
			// System.out.println("Tilt");
		}

		cv.put(SLFICMKirchhoffPlate.LOADING_FUNCTION, f);
		cv.put(SLFICMKirchhoffPlate.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMKirchhoffPlate.TDAMAGE, curTDAMAGE);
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
		previous.put(SLFICMKirchhoffPlate.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMKirchhoffPlate.SDAMAGE, new Double(0.0));
		previous.put(SLFICMKirchhoffPlate.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMKirchhoffPlate.STRAIN_TENSOR, strp);
		previous.put(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES, strp);

		previous.put(SLFICMKirchhoffPlate.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
		previous.put(SLFICMKirchhoffPlate.KAPPA, k0);

		cv.put(SLFICMKirchhoffPlate.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMKirchhoffPlate.SDAMAGE, new Double(0.0));
		cv.put(SLFICMKirchhoffPlate.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMKirchhoffPlate.STRAIN_TENSOR, strcv);
		cv.put(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES, strp);

		cv.put(SLFICMKirchhoffPlate.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMKirchhoffPlate.KAPPA, k0);
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMKirchhoffPlate.EQUIVALENT_STRAIN, cv.get(SLFICMKirchhoffPlate.EQUIVALENT_STRAIN));
		previous.put(SLFICMKirchhoffPlate.SDAMAGE, cv.get(SLFICMKirchhoffPlate.SDAMAGE));
		previous.put(SLFICMKirchhoffPlate.TDAMAGE, cv.get(SLFICMKirchhoffPlate.TDAMAGE));
		previous.put(SLFICMKirchhoffPlate.STRAIN_TENSOR, cv.get(SLFICMKirchhoffPlate.STRAIN_TENSOR));
		previous.put(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES, cv.get(SLFICMKirchhoffPlate.STRAIN_EIGENVALUES));
		previous.put(SLFICMKirchhoffPlate.LOADING_FUNCTION, cv.get(SLFICMKirchhoffPlate.LOADING_FUNCTION));
		previous.put(SLFICMKirchhoffPlate.KAPPA, cv.get(SLFICMKirchhoffPlate.KAPPA));
	}

}
