/**
 * 
 */
package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.MicroPolarPlaneStrain;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * @author lapo
 *
 */
public class MicroPolarPlaneStrainMeshfree extends MicroPolarPlaneStrain {

  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public MicroPolarPlaneStrainMeshfree() {
    // TODO Auto-generated constructor stub
  }

  @Override
  public IMatrix getMeshfreeInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    
    IMatrix b = new IMatrix(7, (3 * shape.getNumCol()));
    for (int i = 0; i < shape.getNumCol(); i++) {
      double sf = shape.getElement(0, i);
      double sfX = shape.getElement(1, i);
      double sfY = shape.getElement(2, i);
      
      b.setElement(0, (3 * i), sfX);
      b.setElement(1, ((3 * i) + 1), sfX);
      b.setElement(1, ((3 * i) + 2), -sf);
      b.setElement(2, (3 * i), sfY);
      b.setElement(2, ((3 * i) + 2), sf);
      b.setElement(3, ((3 * i) + 1), sfY);
      b.setElement(5, ((3 * i) + 2), sfX);
      b.setElement(6, ((3 * i) + 2), sfY);
    }
    return b;
    
  }

  @Override
  public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords) {
    IMatrix b = new IMatrix(7, 3 * shapes.getNumCol());
    
    for (int i = 0; i < shapes.getNumCol(); i++) {
      double shape = shapes.getElement(0, i);
      double smoothShapeX = smoothedShapes.getElement(0, i);
      double smoothShapeY = smoothedShapes.getElement(1, i);
      
      b.setElement(0, (3 * i), smoothShapeX);
      b.setElement(1, ((3 * i) + 1), smoothShapeX);
      b.setElement(1, ((3 * i) + 2), -shape);
      b.setElement(2, (3 * i), smoothShapeY);
      b.setElement(2, ((3 * i) + 2), shape);
      b.setElement(3, ((3 * i) + 1), smoothShapeY);
      b.setElement(5, ((3 * i) + 2), smoothShapeX);
      b.setElement(6, ((3 * i) + 2), smoothShapeY);
    }
    
    return b;
  }

  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix,
      GeometricProperties geometricProperties) {
    return (geometricProperties.getThickness());
  }
  
  

}
