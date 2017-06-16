package br.ufmg.dees.insane.continuouspointmodel;

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A continuous point for 2D Euler-Bernoulli beams.
 * @author Joao Felipe Melo, Roque Pitangueira
 * @since May, 2017
 *
 */
public class TimoPoint2D extends TimoPoint implements Serializable {
  
  private static final long serialVersionUID = 1L;

  /**
   * Constructs an Euler Point Analysis Model.
   */
  public TimoPoint2D() {
  }
  
  @Override
  public String getLabel() {
    return "TimoPoint2D";
  }
  
  @Override
  public int getNumberOfInternalVariables() {
    return 2;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 2;
  }
  
  @Override
  public String[] getInternalVariablesLabels() {
    //EPSILONxx
    String[] dlabels = {"Epsilon_x", "Gamma_xy"};
    return dlabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    //SIGMAxx
    String[] tlabels = {"Sigma_x", "Tau_xy"};
    return tlabels;
  }
  
  @Override
  public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
    double shearFactor = m.getElement(3, 4);
    e.setElement(1, 1, shearFactor * e.getElement(1, 1));
    return e;
  }
  
  @Override
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix le = new IMatrix(3, 3);
    le.setElement(0, 0, 1.0);
    le.setElement(0, 2, -c.getElement(1, 0));
    le.setElement(1, 1, 1.0);
    return le;
  }
    
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix r = new IMatrix(3, 3);
    r.setElement(0, 0, tensor.getElement(0, 0));
    r.setElement(1, 1, tensor.getElement(0, 4));
    r.setElement(2, 2, tensor.getElement(0, 0));
    return r;
  }
  
  @Override
  public IMatrix toTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    return tensor;
  }
}