package br.ufmg.dees.insane.util.linearalgebra;

import java.io.Serializable;

public class SparsePetscMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Size of the square matrix.
   */
  private int n;
  
  /**
   * Number of rows. 
   */
  private int nrows;
  
  public int rank;
  
  /**
   * Values 
   */
  private double[] ax;
  
  /**
   * 
   */
  private int[] rowPtr;
  
  /**
   * Pointer of columns for the sparse matrix row-oriented
   */
  private int[] colPtr;

  private int[] colPtrMapped;
  
  /**
   * Total number of nonzeros
   */
  private int nnz;
  
  /**
   * Number of non-zeros inside the rank's diagonal 
   */
  private int[] dnnz;
  
  /**
   * Number of non-zeros outside the rank's diagonal
   */
  private int[] onnz;
  
  private int sizeOfXuLocal;
  
  private int sizeOfXuGlobal;
  
  private long communicator;
  
  private int iCache;
  private int jCache;
  private int kCache;
  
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

  public int getSizeOfXuGlobal() {
    return sizeOfXuGlobal;
  }
  
  public void setSizeOfXuGlobal(int sizeOfXuGlobal) {
    this.sizeOfXuGlobal = sizeOfXuGlobal;
  }
  
  public int getSizeOfXuLocal() {
    return sizeOfXuLocal;
  }
  
  public void setSizeOfXuLocal(int sizeOfXuLocal) {
    this.sizeOfXuLocal = sizeOfXuLocal;
  }
  
  public long getCommunicator() {
    return communicator;
  }
  
  public void setCommunicator(long communicator) {
    this.communicator = communicator;
  }
  
  /**
   * Performs a binary search in order to locate an index in the sparse data structure.
   * @param i the row index.
   * @param low the left index of the search range.
   * @param high the right index of the search range.
   * @return the index location in the row pointer ai int[] vector. If the row i is outside the range, returns -1.
   */
  private int binarySearch(int i, int low, int high) {
    int middle = low + (high - low) / 2;
    int imiddle = colPtr[middle];
    int ilow = colPtr[low];
    int ihigh = colPtr[high];

    if (i == imiddle && i == ilow && i == ihigh) {
      return middle;
    } else if (i <= imiddle && i >= ilow) {
      return binarySearch(i, low, middle);
    } else if (i >= imiddle && i <= ihigh) {
      return binarySearch(i, middle + 1, high);
    } else {
      return -1;
    }
  }

  /**
   * Performs a binary search in order to locate an index in the sparse data structure.
   * @param i the row index.
   * @param j the column index.
   * @param low the left index of the search range (inclusive).
   * @param high the right index of the search range (inclusive).
   * @return the index location in the row pointer ai int[] vector. Returns -1 if entry (i, j) is outside the sparse
   *         range.
   */
  private int binarySearch(int i, int j, int low, int high) {
    // Check cache to avoid performing the same search
    if (iCache == i && jCache == j) {
      return kCache;
    }

    int middle = low + (high - low) / 2;
    int imiddle = colPtr[middle];
    int ilow = colPtr[low];
    int ihigh = colPtr[high];

    if (j == imiddle && j == ilow && j == ihigh) {
      // Sets cache.
      iCache = i;
      jCache = j;
      kCache = middle;
      return middle;
    } else if (j <= imiddle && j >= ilow) {
      return binarySearch(i, j, low, middle);
    } else if (j >= imiddle && j <= ihigh) {
      return binarySearch(i, j, middle + 1, high);
    } else {
      return -1;
    }
  }

  @Override
  public void setElement(int i, int j, double value) {
    int k = binarySearch(i, j, rowPtr[i], rowPtr[i + 1] - 1);
    if (k >= 0) {
      ax[k] = value;
    } else {
      System.out.printf("*** Error in SparseMatrix:SetElement(). Entry (%d, %d) is outside the sparse pattern ***\n", i, j);
      System.out.println("*** Exiting ***");
      System.exit(-1);
    }
  }

  @Override
  public double getElement(int i, int j) {
    int k = binarySearch(i, j, rowPtr[i], rowPtr[i + 1] - 1);
    if (k >= 0) {
      return ax[k];
    } else {
      // System.out.printf("*** Error in SparseMatrix:GetElement(%d, %d) ***\n",
      // i, j);
      return 0;
    }
  }

  public int[] getColPtrMapped() {
    return colPtrMapped;
  }

  public void setColPtrMapped(int[] colPtrMapped) {
    this.colPtrMapped = colPtrMapped;
  }
  
}
