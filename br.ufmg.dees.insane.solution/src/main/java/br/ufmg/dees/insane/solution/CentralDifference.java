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
 * A class defining a Central Difference Dynamic Solution.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since February 2008, last modified April 2014
 */
public class CentralDifference extends DirectIntegration {

  private static final long serialVersionUID = 1L;

  /** An IVector which stores the state variables of step i-1. */
  private IVector previousX;

  /** An IVector which stores the state variables of step i. */
  private IVector actualX;

  /** An IVector which stores the state variables of step i+1. */
  private IVector nextX;


  /**
   * Initializes the solution from a map.
   * @param map map
   */
  public void setDynamicEquilibriumPath(HashMap<String, Object> map) {

  }

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.solution.DynamicEquilibriumPath#getKeys()
   * @return keys
   */
  public String[] getKeys() {

    return null;
  }

  @Override
  public void execute() throws Exception {
    if (this.getAssembler().getSizeOfXu() != 0) {

      this.setCuu(this.getAssembler().getCuu());
      this.setAuu(this.getAssembler().getAuu());
      this.setCpu(this.getAssembler().getCpu());

      this.previousX = new IVector(this.getAssembler().getSizeOfXu());
      this.actualX = new IVector(this.getAssembler().getSizeOfXu());
      this.nextX = new IVector(this.getAssembler().getSizeOfXu());
      this.getAssembler().setXp();
      this.getAssembler().setDerivedXp();

      // Creating damping matrix accordingly to damping type
      if (this.getDampingType().equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
        this.setBuu(this.getAssembler().getBuu());
      } else if (this.getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
        this.setBuu(this.getRayleighDampingMatrix());
      } else {
        this.setBuu(new IMatrix(this.getCuu().getNumRow(), this.getCuu().getNumCol()));
      }

      System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

      this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), 2));
      this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));

      // The first step is performed out of the "for" loop in order to initialize the acceleration
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = this.getTimeStepLength();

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
      this.setActualX(new IVector(this.getX()));
      this.setDerivedX(this.getAssembler().getDerivedXu());
      // initializes the acceleration and previous displacement in the first step only
      this.initialAcceleration();
      this.previousDisplacements(this.getTimeVector()[1] - this.getTimeVector()[0]);

      this.kinematicSolver();

      this.getAssembler().setXu(this.getX());
      this.getAssembler().setDerivedXu(this.getDerivedX());
      this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());

      this.staticSolver();

      this.setCurrentStep(0);
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);
      // End of the first integration step

      for (this.setCurrentStep(1); this.getCurrentStep() <= this.getNumMaxSteps(); this.setCurrentStep(this.getCurrentStep() + 1)) {
        this.getTimeVector()[0] = this.getTimeVector()[1];
        this.getTimeVector()[1] += this.getTimeStepLength();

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
   */
  private void kinematicSolver() {
    IVector f = new IVector(getForces().getColumn(1));
    double deltaT = this.getTimeVector()[1] - this.getTimeVector()[0];
    LinearEquationSystems sel = new LinearEquationSystems(this.getSolverType());

    IMatrix kTilde = new IMatrix(this.ktilde(deltaT));
    IVector fTilde = this.ftilde(f, deltaT);
    sel.setAMatrix(kTilde);
    sel.setBVector(fTilde);
    sel.solveEquations();
    nextX = sel.getXVector();
    // Calculating displacements
    // Choice of the solver:
//    if (this.getSolverType() == 1) { // Cholesky method
//      sel.choleskySolver(kTilde, fTilde);
//      nextX = sel.getXVector();
//
//    } else if (this.getSolverType() == 2) { // Crout method
//      sel.croutSolver(kTilde, fTilde);
//      nextX = sel.getXVector();
//
//    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate Gradients method
//      sel.preconditionedConjugateGradientsSolver(kTilde, fTilde);
//      nextX = sel.getXVector();
//
//    } else if (this.getSolverType() == 4) { // Babuska Method
//      sel.babuskaSolverWithPccgDiag(kTilde, fTilde);
//      nextX = sel.getXVector();
//
//    } else {
//      IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
//      IVector p = new IVector(kTilde.getNumRow());
//      kTilde.lud(lu, p);
//      nextX.ludBackSolve(lu, fTilde, p);
//    }

    // IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
    // IVector p = new IVector(kTilde.getNumRow());
    // kTilde.lud(lu, p);
    // nextX.ludBackSolve(lu, fTilde, p);

    // Calculating velocities
    IVector velocities = new IVector(nextX);
    velocities.sub(previousX);
    velocities.scale(1.0 / (2.0 * deltaT));

    // Calculating accelerations
    IVector accelerations = new IVector(nextX);
    // Subtracting 2 * actualX
    accelerations.sub(actualX);
    accelerations.sub(actualX);
    accelerations.add(previousX);
    accelerations.scale(1.0 / (deltaT * deltaT));

    this.setX(new IVector(actualX));
    this.setDerivedX(velocities);
    this.setSecondDerivedX(accelerations);

    this.setPreviousX(new IVector(actualX));
    this.setActualX(new IVector(nextX));
  }

  /**
   * Returns the K~ matrix of this solution.
   * @param deltaT the time length of the current integration step.
   * @return The kTilde vector
   */
  private IMatrix ktilde(double deltaT) {
    IMatrix kTilde = new IMatrix(this.getAuu());
    kTilde.scale(1.0 / (deltaT * deltaT));
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / (2.0 * deltaT));
    kTilde.add(aux);
    return kTilde;
  }

  /**
   * Returns the F~ vector of this solution.
   * @param f the force in the current time step.
   * @param deltaT the time length of the current integration step.
   * @return The fTilde vector
   */
  private IVector ftilde(IVector f, double deltaT) {

    // Creating matrix A
    IMatrix a = new IMatrix(this.getAuu());
    a.scale(1.0 / (deltaT * deltaT));
    IMatrix aux = new IMatrix(this.getBuu());
    aux.scale(1.0 / (2.0 * deltaT));
    a.sub(aux);

    // Creating matrix B
    IMatrix b = new IMatrix(this.getCuu());
    aux = new IMatrix(this.getAuu());
    aux.scale(2.0 / (deltaT * deltaT));
    b.sub(aux);

    // Calculating F~
    IVector fTilde = new IVector(f);
    IVector aux1 = new IVector(f.getSize());
    aux1.mul(a, this.getPreviousX());
    fTilde.sub(aux1);
    aux1.mul(b, this.getActualX());
    fTilde.sub(aux1);

    return fTilde;
  }

  /**
   * Calculates the first acceleration of this solution.
   */
  private void initialAcceleration() {
    IMatrix mm = new IMatrix(this.getAuu());
    IVector f = new IVector(getForces().getColumn(0));
    IVector aux = new IVector(f.getSize());
    LinearEquationSystems sel = new LinearEquationSystems(this.getSolverType());
    aux.mul(this.getBuu(), this.getDerivedX());
    f.sub(aux);
    aux.mul(this.getCuu(), this.getActualX());
    f.sub(aux);
    sel.setSystem(mm, f);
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
   * Calculates the displacements of the step i-1.
   * @param deltaT the time length of the current integration step.
   */
  private void previousDisplacements(double deltaT) {
    IVector disp = new IVector(this.getActualX());
    IVector aux = new IVector(this.getDerivedX());
    aux.scale(deltaT);
    disp.sub(aux);
    aux = new IVector(this.getSecondDerivedX());
    aux.scale(0.5 * deltaT * deltaT);
    disp.add(aux);
    this.setPreviousX(new IVector(disp));
  }

  /**
   * Returns the previousX.
   * @return the previousX
   */
  public IVector getPreviousX() {
    return previousX;
  }

  /**
   * Sets the previousX.
   * @param previousX the previousX to set
   */
  public void setPreviousX(IVector previousX) {
    this.previousX = previousX;
  }

  /**
   * Returns the actualX.
   * @return the actualX
   */
  public IVector getActualX() {
    return actualX;
  }

  /**
   * Sets the actualX.
   * @param actualX the actualX to set
   */
  public void setActualX(IVector actualX) {
    this.actualX = actualX;
  }

  /**
   * Returns the nextX.
   * @return the nextX
   */
  public IVector getNextX() {
    return nextX;
  }

  /**
   * Sets the nextX.
   * @param nextX the nextX to set
   */
  public void setNextX(IVector nextX) {
    this.nextX = nextX;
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