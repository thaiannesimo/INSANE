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

    IMatrix dL = new IMatrix(1, (int) (dl.getNumCol() * 0.5));
    for (int i = 0; i < dL.getNumCol(); i++) {

      dL.setElement(0, i, dl.getElement(0, i));
    }

    IMatrix cNodais = new IMatrix((int) (cN.getNumRow() * 0.5), 2);

    for (int i = 0; i < cNodais.getNumRow(); i++) {
      cNodais.setElement(i, 0, cN.getElement(i, 0));
      cNodais.setElement(i, 1, cN.getElement(i, 1));
    }

    IMatrix jacobian = new IMatrix(dL.getNumRow(), cNodais.getNumCol());
    jacobian.mul(dL, cNodais);
    double j = 0;
    for (int i = 0; i < jacobian.getNumCol(); i++) {
      j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
    }

    return Math.sqrt(j);

  }

}
