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
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class compute the eigenvalues and eigenvectors of a symmetric matrix by
 * Jacobi method.
 * 
 * @author Samuel Silva Penna
 * @since 24/06/2008
 */
public class JacobiMethod {

  private IMatrix aMatrix;
  private IMatrix matrix;
  private IMatrix epqMatrix;
  private IMatrix pMatrix;
  private IMatrix bMatrix;
  private IMatrix eigenvectors;
  private IVector eigenvalues;
  private int p;
  private int q;
  private double alfa;
  private double beta;
  private double apq;
  private double f;
  private double g;
  private double h;
  private int numMaxIterations = 20;
  private double precision = 0.00001;
  private double tol = 0.0000000000000001;
  private double error = 0.0;

  /**
   * The Constructor method for this class.
   * 
   * @param matrix
   *          the symmetric matrix.
   */
  public JacobiMethod(IMatrix matrix) {
    this.matrix = new IMatrix(matrix);
    this.aMatrix = new IMatrix(matrix);
    this.solve();
  }

  /**
   * Compute the element apq and set the position in the matrix (row p and
   * column q). The element apq is the element of the matrix (out of diagonal)
   * of maximum absolute value.
   */
  private void getApq() {
    double max = 0.0;
    this.apq = 0.0;
    for (int i = 0; i < this.matrix.getNumRow(); i++) {
      for (int j = 0; j < this.matrix.getNumCol(); j++) {
        if (i != j) {
          if (Math.abs(this.matrix.getElement(i, j)) > tol) {
            if (Math.abs(this.matrix.getElement(i, j)) > max) {
              max = Math.abs(this.matrix.getElement(i, j));
              this.apq = this.matrix.getElement(i, j);
              this.p = i;
              this.q = j;
            }
          }
        }
      }
    }
  }

  /**
   * The method compute the parameters f, g, h, alfa e beta.
   */
  private void computeParameters() {
    this.f = -this.apq;
    this.g = 0.5 * (this.matrix.getElement(p, p) - this.matrix.getElement(q, q));

    double signal = 1.0;
    if (g > 0.0) {
      signal = 1.0;
    } else {
      signal = -1.0;
    }
    this.h = signal * this.f / (Math.sqrt(Math.pow(this.f, 2) + Math.pow(this.g, 2)));

    this.alfa = this.h / (Math.sqrt(2.0 * (1.0 + Math.sqrt(1.0 - (Math.pow(this.h, 2))))));
    this.beta = Math.sqrt(1.0 - Math.pow(this.alfa, 2));
  }

  /**
   * This method computes the Epq matrix.
   */
  private void computeEpqMatrix() {
    this.epqMatrix = new IMatrix(this.matrix.getNumRow(), this.matrix.getNumCol());
    this.epqMatrix.setElement(p, p, this.beta);
    this.epqMatrix.setElement(p, q, this.alfa);
    this.epqMatrix.setElement(q, p, -this.alfa);
    this.epqMatrix.setElement(q, q, this.beta);
  }

  /**
   * This method verify the error.
   */
  private void verify() {
    IMatrix p = new IMatrix(this.pMatrix);
    IMatrix b = new IMatrix(this.bMatrix);
    IMatrix pt = new IMatrix(this.pMatrix.getNumRow(), this.pMatrix.getNumCol());
    pt.transpose(p);

    p.mul(b);
    p.mul(pt);

    IMatrix res = new IMatrix(p);
    res.scale(-1.0);

    IMatrix a = new IMatrix(this.aMatrix);

    a.add(res);

    double errorMax = Math.abs(a.getElement(0, 0));
    this.error = Math.abs(a.getElement(0, 0));

    for (int i = 0; i < a.getNumRow(); i++) {
      for (int j = 0; j < a.getNumCol(); j++) {
        if (Math.abs(a.getElement(i, j)) > errorMax) {
          errorMax = Math.abs(a.getElement(i, j));
          this.error = Math.abs(a.getElement(i, j));
        }
      }
    }
  }

  /**
   * Computes the eigenvalues and eigenvectors.
   */
  public void solve() {
    this.pMatrix = new IMatrix(this.matrix.getNumRow(), this.matrix.getNumCol());
    getApq();

    // The "if (Math.abs(this.apq) > tol)" verify if the element "apq" is non
    // zero.
    if (Math.abs(this.apq) > tol) {
      for (int cont = 0; cont < numMaxIterations - 1; cont++) {
        getApq();
        computeParameters();
        computeEpqMatrix();

        IMatrix epq = new IMatrix(this.epqMatrix);

        this.pMatrix.mul(epq);

        IMatrix epqT = new IMatrix(epq.getNumRow(), epq.getNumCol());
        epqT.transpose(epq);
        
        IMatrix a = new IMatrix(this.matrix);
        epqT.mul(a);
        epqT.mul(epq);

        this.bMatrix = new IMatrix(epqT);
        this.matrix = new IMatrix(this.bMatrix);
      }
    } else {
      if (Math.abs(this.apq) == 0.0) {
        this.pMatrix.setZero();
        this.bMatrix = new IMatrix(this.aMatrix);
      } else {
        this.pMatrix.setIdentity();
        this.bMatrix = new IMatrix(this.aMatrix);
      }
    }

    this.verify();

    this.eigenvectors = new IMatrix(this.pMatrix.getNumRow(), this.pMatrix.getNumCol());
    this.eigenvectors.transpose(this.pMatrix);

    double[] ev = new double[this.bMatrix.getNumRow()];
    for (int i = 0; i < this.bMatrix.getNumRow(); i++) {
      for (int j = 0; j < this.bMatrix.getNumCol(); j++) {
        if (i == j) {
          ev[i] = this.bMatrix.getElement(i, j);
        }
      }
    }
    this.eigenvalues = new IVector(ev);

    return;
  }

  /**
   * The method return the getEigenvalues.
   * 
   * @return the eigenvalues
   */
  public IVector getEigenvalues() {
    return eigenvalues;
  }

  /**
   * The method sets the IVector.
   * 
   * @param eigenvalues
   *          the eigenvalues to set
   */
  public void setEigenvalues(IVector eigenvalues) {
    this.eigenvalues = eigenvalues;
  }

  /**
   * The method return the getEigenvectors organized in lines.
   * 
   * @return the eigenvectors
   */
  public IMatrix getEigenvectors() {
    return eigenvectors;
  }

  /**
   * The method sets the IMatrix.
   * 
   * @param eigenvectors
   *          the eigenvectors to set
   */
  public void setEigenvectors(IMatrix eigenvectors) {
    this.eigenvectors = eigenvectors;
  }

  /**
   * The method return the getNumMaxIteration.
   * 
   * @return the numMaxIterations
   */
  public int getNumMaxIterations() {
    return numMaxIterations;
  }

  /**
   * The method sets the int.
   * 
   * @param numMaxIterations
   *          the numMaxIteration to set
   */
  public void setNumMaxIterations(int numMaxIterations) {
    this.numMaxIterations = numMaxIterations;
  }

  /**
   * The method return the getError.
   * 
   * @return the error
   */
  public double getError() {
    return error;
  }

  /**
   * The method sets the double.
   * 
   * @param error
   *          the error to set
   */
  public void setError(double error) {
    this.error = error;
  }

  /**
   * The method return the getPrecision.
   * 
   * @return the precision
   */
  public double getPrecision() {
    return precision;
  }

  /**
   * The method sets the double.
   * 
   * @param precision
   *          the precision to set
   */
  public void setPrecision(double precision) {
    this.precision = precision;
  }

}
