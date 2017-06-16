package br.ufmg.dees.insane.analysismodel;

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;


public class CoRotTimoshenkoPlaneFrameModel extends CoRotPlaneFrameModel implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Constucts a  CoRotationalNonLinearEulerPlaneFrameModel analysis model.
   */
  public CoRotTimoshenkoPlaneFrameModel() {
  }
  
  @Override
  public String getLabel() {
    return "CoRotTimoshenkoPlaneFrameModel";
  }
  
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix g = new IMatrix(3, n1.getSize() * 3);
    for (int i = 0; i < (n1.getSize()); i++) {
      g.setElement(0, 3 * i, n1.getElement(i));
      g.setElement(1, 3 * i + 1, n1.getElement(i));
      g.setElement(2, 3 * i + 2, n1.getElement(i));
    }
    return g;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    d.setElement(0, 0, e.getElement(0, 0));
    d.setElement(1, 1, e.getElement(1, 1));
    d.setElement(2, 2, e.getElement(2, 2));
    return d;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    s.setElement(0, s.getElement(0) * gps.getArea());
    s.setElement(1, s.getElement(1) * gps.getArea());
    s.setElement(2, s.getElement(2) * gps.getInertiaZ());
    return s;
  }
  
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    e.setElement(0, 0, e.getElement(0, 0) * gps.getArea());
    e.setElement(1, 1, e.getElement(1, 1) * gps.getArea());
    e.setElement(2, 2, e.getElement(2, 2) * gps.getInertiaZ());
    return e;
  }
  
  @Override
  public IVector expandVector(IVector a) {
    return a;
  }
  
  @Override
  public double getIntegrationFactor() {
    return 1.0;
  }
  
  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }
  
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dlabels = {"Epsilon_x","Gamma_xy","Kappa_z"};
    return dlabels;
  }
  
  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }
  
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dlabels = {"Nx","Qy","Mz"};
    return dlabels;
  }
  
  /**
   * @param u displacements.
   * @param cn nodal coordinates.
   * @param nc natural coordinate.
   * @param coRotRot co-rotated rotations.
   * @return matrix B the strain-displacement matrix.
   */
  public IMatrix getInternalVariablesOperator(IMatrix u, IMatrix cn, double nc, IVector coRotRot) {
    
    double lo = this.getL0(cn);
    
    IMatrix b = new IMatrix(3, 3);
    b.setElement(0, 0, 1 / lo);
    b.setElement(0, 1, -1 / lo);
    b.setElement(0, 2, 1 / lo);
    
    b.setElement(1, 0, 0);
    b.setElement(1, 1, (1 - nc) / lo);
    b.setElement(1, 2, (1 + nc) / lo);
    
    b.setElement(2, 0, 0);
    b.setElement(2, 1, -1 / lo);
    b.setElement(2, 2, 1 / lo);
    
    return b;
  }
  
  @Override
  public IVector getInternalVariablesVector(IMatrix u, IMatrix cn, double nc, IVector coRotRot) {
    
    IMatrix b = this.getInternalVariablesOperator(u, cn, nc, coRotRot);
    
    IMatrix bnonlinear = b;
    
    bnonlinear.setElement(0, 1, 0.5 * b.getElement(0, 1));
    bnonlinear.setElement(0, 2, 0.5 * b.getElement(0, 2));
    
    bnonlinear.setElement(1, 1, b.getElement(1, 1));
    bnonlinear.setElement(1, 2, b.getElement(1, 2));
    
    bnonlinear.setElement(2, 1, b.getElement(2, 1));
    bnonlinear.setElement(2, 2, b.getElement(2, 2));
    
    IVector dc = new IVector(3);
    dc.setElement(0, this.getCoRotatedAxialDeformation(u, cn));
    dc.setElement(1, coRotRot.getElement(0));
    dc.setElement(2, coRotRot.getElement(1)); 
  
    return bnonlinear.mul(dc);
  }
  
  @Override
  public IVector getStressStrainApproximationOrder() {
    
    IVector order = new IVector(3);
    order.setElement(0, 1);
    order.setElement(1, 1);
    order.setElement(2, 1);
    
    return order;
  }
  
  @Override
  public IMatrix getSecondDerivativeOfStrains(int i) {
    
    IMatrix m = new IMatrix(3, 3);
    return m;
    
  }
}
