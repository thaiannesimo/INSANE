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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ClosestPointProjection;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
//import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model filter.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public abstract class ElastoPlasticConstitutiveModelFilter extends SlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  private ReturnMappingAlgorithm returnMappingAlgorithm;
  public static final String LOADING_FUNCTION = "LOADING_FUNCTION";
  public static final String PLASTIC_MULTIPLIER = "PLASTIC_MULTIPLIER";
  public static final String PLASTIC_STRAIN = "PLASTIC_STRAIN";
  public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
  public static final String STRESS_TENSOR = "STRESS_TENSOR";
  public static final String KIRCHHOFF_STRESS_TENSOR = "KIRCHHOFF_STRESS_TENSOR";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  public static final String CAUCHY_GREEN = "CAUCHY_GREEN";
  public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
  public static final String KAPPA = "KAPPA";
  public static final String ALPHA = "ALPHA"; // strain associated with the hardening/softening
  public static final String J_ACT = "J_ACT";
  public static final String DUAL_INTERNAL_VARIABLES = "DUAL_INTERNAL_VARIABLES";
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";
  public static final String PHI = "PHI";  
  public static final String PHI_X = "PHI_X";  
  public static final String PHI_Y = "PHI_Y";  
  public static final String DELTA_PHI = "DELTA_PHI";  
  public static final String G_PHI = "G_PHI";  
  public static final String G_P_PHI = "G_P_PHI";  
  public static final String Y_MAX = "Y_MAX";  
  public static final String Y_PLASTIC_MAX = "Y_PLASTIC_MAX";  
  public static final String Y = "Y";  
  public static final String PSI_0 = "PSI_0";  
  public static final double ZERO = 0.00000000001;

  /** Constructs this Constitutive Model. */
  public ElastoPlasticConstitutiveModelFilter() {
    this.returnMappingAlgorithm = new ClosestPointProjection();
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.getReturnMappingAlgorithm().returnMappingAlgorithm(e, this, am, mat, cv, previous);
  }
  
  @Override
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
<<<<<<< HEAD
    this.getReturnMappingAlgorithm().returnMappingAlgorithm(e, this, cpm, mat, cv, previous);
=======
   // this.getReturnMappingAlgorithm().returnMappingAlgorithm(e, this, cpm, mat, cv, previous);
>>>>>>> branch 'GFEM_SHELL_MODEL' of https://git.insane.dees.ufmg.br/insane/insane.git
  }
  
  public double getEffectivePlasticWork(HashMap<Object, Object> cv, Material mat) {
    return mat.getMaterialValues(PhaseFieldGeneralMaterial.W_0);
  }
  
  /**
   * getElasticTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
  }
  
  /**
   * getElasticTensor.
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    return new Tensor(cpm.getDualInternalVariablesOperatorTensor(mat.getPs()));
  }

  /** This methods calculates sigma trial for the return algorithm.
   * @param filter the constitutive model filter.
   * @param am analysis model.
   * @param e strain vector.
   * @param mat material
   * @param cv constitutive variables (current).
   * @param previous contitutive variables (previous).
   * @return
   */
  public Tensor getSigma(Tensor plasticStrain, AnalysisModel am, IVector e, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor totalStrain = new Tensor(2);
    totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
    Tensor elasticStrain = totalStrain.sub3(plasticStrain);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor sigma = elasticTensor.ijkldotkl(elasticStrain);
    return sigma;
  }
  
  /**
   * getComplianceTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getComplianceTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return new Tensor(am.getComplianceTensor(mat.getPs()));
  }
  
  /**
   * getComplianceTensor.
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getComplianceTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    return new Tensor(cpm.getComplianceTensor(mat.getPs()));
  }

  /**
   * getSecantTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return this.getElasticTensor(am, mat, cv);
  }
  
  /**
   * getElasticTensor.
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    return this.getElasticTensor(cpm, mat, cv);
  }

  /**
   * getApex.
   * @param am am
   * @param mat mat
   * @param cv cv
   */
  public void getApex(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
  }

  /**
   * getYieldGradStress.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public abstract IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getYieldGradStress.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public IVector getYieldGradStress(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }
  
  /**
   * getYieldGradInternalVar.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public abstract IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getYieldGradInternalVar.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public IVector getYieldGradInternalVar(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  
  /**
   * getLoadingFunction.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the value of yielding function.
   */
  public abstract double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getLoadingFunction.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the value of yielding function.
   */
  public double getLoadingFunction(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  
  /**
   * getInternalVariables.
   * @param am am
   * @param mat mat
   * @param alpha alpha
   * @param cv cv
   * @return the vector of internal variables.
   */
  public abstract IVector getInternalVariables(AnalysisModel am, Material mat, IVector alpha, HashMap<Object, Object> cv);

  /**
   * getInternalVariables.
   * @param cpm cpm
   * @param mat mat
   * @param alpha alpha
   * @param cv cv
   * @return the vector of internal variables.
   */
  public IVector getInternalVariables(ContinuousPointModel cpm, Material mat, IVector alpha, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }
  
  /**
   * getResidualPlasticFlow.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of residual flow.
   */
  public abstract IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getResidualPlasticFlow.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of residual flow.
   */
  public IVector getResidualPlasticFlow(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }
  
  /**
   * getYieldGrad.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public abstract IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getYieldGrad.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public IVector getYieldGrad(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }
  
  /**
   * getModuliTangentConsistent.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public abstract IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getModuliTangentConsistent.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the vector of yielding grad.
   */
  public IMatrix getModuliTangentConsistent(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * getP.
   * 
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return The Algor mod matrix.
   */
  public IMatrix getP(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }
  
  /**
   * getTangentConsistent.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return the algorithm operator.
   */
  public Tensor getTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor algorMod = new Tensor(4);
    if (((Double) cv.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER)) != 0.0) {

      Tensor p = new Tensor(4);
      IMatrix aux1 = (IMatrix) (this.getP(am, mat, cv).inverse());
      p = am.expandToTensor(aux1);

      double alpha = ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.ALPHA)).getElement(0);
      double h = ((Hardenable) mat).getInelasticModulus(alpha);

      Tensor n = this.getInelasticGrad(am, mat, cv).scale2(Math.sqrt(2.0 / 3.0));

      Tensor aux2 = n.ijdotij(p.ijkldotkl(n));
      double a = -1.0 / (aux2.getElement(0, 0) + 2.0 * h / 3.0);
      Tensor aux3 = (p.ijkldotkl(n)).ijveckl(p.ijkldotkl(n));
      algorMod = p.add2(aux3.scale2(a));
    }

    return algorMod;
  }

  /**
   * getHeissianMatrix.
   * @param d d
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return h matrix
   */
  public abstract IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getHeissianMatrix.
   * @param d d
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous previous
   * @return h matrix
   */
  public IMatrix getHeissianMatrix(IMatrix d, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * getOperator.
   * @param d matrix d.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the algorithm operator.
   */
  public abstract IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getOperator.
   * @param d matrix d.
   * @param cpm cpm
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return the algorithm operator.
   */
  public IMatrix getOperator(IMatrix d, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Returns the plastic strains increments.
   * @param vector vector
   * @param am am
   * @return the plastic strains increments
   */
  public Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Returns the plastic strains increments.
   * @param vector vector
   * @param cpm cpm
   * @return the plastic strains increments
   */
  public Tensor getPlasticStrainsIncrements(IVector vector, ContinuousPointModel cpm) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Returns the internal variables increments.
   * @param vector vector
   * @param am am
   * @return the internal variables increments
   */
  public IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Returns the internal variable increments.
   * @param vector vector
   * @param cpm cpm
   * @return the internal variable increments
   */
  public IVector getInternalVariblesIncrements(IVector vector, ContinuousPointModel cpm) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }
  
  /**
   * Returns the log strain tensor.
   * @param vector vector
   * @param cpm cpm
   * @return the the log strain tensor
   */
  public Tensor getlogStrain(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    IMatrix Be = (IMatrix) cv.get(ElastoPlasticConstitutiveModelFilter.CAUCHY_GREEN);
    Tensor LS = new Tensor(2);
    LS.setElement(0, 0, Math.log(Be.getElement(0, 0))/2);
    LS.setElement(0, 1, Math.log(1 + Be.getElement(0, 1))/2);
    LS.setElement(0, 2, Math.log(1 + Be.getElement(0, 2))/2);
    LS.setElement(1, 0, Math.log(1 + Be.getElement(1, 0))/2);
    LS.setElement(1, 1, Math.log(Be.getElement(1, 1))/2);
    LS.setElement(1, 2, Math.log(1 + Be.getElement(1, 2))/2);
    LS.setElement(2, 0, Math.log(1 + Be.getElement(2, 0))/2);
    LS.setElement(2, 1, Math.log(1 + Be.getElement(2, 1))/2);
    LS.setElement(2, 2, Math.log(Be.getElement(2, 2))/2);
   
    return LS;
  }
  
  /**
   * Returns the log strain tensor.
   * @param vector vector
   * @param am am
   * @return the the log strain tensor
   */
  public Tensor getlogStrain(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix Be = (IMatrix) cv.get(ElastoPlasticConstitutiveModelFilter.CAUCHY_GREEN);
    Tensor LS = new Tensor(2);
    LS.setElement(0, 0, Math.log(Be.getElement(0, 0))/2);
    LS.setElement(0, 1, Math.log(1 + Be.getElement(0, 1))/2);
    LS.setElement(0, 2, Math.log(1 + Be.getElement(0, 2))/2);
    LS.setElement(1, 0, Math.log(1 + Be.getElement(1, 0))/2);
    LS.setElement(1, 1, Math.log(Be.getElement(1, 1))/2);
    LS.setElement(1, 2, Math.log(1 + Be.getElement(1, 2))/2);
    LS.setElement(2, 0, Math.log(1 + Be.getElement(2, 0))/2);
    LS.setElement(2, 1, Math.log(1 + Be.getElement(2, 1))/2);
    LS.setElement(2, 2, Math.log(Be.getElement(2, 2))/2);
   
    return LS;
  }
  
  /**
   * Returns the return mapping algorithm.
   * @return the return mapping algorithm
   */
  public ReturnMappingAlgorithm getReturnMappingAlgorithm() {
    return returnMappingAlgorithm;
  }

  /**
   * Sets the return mapping algorithm.
   * @param returnMappingAlgorithm the returnMappingAlgorithm to set
   */
  public void setReturnMappingAlgorithm(ReturnMappingAlgorithm returnMappingAlgorithm) {
    this.returnMappingAlgorithm = returnMappingAlgorithm;
  }

  /**
   * ReturnNotAchieved.
   * @author Samuel Silva Penna A class for a exception.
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
  
}