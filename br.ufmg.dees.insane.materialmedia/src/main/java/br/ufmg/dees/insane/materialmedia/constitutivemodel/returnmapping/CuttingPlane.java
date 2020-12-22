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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents Cutting Plane algorithm.
 * @author Danilo Bento Oliveira
 * @since 07/04/2015
 */
public class CuttingPlane extends ReturnMappingAlgorithm {

  /** The tolerance used to verify plastification. */

  private final double tol = 0.00000001;
  /** The number maximum of iteractions. */
  private final int maxIte = 1000;
  private boolean conv = false;

  /** Constructs this Return Mapping Algorithm. */

  public CuttingPlane() {
  }

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
    // Simo and Hughes "Cutting Plane" Algorithm p�g. 149.
    Tensor totalStrain = new Tensor(2);
    totalStrain.setTensor(am.getActiveInternalVariablesTensor(e));
    
    // 1. - Initializing the variables
    int k = 0;
    Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    IVector alpha = new IVector((IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
    double dGamma = 0.0;
    IVector q = null;

    do {
      // 2. - Compute stresses, hardening moduli, and yield function
      Tensor elasticStrain = totalStrain.sub3(plasticStrain);
      Tensor elasticTensor = filter.getElasticTensor(am, mat, cv);
      Tensor sigma = elasticTensor.ijkldotkl(elasticStrain);
      cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
      // computing hardening law
      q = filter.getInternalVariables(am, mat, alpha, cv);
      cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
      // computing the yielding condition
      double f = filter.getLoadingFunction(am, mat, cv, previous);
      // select the correct return in Drucker-Prager Model
      filter.getApex(am, mat, cv);
      // checking the convergence of the process
      if (k == 0 && f <= tol) {
        conv = true;
        break;
      }
      if (k > 0 && Math.abs(f) <= tol) {
        break;
      } else {
        conv = false;
      }
      if (k > maxIte) {
        conv = false;
        throw new ReturnNotAchieved("Cutting-Plane");
      }

      // 3. Compute increment to plastic consistency parameter
      IMatrix d = filter.getModuliTangentConsistent(am, mat, cv, previous);
      IMatrix compliance = am.getDualInternalVariablesOperator(mat.getPs());
      IVector yieldGradStress = filter.getYieldGradStress(am, mat, cv, previous);
      IVector yieldGradInternalVar = filter.getYieldGradInternalVar(am, mat, cv, previous);
      double aux1 = yieldGradStress.dot(compliance.mul(yieldGradStress));
      double aux2 = yieldGradInternalVar.dot(d.mul(yieldGradInternalVar));
      double d2Gamma = f / (aux1 + aux2);
      IVector aux3 = yieldGradStress.scale2(d2Gamma);
      IVector aux4 = yieldGradInternalVar.scale2(d2Gamma);
      
      // 4. Update state variables and consistency parameter
      Tensor plasticStrainsInc = filter.getPlasticStrainsIncrements(aux3, am);
      plasticStrain = plasticStrain.add2(plasticStrainsInc);
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

      // IVector internalVariablesINC =
      // filter.getInternalVariblesIncrements(aux4, am);
      // IVector internalVariablesINC =
      // filter.getInternalVariblesIncrements(aux4, am);
      // alpha = alpha.add2(internalVariablesINC);
      alpha = alpha.add2(aux4);
      cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);

      dGamma += d2Gamma;
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);

      k++;
    } while (!conv);

    cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);

    double[] intvar = new double[3];
    intvar[0] = alpha.getElement(0);
    intvar[1] = q.getElement(0);
    intvar[2] = dGamma;
    IVector aux = new IVector(intvar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

  } // end of "cutting plane" method

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
        
  }

}