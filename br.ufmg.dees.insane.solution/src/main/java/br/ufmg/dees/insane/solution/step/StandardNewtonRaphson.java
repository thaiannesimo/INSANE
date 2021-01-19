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
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

/**
 * A class defining a Standard Newton-Raphson.
 * 
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since March 2005, last modified August 2012
 */
public class StandardNewtonRaphson extends Observable implements Step, Cloneable, Serializable {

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
  protected IVector dxq;
  protected IVector p;
  protected IVector r;
  protected IVector constantLoad;
  protected IMatrix cuu;
  protected IVector f;
  protected IVector q;
  protected double loadFactorTotal;
  protected double initialLoadFactor;
  protected int numEq;
  protected double tolerance;
  protected IterativeStrategy is;
  protected boolean convResult;
  protected byte convType;
  protected byte equilibriumType = 1;
  protected int label;

  protected ToleranceControl toleranceControl = new ToleranceControl();
  protected SolverAdapter solverAdapter;
  protected double loadFactorMultiplier;

  protected int stepCount = 0;

  protected double conditionNumber;

  /**
   * Constructor method.
   */
  public StandardNewtonRaphson() {
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  /**
   * Constructor method.
   * 
   * @param numMaxIterations
   *          numMaxIterations
   * @param tolerance
   *          tolerance
   * @param convType
   *          convType
   */
  public StandardNewtonRaphson(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    loadFactorMultiplier = 1.0;
  }

  @Override
  public void execute() throws Exception {
    int tempCount = 1;

    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++) {
      System.out.print(".");

      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }

      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }
      
      double scn = cuu.getScaledConditionNumberMatrixByEigenValues();
      this.setConditionNumber(scn);

       this.getXPXQ();
//      this.getXPandXQ();

      double lf;
      if (currentIteration == 1) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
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
        if (tempCount == 50) {
          tempCount = 0;
          System.out.println("\nStep = " + stepCount + "; Iter. = " + currentIteration + "; Error = " + currentError);
        }
        currentIteration++;
        tempCount++;
      } else {
        System.out.println("\nStep " + stepCount + " converged after " + currentIteration + " iter."
            + "\nLoad factor incr = " + (this.loadFactorTotal - this.initialLoadFactor) + "\nTotal load factor = "
            + this.loadFactorTotal + "\n");
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        
        //Attempt to get SIFs; under revision
        
//        if (this.assembler.getModel().isSifsComputationOn()) {
//            // SIF by JIntegral
//            IPoint3d crackTipPoint = new IPoint3d();
//            crackTipPoint.setX(this.assembler.getModel().getCrackTipPoint().getX());
//            crackTipPoint.setY(this.assembler.getModel().getCrackTipPoint().getY());
//            crackTipPoint.setZ(this.assembler.getModel().getCrackTipPoint().getZ());
//            double integRadius = 2.0;
//            LefmCrackGrowthByGfem sif = new LefmCrackGrowthByGfem();
//            sif.setFractureMode(4);
//            sif.setIntegralRadiusMultiplier(integRadius);
//            sif.setModel(this.assembler.getModel());
//            sif.getCrackPropagationStatus(crackTipPoint, this.assembler.getModel().getTheta0(), 2);
//          }

        // Computing condition number in G/XFEM Analysis

//        double scn = cuu.getScaledConditionNumberMatrixByEigenValues();
//        this.setConditionNumber(scn);
        return;
      }
    }
  }

  /** Evaluates XP and XQ. */
  protected void getXPXQ() {
    Thread[] threads = new Thread[2];
    threads[0] = new Thread() {
      @Override
      public void run() {
        dxp = solverAdapter.getXP(cuu, p);
      }
    };

    threads[1] = new Thread() {
      @Override
      public void run() {
        dxq = solverAdapter.getXQ(cuu, q);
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

  /** Evaluates XP and XQ. */
  protected void getXPandXQ() {
    if (cuu instanceof SkylineMatrix) { // LDL^T with skyline storage
      IVector x = new IVector(p);
      dxp = ((SkylineMatrix) this.cuu).ldltSolver(x, 3);
      x = new IVector(q);
      dxq = ((SkylineMatrix) this.cuu).ldltSolver(x, 2);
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
      dxp = new IVector(n);
      dxq = new IVector(n);
      for (int i = 0; i < n; i++) {
        dxp.setElement(i, x[i]);
        dxq.setElement(i, x[n + i]);
      }
    } else if (cuu instanceof SparseMatrix) { // Sparse solver
      double[] w = new double[p.getSize()];
      if (assembler instanceof GFemAssembler) {
        w = ((SparseMatrix) cuu).babuskaSparseSolver(p.getVector(), w);
        this.setConditionNumber(((SparseMatrix) cuu).getScaledConditionNumber());
      } else {
        w = ((SparseMatrix) cuu).sparseSolver(p.getVector(), w);
      }
      dxp = new IVector(w);
      if (assembler instanceof GFemAssembler) {
        w = ((SparseMatrix) cuu).babuskaSparseSolver(q.getVector(), w);
      } else {
        w = ((SparseMatrix) cuu).sparseSolver(q.getVector(), w);
      }
      dxq = new IVector(w);
    } else if (assembler instanceof GFemAssembler) { // Babuska Method with
                                                     // Crout whithout
                                                     // preconditioner
      dxp = this.solverAdapter.getXP(this.cuu, this.p);
      dxq = this.solverAdapter.getXQ(this.cuu, this.q);

    } else { // LU with pivoting : the LU decomposition overwrites cuu
      IVector permutation = new IVector(this.cuu.getNumRow());
      this.cuu.ludOwr(permutation);
      dxp = new IVector(this.cuu.getNumRow());
      dxq = new IVector(this.cuu.getNumRow());
      dxp.ludBackSolve(this.cuu, p, permutation);
      dxq.ludBackSolve(this.cuu, q, permutation);
    }
  }

  @Override
  public IVector getXP() {
    dxp = this.solverAdapter.getXP(this.cuu, this.p);
    return dxp;
  }

  @Override
  public IVector getXQ() throws Exception {
    dxq = this.solverAdapter.getXQ(this.cuu, this.q);
    return dxq;
  }

  @Override
  public void assignStepState(double lambda) {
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
   * @param initialX
   *          the initialX to set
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
   * @param x
   *          the x to set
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
   * @param dx
   *          the dx to set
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
   * @param dxp
   *          the dxp to set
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
   * @param dxq
   *          the dxq to set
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
   * @param p
   *          the p to set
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
   * @param r
   *          the r to set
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
   * @param cuu
   *          the cuu to set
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
   * @param f
   *          the f to set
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
   * @param unbalancedForce
   *          the unbalancedForce to set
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
   * @param numEq
   *          the numEq to set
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
   * @param is
   *          the is to set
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
   * @param convResult
   *          the convResult to set
   */
  public void setConvResult(boolean convResult) {
    this.convResult = convResult;
  }

  /**
   * @param currentIteration
   *          the currentIteration to set
   */
  public void setCurrentIteration(int currentIteration) {
    this.currentIteration = currentIteration;
  }

  /**
   * @param currentError
   *          the currentError to set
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
  public LinearEquationSystems getLES() {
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
   * @param toleranceControl
   *          the toleranceControl to set
   */
  public void setToleranceControl(ToleranceControl toleranceControl) {
    this.toleranceControl = toleranceControl;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.step.Step#getEquilibriumType()
   * @return byte
   */
  public byte getEquilibriumType() {
    return equilibriumType;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.step.Step#setEquilibriumType(byte)
   * @param eqlType
   *          byte.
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
   * @param solverAdapter
   *          solverAdapter.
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

  @Override
  public double getConditionNumber() {
    return this.conditionNumber;
  }

  @Override
  public void setConditionNumber(double cN) {
    this.conditionNumber = cN;

  }

}
