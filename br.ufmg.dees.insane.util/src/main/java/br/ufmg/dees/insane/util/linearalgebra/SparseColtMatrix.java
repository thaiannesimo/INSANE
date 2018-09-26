package br.ufmg.dees.insane.util.linearalgebra;

import cern.colt.matrix.tdouble.impl.SparseDoubleMatrix2D;

import java.io.Serializable;


public class SparseColtMatrix extends IMatrix implements Serializable, Cloneable {


  private static final long serialVersionUID = 1L;

  private SparseDoubleMatrix2D matrix;
  
  public SparseColtMatrix(int nRow, int nCol) {
    super();
    this.matrix = new SparseDoubleMatrix2D(nRow, nCol);
  }
  
  public void setElement(int row, int column, double value) {
    this.matrix.setQuick(row, column, value);
  }
  
  public double getElement(int row, int column, double value) {
    return this.matrix.get(row, column);
  }
  
  public int getNumCol() {
    return this.matrix.columns();
  }
  
  public int getNumRow() {
    return this.matrix.rows();
  }
  
}
