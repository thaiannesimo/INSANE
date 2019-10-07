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
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.solution.step.Convergence;
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * This class solves the time-dependent heat transfer nonlinear problem
 * by direct integration using the method Newmark-Beta.
 * The methodology follows the one presented by Reddy in his book:
 * An introduction to nonlinear finite element analysis
 * available in the chapter 8.4 - Transient analysis of nonlinear problems
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since January 2019
 *
 */
public class NonLinearHeatTransferNewmarkBeta extends ThermalDirectIntegration {
  
  private static final long serialVersionUID = 1L;
  
  public static final byte FORCE = 1;
  public static final byte DISPLACEMENT = 2;
  public static final byte BOTH = 3;
  
  //The time-interpolation weight factor
  private double newmarkFactor;
  
  private int printSteps;  

  //The linear equation system to be solved on every iteration in each time-step
  private final LinearEquationSystems sel = new LinearEquationSystems();

  //Conductivity matrix for the next time-step. They are updated on every iteration
  //private IMatrix cuuSp1;
  //private IMatrix cupSp1;
  //private IMatrix cpuSp1;
  //private IMatrix cppSp1;

  //Iterative matrix for the next time-step.
  private IMatrix tuuSp1;

  //Unknown temperatures on the current and on the next time-step
  private IVector UuS;
  private IVector UuSp1;

  //Prescribed temperatures on the current and on the next time-step
  private IVector UpS;
  private IVector UpSp1;

  //Unknown temperature time derivatives on the current and on the next time-step
  private IVector dUuDtS;
  private IVector dUpDtSp1;
  
  //Prescribed temperature time derivatives on the current and on the next time-step
  private IVector dUpDtS;
  private IVector dUuDtSp1;
 
  //Unknown thermal flux on the current and on the next time-step
  private IVector QuS;
  private IVector QuSp1;

  //The equivalent conductivity matrix on the current time-step
  private IMatrix ktildeUuS;
  private IMatrix ktildeUpS;
  private IMatrix ktildePuS;
  private IMatrix ktildePpS;
  
  //The equivalent conductivity matrix on the next time-step
  private IMatrix ktildeUuSp1;
  private IMatrix ktildeUpSp1;
  private IMatrix ktildePuSp1;
  private IMatrix ktildePpSp1;  
  
  //The equivalent forcing matrix on the current time-step
  private IMatrix ftildeUuS;
  private IMatrix ftildeUpS;
  //private IMatrix ftildePuS;
  //private IMatrix ftildePpS;
  
  //The equivalent forcing matrix on the next time-step
  //private IMatrix ftildeUuSp1;
  //private IMatrix ftildeUpSp1;
  private IMatrix ftildePuSp1;
  private IMatrix ftildePpSp1;
  
  //The independent vector to be mounted on each time-step
  private IVector independentVector;
  //The error on the current iteration
  private double currentError;
  
  @Override
  public void execute() throws Exception {

    System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

    // Initializing
    this.setCurrentStep(0);
    this.getTimeVector()[0] = 0.0;
    this.getTimeVector()[1] = 0.0;
    
    this.setPrintSteps(1);

    //Add the loading corresponding to the initial state (Fp)
    this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);

    // The initial condition  (Xu and Xp)
    this.UuS = this.getAssembler().getXu();
    this.UpS = this.getAssembler().getXp();

    // The first derivative initial condition (dXu/dt and dXp/dt)
    this.dUuDtS = this.getAssembler().getDerivedXu();
    this.dUpDtS = this.getAssembler().getDerivedXp();

    //The fluxes on the boundary where the temperatures were prescribed (Fu)
    this.QuS = this.getAssembler().getNu();      
    
    //Persist the initial condition at time t=0s
    this.getAssembler().update();
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this); //write the output file
    
    //Capacitance matrix
    //These matrices remain unchanged during the calculation
    this.setBuu(this.getAssembler().getBuu());
    this.setBup(this.getAssembler().getBup());
    this.setBpu(this.getAssembler().getBpu());
    this.setBpp(this.getAssembler().getBpp());

    //Calculates equivalent matrices relative to the initial condition
    ktildeUuS = calculateKtildeUu();
    ktildeUpS = calculateKtildeUp();
    ktildePuS = calculateKtildePu();
    ktildePpS = calculateKtildePp();

    ftildeUuS = calculateFtildeUu();
    ftildeUpS = calculateFtildeUp();
    //ftildePuS = calculateFtildePu();
    //ftildePpS = calculateFtildePp();

    //Allocate memory for the auxiliary external actions
    this.setExternalActions(new IMatrix(this.getAssembler().getSizeOfXu(), 2));

    //Allocates memory for the next time step results
    this.UuSp1 = new IVector(UuS.getSize());
    //this.dUuDtSp1 = new IVector(dUuDtS.getSize());
    //this.dUpDtSp1 = new IVector(dUpDtS.getSize());
    //this.QuSp1 = new IVector(QuS.getSize());
    //this.independentVector = new IVector(UuS.getSize());
    
    //Number of time-steps in this solution
    this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));

    //Loop through the time-steps calculating the temperature distributions
    for (this.setCurrentStep(1); this.getCurrentStep() <= this.getNumMaxSteps();
        this.setCurrentStep(this.getCurrentStep() + 1)) {
      
      //Update the time vector considering fixed time-step length
      this.getTimeVector()[0] = this.getTimeVector()[1];
      this.getTimeVector()[1] = this.getCurrentStep() * this.getTimeStepLength();

      //Apply the prescribed boundary condition
      FemAssembler assembler = (FemAssembler)(this.getAssembler());
      this.UpSp1 = assembler.getXp(this.getStateVarBcCombination(), this.getTimeVector()[1]);

      //Set the external actions in both time-steps
      this.setExternalActionsVectors();
      
      //Mount the independent vector of this time-step being solved
      independentVector = this.mountIndependentVector();
      
      //Get the eigenvalue
//      IMatrix kchapeu = calculateKtildeUu();
//      IMatrix kchapeuINV = kchapeu.inverse();
//      IMatrix ftildes = new IMatrix(ftildeUuS);
//      IMatrix A = kchapeuINV.mul2(ftildes);      
//      IEigenvalueDecomposition eigMatrix = new IEigenvalueDecomposition(A);
//      double[] eigenvalues = eigMatrix.getRealEigenvalues();
//      IVector eigenvaluesVector = new IVector(eigenvalues);
//      System.out.println("Maximum eigenvalue = " + eigenvaluesVector.getMax());
//      System.out.println("Eigenvalues = " + eigenvalues);
      
      //Calculates the temperature distribution
      boolean convergence = this.nonLinearTempIterativeSolver();
      if (convergence == false) {
        return; //finish the execution avoiding moving to the next step
      }
      
      //Update the remainder equivalent matrices considering the actual
      //temperature distribution
      ktildePuSp1 = this.calculateKtildePu();
      ktildePpSp1 = this.calculateKtildePp();
      ftildePuSp1 = this.calculateFtildePu();
      ftildePpSp1 = this.calculateFtildePp();
      
      //Evaluates the first time derivative and the thermal flux
      this.temperatureFirstTimeDerivativeSolver();
      this.thermalFluxSolver();

      //Notify changes
      this.getAssembler().setXp();
      this.getAssembler().update();
      if (this.getCurrentStep() % this.getPrintSteps() == 0) {
        this.hasChanged();
        this.setChanged();      
        this.notifyObservers(this);
      }
      

      //Updates the matrices and vector for the next iteration        
      this.UuS.set(this.UuSp1);
      this.UpS.set(this.UpSp1);
      this.QuS.set(this.QuSp1);                  
      this.dUuDtS.set(this.dUuDtSp1);
      this.dUpDtS.set(this.dUpDtSp1);
      
      ktildeUuS.set(ktildeUuSp1);
      ktildeUpS.set(ktildeUpSp1);
      ktildePuS.set(ktildePuSp1);
      ktildePpS.set(ktildePpSp1);

      ftildeUuS = calculateFtildeUu();
      ftildeUpS = calculateFtildeUp();
      //ftildePuS.set(ftildePuSp1);
      //ftildePpS.set(ftildePpSp1);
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
  
  private IMatrix mountIncrementalKtildeUu() throws Exception {
    IMatrix incrementalKtildeUu = this.getAssembler().getIncrementalCuu();
    incrementalKtildeUu.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / this.getTimeStepLength());
    incrementalKtildeUu.add(aux);    
    return incrementalKtildeUu;
  }
  
  //mount the negative of the residual vector
  //this method returns -q = f - ku
  //the residual vector is q = ku - f
  //the residual is mounted in the negative form because
  //the tangent matrix is the mounted with positive sign
  //(dq/dU)*deltaU = -q , where the right hand side term
  //is still called residue in this code.
  private IVector mountResidualVector(IVector indepVector) {
    
    //calculate each component
    IVector KtildeUuSp1timesUuSp1 = (this.ktildeUuSp1).mul(this.UuSp1);
    IVector KtildeUpSp1timesUpSp1 = (this.ktildeUpSp1).mul(this.UpSp1);
    
    //sum the components
    IVector residual = new IVector (indepVector);
    residual.sub(KtildeUuSp1timesUuSp1);
    residual.sub(KtildeUpSp1timesUpSp1);
    
    //return the result
    return residual;
  }
  
  private IVector mountIndependentVector() {
    //calculate each component
    IVector wheighedExternalActions = this.getWheighedExternalActions();        
    IVector FtildeUuStimesUuS = (this.ftildeUuS).mul(this.UuS);
    IVector FtildeUpStimesUpS = (this.ftildeUpS).mul(this.UpS);
    
    //sum the components
    IVector indepVector = new IVector (wheighedExternalActions);
    indepVector.add(FtildeUuStimesUuS);
    indepVector.add(FtildeUpStimesUpS);
    
    //return the result
    return indepVector;
  }
  
  
  private boolean nonLinearTempIterativeSolver() throws Exception {
    
    int currentIteration = 1;
    int numMaxIterations = 1000000;
    double tolerance = 1E-12;
    IVector residual;
    IVector tempIncr;
    
    for (int j = 0; j < numMaxIterations; j++) {
      
      //Update the equivalent matrices based on the
      //current values of the state variable
      ktildeUuSp1 = calculateKtildeUu();
      ktildeUpSp1 = calculateKtildeUp();
      
      //Mount the tangent matrix for the current iteration
      tuuSp1 = this.mountIncrementalKtildeUu();

      //Mount the residual vector
      residual = this.mountResidualVector(independentVector);
      
      //Evaluate temperature increment on this iteration
      tempIncr = this.calculateTemperatureIncrement(tuuSp1, residual);
      
      //Increment the state variable vector
      UuSp1.add(tempIncr);

      //Update the state variables vector within the assembler
      this.getAssembler().setXu(UuSp1);
      
      //Check the convergence
      boolean convResult = checkConvergence(tolerance, BOTH, tempIncr, residual, independentVector);      
      if (!convResult) {
        System.out.println("\nIteration = " + currentIteration + "; Error = " + currentError + "\n");
        currentIteration++;
      } else {
        System.out.println("\nStep " + this.getCurrentStep() + " converged after " + currentIteration + " iter." + "\n");
        return convResult;
      }
    }
    //If this line is reached no convergence was obtained
    return false;
  }
  
  public boolean checkConvergence(double tolerance, byte convType, IVector tempIncr, IVector residual, IVector indepVector) {
    boolean convResult = false;
    Convergence conv = new Convergence(tolerance);
    
    if (convType == FORCE) {
      convResult = conv.checkConvergence(residual, indepVector);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(tempIncr, UuSp1);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(residual, indepVector) && conv.checkConvergence(tempIncr, UuSp1);
    }
    this.currentError = conv.getError();
    return convResult;
  }
  
  /**
   * Evaluates the temperature increment by solving the linear system of equations.
   * [T]*deltaU = -residue
   **/
  protected IVector calculateTemperatureIncrement(IMatrix tangentMatrix, IVector residual) {
    IVector dx;
    if (tangentMatrix instanceof SkylineMatrix) { // LDL^T with skyline storage
      IVector x = new IVector(residual);
      dx = ((SkylineMatrix) tangentMatrix).ldltSolver(x, 3);
    } else if (tangentMatrix instanceof FlameMatrix) { // libFlame
      int n = residual.getSize();
      double[] x = new double[n];
      double[] b = new double[n];
      // libFlame works with matrices stored as a contiguous vector of doubles.
      // Thus, copy p to the right hand side "matrix" b.
      // More, libFlame solves for multiple right hand sides.
      for (int i = 0; i < n; i++) {
        b[i] = residual.getElement(i);
      }
      x = ((FlameMatrix) tangentMatrix).flameSolve(b, x, n, 1);
      // The solution should now be placed in its right place.
      dx = new IVector(n);
      for (int i = 0; i < n; i++) {
        dx.setElement(i, x[i]);
      }
    } else if (tangentMatrix instanceof SparseMatrix) { // Sparse solver
      double[] w = new double[residual.getSize()];
      if (this.getAssembler() instanceof GFemAssembler) {
        w = ((SparseMatrix) tangentMatrix).babuskaSparseSolver(residual.getVector(), w);
      } else {
        w = ((SparseMatrix) tangentMatrix).sparseSolver(residual.getVector(), w);
      }
      dx = new IVector(w);      
    } else { // LU with pivoting : the LU decomposition overwrites cuu
      IVector permutation = new IVector(tangentMatrix.getNumRow());
      tangentMatrix.ludOwr(permutation);
      dx = new IVector(tangentMatrix.getNumRow());
      dx.ludBackSolve(tangentMatrix, residual, permutation);
    }
    return dx;
  }
  
  private IVector getWheighedExternalActions() {
    
    //The thermal external actions on the next step
    IVector scaledExternalActionsNextStep = new IVector(getExternalActions().getColumn(1));
    scaledExternalActionsNextStep.scale(newmarkFactor);
    
    //The thermal external actions on the actual step
    IVector scaledExternalActionsActualStep = new IVector(getExternalActions().getColumn(0));
    scaledExternalActionsActualStep.scale(1.0 - newmarkFactor);
    
    //Return the sum
    return scaledExternalActionsNextStep.add2(scaledExternalActionsActualStep);
  }

  /**
   * Calculates the first time derivative given the temperatures
   * and the derivative at the previous time-step
   * @throws Exception An Exception can be thrown.
   */
  protected void temperatureFirstTimeDerivativeSolver() throws Exception {

    //Solve for the unknowns:

    //Scale the actual temp. first time derivative by the proper factor
    dUuDtS.scale((1.0 - newmarkFactor ) / (newmarkFactor));
    //Take the temperature difference between the two time-steps
    dUuDtSp1 = UuSp1.sub2(UuS);
    //Scale the temperature difference
    dUuDtSp1.scale(1.0 / (newmarkFactor * getTimeStepLength()));
    //Add the scaled temp. dif. to the scaled derivative
    dUuDtSp1.sub(dUuDtS);
    //Set the result on the desired variable
    //this.getDerivedXu().set(nextUnknownFirstTimeDerivTemp);
    //Register the change inside the assembler
    this.getAssembler().setDerivedXu(dUuDtSp1);

    //Solve for the prescribed values:

    //Scale the actual temp. first time derivative by the proper factor
    dUpDtS.scale((1.0 - newmarkFactor ) / (newmarkFactor));
    //Take the temperature difference between the two time-steps
    dUpDtSp1 = UpSp1.sub2(UpS);
    //Scale the temperature difference
    dUpDtSp1.scale(1.0 / (newmarkFactor * getTimeStepLength()));
    //Add the scaled temp. dif. to the scaled derivative
    dUpDtSp1.sub(dUpDtS);
    //Register the change inside the assembler
    ((FemAssembler)this.getAssembler()).setDerivedXp(dUpDtSp1);
  }  

  /**
   * Calculates the fluxes given the temperatures.
   * @throws Exception An Exception can be thrown.
   */
  protected void thermalFluxSolver() throws Exception {

    //Calculate the contributions of each term
    IVector ktildePuTimesXu = ktildePuSp1.mul(UuSp1);
    IVector ktildePpTimesXp = ktildePpSp1.mul(UpSp1);
    IVector ftildePuTimesXu = ftildePuSp1.mul(UuS);
    IVector ftildePpTimesXp = ftildePpSp1.mul(UpS);

    //equivalent to : -(1-beta)*{Fu}i
    QuSp1 = new IVector(QuS);
    QuSp1.scale(newmarkFactor - 1.0);

    //add / subtract the remaining components:
    if (ktildePuTimesXu.getSize() > 0 &&
        ktildePpTimesXp.getSize() > 0 &&
        ftildePuTimesXu.getSize() > 0 &&
        ftildePpTimesXp.getSize() > 0) {
      QuSp1.add(ktildePuTimesXu);
      QuSp1.add(ktildePpTimesXp);    
      QuSp1.sub(ftildePuTimesXu);
      QuSp1.sub(ftildePpTimesXp);
    }

    //divide the result by beta:
    QuSp1.scale(1.0 / newmarkFactor);

    //Removes the equivalent nodal loading from elements
    QuSp1.sub(this.getAssembler().getEu());

    //Register the change inside the Assembler
    this.getAssembler().setNu(QuSp1);
  }


  /**
   * Returns the Kuu~ matrix of this solution.
   * @return The kTilde matrix
   */
  protected IMatrix calculateKtildeUu() throws Exception {
    IMatrix ktildeUu = new IMatrix(this.getAssembler().getCuu());
    ktildeUu.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / this.getTimeStepLength());
    ktildeUu.add(aux);
    return ktildeUu;
  }

  /**
   * Returns the Kup~ matrix of this solution.
   * @return The kTildeUp matrix
   */
  protected IMatrix calculateKtildeUp() throws Exception {
    IMatrix ktildeUp = new IMatrix(this.getAssembler().getCup());
    ktildeUp.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBup());
    aux.scale(1.0 / this.getTimeStepLength());
    ktildeUp.add(aux);
    return ktildeUp;
  }

  /**
   * Returns the Kpu~ matrix of this solution.
   * @return The kTildePu matrix
   */
  protected IMatrix calculateKtildePu() throws Exception {
    IMatrix ktildePu = new IMatrix(this.getAssembler().getCpu());
    ktildePu.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBpu());
    aux.scale(1.0 / this.getTimeStepLength());
    ktildePu.add(aux);
    return ktildePu;
  }

  /**
   * Returns the Kpp~ matrix of this solution.
   * @return The kTildePp matrix
   */
  protected IMatrix calculateKtildePp() throws Exception {
    IMatrix ktildePp = new IMatrix(this.getAssembler().getCpp());
    ktildePp.scale(newmarkFactor);
    IMatrix aux = new IMatrix(this.getBpp());
    aux.scale(1.0 / this.getTimeStepLength());
    ktildePp.add(aux);
    return ktildePp;
  }

  /**
   * Returns the F~ matrix of this solution.
   * @return The fTilde vector
   */
  protected IMatrix calculateFtildeUu() throws Exception {
    IMatrix ftilde = new IMatrix(this.getBuu());
    ftilde.scale(1.0 / this.getTimeStepLength());
    IMatrix aux = new IMatrix(this.getAssembler().getCuu());
    aux.scale(1.0 - newmarkFactor);
    ftilde.sub(aux);
    return ftilde;
  }  

  /**
   * Returns the Fup~ matrix of this solution.
   * @return The fTildeUp vector
   */
  protected IMatrix calculateFtildeUp() throws Exception {
    IMatrix ftildeUp = new IMatrix(this.getBup());
    ftildeUp.scale(1.0 / this.getTimeStepLength());
    IMatrix aux = new IMatrix(this.getAssembler().getCup());
    aux.scale(1.0 - newmarkFactor);
    ftildeUp.sub(aux);
    return ftildeUp;
  }

  /**
   * Returns the Fpu~ matrix of this solution.
   * @return The fTildePu vector
   */
  protected IMatrix calculateFtildePu() throws Exception {
    IMatrix ftildePu = new IMatrix(this.getBpu());
    ftildePu.scale(1.0 / this.getTimeStepLength());
    IMatrix aux = new IMatrix(this.getAssembler().getCpu());
    aux.scale(1.0 - newmarkFactor);
    ftildePu.sub(aux);
    return ftildePu;
  }

  /**
   * Returns the Fpp~ matrix of this solution.
   * @return The fTildePp vector
   */
  protected IMatrix calculateFtildePp() throws Exception {
    IMatrix ftildePp = new IMatrix(this.getBpp());
    ftildePp.scale(1.0 / this.getTimeStepLength());
    IMatrix aux = new IMatrix(this.getAssembler().getCpp());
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
  
  public int getPrintSteps() {
    return printSteps;
  }



  public void setPrintSteps(int printSteps) {
    this.printSteps = printSteps;
  }
}
