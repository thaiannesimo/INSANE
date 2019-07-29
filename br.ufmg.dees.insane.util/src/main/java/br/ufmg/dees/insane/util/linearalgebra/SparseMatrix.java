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

import org.la4j.matrix.DenseMatrix;

import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import no.uib.cipr.matrix.DenseVectorSub;
import no.uib.cipr.matrix.EVD;
import no.uib.cipr.matrix.sparse.ArpackSym.Ritz;

/**
 * A double precision, squared, sparse matrix. Numbering begins with zero. Uses
 * the compressed column storage (CCS) format.
 * 
 * @author Marcella Andrade, Ramon P Silva
 * @since May 2015, last modified July 2015.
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
  
  //Karla doutorado
  
/*  public static double EPSILON = Math.pow(2.0, -52.0);*/

  
  //karla doutorado

  /**
   * A native solver based on the SuiteSparse library by Tim Davis. It uses its
   * umfpack package.
   * 
   * @param ap
   *          The column pointer, size n+1.
   * @param ai
   *          A vector of integers, size nnz, containing the row pointer within
   *          each column.
   * @param ax
   *          A vector of doubles, size nnz, containing the value of the sparse
   *          matrix at the position specified by ap(j), ai(k).
   * @param b
   *          The right hand side, a vector of doubles with size n.
   * @param x
   *          The solution vector, size n. The java code should allocate it.
   * @return x The solution vector.
   */
  native double[] suiteSparseSolver(int[] ap, int[] ai, double[] ax, double[] b, double[] x);

  /**
   * A native solver based on the SuiteSparse library by Tim Davis. It uses its
   * umfpack package.
   * 
   * @param ap
   *          The column pointer, size n+1.
   * @param ai
   *          A vector of integers, size nnz, containing the row pointer within
   *          each column.
   * @param ax
   *          A vector of doubles, size nnz, containing the value of the sparse
   *          matrix at the position specified by ap(j), ai(k).
   * @param b
   *          The right hand side, a vector of doubles with size n.
   * @param x
   *          The solution vector, size n. The java code should allocate it.
   * @param info
   *          The info vector, size 90.
   * @param control
   *          The control vector, size 20.
   * @return x The solution vector.
   */
  native double[] suiteSparseSolver2(int[] ap, int[] ai, double[] ax, double[] b, double[] x, double[] info,
      double[] control);

  /**
   * A native solver based on the Spectra library by. It uses the Eigen package.
   * 
   * @param ap The column pointer, size n+1.
   * @param ai A vector of integers, size nnz, containing the row pointer within
   *           each column.
   * @param ax A vector of doubles, size nnz, containing the value of the sparse
   *           matrix at the position specified by ap(j), ai(k).
   * @return The condition number of this matrix.
   */
  native double getSpectraConditionNumber(int[] ap, int[] ai, double[] ax);

  static {
    System.out.println(System.getProperty("os.name") + "-" + System.getProperty("os.arch"));
    if (System.getProperty("os.name").trim().toLowerCase().contains("windows")) { // Windows
                                                                                  // x64
                                                                                  // or
                                                                                  // x32
      if (System.getProperty("os.arch").trim().toLowerCase().contains("64")) { // x32
                                                                               // libraries
        System.out.println("*** Loading Windows x64 sparse solver classes ***");
        System.loadLibrary("libwinpthread-1");
        System.loadLibrary("libgcc_s_seh-1");
        System.loadLibrary("libgcc_s_sjlj-1");
        System.loadLibrary("libquadmath-0");
        System.loadLibrary("libgfortran-3");
        System.loadLibrary("libopenblas");
        System.loadLibrary("libstest_win64");
        //System.loadLibrary("stest");
      } else { // x32 libraries
        System.out.println("*** Loading Windows x32 sparse solver classes ***");
        System.loadLibrary("libwinpthread-1");
        System.loadLibrary("libgcc_s_sjlj-1");
        System.loadLibrary("libquadmath-0");
        System.loadLibrary("libgfortran-3");
        System.loadLibrary("libopenblas");
        System.loadLibrary("libstest_win32");
      }
    } else { // Linux e MacOs x64
      System.out.println("*** Loading default x64 sparse solver class ***");
      System.loadLibrary("insanespectrajni");
      System.loadLibrary("stest");
    }
  }

  /**
   * Sets the number of columns and rows, for a square matrix.
   * 
   * @param n
   *          the number of columns and rows.
   */
  public void setSysOrder(int n) {
    this.n = n;
  }

  /**
   * @return n the number of columns and rows, for a square matrix.
   */
  public int getSysOrder() {
    return this.n;
  }

  /**
   * @return NNZ the number of nonzeros entries.
   */
  public int getNumberOfNonzeros() {
    return nnz;
  }

  /**
   * @param nz
   *          is set as numberOfNonZeros
   */
  public void setNumOfNonZeros(int nz) {
    this.nnz = nz;

  }

  /**
   * Sets Ai A vector of integers, size nnz, containing the row pointer within
   * each column.
   * 
   * @param ai
   *          .
   */
  public void setAi(int[] ai) {
    this.ai = ai;
  }

  /**
   * @return ai A vector of integers, size nnz, containing the row pointer
   *         within each column.
   */
  public int[] getAi() {
    return ai;
  }

  /**
   * @return the ax A vector of doubles, size nnz, containing the value of the
   *         sparse matrix at the position specified by ap(j), ai(k).
   */
  public double[] getAx() {
    return ax;
  }

  /**
   * @return ap The column pointer, size n+1.
   */
  public int[] getAp() {
    return ap;
  }

  /**
   * @param ap
   *          The column pointer, size n+1.
   */
  public void setAp(int[] ap) {
    this.ap = ap;
  }

  /**
   * @param ax
   *          A vector of doubles, size nnz, containing the value of the sparse
   *          matrix at the position specified by ap(j), ai(k).
   */
  public void setAx(double[] ax) {
    this.ax = ax;
  }

  /**
   * Native sparse solver (umfpack) from the SuiteSparse.
   * 
   * @param b
   *          the right hand side vector.
   * @param x
   *          the vector that will store the solution.
   * @return the solution vector.
   */
  public double[] sparseSolver(double[] b, double[] x) {
    return suiteSparseSolver(this.ap, this.ai, this.ax, b, x);
  }

  /**
   * Native sparse solver (umfpack) from the SuiteSparse.
   * 
   * @param b
   *          the right hand side vector.
   * @param x
   *          the vector that will store the solution.
   * @return the solution vector.
   */
  public double[] sparseSolver2(double[] b, double[] x) {
    return suiteSparseSolver2(this.ap, this.ai, this.ax, b, x, info, control);
  }

  /**
   * Returns an estimate of the condition number of this matrix, after solving
   * the system of equation.
   * 
   * @return the condition number of this matrix.
   */
  public double getConditionNumber() {
    //return info[67];
    long startTime = System.currentTimeMillis();
    double condNum = getSpectraConditionNumber(this.ap, this.ai, this.ax);
    long endTime = System.currentTimeMillis();
    System.out.printf("\ngetSpectraConditionNumber() took %d ms\n", (endTime - startTime));
    System.out.flush();
    return condNum;
  }

  /**
   * This method solves a linear system by the Babuska procedure TKT U = TF. The
   * internal linear systems are solved by the native sparse solver (umfpack).
   * 
   * @param f
   *          the right hand side vector.
   * @param x
   *          the vector that will store the solution.
   * @return the solution vector.
   */
  public double[] babuskaSparseSolver(double[] f, double[] x) {
    
    SparseMatrix ke = new SparseMatrix(this);
    int n = this.getNumRow();
    double[] tij = new double[n];
    double[] fn = new double[n];
    int i = 0;
    double aii = 0;
    double babuskaPerturb = 1e-10;
    double babuskaTol = 1e-10;
    double eps;

    // Compute normalized terms
    try {
      for (i = 0; i < n; i++) {
        aii = ke.getElement(i, i);
        if (aii < 0) {
          throw new Exception();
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

    // Normalizes the right hand side vector
    for (i = 0; i < n; i++) {
      fn[i] = f[i] * tij[i];
    }

    // Normalizes this matrix, storing the result into the matrix ke
    for (int j = 0; j < n; j++) {
      for (int k = ap[j]; k < ap[j + 1]; k++) {
        i = ai[k];
        ke.getAx()[k] *= tij[i] * tij[j];
      }
    }

    // Normalized matrix
    SparseMatrix kn = new SparseMatrix(ke);
    
 //Karla doutorado 1
    
   //Calculo do numero de condicao via metodo nativo do SuiteSparse
    
    //double [] x2=kn.sparseSolver2(f, x);
    //System.out.print("\n Condition number SuiteSparse native: " + kn.getConditionNumber());
    System.out.print("\n Condition number Spectra native: " + kn.getConditionNumber());
    
 //Karla doutorado 1

    
    
    
 //Karla doutorado 2
    
    //Calculo do numero de condicao via autovalores
    
/*       
       int numRow = kn.getNumRow();
       int numCol = kn.getNumCol();

       IMatrix kn2 = new IMatrix(numRow,numCol);
       
       for (int l = 0; l < numRow; l++) {
         for (int m = 0; m < numCol; m++) {
           kn2.setElement(l, m, kn.getElement(l, m));}}
       
     //Trying to get Condition Number by eigenvalues of a Matrix
       
       IEigenvalueDecomposition iEigen = new IEigenvalueDecomposition(kn2);
       IMatrix eigenvaluesMatrix = iEigen.getD();
       IVector eigenvalues = new IVector(eigenvaluesMatrix.getNumRow());
       for (int k = 0; k < eigenvaluesMatrix.getNumRow(); k++){
         for (int j = 0; j < eigenvaluesMatrix.getNumCol(); j++){
           if (k == j){
             eigenvalues.addElement(k, eigenvaluesMatrix.getElement(k, j));
          }
         }
       }
       double minorLambda =  0.0;
       
       // Finding the first non-zero eigenvalue
      
       double tolerance = 1.0e-100;
      
       for (int k = 0; k < eigenvalues.getSize(); k++){
          if (Math.abs(eigenvalues.getElement(k)) > tolerance){
           minorLambda = eigenvalues.getElement(k);
           break;
         }
       }
       
       double majorLambda = eigenvalues.getElement(0);
       
       // Searching for the smallest and the biggest eingenvalue
       
       for (int k = 0; k < eigenvalues.getSize(); k++){
         if (Math.abs(minorLambda) > Math.abs(eigenvalues.getElement(k))){
           minorLambda = Math.abs(eigenvalues.getElement(k));
         }
         if (Math.abs(majorLambda) < Math.abs(eigenvalues.getElement(k))){
          majorLambda = Math.abs(eigenvalues.getElement(k));
         }
       }
       
       System.out.println("\n Condition number by eigenvalues is: " + majorLambda/minorLambda);
*/       
 //karla doutorado 2
    
    

    // Perturbed matrix
    ke.addPerturbDiag(babuskaPerturb);

    // Setup
    x = ke.sparseSolver2(fn, x); // x = ke^-1 fn
    IVector ui = new IVector(x); // u0 = ke^-1 fn
    x = kn.vecMul(x); // x = kn u0
    IVector t = new IVector(x); // t = kn u0
    IVector ri = new IVector(fn); // r0 = fn
    ri.sub(t); // r0 = fn - kn u0
    eps = 1.0 / t.dot(ui); // eps = 1 / (kn u0).u0;

    x = ke.sparseSolver2(ri.toDoubleArray(), x); // x = ke^-1 r0
    IVector ei = new IVector(x); // e0 = ke^-1 r0
    x = kn.vecMul(x); // x = kn e0
    t = new IVector(x); // t = kn e0
    eps *= t.dot(ei); // eps = (kn e0).e0 / (kn u0).u0;

    // Iterative refinement
    while (Math.abs(eps) > babuskaTol) {
      x = kn.vecMul(ei.toDoubleArray()); // x = kn ei
      t = new IVector(x); // t = x
      ri.sub(t); // ri = ri - kn ei
      x = ke.sparseSolver2(ri.toDoubleArray(), x); // x = ke^-1 ri
      ei = new IVector(x); // ei = x
      ui.add(ei); // ui = ui + ei
      t = new IVector(kn.vecMul(x)); // t = kn ei
      eps = t.dot(ei); // eps = (kn ei).ei
      x = ui.toDoubleArray(); // x = ui
      t = new IVector(kn.vecMul(x)); // t = kn ui
      eps /= t.dot(ui); // eps = (kn ei).ei / (kn ui).ui;
      System.out.println(" Babuska= " + Math.abs(eps));
    }

    // Solution vector
    for (i = 0; i < n; i++) {
      x[i] = ui.getElement(i) * tij[i];
    }

    
//Karla doutorado antigo (desconsiderar)
  
 /*   
    int numRow = kn.getNumRow();
    int numCol = kn.getNumCol();

    IMatrix kn2 = new IMatrix(numRow,numCol);
    
    for (int l = 0; l < numRow; l++) {
      for (int m = 0; m < numCol; m++) {
        kn2.setElement(l, m, kn.getElement(l, m));}}
    
  //Trying to get Condition Number by eigenvalues of a Matrix
    
    IEigenvalueDecomposition iEigen = new IEigenvalueDecomposition(kn2);
    IMatrix eigenvaluesMatrix = iEigen.getD();
    IVector eigenvalues = new IVector(eigenvaluesMatrix.getNumRow());
    for (int k = 0; k < eigenvaluesMatrix.getNumRow(); k++){
      for (int j = 0; j < eigenvaluesMatrix.getNumCol(); j++){
        if (k == j){
          eigenvalues.addElement(k, eigenvaluesMatrix.getElement(k, j));
       }
      }
    }
    double minorLambda =  0.0;
    
    // Finding the first non-zero eigenvalue
   
    double tolerance = 1.0e-100;
   
    for (int k = 0; k < eigenvalues.getSize(); k++){
       if (Math.abs(eigenvalues.getElement(k)) > tolerance){
        minorLambda = eigenvalues.getElement(k);
        break;
      }
    }
    
    double majorLambda = eigenvalues.getElement(0);
    
    // Searching for the smallest and the biggest eingenvalue
    
    for (int k = 0; k < eigenvalues.getSize(); k++){
      if (Math.abs(minorLambda) > Math.abs(eigenvalues.getElement(k))){
        minorLambda = Math.abs(eigenvalues.getElement(k));
      }
      if (Math.abs(majorLambda) < Math.abs(eigenvalues.getElement(k))){
       majorLambda = Math.abs(eigenvalues.getElement(k));
      }
    }
    
    System.out.println("Condition number by eigenvalues is: " + majorLambda/minorLambda);
    */
 // System.out.println("Condition number is: " + kn.cond2norm());
    
//karla doutorado
    
    
    
    return x;
  }

  /**
   * Multiply this sparse matrix by vector v.
   * 
   * @param v
   *          given double[] vector.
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

  /**
   * Constructs a SparseMatrix from an IMatrix object.
   * 
   * @param a
   *          an IMatrix.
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
   * 
   * @param ap
   *          The column pointer, size n+1.
   * @param ai
   *          A vector of integers, size nnz, containing the row pointer within
   *          each column.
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
   * Constructs a SparseMatrix from a data structure previously set.
   * 
   * @param ap
   *          The column pointer, size n+1.
   * @param ai
   *          A vector of integers, size nnz, containing the row pointer within
   *          each column.
   * @param ax
   *          A vector of doubles, size nnz, containing the value of the sparse
   *          matrix at the position specified by ap(j), ai(k).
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
   * 
   * @param sm
   *          A sparse matrix to be copied.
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
   * 
   * @param i
   *          the row index.
   * @param low
   *          the left index of the search range.
   * @param high
   *          the right index of the search range.
   * @return the index location in the row pointer ai int[] vector. If the row i
   *         is outside the range, returns -1.
   */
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
   * 
   * @param i
   *          the row index.
   * @param j
   *          the column index.
   * @param low
   *          the left index of the search range (inclusive).
   * @param high
   *          the right index of the search range (inclusive).
   * @return the index location in the row pointer ai int[] vector. Returns -1
   *         if entry (i, j) is outside the sparse range.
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
      System.out.printf("*** Error in SparseMatrix:SetElement(). Entry (%d, %d) is outside the sparse pattern ***\n", i,
          j);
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
  
  
  //Karla doutorado
  
  
/*  public static EVD eigen(SparseMatrix A, int k, double kappa, int maxIter) {
    if (A.getNumRow() != A.getNumRow()) {
        throw new IllegalArgumentException(String.format("Matrix is not square: %d x %d", A.getNumRow(), A.getNumCol()));
    }

    if (!A.isSymmetric()) {
        throw new IllegalArgumentException("Matrix is not symmetric.");
    }

    if (k < 1 || k > A.getNumCol()) {
        throw new IllegalArgumentException("k is larger than the size of A: " + k + " > " + A.getNumRow());
    }

    //double EPSILON = Math.pow(2.0, -52.0);
    
    if (kappa <= EPSILON) {
        throw new IllegalArgumentException("Invalid tolerance: kappa = " + kappa);
    }

    if (maxIter <= 0) {
        maxIter = 10 * A.getNumRow();
    }

    int n = A.getNumRow();
    int intro = 0;

    // roundoff estimate for dot product of two unit vectors
    double eps = EPSILON * Math.sqrt(n);
    double reps = Math.sqrt(EPSILON);
    double eps34 = reps * Math.sqrt(reps);
    kappa = Math.max(kappa, eps34);

    // Workspace
    // wptr[0]             r[j]
    // wptr[1]             q[j]
    // wptr[2]             q[j-1]
    // wptr[3]             p
    // wptr[4]             p[j-1]
    // wptr[5]             temporary worksapce
    double[][] wptr = new double[6][n];

    // orthogonality estimate of Lanczos vectors at step j
    double[] eta = new double[n];
    // orthogonality estimate of Lanczos vectors at step j-1
    double[] oldeta = new double[n];
    // the error bounds
    double[] bnd = new double[n];

    // diagonal elements of T
    double[] alf = new double[n];
    // off-diagonal elements of T
    double[] bet = new double[n + 1];

    // basis vectors for the Krylov subspace
    double[][] q = new double[n][];
    // initial Lanczos vectors
    double[][] p = new double[2][];

    // arrays used in the QL decomposition
    double[] ritz = new double[n + 1];
    // eigenvectors calculated in the QL decomposition
    DenseMatrix z = null;

    // First step of the Lanczos algorithm. It also does a step of extended
    // local re-orthogonalization.
    // get initial vector; default is random
    double rnm = startv(A, q, wptr, 0);

    // normalize starting vector
    double t = 1.0 / rnm;
    Math.scale(t, wptr[0], wptr[1]);
    Math.scale(t, wptr[3]);

    // take the first step
    A.ax(wptr[3], wptr[0]);
    alf[0] = Math.dot(wptr[0], wptr[3]);
    Math.axpy(-alf[0], wptr[1], wptr[0]);
    t = Math.dot(wptr[0], wptr[3]);
    Math.axpy(-t, wptr[1], wptr[0]);
    alf[0] += t;
    Math.copy(wptr[0], wptr[4]);
    rnm = Math.norm(wptr[0]);
    double anorm = rnm + Math.abs(alf[0]);
    double tol = reps * anorm;

    if (0 == rnm) {
        throw new IllegalStateException("Lanczos method was unable to find a starting vector within range.");
    }

    eta[0] = eps;
    oldeta[0] = eps;

    // number of ritz values stabilized
    int neig = 0;
    // number of intitial Lanczos vectors in local orthog. (has value of 0, 1 or 2)
    int ll = 0;

    // start of index through loop
    int first = 1;
    // end of index through loop
    int last = Math.min(k + Math.max(8, k), n);

    // number of Lanczos steps actually taken
    int j = 0;

    // stop flag
    boolean enough = false;

    // algorithm iterations
    int iter = 0;
    for (; !enough && iter < maxIter; iter++) {
        if (rnm <= tol) {
            rnm = 0.0;
        }

        // a single Lanczos step
        for (j = first; j < last; j++) {
            Math.swap(wptr, 1, 2);
            Math.swap(wptr, 3, 4);

            store(q, j - 1, wptr[2]);
            if (j - 1 < 2) {
                p[j - 1] = wptr[4].clone();
            }
            bet[j] = rnm;

            // restart if invariant subspace is found
            if (0 == bet[j]) {
                rnm = startv(A, q, wptr, j);
                if (rnm < 0.0) {
                    rnm = 0.0;
                    break;
                }

                if (rnm == 0) {
                    enough = true;
                }
            }

            if (enough) {
                // These lines fix a bug that occurs with low-rank matrices
                Math.swap(wptr, 1, 2);
                break;
            }

            // take a lanczos step
            t = 1.0 / rnm;
            Math.scale(t, wptr[0], wptr[1]);
            Math.scale(t, wptr[3]);
            A.ax(wptr[3], wptr[0]);
            Math.axpy(-rnm, wptr[2], wptr[0]);
            alf[j] = Math.dot(wptr[0], wptr[3]);
            Math.axpy(-alf[j], wptr[1], wptr[0]);

            // orthogonalize against initial lanczos vectors
            if (j <= 2 && (Math.abs(alf[j - 1]) > 4.0 * Math.abs(alf[j]))) {
                ll = j;
            }

            for (int i = 0; i < Math.min(ll, j - 1); i++) {
                t = Math.dot(p[i], wptr[0]);
                Math.axpy(-t, q[i], wptr[0]);
                eta[i] = eps;
                oldeta[i] = eps;
            }

            // extended local reorthogonalization
            t = Math.dot(wptr[0], wptr[4]);
            Math.axpy(-t, wptr[2], wptr[0]);
            if (bet[j] > 0.0) {
                bet[j] = bet[j] + t;
            }
            t = Math.dot(wptr[0], wptr[3]);
            Math.axpy(-t, wptr[1], wptr[0]);
            alf[j] = alf[j] + t;
            Math.copy(wptr[0], wptr[4]);
            rnm = Math.norm(wptr[0]);
            anorm = bet[j] + Math.abs(alf[j]) + rnm;
            tol = reps * anorm;

            // update the orthogonality bounds
            ortbnd(alf, bet, eta, oldeta, j, rnm, eps);

            // restore the orthogonality state when needed
            rnm = purge(ll, q, wptr[0], wptr[1], wptr[4], wptr[3], eta, oldeta, j, rnm, tol, eps, reps);
            if (rnm <= tol) {
                rnm = 0.0;
            }
        }

        if (enough) {
            j = j - 1;
        } else {
            j = last - 1;
        }

        first = j + 1;
        bet[j + 1] = rnm;

        // analyze T
        System.arraycopy(alf, 0, ritz, 0, j + 1);
        System.arraycopy(bet, 0, wptr[5], 0, j + 1);

        z = Matrix.zeros(j + 1, j + 1);
        for (int i = 0; i <= j; i++) {
            z.set(i, i, 1.0);
        }

        // compute the eigenvalues and eigenvectors of the
        // tridiagonal matrix
        JMatrix.tql2(z, ritz, wptr[5]);

        for (int i = 0; i <= j; i++) {
            bnd[i] = rnm * Math.abs(z.get(j, i));
        }

        // massage error bounds for very close ritz values
        boolean[] ref_enough = {enough};
        neig = error_bound(ref_enough, ritz, bnd, j, tol, eps34);
        enough = ref_enough[0];

        // should we stop?
        if (neig < k) {
            if (0 == neig) {
                last = first + 9;
                intro = first;
            } else {
                last = first + Math.max(3, 1 + ((j - intro) * (k - neig)) / Math.max(3,neig));
            }
            last = Math.min(last, n);
        } else {
            enough = true;
        }
        enough = enough || first >= n;
    }

    logger.info("Lanczos: " + iter + " iterations for Matrix of size " + n);

    store(q, j, wptr[1]);

    k = Math.min(k, neig);

    double[] eigenvalues = new double[k];
    DenseMatrix eigenvectors = Matrix.zeros(n, k);
    for (int i = 0, index = 0; i <= j && index < k; i++) {
        if (bnd[i] <= kappa * Math.abs(ritz[i])) {
            for (int row = 0; row < n; row++) {
                for (int l = 0; l <= j; l++) {
                    eigenvectors.add(row, index, q[l][row] * z.get(l, i));
                }
            }
            eigenvalues[index++] = ritz[i];
        }
    }

    return new EVD(eigenvectors, eigenvalues);
}
  
  public static void scale(double[][] x) {
    scale(x, 0.0, 1.0);
}

*//**
 * Scales each column of a matrix to range [lo, hi].
 * @param lo lower limit of range
 * @param hi upper limit of range
 *//*
public static void scale(double[][] x, double lo, double hi) {
    int n = x.length;
    int p = x[0].length;

    double[] min = colMin(x);
    double[] max = colMax(x);

    for (int j = 0; j < p; j++) {
        double scale = max[j] - min[j];
        if (!Math.isZero(scale)) {
            for (int i = 0; i < n; i++) {
                x[i][j] = (x[i][j] - min[j]) / scale;
            }
        } else {
            for (int i = 0; i < n; i++) {
                x[i][j] = 0.5;
            }
        }
    }
}

public static double[] colMin(double[][] data) {
  double[] x = new double[data[0].length];
  for (int i = 0; i < x.length; i++) {
      x[i] = Double.POSITIVE_INFINITY;
  }

  for (int i = 0; i < data.length; i++) {
      for (int j = 0; j < x.length; j++) {
          if (x[j] > data[i][j]) {
              x[j] = data[i][j];
          }
      }
  }

  return x;
}

*//**
* Returns the column maximum for a matrix.
*//*
public static double[] colMax(double[][] data) {
  double[] x = new double[data[0].length];
  for (int i = 0; i < x.length; i++) {
      x[i] = Double.NEGATIVE_INFINITY;
  }

  for (int i = 0; i < data.length; i++) {
      for (int j = 0; j < x.length; j++) {
          if (x[j] < data[i][j]) {
              x[j] = data[i][j];
          }
      }
  }

  return x;
}

*//** Tests if a floating number is zero. *//*
public static boolean isZero(float x) {
    return isZero(x, EPSILON);
}

*//** Tests if a floating number is zero with given epsilon. *//*
public static boolean isZero(float x, float epsilon) {
    return Math.abs(x) < epsilon;
}

*//** Tests if a floating number is zero. *//*
public static boolean isZero(double x) {
    return isZero(x, EPSILON);
}

*//** Tests if a floating number is zero with given epsilon. *//*
public static boolean isZero(double x, double epsilon) {
    return Math.abs(x) < epsilon;
}

*//**
 * Generate a starting vector in r and returns |r|. It returns zero if the
 * range is spanned, and throws exception if no starting vector within range
 * of operator can be found.
 * @param step   starting index for a Lanczos run
 *//*
private static double startv(SparseMatrix A, double[][] q, double[][] wptr, int step) {
    // get initial vector; default is random
    double rnm = A.dot(wptr[0], wptr[0]);
    double[] r = wptr[0];
    for (int id = 0; id < 3; id++) {
        if (id > 0 || step > 0 || rnm == 0) {
            for (int i = 0; i < r.length; i++) {
                r[i] = Math.random() - 0.5;
            }
        }
        A.copy(wptr[0], wptr[3]);

        // apply operator to put r in range (essential if m singular)
        A.ax(wptr[3], wptr[0]);
        Math.copy(wptr[0], wptr[3]);
        rnm = Math.dot(wptr[0], wptr[3]);
        if (rnm > 0.0) {
            break;
        }
    }

    // fatal error
    if (rnm <= 0.0) {
        logger.error("Lanczos method was unable to find a starting vector within range.");
        return -1;
    }

    if (step > 0) {
        for (int i = 0; i < step; i++) {
            double t = Math.dot(wptr[3], q[i]);
            Math.axpy(-t, q[i], wptr[0]);
        }

        // make sure q[step] is orthogonal to q[step-1]
        double t = Math.dot(wptr[4], wptr[0]);
        Math.axpy(-t, wptr[2], wptr[0]);
        Math.copy(wptr[0], wptr[3]);
        t = Math.dot(wptr[3], wptr[0]);
        if (t <= Math.EPSILON * rnm) {
            t = 0.0;
        }
        rnm = t;
    }

    return Math.sqrt(rnm);
}
public static double dot(double[] x, double[] y) {
  if (x.length != y.length) {
      throw new IllegalArgumentException("Arrays have different length.");
  }

  double p = 0.0;
  for (int i = 0; i < x.length; i++) {
      p += x[i] * y[i];
  }

  return p;
}

public static void copy(double[] x, double[] y) {
  if (x.length != y.length) {
      throw new IllegalArgumentException(String.format("Arrays have different length: x[%d], y[%d]", x.length, y.length));
  }

  System.arraycopy(x, 0, y, 0, x.length);
}
*/

  //Karla doutorado
  
  
  
  
}
