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
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

/**
 * A class defining a Standard Newton-Rapson.
 * 
 * @author Flavio Fonseca, Jamile Fuina, Roque Pitangueira
 * @since November 2007, last modified December 2012
 */
public class ModifiedNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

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
  private IVector p;
  private IVector r;
  private IVector constantLoad;
  private IMatrix cuu;
  private IVector f;
  private IVector q;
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
  private SolverAdapter solverAdapter;
  private double loadFactorMultiplier;

  /**
   * Constructor method.
   */
  public ModifiedNewtonRaphson() {
    this.loadFactorTotal = 0.0;
    this.sel = new LinearEquationSystems();
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  /**
   * Constructor method.
   * 
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public ModifiedNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.sel = new LinearEquationSystems();
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  @Override
  public IVector getXP() {
    dxp = this.solverAdapter.getXP(this.cuu, this.p);
    return dxp;
  }

  @Override
  public IVector getXQ() throws Exception {
    dxq = this.solverAdapter.getXP(this.cuu, this.q);
    return dxq;
  }

  /**
   * Evaluates vectors dxp and dxq using Crout.
   * 
   * @throws Exception e
   */
  private void setXPXQ() throws Exception {
    if (assembler instanceof GFemAssembler) { // Babuska Method with Crout
      //   dxp = new IVector(this.cuu.getNumRow());
      //   dxq = new IVector(this.cuu.getNumRow());
      //   dxp = this.getLES().babuskaSolverWithCrout(cuu, p);
      //   dxq = this.getLES().babuskaSolverWithCrout(cuu, q);
        dxp = this.solverAdapter.getXP(this.cuu, this.p);
        dxq = this.solverAdapter.getXQ(this.cuu, this.q);

    } else {
       IMatrix lu = new IMatrix(this.cuu.getNumRow(), this.cuu.getNumCol());
       IVector permutation = new IVector(this.cuu.getNumRow());
       this.cuu.lud(lu, permutation);
       dxp = sel.croutSolver(this.cuu, p, lu, permutation);
       dxq = sel.croutSolver(this.cuu, q, lu, permutation);
     }
  }

  @Override

  public void assignStepState(double lambda) {
    loadFactorTotal += lambda;
    IVector aux1 = new IVector(this.numEq);
    aux1.scale(lambda, p);
    r.add(r, aux1);
    IVector aux2 = new IVector(numEq);
    aux2.scale(lambda, dxp);
    dx.add(aux2, dxq);
    x.add(x, dx);
    assembler.setXu(x);
  }

  @Override

  public boolean getConvergence() {
    return convResult;
  }

  @Override

  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);

    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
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

  public void setNumMaxIterations(int numMI) {
    numMaxIterations = numMI;
  }

  /**
   * @return the initialX
   */
  public IVector getInitialX() {
    return initialX;
  }

  /**
   * @param initialX the initialX to set
   */
  public void setInitialX(IVector initialX) {
    this.initialX = initialX;
  }

  /**
   * @return the x
   */
  public IVector getX() {
    return x;
  }

  /**
   * @param x the x to set
   */
  public void setX(IVector x) {
    this.x = x;
  }

  /**
   * @return the dx
   */
  public IVector getDx() {
    return dx;
  }

  /**
   * @param dx the dx to set
   */
  public void setDx(IVector dx) {
    this.dx = dx;
  }

  /**
   * @return the dxp
   */
  public IVector getDxp() {
    return dxp;
  }

  /**
   * @param dxp the dxp to set
   */
  public void setDxp(IVector dxp) {
    this.dxp = dxp;
  }

  /**
   * @return the dxq
   */
  public IVector getDxq() {
    return dxq;
  }

  /**
   * @param dxq the dxq to set
   */
  public void setDxq(IVector dxq) {
    this.dxq = dxq;
  }

  /**
   * @return the p
   */
  public IVector getP() {
    return p;
  }

  /**
   * @param p the p to set
   */
  public void setP(IVector p) {
    this.p = p;
  }

  /**
   * @return the r
   */
  public IVector getR() {
    return r;
  }

  /**
   * @param r the r to set
   */
  public void setR(IVector r) {
    this.r = r;
  }

  /**
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
  }

  /**
   * @return the f
   */
  public IVector getF() {
    return f;
  }

  /**
   * @param f the f to set
   */
  public void setF(IVector f) {
    this.f = f;
  }

  /**
   * @return the unbalancedForce
   */
  public IVector getQ() {
    return q;
  }

  /**
   * @param unbalancedForce the unbalancedForce to set
   */
  public void setQ(IVector unbalancedForce) {
    this.q = unbalancedForce;
  }

  /**
   * @return the numEq
   */
  public int getNumEq() {
    return numEq;
  }

  /**
   * @param numEq the numEq to set
   */
  public void setNumEq(int numEq) {
    this.numEq = numEq;
  }

  /**
   * @return the is
   */
  public IterativeStrategy getIs() {
    return is;
  }

  /**
   * @param is the is to set
   */
  public void setIs(IterativeStrategy is) {
    this.is = is;
  }

  /**
   * @return the convResult
   */
  public boolean isConvResult() {
    return convResult;
  }

  /**
   * @param convResult the convResult to set
   */
  public void setConvResult(boolean convResult) {
    this.convResult = convResult;
  }

  /**
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

  /**
   * @param currentIteration the currentIteration to set
   */
  public void setCurrentIteration(int currentIteration) {
    this.currentIteration = currentIteration;
  }

  /**
   * @param currentError the currentError to set
   */
  public void setCurrentError(double currentError) {
    this.currentError = currentError;
  }

  @Override

  public void setAssembler(Assembler ass) {
    ass.init();
    this.assembler = ass;
  }

  @Override

  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override

  public LinearEquationSystems getLES() {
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
    this.numEq = assembler.getSizeOfXu();
    this.dxq = new IVector(numEq);
    this.dxp = new IVector(numEq);
    this.dx = new IVector(numEq);
    this.r = new IVector(numEq);
    this.f = new IVector(numEq);
    this.q = new IVector(numEq);
    if (assembler instanceof MfreeAssembler) {
      this.x = ((MfreeAssembler) this.assembler).getMfreeXu();
    } else {
      this.x = this.assembler.getXu();
    }
    this.initialX = this.x;

    this.r.scale(this.loadFactorTotal, this.getProportionalLoad());
    this.r.add(this.getConstantLoad());

    dxq.zero();
    currentIteration = 1;

    if (equilibriumType == (byte) 1) {
      this.cuu = assembler.getIncrementalCuu();
    } else if (equilibriumType == (byte) 2) {
      this.cuu = assembler.getTotalCuu();
    } else if (equilibriumType == (byte) 3) {
      this.cuu = assembler.getCuu();
    } else {
      this.cuu = assembler.getIncrementalCuu();
    }
    // if (equilibriumType == (byte) 1) {
    // this.cuu = assembler.getIncrementalCuu();
    // } else if (equilibriumType == (byte) 2) {
    // this.cuu = assembler.getCuu();
    // } else {
    // this.cuu = assembler.getIncrementalCuu();
    // }
    for (int j = 0; j < numMaxIterations; j++) {
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      // this.getXP();
      // this.getXQ();
      this.setXPXQ();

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
      q.sub(r, this.f);
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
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
    this.notifyObservers();
  }

  /**
   * The method return the getToleranceControl.
   * 
   * @return the toleranceControl
   */
  public ToleranceControl getToleranceControl() {
    return toleranceControl;
  }

  /**
   * The method sets the ToleranceControl.
   * 
   * @param toleranceControl the toleranceControl to set
   */
  public void setToleranceControl(ToleranceControl toleranceControl) {
    this.toleranceControl = toleranceControl;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.step.Step#getEquilibriumType()
   * @return eq type
   */
  public byte getEquilibriumType() {
    return equilibriumType;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.step.Step#setEquilibriumType(byte)
   * @param eqlType eqtype
   */
  public void setEquilibriumType(byte eqlType) {
    this.equilibriumType = eqlType;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.step.Step#getSolverAdapter()
   * @return solver adapter.
   */
  public SolverAdapter getSolverAdapter() {
    return solverAdapter;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.step.Step#setSolverAdapter(br.ufmg.dees.insane.solution.solveradapter.SolverAdapter)
   * @param solverAdapter solverAdapter.
   */
  public void setSolverAdapter(SolverAdapter solverAdapter) {
    this.solverAdapter = solverAdapter;
  }

  @Override
  public double getLoadFactorMultiplier() {
    return loadFactorMultiplier;
  }

  @Override
  public void setLoadFactorMultiplier(double loadFactorMultiplier) {
    this.loadFactorMultiplier = loadFactorMultiplier;
  }

}
