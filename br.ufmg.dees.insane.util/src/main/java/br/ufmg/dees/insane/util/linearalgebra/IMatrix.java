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
//package br.ufmg.dees.insane.util.linearAlgebra;

package br.ufmg.dees.insane.util.linearalgebra;

import static jeigen.Shortcuts.eye;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Map;
import jeigen.DenseMatrix;
import jeigen.DenseMatrix.SvdResult;
import Jama.Matrix;

/**
 * A double precision, general, dynamically re-sizable, two-dimensional matrix class. Row and column numbering begins with zero. The representation is
 * row major.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina, Samuel Silva Penna, Felipe Felix, Alexandre Lopes, Marcella Andrade, Ramon P Silva
 * @since May 2004, last modified June 2015.
 */
public class IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  // private static final Exception Exception = null;
  private int numRow;
  private int numCol;
  private double[][] matrix;

  /**
   * Default constructor.
   */
  public IMatrix() {
    numRow = 1;
    numCol = 1;
  }

  /**
   * Constructs a new IMatrix and copies the initial values from the parameter matrix.
   * 
   * @param matrix the source of the initial values of the new IMatrix
   */
  public IMatrix(IMatrix matrix) {
    numRow = matrix.getNumRow();
    numCol = matrix.getNumCol();
    this.matrix = new double[numRow][numCol];
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        this.matrix[i][j] = matrix.getElement(i, j);
      }
    }
  }

  /**
   * Constructs a new IMatrix initialized to the values in the matrix array.
   * 
   * @param matrix array.
   */
  public IMatrix(double[][] matrix) {
    numRow = matrix.length;
    numCol = matrix[0].length;
    this.matrix = new double[numRow][numCol];
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        this.matrix[i][j] = matrix[i][j];
      }
    }
  }

  /**
   * Constructor.
   * @param a array of double
   * @param nRow number of rows
   * @param nCol number of columns
   */
  public IMatrix(double[][] a, int nRow, int nCol) {
    this.matrix = a;
    this.numRow = nRow;
    this.numCol = nCol;
  }

  /**
   * Constructs an nRow by nCol identity matrix.
   * 
   * @param nRow number of rows in this matrix.
   * @param nCol number of columns in this matrix.
   */
  public IMatrix(int nRow, int nCol) {
    numRow = nRow;
    numCol = nCol;
    matrix = new double[numRow][numCol];
  }

  /**
   * Sets the value of this matrix to sum of itself and matrix m1.
   * 
   * @param m1 the other matrix
   */
  public void add(IMatrix m1) {
    if (m1.getNumRow() != this.getNumRow() || m1.getNumCol() != this.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        // this.matrix[i][j] += m1.getElement(i, j);
        this.setElement(i, j, this.getElement(i, j) + m1.getElement(i, j));
      }
    }
  }

  /**
   * Sets the value of this matrix to the matrix sum of matrices m1 and m2.
   * 
   * @param m1 the first matrix
   * @param m2 the second matrix
   */
  public void add(IMatrix m1, IMatrix m2) {
    if (m1.getNumRow() != this.numRow || m1.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    if (m1.getNumRow() != m2.getNumRow() || m1.getNumCol() != m2.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = m1.getElement(i, j) + m2.getElement(i, j);
      }
    }
  }

  /**
   * Adds the value of the matrix m to current this matrix starting in the row and column specified.
   * 
   * @param m the matrix to add
   * @param row the row where the m2 will be add
   * @param col the column where the m2 will be add
   */
  public void add(IMatrix m, int row, int col) {
    int a = 0;
    int b = 0;
    for (int i = row; i < row + m.getNumRow(); i++) {
      b = 0;
      for (int j = col; j < col + m.getNumCol(); j++) {
        // this.matrix[i][j] = this.matrix[i][j] + m.getElement(a, b);
        this.setElement(i, j, this.getElement(i, j) + m.getElement(a, b));
        b++;
      }
      a++;
    }
  }

  /**
   * Evaluates the sum two matrices and returns a new matrix without changing the matrices used for calculation.
   * 
   * @param m2 the second given matrix.
   * @return The sum in a new matrix (new toReturn = this + m2).
   */
  public IMatrix add2(IMatrix m2) {
    IMatrix toReturn = new IMatrix(this.getNumRow(), this.getNumCol());
    if (m2.getNumRow() != this.numRow || m2.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        toReturn.getMatrix()[i][j] += this.matrix[i][j] + m2.getElement(i, j);
      }
    }
    return toReturn;
  }

  /**
   * Sets the value of this matrix to sum of itself and the value of the parameter. This value is added on the diagonal of the matrix.
   * 
   * @param e value to be added
   */
  public void addPerturbDiag(double e) {
    for (int i = 0; i < this.numRow; i++) {
      this.setElement(i, i, this.getElement(i, i) + e);
    }
  }

  /**
   * This method defines the square root for DIAGONAL matrices. ATENTION: if the diagonal of the matrix contains any negative value, this method
   * terminates the execution of the program.
   */
  public void sqrt() {
    int i = 0;
    try {
      for (i = 0; i < this.getNumRow(); i++) {
        if (this.getElement(i, i) < 0) {
          throw new Exception();
        }
        this.getMatrix()[i][i] = Math.sqrt(this.getMatrix()[i][i]);
      }
    } catch (Exception e) {
      System.out.println("IMatrix.sqrt(): element " + i + "," + i + " is negative");
      System.exit(0);
    }
  }

  /**
   * This method divides the current matrix by the matrix given as parameter, term by term.
   * 
   * @param m a matrix.
   */
  public void divideBy(IMatrix m) {
    for (int i = 0; i < this.getNumRow(); i++) {
      if (m.getMatrix()[i][i] != 0) {
        this.getMatrix()[i][i] = this.getMatrix()[i][i] / m.getMatrix()[i][i];
      } else {
        this.getMatrix()[i][i] = 0;
      }
    }
  }

  /**
   * This method divides the matrix m1 by the matrix m2, both given as parameters.
   * 
   * @param m1 the first matrix.
   * @param m2 the second matrix.
   */
  public void divideBy(IMatrix m1, IMatrix m2) {
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        if (m2.getMatrix()[i][j] != 0) {
          this.getMatrix()[i][j] = m1.getMatrix()[i][j] / m2.getMatrix()[i][j];
        }
      }
    }
  }

  /**
   * This method constructs an identity matrix.
   * 
   * @param n size of the matrix
   * @return the identity matrix of size n
   */
  public static IMatrix identity(int n) {
    IMatrix ident = new IMatrix(n, n);
    for (int i = 0; i < n; i++) {
      ident.getMatrix()[i][i] = 1.0;
    }
    return ident;
  }

  @Override
  public Object clone() {
    IMatrix aux = new IMatrix(this);
    return aux;
  }

  /**
   * Returns true if the Object o1 is of type IMatrix and all of the data members of o1 are equal to the corresponding data members in this IMatrix.
   * 
   * @param obj The object with which the comparison is made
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
    IMatrix m = (IMatrix) obj;

    if (this.numRow != m.getNumRow()) {
      return false;
    }
    if (this.numCol != m.getNumCol()) {
      return false;
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        if (this.matrix[i][j] != ((IMatrix) obj).getElement(i, j)) {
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
    hash = 25 * hash + (int) this.matrix[0][0];
    hash = 25 * hash + (int) this.matrix[this.getNumRow() - 1][this.getNumCol() - 1];
    return hash;
  }

  /**
   * Places the values of the specified column into the array parameter.
   * 
   * @param col the target column number
   * @param array the array into which the column values will be placed
   */
  public final void getColumn(int col, double[] array) {
    for (int i = 0; i < numRow; i++) {
      array[i] = this.matrix[i][col];
    }
  }

  /**
   * Places the values of the specified column into the vector parameter.
   * 
   * @param col the target column number
   * @param vector the vector into which the column values will be placed
   */
  public final void getColumn(int col, IVector vector) {
    for (int i = 0; i < numRow; i++) {
      vector.setElement(i, this.matrix[i][col]);
    }
  }

  /**
   * Returns a column of the matrix as an IVector.
   * 
   * @param col the target column number
   * @return a column of the matrix as an IVector
   */
  public final IVector getColumn(int col) {
    IVector vector = new IVector(this.getNumRow());
    for (int i = 0; i < numRow; i++) {
      vector.setElement(i, this.matrix[i][col]);
    }
    return vector;
  }

  /**
   * Places the values of the specified row into the array parameter.
   * 
   * @param row the target column number
   * @param array the array into which the row values will be placed
   */
  public final void getRow(int row, double[] array) {
    for (int j = 0; j < numCol; j++) {
      array[j] = this.matrix[row][j];
    }
  }

  /**
   * Places the values of the specified row into the vector parameter.
   * 
   * @param row the target column number
   * @param vector the vector into which the row values will be placed
   */
  public final void getRow(int row, IVector vector) {
    for (int j = 0; j < numCol; j++) {
      vector.setElement(j, this.matrix[row][j]);
    }
  }

  /**
   * Places the values of the specified row into the vector parameter.
   * 
   * @param row the target column number
   * @return An ArrayList with the row
   */
  public final ArrayList<Double> getRow(int row) {
    ArrayList<Double> a = new ArrayList<Double>(this.getNumCol());
    for (int j = 0; j < numCol; j++) {
      a.add(j, this.matrix[row][j]);
    }
    return a;
  }

  /**
   * Places the values of the specified row into the vector parameter.
   * 
   * @param row index.
   * @return the row.
   */
  public final IMatrix getRow2(int row) {
    IMatrix m = new IMatrix(1, this.getNumCol());
    for (int j = 0; j < numCol; j++) {
      m.setElement(0, j, this.matrix[row][j]);
    }
    return m;
  }

  /**
   * Places the values of the specified row into the vector parameter.
   * 
   * @param row the target column number
   * @return A vector with the row
   */
  public final IVector getRowInVectorForm(int row) {
    IVector a = new IVector(this.getNumCol());
    for (int j = 0; j < numCol; j++) {
      a.setElement(j, this.matrix[row][j]);
    }
    return a;
  }

  /**
   * Retrieves the value at the specified row and column of this matrix.
   * 
   * @param row the row number to be retrieved (zero indexed)
   * @param column the column number to be retrieved (zero indexed)
   * @return the value at the indexed element
   */
  public double getElement(int row, int column) {
    return matrix[row][column];
  }

  /**
   * Returns the number of columns in this matrix.
   * 
   * @return number of columns in this matrix
   */
  public int getNumCol() {
    return numCol;
  }

  /**
   * Sets the number of columns of this matrix.
   * 
   * @param m the number of columns of this matrix.
   */
  public void setNumCol(int m) {
    this.numCol = m;
  }

  /**
   * Sets the number of rows of this matrix.
   * 
   * @param n the number of rows of this matrix.
   */
  public void setNumRow(int n) {
    this.numRow = n;
  }

  /**
   * Returns the number of rows in this matrix.
   * 
   * @return number of rows in this matrix
   */
  public int getNumRow() {
    return numRow;
  }

  /**
   * Subtracts this matrix from the identity matrix and puts the values back into this (this = I - this).
   */
  public final void identityMinus() {
    IMatrix aux = new IMatrix(this.numRow, this.numCol);
    aux.setIdentity();
    this.sub(aux, this);
  }

  /**
   * Calculates the determinant of this matrix using LU decomposition.
   * 
   * @return the determinant of this matrix.
   */
  public double determinantLu() {

    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.determinant() demands a square matrix."));
    }

    IMatrix lu = new IMatrix(this);
    IVector permutation = new IVector(this.numCol);

    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        lu.setElement(i, j, this.matrix[i][j]);
      }
    }

    double det;
    int n = lu.getNumRow() - 1;

    for (int i = 0; i <= n; i++) {
      permutation.setElement(i, i);
    }
    det = 1.0;

    for (int j = 0; j <= (n - 1); j++) {
      int p = 0;
      p = j;
      double amax = Math.abs(lu.getElement(j, j));
      for (int k = j + 1; k <= n; k++) {
        if (Math.abs(lu.getElement(k, j)) > amax) {
          amax = Math.abs(lu.getElement(k, j));
          p = k;
        }
      }
      if (p != j) {
        double t = 0.0;
        for (int k = 0; k <= n; k++) {
          t = lu.getElement(j, k);
          lu.setElement(j, k, lu.getElement(p, k));
          lu.setElement(p, k, t);
        }
        t = permutation.getElement(j);
        permutation.setElement(j, permutation.getElement(p));
        permutation.setElement(p, t);
        det = -det;
      }
      det = det * lu.getElement(j, j);
      if (Math.abs(lu.getElement(j, j)) != 0.0) {
        double r = 1.0 / lu.getElement(j, j);
        for (int i = j + 1; i <= n; i++) {
          double m = lu.getElement(i, j) * r;
          lu.setElement(i, j, m);
          for (int k = j + 1; k <= n; k++) {
            lu.setElement(i, k, lu.getElement(i, k) - m * lu.getElement(j, k));
          }
        }
      } else {
        det = 0.0;
      }
    }
    det = det * lu.getElement(n, n);
    return det;
  }

  /**
   * LU Decomposition: this matrix must be a square matrix and the LU IMatrix parameter must be the same size as this matrix. The matrix LU will be
   * overwritten as the combination of a lower diagonal and upper diagonal matrix decomposition of this matrix; the diagonal elements of L (unity) are
   * not stored. The IVector parameter records the row permutation effected by the partial pivoting, and is used as a parameter to the IVector method
   * LUDBackSolve to solve sets of linear equations.
   * 
   * @param lu The matrix into which the lower and upper decompositions will be placed.
   * @param permutation The row permutation effected by the partial pivoting
   */
  public final void lud(IMatrix lu, IVector permutation) {

    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.LUD() demands a square matrix."));
    }
    if (this.numRow != lu.getNumRow() || this.numCol != lu.getNumCol() || this.numRow != permutation.getSize()) {
      throw (new MismatchedSizeException());
    }

    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        lu.setElement(i, j, this.matrix[i][j]);
      }
    }

    double det;
    int n = lu.getNumRow() - 1;

    for (int i = 0; i <= n; i++) {
      permutation.setElement(i, i);
    }
    det = 1;

    for (int j = 0; j <= (n - 1); j++) {
      int p = 0;
      p = j;
      double amax = Math.abs(lu.getElement(j, j));
      for (int k = j + 1; k <= n; k++) {
        if (Math.abs(lu.getElement(k, j)) > amax) {
          amax = Math.abs(lu.getElement(k, j));
          p = k;
        }
      }
      if (p != j) {
        double t = 0;
        for (int k = 0; k <= n; k++) {
          t = lu.getElement(j, k);
          lu.setElement(j, k, lu.getElement(p, k));
          lu.setElement(p, k, t);
        }
        t = permutation.getElement(j);
        permutation.setElement(j, permutation.getElement(p));
        permutation.setElement(p, t);
        det = -det;
      }
      det = det * lu.getElement(j, j);
      if (Math.abs(lu.getElement(j, j)) != 0) {
        double r = 1 / lu.getElement(j, j);
        for (int i = j + 1; i <= n; i++) {
          double m = lu.getElement(i, j) * r;
          lu.setElement(i, j, m);
          for (int k = j + 1; k <= n; k++) {
            lu.setElement(i, k, lu.getElement(i, k) - m * lu.getElement(j, k));
          }
        }
      } else {
        det = 0;
      }
    }
    det = det * lu.getElement(n, n);
  }

  /**
   * LU Decomposition: this matrix must be a square matrix and the LU IMatrix parameter must be the same size as this matrix. The matrix LU will be
   * overwritten as the combination of a lower diagonal and upper diagonal matrix decomposition of this matrix; the diagonal elements of L (unity) are
   * not stored. The IVector parameter records the row permutation effected by the partial pivoting, and is used as a parameter to the IVector method
   * LUDBackSolve to solve sets of linear equations.
   * 
   * @param permutation The row permutation effected by the partial pivoting
   */
  public final void ludOwr(IVector permutation) {

    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.LUD() demands a square matrix."));
    }

    double det;
    int n = this.getNumRow() - 1;

    for (int i = 0; i <= n; i++) {
      permutation.setElement(i, i);
    }
    det = 1;

    for (int j = 0; j <= (n - 1); j++) {
      int p = 0;
      p = j;
      double amax = Math.abs(this.getElement(j, j));
      for (int k = j + 1; k <= n; k++) {
        if (Math.abs(this.getElement(k, j)) > amax) {
          amax = Math.abs(this.getElement(k, j));
          p = k;
        }
      }
      if (p != j) {
        double t = 0;
        for (int k = 0; k <= n; k++) {
          t = this.getElement(j, k);
          this.setElement(j, k, this.getElement(p, k));
          this.setElement(p, k, t);
        }
        t = permutation.getElement(j);
        permutation.setElement(j, permutation.getElement(p));
        permutation.setElement(p, t);
        det = -det;
      }
      det = det * this.getElement(j, j);
      if (Math.abs(this.getElement(j, j)) != 0) {
        double r = 1 / this.getElement(j, j);
        for (int i = j + 1; i <= n; i++) {
          double m = this.getElement(i, j) * r;
          this.setElement(i, j, m);
          for (int k = j + 1; k <= n; k++) {
            this.setElement(i, k, this.getElement(i, k) - m * this.getElement(j, k));
          }
        }
      } else {
        det = 0;
      }
    }
    det = det * this.getElement(n, n);
  }

  /**
   * Cholesky Decomposition: this matrix must be a symetric square matrix and the L IMatrix parameter must be the same size as this matrix. The matrix
   * L will be overwritten as the lower diagonal matrix obtained from the decompostion of this matrix; The upper diagonal matrix is the transpose of
   * the lower diagonal one.
   * 
   * @param l The matrix into which the lower decomposition will be placed.
   */
  public final void choleskyD(IMatrix l) {

    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.choleskyD() demands a square matrix."));
    }
    if (this.numRow != l.getNumRow() || this.numCol != l.getNumCol()) {
      throw (new MismatchedSizeException());
    }

    l.setZero();

    double det = 1;
    int n = l.getNumRow() - 1;

    for (int j = 0; j <= n; j++) {
      double sum = 0;
      for (int k = 0; k <= (j - 1); k++) {
        sum = sum + Math.pow(l.getElement(j, k), 2);
      }
      double t = this.getElement(j, j) - sum;
      det = det * t;
      boolean error = false;
      double r;
      if (t <= 0) {
        error = true;
      }
      if (error) {
        throw new SingularMatrixException();
      } else {
        l.setElement(j, j, Math.sqrt(t));
        r = 1 / l.getElement(j, j);
      }
      for (int i = j + 1; i <= n; i++) {
        sum = 0;
        for (int k = 0; k <= j - 1; k++) {
          sum = sum + l.getElement(i, k) * l.getElement(j, k);
        }
        l.setElement(i, j, (this.getElement(i, j) - sum) * r);
      }
    }

    // Avoiding residual numbers problem
    double higher = l.getElement(0, 0);
    double lower = l.getElement(0, 0);
    double division = 0;
    for (int i = 0; i < numRow; i++) {
      if (l.getElement(i, i) > higher) {
        higher = l.getElement(i, i);
      }
      if (l.getElement(i, i) < lower) {
        lower = l.getElement(i, i);
      }
    }
    division = lower / higher;
    if (division < 1e-5) {
      throw new SingularMatrixException();
    }

  }

  /**
   * Calculates the determinant of this matrix using Cholesky decomposition.
   * 
   * @return the determinant of this matrix.
   */
  public final double determinantCho() {

    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.determinantCho() demands a square matrix."));
    }

    IMatrix l = new IMatrix(this.getNumRow(), this.getNumCol());
    l.setIdentity();

    double det = 1;
    int n = l.getNumRow() - 1;

    for (int j = 0; j <= n; j++) {
      double sum = 0;
      for (int k = 0; k <= (j - 1); k++) {
        sum = sum + Math.pow(l.getElement(j, k), 2);
      }
      double t = this.getElement(j, j) - sum;
      det = det * t;
      boolean error = false;
      double r;
      if (t <= 0) {
        error = true;
      }
      if (error) {
        throw new SingularMatrixException();
      } else {
        l.setElement(j, j, Math.sqrt(t));
        r = 1 / l.getElement(j, j);
      }
      for (int i = j + 1; i <= n; i++) {
        sum = 0;
        for (int k = 0; k <= j - 1; k++) {
          sum = sum + l.getElement(i, k) * l.getElement(j, k);
        }
        l.setElement(i, j, (this.getElement(i, j) - sum) * r);
      }
    }

    return det;
  }

  /**
   * Evaluates the multiplication of this matrix with an IVector, returning a new vector without changing the matrix or the vector used for
   * calculation.
   * 
   * @param v1 the given vector.
   * @return The result in a new IVector (new IVector toReturn = this * v1).
   */
  public IVector mul(IVector v1) {
    if (this.getNumCol() != v1.getSize()) {
      throw (new MismatchedSizeException());
    }
    IVector aux = new IVector(this.getNumRow());
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int k = 0; k < this.getNumCol(); k++) {
        aux.setElement(i, aux.getElement(i) + this.getElement(i, k) * v1.getElement(k));
      }
    }
    return aux;
  }

  /**
   * Sets the value of this matrix to the result of multiplying itself with matrix m1 (this = this * m1).
   * 
   * @param m1 the other matrix
   */
  public final void mul(IMatrix m1) {
    if (this.numCol != m1.getNumRow()) {
      throw (new MismatchedSizeException());
    }
    IMatrix aux = new IMatrix(this.numRow, m1.getNumCol());
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        for (int k = 0; k < this.numCol; k++) {
          aux.setElement(i, j, aux.getElement(i, j) + this.matrix[i][k] * m1.getElement(k, j));
        }
      }
    }
    this.setSize(this.numRow, m1.getNumCol());
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        this.matrix[i][j] = aux.getElement(i, j);
      }
    }
  }

  /**
   * Sets the value of this matrix to the result of multiplying the two argument matrices together (this = m1 * m2).
   * 
   * @param m1 the first matrix
   * @param m2 the second matrix
   */
  public final void mul(IMatrix m1, IMatrix m2) {
    if (m1.getNumCol() != m2.getNumRow() || m1.getNumRow() != this.numRow || m2.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException(
          "m1(" + m1.getNumRow() + " x " + m1.getNumCol() + ") . m2(" + m2.getNumRow() + " x " + m2.getNumCol() + ") != this(" + this.getNumRow() + " x " + this.getNumCol() + ")"));
    }

    this.setZero();
    for (int i = 0; i < m1.getNumRow(); i++) {
      for (int j = 0; j < m2.getNumCol(); j++) {
        for (int k = 0; k < m1.getNumCol(); k++) {
          this.matrix[i][j] += m1.getElement(i, k) * m2.getElement(k, j);
        }
      }
    }
  }

  /**
   * Computes the outer product of the two vectors; multiplies the the first vector by the transpose of the second vector and places the matrix result
   * into this matrix.
   * 
   * @param v1 the first vector, treated as a column vector
   * @param v2 the second vector, treated as a row vector
   */
  public final void mul(IVector v1, IVector v2) {
    if (v1.getSize() != this.numRow || v2.getSize() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = v1.getElement(i) * v2.getElement(j);
      }
    }
  }

  /**
   * Equivalent to multiply two matrix, take just the values on diagonal and put them in a vector.
   * 
   * @param m the first matrix to be multiplied.
   * @return a vector with just the diagonal values from this multiplication
   */
  public final IVector mulDiagonal(IMatrix m) {
    if (this.numCol != m.getNumRow()) {
      throw (new MismatchedSizeException());
    }
    IVector answer = new IVector(this.numRow);
    for (int i = 0; i < this.numRow; i++) {
      for (int k = 0; k < this.numCol; k++) {
        answer.setElement(i, answer.getElement(i) + (this.getElement(i, k) * m.getElement(k, i)));
      }
    }
    return answer;
  }

  /**
   * Evaluates the multiplication of .this matrix with the given 'm1' matrix using multiple threads. Sets the results of the multiplication to .this
   * matrix, i.e. [ this = this * m1 ].
   * 
   * @param m1 the other matrix
   */
  public final void mulInMultipleThreads(IMatrix m1) {

    if (this.getNumCol() != m1.getNumRow()) {
      throw (new MismatchedSizeException());
    }

    final int n = this.getNumCol();
    final int ti = this.getNumRow();
    final int tj = m1.getNumCol();

    final double[][] in1 = this.getMatrix();
    final double[][] in2 = m1.getMatrix();

    this.setMatrix(new double[ti][tj]);
    this.setSize(ti, tj);

    Thread[] threads = new Thread[ti];

    for (int i = 0; i < ti; i++) {

      final int row = i;

      threads[row] = new Thread() {

        @Override
        public void run() {
          for (int j = 0; j < tj; j++) {
            for (int k = 0; k < n; k++) {
              matrix[row][j] += in1[row][k] * in2[k][j];
            }
          }
        }

      };

    }

    try {
      for (int i = 0; i < ti; i++) {
        threads[i].start();
      }
      for (int i = 0; i < ti; i++) {
        threads[i].join();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Sets the value of this matrix to the result of multiplying itself with matrix m1 (this = this m1).
   * 
   * @param m1 m1
   * @return matrix.
   */
  public final IMatrix mul2(IMatrix m1) {
    if (this.numCol != m1.getNumRow()) {
      throw (new MismatchedSizeException());
    }
    IMatrix aux = new IMatrix(this.numRow, m1.getNumCol());
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        for (int k = 0; k < this.numCol; k++) {
          aux.setElement(i, j, aux.getElement(i, j) + this.matrix[i][k] * m1.getElement(k, j));
        }
      }
    }
    return aux;
  }

  /**
   * This method normalizes the principal diagonal of the matrix given as parameter. This means that this matrix is pre and post multiplied by the
   * vector givens as parameter. The operation done by this algorithm is equivalent to the following: TKT This method is used in the Babuska Solver
   * method.
   * 
   * @param t Vector T. Tij = 1/Kij.
   * @param k Stiffness matrix.
   */
  public void normPrincDiag(IVector t, IMatrix k) {
    for (int i = 0; i < this.getNumCol(); i++) {
      for (int j = i; j < this.getNumCol(); j++) {
        this.setElement(i, j, k.getElement(i, j) * t.getElement(i) * t.getElement(j));
        this.setElement(j, i, this.getElement(i, j));
      }
    }
  }

  /**
   * This method decomposes the current matrix using the Cholesky Incomplete Decomposition Method.
   */
  public void cholInc() {
    int n = this.getNumCol();
    for (int j = 0; j < n; j++) {
      this.setElement(j, j, Math.sqrt(this.getElement(j, j)));
      for (int k = 0; k <= (j - 1); k++) {
        for (int i = (j + 1); i < n; i++) {
          this.setElement(i, j, (this.getElement(i, j) - (this.getElement(i, k) * this.getElement(j, k))));
        }
      }
      for (int i = (j + 1); i < n; i++) {
        this.setElement(i, j, ((this.getElement(i, j)) / (this.getElement(j, j))));
        this.setElement(i, i, (this.getElement(i, i) - (this.getElement(i, j) * this.getElement(i, j))));
      }
    }
    this.toLMatrix();
    this.transpose2();
  }

  /**
   * This method converts the current matrix into its lower triangular matrix.
   */
  public void toLMatrix() {
    int n = this.getNumCol();
    IMatrix aux = (IMatrix) this.clone();
    this.setScale(0);
    for (int j = 0; j < n; j++) {
      for (int l = 0; l < (j + 1); l++) {
        this.setElement(j, j, aux.getElement(j, j));
        this.setElement(j, l, aux.getElement(j, l));
      }
    }
  }

  /**
   * This method uses the cholesky incomplete decomposition to create a preconditioner matrix M.
   * 
   * @return The Matrix M of the Cholesky's Incomplete Preconditioner M = LL'
   */
  public IMatrix incompleteCholeskyPreconditioner() {
    IMatrix mat = (IMatrix) this.clone();
    mat.cholInc();

    IMatrix matT = (IMatrix) mat.clone();
    matT.transpose2();

    return mat.mul2(matT);
  }

  /**
   * Multiplies the transpose of matrix m1 times the transpose of matrix m2, and places the result into this.
   * 
   * @param m1 The matrix on the left hand side of the multiplication
   * @param m2 The matrix on the right hand side of the multiplication
   */
  public final void mulTransposeBoth(IMatrix m1, IMatrix m2) {
    if (m1.getNumRow() != m2.getNumCol() || m1.getNumCol() != this.numRow || m2.getNumRow() != this.numCol) {
      throw (new MismatchedSizeException());
    }

    this.setZero();
    IMatrix m1a = new IMatrix(m1);
    IMatrix m2a = new IMatrix(m2);
    m1a.transpose();
    m2a.transpose();
    this.mul(m1a, m2a);
  }

  /**
   * Multiplies the transpose of matrix m1 times matrix m2, and places the result into this.
   * 
   * @param m1 The matrix on the left hand side of the multiplication
   * @param m2 The matrix on the right hand side of the multiplication
   */
  public final void mulTransposeLeft(IMatrix m1, IMatrix m2) {
    if (m1.getNumRow() != m2.getNumRow() || m1.getNumCol() != this.numRow || m2.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    this.setZero();
    IMatrix m1a = new IMatrix(m1);
    m1a.transpose();
    this.mul(m1a, m2);
  }

  /**
   * Multiplies matrix m1 times the transpose of matrix m2, and places the result into this.
   * 
   * @param m1 The matrix on the left hand side of the multiplication
   * @param m2 The matrix on the right hand side of the multiplication
   */
  public final void mulTransposeRight(IMatrix m1, IMatrix m2) {
    if (m1.getNumCol() != m2.getNumCol() || m1.getNumRow() != this.numRow || m2.getNumRow() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    this.setZero();
    IMatrix m2a = new IMatrix(m2);
    m2a.transpose();
    this.mul(m1, m2a);
  }

  /**
   * Negates the value of this matrix: this = -this.
   */
  public final void negate() {
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = this.matrix[i][j] * -1;
      }
    }
  }

  /**
   * Sets the value of this matrix equal to the negation of the IMatrix parameter.
   * 
   * @param m1 The source matrix
   */
  public final void negate(IMatrix m1) {
    if (m1.getNumRow() != this.numRow || m1.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = m1.getElement(i, j) * -1;
      }
    }
  }

  /**
   * Sets the value of this matrix to the values found in the array parameter. The values are copied in one row at a time, in row major fashion. The
   * array should be at least equal in length to the number of matrix rows times the number of matrix columns in this matrix.
   * 
   * @param matrix the row major source array
   */
  public final void set(double[] matrix) {
    if (matrix.length < (this.numRow * this.numCol)) {
      throw (new MismatchedSizeException());
    }
    int k = 0;
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = matrix[k];
        k++;
      }
    }
  }

  /**
   * Sets the value of this matrix to the values found in matrix m1.
   * 
   * @param m1 the source matrix
   */
  public final void set(IMatrix m1) {
    if (m1.getNumRow() != this.numRow || m1.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = m1.getElement(i, j);
      }
    }
  }
  
  /**
   * Sets the value of the matrix m to current this matrix starting in the row
   * and column specified.
   * 
   * @param m the matrix to set
   * @param row the row where the m will be set
   * @param col the column where the m will be set
   */
  public void set(IMatrix m, int row, int col) {
    int a = 0;
    int b = 0;
    for (int i = row; i < row + m.getNumRow(); i++) {
      b = 0;
      for (int j = col; j < col + m.getNumCol(); j++) {
        this.setElement(i, j, m.getElement(a, b));
        b++;
      }
      a++;
    }
  }

  /**
   * Copy the values from the array into the specified column of this matrix.
   * 
   * @param col the column of this matrix into which the array values will be copied
   * @param array the source array
   */
  public final void setColumn(int col, double[] array) {
    for (int i = 0; i < numRow; i++) {
      this.matrix[i][col] = array[i];
    }
  }

  /**
   * Copy the values from the vector into the specified column of this matrix.
   * 
   * @param col the column of this matrix into which the array values will be copied
   * @param vector the source vector
   */
  public final void setColumn(int col, IVector vector) {
    for (int i = 0; i < numRow; i++) {
      this.matrix[i][col] = vector.getElement(i);
    }
  }

  /**
   * Modifies the value at the specified row and column of this matrix.
   * 
   * @param row the row number to be modified (zero indexed)
   * @param column the column number to be modified (zero indexed)
   * @param value the new matrix element value
   */
  public void setElement(int row, int column, double value) {
    this.matrix[row][column] = value;
  }

  /**
   * Adds the value at the specified row and column of this matrix.
   * 
   * @param row the row number to be added (zero indexed)
   * @param column the column number to be added (zero indexed)
   * @param value to be added
   */
  public final void addElement(int row, int column, double value) {
    this.matrix[row][column] += value;
  }

  /**
   * Sets this IMatrix to the identity matrix.
   */
  public final void setIdentity() {
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        if (i == j) {
          this.matrix[i][j] = 1;
        } else {
          this.matrix[i][j] = 0;
        }
      }
    }
  }

  /**
   * Copy the values from the array into the specified row of this matrix.
   * 
   * @param row the row of this matrix into which the array values will be copied.
   * @param array the source array
   */
  public final void setRow(int row, double[] array) {
    for (int j = 0; j < numCol; j++) {
      this.matrix[row][j] = array[j];
    }
  }

  /**
   * Copy the values from the vector into the specified row of this matrix.
   * 
   * @param row the row of this matrix into which the array values will be copied
   * @param vector the source vector
   */
  public final void setRow(int row, IVector vector) {
    for (int j = 0; j < numCol; j++) {
      this.matrix[row][j] = vector.getElement(j);
    }
  }

  /**
   * Sets this matrix to a uniform scale matrix; all of the values are reset.
   * 
   * @param scale The new scale value
   */
  public final void setScale(double scale) {
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = this.matrix[i][j] * scale;
      }
    }
  }

  /**
   * Changes the size of this matrix dynamically. If the size is increased no data values will be lost. If the size is decreased, only those data
   * values whose matrix positions were eliminated will be lost.
   * 
   * @param nRow number of desired rows in this matrix
   * @param nCol number of desired columns in this matrix
   */
  public void setSize(int nRow, int nCol) {
    double[][] aux = new double[nRow][nCol];

    if (nRow < this.numRow && nCol < this.numCol) {
      for (int i = 0; i < nRow; i++) {
        for (int j = 0; j < nCol; j++) {
          aux[i][j] = this.matrix[i][j];
        }
      }
    }
    if (nRow >= this.numRow && nCol < this.numCol) {
      for (int i = 0; i < this.numRow; i++) {
        for (int j = 0; j < nCol; j++) {
          aux[i][j] = this.matrix[i][j];
        }
      }
    }
    if (nRow < this.numRow && nCol >= this.numCol) {
      for (int i = 0; i < nRow; i++) {
        for (int j = 0; j < this.numCol; j++) {
          aux[i][j] = this.matrix[i][j];
        }
      }
    }
    if (nRow >= this.numRow && nCol >= this.numCol) {
      for (int i = 0; i < this.numRow; i++) {
        for (int j = 0; j < this.numCol; j++) {
          aux[i][j] = this.matrix[i][j];
        }
      }
    }
    this.matrix = new double[nRow][nCol];
    this.numCol = nCol;
    this.numRow = nRow;
    this.matrix = aux;
  }

  /**
   * Sets all the values in this matrix to zero.
   */
  public void setZero() {
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = 0;
      }
    }
  }

  /**
   * Sets the value of this matrix to the matrix difference of itself and matrix m1 (this = this - m1).
   * 
   * @param m1 the other matrix
   */
  public final void sub(IMatrix m1) {
    if (m1.getNumRow() != this.numRow || m1.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = this.matrix[i][j] - m1.getElement(i, j);
      }
    }
  }

  /**
   * Sets the value of this matrix to the matrix difference of matrices m1 and m2 (this = m1 - m2).
   * 
   * @param m1 the first matrix
   * @param m2 the second matrix
   */
  public final void sub(IMatrix m1, IMatrix m2) {
    if (m1.getNumRow() != this.numRow || m1.getNumCol() != this.numCol) {
      throw (new MismatchedSizeException());
    }
    if (m1.getNumRow() != m2.getNumRow() || m1.getNumCol() != m2.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        this.matrix[i][j] = m1.getElement(i, j) - m2.getElement(i, j);
      }
    }
  }

  /**
   * Subtraction of this matrix by m2 such as return = this - m2.
   * 
   * @param m2 the second matrix
   * @return aux.
   */
  public final IMatrix sub2(IMatrix m2) {

    if (this.getNumRow() != m2.getNumRow() || this.getNumCol() != m2.getNumCol()) {
      throw (new MismatchedSizeException());
    }

    IMatrix aux = new IMatrix(this.getNumRow(), this.getNumCol());

    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        aux.getMatrix()[i][j] = this.getElement(i, j) - m2.getElement(i, j);
      }
    }

    return aux;

  }

  /**
   * Places the matrix values of the transpose of matrix m1 into this matrix.
   * 
   * @param m1 the matrix to be transposed (but not modified)
   */
  public final void transpose(IMatrix m1) {
    this.setSize(m1.getNumCol(), m1.getNumRow());
    for (int i = 0; i < m1.getNumRow(); i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        this.matrix[j][i] = m1.getElement(i, j);
      }
    }
  }

  /**
   * Transposes this matrix in place.
   */
  public final void transpose() {
    IMatrix aux = new IMatrix(this.numRow, this.numCol);
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        aux.setElement(i, j, this.getElement(i, j));
      }
    }
    this.transpose(aux);
  }

  /**
   * Transposes this matrix in place without the creation of an auxiliary matrix.
   */
  public final void transpose2() {
    double aux = 0;
    double aux2 = 0;
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        if (i > j) {
          aux = this.getElement(i, j);
          aux2 = this.getElement(j, i);
          this.setElement(j, i, aux);
          this.setElement(i, j, aux2);
        }
      }
    }
  }

  /**
   * Return the Transpose matrix.
   * 
   * @return transposed matrix
   */
  public final IMatrix transpose3() {
    IMatrix aux = new IMatrix(this.numCol, this.numRow);
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        aux.setElement(j, i, this.getElement(i, j));
      }
    }
    return aux;
  }

  /**
   * Copies a sub-matrix derived from this matrix into the target matrix. The upper left of the sub-matrix is located at (rowSource, colSource); The
   * lower right of the sub-matrix is located at (lastRowSource,lastColSource). The sub-matrix is copied into the the target matrix starting at
   * (rowDest, colDest).
   * 
   * @param rowSource the top-most row of the sub-matrix
   * @param colSource the left-most column of the sub-matrix
   * @param numRow the number of rows in the sub-matrix
   * @param numCol the number of columns in the sub-matrix
   * @param rowDest the top-most row of the position of the copied sub-matrix within the target matrix
   * @param colDest the left-most column of the position of the copied sub-matrix within the target matrix
   * @param target the matrix into which the sub-matrix will be copied
   */
  public final void copySubMatrix(int rowSource, int colSource, int numRow, int numCol, int rowDest, int colDest, IMatrix target) {
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        target.setElement(rowDest + i, colDest + j, this.getElement(rowSource + i, colSource + j));
      }
    }
  }

  /**
   * Places the column matrix values into a vector.
   * 
   * @return The vector containing the column matrix values (but not modified)
   */
  public final IVector toVector() {
    IVector v = new IVector(this.getNumRow());
    for (int i = 0; i < v.getSize(); i++) {
      v.setElement(i, this.getElement(i, 0));
    }
    return v;
  }

  /**
   * Places the matrix values into a vector row by row.
   * 
   * @return The vector containing the matrix values row by row (but not modified)
   */
  public final IVector toVectorByRow() {
    IVector v = new IVector(this.getNumRow() * this.getNumCol());
    int cont = 0;
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        v.setElement(cont, this.getElement(i, j));
        cont++;
      }
    }
    return v;
  }

  /**
   * Places the matrix values into a vector column by column.
   * 
   * @return The vector containing the matrix values column by column (but not modified)
   */
  public final IVector toVectorByColumn() {
    IVector v = new IVector(this.getNumRow() * this.getNumCol());
    int cont = 0;
    for (int i = 0; i < this.getNumCol(); i++) {
      for (int j = 0; j < this.getNumRow(); j++) {
        v.setElement(cont, this.getElement(j, i));
        cont++;
      }
    }
    return v;
  }

  /**
   * Places the matrix values into a array of doubles.
   * 
   * @return The array of doubles containing the matrix values (but not modified)
   */
  public final double[][] toDoubleArray() {
    double[][] d = new double[this.getNumRow()][this.getNumCol()];
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        d[i][j] = this.getElement(i, j);
      }
    }
    return d;
  }

  /**
   * Scales this matrix by the scale factor s.
   * 
   * @param s the scalar value
   */
  public void scale(double s) {
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        this.setElement(i, j, this.getElement(i, j) * s);
      }
    }
  }

  /**
   * Sets the value of this matrix to the scalar multiplication of the scale factor with the matrix m1.
   * 
   * @param s the scalar value
   * @param m1 the source matrix
   */
  public final void scale(double s, IMatrix m1) {
    if (this.numRow != m1.getNumRow() || this.numCol != m1.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        this.matrix[i][j] = m1.getElement(i, j) * s;
      }
    }
  }

  /**
   * Scales this matrix by the scale factor s.
   * 
   * @param s the scalar value
   * @return scaled matrix.
   */
  public final IMatrix scale2(double s) {
    IMatrix m = new IMatrix(this.getNumRow(), this.getNumCol());
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        m.setElement(i, j, this.getElement(i, j) * s);
      }
    }
    return m;
  }

  /**
   * Returns the inverse of any square matrix.
   * 
   * @return The inverse matrix of this matrix
   */
  public final IMatrix inverse() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.inverse() demands a square matrix."));
    }
    IMatrix inverse = new IMatrix(this.numRow, this.numCol);
    IMatrix matL = new IMatrix(this.numRow, this.numCol);
    IMatrix matU = new IMatrix(this.numRow, this.numCol);
    this.genericL(matL, matU, 1.0);
    IMatrix matU1 = matU.inverseTriangleUpper();
    IMatrix matL1 = matL.inverseTriangleLower();
    inverse.mul(matU1, matL1);
    if (inverse.hasNaN()) {
      inverse = this.inverseJeigen();
    }
    return inverse;
  }
  
  /**
   * Returns the inverse of any square matrix using Jeigen.
   * 
   * @return The inverse matrix of this matrix using Jeigen.
   * @see "https://github.com/hughperkins/jeigen"
   */
  public final IMatrix inverseJeigen() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.inverseJeigen() demands a square matrix."));
    }
    IMatrix inverse = new IMatrix(this.numRow, this.numCol);
    DenseMatrix dm1 = new DenseMatrix(this.toDoubleArray());
    DenseMatrix dm2 = eye(this.numRow);
    DenseMatrix result = dm1.fullPivHouseholderQRSolve(dm2);
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        inverse.setElement(i, j, result.get(i, j));
      }
    }
    return inverse;
  }
  
  public final IMatrix getScaledMatrix() {
    IMatrix ke = new IMatrix(this);
    int n = this.getNumRow();
    int i = 0;
    double[] tij = new double[n];
    
    // Computing of scaling terms
    for (i = 0; i < n; i++) {
      double aii = ke.getElement(i, i);
      tij[i] = 1.0 / Math.sqrt(Math.abs(aii));
      if (aii == 0) {
        tij[i] = 0;
      }
    }
    
    // Scales this matrix, storing the result into the matrix ke
    for (int j = 0; j < n; j++) {
      for (int k = 0; k < n; k++) {
        double aii = tij[j];
        double ajj = tij[k];
        ke.setElement(j, k, ke.getElement(j, k) * aii * ajj);
      }
    }
    
    // computes the scaled and perturbed matrix kn, which is a positive definite matrix 
    /*
     * double epsilon = 1e-12; IMatrix identity =
     * IMatrix.identity(ke.getNumRow()); IMatrix kn =
     * ke.add2(identity.scale2(epsilon)); return kn;
     */
    return ke;
  }
  
  public final double getMatrixScaledConditionNumberJeigen() {
    // Computation of condition number from this matrix
    double conditionNumber = 0;
    // Scaled matrix
    IMatrix kn = this.getScaledMatrix();
    DenseMatrix dm1 = new DenseMatrix(kn.toDoubleArray());
    SvdResult svd = dm1.svd();
    DenseMatrix sMatrix = svd.S;
    double largestSV = sMatrix.get(0, 0);
    double smallestV = Double.MAX_VALUE;
    for (int i = 0; i < sMatrix.rows; i++) {
      double value = sMatrix.get(i, 0);
      if (value > 0 && value < smallestV) {
        smallestV = value;
      }
    }
    System.out.println("Scaled condition number was computed");
    System.out.println("Largest singular value decomposition number: " + largestSV);
    System.out.println("Smallest singular value decomposition number: " + smallestV);
    conditionNumber = largestSV / smallestV;
    return conditionNumber;
  }
  
  public final double getMatrixConditionNumberJeigen() {
    // Computation of condition number from this matrix
    double conditionNumber = 0;
    DenseMatrix dm1 = new DenseMatrix(this.toDoubleArray());
    SvdResult svd = dm1.svd();
    DenseMatrix sMatrix = svd.S;
    double largestSV = sMatrix.get(0, 0);
    double smallestV = sMatrix.get(sMatrix.rows - 1, sMatrix.cols - 1);
    System.out.println("Largest singular value decomposition number: " + largestSV);
    System.out.println("Smallest singular value decomposition number: " + smallestV);
    conditionNumber = largestSV / smallestV;
    return conditionNumber;
  }

  /** 
   * Inverse matrix using JAMA.
   * @return inverse matrix
   */
  public final IMatrix inverseJama() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.inverse() demands a square matrix."));
    }

    Matrix jamaMatrix = new Matrix(this.matrix);
    Matrix jamaInverse = jamaMatrix.inverse();
    IMatrix inverse = new IMatrix(jamaInverse.getArray());

    return inverse;
  }

  /**
   * Returns the inverse of this triangle lower matrix.
   * 
   * @return The inverse matrix
   */
  public final IMatrix inverseTriangleLower() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.inverseTriangularInferior() demands a square matrix."));
    }
    int n = this.numRow;
    IMatrix inverse = new IMatrix(n, n);
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        if (i == j) {
          inverse.setElement(i, j, 1 / this.matrix[i][i]);
        } else if (i < j) {
          inverse.setElement(i, j, 0);
        } else if (i > j) {
          double soma = 0;
          for (int k = j; k < i; k++) {
            soma += this.matrix[i][k] * inverse.getElement(k, j);
          }
          inverse.setElement(i, j, -soma / this.matrix[i][i]);
        }
      }
    }
    return inverse;
  }

  /**
   * Returns the inverse of this triangle upper matrix.
   * 
   * @return The inverse matrix
   */
  public final IMatrix inverseTriangleUpper() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.inverseTriangularSuperior() demands a square matrix."));
    }
    int n = this.numRow;
    IMatrix inverse = new IMatrix(n, n);
    for (int i = n - 1; i > -1; i--) {
      for (int j = n - 1; j > -1; j--) {
        if (i == j) {
          inverse.setElement(i, j, 1 / this.matrix[i][i]);
        } else if (i > j) {
          inverse.setElement(i, j, 0);
        } else if (i < j) {
          double soma = 0;
          for (int k = i + 1; k < j + 1; k++) {
            soma += inverse.getElement(k, j) * this.matrix[i][k];
          }
          inverse.setElement(i, j, -soma / this.matrix[i][i]);
        }
      }
    }
    return inverse;
  }

  /**
   * LU Decomposition for generic method with lii defined This matrix must be a square matrix. The parameters matL and matU must be the same size of
   * this matrix.
   * 
   * @param matL The matrix into which the lower decomposition will be placed.
   * @param matU The matrix into which the upper decomposition will be placed.
   * @param c matL's value of the diagonal line
   */
  public final void genericL(IMatrix matL, IMatrix matU, double c) {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.genericL() demands a square matrix."));
    }
    if (this.numRow != matL.getNumRow() || this.numCol != matL.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    if (this.numRow != matU.getNumRow() || this.numCol != matU.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    int n = this.numRow;
    for (int i = 0; i < n; i++) {
      matL.setElement(i, i, c);
    }
    double soma;
    for (int k = 0; k < n; k++) {
      for (int i = 0; i < k; i++) {
        soma = 0;
        for (int j = 0; j < i; j++) {
          soma += matL.getElement(k, j) * matU.getElement(j, i);
        }
        matL.setElement(k, i, (this.matrix[k][i] - soma) / matU.getElement(i, i));
      }
      for (int j = k; j < n; j++) {
        soma = 0;
        for (int i = 0; i < k; i++) {
          soma += matL.getElement(k, i) * matU.getElement(i, j);
        }
        matU.setElement(k, j, (this.matrix[k][j] - soma) / matL.getElement(j, j));
      }
    }
  }

  /**
   * LU Decomposition for generic method with uii defined This matrix must be a square matrix. The parameters matL and matU must be the same size of
   * this matrix.
   * 
   * @param matL The matrix into which the lower decomposition will be placed.
   * @param matU The matrix into which the upper decomposition will be placed.
   * @param c matU's value of the diagonal line
   */
  public final void genericU(IMatrix matL, IMatrix matU, double c) {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.genericU() demands a square matrix."));
    }
    if (this.numRow != matL.getNumRow() || this.numCol != matL.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    if (this.numRow != matU.getNumRow() || this.numCol != matU.getNumCol()) {
      throw (new MismatchedSizeException());
    }
    int n = this.numRow;
    for (int i = 0; i < n; i++) {
      matU.setElement(i, i, c);
    }
    double soma;
    for (int k = 0; k < n; k++) {
      for (int i = 0; i < k + 1; i++) {
        soma = 0;
        for (int j = 0; j < i; j++) {
          soma += matL.getElement(k, j) * matU.getElement(j, i);
        }
        matL.setElement(k, i, (this.matrix[k][i] - soma) / matU.getElement(i, i));
      }
      for (int j = k + 1; j < n; j++) {
        soma = 0;
        for (int i = 0; i < k; i++) {
          soma += matL.getElement(k, i) * matU.getElement(i, j);
        }
        matU.setElement(k, j, (this.matrix[k][j] - soma) / matL.getElement(k, k));
      }
    }
  }

  /**
   * Returns the Kronecker product between this matrix and the matrix b. The Kronecker product creates higher dimensional objects.
   * 
   * @param b The other matrix
   * @return The Kronecker product.
   */
  public IMatrix kroneckerProduct(IMatrix b) {
    int m = this.numRow * b.numRow;
    int n = this.numCol * b.numCol;
    IMatrix kP = new IMatrix(m, n);
    int colB = 0;
    int rowA = 0;
    int rowR = 0;
    int cont = 0;

    for (int i = 0; i < this.numCol; i++) {
      do {
        do {
          for (int j = 0; j < b.numRow; j++) {
            double aux = this.getElement(rowA, i) * b.getElement(j, colB);
            kP.setElement(rowR, cont, aux);
            rowR++;
          }
          rowA++;
        } while (rowA < this.numRow);
        rowA = 0;
        rowR = 0;
        colB++;
        cont++;
      } while (colB < b.numCol);
      colB = 0;
    }
    return kP;
  }

  @Override
  public String toString() {
    DecimalFormat exp = new DecimalFormat("0.000000E00");
    // DecimalFormat exp = new DecimalFormat("0");
    String result = "";
    result += "\n";
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        result += "  " + exp.format(matrix[i][j]);
      }
      result += "\n";
    }
    return result;
  }

  /**
   * Returns the inverse of any square matrix.
   * 
   * @return The inverse matrix of this matrix
   */
  public final IMatrix pseudoInverse() {
    IMatrix inv = new IMatrix(this.numCol, this.numRow);
    IMatrix at = new IMatrix(this.numCol, this.numRow);
    IMatrix ata = new IMatrix(this.numCol, this.numCol);
    at.transpose(this);
    ata.mul(at, this);
    inv.mul(ata.inverse(), at);
    return inv;
  }
  
  /**
   * If the number of rows of this matrix is equal the number of rows of
   * provided follower matrix, then attaches the provided matrix (follower) at
   * left side of this matrix.
   * 
   * @param follower The provided matrix to append at left side of this matrix.
   */
  public void followedByAtLeft(IMatrix follower) {
    IMatrix answer = null;
    if (this.numRow == 1 && this.numCol == 1) {
      if (follower != null) {
        this.setSize(follower.numRow, follower.numCol);
        answer = (IMatrix) follower.clone();
      }
    } else {
      if (follower == null) {
        answer = (IMatrix) this.clone();
      } else {
        assert this.numRow == follower.numRow : "The number of rows don't matches!";
        int rows = follower.getNumRow();
        int cols = follower.getNumCol();
        answer = new IMatrix(this.getNumRow(), this.getNumCol() + cols);
        for (int i = 0; i < this.numRow; i++) {
          for (int j = 0; j < this.numCol; j++) {
            answer.setElement(i, j + cols, this.getElement(i, j));
          }
        }
        for (int i = 0; i < rows; i++) {
          for (int j = 0; j < cols; j++) {
            answer.setElement(i, j, follower.getElement(i, j));
          }
        }
        this.setSize(this.numRow, this.numCol + cols);
      }
    }
    this.set(answer);
  }

  /**
   * If the number of rows of this matrix is equal the number of rows of provided follower matrix, then attaches the provided matrix (follower) at
   * right side of this matrix.
   * 
   * @param follower The provided matrix to append at right side of this matrix.
   */
  public void followedByAtRight(IMatrix follower) {
    IMatrix answer = null;
    if (this.numRow == 1 && this.numCol == 1) {
      if (follower != null) {
        this.setSize(follower.numRow, follower.numCol);
        answer = (IMatrix) follower.clone();
      }
    } else {
      if (follower == null) {
        answer = (IMatrix) this.clone();
      } else {
        assert this.numRow == follower.numRow : "The number of rows don't matches!";
        int rows = follower.getNumRow();
        int cols = follower.getNumCol();
        answer = new IMatrix(this.getNumRow(), this.getNumCol() + cols);
        for (int i = 0; i < this.numRow; i++) {
          for (int j = 0; j < this.numCol; j++) {
            answer.setElement(i, j, this.getElement(i, j));
          }
        }
        for (int i = 0; i < rows; i++) {
          for (int j = 0; j < cols; j++) {
            answer.setElement(i, this.numCol + j, follower.getElement(i, j));
          }
        }
        this.setSize(this.numRow, this.numCol + cols);
      }
    }
    this.set(answer);
  }

  /**
   * If the number of columns of this matrix is equal the number of columns of provided follower matrix, then attaches the provided matrix (follower)
   * at lower side of this matrix.
   * 
   * @param follower The provided matrix to append at bottom of this matrix.
   */
  public void followedByBottom(IMatrix follower) {
    IMatrix answer = null;
    if (this.numRow == 1 && this.numCol == 1) {
      if (follower != null) {
        this.setSize(follower.numRow, follower.numCol);
        answer = (IMatrix) follower.clone();
      }
    } else {
      if (follower == null) {
        answer = (IMatrix) this.clone();
      } else {
        assert this.numCol == follower.numCol : "The number of columns don't matches!";
        int rows = follower.getNumRow();
        int cols = follower.getNumCol();
        answer = new IMatrix(this.getNumRow() + rows, this.getNumCol());
        for (int i = 0; i < this.numRow; i++) {
          for (int j = 0; j < this.numCol; j++) {
            answer.setElement(i, j, this.getElement(i, j));
          }
        }
        for (int i = 0; i < rows; i++) {
          for (int j = 0; j < cols; j++) {
            answer.setElement(this.numRow + i, j, follower.getElement(i, j));
          }
        }
        this.setSize(this.numRow + rows, this.numCol);
      }
    }
    this.set(answer);
  }

  /**
   * Trims this matrix to fit in the nRow, nCol matrix.
   * 
   * @param nRow new row number.
   * @param nCol new col number.
   */
  public void trim(int nRow, int nCol) {
    double[] aux = new double[nRow * nCol];
    int k = 0;
    for (int i = 0; i < nRow; i++) {
      for (int j = 0; j < nCol; j++) {
        aux[k] = this.matrix[i][j];
        k++;
      }
    }
    this.matrix = new double[nRow][nCol];
    this.numRow = nRow;
    this.numCol = nCol;
    k = 0;
    for (int i = 0; i < nRow; i++) {
      for (int j = 0; j < nCol; j++) {
        this.matrix[i][j] = aux[k];
        k++;
      }
    }
  }

  /**
   * Returns an IMatrix which is part of this IMatrix.
   * 
   * @param iRow A integer which marks the initial row.
   * @param iCol A integer which marks the initial column.
   * @param fRow A integer which marks the final row.
   * @param fCol A integer which marks the final column.
   * @return The new IMatrix.
   */
  public IMatrix getMatrix(int iRow, int iCol, int fRow, int fCol) {
    int newRow = fRow - iRow;
    int newCol = fCol - iCol;
    IMatrix mSel = new IMatrix(fRow - iRow, fCol - iCol);
    for (int i = 0; i < newRow; i++) {
      for (int j = 0; j < newCol; j++) {
        mSel.setElement(i, j, this.getElement(iRow + i, iCol + j));
      }
    }
    return mSel;
  }

  /**
   * Returns the getMatrix.
   * 
   * @return the matrix
   */
  public double[][] getMatrix() {
    return matrix;
  }

  /**
   * This method sets the double[][].
   * 
   * @param matrix the matrix to set
   */
  public void setMatrix(double[][] matrix) {
    this.matrix = matrix;
  }

  /**
   * Prints this matrix using text as header.
   * 
   * @param text A header text.
   */
  public void write(String text) {
    Map<String, String> envMap = System.getenv();
    boolean debug = false;
    if (envMap.get("INSANE_DEBUG") != null && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }
    if (debug) {
      System.out.println(text);
      for (int j = 0; j < this.getNumRow(); j++) {
        for (int k = 0; k < this.getNumCol(); k++) {
          System.out.format("%18.9e ", this.getElement(j, k));
        }
        System.out.println();
      }
    }
  }

  /**
   * Dumps this matrix.
   * 
   * @param msg A message to pass along.
   */
  public void dump(String msg) {
    Map<String, String> envMap = System.getenv();
    boolean dump = false;
    if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
      dump = true;
    }
    if (dump) {
      System.out.printf("*** Dump of the matrix %s ***\n", msg);
      double aij;
      int count;
      for (int j = 0; j < getNumCol(); j++) {
        count = 0;
        // System.out.printf("*** column %d\n", j);
        System.out.printf("*** column %d: ", j);
        for (int i = 0; i < getNumRow(); i++) {
          aij = getElement(i, j);
          if (aij != 0) {
            // System.out.printf("%2d %2d %31.24E\n", i, j, aij);
            count++;
          }
        }
        System.out.println(count);
      }
    }
  }

  /**
   * Dumps the structure of this matrix to a file, i.e., writes 1 if non zero, 0 otherwise.
   * 
   * @param fileName file
   * @throws IOException IOException
   */
  public void dumpf(String fileName) throws IOException {
    try {
      FileWriter output = new FileWriter(fileName, false);
      PrintWriter line = new PrintWriter(output);
      int ncol = this.getNumCol();
      int nrow = this.getNumRow();
      for (int i = 0; i < nrow; i++) {
        for (int j = 0; j < ncol; j++) {
          line.printf("%d %d", (i + 1), (j + 1));
          if (this.getElement(i, j) == 0) {
            line.write(" 0");
          } else {
            line.write(" 1");
          }
          line.write("\n");
        }
      }
      line.close();
    } catch (IOException e) {
      System.out.println("*** Error exporting matrix to file " + fileName + " ***");
    }
  }

  /**
   * Dumps this matrix.
   * 
   * @param msg A message to pass along.
   */
  public void dumps(String msg) {
    Map<String, String> envMap = System.getenv();
    boolean dump = true;
    if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
      dump = true;
    }
    if (dump) {
      System.out.printf("*** Dump of the matrix %s ***\n", msg);
      double aij;
      int count;
      for (int j = 0; j < getNumCol(); j++) {
        count = 0;
        System.out.printf("*** column %d: ", j);
        for (int i = 0; i < getNumRow(); i++) {
          aij = getElement(i, j);
          if (aij != 0) {
            count++;
          }
        }
        System.out.println(count);
      }
    }
  }

  /**
   * Constructs an IMatrix from the data structure of a Sparse Matrix.
   * 
   * @param ap an int[] vector of pointers to columns.
   * @param ai an int[] vector of pointers to rows in each column.
   * @param ax a double[] vector containing the nonzeros values.
   */
  public IMatrix(int[] ap, int[] ai, double[] ax) {
    numRow = ap.length - 1;
    numCol = numRow;
    this.matrix = new double[numRow][numCol];
    for (int j = 0; j < numCol; j++) {
      for (int k = ap[j]; k < ap[j + 1]; k++) {
        this.matrix[ai[k]][j] = ax[k];
      }
    }
  }

  /**
   * Constructs an IMatrix from a Sparse Matrix object.
   * 
   * @param sm the sparse matrix being copied
   */
  public IMatrix(SparseMatrix sm) {
    double[] ax = sm.getAx();
    int[] ai = sm.getAi();
    int[] ap = sm.getAp();

    numRow = ap.length - 1;
    numCol = numRow;
    this.matrix = new double[numRow][numCol];
    for (int j = 0; j < numCol; j++) {
      for (int k = ap[j]; k < ap[j + 1]; k++) {
        this.matrix[ai[k]][j] = ax[k];
      }
    }
  }

  /**
   * Delete a specific Row from current Matrix.
   * 
   * @param row row
   * @return matrix
   */
  public IMatrix delRow(int row) {
    IMatrix mSel = new IMatrix(this.numRow - 1, this.numCol);
    int p = 0;
    for (int i = 0; i < this.numRow; ++i) {
      if (i == row) {
        continue;
      }
      int q = 0;
      for (int j = 0; j < this.numCol; ++j) {
        mSel.matrix[p][q] = this.matrix[i][j];
        ++q;
      }
      ++p;
    }
    return mSel;
  }
  
  /**
   * Delete a array of row indexes from current Matrix
   * @param row a array of row indexes
   * @return a new IMatrix
   */
  
  public IMatrix delRow(int[] row) {
    if (row.length == 0) {
      return (IMatrix) this.clone();
    }
    IMatrix mSel = new IMatrix(this.numRow - row.length, this.numCol);
    int p = 0;
    for (int i = 0; i < this.numRow; ++i) {
      if (listContains(row, i)) {
        continue;
      }
      int q = 0;
      for (int j = 0; j < this.numCol; ++j) {
        mSel.matrix[p][q] = this.matrix[i][j];
        ++q;
      }
      ++p;
    }
    return mSel;
  }
  
  

  /**
   * Delete a specific Column from current Matrix.
   * 
   * @param col column
   * @return a matrix
   */
  public IMatrix delCol(int col) {
    IMatrix mSel = new IMatrix(this.numRow, this.numCol - 1);
    int p = 0;
    for (int i = 0; i < this.numRow; ++i) {
      int q = 0;
      for (int j = 0; j < this.numCol; ++j) {
        if (j == col) {
          continue;
        }
        mSel.matrix[p][q] = this.matrix[i][j];
        ++q;
      }
      ++p;
    }
    return mSel;
  }
  
  /**
   * Delete a array of column indexes from current Matrix
   * 
   * @param col array of column indexes
   * @return a new IMatrix
   */
  public IMatrix delCol(int[] col ) {
    if (col.length == 0) {
      return (IMatrix) this.clone();
    }
    IMatrix mSel = new IMatrix(this.numRow, this.numCol - col.length);
    int q = 0;
    for (int j = 0; j < this.numCol; j++) {
      if (listContains(col, j)) {
        continue;
      }
      int p = 0;
      for (int i = 0; i < this.numRow; i++) {
        mSel.matrix[p][q] = this.matrix[i][j];
        ++p;
      }
      ++q;
    }
    return mSel;
  }

  protected boolean listContains(int[] list, int item) {
    for (int i : list) {
      if (i == item) {
        return true;
      }
    }
    return false;
  }
  
  /**
   * Matrix condition (2 norm).
   * 
   * @return ratio of largest to smallest singular value.
   */
  public double cond2norm() {
    return new SingularValueDecomposition(this).cond();
  }

  /**
   * One norm.
   * 
   * @return maximum column sum.
   */
  public double norm1() {
    double f = 0;
    for (int j = 0; j < numCol; j++) {
      double s = 0;
      for (int i = 0; i < numRow; i++) {
        s += Math.abs(matrix[i][j]);
      }
      f = Math.max(f, s);
    }
    return f;
  }

  /**
   * Two norm.
   * 
   * @return maximum singular value.
   */
  public double norm2() {
    return (new SingularValueDecomposition(this).norm2());
  }

  /**
   * Infinity norm.
   * 
   * @return maximum row sum.
   */
  public double normInf() {
    double f = 0;
    for (int i = 0; i < numRow; i++) {
      double s = 0;
      for (int j = 0; j < numCol; j++) {
        s += Math.abs(matrix[i][j]);
      }
      f = Math.max(f, s);
    }
    return f;
  }

  /**
   * Frobenius norm.
   * 
   * @return sqrt of sum of squares of all elements.
   */
  public double normF() {
    double f = 0;
    for (int i = 0; i < numRow; i++) {
      for (int j = 0; j < numCol; j++) {
        f = SingularValueDecomposition.hypot(f, matrix[i][j]);
      }
    }
    return f;
  }

  /**
   * Sets this IMatrix to the principal Diagonal.
   */
  public final void setPrincipalDiagonal() {
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        if (i == j) {
          this.matrix[i][j] = getElement(i, j);

        } else {
          this.matrix[i][j] = 0.0;
        }
      }

    }
  }

  /**
   * Search for null rows.
   * 
   * @return nullRows An array of integers with the index number of null rows.
   */
  public int[] searchForNullRows() {

    int cont = 0;
    int[] rows = new int[this.getNumRow()];

    for (int i = 0; i < this.getNumRow(); i++) {

      int aux = 0;

      for (int j = 0; j < this.getNumCol(); j++) {

        if (this.getElement(i, j) == 0.0) {
          aux++;
        }

      }

      if (aux == this.getNumCol()) {
        rows[cont] = i + 1;
        cont++;
      }

    }

    int[] nullRows = new int[cont];

    for (int k = 0; k < cont; k++) {
      nullRows[k] = rows[k];
    }

    return nullRows;

  }

  /**
   * Search for null columns.
   * 
   * @return nullCols An array of integers with the index number of null columns.
   */
  public int[] searchForNullCols() {

    int cont = 0;
    int[] cols = new int[this.getNumCol()];

    for (int i = 0; i < this.getNumCol(); i++) {

      int aux = 0;

      for (int j = 0; j < this.getNumRow(); j++) {

        if (this.getElement(j, i) == 0.0) {
          aux++;
        }

      }

      if (aux == this.getNumRow()) {
        cols[cont] = i + 1;
        cont++;
      }
    }
    int[] nullCols = new int[cont];

    for (int k = 0; k < cont; k++) {
      nullCols[k] = cols[k];
    }
    return nullCols;
  }
  
  /**
   * Returns the trace of a square matrix.
   * 
   * @return The trace of a square matrix
   */
  public double getTrace() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.getTrace() demands a square matrix."));
    }
    double trace = 0.0;
    for (int i = 0; i < this.getNumRow(); i++) {
      trace += this.getElement(i, i);
    }
    return trace;    
  }
 
  /**
   * Search for NaN (Not a Number) inside this IMatrix.
   * 
   * @return True if this IMatrix has at least one NaN and false if it doesn't.
   */
  public boolean hasNaN() {
    boolean result = false;
    for (int i = 0; i < this.getNumRow(); i++) {
      for (int j = 0; j < this.getNumCol(); j++) {
        double a = this.getElement(i, j);
        if (Double.isNaN(a)) {
          result = true;
          break;
        }
      }
      if (result == true) {
        break;
      }
    }
    return result;
  }
  
  /**
   * Returns the cofactor matrix of a square matrix.
   * 
   * @return The cofactor matrix of a square matrix
   */
  public IMatrix getCofactorMatrix() {
    if (this.numRow != this.numCol) {
      throw (new MismatchedSizeException("IMatrix.getCofactorMatrix() demands a square matrix."));
    }
    IMatrix cofactor = new IMatrix(this.numRow, this.numCol);
    IMatrix auxiliar;
    for (int i = 0; i < this.numRow; i++) {
      for (int j = 0; j < this.numCol; j++) {
        auxiliar = this.delRow(i).delCol(j);
        cofactor.setElement(i, j, Math.pow(-1, i + j) * auxiliar.determinantLu());       
      }
    }    
    return cofactor;
  }
  
}
