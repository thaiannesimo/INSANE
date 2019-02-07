package br.ufmg.dees.insane.util.linearalgebra;

import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix2D;

import java.io.Serializable;


public class DenseColtMatrix extends IMatrix implements Serializable, Cloneable {
  
  private static final long serialVersionUID = 1L;

  private DenseDoubleMatrix2D matrix;
  
  public DenseColtMatrix(int nRow, int nCol) {
    super();
    this.matrix = new DenseDoubleMatrix2D(nRow, nCol);
  }
  
  public DenseColtMatrix(double[][]  a) {
    super();
    this.matrix = new DenseDoubleMatrix2D(a);
  }
  
  public DenseDoubleMatrix2D getMatrixColt() {
    return this.matrix;
  }
  
  @Override
  public void setElement(int row, int column, double value) {
    this.matrix.setQuick(row, column, value);
  }
  
  @Override
  public double getElement(int row, int column) {
    return this.matrix.get(row, column);
  }
  
  @Override
  public int getNumCol() {
    return this.matrix.columns();
  }
  
  @Override
  public int getNumRow() {
    return this.matrix.rows();
  }  
}
