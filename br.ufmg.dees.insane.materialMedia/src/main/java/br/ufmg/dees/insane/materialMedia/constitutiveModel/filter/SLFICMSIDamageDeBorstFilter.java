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
import br.ufmg.dees.insane.materialMedia.material.Damagable;
import br.ufmg.dees.insane.materialMedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.eigenvalueSolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionFunction.DistributionFunction;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 25/05/2010
 */
public class SLFICMSIDamageDeBorstFilter extends IsotropicConstitutiveModelFilter implements NonLocalApproach, Serializable {

	private static final long serialVersionUID = 1L;

	public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

	public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

	public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

	/** Constructs this Constitutive Model. */
	public SLFICMSIDamageDeBorstFilter() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
		Tensor strains = new Tensor(((Tensor) cv.get(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR)));
		Tensor m = new Tensor(elasticTensor.ijklDOTkl(strains));
		m.scale(-1.0);
		return m;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor strainEigenvalues = this.getPositiveStrainsEigenvalues((Tensor) cv.get(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES));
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
		double dwdk = ((Double) cv.get(SLFICMSIDamageDeBorstFilter.TDAMAGE));
		h.setElement(0, 0, dwdk);
		return h;
	}

	/**
	 * @param strainTensor strain
	 * @return eqv strain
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

	/**
	 * @param strainEigenvalues ev
	 * @return tensor
	 */
	private Tensor getPositiveStrainsEigenvalues(Tensor strainEigenvalues) {
		Tensor aux = new Tensor(2);
		for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
			for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
				double v = strainEigenvalues.getElement(i, j);
				if (v > 0) {
					aux.setElement(i, j, v);
				} else {
					aux.setElement(i, j, 0.0);
				}
			}
		}
		return aux;
	}

	/** {@inheritDoc} */
	public void updateConstitutivesVariables(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		if (cv.containsKey(Degeneration.NON_LOCAL_VARIABLE)) {
			this.nonLocalModel(el, am, mat, cv, previous);
		} else {
			this.localModel(el, am, mat, cv, previous);
		}
	}

	/** {@inheritDoc} */
	public void nonLocalModel(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		computeNonLocalVariables(e, am, mat, cv, previous);
		double eqvs = (Double) cv.get(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN);

		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, strainTensor);

		Tensor strainEigenvalues = new Tensor(2);
		IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
		IMatrix values = r3.getD();
		strainEigenvalues.setTensor(values);
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICMSIDamageDeBorstFilter.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICMSIDamageDeBorstFilter.KAPPA, eqvs);
		} else {
			cv.put(SLFICMSIDamageDeBorstFilter.KAPPA, preMaxStrain);
		}
		this.unLoadLaw(e, am, mat, cv, previous);
	}

	/** {@inheritDoc} */
	public void localModel(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, strainTensor);

		Tensor strainEigenvalues = new Tensor(2);
		IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
		IMatrix values = r3.getD();
		strainEigenvalues.setTensor(values);
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);

		double eqvs = this.getEquivalentStrain(strainEigenvalues);
		cv.put(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN, eqvs);

		// Computing the historical variable.
		double preMaxStrain = (Double) previous.get(SLFICMSIDamageDeBorstFilter.KAPPA);
		if (preMaxStrain <= eqvs) {
			cv.put(SLFICMSIDamageDeBorstFilter.KAPPA, eqvs);
		} else {
			cv.put(SLFICMSIDamageDeBorstFilter.KAPPA, preMaxStrain);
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
		double curEQVStrain = (Double) cv.get(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN);
		double curSDAMAGE = (Double) cv.get(SLFICMSIDamageDeBorstFilter.SDAMAGE);
		double curTDAMAGE = (Double) cv.get(SLFICMSIDamageDeBorstFilter.TDAMAGE);
		double prevSDAMAGE = (Double) previous.get(SLFICMSIDamageDeBorstFilter.SDAMAGE);

		double k0 = mat.getMaterialValues(ExponentialSoftening.KAPPA_0);
		double kcur = (Double) cv.get(SLFICMSIDamageDeBorstFilter.KAPPA);
		double kprev = (Double) previous.get(SLFICMSIDamageDeBorstFilter.KAPPA);

		double f = curEQVStrain - kcur;
		double kp = kcur - kprev;
		double fp = f - ((Double) previous.get(SLFICMSIDamageDeBorstFilter.LOADING_FUNCTION));

		if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
			// Elastic behavior
			curSDAMAGE = 0.0;
			curTDAMAGE = 0.0;
		} else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
			// Loading with damage
			curSDAMAGE = ((Damagable) mat).getDamageS(curEQVStrain);
			curTDAMAGE = ((Damagable) mat).getDamageT(curEQVStrain);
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

		cv.put(SLFICMSIDamageDeBorstFilter.LOADING_FUNCTION, f);
		cv.put(SLFICMSIDamageDeBorstFilter.SDAMAGE, curSDAMAGE);
		cv.put(SLFICMSIDamageDeBorstFilter.TDAMAGE, curTDAMAGE);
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
		previous.put(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN, new Double(0.0));
		previous.put(SLFICMSIDamageDeBorstFilter.SDAMAGE, new Double(0.0));
		previous.put(SLFICMSIDamageDeBorstFilter.TDAMAGE, new Double(0.0));
		Tensor strp = new Tensor(2);
		previous.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, strp);
		Tensor evP = new Tensor(2);
		previous.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, evP);

		previous.put(SLFICMSIDamageDeBorstFilter.LOADING_FUNCTION, new Double(0.0));
		double k0 = mat.getMaterialValues(Damagable.KAPPA_0);
		previous.put(SLFICMSIDamageDeBorstFilter.KAPPA, k0);

		cv.put(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN, new Double(0.0));
		cv.put(SLFICMSIDamageDeBorstFilter.SDAMAGE, new Double(0.0));
		cv.put(SLFICMSIDamageDeBorstFilter.TDAMAGE, new Double(0.0));
		Tensor strcv = new Tensor(2);
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, strcv);
		Tensor evC = new Tensor(2);
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, evC);

		cv.put(SLFICMSIDamageDeBorstFilter.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFICMSIDamageDeBorstFilter.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN, cv.get(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN));
		previous.put(SLFICMSIDamageDeBorstFilter.SDAMAGE, cv.get(SLFICMSIDamageDeBorstFilter.SDAMAGE));
		previous.put(SLFICMSIDamageDeBorstFilter.TDAMAGE, cv.get(SLFICMSIDamageDeBorstFilter.TDAMAGE));
		previous.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, cv.get(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR));
		previous.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, cv.get(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES));
		previous.put(SLFICMSIDamageDeBorstFilter.LOADING_FUNCTION, cv.get(SLFICMSIDamageDeBorstFilter.LOADING_FUNCTION));
		previous.put(SLFICMSIDamageDeBorstFilter.KAPPA, cv.get(SLFICMSIDamageDeBorstFilter.KAPPA));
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
	 * @return vector
	 */
	@SuppressWarnings("unchecked")
	public IVector computeNonLocalVariables2(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
		ArrayList<Object> values = new ArrayList<Object>();
		ArrayList<Object> weights = new ArrayList<Object>();
		ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
		for (int i = 0; i < degenerations.size(); i++) {
			Degeneration dg = degenerations.get(i);
			points.add(i, dg.getRepresentation().getCartesianCoords());

			IVector v = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.NON_LOCAL_VARIABLE);
			IMatrix aux = am.getActiveInternalVariablesTensor(v);
			aux.trim(2, 2);
			IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(aux);
			Tensor temp = new Tensor(2);
			temp.setTensor(r3.getD());

			double eqvs = this.getEquivalentStrain(temp);
			double[] vect = new double[1];
			vect[0] = eqvs;
			IVector nlv = new IVector(vect);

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

		cv.put(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN, enl.getElement(0));

		// Tensor strainTensor = new Tensor(2);
		// strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
		// cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, strainTensor);
		//
		// IMatrix aux = new IMatrix(strainTensor.getTensor());
		// aux.trim(2, 2);
		// IEigenvalueDecomposition r4 = new IEigenvalueDecomposition(aux);
		// Tensor strainEigenvalues = new Tensor(2);
		// strainEigenvalues.setTensor(r4.getD());
		//
		// cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);

		return enl;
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

		IMatrix aux = am.getActiveInternalVariablesTensor(e);
		aux.trim(2, 2);
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
		IMatrix eigenvalues = ievd.getD();

		Tensor strainEigenvalues = new Tensor(2);
		strainEigenvalues.setTensor(eigenvalues);
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_EIGENVALUES, strainEigenvalues);
		IMatrix ev = new IMatrix(ievd.getV());
		ev.transpose();

		Tensor strainTensor = new Tensor(2);
		strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
		cv.put(SLFICMSIDamageDeBorstFilter.STRAIN_TENSOR, strainTensor);

		IMatrix aux2 = am.getActiveInternalVariablesTensor(enl);
		aux2.trim(2, 2);
		IEigenvalueDecomposition aux3 = new IEigenvalueDecomposition(aux2);
		IMatrix aux4 = aux3.getD();
		Tensor aux5 = new Tensor(2);
		aux5.setTensor(aux4);
		double eqvStrain = 0.0;
		eqvStrain = this.getEquivalentStrain(aux5);
		double[] vec = new double[1];
		vec[0] = eqvStrain;
		IVector res = new IVector(vec);

		cv.put(SLFICMSIDamageDeBorstFilter.EQUIVALENT_STRAIN, res.getElement(0));

		return enl;
	}

}
