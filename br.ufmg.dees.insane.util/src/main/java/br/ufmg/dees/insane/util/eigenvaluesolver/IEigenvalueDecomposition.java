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

package br.ufmg.dees.insane.util.eigenvaluesolver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * This class was adapted from JAMA: A Java Matrix Package
 * (http://math.nist.gov/javanumerics/jama/) in 25/05/2010.
 * 
 * @author Samuel Silva Penna, Kelson Wolff.
 * @since 25/05/2010
 * 
 *        Eigenvalues and eigenvectors of a real matrix.
 *        <P>
 *        If A is symmetric, then A = V*D*V' where the eigenvalue matrix D is
 *        diagonal and the eigenvector matrix V is orthogonal. I.e. A =
 *        V.times(D.times(V.transpose())) and V.times(V.transpose()) equals the
 *        identity matrix.
 *        <P>
 *        If A is not symmetric, then the eigenvalue matrix D is block diagonal
 *        with the real eigenvalues in 1-by-1 blocks and any complex
 *        eigenvalues, lambda + i*mu, in 2-by-2 blocks, [lambda, mu; -mu,
 *        lambda]. The columns of V represent the eigenvectors in the sense that
 *        A*V = V*D, i.e. A.times(V) equals V.times(D). The matrix V may be
 *        badly conditioned, or even singular, so the validity of the equation A
 *        = V*D*inverse(V) depends upon V.cond().
 */
public class IEigenvalueDecomposition implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /*
   * ------------------------ Class variables ------------------------
   */

  /**
   * Row and column dimension (square matrix).
   * 
   * @serial matrix dimension.
   */
  private int n;

  /**
   * Symmetry flag.
   * 
   * @serial internal symmetry flag.
   */
  private boolean issymmetric;

  /**
<<<<<<< HEAD
   * Arrays for internal storage of eigenvalues.
   * 
   * @serial internal storage of eigenvalues.
   */
  private double[] d, e;
=======
   * Array for internal storage of eigenvalues.
   * 
   * @serial internal storage of eigenvalues.
   */
  private double[] d;
  
  /**
   * Array for internal storage of eigenvalues.
   * 
   * @serial internal storage of eigenvalues.
   */
  private double[] e;
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * Array for internal storage of eigenvectors.
   * 
   * @serial internal storage of eigenvectors.
   */
  private double[][] v;
=======
>>>>>>> refs/heads/style

  /**
<<<<<<< HEAD
   * Array for internal storage of nonsymmetric Hessenberg form.
   * 
   * @serial internal storage of nonsymmetric Hessenberg form.
   */
  private double[][] hss;
=======
   * Array for internal storage of eigenvectors.
   * 
   * @serial internal storage of eigenvectors.
   */
  private double[][] v;
>>>>>>> refs/heads/style

  /**
<<<<<<< HEAD
   * Working storage for nonsymmetric algorithm.
   * 
   * @serial working storage for nonsymmetric algorithm.
   */
  private double[] ort;
=======
   * Array for internal storage of nonsymmetric Hessenberg form.
   * 
   * @serial internal storage of nonsymmetric Hessenberg form.
   */
  private double[][] hss;
>>>>>>> refs/heads/style

<<<<<<< HEAD
  // Complex scalar division.
=======
  /**
   * Working storage for nonsymmetric algorithm.
   * 
   * @serial working storage for nonsymmetric algorithm.
   */
  private double[] ort;
>>>>>>> refs/heads/style

<<<<<<< HEAD
  private transient double cdivr, cdivi;
=======
  // Complex scalar division.
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /*
   * ------------------------ Private Methods ------------------------
   */
=======
  private transient double cdivr;
  private transient double cdivi;
>>>>>>> refs/heads/style

<<<<<<< HEAD
  // Symmetric Householder reduction to tridiagonal form.
=======
  /*
   * ------------------------ Private Methods ------------------------
   */
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * Tred2.
   */
  private void tred2() {
=======
  // Symmetric Householder reduction to tridiagonal form.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // This is derived from the Algol procedures tred2 by
    // Bowdler, Martin, Reinsch, and Wilkinson, Handbook for
    // Auto. Comp., Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutine in EISPACK.
=======
  /**
   * Tred2.
   */
  private void tred2() {
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int j = 0; j < n; j++) {
      d[j] = v[n - 1][j];
    }
=======
    // This is derived from the Algol procedures tred2 by
    // Bowdler, Martin, Reinsch, and Wilkinson, Handbook for
    // Auto. Comp., Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutine in EISPACK.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // Householder reduction to tridiagonal form.
=======
    for (int j = 0; j < n; j++) {
      d[j] = v[n - 1][j];
    }
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int i = n - 1; i > 0; i--) {
=======
    // Householder reduction to tridiagonal form.
>>>>>>> refs/heads/style

<<<<<<< HEAD
      // Scale to avoid under/overflow.
=======
    for (int i = n - 1; i > 0; i--) {
>>>>>>> refs/heads/style

<<<<<<< HEAD
      double scale = 0.0;
      double h = 0.0;
      for (int k = 0; k < i; k++) {
        scale = scale + Math.abs(d[k]);
      }
      if (scale == 0.0) {
        e[i] = d[i - 1];
        for (int j = 0; j < i; j++) {
          d[j] = v[i - 1][j];
          v[i][j] = 0.0;
          v[j][i] = 0.0;
        }
      } else {
=======
      // Scale to avoid under/overflow.
>>>>>>> refs/heads/style

<<<<<<< HEAD
        // Generate Householder vector.
=======
      double scale = 0.0;
      double h = 0.0;
      for (int k = 0; k < i; k++) {
        scale = scale + Math.abs(d[k]);
      }
      if (scale == 0.0) {
        e[i] = d[i - 1];
        for (int j = 0; j < i; j++) {
          d[j] = v[i - 1][j];
          v[i][j] = 0.0;
          v[j][i] = 0.0;
        }
      } else {
>>>>>>> refs/heads/style

<<<<<<< HEAD
        for (int k = 0; k < i; k++) {
          d[k] /= scale;
          h += d[k] * d[k];
        }
        double f = d[i - 1];
        double g = Math.sqrt(h);
        if (f > 0) {
          g = -g;
        }
        e[i] = scale * g;
        h = h - f * g;
        d[i - 1] = f - g;
        for (int j = 0; j < i; j++) {
          e[j] = 0.0;
        }
=======
        // Generate Householder vector.
>>>>>>> refs/heads/style

<<<<<<< HEAD
        // Apply similarity transformation to remaining columns.
=======
        for (int k = 0; k < i; k++) {
          d[k] /= scale;
          h += d[k] * d[k];
        }
        double f = d[i - 1];
        double g = Math.sqrt(h);
        if (f > 0) {
          g = -g;
        }
        e[i] = scale * g;
        h = h - f * g;
        d[i - 1] = f - g;
        for (int j = 0; j < i; j++) {
          e[j] = 0.0;
        }
>>>>>>> refs/heads/style

<<<<<<< HEAD
        for (int j = 0; j < i; j++) {
          f = d[j];
          v[j][i] = f;
          g = e[j] + v[j][j] * f;
          for (int k = j + 1; k <= i - 1; k++) {
            g += v[k][j] * d[k];
            e[k] += v[k][j] * f;
          }
          e[j] = g;
        }
        f = 0.0;
        for (int j = 0; j < i; j++) {
          e[j] /= h;
          f += e[j] * d[j];
        }
        double hh = f / (h + h);
        for (int j = 0; j < i; j++) {
          e[j] -= hh * d[j];
        }
        for (int j = 0; j < i; j++) {
          f = d[j];
          g = e[j];
          for (int k = j; k <= i - 1; k++) {
            v[k][j] -= (f * e[k] + g * d[k]);
          }
          d[j] = v[i - 1][j];
          v[i][j] = 0.0;
        }
      }
      d[i] = h;
    }
=======
        // Apply similarity transformation to remaining columns.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // Accumulate transformations.
=======
        for (int j = 0; j < i; j++) {
          f = d[j];
          v[j][i] = f;
          g = e[j] + v[j][j] * f;
          for (int k = j + 1; k <= i - 1; k++) {
            g += v[k][j] * d[k];
            e[k] += v[k][j] * f;
          }
          e[j] = g;
        }
        f = 0.0;
        for (int j = 0; j < i; j++) {
          e[j] /= h;
          f += e[j] * d[j];
        }
        double hh = f / (h + h);
        for (int j = 0; j < i; j++) {
          e[j] -= hh * d[j];
        }
        for (int j = 0; j < i; j++) {
          f = d[j];
          g = e[j];
          for (int k = j; k <= i - 1; k++) {
            v[k][j] -= (f * e[k] + g * d[k]);
          }
          d[j] = v[i - 1][j];
          v[i][j] = 0.0;
        }
      }
      d[i] = h;
    }
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int i = 0; i < n - 1; i++) {
      v[n - 1][i] = v[i][i];
      v[i][i] = 1.0;
      double h = d[i + 1];
      if (h != 0.0) {
        for (int k = 0; k <= i; k++) {
          d[k] = v[k][i + 1] / h;
        }
        for (int j = 0; j <= i; j++) {
          double g = 0.0;
          for (int k = 0; k <= i; k++) {
            g += v[k][i + 1] * v[k][j];
          }
          for (int k = 0; k <= i; k++) {
            v[k][j] -= g * d[k];
          }
        }
      }
      for (int k = 0; k <= i; k++) {
        v[k][i + 1] = 0.0;
      }
    }
    for (int j = 0; j < n; j++) {
      d[j] = v[n - 1][j];
      v[n - 1][j] = 0.0;
    }
    v[n - 1][n - 1] = 1.0;
    e[0] = 0.0;
  }
=======
    // Accumulate transformations.
>>>>>>> refs/heads/style

<<<<<<< HEAD
  // Symmetric tridiagonal QL algorithm.
=======
    for (int i = 0; i < n - 1; i++) {
      v[n - 1][i] = v[i][i];
      v[i][i] = 1.0;
      double h = d[i + 1];
      if (h != 0.0) {
        for (int k = 0; k <= i; k++) {
          d[k] = v[k][i + 1] / h;
        }
        for (int j = 0; j <= i; j++) {
          double g = 0.0;
          for (int k = 0; k <= i; k++) {
            g += v[k][i + 1] * v[k][j];
          }
          for (int k = 0; k <= i; k++) {
            v[k][j] -= g * d[k];
          }
        }
      }
      for (int k = 0; k <= i; k++) {
        v[k][i + 1] = 0.0;
      }
    }
    for (int j = 0; j < n; j++) {
      d[j] = v[n - 1][j];
      v[n - 1][j] = 0.0;
    }
    v[n - 1][n - 1] = 1.0;
    e[0] = 0.0;
  }
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * Tq12.
   */
  private void tql2() {
=======
  // Symmetric tridiagonal QL algorithm.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // This is derived from the Algol procedures tql2, by
    // Bowdler, Martin, Reinsch, and Wilkinson, Handbook for
    // Auto. Comp., Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutine in EISPACK.
=======
  /**
   * Tq12.
   */
  private void tql2() {
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int i = 1; i < n; i++) {
      e[i - 1] = e[i];
    }
    e[n - 1] = 0.0;
=======
    // This is derived from the Algol procedures tql2, by
    // Bowdler, Martin, Reinsch, and Wilkinson, Handbook for
    // Auto. Comp., Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutine in EISPACK.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    double f = 0.0;
    double tst1 = 0.0;
    double eps = Math.pow(2.0, -52.0);
    for (int l = 0; l < n; l++) {
=======
    for (int i = 1; i < n; i++) {
      e[i - 1] = e[i];
    }
    e[n - 1] = 0.0;
>>>>>>> refs/heads/style

<<<<<<< HEAD
      // Find small subdiagonal element
=======
    double f = 0.0;
    double tst1 = 0.0;
    double eps = Math.pow(2.0, -52.0);
    for (int l = 0; l < n; l++) {
>>>>>>> refs/heads/style

<<<<<<< HEAD
      tst1 = Math.max(tst1, Math.abs(d[l]) + Math.abs(e[l]));
      int m = l;
      while (m < n) {
        if (Math.abs(e[m]) <= eps * tst1) {
          break;
        }
        m++;
      }
=======
      // Find small subdiagonal element
>>>>>>> refs/heads/style

<<<<<<< HEAD
      // If m == l, d[l] is an eigenvalue,
      // otherwise, iterate.
=======
      tst1 = Math.max(tst1, Math.abs(d[l]) + Math.abs(e[l]));
      int m = l;
      while (m < n) {
        if (Math.abs(e[m]) <= eps * tst1) {
          break;
        }
        m++;
      }
>>>>>>> refs/heads/style

<<<<<<< HEAD
      if (m > l) {
        int iter = 0;
        do {
          iter = iter + 1; // (Could check iteration count here.)
=======
      // If m == l, d[l] is an eigenvalue,
      // otherwise, iterate.
>>>>>>> refs/heads/style

<<<<<<< HEAD
          // Compute implicit shift
=======
      if (m > l) {
        int iter = 0;
        do {
          iter = iter + 1; // (Could check iteration count here.)
>>>>>>> refs/heads/style

<<<<<<< HEAD
          double g = d[l];
          double p = (d[l + 1] - g) / (2.0 * e[l]);
          double r = this.hypot(p, 1.0);
          if (p < 0) {
            r = -r;
          }
          d[l] = e[l] / (p + r);
          d[l + 1] = e[l] * (p + r);
          double dl1 = d[l + 1];
          double h = g - d[l];
          for (int i = l + 2; i < n; i++) {
            d[i] -= h;
          }
          f = f + h;
=======
          // Compute implicit shift
>>>>>>> refs/heads/style

<<<<<<< HEAD
          // Implicit QL transformation.
=======
          double g = d[l];
          double p = (d[l + 1] - g) / (2.0 * e[l]);
          double r = this.hypot(p, 1.0);
          if (p < 0) {
            r = -r;
          }
          d[l] = e[l] / (p + r);
          d[l + 1] = e[l] * (p + r);
          double dl1 = d[l + 1];
          double h = g - d[l];
          for (int i = l + 2; i < n; i++) {
            d[i] -= h;
          }
          f = f + h;
>>>>>>> refs/heads/style

<<<<<<< HEAD
          p = d[m];
          double c = 1.0;
          double c2 = c;
          double c3 = c;
          double el1 = e[l + 1];
          double s = 0.0;
          double s2 = 0.0;
          for (int i = m - 1; i >= l; i--) {
            c3 = c2;
            c2 = c;
            s2 = s;
            g = c * e[i];
            h = c * p;
            r = this.hypot(p, e[i]);
            e[i + 1] = s * r;
            s = e[i] / r;
            c = p / r;
            p = c * d[i] - s * g;
            d[i + 1] = h + s * (c * g + s * d[i]);
=======
          // Implicit QL transformation.
>>>>>>> refs/heads/style

<<<<<<< HEAD
            // Accumulate transformation.
=======
          p = d[m];
          double c = 1.0;
          double c2 = c;
          double c3 = c;
          double el1 = e[l + 1];
          double s = 0.0;
          double s2 = 0.0;
          for (int i = m - 1; i >= l; i--) {
            c3 = c2;
            c2 = c;
            s2 = s;
            g = c * e[i];
            h = c * p;
            r = this.hypot(p, e[i]);
            e[i + 1] = s * r;
            s = e[i] / r;
            c = p / r;
            p = c * d[i] - s * g;
            d[i + 1] = h + s * (c * g + s * d[i]);
>>>>>>> refs/heads/style

<<<<<<< HEAD
            for (int k = 0; k < n; k++) {
              h = v[k][i + 1];
              v[k][i + 1] = s * v[k][i] + c * h;
              v[k][i] = c * v[k][i] - s * h;
            }
          }
          p = -s * s2 * c3 * el1 * e[l] / dl1;
          e[l] = s * p;
          d[l] = c * p;
=======
            // Accumulate transformation.
>>>>>>> refs/heads/style

<<<<<<< HEAD
          // Check for convergence.
=======
            for (int k = 0; k < n; k++) {
              h = v[k][i + 1];
              v[k][i + 1] = s * v[k][i] + c * h;
              v[k][i] = c * v[k][i] - s * h;
            }
          }
          p = -s * s2 * c3 * el1 * e[l] / dl1;
          e[l] = s * p;
          d[l] = c * p;
>>>>>>> refs/heads/style

<<<<<<< HEAD
        } while (Math.abs(e[l]) > eps * tst1);
      }
      d[l] = d[l] + f;
      e[l] = 0.0;
    }
=======
          // Check for convergence.
>>>>>>> refs/heads/style

<<<<<<< HEAD
  }
=======
        } while (Math.abs(e[l]) > eps * tst1);
      }
      d[l] = d[l] + f;
      e[l] = 0.0;
    }
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * Sort eigenvalues and corresponding vectors.
   */
  public void sort() {
    for (int i = 0; i < n - 1; i++) {
      int k = i;
      double p = d[i];
      for (int j = i + 1; j < n; j++) {
        if (d[j] < p) {
          k = j;
          p = d[j];
        }
      }
      if (k != i) {
        d[k] = d[i];
        d[i] = p;
        for (int j = 0; j < n; j++) {
          p = v[j][i];
          v[j][i] = v[j][k];
          v[j][k] = p;
        }
      }
    }
=======
>>>>>>> refs/heads/style
  }

<<<<<<< HEAD
  // Nonsymmetric reduction to Hessenberg form.
=======
  /**
   * Sort eigenvalues and corresponding vectors.
   */
  public void sort() {
    for (int i = 0; i < n - 1; i++) {
      int k = i;
      double p = d[i];
      for (int j = i + 1; j < n; j++) {
        if (d[j] < p) {
          k = j;
          p = d[j];
        }
      }
      if (k != i) {
        d[k] = d[i];
        d[i] = p;
        for (int j = 0; j < n; j++) {
          p = v[j][i];
          v[j][i] = v[j][k];
          v[j][k] = p;
        }
      }
    }
  }
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * Orthes.
   */
  private void orthes() {
=======
  // Nonsymmetric reduction to Hessenberg form.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // This is derived from the Algol procedures orthes and ortran,
    // by Martin and Wilkinson, Handbook for Auto. Comp.,
    // Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutines in EISPACK.
=======
  /**
   * Orthes.
   */
  private void orthes() {
>>>>>>> refs/heads/style

<<<<<<< HEAD
    int low = 0;
    int high = n - 1;
=======
    // This is derived from the Algol procedures orthes and ortran,
    // by Martin and Wilkinson, Handbook for Auto. Comp.,
    // Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutines in EISPACK.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int m = low + 1; m <= high - 1; m++) {
=======
    int low = 0;
    int high = n - 1;
>>>>>>> refs/heads/style

<<<<<<< HEAD
      // Scale column.
=======
    for (int m = low + 1; m <= high - 1; m++) {
>>>>>>> refs/heads/style

<<<<<<< HEAD
      double scale = 0.0;
      for (int i = m; i <= high; i++) {
        scale = scale + Math.abs(hss[i][m - 1]);
      }
      if (scale != 0.0) {
=======
      // Scale column.
>>>>>>> refs/heads/style

<<<<<<< HEAD
        // Compute Householder transformation.
=======
      double scale = 0.0;
      for (int i = m; i <= high; i++) {
        scale = scale + Math.abs(hss[i][m - 1]);
      }
      if (scale != 0.0) {
>>>>>>> refs/heads/style

<<<<<<< HEAD
        double h = 0.0;
        for (int i = high; i >= m; i--) {
          ort[i] = hss[i][m - 1] / scale;
          h += ort[i] * ort[i];
        }
        double g = Math.sqrt(h);
        if (ort[m] > 0) {
          g = -g;
        }
        h = h - ort[m] * g;
        ort[m] = ort[m] - g;
=======
        // Compute Householder transformation.
>>>>>>> refs/heads/style

<<<<<<< HEAD
        // Apply Householder similarity transformation
        // H = (I-u*u'/h)*H*(I-u*u')/h)
=======
        double h = 0.0;
        for (int i = high; i >= m; i--) {
          ort[i] = hss[i][m - 1] / scale;
          h += ort[i] * ort[i];
        }
        double g = Math.sqrt(h);
        if (ort[m] > 0) {
          g = -g;
        }
        h = h - ort[m] * g;
        ort[m] = ort[m] - g;
>>>>>>> refs/heads/style

<<<<<<< HEAD
        for (int j = m; j < n; j++) {
          double f = 0.0;
          for (int i = high; i >= m; i--) {
            f += ort[i] * hss[i][j];
          }
          f = f / h;
          for (int i = m; i <= high; i++) {
            hss[i][j] -= f * ort[i];
          }
        }
=======
        // Apply Householder similarity transformation
        // H = (I-u*u'/h)*H*(I-u*u')/h)
>>>>>>> refs/heads/style

<<<<<<< HEAD
        for (int i = 0; i <= high; i++) {
          double f = 0.0;
          for (int j = high; j >= m; j--) {
            f += ort[j] * hss[i][j];
          }
          f = f / h;
          for (int j = m; j <= high; j++) {
            hss[i][j] -= f * ort[j];
          }
        }
        ort[m] = scale * ort[m];
        hss[m][m - 1] = scale * g;
      }
    }
=======
        for (int j = m; j < n; j++) {
          double f = 0.0;
          for (int i = high; i >= m; i--) {
            f += ort[i] * hss[i][j];
          }
          f = f / h;
          for (int i = m; i <= high; i++) {
            hss[i][j] -= f * ort[i];
          }
        }
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // Accumulate transformations (Algol's ortran).
=======
        for (int i = 0; i <= high; i++) {
          double f = 0.0;
          for (int j = high; j >= m; j--) {
            f += ort[j] * hss[i][j];
          }
          f = f / h;
          for (int j = m; j <= high; j++) {
            hss[i][j] -= f * ort[j];
          }
        }
        ort[m] = scale * ort[m];
        hss[m][m - 1] = scale * g;
      }
    }
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        if (i == j) {
          v[i][j] = 1.0;
        } else {
          v[i][j] = 0.0;
        }
        // v[i][j] = (i == j ? 1.0 : 0.0);
      }
    }
=======
    // Accumulate transformations (Algol's ortran).
>>>>>>> refs/heads/style

<<<<<<< HEAD
    for (int m = high - 1; m >= low + 1; m--) {
      if (hss[m][m - 1] != 0.0) {
        for (int i = m + 1; i <= high; i++) {
          ort[i] = hss[i][m - 1];
        }
        for (int j = m; j <= high; j++) {
          double g = 0.0;
          for (int i = m; i <= high; i++) {
            g += ort[i] * v[i][j];
          }
          // Double division avoids possible underflow
          g = (g / ort[m]) / hss[m][m - 1];
          for (int i = m; i <= high; i++) {
            v[i][j] += g * ort[i];
          }
        }
      }
    }
  }
=======
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        if (i == j) {
          v[i][j] = 1.0;
        } else {
          v[i][j] = 0.0;
        }
        // v[i][j] = (i == j ? 1.0 : 0.0);
      }
    }
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * @param xr
   *          xr.
   * @param xi
   *          xi.
   * @param yr
   *          yr.
   * @param yi
   *          yi.
   */
  private void cdiv(double xr, double xi, double yr, double yi) {
    double r, d;
    if (Math.abs(yr) > Math.abs(yi)) {
      r = yi / yr;
      d = yr + r * yi;
      cdivr = (xr + r * xi) / d;
      cdivi = (xi - r * xr) / d;
    } else {
      r = yr / yi;
      d = yi + r * yr;
      cdivr = (r * xr + xi) / d;
      cdivi = (r * xi - xr) / d;
=======
    for (int m = high - 1; m >= low + 1; m--) {
      if (hss[m][m - 1] != 0.0) {
        for (int i = m + 1; i <= high; i++) {
          ort[i] = hss[i][m - 1];
        }
        for (int j = m; j <= high; j++) {
          double g = 0.0;
          for (int i = m; i <= high; i++) {
            g += ort[i] * v[i][j];
          }
          // Double division avoids possible underflow
          g = (g / ort[m]) / hss[m][m - 1];
          for (int i = m; i <= high; i++) {
            v[i][j] += g * ort[i];
          }
        }
      }
>>>>>>> refs/heads/style
    }
  }

<<<<<<< HEAD
  // Nonsymmetric reduction from Hessenberg to real Schur form.
=======
  /**
   * @param xr
   *          xr.
   * @param xi
   *          xi.
   * @param yr
   *          yr.
   * @param yi
   *          yi.
   */
  private void cdiv(double xr, double xi, double yr, double yi) {
    double r, d;
    if (Math.abs(yr) > Math.abs(yi)) {
      r = yi / yr;
      d = yr + r * yi;
      cdivr = (xr + r * xi) / d;
      cdivi = (xi - r * xr) / d;
    } else {
      r = yr / yi;
      d = yi + r * yr;
      cdivr = (r * xr + xi) / d;
      cdivi = (r * xi - xr) / d;
    }
  }
>>>>>>> refs/heads/style

<<<<<<< HEAD
  /**
   * HQR2.
   */
  private void hqr2() {
=======
  // Nonsymmetric reduction from Hessenberg to real Schur form.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // This is derived from the Algol procedure hqr2,
    // by Martin and Wilkinson, Handbook for Auto. Comp.,
    // Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutine in EISPACK.
=======
  /**
   * HQR2.
   */
  private void hqr2() {
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // Initialize
=======
    // This is derived from the Algol procedure hqr2,
    // by Martin and Wilkinson, Handbook for Auto. Comp.,
    // Vol.ii-Linear Algebra, and the corresponding
    // Fortran subroutine in EISPACK.
>>>>>>> refs/heads/style

<<<<<<< HEAD
    int nn = this.n;
    int n = nn - 1;
    int low = 0;
    int high = nn - 1;
    double eps = Math.pow(2.0, -52.0);
    double exshift = 0.0;
    double p = 0, q = 0, r = 0, s = 0, z = 0, t, w, x, y;
=======
    // Initialize
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // Store roots isolated by balanc and compute matrix norm
=======
    int nn = this.n;
    int n = nn - 1;
    int low = 0;
    int high = nn - 1;
    double eps = Math.pow(2.0, -52.0);
    double exshift = 0.0;
    double p = 0, q = 0, r = 0, s = 0, z = 0, t, w, x, y;
>>>>>>> refs/heads/style

<<<<<<< HEAD
    double norm = 0.0;
    for (int i = 0; i < nn; i++) {
      if (i < low | i > high) {
        d[i] = hss[i][i];
        e[i] = 0.0;
      }
      for (int j = Math.max(i - 1, 0); j < nn; j++) {
        norm = norm + Math.abs(hss[i][j]);
      }
    }
=======
    // Store roots isolated by balanc and compute matrix norm
>>>>>>> refs/heads/style

<<<<<<< HEAD
    // Outer loop over eigenvalue index
=======
    double norm = 0.0;
    for (int i = 0; i < nn; i++) {
      if (i < low | i > high) {
        d[i] = hss[i][i];
        e[i] = 0.0;
      }
      for (int j = Math.max(i - 1, 0); j < nn; j++) {
        norm = norm + Math.abs(hss[i][j]);
      }
    }
>>>>>>> refs/heads/style

<<<<<<< HEAD
    int iter = 0;
    while (n >= low) {
=======
    // Outer loop over eigenvalue index
>>>>>>> refs/heads/style

<<<<<<< HEAD
      // Look for single small sub-diagonal element
=======
    int iter = 0;
    while (n >= low) {
>>>>>>> refs/heads/style

<<<<<<< HEAD
      int l = n;
      while (l > low) {
        s = Math.abs(hss[l - 1][l - 1]) + Math.abs(hss[l][l]);
        if (s == 0.0) {
          s = norm;
        }
        if (Math.abs(hss[l][l - 1]) < eps * s) {
          break;
        }
        l--;
      }
=======
      // Look for single small sub-diagonal element
>>>>>>> refs/heads/style

<<<<<<< HEAD
      // Check for convergence
      // One root found
=======
      int l = n;
      while (l > low) {
        s = Math.abs(hss[l - 1][l - 1]) + Math.abs(hss[l][l]);
        if (s == 0.0) {
          s = norm;
        }
        if (Math.abs(hss[l][l - 1]) < eps * s) {
          break;
        }
        l--;
      }
>>>>>>> refs/heads/style

<<<<<<< HEAD
      if (l == n) {
        hss[n][n] = hss[n][n] + exshift;
        d[n] = hss[n][n];
        e[n] = 0.0;
        n--;
        iter = 0;
=======
      // Check for convergence
      // One root found
>>>>>>> refs/heads/style

<<<<<<< HEAD
        // Two roots found
=======
      if (l == n) {
        hss[n][n] = hss[n][n] + exshift;
        d[n] = hss[n][n];
        e[n] = 0.0;
        n--;
        iter = 0;
>>>>>>> refs/heads/style

<<<<<<< HEAD
      } else if (l == n - 1) {
        w = hss[n][n - 1] * hss[n - 1][n];
        p = (hss[n - 1][n - 1] - hss[n][n]) / 2.0;
        q = p * p + w;
        z = Math.sqrt(Math.abs(q));
        hss[n][n] = hss[n][n] + exshift;
        hss[n - 1][n - 1] = hss[n - 1][n - 1] + exshift;
        x = hss[n][n];
=======
        // Two roots found
>>>>>>> refs/heads/style

<<<<<<< HEAD
        // Real pair
=======
      } else if (l == n - 1) {
        w = hss[n][n - 1] * hss[n - 1][n];
        p = (hss[n - 1][n - 1] - hss[n][n]) / 2.0;
        q = p * p + w;
        z = Math.sqrt(Math.abs(q));
        hss[n][n] = hss[n][n] + exshift;
        hss[n - 1][n - 1] = hss[n - 1][n - 1] + exshift;
        x = hss[n][n];
>>>>>>> refs/heads/style

<<<<<<< HEAD
=======
        // Real pair

>>>>>>> refs/heads/style
        if (q >= 0) {
          if (p >= 0) {
            z = p + z;
          } else {
            z = p - z;
          }
          d[n - 1] = x + z;
          d[n] = d[n - 1];
          if (z != 0.0) {
            d[n] = x - w / z;
          }
          e[n - 1] = 0.0;
          e[n] = 0.0;
          x = hss[n][n - 1];
          s = Math.abs(x) + Math.abs(z);
          p = x / s;
          q = z / s;
          r = Math.sqrt(p * p + q * q);
          p = p / r;
          q = q / r;

          // Row modification

          for (int j = n - 1; j < nn; j++) {
            z = hss[n - 1][j];
            hss[n - 1][j] = q * z + p * hss[n][j];
            hss[n][j] = q * hss[n][j] - p * z;
          }

          // Column modification

          for (int i = 0; i <= n; i++) {
            z = hss[i][n - 1];
            hss[i][n - 1] = q * z + p * hss[i][n];
            hss[i][n] = q * hss[i][n] - p * z;
          }

          // Accumulate transformations

          for (int i = low; i <= high; i++) {
            z = v[i][n - 1];
            v[i][n - 1] = q * z + p * v[i][n];
            v[i][n] = q * v[i][n] - p * z;
          }

          // Complex pair

        } else {
          d[n - 1] = x + p;
          d[n] = x + p;
          e[n - 1] = z;
          e[n] = -z;
        }
        n = n - 2;
        iter = 0;

        // No convergence yet

      } else {

        // Form shift

        x = hss[n][n];
        y = 0.0;
        w = 0.0;
        if (l < n) {
          y = hss[n - 1][n - 1];
          w = hss[n][n - 1] * hss[n - 1][n];
        }

        // Wilkinson's original ad hoc shift

        if (iter == 10) {
          exshift += x;
          for (int i = low; i <= n; i++) {
            hss[i][i] -= x;
          }
          s = Math.abs(hss[n][n - 1]) + Math.abs(hss[n - 1][n - 2]);
          x = 0.75 * s;
          y = x;
          w = -0.4375 * s * s;
        }

        // MATLAB's new ad hoc shift

        if (iter == 30) {
          s = (y - x) / 2.0;
          s = s * s + w;
          if (s > 0) {
            s = Math.sqrt(s);
            if (y < x) {
              s = -s;
            }
            s = x - w / ((y - x) / 2.0 + s);
            for (int i = low; i <= n; i++) {
              hss[i][i] -= s;
            }
            exshift += s;
            x = 0.964;
            y = x;
            w = x;
          }
        }

        iter = iter + 1; // (Could check iteration count here.)

        // Look for two consecutive small sub-diagonal elements

        int m = n - 2;
        while (m >= l) {
          z = hss[m][m];
          r = x - z;
          s = y - z;
          p = (r * s - w) / hss[m + 1][m] + hss[m][m + 1];
          q = hss[m + 1][m + 1] - z - r - s;
          r = hss[m + 2][m + 1];
          s = Math.abs(p) + Math.abs(q) + Math.abs(r);
          p = p / s;
          q = q / s;
          r = r / s;
          if (m == l) {
            break;
          }
          if (Math.abs(hss[m][m - 1]) * (Math.abs(q) + Math.abs(r)) < eps
              * (Math.abs(p) * (Math.abs(hss[m - 1][m - 1]) + Math.abs(z) + Math.abs(hss[m + 1][m + 1])))) {
            break;
          }
          m--;
        }

        for (int i = m + 2; i <= n; i++) {
          hss[i][i - 2] = 0.0;
          if (i > m + 2) {
            hss[i][i - 3] = 0.0;
          }
        }

        // Double QR step involving rows l:n and columns m:n

        for (int k = m; k <= n - 1; k++) {
          boolean notlast = (k != n - 1);
          if (k != m) {
            p = hss[k][k - 1];
            q = hss[k + 1][k - 1];
            if (notlast) {
              r = hss[k + 2][k - 1];
            } else {
              r = 0.0;
            }
            // r = (notlast ? hss[k + 2][k - 1] : 0.0);
            x = Math.abs(p) + Math.abs(q) + Math.abs(r);
            if (x != 0.0) {
              p = p / x;
              q = q / x;
              r = r / x;
            }
          }
          if (x == 0.0) {
            break;
          }
          s = Math.sqrt(p * p + q * q + r * r);
          if (p < 0) {
            s = -s;
          }
          if (s != 0) {
            if (k != m) {
              hss[k][k - 1] = -s * x;
            } else if (l != m) {
              hss[k][k - 1] = -hss[k][k - 1];
            }
            p = p + s;
            x = p / s;
            y = q / s;
            z = r / s;
            q = q / p;
            r = r / p;

            // Row modification

            for (int j = k; j < nn; j++) {
              p = hss[k][j] + q * hss[k + 1][j];
              if (notlast) {
                p = p + r * hss[k + 2][j];
                hss[k + 2][j] = hss[k + 2][j] - p * z;
              }
              hss[k][j] = hss[k][j] - p * x;
              hss[k + 1][j] = hss[k + 1][j] - p * y;
            }

            // Column modification

            for (int i = 0; i <= Math.min(n, k + 3); i++) {
              p = x * hss[i][k] + y * hss[i][k + 1];
              if (notlast) {
                p = p + z * hss[i][k + 2];
                hss[i][k + 2] = hss[i][k + 2] - p * r;
              }
              hss[i][k] = hss[i][k] - p;
              hss[i][k + 1] = hss[i][k + 1] - p * q;
            }

            // Accumulate transformations

            for (int i = low; i <= high; i++) {
              p = x * v[i][k] + y * v[i][k + 1];
              if (notlast) {
                p = p + z * v[i][k + 2];
                v[i][k + 2] = v[i][k + 2] - p * r;
              }
              v[i][k] = v[i][k] - p;
              v[i][k + 1] = v[i][k + 1] - p * q;
            }
          } // (s != 0)
        } // k loop
      } // check convergence
    } // while (n >= low)

    // Backsubstitute to find vectors of upper triangular form

    if (norm == 0.0) {
      return;
    }

    for (n = nn - 1; n >= 0; n--) {
      p = d[n];
      q = e[n];

      // Real vector

      if (q == 0) {
        int l = n;
        hss[n][n] = 1.0;
        for (int i = n - 1; i >= 0; i--) {
          w = hss[i][i] - p;
          r = 0.0;
          for (int j = l; j <= n; j++) {
            r = r + hss[i][j] * hss[j][n];
          }
          if (e[i] < 0.0) {
            z = w;
            s = r;
          } else {
            l = i;
            if (e[i] == 0.0) {
              if (w != 0.0) {
                hss[i][n] = -r / w;
              } else {
                hss[i][n] = -r / (eps * norm);
              }

              // Solve real equations

            } else {
              x = hss[i][i + 1];
              y = hss[i + 1][i];
              q = (d[i] - p) * (d[i] - p) + e[i] * e[i];
              t = (x * s - z * r) / q;
              hss[i][n] = t;
              if (Math.abs(x) > Math.abs(z)) {
                hss[i + 1][n] = (-r - w * t) / x;
              } else {
                hss[i + 1][n] = (-s - y * t) / z;
              }
            }

            // Overflow control

            t = Math.abs(hss[i][n]);
            if ((eps * t) * t > 1) {
              for (int j = i; j <= n; j++) {
                hss[j][n] = hss[j][n] / t;
              }
            }
          }
        }

        // Complex vector

      } else if (q < 0) {
        int l = n - 1;

        // Last vector component imaginary so matrix is triangular

        if (Math.abs(hss[n][n - 1]) > Math.abs(hss[n - 1][n])) {
          hss[n - 1][n - 1] = q / hss[n][n - 1];
          hss[n - 1][n] = -(hss[n][n] - p) / hss[n][n - 1];
        } else {
          cdiv(0.0, -hss[n - 1][n], hss[n - 1][n - 1] - p, q);
          hss[n - 1][n - 1] = cdivr;
          hss[n - 1][n] = cdivi;
        }
        hss[n][n - 1] = 0.0;
        hss[n][n] = 1.0;
        for (int i = n - 2; i >= 0; i--) {
          double ra, sa, vr, vi;
          ra = 0.0;
          sa = 0.0;
          for (int j = l; j <= n; j++) {
            ra = ra + hss[i][j] * hss[j][n - 1];
            sa = sa + hss[i][j] * hss[j][n];
          }
          w = hss[i][i] - p;

          if (e[i] < 0.0) {
            z = w;
            r = ra;
            s = sa;
          } else {
            l = i;
            if (e[i] == 0) {
              cdiv(-ra, -sa, w, q);
              hss[i][n - 1] = cdivr;
              hss[i][n] = cdivi;
            } else {

              // Solve complex equations

              x = hss[i][i + 1];
              y = hss[i + 1][i];
              vr = (d[i] - p) * (d[i] - p) + e[i] * e[i] - q * q;
              vi = (d[i] - p) * 2.0 * q;
              if (vr == 0.0 & vi == 0.0) {
                vr = eps * norm * (Math.abs(w) + Math.abs(q) + Math.abs(x) + Math.abs(y) + Math.abs(z));
              }
              cdiv(x * r - z * ra + q * sa, x * s - z * sa - q * ra, vr, vi);
              hss[i][n - 1] = cdivr;
              hss[i][n] = cdivi;
              if (Math.abs(x) > (Math.abs(z) + Math.abs(q))) {
                hss[i + 1][n - 1] = (-ra - w * hss[i][n - 1] + q * hss[i][n]) / x;
                hss[i + 1][n] = (-sa - w * hss[i][n] - q * hss[i][n - 1]) / x;
              } else {
                cdiv(-r - y * hss[i][n - 1], -s - y * hss[i][n], z, q);
                hss[i + 1][n - 1] = cdivr;
                hss[i + 1][n] = cdivi;
              }
            }

            // Overflow control

            t = Math.max(Math.abs(hss[i][n - 1]), Math.abs(hss[i][n]));
            if ((eps * t) * t > 1) {
              for (int j = i; j <= n; j++) {
                hss[j][n - 1] = hss[j][n - 1] / t;
                hss[j][n] = hss[j][n] / t;
              }
            }
          }
        }
      }
    }

    // Vectors of isolated roots

    for (int i = 0; i < nn; i++) {
      if (i < low | i > high) {
        for (int j = i; j < nn; j++) {
          v[i][j] = hss[i][j];
        }
      }
    }

    // Back transformation to get eigenvectors of original matrix

    for (int j = nn - 1; j >= low; j--) {
      for (int i = low; i <= high; i++) {
        z = 0.0;
        for (int k = low; k <= Math.min(j, high); k++) {
          z = z + v[i][k] * hss[k][j];
        }
        v[i][j] = z;
      }
    }
  }

  /*
   * ------------------------ Constructor ------------------------
   */

  /**
   * Check for symmetry, then construct the eigenvalue decomposition.
   * 
   * @param arg
   *          Square matrix
   */

  public IEigenvalueDecomposition(IMatrix arg) {
    double[][] a = arg.getMatrix();
    n = arg.getNumCol();
    v = new double[n][n];
    d = new double[n];
    e = new double[n];

    issymmetric = true;
    for (int j = 0; (j < n) & issymmetric; j++) {
      for (int i = 0; (i < n) & issymmetric; i++) {
        issymmetric = (a[i][j] == a[j][i]);
      }
    }

    if (issymmetric) {
      for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
          v[i][j] = a[i][j];
        }
      }

      // Tridiagonalize.
      tred2();

      // Diagonalize.
      tql2();

    } else {
      hss = new double[n][n];
      ort = new double[n];

      for (int j = 0; j < n; j++) {
        for (int i = 0; i < n; i++) {
          hss[i][j] = a[i][j];
        }
      }

      // Reduce to Hessenberg form.
      orthes();

      // Reduce Hessenberg to real Schur form.
      hqr2();
    }
  }

  /*
   * ------------------------ Public Methods ------------------------
   */

  /**
   * Return the eigenvector matrix.
   * 
   * @return V
   */

  public IMatrix getV() {
    return new IMatrix(v);
  }

  /**
   * Return the real parts of the eigenvalues.
   * 
   * @return real(diag(D))
   */
  public double[] getRealEigenvalues() {
    return d;
  }

  /**
   * Return the imaginary parts of the eigenvalues.
   * 
   * @return imag(diag(D))
   */
  public double[] getImagEigenvalues() {
    return e;
  }

  /**
   * Return the block diagonal eigenvalue matrix.
   * 
   * @return D
   */
  public IMatrix getD() {
    IMatrix x = new IMatrix(n, n);
    double[][] mD = x.getMatrix();
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        mD[i][j] = 0.0;
      }
      mD[i][i] = d[i];
      if (e[i] > 0) {
        mD[i][i + 1] = e[i];
      } else if (e[i] < 0) {
        mD[i][i - 1] = e[i];
      }
    }
    return x;
  }

  /**
   * @param a
   *          a.
   * @param b
   *          b.
   * @return value.
   */
  private double hypot(double a, double b) {

    double r;

    if (Math.abs(a) > Math.abs(b)) {

      r = b / a;

      r = Math.abs(a) * Math.sqrt(1 + r * r);

    } else if (b != 0) {

      r = a / b;

      r = Math.abs(b) * Math.sqrt(1 + r * r);

    } else {

      r = 0.0;

    }

    return r;

  }
}
