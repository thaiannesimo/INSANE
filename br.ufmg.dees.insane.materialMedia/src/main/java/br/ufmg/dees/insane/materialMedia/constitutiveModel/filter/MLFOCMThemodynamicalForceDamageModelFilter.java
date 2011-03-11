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
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.VolumetricMaterial;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a constitutive model with multiples loading functions.
 * @author Samuel Silva Penna
 * @since 23/01/2011
 */
public class MLFOCMThemodynamicalForceDamageModelFilter extends MLFConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	public static final String STRESS_TENSOR = "STRESS_TENSOR";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	/** The stress eigenvalues matrix. */
	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
	
	public static final String THERMODYNAMIC_FORCES = "THERMODYNAMIC_FORCES";

	public static final String W_1 = "W1";

	public static final String W_2 = "W2";

	public static final String W_3 = "W3";

	public static final String DW_1 = "DW1";

	public static final String DW_2 = "DW2";

	public static final String DW_3 = "DW3";

	public static final String INTEGRITY = "INTEGRITY";

	public static final String KAPPA_1 = "KAPPA_1";

	public static final String KAPPA_2 = "KAPPA_2";

	public static final String KAPPA_3 = "KAPPA_3";

	/** The loading function 1. */
	public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

	/** The loading function 2. */
	public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

	/** The loading function 3. */
	public static final String LOADING_FUNCTION_3 = "LOADING_FUNCTION_3";

	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** Constructs this Constitutive Model. */
	public MLFOCMThemodynamicalForceDamageModelFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor secantTensor = new Tensor(4);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));
		double lambda = e0 / ((1.0 + v) * (1.0 - 2.0 * v));
		Tensor fi = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.INTEGRITY);

		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						double value = lambda * fi.getValue(i, j) * fi.getValue(k, l) + g0 * (fi.getValue(i, k) * fi.getValue(j, l) + fi.getValue(i, l) * fi.getValue(j, k));
						secantTensor.setValue(i, j, k, l, value);
					}
				}
			}
		}

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strain = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_EIGENVALUES);
		Tensor m = new Tensor(3);
		Tensor der = new Tensor(6);

		double e0 = mat.getMaterialValues(Material.ELASTICITY);
		double v = mat.getMaterialValues(Material.POISSON);
		double g0 = e0 / (2.0 * (1.0 + v));
		double lambda = e0 / ((1.0 + v) * (1.0 - 2.0 * v));
		Tensor fi = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.INTEGRITY);

		Tensor delta = new Tensor(2);
		delta.setElement(0, 0, 1.0);
		delta.setElement(1, 1, 1.0);
		delta.setElement(2, 2, 1.0);

		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				for (int k = 1; k <= 3; k++) {
					for (int l = 1; l <= 3; l++) {
						for (int p = 1; p <= 3; p++) {
							for (int q = 1; q <= 3; q++) {
								double value = lambda * ((delta.getValue(i, p) * delta.getValue(j, q) + delta.getValue(i, q) * delta.getValue(j, p)) * fi.getValue(k, l) 
										+ fi.getValue(i, j) * (delta.getValue(k, p) * delta.getValue(l, q) + delta.getValue(k, q) * delta.getValue(l, p))) 
										+ g0 * ((delta.getValue(i, p) * delta.getValue(k, q) + delta.getValue(i, q) * delta.getValue(k, p)) * fi.getValue(j, l) 
												+ fi.getValue(i, k) * (delta.getValue(j, p) * delta.getValue(l, q) + delta.getValue(j, q) * delta.getValue(l, p))
												+ (delta.getValue(i, p) * delta.getValue(l, q) + delta.getValue(i, q) * delta.getValue(l, p)) * fi.getValue(j, k) 
												+ fi.getValue(i, l) * (delta.getValue(j, p) * delta.getValue(k, q) + delta.getValue(j, q) * delta.getValue(k, p)));
								der.setValue(i, j, k, l, p, q, value);
							}
						}
					}
				}
			}
		}
		
		Tensor mOperator = new Tensor(3);
		mOperator.setValue(1, 1, 1, 1.0);
		mOperator.setValue(2, 2, 2, 1.0);
		mOperator.setValue(3, 3, 3, 1.0);
		
		Tensor aux = der.ijklpqDOTmpq(mOperator);
		m = aux.mijklDOTkl(strain);
		
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor stress = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.STRESS_EIGENVALUES);

		Tensor n = new Tensor(3);
		n.setValue(1, 1, 1, stress.getValue(1, 1));
		n.setValue(2, 1, 1, stress.getValue(2, 2));
		n.setValue(3, 1, 1, stress.getValue(3, 3));

		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(2);
		double dw1dk1 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_1);
		double dw2dk2 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_2);
		double dw3dk3 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_3);
		h.setElement(0, 0, dw1dk1);
		h.setElement(1, 1, dw2dk2);
		h.setElement(2, 2, dw3dk3);
		return h;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor strain = new Tensor(2);
		strain.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_TENSOR, strain);
		
		IMatrix aux = am.getActiveInternalVariablesTensor(e);
		// aux.trim(2, 2); //valido para ept.
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
		IMatrix values = ievd.getD();

		Tensor strainEigenvalues = new Tensor(2);
		strainEigenvalues.setTensor(values);
		cv.put(MLFOCMFixedSCPlaneStressFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		
		IMatrix eigenvectors = new IMatrix(3, 3);
		eigenvectors = new IMatrix(ievd.getV());
		eigenvectors.transpose();
		IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
		cv.put(MLFOCMFixedSCPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);

		this.unLoadLaw(e, am, mat, cv, previous);
		
		Tensor stressEigenvalues = this.getSecantTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.STRESS_EIGENVALUES, stressEigenvalues);
		
		//calcular as forças termodinamicas modificadas.
		
		Tensor y = new Tensor(2);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double value = 0.5 * strainEigenvalues.getValue(i, j) * stressEigenvalues.getValue(i, j);
				y.setValue(i, j, value);
			}
		}
		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES, y);
		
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
		Tensor strainEigenvalues = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_EIGENVALUES);
		double e1 = strainEigenvalues.getValue(1, 1);
		double e2 = strainEigenvalues.getValue(2, 2);
		double e3 = strainEigenvalues.getValue(3, 3);

//		double wp = ((VolumetricMaterial) mat).getSecantVolumetricTensionDamage(trp);
//		double wn = ((VolumetricMaterial) mat).getSecantVolumetricCompressionDamage(-trn);
//		double dwpdkp = ((VolumetricMaterial) mat).getTangentVolumetricTensionDamage(trp);
//		double dwndkn = ((VolumetricMaterial) mat).getTangentVolumetricCompressionDamage(-trn);
//
//		double kpCur = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P);
//		double knCur = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N);
//		double kpPrev = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P);
//		double knPrev = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N);
//
//		double k0P = ((VolumetricMaterial) mat).getVolumetricTensionLaw().getKappa0();
//		double k0N = ((VolumetricMaterial) mat).getVolumetricCompressionLaw().getKappa0();
//
//		if (Math.abs(trp - kpCur) > 0.00000001) {
//			kpCur = trp;
//		}
//		if (Math.abs(trn) > Math.abs(knCur)) {
//			knCur = trn;
//		}
//		if (kpCur < k0P) {
//			kpCur = k0P;
//		}
//		if (Math.abs(knCur) < k0N) {
//			knCur = -k0N;
//		}
//
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P, kpCur);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N, knCur);
//
//		double ft = trp - kpCur;
//		if (Math.abs(ft) < 0.00000001) {
//			ft = 0.0;
//		}
//		double ftp = ft - (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_P);
//		double ktp = kpCur - kpPrev;
//		if (ft <= 0.000000001 && ktp == 0.0 && ftp >= 0.0 && kpCur == k0P) {
//			// Elastic behavior
//			wp = ((VolumetricMaterial) mat).getSecantVolumetricTensionDamage(trp);
//			dwpdkp = ((VolumetricMaterial) mat).getTangentVolumetricTensionDamage(trp);
//		} else if (ft == 0.0 && ktp >= 0.0 && ftp == 0.0 || ft == 0.0 && ktp >= 0.0 && ftp > 0.0) {
//			// Loading with damage
//			wp = ((VolumetricMaterial) mat).getSecantVolumetricTensionDamage(trp);
//			dwpdkp = ((VolumetricMaterial) mat).getTangentVolumetricTensionDamage(trp);
//		} else if (ft <= 0.0 && ktp == 0.0 && ftp < 0.0) {
//			// Unloading
//			wp = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_P);
//			dwpdkp = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_P);
//		} else if (ft <= 0.000000001 && ktp == 0.0 && ftp > 0.0 && kpCur != k0P) {
//			// Reloading
//			wp = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_P);
//			dwpdkp = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_P);
//		} else {
//			wp = ((VolumetricMaterial) mat).getSecantVolumetricTensionDamage(trp);
//			dwpdkp = ((VolumetricMaterial) mat).getTangentVolumetricTensionDamage(trp);
//		}
//
//		double fc = Math.abs(trn) - Math.abs(knCur);
//		double fcp = fc - (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_N);
//		double kcp = Math.abs(knCur) - Math.abs(knPrev);
//		if (fc <= 0.0 && kcp == 0.0 && fcp >= 0.0 && Math.abs(knCur) == k0N) {
//			// Elastic behavior
//			wp = ((VolumetricMaterial) mat).getSecantVolumetricTensionDamage(trp);
//			dwpdkp = ((VolumetricMaterial) mat).getTangentVolumetricTensionDamage(trp);
//		} else if (fc == 0.0 && kcp >= 0.0 && fcp == 0.0 || fc == 0.0 && kcp >= 0.0 && fcp > 0.0) {
//			// Loading with damage
//			wn = ((VolumetricMaterial) mat).getSecantVolumetricCompressionDamage(-trn);
//			dwndkn = ((VolumetricMaterial) mat).getTangentVolumetricCompressionDamage(-trn);
//		} else if (fc <= 0.0 && kcp == 0.0 && fcp < 0.0) {
//			// Unloading
//			wn = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_N);
//			dwndkn = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_N);
//		} else if (fc <= 0.0 && kcp == 0.0 && fcp > 0.0 && Math.abs(knCur) != k0N) {
//			// Reloading
//			wn = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_N);
//			dwndkn = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_N);
//		} else {
//			wn = ((VolumetricMaterial) mat).getSecantVolumetricCompressionDamage(-trn);
//			dwndkn = ((VolumetricMaterial) mat).getTangentVolumetricCompressionDamage(-trn);
//		}
//
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_P, wp);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_N, wn);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_P, dwpdkp);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_N, dwndkn);
	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 9;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 8;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
//		Tensor t = new Tensor(2);
//
//		double k0P = ((VolumetricMaterial) mat).getVolumetricTensionLaw().getKappa0();
//		double k0N = ((VolumetricMaterial) mat).getVolumetricCompressionLaw().getKappa0();
//
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_TENSOR, t);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_P, 0.0);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_N, 0.0);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_P, 0.0);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_P, 0.0);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P, k0P);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N, k0N);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_P, -k0P);
//		cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_N, -k0N);
//
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_TENSOR, t);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_P, 0.0);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_N, 0.0);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_P, 0.0);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_N, 0.0);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P, k0P);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N, k0N);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_P, -k0P);
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_N, -k0N);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_P));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_N));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_P, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_P));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_N, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_N));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_P, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_P));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_N, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_N));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_P, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_P));
//		previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_P, cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_N));
	}

}
