package br.ufmg.dees.insane.util.linearalgebra;

import java.io.Serializable;

public class SparsePetscMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Size of the square matrix.
   */
  public int n;
  
  /**
   * Number of rows. 
   */
  public int nrows;
  
  /**
   * Values 
   */
  public double[] ax;
  
  /**
   * 
   */
  public int[] rowPtr;
  
  /**
   * Pointer of columns for the sparse matrix row-oriented
   */
  public int[] colPtr;

  /**
   * Total number of nonzeros
   */
  public int nnz;
  
  /**
   * Number of non-zeros inside the rank's diagonal 
   */
  int[] dnnz;
  
  /**
   * Number of non-zeros outside the rank's diagonal
   */
  int[] onnz;
  
  /**Constructor for the Sparse Petsc Matrix in the form of row-oriented
   * @param rowPtr array containing the 
   * @param colPtr array containing the
   */
  public SparsePetscMatrix(int[] rowPtr, int[] colPtr) {
    this.nnz = colPtr.length;
    this.setNumCol(n);
    this.setNumRow(n);
    this.setRowPointer(rowPtr);
    this.setColumnPointer(colPtr);
    this.setAx(new double[this.nnz]);
  }
  
  public double[] getAx() {
    return ax;
  }

  public void setAx(double[] ax) {
    this.ax = ax;
  }

  public int[] getRowPointer() {
    return rowPtr;
  }

  public void setRowPointer(int[] rowPtr) {
    this.rowPtr = rowPtr;
  }

  public int[] getColumnPointer() {
    return colPtr;
  }

  public void setColumnPointer(int[] colPtr) {
    this.colPtr = colPtr;
  }

  public int getNnz() {
    return nnz;
  }

  public void setNnz(int nnz) {
    this.nnz = nnz;
  }

  public int[] getDnnz() {
    return dnnz;
  }

  public void setDnnz(int[] dnnz) {
    this.dnnz = dnnz;
  }

  public int[] getOnnz() {
    return onnz;
  }

  public void setOnnz(int[] onnz) {
    this.onnz = onnz;
  }


}
