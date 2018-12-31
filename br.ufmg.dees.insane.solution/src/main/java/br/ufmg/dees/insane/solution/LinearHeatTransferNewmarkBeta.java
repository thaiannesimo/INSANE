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

package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * This class solves the time-dependent heat transfer linear problem
 * by direct integration using the method Newmark-Beta.
 * The methodology follows the one presented by Logan in his book:
 * A First Course in the Finite Element Method. The algorithm is
 * available in the chapter Time-Dependent Heat Transfer.
 * @author gg_bo
 *
 */
public class LinearHeatTransferNewmarkBeta extends ThermalDirectIntegration {


  private static final long serialVersionUID = 1L;

  /**
   * The Beta-factor of the Newmark-Beta method.
   */
  private double newmarkFactor;

  /**
   * The temperature of actual integration step of this solution.
   */
  private IVector actualUnknownTemp;
  
  /**
   * The temperature of next integration step of this solution.
   */
  private IVector nextUnknownTemp;
  
  /**
   * The prescribed temperatures of actual integration step of this solution.
   */
  private IVector actualPrescTemp;
  
  /**
   * The temperature of next integration step of this solution.
   */
  private IVector nextPrescTemp;
  
  /**
   * The temperature time derivative of previous integration step of this solution.
   */
  private IVector actualUnknownFirstTimeDerivTemp;
  
  /**
   * The temperature time derivative of previous integration step of this solution.
   */
  private IVector actualPrescFirstTimeDerivTemp;
  
  /**
   * The temperature time derivative of actual integration step of this solution.
   */
  private IVector nextUnknownFirstTimeDerivTemp;
  
  /**
   * The temperature time derivative of actual integration step of this solution.
   */
  private IVector nextPrescFirstTimeDerivTemp;
  
  /**
   * The thermal fluxes of previous integration step of this solution.
   */
  private IVector actualUnknownFluxes;
  
  /**
   * The thermal fluxes of actual integration step of this solution.
   */
  private IVector nextUnknownFluxes;
    
//  /**
//   * The prescribed thermal fluxes of previous integration step of this solution.
//   */
//  private IVector actualPrescFluxes;
//  
//  /**
//   * The prescribed thermal fluxes of actual integration step of this solution.
//   */
//  private IVector nextPrescFluxes; 
  
  
  /**
   * A LinearEquationSystems instance to enable different solution methods.
   */
  private final LinearEquationSystems sel = new LinearEquationSystems();

  ///**
   //* Initializes the solution from a map.
   //* @param map map
   //*/
  //public void setThermalEquilibriumPath(HashMap<String, Object> map) {
  //}
  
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

      // Initializing
      this.setCurrentStep(0);
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = 0.0;
      
      //Add the loading corresponding to the initial state (Fp)
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
      
      // The initial condition  (Xu and Xp)
      this.actualUnknownTemp = this.getAssembler().getXu();
      this.actualPrescTemp = this.getAssembler().getXp();
      
      // The first derivative initial condition (dXu/dt and dXp/dt)
      this.actualUnknownFirstTimeDerivTemp = this.getAssembler().getDerivedXu();
      this.actualPrescFirstTimeDerivTemp = this.getAssembler().getDerivedXp();
      
      //The fluxes on the boundary where the temperatures were prescribed (Fu)
      this.actualUnknownFluxes = this.getAssembler().getNu();      
      
      //Persist the initial condition at time t=0s
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this); //write the output file
      
      //Conductivity matrix and Capacitance matrix
      //These matrices remain unchanged during the calculation
      this.setCuu(this.getAssembler().getCuu());      
      this.setCup(this.getAssembler().getCup());
      this.setCpu(this.getAssembler().getCpu());
      this.setCpp(this.getAssembler().getCpp());
      this.setBuu(this.getAssembler().getBuu());
      this.setBup(this.getAssembler().getBup());
      this.setBpu(this.getAssembler().getBpu());
      this.setBpp(this.getAssembler().getBpp());
              
      //Calculates equivalent matrices to be used during the solution process
      ktildeUu = ktildeUu(this.getTimeStepLength());
      ktildeUp = ktildeUp(this.getTimeStepLength());
      ktildePu = ktildePu(this.getTimeStepLength());
      ktildePp = ktildePp(this.getTimeStepLength());
      
      ftildeUu = ftildeUu(this.getTimeStepLength());
      ftildeUp = ftildeUp(this.getTimeStepLength());
      ftildePu = ftildePu(this.getTimeStepLength());
      ftildePp = ftildePp(this.getTimeStepLength());
      
      //Allocate memory for the auxiliary external actions
      this.setExternalActions(new IMatrix(this.getAssembler().getSizeOfXu(), 2));

      //Allocates memory for vector X and its derivative
      //this.setXu(new IVector(actualTemp));
      //this.setDerivedXu(new IVector(actualUnknownFirstTimeDerivTemp));
      
      //Allocates memory for the next time step results
      this.nextUnknownTemp = new IVector(actualUnknownTemp.getSize());
      this.nextUnknownFirstTimeDerivTemp = new IVector(actualUnknownFirstTimeDerivTemp.getSize());
      this.nextPrescFirstTimeDerivTemp = new IVector(actualPrescFirstTimeDerivTemp.getSize());
      this.nextUnknownFluxes = new IVector(actualUnknownFluxes.getSize());

      //Number of steps to be performed in this solution
      this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));
     
      //Loop through the time-steps calculating the temperature distributions
      for (this.setCurrentStep(1); this.getCurrentStep() <= this.getNumMaxSteps();
           this.setCurrentStep(this.getCurrentStep() + 1)) {
        this.getTimeVector()[0] = this.getTimeVector()[1];
        this.getTimeVector()[1] = this.getCurrentStep() * this.getTimeStepLength();
        
        //Applies the prescribed boundary condition
        FemAssembler assembler = (FemAssembler)(this.getAssembler());
        this.nextPrescTemp = assembler.getXp(this.getStateVarBcCombination(), this.getTimeVector()[1]);

        //Set the external actions in both time-steps
        this.setExternalActionsVectors();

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
        this.actualUnknownTemp.set(this.nextUnknownTemp);
        this.actualPrescTemp.set(this.nextPrescTemp);
        this.actualUnknownFluxes.set(this.nextUnknownFluxes);
        //this.actualPrescFluxes.set(this.nextPrescFluxes);
        this.actualUnknownFirstTimeDerivTemp.set(this.nextUnknownFirstTimeDerivTemp);
        this.actualPrescFirstTimeDerivTemp.set(this.nextPrescFirstTimeDerivTemp);
      }
    } 
  }

  /**
   * An auxiliary method for setting the loading.
   */
  private void setExternalActionsVectors() {
    IVector aux;
    //Set the values for the actual time-step   
    this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
    aux = this.getAssembler().getNp();
    aux.add(this.getAssembler().getEp());
    this.getExternalActions().setColumn(0, aux);
    
    //Set the values for the next time-step   
    this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
    aux = this.getAssembler().getNp();
    aux.add(this.getAssembler().getEp());
    this.getExternalActions().setColumn(1, aux);
  }

  /**
   * Solves the heatTransfer problem of the driver.
   * @throws Exception An Exception can be thrown.
   */
  protected void temperatureSolver() throws Exception {
    //The thermal external actions on the next step
    IVector scaledExternalActionsNextStep = new IVector(getExternalActions().getColumn(1));
    scaledExternalActionsNextStep.scale(newmarkFactor);
    //The thermal external actions on the actual step
    IVector scaledExternalActionsActualStep = new IVector(getExternalActions().getColumn(0));
    scaledExternalActionsActualStep.scale(1.0 - newmarkFactor);
        
    //The matrix-vector products on the right-hand side of the equation    
    IVector ftildeUuTimesActualXu = this.ftildeUu.mul(actualUnknownTemp);
    IVector ftildeUpTimesActualXp = this.ftildeUp.mul(actualPrescTemp);
    IVector ktildeUpTimesNextXp = this.ktildeUp.mul(nextPrescTemp);
    
    //Right hand side of the equation:
    IVector independentVector = new IVector(scaledExternalActionsActualStep);
    independentVector.add(scaledExternalActionsNextStep);
    independentVector.add(ftildeUuTimesActualXu);
    independentVector.add(ftildeUpTimesActualXp);
    independentVector.sub(ktildeUpTimesNextXp);

    //Set the linear system
    sel.setAMatrix(ktildeUu);
    sel.setBVector(independentVector);

    // Calculating temperatures
    // Choice of the solver:
    if (this.getSolverType() == 1) { // Cholesky method
      sel.choleskySolver(ktildeUu, independentVector);
      nextUnknownTemp = sel.getXVector();

    } else if (this.getSolverType() == 2) { // Crout method
      sel.croutSolver(ktildeUu, independentVector);
      nextUnknownTemp = sel.getXVector();

    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate Gradients method
      sel.preconditionedConjugateGradientsSolver(ktildeUu, independentVector);
      nextUnknownTemp = sel.getXVector();

    } else if (this.getSolverType() == 4) { // Babuska Method
      sel.babuskaSolverWithPccgDiag(ktildeUu, independentVector);
      nextUnknownTemp = sel.getXVector();

    } else {
      IMatrix lu = new IMatrix(ktildeUu.getNumRow(), ktildeUu.getNumCol());
      IVector p = new IVector(ktildeUu.getNumRow());
      ktildeUu.lud(lu, p);
      nextUnknownTemp.ludBackSolve(lu, independentVector, p);
    }
    //this.getXu().set(nextUnknownTemp);
    this.getAssembler().setXu(nextUnknownTemp);    
  }
  
  /**
   * Calculates the first time derivative given the temperatures
   * and the derivative at the previous time-step
   * @throws Exception An Exception can be thrown.
   */
  protected void temperatureFirstTimeDerivativeSolver() throws Exception {
    
    //Solve for the unknowns:
    
    //Scale the actual temp. first time derivative by the proper factor
    actualUnknownFirstTimeDerivTemp.scale((1.0 - newmarkFactor ) / (newmarkFactor));
    //Take the temperature difference between the two time-steps
    nextUnknownFirstTimeDerivTemp = nextUnknownTemp.sub2(actualUnknownTemp);
    //Scale the temperature difference
    nextUnknownFirstTimeDerivTemp.scale(1.0 / (newmarkFactor * getTimeStepLength()));
    //Add the scaled temp. dif. to the scaled derivative
    nextUnknownFirstTimeDerivTemp.sub(actualUnknownFirstTimeDerivTemp);
    //Set the result on the desired variable
    //this.getDerivedXu().set(nextUnknownFirstTimeDerivTemp);
    //Register the change inside the assembler
    this.getAssembler().setDerivedXu(nextUnknownFirstTimeDerivTemp);
    
    //Solve for the prescribed values:
    
    //Scale the actual temp. first time derivative by the proper factor
    actualPrescFirstTimeDerivTemp.scale((1.0 - newmarkFactor ) / (newmarkFactor));
    //Take the temperature difference between the two time-steps
    nextPrescFirstTimeDerivTemp = nextPrescTemp.sub2(actualPrescTemp);
    //Scale the temperature difference
    nextPrescFirstTimeDerivTemp.scale(1.0 / (newmarkFactor * getTimeStepLength()));
    //Add the scaled temp. dif. to the scaled derivative
    nextPrescFirstTimeDerivTemp.sub(actualPrescFirstTimeDerivTemp);
    //Register the change inside the assembler
    ((FemAssembler)this.getAssembler()).setDerivedXp(nextPrescFirstTimeDerivTemp);
  }  
  
  /**
   * Calculates the fluxes given the temperatures.
   * @throws Exception An Exception can be thrown.
   */
  protected void thermalFluxesSolver() throws Exception {
    
    //Calculate the constributions of each term
    IVector ktildePuTimesXu = ktildePu.mul(nextUnknownTemp);
    IVector ktildePpTimesXp = ktildePp.mul(nextPrescTemp);
    IVector ftildePuTimesXu = ftildePu.mul(actualUnknownTemp);
    IVector ftildePpTimesXp = ftildePp.mul(actualPrescTemp);
    
    //equivalent to : -(1-beta)*{Fu}i
    nextUnknownFluxes = new IVector(actualUnknownFluxes);
    nextUnknownFluxes.scale(newmarkFactor - 1.0);
    
    //add / subtract the remaining components:
    if (ktildePuTimesXu.getSize() > 0 &&
        ktildePpTimesXp.getSize() > 0 &&
        ftildePuTimesXu.getSize() > 0 &&
        ftildePpTimesXp.getSize() > 0) {
      nextUnknownFluxes.add(ktildePuTimesXu);
      nextUnknownFluxes.add(ktildePpTimesXp);    
      nextUnknownFluxes.sub(ftildePuTimesXu);
      nextUnknownFluxes.sub(ftildePpTimesXp);
    }
    
    //divide the result by beta:
    nextUnknownFluxes.scale(1.0 / newmarkFactor);
    
    //Removes the equivalent nodal loading from elements
    nextUnknownFluxes.sub(this.getAssembler().getEu());
    
    //Register the change inside the Assembler
    this.getAssembler().setNu(nextUnknownFluxes);
  }


  /**
   * Returns the Kuu~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTilde matrix
   */
  protected IMatrix ktildeUu(double deltaT) {
    IMatrix ktildeUu = new IMatrix(this.getCuu());
    ktildeUu.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / deltaT);
    ktildeUu.add(aux);
    return ktildeUu;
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

  /**
   * Returns the sel.
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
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


}