package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.solveradapter.SolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.Serializable;
import java.util.Observable;

public class StandardNewtonRaphsonGLLarissa extends Observable implements Step, Cloneable, Serializable {

  private static final long serialVersionUID = 1L;

  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;

  protected Assembler assembler;
  protected int numMaxIterations;
  protected int currentIteration;
  protected double currentError;
  protected IVector dx;
  protected IVector dxGfem;
  protected IVector x;
  protected IVector xGfem;
  protected IVector initialX;
  protected IVector initialXGfem;
  protected IVector dxp;
  protected IVector dxpGfem;
  protected IVector dxq;
  protected IVector dxqGfem;
  protected IVector p;
  protected IVector r;
  protected IVector rPhysical;
  protected IVector constantLoad;
  protected IMatrix cuu;
  protected IVector f;
  protected IVector fPhysical;
  protected IVector q;
  protected IVector qPhysical;
  protected double loadFactorTotal;
  protected double initialLoadFactor;
  protected int numEq;
  protected double tolerance;
  protected IterativeStrategy is;
  protected boolean convResult;
  protected byte convType;
  protected byte equilibriumType = 1;
  protected int label;

  protected Solution localSolver;
  protected GlobalSetuper globalSetuper;

  protected ToleranceControl toleranceControl = new ToleranceControl();
  protected SolverAdapter solverAdapter;
  protected double loadFactorMultiplier;

  protected int stepCount = 0;

  /**
   * Constructor method.
   */
  public StandardNewtonRaphsonGLLarissa() {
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
  public StandardNewtonRaphsonGLLarissa(int numMaxIterations, double tolerance, byte convType) {
    this.numMaxIterations = numMaxIterations;
    this.tolerance = tolerance;
    this.convType = convType;
    this.loadFactorTotal = 0.0;
    this.convResult = false;
    this.loadFactorMultiplier = 1.0;
  }

  public void execute() throws Exception {
    int tempCount = 1;

    xGfem = assembler.getXu();
    initialXGfem = xGfem;
    dxGfem = new IVector(xGfem.getSize());
    dxpGfem = new IVector(xGfem.getSize());
    dxqGfem = new IVector(xGfem.getSize());

    x = ((GlobalSetuperGfem2) globalSetuper).getPhysicalVector(xGfem);
    initialX = x;
    dx = new IVector(x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());
    // rPhysical = transformar utilizando o método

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

      this.getXp();
      this.getXq();
      //this.getXpAndXq();
      dxp = new IVector(((GlobalSetuperGfem2) globalSetuper).getPhysicalVector(dxpGfem));
      dxq = new IVector(((GlobalSetuperGfem2) globalSetuper).getPhysicalVector(dxqGfem));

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
      // this.fPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(this.f);

      q.sub(r, this.f);
      // this.qPhysical = ((MfreeAssembler) this.assembler).getPhysicalVector(this.q);

      // System.out.println("Iteracao" + currentIteration + "\n");
      // System.out.println("Fator de carga" + loadFactorTotal + "\n");
      // System.out.println("Displacements global xGfem: \n" + this.xGfem + "\n");
      // System.out.println("Displacements global x: \n" + this.x + "\n");
      // Resolver o problema local
      // localSolver.execute();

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
        System.out.println("Displacements: \n" + this.initialX);
        // System.out.println("No 6: = " + this.initialX.getElement(8) +
        // this.initialX.getElement(9));
        // System.out.println("No 7: = " + this.initialX.getElement(10) +
        // this.initialX.getElement(11));
        // System.out.println("No 153: = " + this.initialX.getElement(245) +
        // this.initialX.getElement(246));
        // System.out.println("No 154: = " + this.initialX.getElement(247) +
        // this.initialX.getElement(248));
        // System.out.println("No 155: = " + this.initialX.getElement(249) +
        // this.initialX.getElement(250));
        // System.out.println("No 156: = " + this.initialX.getElement(251) +
        // this.initialX.getElement(252));
        // System.out.println("No 101: = " + this.initialX.getElement(141) +
        // this.initialX.getElement(142));
        // System.out.println("No 102: = " + this.initialX.getElement(143) +
        // this.initialX.getElement(144));
        // System.out.println("No 103: = " + this.initialX.getElement(145) +
        // this.initialX.getElement(146));
        // System.out.println("No 110: = " + this.initialX.getElement(159) +
        // this.initialX.getElement(160));
        // System.out.println("No 111: = " + this.initialX.getElement(161) +
        // this.initialX.getElement(162));
        // System.out.println("No 112: = " + this.initialX.getElement(163) +
        // this.initialX.getElement(164));
        // Painel 48 elm
        // System.out.println("No 25: = " + this.initialX.getElement(48) +
        // this.initialX.getElement(49));
        // System.out.println("No 26: = " + this.initialX.getElement(50) +
        // this.initialX.getElement(51));
        // Resolver o problema local

        // Creating the load for the local model
//        FemLoading load = new FemLoading();
//        load.setLabel("L1");
//        DoublePointValues dpv1 = new DoublePointValues();
//        dpv1.addPointValue(0.0);
//        dpv1.addPointValue(-400 * (this.loadFactorTotal));
//        // Setar no nó correto
//        load.setNodalValues(this.localSolver.getAssembler().getModel().getNode("61"), dpv1);
//        load.setNodalValues(this.localSolver.getAssembler().getModel().getNode("78"), dpv1);
//        //load.setNodalValues(this.localSolver.getAssembler().getModel().getNode("27"), dpv1);
//        //load.setNodalValues(this.localSolver.getAssembler().getModel().getNode("6"), dpv1);
//        this.localSolver.getAssembler().getModel().add(load);
//        ScalarFunction sf = new ConstantFunction();
//        sf.setLabel("sf");
//        sf.setAmplitude(1.0);
//        LoadCase lcase = new LoadCase();
//        lcase.setLabel(load.getLabel());
//        lcase.setScalarFunction(sf);
//        lcase.setIsIncremental(false);
//        LoadCombination lcomb = new LoadCombination();
//        lcomb.setLabel("lcomb");
//        lcomb.add(lcase);
//        this.localSolver.getAssembler().getModel().add(load);
//        this.localSolver.getAssembler().getModel().add(lcomb);

        localSolver.execute();

        return;
      }
    }

  }

  public IVector getXp() {
    dxpGfem = this.solverAdapter.getXp(this.cuu, this.p);
    return dxpGfem;
  }

  public IVector getXq() throws Exception {
    dxqGfem = this.solverAdapter.getXq(this.cuu, this.q);
    return dxqGfem;
  }

  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dxGfem.add(dxpGfem.scale2(lambda), dxqGfem);
    xGfem.add(dxGfem);
    r.add(p.scale2(lambda));
    // Nao posso chamar esse metodo
    // rPhysical = new IVector(((GlobalSetuperGfem) globalSetuper).getPhysicalVector(r));
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    IVector dx2 = new IVector(((GlobalSetuperGfem2) globalSetuper).getPhysicalVector(dxGfem));
    IVector x2 = new IVector(((GlobalSetuperGfem2) globalSetuper).getPhysicalVector(xGfem));
    assembler.setXu(xGfem);
    loadFactorTotal += lambda;
  }

  public boolean getConvergence() {
    return convResult;
  }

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

  public IVector getDxGfem() {
    return dxGfem;
  }

  public void setDxGfem(IVector dxGfem) {
    this.dxGfem = dxGfem;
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

  public IVector getDxpGfem() {
    return dxpGfem;
  }

  public void setDxpGfem(IVector dxpGfem) {
    this.dxpGfem = dxpGfem;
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

  public IVector getDxqGfem() {
    return dxqGfem;
  }

  public void setDxqGfem(IVector dxqGfem) {
    this.dxqGfem = dxqGfem;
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

  public IVector getrPhysical() {
    return rPhysical;
  }

  public void setrPhysical(IVector rPhysical) {
    this.rPhysical = rPhysical;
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

  public IVector getfPhysical() {
    return fPhysical;
  }

  public void setfPhysical(IVector fPhysical) {
    this.fPhysical = fPhysical;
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

  public IVector getqPhysical() {
    return qPhysical;
  }

  public void setqPhysical(IVector qPhysical) {
    this.qPhysical = qPhysical;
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
    // assembler.init();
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

  public GlobalSetuper getGlobalSetuper() {
    return globalSetuper;
  }

  public void setGlobalSetuper(GlobalSetuper globalSetuper) {
    this.globalSetuper = globalSetuper;
  }

  public Solution getLocalSolver() {
    return localSolver;
  }

  public void setLocalSolver(Solution localSolver) {
    this.localSolver = localSolver;
  }
  
  /**
   * Evaluates XP and XQ.
   **/
  protected void getXpAndXq() {
       // LU with pivoting : the LU decomposition overwrites cuu
      IVector permutation = new IVector(this.cuu.getNumRow());
      this.cuu.ludOwr(permutation);
      dxpGfem = new IVector(this.cuu.getNumRow());
      dxqGfem = new IVector(this.cuu.getNumRow());
      dxpGfem.ludBackSolve(this.cuu, p, permutation);
      dxqGfem.ludBackSolve(this.cuu, q, permutation);
  }

  @Override
  public void setSolverType(SolverType solverType) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public SolverType getSolverType() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public double getConditionNumber() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setConditionNumber(double cN) {
    // TODO Auto-generated method stub
    
  }

}
