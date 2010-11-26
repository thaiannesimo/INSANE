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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a isotropic damage model with two damage's surfaces.
 * 
 * @author Samuel Silva Penna
 * @since 24/11/2010
 */
public class MLFICMBiDissipativeDamageModelFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String W_T = "WT";

	public static final String W_C = "WC";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	public static final String STRESS_TENSOR = "STRESS_TENSOR";

	public static final String DW_T = "DWT";

	public static final String DW_C = "DWC";

	public static final String KAPPA_T = "KAPPA_T";

	public static final String KAPPA_C = "KAPPA_C";

	/** The loading function 1. */
	public static final String LOADING_FUNCTION_T = "LOADING_FUNCTION_T";

	/** The loading function 2. */
	public static final String LOADING_FUNCTION_C = "LOADING_FUNCTION_C";

	/** Constructs this Constitutive Model. */
	public MLFICMBiDissipativeDamageModelFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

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
						double value = 2 * m * (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k))) 
						+ (kp * hp + kn + hn - (2.0 / 3.0) * m) * delta.getValue(i, j) * delta.getValue(k, l);
						secantTensor.setValue(i, j, k, l, value);
					}
				}
			}
		}

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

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
				ip.setValue(1, i, j, a);
				double b = 2.0 * m0 * (1.0 - wt) * e.getValue(i, j) + k0 * trn * delta.getValue(i, j);
				ip.setValue(2, i, j, b);
			}
		}

		return ip;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = 0.0;
		double bt = 0.0;
		double rt = 0.0;

		double ac = 0.0;
		double bc = 0.0;
		double rc = 0.0;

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

		Tensor lfp = new Tensor(3);
		for (int i = 1; i <= 3; i++) {
			for (int j = 1; j <= 3; j++) {
				double dftde = 4.0 * (m * m) * e.getValue(i, j) + 3.0 * (-6.0 * at * (kp * trp + kn * trn) + bt * rt) * (kp * hp + kn * hn) * delta.getValue(i, j);
				lfp.setValue(1, i, j, dftde);
				double dfcdeb = 4.0 * (m * m) * e.getValue(i, j) + 3.0 * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) * (kp * hp + kn * hn) * delta.getValue(i, j);
				lfp.setValue(2, i, j, dfcdeb);
			}
		}

		return lfp;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = 0.0;
		double bt = 0.0;
		double kt = 0.0;
		double rt = 0.0;
		double drtdDt = 0.0;

		double ac = 0.0;
		double bc = 0.0;
		double kc = 0.0;
		double rc = 0.0;
		double drcdDc = 0.0;

		double alpha = 0.0;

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
		double dftdDc = -8.0 * m * m0 * (1.0 - wt) * je + 3.0 * k0 * trn * (6.0 * at * (kp * trp + kn * trn) - bt * rt) 
		+ alpha * kt * rt * rt;
		double dfcdDt = -8.0 * m * m0 * (1.0 - wc) * je - k0 * trp * (2.0 * ac * (kp * trp + kn * trn) + bc * rc);
		double dfcdDc = -8.0 * m * m0 * (1.0 - wt) * je - 3.0 * k0 * trn * (6.0 * ac * (kp * trp + kn * trn) + bc * rc) 
		+ 3.0 * bc * drcdDc * (kp * trp + kn * trn) - 2.0 * kc * rc * drcdDc;

		double det = dfcdDc * dftdDc - dfcdDt * dftdDc;

		Tensor h = new Tensor(2);
		h.setElement(0, 0, -dfcdDc * det);
		h.setElement(0, 1, +dftdDc * det);
		h.setElement(1, 0, +dfcdDt * det);
		h.setElement(1, 1, -dftdDt * det);
		h.setElement(2, 2, 1.0);

		return h;
	}

	private double getTensionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double at = 0.0;
		double bt = 0.0;
		double kt = 0.0;
		double rt = 0.0;

		double alpha = 0.0;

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

		double ft = 4.0 * m * m * je - 9.0 * at * (kp * trp + kn * trn) * (kp * trp + kn * trn) + 3.0 * bt * rt * (kp * trp + kn * trn) - kt * rt * rt * (1.0 - alpha * wc);

		return ft;
	}

	private double getCompressionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double m0 = e0 / (2.0 * (1.0 + v));
		double k0 = e0 / (3.0 * (1 - 2.0 * v));

		double ac = 0.0;
		double bc = 0.0;
		double kc = 0.0;
		double rc = 0.0;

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

		double fc = 4.0 * m * m * je - 9.0 * ac * (kp * trp + kn * trn) * (kp * trp + kn * trn) + 3.0 * bc * rc * (kp * trp + kn * trn) - kc * rc * rc;

		return fc;
	}

	private Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double wt = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_T);
		double wc = (Double) cv.get(MLFICMBiDissipativeDamageModelFilter.W_C);

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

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
				double value = 2.0 * m * e.getValue(i, j) + kp * trp * delta.getValue(i, j) + kn * trn * delta.getValue(i, j);
				stress.setValue(i, j, value);
			}
		}
		return stress;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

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

	}

	private double getPositiveTrace(Tensor x) {
		double r = 0.0;
		for (int i = 1; i <= 3; i++) {
			double aux = x.getValue(i, i);
			if (aux > 0) {
				r += aux;
			}
		}
		return r;
	}

	private double getNegativeTrace(Tensor x) {
		double r = 0.0;
		for (int i = 1; i <= 3; i++) {
			double aux = x.getValue(i, i);
			if (aux < 0) {
				r += aux;
			}
		}
		return r;
	}

	private double getHeavyside(double x) {
		double r = 0;
		if (x >= 0.0) {
			r = 1.0;
		} else {
			r = 0.0;
		}
		return r;
	}

	private Tensor getDeviatoricStrain(Tensor strain) {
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
	public int getNumberOfPreviousVariables() {
		return 11;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 11;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {

	}

}
