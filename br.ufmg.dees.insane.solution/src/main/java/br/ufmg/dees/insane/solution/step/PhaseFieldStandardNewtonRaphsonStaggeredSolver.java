package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ListIterator;
import br.ufmg.dees.insane.assembler.FemAssembler;


/**
 * This class calculates a step using the standard newton raphson method, for a phase field staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldStandardNewtonRaphsonStaggeredSolver extends StandardNewtonRaphson {

  protected IVector xFi;
  protected IVector initialXFi;
  protected IVector dxFi;
  protected IVector fFi;
  protected int currentIterationFi;
  protected int dpIterations;
  protected int pfIterations;
  protected int currentGlobalIteration;
  protected IMatrix cuuFi;
  protected boolean convResultDisp;
  protected boolean convResultFi;
  protected boolean bothConvergence;
  protected double globalTolerance;
  

  public PhaseFieldStandardNewtonRaphsonStaggeredSolver() {
	  this.globalTolerance = -1;
	  PhaseFieldStaggeredConstitutiveModel.historicSolver = true;
  }

/**
   * This method initializes the variables that will be used in execute method.
   */
  public void init() throws Exception{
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
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;
    
    
    if (globalTolerance == -1) {
    	globalTolerance = tolerance;    	
    }
  }
  
  /**
   * This method set the variables to the state before applying the predictor, i.e. desbalances the system. 
   * @throws Exception
   */
  public void setPredictorState() throws Exception {

    setCuu();

    this.getXpAndXq();
    
    is.setIterationCounter(currentIteration);
    double lf;

      if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
        lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
      } else {
        lf = is.getPredictor();
      }
    
    this.assignStepState(lf);
    
    //compute Q
    this.residue();
  }
  
  /**
   * This method converges the displacements variables.
   * @throws Exception
   */
  public void convergeDisplacements() throws Exception {
    currentIteration = 1;
    for (int j = 0; j < numMaxIterations; j++) {

      setDispConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers("DisplacementIteration");
      if (convResultDisp) {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        return;
      } else {
        currentIteration++;

        if (toleranceControl.isControled()) {
          tolerance = toleranceControl.getTolerance(tolerance, j);
        }

        setCuu();

        this.getXpAndXq();

        is.setIterationCounter(currentIteration);
        double lf = is.getCorrector();

        this.assignStepState(lf);

        // compute Q
        this.residue();

      }
    }

  }
  
  /**
   * Sets the stiffness matrix
   * @throws Exception 
   */
  public void setCuu() throws Exception {
    if (equilibriumType == (byte) 1) {
      this.cuu = assembler.getIncrementalCuu();
    } else if (equilibriumType == (byte) 2) {
      this.cuu = assembler.getTotalCuu();
    } else if (equilibriumType == (byte) 3) {
      this.cuu = assembler.getCuu();
    } else {
      this.cuu = assembler.getIncrementalCuu();
    }
  }
  
  /**Computes the unbalanced Forces
   * @throws Exception
   */
  @Override
  public void residue() throws Exception {
    callSimulationManager();
    
    this.f = assembler.getFp();
    q.sub(r, this.f);
  }
  
  protected void callSimulationManager() {
    //RVE analysis for multiscale models
    this.hasChanged();
    this.setChanged();
    this.notifyObservers("DisplacementResidue");
  }
  
  protected void callSimulationManagerPf() {
    //RVE analysis for multiscale models
    this.hasChanged();
    this.setChanged();
    this.notifyObservers("PhaseFieldResidue");
  }
  
  protected void writeModel() {
    //RVE analysis for multiscale models
    this.hasChanged();
    this.setChanged();
    this.notifyObservers("WriteModel");
  }
  
  /**
   * This method converges the phase-field variables.
   * @throws Exception
   */
  public void convergePhaseField() throws Exception {
    currentIterationFi = 1;
    for (int i = 0; i < numMaxIterations; i++) {

      // iterations phase field
      xFi = ((PhaseFieldAssembler) assembler).getXufi();
      initialXFi = xFi;
      dxFi = new IVector(xFi.getSize());
      fFi = new IVector(xFi.getSize());
      
      //callSimulationManager();
      fFi = ((PhaseFieldAssembler) assembler).getPfFp();
      cuuFi = ((PhaseFieldAssembler) assembler).getPfIncrementalCuu();

      // calculating dxFi
      this.getDxFi();

      xFi.add(dxFi);
      ((PhaseFieldAssembler) assembler).setXufi(xFi);
      this.setFiConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers("PhaseFieldIteration");
      if (!convResultFi) {
        currentIterationFi++;
        callSimulationManagerPf();
      } else {
        this.initialXFi = this.xFi;
        break;
      }
    }
  }

  @Override
  public void execute() throws Exception {
    System.out.println("Solving model: " + this.getAssembler().getModel().getLabel());
    this.init();
    this.setPredictorState();
    currentGlobalIteration = 1;
    dpIterations = 0;
    pfIterations = 0;
    
    for (int i = 0; i < numMaxIterations; i++) {
          
      //Converge displacement
      this.convergeDisplacements();
      if (!convResultDisp) {
        convResult = false;
        break;
      }
      dpIterations = dpIterations + currentIteration;
      
      //Converge phase-field
      this.convergePhaseField();
      if (!convResultFi) {
        convResult = false;
        break;
      }
      pfIterations = pfIterations + currentIterationFi;
      
      //Verify the global convergence
      this.residue();
      this.getXpAndXq();
      this.assignStepState(is.getCorrector());
      this.setBothConvergence();
      if (!bothConvergence) {
        currentGlobalIteration++;
      }
      
      if(bothConvergence) {
        this.hasChanged();
        this.setChanged();
        this.notifyObservers("VerifyMicro");
      }
      
      if (bothConvergence) {
        convResult = true;
        this.hasChanged();
        this.setChanged();
        this.notifyObservers("StepConverged");
        return;
      }
    }
    if (!bothConvergence) {
      currentGlobalIteration++;
      convResult = false;
    }
  }
  
 

  /**
   * Calculates the increment of phase-field.
   */
  protected void getDxFi() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    sel.setSystem(cuuFi, fFi);
    sel.solveEquations();
    dxFi = sel.getXVector();
  }
  
  public void setDispConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResultDisp = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResultDisp = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResultDisp = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
    
    if(Double.isNaN(this.currentError)) {
      System.out.println("Dp - Error returned as NaN");
      System.out.println("dx = " + dx.toString());
      System.out.println("x = " + x.toString());
      System.out.println("q = " + q.toString());
      System.out.println("r = " + r.toString());
      System.out.println("cuu = " + cuu.toString());
      System.out.println("model = " + this.assembler.getModel().getLabel());
      writeModel();
      System.exit(-1);
    }
    
    //DecimalFormat fmt = new DecimalFormat();
    //DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    //fsym.setDecimalSeparator('.');
    //fmt.setDecimalFormatSymbols(fsym);
    //fmt.applyPattern("0.0000E00");
    //System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + ", Disp. Ite. = " + currentIteration + ", Disp. Error = " + fmt.format(conv.getError()));
  }

  /**
   * Sets the convergence of phase-field
   */
  public void setFiConvergence() {
    Convergence conv = new Convergence(tolerance);
    convResultFi = conv.checkConvergence(dxFi, xFi);
    
    if(Double.isNaN(conv.getError())) {
      System.out.println("Pf - Error returned as NaN");
      System.out.println("dxFi = " + dxFi.toString());
      System.out.println("xFi = " + xFi.toString());
//      System.out.println("cuuFi = " + cuuFi.toString());
      System.out.println("model = " + this.assembler.getModel().getLabel());
      writeModel();
      System.exit(-1);
    }
    
    //DecimalFormat fmt = new DecimalFormat();
    //DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    //fsym.setDecimalSeparator('.');
    //fmt.setDecimalFormatSymbols(fsym);
    //fmt.applyPattern("0.0000E00");
    //System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + ", PF Ite.    = " + currentIterationFi + ", PF. Error = " + fmt.format(conv.getError()));
  }
  
  /**
   * Sets the global convergence.
   */
  public void setBothConvergence() {
    Convergence conv = new Convergence(globalTolerance);
    if (convType == FORCE) {
      bothConvergence = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
        bothConvergence = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      bothConvergence = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    } else {
      bothConvergence = false;
    }
    
    //DecimalFormat fmt = new DecimalFormat();
    //DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    //fsym.setDecimalSeparator('.');
    //fmt.setDecimalFormatSymbols(fsym);
    //fmt.applyPattern("0.0000E00");
    //System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + ", G. Error = " + fmt.format(conv.getError()));
  }

  /**
   * Sets the initial vector with values of PF.
   * @param initialXFi PF initial vector.
   */
  public void setInitialXFi(IVector initialXFi) {
    this.initialXFi = initialXFi;
  }

  /**
   * Get the current iteration in PF iterations.
   * @return Current PF iteration.
   */
  public int getCurrentIterationFi() {
    return currentIterationFi;
  }
  
  /**
   * Get the number of total PF iterations in each step.
   * @return PF iterations per step.
   */
  public int getTotalIterationsFi() {
    return pfIterations;
  }
  
  /**
   * Get the number of total DP iterations in each step.
   * @return DP iterations per step.
   */
  public int getTotalIterationsDp() {
    return dpIterations;
  }

  /**
   * Set the current iteration in PF iterations.
   * @param currentIterationFi Current PF iteration.
   */
  public void setCurrentIterationFi(int currentIterationFi) {
    this.currentIterationFi = currentIterationFi;
  }

  /**
   * Get the current global iteration.
   * @return current global iteration.
   */
  public int getCurrentGlobalIteration() {
    return currentGlobalIteration;
  }

  /**
   * Sets the current global iteration.
   * @param currentGlobalIteration Current global iteration.
   */
  public void setCurrentGlobalIteration(int currentGlobalIteration) {
    this.currentGlobalIteration = currentGlobalIteration;
  }
  
  /**
   * The initial vector with values of PF.
   * @return PF initial vector.
   */
  public IVector getInitialXFi() {
    return initialXFi;
  }
  
  /**
   * The global tolerance.
   * @return A double with the global tolerance value.
   */
  public double getGlobalTolerance() {
	return globalTolerance;
  }
  
  /**
   * Sets the global tolerance.
   * @param globalTolerance Global tolerance value.
   */
  public void setGlobalTolerance(double globalTolerance) {
	this.globalTolerance = globalTolerance;
  }
  
  /**
   * Verify if the displacement converged.
   * @return boolean
   */
  public boolean isConvResultDisp() {
    return convResultDisp;
  }

  public IVector getfFi() {
    return fFi;
  }
  
  public boolean getBothConvergence() {
    return bothConvergence;
  }
  
  public void setBothConvergence(boolean convResult) {
    this.bothConvergence = convResult;
  }
  
}
