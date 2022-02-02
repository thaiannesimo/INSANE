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
 * This class represents IMPLict-ECplicit algorithm for Finite Strain Elastoplastic Models.
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since 08/12/2021
 */

public class FiniteStrainImplex extends ReturnMappingAlgorithm {

  /** The tolerance used to verify plastic flow. */
  private final double tol = 0.00000001;
  /** The number maximum of iterations. */
  private final int maxIte = 1000;
  private boolean conv = false;

  /** Constructs this Return Mapping Algorithm. */
  public FiniteStrainImplex() {
  }

  
  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
  
    IMatrix gradStrain = am.getActiveGradDeformationTensor(e);
    IMatrix Be = gradStrain.mul2(gradStrain.transpose3());
    cv.put(ElastoPlasticConstitutiveModelFilter.CAUCHY_GREEN, Be);
    Tensor totalStrain = filter.getlogStrain(e, am, mat, cv);
    IVector strainVector = am.getActiveInternalVariablesVector(totalStrain.getTensor());
    Tensor tau = new Tensor(2);
    cv.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR, strainVector);
    
    // 1. - Initializing the variables
    int k = 0;
    Tensor plasticStrain = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    Tensor plasticStrainInc = new Tensor((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.DELTA_PLASTIC_STRAIN));
    IVector alpha = new IVector((IVector) previous.get(ElastoPlasticConstitutiveModelFilter.ALPHA));
    double dGamma =  (double) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER);
    IVector q = null;

    do {
      // 2. - Checking the yielding condition and evaluating the residuals flow
      // rule and the
      // hardening law
      // computing the elastic stresses
      Tensor elasticStrain = totalStrain.sub3(plasticStrain.sub3(plasticStrainInc));
      Tensor elasticTensor = filter.getElasticTensor(am, mat, cv);
      tau = elasticTensor.ijkldotkl(elasticStrain);
      cv.put(ElastoPlasticConstitutiveModelFilter.KIRCHHOFF_STRESS_TENSOR, tau);
      filter.getApex(am, mat, cv);
      // computing hardening law
      q = filter.getInternalVariables(am, mat, alpha, cv);
      cv.put(ElastoPlasticConstitutiveModelFilter.INTERNAL_VARIABLES, q);
      // computing the yielding condition
      double f = filter.getLoadingFunction(am, mat, cv, previous);
      // computing the residual flow rule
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
        throw new ReturnNotAchieved("IMPLEX");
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

      alpha = alpha.add2(aux4);
      cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);

      dGamma += d2Gamma;
      cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_MULTIPLIER, dGamma);
      
      k++;
    } while (!conv);
    Tensor sigma = tau.scale(1 / gradStrain.determinantLu());
    
    plasticStrainInc = plasticStrain.sub3((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    cv.put(ElastoPlasticConstitutiveModelFilter.DELTA_PLASTIC_STRAIN, plasticStrainInc);
    
    plasticStrainInc = plasticStrain.sub3((Tensor) previous.get(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN));
    cv.put(ElastoPlasticConstitutiveModelFilter.DELTA_PLASTIC_STRAIN, plasticStrainInc);
    cv.put(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR, sigma);
    cv.put(ElastoPlasticConstitutiveModelFilter.ALPHA, alpha);
    cv.put(ElastoPlasticConstitutiveModelFilter.PLASTIC_STRAIN, plasticStrain);
    
    double[] intvar = new double[3];
    intvar[0] = alpha.getElement(0);
    intvar[1] = q.getElement(0);
    intvar[2] = dGamma;
    IVector aux = new IVector(intvar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);

  } // end of "IMPLEX" method

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {   
  }

}

