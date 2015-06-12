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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.returnMapping.ClosestPointProjection;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.returnMapping.ReturnMappingAlgorithm;
//import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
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
	
	//private final double tol1 = 0.00001;
	//private final double tol2 = 0.00000001;
	/** The number maximum of iteractions. */
	//private final int maxIte = 1000;
	//private boolean conv = false;
    private ReturnMappingAlgorithm returnMappingAlgorithm = new ClosestPointProjection();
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

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	  */
	public void getApex(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		}
	
	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of yielding grad.
	 */
	public abstract IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of yielding grad.
	 */
	public abstract IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the value of yielding function.
	 */
	public abstract double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of internal variables.
	 */
	public abstract IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of residual flow.
	 */
	public abstract IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of yielding grad.
	 */
	public abstract IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the vector of yielding grad.
	 */
	public abstract IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param d matrix d.
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the algorithm operator.
	 */
	public abstract IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param d matrix d.
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return the algorithm operator.
	 */
	public abstract IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

	/**
	 * @param vector vector
	 * @param am am
	 * @return the plastic strains increments
	 */
	public Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/**
	 * @param vector vector
	 * @param am am
	 * @return the plastic strains increments
	 */
	public IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}

	/**
	 * @param vector vector
	 * @param cpm cpm
	 * @return the plastic strains increments
	 */
	public Tensor getPlasticStrainsIncrements(IVector vector, ContinuousPointModel cpm) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}
	
	/**
	 * @param vector vector
	 * @param cpm cpm
	 * @return the plastic strains increments
	 */
	public IVector getInternalVariblesIncrements(IVector vector, ContinuousPointModel cpm) {
		throw new UnsupportedOperationException("Constitutive model not valid!");
	}
	
	/**
	  * @return the return mapping algorithm
	 */
	public ReturnMappingAlgorithm getReturnMappingAlgorithm() {
		return returnMappingAlgorithm;
	}
	
	/**
	 * @param returnMappingAlgorithm the returnMappingAlgorithm to set
	 */
	public void setReturnMappingAlgorithm(ReturnMappingAlgorithm returnMappingAlgorithm) {
		this.returnMappingAlgorithm = returnMappingAlgorithm;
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

