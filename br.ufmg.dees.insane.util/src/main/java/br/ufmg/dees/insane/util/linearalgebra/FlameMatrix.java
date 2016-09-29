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
 * @since Apr 2015, last modified June 2015.
 */
public class FlameMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  /**
   * Solves the system Ax=b by using the <b>libFlame</b> LU native solver.
   * 
   * @param a
   *          the system matrix, which will be <b>destroyed</b> at the end.
   *          Matrix A is stored column after column. The FlameMatrix class
   *          takes care of this issue.
   * @param x
   *          the solution vector (double[]).
   * @param b
   *          the right hand side vector (double[]).
   * @return x the solution vector (double[]).
   */
  protected native double[] flameLU(double[] a, double[] x, double[] b);

  /**
   * Solves the system Ax=b by using the <b>libFlame</b> LU native solver.
   * 
   * @param a
   *          the system matrix, which will be <b>destroyed</b> at the end. The
   *          square matrix A is stored column after column. The FlameMatrix
   *          class takes care of this issue. This version solves nb right hand
   *          sides.
   * @param x
   *          the solution vector of size m * nb (double[]).
   * @param b
   *          the right hand side vector of size m * nb (double[]).
   * @param m
   *          the order of the linear system.
   * @param nb
   *          the number of right hand sides.
   * @return x the solution vector (double[]).
   */
  protected native double[] flameLU(double[] a, double[] x, double[] b, int m, int nb);

  /**
   * Matrix condition number (2 norm). Uses the SVD native method from libFlame.
   * 
   * @param a
   *          The square matrix
   * @param m
   *          The number of rows of matrix A.
   * @param n
   *          The number of coluns of matrix A.
   * @return the condition number of matrix A.
   */
  protected native double flameSvdCond2Norm(double[] a, int m, int n);

  /**
   * Matrix condition number (2 norm). Uses the SVD native method from libFlame.
   * 
   * @param a
   *          The square matrix
   * @param m
   *          The number of rows of matrix A.
   * @param n
   *          The number of coluns of matrix A.
   * @return the largest singular value.
   */
  protected native double flameSvdNorm2(double[] a, int m, int n);

  // Load libraries
  static {
    System.out.println(System.getProperty("os.name") + "-" + System.getProperty("os.arch"));
    if (System.getProperty("os.name").trim().toLowerCase().contains("windows")) { // Windows
                                                                                  // x64
                                                                                  // or
                                                                                  // x32
      if (System.getProperty("os.arch").trim().toLowerCase().contains("64")) { // x32
                                                                               // libraries
        System.out.println("*** Loading Windows x64 Flame solver classes ***");
        System.loadLibrary("libwinpthread-1");
        System.loadLibrary("libgcc_s_seh-1");
        System.loadLibrary("libgcc_s_sjlj-1");
        System.loadLibrary("libquadmath-0");
        System.loadLibrary("libgfortran-3");
        System.loadLibrary("libopenblas");
        System.loadLibrary("libctest_win64");
      } else { // x32 libraries
        System.out.println("***  *NOT* loading Windows x32 Flame solver classes ***");
        // System.loadLibrary("libwinpthread-1");
        // System.loadLibrary("libgcc_s_sjlj-1");
        // System.loadLibrary("libquadmath-0");
        // System.loadLibrary("libgfortran-3");
        // System.loadLibrary("libopenblas");
        // System.loadLibrary("libstest_win32");
      }
    } else { // Linux e MacOs x64
      System.out.println("*** Loading default x64 Flame solver class ***");
      System.loadLibrary("ctest");
    }
  }

  private double[] flameVector;

  /**
   * Constructor.
   * 
   * @param nRow
   *          number of rows of this matrix.
   * @param nCol
   *          number of columns of this matrix.
   */
  public FlameMatrix(int nRow, int nCol) {
    setNumRow(nRow);
    setNumCol(nCol);
    flameVector = new double[nRow * nCol];
  }

  /**
   * Constructs a flame matrix from the data structure of a Suite Sparse matrix.
   * 
   * @param ai
   *          A vector of integers, size nnz, containing the row pointer within
   *          each column.
   * @param ap
   *          The column pointer, size n+1.
   * @param ax
   *          A vector of doubles, size nnz, containing the value of the sparse
   *          matrix at the position specified by ap(j), ai(k).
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
   * @param a
   *          input IMatrix.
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

  /**
   * Modifies the value at the specified row and column of this matrix.
   * 
   * @param i
   *          the row number to be modified (zero indexed)
   * @param j
   *          the column number to be modified (zero indexed)
   * @param value
   *          the new matrix element value
   */
  @Override
  public void setElement(int i, int j, double value) {
    this.flameVector[i + j * getNumRow()] = value;
  }

  /**
   * Retrieves the value at the specified row and column of this matrix.
   * 
   * @param i
   *          the row number to be retrieved (zero indexed)
   * @param j
   *          the column number to be retrieved (zero indexed)
   * @return the value at the indexed element
   */
  @Override
  public double getElement(int i, int j) {
    return flameVector[i + j * getNumRow()];
  }

  /**
   * LU Solve utilizing FLAME Library; this method takes the IVector and the
   * permutation vector produced and solves the equation (LU)*x = b by placing
   * the solution vector x into this vector. This vector should be the same
   * length or longer than b.
   * 
   * @param b
   *          The b vector in the equation A*x = b
   * @param x
   *          The x vector in the equation Ax=b;
   * @return the solution vector (double[] x)
   */
  public double[] flameSolve(IVector b, double[] x) {
    return flameLU(this.flameVector, b.getVector(), x);
  }

  /**
   * LU Solve utilizing FLAME Library; this method takes the IVector and the
   * permutation vector produced and solves the equation (LU)*x = b by placing
   * the solution vector x into this vector. This vector should be the same
   * length or longer than b.
   * 
   * @param b
   *          The b vector in the equation A*x = b
   * @param x
   *          The x vector in the equation Ax=b;
   * @return the solution vector (IVector)
   */
  public IVector flameSolve(IVector b, IVector x) {
    IVector y = new IVector(flameLU(this.flameVector, b.getVector(), x.getVector()));
    return y;
  }

  /**
   * LU native solver by using the FLAME Library; equation (LU)*x = b by placing
   * the solution into vector x. This vector should be the same length or longer
   * than b. This matrix will be <b>destroyed</b> at the end.
   * 
   * @param b
   *          The right hand side double[] vector b in the equation A*x = b;
   * @param x
   *          The solution double[] vector x in the equation A*x = b;
   * @return x the solution vector (double[]).
   */
  public double[] flameSolve(double[] b, double[] x) {
    return flameLU(this.flameVector, b, x);
  }

  /**
   * LU Solve utilizing FLAME Library; this method takes the IVector and the
   * permutation vector produced and solves the equation (LU)*x = b by placing
   * the solution vector x into this vector. This vector should be the same
   * length or longer than b.
   * 
   * @param b
   *          The double vector b in the equation A*x = b;
   * @param x
   *          The double vector x in the equation A*x = b;
   * @param m
   *          The order of the linear system.
   * @param nb
   *          The number of right hand sides.
   * @return x the solution vector.
   */
  public double[] flameSolve(double[] b, double[] x, int m, int nb) {
    return flameLU(this.flameVector, b, x, m, nb);
  }

  /**
   * LU Solve utilizing FLAME Library; this method takes the IVector and the
   * permutation vector produced and solves the equation (LU)*x = b by placing
   * the solution vector x into this vector. This vector should be the same
   * length or longer than b.
   * 
   * @param b
   *          The double vector b in the equation A*x = b;
   * @param x
   *          The double vector x in the equation A*x = b;
   * @return x the solution vector.
   */
  public IMatrix flameSolve(IMatrix b, IMatrix x) {
    flameLU(this.flameVector, b.toVector().getVector(), x.toVector().getVector());
    return x;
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
   * Matrix condition (2 norm). Uses the SVD native method from libFlame.
   * 
   * @return ratio of largest to smallest singular value.
   */
  @Override
  public double cond2norm() {
    return flameSvdCond2Norm(this.flameVector, this.getNumRow(), this.getNumCol());
  }

  /**
   * Two norm. Uses the SVD native method from libFlame.
   * 
   * @return maximum singular value.
   */
  @Override
  public double norm2() {
    return flameSvdNorm2(this.flameVector, this.getNumRow(), this.getNumCol());
  }

  /**
   * Scales this matrix by the scale factor s.
   * 
   * @param s
   *          the scalar value
   */
  @Override
  public void scale(double s) {
    for (int j = 0; j < this.getNumCol(); j++) {
      for (int i = 0; i < this.getNumRow(); i++) {
        this.setElement(i, j, this.getElement(i, j) * s);
      }
    }
  }
}
