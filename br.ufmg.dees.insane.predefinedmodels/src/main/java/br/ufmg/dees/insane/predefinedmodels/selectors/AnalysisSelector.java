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

package br.ufmg.dees.insane.predefinedmodels.selectors;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.MethodSelector;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.solveradapter.BemSolverAdapter;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonBem;

/**
 * AnalysisSelector class.
 */
public abstract class AnalysisSelector {

  public static final String AUTO = "AUTO";
  public static final String STEADY_STATE = "SS";
  public static final String STATIC_EQUILIBRIUM_PATH = "SEP";

  // Solver types (only for linear elastic analysis - still needs generalization):

  public static final String CROUT = "CROUT";
  public static final String CHOLESKY = "CHOLESKY";
  public static final String PRE_CONDITIONED_CONJUGATE_GRADIENTS = "PCCG";
  public static final String BABUSKA = "BABUSKA";

  /**
   * create method.
   * @param currentNumberOfSteps An int
   * @return A Solution.
   */
  public static Solution create(int currentNumberOfSteps) {

    if (Solver.getAnalysis().equals(STEADY_STATE)) {

      if (Solver.getMethod().equals(MethodSelector.FEM)) {
        SteadyState solution = new SteadyState();
        solution.setSolverType(selectSolver());
        return solution;
      }

      if (Solver.getMethod().equals(MethodSelector.BEM)) {
        BemSteadyState solution = new BemSteadyState();
        solution.setSolverType(selectSolver());
        return solution;
      }

    }

    if (Solver.getAnalysis().equals(STATIC_EQUILIBRIUM_PATH)) {

      StandardNewtonRaphsonBem step = new StandardNewtonRaphsonBem();

      step.setTolerance(Solver.getConvergenceTolerance());
      step.setConvType((byte) Solver.getConvergenceType());
      step.setNumMaxIterations(Solver.getMaxNumberOfIterations());

      if (Solver.getToleranceControl()) {
        step.getToleranceControl().setCurrentTolerance(Solver.getConvergenceTolerance());
        step.getToleranceControl().setControled(Solver.getToleranceControl());
        step.getToleranceControl().setIterationControl(Solver.getNumberOfIterationsToChangeTolerance());
        step.getToleranceControl().setIncFactor(Solver.getToleranceIncrementFactor());
        step.getToleranceControl().setToleranceLimit(Solver.getToleranceLimit());
      }

      if (Solver.getMethod().equals(MethodSelector.FEM)) {
        step.setSolverAdapter(new FemSolverAdapter());
      }
      if (Solver.getMethod().equals(MethodSelector.BEM)) {
        step.setSolverAdapter(new BemSolverAdapter());
      }

      StaticEquilibriumPath solution = new StaticEquilibriumPath();
      solution.setStep(step);
      solution.setNumMaxSteps(currentNumberOfSteps);

      return solution;

    }

    System.out.print("\n\nUndefined type of solution. \n\n");
    throw new UnsupportedOperationException();

  }

  /**
   * Defines the solver type for evaluation of linear algebraic systems.
   * @return An integer.
   */
  public static int selectSolver() {

    int sType = 0;

    if (Solver.getSolverType().equals(CROUT)) {
      sType = 0;
    }
    if (Solver.getSolverType().equals(CHOLESKY)) {
      sType = 1;
    }
    if (Solver.getSolverType().equals(PRE_CONDITIONED_CONJUGATE_GRADIENTS)) {
      sType = 3;
    }
    if (Solver.getSolverType().equals(BABUSKA)) {
      sType = 4;
    }

    return sType;

  }

  /**
   * @param model A BemModel.
   * @param progressiveCellActivation A boolean.
   */
  public static void changeModelDueToChosenSolution(BemModel model, boolean progressiveCellActivation) {

    if (Solver.getAnalysis().equals(STEADY_STATE)) {

      // (* Deactivating all automatic generated internal elements.
      // They are still used to interpolate nodal evaluated
      // variables during visual post-processing. *)
      model.deactivateAllInternalElements();

    }

    if (Solver.getAnalysis().equals(STATIC_EQUILIBRIUM_PATH)) {
      if (progressiveCellActivation) {
        model.deactivateAllInternalElementsAndItsIncidences();
      }
    }

  }

  /**
   * Checks AnalysisType.
   */
  public static void checkAnalysisType() {

    if (Solver.getAnalysis().equals(AnalysisSelector.AUTO)) {
      if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
        Solver.setAnalysisType(STEADY_STATE);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ORTHOTROPIC)) {
        Solver.setAnalysisType(STEADY_STATE);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_JU)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_LEMAITRE_CHABOCHE)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
        Solver.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      System.out.print("\n\nCould not defined analysis type by using the problem materials. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * Checks MethodType.
   */
  public static void checkMethodType() {

    if (Solver.getMethod().equals(MethodSelector.AUTO)) {
      if (Solver.getProblem().toString().split("_")[0].equals("BEM")) {
        Solver.setMethod(MethodSelector.BEM);
        return;
      }
      if (Solver.getProblem().toString().split("_")[0].equals("FEM")) {
        Solver.setMethod(MethodSelector.FEM);
        return;
      }
      System.out.print("\n\nCould not defined method by using problem name. \n\n");
      throw new UnsupportedOperationException();
    }

  }

}