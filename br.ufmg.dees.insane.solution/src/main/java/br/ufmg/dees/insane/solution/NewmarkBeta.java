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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.HashMap;
import java.util.Iterator;

/**
 * A class defining a Newmark-Beta Dynamic Solution.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified April 2014
 */
public class NewmarkBeta extends DirectIntegration {

  private static final long serialVersionUID = 1L;

  /** The Newmark integration order of this solution. */
  private double newmarkFactor;

  /** The Numerical damping of this solution. */
  private double numericalDampingFactor;

  /** The Hilber correction factor of this solution. */
  private double hilberFactor;

  /**
   * The displacement variation of previous integration step of this solution.
   */
  private IVector deltaX;

  /** The Q vector of the direct integration solution. */
  private IVector qVector;

  /** The R vector of the direct integration solution. */
  private IVector rVector;

  /**
   * A LinearEquationSystems instance to enable kinematicSolver() to use different methods.
   */
  private LinearEquationSystems sel;

  /**
   * Initializes the solution from a map.
   * @param map map
   */
  public void setDynamicEquilibriumPath(HashMap<String, Object> map) {

  }

  @Override
  public String[] getKeys() {

    return null;
  }

  @Override
  public void execute() throws Exception {
    if (this.getAssembler().getSizeOfXu() != 0) {

      this.setCuu(this.getAssembler().getCuu());
      this.setAuu(this.getAssembler().getAuu());
      this.setCpu(this.getAssembler().getCpu());

      // Creating damping matrix accordingly to damping type
      if (this.getDampingType().equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
        this.setBuu(this.getAssembler().getBuu());
      } else if (this.getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
        this.setBuu(this.getRayleighDampingMatrix());
      } else {
        this.setBuu(new IMatrix(this.getCuu().getNumRow(), this.getCuu().getNumCol()));
      }

      System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

      // Persisting initial conditions
      this.getAssembler().setXp();
      this.getAssembler().setDerivedXp();
      this.setCurrentStep(0);
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = 0.0;
      this.getAssembler().initLoading();
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);

      this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), 2));
      this.deltaX = new IVector(this.getAssembler().getSizeOfXu());
      this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));

      // The first step is performed out of the "for" loop in order to
      // initialize the
      // acceleration
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = this.getTimeStepLength();
      this.setCurrentStep(1);

      this.getAssembler().initLoading();
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
      
      IVector aux = new IVector(this.getAssembler().getSizeOfXu());
      aux = this.getAssembler().getNp();
      aux.add(this.getAssembler().getEp());
      aux.add(this.getPrescribedStateVarEqForces());
      this.getForces().setColumn(0, aux);
      this.getAssembler().initLoading();
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
      aux = this.getAssembler().getNp();
      aux.add(this.getAssembler().getEp());
      aux.add(this.getPrescribedStateVarEqForces());
      this.getForces().setColumn(1, aux);

      this.setX(this.getAssembler().getXu());
      this.setDerivedX(this.getAssembler().getDerivedXu());
      // initializes the acceleration in the first step only
      this.initialAcceleration();

      this.kinematicSolver();

      this.getAssembler().setXu(this.getX());
      this.getAssembler().setDerivedXu(this.getDerivedX());
      this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());

      this.staticSolver();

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
        aux.add(this.getPrescribedStateVarEqForces());
        this.getForces().setColumn(0, aux);
        this.getAssembler().initLoading();
        this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[1]);
        aux = this.getAssembler().getNp();
        aux.add(this.getAssembler().getEp());
        aux.add(this.getPrescribedStateVarEqForces());
        this.getForces().setColumn(1, aux);

        this.kinematicSolver();

        this.getAssembler().setXu(this.getX());
        this.getAssembler().setDerivedXu(this.getDerivedX());
        this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());

        this.staticSolver();

        this.getAssembler().update();
        this.hasChanged();
        this.setChanged();
        this.notifyObservers(this);
      }
    } else {
      Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        // TODO
      }
    }
  }

  /**
   * Solves the kinematic problems of the driver.
   * @throws Exception An Exception can be thrown.
   */
  protected void kinematicSolver() throws Exception {
    IVector deltaF = new IVector(getForces().getColumn(1));
    deltaF.sub(getForces().getColumn(0));
    double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];
    this.qvector(deltaT); // initializes the Q vector
    this.rvector(deltaT); // initializes the R vector
    
    
    IMatrix kTilde = new IMatrix(this.ktilde(deltaT));
    IVector deltaFTilde = this.deltaFTilde(deltaF, deltaT);
    sel = new LinearEquationSystems(this.getSolverType());
    sel.setAMatrix(kTilde);
    sel.setBVector(deltaFTilde);
    sel.solveEquations();
    deltaX = sel.getXVector();
    
//    // Calculating displacements
//    // Choice of the solver:
//    if (this.getSolverType() == 1) { // Cholesky method
//      sel.choleskySolver(kTilde, deltaFTilde);
//      deltaX = sel.getXVector();
//
//    } else if (this.getSolverType() == 2) { // Crout method
//      sel.croutSolver(kTilde, deltaFTilde);
//      deltaX = sel.getXVector();
//
//    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate Gradients method
//      sel.preconditionedConjugateGradientsSolver(kTilde, deltaFTilde);
//      deltaX = sel.getXVector();
//
//    } else if (this.getSolverType() == 4) { // Babuska Method
//      sel.babuskaSolverWithPccgDiag(kTilde, deltaFTilde);
//      deltaX = sel.getXVector();
//
//    } else {
//      IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
//      IVector p = new IVector(kTilde.getNumRow());
//      kTilde.lud(lu, p);
//      deltaX.ludBackSolve(lu, deltaFTilde, p);
//    }

    // IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
    // IVector p = new IVector(kTilde.getNumRow());
    // kTilde.lud(lu, p);
    // deltaX.ludBackSolve(lu, deltaFTilde, p);

    IVector deltaVelocities = new IVector(deltaX);
    deltaVelocities.scale(numericalDampingFactor / newmarkFactor / deltaT);
    deltaVelocities.sub(rVector);

    IVector deltaAccelerations = new IVector(deltaX);
    deltaAccelerations.scale(1 / newmarkFactor / deltaT / deltaT);
    deltaAccelerations.sub(qVector);

    this.getX().add(deltaX);
    this.getDerivedX().add(deltaVelocities);
    this.getSecondDerivedX().add(deltaAccelerations);
  }

  /**
   * Returns the Q vector of this solution.
   * @param deltaT the time length of the current integration step.
   */
  protected void qvector(double deltaT) {
    qVector = new IVector(this.getDerivedX());
    qVector.scale(1 / newmarkFactor / deltaT);
    IVector aux = new IVector(this.getSecondDerivedX());
    aux.scale(0.5 / newmarkFactor);
    qVector.add(aux);
  }

  /**
   * Returns the R vector of this solution.
   * @param deltaT the time length of the current integration step.
   */
  protected void rvector(double deltaT) {
    rVector = new IVector(this.getDerivedX());
    rVector.scale(numericalDampingFactor / newmarkFactor);
    IVector aux = new IVector(this.getSecondDerivedX());
    aux.scale((0.5 * numericalDampingFactor / newmarkFactor - 1) * deltaT);
    rVector.add(aux);
  }

  /**
   * Returns the deltaF~ vector of this solution.
   * @param deltaF the force variation within the current time step.
   * @param deltaT the time length of the current integration step.
   * @return The deltaFTilde vector
   */
  protected IVector deltaFTilde(IVector deltaF, double deltaT) {
    IVector aux = new IVector(deltaF.getSize());
    IVector deltaFTilde = new IVector(deltaF);
    aux.mul(this.getAuu(), qVector);
    deltaFTilde.add(aux);
    aux.mul(this.getBuu(), rVector);
    deltaFTilde.add(aux);
    deltaX.scale(hilberFactor);
    aux.mul(this.getCuu(), deltaX);
    deltaFTilde.add(aux);
    return deltaFTilde;
  }

  /**
   * Returns the K~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTilde vector
   */
  protected IMatrix ktilde(double deltaT) {
    IMatrix kTilde = new IMatrix(this.getCuu());
    kTilde.scale(1 + hilberFactor);
    IMatrix aux = new IMatrix(this.getAuu());
    aux.scale(1 / newmarkFactor / deltaT / deltaT);
    kTilde.add(aux);
    aux = new IMatrix(this.getBuu());
    aux.scale(numericalDampingFactor / newmarkFactor / deltaT);
    kTilde.add(aux);
    return kTilde;
  }

  /**
   * Calculates the first acceleration of this solution.
   * @throws Exception An Exception can be thrown
   */
  private void initialAcceleration() throws Exception {
    IMatrix mm = new IMatrix(this.getAuu());
    IVector f = new IVector(getForces().getColumn(0));
    IVector aux = new IVector(f.getSize());
    aux.mul(this.getBuu(), this.getDerivedX());
    f.sub(aux);
    aux.mul(this.getAssembler().getCuu(), this.getX());
    f.sub(aux);
    sel = new LinearEquationSystems(this.getSolverType());
    sel.setSystem(mm , f);
    sel.solveEquations();
    this.setSecondDerivedX(sel.getXVector());
//    if (this.getSolverType() == 1) { // Cholesky method
//      sel.choleskySolver(mm, f);
//      this.setSecondDerivedX(sel.getXVector());
//
//    } else if (this.getSolverType() == 2) { // Crout method
//      sel.croutSolver(mm, f);
//      this.setSecondDerivedX(sel.getXVector());
//
//    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate Gradients method
//      sel.preconditionedConjugateGradientsSolver(mm, f);
//      this.setSecondDerivedX(sel.getXVector());
//
//    } else if (this.getSolverType() == 4) { // Babuska Method
//      // sel.babuskaSolverWithPCCGDiag(this.getAuu(), f);
//      sel.babuskaSolverWithPccgDiag(mm, f);
//      this.setSecondDerivedX(sel.getXVector());
//
//    } else {
//      IMatrix lu = new IMatrix(this.getAuu().getNumRow(), this.getAuu().getNumCol());
//      IVector p = new IVector(this.getAuu().getNumRow());
//      this.getAuu().lud(lu, p);
//      aux.ludBackSolve(lu, f, p);
//      this.setSecondDerivedX(new IVector(aux));
//    }

    // IMatrix lu = new IMatrix(this.getAuu().getNumRow(),
    // this.getAuu().getNumCol());
    // IVector p = new IVector(this.getAuu().getNumRow());
    // this.getAuu().lud(lu, p);
    // aux.ludBackSolve(lu, f, p);
    // this.setSecondDerivedX(new IVector(aux));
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
   * Returns the numericalDampingFactor.
   * @return the numericalDampingFactor
   */
  public double getNumericalDampingFactor() {
    return numericalDampingFactor;
  }

  /**
   * Sets the numericalDampingFactor.
   * @param numericalDampingFactor the numericalDampingFactor to set
   */
  public void setNumericalDampingFactor(double numericalDampingFactor) {
    this.numericalDampingFactor = numericalDampingFactor;
  }

  /**
   * Returns the hilberFactor.
   * @return the hilberFactor
   */
  public double getHilberFactor() {
    return hilberFactor;
  }

  /**
   * Sets the hilberFactor.
   * @param hilberFactor the hilberFactor to set
   */
  public void setHilberFactor(double hilberFactor) {
    this.hilberFactor = hilberFactor;
  }

  /**
   * Returns the deltaX.
   * @return the deltaX
   */
  public IVector getDeltaX() {
    return deltaX;
  }

  /**
   * Sets the deltaX.
   * @param deltaX the deltaX to set
   */
  public void setDeltaX(IVector deltaX) {
    this.deltaX = deltaX;
  }

  /**
   * Adds to DeltaX.
   * @param dx the vector to add
   */
  public void addToDeltaX(IVector dx) {
    this.deltaX.add(dx);
  }

  /**
   * Returns the qVector.
   * @return the qVector
   */
  public IVector getQVector() {
    return qVector;
  }

  /**
   * Sets the qVector.
   * @param vector the qVector to set
   */
  public void setQVector(IVector vector) {
    qVector = vector;
  }

  /**
   * Returns the rVector.
   * @return the rVector
   */
  public IVector getRVector() {
    return rVector;
  }

  /**
   * Sets the rVector.
   * @param vector the rVector to set
   */
  public void setRVector(IVector vector) {
    rVector = vector;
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

//  /**
//   * Returns the sel.
//   * @return the sel
//   */
//  public LinearEquationSystems getSel() {
//    return sel;
//  }

}