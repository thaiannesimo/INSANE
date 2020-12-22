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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm.ReturnNotAchieved;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents Closest point projection algorithm.
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since 07/04/2015
 */
public class ClosestPointProjection extends ReturnMappingAlgorithm {

  /** The tolerance used to verify plastic flow. */
  private final double tol1 = 0.00001;
  private final double tol2 = 0.00000001;
  /** The number maximum of iterations. */
  private final int maxIte = 1000;
  private boolean conv = false;

  /** Constructs this Return Mapping Algorithm. */
  public ClosestPointProjection() {
  }

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
    // Simo and Hughes "Closest Point" Algorithm
    Tensor totalStrain = new Tensor(2);
    totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));

    // 1. - Initializing the variables
    int k = 0;
    Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    // cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN,
    // plasticStrain);
    IVector alpha = new IVector((IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
    // cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);
    double dGamma = 0.0;
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);
    IVector q = null;

    do {
      // 2. - Checking the yielding condition and evaluating the residuals flow
      // rule and the
      // hardening law
      // computing the elastic stresses    
      Tensor sigma = filter.getSigma(plasticStrain, am, e, mat, cv, previous);      
      cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
      //
      filter.getApex(am, mat, cv);
      // computing hardening law
      q = filter.getInternalVariables(am, mat, alpha, cv);
      cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
      // computing the yielding condition
      double f = filter.getLoadingFunction(am, mat, cv, previous);
      // computing the residual flow rule
      IVector r = filter.getResidualPlasticFlow(am, mat, cv, previous);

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

      // 3. Computing the elastic moduli and the tangent consistent moduli and
      // the inverse of
      // [A] matrix
      IMatrix d = filter.getModuliTangentConsistent(am, mat, cv, previous);
      IMatrix invA = filter.getHeissianMatrix(d, am, mat, cv, previous);
      IMatrix a = invA.inverse();

      // 4. Computing the increment of consistency parameter
      IVector yieldGrad = filter.getYieldGrad(am, mat, cv, previous);
      double aux1 = f - yieldGrad.dot(a.mul(r));
      double aux2 = yieldGrad.dot(a.mul(yieldGrad));
      double d2Gamma = aux1 / aux2;

      // 5. Obtain incremental plastic strains and internal variables
      IVector aux3 = yieldGrad.scale2(d2Gamma);
      IVector aux4 = r.add2(aux3);
      IVector aux5 = a.mul(aux4);
      IMatrix operator = filter.getOperator(d, am, mat, cv, previous);
      IVector aux6 = operator.mul(aux5);

      Tensor plasticStrainsInc = filter.getPlasticStrainsIncrements(aux6, am);
      IVector internalVariablesInc = filter.getInternalVariblesIncrements(aux6, am);

      // 6. Updating the state variables and the consistency parameters
      plasticStrain = plasticStrain.add2(plasticStrainsInc);
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

      alpha = alpha.add2(internalVariablesInc);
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

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
  // Simo and Hughes "Closest Point" Algorithm
    IMatrix gradStrain = cpm.getActiveGradDeformationTensor(e);
    IMatrix Be = gradStrain.mul2(gradStrain.transpose3());
    cv.put(ElastoPlasticConstitutiveModelFilter.CAUCHY_GREEN, Be);
    Tensor totalStrain = filter.getlogStrain(e, cpm, mat, cv);
    IVector strainVector = cpm.getActiveInternalVariablesVector(totalStrain.getTensor());
    Tensor tau = new Tensor(2);
    cv.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR, strainVector);
    // 1. - Initializing the variables
    int k = 0;
    Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    IVector alpha = new IVector((IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
    double dGamma = 0.0;
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);
    IVector q = null;
    do {
      // 2. - Checking the yielding condition and evaluating the residuals flow
      // rule and the
      // hardening law
      // computing the elastic stresses
      Tensor elasticStrain = totalStrain.sub3(plasticStrain);
      Tensor elasticTensor = filter.getElasticTensor(cpm, mat, cv);
      tau = elasticTensor.ijkldotkl(elasticStrain);
      cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, tau);
      // computing hardening law
      q = filter.getInternalVariables(cpm, mat, alpha, cv);
      cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
      // computing the yielding condition
      double f = filter.getLoadingFunction(cpm, mat, cv, previous);
      // computing the residual flow rule
      IVector r = filter.getResidualPlasticFlow(cpm, mat, cv, previous);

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

      // 3. Computing the elastic moduli and the tangent consistent moduli and
      // the inverse of
      // [A] matrix
      IMatrix d = filter.getModuliTangentConsistent(cpm, mat, cv, previous);
      IMatrix invA = filter.getHeissianMatrix(d, cpm, mat, cv, previous);
      IMatrix a = invA.inverse();

      // 4. Computing the increment of consistency parameter
      IVector yieldGrad = filter.getYieldGrad(cpm, mat, cv, previous);
      double aux1 = f - yieldGrad.dot(a.mul(r));
      double aux2 = yieldGrad.dot(a.mul(yieldGrad));
      double d2Gamma = aux1 / aux2;

      // 5. Obtain incremental plastic strains and internal variables
      IVector aux3 = yieldGrad.scale2(d2Gamma);
      IVector aux4 = r.add2(aux3);
      IVector aux5 = a.mul(aux4);
      IMatrix operator = filter.getOperator(d, cpm, mat, cv, previous);
      IVector aux6 = operator.mul(aux5);

      Tensor plasticStrainsInc = filter.getPlasticStrainsIncrements(aux6, cpm);
      IVector internalVariablesInc = filter.getInternalVariblesIncrements(aux6, cpm);

      // 6. Updating the state variables and the consistency parameters
      plasticStrain = plasticStrain.add2(plasticStrainsInc);
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

      alpha = alpha.add2(internalVariablesInc);
      cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);

      dGamma += d2Gamma;
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);

      k++;
    } while (!conv);
    Tensor sigma = tau.scale(1 / gradStrain.determinantLu());
    cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
    cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

    double[] intvar = new double[3];
    intvar[0] = alpha.getElement(0);
    intvar[1] = q.getElement(0);
    intvar[2] = dGamma;
    IVector aux = new IVector(intvar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
    
  }

 
}