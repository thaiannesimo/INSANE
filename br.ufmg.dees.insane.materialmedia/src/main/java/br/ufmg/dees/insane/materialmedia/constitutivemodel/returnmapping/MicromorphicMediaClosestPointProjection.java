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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import java.util.HashMap;

/**
 * This class represents Closest point projection algorithm for a Micromorphic Media Plane.
 * @author Aílton Cândido, Leandro Silva
 * @since 12/08/2021
 */
public class MicromorphicMediaClosestPointProjection extends ReturnMappingAlgorithm {

  /** The tolerance used to verify plastic flow. */
  private final double tol1 = 0.00001;
  private final double tol2 = 0.00000001;
  /** The number maximum of iterations. */
  private final int maxIte = 1000;
  private boolean conv = false;

  /** Constructs this Return Mapping Algorithm. */
  public MicromorphicMediaClosestPointProjection() {
  }

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
    // Simo and Hughes "Closest Point" Algorithm
    Tensor totalStrain = new Tensor(2,9);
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
      // 2. - Checking the yielding condition and evaluating the residuals flow rule and the hardening law computing the elastic stresses
      Tensor elasticStrain = totalStrain.sub3(plasticStrain);
      Tensor elasticTensor = filter.getElasticTensor(am, mat, cv);
      Tensor sigma = elasticTensor.ijkldotkl(elasticStrain);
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

      // 3. Computing the elastic moduli and the tangent consistent moduli and the inverse of [A] matrix
      IMatrix d = filter.getModuliTangentConsistent(am, mat, cv, previous);
      IMatrix invA = filter.getHeissianMatrix(d, am, mat, cv, previous);
      
      // It is limited to planar problems!
      IMatrix auxSub11 = new IMatrix(7, 7);
      invA.copySubMatrix(0, 0, 7, 7, 0, 0, auxSub11);

      IMatrix auxSub12 = new IMatrix(7, 1);
      invA.copySubMatrix(0, 8, 7, 1, 0, 0, auxSub12);

      IMatrix auxSub21 = new IMatrix(1, 7);
      invA.copySubMatrix(8, 0, 1, 7, 0, 0, auxSub21);

      IMatrix auxSub22 = new IMatrix(1, 1);
      invA.copySubMatrix(8, 8, 1, 1, 0, 0, auxSub22);
      
      IMatrix matrixAux1 = new IMatrix(8,8);
      matrixAux1.set(auxSub11, 0, 0);
      matrixAux1.set(auxSub12, 0, 7);
      matrixAux1.set(auxSub21, 7, 0);
      matrixAux1.set(auxSub22, 7, 7);
      
      IMatrix matrixAux2 = matrixAux1.inverse();
      
      auxSub11.setZero();
      matrixAux2.copySubMatrix(0, 0, 7, 7, 0, 0, auxSub11);

      auxSub12.setZero();
      matrixAux2.copySubMatrix(0, 7, 7, 1, 0, 0, auxSub12);

      auxSub21.setZero();
      matrixAux2.copySubMatrix(7, 0, 1, 7, 0, 0, auxSub21);

      auxSub22.setZero();
      matrixAux2.copySubMatrix(7, 7, 1, 1, 0, 0, auxSub22);
      
      IMatrix a = new IMatrix(9,9);
      
      a.set(auxSub11, 0, 0);
      a.set(auxSub12, 0, 8);
      a.set(auxSub21, 8, 0);
      a.set(auxSub22, 8, 8);   
      a.setRow(7, a.getRowInVectorForm(6));
      a.setColumn(7, a.getColumn(6));
      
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
      for (int i = 1; i <= 6; i++) {
        for (int j = 1; j <= 6; j++) {
          plasticStrain.setValue(i, j, plasticStrain.getValue(i, j) + plasticStrainsInc.getValue(i, j));
        }
      }      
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

}