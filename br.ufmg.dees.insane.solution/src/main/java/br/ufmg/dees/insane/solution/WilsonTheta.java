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
 * A class defining a Wilson-Theta Dynamic Solution.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since February 2008, last modified April 2014
 */
public class WilsonTheta extends DirectIntegration {

  private static final long serialVersionUID = 1L;

  /** The theta factor of this solution. */
  private double thetaFactor;

  /**
   * The displacement variation of previous integration step of this solution.
   */
  private IVector deltaX;

  /**
   * A LinearEquationSystems instance to enable kinematicSolver() to use
   * different methods.
   */
  private final LinearEquationSystems sel = new LinearEquationSystems();

  /**
   * Initializes the solution from a map.
   * 
   * @param map map
   */
  public void setDynamicEquilibriumPath(HashMap<String, Object> map) {

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.solution.DynamicEquilibriumPath#getKeys()
   * @return keys
   */
  public String[] getKeys() {

    return null;
  }

  /** {@inheritDoc} */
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

      IVector aux = new IVector(this.getAssembler().getSizeOfXu());
      this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), 2));
      deltaX = new IVector(this.getAssembler().getSizeOfXu());
      this.setNumMaxSteps((int) (this.getEndTime() / this.getTimeStepLength()));

      // The first step is performed out of the "for" loop in order to
      // initialize the acceleration
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = this.getTimeStepLength();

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

      this.setX(this.getAssembler().getXu());
      this.setDerivedX(this.getAssembler().getDerivedXu());
      // initializes the acceleration in the first step only
      this.initialAcceleration();

      this.kinematicSolver();

      this.getAssembler().setXu(this.getX());
      this.getAssembler().setDerivedXu(this.getDerivedX());
      this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());

      this.staticSolver();

      this.setCurrentStep(1);
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);
      // End of the first integration step

      for (this.setCurrentStep(2); this.getCurrentStep() <= this.getNumMaxSteps(); this
          .setCurrentStep(this.getCurrentStep() + 1)) {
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
      Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList()
          .iterator();
      while (it.hasNext()) {
        // TODO
      }
    }
  }

  /**
   * Solves the kinematic problems of the driver.
   * 
   * @throws Exception An Exception can be thrown
   */
  protected void kinematicSolver() throws Exception {
    IVector deltaF = new IVector(this.getForces().getColumn(1));
    deltaF.sub(this.getForces().getColumn(0));
    double deltaT = (this.getTimeVector()[1] - this.getTimeVector()[0]);
    double thetaDeltaT = thetaFactor * deltaT;

    IMatrix kTilde = new IMatrix(this.kTilde(thetaDeltaT));
    IVector deltaFTilde = this.deltaFTilde(deltaF, thetaDeltaT);
    sel.setAMatrix(kTilde);
    sel.setBVector(deltaFTilde);

    // Calculating displacements
    // Choice of the solver:
    if (this.getSolverType() == 1) { // Cholesky method
      sel.choleskySolver(kTilde, deltaFTilde);
      deltaX = sel.getXVector();

    } else if (this.getSolverType() == 2) { // Crout method
      sel.croutSolver(kTilde, deltaFTilde);
      deltaX = sel.getXVector();

    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate
                                            // Gradients method
      sel.preconditionedConjugateGradientsSolver(kTilde, deltaFTilde);
      deltaX = sel.getXVector();

    } else if (this.getSolverType() == 4) { // Babuska Method
      sel.babuskaSolverWithPCCGDiag(kTilde, deltaFTilde);
      deltaX = sel.getXVector();

    } else {
      IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
      IVector p = new IVector(kTilde.getNumRow());
      kTilde.lud(lu, p);
      deltaX.ludBackSolve(lu, deltaFTilde, p);
    }

    // IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
    // IVector p = new IVector(kTilde.getNumRow());
    // kTilde.lud(lu, p);
    // deltaX.ludBackSolve(lu, deltaFTilde, p);

    IVector deltaAccelerations = new IVector(deltaX);
    deltaAccelerations.scale(6.0 / (thetaDeltaT * thetaDeltaT));
    IVector aux = new IVector(deltaF.getSize());
    aux.scale(6.0 / thetaDeltaT, this.getDerivedX());
    deltaAccelerations.sub(aux);
    aux.scale(3.0, this.getSecondDerivedX());
    deltaAccelerations.sub(aux);
    deltaAccelerations.scale(1.0 / thetaFactor);

    IVector deltaVelocities = new IVector(deltaAccelerations);
    deltaVelocities.scale(0.5 * deltaT);
    aux = new IVector(this.getSecondDerivedX());
    aux.scale(deltaT);
    deltaVelocities.add(aux);

    IVector deltaDisplacements = new IVector(deltaAccelerations);
    deltaDisplacements.scale((deltaT * deltaT) / 6.0);
    aux = new IVector(this.getSecondDerivedX());
    aux.scale((deltaT * deltaT) / 2.0);
    deltaDisplacements.add(aux);
    aux = new IVector(this.getDerivedX());
    aux.scale(deltaT);
    deltaDisplacements.add(aux);

    this.getSecondDerivedX().add(deltaAccelerations);
    this.getDerivedX().add(deltaVelocities);
    this.getX().add(deltaDisplacements);

  }

  /**
   * Returns the deltaF~ vector of this solution.
   * 
   * @param deltaF the force variation within the current time step.
   * @param thetaDeltaT the time length of the current integration step.
   * @return The deltaFTilde vector
   */
  protected IVector deltaFTilde(IVector deltaF, double thetaDeltaT) {
    IVector deltaFTilde = new IVector(deltaF);
    deltaFTilde.scale(thetaFactor);
    IVector aux = new IVector(deltaF.getSize());
    IMatrix aux1 = new IMatrix(deltaF.getSize(), deltaF.getSize());
    IMatrix aux2 = new IMatrix(deltaF.getSize(), deltaF.getSize());

    aux1.scale(6.0 / thetaDeltaT, this.getAuu());
    aux2.scale(3.0, this.getBuu());
    aux1.add(aux2);
    aux.mul(aux1, this.getDerivedX());
    deltaFTilde.add(aux);

    aux1.scale(3.0, this.getAuu());
    aux2.scale(0.5 * thetaDeltaT, this.getBuu());
    aux1.add(aux2);
    aux.mul(aux1, this.getSecondDerivedX());
    deltaFTilde.add(aux);

    return deltaFTilde;
  }

  /**
   * Returns the K~ matrix of this solution.
   * 
   * @param thetaDeltaT the time length of the current integration step.
   * @return The kTilde vector
   */
  protected IMatrix kTilde(double thetaDeltaT) {
    IMatrix kTilde = new IMatrix(this.getCuu());
    IMatrix aux = new IMatrix(this.getAuu());
    aux.scale(6.0 / (thetaDeltaT * thetaDeltaT));
    kTilde.add(aux);
    aux = new IMatrix(this.getBuu());
    aux.scale(3.0 / thetaDeltaT);
    kTilde.add(aux);
    return kTilde;
  }

  /**
   * Calculates the first acceleration of this solution.
   */
  private void initialAcceleration() {
    IMatrix mm = new IMatrix(this.getAuu());
    IVector f = new IVector(getForces().getColumn(0));
    IVector aux = new IVector(f.getSize());
    aux.mul(this.getBuu(), this.getDerivedX());
    f.sub(aux);
    aux.mul(this.getCuu(), this.getX());
    f.sub(aux);

    if (this.getSolverType() == 1) { // Cholesky method
      sel.choleskySolver(mm, f);
      this.setSecondDerivedX(sel.getXVector());

    } else if (this.getSolverType() == 2) { // Crout method
      sel.croutSolver(mm, f);
      this.setSecondDerivedX(sel.getXVector());

    } else if (this.getSolverType() == 3) { // Pre-Conditioned Conjugate
                                            // Gradients method
      sel.preconditionedConjugateGradientsSolver(mm, f);
      this.setSecondDerivedX(sel.getXVector());

    } else if (this.getSolverType() == 4) { // Babuska Method
      // sel.babuskaSolverWithPCCGDiag(this.getAuu(), f);
      sel.babuskaSolverWithPCCGDiag(mm, f);
      this.setSecondDerivedX(sel.getXVector());

    } else {
      IMatrix lu = new IMatrix(this.getAuu().getNumRow(), this.getAuu().getNumCol());
      IVector p = new IVector(this.getAuu().getNumRow());
      this.getAuu().lud(lu, p);
      aux.ludBackSolve(lu, f, p);
      this.setSecondDerivedX(new IVector(aux));
    }

    // IMatrix lu = new IMatrix(this.getAuu().getNumRow(),
    // this.getAuu().getNumCol());
    // IVector p = new IVector(this.getAuu().getNumRow());
    // this.getAuu().lud(lu, p);
    // aux.ludBackSolve(lu, f, p);
    // this.setSecondDerivedX(new IVector(aux));

  }

  /**
   * @return the theta factor.
   */
  public double getThetaFactor() {
    return thetaFactor;
  }

  /**
   * @param thetaFactor the theta factor to set
   */
  public void setThetaFactor(double thetaFactor) {
    this.thetaFactor = thetaFactor;
  }

  /**
   * @return the deltaX
   */
  public IVector getDeltaX() {
    return deltaX;
  }

  /**
   * @param deltaX the deltaX to set
   */
  public void setDeltaX(IVector deltaX) {
    this.deltaX = deltaX;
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
   * @return the sel
   */
  public LinearEquationSystems getSel() {
    return sel;
  }

}
