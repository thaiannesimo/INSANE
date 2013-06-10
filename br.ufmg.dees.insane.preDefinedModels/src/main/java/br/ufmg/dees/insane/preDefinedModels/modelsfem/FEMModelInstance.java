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

package br.ufmg.dees.insane.preDefinedModels.modelsfem;

import java.util.ArrayList;

import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.problemDriver.Parametric;
import br.ufmg.dees.insane.model.femModel.problemDriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.preDefinedModels.loadings.FEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshingfem.FemMesh;
import br.ufmg.dees.insane.preDefinedModels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.SolutionSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

/**  */
public abstract class FEMModelInstance {

    private static Integer sizeFactor = 1;
    private static String factorLessCode = "";
    private static ArrayList<FemMesh> femMesh;

    /**@param model A BemModel.
     * @param solution A Solution.
     * @param discretizationFactor An integer defining the overall discretization factor.
     * @param sFactor An integer defining an overall size factor. */
    public void create(FemModel model, Solution solution, int discretizationFactor, Integer sFactor) {

        sizeFactor = sFactor;

        femMesh = new ArrayList<FemMesh>();

        if (Solver.ANALYSIS.equals(SolutionSelector.STEADY_STATE)) { model.setProblemDriver(new Parametric()); }
        if (Solver.ANALYSIS.equals(SolutionSelector.STATIC_EQUILIBRIUM_PATH)) { model.setProblemDriver(new PhysicallyNonLinear()); }

        // ---------------------------------------------------------------

        setUpModelParameters(model);
        MaterialSelector.set(model, solution);
        ConstitutiveModelSelector.set(model, solution);

        PrescribedDegeneration dgn = new PrescribedDegeneration();
        dgn.setOriginalLabel("PrescribedDegeneration");
        dgn.setMaterial(model.getMaterialsList().get(0));
        model.add(dgn);

        if (Solver.FOLDER_WITH_MODEL_PARAMTERS) { setModelIdentification(model); }

        if (!setUpMaterialParameters(model)) { throw new UnsupportedOperationException("\n\nUnable to set material parameters. \nUndefined material for chosen model. \n\n"); }

        // ---------------------------------------------------------------

        setUpGeometryAndDiscretizationParameters(model, femMesh, discretizationFactor);
        for (int i = 0; i < femMesh.size(); i++) { femMesh.get(i).createDomainNodesAndElements(); }

        setParticularBoundaryConditions(femMesh);

        // ---------------------------------------------------------------

        FEMLoadings.setUpLoadingObjects(model);
        setUpLoadings(femMesh);

        // ---------------------------------------------------------------

        if (!Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.NONE)) { setIterativeStrategy(solution); }

        // ---------------------------------------------------------------

        model.setLabel(model.getLabel() + "_" + Solver.ANALYSIS);

    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@param model A BemModel. */
    public abstract void setModelIdentification(Model model);

    /**@param model A BemModel. */
    public abstract void setUpModelParameters(Model model);

    /**@param model A BemModel.
     * @return A boolean. */
    public abstract boolean setUpMaterialParameters(Model model);

    /**@param model A BemModel.
     * @param femMesh An ArrayList<FemMesh>.
     * @param discretizationFactor An integer defining an overall discretization factor. */
    public abstract void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor);

    /**@param femMesh An ArrayList<FemMesh>.*/
    public abstract void setUpLoadings(ArrayList<FemMesh> femMesh);

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /** @param femMesh An ArrayList<FemMesh>. */
    public void setParticularBoundaryConditions(ArrayList<FemMesh> femMesh) {
    }

    /**@param solution A Solution.
     * @return A boolean. */
    public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {
        return false;
    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@return The sizeFactor model code. */
    public Integer getSizeFactor() { return sizeFactor; }

    /**@param s A string */
    public void setFactorLessCode(String s) { factorLessCode = s; }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@param solution A Solution. */
    public void setIterativeStrategy(Solution solution) {

        if (solution instanceof StaticEquilibriumPath) {

            if (Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.LOAD_CONTROL)) {
                IterativeStrategySelector.setUplIterativeStrategy(1.0, (StaticEquilibriumPath) solution);
                return;

            } else if (setIterativeStrategyParameters((StaticEquilibriumPath) solution)) {
                return;

            } else {
                System.out.print("\nUnable to set iterative strategy. \n"
                        + "Chosen model does not define chosen strategy. Choose another type of iterative strategy. \n\n");
                throw new UnsupportedOperationException();

            }
        }

    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@param model A FemModel.
     * @return A String. */
    public static String getModelLabel(Model model) {

        String s = "";

        if (Solver.FOLDER_WITH_MODEL_PARAMTERS) {
            s += factorLessCode + "_";
        }

        if (model.getGlobalAnalysisModel().getDominion() == 2) {
        	s += Solver.SHAPE_TYPE_2D;
        }
        if (model.getGlobalAnalysisModel().getDominion() == 3) {
        	s += Solver.SHAPE_TYPE_3D;
        }

        if (Solver.ANALYSIS.equals(SolutionSelector.STATIC_EQUILIBRIUM_PATH)) {
            s += "_" + Solver.ITERATIVE_STRATEGY;
        }

        s += "_" + Solver.MATERIAL;

        return s;

    }

}
