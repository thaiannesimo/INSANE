package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This class represents an staggered analysis model used in phase-field model for a plane stress analysis and smoothed meshfree.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PlaneStressPhaseFieldStaggeredSolverSmoothedMeshfree extends PlaneStressMeshfree implements PhaseFieldStaggeredAnalysisModelMeshfree {
  
private static final long serialVersionUID = 1L;
  
  /**
   * This method is used to get the additional degrees of freedom labels of the model.
   * @return StringPointValues
   */
  public StringPointValues getAdditionalDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("PF");
    return spv;
  }
  
  /**
   * This method is used to get the number of additionals degrees of freedom.
   * @param n integer
   * @return
   */
  public int getAdditionalNumberOfDof(int n) {
    return 1 * n;
  } 
  
  public String[] getAdditionalInternalVariablesLabels() {
    // Phi
    String[] dLabels = { "Phi", "Phi,x", "Phi,y"};
    return dLabels;
  }
  
  public String[] getAdditionalDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Phi", "Stress_Phi,x", "Stress_Phi,y"};
    return dLabels;
  }
  
  public IVector getMeshfreeShapeFunctions(IMatrix shape, IMatrix coords) {
    
    // Size
    int columns = shape.getNumCol();
    
    // Shape functions 
    IMatrix n = shape;

    // Initialization of the internal variables operator
    IVector b = new IVector(columns);
    
    // [ ni ]
    for (int i = 0; i < columns; i++) {
      b.setElement(i, n.getElement(0, i));
    }
    
    return b;
  }
  
  public IMatrix getMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix dg, IMatrix coords) {
    
    // Size
    int columns = shape.getNumCol();

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(3, columns);
    
    // [ ni  ]
    // [ ni,x]
    // [ ni,y]
    for (int i = 0; i < columns; i++) {
      b.setElement(0, i, shape.getElement(0, i));
      b.setElement(1, i, dg.getElement(0, 2 * i));
      b.setElement(2, i, dg.getElement(1, 2 * i + 1));
    }
    
    return b;
  }
  
  public IMatrix getMeshfreeReduccedAdditionalInternalVariablesOperator(IMatrix dg, IMatrix coords) {
    
    // Size
    int columns = dg.getNumCol() / 2;

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(2, columns);
    
    // [ ni,x]
    // [ ni,y]
    for (int i = 0; i < columns; i++) {
      b.setElement(0, i, dg.getElement(0, 2 * i));
      b.setElement(1, i, dg.getElement(1, 2 * i + 1));
    }
    
    return b;
  }
  
  
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  public int getNumberOfAdditionalInternalVariables() {
    return 3;
  }

  @Override
  public IMatrix getMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    // TODO Auto-generated method stub
    return null;
  }

  

}
