package br.ufmg.dees.insane.model.igamodel.refinament;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PRefinamentB {

  private int p;
  private IVector u;
  private IMatrix pW;

  private int t;

  private IVector uH;
  private IMatrix qW;

  private IVector uX;
  private IVector uY;

  private IVector weights;
  private IVector weightsNew;
  
  private IVector loadsX;
  private IVector loadsXNew;
  
  private IVector loadsY;
  private IVector loadsYNew;

  public PRefinamentB() {
  }

  public void makePRefinamentB() {
    int n = this.getpW().getNumRow();
    int t = this.getT();
    int p = this.getP();

    IMatrix pW = this.getpW();

    IVector weights = this.getWeights();
    IVector weightsNew = new IVector(n + t);

    IMatrix qW = new IMatrix(n + t, 2);
    qW.setZero();

    for (int i = 0; i <= p; i++) {

      qW.setElement(i, 0, pW.getElement(i, 0));
      qW.setElement(i, 1, pW.getElement(i, 1));

      weightsNew.setElement(i, weights.getElement(i));
    }
    int count = 0;
    for (int j = 1; j <= t; j++) {
      qW.setElement(p + j, 0, qW.getElement(p + j - 1, 0));
      qW.setElement(p + j, 1, qW.getElement(p + j - 1, 1));

      weightsNew.setElement(p + j, weightsNew.getElement(p + j - 1));

      for (int k = p + j - 1; k >= 1; k--) {
        double aux = p + count + 1;
        double alfa = k / aux;
        double auxX = alfa * qW.getElement(k - 1, 0) + (1 - alfa) * qW.getElement(k, 0);
        double auxY = alfa * qW.getElement(k - 1, 1) + (1 - alfa) * qW.getElement(k, 1);

        double weight = alfa * weightsNew.getElement(k - 1) + (1 - alfa) * weightsNew.getElement(k);

        qW.setElement(k, 0, auxX);
        qW.setElement(k, 1, auxY);

        weightsNew.setElement(k, weight);
      }
      count++;

    }

    this.setqW(qW);

    this.setWeightsNew(weightsNew);

    int total = this.getqW().getNumRow() + p + t + 1;
    IVector u = new IVector(total);
    for (int i = 0; i < total / 2; i++) {
      u.setElement(i, 0);
    }
    for (int i = total / 2; i < total; i++) {
      u.setElement(i, 1);
    }

    this.setuH(u);

  }

  public void makePRefinamentB2D() {

    int n = this.getpW().getNumRow();
    int t = this.getT();
    int p = this.getP();

    double nn = Math.sqrt(n);

    IMatrix pW = this.getpW();
    IVector weights = this.getWeights();

    IMatrix[] qWAuxXArray = new IMatrix[(int) nn];
    IVector[] weightsAuxXArray = new IVector[(int) nn];

    for (int block = 0; block < (int) nn; block++) {

      IMatrix pWAux = new IMatrix((int) nn, 2);
      IVector weightsAux = new IVector((int) nn);

      for (int aux = 0; aux < (int) nn; aux++) {

        pWAux.setElement(aux, 0, pW.getElement(aux + (block * (p + 1)), 0));
        pWAux.setElement(aux, 1, pW.getElement(aux + (block * (p + 1)), 1));

        weightsAux.setElement(aux, weights.getElement(aux + (block * (p + 1))));

      }

      IMatrix qWAuxX = new IMatrix((int) nn + t, 2);
      IVector weightsAuxX = new IVector((int) nn + t);

      for (int i = 0; i <= p; i++) {

        qWAuxX.setElement(i, 0, pWAux.getElement(i, 0));
        qWAuxX.setElement(i, 1, pWAux.getElement(i, 1));

        weightsAuxX.setElement(i, weightsAux.getElement(i));

      }
      int count = 0;
      for (int j = 1; j <= t; j++) {
        qWAuxX.setElement(p + j, 0, qWAuxX.getElement(p + j - 1, 0));
        qWAuxX.setElement(p + j, 1, qWAuxX.getElement(p + j - 1, 1));

        weightsAuxX.setElement(p + j, weightsAuxX.getElement(p + j - 1));

        for (int k = p + j - 1; k >= 1; k--) {
          double aux = p + count + 1;
          double alfa = k / aux;
          double auxX = alfa * qWAuxX.getElement(k - 1, 0) + (1 - alfa) * qWAuxX.getElement(k, 0);
          double auxY = alfa * qWAuxX.getElement(k - 1, 1) + (1 - alfa) * qWAuxX.getElement(k, 1);

          double weight = alfa * weightsAuxX.getElement(k - 1) + (1 - alfa) * weightsAuxX.getElement(k);

          qWAuxX.setElement(k, 0, auxX);
          qWAuxX.setElement(k, 1, auxY);

          weightsAuxX.setElement(k, weight);

        }
        count++;

      }

      qWAuxXArray[block] = qWAuxX;
      weightsAuxXArray[block] = weightsAuxX;

    }

    int countLei = 0;
    IMatrix pWNew = new IMatrix(((int) nn + t) * (int) nn, 2);
    IVector weightsNewAux = new IVector(((int) nn + t) * (int) nn);

    for (int matrix = 0; matrix < qWAuxXArray.length; matrix++) {
      IMatrix aux = qWAuxXArray[matrix];
      IVector aux2 = weightsAuxXArray[matrix];

      for (int lei = 0; lei < aux.getNumRow(); lei++) {
        pWNew.setElement(countLei, 0, aux.getElement(lei, 0));
        pWNew.setElement(countLei, 1, aux.getElement(lei, 1));

        weightsNewAux.setElement(countLei, aux2.getElement(lei));

        countLei++;
      }

    }
    pW = pWNew;
    weights = weightsNewAux;

    double nnNew = nn + t;

    IMatrix[] qWAuxYArray = new IMatrix[(int) nnNew];
    IVector[] weightsAuxYArray = new IVector[(int) nnNew];

    for (int block = 0; block < nnNew; block++) {

      IMatrix pWAux = new IMatrix((int) nn, 2);
      IVector weightsAux = new IVector((int) nn);

      for (int aux = 0; aux < (int) nn; aux++) {

        if (aux == 0) {
          pWAux.setElement(aux, 0, pW.getElement((block), 0));
          pWAux.setElement(aux, 1, pW.getElement((block), 1));

          weightsAux.setElement(aux, weights.getElement(block));
        } else {

          pWAux.setElement(aux, 0, pW.getElement(aux * (p + t + 1) + block, 0));
          pWAux.setElement(aux, 1, pW.getElement(aux * (p + t + 1) + block, 1));

          weightsAux.setElement(aux, weights.getElement(aux * (p + t + 1) + block));
        }

      }

      IMatrix qWAuxY = new IMatrix((int) nn + t, 2);
      IVector weightsAuxY = new IVector((int) nn + t);

      for (int i = 0; i <= p; i++) {

        qWAuxY.setElement(i, 0, pWAux.getElement(i, 0));
        qWAuxY.setElement(i, 1, pWAux.getElement(i, 1));

        weightsAuxY.setElement(i, weightsAux.getElement(i));
      }
      int count = 0;
      for (int j = 1; j <= t; j++) {
        qWAuxY.setElement(p + j, 0, qWAuxY.getElement(p + j - 1, 0));
        qWAuxY.setElement(p + j, 1, qWAuxY.getElement(p + j - 1, 1));
        weightsAuxY.setElement(p + j, weightsAuxY.getElement(p + j - 1));

        for (int k = p + j - 1; k >= 1; k--) {
          double aux = p + count + 1;
          double alfa = k / aux;
          double auxX = alfa * qWAuxY.getElement(k - 1, 0) + (1 - alfa) * qWAuxY.getElement(k, 0);
          double auxY = alfa * qWAuxY.getElement(k - 1, 1) + (1 - alfa) * qWAuxY.getElement(k, 1);

          double weight = alfa * weightsAuxY.getElement(k - 1) + (1 - alfa) * weightsAuxY.getElement(k);

          qWAuxY.setElement(k, 0, auxX);
          qWAuxY.setElement(k, 1, auxY);

          weightsAuxY.setElement(k, weight);

        }
        count++;

      }
      qWAuxYArray[block] = qWAuxY;
      weightsAuxYArray[block] = weightsAuxY;
    }

    IMatrix qW = new IMatrix(((int) nn + t) * ((int) nn + t), 2);
    qW.setZero();

    IVector weightsNew = new IVector(((int) nn + t) * ((int) nn + t));
    weightsNew.zero();

    countLei = 0;
    int countSet = 0;

    for (int matrix = 0; matrix < qWAuxYArray.length; matrix++) {
      countSet = 0;
      IMatrix aux = qWAuxYArray[matrix];
      IVector aux2 = weightsAuxYArray[matrix];

      for (int elm = 0; elm < aux.getNumRow(); elm++) {
        qW.setElement(countSet * (int) nnNew + matrix, 0, aux.getElement(elm, 0));
        qW.setElement(countSet * (int) nnNew + matrix, 1, aux.getElement(elm, 1));

        weightsNew.setElement(countSet * (int) nnNew + matrix, aux2.getElement(elm));
        countSet++;
      }

    }

    this.setqW(qW);
    this.setWeightsNew(weightsNew);

    double numRow = Math.sqrt(this.getqW().getNumRow());

    int total = (int) numRow + p + t + 1;
    IVector u = new IVector(total);
    for (int i = 0; i < total / 2; i++) {
      u.setElement(i, 0);
    }
    for (int i = total / 2; i < total; i++) {
      u.setElement(i, 1);
    }

    this.setuH(u);

  }
  
  public void makePRefinamentBLoad() {
    int n = this.getpW().getNumRow();
    int t = this.getT();
    int p = this.getP();

    IMatrix pW = this.getpW();

    IVector loadsX = this.getLoadsX();
    IVector loadsXNew = new IVector(n + t);
    
    IVector loadsY = this.loadsY;
    IVector loadsYNew = new IVector(n + t);

    IMatrix qW = new IMatrix(n + t, 2);
    qW.setZero();

    for (int i = 0; i <= p; i++) {

      qW.setElement(i, 0, pW.getElement(i, 0));
      qW.setElement(i, 1, pW.getElement(i, 1));

      loadsXNew.setElement(i, loadsX.getElement(i));
      loadsYNew.setElement(i, loadsY.getElement(i));
    }
    int count = 0;
    for (int j = 1; j <= t; j++) {
      qW.setElement(p + j, 0, qW.getElement(p + j - 1, 0));
      qW.setElement(p + j, 1, qW.getElement(p + j - 1, 1));

      loadsXNew.setElement(p + j, loadsXNew.getElement(p + j - 1));
      loadsYNew.setElement(p + j, loadsYNew.getElement(p + j - 1));

      for (int k = p + j - 1; k >= 1; k--) {
        double aux = p + count + 1;
        double alfa = k / aux;
        double auxX = alfa * qW.getElement(k - 1, 0) + (1 - alfa) * qW.getElement(k, 0);
        double auxY = alfa * qW.getElement(k - 1, 1) + (1 - alfa) * qW.getElement(k, 1);

        double loadX = alfa * loadsXNew.getElement(k - 1) + (1 - alfa) * loadsXNew.getElement(k);
        double loadY = alfa * loadsYNew.getElement(k - 1) + (1 - alfa) * loadsYNew.getElement(k);

        qW.setElement(k, 0, auxX);
        qW.setElement(k, 1, auxY);

        loadsXNew.setElement(k, loadX);
        loadsYNew.setElement(k, loadY);
      }
      count++;

    }

    this.setqW(qW);

    this.setLoadsXNew(loadsXNew);
    this.setLoadsYNew(loadsYNew);

    int total = this.getqW().getNumRow() + p + t + 1;
    IVector u = new IVector(total);
    for (int i = 0; i < total / 2; i++) {
      u.setElement(i, 0);
    }
    for (int i = total / 2; i < total; i++) {
      u.setElement(i, 1);
    }

    this.setuH(u);

  }

  public int getP() {
    return p;
  }

  public void setP(int p) {
    this.p = p;
  }

  public IVector getU() {
    return u;
  }

  public void setU(IVector u) {
    this.u = u;
  }

  public IMatrix getpW() {
    return pW;
  }

  public void setpW(IMatrix pW) {
    this.pW = pW;
  }

  public int getT() {
    return t;
  }

  public void setT(int t) {
    this.t = t;
  }

  public IVector getuH() {
    return uH;
  }

  public void setuH(IVector uH) {
    this.uH = uH;
  }

  public IMatrix getqW() {
    return qW;
  }

  public void setqW(IMatrix qW) {
    this.qW = qW;
  }

  public IVector getuX() {
    return uX;
  }

  public void setuX(IVector uX) {
    this.uX = uX;
  }

  public IVector getuY() {
    return uY;
  }

  public void setuY(IVector uY) {
    this.uY = uY;
  }

  public IVector getWeights() {
    return weights;
  }

  public void setWeights(IVector weights) {
    this.weights = weights;
  }

  public IVector getWeightsNew() {
    return weightsNew;
  }

  public void setWeightsNew(IVector weightsNew) {
    this.weightsNew = weightsNew;
  }

  public IVector getLoadsX() {
    return loadsX;
  }

  public void setLoadsX(IVector loadsX) {
    this.loadsX = loadsX;
  }

  public IVector getLoadsXNew() {
    return loadsXNew;
  }

  public void setLoadsXNew(IVector loadsXNew) {
    this.loadsXNew = loadsXNew;
  }

  public IVector getLoadsY() {
    return loadsY;
  }

  public void setLoadsY(IVector loadsY) {
    this.loadsY = loadsY;
  }

  public IVector getLoadsYNew() {
    return loadsYNew;
  }

  public void setLoadsYNew(IVector loadsYNew) {
    this.loadsYNew = loadsYNew;
  }
  

}
