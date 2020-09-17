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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic damage model with two damage's surfaces.
 * @author Samuel Silva Penna
 * @since 24/11/2010
 */
public abstract class MlfBiDissipativeConstitutiveModelFilter extends MlfConstitutiveModelFilter implements Serializable {

  protected static final long serialVersionUID = 1L;

  // public static final String W_T = "WT";
  // public static final String W_C = "WC";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  public static final String LOADING_FUNCTION_T = "LOADING_FUNCTION_T";
  public static final String TOTAL_STRAIN_TENSOR = "TOTAL_STRAIN_TENSOR";
  public static final String STRESS_TENSOR = "STRESS_TENSOR";
  // public static final String ALPHA = "ALPHA";
  public static final String INELASTIC_STRAINS = "INELASTIC_STRAINS";
  public static final String INTERNAL_VARIABLES = "INTERNAL_VARIABLES";
  public static final String DUAL_INTERNAL_VARIABLES = "DUAL_INTERNAL_VARIABLES";
  public static final String INELASTIC_MULTIPLIER = "INELASTIC_MULTIPLIER";
  public static final String J_ACT = "J_ACT";

  /** The tolerance used to verify the convergence. */
  private final double tol = 0.00000001;
  /** The number maximum of iteractions. */
  private final int maxIte = 1000;
  private boolean conv = false;

  /** Constructs this Constitutive Model. */
  public MlfBiDissipativeConstitutiveModelFilter() {

  }

  /**
   * Multiple loading function algorithm.
   * @param e strain
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @throws NoReturnException exception.
   */
  public void multisurfaceClosestPointProjection(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws NoReturnException {
    // Simo and Hughes "Multisurface Closest Point" Algorithm (pags: 213,214 and 215)

    // Elastic Predictor
    // 1. Compute the elastic preditor:
    Tensor totalStrain = new Tensor(2);
    totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
    Tensor inelasticStrain = new Tensor((Tensor) previous.get(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS));
    Tensor elasticStrain = totalStrain.sub3(inelasticStrain);
    cv.put(MlfBiDissipativeConstitutiveModelFilter.STRAIN_TENSOR, elasticStrain);
    cv.put(MlfBiDissipativeConstitutiveModelFilter.TOTAL_STRAIN_TENSOR, totalStrain);
    int jact = this.getInelasticProcess(am, mat, cv, previous);
    cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);

    IVector q;
    IVector alpha;
    IVector dGamma;
    int k = 0;

    // 2. Check for inelastic process
    if (jact == 0) {
      // setting variables
      cv.put(MlfBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, (IVector) previous.get(MlfBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
      cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
      return;
    } else {
      // initializing variables
      inelasticStrain = new Tensor((Tensor) previous.get(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS));
      cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
      alpha = new IVector((IVector) previous.get(MlfBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES));
      cv.put(MlfBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);
      dGamma = new IVector(2);
      cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, dGamma);
    }

    Tensor stress = computeStressTensor(am, mat, cv, previous);
    cv.put(MlfiCmBiDissipativeDamageModelFilter.STRESS_TENSOR, stress);

    // General Multisurface Closest Point Projection Iteration
    do {
      // 3.Evaluate flow rule/hardening law residuals
      elasticStrain = totalStrain.sub3(inelasticStrain);
      cv.put(MlfBiDissipativeConstitutiveModelFilter.STRAIN_TENSOR, elasticStrain);

      // Tensor stress = this.getSecantTensor(am, mat, cv).ijklDOTkl(elasticStrain);
      stress = computeStressTensor(am, mat, cv, previous);
      cv.put(MlfiCmBiDissipativeDamageModelFilter.STRESS_TENSOR, stress);

      q = this.getDualInternalVariables(am, mat, cv, previous);
      IVector aux = q.add2((IVector) previous.get(MlfBiDissipativeConstitutiveModelFilter.DUAL_INTERNAL_VARIABLES));
      cv.put(MlfBiDissipativeConstitutiveModelFilter.DUAL_INTERNAL_VARIABLES, aux);

      IVector r = this.getResidualFlow(am, mat, cv, previous);

      // double fts = this.getTensionLoadingFunctionStress(am, mat, cv, previous);
      double ft = this.getTensionLoadingFunction(am, mat, cv, previous);
      double fc = this.getCompressionLoadingFunction(am, mat, cv, previous);

      // 4. Check convergence checking the convergence of the process
      if (k == 0 && ft <= tol && fc <= tol) {
        conv = true;
        break;
      } else {
        conv = false;
      }
      if (k > maxIte) {
        conv = false;
        throw new NoReturnException(" Multisurface Closest Point ");
      }

      if (jact == 1) {
        double norm = r.norm();
        if (Math.abs(ft) <= tol && norm <= tol) {
          conv = true;
          break;
        } else {
          conv = false;
        }
      }
      if (jact == 2) {
        double norm = r.norm();
        if (Math.abs(fc) <= tol && norm <= tol) {
          conv = true;
          break;
        } else {
          conv = false;
        }
      }
      if (jact == 3) {
        double norm = r.norm();
        if (Math.abs(ft) <= tol) {
          if (Math.abs(fc) <= tol) {
            if (norm <= tol) {
              conv = true;
              break;
            } else {
              conv = false;
            }
          } else {
            conv = false;
          }
        } else {
          conv = false;
        }
      }

      // 5. Compute elastic moduli and consistent tangent moduli
      IMatrix invA = this.getConsistentTangentModulus(am, mat, cv, previous);
      IMatrix a = invA.inverse();
      IMatrix g = this.getConsistencyParameterOperator(a, am, mat, cv, previous);
      IMatrix invG = g.inverse();

      // 6. Obtain increment to consistency parameter
      IVector lambda2 = getConsistencyParameterIncrement(invG, a, am, mat, cv, previous);
      IVector lmbtr = new IVector(lambda2.getSize());
      IVector lbd = (IVector) cv.get(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER);
      lmbtr = lbd.add2(lambda2);

      boolean inc = false;
      if (jact == 0) {
        inc = false;
      } else if (jact == 1) {
        if (lmbtr.getElement(0) < 0) {
          jact = 0;
          cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);
          inc = false;
        } else {
          inc = true;
        }
      } else if (jact == 2) {
        if (lmbtr.getElement(1) < 0) {
          jact = 0;
          cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);
          inc = false;
        } else {
          inc = true;
        }
      } else if (jact == 3) {
        if (lmbtr.getElement(0) < 0 && lmbtr.getElement(1) < 0) {
          jact = 0;
          cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);
          inc = false;
        } else if (lmbtr.getElement(0) > 0 && lmbtr.getElement(1) < 0) {
          jact = 1;
          cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);
          inc = true;
        } else if (lmbtr.getElement(0) < 0 && lmbtr.getElement(1) > 0) {
          jact = 2;
          cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);
          inc = true;
        } else if (lmbtr.getElement(0) > 0 && lmbtr.getElement(1) > 0) {
          jact = 3;
          cv.put(MlfBiDissipativeConstitutiveModelFilter.J_ACT, jact);
          inc = true;
        } else {
          inc = false;
        }
      }

      // 7. Obtaining incremetal plastic strains and internal variables
      if (inc) {
        IMatrix consMod = this.getConsistentModulus(am, mat, cv, previous);
        IMatrix derivatives = this.getFirstDerivatives(am, mat, cv, previous);

        IVector derT = new IVector(derivatives.getNumCol());
        IVector derC = new IVector(derivatives.getNumCol());
        if (jact == 1) {
          derivatives.getRow(0, derT);
        } else if (jact == 2) {
          derivatives.getRow(0, derC);
        } else if (jact == 3) {
          derivatives.getRow(0, derT);
          derivatives.getRow(1, derC);
        }

        IVector vT = new IVector(derT.getSize());
        IVector vC = new IVector(derC.getSize());
        if (jact == 1) {
          derT.scale2(lambda2.getElement(0));
          r.add(vT);
        } else if (jact == 2) {
          derC.scale2(lambda2.getElement(0));
          r.add(vC);
        } else if (jact == 3) {
          derT.scale2(lambda2.getElement(0));
          r.add(vT);
          derC.scale2(lambda2.getElement(1));
          r.add(vC);
        }

        IVector aux1 = a.mul(r);
        IVector aux2 = consMod.mul(aux1);

        // 8. Updating state variables and consistency parameter
        Tensor inelasticStrainsInc = this.getInelasticStrainsIncrements(aux2, am);
        IVector internalVariablesInc = this.getInternalVariblesIncrements(aux2, am);

        inelasticStrain.add(inelasticStrainsInc);
        cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);

        alpha.add(internalVariablesInc);
        cv.put(MlfBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);

        dGamma.add(lambda2);
        cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, dGamma);
      } else {
        cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_MULTIPLIER, lmbtr);
      }

      k++;
    } while (!conv);

    cv.put(MlfBiDissipativeConstitutiveModelFilter.INTERNAL_VARIABLES, alpha);
    cv.put(MlfBiDissipativeConstitutiveModelFilter.INELASTIC_STRAINS, inelasticStrain);
  }

  /**
   * getInelasticStrainsIncrements.
   * @param vector vector.
   * @param am am
   * @return tensor.
   */
  protected abstract Tensor getInelasticStrainsIncrements(IVector vector, AnalysisModel am);

  /**
   * getInternalVariblesIncrements.
   * @param vector vector.
   * @param am am
   * @return vector.
   */
  protected abstract IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am);

  /**
   * getTensionLoadingFunctionStress.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return value o loading function.
   */
  protected abstract double getTensionLoadingFunctionStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getTensionLoadingFunction.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return value o loading function.
   */
  protected abstract double getTensionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getCompressionLoadingFunction.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return value o loading function.
   */
  protected abstract double getCompressionLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getInelasticProcess.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return inelastic process.
   */
  protected abstract int getInelasticProcess(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getDualInternalVariables.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector.
   */
  protected abstract IVector getDualInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getResidualFlow.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return vector.
   */
  protected abstract IVector getResidualFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getConsistentTangentModulus.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix.
   */
  protected abstract IMatrix getConsistentTangentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getConsistencyParameterOperator.
   * @param a matrix
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix
   */
  protected abstract IMatrix getConsistencyParameterOperator(IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getConsistencyParameterIncrement.
   * @param invG matrix
   * @param a matrix
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix.
   */
  protected abstract IVector getConsistencyParameterIncrement(IMatrix invG, IMatrix a, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getConsistentModulus.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix.
   */
  protected abstract IMatrix getConsistentModulus(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * getFirstDerivatives.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix.
   */
  protected abstract IMatrix getFirstDerivatives(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * Returns the number internal variables.
   * @return the number internal variables
   */
  protected abstract int getNumberOfInternalVariables();

  /**
   * computeStressTensor.
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous pr
   * @return matrix.
   */
  protected abstract Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous);

  /**
   * NoReturnException.
   * @author Samuel Silva Penna No return class exception
   */
  final class NoReturnException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Constructor.
     * @param message message
     */
    NoReturnException(String message) {
      super("Return not achieved with the " + message + " algorithm");
    }

  }

}