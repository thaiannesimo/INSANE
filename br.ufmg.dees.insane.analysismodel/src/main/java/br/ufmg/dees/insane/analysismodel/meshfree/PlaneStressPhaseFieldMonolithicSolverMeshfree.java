package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldMonolithicSolver;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a plane stress analysis model for meshfree methods and phase field constitutive model.
 * @author Larissa Novelli
 * @since july 2020
 *
 */

public class PlaneStressPhaseFieldMonolithicSolverMeshfree extends PlaneStressPhaseFieldMonolithicSolver {

  private static final long serialVersionUID = 1L;
  
  @Override
  public String getLabel() {
    return PlaneStressPhaseFieldMonolithicSolverMeshfree.class.getSimpleName();
  }

  @Override
  //In the first three columns n represents functions used to interpolate displacements.
  //In the last three columns n represents functions used to interpolate phase-field.
  
  // [ ni,x   0     ...   0     0   ]
  // [ 0      ni,y  ...   0     0   ]
  // [ Ni,y   ni,x  ...   0     0   ]
  // [ 0      0     0     n1    ... ]
  // [ 0      0     0     n1,x  ... ]
  // [ 0      0     0     n1,y  ... ]
  
  public IMatrix getMeshfreeInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    
    // Size
    int columns = shape.getNumCol();
    int rows = shape.getNumRow();
    
    // Shape functions 
    IMatrix n = new IMatrix(1, columns);
    shape.copySubMatrix(0, 0, 1, columns, 0, 0, n);

    // Shape functions derivatives
    IMatrix dphi = new IMatrix(rows - 1, columns);
    shape.copySubMatrix(1, 0, rows - 1, columns, 0, 0, dphi);

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(6, (3 * columns));
    
    // [ ni,x   0     0   ]
    // [ 0      ni,y  0   ]
    // [ Ni,y   ni,x  0   ]
    // [ 0      0     ni  ]
    // [ 0      0     ni,x]
    // [ 0      0     ni,y]
    for (int i = 0; i < columns; i++) {
      b.setElement(0, (3 * i), dphi.getElement(0, i));
      b.setElement(1, ((3 * i) + 1), dphi.getElement(1, i));
      b.setElement(2, (3 * i), dphi.getElement(1, i));
      b.setElement(2, ((3 * i) + 1), dphi.getElement(0, i));
      b.setElement(3, ((3 * i) + 2), n.getElement(0, i));
      b.setElement(4, ((3 * i) + 2), dphi.getElement(0, i));
      b.setElement(5, ((3 * i) + 2), dphi.getElement(1, i));
    }
    
    return b;
  }

  @Override
  public double getMeshfreeIntegrationFactor(IMatrix shape, IMatrix cartesianNodalCoordsMatrix, GeometricProperties gps) {
    return (gps.getThickness());
  }

  
}
