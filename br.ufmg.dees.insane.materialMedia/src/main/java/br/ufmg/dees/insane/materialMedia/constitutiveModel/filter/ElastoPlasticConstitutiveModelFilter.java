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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a unified constitutive model filter.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public abstract class ElastoPlasticConstitutiveModelFilter extends SLFConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The tolerance used to verify plastification. */
	
	private final double tol1 = 0.00001;
	private final double tol2 = 0.00000001;
	/** The number maximum of iteractions. */
	private final int maxIte = 1000;
	private boolean conv = false;

	public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
	public static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
	public static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
	public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
	public static final String STRESS_TENSOR = "STRESS_TENSOR";
	public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
	public static final String KAPPA = "KAPPA";
	public static final String ALPHA = "ALPHA"; // strain associated with the hardening/softening
	
	
	/** Constructs this Constitutive Model. */
	public ElastoPlasticConstitutiveModelFilter() {

	}

	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
	}

	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getComplianceTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return new Tensor(am.getComplianceTensor(mat.getPs()));
	}

	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutives variables.
	 * @return the secant tensor.
	 */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		return this.getElasticTensor(am, mat, cv);
	}

	/** Closest point projection algorithm.
	 * @param e strain vector
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @throws ReturnNotAchieved exception
	 */
	public void closestPointProjection(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws ReturnNotAchieved {
		// Simo and Hughes "Closest Point" Algorithm
		Tensor totalStrain = new Tensor(2);
		totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));

		// 1. - Initializing the variables
		int k = 0;
		Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
		IVector alpha = new IVector((IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
		double dGamma = 0.0;
		IVector q = null;
	
		do {
			// 2. - Checking the yielding condition and evaluating the residuals flow rule and the
			// hardening law
			// computing the elastic stresses
			Tensor elasticStrain = totalStrain.sub3(plasticStrain);
			Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
			Tensor sigma = elasticTensor.ijklDOTkl(elasticStrain);
			cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
			// computing hardening law
			q = this.getInternalVariables(am, mat, cv, previous);
			cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
			// computing the yielding condition
			double f = this.getLoadingFunction(am, mat, cv, previous);
			// computing the residual flow rule
			IVector r = this.getResidualPlasticFlow(am, mat, cv, previous);

			// checking the convergence of the process
			if (k == 0 && f <= tol1) {
				conv = true;
				break;
			} else {
				conv = false;
			}
			if (k > maxIte) {
				conv = false;
				throw new ReturnNotAchieved(" Closest Point ");
			}
			if (Math.abs(f) <= tol1 && r.norm() <= tol2) {
				conv = true;
				break;
			} else {
				conv = false;
			}

			// 3. Computing the elastic moduli and the tangent consistent moduli and the inverse of
			// [A] matrix
			IMatrix d = this.getModuliTangentConsistent(am, mat, cv, previous);
			IMatrix invA = this.getHeissianMatrix(d, am, mat, cv, previous);
			IMatrix a = invA.inverse();

			// 4. Computing the increment of consistency parameter
			IVector yieldGrad = this.getYieldGrad(am, mat, cv, previous);
			double aux1 = f - yieldGrad.dot(a.mul(r));
			double aux2 = yieldGrad.dot(a.mul(yieldGrad));
			double d2Gamma = aux1 / aux2;

			// 5. Obtain incremental plastic strains and internal variables
			IVector aux3 = yieldGrad.scale2(d2Gamma);
			IVector aux4 = r.add2(aux3);
			IVector aux5 = a.mul(aux4);
			IMatrix operator = this.getOperator(d, am, mat, cv, previous);
			IVector aux6 = operator.mul(aux5);

			Tensor plasticStrainsINC = this.getPlasticStrainsIncrements(aux6, am);
			IVector internalVariablesINC = this.getInternalVariblesIncrements(aux6, am);

			// 6. Updating the state variables and the consistency parameters
			plasticStrain = plasticStrain.add2(plasticStrainsINC);
			cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

			alpha = alpha.add2(internalVariablesINC);
			cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);

			dGamma += d2Gamma;
			cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);

			k++;
		} while (!conv);

		cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);
		cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

		double[] intvar = new double[3];
		intvar[0] = alpha.getElement(0);
		intvar[1] = q.getElement(0);
		intvar[2] = dGamma;
		IVector aux = new IVector(intvar);
		cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);


	} // end of "closest point" method
	
	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the value of yielding function.
	 */
	protected abstract double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of internal variables.
	 */
	protected abstract IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of residual flow.
	 */
	protected abstract IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of yielding grad.
	 */
	protected abstract IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of yielding grad.
	 */
	protected abstract IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param d matrix d.
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the algorithm operator.
	 */
	protected abstract IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param d matrix d.
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the algorithm operator.
	 */
	protected abstract IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param vector vector
	 * @param am am
	 * @return the plastic strains increments
	 */
	protected Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/**
	 * @param vector vector
	 * @param am am
	 * @return the plastic strains increments
	 */
	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/**
	 * @param vector vector
	 * @param cpm cpm
	 * @return the plastic strains increments
	 */
	protected Tensor getPlasticStrainsIncrements(IVector vector, ContinuousPointModel cpm) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}
	
	/**
	 * @param vector vector
	 * @param cpm cpm
	 * @return the plastic strains increments
	 */
	protected IVector getInternalVariblesIncrements(IVector vector, ContinuousPointModel cpm) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}
	
}

/**
 * @author Samuel Silva Penna
 * A class for a exception.
 */
final class ReturnNotAchieved extends Exception {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructor.
	 * @param message message
	 */
	ReturnNotAchieved(String message) {
		super("Return not achieved with the " + message + " algorithm");
	}

}