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
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.NonLocalApproach;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionFunction.DistributionFunction;

/**
 * This class represents a seared constitutive model.
 * @author Samuel Silva Penna
 * @since 26/05/2010
 */
public class SLFOCMSODamageDeBorstFilter extends OrthotropicConstitutiveModelFilter implements NonLocalApproach, Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVECTORS = "STRAIN_EIGENVECTORS";

	/** The strain local strains. */
	public static final String LOCAL_STRAINS = "LOCAL_STRAINS";

	/** The strain eigenvalues matrix. */
	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String IS_DAMAGE = "IS_DAMAGE";

	public static final String IS_LOADING = "IS_LOADING";

	/** Constructs this Constitutive Model. */
	public SLFOCMSODamageDeBorstFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IMatrix material = ((ExponentialDamage) mat).getPs();
		double w = (Double) cv.get(SLFOCMSODamageDeBorstFilter.SDAMAGE);
		double e0 = material.getElement(0, 0);
		double v = material.getElement(0, 1);
		double e1 = (1.0 - w) * material.getElement(0, 0);
		double vxy = material.getElement(0, 1);
		double vyx = material.getElement(1, 0);
		double e2 = material.getElement(1, 1);
		double k = 1.0 / (1.0 - (1.0 - w) * vxy * vyx);
		double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double bth = mat.getMaterialValues(ExponentialDamage.BTH);
		double g = e0 / (2.0 * (1.0 + v));
		if (gxy < bth * g) {
			gxy = g * bth;
		}

		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, k * e1);
		secantTensor.setElement(1, 1, k * vxy * e1);
		secantTensor.setElement(3, 3, k * vyx * e1);
		secantTensor.setElement(4, 4, k * e2);
		secantTensor.setElement(0, 4, gxy);

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		IMatrix material = ((ExponentialDamage) mat).getPs();
		double w = (Double) cv.get(SLFOCMSODamageDeBorstFilter.SDAMAGE);
		double e0 = mat.getMaterialValues(ExponentialDamage.E0);
		double v = mat.getMaterialValues(ExponentialDamage.POISSON);
		double e1 = (1.0 - w) * material.getElement(0, 0);
		double e2 = material.getElement(1, 1);
		double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		double bth = mat.getMaterialValues(ExponentialDamage.BTH);
		double g = e0 / (2.0 * (1.0 + v));
		if (gxy < bth * g) {
			gxy = g * bth;
		}

		Tensor strains = new Tensor((Tensor) cv.get(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS));
		double enn = strains.getElement(0, 0);
		double ess = strains.getElement(1, 1);
		double ens = strains.getElement(0, 1) * 2.0;
		// Tensor dCS = getSecantTensor(am, mat, cv);
		// Tensor res = dCS.ijklDOTkl((Tensor)
		// cv.get(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS));
		// double d33 = 0.0;
		// if ((enn - ess) != 0.0) {
		// d33 = (-1.0) * (res.getElement(0,0) - res.getElement(1,1)) / (2.0 * (enn - ess));
		// }

		Tensor sD = new Tensor(4);
		double dkde = 1.0;
		if (((Boolean) cv.get(SLFOCMSODamageDeBorstFilter.IS_LOADING)).booleanValue()) {
			dkde = 0.0;
		}
		double d11 = dkde * e0 * (enn + v * ess) / Math.pow((1.0 - (1.0 - w) * v * v), 2);
		double d31 = dkde * gxy * ens;
		sD.setElement(0, 0, d11);
		sD.setElement(3, 3, v * d11);
		sD.setElement(0, 3, v * d31);
		// sD.setElement(4, 4, v * v * d11);
		// sD.setElement(0, 4, v * d33);
		sD.scale(-1.0);

		Tensor m = new Tensor(sD.ijklDOTkl(strains));

		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = new Tensor(2);
		n.setElement(0, 0, 1.0);
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(0);
		double dwdk = ((Double) cv.get(SLFOCMSODamageDeBorstFilter.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor strain
	 * @return eqv strain
	 */
	private double getEquivalentStrain(Tensor strainTensor) {
		// Getting the maximum positive eigenvalue
		double evCur = strainTensor.getElement(0, 0);
		for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
			double aux = strainTensor.getElement(i, i);
			if (evCur <= aux && aux > 0.0) {
				evCur = aux;
			}
		}
		return evCur;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		if (cv.containsKey(Degeneration.NON_LOCAL_VARIABLE)) {
			this.nonLocalModel(el, am, mat, cv, previous);
		} else {
			this.localModel(el, am, mat, cv, previous);
		}
	}

	// private void nonLocalModel(IVector el, AnalysisModel am, Material mat, HashMap<Object,
	// Object> cv, HashMap<Object, Object> previous) {
	// IVector e = computeNonLocalVariables(el, am, mat, cv, previous);
	// // el.set(e);
	// //
	// // IMatrix aux = am.getActiveInternalVariablesTensor(e);
	// // aux.trim(2, 2);
	// // IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
	// // IMatrix eigenvalues = ievd.getD();
	// //
	// // Tensor strainEigenvalues = new Tensor(2);
	// // strainEigenvalues.setTensor(eigenvalues);
	// // cv.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);
	// // cv.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, strainEigenvalues);
	// // IMatrix ev = new IMatrix(ievd.getV());
	// // ev.transpose();
	// //
	// // IMatrix transMatrix = am.getStrainTransformationMatrix(ev);
	// // cv.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, transMatrix);
	//
	//
	// double eqvStrain = (Double)cv.get(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN);
	// // eqvStrain = this.getEquivalentStrain(strainEigenvalues);
	// cv.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, eqvStrain);
	//
	// // Computing the crack limit
	// double et = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
	//
	// // Checking if starts cracking
	// if (Math.abs(et) - Math.abs(eqvStrain) < SLFOCMSODamageDeBorstFilter.ZERO && eqvStrain > 0.0)
	// {
	// cv.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, new Boolean(true));
	// previous.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX,
	// cv.get(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX));
	// }
	//
	// // Computing the history variable.
	// double preMaxStrain = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);
	// if (preMaxStrain <= eqvStrain) {
	// cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, eqvStrain);
	// } else {
	// cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, preMaxStrain);
	// }
	// this.unLoadLaw(el, am, mat, cv, previous);
	// }

	/**
	 * @param e vector
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr.
	 */
	private void localModel(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainEigenvalues = new Tensor(2);
		double eqvStrain = 0.0;
		// if (!((Boolean) previous.get(SLFOCMFixedEPTScalarDamageFilter.IS_DAMAGE)).booleanValue())
		// {

		IMatrix aux = am.getActiveInternalVariablesTensor(e);
		aux.trim(2, 2);
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
		IMatrix values = ievd.getD();

		strainEigenvalues = new Tensor(2);
		strainEigenvalues.setTensor(values);
		cv.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, strainEigenvalues);
		IMatrix ev = new IMatrix(ievd.getV());
		ev.transpose();
		IMatrix transMatrix = am.getStrainTransformationMatrix(ev);

		// IMatrix aux = am.getActiveInternalVariablesTensor(e);
		// aux.trim(2, 2);
		// IMatrix values1 = this.getPrincipalValues(e);
		// Tensor strainEigenvalues1 = new Tensor(2);
		// strainEigenvalues1.setTensor(values1);
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.LOCAL_STRAINS, strainEigenvalues);
		// IMatrix transMatrix1 = getStrainTransformationMatrix(getPrincipalDirection(e));
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX, transMatrix);

		eqvStrain = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, eqvStrain);

		// Computing the crack limit
		double et = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

		// Checking if starts cracking
		if (Math.abs(et) - Math.abs(eqvStrain) < SLFOCMSODamageDeBorstFilter.ZERO && eqvStrain > 0.0) {
			cv.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, new Boolean(true));
			previous.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, transMatrix);
		}

		// } else {
		// cv.put(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX,
		// previous.get(SLFOCMFixedEPTScalarDamageFilter.TRANSFORMATION_MATRIX));
		//
		// IMatrix aux = am.getActiveInternalVariablesTensor(e);
		// aux.trim(2, 2);
		// cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, strainEigenvalues);
		//
		// IMatrix localStrain = am.getActiveInternalVariablesTensor(((IMatrix)
		// cv.get(SmearedCrackingConstitutiveModel.TRANSFORMATION_MATRIX)).mul(e));
		// strainEigenvalues = new Tensor(2);
		// strainEigenvalues.setTensor(localStrain);
		// cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, strainEigenvalues);
		// cv.put(ScalarDamageConstitutiveModel.LOCAL_STRAINS, strainEigenvalues);
		//
		// eqvStrain = this.getEquivalentStrain(strainEigenvalues);
		// cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);
		//
		// }

		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);
		if (preMaxStrain <= eqvStrain) {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, eqvStrain);
		} else {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, preMaxStrain);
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
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double curEQVStrain = (Double) cv.get(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN);
		double evCur = curEQVStrain;
		double curSDAMAGE = 0.0;
		double curTDamage = 0.0;
		double prevSDAMAGE = (Double) previous.get(SLFOCMSODamageDeBorstFilter.SDAMAGE);

		double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
		double kcur = (Double) cv.get(SLFOCMSODamageDeBorstFilter.KAPPA);
		double kprev = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);

		double f = evCur - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFOCMSODamageDeBorstFilter.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			cv.put(SLFOCMSODamageDeBorstFilter.IS_LOADING, new Boolean(true));
			curSDAMAGE = 0.0;
			curTDamage = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			cv.put(SLFOCMSODamageDeBorstFilter.IS_LOADING, new Boolean(true));
			curSDAMAGE = ((ExponentialDamage) mat).getDamageS(curEQVStrain);
			curTDamage = ((ExponentialDamage) mat).getDamageT(curEQVStrain);
		} else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
			// Unloading
			cv.put(SLFOCMSODamageDeBorstFilter.IS_LOADING, new Boolean(false));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
			// Reloading
			cv.put(SLFOCMSODamageDeBorstFilter.IS_LOADING, new Boolean(true));
			curSDAMAGE = prevSDAMAGE;
			curTDamage = 0.0;
		} else {
			// System.out.println("Tilt");
		}

		cv.put(SLFOCMSODamageDeBorstFilter.LOADING_FUNCTION, f);
		cv.put(SLFOCMSODamageDeBorstFilter.SDAMAGE, curSDAMAGE);
		cv.put(SLFOCMSODamageDeBorstFilter.TDAMAGE, curTDamage);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		int nIV = am.getNumberOfInternalVariables();

		cv.put(SLFOCMSODamageDeBorstFilter.IS_LOADING, new Boolean(true));

		Tensor sEVp = new Tensor(2);
		previous.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, sEVp);
		previous.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, sEVp);
		previous.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, new Double(0.0));
		IMatrix itmp = new IMatrix(nIV, nIV);
		itmp.setIdentity();
		previous.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, itmp);
		previous.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, new Boolean(false));
		previous.put(SLFOCMSODamageDeBorstFilter.SDAMAGE, new Double(0.0));
		previous.put(SLFOCMSODamageDeBorstFilter.TDAMAGE, new Double(0.0));

		double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

		previous.put(SLFOCMSODamageDeBorstFilter.LOADING_FUNCTION, new Double(0.0));
		previous.put(SLFOCMSODamageDeBorstFilter.KAPPA, k0);

		Tensor sEVc = new Tensor(2);
		cv.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, sEVc);
		cv.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, sEVc);
		cv.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, new Double(0.0));
		IMatrix itmc = new IMatrix(nIV, nIV);
		itmc.setIdentity();
		cv.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, itmc);
		cv.put(SLFOCMSODamageDeBorstFilter.SDAMAGE, new Double(0.0));
		cv.put(SLFOCMSODamageDeBorstFilter.TDAMAGE, new Double(0.0));
		cv.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, new Boolean(false));

		cv.put(SLFOCMSODamageDeBorstFilter.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, cv.get(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES));
		previous.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, cv.get(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS));
		previous.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, cv.get(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN));
		previous.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, cv.get(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX));
		previous.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, cv.get(SLFOCMSODamageDeBorstFilter.IS_DAMAGE));
		previous.put(SLFOCMSODamageDeBorstFilter.SDAMAGE, cv.get(SLFOCMSODamageDeBorstFilter.SDAMAGE));
		previous.put(SLFOCMSODamageDeBorstFilter.TDAMAGE, cv.get(SLFOCMSODamageDeBorstFilter.TDAMAGE));
		previous.put(SLFOCMSODamageDeBorstFilter.LOADING_FUNCTION, cv.get(SLFOCMSODamageDeBorstFilter.LOADING_FUNCTION));
		previous.put(SLFOCMSODamageDeBorstFilter.KAPPA, cv.get(SLFOCMSODamageDeBorstFilter.KAPPA));

	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.NonLocalApproach#updateNonLocalVariables()
	 */
	public void updateNonLocalVariables() {

	}

	/**
	 * @param e vector
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 */
	private void nonLocalModel(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainEigenvalues = new Tensor(2);
		double eqvStrain = 0.0;

		IMatrix aux = am.getActiveInternalVariablesTensor(e);
		aux.trim(2, 2);
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
		IMatrix values = ievd.getD();

		strainEigenvalues = new Tensor(2);
		strainEigenvalues.setTensor(values);
		cv.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, strainEigenvalues);
		IMatrix ev = new IMatrix(ievd.getV());
		ev.transpose();
		IMatrix transMatrix = am.getStrainTransformationMatrix(ev);

		eqvStrain = this.computeNonLocalVariables(e, am, mat, cv, previous).getElement(0);
		// eqvStrain = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, eqvStrain);

		// Computing the crack limit
		double et = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

		// Checking if starts cracking
		if (Math.abs(et) - Math.abs(eqvStrain) < SLFOCMSODamageDeBorstFilter.ZERO && eqvStrain > 0.0) {
			cv.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, new Boolean(true));
			previous.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, transMatrix);
		}

		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);
		if (preMaxStrain <= eqvStrain) {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, eqvStrain);
		} else {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, preMaxStrain);
		}
		this.unLoadLaw(e, am, mat, cv, previous);
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.NonLocalApproach#computeNonLocalVariables(br.ufmg.dees.insane.util.linearAlgebra.IVector, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param e vector
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	@SuppressWarnings("unchecked")
	public IVector computeNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
		ArrayList<Object> eqvs = new ArrayList<Object>();
		ArrayList<Object> weights = new ArrayList<Object>();
		ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
		for (int i = 0; i < degenerations.size(); i++) {
			Degeneration dg = degenerations.get(i);
			points.add(i, dg.getRepresentation().getCartesianCoords());

			IVector enl = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.NON_LOCAL_VARIABLE);
			IMatrix aux = am.getActiveInternalVariablesTensor(enl);
			aux.trim(2, 2);
			IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
			Tensor eigenvalues = new Tensor(2);
			eigenvalues.setTensor(ievd.getD());

			double eqvStrain = this.getEquivalentStrain(eigenvalues);
			double[] vec = new double[1];
			vec[0] = eqvStrain;
			IVector res = new IVector(vec);

			IVector nlv = new IVector(res);
			eqvs.add(i, nlv);

			double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
			double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
			weights.add(i, w * j);
		}
		SpatialAverage nlocal = new SpatialAverage();
		nlocal.setPoints(points);
		nlocal.setValues(eqvs);
		nlocal.setWeight(weights);
		nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
		nlocal.setDistributionFunction((DistributionFunction) cv.get(Degeneration.ALPHA));
		IVector enl = nlocal.getSpatialAverageVector();
		cv.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, enl.getElement(0));

		return enl;
	}

	/**
	 * @param el vector
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 */
	public void nonLocalModel1(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector e = computeNonLocalVariables(el, am, mat, cv, previous);
		// el.set(e);

		IMatrix aux = am.getActiveInternalVariablesTensor(e);
		aux.trim(2, 2);
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
		IMatrix eigenvalues = ievd.getD();

		Tensor strainEigenvalues = new Tensor(2);
		strainEigenvalues.setTensor(eigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.LOCAL_STRAINS, strainEigenvalues);
		IMatrix ev = new IMatrix(ievd.getV());
		ev.transpose();

		IMatrix transMatrix = am.getStrainTransformationMatrix(ev);
		cv.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, transMatrix);

		double eqvStrain = 0.0;
		eqvStrain = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFOCMSODamageDeBorstFilter.EQUIVALENT_STRAIN, eqvStrain);

		// Computing the crack limit
		double et = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

		// Checking if starts cracking
		if (Math.abs(et) - Math.abs(eqvStrain) < SLFOCMSODamageDeBorstFilter.ZERO && eqvStrain > 0.0) {
			cv.put(SLFOCMSODamageDeBorstFilter.IS_DAMAGE, new Boolean(true));
			previous.put(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX, cv.get(SLFOCMSODamageDeBorstFilter.TRANSFORMATION_MATRIX));
		}

		// Computing the history variable.
		double preMaxStrain = (Double) previous.get(SLFOCMSODamageDeBorstFilter.KAPPA);
		if (preMaxStrain <= eqvStrain) {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, eqvStrain);
		} else {
			cv.put(SLFOCMSODamageDeBorstFilter.KAPPA, preMaxStrain);
		}
		this.unLoadLaw(el, am, mat, cv, previous);
	}

	/**
	 * @param e vector
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	@SuppressWarnings("unchecked")
	public IVector computeNonLocalVariables1(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
		ArrayList<Object> values = new ArrayList<Object>();
		ArrayList<Object> weights = new ArrayList<Object>();
		ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
		for (int i = 0; i < degenerations.size(); i++) {
			Degeneration dg = degenerations.get(i);
			points.add(i, dg.getRepresentation().getCartesianCoords());
			IVector nlv = new IVector((IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.NON_LOCAL_VARIABLE));
			values.add(i, nlv);
			double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
			double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
			weights.add(i, w * j);
		}
		SpatialAverage nlocal = new SpatialAverage();
		nlocal.setPoints(points);
		nlocal.setValues(values);
		nlocal.setWeight(weights);
		nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
		DistributionFunction alpha = (DistributionFunction) cv.get(Degeneration.ALPHA);
		nlocal.setDistributionFunction(alpha);
		IVector enl = nlocal.getSpatialAverageVector();
		return enl;
	}

}
