package br.ufmg.dees.insane.util.linearalgebra;

import java.io.Serializable;

import cern.colt.matrix.tdouble.impl.SparseDoubleMatrix2D;


public class SparseColtMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private SparseDoubleMatrix2D matrix;
  
  /**Constructor for the SparseColtMatrix class.
   * @param nRow number of rows
   * @param nCol number of columns
   */
  public SparseColtMatrix(int nRow, int nCol) {
    super();
    this.matrix = new SparseDoubleMatrix2D(nRow, nCol);
  }
  
  /**Constructor for the SparseColtMatrix class.
   * @param nRow number of rows
   * @param nCol number of columns
   * @param nnz number of nonzero values
   */
  public SparseColtMatrix(int nRow, int nCol, int nnz) {
    super();
    this.matrix = new SparseDoubleMatrix2D(nRow, nCol);
    this.matrix.ensureCapacity(nnz);
  }
  
  /**Constructor for the SparseColtMatrix class.
   * @param a a double array of array
   */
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
  
  /**Returns the SparseDoubleMatrix2D inside the SparseColtMatrix implementation.
   * @return a sparsedoublematrix2d
   */
  public SparseDoubleMatrix2D getMatrixColt() {
    return this.matrix;
  }

  /**Allocate memory for the number of nonzeros in the sparse matrix.
   * @param nnz number of nonzero
   */
  public void setNnz(int nnz) {
    this.matrix.ensureCapacity(nnz);
  }
}
