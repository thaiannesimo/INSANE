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

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * A double precision, squared, sparse matrix. Numbering begins with zero. Uses
 * the compressed column storage (CCS) format.
 * @author Marcella Andrade, Ramon P Silva, Samir Silva Saliba
 * @since May 2015, last modified November 2019.
 */

public class SparseMatrix extends IMatrix implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  private double[] ax;
  private int[] ap;
  private int[] ai;
  private int n;
  private int nnz;
  private int iCache;
  private int jCache;
  private int kCache;

  private double[] info = new double[90];
  private double[] control = new double[20];

  private int[] ic;
  private List<Integer> jc;

  private double scaledConditionNumber = 0.0;

  /**
   * Constructs a SparseMatrix from a data structure previously set.
   * @param ap The column pointer, size n+1.
   * @param ai A vector of integers, size nnz, containing the row pointer within
   * each column.
   */
  public SparseMatrix(int[] ap, int[] ai) {
    this.n = ap.length - 1;
    this.nnz = ai.length;
    this.setNumCol(n);
    this.setNumRow(n);
    this.setAp(ap);
    this.setAi(ai);
    this.setAx(new double[this.nnz]);
    this.iCache = -1;
    this.jCache = -1;
    this.kCache = -1;
  }

  /**
   * Constructs a SparseMatrix from an IMatrix object.
   * @param a an IMatrix.
   */
  public SparseMatrix(IMatrix a) {
    this.n = a.getNumCol();
    this.setNumCol(a.getNumCol());
    this.setNumRow(a.getNumRow());
    this.ap = new int[n + 1];
    int count = 0;

    for (int j = 0; j < n; j++) {
      for (int i = 0; i < n; i++) {
        if (a.getElement(i, j) != 0.0) {
          count++;
        }
      }
      this.ap[j + 1] = count;
    }
    this.nnz = count;
    this.ai = new int[nnz];
    this.ax = new double[nnz];
    double x;

    count = 0;
    for (int j = 0; j < n; j++) {
      for (int i = 0; i < n; i++) {
        x = a.getElement(i, j);
        if (x != 0) {
          this.ai[count] = i;
          this.ax[count] = x;
          count++;
        }
      }
    }
  }

  /**
   * Constructs a SparseMatrix.
   */
  public SparseMatrix() {
    this.n = 1;
    this.nnz = 1;
    this.setNumCol(n);
    this.setNumRow(n);
    this.iCache = -1;
    this.jCache = -1;
    this.kCache = -1;
  }

  /**
   * Constructs a SparseMatrix from a data structure previously set.
   * @param ap The column pointer, size n+1.
   * @param ai A vector of integers, size nnz, containing the row pointer within
   * each column.
   * @param ax A vector of doubles, size nnz, containing the value of the sparse
   * matrix at the position specified by ap(j), ai(k).
   */
  public SparseMatrix(int[] ap, int[] ai, double[] ax) {
    this.n = ap.length - 1;
    this.nnz = ai.length;
    this.setNumCol(n);
    this.setNumRow(n);
    this.setAp(ap);
    this.setAi(ai);
    this.setAx(ax);
    this.iCache = -1;
    this.jCache = -1;
    this.kCache = -1;
  }

  /**
   * Constructs a copy of SparseMatrix.
   * @param sm A sparse matrix to be copied.
   */
  public SparseMatrix(SparseMatrix sm) {
    this.n = sm.getSysOrder();
    this.nnz = sm.getNumberOfNonzeros();
    this.setNumCol(n);
    this.setNumRow(n);
    this.ai = new int[nnz];
    this.ap = new int[n + 1];
    this.ax = new double[nnz];
    for (int i = 0; i < nnz; i++) {
      this.ai[i] = sm.getAi()[i];
      this.ax[i] = sm.getAx()[i];
    }
    for (int i = 0; i < (n + 1); i++) {
      this.ap[i] = sm.getAp()[i];
    }
    this.iCache = -1;
    this.jCache = -1;
    this.kCache = -1;
  }

  /**
   * Sets the number of columns and rows, for a square matrix.
   * @param n the number of columns and rows.
   */
  public void setSysOrder(int n) {
    this.n = n;
  }

  /**
   * getSysOrder.
   * @return n the number of columns and rows, for a square matrix.
   */
  public int getSysOrder() {
    return this.n;
  }

  /**
   * getNumberOfNonzeros.
   * @return NNZ the number of nonzeros entries.
   */
  public int getNumberOfNonzeros() {
    return nnz;
  }

  /**
   * Sets numberOfNonZeros.
   * @param nz is set as numberOfNonZeros
   */
  public void setNumOfNonZeros(int nz) {
    this.nnz = nz;

  }

  /**
   * Sets Ai A vector of integers, size nnz, containing the row pointer within
   * each column.
   * @param ai .
   */
  public void setAi(int[] ai) {
    this.ai = ai;
  }

  /**
   * getAi.
   * @return ai A vector of integers, size nnz, containing the row pointer
   * within each column.
   */
  public int[] getAi() {
    return ai;
  }

  /**
   * Gets Ax.
   * @return the ax A vector of doubles, size nnz, containing the value of the
   * sparse matrix at the position specified by ap(j), ai(k).
   */
  public double[] getAx() {
    return ax;
  }

  /**
   * getAp.
   * @return ap The column pointer, size n+1.
   */
  public int[] getAp() {
    return ap;
  }

  /**
   * setAp.
   * @param ap The column pointer, size n+1.
   */
  public void setAp(int[] ap) {
    this.ap = ap;
  }

  /**
   * setAx.
   * @param ax A vector of doubles, size nnz, containing the value of the sparse
   * matrix at the position specified by ap(j), ai(k).
   */
  public void setAx(double[] ax) {
    this.ax = ax;
  }

  public double[] getControl() {
    return this.control;
  }

  public void setControl(double[] control) {
    this.control = control;
  }

  public double[] getInfo() {
    return this.info;
  }

  public void setInfo(double[] info) {
    this.info = info;
  }

  native double getSpectraConditionNumber(int[] ap, int[] ai, double[] ax);

  /**
   * Returns the condition number of this matrix, by calling a native library,
   * namely, Spectra Lib. A copy of this matrix is used inside the native
   * method.
   * 
   * @return the condition number of this matrix.
   * @author ramon 29/07/2019
   */
  public double getConditionNumber() {
    // return info[67];
    long startTime = System.currentTimeMillis();
    double condNum = getSpectraConditionNumber(this.ap, this.ai, this.ax);
    long endTime = System.currentTimeMillis();
    System.out.printf("\ngetSpectraConditionNumber() took %d ms\n", (endTime - startTime));
    System.out.flush();
    return condNum;
  }

  /**
   * Multiply this sparse matrix by vector v.
   * @param v given double[] vector.
   * @return z double[] vector.
   */
  public double[] vecMul(double[] v) {
    int n = v.length;
    double[] z = new double[n];
    // Multiply this matrix times v
    for (int j = 0; j < n; j++) {
      for (int k = ap[j]; k < ap[j + 1]; k++) {
        int i = ai[k];
        z[i] += this.getAx()[k] * v[j];
      }
    }
    return z;
  }

  @Override
  public Object clone() {
    SparseMatrix aux = new SparseMatrix(this);
    return aux;
  }

  @Override
  public void dump(String msg) {
    Map<String, String> envMap = System.getenv();
    boolean dump = false;
    if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
      dump = true;
    }
    if (dump) {
      System.out.printf("*** Dump of the sparse matrix %s ***\n", msg);
      int i;
      double aij;

      for (int j = 0; j < n; j++) {
        // System.out.printf("col(%d) = %d (%d,%d)\n", j, (ap[j + 1] - ap[j]),
        // ai[ap[j]], ai[ap[j + 1] - 1]);
        System.out.printf("col(%d): %d\n", j, (ap[j + 1] - ap[j]));
        // System.out.printf("*** column %d\n", j);
        for (int k = ap[j]; k < ap[j + 1]; k++) {
          i = ai[k];
          aij = ax[k];
          System.out.printf("%2d %2d %31.24E\n", i, j, aij);
          i--;
        }
      }
    }
  }

  @Override
  public void dumps(String msg) {
    Map<String, String> envMap = System.getenv();
    boolean dump = false;
    if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
      dump = true;
    }
    if (dump) {
      System.out.printf("*** Dump of the sparse matrix %s ***\n", msg);

      for (int j = 0; j < n; j++) {
        System.out.printf("col(%d) = %d: ", j, (ap[j + 1] - ap[j]));
        for (int k = ap[j]; k < ap[j + 1]; k++) {
          System.out.printf(" %d", ai[k]);
        }
        System.out.println();
      }
    }
  }

  /**
   * Performs a binary search in order to locate an index in the sparse data
   * structure.
   * @param i the row index.
   * @param low the left index of the search range.
   * @param high the right index of the search range.
   * @return the index location in the row pointer ai int[] vector. If the row i
   * is outside the range, returns -1.
   */
  @SuppressWarnings("unused")
  private int binarySearch(int i, int low, int high) {
    int middle = low + (high - low) / 2;
    int imiddle = ai[middle];
    int ilow = ai[low];
    int ihigh = ai[high];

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
   * Performs a binary search in order to locate an index in the sparse data
   * structure.
   * @param i the row index.
   * @param j the column index.
   * @param low the left index of the search range (inclusive).
   * @param high the right index of the search range (inclusive).
   * @return the index location in the row pointer ai int[] vector. Returns -1
   * if entry (i, j) is outside the sparse range.
   */
  private int binarySearch(int i, int j, int low, int high) {
    // Check cache to avoid performing the same search
    if (iCache == i && jCache == j) {
      return kCache;
    }

    int middle = low + (high - low) / 2;
    int imiddle = ai[middle];
    int ilow = ai[low];
    int ihigh = ai[high];

    if (i == imiddle && i == ilow && i == ihigh) {
      // Sets cache.
      iCache = i;
      jCache = j;
      kCache = middle;
      return middle;
    } else if (i <= imiddle && i >= ilow) {
      return binarySearch(i, j, low, middle);
    } else if (i >= imiddle && i <= ihigh) {
      return binarySearch(i, j, middle + 1, high);
    } else {
      return -1;
    }
  }

  @Override
  public void setElement(int i, int j, double value) {
    int k = binarySearch(i, j, ap[j], ap[j + 1] - 1);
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
    int k = binarySearch(i, j, ap[j], ap[j + 1] - 1);
    if (k >= 0) {
      return ax[k];
    } else {
      // System.out.printf("*** Error in SparseMatrix:GetElement(%d, %d) ***\n",
      // i, j);
      return 0;
    }
  }

  /**
   * This is a auxiliary method to make a sparse matrix addition, it is
   * responsible to assembly the vectors ic and jc (they are similar ap and ai),
   * that contain information about number of non zeros and positions,
   * respectively.
   * @param a first sparse matrix
   * @param b second sparse matrix
   */
  private void getAddStructure(SparseMatrix a, SparseMatrix b) {
    int[] ia = a.getAp();
    int[] ja = a.getAi();

    int[] ib = b.getAp();
    int[] jb = b.getAi();

    int na = a.getNumRow();
    int ma = a.getNumCol();

    int nb = b.getNumRow();
    int mb = b.getNumCol();

    ic = new int[na + 1];
    jc = new ArrayList<Integer>();

    if (na != nb || ma != mb) {
      throw (new MismatchedSizeException());
    }

    int ip = 0;
    int[] ix = new int[na];

    for (int i = 1; i <= ma; i++) {
      List<Integer> auxJc = new ArrayList<Integer>();
      int iaa = ia[i - 1];
      int iab = ia[i] - 1;

      int iba = ib[i - 1];
      int ibb = ib[i] - 1;

      if (iab >= iaa) {
        int jp = iaa;
        while (jp <= iab) {
          int j = ja[jp];
          auxJc.add(j);
          ip++;
          ix[j] = i;
          jp++;
        }
      }

      if (ibb >= iba) {
        int jp = iba;
        while (jp <= ibb) {
          int j = jb[jp];
          if (ix[j] != i) {
            auxJc.add(j);
            ip++;
            ix[j] = i;
          }
          jp++;
        }
      }
      Collections.sort(auxJc);

      for (int k = 0; k < auxJc.size(); k++) {
        jc.add(auxJc.get(k));
      }
      ic[i] = ip;
    }
  }

  /**
   * Sets the value of this sparse matrix to sum of itself and sparse matrix b.
   * 
   * @param b the other sparse matrix
   */
  public void add(SparseMatrix b) {
    this.getAddStructure(this, b);

    int[] ia = this.getAp();
    int[] ja = this.getAi();
    double[] an = this.getAx();

    int[] ib = b.getAp();
    int[] jb = b.getAi();
    double[] bn = b.getAx();

    int na = this.getNumRow();
    int ma = this.getNumCol();

    int nb = b.getNumRow();
    int mb = b.getNumCol();

    if (na != nb || ma != mb) {
      throw (new MismatchedSizeException());
    }

    double[] x = new double[ma];
    double[] cn = new double[this.jc.size()];

    for (int i = 0; i < ma; i++) {
      int ih = i + 1;
      int ica = ic[i];
      int icb = ic[ih] - 1;

      if (icb >= ica) {
        int ip = ica;
        while (ip <= icb) {
          x[jc.get(ip)] = 0;
          ip++;
        }

        int iaa = ia[i];
        int iab = ia[ih] - 1;

        if (iab >= iaa) {
          ip = iaa;
          while (ip <= iab) {
            x[ja[ip]] = an[ip];
            ip++;
          }
        }

        int iba = ib[i];
        int ibb = ib[ih] - 1;

        if (ibb >= iba) {
          ip = iba;
          int j = 0;
          while (ip <= ibb) {
            j = jb[ip];
            x[j] = x[j] + bn[ip];
            ip++;
          }
        }

        ip = ica;
        while (ip <= icb) {
          cn[ip] = x[jc.get(ip)];
          ip++;
        }
      }
    }

    this.setAi(this.convertListToVector(this.jc));
    this.setAp(this.ic);
    this.setAx(cn);
    this.setNumOfNonZeros(this.jc.size());
  }

  /**
   * Convert a List to a Vector of integer.
   * @param list List of integer
   * @return a vector of integer
   */
  private int[] convertListToVector(List<Integer> list) {
    int[] vector = new int[list.size()];
    for (int i = 0; i < vector.length; i++) {
      vector[i] = list.get(i);
    }
    return vector;
  }

  public double getNormalizedMatrixAndConditionNumber(int step) {

    SparseMatrix ke = new SparseMatrix(this);
    int n = this.getNumRow();
    double[] tij = new double[n];
    double[] fn = new double[n];
    int i = 0;
    double aii = 0;

    // Compute normalized terms
    try {
      for (i = 0; i < n; i++) {
        aii = ke.getElement(i, i);
        if (aii < 0) {
//          throw new Exception();
          tij[i] = 1.0 / Math.sqrt(Math.abs(aii));
        } else if (aii > 0) {
          tij[i] = 1.0 / Math.sqrt(aii);
        } else {
          tij[i] = 0;
        }
      }
    } catch (Exception e) {
      System.out.println("babuskaSparseSolver(): element(" + i + "," + i + ")= " + aii);
      System.exit(-1);
    }

    // Normalizes this matrix, storing the result into the matrix ke
    for (int j = 0; j < n; j++) {
      for (int k = ap[j]; k < ap[j + 1]; k++) {
        i = ai[k];
        ke.getAx()[k] *= tij[i] * tij[j];
      }
    }

    // Normalized matrix

    // SparseMatrix kn = new SparseMatrix(ke);

    // double a = kn.getConditionNumber();
    // System.out.println("CN = " + a);

    // return a;

    // Se quiser calcular o CN tem de descomentar aqui

    ke.exportSparseMatrix(step);
    return -1;

  }

  private void exportSparseMatrix(int step) {

    LocalDateTime myDateObj = LocalDateTime.now();
    DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");
    String formattedDate = myDateObj.format(myFormatObj);
    String fn = "C:/Users/thaia/OneDrive/Documentos/Doutorado DEES/Pesquisa/Matlab/" + step + ".dat";
    // String fn = "./matriz" + formattedDate + ".dat";
    String str = "";

    try {
      File file = new File(fn);
      FileWriter fw = new FileWriter(file);
      BufferedWriter out = new BufferedWriter(fw);
      Integer is;
      Double ds;
      for (int j = 0; j < n; j++) {
        for (int k = ap[j]; k < ap[j + 1]; k++) {
          is = ai[k] + 1;
          str = is.toString() + " ";
          is = j + 1;
          str = str + is.toString() + " ";
          ds = ax[k];
          str = str + ds.toString() + "\n";
          out.write(str);
        }
      }
      out.close();
    } catch (IOException e) {
      throw new UnsupportedOperationException("Exception trying to create file in SparseMatrix::exportSparseMatrix.");
    }

  }

  public double getScaledConditionNumber() {
    return scaledConditionNumber;
  }

  public void setScaledConditionNumber(double scaledConditionNumber) {
    this.scaledConditionNumber = scaledConditionNumber;
  }

}
