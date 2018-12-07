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
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

import java.io.Serializable;

/**
 * A class for modal analysis.
 * 
 * @author Leibnitz Germanio, Roque Pitangueira
 * @since February 2005, last modified April 2014
 */
public abstract class EigenvalueSolver implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;

  /** A vector to store the eigenvalues. */
  private IVector lambda;

  /** A matrix to store the eigenvectors. */
  private IMatrix phi;

  /** The first matrix of the modal system A*FI = LAMBDA*B*PHI. */
  private IMatrix a;

  /** The second matrix of the modal system A*FI = LAMBDA*B*PHI. */
  private IMatrix b;

  /** The number of eigenvalues to be find. */
  private int numOfModes;

  /** The precision in solving the eigenproblem. */
  private double precision;

  /** The number of null eigen values. */
  private int numOfNullEigenValues;

  /** The deflated matrix. */
  private IMatrix dynamicMatrix;

  /** The truncation value below which the matrix A will be assumed singular. */
  private final double truncationValue = 1e-06;

  /** The standard spectral shift for symetric matrixes. */
  private byte spectralShift = 0;

  /** The Rayleigh norm to eigenvectors normalization. */
  private double rayleighNorm;

  /**
   * The linear equations system solver type.<br>
   * 1: Cholesky method<br>
   * 2: Crout method<br>
   * 3: Pre-Conditioned Conjugated Gradients method<br>
   * 4: Babuska method
   */
  private SolverType solverType;

  /** A LinearEquationSystems instance. */
  private final LinearEquationSystems sel = new LinearEquationSystems(solverType);

  /**
   * Obtains the solution of this modal problem.
   */
  public abstract void modalSolver();

  /**
   * Obtains the number of null eigenvalues for this modal problem.
   */
  protected void numOfNullEigenValues() {
    int i = 0;
    while (lambda.getElement(i) == 0) {
      i++;
      numOfNullEigenValues++;
    }
  }

  /**
   * Gets the number of null eigenvalues of this modal problem.
   * 
   * @return the number of null eigenvalues of this modal problem
   */
  public int getNumOfNullEigenValues() {
    return numOfNullEigenValues;
  }

  /**
   * Deflates this matrix from the vector aux.<br>
   * 
   * @param v is the eigenvector to be extracted from this.
   * @param m the matrix to be deflated.
   * @return the matrix deflated from the given vector.
   */
  public static IMatrix matrixDeflator(IVector v, IMatrix m) {
    IMatrix s = new IMatrix(m.getNumRow(), m.getNumCol());
    s.setIdentity();
    IVector aux = new IVector(v.getSize());
    aux.mul(v, m);
    m.mul(v, aux);
    m.scale(1 / v.dot(aux));
    s.sub(m);
    IMatrix dm = new IMatrix(m);
    dm.mul(s);
    return dm;
  }

  /**
   * Calculates the rayleigh ratio.<br>
   * A and M must have been previously set.
   * 
   * @param v1 the non normalized updated eigenvector.
   * @param v2 the last step normalized eigenvector.
   * @return the updated normalized eigenvector.
   */
  public double rayleighRatio(IVector v1, IVector v2) {
    IVector aux = new IVector(v1.getSize());
    aux.mul(v1, b);
    rayleighNorm = Math.sqrt(aux.dot(v1));

    return v2.dot(aux) / aux.dot(v1);
  }

  /**
   * Gets the eigenvectors matrix.<br>
   * 
   * @return fi the eigenvectos for the eigenproplem
   */
  public IMatrix getEigenVectors() {
    return phi;
  }

  /**
   * Gets the eigenvalues vector.
   * 
   * @return lambda the eigenvalues of the eigenproplem
   */
  public IVector getEigenValues() {
    return lambda;
  }

  /**
   * Sets the modal problem.
   * 
   * @param aux1 the matrix to be assigned to a.
   * @param aux2 the matrix to be assigned to b.
   */
  public void setModalProblem(IMatrix aux1, IMatrix aux2) {
    a = new IMatrix(aux1);
    b = new IMatrix(aux2);
    if (Math.abs(aux1.determinantLu()) < truncationValue) {
      a.add(b);
      spectralShift = -1;
    }
    dynamicMatrix = new IMatrix(b);
  }

  /**
   * Sets the number of eigenvalues.
   * 
   * @param aux the number of eigenvalues.
   */
  public void setNumOfModes(int aux) {
    this.numOfModes = aux;
  }

  /**
   * Gets the number of modes.
   * 
   * @return the number of modes.
   */
  public int getNumOfModes() {
    return this.numOfModes;
  }

  /**
   * Sets the precision of this modal solution.
   * 
   * @param aux the precision of this modal solution..
   */
  public void setPrecision(double aux) {
    this.precision = aux;
  }

  /**
   * Gets the precision of this modal solution.
   * 
   * @return the precision of this modal solution.
   */
  public double getPrecision() {
    return this.precision;
  }

  /**
   * Randomically generates the matrix phi.
   */
  public void randomPhiGenerator() {
    phi = new IMatrix(a.getNumRow(), numOfModes);
    for (int i = 0; i < a.getNumRow(); i++) {
      for (int j = 0; j < numOfModes; j++) {
        phi.setElement(i, j, Math.random());
      }
    }
  }

  /**
   * Returns the lambda.
   * @return the lambda
   */
  public IVector getLambda() {
    return lambda;
  }

  /**
   * Sets the lambda.
   * @param lambda the lambda to set
   */
  public void setLambda(IVector lambda) {
    this.lambda = lambda;
  }

  /**
   * Returns the phi.
   * @return the phi
   */
  public IMatrix getPhi() {
    return phi;
  }

  /**
   * Sets the phi.
   * @param phi the phi to set
   */
  public void setPhi(IMatrix phi) {
    this.phi = phi;
  }

  /**
   * Returns the a.
   * @return the a
   */
  public IMatrix getA() {
    return a;
  }

  /**
   * Sets the a.
   * @param a the a to set
   */
  public void setA(IMatrix a) {
    this.a = a;
  }

  /**
   * Returns the b.
   * @return the b
   */
  public IMatrix getB() {
    return b;
  }

  /**
   * Sets the b.
   * @param b the b to set
   */
  public void setB(IMatrix b) {
    this.b = b;
  }

  /**
   * Returns the dynamicMatrix.
   * @return the dynamicMatrix
   */
  public IMatrix getDynamicMatrix() {
    return dynamicMatrix;
  }

  /**
   * Sets the dynamicMatrix.
   * @param dynamicMatrix the dynamicMatrix to set
   */
  public void setDynamicMatrix(IMatrix dynamicMatrix) {
    this.dynamicMatrix = dynamicMatrix;
  }

  /**
   * Returns the spectralShift.
   * @return the spectralShift
   */
  public byte getSpectralShift() {
    return spectralShift;
  }

  /**
   * Sets the spectralShift.
   * @param spectralShift the spectralShift to set
   */
  public void setSpectralShift(byte spectralShift) {
    this.spectralShift = spectralShift;
  }

  /**
   * Returns the rayleighNorm.
   * @return the rayleighNorm
   */
  public double getRayleighNorm() {
    return rayleighNorm;
  }

  /**
   * Sets the rayleighNorm.
   * @param rayleighNorm the rayleighNorm to set
   */
  public void setRayleighNorm(double rayleighNorm) {
    this.rayleighNorm = rayleighNorm;
  }

  /**
   * Returns the truncationValue.
   * @return the truncationValue
   */
  public double getTruncationValue() {
    return truncationValue;
  }

  /**
   * Sets the numOfNullEigenValues.
   * @param numOfNullEigenValues the numOfNullEigenValues to set
   */
  public void setNumOfNullEigenValues(int numOfNullEigenValues) {
    this.numOfNullEigenValues = numOfNullEigenValues;
  }

  /**
   * Returns the solverType.
   * @return the solverType
   */
  public SolverType getSolverType() {
    return solverType;
  }

  /**
   * Sets the solverType.
   * @param solverType the int related to the solver type
   */
  public void setSolverType(SolverType solverType) {
    this.solverType = solverType;
  }

  /**
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

}
