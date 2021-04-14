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

import java.io.Serializable;
import java.util.Map;

/**
 * A double precision general matrix. Numbering begins with zero. Stores the
 * matrix column after column in a single vector (FORTRAN style).
 * 
 * @author Marcella Andrade, Ramon P Silva
 * @since Apr 2015, last modified February 2019.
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

    for (int i = 0; i < m; i++) {
      for (int j = 0; j < n; j++) {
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
   * Adds the value at the specified row and column of this matrix.
   * 
   * @param row the row number to be added (zero indexed)
   * @param column the column number to be added (zero indexed)
   * @param value to be added
   */
  public void addElement(int row, int column, double value) {
    this.setElement(row, column, this.getElement(row,column) + value);
  }
  
  /**
   * Sets this IMatrix to the identity matrix.
   */
  @Override
  public void setIdentity() {
    for (int i = 0; i < getNumRow(); i++) {
      for (int j = 0; j < getNumCol(); j++) {
        if (i == j) {
          this.setElement(i, j, 1);
        } else {
          this.setElement(i, j, 0);
        }
      }
    }
  }
  
  /**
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

    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        aux.setElement(i, j, this.getElement(i, j) - m2.getElement(i, j));
      }
    }

    return aux;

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
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        this.setElement(i, j, this.getElement(i, j) - m1.getElement(i, j));
      }
    }
  }

  /**
   * Evaluates the multiplication of this <b>Flame matrix</b> with an IVector, returning a new vector without changing the matrix or the vector used for
   * calculation.
   * 
   * @param v1 the given vector.
   * @return The result in a new IVector (new IVector toReturn = this * v1).
   */
  @Override
  public IVector mul(IVector v1) {
    if (this.getNumCol() != v1.getSize()) {
      throw (new MismatchedSizeException());
    }
    IVector aux = new IVector(this.getNumRow());
    insaneflame.FlameJni.flameGemv(this.getFlameVector(), v1.getVector(), aux.getVector(), this.getNumRow(), this.getNumCol());
    
    return aux;
  }
//
// rps
//
}
