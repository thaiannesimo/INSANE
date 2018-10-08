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
 * Stores the upper part of a symmetric matrix stored as a skyline profile using
 * a vector with 'nwk' elements.
 * 
 * @author Ramon P Silva
 * @since August 2014
 */
public class SkylineMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  // The IVector storing the skyline matrix.
  private IVector skyline;

  // The int[] vector containing the column heights of the skyline matrix.(maxa)
  private int[] height;

  // The total number of entries of the skyline matrix used to
  private int nwk;

  private int numberOfColumns;
  private int numberOfRows;

  /**
   * Constructs a copy of the input SkylineMatrix.
   * 
   * @param s
   *          an input SkylineMatrix.
   */
  public SkylineMatrix(SkylineMatrix s) {
    this.numberOfColumns = s.getNumCol();
    this.numberOfRows = s.getNumRow();
    this.setNumCol(this.numberOfColumns);
    this.setNumRow(this.numberOfRows);
    setNwk(s.getNwk());

    int[] ch = new int[s.getHeight().length];
    for (int i = 0; i < ch.length; i++) {
      ch[i] = s.getHeight()[i];
    }
    setHeight(ch);
    setSkyline(new IVector(s.getSkyline()));
  }

  /**
   * Constructs a new IMatrix initialized to the values in the matrix array.
   * 
   * @param n
   *          the the matrix number of rows and columns.
   * @param maxa
   *          the vector containing the matrix profile
   */
  public SkylineMatrix(int n, int[] maxa) {
    numberOfColumns = n;
    numberOfRows = n;
    int nwk = maxa[maxa.length - 1] - maxa[0];
    setNwk(nwk);
    setSkyline(new IVector(nwk));
    setHeight(maxa);
  }

  /**
   * Locates the index of the skyline vector storage associated with the
   * specified row and column of this skyline matrix. It emulates a full matrix.
   * In the case of entry (row, column) is outside the profile, it returns -1.
   * User should be careful using it.
   * 
   * @param row
   *          the row number to be retrieved (zero indexed)
   * @param column
   *          the column number to be retrieved (zero indexed)
   * @return the index at the (row, column) corresponding to the (emulated) full
   *         matrix.
   */
  public int locate(int row, int column) {
    int i;
    int j;

    if (row > column) {
      i = column;
      j = row;
    } else {
      i = row;
      j = column;
    }

    int h = height[j + 1] - height[j] - 1;
    int shift = j - i;
    if ((h - shift) >= 0) {
      return (height[j] + shift);
    } else {
      return -1;
    }
  }

  /**
   * Retrieves the value at the specified row and column of this skyline matrix.
   * It emulates a full matrix. In case of entry (row, column) is outside the
   * profile, it returns zero.
   * 
   * @param row
   *          the row number to be retrieved (zero indexed)
   * @param column
   *          the column number to be retrieved (zero indexed)
   * @return the value of the entry in the skyline profile associated to (row,
   *         column) of a emulated full symmetric matrix. 0 is returned when
   *         (row, column) is outside the profile.
   */
  @Override
  public double getElement(int row, int column) {
    int k = locate(row, column);
    if (k >= 0) {
      return skyline.getElement(k);
    } else {
      return 0;
    }
  }

  /**
   * Modifies the value at the specified row and column of this skyline matrix.
   * It emulates a full matrix. In case of entry (row, column) is outside the
   * profile, an exception will be thrown.
   * 
   * @param row
   *          the row number to be modified (zero indexed)
   * @param column
   *          the column number to be modified (zero indexed)
   * @param value
   *          the new matrix element value
   */
  @Override
  public void setElement(int row, int column, double value) {
    int k = locate(row, column);
    if (k >= 0) {
      skyline.setElement(k, value);
    } else {
      System.out.printf("*** Error in SkylineMatrix:SetElement(). Entry (%d, %d) is outside the skyline pattern ***\n",
          row, column);
      System.out.println("*** Exiting ***");
      System.exit(-1);
    }
  }

  /**
   * Returns the number of columns in this emulated matrix which is stored as a
   * profile skyline.
   * 
   * @return number of columns in this matrix
   */
  @Override
  public int getNumCol() {
    return this.numberOfColumns;
  }

  /**
   * Returns the number of rows in this emulated matrix which is stored as a
   * profile skyline.
   * 
   * @return number of rows in this matrix
   */
  @Override
  public int getNumRow() {
    return this.numberOfRows;
  }

  /**
   * Get the column heights of a skyline square matrix.
   * 
   * @return height the int[] vector containing the column heights.
   */
  public int[] getHeight() {
    return height;
  }

  /**
   * Set the column heights of a skyline square matrix.
   * 
   * @param height
   *          the int[] vector containing the column heights.
   */
  public void setHeight(int[] height) {
    this.height = height;
  }

  /**
   * Get the IVector containing the entries within the profile of the matrix.
   * 
   * @return skyline the IVector containing the matrix in skyline format.
   */
  public IVector getSkyline() {
    return skyline;
  }

  /**
   * Set the IVector containing the entries within the profile of the matrix.
   * 
   * @param skyline
   *          the IVector containing the matrix in skyline format.
   */
  public void setSkyline(IVector skyline) {
    this.skyline = skyline;
  }

  /**
   * Get the size of the working vector storing the matrix.
   * 
   * @return nwk the size of the working vector.
   */
  public int getNwk() {
    return nwk;
  }

  /**
   * Set the size of the working vector storing the matrix.
   * 
   * @param nwk
   *          the size of the working vector.
   */
  public void setNwk(int nwk) {
    this.nwk = nwk;
  }

  /**
   * Returns a full double[][] matrix corresponding to this matrix stored in skyline profile.
   * @return a full squared matrix
   */
  public double[][] getMatrix() {
    int n = this.getNumRow();
    double[][] full = new double[n][n];

    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        full[i][j] = this.getElement(i, j);
      }
    }
    return full;
  }

  /**
   * This method sets this IMatrix to double[][]. It's not supported by a
   * skyline matrix.
   * 
   * @param matrix
   *          the matrix to set
   */
  @Override
  public void setMatrix(double[][] matrix) {
    throw new UnsupportedOperationException("Operation setMatrix(double[][]) not supported in skylineMatrix");
  }

  /**
   * This method solves the system <i>Ax=b</i> using the LDL^T factorization of
   * A stored as its skyline profile. It <b>overwrites</b> this A matrix as well
   * as the input vector y. Adapted from STAP due to Bathe in his book 1996.
   * 
   * @param y
   *          the right hand side.
   * @param modex
   *          Mode of execution: 1 factorization only; 2 back substitution
   *          (assumed 1 was called previously); 3=1+2
   * @return y the solution vector. The output vector overwrites the input
   *         vector.
   */
  public IVector ldltSolver(IVector y, int modex) {
    /* local variables */
    int kn;
    int kl;
    int ku;
    int kh;
    int k;
    int ic;
    int klt;
    int ki;
    int nd;
    int kk;
    double b;
    double c;

    /* Matrix factorization */
    int[] maxa = this.height;
    int nn = maxa.length - 1;
    double[] a = this.skyline.getVector();
    double[] v = y.getVector();

    if (modex == 1 || modex == 3) {
      // this.write("\nA before factorization\n");
      for (int n = 0; n < nn; n++) {
        kn = maxa[n];
        kl = kn + 1;
        ku = maxa[n + 1] - 1;
        kh = ku - kl;

        if (kh > 0) {
          k = n - kh;
          ic = 0;
          klt = ku;

          for (int j = 0; j < kh; j++) {
            ic++;
            klt--;
            ki = maxa[k];
            nd = maxa[k + 1] - ki - 1;

            if (nd > 0) {
              /* minumum between ic and nd */
              if (ic > nd) {
                kk = nd;
              } else {
                kk = ic;
              }

              c = 0;
              for (int jj = 1; jj <= kk; jj++) {
                c += a[ki + jj] * a[klt + jj];
              }
              a[klt] -= c;
            } /* if */

            k++;
          } /* for j */

        } /* if */

        if (kh >= 0) {
          k = n;
          b = 0;

          for (int kj = kl; kj <= ku; kj++) {
            k--;
            ki = maxa[k];
            c = a[kj] / a[ki];
            b += c * a[kj];
            a[kj] = c;
          } /* for kj */

          a[kn] -= b;

        } /* if */

        if (a[kn] <= 0) {
          System.out.println("\n\n\nSTOP - STIFFNESS MATRIX NOT POSITIVE DEFINITE\n\n");
          System.out.printf("NON-POSITIVE PIVOT FOR EQUATION %4d\n", n);
          System.out.printf("PIVOT = %20.12f\n", a[kn]);
          // this.write("\nCuu\n");
          System.exit(1);
        } /* if */

      } /* for n */
    }

    /* RHS reduction */
    if (modex == 2 || modex == 3) {
      for (int n = 0; n < nn; n++) {
        kl = maxa[n] + 1;
        ku = maxa[n + 1] - 1;
        if ((ku - kl) >= 0) {
          k = n;
          c = 0;
          for (int kj = kl; kj <= ku; kj++) {
            k--;
            c += a[kj] * v[k];
          } /* for kj */

          v[n] -= c;
        } /* if */

      } /* for n */

      /* back-substitution */

      for (int n = 0; n < nn; n++) {
        k = maxa[n];
        v[n] /= a[k];
      } /* for */

      if (nn > 1) {
        int n = nn - 1;
        for (int jj = 1; jj < nn; jj++) {
          kl = maxa[n] + 1;
          ku = maxa[n + 1] - 1;

          if ((ku - kl) >= 0) {
            k = n;
            for (int kj = kl; kj <= ku; kj++) {
              k--;
              v[k] -= a[kj] * v[n];
            } /* for */

          } /* if */

          n--;

        } /* for jj */
      } /* if */
    }
    return new IVector(v);
  }

  @Override
  public void dump(String msg) {
    Map<String, String> envMap = System.getenv();
    boolean dump = false;
    if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
      dump = true;
    }
    if (dump) {
      System.out.printf("*** Dump of the skyline matrix A%s ***\n", msg);
      int i;
      double aij;

      for (int j = 0; j < this.numberOfColumns; j++) {
        System.out.printf("*** column %d\n", j);
        i = j;
        for (int k = this.height[j]; k < this.height[j + 1]; k++) {
          aij = this.skyline.getElement(k);
          System.out.printf("%2d %2d %31.24E\n", i, j, aij);
          i--;
        }
      }
    }
  }
  
  public static class SkylineMatrixFactory implements MatrixFactory {

    public SkylineMatrixFactory() {
      
    }
    
    @Override
    public IMatrix createMatrix(int nRow, int nCol) {
      return new IMatrix(nRow, nCol);
    }
    
  }
  
}
