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
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.notifications.EventNotifier;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

/**
 * A class defining a solution for the discretized equation Ax" + Bx' + Cx = R - F.
 * @author Jamile Fuina, Roque Pitangueira
 * @since March 2005
 *///                                         HM  implements Observer
public abstract class Solution extends Observable implements Observer {

  private int solverType;
  private int GlobalSolverType;
  private int LocalSolverType;
  private int GlobalLocalSolverType;
  private int GlobalLocalIterations;
 
  //LORENA BEGIN
  private boolean isGlobalAnalysis;
  //LORENA END
  
  /** Instance who mail events to the classes who listen to this one. */
  protected EventNotifier eventNotifier = new EventNotifier(this);

  /**
   * Solves the discretized equation Ax" + Bx' + Cx = R - F.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit)
   */
  public abstract void execute() throws Exception;

  /**
   * Returns this Assembler.
   * @return this Assembler
   */
  public abstract Assembler getAssembler();

  /**
   * Sets the assembler.
   * @param assembler the assembler to set.
   */
  public abstract void setAssembler(Assembler assembler);

  @Override
  public synchronized void addObserver(Observer arg0) {
    super.addObserver(arg0);
  }

  /**
   * Returns the loadCombination.
   * @return the loadCombination
   */
  public abstract LoadCombination getLoadCombination();

  /**
   * Returns the restraintCombination.
   * @return the restraintCombination
   */
  public abstract ValueCombination getRestraintCombination();

  /**
   * Sets LoadCombination.
   * @param loadCombination the loadCombination to set
   */
  public abstract void setLoadCombination(LoadCombination loadCombination);

  /**
   * Sets RestraintCombination.
   * @param rc the restraintCombination to set
   */
  public abstract void setRestraintCombination(ValueCombination rc);

  /**
   * Returns a list with all instanciable solutions.
   * @return A list with all instanciable solutions.
   */
  public static ArrayList<Solution> getInstanciables() {
    ArrayList<Solution> iss = new ArrayList<Solution>();
    iss.add(new SteadyState());
    iss.add(new StaticEquilibriumPath());
    iss.add(new ModalVibration());
    iss.add(new AccelerationSuperposition());
    iss.add(new DisplacementSuperposition());
    iss.add(new CentralDifference());
    iss.add(new NewmarkBeta());
    iss.add(new WilsonTheta());
    iss.add(new GlobalLocal());
    return iss;
  }

  /**
   * Checks if an given analysisModel is combinable with this solution.
   * @param am The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this solution.
   */
  public abstract boolean isCombinable(AnalysisModel am);

  /**
   * Generates a list of the solutions that combine with a given analysis model.
   * @param am The given analysis model
   * @return An array with the solutions that combine with the given analysis model
   */
  public static ArrayList<Solution> getCombinables(AnalysisModel am) {
    ArrayList<Solution> solList = new ArrayList<Solution>();
    ArrayList<Solution> all = Solution.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Solution a = all.get(i);
      if (a.isCombinable(am) && !(a.getClass().getSimpleName().equals(am.getLabel()))) {
        solList.add(a);
      }
    }
    return solList;
  }

  /**
   * Creates an instance of AnalysisModel according with its label.
   * @param am The string label of the analysis model to be created
   * @return An instance of AnalysisModel according with its label
   */
  public static Solution createInstance(String am) {
    ArrayList<Solution> all = Solution.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Solution a = all.get(i);
      if (a.getClass().getSimpleName().equals(am.trim())) {
        return a;
      }
    }
    return null;
  }

  /**
   * Returns solver type.
   * @return solvertype
   */
  public int getSolverType() {
    return solverType;
  }

  /**
   * Sets solver type.
   * @param solverType solverType
   */
  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }

  /**
   * Returns GlobalSolverType.
   * @return GlobalSolverType
   */
  public int getGlobalSolverType() {
    return GlobalSolverType;
  }

  /**
   * Sets GlobalSolverType.
   * @param globalSolverType GlobalSolverType
   */
  public void setGlobalSolverType(int globalSolverType) {
    this.GlobalSolverType = globalSolverType;
  }

  /**
   * Returns LocalSolverType.
   * @return LocalSolverType
   */
  public int getLocalSolverType() {
    return LocalSolverType;
  }

  /**
   * Sets LocalSolverType.
   * @param localSolverType LocalSolverType
   */
  public void setLocalSolverType(int localSolverType) {
    this.LocalSolverType = localSolverType;
  }

  /**
   * Returns GlobalLocalSolverType.
   * @return GlobalLocalSolverType
   */
  public int getGlobalLocalSolverType() {
    return GlobalLocalSolverType;
  }

  /**
   * Sets GlobalLocalSolverType.
   * @param globalLocalSolverType globalLocalSolverType
   */
  public void setGlobalLocalSolverType(int globalLocalSolverType) {
    this.GlobalLocalSolverType = globalLocalSolverType;
  }

  /**
   * Returns GlobalLocalIterations.
   * @return GlobalLocalIterations
   */
  public int getGlobalLocalIterations() {
    return GlobalLocalIterations;
  }

  /**
   * Sets GlobalLocalIterations.
   * @param globalLocalIterations globalLocalIterations
   */
  public void setGlobalLocalIterations(int globalLocalIterations) {
    GlobalLocalIterations = globalLocalIterations;
  }
  
  // HM
  @Override
  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(arg);
  }
  
  public void addPropertyChangeListener(PropertyChangeListener pcl) {
    eventNotifier.addPropertyChangeListener(pcl);
  }
  
  //Lorena BEGIN
  public void setIsGlobalAnalysis(boolean isGlobalAnalysis) {
    this.isGlobalAnalysis = isGlobalAnalysis;
  }
  public boolean getIsGlobalAnalysis() {
    return this.isGlobalAnalysis;
  }
  //Lorena END
  
}