package br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents Closest point projection algorithm for Finite Strain Elastoplastic Models.
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since 07/09/2020
 */
public class FiniteStrainClosestPointProjection extends ReturnMappingAlgorithm {

  /** The tolerance used to verify plastic flow. */
  private final double tol1 = 0.00001;
  private final double tol2 = 0.00000001;
  /** The number maximum of iterations. */
  private final int maxIte = 1000;
  private boolean conv = false;

  /** Constructs this Return Mapping Algorithm. */
  public FiniteStrainClosestPointProjection() {
  }

  @Override
  public void returnMappingAlgorithm(IVector e, ElastoPlasticConstitutiveModelFilter filter, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous)
      throws ReturnNotAchieved {
  
    IMatrix gradStrain = am.getActiveGradDeformationTensor(e);
    IMatrix Be = gradStrain.mul2(gradStrain.transpose3());
    cv.put(ElastoPlasticConstitutiveModelFilter.CAUCHY_GREEN, Be);
    /*IMatrix auxX = Be.scale2(1.0);;
    auxX.trim(2, 2);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(auxX);
    IMatrix values = ievd.getD();

    Tensor strainEigenvalues = new Tensor(2);
    strainEigenvalues.setTensor(values);
    cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(ievd.getV());
    eigenvectors.transpose();
    IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
    cv.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);*/
    Tensor totalStrain = filter.getlogStrain(e, am, mat, cv);
    IVector strainVector = am.getActiveInternalVariablesVector(totalStrain.getTensor());
    cv.put(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR, strainVector);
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
      Tensor elasticStrain = totalStrain.sub3(plasticStrain);
      Tensor elasticTensor = filter.getElasticTensor(am, mat, cv);
      Tensor tau = elasticTensor.ijkldotkl(elasticStrain);
      cv.put(ElastoPlasticConstitutiveModelFilter.KIRCHHOFF_STRESS_TENSOR, tau);
      Tensor sigma = tau.scale(1 / gradStrain.determinantLu());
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

}
