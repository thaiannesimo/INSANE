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
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

/**
 * A class defining a solution for the discretized equation Ax" + Bx' + Cx = R - F.
 * @author Jamile Fuina, Roque Pitangueira
 * @since March 2005
 */
public abstract class Solution extends Observable {

  private SolverType solverType;
  private SolverType GlobalSolverType;
  private SolverType LocalSolverType;
  private SolverType GlobalLocalSolverType;
  private int GlobalLocalIterations;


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
  public SolverType getSolverType() {
    return solverType;
  }

  /**
   * Sets solver type.
   * @param solverType solverType
   */
  public void setSolverType(SolverType solverType) {
    this.solverType = solverType;
  }

  /**
   * Returns GlobalSolverType.
   * @return GlobalSolverType
   */
  public SolverType getGlobalSolverType() {
    return GlobalSolverType;
  }

  /**
   * Sets GlobalSolverType.
   * @param globalSolverType GlobalSolverType
   */
  public void setGlobalSolverType(SolverType globalSolverType) {
    this.GlobalSolverType = globalSolverType;
  }

  /**
   * Returns LocalSolverType.
   * @return LocalSolverType
   */
  public SolverType getLocalSolverType() {
    return LocalSolverType;
  }

  /**
   * Sets LocalSolverType.
   * @param localSolverType LocalSolverType
   */
  public void setLocalSolverType(SolverType localSolverType) {
    this.LocalSolverType = localSolverType;
  }

  /**
   * Returns GlobalLocalSolverType.
   * @return GlobalLocalSolverType
   */
  public SolverType getGlobalLocalSolverType() {
    return GlobalLocalSolverType;
  }

  /**
   * Sets GlobalLocalSolverType.
   * @param globalLocalSolverType globalLocalSolverType
   */
  public void setGlobalLocalSolverType(SolverType globalLocalSolverType) {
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
  
  public enum SolutionType {
    SteadyState("Steady State"),
    InfluenceLine("Influence Line"),
    StaticEquilibriumPath("Static Equilibrium Path"),
    ModalVibration("Modal Vibration"),
    NewmarkBeta("Newmark Beta"),
    AccelerationSuperposition("Acceleration Superposition"),
    DisplacementSuperposition("Displacement Superposition"),
    CentralDifference("Central Difference"),
    WilsonTheta("Wilson Theta"),
    NonLinearNewmarkBeta("NonLinear Newmark Beta"),
    NonLinearWilsonTheta("NonLinear Wilson Theta"),
    GlobalLocal("Global Local"),
    BemSteadyState("Bem Steady State")
    ;
    
    private String label;
    
    private SolutionType(String name) {
      this.setLabel(name);
    }

    public String getLabel() {
      return label;
    }

    public void setLabel(String label) {
      this.label = label;
    }

    /**
     * @param name
     * @return
     */
    public static SolutionType getSolutionType(String solutionName) {
      for (SolutionType solutionType : SolutionType.values()) {
        if (solutionType.name().equals(solutionName)) {
          return solutionType;
        }
      }
      return null;
    }
    
    /**
     * @param solution
     * @return
     */
    public static String getSolutionName(Solution solution) {
      for (SolutionType solutionType : SolutionType.values()) {
        if (solutionType.getClass().getCanonicalName().equals(solution.getClass().getCanonicalName())) {
          return solutionType.getClass().getName();
        }
      }
      return null;
    }
  }
  
  public static class SolutionFactory {
    
    /**
     * The factory method to create a object Assembler.
     * @param solutionType 
     * @return a new Assembler corresponding to the input parameters
     * @throws Exception 
     */
    public static Solution createInstance(SolutionType solutionType) throws Exception {
      switch (solutionType) {
        case SteadyState:
          return new SteadyState();
        case InfluenceLine:
          return new InfluenceLine();
        case StaticEquilibriumPath:
          return new StaticEquilibriumPath();
        case ModalVibration:
          return new ModalVibration();
        case NewmarkBeta:
          return new NewmarkBeta();
        case AccelerationSuperposition:
          return new AccelerationSuperposition();
        case DisplacementSuperposition:
          return new DisplacementSuperposition();
        case CentralDifference:
          return new CentralDifference();
        case WilsonTheta:
          return new WilsonTheta();
        case NonLinearNewmarkBeta:
          return new NonLinearNewmarkBeta();
        case NonLinearWilsonTheta:
          return new NonLinearWilsonTheta();
        case GlobalLocal:
          return new GlobalLocal();
        case BemSteadyState:
          return new BemSteadyState();
        default:
          throw new Exception("Invalid Solution Class");
      }
    }
    
  }
 
}