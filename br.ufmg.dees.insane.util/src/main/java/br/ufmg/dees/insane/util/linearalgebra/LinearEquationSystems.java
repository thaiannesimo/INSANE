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

import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

import java.io.Serializable;

import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.io.IConsole;

/**
 * A class representing a linear equation system.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina, Felipe Felix,
    Alexandre Lopes, Anderson Wolenski, Felicio Bruzzi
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

  /** The Linear Equation Systems' Solver Type. */
  private SolverType solverType;

  /** The Linear Equation Systems' Solver. */
  private Solver solver;

  /**
   * Default Constructor for Linear Equation System with Crout as default
   * Solver.
   */
  public LinearEquationSystems() {
    this.solverType = Solver.SolverType.Crout;
    this.solver = Solver.createInstance(solverType);
  }

  /**
   * Constructs a Linear System of Equations from a Solver Type.
   * @param solverType integer value for
   */
  public LinearEquationSystems(SolverType solverType) {
    this.solver = Solver.createInstance(solverType);
  }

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
   * @param aux The A IMatrix of this Solution.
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
   * @param aux The B IVector of this Solution.
   */
  public void setBVector(IVector aux) {
    b = aux;
  }

  /**
   * Adds the given IVector to the B IVector of this Solution. B = B + a
   * 
   * @param a The IVector to be added to the B IVector of this Solution.
   */
  public void addToBVector(IVector a) {
    b.add(a);
  }

  /**
   * Subtracts the given IVector from the B IVector of this Solution. B = B - a
   * 
   * @param a The IVector to be subtracted from the B IVector of this Solution.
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
   * @param aux The X IVector of this Solution.
   */
  public void setXVector(IVector aux) {
    x = aux;
  }

  /**
   * Returns the solverType.
   * @return an instance of solver type
   */
  public Solver.SolverType getSolverType() {
    return solverType;
  }

  /**
   * Sets the solverType.
   * @param solverType an instance of solver type
   */
  public void setSolverType(Solver.SolverType solverType) {
    this.solverType = solverType;
  }

  /**
   * Returns the Solver.
   * @return an instance of solver
   */
  public Solver getSolver() {
    return this.solver;
  }

  /**
   * Sets the Solver.
   * @param solver an instance of solver
   */
  public void setSolver(Solver solver) {
    this.solver = solver;
  }

  /**
   * Sets System's A matrix and B vector.
   * @param a matrix of variables' coefficients
   * @param b right hand vector of the system ======= /** getBabuskaPerturb.
   */
  public void setSystem(IMatrix a, IVector b) {
    this.a = a;
    this.b = b;
  }

  /**
   * Solves the linear system A*x=b.
   */
  public void solveEquations() {
    this.solver.setAMatrix(this.a);
    this.solver.setBVector(this.b);
    this.x = this.solver.solveX();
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
   * CardanMethod.
   * 
   * @param a The degree second term coefficient of the degree third equation to be resolved.
   * @param b The degree first term coefficient of the degree third equation to be resolved.
   * @param c The degree zero term coefficient of the degree third equation to be resolved.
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