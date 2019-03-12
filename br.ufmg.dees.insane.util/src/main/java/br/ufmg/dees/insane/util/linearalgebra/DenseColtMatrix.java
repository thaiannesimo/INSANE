package br.ufmg.dees.insane.util.linearalgebra;

import java.io.Serializable;

import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix2D;


public class DenseColtMatrix extends IMatrix implements Serializable, Cloneable {
  
  private static final long serialVersionUID = 1L;

  /** The instance of a Double Dense Matrix 2D from ParallelColt. */
  private DenseDoubleMatrix2D matrix;
  
  /**Constructs a Dense Matrix from the number of rows and columns.
   * @param nRow number of rows
   * @param nCol number of columns
   */
  public DenseColtMatrix(int nRow, int nCol) {
    super();
    this.matrix = new DenseDoubleMatrix2D(nRow, nCol);
  }
  
  /**Constructs a Dense Matrix from an two dimensional array.
   * @param a a new Dense Matrix
   */
  public DenseColtMatrix(double[][]  a) {
    super();
    this.matrix = new DenseDoubleMatrix2D(a);
  }
  
  /**Returns the instance of a Double Dense Matrix 2d from ParallelColt.
   * @return a double dense matrix
   */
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
