package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This class represents an staggered analysis model used in phase-field model for a plane stress analysis and meshfree.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PlaneStressPhaseFieldStaggeredSolverMeshfree extends PlaneStressMeshfree implements PhaseFieldStaggeredAnalysisModelMeshfree, PhaseFieldStaggeredAnalysisModel {
    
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
  
  @Override
  public String[] getAdditionalInternalVariablesLabels() {
    // Phi
    String[] dLabels = { "Phi", "Phi,x", "Phi,y"};
    return dLabels;
  }
  
  @Override
  public String[] getAdditionalDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Phi", "Stress_Phi,x", "Stress_Phi,y"};
    return dLabels;
  }
  
  @Override
  public IVector getMeshfreeShapeFunctions(IMatrix shape, IMatrix coords) {
    
    // Size
    int columns = shape.getNumCol();
    
    // Shape functions 
    IMatrix n = new IMatrix(1, columns);
    shape.copySubMatrix(0, 0, 1, columns, 0, 0, n);

    // Initialization of the internal variables operator
    IVector b = new IVector(columns);
    
    // [ ni ]
    for (int i = 0; i < columns; i++) {
      b.setElement(i, n.getElement(0, i));
    }
    
    return b;
  }
  
  @Override
  public IMatrix getMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    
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
    IMatrix b = new IMatrix(3, columns);
    
    // [ ni  ]
    // [ ni,x]
    // [ ni,y]
    for (int i = 0; i < columns; i++) {
      b.setElement(0, i, n.getElement(0, i));
      b.setElement(1, i, dphi.getElement(0, i));
      b.setElement(2, i, dphi.getElement(1, i));
    }
    
    return b;
  }
  
  @Override
  public IMatrix getMeshfreeReduccedAdditionalInternalVariablesOperator(IMatrix shape, IMatrix coords) {
    
    // Size
    int columns = shape.getNumCol();
    int rows = shape.getNumRow();

    // Shape functions derivatives
    IMatrix dphi = new IMatrix(rows - 1, columns);
    shape.copySubMatrix(1, 0, rows - 1, columns, 0, 0, dphi);

    // Initialization of the internal variables operator
    IMatrix b = new IMatrix(2, columns);
    
    // [ ni,x]
    // [ ni,y]
    for (int i = 0; i < columns; i++) {
      b.setElement(0, i, dphi.getElement(0, i));
      b.setElement(1, i, dphi.getElement(1, i));
    }
    
    return b;
  }
  
  @Override
  public IVector getSmoothedMeshfreeShapeFunctions(IMatrix shape, IMatrix coords) {
    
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
  
  @Override
  public IMatrix getSmoothedMeshfreeAdditionalInternalVariablesOperator(IMatrix shape, IMatrix dg, IMatrix coords) {
    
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
  
  @Override
  public IMatrix getSmoothedMeshfreeReduccedAdditionalInternalVariablesOperator(IMatrix dg, IMatrix coords) {
    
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
  
  @Override
  public IMatrix reduceSolidToMatrix(Tensor tensor) {
    IMatrix c = new IMatrix(3,3);
    double c11 = tensor.getValue(1, 1, 1, 1) - (tensor.getValue(1, 1, 3, 3) * tensor.getValue(3, 3, 1, 1)) / tensor.getValue(3, 3, 3, 3);
    double c12 = tensor.getValue(1, 1, 2, 2) - (tensor.getValue(1, 1, 3, 3) * tensor.getValue(3, 3, 2, 2)) / tensor.getValue(3, 3, 3, 3);
    double c21 = tensor.getValue(2, 2, 1, 1) - (tensor.getValue(2, 2, 3, 3) * tensor.getValue(3, 3, 1, 1)) / tensor.getValue(3, 3, 3, 3);
    double c22 = tensor.getValue(2, 2, 2, 2) - (tensor.getValue(2, 2, 3, 3) * tensor.getValue(3, 3, 2, 2)) / tensor.getValue(3, 3, 3, 3);
    double c33 = 0.5 * (tensor.getValue(1, 2, 1, 2) + tensor.getValue(1, 2, 2, 1));
    
    c.setElement(0, 0, c11);
    c.setElement(0, 1, c12);
    c.setElement(1, 0, c21);
    c.setElement(1, 1, c22);
    c.setElement(2, 2, c33);
    
    return c;
  }
  
  @Override
  public IMatrix getInternalVariablesTensor(IVector a, Tensor b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    tensor.setElement(2, 2, -1 * (b.getValue(3, 3, 1, 1) * a.getElement(0) + b.getValue(3, 3, 2, 2) * a.getElement(1)) / b.getValue(3, 3, 3, 3));
    return tensor;
  }
  
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfAdditionalInternalVariables() {
    return 3;
  }

  @Override
  public IMatrix getAdditionalInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getReduccedAdditionalInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getAdditionalTransformationMatrix(IMatrix d, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }
  

}
