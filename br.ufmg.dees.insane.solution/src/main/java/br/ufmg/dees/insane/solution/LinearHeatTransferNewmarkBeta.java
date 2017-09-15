package br.ufmg.dees.insane.solution;

import java.util.HashMap;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.values.ValueCombination;

public class LinearHeatTransferNewmarkBeta extends ThermalDirectIntegration {


  private static final long serialVersionUID = 1L;

  /** The Beta-factor of the Newmark-Beta method*/
  private double newmarkFactor;

  /**
   * The temperature of previous integration step of this solution.
   */
  private IVector previousTemp;
  
  /**
   * A LinearEquationSystems instance to enable heatTransferSolver() to use different methods.
   */
  private final LinearEquationSystems sel = new LinearEquationSystems();

  /**
   * Initializes the solution from a map.
   * @param map map
   */
  public void setThermalEquilibriumPath(HashMap<String, Object> map) {

  }

  @Override
  public void execute() throws Exception {
    if (this.getAssembler().getSizeOfXu() != 0) {

      System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

      // Persisting initial conditions
      this.setCurrentStep(0);
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = 0.0;
      this.getAssembler().initLoading();
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
      
      this.setCuu(this.getAssembler().getCuu());      
      this.setCup(this.getAssembler().getCup());
      this.setBuu(this.getAssembler().getBuu());
      this.setBup(this.getAssembler().getBup());
         
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);

      this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), 2));
      this.previousTemp = this.getAssembler().getXu();
      this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));

      // The first step is performed out of the "for" loop in order to
      // initialize the solution
      this.getTimeVector()[1] = this.getTimeStepLength();
      this.setCurrentStep(1);

      //Mount the thermal loading for the first step
      IVector aux = new IVector(this.getAssembler().getSizeOfXu());
      aux = this.getAssembler().getNp(); //Nodal thermal forces at the first time-step
      aux.add(this.getAssembler().getEp()); //Elemental thermal forces at the first time-step
      this.getForces().setColumn(0, aux);
      
      //Reset the thermal loading
      this.getAssembler().initLoading();
      
    //Mount the thermal loading for the second step
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
      aux = this.getAssembler().getNp(); //Nodal thermal forces at the second time-step
      aux.add(this.getAssembler().getEp()); //Elemental thermal forces at the second time-step
      
      this.getForces().setColumn(1, aux);
      this.setX(this.getAssembler().getXu());

      //Solve the first iteration:
      this.transientHeatTransferSolver();
      this.getAssembler().setXu(this.getX());

      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);
      // End of the first integration step
      for (this.setCurrentStep(2); this.getCurrentStep() <= this.getNumMaxSteps(); this.setCurrentStep(this.getCurrentStep() + 1)) {
        this.getTimeVector()[0] = this.getTimeVector()[1];
        this.getTimeVector()[1] = this.getCurrentStep() * this.getTimeStepLength();

        this.getAssembler().initLoading();
        this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
        aux = this.getAssembler().getNp();
        aux.add(this.getAssembler().getEp());
        this.getForces().setColumn(0, aux);
        this.getAssembler().initLoading();
        this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
        aux = this.getAssembler().getNp();
        aux.add(this.getAssembler().getEp());
        this.getForces().setColumn(1, aux);

        this.transientHeatTransferSolver();
        this.getAssembler().setXu(this.getX());

        this.getAssembler().update();
        this.hasChanged();
        this.setChanged();
        this.notifyObservers(this);
      }
    } 
  }

  /**
   * Solves the heatTransfer problem of the driver.
   * @throws Exception An Exception can be thrown.
   */
  protected void transientHeatTransferSolver() throws Exception {
    IVector xp = this.getAssembler().getXp();
    //The thermal forces on the next step
    IVector forceVectorNextStep = new IVector(getForces().getColumn(1));
    forceVectorNextStep.scale(newmarkFactor);
    //The thermal forces on the actual step
    IVector forceVectorActualStep = new IVector(getForces().getColumn(0));
    forceVectorActualStep.scale(1.0-newmarkFactor);
    //Right hand side of the equation:
    IVector forceVector = new IVector(forceVectorActualStep);
    forceVector.add(forceVectorNextStep);

    double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];

    //Calculate the equivalent matrix K~ and force vectors f~
    IMatrix kTilde = this.ktildeUu(deltaT);
    IVector kTildeUpTimesXp = this.ktildeUp(deltaT).mul(xp);
    IVector fTildeUuTimesXu = this.ftildeUu(deltaT).mul(previousTemp);
    IVector fTildeUpTimesXp = this.ftildeUp(deltaT).mul(xp);
    
    forceVector.add(fTildeUuTimesXu);
    //TODO: this if refer to a null temperature initial state.
    //On the first iteration, the matrix fTildeUp should multiply the
    //temperature at the prescribed nodes considering the initial
    //state on these nodes, which might be different from zero.
    if (this.getCurrentStep() != 1) {
      forceVector.add(fTildeUpTimesXp);
    }
    forceVector.sub(kTildeUpTimesXp);

    //Set the linear system
    sel.setAMatrix(kTilde);
    sel.setBVector(forceVector);

    // Calculating temperatures
    // Choice of the solver:
    if (this.getSolverType() == 1) { // Cholesky method
      sel.choleskySolver(kTilde, forceVector);
      previousTemp = sel.getXVector();

    } else if (this.getSolverType() == 2) { // Crout method
      sel.croutSolver(kTilde, forceVector);
      previousTemp = sel.getXVector();

    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate Gradients method
      sel.preconditionedConjugateGradientsSolver(kTilde, forceVector);
      previousTemp = sel.getXVector();

    } else if (this.getSolverType() == 4) { // Babuska Method
      sel.babuskaSolverWithPccgDiag(kTilde, forceVector);
      previousTemp = sel.getXVector();

    } else {
      IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
      IVector p = new IVector(kTilde.getNumRow());
      kTilde.lud(lu, p);
      previousTemp.ludBackSolve(lu, forceVector, p);
    }

    this.getX().set(previousTemp); //alteracao de add pra set
  }


  /**
   * Returns the Kuu~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTilde matrix
   */
  protected IMatrix ktildeUu(double deltaT) {
    IMatrix kTilde = new IMatrix(this.getCuu());
    kTilde.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / deltaT);
    kTilde.add(aux);
    return kTilde;
  }
 
  /**
   * Returns the Kup~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTildeUp matrix
   */
  protected IMatrix ktildeUp(double deltaT) {
    IMatrix kTildeUp = new IMatrix(this.getCup());
    kTildeUp.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBup());
    aux.scale(1.0 / deltaT);
    kTildeUp.add(aux);
    return kTildeUp;
  }

  /**
   * Returns the F~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The fTilde vector
   */
  protected IMatrix ftildeUu(double deltaT) {
    IMatrix fTilde = new IMatrix(this.getBuu());
    fTilde.scale(1.0 / deltaT);
    IMatrix aux = new IMatrix(this.getCuu());
    aux.scale(1.0-newmarkFactor);
    fTilde.sub(aux);
    return fTilde;
  }  

  /**
   * Returns the Fup~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The fTildeUp vector
   */
  protected IMatrix ftildeUp(double deltaT) {
    IMatrix fTildeUp = new IMatrix(this.getBup());
    fTildeUp.scale(1.0 / deltaT);
    IMatrix aux = new IMatrix(this.getCup());
    aux.scale(1.0-newmarkFactor);
    fTildeUp.sub(aux);
    return fTildeUp;
  }  
  
  /**
   * Returns the newmarkFactor.
   * @return the newmarkFactor
   */
  public double getNewmarkFactor() {
    return newmarkFactor;
  }

  /**
   * Sets the newmarkFactor.
   * @param newmarkFactor the newmarkFactor to set
   */
  public void setNewmarkFactor(double newmarkFactor) {
    this.newmarkFactor = newmarkFactor;
  }

  @Override
  public ValueCombination getRestraintCombination() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setRestraintCombination(ValueCombination rc) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }


}
