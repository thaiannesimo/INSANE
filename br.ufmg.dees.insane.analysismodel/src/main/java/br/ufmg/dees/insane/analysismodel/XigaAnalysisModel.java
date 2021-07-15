package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public interface XigaAnalysisModel {
  
    /**
     * Returns Internal Variables Operator.
     * @param dG IMatrix
     * @param d2 IMatrix
     * @param n IMatrix
     * @param c IMatrix
     * @return Internal Variables Operator
     */
    public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c);

    /**
     * Returns Jacobian Transformation.
     * @param dl IMatrix
     * @param cN IMatrix
     * @return Jacobian Transformation
     */
    public double getJacobianTransformation(IMatrix dl, IMatrix cN);

    /**
     * Returns Integration Factor.
     * @param n IVector
     * @param cN IMatrix
     * @param gps GeometricProperties
     * @return Integration Factor
     */
    public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps);

    /**
     * Returns Transformation Matrix.
     * @param dl IMatrix
     * @param cN IMatrix
     * @return Transformation Matrix
     */
    public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN);

    /**
     * Returns State Variables Operator.
     * @param d IMatrix
     * @param n IMatrix
     * @param c IMatrix
     * @return State Variables Operator
     */
    public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c);

}
