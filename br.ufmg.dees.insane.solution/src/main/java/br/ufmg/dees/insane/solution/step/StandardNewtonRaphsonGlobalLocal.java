package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategyAdapter;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.notifications.EventNotifier;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.notifications.SetUpGlobalProblemEvent;
import br.ufmg.dees.insane.util.notifications.SetUpLocalProblemEvent;
import br.ufmg.dees.insane.util.notifications.SolveLocalProblemEvent;

import java.io.Serializable;

public class StandardNewtonRaphsonGlobalLocal extends StandardNewtonRaphson implements Step, Cloneable, Serializable {

  // # BEGIN ATTRIBUTES #
  private static final long serialVersionUID = 1L;
  
  protected IterativeStrategy is;

  /** Key which indicates the need to generate a local problem. */
  private boolean thereIsLocalProblem = false;

  /** TEMPORARY attribute. Just a simple switch. */
  private boolean justOneLocal = true;

  /** Instance who mail events to the classes who listen to this one. */
  private EventNotifier eventNotifier = new EventNotifier(this);
  // # END ATTRIBUTES #

  /**
   * Constructor method.
   */
  public StandardNewtonRaphsonGlobalLocal() {
    this.loadFactorTotal = 0.0;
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
  public StandardNewtonRaphsonGlobalLocal(int numMaxIterations, double tolerance, byte convType) {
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

    // Initializing vectors (state unknown)
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());

    // Initializing vectors (dual variable)
    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    // Filtering the solver based on the type of assembler
    solverAdapter.setAssembler(assembler);
    solverAdapter.initIterationSolverVariables();

    // Requesting set-up of global and local problems
    if (this.justOneLocal) { // "MUDAR ISSO" - HM
      if (this.thereIsLocalProblem) {
        this.setUpLocalProblem();
        this.setUpGlobalProblem(); // "MAPEAMENTO DE DEG. OCORRE AQUI"
        // "NOVO NUMBEREQUATIONS (NAO PODE SER INIT)"
        // "AUMENTAR VETOR X" - HM
      }
    }

    // Some counting indices
    stepCount++;
    currentIteration = 1;

    // Begin iterations
    for (int j = 0; j < numMaxIterations; j++) {
      System.out.print(".");

      // The tolerance
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }

      // Getting the 'stiffness'
      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }

      // Getting X due to P and X due to Q
      // this.getXPXQ();
      this.getXpAndXq();

      // Getting load factor (whether it is from predictor or from corrector)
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

      // Updating variables
      this.assignStepState(lf);

      // Getting internal forces
      this.f = assembler.getFp();

      // Solving the local problem(s)
      if (this.thereIsLocalProblem) {
        this.solveLocalProblem();
      }

      // Computing the residue (e.g.: 'unbalanced forces')
      q.sub(r, this.f);
      setConvergence();

      // Send message to observers
      this.update();

      // Checking convergence
      if (!convResult) {
        // If did not converge, new iteration
        if (tempCount == 50) {
          tempCount = 0;
          System.out.println("\nStep = " + stepCount + "; Iter. = " + currentIteration + "; Error = " + currentError);
        }
        currentIteration++;
        tempCount++;
      } else {
        // If everything is in balance, store the current pair (x,lf) and return
        System.out.println("\nStep " + stepCount + " converged after " + currentIteration + " iter."
            + "\nLoad factor incr = " + (this.loadFactorTotal - this.initialLoadFactor) + "\nTotal load factor = "
            + this.loadFactorTotal + "\n");
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        // Switching keys! TEST!
        thereIsLocalProblem = true;
        justOneLocal = false;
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
  protected void getXpAndXq() {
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
  public IVector getXp() {
    dxp = this.solverAdapter.getXp(this.cuu, this.p);
    return dxp;
  }

  @Override
  public IVector getXq() throws Exception {
    dxq = this.solverAdapter.getXq(this.cuu, this.q);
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
  
  /**
   * This method sends a message to the simulation manager asking it to
   * create/configure a local problem. The manager will then delegate the task
   * to the responsible instance.
   */
  private void setUpLocalProblem() {
    SetUpLocalProblemEvent event = new SetUpLocalProblemEvent(this, SetUpLocalProblemEvent.SETUP_LOCAL_PROBLEM, null,
        null);
    eventNotifier.firePropertyChange(event);
  }

  /**
   * This method sends a message to the simulation manager asking it to
   * configure the global problem. The manager will then delegate the task to
   * the responsible instance.
   */
  private void setUpGlobalProblem() {
    SetUpGlobalProblemEvent event = new SetUpGlobalProblemEvent(this, SetUpGlobalProblemEvent.SETUP_GLOBAL_PROBLEM,
        null, null);
    eventNotifier.firePropertyChange(event);
  }

  /**
   * This method sends a message to the simulation manager asking it to solve
   * the local problem. The manager will then delegate the task to the
   * responsible instance.
   */
  private void solveLocalProblem() {
    SolveLocalProblemEvent event = new SolveLocalProblemEvent(this, SolveLocalProblemEvent.SOLVE_LOCAL_PROBLEM, null,
        null);
    eventNotifier.firePropertyChange(event);
  }

  @Override
  public void update() {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(OutputEvent.CURRENT_SOLUTION); // add arg - HM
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
   * 
   * @return the initialX
   */
  public IVector getInitialX() {
    return initialX;
  }

  /**
   * Sets the initialX.
   * 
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
   * 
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
   * 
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
   * 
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
   * 
   * @param dxq the dxq to set
   */
  public void setDxq(IVector dxq) {
    this.dxq = dxq;
  }

  /**
   * Returns the p.
   * 
   * @return the p
   */
  public IVector getP() {
    return p;
  }

  /**
   * Sets the p.
   * 
   * @param p the p to set
   */
  public void setP(IVector p) {
    this.p = p;
  }

  /**
   * Returns the r.
   * 
   * @return the r
   */
  public IVector getR() {
    return r;
  }

  /**
   * Sets the r.
   * 
   * @param r the r to set
   */
  public void setR(IVector r) {
    this.r = r;
  }

  /**
   * Returns the cuu.
   * 
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * Sets the cuu.
   * 
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
  }

  /**
   * Returns the f.
   * 
   * @return the f
   */
  public IVector getF() {
    return f;
  }

  /**
   * Sets the f.
   * 
   * @param f the f to set
   */
  public void setF(IVector f) {
    this.f = f;
  }

  /**
   * Returns the unbalancedForce.
   * 
   * @return the unbalancedForce
   */
  public IVector getQ() {
    return q;
  }

  /**
   * Sets the unbalancedForce.
   * 
   * @param unbalancedForce the unbalancedForce to set
   */
  public void setQ(IVector unbalancedForce) {
    this.q = unbalancedForce;
  }

  /**
   * Returns the numEq.
   * 
   * @return the numEq
   */
  public int getNumEq() {
    return numEq;
  }

  /**
   * Sets the numEq.
   * 
   * @param numEq the numEq to set
   */
  public void setNumEq(int numEq) {
    this.numEq = numEq;
  }

  /**
   * Returns the is.
   * 
   * @return the is
   */
  public IterativeStrategy getIs() {
    return is;
  }

  /**
   * Sets the is.
   * 
   * @param is the is to set
   */
  public void setIs(IterativeStrategy is) {
    this.is = is;
  }

  /**
   * Returns the convResult.
   * 
   * @return the convResult
   */
  public boolean isConvResult() {
    return convResult;
  }

  /**
   * Sets the convResult.
   * 
   * @param convResult the convResult to set
   */
  public void setConvResult(boolean convResult) {
    this.convResult = convResult;
  }

  /**
   * Sets CurrentIteration.
   * 
   * @param currentIteration the currentIteration to set
   */
  public void setCurrentIteration(int currentIteration) {
    this.currentIteration = currentIteration;
  }

  /**
   * Sets CurrentError.
   * 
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

  public boolean isThereLocalProblem() {
    return thereIsLocalProblem;
  }

  public void thereIsLocalProblem(boolean isThereLocalProblem) {
    this.thereIsLocalProblem = isThereLocalProblem;
  }

  public EventNotifier getEventNotifier() {
    return eventNotifier;
  }

  public void setEventNotifier(EventNotifier eventNotifier) {
    this.eventNotifier = eventNotifier;
  }

  

} // end class
