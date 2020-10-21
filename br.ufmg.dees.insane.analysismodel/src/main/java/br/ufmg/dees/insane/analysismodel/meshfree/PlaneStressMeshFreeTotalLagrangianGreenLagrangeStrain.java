/**
 * 
 */
package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a geometrically nonlinear plane-stress 
 * problem, in a Total Lagrangian representation, with 
 * Green-Lagrange strain tensor.
 * 
 * @author Lapo Gori
 * @since october 2020
 *
 */
public class PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain extends PlaneStressMeshfree {

	private static final long serialVersionUID = 1L;

	public PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain() {}

	@Override
	public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, 
			IMatrix coords, IMatrix nodalDisplacements) {
		
		IMatrix b = new IMatrix(3, 2 * smoothedShapes.getNumCol());
		//defGrad = (F11 F12 F21 F22)
		IVector defGrad = this.getSmoothedDeformationGradient(smoothedShapes, 
				nodalDisplacements);
		
		for (int nodesCounter = 0; nodesCounter < smoothedShapes.getNumCol(); nodesCounter++) {
			//F11 * phi,1
			b.setElement(0, (2 * nodesCounter), defGrad.getElement(0) * 
					smoothedShapes.getElement(0, nodesCounter));
			//F21 * phi,1
			b.setElement(0, (2 * nodesCounter + 1), defGrad.getElement(2) * 
					smoothedShapes.getElement(0, nodesCounter));
			//F12 * phi,2
			b.setElement(1, (2 * nodesCounter), defGrad.getElement(1) * 
					smoothedShapes.getElement(1, nodesCounter));
			//F22 * phi,2
			b.setElement(1, (2 * nodesCounter + 1), defGrad.getElement(3) * 
					smoothedShapes.getElement(1, nodesCounter));
			//F11 * phi,2 + F12 * phi,1
			b.setElement(2, (2 * nodesCounter), defGrad.getElement(0) * 
					smoothedShapes.getElement(1, nodesCounter) + defGrad.getElement(1) * 
					smoothedShapes.getElement(0, nodesCounter));
			//F21 * phi,2 + F22 * phi,1
			b.setElement(2, (2 * nodesCounter + 1), defGrad.getElement(2) * 
					smoothedShapes.getElement(1, nodesCounter) + defGrad.getElement(3) * 
					smoothedShapes.getElement(0, nodesCounter));
		}
		
		return b;
	}
	
	/**
	 * Returns an instance of the class {@link IVector} containing the elements 
	 * of the smoothed deformation gradient for a plane stress problem. The 
	 * elements are organized as follows: <br>
	 * 
	 * F = (F11 F12 F21 F22)
	 * 
	 * @param smoothedShapes an instance of the class {@link IMatrix} containing the smoothed shape functions of the nodes of the smoothing domain
	 * @param nodalDisplacements an instance of the class {@link IMatrix} containing the nodal values of the field variables
	 * @return
	 */
	private IVector getSmoothedDeformationGradient(IMatrix smoothedShapes, 
			IMatrix nodalDisplacements) {
		
		IVector defGrad = new IVector(4);
		
		for (int nodesCounter = 0; nodesCounter < smoothedShapes.getNumCol(); nodesCounter++) {
			defGrad.setElement(0, defGrad.getElement(0) + smoothedShapes.getElement(0, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 0)); //F11
			defGrad.setElement(1, defGrad.getElement(1) + smoothedShapes.getElement(1, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 0)); //F12
			defGrad.setElement(2, defGrad.getElement(2) + smoothedShapes.getElement(0, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 1)); //F21
			defGrad.setElement(3, defGrad.getElement(3) + smoothedShapes.getElement(1, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 1)); //F22
		}
		
		return defGrad;
		
	}

}
