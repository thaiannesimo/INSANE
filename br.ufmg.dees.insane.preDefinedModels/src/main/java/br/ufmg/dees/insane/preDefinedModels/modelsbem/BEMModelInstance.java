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

package br.ufmg.dees.insane.preDefinedModels.modelsbem;


import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.preDefinedModels.geometry.GeometryEdge;
import br.ufmg.dees.insane.preDefinedModels.loadings.BEMLoadings;
import br.ufmg.dees.insane.preDefinedModels.main.Solver;
import br.ufmg.dees.insane.preDefinedModels.meshing.Mesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh;
import br.ufmg.dees.insane.preDefinedModels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.preDefinedModels.selectors.ConstitutiveModelSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.MaterialSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.SolutionSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

/**  */
public abstract class BEMModelInstance {

    private static Integer sizeFactor = 1;
    private static String factorLessCode = "";
    private static ArrayList<BemMesh> bemMesh;

    /**@param model A BemModel.
     * @param solution A Solution.
     * @param discretizationFactor An integer defining the overall discretization factor.
     * @param sFactor An integer defining an overall size factor. */
    public void create(BemModel model, Solution solution, int discretizationFactor, Integer sFactor) {

        sizeFactor = sFactor;

        bemMesh = new ArrayList<BemMesh>();
        model.setProblemDriver(new BemProblemDriver());

        // ---------------------------------------------------------------

        setUpModelParameters(model);
        MaterialSelector.set(model, solution);
        ConstitutiveModelSelector.set(model, solution);

        if (Solver.FOLDER_WITH_MODEL_PARAMTERS) { setModelIdentification(model); }

        if (!setUpMaterialParameters(model)) { throw new UnsupportedOperationException("\n\nUnable to set material parameters. \nUndefined material for chosen model. \n\n"); }

        // ---------------------------------------------------------------

        setUpGeometryAndDiscretizationParameters(model, bemMesh, discretizationFactor);
        for (int i = 0; i < bemMesh.size(); i++) { bemMesh.get(i).createBoundaryNodesAndElements(); }

        setParticularBoundaryConditions(bemMesh);

        // ---------------------------------------------------------------

        if (Solver.DOMAIN_DISCRETIZATION) {
            setUpDomainGeometryAndDiscretizationParameters(bemMesh);
            for (int i = 0; i < bemMesh.size(); i++) { bemMesh.get(i).createDomainNodesAndElements(); }
        }

        SolutionSelector.changeModelDueToChosenSolution(model);

        // ---------------------------------------------------------------

        BEMLoadings.setUpLoadingObjects(model);
        setUpLoadings(bemMesh);

        // ---------------------------------------------------------------

        if (Solver.ALLOW_STRAY_NODES) { setUpInternalControlNodesForTests(model); }

        // ---------------------------------------------------------------

        if (Solver.ELEMENTS_CONTINUITY.equals(Mesh.AS_DEFINED_BY_MODEL)) {
            setModelParticularDiscontinuity(bemMesh);
        } else { for (int i = 0; i < bemMesh.size(); i++) { bemMesh.get(i).setImposedElementDiscontinuities(); }
        }

        if (!Solver.ITERATIVE_STRATEGY.equals(IterativeStrategySelector.NONE)) { setIterativeStrategy(solution); }

        if (Solver.JUMP_START_LOAD) { setIterativeStrategyElasticJumpStart(solution); }

        // ---------------------------------------------------------------

        model.setLabel(model.getLabel() + "_" + Solver.ANALYSIS);

    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@param model A BemModel. */
    public abstract void setModelIdentification(BemModel model);

    /**@param model A BemModel. */
    public abstract void setUpModelParameters(BemModel model);

    /**@param model A BemModel.
     * @return A boolean. */
    public abstract boolean setUpMaterialParameters(BemModel model);

    /**@param model A BemModel.
     * @param bemMesh An ArrayList<BemMeshing>.
     * @param discretizationFactor An integer defining an overall discretization factor. */
    public abstract void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor);

    /**@param bemMesh An ArrayList<BemMeshing>.*/
    public abstract void setUpLoadings(ArrayList<BemMesh> bemMesh);

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /** @param bemMesh An ArrayList<BemMesh>. */
    public void setParticularBoundaryConditions(ArrayList<BemMesh> bemMesh) {
    }

    /**@param bemMesh An ArrayList<BemMesh>. */
    public void setUpDomainGeometryAndDiscretizationParameters(ArrayList<BemMesh> bemMesh) {

    }

    /**@param model A BemModel.*/
    public void setUpInternalControlNodesForTests(BemModel model) {
    }

    /**@param bemMesh An ArrayList<BemMesh>. */
    public void setModelParticularDiscontinuity(ArrayList<BemMesh> bemMesh) {
    }

    /**@param solution A Solution.
     * @return A boolean. */
    public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {
        return false;
    }

    /**@param solution A Solution.
     * @return A boolean. */
    public boolean setIterativeStrategyElasticJumpStartParameters(StaticEquilibriumPath solution) {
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

    /**@param solution A Solution. */
    public void setIterativeStrategyElasticJumpStart(Solution solution) {

        if (solution instanceof StaticEquilibriumPath) {

            if (setIterativeStrategyElasticJumpStartParameters((StaticEquilibriumPath) solution)) {
                return;

            } else {
                System.out.print("\nUnable to set elastic jump start. \n"
                        + "Chosen model does not define elastic jump start for chosen iterative strategy. \n"
                        + "Set JUMP_START_LOAD option to false or choose another type of iterative strategy. \n\n");
                throw new UnsupportedOperationException();

            }
        }

        System.out.print("\nUnable to set elastic jump start. \n"
                + "Chosen solution is incompatible with an elastic jump start. \n"
                + "Set JUMP_START_LOAD to false, or choose another type of solution. \n\n");
        throw new UnsupportedOperationException();

    }

    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------------------------------------------------------------------------------------

    /**@param model A BemModel.
     * @return A String. */
    public static String getModelLabel(BemModel model) {

        String s = "";

        if (Solver.FOLDER_WITH_MODEL_PARAMTERS) {
            s += factorLessCode + "_";
        }

        if (Solver.DOMAIN_DISCRETIZATION) {
            s += "D_";
            if (model.getGlobalAnalysisModel().getDominion() == 2) {
            	s += Solver.SHAPE_TYPE_2D + "_" + Solver.ELEMENTS_2D_GEOMETRY + "Cells_";
            }
            if (model.getGlobalAnalysisModel().getDominion() == 3) {
            	s += Solver.SHAPE_TYPE_3D + "_" + Solver.ELEMENTS_3D_GEOMETRY + "Cells_";
            }
        }
        
         if (Solver.ALLOW_STRAY_NODES) {
            s += "SN_";
        }

        if (model.getGlobalAnalysisModel().getDominion() == 2) {
        	s += Solver.SHAPE_TYPE_1D + "_";
        }
        if (model.getGlobalAnalysisModel().getDominion() == 3) {
        	s += Solver.SHAPE_TYPE_2D + "_" + Solver.ELEMENTS_2D_GEOMETRY;
        }

        s += "_" + Solver.ELEMENTS_CONTINUITY;

        if (Solver.ELEMENTS_CONTINUITY.equals(Mesh.IMPOSE_DISCONTINUITY)) {
            s += "s" + Solver.LAMBDA;
        } else if (Solver.ELEMENTS_CONTINUITY.equals(Mesh.IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS)) {
            DecimalFormat exp = new DecimalFormat("0.00");
            s += "s" + Solver.LAMBDA + "w" + exp.format(Solver.DELTA_THETA);
        }

        s += "_" + Solver.ASSEMBLER;

        if (!Solver.FIRST_BIE.equals(BemProblemDriver.NONE)) {
            s += "_[" + Solver.FIRST_BIE + "-" + Solver.FIRST_BIE_BOUNDARY_FORMULATION + "-" + Solver.FIRST_BIE_DOMAIN_FORMULATION + "]";
        }

        if (!Solver.SECOND_BIE.equals(BemProblemDriver.NONE)) {
            s += "_[" + Solver.SECOND_BIE + "-" + Solver.SECOND_BIE_BOUNDARY_FORMULATION + "-" + Solver.SECOND_BIE_DOMAIN_FORMULATION + "]";
        }

        if (Solver.ANALYSIS.equals(SolutionSelector.STATIC_EQUILIBRIUM_PATH)) {

            s += "_" + Solver.NON_LINEAR_INITIAL_FIELD;

            s += "_" + Solver.ITERATIVE_STRATEGY;

            if (Solver.JUMP_START_LOAD) {
                s += "J";
            }

        }

        s += "_" + Solver.MATERIAL;

        return s;

    }

    /** */
    public static void locateAllNodesOnPerimeter() {

        double accumlatedPerimeter = 0.0;

        for (int j = 0; j < bemMesh.size(); j++) {
            accumlatedPerimeter = bemMesh.get(j).locateAllNodesOnPerimeter(accumlatedPerimeter);
        }
        for (int j = 0; j < bemMesh.size(); j++) {
            if (bemMesh.get(j) instanceof BemMesh2D) {
                boundaryNodesReorganization(bemMesh.get(j).getModel());
            }
        }

    }

    /**@param model A BemModel. */
    private static void boundaryNodesReorganization(BemModel model) {

        ArrayList<Node> tempNodesList = new ArrayList<Node>();

        while (model.getNumberOfActiveBoundaryNodes() != 0) {

            BemNode n = getFisrtActiveNode(model);
            double p = n.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);

            for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
                BemNode c = (BemNode) nl.next();
                if (!c.isInternal()) {
                    if (c.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0) <= p) {
                        p = c.getNodeValues(GeometryEdge.ETA).getDoublePointValue(0);
                        n = c;
                    }
                }
            }

            if (!tempNodesList.contains(n)) {
                tempNodesList.add(n);
                model.getNodesList().remove(n);
            }
        }

        for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
            tempNodesList.add(nl.next());
        }

        model.getNodesList().clear();

        for (Iterator<Node> nl = tempNodesList.iterator(); nl.hasNext();) {
            model.getNodesList().add(nl.next());
        }

    }


    /**@param model A BemModel.
     * @return A BemNode. */
    private static BemNode getFisrtActiveNode(BemModel model) {
        for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
            BemNode c = (BemNode) nl.next();
            if (c.isActive() && !c.isInternal()) { return c; }
        }
        throw new UnsupportedOperationException();
    }




}
