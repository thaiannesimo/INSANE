package br.ufmg.dees.insane.model.igamodel.refinament;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class Mesh2D {

  private IMatrix controlPointsNew;
  private IVector knotVectorNewXi;
  private IVector knotVectorNewEta;
  private int poly;

  public Mesh2D() {

  }

  public Mesh2D(IMatrix controlPointsNew, IVector knotVectorNewXi, IVector knotVectorNewEta, int poly) {
    this.controlPointsNew = controlPointsNew;
    this.knotVectorNewEta = knotVectorNewEta;
    this.knotVectorNewXi = knotVectorNewXi;
    this.poly = poly;
  }

  public IMatrix mountMesh() {

    //IMatrix controlPoints = this.getControPointsNew();
    int numElmX = (this.getKnotVectorNewXi().getSize() - poly - 1) - 1 * poly;
    int numElmY = (this.getKnotVectorNewEta().getSize() - poly - 1) - 1 * poly;

    IMatrix elementsIncidenceNew = new IMatrix(numElmX * numElmY, (poly + 1) * (poly + 1));

    int k = 0;
    for (int j = 0; j < numElmY; j++) {
      for (int i = 0; i < numElmX; i++) {

        int t = 0;
        for (int s = 0; s < poly + 1; s++) {
          for (int r = 0; r < poly + 1; r++) {

            elementsIncidenceNew.setElement(k, t, (numElmX + poly) * (j + s) + i + r);
            t = t + 1;

          }

        }
        k = k + 1;
      }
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

  public IVector getKnotVectorNewXi() {
    return knotVectorNewXi;
  }

  public void setKnotVectorNewXi(IVector knotVectorNewXi) {
    this.knotVectorNewXi = knotVectorNewXi;
  }

  public IVector getKnotVectorNewEta() {
    return knotVectorNewEta;
  }

  public void setKnotVectorNewEta(IVector knotVectorNewEta) {
    this.knotVectorNewEta = knotVectorNewEta;
  }

  public int getPoly() {
    return poly;
  }

  public void setPoly(int poly) {
    this.poly = poly;
  }
}
