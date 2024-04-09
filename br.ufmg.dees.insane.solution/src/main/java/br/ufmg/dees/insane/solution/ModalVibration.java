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
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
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
import br.ufmg.dees.insane.util.eigenvaluesolver.EigenvalueSolver;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Observable;
import java.util.Observer;

/**
 * This Solution solves the eigenvalue problem for a vibration modal problem.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007, last modified April 2014
 */
public class ModalVibration extends Solution implements ModalSolution, Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private Assembler assembler;
  private EigenvalueSolver modalSolver;
  private LoadCombination loadCombination;

  /** The current mode. */
  private int currentMode;

  /** The number of natural frequencies. */
  private int numberOfModes;

  /** The precision of this solution. */
  private double precision;

  /** The natural frequencies. */
  private IVector naturalFrequencies;

  /** The natural vibration modes. */
  private IMatrix naturalVibrationModes;

  public static final String NUMBER_OF_MODES = "NUMBER_OF_MODES";
  public static final String PRECISION = "PRECISION";
  public static final String MODAL_SOLVER = "MODAL_SOLVER";
  public static final String SOLVER_TYPE = "SOLVER_TYPE";

  /**
   * Initializes the solution from a map.
   * @param map map
   */
  public void setModalVibration(HashMap<String, Object> map) {
    this.numberOfModes = (Integer) map.get(ModalVibration.NUMBER_OF_MODES);
    this.precision = (Double) map.get(ModalVibration.PRECISION);
    this.modalSolver = (EigenvalueSolver) map.get(ModalVibration.MODAL_SOLVER);
    String solverTypeLabel = (String) map.get(ModalVibration.SOLVER_TYPE);
    SolverType solverType = SolverType.getSolverTypeFromId(solverTypeLabel);
    this.setSolverType(solverType);
  }

  /**
   * Returns keys.
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[4];
    keys[0] = ModalVibration.NUMBER_OF_MODES;
    keys[1] = ModalVibration.PRECISION;
    keys[2] = ModalVibration.SOLVER_TYPE;
    return keys;
  }

  @Override
  public void execute() throws Exception {
    currentMode = 0;
    IMatrix cuu = assembler.getCuu();
    IMatrix auu = assembler.getAuu();
    modalSolver.setModalProblem(cuu, auu);
    modalSolver.setNumOfModes(numberOfModes);
    modalSolver.setPrecision(precision);
    modalSolver.setSolverType(this.getSolverType());
    modalSolver.modalSolver();
    naturalFrequencies = new IVector(modalSolver.getEigenValues());
    for (int i = 0; i < numberOfModes; i++) {
      naturalFrequencies.setElement(i, Math.sqrt(naturalFrequencies.getElement(i)));
    }
    naturalVibrationModes = modalSolver.getEigenVectors();

    // Setting mode displacements to each degree of freedom
    // and persisting it in many files
    for (int i = 0; i < numberOfModes; i++) {
      currentMode++;
      assembler.setXu(naturalVibrationModes.getColumn(i));
      assembler.update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);
    }
  }

  @Override
  public Assembler getAssembler() {
    return this.assembler;
  }

  @Override
  public void setAssembler(Assembler asb) {
    this.assembler = asb;
    asb.init();
  }

  @Override
  public EigenvalueSolver getModalSolver() {
    return modalSolver;
  }

  @Override
  public void setModalSolver(EigenvalueSolver modSolver) {
    this.modalSolver = modSolver;
  }

  @Override
  public IVector getNaturalFrequencies() {
    return naturalFrequencies;
  }

  /**
   * Sets the natural frequencies.
   * @param natFreq the naturalFrequencies to set
   */
  public void setNaturalFrequencies(IVector natFreq) {
    this.naturalFrequencies = natFreq;
  }

  /**
   * Returns the natural vibration modes.
   * @return the naturalVibrationModes
   */
  public IMatrix getNaturalVibrationModes() {
    return naturalVibrationModes;
  }

  /**
   * Sets the natural vibration modes.
   * @param natVibModes the naturalVibrationModes to set
   */
  public void setNaturalVibrationModes(IMatrix natVibModes) {
    this.naturalVibrationModes = natVibModes;
  }

  @Override
  public int getNumberOfModes() {
    return numberOfModes;
  }

  @Override
  public void setNumberOfModes(int numModes) {
    this.numberOfModes = numModes;
  }

  @Override
  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }

  @Override
  public double getPrecision() {
    return precision;
  }

  @Override
  public void setPrecision(double prec) {
    this.precision = prec;
  }

  /**
   * Returns the current mode.
   * @return the currentMode
   */
  public int getCurrentMode() {
    return currentMode;
  }

  /**
   * Sets the current mode.
   * @param cm the currentMode to set
   */
  public void setCurrentMode(int cm) {
    this.currentMode = cm;
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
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
  
  
  public String getOutputFileIdentifier() {
    return "-MODE-";
  }

  public int getOutputSeqNumber() {
    return this.getCurrentMode();
  }
  
}