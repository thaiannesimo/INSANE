/**
 * 
 */
package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Lapo Gori
 * @since january 2021
 *
 */
public class SolidMeshfree extends Solid {

	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	public SolidMeshfree() {}

	@Override
	public String getLabel() {
		return "SolidMeshfree";
	}
	
	@Override
	  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords) {
		IMatrix b = new IMatrix(6, 3 * smoothedShapes.getNumCol());

	    for (int i = 0; i < smoothedShapes.getNumCol(); i++) {
	      b.setElement(0, (3 * i), smoothedShapes.getElement(0, i)); //dUx/dx
	      b.setElement(1, ((3 * i) + 1), smoothedShapes.getElement(1, i)); //dUy/dy
	      b.setElement(2, ((3 * i) + 2), smoothedShapes.getElement(2, i)); //dUz/dz
	      b.setElement(3, (3 * i), smoothedShapes.getElement(1, i)); //dUx/dy
	      b.setElement(3, ((3 * i) + 1), smoothedShapes.getElement(0, i)); //dUy/dx
	      b.setElement(4, (3 * i), smoothedShapes.getElement(2, i)); //dUx/dz
	      b.setElement(4, ((3 * i) + 2), smoothedShapes.getElement(0, i)); //dUz/dx
	      b.setElement(5, ((3 * i) + 1), smoothedShapes.getElement(2, i)); //dUy/dz
	      b.setElement(5, ((3 * i) + 2), smoothedShapes.getElement(1, i)); //dUz/dy
	    }

	    return b;
	  }
	  
	  @Override
	  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords, 
			  IVector nodalFieldVariables) {
	    return this.getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords);
	  }

	  @Override
	  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix, GeometricProperties gps) {
	    return 1.0;
	  }
}
