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

package br.ufmg.dees.insane.solution.step;

import java.io.Serializable;
import java.util.Observable;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * A class defining Newton's Iterative Method.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since September 2018
 */
public class NewtonIterative extends Observable implements Step, Cloneable, Serializable {

  private static final long serialVersionUID = 1L;

  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;

  protected Assembler assembler;
  protected int numMaxIterations;
  protected byte convType;
  protected int currentIteration;
  protected double currentError;
  protected IVector dx; //The increment in the state variable
  protected IVector x; //The state variable
  protected IVector p; //The vector containing the nodal and the elemental loadings
  protected IVector f; //The internal forces vector
  protected IVector q; //The residue
  protected IMatrix cTang; //The itarative (or tangent) matrix -> series expansion of the residue.
  protected double tolerance;
  protected boolean convResult;
  protected int label;

  protected ToleranceControl toleranceControl = new ToleranceControl();


  /**
   * Constructor method.
   */
  public NewtonIterative() {
    this.convResult = false;
  }

  /**
   * Constructor method.
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public NewtonIterative(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.convResult = false;
  }

  @Override
  public void execute() throws Exception {

    //Get the internal variable vector and allocates memory for the increment vector
    x = assembler.getXu();
    
    //Calculates the external forces vector
    p = assembler.getEp();
    p.add(assembler.getNp()); 

    currentIteration = 1;
    
    for (int j = 0; j < numMaxIterations; j++) {
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      //Mount the tangent matrix for the current iteration
      this.cTang = assembler.getIncrementalCuu();
      
      //Calculates the internal forces vector
      f = assembler.getFp();
      f.scale(-1.0);
      
      //Calculates the residue at the beginning of the iteration
      q = p.sub2(f);
      
      //Evaluates dX
      this.calculateDx();
      
      //Increment the state variable vector
      x.add(dx);
      //Update the state variables vector within the assembler
      assembler.setXu(x);
      
      //Check the convergence
      setConvergence();
      
      //Notify
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();      
      assembler.update();

      if (!convResult) {
        System.out.println("\nIteration = " + currentIteration + "; Error = " + currentError + "\n");
        currentIteration++;
      } else {
        System.out.println("\nConverged after " + currentIteration + " iter." + "\n");
        return;
      }
    }
  }


  /**
   * Evaluates dX.
   **/
  protected void calculateDx() {
    if (cTang instanceof SkylineMatrix) { // LDL^T with skyline storage
      IVector x = new IVector(q);
      dx = ((SkylineMatrix) this.cTang).ldltSolver(x, 3);
    } else if (cTang instanceof FlameMatrix) { // libFlame
      int n = q.getSize();
      double[] x = new double[n];
      double[] b = new double[n];
      // libFlame works with matrices stored as a contiguous vector of doubles.
      // Thus, copy p to the right hand side "matrix" b.
      // More, libFlame solves for multiple right hand sides.
      for (int i = 0; i < n; i++) {
        b[i] = q.getElement(i);
      }
      x = ((FlameMatrix) cTang).flameSolve(b, x, n, 1);
      // The solution should now be placed in its right place.
      dx = new IVector(n);
      for (int i = 0; i < n; i++) {
        dx.setElement(i, x[i]);
      }
    } else if (cTang instanceof SparseMatrix) { // Sparse solver
      double[] w = new double[q.getSize()];
      if (assembler instanceof GFemAssembler) {
        w = ((SparseMatrix) cTang).babuskaSparseSolver(q.getVector(), w);
      } else {
        w = ((SparseMatrix) cTang).sparseSolver(q.getVector(), w);
      }
      dx = new IVector(w);      
    } else { // LU with pivoting : the LU decomposition overwrites cuu
      IVector permutation = new IVector(this.cTang.getNumRow());
      this.cTang.ludOwr(permutation);
      dx = new IVector(this.cTang.getNumRow());
      dx.ludBackSolve(this.cTang, q, permutation);
    }
  }

  @Override
  public boolean getConvergence() {
    return convResult;
  }

  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, p);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, p) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
  }

  @Override
  public int getCurrentIteration() {
    return currentIteration;
  }

  @Override
  public int getNumMaxIterations() {
    return numMaxIterations;
  }

  @Override
  public void setNumMaxIterations(int numMi) {
    numMaxIterations = numMi;
  }

  @Override
  public IVector getX() {
    return x;
  }

  /**
   * Sets the x.
   * @param x the x to set
   */
  public void setX(IVector x) {
    this.x = x;
  }

  @Override
  public IVector getDx() {
    return dx;
  }

  /**
   * Sets dx.
   * @param dx the dx to set
   */
  public void setDx(IVector dx) {
    this.dx = dx;
  }

  /**
   * Returns the p.
   * @return the p
   */
  public IVector getP() {
    return p;
  }

  /**
   * Sets the p.
   * @param p the p to set
   */
  public void setP(IVector p) {
    this.p = p;
  }

  /**
   * Returns the cuu.
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cTang;
  }

  /**
   * Sets the cuu.
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cTang = cuu;
  }

  /**
   * Returns the f.
   * @return the f
   */
  public IVector getF() {
    return f;
  }

  /**
   * Sets the f.
   * @param f the f to set
   */
  public void setF(IVector f) {
    this.f = f;
  }

  /**
   * Returns the unbalancedForce.
   * @return the unbalancedForce
   */
  public IVector getQ() {
    return q;
  }

  /**
   * Sets the unbalancedForce.
   * @param unbalancedForce the unbalancedForce to set
   */
  public void setQ(IVector unbalancedForce) {
    this.q = unbalancedForce;
  }

  /**
   * Returns the convResult.
   * @return the convResult
   */
  public boolean isConvResult() {
    return convResult;
  }

  /**
   * Sets the convResult.
   * @param convResult the convResult to set
   */
  public void setConvResult(boolean convResult) {
    this.convResult = convResult;
  }

  /**
   * Sets CurrentIteration.
   * @param currentIteration the currentIteration to set
   */
  public void setCurrentIteration(int currentIteration) {
    this.currentIteration = currentIteration;
  }

  /**
   * Sets CurrentError.
   * @param currentError the currentError to set
   */
  public void setCurrentError(double currentError) {
    this.currentError = currentError;
  }

  @Override
  public void setAssembler(Assembler assembler) {
    assembler.init();
    this.assembler = assembler;
  }
  
  @Override
  public void setAssemblerWithoutInit(Assembler assembler) {
    this.assembler = assembler;
  }

  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public double getTolerance() {
    return tolerance;
  }

  @Override
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  @Override
  public int getLabel() {
    return this.label;
  }

  @Override
  public void setLabel(int lb) {
    this.label = lb;
  }

  @Override
  public byte getConvType() {
    return convType;
  }

  @Override
  public void setConvType(byte convType) {
    this.convType = convType;
  }

  @Override
  public double getCurrentError() {
    return currentError;
  }

  @Override
  public void update() {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers();
  }

  @Override
  public ToleranceControl getToleranceControl() {
    return toleranceControl;
  }

  @Override
  public void setToleranceControl(ToleranceControl toleranceControl) {
    this.toleranceControl = toleranceControl;
  }

  @Override
  public IVector getXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getXq() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void assignStepState(double lambda) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setIterativeStrategy(IterativeStrategy itestr) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IterativeStrategy getIterativeStrategy() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getProportionalLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getConstantLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public double getLoadFactorTotal() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setLoadFactorTotal(double totalLoadFactor) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public LinearEquationSystems getLes() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public byte getEquilibriumType() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setEquilibriumType(byte eqlType) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public double getInitialLoadFactor() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setInitialLoadFactor(double initialLoadFactor) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setProportionalLoad(IVector proportionalLoad) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setConstantLoad(IVector constantLoad) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public IVector getDxp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getDxq() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public SolverAdapter getSolverAdapter() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setSolverAdapter(SolverAdapter sA) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public double getLoadFactorMultiplier() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setLoadFactorMultiplier(double loadFactorMultiplier) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void resetStep() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public LoadCombination getLoadCombination() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    // TODO Auto-generated method stub
    
  }
}