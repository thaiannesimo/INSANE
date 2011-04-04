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
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.ThermoForceMaterial;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a constitutive model with multiples loading functions.
 * @author Samuel Silva Penna
 * @since 23/01/2011
 */
public class MLFOCMThemodynamicalForceEPTFilter extends MLFConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The stress eigenvalues matrix. */
	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
	
	public static final String THERMODYNAMIC_FORCES = "THERMODYNAMIC_FORCES";

	public static final String W_1 = "W1";

	public static final String W_2 = "W2";

	public static final String DW_1 = "DW1";

	public static final String DW_2 = "DW2";


	public static final String KAPPA_1 = "KAPPA_1";

	public static final String KAPPA_2 = "KAPPA_2";

	/** The loading function 1. */
	public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

	/** The loading function 2. */
	public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";
	
	public static final String IS_DAMAGE = "IS_DAMAGE";

	/** Constructs this Constitutive Model. */
	public MLFOCMThemodynamicalForceEPTFilter() {

	}
	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double w1 = (Double) cv.get(MLFOCMFixedSCPlaneStressFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMFixedSCPlaneStressFilter.W_2);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double e1 = (1.0 - w1) * e0;
		double e2 = (1.0 - w2) * e0;
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
//		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		double bth = 0.0;
		double g0 = e0 / (2.0 * (1.0 + v));
		double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		if (g12 < bth * g0) {
			g12 = bth * g0;
		}
		double coef = 1.0 / (1.0 - ((e1 * e2 * v * v) / (e0 * e0)));

		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, e1);
		secantTensor.setElement(1, 1, (v * e1 * e2) / e0);
		secantTensor.setElement(3, 3, (v * e1 * e2) / e0);
		secantTensor.setElement(4, 4, e2);
		secantTensor.setElement(0, 4, (1 - ((e1 * e2 * v * v) / (e0 * e0))) * g12);
		secantTensor.scale(coef);

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double w1 = (Double) cv.get(MLFOCMFixedSCPlaneStressFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMFixedSCPlaneStressFilter.W_2);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double dE1111Dw1 = (e0 / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0)) - ((e0 * (v * v) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)));
		double dE1111Dw2 = -(e0 * (v * v) * (w1 - 1.0) * (w1 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2));
		double dE1122Dw1 = ((e0 * (v * v * v) * (w1 - 1.0) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w2 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
		double dE1122Dw2 = ((e0 * (v * v * v) * (w1 - 1.0) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w1 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
		double dE2211Dw1 = ((e0 * (v * v * v) * (w1 - 1.0) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w2 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
		double dE2211Dw2 = ((e0 * (v * v * v) * (w1 - 1.0) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w1 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
		double dE2222Dw1 = -(e0 * (v * v) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2));
		double dE2222Dw2 = (e0 / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0)) - ((e0 * (v * v) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)));
		double dE1212Dw1 = (-(e0 * (w2 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w2 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
		double dE1212Dw2 = (-(e0 * (w1 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w1 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));

		Tensor mnc = new Tensor(3);
		mnc.setElement(0, 0, 1.0);
		mnc.setElement(1, 4, 1.0);

		Tensor mm = new Tensor(5);
		mm.setElement(0, 0, dE1111Dw1 * mnc.getElement(0, 0));
		mm.setElement(1, 1, dE1122Dw1 * mnc.getElement(0, 0));
		mm.setElement(3, 3, dE2211Dw1 * mnc.getElement(0, 0));
		mm.setElement(4, 4, dE2222Dw1 * mnc.getElement(0, 0));
		mm.setElement(0, 4, dE1212Dw1 * mnc.getElement(0, 0));
		mm.setElement(0, 9, dE1111Dw2 * mnc.getElement(1, 4));
		mm.setElement(1, 10, dE1122Dw2 * mnc.getElement(1, 4));
		mm.setElement(3, 12, dE2211Dw2 * mnc.getElement(1, 4));
		mm.setElement(4, 13, dE2222Dw2 * mnc.getElement(1, 4));
		mm.setElement(0, 13, dE1212Dw2 * mnc.getElement(1, 4));

		Tensor strains = new Tensor(2);
		strains = (Tensor) cv.get(MLFOCMFixedSCPlaneStressFilter.STRAIN_EIGENVALUES);

		Tensor m = new Tensor(mm.mijklDOTkl(strains));

		return m;
	}
	/** {@inheritDoc} */
//	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		Tensor secantTensor = new Tensor(4);
//
//		double e0 = mat.getMaterialValues(Material.ELASTICITY);
//		double v = mat.getMaterialValues(Material.POISSON);
//		double g0 = e0 / (2.0 * (1.0 + v));
//		double lambda = e0 / ((1.0 + v) * (1.0 - 2.0 * v));
//		
//		double w1 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
//		double w2 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
//	
//		Tensor fi = new Tensor(2);
//		fi.setValue(1, 1, Math.sqrt(1.0 - w1));
//		fi.setValue(2, 2, Math.sqrt(1.0 - w2));
//		
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				for (int k = 1; k <= 3; k++) {
//					for (int l = 1; l <= 3; l++) {
//						double value = lambda * fi.getValue(i, j) * fi.getValue(k, l) + g0 * (fi.getValue(i, k) * fi.getValue(j, l) + fi.getValue(i, l) * fi.getValue(j, k));
//						secantTensor.setValue(i, j, k, l, value);
//					}
//				}
//			}
//		}
//
//		return secantTensor;
//	}
//
//	/** {@inheritDoc} */
//	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
//		Tensor strain = new Tensor((Tensor) cv.get(MLFOCMThemodynamicalForceEPTFilter.STRAIN_EIGENVALUES));
//		if (strain.getValue(1, 1) < 0) {
//			strain.setValue(1, 1, 0.0);
//		}
//		if (strain.getValue(2, 2) < 0) {
//			strain.setValue(2, 2, 0.0);
//		}
//		if (strain.getValue(3, 3) < 0) {
//			strain.setValue(3, 3, 0.0);
//		}
//		Tensor m = new Tensor(3);
//		Tensor der = new Tensor(6);
//
//		double e0 = mat.getMaterialValues(Material.ELASTICITY);
//		double v = mat.getMaterialValues(Material.POISSON);
//		double g0 = e0 / (2.0 * (1.0 + v));
//		double lambda = e0 / ((1.0 + v) * (1.0 - 2.0 * v));
//
//		double w1 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
//		double w2 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
//
//		Tensor fi = new Tensor(2);
//		fi.setValue(1, 1, Math.sqrt(1.0 - w1));
//		fi.setValue(2, 2, Math.sqrt(1.0 - w2));
//
//		Tensor delta = new Tensor(2);
//		delta.setElement(0, 0, 1.0);
//		delta.setElement(1, 1, 1.0);
//		delta.setElement(2, 2, 1.0);
//
//		for (int i = 1; i <= 3; i++) {
//			for (int j = 1; j <= 3; j++) {
//				for (int k = 1; k <= 3; k++) {
//					for (int l = 1; l <= 3; l++) {
//						for (int p = 1; p <= 3; p++) {
//							for (int q = 1; q <= 3; q++) {
//								double value = lambda * ((delta.getValue(i, p) * delta.getValue(j, q) + delta.getValue(i, q) * delta.getValue(j, p)) * fi.getValue(k, l) 
//										+ fi.getValue(i, j) * (delta.getValue(k, p) * delta.getValue(l, q) + delta.getValue(k, q) * delta.getValue(l, p))) 
//										+ g0 * ((delta.getValue(i, p) * delta.getValue(k, q) + delta.getValue(i, q) * delta.getValue(k, p)) * fi.getValue(j, l) 
//												+ fi.getValue(i, k) * (delta.getValue(j, p) * delta.getValue(l, q) + delta.getValue(j, q) * delta.getValue(l, p))
//												+ (delta.getValue(i, p) * delta.getValue(l, q) + delta.getValue(i, q) * delta.getValue(l, p)) * fi.getValue(j, k) 
//												+ fi.getValue(i, l) * (delta.getValue(j, p) * delta.getValue(k, q) + delta.getValue(j, q) * delta.getValue(k, p)));
//								der.setValue(i, j, k, l, p, q, value);
//							}
//						}
//					}
//				}
//			}
//		}
//		
//		Tensor mOperator = new Tensor(3);
//		mOperator.setValue(1, 1, 1, 1.0);
//		mOperator.setValue(2, 2, 2, 1.0);
//		mOperator.setValue(3, 3, 3, 1.0);
//		if (strain.getValue(1, 1) < 0) {
//			mOperator.setValue(1, 1, 1, 0.0);
//		}
//		if (strain.getValue(2, 2) < 0) {
//			mOperator.setValue(2, 2, 2, 0.0);
//		}
//		if (strain.getValue(3, 3) < 0) {
//			mOperator.setValue(3, 3, 3, 0.0);
//		}
//		
//		Tensor aux = der.ijklpqDOTmpq(mOperator);
//		m = aux.mijklDOTkl(strain);
//		
//		return m;
//	}
	
	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor stress = (Tensor) cv.get(MLFOCMThemodynamicalForceEPTFilter.STRESS_EIGENVALUES);

		double sig1 = 0.0;
		double sig2 = 0.0;
		sig1 = stress.getValue(1, 1);
		sig2 = stress.getValue(2, 2);

		Tensor n = new Tensor(3);
		n.setValue(1, 1, 1, 0.5 * sig1);
		n.setValue(2, 2, 2, 0.5 * sig2);
		n.setValue(3, 3, 3, 0.0);

		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(2);
		double dw1dk1 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.DW_1);
		double dw2dk2 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.DW_2);
		double w1 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
		Tensor fi = new Tensor(2);
		fi.setValue(1, 1, Math.sqrt(1.0 - w1));
		fi.setValue(2, 2, Math.sqrt(1.0 - w2));

		h.setElement(0, 0, dw1dk1);
		h.setElement(1, 1, dw2dk2);
		h.setElement(2, 2, 0.0);
	
		return h;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor strain = new Tensor(2);
		strain.setTensor(am.getActiveInternalVariablesTensor(e));
//		if (!((Boolean) cv.get(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE))) {
			IMatrix aux = am.getActiveInternalVariablesTensor(e);
			aux.trim(2, 2); // valido para ept.
			IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
			IMatrix values = ievd.getD();

			Tensor strainEigenvalues = new Tensor(2);
			strainEigenvalues.setTensor(values);
			cv.put(MLFOCMThemodynamicalForceEPTFilter.STRAIN_EIGENVALUES, strainEigenvalues);

			IMatrix eigenvectors = new IMatrix(2, 2);
			eigenvectors = new IMatrix(ievd.getV());
			eigenvectors.transpose();
			IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
			cv.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, transMatrix);

			this.unLoadLaw(e, am, mat, cv, previous);
			
			Tensor stressEigenvalues = this.getElasticTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
			cv.put(MLFOCMThemodynamicalForceEPTFilter.STRESS_EIGENVALUES, stressEigenvalues);
			
			Tensor y = this.getModifiedThermoForces(am, mat, cv);
			double y1 = y.getValue(1, 1);
			double y2 = y.getValue(2, 2);
			cv.put(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES, y);
			
//			double k = ((ThermoForceMaterial) mat).getDamageLaw().getKappa0();
//			double k0 = 0.5 * mat.getMaterialValues(Material.ELASTICITY) * k * k;
//			// Checking if starts cracking
//			if (k0 - y1 < MLFOCMThemodynamicalForceEPTFilter.ZERO) {
//				cv.put(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE, new Boolean(true));
//				previous.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, transMatrix);
//			}
//			if (k0 - y2 < MLFOCMThemodynamicalForceEPTFilter.ZERO) {
//				cv.put(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE, new Boolean(true));
//				previous.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, transMatrix);
//			}

//		} else {
//			cv.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, previous.get(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX));
//			IVector localStrain = ((IMatrix) cv.get(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX)).mul(e);
//
//			IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
//			values.trim(2, 2);
//			Tensor strainEigenvalues = new Tensor(2);
//			strainEigenvalues.setTensor(values);
//
//			cv.put(MLFOCMThemodynamicalForceEPTFilter.STRAIN_EIGENVALUES, strainEigenvalues);
//			
//			this.unLoadLaw(e, am, mat, cv, previous);
//			
//			Tensor stressEigenvalues = this.getElasticTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
//			cv.put(MLFOCMThemodynamicalForceEPTFilter.STRESS_EIGENVALUES, stressEigenvalues);
//			
//			Tensor y = this.getModifiedThermoForces(am, mat, cv);
//			cv.put(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES, y);
//			
//		}
		
	}
	
	/**
	 * The method computes the unload law.
	 * @param ev strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 * @throws Exception exc.
	 */
	protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor e = (Tensor) cv.get(MLFOCMThemodynamicalForceEPTFilter.STRAIN_EIGENVALUES);
		double kCur1 = e.getValue(1, 1);
		double kCur2 = e.getValue(2, 2);
		
		Tensor yPrev = (Tensor) previous.get(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES);
		double kPrev1 = yPrev.getValue(1, 1);
		double kPrev2 = yPrev.getValue(2, 2);
		
		double d1 = ((ThermoForceMaterial) mat).getSecantDamage(kCur1);
		double d2 = ((ThermoForceMaterial) mat).getSecantDamage(kCur2);
		double dT1 = ((ThermoForceMaterial) mat).getTangentDamage(kCur1);
		double dT2 = ((ThermoForceMaterial) mat).getTangentDamage(kCur2);
		
		cv.put(MLFOCMThemodynamicalForceEPTFilter.W_1, d1);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.W_2, d2);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.DW_1, dT1);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.DW_2, dT2);
		
//		double k = ((ThermoForceMaterial) mat).getDamageLaw().getKappa0();
//		double k0 = 0.5 * mat.getMaterialValues(Material.ELASTICITY) * k * k;
//
//		if (kCur1 < k0) {
//			kCur1 = k0;
//		}
//		if (kCur2 < k0) {
//			kCur2 = k0;
//		}
//		
//		double kappa1 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.KAPPA_1);
//		double kappa2 = (Double) cv.get(MLFOCMThemodynamicalForceEPTFilter.KAPPA_2);
//		
//		if (kCur1 < kappa1) {
//			kCur1 = kappa1;
//		}
//		if (kCur2 < kappa2) {
//			kCur2 = kappa2;
//		}
//
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_1, kappa1);
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_2, kappa2);
//		
//		//Direction 1
//		double f1 = y.getValue(1, 1) - kCur1;
//		if (Math.abs(f1) < 0.00000001) {
//			f1 = 0.0;
//		}
//		double f1p = f1 - (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_1);
//		double k1p = kCur1 - kPrev1;
//		if (Math.abs(k1p) < 0.00000001) {
//			k1p = 0.0;
//		}
//		if (f1 <= 0.000000001 && k1p == 0.0 && f1p >= 0.0 && kCur1 == k0) {
//			// Elastic behavior
//			d1 = ((ThermoForceMaterial) mat).getSecantDamage(kCur1);
//			dT1 = ((ThermoForceMaterial) mat).getTangentDamage(kCur1);
//		} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
//			// Loading with damage
//			d1 = ((ThermoForceMaterial) mat).getSecantDamage(kCur1);
//			dT1 = ((ThermoForceMaterial) mat).getTangentDamage(kCur1);
//		} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
//			// Unloading
//			d1 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
//			dT1 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
//		} else if (f1 <= 0.000000001 && k1p == 0.0 && f1p > 0.0 && kCur1 != k0) {
//			// Reloading
//			d1 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
//			dT1 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_1);
//		} else {
//			d1 = ((ThermoForceMaterial) mat).getSecantDamage(kCur1);
//			dT1 = ((ThermoForceMaterial) mat).getTangentDamage(kCur1);
//		}
//
//		//Direction2
//		double f2 = y.getValue(2, 2) - kCur2;
//		if (Math.abs(f2) < 0.00000001) {
//			f2 = 0.0;
//		}
//		double f2p = f2 - (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_2);
//		double k2p = kCur2 - kPrev2;
//		if (Math.abs(k2p) < 0.00000001) {
//			k2p = 0.0;
//		}
//		if (f2 <= 0.000000001 && k2p == 0.0 && f2p >= 0.0 && kCur2 == k0) {
//			// Elastic behavior
//			d2 = ((ThermoForceMaterial) mat).getSecantDamage(kCur2);
//			dT2 = ((ThermoForceMaterial) mat).getTangentDamage(kCur2);
//		} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
//			// Loading with damage
//			d2 = ((ThermoForceMaterial) mat).getSecantDamage(kCur2);
//			dT2 = ((ThermoForceMaterial) mat).getTangentDamage(kCur2);
//		} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
//			// Unloading
//			d2 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
//			dT2 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
//		} else if (f2 <= 0.000000001 && k2p == 0.0 && f2p > 0.0 && kCur2 != k0) {
//			// Reloading
//			d2 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
//			dT2 = (Double) previous.get(MLFOCMThemodynamicalForceEPTFilter.W_2);
//		} else {
//			d2 = ((ThermoForceMaterial) mat).getSecantDamage(kCur2);
//			dT2 = ((ThermoForceMaterial) mat).getTangentDamage(kCur2);
//		}
//		
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_1, f1);
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_2, f2);
//		
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.W_1, d1);
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.W_2, d2);
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.DW_1, dT1);
//		cv.put(MLFOCMThemodynamicalForceEPTFilter.DW_2, dT2);
	}

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @return tensor
	 */
	public Tensor getModifiedThermoForces(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor mY = new Tensor(2);
		Tensor strainEigenvalues = (Tensor) cv.get(MLFOCMThemodynamicalForceEPTFilter.STRAIN_EIGENVALUES);
		Tensor stressEigenvalues = this.getSecantTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double def = strainEigenvalues.getValue(i, j);
				double sig = stressEigenvalues.getValue(i, j);
				if (def > 0) {
					double value = 0.5 * def * sig;
					mY.setValue(i, j, value);
				}
			}
		}
		return mY;
	}
	
	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 14;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 	14;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		Tensor t = new Tensor(2);
		double k0 = ((ThermoForceMaterial) mat).getDamageLaw().getKappa0();

		cv.put(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES, t);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.W_1, 0.0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.W_2, 0.0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.DW_1, 0.0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.DW_2, 0.0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_1, k0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_2, k0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_1, 0.0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_2, 0.0);
		cv.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, am.getStrainTransformationMatrix(new IMatrix(3, 3)));

		cv.put(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE, false);
		
		previous.put(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES, t);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.W_1, 0.0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.W_2, 0.0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.DW_1, 0.0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.DW_2, 0.0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_1, k0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_2, k0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_1, 0.0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_2, 0.0);
		previous.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, am.getStrainTransformationMatrix(new IMatrix(3, 3)));
		
		previous.put(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE, false);
		
		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_1, cv.get(MLFOCMThemodynamicalForceEPTFilter.KAPPA_1));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.KAPPA_2, cv.get(MLFOCMThemodynamicalForceEPTFilter.KAPPA_2));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE, cv.get(MLFOCMThemodynamicalForceEPTFilter.IS_DAMAGE));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.W_1, cv.get(MLFOCMThemodynamicalForceEPTFilter.W_1));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.W_2, cv.get(MLFOCMThemodynamicalForceEPTFilter.W_2));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.DW_1, cv.get(MLFOCMThemodynamicalForceEPTFilter.DW_1));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.DW_2, cv.get(MLFOCMThemodynamicalForceEPTFilter.DW_2));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_1, cv.get(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_1));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_2, cv.get(MLFOCMThemodynamicalForceEPTFilter.LOADING_FUNCTION_2));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES, cv.get(MLFOCMThemodynamicalForceEPTFilter.THERMODYNAMIC_FORCES));
		previous.put(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX, cv.get(MLFOCMThemodynamicalForceEPTFilter.TRANSFORMATION_MATRIX));
	}

}
