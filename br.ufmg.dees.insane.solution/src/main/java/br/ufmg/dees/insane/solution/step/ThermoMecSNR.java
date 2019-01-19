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
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * A class defining a Standard Newton-Raphson.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified August 2012
 */
public class ThermoMecSNR extends Observable implements Step, Cloneable, Serializable {

  private static final long serialVersionUID = 1L;

  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;

  protected Assembler assembler;
  protected int numMaxIterations;
  protected int currentIteration;
  protected double currentError;
  protected IVector dx;
  protected IVector x;
  protected IVector initialX;
  protected IVector dxp;
  protected IVector dxptv;
  protected IVector dxq;
  protected IVector relativeDxpTv;
  protected IVector p;
  protected IVector propLoadTv;
  protected IVector constLoadTv;
  protected IVector r;
  protected IVector rterm;
  protected IVector constantLoad;
  protected IMatrix cuu;
  protected IVector f;
  protected IVector q;
  protected LoadCombination loadCombination;
  protected double loadFactorTotal;
  protected double initialLoadFactor;
  protected int numEq;
  protected double tolerance;
  protected IterativeStrategy is;
  protected boolean convResult;
  protected byte convType;
  protected byte equilibriumType = 1;
  protected int label;  
  protected double previousLoadFactor , actualLoadFactor;
  protected ToleranceControl toleranceControl = new ToleranceControl();
  protected SolverAdapter solverAdapter;
  protected double loadFactorMultiplier;
  
  protected IVector previousDxptv;
  protected IVector previousTempVarLoading;
  protected IVector deltaTempVarLoading;
  protected IVector totalTempVarLoading;
  protected int stepCount = 0;
  
  

  /**
   * Constructor method.
   */
  public ThermoMecSNR() {
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
    this.previousLoadFactor = 0.0;
    this.actualLoadFactor = 0.0;
  }

  /**
   * Constructor method.
   * @param numMaxIterations numMaxIterations
   * @param tolerance tolerance
   * @param convType convType
   */
  public ThermoMecSNR(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
    this.previousLoadFactor = 0.0;
    this.actualLoadFactor = 0.0;
  }

  @Override
  public void execute() throws Exception {
    int tempCount = 1;

    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    dxptv = new IVector(x.getSize());
    relativeDxpTv = new IVector(x.getSize());
    previousDxptv = new IVector(x.getSize());
    
    
    propLoadTv = new IVector(p.getSize());
    constLoadTv = new IVector(constantLoad.getSize());
    previousTempVarLoading = new IVector(propLoadTv.getSize());
    
   
    
    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());
    
    rterm = new IVector(r.getSize());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.initIterationSolverVariables();

    stepCount++;
    
    //Calculate the temperature variation loading
    assembler.setTempVarLoading(loadCombination, actualLoadFactor, previousLoadFactor, propLoadTv, constLoadTv);
    rterm.add(propLoadTv, constLoadTv);

    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++) {
      System.out.print(".");
      
      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }

      this.getXpAndXqAndXpTv();

      double lf;
      double lfTv;
      
      if (currentIteration == 1) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
          lfTv = 1.0;
        } else {
          lf = is.getPredictor();
          lfTv = 1.0;
        }
      } else {
        lf = is.getCorrector();
        lfTv = 0.0;
      }
      this.assignStepState(lf, lfTv);
      previousDxptv.set(dxptv);
      

      this.f = assembler.getFp();

      q.sub(r, this.f);
      
      //update the loading
      this.previousLoadFactor = actualLoadFactor;
      this.actualLoadFactor = loadFactorTotal;
      assembler.setTempVarLoading(loadCombination, actualLoadFactor, previousLoadFactor, propLoadTv, constLoadTv);
      rterm.add(propLoadTv, constLoadTv);
      
      //get the variation on the loading for convergence check
      deltaTempVarLoading = rterm.sub2(previousTempVarLoading);
      previousTempVarLoading.set(rterm);
      
      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      
      if (!convResult) {
        if (tempCount == 50) {
          tempCount = 0;
          System.out.println("\nStep = " + stepCount + "; Iter. = " + currentIteration + "; Error = " + currentError);
        }
        currentIteration++;
        tempCount++;
      } else {
        System.out.println("\nStep " + stepCount + " converged after " + currentIteration + " iter." + "\nLoad factor incr = " + (this.loadFactorTotal - this.initialLoadFactor)
            + "\nTotal load factor = " + this.loadFactorTotal + "\n");        
        this.initialLoadFactor = this.loadFactorTotal;
        this.previousLoadFactor = actualLoadFactor;
        this.actualLoadFactor = loadFactorTotal;
        this.initialX = this.x;
        return;
      }
    }
  }

  /**
   * Evaluates XP and XQ.
   **/
  protected void getXpXq() {
    Thread[] threads = new Thread[2];
    threads[0] = new Thread() {
      @Override
      public void run() {
        dxp = solverAdapter.getXp(cuu, p);
      }
    };

    threads[1] = new Thread() {
      @Override
      public void run() {
        dxq = solverAdapter.getXq(cuu, q);
      }
    };

    try {
      for (int i = 0; i < 2; i++) {
        threads[i].start();
      }
      for (int i = 0; i < 2; i++) {
        threads[i].join();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

  }
  
  /**
   * Evaluates XP and XQ.
   **/
  protected void getXpAndXqAndXpTv() {
      IVector permutation = new IVector(this.cuu.getNumRow());
      this.cuu.ludOwr(permutation);
      dxp = new IVector(this.cuu.getNumRow());
      dxq = new IVector(this.cuu.getNumRow());
      dxptv = new IVector(this.cuu.getNumRow());
      dxp.ludBackSolve(this.cuu, p, permutation);
      dxq.ludBackSolve(this.cuu, q, permutation);
      dxptv.ludBackSolve(this.cuu, propLoadTv, permutation);
  }

  @Override
  public IVector getXp() {
    dxp = this.solverAdapter.getXp(this.cuu, this.p);
    return dxp;
  }

  @Override
  public IVector getXq() throws Exception {
    dxq = this.solverAdapter.getXq(this.cuu, this.q);
    return dxq;
  }

  public void assignStepState(double lambda, double lambdaTv) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    relativeDxpTv = dxptv.sub2(previousDxptv);
    dx.add(relativeDxpTv.scale2(lambdaTv));
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));    
    loadFactorTotal += lambda;
  }
  
  public void removeTempVarDx() {
    x.sub(dxptv);
    assembler.setXu(x);
  }  
  
  
  public void assignStepState(double lambda, IVector p) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    loadFactorTotal += lambda;
  }

  @Override
  public boolean getConvergence() {
    return convResult;
  }

  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, r.add2(rterm)) && conv.checkConvergence(deltaTempVarLoading, rterm);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, r.add2(rterm)) && conv.checkConvergence(deltaTempVarLoading, rterm) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
  }
  
  public boolean checkLoadConvergence(IVector dF, IVector f) {
    Convergence conv = new Convergence(tolerance);
      return conv.checkConvergence(dF, f);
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

  @Override
  public IVector getDxp() {
    return dxp;
  }

  /**
   * Sets dxp.
   * @param dxp the dxp to set
   */
  public void setDxp(IVector dxp) {
    this.dxp = dxp;
  }

  @Override
  public IVector getDxq() {
    return dxq;
  }

  /**
   * Sets dxq.
   * @param dxq the dxq to set
   */
  public void setDxq(IVector dxq) {
    this.dxq = dxq;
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
  public LinearEquationSystems getLes() {
    return new LinearEquationSystems();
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
    return solverAdapter;
  }

  @Override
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

  @Override
  public void resetStep() {
    this.currentIteration = 0;
    this.loadFactorTotal = 0.0;
    this.initialLoadFactor = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
    this.stepCount = 0;
  }

  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.loadCombination = loadCombination;
  }

  @Override
  public void assignStepState(double lambda) {
    // TODO Auto-generated method stub
    
  }
}