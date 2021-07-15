package br.ufmg.dees.insane.model.igamodel.refinament;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Mesh1D {
  
  private IMatrix controlPointsNew;
  private IVector knotVectorNew;
  private int poly;

  public Mesh1D() {

  }

  public Mesh1D(IMatrix controlPointsNew, IVector knotVectorNew, int poly) {
    this.controlPointsNew = controlPointsNew;
    this.knotVectorNew = knotVectorNew;
    this.poly = poly;
  }

  public IMatrix mountMesh() {

    //IMatrix controlPoints = this.getControPointsNew();
    int numElmX = (this.getKnotVectorNew().getSize() - poly - 1) - 1 * poly;

    IMatrix elementsIncidenceNew = new IMatrix(numElmX, (poly + 1));

    int k = 0;

    for (int i = 0; i < numElmX; i++) {

      int t = 0;

      for (int r = 0; r < poly + 1; r++) {

        elementsIncidenceNew.setElement(k, t, i + r);
        t = t + 1;

      }

      k = k + 1;
    }

    System.out.println(elementsIncidenceNew);
    return elementsIncidenceNew;
  }

  public IMatrix getControlPointsNew() {
    return controlPointsNew;
  }

  public void setControlPointsNew(IMatrix controPointsNew) {
    this.controlPointsNew = controPointsNew;
  }

  public IVector getKnotVectorNew() {
    return knotVectorNew;
  }

  public void setKnotVectorNew(IVector knotVectorNew) {
    this.knotVectorNew = knotVectorNew;
  }

  public int getPoly() {
    return poly;
  }

  public void setPoly(int poly) {
    this.poly = poly;
  }

}
