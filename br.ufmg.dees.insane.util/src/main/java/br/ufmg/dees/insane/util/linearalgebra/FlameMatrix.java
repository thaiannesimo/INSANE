/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.util.linearalgebra;

import java.io.IOException;
import java.io.Serializable;
import java.util.Map;

/**
 * A double precision general matrix. Numbering begins with zero. Stores the
 * matrix column after column in a single vector (FORTRAN style).
 * 
 * @author Marcella Andrade, Ramon P Silva
 * @since Apr 2015, last modified February 2019, 2021.
 */
public class FlameMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private double[] flameVector;

  /**
   * Constructor.
   * 
   * @param nRow number of rows of this matrix.
   * @param nCol number of columns of this matrix.
   */
  public FlameMatrix(int nRow, int nCol) {
    setNumRow(nRow);
    setNumCol(nCol);
    flameVector = new double[nRow * nCol];
  }

  /**
   * Constructs a flame matrix from the data structure of a Suite Sparse matrix.
   * 
   * @param ai A vector of integers, size nnz, containing the row pointer within each column.
   * @param ap The column pointer, size n+1.
   * @param ax A vector of doubles, size nnz, containing the value of the sparse
   *           matrix at the position specified by ap(j), ai(k).
   */
  public FlameMatrix(int[] ai, int[] ap, double[] ax) {
    int n = ap.length - 1;
    setNumCol(n);
    setNumRow(n);
    flameVector = new double[n * n];
    int i;
    double x;
    for (int j = 0; j < n; j++) {
      for (int k = ap[j]; k < ap[j + 1]; k++) {
        i = ai[k];
        x = ax[k];
        this.setElement(i, j, x);
      }
    }
  }

  /**
   * Constructs a flame matrix from an IMatrix.
   * 
   * @param a input IMatrix.
   */
  public FlameMatrix(IMatrix a) {
    int n = a.getNumCol();
    int m = a.getNumRow();
    setNumCol(n);
    setNumRow(m);
    this.flameVector = new double[m * n];

    for (int j = 0; j < n; j++) {
      for (int i = 0; i < m; i++) {
        this.setElement(i, j, a.getElement(i, j));
      }
    }
  }

  /**
   * Constructs a flame matrix from a FlameMatrix.
   * 
   * @param a input FlameMatrix.
   */
  public FlameMatrix(FlameMatrix a) {
    int n = a.getNumCol();
    int m = a.getNumRow();
    setNumCol(n);
    setNumRow(m);
    this.flameVector = new double[m * n];

    for (int j = 0; j < n; j++) {
      for (int i = 0; i < m; i++) {
        this.setElement(i, j, a.getElement(i, j));
      }
    }
  }
  
  public double[] getFlameVector() {
    return this.flameVector;
  }
  
  /**
   * Modifies the value at the specified row and column of this matrix.
   * 
   * @param i the row number to be modified (zero indexed)
   * @param j the column number to be modified (zero indexed)
   * @param value the new matrix element value
   */
  @Override
  public void setElement(int i, int j, double value) {
    this.flameVector[i + j * getNumRow()] = value;
  }

  /**
   * Retrieves the value at the specified row and column of this matrix.
   * 
   * @param i the row number to be retrieved (zero indexed)
   * @param j the column number to be retrieved (zero indexed)
   * @return the value at the indexed element
   */
  @Override
  public double getElement(int i, int j) {
    return flameVector[i + j * getNumRow()];
  }

  @Override
  public void dump(String msg) {
    Map<String, String> envMap = System.getenv();
    boolean dump = false;
    if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
      dump = true;
    }
    if (dump) {
      System.out.printf("*** Dump of the flame matrix %s ***\n", msg);

      for (int j = 0; j < getNumCol(); j++) {
        System.out.printf("*** column %d\n", j);
        for (int i = 0; i < getNumRow(); i++) {
          System.out.printf("%2d %2d %31.24E\n", i, j, getElement(i, j));
        }
      }
    }
  }


  /**
   * Scales this matrix by the scale factor s.
   * 
   * @param s the scalar value
   */
  @Override
  public void scale(double s) {
    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        this.setElement(i, j, this.getElement(i, j) * s);
      }
    }
  }
  
  //
  // rps
  //
  
  /**
   * Changes the size of this matrix dynamically. If the size is increased no data values will be lost. If the size is decreased, only those data
   * values whose matrix positions were eliminated will be lost.
   * 
   * @param nRow number of desired rows in this matrix
   * @param nCol number of desired columns in this matrix
   */
  @Override
  public void setSize(int nRow, int nCol) {
    FlameMatrix aux = new FlameMatrix(nRow, nCol);

    if (nRow < this.getNumRow() && nCol < this.getNumCol()) {
      for (int j = 0; j < nCol; j++) {
        for (int i = 0; i < nRow; i++) {
          aux.setElement(i, j, this.getElement(i, j));
        }
      }
    }
    if (nRow >= this.getNumRow() && nCol < this.getNumCol()) {
      for (int j = 0; j < nCol; j++) {
        for (int i = 0; i < this.getNumRow(); i++) {
          aux.setElement(i, j, this.getElement(i, j));
        }
      }
    }
    if (nRow < this.getNumRow() && nCol >= this.getNumCol()) {
      for (int j = 0; j < this.getNumCol(); j++) {
        for (int i = 0; i < nRow; i++) {
          aux.setElement(i, j, this.getElement(i, j));
        }
      }
    }
    if (nRow >= this.getNumRow() && nCol >= this.getNumCol()) {
      for (int j = 0; j < this.getNumCol(); j++) {
        for (int i = 0; i < this.getNumRow(); i++) {
          aux.setElement(i, j, this.getElement(i, j));
        }
      }
    }
    this.setNumCol(nCol);
    this.setNumRow(nRow);
    this.flameVector = aux.getFlameVector();
  }

  /**
   * Sets all the values in this matrix to zero.
   */
  @Override
  public void setZero() {
    for (int i = 0; i < this.getNumRow() * this.getNumCol(); i++) {
      this.flameVector[i] = 0;
    }
  }

  /**
   * Adds the value at the specified row and column of this matrix.
   * 
   * @param row the row number to be added (zero indexed)
   * @param column the column number to be added (zero indexed)
   * @param value to be added
   */
  @Override
  public void addElement(int row, int column, double value) {
    this.setElement(row, column, this.getElement(row, column) + value);
  }
  
  /**
   * Sets this IMatrix to the identity matrix.
   */
  @Override
  public void setIdentity() {

    for (int j = 0; j < getNumCol(); j++) {
      for (int i = 0; i < getNumRow(); i++) {
        if (i == j) {
          this.setElement(i, j, 1);
        } else {
          this.setElement(i, j, 0);
        }
      }
    }
  }

  @Override
  public Object clone() {
    FlameMatrix aux = new FlameMatrix(this);
    return aux;
  }

  /**
   * Returns true if the Object <b>obj</b> is of type <b>FlameMatrix</b> and all of the data members of <b>obj</b>
   * are equal to the corresponding data members in this <b>FlameMatrix</b>.
   * 
   * @param obj The object against with the comparison is to be made.
   * @return true or false
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if ((obj == null) || (obj.getClass() != this.getClass())) {
      return false;
    }
    FlameMatrix m = (FlameMatrix) obj;

    if (this.getNumRow() != m.getNumRow()) {
      return false;
    }
    if (this.getNumCol() != m.getNumCol()) {
      return false;
    }

    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        if (this.getElement(i, j) != ((FlameMatrix) obj).getElement(i, j)) {
          return false;
        }
      }
    }
    return true;
  }

  @Override
  public int hashCode() {
    int hash = 9;
    hash = 25 * hash + this.getNumRow();
    hash = 25 * hash + this.getNumCol();
    hash = 25 * hash + (int) this.getElement(0, 0);
    hash = 25 * hash + (int) this.getElement(this.getNumRow() - 1, this.getNumCol() - 1);
    return hash;
  }
  
  /*
   * Subtraction of this <b>Flame matrix</b> by m2 such as return = this - m2.
   * 
   * @param m2 the second <b>Flame matrix</b>
   * @return aux of type <b>FlameMatrix</b>.
   */
  @Override
  public IMatrix sub2(IMatrix m2) {

    if (this.getNumRow() != m2.getNumRow() || this.getNumCol() != m2.getNumCol()) {
      throw (new MismatchedSizeException());
    }

    IMatrix aux = new FlameMatrix(this.getNumRow(), this.getNumCol());

    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        aux.setElement(i, j, this.getElement(i, j) - m2.getElement(i, j));
      }
    }

    return aux;

  }

  /**
   * Negates the value of this FlameMatrix: this = -this.
   */
  @Override
  public void negate() {
    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        this.setElement(i, j, -this.getElement(i, j));
      }
    }
  }

  /**
   * Sets the value of this <b>Flame Matrix</b> equal to the negative of each element of the input.
   * 
   * @param m1 The source <b>flame matrix</b>.
   */
  @Override
  public void negate(IMatrix m1) {
    if (m1.getNumRow() != this.getNumRow() || m1.getNumCol() != this.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    double[] aux = ((FlameMatrix) m1).getFlameVector();
    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        this.setElement(i, j, -aux[i]);
      }
    }
  }

  //  /**
  //   * Sets this <b>Flame matrix</b> to the data structure of f1.
  //   * 
  //   * @param f1 the source <b>flame matrix</b>.
  //   */
  //  public void set(FlameMatrix f1) {
  //    this.flameVector = f1.getFlameVector();
  //    this.setNumCol(f1.getNumCol());
  //    this.setNumRow(f1.getNumRow());
  //  }
  
  /**
   * If the number of rows of this matrix is equal the number of rows of input matrix, then attaches the provided matrix (follower) at
   * right side of this matrix.
   * 
   * @param follower The provided matrix to append at right side of this matrix.
   */
  @Override
  public void followedByAtRight(IMatrix follower) {
    FlameMatrix answer = null;
    if (this.getNumRow() == 1 && this.getNumCol() == 1) {
      if (follower != null) {
        this.setSize(follower.getNumRow(), follower.getNumCol());
        answer = (FlameMatrix) follower.clone();
      }
    } else {
      if (follower == null) {
        answer = (FlameMatrix) this.clone();
      } else {
        assert this.getNumRow() == follower.getNumRow() : "The number of rows doesn't match!";
        int rows = follower.getNumRow();
        int cols = follower.getNumCol();
        answer = new FlameMatrix(this.getNumRow(), this.getNumCol() + cols);
        for (int j = 0; j < this.getNumCol(); j++) {
          for (int i = 0; i < this.getNumRow(); i++) {
            answer.setElement(i, j, this.getElement(i, j));
          }
        }
        for (int j = 0; j < cols; j++) {
          for (int i = 0; i < rows; i++) {
            answer.setElement(i, this.getNumCol() + j, follower.getElement(i, j));
          }
        }
        //this.setSize(this.getNumRow(), this.getNumCol() + cols);
      }
    }
    //this.set(answer);
    this.setNumCol(answer.getNumCol());
    this.setNumRow(answer.getNumRow());
    this.flameVector = answer.getFlameVector();
  }

  /**
   * If the number of columns of this matrix is equal the number of columns of provided follower matrix, then attaches the provided matrix (follower)
   * at lower side of this matrix.
   * 
   * @param follower The provided matrix to append at bottom of this matrix.
   */
  @Override
  public void followedByBottom(IMatrix follower) {
    FlameMatrix answer = null;
    if (this.getNumRow() == 1 && this.getNumCol() == 1) {
      if (follower != null) {
        this.setSize(follower.getNumRow(), follower.getNumCol());
        answer = (FlameMatrix) follower.clone();
      }
    } else {
      if (follower == null) {
        answer = (FlameMatrix) this.clone();
      } else {
        assert this.getNumCol() == follower.getNumCol() : "The number of columns doesn't match!";
        int rows = follower.getNumRow();
        int cols = follower.getNumCol();
        answer = new FlameMatrix(this.getNumRow() + rows, this.getNumCol());
        for (int j = 0; j < this.getNumCol(); j++) {
          for (int i = 0; i < this.getNumRow(); i++) {
            answer.setElement(i, j, this.getElement(i, j));
          }
        }
        for (int j = 0; j < cols; j++) {
          for (int i = 0; i < rows; i++) {
            answer.setElement(this.getNumRow() + i, j, follower.getElement(i, j));
          }
        }
        //this.setSize(this.getNumRow() + rows, this.getNumCol());
      }
    }
    //this.set(answer);
    this.setNumCol(answer.getNumCol());
    this.setNumRow(answer.getNumRow());
    this.flameVector = answer.getFlameVector();
  }

  /**
   * Trims this FlameMatrix to fit in the nRow, nCol matrix.
   * 
   * @param nRow new row number.
   * @param nCol new col number.
   */
  @Override
  public void trim(int nRow, int nCol) {
    double[] aux = new double[nRow * nCol];
    int k = 0;

    for (int j = 0; j < nCol; j++) {
      for (int i = 0; i < nRow; i++) {
        aux[k] = this.getElement(i, j);
        k++;
      }
    }

    // Sets aux to this 
    setNumCol(nCol);
    setNumRow(nRow);
    this.flameVector = aux;

  }

  /**
   * Returns a FlameMatrix which is part of this FlameMatrix.
   * 
   * @param iRow A integer which marks the initial row.
   * @param iCol A integer which marks the initial column.
   * @param fRow A integer which marks the final row.
   * @param fCol A integer which marks the final column.
   * @return The new FlameMatrix.
   */
  @Override
  public IMatrix getMatrix(int iRow, int iCol, int fRow, int fCol) {
    int newRow = fRow - iRow;
    int newCol = fCol - iCol;
    IMatrix mSel = new FlameMatrix(newRow, newCol);
    for (int j = 0; j < newCol; j++) {
      for (int i = 0; i < newRow; i++) {
        mSel.setElement(i, j, this.getElement(iRow + i, iCol + j));
      }
    }
    return mSel;
  }
  
  /**
   * Sets the value of this <b>Flame</b> matrix to the matrix difference of itself and matrix m1 (this = this - m1).
   * 
   * @param m1 the other matrix
   */
  @Override
  public void sub(IMatrix m1) {
    if (m1.getNumRow() != this.getNumRow() || m1.getNumCol() != this.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        this.setElement(i, j, this.getElement(i, j) - m1.getElement(i, j));
      }
    }
  }

  /**
   * Sets/overwrites the value of this <b>Flame matrix</b> to the result of multiplying itself by matrix m1 (this = this * m1).
   * Uses Flame's native method gemm.
   * @param m1 the other matrix
   */
  @Override
  public void mul(IMatrix m1) {
    if (this.getNumCol() != m1.getNumRow()) {
      throw (new MismatchedSizeException("FlameMatrix.mul(IMatrix) this # number of columns does not match m1's number of rows."));
    }
    
    IMatrix aux = new FlameMatrix(this.getNumRow(), m1.getNumCol());
    insaneflame.FlameJni.flameGemm(this.getFlameVector(), ((FlameMatrix) m1).getFlameVector(), ((FlameMatrix) aux).getFlameVector(), this.getNumRow(), this.getNumCol(), m1.getNumCol());
    
    // Sets/overwrites aux to this 
    this.setNumCol(aux.getNumCol());
    this.setNumRow(aux.getNumRow());
    this.flameVector = ((FlameMatrix) aux).getFlameVector();
  }

  /**
   * Sets/overwrites the value of this <b>Flame matrix</b> to the product of matrices m1 by m2 (this = m1 * m2).
   * Uses Flame's native method gemm.
   * @param m1 the first matrix
   * @param m2 the second matrix
   */
  @Override
  public void mul(IMatrix m1, IMatrix m2) {
    if (m1.getNumCol() != m2.getNumRow() || m1.getNumRow() != this.getNumRow() || m2.getNumCol() != this.getNumCol()) {
      throw (new MismatchedSizeException("FlameMatrix.mul(IMatrix, IMatrix) # of columns of m1 does not match the # of rows of m2.\n"
          + "m1(" + m1.getNumRow() + " x " + m1.getNumCol() + ") . m2(" + m2.getNumRow() + " x " + m2.getNumCol() + ") != this(" + this.getNumRow() + " x " + this.getNumCol() + ")"));
    }
    IMatrix aux = new FlameMatrix(m1.getNumRow(), m2.getNumCol());
    insaneflame.FlameJni.flameGemm(((FlameMatrix) m1).getFlameVector(), ((FlameMatrix) m2).getFlameVector(), ((FlameMatrix) aux).getFlameVector(), m1.getNumRow(), m1.getNumCol(), m2.getNumCol());
    
    // Sets/overwrites aux to this 
    this.setNumCol(aux.getNumCol());
    this.setNumRow(aux.getNumRow());
    this.flameVector = ((FlameMatrix) aux).getFlameVector();
  }

  /**
   * Evaluates the multiplication of this <b>Flame matrix</b> with an IVector, returning a new vector without changing the matrix or the vector used for
   * calculation.
   * Uses Flame's native method gemv.
   * @param v1 the given vector.
   * @return The result in a new IVector (new IVector toReturn = this * v1).
   */
  @Override
  public IVector mul(IVector v1) {
    if (this.getNumCol() != v1.getSize()) {
      throw (new MismatchedSizeException("FlameMatrix.mul(IVector) # of columns of this matrix does not match the # of rows of v1.\n"));
    }
    IVector aux = new IVector(this.getNumRow());
    insaneflame.FlameJni.flameGemv(this.getFlameVector(), v1.getVector(), aux.getVector(), this.getNumRow(), this.getNumCol());
    
    return aux;
  }
  
  /**
   * Returns the value of the product of this <b>Flame matrix</b> by the matrix m1 (this * m1).
   * Uses Flame's native method gemm. This matrix is preserved.
   * @param m1 the other matrix
   * @return this * m1
   */
  @Override
  public IMatrix mul2(IMatrix m1) {
    if (this.getNumCol() != m1.getNumRow()) {
      throw (new MismatchedSizeException("FlameMatrix.mul2(IMatrix) this # number of columns does not match m1's number of rows."));
    }
    
    IMatrix aux = new FlameMatrix(this.getNumRow(), m1.getNumCol());
    insaneflame.FlameJni.flameGemm(this.getFlameVector(), ((FlameMatrix) m1).getFlameVector(), ((FlameMatrix) aux).getFlameVector(), this.getNumRow(), this.getNumCol(), m1.getNumCol());
    
    return aux;
  }
  
  /**
   * Returns the inverse of a general square <b>Flame matrix</b>.
   * Evaluate the inverse of a (flame) matrix using the LU decomposition and partial pivoting
   * within a native method from <b>libFlame</b>.
   * Throws a <em><b>SingularMatrixException</b></em> in case of any error occurred in the native method. 
   * @return The inverse matrix of this <b>Flame matrix</b>
   */
  @Override
  public IMatrix inverse() {
    if (this.getNumRow() != this.getNumCol()) {
      throw (new MismatchedSizeException("FlameMatrix.inverse() demands a square matrix."));
    }

    IMatrix inverse = new FlameMatrix(this.getNumRow(), this.getNumCol());
    int err = insaneflame.FlameJni.flameLUinv(this.getFlameVector(), ((FlameMatrix) inverse).getFlameVector(), this.getNumCol());
    if (err != -1) {
      throw (new SingularMatrixException(" *** Error(" + err + " in flameLUinv. Aborting! ***\n"));
    }
    return inverse;
  }
  //
  // rps
  //
}
