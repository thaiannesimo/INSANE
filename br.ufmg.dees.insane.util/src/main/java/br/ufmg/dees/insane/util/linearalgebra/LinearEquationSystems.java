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

import java.awt.image.Kernel;
import java.io.Serializable;

import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.io.IConsole;

/**
 * A class representing a linear equation system.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina, Felipe Felix,
 *         Alexandre Lopes, Anderson Wolenski, Felicio Bruzzi
 * @since September 2003, last modified August 2014
 */
public class LinearEquationSystems implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The IVector X of <i>A*X=B</i>. */
  private IVector x;

  /** The IMatrix A of <i>A*X=B</i>. */
  private IMatrix a;

  /** The IVector B of <i>A*X=B</i>. */
  private IVector b;

  /** Tolerance to be used on the Babuska procedure. */
  private double gradTol;

  /** Tolerance to be used on the Babuska procedure. */
  private double babuskaTol;

  /** Perturbation to be used on the Babuska procedure. */
  private double babuskaPerturb;

  /** Number of iterations on the iterative solvers. */
  private int iterations;

  /**
   * Returns the A IMatrix of this Solution.
   * 
   * @return The A IMatrix of this Solution.
   */
  public IMatrix getAMatrix() {
    return (a);
  }

  /**
   * Sets the A IMatrix of this Solution.
   * 
   * @param aux
   *          The A IMatrix of this Solution.
   */
  public void setAMatrix(IMatrix aux) {
    a = aux;
  }

  /**
   * Returns the B IVector of this Solution.
   * 
   * @return The B IVector of this Solution.
   */
  public IVector getBVector() {
    return b;
  }

  /**
   * Sets the B IVector of this Solution.
   * 
   * @param aux
   *          The B IVector of this Solution.
   */
  public void setBVector(IVector aux) {
    b = aux;
  }

  /**
   * Adds the given IVector to the B IVector of this Solution. B = B + a
   * 
   * @param a
   *          The IVector to be added to the B IVector of this Solution.
   */
  public void addToBVector(IVector a) {
    b.add(a);
  }

  /**
   * Subtracts the given IVector from the B IVector of this Solution. B = B - a
   * 
   * @param a
   *          The IVector to be subtracted from the B IVector of this Solution.
   */
  public void subFromBVector(IVector a) {
    b.sub(a);
  }

  /**
   * Returns the X IVector of this Solution.
   * 
   * @return The X IVector of this Solution.
   */
  public IVector getXVector() {
    return x;
  }

  /**
   * Sets the X IVector of this Solution.
   * 
   * @param aux
   *          The X IVector of this Solution.
   */
  public void setXVector(IVector aux) {
    x = aux;
  }

  /**
   * @return The tolerance used on the Babuska procedure.
   */
  public double getBabuskaTol() {
    return babuskaTol;
  }

  /**
   * @param tol
   *          Tolerance used on the Babuska procedure.
   */
  public void setBabuskaTol(double tol) {
    this.babuskaTol = tol;
  }

  /**
   * @return The perturbation used on the Babuska procedure.
   */
  public double getBabuskaPerturb() {
    return babuskaPerturb;
  }

  /**
   * @param perturb
   *          The perturbation used on the Babuska procedure.
   */
  public void setBabuskaPerturb(double perturb) {
    this.babuskaPerturb = perturb;
  }

  /**
   * @return The tolerance used on the Conjugated Gradients method.
   */
  public double getGradTol() {
    return gradTol;
  }

  /**
   * @param gradTol
   *          The tolerance used on the Conjugated Gradients method.
   */
  public void setGradTol(double gradTol) {
    this.gradTol = gradTol;
  }

  /**
   * @return the iterations
   */
  public int getIterations() {
    return iterations;
  }

  /**
   * @param iterations
   *          the iterations to set
   */
  public void setIterations(int iterations) {
    this.iterations = iterations;
  }

  /**
   * Solves the system for the variable X.<br>
   * Solves the linear equations system <i>A*X=B</i><br>
   * A and B must have been previously set.
   */
  public void croutSolver() {
    x = new IVector(a.getNumRow());
    IMatrix cho = new IMatrix(a.getNumRow(), a.getNumCol());
    IVector permutation = new IVector(a.getNumRow());
    a.lud(cho, permutation);
    x.ludBackSolve(cho, b, permutation);
  }

  /**
   * Solves the system for the variable X given the parameter lu.<br>
   * Solves the linear equations system <i>A*X=B</i><br>
   * A and B must have been previously set.
   * 
   * @param lu
   *          Given matrix LU
   */
  public void croutSolver(IMatrix lu) {
    x = new IVector(a.getNumRow());
    IVector permutation = new IVector(a.getNumRow());
    x.ludBackSolve(lu, b, permutation);
  }

  /**
   * Solves the system for the variable X Solves the linear equations system
   * A*X=B by the Cholesky Method A and B must have been previously set.
   */
  public void choleskySolver() {
    x = new IVector(a.getNumRow());
    IMatrix cho = new IMatrix(a.getNumRow(), a.getNumCol());
    this.getAMatrix().choleskyD(cho);
    x.choleskyDBackSolve(cho, this.getBVector());
  }

  /**
   * Solves the system for the variable X Solves the linear equations system
   * A*X=B by the Cholesky Method, given the L matrix A and B must have been
   * previously set.
   * 
   * @param l
   *          given matrix L
   */
  public void choleskySolver(IMatrix l) {
    x = new IVector(a.getNumRow());
    x.choleskyDBackSolve(l, this.getBVector());
  }

  /**
   * Solves the system for the variable X by the Cholesky Method.<br>
   * Solves the linear equations system <i>M*X=V</i>
   * 
   * @param m
   *          matrix
   * @param v
   *          vector
   * @return unknown vector
   */
  public IVector choleskySolver(IMatrix m, IVector v) {
    x = new IVector(m.getNumRow());
    IMatrix cho = (IMatrix) m.clone(); // new IMatrix(m.getNumRow(),
                                       // m.getNumCol());
    cho.setZero();
    m.choleskyD(cho);
    x.choleskyDBackSolve(cho, v);
    return x;
  }

  /**
   * Solves the system for the variable X by the Cholesky Method, given the L
   * matrix.<br>
   * Solves the linear equations system <i>M*X=V</i>
   * 
   * @param m
   *          matrix
   * @param v
   *          vector
   * @param l
   *          given matrix L
   * @return unknown vector
   * 

   */
  public IVector choleskySolver(IMatrix m, IVector v, IMatrix l) {
    x = new IVector(m.getNumRow());
    x.choleskyDBackSolve(l, v);
    return x;
  }

  /**
   * Solves the system for the variable B.<br>
   * Calculates the the product A*X=B<br>
   * A and X must have been previously set.
   */
  public void solverB() {
    b.setSize(a.getNumRow());
    b.mul(a, x);
  }

  /**
   * Solves the system for the variable X.<br>
   * Solves the linear equations system <i>M*X=V</i>
   * 
   * @param m
   *          matrix
   * @param v
   *          vector
   * @return unknown vector
   */
  public IVector croutSolver(IMatrix m, IVector v) {
    x = new IVector(m.getNumRow());
    IMatrix cho = new IMatrix(m.getNumRow(), m.getNumCol());
    IVector permutation = new IVector(m.getNumRow());
    m.lud(cho, permutation);
    x.ludBackSolve(cho, v, permutation);
    return x;
  }

  /**
   * Solves the system for the variable X.<br>
   * Solves the linear equations system <i>M*X=V</i>
   * 
   * @param m
   *          matrix
   * @param v
   *          vector
   * @param lu
   *          Given matrix LU
   * @param permutation
   *          Vector permutation
   * @return unknown vector
   */
  public IVector croutSolver(IMatrix m, IVector v, IMatrix lu, IVector permutation) {
    x = new IVector(m.getNumRow());
    x.ludBackSolve(lu, v, permutation);
    return x;
  }

  /**
   * Solves the system for the variable X.<br>
   * Solves the linear equations system <i>M*X=V</i>
   * 
   * @param m
   *          matrix
   * @param v
   *          vector
   * @param lu
   *          returns the LU matrix
   * @param permutation
   *          returns the permutation vector
   * @return unknown vector
   */
  public IVector croutSolver2(IMatrix m, IVector v, IMatrix lu, IVector permutation) {
    x = new IVector(m.getNumRow());
    m.lud(lu, permutation);
    x.ludBackSolve(lu, v, permutation);
    return x;
  }

  /**
   * This method solves a linear system by the Pre-Conditioned Conjugate
   * Gradients. The preconditioner used is the Jacobi (or diagonal)
   * preconditioner Ax = b. The A matrix must be symmetric.
   * 
   * @param a
   *          Matrix a
   * @param b
   *          Matrix b
   * @return Vector x, the result
   */
  public IVector preconditionedConjugateGradientsSolver(IMatrix a, IVector b) {
    IVector x = new IVector(b);

    int k = 0;
    IVector x1 = new IVector(b.getSize());
    IVector r = new IVector(b.getSize());
    IVector r1 = new IVector(b.getSize());
    IVector r2 = new IVector(b.getSize());
    IVector z0 = new IVector(b.getSize());
    IVector z1 = new IVector(b.getSize());
    IVector z2 = new IVector(b.getSize());

    r = (IVector) b.clone();
    double alpha = 0;
    double beta = 0;
    IVector p = new IVector(b.getSize());
    IVector p1 = new IVector(b.getSize());
    r2 = (IVector) r.clone();

    IVector vDiag = new IVector(a.getNumCol());
    for (int i = 0; i < vDiag.getSize(); i++) {
      vDiag.setElement(i, 1 / a.getMatrix()[i][i]);
    }

    gradTol = 1e-12;
    // boolean cTest = x.isZero(gradTol);
    // while (!cTest) {
    while (!r.isZero(gradTol)) {
      if (k == 0) {
        z0 = vDiag.vecDotVec(r);
        z1 = (IVector) z0.clone();
      } else {
        z1 = vDiag.vecDotVec(r);
      }
      k += 1;
      if (k == 1) {
        p = (IVector) z0.clone();
        r1 = (IVector) r.clone();
      } else {
        beta = (r1.dot(z1) / r2.dot(z2));
        p = new IVector(b.getSize());
        p.add(z1, p1.scaleVector(beta));
      }
      alpha = r1.dot(z1) / p.dot(a.mul(p));
      x.add(x1, p.scaleVector(alpha));
      r.sub(r1, a.mul(p).scaleVector(alpha));

      // cTest = x.isZero(gradTol, x1);
      x1 = (IVector) x.clone();
      r2 = (IVector) r1.clone();
      r1 = (IVector) r.clone();
      p1 = (IVector) p.clone();
      z2 = (IVector) z1.clone();
    }
    System.out.println("Iterations in the Conjugate Gradients: " + k);
    iterations = k;
    this.x = (IVector) x.clone();
    return this.x;
  }

  /**
   * This method solves a linear system by the Pre-Conditioned Conjugate
   * Gradients. The preconditioner used is the Incomplete Cholesky
   * Preconditioner (here called ICP) Ax = b The A matrix must be symmetric
   * 
   * @param a
   *          The A matrix of the system Ax = b;
   * @param b
   *          The b vector of the system Ax = b;
   * @return The vector x, the result of the system.
   */
  public IVector preconditionedConjugateGradientsSolverICP(IMatrix a, IVector b) {
    IVector x = new IVector(b);

    IMatrix m = new IMatrix(a.getNumCol(), a.getNumCol());
    m = a.incompleteCholeskyPreconditioner();

    int k = 0;
    IVector x1 = new IVector(b.getSize());
    IVector r = new IVector(b.getSize());
    IVector r1 = new IVector(b.getSize());
    IVector r2 = new IVector(b.getSize());
    IVector z0 = new IVector(b.getSize());
    IVector z1 = new IVector(b.getSize());
    IVector z2 = new IVector(b.getSize());

    r = (IVector) b.clone();
    double alpha = 0;
    double beta = 0;
    IVector p = new IVector(b.getSize());
    IVector p1 = new IVector(b.getSize());
    r2 = (IVector) r.clone();

    m.inverse();

    z0 = m.mul(r);

    gradTol = 1e-12;
    while (!r.isZero(gradTol)) {

      z1 = m.mul(r);

      k += 1;
      if (k == 1) {
        p = (IVector) z0.clone();
        r1 = (IVector) r.clone();
      } else {
        beta = (r1.dot(z1) / r2.dot(z2));
        p = new IVector(b.getSize());
        p.add(z1, p1.scaleVector(beta));
      }
      alpha = r1.dot(z1) / p.dot(a.mul(p));
      x.add(x1, p.scaleVector(alpha));
      r.sub(r1, a.mul(p).scaleVector(alpha));

      x1 = (IVector) x.clone();
      r2 = (IVector) r1.clone();
      r1 = (IVector) r.clone();
      p1 = (IVector) p.clone();
      z2 = (IVector) z1.clone();
    }
    iterations = k;
    this.x = (IVector) x.clone();
    return this.x;
  }

  /**
   * This method solves a linear system by the Pre-Conditioned Conjugate
   * Gradients. The preconditioner used is the Incomplete Cholesky
   * Preconditioner (here called ICP). A preconditioner matrix is needed to use
   * this method. This matrix can be generated using the method
   * incompleteCholeskyPreconditioner and making the inversion of this matrix.
   * 
   * @param a
   *          The A matrix of the system Ax = b;
   * @param b
   *          The b vector of the system Ax = b;
   * @param m
   *          The preconditioner matrix.
   * @return he vector x, the result of the system.
   */
  public IVector preconditionedConjugateGradientsSolverICP(IMatrix a, IVector b, IMatrix m) {
    IVector x = new IVector(b);

    int k = 0;
    IVector x1 = new IVector(b.getSize());
    IVector r = new IVector(b.getSize());
    IVector r1 = new IVector(b.getSize());
    IVector r2 = new IVector(b.getSize());
    IVector z0 = new IVector(b.getSize());
    IVector z1 = new IVector(b.getSize());
    IVector z2 = new IVector(b.getSize());

    r = (IVector) b.clone();
    double alpha = 0;
    double beta = 0;
    IVector p = new IVector(b.getSize());
    IVector p1 = new IVector(b.getSize());
    r2 = (IVector) r.clone();

    z0 = m.mul(r);

    gradTol = 1e-12;
    while (!r.isZero(gradTol)) {

      z1 = m.mul(r);

      k += 1;
      if (k == 1) {
        p = (IVector) z0.clone();
        r1 = (IVector) r.clone();
      } else {
        beta = (r1.dot(z1) / r2.dot(z2));
        p = new IVector(b.getSize());
        p.add(z1, p1.scaleVector(beta));
      }
      alpha = r1.dot(z1) / p.dot(a.mul(p));
      x.add(x1, p.scaleVector(alpha));
      r.sub(r1, a.mul(p).scaleVector(alpha));

      x1 = (IVector) x.clone();
      r2 = (IVector) r1.clone();
      r1 = (IVector) r.clone();
      p1 = (IVector) p.clone();
      z2 = (IVector) z1.clone();
    }
    iterations = k;
    this.x = (IVector) x.clone();
    return this.x;
  }

  /**
   * This method solves a linear system by the Babuska procedure KU = F. The
   * internal linear systems are solved by the Pre-Conditioned Conjugate
   * Gradients procedure.
   * 
   * @param k
   *          Matrix K
   * @param f
   *          Vector F
   * @return Vector U, the result
   */
  public IVector babuskaSolverWithPCCGDiag(IMatrix k, IVector f) {

    IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
    IVector tij = new IVector(k.getNumRow());
    tij.setAllElements(1);

    IMatrix kn = (IMatrix) k.clone();
    kn.sqrt();

    tij.divideBy(kn);

    IVector fn = new IVector(tij.getSize());
    fn = tij.vecDotVec(f);

    ke.normPrincDiag(tij, k); 
    kn.set(ke);
    
    //Computation of Condition Number by Eigenvalues
     
    System.out.println("Condition number by eigenvalues is: " + kn.getConditionNumberMatrixByEigenValues());
    
    //Computation of Condition Number by 2-norm of a Matrix
    
//    System.out.println("Condition number is: " + kn.cond2norm());
    
    babuskaPerturb = 1e-10;
    ke.addPerturbDiag(babuskaPerturb);

    IVector u0 = preconditionedConjugateGradientsSolver(ke, fn);

    IVector r0 = (IVector) fn.clone();
    IVector temp1 = kn.mul(u0);
    r0.sub(temp1);

    IVector e0 = preconditionedConjugateGradientsSolver(ke, r0);

    IVector ri = (IVector) r0.clone();
    IVector ui = (IVector) u0.clone();
    IVector ei = (IVector) e0.clone();
    babuskaTol = 1e-10;

    double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);
    System.out.println("Tolerance outside the While loop: " + var);

    int i = 1;
    while (Math.abs(var) > babuskaTol) {
      ri.sub(kn.mul(ei));
      ei = preconditionedConjugateGradientsSolver(ke, ri);
      ui.add(ei);
      var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
      System.out.println("Tolerance inside the While loop: " + var);
      i += 1;
    }
    System.out.println("Iterations for Babuska with GRADIENTES: " + (i - 1));
    System.out.println("Perturbations for Babuska: " + (babuskaPerturb) + " with Tolerance of " + babuskaTol);
    x = (IVector) tij.vecDotVec(ui);
    return x;
  }

  /**
   * This method solves a linear system by the Babuska procedure KU = F. The
   * internal linear systems are solved by the Pre-Conditioned Conjugate
   * Gradients procedure and Matrix Preconditioned.
   * 
   * @param k
   *          Matrix K
   * @param f
   *          Vector F
   * @return Vector U, the result
   */
  public IVector babuskaSolverWithPCCGCholInc(IMatrix k, IVector f) {

      // Matrix Preconditioned
      IMatrix m = new IMatrix(k.getNumCol(), k.getNumCol());
      m = k.incompleteCholeskyPreconditioner();
      m.inverse();

      IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
      IVector tij = new IVector(k.getNumRow());
      tij.setAllElements(1);

      IMatrix kn = (IMatrix) k.clone();
      kn.sqrt();

      tij.divideBy(kn);

      IVector fn = new IVector(tij.getSize());
      fn = tij.vecDotVec(f);

      ke.normPrincDiag(tij, k);
      kn.set(ke);

      double babuskaPert = 1e-10;
      ke.addPerturbDiag(babuskaPert);

      IVector u0 = preconditionedConjugateGradientsSolverICP(ke, fn, m);

      IVector r0 = (IVector) fn.clone();
      IVector temp1 = kn.mul(u0);
      r0.sub(temp1);

      IVector e0 = preconditionedConjugateGradientsSolverICP(ke, r0, m);

      IVector ri = (IVector) r0.clone();
      IVector ui = (IVector) u0.clone();
      IVector ei = (IVector) e0.clone();
      babuskaTol = 1e-10;
      double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);

      while (Math.abs(var) > babuskaTol) {
        ri.sub(kn.mul(ei));
        ei = preconditionedConjugateGradientsSolverICP(ke, ri, m);
        ui.add(ei);
        var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
      }
      x = (IVector) tij.vecDotVec(ui);
      return x;
  }

  /**
   * This method solves a linear system by the Babuska procedure KU = F. The
   * internal linear systems are solved by the Cholesky procedure
   * 
   * @param k
   *          Matrix K
   * @param f
   *          Vector F
   * @return Vector U, the result
   */
  public IVector babuskaSolverWithCholesky(IMatrix k, IVector f) {

    IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
    IVector tij = new IVector(k.getNumRow());
    tij.setAllElements(1);

    IMatrix kn = (IMatrix) k.clone();
    kn.sqrt();

    tij.divideBy(kn);

    IVector fn = (IVector) f.clone();
    fn = tij.vecDotVec(f);

    ke.normPrincDiag(tij, k);
    kn.set(ke);

    babuskaPerturb = 1e-10;
    ke.addPerturbDiag(babuskaPerturb);

    IMatrix lu = new IMatrix(k.getNumRow(), k.getNumCol());
    ke.choleskyD(lu);

    IVector u0 = choleskySolver(ke, fn, lu);

    IVector r0 = (IVector) fn.clone();
    IVector temp1 = kn.mul(u0);
    r0.sub(temp1);

    IVector e0 = choleskySolver(ke, r0, lu);

    IVector ri = (IVector) r0.clone();
    IVector ui = (IVector) u0.clone();
    IVector ei = (IVector) e0.clone();
    babuskaTol = 1e-10;
    double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);

    while (Math.abs(var) > babuskaTol) {
      ri.sub(kn.mul(ei));
      ei = choleskySolver(ke, ri, lu);
      ui.add(ei);
      var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
    }
    x = (IVector) tij.vecDotVec(ui);
    return x;
  }

  /**
   * This method solves a linear system by the Babuska procedure KU = F. The
   * internal linear systems are solved by the Crout method
   * 
   * @param k
   *          Matrix K
   * @param f
   *          Vector F
   * @return Vector U, the result
   */
  public IVector babuskaSolverWithCrout(IMatrix k, IVector f) {

    IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
    IVector tij = new IVector(k.getNumRow());
    tij.setAllElements(1);

    IMatrix kn = (IMatrix) k.clone();
    kn.sqrtAbs();

    tij.divideBy(kn);

    IVector fn = new IVector(tij.getSize());
    fn = tij.vecDotVec(f);

    ke.normPrincDiag(tij, k);
    kn.set(ke);

    babuskaPerturb = 1e-10;
    ke.addPerturbDiag(babuskaPerturb);

    IMatrix lu = (IMatrix) k.clone();
    IVector permutation = new IVector(k.getNumRow());
    ke.lud(lu, permutation);

    IVector u0 = new IVector(f.getSize());
    u0 = croutSolver(ke, fn, lu, permutation);

    IVector r0 = (IVector) fn.clone();
    IVector temp1 = kn.mul(u0);
    r0.sub(temp1);

    IVector e0 = new IVector(f.getSize());
    e0 = croutSolver(ke, r0, lu, permutation);

    IVector ri = (IVector) r0.clone();
    IVector ui = (IVector) u0.clone();
    IVector ei = (IVector) e0.clone();
    babuskaTol = 1e-10;

    double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);

    while (Math.abs(var) > babuskaTol) {
      ri.sub(kn.mul(ei));
      ei = croutSolver(ke, ri, lu, permutation);
      ui.add(ei);
      var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
      System.out.println(" Babuska= " + Math.abs(var));
    }
    x = (IVector) tij.vecDotVec(ui);
    return x;
  }
  
  /**
   * This method solves a linear system by the Babuska procedure KU = F. The
   * internal linear systems are solved by the Crout method
   * 
   * @param k
   *          Matrix K
   * @param f
   *          Vector F
   * @return Vector U, the result
   */
  public IVector babuskaSolverWithCroutWithSqrtAbsPreConditioner(IMatrix k, IVector f) {
   
    IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
    IVector tij = new IVector(k.getNumRow());
    tij.setAllElements(1);

    IMatrix kn = (IMatrix) k.clone();
    kn.sqrtAbs();

    tij.divideBy(kn);

    IVector fn = new IVector(tij.getSize());
    fn = tij.vecDotVec(f);

    ke.normPrincDiag(tij, k);
    kn.set(ke);

    babuskaPerturb = 1e-10;
    ke.addPerturbDiag(babuskaPerturb);

    IMatrix lu = (IMatrix) k.clone();
    IVector permutation = new IVector(k.getNumRow());
    ke.lud(lu, permutation);

    IVector u0 = new IVector(f.getSize());
    u0 = croutSolver(ke, fn, lu, permutation);

    IVector r0 = (IVector) fn.clone();
    IVector temp1 = kn.mul(u0);
    r0.sub(temp1);

    IVector e0 = new IVector(f.getSize());
    e0 = croutSolver(ke, r0, lu, permutation);

    IVector ri = (IVector) r0.clone();
    IVector ui = (IVector) u0.clone();
    IVector ei = (IVector) e0.clone();
    babuskaTol = 1e-10;

    double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);

    while (Math.abs(var) > babuskaTol) {
      ri.sub(kn.mul(ei));
      ei = croutSolver(ke, ri, lu, permutation);
      ui.add(ei);
      var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
      System.out.println(" Babuska= " + Math.abs(var));
    }
    x = (IVector) tij.vecDotVec(ui);
    return x;

    
    //    IMatrix ke = (IMatrix) k.clone();
//    
//    babuskaPerturb = 1e-10;
//    ke.addPerturbDiag(babuskaPerturb);
//
//    IMatrix lu = (IMatrix) k.clone();
//    IVector permutation = new IVector(k.getNumRow());
//    ke.lud(lu, permutation);
//
//    IVector u0 = new IVector(f.getSize());
//    u0 = croutSolver(ke, f, lu, permutation);
//
//    IVector r0 = (IVector) f.clone();
//    IVector temp1 = k.mul(u0);
//    r0.sub(temp1);
//
//    IVector e0 = new IVector(f.getSize());
//    e0 = croutSolver(ke, r0, lu, permutation);
//
//    IVector ri = (IVector) r0.clone();
//    IVector ui = (IVector) u0.clone();
//    IVector ei = (IVector) e0.clone();
//    babuskaTol = 1e-10;
//
//    double var = k.mul(e0).dot(e0) / k.mul(u0).dot(u0);
//
//    while (Math.abs(var) > babuskaTol) {
//      ri.sub(k.mul(ei));
//      ei = croutSolver(ke, ri, lu, permutation);
//      ui.add(ei);
//      var = (k.mul(ei).dot(ei) / k.mul(ui).dot(ui));
//      System.out.println(" Babuska= " + Math.abs(var));
//    }
//    x = (IVector) ui;
//    return x;
  }


  /**
   * This method solves a linear system by the Pre-Conditioned Conjugate
   * Gradients. Ax = b The A IMatrix must be symmetric
   * 
   * @return Vector x, the result
   */
  public IVector preconditionedConjugateGradientsSolver() {
    return preconditionedConjugateGradientsSolver(this.getAMatrix(), this.getBVector());
  }

  /**
   * @param a
   *          The degree second term coefficient of the degree third equation to
   *          be resolved.
   * @param b
   *          The degree first term coefficient of the degree third equation to
   *          be resolved.
   * @param c
   *          The degree zero term coefficient of the degree third equation to
   *          be resolved.
   * @return The roots of the degree third equation.
   */
  public IVector cardanMethod(double a, double b, double c) {
    IVector roots = new IVector(3);
    double p = (a * a - 3.0 * b) / 9.0;
    double q = (9.0 * a * b - 2.0 * Math.pow(a, 3) - 27.0 * c) / 54.0;
    double theta = Math.acos(q / Math.pow(p, 3.0 / 2.0));
    double y1 = 2.0 * Math.sqrt(p) * Math.cos(theta / 3.0);
    double y2 = 2.0 * Math.sqrt(p) * Math.cos((theta + 4.0 * Math.PI) / 3.0);
    double y3 = 2.0 * Math.sqrt(p) * Math.cos((theta + 2.0 * Math.PI) / 3.0);
    roots.setElement(0, y1 - a / 3.0);
    roots.setElement(1, y2 - a / 3.0);
    roots.setElement(2, y3 - a / 3.0);
    return roots;
  }
}