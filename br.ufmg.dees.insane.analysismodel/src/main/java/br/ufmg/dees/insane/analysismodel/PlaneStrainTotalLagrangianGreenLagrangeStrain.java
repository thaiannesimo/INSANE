/**
 * 
 */
package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Lapo Gori
 * @since november 2020
 *
 */
public class PlaneStrainTotalLagrangianGreenLagrangeStrain extends PlaneStrain {

	private static final long serialVersionUID = 1L;

	public PlaneStrainTotalLagrangianGreenLagrangeStrain() {}

	@Override
	public String getLabel() {
		return "PlaneStrainTotalLagrangianGreenLagrangeStrain";
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = { "E_xx", "E_yy", "2_E_xy" };
		return dLabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "S_xx", "S_yy", "S_xy" };
		return dLabels;
	}

	/**
	 * It provides the operator that, once multiplied with the increment of the 
	 * field variables, returns the increment of the internal variable, that is the 
	 * increment of the Green-Lagrange strain tensor. It emphasized that this operator 
	 * doesn't return the Green-Lagrange strain tensor once multiplies with the 
	 * field variable; in order to obtain such tensor, the method 
	 * "getSmoothedGreenLagrangeStrainTensor" should be used.
	 * 
	 * <table>
	 * <tr>
	 * <td>F<sub>11</sub> PHI<sub>,1</sub></td>
	 * <td>F<sub>21</sub> PHI<sub>,1</sub></td>
	 * </tr>
	 * <tr>
	 * <td>F<sub>12</sub> PHI<sub>,2</sub></td>
	 * <td>F<sub>22</sub> PHI<sub>,2</sub></td>
	 * </tr>
	 * <tr>
	 * <td>F<sub>11</sub> PHI<sub>,2</sub> + F<sub>12</sub> PHI<sub>,1</sub></td>
	 * <td>F<sub>21</sub> PHI<sub>,2</sub> + F<sub>22</sub> PHI<sub>,1</sub></td>
	 * </tr>
	 * </table> 
	 * <p>
	 */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix derivedShapes, 
			IMatrix secondDerivedShapes, IVector shapes, IMatrix nodalCoordinates, 
			IMatrix nodalFieldVariables) {

		int nNos = derivedShapes.getNumCol();
		IMatrix shapesGlobalDerivatives = new IMatrix(2, derivedShapes.getNumCol());
		IMatrix b = new IMatrix(3, (2 * nNos));
		IMatrix inverseJacobianMatrix = this.invertJacobian(this.getJacobian(derivedShapes, 
				nodalCoordinates));
		shapesGlobalDerivatives.mul(inverseJacobianMatrix, derivedShapes);

		//defGrad = (F11 F12 F21 F22)
		IVector defGrad = this.getDeformationGradient(shapesGlobalDerivatives, 
				nodalFieldVariables);

		for (int nodesCounter = 0; nodesCounter < nNos; nodesCounter++) {
			//F11 * phi,1
			b.setElement(0, (2 * nodesCounter), defGrad.getElement(0) * 
					shapesGlobalDerivatives.getElement(0, nodesCounter));
			//F21 * phi,1
			b.setElement(0, (2 * nodesCounter + 1), defGrad.getElement(2) * 
					shapesGlobalDerivatives.getElement(0, nodesCounter));
			//F12 * phi,2
			b.setElement(1, (2 * nodesCounter), defGrad.getElement(1) * 
					shapesGlobalDerivatives.getElement(1, nodesCounter));
			//F22 * phi,2
			b.setElement(1, (2 * nodesCounter + 1), defGrad.getElement(3) * 
					shapesGlobalDerivatives.getElement(1, nodesCounter));
			//F11 * phi,2 + F12 * phi,1
			b.setElement(2, (2 * nodesCounter), defGrad.getElement(0) * 
					shapesGlobalDerivatives.getElement(1, nodesCounter) + defGrad.getElement(1) * 
					shapesGlobalDerivatives.getElement(0, nodesCounter));
			//F21 * phi,2 + F22 * phi,1
			b.setElement(2, (2 * nodesCounter + 1), defGrad.getElement(2) * 
					shapesGlobalDerivatives.getElement(1, nodesCounter) + defGrad.getElement(3) * 
					shapesGlobalDerivatives.getElement(0, nodesCounter));
		}

		return b;
	}

	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector dualVariablesVector) {
		IMatrix dualVariablesMatrix = new IMatrix(4, 4);

		dualVariablesMatrix.setElement(0, 0, dualVariablesVector.getElement(0));
		dualVariablesMatrix.setElement(0, 1, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(1, 0, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(1, 1, dualVariablesVector.getElement(1));

		dualVariablesMatrix.setElement(2, 2, dualVariablesVector.getElement(0));
		dualVariablesMatrix.setElement(2, 3, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(3, 2, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(3, 3, dualVariablesVector.getElement(1));

		return dualVariablesMatrix;
	}

	private IVector getDeformationGradient(IMatrix shapesGlobalDerivatives, 
			IMatrix nodalFieldVariables) {
		IVector defGrad = new IVector(4);

		for (int nodesCounter = 0; nodesCounter < shapesGlobalDerivatives.getNumCol(); nodesCounter++) {
			defGrad.setElement(0, defGrad.getElement(0) + shapesGlobalDerivatives.getElement(0, nodesCounter) * 
					nodalFieldVariables.getElement(nodesCounter, 0)); //F11
			defGrad.setElement(1, defGrad.getElement(1) + shapesGlobalDerivatives.getElement(1, nodesCounter) * 
					nodalFieldVariables.getElement(nodesCounter, 0)); //F12
			defGrad.setElement(2, defGrad.getElement(2) + shapesGlobalDerivatives.getElement(0, nodesCounter) * 
					nodalFieldVariables.getElement(nodesCounter , 1)); //F21
			defGrad.setElement(3, defGrad.getElement(3) + shapesGlobalDerivatives.getElement(1, nodesCounter) * 
					nodalFieldVariables.getElement(nodesCounter, 1)); //F22
		}

		defGrad.setElement(0, defGrad.getElement(0) + 1.0);
		defGrad.setElement(3, defGrad.getElement(3) + 1.0);

		return defGrad;
	}

	@Override
	public IVector getGreenInternalVariables(IMatrix derivedShapes, IMatrix d2, IVector n, 
			IMatrix nodalCoordinates, IMatrix nodalFieldVariables) {

		int nNos = derivedShapes.getNumCol();
		IMatrix shapesGlobalDerivatives = new IMatrix(2, derivedShapes.getNumCol());
		IMatrix inverseJacobianMatrix = this.invertJacobian(this.getJacobian(derivedShapes, 
				nodalCoordinates));
		shapesGlobalDerivatives.mul(inverseJacobianMatrix, derivedShapes);
		
		
		//Getting the deformation gradient (F11, F12, F21, F22)
		IVector defGrad = this.getDeformationGradient(shapesGlobalDerivatives, 
				nodalFieldVariables);

		//Mounting the Green-Lagrange strain vector
		IVector greenLagrange = new IVector(3);
		//E11 = 0.5 * (C11 - 1) = 0.5 * (F11 * F11 + F21 * F21 - 1)
		greenLagrange.setElement(0, 0.5 * (defGrad.getElement(0) * defGrad.getElement(0) + defGrad.getElement(2) * defGrad.getElement(2) - 1.0));
		//E22 = 0.5 * (C22 - 1) = 0.5 * (F12 * F12 + F22 * F22 - 1)
		greenLagrange.setElement(1, 0.5 * (defGrad.getElement(1) * defGrad.getElement(1) + defGrad.getElement(3) * defGrad.getElement(3) - 1.0));
		//2E12 = C12 = F11 * F12 + F21 * F22
		greenLagrange.setElement(2, defGrad.getElement(0) * defGrad.getElement(1) + defGrad.getElement(2) * defGrad.getElement(3));

		return greenLagrange;
	}





}
