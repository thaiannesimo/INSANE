package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.values.ValueCombination;
import java.util.HashMap;

public class LinearHeatTransferNewmarkBeta extends ThermalDirectIntegration {


  private static final long serialVersionUID = 1L;

  /**
   * The Beta-factor of the Newmark-Beta method.
   */
  private double newmarkFactor;

  /**
   * The temperature of actual integration step of this solution.
   */
  private IVector actualTemp;
  
  /**
   * The temperature of next integration step of this solution.
   */
  private IVector nextTemp;
  
  /**
   * The prescribed temperatures of actual integration step of this solution.
   */
  private IVector actualPrescTemp;
  
  /**
   * The temperature of next integration step of this solution.
   */
  private IVector nextPrescTemp;
  
  /**
   * The temperature of previous integration step of this solution.
   */
  private IVector actualUnknownFirstTimeDerivTemp;
  
  /**
   * The temperature of actual integration step of this solution.
   */
  private IVector nextUnknownFirstTimeDerivTemp;
  
  /**
   * The thermal fluxes of previous integration step of this solution.
   */
  private IVector actualFluxes;
  
  /**
   * The thermal fluxes of actual integration step of this solution.
   */
  private IVector nextFluxes;
  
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
  
  /**
   * A matrix representing a equivalent thermal stiffness.
   */
  private IMatrix ktildeUu;
  
  /**
   * A matrix representing a equivalent thermal stiffness.
   */
  private IMatrix ktildeUp;
  
  /**
   * A matrix representing a equivalent thermal stiffness.
   */
  private IMatrix ktildePu;
  
  /**
   * A matrix representing a equivalent thermal stiffness.
   */
  private IMatrix ktildePp;
  
  /**
   * A equivalent matrix witch gives a equivalent force vector.
   */
  private IMatrix ftildeUu;
  
  /**
   * A equivalent matrix witch gives a equivalent force vector.
   */
  private IMatrix ftildeUp;  

  /**
   * A equivalent matrix witch gives a equivalent force vector.
   */
  private IMatrix ftildePu;
  
  /**
   * A equivalent matrix witch gives a equivalent force vector.
   */
  private IMatrix ftildePp;  
  

  @Override
  public void execute() throws Exception {
    if (this.getAssembler().getSizeOfXu() != 0) {

      System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

      // Persisting initial conditions
      this.setCurrentStep(0);
      this.getTimeVector()[0] = 0.0; //TODO: is this line necessary?
      //Check on debug if values are already zero.
      this.getTimeVector()[1] = 0.0; //TODO: is this line necessary?
      //this.getAssembler().initLoading();
      //this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
      
      this.setCuu(this.getAssembler().getCuu());      
      this.setCup(this.getAssembler().getCup());
      this.setCpu(this.getAssembler().getCpu());
      this.setCpp(this.getAssembler().getCpp());
      this.setBuu(this.getAssembler().getBuu());
      this.setBup(this.getAssembler().getBup());
      this.setBpu(this.getAssembler().getBpu());
      this.setBpp(this.getAssembler().getBpp());
         
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);
      
      // Calculates equivalent matrices to be used during the solution process
      ktildeUu = ktildeUu(this.getTimeStepLength());
      ktildeUp = ktildeUp(this.getTimeStepLength());
      ktildePu = ktildePu(this.getTimeStepLength());
      ktildePp = ktildePp(this.getTimeStepLength());
      
      ftildeUu = ftildeUu(this.getTimeStepLength());
      ftildeUp = ftildeUp(this.getTimeStepLength());
      ftildePu = ftildePu(this.getTimeStepLength());
      ftildePp = ftildePp(this.getTimeStepLength());
      
      //Allocates memory for the auxiliary force vectors
      this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), 2));
      //Auxiliary vector for mounting the loadings on each time step
      IVector aux = new IVector(this.getAssembler().getSizeOfXu());
      
      // Initializes the initial condition
      //TODO: A null temperature distribution and null temperature variation
      //along time are being considered at the initial state      
      this.actualTemp = this.getAssembler().getXu();
      this.actualUnknownFirstTimeDerivTemp = this.getAssembler().getDerivedXu();
      this.actualFluxes = this.getAssembler().getNu();
      //TODO: Change the line below when general initial conditions were implemented.
      //TODO: The vector is being initialized null to reflect a unifor null temp. distrib.
      this.actualPrescTemp = new IVector(this.getAssembler().getSizeOfXp());
      //Allocates memory for vector X and its derivative
      this.setX(new IVector(actualTemp));
      this.setDerivedX(new IVector(actualUnknownFirstTimeDerivTemp));
      
      //Allocates memory for the next time step results
      this.nextTemp = new IVector(actualTemp.getSize());
      this.nextUnknownFirstTimeDerivTemp = new IVector(actualUnknownFirstTimeDerivTemp.getSize());
      this.nextFluxes = new IVector(actualFluxes.getSize());
      
      //Applies the boundary condition related to the first time-step
      //TODO:Move the line below inside the for loop in order to update
      //     boundary conditions changes along time.
      this.nextPrescTemp = this.getAssembler().getXp();

      //Number of steps to be performed in this solution
      this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));
     
      //Loop through the time-steps calculating the temperature distributions
      for (this.setCurrentStep(1); this.getCurrentStep() <= this.getNumMaxSteps();
           this.setCurrentStep(this.getCurrentStep() + 1)) {
        this.getTimeVector()[0] = this.getTimeVector()[1];
        this.getTimeVector()[1] = this.getCurrentStep() * this.getTimeStepLength();

        //Set the force vector in both time-steps
        this.setForcingVectors(aux);

        //Calculates the temperature distribution
        this.temperatureSolver();
        this.temperatureFirstTimeDerivativeSolver();
        this.thermalFluxesSolver();
        
        //Notify changes
        this.getAssembler().update();
        this.hasChanged();
        this.setChanged();
        this.notifyObservers(this);
        
        //Updates the vector for the next iteration        
        this.actualTemp.set(this.nextTemp);
        this.actualPrescTemp.set(this.nextPrescTemp);
        this.actualFluxes.set(this.nextFluxes);
        this.actualUnknownFirstTimeDerivTemp.set(this.nextUnknownFirstTimeDerivTemp);
      }
    } 
  }
  
  /**
   * An auxiliary method for setting the loading.
   */
  private void setForcingVectors(IVector aux) {
    //Set the values for the actual time-step   
    this.getAssembler().initLoading();
    this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
    aux = this.getAssembler().getNp();
    aux.add(this.getAssembler().getEp());
    this.getForces().setColumn(0, aux);
    
    //Set the values for the next time-step   
    this.getAssembler().initLoading();
    this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
    aux = this.getAssembler().getNp();
    aux.add(this.getAssembler().getEp());
    this.getForces().setColumn(1, aux);
  }

  /**
   * Solves the heatTransfer problem of the driver.
   * @throws Exception An Exception can be thrown.
   */
  protected void temperatureSolver() throws Exception {
    //The thermal forces on the next step
    IVector forceVectorNextStep = new IVector(getForces().getColumn(1));
    forceVectorNextStep.scale(newmarkFactor);
    //The thermal forces on the actual step
    IVector forceVectorActualStep = new IVector(getForces().getColumn(0));
    forceVectorActualStep.scale(1.0 - newmarkFactor);
    //Right hand side of the equation:
    IVector forceVector = new IVector(forceVectorActualStep);
    forceVector.add(forceVectorNextStep);
    
    //double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];
    
    IVector ftildeUuTimesActualXu = this.ftildeUu.mul(actualTemp);
    IVector ftildeUpTimesActualXp = this.ftildeUp.mul(actualPrescTemp);
    IVector ktildeUpTimesNextXp = this.ktildeUp.mul(nextPrescTemp);
    
    //Combine the vectors
    forceVector.add(ftildeUuTimesActualXu);
    forceVector.add(ftildeUpTimesActualXp);
    forceVector.sub(ktildeUpTimesNextXp);

    //Set the linear system
    sel.setAMatrix(ktildeUu);
    sel.setBVector(forceVector);

    // Calculating temperatures
    // Choice of the solver:
    if (this.getSolverType() == 1) { // Cholesky method
      sel.choleskySolver(ktildeUu, forceVector);
      nextTemp = sel.getXVector();

    } else if (this.getSolverType() == 2) { // Crout method
      sel.croutSolver(ktildeUu, forceVector);
      nextTemp = sel.getXVector();

    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate Gradients method
      sel.preconditionedConjugateGradientsSolver(ktildeUu, forceVector);
      nextTemp = sel.getXVector();

    } else if (this.getSolverType() == 4) { // Babuska Method
      sel.babuskaSolverWithPccgDiag(ktildeUu, forceVector);
      nextTemp = sel.getXVector();

    } else {
      IMatrix lu = new IMatrix(ktildeUu.getNumRow(), ktildeUu.getNumCol());
      IVector p = new IVector(ktildeUu.getNumRow());
      ktildeUu.lud(lu, p);
      nextTemp.ludBackSolve(lu, forceVector, p);
    }
    this.getX().set(nextTemp);
    this.getAssembler().setXu(nextTemp);
  }
  
  /**
   * Calculates the first time derivative given the temperatures
   * and the derivative at the previous time-step
   * @throws Exception An Exception can be thrown.
   */
  protected void temperatureFirstTimeDerivativeSolver() throws Exception {    
    //Scale the actual temp. first time derivative by the proper factor
    actualUnknownFirstTimeDerivTemp.scale((newmarkFactor - 1.0) / (newmarkFactor));
    //Take the temperature difference between the two time-steps
    nextUnknownFirstTimeDerivTemp = nextTemp.sub2(actualTemp);
    //Scale the temperature difference
    nextUnknownFirstTimeDerivTemp.scale(1.0 / (newmarkFactor * getTimeStepLength()));
    //Add the scaled temp. dif. to the scaled derivative
    nextUnknownFirstTimeDerivTemp.add(actualUnknownFirstTimeDerivTemp);
    //Set the result on the desired variable
    this.getDerivedX().set(nextUnknownFirstTimeDerivTemp);
    //Register the change inside the assembler
    this.getAssembler().setDerivedXu(this.getDerivedX());
    //Update the variables
    actualUnknownFirstTimeDerivTemp.set(nextUnknownFirstTimeDerivTemp);    
  }
  
  
  
  /**
   * Calculates the fluxes given the temperatures.
   * @throws Exception An Exception can be thrown.
   */
  protected void thermalFluxesSolver() throws Exception {
    nextFluxes = new IVector(actualFluxes);
    nextFluxes.scale(newmarkFactor - 1.0);
    
    IVector ktildePuTimesXu = ktildePu.mul(nextTemp);   
    IVector ktildePpTimesXp = ktildePp.mul(nextPrescTemp);
    IVector ftildePuTimesXu = ftildePu.mul(actualTemp);
    IVector ftildePpTimesXp = ftildePp.mul(actualPrescTemp);    
    
    nextFluxes.add(ktildePuTimesXu);
    nextFluxes.add(ktildePpTimesXp);    
    nextFluxes.sub(ftildePuTimesXu);
    nextFluxes.sub(ftildePpTimesXp);
    nextFluxes.scale(1.0 / newmarkFactor);
    
    //Removes the equivalent nodal loading from elements
    nextFluxes.sub(this.getAssembler().getEu());
    
    //Register the change inside the Assembler
    this.getAssembler().setNu(nextFluxes);
  }


  /**
   * Returns the Kuu~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTilde matrix
   */
  protected IMatrix ktildeUu(double deltaT) {
    IMatrix ktilde = new IMatrix(this.getCuu());
    ktilde.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / deltaT);
    ktilde.add(aux);
    return ktilde;
  }
 
  /**
   * Returns the Kup~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTildeUp matrix
   */
  protected IMatrix ktildeUp(double deltaT) {
    IMatrix ktildeUp = new IMatrix(this.getCup());
    ktildeUp.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBup());
    aux.scale(1.0 / deltaT);
    ktildeUp.add(aux);
    return ktildeUp;
  }
  
  /**
   * Returns the Kpu~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTildePu matrix
   */
  protected IMatrix ktildePu(double deltaT) {
    IMatrix ktildePu = new IMatrix(this.getCpu());
    ktildePu.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBpu());
    aux.scale(1.0 / deltaT);
    ktildePu.add(aux);
    return ktildePu;
  }

  /**
   * Returns the Kpp~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTildePp matrix
   */
  protected IMatrix ktildePp(double deltaT) {
    IMatrix ktildePp = new IMatrix(this.getCpp());
    ktildePp.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBpp());
    aux.scale(1.0 / deltaT);
    ktildePp.add(aux);
    return ktildePp;
  }
  
  /**
   * Returns the F~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The fTilde vector
   */
  protected IMatrix ftildeUu(double deltaT) {
    IMatrix ftilde = new IMatrix(this.getBuu());
    ftilde.scale(1.0 / deltaT);
    IMatrix aux = new IMatrix(this.getCuu());
    aux.scale(1.0 - newmarkFactor);
    ftilde.sub(aux);
    return ftilde;
  }  

  /**
   * Returns the Fup~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The fTildeUp vector
   */
  protected IMatrix ftildeUp(double deltaT) {
    IMatrix ftildeUp = new IMatrix(this.getBup());
    ftildeUp.scale(1.0 / deltaT);
    IMatrix aux = new IMatrix(this.getCup());
    aux.scale(1.0 - newmarkFactor);
    ftildeUp.sub(aux);
    return ftildeUp;
  }
  
  /**
   * Returns the Fpu~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The fTildePu vector
   */
  protected IMatrix ftildePu(double deltaT) {
    IMatrix ftildePu = new IMatrix(this.getBpu());
    ftildePu.scale(1.0 / deltaT);
    IMatrix aux = new IMatrix(this.getCpu());
    aux.scale(1.0 - newmarkFactor);
    ftildePu.sub(aux);
    return ftildePu;
  }
  
  /**
   * Returns the Fpp~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The fTildePp vector
   */
  protected IMatrix ftildePp(double deltaT) {
    IMatrix ftildePp = new IMatrix(this.getBpp());
    ftildePp.scale(1.0 / deltaT);
    IMatrix aux = new IMatrix(this.getCpp());
    aux.scale(1.0 - newmarkFactor);
    ftildePp.sub(aux);
    return ftildePp;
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
