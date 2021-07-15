package br.ufmg.dees.insane.model.igamodel.refinament;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class HRefinament1D {

  private IMatrix coordinates;
  private IVector weights;
  private IVector knotVectorOld;

  private double knotIns;
  private int poly;

  private IMatrix controlPointsNew;
  private IVector knotVectorNew;

  private IVector weightsNew;
  
  private IVector loadsX;
  private IVector loadsY;
  
  private IVector loadsXNew;
  private IVector loadsYNew;
  

  public HRefinament1D() {

  }

  public void makeHRefinament1D() {
    int numberOfControlPointX = this.getKnotVectorOld().getSize() - this.getPoly() - 1;
    IMatrix controlPointsOld = new IMatrix(numberOfControlPointX, 2);

    for (int i = 0; i < numberOfControlPointX; i++) {
      for (int j = 0; j < 2; j++) {

        // double value = this.getCoordinates().getElement(i, j) *
        // this.getWeights().getElement(i);
        double value = this.getCoordinates().getElement(i, j);
        controlPointsOld.setElement(i, j, value);

      }
    }

    IMatrix controlPointsNew = new IMatrix((numberOfControlPointX + 1), 2);
    IVector weightsNew = new IVector((numberOfControlPointX + 1));

    IVector knotVectorNew = new IVector(this.getKnotVectorOld().getSize());
    knotVectorNew.set(this.getKnotVectorOld());
    knotVectorNew.expands(knotIns);
    knotVectorNew = knotVectorNew.sort(knotVectorNew);

    this.setKnotVectorNew(knotVectorNew);
    // this.setKnotVectorNewEta(this.getKnotVectorOldEta());

    int k = knotVectorNew.findIndex(knotVectorNew, knotIns) - 1;

    int count1 = 0;
    int count2 = 0;

    for (int i = 0; i < k - poly + 1; i++) {
      controlPointsNew.setElement(i + count1, 0, (controlPointsOld.getElement(i + count2, 0)));
      controlPointsNew.setElement(i + count1, 1, (controlPointsOld.getElement(i + count2, 1)));
      weightsNew.setElement(i + count1, this.getWeights().getElement(i + count2));
    }
    for (int i = k - poly + 1; i < k + 1; i++) {
      double alpha = (knotIns - this.getKnotVectorOld().getElement(i)) / (this.getKnotVectorOld().getElement(i + poly) - this.getKnotVectorOld().getElement(i));
      double controlPointX = alpha * controlPointsOld.getElement(i + count2, 0) + (1 - alpha) * controlPointsOld.getElement(i + count2 - 1, 0);
      double controlPointY = alpha * controlPointsOld.getElement(i + count2, 1) + (1 - alpha) * controlPointsOld.getElement(i + count2 - 1, 1);
      double weightF = alpha * this.getWeights().getElement(i + count2) + (1 - alpha) * this.getWeights().getElement(i + count2 - 1);
      controlPointsNew.setElement(i + count1, 0, controlPointX);
      controlPointsNew.setElement(i + count1, 1, controlPointY);
      weightsNew.setElement(i + count1, weightF);

    }
    for (int i = k + 1; i < numberOfControlPointX + 1; i++) {
      controlPointsNew.setElement(i + count1, 0, (controlPointsOld.getElement(i + count2 - 1, 0)));
      controlPointsNew.setElement(i + count1, 1, (controlPointsOld.getElement(i + count2 - 1, 1)));
      weightsNew.setElement(i + count1, this.getWeights().getElement(i + count2 - 1));
    }

    count1 = count1 + numberOfControlPointX + 1;
    count2 = count2 + numberOfControlPointX;

    System.out.println(controlPointsNew);
    System.out.println(weightsNew);
    this.setControlPointsNew(controlPointsNew);
    this.setWeightsNew(weightsNew);

  }
  
  public void makeHRefinament1DLoad() {
    int numberOfControlPointX = this.getKnotVectorOld().getSize() - this.getPoly() - 1;
    IMatrix controlPointsOld = new IMatrix(numberOfControlPointX, 2);

    for (int i = 0; i < numberOfControlPointX; i++) {
      for (int j = 0; j < 2; j++) {

        // double value = this.getCoordinates().getElement(i, j) *
        // this.getWeights().getElement(i);
        double value = this.getCoordinates().getElement(i, j);
        controlPointsOld.setElement(i, j, value);

      }
    }

    IMatrix controlPointsNew = new IMatrix((numberOfControlPointX + 1), 2);
    IVector loadsXNew = new IVector((numberOfControlPointX + 1));
    IVector loadsYNew = new IVector((numberOfControlPointX + 1));

    IVector knotVectorNew = new IVector(this.getKnotVectorOld().getSize());
    knotVectorNew.set(this.getKnotVectorOld());
    knotVectorNew.expands(knotIns);
    knotVectorNew = knotVectorNew.sort(knotVectorNew);

    this.setKnotVectorNew(knotVectorNew);
    // this.setKnotVectorNewEta(this.getKnotVectorOldEta());

    int k = knotVectorNew.findIndex(knotVectorNew, knotIns) - 1;

    int count1 = 0;
    int count2 = 0;

    for (int i = 0; i < k - poly + 1; i++) {
      controlPointsNew.setElement(i + count1, 0, (controlPointsOld.getElement(i + count2, 0)));
      controlPointsNew.setElement(i + count1, 1, (controlPointsOld.getElement(i + count2, 1)));
      loadsXNew.setElement(i + count1, this.getLoadsX().getElement(i + count2));
      loadsYNew.setElement(i + count1, this.getLoadsY().getElement(i + count2));
    }
    for (int i = k - poly + 1; i < k + 1; i++) {
      double alpha = (knotIns - this.getKnotVectorOld().getElement(i)) / (this.getKnotVectorOld().getElement(i + poly) - this.getKnotVectorOld().getElement(i));
      double controlPointX = alpha * controlPointsOld.getElement(i + count2, 0) + (1 - alpha) * controlPointsOld.getElement(i + count2 - 1, 0);
      double controlPointY = alpha * controlPointsOld.getElement(i + count2, 1) + (1 - alpha) * controlPointsOld.getElement(i + count2 - 1, 1);
      double LoadXF = alpha * this.getLoadsX().getElement(i + count2) + (1 - alpha) * this.getLoadsX().getElement(i + count2 - 1);
      double LoadYF = alpha * this.getLoadsY().getElement(i + count2) + (1 - alpha) * this.getLoadsY().getElement(i + count2 - 1);
      controlPointsNew.setElement(i + count1, 0, controlPointX);
      controlPointsNew.setElement(i + count1, 1, controlPointY);
      loadsXNew.setElement(i + count1, LoadXF);
      loadsYNew.setElement(i + count1, LoadYF);

    }
    for (int i = k + 1; i < numberOfControlPointX + 1; i++) {
      controlPointsNew.setElement(i + count1, 0, (controlPointsOld.getElement(i + count2 - 1, 0)));
      controlPointsNew.setElement(i + count1, 1, (controlPointsOld.getElement(i + count2 - 1, 1)));
      loadsXNew.setElement(i + count1, this.getLoadsX().getElement(i + count2 - 1));
      loadsYNew.setElement(i + count1, this.getLoadsY().getElement(i + count2 - 1));
    }

    count1 = count1 + numberOfControlPointX + 1;
    count2 = count2 + numberOfControlPointX;

    System.out.println(controlPointsNew);
    System.out.println(loadsXNew);
    System.out.println(loadsYNew);
    this.setControlPointsNew(controlPointsNew);
    this.setLoadsXNew(loadsXNew);
    this.setLoadsYNew(loadsYNew);

  }

  public IVector getWeights() {
    return weights;
  }

  public void setWeights(IVector weights) {
    this.weights = weights;
  }

  public IVector getKnotVectorOld() {
    return knotVectorOld;
  }

  public void setKnotVectorOld(IVector knotVectorOld) {
    this.knotVectorOld = knotVectorOld;
  }

  public double getKnotIns() {
    return knotIns;
  }

  public void setKnotIns(double knotIns) {
    this.knotIns = knotIns;
  }

  public int getPoly() {
    return poly;
  }

  public void setPoly(int poly) {
    this.poly = poly;
  }

  public IMatrix getControlPointsNew() {
    return controlPointsNew;
  }

  public void setControlPointsNew(IMatrix controlPointsNew) {
    this.controlPointsNew = controlPointsNew;
  }

  public IVector getKnotVectorNew() {
    return knotVectorNew;
  }

  public void setKnotVectorNew(IVector knotVectorNew) {
    this.knotVectorNew = knotVectorNew;
  }

  public IVector getWeightsNew() {
    return weightsNew;
  }

  public void setWeightsNew(IVector weightsNew) {
    this.weightsNew = weightsNew;
  }

  public IMatrix getCoordinates() {
    return coordinates;
  }

  public void setCoordinates(IMatrix coordinates) {
    this.coordinates = coordinates;
  }

  public IVector getLoadsX() {
    return loadsX;
  }

  public void setLoadsX(IVector loadsX) {
    this.loadsX = loadsX;
  }

  public IVector getLoadsY() {
    return loadsY;
  }

  public void setLoadsY(IVector loadsY) {
    this.loadsY = loadsY;
  }

  public IVector getLoadsXNew() {
    return loadsXNew;
  }

  public void setLoadsXNew(IVector loadsXNew) {
    this.loadsXNew = loadsXNew;
  }

  public IVector getLoadsYNew() {
    return loadsYNew;
  }

  public void setLoadsYNew(IVector loadsYNew) {
    this.loadsYNew = loadsYNew;
  }
  

}
