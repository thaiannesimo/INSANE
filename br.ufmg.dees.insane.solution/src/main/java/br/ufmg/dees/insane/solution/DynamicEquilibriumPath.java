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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line_1D;
import br.ufmg.dees.insane.analysismodel.Line_2D;
import br.ufmg.dees.insane.analysismodel.Line_3D;
import br.ufmg.dees.insane.analysismodel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.HashMap;

/**
 * A class defining a Dynamic Equilibrium Path.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since October 2007
 */
public abstract class DynamicEquilibriumPath extends EquilibriumPath {

  protected static final long serialVersionUID = 1L;

  /** The assembler for this solution. */
  private Assembler assembler;

  /** The time step lenght of this solution. */
  private double timeStepLength;

  /** The current time step lenght of this solution. */
  private double actualDeltaTime;

  /** The time vector of this solution. */
  private double[] timeVector = new double[2];

  /** The end time of this solution. */
  private double endTime;

  /** The first Rayleigh Coefficient. */
  private double rayleighCoefficientA;

  /** The second Rayleigh Coefficient. */
  private double rayleighCoefficientB;

  /** The damping type. */
  private String dampingType;

  /** The current load combination. */
  private LoadCombination loadCombination;

  /* The damping keys */
  public static final String PRESCRIBED_DAMPING = "prescribed";
  public static final String MATERIAL_DAMPING = "material";
  public static final String RAYLEIGH_DAMPING = "rayleigh";

  /* The matrices and vectors used */
  private IMatrix auu;
  private IMatrix buu;
  private IMatrix cuu;
  private IMatrix cpu;
  private IVector x;
  private IVector derivedX;
  private IVector secondDerivedX;
  private IMatrix forces;

  /**
   * @param map map
   */
  public abstract void setDynamicEquilibriumPath(HashMap<String, Object> map);

  /**
   * @return keys
   */
  public abstract String[] getKeys();

  /**
   * @return the actualDeltaTime
   */
  public double getActualDeltaTime() {
    return actualDeltaTime;
  }

  /**
   * @param actualDeltaTime the actualDeltaTime to set
   */
  public void setActualDeltaTime(double actualDeltaTime) {
    this.actualDeltaTime = actualDeltaTime;
  }

  /**
   * @return the timeVector
   */
  public double[] getTimeVector() {
    return timeVector;
  }

  /**
   * @param timeVector the timeVector to set
   */
  public void setTimeVector(double[] timeVector) {
    this.timeVector = timeVector;
  }

  /** {@inheritDoc} */
  @Override
  public Assembler getAssembler() {
    return assembler;
  }

  /** {@inheritDoc} */
  @Override
  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
    assembler.init();
  }

  /**
   * @return the timeStepLength
   */
  public double getTimeStepLength() {
    return timeStepLength;
  }

  /**
   * @param timeStepLength the timeStepLength to set
   */
  public void setTimeStepLength(double timeStepLength) {
    this.timeStepLength = timeStepLength;
  }

  /**
   * @return the endTime
   */
  public double getEndTime() {
    return endTime;
  }

  /**
   * @param endTime the endTime to set
   */
  public void setEndTime(double endTime) {
    this.endTime = endTime;
  }

  /**
   * @return the rayleighCoefficientA
   */
  public double getRayleighCoefficientA() {
    return rayleighCoefficientA;
  }

  /**
   * @param rayleighCoefficientA the rayleighCoefficientA to set
   */
  public void setRayleighCoefficientA(double rayleighCoefficientA) {
    this.rayleighCoefficientA = rayleighCoefficientA;
  }

  /**
   * @return the rayleighCoefficientB
   */
  public double getRayleighCoefficientB() {
    return rayleighCoefficientB;
  }

  /**
   * @param rayleighCoefficientB the rayleighCoefficientB to set
   */
  public void setRayleighCoefficientB(double rayleighCoefficientB) {
    this.rayleighCoefficientB = rayleighCoefficientB;
  }

  /**
   * @return the dampingType
   */
  public String getDampingType() {
    return dampingType;
  }

  /**
   * @param dampingType the dampingType to set
   */
  public void setDampingType(String dampingType) {
    this.dampingType = dampingType;
  }

  /**
   * Calculates the Rayleigh damping matrix.<br>
   * C = ar1*M + ar2*K
   * 
   * @return The Rayleigh damping matrix
   */
  protected abstract IMatrix getRayleighDampingMatrix();

  /**
   * Returns the Equivalent Nodal Force caused by prescribed displacements,
   * velocities and accelerations.
   * 
   * @return the Equivalent Nodal Force caused by prescribed displacements,
   *         velocities and accelerations
   * @throws Exception An exception can be thrown
   */
  protected IVector getPrescribedStateVarEqForces() throws Exception {
    // Prescribed displacements
    IMatrix mup = assembler.getCup();
    IVector fed = new IVector(mup.getNumRow());
    fed.mul(mup, assembler.getXp());
    fed.negate();

    // Prescribed accelerations
    mup = assembler.getAup();
    IVector aux = new IVector(mup.getNumRow());
    aux.mul(mup, assembler.getSecondDerivedXp());
    fed.sub(aux);

    // Prescribed velocities
    mup = assembler.getBup();
    aux = new IVector(mup.getNumRow());
    aux.mul(mup, assembler.getDerivedXp());
    fed.sub(aux);

    return (fed);
  }

  /**
   * Returns the Equivalent Nodal Force caused by prescribed displacements,
   * velocities and accelerations needed for cumputing nodal reactions.
   * 
   * @return the Equivalent Nodal Force caused by prescribed displacements,
   *         velocities and accelerations needed for cumputing nodal reactions.
   * @throws Exception An exception can be thrown
   */
  protected IVector getReactionsPrescribedStateVarEqForces() throws Exception {
    // Prescribed displacements
    IMatrix mpp = assembler.getCpp();
    IVector fed = new IVector(mpp.getNumRow());
    fed.mul(mpp, assembler.getXp());
    fed.negate();

    // Prescribed accelerations
    mpp = assembler.getApp();
    IVector aux = new IVector(mpp.getNumRow());
    aux.mul(mpp, assembler.getSecondDerivedXp());
    fed.sub(aux);

    // Prescribed velocities
    mpp = assembler.getBpp();
    aux = new IVector(mpp.getNumRow());
    aux.mul(mpp, assembler.getDerivedXp());
    fed.sub(aux);

    return (fed);
  }

  /**
   * Calculates the solution of the static problem of this fem model.
   * 
   * @throws Exception An exception can be thrown
   */
  protected void staticSolver() throws Exception {
    IVector x = assembler.getXu();

    IVector f = new IVector(assembler.getSizeOfXp());

    f.mul(cpu, x);

    f.sub(assembler.getNu());
    f.sub(assembler.getEu());
    f.sub(this.getReactionsPrescribedStateVarEqForces());

    assembler.setNu(f);
  }

  /** {@inheritDoc} */
  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  /** {@inheritDoc} */
  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
    this.loadCombination = loadCombination;
  }

  /**
   * Returns Auu matrix.
   * 
   * @return the auu
   */
  public IMatrix getAuu() {
    return auu;
  }

  /**
   * Sets Auu matrix.
   * 
   * @param auu the auu to set
   */
  public void setAuu(IMatrix auu) {
    this.auu = auu;
  }

  /**
   * Returns Buu matrix.
   * 
   * @return the buu
   */
  public IMatrix getBuu() {
    return buu;
  }

  /**
   * Sets Buu matrix.
   * 
   * @param buu the buu to set
   */
  public void setBuu(IMatrix buu) {
    this.buu = buu;
  }

  /**
   * Returns Cuu matrix.
   * 
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * Sets Cuu matrix.
   * 
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
  }

  /**
   * Returns Cpu matrix.
   * 
   * @return the cpu
   */
  public IMatrix getCpu() {
    return cpu;
  }

  /**
   * Sets Cpu matrix.
   * 
   * @param cpu the cpu to set
   */
  public void setCpu(IMatrix cpu) {
    this.cpu = cpu;
  }

  /**
   * Return X vector.
   * 
   * @return the x
   */
  public IVector getX() {
    return x;
  }

  /**
   * Sets X vector.
   * 
   * @param x the x to set
   */
  public void setX(IVector x) {
    this.x = x;
  }

  /**
   * Return X' vector.
   * 
   * @return the derivedX
   */
  public IVector getDerivedX() {
    return derivedX;
  }

  /**
   * Set X' vector.
   * 
   * @param derivedX the derivedX to set
   */
  public void setDerivedX(IVector derivedX) {
    this.derivedX = derivedX;
  }

  /**
   * Returns X" vector.
   * 
   * @return the secondDerivedX
   */
  public IVector getSecondDerivedX() {
    return secondDerivedX;
  }

  /**
   * Sets X" vector.
   * 
   * @param secondDerivedX the secondDerivedX to set
   */
  public void setSecondDerivedX(IVector secondDerivedX) {
    this.secondDerivedX = secondDerivedX;
  }

  /**
   * Returns forces matrix.
   * 
   * @return the forces
   */
  public IMatrix getForces() {
    return forces;
  }

  /**
   * Sets forces matrix.
   * 
   * @param forces the forces to set
   */
  public void setForces(IMatrix forces) {
    this.forces = forces;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BFSKirchhoffPlate
        || am instanceof CKZKirchhoffPlate || am instanceof CowperKirchhoffPlate
        || am instanceof EulerSpaceFrame || am instanceof Grid || am instanceof Heterosis
        || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D
        || am instanceof MZCKirchhoffPlate || am instanceof PlaneFrame || am instanceof PlaneStrain
        || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain
        || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss
        || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

}
