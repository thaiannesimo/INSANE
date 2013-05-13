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

package br.ufmg.dees.insane.preDefinedModels.selectors;

import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.solverAdapter.BEMSolverAdapter;
import br.ufmg.dees.insane.solution.solverAdapter.FEMSolverAdapter;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

/** */
public abstract class SolutionSelector {

    public static final String STEADY_STATE = "SS";
    public static final String STATIC_EQUILIBRIUM_PATH = "SEP";

    /**@param currentNumberOfSteps An int.
     * @return A Solution. */
    public static Solution create(int currentNumberOfSteps) {

        if (Solver.ANALYSIS.equals(STEADY_STATE)) {

            if (Solver.METHOD.equals(MethodSelector.FEM)) {
                SteadyState solution = new SteadyState();
                return solution;
            }

            if (Solver.METHOD.equals(MethodSelector.BEM)) {
                BemSteadyState solution = new BemSteadyState();
                return solution;
            }

        }

        if (Solver.ANALYSIS.equals(STATIC_EQUILIBRIUM_PATH)) {

            StaticEquilibriumPath solution = new StaticEquilibriumPath();
            StandardNewtonRaphson step = new StandardNewtonRaphson();

            step.setTolerance(Solver.CONVERGENCE_TOLERANCE);
            step.setConvType((byte) Solver.CONVERGENCE_TYPE);
            step.setNumMaxIterations(100);

            if (Solver.METHOD.equals(MethodSelector.FEM)) { step.setSolverAdapter(new FEMSolverAdapter()); }
            if (Solver.METHOD.equals(MethodSelector.BEM)) { step.setSolverAdapter(new BEMSolverAdapter()); }

            solution.setStep(step);
            solution.setNumMaxSteps(currentNumberOfSteps);

            return solution;

        }

        System.out.print("\n\nUndefined type of solution. \n\n");
        throw new UnsupportedOperationException();

    }

    /**@param model A BemModel. */
    public static void changeModelDueToChosenSolution(BemModel model) {

        if (Solver.ANALYSIS.equals(STEADY_STATE)) {

            // (* Deactivating all automatic generated internal elements.
            // They are still used to interpolate nodal evaluated
            // variables during visual post-processing. *)
            model.deactivateAllInternalElements();

        }

        if (Solver.ANALYSIS.equals(STATIC_EQUILIBRIUM_PATH)) {
        }

    }




}
