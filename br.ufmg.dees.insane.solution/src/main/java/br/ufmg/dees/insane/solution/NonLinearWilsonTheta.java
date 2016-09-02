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

/**
 * A class defining a Wilson-Theta Non-Linear Dynamic Solution.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since July 2008
 */
public class NonLinearWilsonTheta extends WilsonTheta implements DynamicNonLinearSolution {

  private static final long serialVersionUID = 1L;

  private String iterationMethod;
  private double tolerance;
  private int currentIteration = 0;
  private int numMaxIterations = 0;
  private byte convType;
  private boolean convergence = false;
  private double error = 0.0;
  private IMatrix cuut;

  /** {@inheritDoc} */
  @Override
  protected void kinematicSolver() throws Exception {
    double deltaT = (this.getTimeVector()[1] - this.getTimeVector()[0]);
    double thetaDeltaT = this.getThetaFactor() * deltaT;

    if (iterationMethod.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
      this.standardNewtonRaphsonSolver(thetaDeltaT);
    } else if (iterationMethod.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
      this.modifiedNewtonRaphsonSolver(thetaDeltaT);
    } else {
      throw new Exception("Invalid iteration method.");
    }

    IVector deltaAccelerations = new IVector(this.getDeltaX());
    deltaAccelerations.scale(6.0 / (thetaDeltaT * thetaDeltaT));
    IVector aux = new IVector(this.getDeltaX().getSize());
    aux.scale(6.0 / thetaDeltaT, this.getDerivedX());
    deltaAccelerations.sub(aux);
    aux.scale(3.0, this.getSecondDerivedX());
    deltaAccelerations.sub(aux);
    deltaAccelerations.scale(1.0 / this.getThetaFactor());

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
   * Solves the problem for displacements, using the modified Newton-Raphson
   * scheme.
   * 
   * @param thetaDeltaT the time interval of each time step multiplied by theta
   * @throws Exception An Exception can be thrown
   */
  private void modifiedNewtonRaphsonSolver(double thetaDeltaT) throws Exception {
    this.setCuut(this.getAssembler().getIncrementalCuu());
    this.updateDampingMatrix();
    this.getDeltaX().zero();
    IMatrix kTilde = new IMatrix(this.kTilde(thetaDeltaT));
    IVector deltaF = new IVector(getForces().getColumn(1));
    deltaF.sub(getForces().getColumn(0));
    IVector deltaFTilde = this.deltaFTilde(deltaF, thetaDeltaT);
    IVector dR1 = new IVector(deltaFTilde);

    IVector dR2 = new IVector(dR1.getSize());
    IVector dx = new IVector(dR1.getSize());

    this.setCurrentIteration(1);

    // perfoming iterations
    while (this.getCurrentIteration() <= this.getNumMaxIterations()) {

      // calculating dx
      convergence = false;
      IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
      IVector p = new IVector(kTilde.getNumRow());
      kTilde.lud(lu, p);
      dx.ludBackSolve(lu, dR1, p);
      this.getDeltaX().add(dx);

      IVector dF = new IVector(dR1.getSize());
      dF.mul(cuut, dx);
      IMatrix kaux = new IMatrix(kTilde);
      kaux.sub(this.getCuut());
      dF.add(kaux.mul(dx));
      dR2.sub(dR1, dF);

      if (convType == DynamicNonLinearSolution.FORCE) {
        convergence = this.checkConvergence(dR2, deltaFTilde);
      } else if (convType == DynamicNonLinearSolution.DISPLACEMENT) {
        convergence = this.checkConvergence(dx, this.getDeltaX());
      } else if (convType == DynamicNonLinearSolution.BOTH) {
        convergence = this.checkConvergence(dR2, deltaFTilde)
            && this.checkConvergence(dx, this.getDeltaX());
      }

      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);

      dR1 = new IVector(dR2);

      if (convergence) {
        this.setCurrentIteration(0);
        return;
      } else {
        this.setCurrentIteration(this.getCurrentIteration() + 1);
      }
    }
  }

  /**
   * Solves the problem for displacements, using the standard Newton-Raphson
   * scheme.
   * 
   * @param thetaDeltaT the time interval of each time step multiplied by theta
   * @throws Exception An Exception can be thrown
   */
  private void standardNewtonRaphsonSolver(double thetaDeltaT) throws Exception {
    this.setCuut(this.getAssembler().getIncrementalCuu());
    this.updateDampingMatrix();
    this.getDeltaX().zero();
    IMatrix kTilde = new IMatrix(this.kTilde(thetaDeltaT));
    IVector deltaF = new IVector(getForces().getColumn(1));
    deltaF.sub(getForces().getColumn(0));
    IVector deltaFTilde = this.deltaFTilde(deltaF, thetaDeltaT);
    IVector dR1 = new IVector(deltaFTilde);

    IVector dR2 = new IVector(dR1.getSize());
    IVector dx = new IVector(dR1.getSize());

    this.setCurrentIteration(1);

    // perfoming iterations
    while (this.getCurrentIteration() <= this.getNumMaxIterations()) {
      this.setCuut(this.getAssembler().getIncrementalCuu());
      kTilde = new IMatrix(this.kTilde(thetaDeltaT));
      this.updateDampingMatrix();

      // calculating dx
      convergence = false;
      IMatrix lu = new IMatrix(kTilde.getNumRow(), kTilde.getNumCol());
      IVector p = new IVector(kTilde.getNumRow());
      kTilde.lud(lu, p);
      dx.ludBackSolve(lu, dR1, p);
      this.getDeltaX().add(dx);

      IVector dF = new IVector(dR1.getSize());
      dF.mul(cuut, dx);
      IMatrix kaux = new IMatrix(kTilde);
      kaux.sub(this.getCuut());
      dF.add(kaux.mul(dx));
      dR2.sub(dR1, dF);

      if (convType == DynamicNonLinearSolution.FORCE) {
        convergence = this.checkConvergence(dR2, deltaFTilde);
      } else if (convType == DynamicNonLinearSolution.DISPLACEMENT) {
        convergence = this.checkConvergence(dx, this.getDeltaX());
      } else if (convType == DynamicNonLinearSolution.BOTH) {
        convergence = this.checkConvergence(dR2, deltaFTilde)
            && this.checkConvergence(dx, this.getDeltaX());
      }

      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);

      dR1 = new IVector(dR2);

      if (convergence) {
        this.setCurrentIteration(0);
        return;
      } else {
        this.setCurrentIteration(this.getCurrentIteration() + 1);
      }
    }
  }

  /** {@inheritDoc} */
  @Override
  protected IMatrix kTilde(double thetaDeltaT) {
    IMatrix kTilde = new IMatrix(this.getCuut());
    IMatrix aux = new IMatrix(this.getAuu());
    aux.scale(6.0 / (thetaDeltaT * thetaDeltaT));
    kTilde.add(aux);
    aux = new IMatrix(this.getBuu());
    aux.scale(3.0 / thetaDeltaT);
    kTilde.add(aux);
    return kTilde;
  }

  /** {@inheritDoc} */

  public String getIterationMethod() {
    return iterationMethod;
  }

  /** {@inheritDoc} */

  public void setIterationMethod(String iterationMethod) {
    this.iterationMethod = iterationMethod;
  }

  /**
   * Checks if the convergence occurs.
   * 
   * @param v1 first vector
   * @param v2 second vector
   * @return if the convergence occurs
   */
  private boolean checkConvergence(IVector v1, IVector v2) {
    double aux1 = v1.dot(v1);
    double aux2 = v2.dot(v2);

    aux1 = Math.sqrt(aux1);
    aux2 = Math.sqrt(aux2);

    this.error = aux1 / aux2;

    return (aux1 < (aux2 * this.getTolerance()));
  }

  /**
   * Updates damping matrix.
   */
  private void updateDampingMatrix() {
    if (this.getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
      IMatrix aux = new IMatrix(this.getAuu());
      aux.scale(this.getRayleighCoefficientA());
      IMatrix aux1 = new IMatrix(this.getCuut());
      aux1.scale(this.getRayleighCoefficientB());
      aux.add(aux1);
      this.setBuu(aux);
    }
  }

  /**
   * @return the cuut
   */
  public IMatrix getCuut() {
    return cuut;
  }

  /**
   * @param cuut the cuut to set
   */
  public void setCuut(IMatrix cuut) {
    this.cuut = cuut;
  }

  /** {@inheritDoc} */

  public double getTolerance() {
    return tolerance;
  }

  /** {@inheritDoc} */

  public void setTolerance(double tolerance) {
    this.tolerance = tolerance;
  }

  /** {@inheritDoc} */

  public int getCurrentIteration() {
    return currentIteration;
  }

  /** {@inheritDoc} */

  public void setCurrentIteration(int currentIteration) {
    this.currentIteration = currentIteration;
  }

  /** {@inheritDoc} */

  public int getNumMaxIterations() {
    return numMaxIterations;
  }

  /** {@inheritDoc} */

  public void setNumMaxIterations(int numMaxIterations) {
    this.numMaxIterations = numMaxIterations;
  }

  /** {@inheritDoc} */

  public boolean getConvergence() {
    return convergence;
  }

  /** {@inheritDoc} */

  public double getError() {
    return this.error;
  }

  /** {@inheritDoc} */

  public byte getConvType() {
    return convType;
  }

  /** {@inheritDoc} */

  public void setConvType(byte convType) {
    this.convType = convType;
  }

}
