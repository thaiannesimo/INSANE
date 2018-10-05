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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;


/**
 * A class representing a linear equation system.
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina, Felipe Felix, Alexandre Lopes, Anderson Wolenski, Felicio
 *         Bruzzi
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

  private int solverType;
  
  private Solver solver;
  
  /**
   * Default Constructor for Linear Equation System with Crout as default Solver.
   */
  public LinearEquationSystems() {
    this.solverType = 6;
    this.solver = Solver.createInstance(solverType);
  }
  
  /**Constructor .
   * @param solverType integer value for 
   */
  public LinearEquationSystems(int solverType) {
    this.setSolverType(solverType);
    this.solver = Solver.createInstance(solverType);
  }
  
  
  /**
   * Returns the A IMatrix of this Solution.
   * @return The A IMatrix of this Solution.
   */
  public IMatrix getAMatrix() {
    return (a);
  }

  /**
   * Sets the A IMatrix of this Solution.
   * @param aux The A IMatrix of this Solution.
   */
  public void setAMatrix(IMatrix aux) {
    a = aux;
  }

  /**
   * Returns the B IVector of this Solution.
   * @return The B IVector of this Solution.
   */
  public IVector getBVector() {
    return b;
  }

  /**
   * Sets the B IVector of this Solution.
   * @param aux The B IVector of this Solution.
   */
  public void setBVector(IVector aux) {
    b = aux;
  }

  /**
   * Adds the given IVector to the B IVector of this Solution. B = B + a
   * @param a The IVector to be added to the B IVector of this Solution.
   */
  public void addToBVector(IVector a) {
    b.add(a);
  }

  /**
   * Subtracts the given IVector from the B IVector of this Solution. B = B - a
   * @param a The IVector to be subtracted from the B IVector of this Solution.
   */
  public void subFromBVector(IVector a) {
    b.sub(a);
  }

  /**
   * Returns the X IVector of this Solution.
   * @return The X IVector of this Solution.
   */
  public IVector getXVector() {
    return x;
  }

  /**
   * Sets the X IVector of this Solution.
   * @param aux The X IVector of this Solution.
   */
  public void setXVector(IVector aux) {
    x = aux;
  }

  public int getSolverType() {
    return solverType;
  }

  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }
  
  public Solver getSolver() {
    return this.solver;
  }
  
  public void setSolver(Solver solver) {
    this.solver = solver;
  }

  /**Sets System's A matrix and B vector.
   * @param a matrix of variables' coefficients
   * @param b right hand vector of the system
   */
  public void setSystem(IMatrix a, IVector b) {
    this.a = a;
    this.b = b;
  }
  
  
  /**
   * Call for solver's method.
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
   * cardanMethod.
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
  

  /**
   * @return
   */
  public static ArrayList<String> getValidSolverTypesFromInsane() {
    ArrayList<String> solverTypesId = new ArrayList<>();
    solverTypesId.add("Sparse");
    solverTypesId.add("Flame");
    solverTypesId.add("Skyline");
    solverTypesId.add("Cholesky");
    solverTypesId.add("Crout");
    solverTypesId.add("BiConjugate Gradient");
    solverTypesId.add("Colt LU Decomposition");
    
    return solverTypesId;
  }
  
  /**Static method to return integer value for solver type.
   * @param label string identification for solver type
   * @return integer value corresponding solver type
   */
  public static int getSolverType(String label) {
	  int solverType = 200;
	  switch (label) {
	    case "Sparse":
	      solverType = 200;
	      break;
	    case "Flame":
	      solverType = 100;
        break;
	    case "Skyline":
	      solverType = 9;
        break;
	    case "Cholesky":
	      solverType = 5;
        break;
	    case "Crout":
	      solverType = 6;
        break;
	    case "BiConjugate Gradient":
        solverType = 10;
        break;
	    case "Colt LU Decomposition":
	      solverType = 11;
	      break;
	  }
	  return solverType;
  }
  
  public static String getSolverTypeLabel(int index) {
	  String label = "Sparse";
	  switch (index) {
      case 200:
        label = "Sparse";
        break;
      case 100:
        label = "Flame";
        break;
      case 9:
        label = "Skyline";
        break;
      case 5:
        label = "Cholesky";
        break;
      case 6:
        label = "Crout";
        break;
      default:
        label = "Crout";
        break;
    }
	  return label;
  }
  

}