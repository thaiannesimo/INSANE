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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.AssemblerSelector;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.MethodSelector;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.solveradapter.BemSolverAdapter;
import br.ufmg.dees.insane.solution.solveradapter.BemSolverAdapterFlame;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonBem;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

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
  public static final String FLAME = "FLAME";

  /**
   * create method.
   * @param currentNumberOfSteps An int
   * @return A Solution.
   */
  public static Solution create(int currentNumberOfSteps) {

    if (SolverPreDefinedModel.getAnalysis().equals(STEADY_STATE)) {

      if (SolverPreDefinedModel.getMethod().equals(MethodSelector.FEM)) {
        SteadyState solution = new SteadyState();
        solution.setSolverType(selectSolver());
        return solution;
      }

      if (SolverPreDefinedModel.getMethod().equals(MethodSelector.BEM)) {
        BemSteadyState solution = new BemSteadyState();
        solution.setSolverType(selectSolver());
        return solution;
      }

    }

    if (SolverPreDefinedModel.getAnalysis().equals(STATIC_EQUILIBRIUM_PATH)) {

      StandardNewtonRaphsonBem step = new StandardNewtonRaphsonBem();

      step.setTolerance(SolverPreDefinedModel.getConvergenceTolerance());
      step.setConvType((byte) SolverPreDefinedModel.getConvergenceType());
      step.setNumMaxIterations(SolverPreDefinedModel.getMaxNumberOfIterations());
            
      if (SolverPreDefinedModel.getToleranceControl()) {
        step.getToleranceControl().setCurrentTolerance(SolverPreDefinedModel.getConvergenceTolerance());
        step.getToleranceControl().setControled(SolverPreDefinedModel.getToleranceControl());
        step.getToleranceControl().setIterationControl(SolverPreDefinedModel.getNumberOfIterationsToChangeTolerance());
        step.getToleranceControl().setIncFactor(SolverPreDefinedModel.getToleranceIncrementFactor());
        step.getToleranceControl().setToleranceLimit(SolverPreDefinedModel.getToleranceLimit());
      }

      if (SolverPreDefinedModel.getMethod().equals(MethodSelector.FEM)) {
        step.setSolverAdapter(new FemSolverAdapter());
      }
      if (SolverPreDefinedModel.getMethod().equals(MethodSelector.BEM)) {
        if (SolverPreDefinedModel.getSolverType().equals(AnalysisSelector.FLAME)) {
          step.setSolverAdapter(new BemSolverAdapterFlame());
        } else {
          step.setSolverAdapter(new BemSolverAdapter());
        }
      }

      StaticEquilibriumPath solution = new StaticEquilibriumPath();
      solution.setSolverType(selectSolver());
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
  public static SolverType selectSolver() {

    SolverType solverType = null;

    if (SolverPreDefinedModel.getSolverType().equals(CROUT)) {
      solverType = SolverType.Crout;
    }
    if (SolverPreDefinedModel.getSolverType().equals(CHOLESKY)) {
      solverType = SolverType.Cholesky;
    }
    if (SolverPreDefinedModel.getSolverType().equals(PRE_CONDITIONED_CONJUGATE_GRADIENTS)) {
      solverType = SolverType.PreConditionedConjugateGradient;
    }
    if (SolverPreDefinedModel.getSolverType().equals(BABUSKA)) {
      //TODO: verify if BABUSKA refers to BabuskaPccgDiag
      solverType = SolverType.BabuskaPccgDiag;
    }
    if (SolverPreDefinedModel.getSolverType().equals(FLAME)) {
      solverType = SolverType.Flame;
    }
    return solverType;

  }

  /**
   * changeModelDueToChosenSolution.
   * @param model A BemModel.
   * @param progressiveCellActivation A boolean.
   */
  public static void changeModelDueToChosenSolution(BemModel model, boolean progressiveCellActivation) {

    if (SolverPreDefinedModel.getAnalysis().equals(STEADY_STATE)) {

      // (* Deactivating all automatic generated internal elements.
      // They are still used to interpolate nodal evaluated
      // variables during visual post-processing. *)
      if (SolverPreDefinedModel.getSolve()) {
//        model.deactivateAllInternalElements();
      }
    }

    if (SolverPreDefinedModel.getAnalysis().equals(STATIC_EQUILIBRIUM_PATH)) {
      if (progressiveCellActivation) {
        model.deactivateAllInternalElementsAndItsIncidences();
      }
    }

  }

  /**
   * Checks AnalysisType.
   */
  public static void checkAnalysisType() {

    if (SolverPreDefinedModel.getAnalysis().equals(AnalysisSelector.AUTO)) {
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
        SolverPreDefinedModel.setAnalysisType(STEADY_STATE);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_JU)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LEMAITRE_CHABOCHE)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
        return;
      }
      if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
        SolverPreDefinedModel.setAnalysisType(STATIC_EQUILIBRIUM_PATH);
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

    if (SolverPreDefinedModel.getMethod().equals(MethodSelector.AUTO)) {
      if (SolverPreDefinedModel.getProblem().toString().split("_")[0].equals("BEM")) {
        SolverPreDefinedModel.setMethod(MethodSelector.BEM);
        return;
      }
      if (SolverPreDefinedModel.getProblem().toString().split("_")[0].equals("FEM")) {
        SolverPreDefinedModel.setMethod(MethodSelector.FEM);
        return;
      }
      System.out.print("\n\nCould not defined method by using problem name. \n\n");
      throw new UnsupportedOperationException();
    }

  }

}