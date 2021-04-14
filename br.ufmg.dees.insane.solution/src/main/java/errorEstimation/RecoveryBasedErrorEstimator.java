package errorEstimation;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing recovery based a-posteriori error estimators. The nodal
 * parameters of the recovered stresses {a} are the solution of the following
 * sustem: [A] {a} = {f}, where [A] is the coefficient matrix, {a} are the nodal
 * parameters of the recovered solution and {f} is the vector of independent
 * terms. See "A simple error estimator and adaptive procedure for practical
 * engineering analysis", by Zienkiewicz e Zhu (1987).
 * 
 * @author Gabriela Fonseca
 * @since October 2020
 */
public interface RecoveryBasedErrorEstimator {
  
  
  /**
   * Init the error calculation
   */
  public abstract void initError();

  /**
   * Returns the coefficients matrix for error calculation.
   */
  public abstract IMatrix getCoefficientsMatrix() throws Exception;

  /**
   * Returns the independent vector for error calculation.
   */
  public abstract IVector getIndependentVector() throws Exception ;

  /**
   * /** Returns the nodal parameters of the recovered stresses.
   */
  public abstract IVector getNodalParameters() throws Exception;

  /**
   * Returns the estimated error in the energy norm for Element "e"
   */
  public abstract double getElementEstimatedEnergyNormError(GFemElement e) throws Exception;

  /**
   * Returns the estimated error in the energy norm of the model
   */
  public abstract double getGlobalEstimatedEnergyNormError() throws Exception;

}
