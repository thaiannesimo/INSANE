package br.ufmg.dees.insane.model.igamodel.refinament;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class HRefinament2D {

  private IMatrix coordinates;
  private IVector weights;
  private IVector knotVectorOldXi;
  private IVector knotVectorOldEta;
  private double knotIns;
  private int poly;
  private int dir;
  private int dimension;

  private IMatrix controlPointsNew;
  private IVector knotVectorNewXi;
  private IVector knotVectorNewEta;
  private IVector weightsNew;

  public HRefinament2D() {

  }

  public void makeHRefinament2D() {
    int numberOfControlPointX = this.getKnotVectorOldXi().getSize() - this.getPoly() - 1;
    int numberOfControlPointY = this.getKnotVectorOldEta().getSize() - this.getPoly() - 1;
    IMatrix controlPointsOld = new IMatrix(numberOfControlPointX * numberOfControlPointY, this.getDimension());
    IVector weightsOld = new IVector(numberOfControlPointX * numberOfControlPointY);

    for (int i = 0; i < numberOfControlPointX * numberOfControlPointY; i++) {
      for (int j = 0; j < this.getDimension(); j++) {

        // double value = this.getCoordinates().getElement(i, j) *
        // this.getWeights().getElement(i);
        double value = this.getCoordinates().getElement(i, j);
        controlPointsOld.setElement(i, j, value);
      }
      double valueW = this.getWeights().getElement(i);
      weightsOld.setElement(i, valueW);
    }

    if (dir == 1) {

      IMatrix controlPointsNew = new IMatrix((numberOfControlPointX + 1) * numberOfControlPointY, this.getDimension());
      IVector weightsNew = new IVector((numberOfControlPointX + 1) * numberOfControlPointY);

      IVector knotVectorNewXi = new IVector(this.getKnotVectorOldXi().getSize());
      knotVectorNewXi.set(getKnotVectorOldXi());
      knotVectorNewXi.expands(knotIns);
      knotVectorNewXi = knotVectorNewXi.sort(knotVectorNewXi);

      this.setKnotVectorNewXi(knotVectorNewXi);
      this.setKnotVectorNewEta(this.getKnotVectorOldEta());

      int k = knotVectorNewXi.findIndex(knotVectorNewXi, knotIns) - 1;

      int count1 = 0;
      int count2 = 0;
      for (int j = 0; j < numberOfControlPointY; j++) {

        for (int i = 0; i < k - poly + 1; i++) {
          controlPointsNew.setElement(i + count1, 0, (controlPointsOld.getElement(i + count2, 0)));
          controlPointsNew.setElement(i + count1, 1, (controlPointsOld.getElement(i + count2, 1)));
          weightsNew.setElement(i + count1, weightsOld.getElement(i + count2));
        }
        for (int i = k - poly + 1; i < k + 1; i++) {
          double alpha = (knotIns - this.getKnotVectorOldXi().getElement(i)) / (this.getKnotVectorOldXi().getElement(i + poly) - this.getKnotVectorOldXi().getElement(i));
          double controlPointX = alpha * controlPointsOld.getElement(i + count2, 0) + (1 - alpha) * controlPointsOld.getElement(i + count2 - 1, 0);
          double controlPointY = alpha * controlPointsOld.getElement(i + count2, 1) + (1 - alpha) * controlPointsOld.getElement(i + count2 - 1, 1);
          double weightF = alpha * weightsOld.getElement(i + count2) + (1 - alpha) * weightsOld.getElement(i + count2 - 1);
          controlPointsNew.setElement(i + count1, 0, controlPointX);
          controlPointsNew.setElement(i + count1, 1, controlPointY);
          weightsNew.setElement(i + count1, weightF);

        }
        for (int i = k + 1; i < numberOfControlPointX + 1; i++) {
          controlPointsNew.setElement(i + count1, 0, (controlPointsOld.getElement(i + count2 - 1, 0)));
          controlPointsNew.setElement(i + count1, 1, (controlPointsOld.getElement(i + count2 - 1, 1)));
          weightsNew.setElement(i + count1,weightsOld.getElement(i + count2 - 1));
        }

        count1 = count1 + numberOfControlPointX + 1;
        count2 = count2 + numberOfControlPointX;
      }
      //System.out.println(controlPointsNew);
      //System.out.println(weightsNew);
      this.setControlPointsNew(controlPointsNew);
      this.setWeightsNew(weightsNew);
    }

    if (dir == 2) {

      IMatrix controlPointsNew = new IMatrix((numberOfControlPointY + 1) * numberOfControlPointX, this.getDimension());
      IVector weightsNew = new IVector((numberOfControlPointY + 1) * numberOfControlPointX);

      IVector knotVectorNewEta = new IVector(this.getKnotVectorOldEta().getSize());
      knotVectorNewEta.set(getKnotVectorOldEta());
      knotVectorNewEta.expands(knotIns);
      knotVectorNewEta = knotVectorNewEta.sort(knotVectorNewEta);

      this.setKnotVectorNewEta(knotVectorNewEta);
      this.setKnotVectorNewXi(this.getKnotVectorOldXi());

      int k = knotVectorNewEta.findIndex(knotVectorNewEta, knotIns) - 1;

      int count1 = 0;
      int count2 = 0;
      int count3 = 0;
      // for (int j = 0; j < numberOfControlPointX; j++) {

      for (int i = 0; i < k - poly + 1; i++) {

        for (int j = 0; j < numberOfControlPointX; j++) {
          controlPointsNew.setElement(i + j + count1, 0, (controlPointsOld.getElement(i + j + count2, 0)));
          controlPointsNew.setElement(i + j + count1, 1, (controlPointsOld.getElement(i + j + count2, 1)));
          weightsNew.setElement(i + j + count1,weightsOld.getElement(i + j + count2));
        }
        count1 = count1 + numberOfControlPointX - 1;
        count2 = count2 + numberOfControlPointX - 1;
        count3 = count3 + numberOfControlPointX - 1;

      }

      count3 = count3 - numberOfControlPointX + 1;

      for (int i = k - poly + 1; i < k + 1; i++) {

        for (int j = 0; j < numberOfControlPointX; j++) {

          double alpha = (knotIns - this.getKnotVectorOldEta().getElement(i)) / (this.getKnotVectorOldEta().getElement(i + poly) - this.getKnotVectorOldEta().getElement(i));
          double controlPointX = alpha * controlPointsOld.getElement(i + j + count2, 0) + (1 - alpha) * controlPointsOld.getElement(i + j + count3 - 1, 0);
          double controlPointY = alpha * controlPointsOld.getElement(i + j + count2, 1) + (1 - alpha) * controlPointsOld.getElement(i + j + count3 - 1, 1);
          double weightF = alpha * weightsOld.getElement(i + j + count2) + (1 - alpha) * weightsOld.getElement(i + j + count3 - 1);
          controlPointsNew.setElement(i + count1, 0, controlPointX);
          controlPointsNew.setElement(i + count1, 1, controlPointY);
          weightsNew.setElement(i + count1, weightF);
          count1++;
          // count2++;
        }

        count1 = count1 - 1;
        count2 = count2 + numberOfControlPointX - 1;
        count3 = count3 + numberOfControlPointX - 1;

      }
      count3--;
      for (int i = k + 1; i < numberOfControlPointY + 1; i++) {
        for (int j = 0; j < numberOfControlPointX; j++) {
          controlPointsNew.setElement(i + j + count1, 0, (controlPointsOld.getElement(i + j + count3, 0)));
          controlPointsNew.setElement(i + j + count1, 1, (controlPointsOld.getElement(i + j + count3, 1)));
          weightsNew.setElement(i + j + count1, weightsOld.getElement(i + j + count3));

        }
        count3 = count3 + numberOfControlPointX - 1;
        count1 = count1 + numberOfControlPointX - 1;
      }

      // count1 = count1 + numberOfControlPointY + 1;
      // count2 = count2 + numberOfControlPointY;
      //System.out.println(controlPointsNew);
      //System.out.println(weightsNew);
      this.setControlPointsNew(controlPointsNew);
      this.setWeightsNew(weightsNew);
    }
    // System.out.println(controlPointsNew);
    // this.setControlPointsNew(controlPointsNew);
    // }

  }

  public IMatrix getCoordinates() {
    return coordinates;
  }

  public void setCoordinates(IMatrix coordinates) {
    this.coordinates = coordinates;
  }

  public IVector getWeights() {
    return weights;
  }

  public void setWeights(IVector weights) {
    this.weights = weights;
  }

  public IVector getKnotVectorOldXi() {
    return knotVectorOldXi;
  }

  public void setKnotVectorOldXi(IVector knotVectorOldXi) {
    this.knotVectorOldXi = knotVectorOldXi;
  }

  public IVector getKnotVectorOldEta() {
    return knotVectorOldEta;
  }

  public void setKnotVectorOldEta(IVector knotVectorOldEta) {
    this.knotVectorOldEta = knotVectorOldEta;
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

  public int getDir() {
    return dir;
  }

  public void setDir(int dir) {
    this.dir = dir;
  }

  public int getDimension() {
    return dimension;
  }

  public void setDimension(int dimension) {
    this.dimension = dimension;
  }

  public IMatrix getControlPointsNew() {
    return controlPointsNew;
  }

  public void setControlPointsNew(IMatrix controlPointsNew) {
    this.controlPointsNew = controlPointsNew;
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

  public IVector getWeightsNew() {
    return weightsNew;
  }

  public void setWeightsNew(IVector weightsNew) {
    this.weightsNew = weightsNew;
  }

}
