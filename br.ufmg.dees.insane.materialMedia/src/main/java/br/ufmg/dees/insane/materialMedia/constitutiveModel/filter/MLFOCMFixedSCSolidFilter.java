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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a smeared cracking fixed direction constitutive model with multiples
 * loading functions.
 * @author Samuel Silva Penna
 * @since 23/06/2010
 */
public class MLFOCMFixedSCSolidFilter extends OrthotropicConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The transformation matrix. */
	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	public static final String W_1 = "W1";

	public static final String W_2 = "W2";

	public static final String W_3 = "W3";

	public static final String DW_1 = "DW1";

	public static final String DW_2 = "DW2";

	public static final String DW_3 = "DW3";

	public static final String KAPPA_1 = "KAPPA_1";

	public static final String KAPPA_2 = "KAPPA_2";

	public static final String KAPPA_3 = "KAPPA_3";

	/** The loading function 1. */
	public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

	/** The loading function 2. */
	public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

	/** The loading function 3. */
	public static final String LOADING_FUNCTION_3 = "LOADING_FUNCTION_3";

	public static final String IS_DAMAGE = "IS_DAMAGE";

	private boolean isFirst1 = true;
	private boolean isFirst2 = true;
	private boolean isFirst3 = true;

	/** Constructs this Constitutive Model. */
	public MLFOCMFixedSCSolidFilter() {
		this.setSymmetrized(true);
	}

	/** {@inheritDoc} */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double w1 = (Double) cv.get(MLFOCMFixedSCSolidFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMFixedSCSolidFilter.W_2);
		double w3 = (Double) cv.get(MLFOCMFixedSCSolidFilter.W_3);

		double fi1 = 1.0 - w1;
		double fi2 = 1.0 - w2;
		double fi3 = 1.0 - w3;

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
		double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
		double g0 = e0 / (2.0 * (1.0 + v));
		double g12 = (fi1 * fi2 * (e0 * e0 * e0)) / (e0 * fi1 + e0 * fi2 + 2.0 * v * fi1 * fi2 * (e0 * e0));
		if (g12 < bth * g0) {
			g12 = bth * g0;
		}
		double g13 = (fi1 * fi3 * (e0 * e0 * e0)) / (e0 * fi1 + e0 * fi3 + 2.0 * v * fi1 * fi3 * (e0 * e0));
		if (g13 < bth * g0) {
			g13 = bth * g0;
		}
		double g23 = (fi2 * fi3 * (e0 * e0 * e0)) / (e0 * fi2 + e0 * fi3 + 2.0 * v * fi2 * fi3 * (e0 * e0));
		if (g23 < bth * g0) {
			g23 = bth * g0;
		}

		double coef = 1.0 / (((2.0 * (v * v * v)) / (e0 * e0 * e0)) - (1.0 / (fi1 * fi2 * fi3 * (e0 * e0 * e0))) + ((v * v) / (fi1 * (e0 * e0 * e0))) + ((v * v) / (fi2 * (e0 * e0 * e0))) + ((v * v) / (fi3 * (e0 * e0 * e0))));

		double e1111 = coef * (((v * v) / (e0 * e0)) - 1.0 / (fi2 * fi3 * (e0 * e0)));
		double e1122 = coef * ((-(v * v) / (e0 * e0)) - v / (fi3 * (e0 * e0)));
		double e1133 = coef * ((-(v * v) / (e0 * e0)) - v / (fi3 * (e0 * e0)));
		double e2222 = coef * (((v * v) / (e0 * e0)) - 1.0 / (fi1 * fi3 * (e0 * e0)));
		double e2211 = e1122;
		double e2233 = coef * ((-(v * v) / (e0 * e0)) - v / (fi1 * (e0 * e0)));
		double e3333 = coef * (((v * v) / (e0 * e0)) - 1.0 / (fi1 * fi2 * (e0 * e0)));
		double e3311 = e1133;
		double e3322 = e2233;
		double e1212 = g12;
		double e1313 = g13;
		double e2323 = g23;

		Tensor secantTensor = new Tensor(4);
		secantTensor.setElement(0, 0, e1111);
		secantTensor.setElement(1, 1, e1122);
		secantTensor.setElement(2, 2, e1133);
		secantTensor.setElement(3, 3, e2211);
		secantTensor.setElement(4, 4, e2222);
		secantTensor.setElement(5, 5, e2233);
		secantTensor.setElement(6, 6, e3311);
		secantTensor.setElement(7, 7, e3322);
		secantTensor.setElement(8, 8, e3333);
		secantTensor.setElement(0, 4, e1212);
		secantTensor.setElement(0, 8, e1313);
		secantTensor.setElement(4, 8, e2323);

		return secantTensor;
	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double w1 = (Double) cv.get(MLFOCMFixedSCSolidFilter.W_1);
		double w2 = (Double) cv.get(MLFOCMFixedSCSolidFilter.W_2);
		double w3 = (Double) cv.get(MLFOCMFixedSCSolidFilter.W_3);

		double fi1 = 1.0 - w1;
		double fi2 = 1.0 - w2;
		double fi3 = 1.0 - w3;

		double nfi1 = -fi1;
		double nfi2 = -fi2;
		double nfi3 = -fi3;

		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
		double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

		double den = -(2.0 * (v * v * v) / (e0 * e0 * e0)) + ((v * v) / ((e0 * e0 * e0) * nfi1)) + ((v * v) / ((e0 * e0 * e0) * nfi2)) + ((v * v) / ((e0 * e0 * e0) * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi3));
		double den2 = den * den;

		double dE1111Dw1 = -((((v * v) / ((e0 * e0 * e0) * nfi1 * nfi1)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi2 * nfi3)))) / den2;
		double dE1111Dw2 = -((((v * v) / ((e0 * e0 * e0) * nfi2 * nfi2)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi2 * nfi3)))) / den2 - (1.0 / ((e0 * e0) * nfi2 * nfi2 * nfi3 * den));
		double dE1111Dw3 = -((((v * v) / ((e0 * e0 * e0) * nfi3 * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi3 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi2 * nfi3)))) / den2 - (1.0 / ((e0 * e0) * nfi2 * nfi3 * nfi3 * den));

		double dE1122Dw1 = ((((v * v) / ((e0 * e0 * e0) * nfi1 * nfi1)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi3)))) / den2;
		double dE1122Dw2 = ((((v * v) / ((e0 * e0 * e0) * nfi2 * nfi2)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi3)))) / den2;
		double dE1122Dw3 = ((((v * v) / ((e0 * e0 * e0) * nfi3 * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi3 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi3)))) / den2 + (v / ((e0 * e0) * nfi3 * nfi3 * den));

		double dE1133Dw1 = ((((v * v) / ((e0 * e0 * e0) * nfi1 * nfi1)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi2)))) / den2;
		double dE1133Dw2 = ((((v * v) / ((e0 * e0 * e0) * nfi2 * nfi2)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi2)))) / den2 + (v / ((e0 * e0) * nfi2 * nfi2 * den));
		double dE1133Dw3 = ((((v * v) / ((e0 * e0 * e0) * nfi3 * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi3 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi2)))) / den2;

		double dE2222Dw1 = -((((v * v) / ((e0 * e0 * e0) * nfi1 * nfi1)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi1 * nfi3)))) / den2 - (1.0 / ((e0 * e0) * nfi1 * nfi1 * nfi3 * den));
		double dE2222Dw2 = -((((v * v) / ((e0 * e0 * e0) * nfi2 * nfi2)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi1 * nfi3)))) / den2;
		double dE2222Dw3 = -((((v * v) / ((e0 * e0 * e0) * nfi3 * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi3 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi1 * nfi3)))) / den2 - (1.0 / ((e0 * e0) * nfi1 * nfi3 * nfi3 * den));

		double dE2211Dw1 = dE1122Dw1;
		double dE2211Dw2 = dE1122Dw2;
		double dE2211Dw3 = dE1122Dw3;

		double dE2233Dw1 = ((((v * v) / ((e0 * e0 * e0) * nfi1 * nfi1)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi1)))) / den2 + (v / ((e0 * e0) * nfi1 * nfi1 * den));
		double dE2233Dw2 = ((((v * v) / ((e0 * e0 * e0) * nfi2 * nfi2)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi1)))) / den2;
		double dE2233Dw3 = ((((v * v) / ((e0 * e0 * e0) * nfi3 * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi3 * nfi3))) * (((v * v) / (e0 * e0)) - (v / ((e0 * e0) * nfi1)))) / den2;

		double dE3311Dw1 = dE1133Dw1;
		double dE3311Dw2 = dE1133Dw2;
		double dE3311Dw3 = dE1133Dw3;

		double dE3322Dw1 = dE2233Dw1;
		double dE3322Dw2 = dE2233Dw2;
		double dE3322Dw3 = dE2233Dw3;

		double dE3333Dw1 = -((((v * v) / ((e0 * e0 * e0) * nfi1 * nfi1)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi1 * nfi2)))) / den2 - (1.0 / ((e0 * e0) * nfi1 * nfi1 * nfi2 * den));
		double dE3333Dw2 = -((((v * v) / ((e0 * e0 * e0) * nfi2 * nfi2)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi2 * nfi2 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi1 * nfi2)))) / den2 - (1.0 / ((e0 * e0) * nfi1 * nfi2 * nfi2 * den));
		double dE3333Dw3 = -((((v * v) / ((e0 * e0 * e0) * nfi3 * nfi3)) - (1.0 / ((e0 * e0 * e0) * nfi1 * nfi1 * nfi3 * nfi3))) * (((v * v) / (e0 * e0)) - (1.0 / ((e0 * e0) * nfi1 * nfi2)))) / den2;

		double coef = (e0 * nfi1) + (e0 * nfi2) - (2.0 * (e0 * e0) * v * nfi1 * nfi2);
		double coef2 = coef * coef;

		double dE1212Dw1 = (((e0 * e0 * e0) * nfi1 * nfi2) * (e0 - 2.0 * (e0 * e0) * v * nfi2) / coef2) - ((e0 * e0 * e0 * nfi2) / coef);
		double dE1212Dw2 = (((e0 * e0 * e0) * nfi1 * nfi2) * (e0 - 2.0 * (e0 * e0) * v * nfi1) / coef2) - ((e0 * e0 * e0 * nfi1) / coef);
		double dE1212Dw3 = 0.0;

		coef = (e0 * nfi1) + (e0 * nfi3) - (2.0 * (e0 * e0) * v * nfi1 * nfi3);
		coef2 = coef * coef;

		double dE1313Dw1 = (((e0 * e0 * e0) * nfi1 * nfi3) * (e0 - 2.0 * (e0 * e0) * v * nfi3) / coef2) - ((e0 * e0 * e0 * nfi3) / coef);
		double dE1313Dw2 = 0.0;
		double dE1313Dw3 = (((e0 * e0 * e0) * nfi1 * nfi3) * (e0 - 2.0 * (e0 * e0) * v * nfi1) / coef2) - ((e0 * e0 * e0 * nfi1) / coef);

		coef = (e0 * nfi2) + (e0 * nfi3) - (2.0 * (e0 * e0) * v * nfi3 * nfi3);
		coef2 = coef * coef;

		double dE2323Dw1 = 0.0;
		double dE2323Dw2 = (((e0 * e0 * e0) * nfi2 * nfi3) * (e0 - 2.0 * (e0 * e0) * v * nfi3) / coef2) - ((e0 * e0 * e0 * nfi3) / coef);
		double dE2323Dw3 = (((e0 * e0 * e0) * nfi2 * nfi3) * (e0 - 2.0 * (e0 * e0) * v * nfi2) / coef2) - ((e0 * e0 * e0 * nfi2) / coef);

		Tensor mnc = new Tensor(3);
		mnc.setElement(0, 0, 1.0);
		mnc.setElement(1, 4, 1.0);
		mnc.setElement(2, 8, 1.0);

		Tensor mm = new Tensor(5);
		mm.setElement(0, 0, dE1111Dw1 * mnc.getElement(0, 0));
		mm.setElement(1, 1, dE1122Dw1 * mnc.getElement(0, 0));
		mm.setElement(2, 2, dE1133Dw1 * mnc.getElement(0, 0));
		mm.setElement(3, 3, dE2211Dw1 * mnc.getElement(0, 0));
		mm.setElement(4, 4, dE2222Dw1 * mnc.getElement(0, 0));
		mm.setElement(5, 5, dE2233Dw1 * mnc.getElement(0, 0));
		mm.setElement(6, 6, dE3311Dw1 * mnc.getElement(0, 0));
		mm.setElement(7, 7, dE3322Dw1 * mnc.getElement(0, 0));
		mm.setElement(8, 8, dE3333Dw1 * mnc.getElement(0, 0));
		mm.setElement(0, 4, dE1212Dw1 * mnc.getElement(0, 0));
		mm.setElement(0, 8, dE1313Dw1 * mnc.getElement(0, 0));
		mm.setElement(4, 8, dE2323Dw1 * mnc.getElement(0, 0));

		mm.setElement(0, 9, dE1111Dw2 * mnc.getElement(1, 4));
		mm.setElement(1, 10, dE1122Dw2 * mnc.getElement(1, 4));
		mm.setElement(2, 11, dE1133Dw2 * mnc.getElement(1, 4));
		mm.setElement(3, 12, dE2211Dw2 * mnc.getElement(1, 4));
		mm.setElement(4, 13, dE2222Dw2 * mnc.getElement(1, 4));
		mm.setElement(5, 14, dE2233Dw2 * mnc.getElement(1, 4));
		mm.setElement(6, 15, dE3311Dw2 * mnc.getElement(1, 4));
		mm.setElement(7, 16, dE3322Dw2 * mnc.getElement(1, 4));
		mm.setElement(8, 17, dE3333Dw2 * mnc.getElement(1, 4));
		mm.setElement(0, 13, dE1212Dw2 * mnc.getElement(1, 4));
		mm.setElement(0, 17, dE1313Dw2 * mnc.getElement(1, 4));
		mm.setElement(4, 17, dE2323Dw2 * mnc.getElement(1, 4));

		mm.setElement(0, 18, dE1111Dw3 * mnc.getElement(2, 8));
		mm.setElement(1, 19, dE1122Dw3 * mnc.getElement(2, 8));
		mm.setElement(2, 20, dE1133Dw3 * mnc.getElement(2, 8));
		mm.setElement(3, 21, dE2211Dw3 * mnc.getElement(2, 8));
		mm.setElement(4, 22, dE2222Dw3 * mnc.getElement(2, 8));
		mm.setElement(5, 23, dE2233Dw3 * mnc.getElement(2, 8));
		mm.setElement(6, 24, dE3311Dw3 * mnc.getElement(2, 8));
		mm.setElement(7, 25, dE3322Dw3 * mnc.getElement(2, 8));
		mm.setElement(8, 26, dE3333Dw3 * mnc.getElement(2, 8));
		mm.setElement(0, 22, dE1212Dw3 * mnc.getElement(2, 8));
		mm.setElement(0, 26, dE1313Dw3 * mnc.getElement(2, 8));
		mm.setElement(4, 26, dE2323Dw3 * mnc.getElement(2, 8));

		Tensor strains = new Tensor(2);
		strains = (Tensor) cv.get(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES);

		Tensor m = new Tensor(mm.mijklDOTkl(strains));

		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = new Tensor(3);
		n.setElement(0, 0, 1.0);
		n.setElement(1, 4, 1.0);
		n.setElement(2, 8, 1.0);
		return n;
	}

	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor h = new Tensor(2);
		double dw1dk1 = (Double) cv.get(MLFOCMFixedSCSolidFilter.DW_1);
		double dw2dk2 = (Double) cv.get(MLFOCMFixedSCSolidFilter.DW_2);
		double dw3dk3 = (Double) cv.get(MLFOCMFixedSCSolidFilter.DW_3);
		h.setElement(0, 0, dw1dk1);
		h.setElement(1, 1, dw2dk2);
		h.setElement(2, 2, dw3dk3);
		return h;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

		if (!((Boolean) cv.get(MLFOCMFixedSCSolidFilter.IS_DAMAGE))) {
			IMatrix aux = am.getActiveInternalVariablesTensor(e);
			IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
			IMatrix values = ievd.getD();

			Tensor strainEigenvalues = new Tensor(2);
			strainEigenvalues.setTensor(values);
			cv.put(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES, strainEigenvalues);

			IMatrix eigenvectors = new IMatrix(ievd.getV());
			eigenvectors.transpose();
			IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
			transMatrix.setIdentity();
			cv.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);

			// Computing the crack limit
			double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

			double e1 = strainEigenvalues.getElement(0, 0);
			double e2 = strainEigenvalues.getElement(1, 1);
			double e3 = strainEigenvalues.getElement(2, 2);
			// Checking if starts cracking
			if (e1 >= 0) {
				if (Math.abs(et) - Math.abs(e1) < MLFOCMFixedSCSolidFilter.ZERO) {
					cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			} else {
				if (Math.abs(ec) - Math.abs(e1) < MLFOCMFixedSCSolidFilter.ZERO) {
					cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}

			if (e2 >= 0) {
				if (Math.abs(et) - Math.abs(e2) < MLFOCMFixedSCSolidFilter.ZERO) {
					cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			} else {
				if (Math.abs(ec) - Math.abs(e2) < MLFOCMFixedSCSolidFilter.ZERO) {
					cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}

			if (e3 >= 0) {
				if (Math.abs(et) - Math.abs(e3) < MLFOCMFixedSCSolidFilter.ZERO) {
					cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			} else {
				if (Math.abs(ec) - Math.abs(e3) < MLFOCMFixedSCSolidFilter.ZERO) {
					cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, new Boolean(true));
					previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, transMatrix);
				}
			}

		} else {
			cv.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, previous.get(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX));
			IVector localStrain = ((IMatrix) cv.get(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX)).mul(e);

			IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
			Tensor strainEigenvalues = new Tensor(2);
			strainEigenvalues.setTensor(values);

			cv.put(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		}

		// this.unLoadLaw(e, am, mat, cv, previous); //não funciona ainda
		this.unLoadLaw1(e, am, mat, cv, previous); // funciona
		// this.unLoadLaw2(e, am, mat, cv, previous); // funciona
	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 * @throws Exception exception.
	 */
	protected void unLoadLaw(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor currentStrainEigenvalues = (Tensor) cv.get(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES);
		double cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
		double cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
		double cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
		double cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
		double cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
		double cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));

		double k0t = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
		double k0c = -((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

		double e11 = currentStrainEigenvalues.getElement(0, 0);
		double k01 = 0.0;
		if (e11 >= 0) {
			k01 = k0t;
			double pK01 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1);

			// na primeira iteração
			if (pK01 == 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0t);
				// cv.put(MLFOCMFixedSCEPTFilter.KAPPA_1, k0t);
			}

			// em caso de troca de sinal
			if (pK01 < 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0t);
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0t);
			}

			if (e11 > k0t) {
				if (e11 > ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, e11);
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1)));
				}
			} else {
				if (e11 < ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1)));
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0t);
				}
			}

		} else {
			k01 = k0c;
			double pK01 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1);

			// na primeira iteração
			if (pK01 == 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0c);
				// cv.put(MLFOCMFixedSCEPTFilter.KAPPA_1, k0c);
			}

			// em caso de troca de sinal
			if (pK01 > 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0c);
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0c);
			}

			if (Math.abs(e11) > Math.abs(k0c)) {
				if (Math.abs(e11) > Math.abs(((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1)))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, e11);
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1)));
				}
			} else {
				if (Math.abs(e11) < Math.abs(((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1)))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1)));
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, k0c);
				}
			}

		}

		double e22 = currentStrainEigenvalues.getElement(1, 1);
		double k02 = 0.0;
		if (e22 >= 0) {
			k02 = k0t;
			double pK02 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2);

			// na primeira iteração
			if (pK02 == 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k0t);
				// cv.put(MLFOCMFixedSCEPTFilter.KAPPA_2, k0t);
			}

			// em caso de troca de sinal
			if (pK02 < 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k0t);
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k0t);
			}

			if (e22 > k0t) {
				if (e22 > ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, e22);
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2)));
				}
			} else {
				if (e22 < ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2)));
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k02);
				}
			}

		} else {
			k02 = k0c;
			double pK02 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2);

			// na primeira iteração
			if (pK02 == 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k0c);
				// cv.put(MLFOCMFixedSCEPTFilter.KAPPA_2, k0c);
			}

			// em caso de troca de sinal
			if (pK02 > 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k0c);
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k0c);
			}

			if (Math.abs(e22) > Math.abs(k0c)) {
				if (Math.abs(e22) >= Math.abs(((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2)))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, e22);
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2)));
				}
			} else {
				if (Math.abs(e22) < Math.abs(((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2)))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2)));
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, k02);
				}
			}

		}

		double e33 = currentStrainEigenvalues.getElement(2, 2);
		double k03 = 0.0;
		if (e33 >= 0) {
			k03 = k0t;
			double pK03 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3);

			// na primeira iteração
			if (pK03 == 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k0t);
				// cv.put(MLFOCMFixedSCEPTFilter.KAPPA_2, k0t);
			}

			// em caso de troca de sinal
			if (pK03 < 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k0t);
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k0t);
			}

			if (e33 > k0t) {
				if (e33 > ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, e33);
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3)));
				}
			} else {
				if (e33 < ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3)));
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k03);
				}
			}

		} else {
			k03 = k0c;
			double pK03 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3);

			// na primeira iteração
			if (pK03 == 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k0c);
				// cv.put(MLFOCMFixedSCEPTFilter.KAPPA_2, k0c);
			}

			// em caso de troca de sinal
			if (pK03 > 0.0) {
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k0c);
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k0c);
			}

			if (Math.abs(e33) > Math.abs(k0c)) {
				if (Math.abs(e33) >= Math.abs(((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3)))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, e33);
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3)));
				}
			} else {
				if (Math.abs(e33) < Math.abs(((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3)))) {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, ((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3)));
				} else {
					cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, k03);
				}
			}

		}

		// **************************************
		//
		// Kunh-Tucker conditions
		//
		// **************************************

		// *********************Direction 1**********************
		if (e11 > 0) {
			double kappa0 = k01;
			double kcur1 = (Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_1);
			double kprev1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1);
			double kp1 = kcur1 - kprev1;
			double fcur1 = e11 - kcur1;
			double fprev1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1);
			double fp1 = fcur1 - fprev1;
			if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 >= 0.0 && kcur1 == kappa0) {
				// Elastic behavior
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (fcur1 == 0.0 && kp1 >= 0.0 && fp1 == 0.0 || fcur1 == 0.0 && kp1 >= 0.0 && fp1 > 0.0) {
				// Loading with damage
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 < 0.0) {
				// Unloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 > 0.0 && kcur1 != kappa0) {
				// Reloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else {
				// System.out.println("Tilt: fpkp1: " + fpkp1 + " fkp1: " + fkp1);
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, fcur1);
			cv.put(MLFOCMFixedSCSolidFilter.W_1, cW1);
			cv.put(MLFOCMFixedSCSolidFilter.DW_1, cDW1);

		} else if (e11 < 0) {
			double kappa0 = Math.abs(k01);
			double kcur1 = Math.abs((Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_1));
			double kprev1 = Math.abs((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1));
			double kp1 = kcur1 - kprev1;
			double fcur1 = Math.abs(e11) - kcur1;
			double fprev1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1);
			double fp1 = fcur1 - fprev1;
			if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 >= 0.0 && kcur1 == kappa0) {
				// Elastic behavior
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (fcur1 == 0.0 && kp1 >= 0.0 && fp1 == 0.0 || fcur1 == 0.0 && kp1 >= 0.0 && fp1 > 0.0) {
				// Loading with damage
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 < 0.0) {
				// Unloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 > 0.0 && kcur1 != kappa0) {
				// Reloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else {
				// System.out.println("Tilt: fpkp1: " + fpkp1 + " fkp1: " + fkp1);
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, fcur1);
			cv.put(MLFOCMFixedSCSolidFilter.W_1, cW1);
			cv.put(MLFOCMFixedSCSolidFilter.DW_1, cDW1);

		} else {
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, -k0t);
			cv.put(MLFOCMFixedSCSolidFilter.W_1, cW1);
			cv.put(MLFOCMFixedSCSolidFilter.DW_1, cDW1);
		}

		// *********************Direction 2**********************
		if (e22 >= 0) {
			double kappa0 = k02;
			double kcur2 = (Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_2);
			double kprev2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2);
			double kp2 = kcur2 - kprev2;
			double fcur2 = e22 - kcur2;
			double fprev2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2);
			double fp2 = fcur2 - fprev2;
			if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 >= 0.0 && kcur2 == kappa0) {
				// Elastic behavior
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (fcur2 == 0.0 && kp2 >= 0.0 && fp2 == 0.0 || fcur2 == 0.0 && kp2 >= 0.0 && fp2 > 0.0) {
				// Loading with damage
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 < 0.0) {
				// Unloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 > 0.0 && kcur2 != kappa0) {
				// Reloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else {
				// System.out.println("Tilt: fpkp2: "+fpkp2+" fkp2: "+fkp2);
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, fcur2);
			cv.put(MLFOCMFixedSCSolidFilter.W_2, cW2);
			cv.put(MLFOCMFixedSCSolidFilter.DW_2, cDW2);

		} else if (e22 < 0) {
			double kappa0 = Math.abs(k02);
			double kcur2 = Math.abs((Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_2));
			double kprev2 = Math.abs((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2));
			double kp2 = kcur2 - kprev2;
			double fcur2 = Math.abs(e22) - kcur2;
			double fprev2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2);
			double fp2 = fcur2 - fprev2;
			if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 >= 0.0 && kcur2 == kappa0) {
				// Elastic behavior
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (fcur2 == 0.0 && kp2 >= 0.0 && fp2 == 0.0 || fcur2 == 0.0 && kp2 >= 0.0 && fp2 > 0.0) {
				// Loading with damage
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 < 0.0) {
				// Unloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 > 0.0 && kcur2 != kappa0) {
				// Reloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else {
				// System.out.println("Tilt: fpkp2: "+fpkp2+" fkp2: "+fkp2);
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, fcur2);
			cv.put(MLFOCMFixedSCSolidFilter.W_2, cW2);
			cv.put(MLFOCMFixedSCSolidFilter.DW_2, cDW2);

		} else {
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, -k0t);
			cv.put(MLFOCMFixedSCSolidFilter.W_2, cW2);
			cv.put(MLFOCMFixedSCSolidFilter.DW_2, cDW2);
		}

		// *********************Direction 3**********************
		if (e33 >= 0) {
			double kappa0 = k03;
			double kcur3 = (Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_3);
			double kprev3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3);
			double kp3 = kcur3 - kprev3;
			double fcur3 = e33 - kcur3;
			double fprev3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3);
			double fp3 = fcur3 - fprev3;
			if (fcur3 <= 0.0 && kp3 == 0.0 && fp3 >= 0.0 && kcur3 == kappa0) {
				// Elastic behavior
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (fcur3 == 0.0 && kp3 >= 0.0 && fp3 == 0.0 || fcur3 == 0.0 && kp3 >= 0.0 && fp3 > 0.0) {
				// Loading with damage
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (fcur3 <= 0.0 && kp3 == 0.0 && fp3 < 0.0) {
				// Unloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else if (fcur3 <= 0.0 && kp3 == 0.0 && fp3 > 0.0 && kcur3 != kappa0) {
				// Reloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else {
				// System.out.println("Tilt: fpkp3: "+fpkp3+" fkp3: "+fkp3);
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, fcur3);
			cv.put(MLFOCMFixedSCSolidFilter.W_3, cW3);
			cv.put(MLFOCMFixedSCSolidFilter.DW_3, cDW3);

		} else if (e33 < 0) {
			double kappa0 = Math.abs(k03);
			double kcur3 = Math.abs((Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_3));
			double kprev3 = Math.abs((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3));
			double kp3 = kcur3 - kprev3;
			double fcur3 = Math.abs(e33) - kcur3;
			double fprev3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3);
			double fp3 = fcur3 - fprev3;
			if (fcur3 <= 0.0 && kp3 == 0.0 && fp3 >= 0.0 && kcur3 == kappa0) {
				// Elastic behavior
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (fcur3 == 0.0 && kp3 >= 0.0 && fp3 == 0.0 || fcur3 == 0.0 && kp3 >= 0.0 && fp3 > 0.0) {
				// Loading with damage
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (fcur3 <= 0.0 && kp3 == 0.0 && fp3 < 0.0) {
				// Unloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else if (fcur3 <= 0.0 && kp3 == 0.0 && fp3 > 0.0 && kcur3 != kappa0) {
				// Reloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else {
				// System.out.println("Tilt: fpkp3: "+fpkp3+" fkp3: "+fkp3);
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, fcur3);
			cv.put(MLFOCMFixedSCSolidFilter.W_3, cW3);
			cv.put(MLFOCMFixedSCSolidFilter.DW_3, cDW3);

		} else {
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, -k0t);
			cv.put(MLFOCMFixedSCSolidFilter.W_3, cW3);
			cv.put(MLFOCMFixedSCSolidFilter.DW_3, cDW3);
		}

		// cv.put(MLFOCMFixedSCEPTFilter.W_1, cW1);
		// cv.put(MLFOCMFixedSCEPTFilter.DW_1, cDW1);
		// cv.put(MLFOCMFixedSCEPTFilter.W_2, cW2);
		// cv.put(MLFOCMFixedSCEPTFilter.DW_2, cDW2);

	}

	/**
	 * The method computes the unload law.
	 * @param ev strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 * @throws Exception exception.
	 */
	protected void unLoadLaw1(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor currentStrainEigenvalues = (Tensor) cv.get(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES);

		// Getting the KAPPA values;
		double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
		double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

		if (isFirst1) {
			if (currentStrainEigenvalues.getElement(0, 0) >= 0.0) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, et);
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, et);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, ec);
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, ec);
			}
			isFirst1 = false;
		}
		if (isFirst2) {
			if (currentStrainEigenvalues.getElement(1, 1) >= 0.0) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, et);
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, et);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, ec);
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, ec);
			}
			isFirst2 = false;
		}
		if (isFirst3) {
			if (currentStrainEigenvalues.getElement(2, 2) >= 0.0) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, et);
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, et);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, ec);
				previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, ec);
			}
			isFirst3 = false;
		}

		// Computing the history variable in direction 1.
		double preMaxStrain = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1);
		double curEQVS = currentStrainEigenvalues.getElement(0, 0);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, preMaxStrain);
			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, preMaxStrain);
			}
		}

		// Computing the history variable in direction 2.
		preMaxStrain = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2);
		curEQVS = currentStrainEigenvalues.getElement(1, 1);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, preMaxStrain);
			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, preMaxStrain);
			}
		}

		// Computing the history variable in direction 3.
		preMaxStrain = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3);
		curEQVS = currentStrainEigenvalues.getElement(2, 2);
		if (curEQVS >= 0.0) {
			if (preMaxStrain <= curEQVS) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, preMaxStrain);
			}

		} else {
			if (Math.abs(preMaxStrain) <= Math.abs(curEQVS)) {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, curEQVS);
			} else {
				cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, preMaxStrain);
			}
		}

		double cW1 = 0.0;
		double cW2 = 0.0;
		double cW3 = 0.0;
		double cDW1 = 0.0;
		double cDW2 = 0.0;
		double cDW3 = 0.0;
		double ev1Cur = Math.abs(currentStrainEigenvalues.getElement(0, 0));
		double ev2Cur = Math.abs(currentStrainEigenvalues.getElement(1, 1));
		double ev3Cur = Math.abs(currentStrainEigenvalues.getElement(2, 2));

		double aux = currentStrainEigenvalues.getElement(0, 0);
		if (aux > 0.0) {
			// Computing conditions in direction 1;
			double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k1cur = (Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_1);
			double k1prev = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1);
			double f1 = ev1Cur - k1cur;
			double k1p = k1cur - k1prev;
			double f1p = f1 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1));

			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
				// Elastic behavior
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
				// Loading with damage
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
				// Unloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
				// Reloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else {
				// System.out.println("Tilt");
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, f1);
		} else {
			// Computing conditions in direction 2;
			double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k1cur = Math.abs((Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_1));
			double k1prev = Math.abs((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_1));
			double f1 = ev1Cur - k1cur;
			double k1p = k1cur - k1prev;
			double f1p = f1 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1));

			if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
				// Elastic behavior
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
				// Loading with damage
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
				// Unloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
				// Reloading
				cW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
				cDW1 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_1);
			} else {
				// System.out.println("Tilt");
				cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
				cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, f1);
		}

		aux = currentStrainEigenvalues.getElement(1, 1);
		if (aux > 0.0) {
			// Computing conditions in direction 2;
			double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k2cur = (Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_2);
			double k2prev = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2);
			double f2 = ev2Cur - k2cur;
			double k2p = k2cur - k2prev;
			double f2p = f2 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2));

			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
				// Elastic behavior
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
				// Loading with damage
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
				// Unloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
				// Reloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else {
				// System.out.println("Tilt");
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, f2);
		} else {
			// Computing conditions in direction 2;
			double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k2cur = Math.abs((Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_2));
			double k2prev = Math.abs((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_2));
			double f2 = ev2Cur - k2cur;
			double k2p = k2cur - k2prev;
			double f2p = f2 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2));

			if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
				// Elastic behavior
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
				// Loading with damage
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
				// Unloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
				// Reloading
				cW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
				cDW2 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_2);
			} else {
				// System.out.println("Tilt");
				cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
				cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, f2);
		}

		aux = currentStrainEigenvalues.getElement(2, 2);
		if (aux > 0.0) {
			// Computing conditions in direction 3;
			double k03 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
			double k3cur = (Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_3);
			double k3prev = (Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3);
			double f3 = ev3Cur - k3cur;
			double k3p = k3cur - k3prev;
			double f3p = f3 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3));

			if (f3 <= 0.0 && k3p == 0.0 && f3p >= 0.0 && k3cur == k03) {
				// Elastic behavior
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (f3 == 0.0 && k3p >= 0.0 && f3p == 0.0 || f3 == 0.0 && k3p >= 0.0 && f3p > 0.0) {
				// Loading with damage
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (f3 <= 0.0 && k3p == 0.0 && f3p < 0.0) {
				// Unloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else if (f3 <= 0.0 && k3p == 0.0 && f3p > 0.0 && k3cur != k03) {
				// Reloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else {
				// System.out.println("Tilt");
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, f3);
		} else {
			// Computing conditions in direction 2;
			double k03 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
			double k3cur = Math.abs((Double) cv.get(MLFOCMFixedSCSolidFilter.KAPPA_3));
			double k3prev = Math.abs((Double) previous.get(MLFOCMFixedSCSolidFilter.KAPPA_3));
			double f3 = ev3Cur - k3cur;
			double k3p = k3cur - k3prev;
			double f3p = f3 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3));

			if (f3 <= 0.0 && k3p == 0.0 && f3p >= 0.0 && k3cur == k03) {
				// Elastic behavior
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (f3 == 0.0 && k3p >= 0.0 && f3p == 0.0 || f3 == 0.0 && k3p >= 0.0 && f3p > 0.0) {
				// Loading with damage
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			} else if (f3 <= 0.0 && k3p == 0.0 && f3p < 0.0) {
				// Unloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else if (f3 <= 0.0 && k3p == 0.0 && f3p > 0.0 && k3cur != k03) {
				// Reloading
				cW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
				cDW3 = (Double) previous.get(MLFOCMFixedSCSolidFilter.W_3);
			} else {
				// System.out.println("Tilt");
				cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
				cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
			}
			cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, f3);
		}

		cv.put(MLFOCMFixedSCSolidFilter.W_1, cW1);
		cv.put(MLFOCMFixedSCSolidFilter.DW_1, cDW1);
		cv.put(MLFOCMFixedSCSolidFilter.W_2, cW2);
		cv.put(MLFOCMFixedSCSolidFilter.DW_2, cDW2);
		cv.put(MLFOCMFixedSCSolidFilter.W_3, cW3);
		cv.put(MLFOCMFixedSCSolidFilter.DW_3, cDW3);

	}

	/**
	 * The method computes the unload law.
	 * @param eigenvalues strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 * @throws Exception exception.
	 */
	protected void unLoadLaw2(IVector eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		Tensor previouStrainEigenvalues = (Tensor) previous.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);
		Tensor currentStrainEigenvalues = (Tensor) cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);
		double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);

		double cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
		double cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
		double cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
		double cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
		double cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
		double cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));

		// Test the first eigenvalue.
		if (Math.abs(currentStrainEigenvalues.getElement(0, 0)) - Math.abs(previouStrainEigenvalues.getElement(0, 0)) < SmearedCrackingConstitutiveModel.ZERO) {
			cW1 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(0, 0));
			cDW1 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(0, 0));
		} else {
			double dam = cW1;
			double eCur = e0 * (1.0 - cW1);
			double ePre = e0 * (1.0 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_1)));
			if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
				cW1 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_1));
			}
			if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
				cW1 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_1));
				cDW1 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_1));
			}
		}

		// Test the second eigenvalue.
		if (Math.abs(currentStrainEigenvalues.getElement(1, 1)) - Math.abs(previouStrainEigenvalues.getElement(1, 1)) < SmearedCrackingConstitutiveModel.ZERO) {
			cW2 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(1, 1));
			cDW2 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(1, 1));
		} else {
			double dam = cW2;
			double eCur = e0 * (1.0 - cW2);
			double ePre = e0 * (1.0 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_2)));
			if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
				cW2 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_2));
			}
			if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
				cW2 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_2));
				cDW2 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_2));
			}
		}

		// Test the third eigenvalue.
		if (Math.abs(currentStrainEigenvalues.getElement(2, 2)) - Math.abs(previouStrainEigenvalues.getElement(2, 2)) < SmearedCrackingConstitutiveModel.ZERO) {
			cW3 = ((FractureMechanicsBasedMaterials) mat).getDamageS(currentStrainEigenvalues.getElement(2, 2));
			cDW3 = ((FractureMechanicsBasedMaterials) mat).getDamageT(currentStrainEigenvalues.getElement(2, 2));
		} else {
			double dam = cW3;
			double eCur = e0 * (1.0 - cW3);
			double ePre = e0 * (1.0 - ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_3)));
			if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
				cW3 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_3));
			}
			if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
				cW3 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_3));
				cDW3 = ((Double) previous.get(MLFOCMFixedSCSolidFilter.W_3));
			}
		}

		cv.put(MLFOCMFixedSCSolidFilter.W_1, cW1);
		cv.put(MLFOCMFixedSCSolidFilter.DW_1, cDW1);
		cv.put(MLFOCMFixedSCSolidFilter.W_2, cW2);
		cv.put(MLFOCMFixedSCSolidFilter.DW_2, cDW2);
		cv.put(MLFOCMFixedSCSolidFilter.W_3, cW3);
		cv.put(MLFOCMFixedSCSolidFilter.DW_3, cDW3);

	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 15;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 15;
	}

	/** {@inheritDoc} */
	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		cv.put(MLFOCMFixedSCSolidFilter.W_1, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.DW_1, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.W_2, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.DW_2, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.W_3, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.DW_3, 0.0);

		cv.put(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES, new Tensor(2));
		cv.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, new IMatrix(6, 6));

		cv.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, false);

		cv.put(MLFOCMFixedSCSolidFilter.KAPPA_1, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.KAPPA_2, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.KAPPA_3, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, 0.0);
		cv.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, 0.0);

		previous.put(MLFOCMFixedSCSolidFilter.W_1, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.DW_1, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.W_2, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.DW_2, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.W_3, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.DW_3, 0.0);

		previous.put(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES, new Tensor(2));
		previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, new IMatrix(6, 6));

		previous.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, false);

		previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, 0.0);
		previous.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, 0.0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(MLFOCMFixedSCSolidFilter.W_1, cv.get(MLFOCMFixedSCSolidFilter.W_1));
		previous.put(MLFOCMFixedSCSolidFilter.DW_1, cv.get(MLFOCMFixedSCSolidFilter.DW_1));
		previous.put(MLFOCMFixedSCSolidFilter.W_2, cv.get(MLFOCMFixedSCSolidFilter.W_2));
		previous.put(MLFOCMFixedSCSolidFilter.DW_2, cv.get(MLFOCMFixedSCSolidFilter.DW_2));
		previous.put(MLFOCMFixedSCSolidFilter.W_3, cv.get(MLFOCMFixedSCSolidFilter.W_3));
		previous.put(MLFOCMFixedSCSolidFilter.DW_3, cv.get(MLFOCMFixedSCSolidFilter.DW_3));
		previous.put(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES, cv.get(MLFOCMFixedSCSolidFilter.STRAIN_EIGENVALUES));
		previous.put(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX, cv.get(MLFOCMFixedSCSolidFilter.TRANSFORMATION_MATRIX));
		previous.put(MLFOCMFixedSCSolidFilter.IS_DAMAGE, cv.get(MLFOCMFixedSCSolidFilter.IS_DAMAGE));
		previous.put(MLFOCMFixedSCSolidFilter.KAPPA_1, cv.get(MLFOCMFixedSCSolidFilter.KAPPA_1));
		previous.put(MLFOCMFixedSCSolidFilter.KAPPA_2, cv.get(MLFOCMFixedSCSolidFilter.KAPPA_2));
		previous.put(MLFOCMFixedSCSolidFilter.KAPPA_3, cv.get(MLFOCMFixedSCSolidFilter.KAPPA_3));
		previous.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1, cv.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_1));
		previous.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2, cv.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_2));
		previous.put(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3, cv.get(MLFOCMFixedSCSolidFilter.LOADING_FUNCTION_3));
	}

}
