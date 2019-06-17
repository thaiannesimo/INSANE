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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import java.io.Serializable;
import java.util.Observable;

/**
 * A class defining a Standard Newton-Rapson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna, Ramon Silva (mesh free)
 * @since March 2005, last modified July 2013
 */
public class MfreeStandardNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

  private static final long serialVersionUID = 1L;

  private Assembler assembler;
  private final LinearEquationSystems sel;
  private int numMaxIterations;
  private int currentIteration;
  private double currentError;
  private IVector dx;
  private IVector x;
  private IVector initialX;
  private IVector dxp;
  private IVector dxq;
  private IVector dxMfree;
  private IVector xMfree;
  private IVector initialXMfree;
  private IVector dxpMfree;
  private IVector dxqMfree;
  private IVector p;
  private IVector r;
  private IVector rPhysical;
  private IVector constantLoad;
  private IMatrix cuu;
  private IVector f;
  private IVector fPhysical;
  private IVector q;
  private IVector qPhysical;
  private double loadFactorTotal;
  private double initialLoadFactor;
  private int numEq;
  private double tolerance;
  private IterativeStrategy is;
  private boolean convResult;
  private byte convType;
  private byte equilibriumType = 1;
  private int label;
  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;
  private ToleranceControl toleranceControl = new ToleranceControl();
  private double loadFactorMultiplier;

  protected int stepCount = 0;
  /**
   * Constructor method.
   */
  public MfreeStandardNewtonRaphson() {
    this.loadFactorTotal = 0.0;
    this.sel = new LinearEquationSystems();
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  /**
   * Constructor method.
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public MfreeStandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.sel = new LinearEquationSystems();
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  @Override
  public IVector getXp() {
    dxp = sel.croutSolver(this.cuu, p);
    return dxp;
  }

  @Override
  public IVector getXq() throws Exception {
    dxq = sel.croutSolver(this.cuu, q);
    return dxq;
  }

  /**
   * Evaluates vectors dxp and dxq using Crout.
   * @throws Exception e
   */
  @SuppressWarnings("unused")
  private void setXpXq() throws Exception {
    if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      System.out.println("*** Error in setXpXq() at MfreeStandardNewtonRaphson. Operation not supported with Lagrange Multipliers.");
    }

    // Cholesky
    // IMatrix lu = new IMatrix(this.cuu.getNumRow(), this.cuu.getNumCol());
    // this.cuu.choleskyD(lu);
    // dxpMfree = sel.choleskySolver(this.cuu, p, lu);
    // dxp = ((MfreeAssembler) assembler).getXuFromMLS(dxpMfree);
    // dxqMfree = sel.choleskySolver(this.cuu, q, lu);
    // dxq = ((MfreeAssembler) assembler).getXuFromMLS(dxqMfree);

    // LU with pivoting
    IMatrix lu = new IMatrix(this.cuu.getNumRow(), this.cuu.getNumCol());
    IVector permutation = new IVector(this.cuu.getNumRow());
    this.cuu.lud(lu, permutation);
    dxpMfree = sel.croutSolver(this.cuu, p, lu, permutation);
    dxp = ((MfreeAssembler) assembler).getXuFromMls(dxpMfree);
    dxqMfree = sel.croutSolver(this.cuu, q, lu, permutation);
    dxq = ((MfreeAssembler) assembler).getXuFromMls(dxqMfree);

    // Uses skyline storage, solver LDL^T
    // IVector x = new IVector(p);
    // dxpMfree = ((SkylineMatrix) this.cuu).ldltSolver(x, 3);
    // dxp = ((MfreeAssembler) assembler).getXuFromMLS(dxpMfree);
    // x = new IVector(q);
    // dxqMfree = ((SkylineMatrix) this.cuu).ldltSolver(x, 2);
    // dxq = ((MfreeAssembler) assembler).getXuFromMLS(dxqMfree);
  }

  /**
   * Evaluates vectors dxp and dxq using native library solvers.
   * @throws Exception e
   */
  private void getXpAndXq() throws Exception {
    if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS) && (this.assembler instanceof SparseMatrix || this.assembler instanceof SkylineMatrix)) {
      System.out.println("*** Error in getXpAndXq() at MfreeStandardNewtonRaphson. Operation not supported with Lagrange Multipliers and SkylineMatrix nor SparseMatrix.");
    }

    if (cuu instanceof SkylineMatrix) { // LDL^T with skyline storage
      IVector x = new IVector(p);
      dxpMfree = ((SkylineMatrix) this.cuu).ldltSolver(x, 3);
      x = new IVector(q);
      dxqMfree = ((SkylineMatrix) this.cuu).ldltSolver(x, 2);
    } else if (cuu instanceof FlameMatrix) { // libFlame
      int n = p.getSize();
      double[] x = new double[n * 2];
      double[] b = new double[n * 2];
      // libFlame works with matrices stored as a contiguous vector of doubles.
      // Thus, copy p then q to the right hand side "matrix" b.
      // More, libFlame solves for multiple right hand sides.
      for (int i = 0; i < n; i++) {
        b[i] = p.getElement(i);
        b[n + i] = q.getElement(i);
      }
      x = ((FlameMatrix) cuu).flameSolve(b, x, n, 2);
      // The solution should now be placed in its right place.
      dxpMfree = new IVector(n);
      dxqMfree = new IVector(n);
      for (int i = 0; i < n; i++) {
        dxpMfree.setElement(i, x[i]);
        dxqMfree.setElement(i, x[n + i]);
      }
    } else if (cuu instanceof SparseMatrix) { // Sparse solver
      double[] w = new double[p.getSize()];
      w = ((SparseMatrix) cuu).sparseSolver(p.getVector(), w);
      dxpMfree = new IVector(w);
      w = ((SparseMatrix) cuu).sparseSolver(q.getVector(), w);
      dxqMfree = new IVector(w);
    } else { // LU with pivoting : the LU decomposition overwrites cuu
      IVector permutation = new IVector(this.cuu.getNumRow());
      this.cuu.ludOwr(permutation);
      dxpMfree = new IVector(this.cuu.getNumRow());
      dxqMfree = new IVector(this.cuu.getNumRow());
      dxpMfree.ludBackSolve(this.cuu, p, permutation);
      dxqMfree.ludBackSolve(this.cuu, q, permutation);
    }

    dxp = ((MfreeAssembler) assembler).getXuFromMls(dxpMfree);
    dxq = ((MfreeAssembler) assembler).getXuFromMls(dxqMfree);
  }

  @Override
  public void assignStepState(double lambda) {
    loadFactorTotal += lambda;
    IVector aux1 = new IVector(this.numEq);
    aux1.scale(lambda, p);
    r.add(r, aux1);
    rPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(r);
    IVector aux2 = new IVector(numEq);
    aux2.scale(lambda, dxp);
    dx.add(aux2, dxq);
    x.add(x, dx);
    IVector aux3 = new IVector(numEq);
    aux3.scale(lambda, dxpMfree);
    dxMfree.add(aux3, dxqMfree);
    xMfree.add(xMfree, dxMfree);
    assembler.setXu(xMfree);
    // ((MfreeAssembler) assembler).setXu1(xMfree);
    // ((MfreeAssembler) assembler).setXu2(x);
  }

  @Override
  public boolean getConvergence() {
    return convResult;
  }

  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);

    if (convType == FORCE) {
      convResult = conv.checkConvergence(((MfreeAssembler) this.assembler).getPhysicalVector(q), ((MfreeAssembler) this.assembler).getPhysicalVector(r));
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(((MfreeAssembler) this.assembler).getPhysicalVector(this.dx), ((MfreeAssembler) this.assembler).getPhysicalVector(assembler.getXu()));
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(((MfreeAssembler) this.assembler).getPhysicalVector(q), ((MfreeAssembler) this.assembler).getPhysicalVector(r))
          && conv.checkConvergence(((MfreeAssembler) this.assembler).getPhysicalVector(this.dx), ((MfreeAssembler) this.assembler).getPhysicalVector(assembler.getXu()));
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

  /**
   * Returns the initialX.
   * @return the initialX
   */
  public IVector getInitialX() {
    return initialX;
  }

  /**
   * Sets the initialX.
   * @param initialX the initialX to set
   */
  public void setInitialX(IVector initialX) {
    this.initialX = initialX;
  }

  /**
   * Returns the x.
   * @return the x
   */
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

  /**
   * Returns the dx.
   * @return the dx
   */
  public IVector getDx() {
    if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      return ((MfreeAssembler) this.assembler).getPhysicalVector(dx);
    } else {
      return dx;
    }
  }

  /**
   * Sets dx.
   * @param dx the dx to set
   */
  public void setDx(IVector dx) {
    this.dx = dx;
  }

  /**
   * Returns the dxp.
   * @return the dxp
   */
  public IVector getDxp() {
    if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      return ((MfreeAssembler) this.assembler).getPhysicalVector(dxp);
    } else {
      return dxp;
    }
  }

  /**
   * Sets the dxp.
   * @param dxp the dxp to set
   */
  public void setDxp(IVector dxp) {
    this.dxp = dxp;
  }

  /**
   * Returns the dxq.
   * @return the dxq
   */
  public IVector getDxq() {
    if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      return ((MfreeAssembler) this.assembler).getPhysicalVector(dxq);
    } else {
      return dxq;
    }
  }

  /**
   * Sets the dxq.
   * @param dxq the dxq to set
   */
  public void setDxq(IVector dxq) {
    this.dxq = dxq;
  }

  /**
   * Returns the initialXMfree.
   * @return the initialXMfree
   */
  public IVector getInitialXMfree() {
    return initialXMfree;
  }

  /**
   * Sets the initialXMfree.
   * @param initialXMfree the initialXMfree to set
   */
  public void setInitialXMfree(IVector initialXMfree) {
    this.initialXMfree = initialXMfree;
  }

  /**
   * Returns the xMfree.
   * @return the xMfree
   */
  public IVector getXMfree() {
    return xMfree;
  }

  /**
   * Sets the xMfree.
   * @param xMfree the xMfree to set
   */
  public void setXMfree(IVector xMfree) {
    this.xMfree = xMfree;
  }

  /**
   * Returns the dxpMfree.
   * @return the dxpMfree
   */
  public IVector getDxpMfree() {
    return dxpMfree;
  }

  /**
   * Sets the dxpMfree.
   * @param dxp the dxpMfree to set
   */
  public void setDxpMfree(IVector dxp) {
    this.dxpMfree = dxp;
  }

  /**
   * Returns the dxqMfree.
   * @return the dxqMfree
   */
  public IVector getDxqMfree() {
    return dxqMfree;
  }

  /**
   * Sets the dxqMfree.
   * @param dxq the dxqMfree to set
   */
  public void setDxqMfree(IVector dxq) {
    this.dxqMfree = dxq;
  }

  /**
   * Returns the fPhysical.
   * @return the fPhysical
   */
  public IVector getFPhysical() {
    return fPhysical;
  }

  /**
   * Sets the fPhysical.
   * @param f the vector fPhysical to set
   */
  public void setFPhysical(IVector f) {
    this.fPhysical = f;
  }

  /**
   * Returns the rPhysical.
   * @return the rPhysical
   */
  public IVector getRPhysical() {
    return rPhysical;
  }

  /**
   * Sets the rPhysical.
   * @param f the vector rPhysical to set
   */
  public void setRPhysical(IVector f) {
    this.rPhysical = f;
  }

  /**
   * Returns the qPhysical.
   * @return the qPhysical
   */
  public IVector getQPhysical() {
    return qPhysical;
  }

  /**
   * Sets the qPhysical.
   * @param f the vector qPhysical to set
   */
  public void setQPhysical(IVector f) {
    this.qPhysical = f;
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
   * Returns the r.
   * @return the r
   */
  public IVector getR() {
    return r;
  }

  /**
   * Sets the r.
   * @param r the r to set
   */
  public void setR(IVector r) {
    this.r = r;
  }

  /**
   * Returns the cuu.
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * Sets the cuu.
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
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
   * Returns the numEq.
   * @return the numEq
   */
  public int getNumEq() {
    return numEq;
  }

  /**
   * Sets the numEq.
   * @param numEq the numEq to set
   */
  public void setNumEq(int numEq) {
    this.numEq = numEq;
  }

  /**
   * Returns the is.
   * @return the is
   */
  public IterativeStrategy getIs() {
    return is;
  }

  /**
   * Sets the is.
   * @param is the is to set
   */
  public void setIs(IterativeStrategy is) {
    this.is = is;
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
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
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
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public LinearEquationSystems getLes() {
    return this.sel;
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
  public void setIterativeStrategy(IterativeStrategy itestr) {
    is = itestr;
  }

  @Override
  public IterativeStrategy getIterativeStrategy() {
    return this.is;
  }

  @Override
  public void execute() throws Exception {
    int tempCount = 1;
    boolean print = true; 
    
    this.numEq = assembler.getSizeOfXu();
    this.dxq = new IVector(numEq);
    this.dxp = new IVector(numEq);
    this.dx = new IVector(numEq);
    this.r = new IVector(numEq);
    this.f = new IVector(numEq);
    this.q = new IVector(numEq);
    this.dxqMfree = new IVector(numEq);
    this.dxpMfree = new IVector(numEq);
    this.dxMfree = new IVector(numEq);
    this.xMfree = ((MfreeAssembler) this.assembler).getMfreeXu();
    this.initialXMfree = this.xMfree;
    this.x = this.assembler.getXu();
    this.initialX = this.x;

    stepCount++;
    
    this.r.scale(this.loadFactorTotal, this.getProportionalLoad());
    this.r.add(this.getConstantLoad());

    if (!this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase("")) {
      IVector v = null;
      if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
        v = ((MfreeAssembler) this.assembler).getQlm();
      } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
        v = ((MfreeAssembler) this.assembler).getRpm();
      } else if (this.assembler.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
        v = ((MfreeAssembler) this.assembler).getRNm();
        if (equilibriumType == (byte) 1) {
           v.add(((MfreeAssembler)
           this.assembler).getIncrementalRNmComplementary());
          v.add(((MfreeAssembler) this.assembler).getRNmComplementary());
        } else if (equilibriumType == (byte) 2) {
           v.add(((MfreeAssembler)
           this.assembler).getTotalRNmComplementary());
          v.add(((MfreeAssembler) this.assembler).getRNmComplementary());
        } else {
           v.add(((MfreeAssembler)
           this.assembler).getIncrementalRNmComplementary());
          v.add(((MfreeAssembler) this.assembler).getRNmComplementary());
        }
      }

      //Débora - 03-12-18 Teste para que o vetor da penalidad enão seja calculado 2x
     // this.r.add(v);
    }

    this.rPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(this.r);
    
//    System.out.println("\nr = " + r);
//    System.out.println("\nnorma r = " + r.norm());
    dxq.zero();
    dxqMfree.zero();
    currentIteration = 1;

    for (int j = 0; j < numMaxIterations; j++) {
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }

      if (equilibriumType == (byte) 1) {
        //tangent
        this.cuu = assembler.getIncrementalCuu();
      //} else if (equilibriumType == (byte) 2) {
      //  //secant - Débora 19-04-2019
      //  this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 2) {
        //elastic
        this.cuu = assembler.getCuu();
      } else {
        //tangent
        this.cuu = assembler.getIncrementalCuu();
      }

      this.getXpAndXq();

      double lf;
      if (currentIteration == 1) {
        if (is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
        } else {
          lf = is.getPredictor();
        }
      } else {
        lf = is.getCorrector();
      }

      this.assignStepState(lf);
      this.f = assembler.getFp();
      this.fPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(this.f);
//      System.out.println("\nf = " + f);
//      System.out.println("\nnorma f = " + f.norm());
      this.q.sub(this.r, this.f);
      this.qPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(this.q);
//      System.out.println("\nq = " + q);
//      System.out.println("\nnorma q = " + q.norm());
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      
      if(print){
        if(convResult){
          System.out.println("MfreeStandardNR: currentIteration " + currentIteration);
        }
      }
      if (!convResult) {
        if (tempCount == 50) {
          tempCount = 0;
          if (print){
            System.out.println("\nStep = " + stepCount + "; Iter. = " + currentIteration + "; Error = " + currentError);
          }
          tempCount++;
        }
        currentIteration++;
      } else {
        if (print){
          System.out.println("\nStep " + stepCount + " converged after " + currentIteration + " iter." + "\nLoad factor incr = " + (this.loadFactorTotal - this.initialLoadFactor)
            + "\nTotal load factor = " + this.loadFactorTotal + "\n");
        }
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        this.initialXMfree = this.xMfree;
        return;
      }
    }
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
  public double getLoadFactorTotal() {
    return loadFactorTotal;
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

  public double getInitialLoadFactor() {
    return initialLoadFactor;
  }

  @Override
  public void setInitialLoadFactor(double initialLoadFactor) {
    this.initialLoadFactor = initialLoadFactor;
  }

  @Override
  public void setLoadFactorTotal(double loadFactorTotal) {
    this.loadFactorTotal = loadFactorTotal;
  }

  @Override
  public IVector getProportionalLoad() {
    return p;
  }

  @Override
  public void setProportionalLoad(IVector proportionalLoad) {
    this.p = proportionalLoad;
  }

  @Override
  public IVector getConstantLoad() {
    return constantLoad;
  }

  @Override
  public void setConstantLoad(IVector constantLoad) {
    this.constantLoad = constantLoad;
  }

  @Override
  public void update() {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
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
  public byte getEquilibriumType() {
    return equilibriumType;
  }

  @Override
  public void setEquilibriumType(byte eqlType) {
    this.equilibriumType = eqlType;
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
    return loadFactorMultiplier;
  }

  @Override
  public void setLoadFactorMultiplier(double loadFactorMultiplier) {
    this.loadFactorMultiplier = loadFactorMultiplier;
  }

  @Override
  public void setLocalAssembler(Assembler asb, int stepCounter) {
    this.setAssembler(asb);
    if (stepCounter == 0) {
      asb.init();
    }
    
  }

}