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

package setuper;

import java.io.Serializable;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.GFemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.HpCloudAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSkyline;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssemblerSparce;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

/**
 * The Setuper is responsible for setting up the analysis parameters.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public abstract class Setuper  implements Serializable {
  
  private static final long serialVersionUID = 1L;
  
  /**
   * Configures the analysis.
   * @param sm A reference to the Simulation Manager
   */
  public void setUpAssembler(Model model, Solution solution) {
    Assembler assembler = initAssembler(model, solution);
    //Set the solution on the assembler:
    solution.setAssembler(assembler);
  }
  
  /**
   * Reset the analysis.
   */
  public abstract void resetToDefaultValues(Model model);
  
  
  
  /**
   * Applies the boundary conditions.
   * @param sm A reference to the Simulation Manager;
   * @param stateVarBcId The label of the state variable boundary condition combination;
   * @param dualVarBcId The label of the dual variable boundary condition combination.
   */
  public abstract void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId);
  
  /**
   * Applies the initial condition.
   * @param initialCondId The label of the initial condition.
   */
  public abstract void applyInitialCondition(Model model, InitialConditionSet ics);
  
  /**
   * Returns the appropriate assembler depending on the Model and the Solution classes.
   * @param model The model being analyzed
   * @param solution The solution class
   * @return The appropriate Assembler instance.
   */
  public static Assembler initAssembler(Model model, Solution solution) {    
    Assembler assembler = null;
    
    if (model instanceof XFemModel) {
      assembler = new XFemAssembler();
    } else if (model instanceof NonLocalFemModel) {
      if (solution.getSolverType() == SolverType.SuiteSparse) {
        assembler = new NonLocalFemAssemblerSparce();
      } else {
        assembler = new NonLocalFemAssembler();
      }
    } else if (model instanceof GFemModel) {
      if (solution instanceof GlobalLocal) {
        if (solution.getGlobalSolverType() == SolverType.SuiteSparse || solution.getGlobalSolverType() == SolverType.BabuskaSuiteSparse
            || solution.getLocalSolverType() == SolverType.SuiteSparse || solution.getLocalSolverType() == SolverType.BabuskaSuiteSparse
            || solution.getGlobalLocalSolverType() == SolverType.SuiteSparse
            || solution.getGlobalLocalSolverType() == SolverType.BabuskaSuiteSparse) {
          assembler = new GFemAssemblerSparse();
        } else {
          assembler = new GFemAssembler();
        }
      } else {
        if (solution.getSolverType() == SolverType.Flame) {
          assembler = new GFemAssemblerFlameMatrix();
        } else if (solution.getSolverType() == SolverType.PreConditionedConjugateGradientIncompleteCholesky) {
          assembler = new GFemAssemblerSkyline();
        } else if (solution.getSolverType() == SolverType.SuiteSparse || solution.getSolverType() == SolverType.BabuskaSuiteSparse) {
          assembler = new GFemAssemblerSparse();
        } else {
          assembler = new GFemAssembler();
        }
      }
    } else if (model instanceof HpCloudModel) {
      assembler = new HpCloudAssembler();
    } else if (model instanceof MfreeModel) {
      if (solution.getSolverType() == SolverType.PreConditionedConjugateGradientIncompleteCholesky) {
        assembler = new MfreeAssemblerSkyline();
      } else if (solution.getSolverType() == SolverType.Flame) {
        assembler = new MfreeAssemblerFlameMatrix();
      } else if (solution.getSolverType() == SolverType.SuiteSparse) {
        assembler = new MfreeAssemblerSparse();
      } else {
        assembler = new MfreeAssembler();
      }
    } else if (model instanceof BemModel) {
      if (solution instanceof BemSteadyState) {
        assembler = new BemExplicit();
      } else {
        assembler = new BemImplicit();
      }
    } else if (model instanceof FemModel) {
      if (solution.getSolverType() == SolverType.PreConditionedConjugateGradientIncompleteCholesky) {
        assembler = new FemAssemblerSkyline();
      } else if (solution.getSolverType() == SolverType.Flame) {
        assembler = new FemAssemblerFlameMatrix();
      } else if (solution.getSolverType() == SolverType.SuiteSparse) {
        assembler = new FemAssemblerSparse();
      } else {
        assembler = new FemAssembler();
      }
    }    
    assembler.setModel(model);    
    return assembler;
  }
 
}
