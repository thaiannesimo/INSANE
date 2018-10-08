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
  
  public SparseColtMatrix(double[][]  a) {
    super();
    this.matrix = new SparseDoubleMatrix2D(a);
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
  
  public SparseDoubleMatrix2D getMatrixColt() {
    return this.matrix;
  }
  
  public static class SparseColtMatrixFactory implements MatrixFactory {

    public SparseColtMatrixFactory() {
      
    }
    
    @Override
    public IMatrix createMatrix(int nRow, int nCol) {
      return new SparseColtMatrix(nRow, nCol);
    }
    
  }
  
}
