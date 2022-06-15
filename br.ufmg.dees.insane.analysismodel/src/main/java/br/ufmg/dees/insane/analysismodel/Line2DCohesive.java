package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class Line2DCohesive  extends Line2D {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Line2DCohesive analysis model.
   */
  public Line2DCohesive() {
  }
  
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    return 0.5;
  }
  
  //inicializar com a identidade e depois somar com os deslocamentos
  
  /**
   * returns Transformation Matrix.
   * @param orientation orientation
   * @param cn cn
   * @return Transformation Matrix
   */
  public IMatrix getTransformationMatrix(double orientation, IMatrix cn) {

    IMatrix t = new IMatrix(2 * cn.getNumRow(), 2 * cn.getNumRow());
    double sin = Math.sin(Math.toRadians(orientation));
    double cos = Math.cos(Math.toRadians(orientation));

    // One node transformation matrix
    IMatrix r = new IMatrix(2, 2);
    r.setElement(0, 0, cos);
    r.setElement(0, 1, sin);
    r.setElement(1, 0, -sin);
    r.setElement(1, 1, cos);

    for (int i = 0; i < cn.getNumRow(); i++) {
      r.copySubMatrix(0, 0, 2, 2, 2 * i, 2 * i, t);
    }

    return t;
  }
  
  @Override
  public int getNumberOfDualInternalVariables() {
    return 1;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 1;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx
    String[] dLabels = { "Stress_n"};
    // String[] dLabels = {"\u03c3xx"};
    return dLabels;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx
    String[] dLabels = { "Strain_n"};
    // String[] dLabels = {"\u03b5xx"};
    return dLabels;
  }

}
