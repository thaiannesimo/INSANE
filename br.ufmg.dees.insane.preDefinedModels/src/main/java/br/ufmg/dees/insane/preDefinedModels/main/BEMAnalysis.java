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

package br.ufmg.dees.insane.preDefinedModels.main;

import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.preDefinedModels.modelsbem.BEMModelCreator;
import br.ufmg.dees.insane.preDefinedModels.modelsbem.BEMModelInstance;
import br.ufmg.dees.insane.preDefinedModels.output.CompactOutput;
import br.ufmg.dees.insane.preDefinedModels.output.MaxValuesOutput;
import br.ufmg.dees.insane.preDefinedModels.output.SequenceOutput;
import br.ufmg.dees.insane.preDefinedModels.selectors.AssemblerSelector;
import br.ufmg.dees.insane.preDefinedModels.selectors.SolutionSelector;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

/** */
public class BEMAnalysis implements Observer {

    private BemModel model;
    private BemAssembler assembler;
    private Solution solution;
    private PersistenceAsXML persistence;

    private long currentStartingTime;
    private Integer currentDiscretizationFactor;
    private Integer currentParameterFactor;
    private Integer currentNumberOfSteps;

    private String subPath;
    private String modelId1;
    private String modelId2;

    /** */
    public void execute() {

        long overall = System.currentTimeMillis();

        for (int s = Solver.INITIAL_SIZE_FACTOR; s <= Solver.FINAL_SIZE_FACTOR; s += Solver.SIZE_FACTOR_STEP) {
            for (int i = Solver.INITIAL_DISCRETIZATION_FACTOR; i <= Solver.FINAL_DISCRETIZATION_FACTOR; i += Solver.DISCRETIZATION_FACTOR_STEP) {
                for (int j = Solver.INITIAL_NUMBER_OF_STEPS; j <= Solver.FINAL_NUMBER_OF_STEPS; j += Solver.NUMBER_OF_STEPS_STEP) {

                    currentParameterFactor = s;
                    currentDiscretizationFactor = i;
                    currentNumberOfSteps = j;

                    currentStartingTime = System.currentTimeMillis();

                    assembler = AssemblerSelector.create();
                    solution = SolutionSelector.create(currentNumberOfSteps);
                    model = BEMModelCreator.create(solution, currentDiscretizationFactor, currentParameterFactor);

                    if (Solver.solveConsistencyChecks(model)) {

                        setUpPersistence();

                        if (Solver.SOLVE) {

                            setUpAssembler();
                            try { solution.execute(); } catch (Exception e) { System.err.print("\n\n" + e.getMessage() + "\n\n"); }
                            writeAdditionalResults();

                        } else {

                            model.init();
                            printInputFile();
                            persistence.update(model, this);
                            update(model, this);

                        }
                    }
                }
            }
        }

        writeFileAndTimeInformation(overall);

    }

    /** {@inheritDoc} */
    public void update(Observable arg0, Object arg1) {

        String label = modelId2;
        String path = subPath;

        if (solution instanceof StaticEquilibriumPath) {
            if (((StaticEquilibriumPath) solution).getCurrentStep() != ((StaticEquilibriumPath) solution).getNumMaxSteps()) {
                label = ((StaticEquilibriumPath) solution).getNumMaxSteps() + "_" + ((StaticEquilibriumPath) solution).getCurrentStep();
                path = subPath + "\\" + modelId2 + "\\compactOutputPerStep";
            }
        }

        //print("-------------------------------------Printing compact output.\n");
        model.setLabel(label);
        float seconds = (System.currentTimeMillis() - currentStartingTime) / 1000F;
        CompactOutput.writeTestSolution(model, solution, path, seconds);

    }

    /** */
    private void setUpPersistence() {

        persistence = new PersistenceAsXML();

        subPath = model.getLabel();
        if (!Solver.SOLVE) { subPath += "_ONLY_MESH"; }

        String path = subPath;

        modelId1 = BEMModelInstance.getModelLabel(model);

        modelId2 = modelId1 + "_S" + currentParameterFactor + "_F" + currentDiscretizationFactor + "_N" + model.getNumberOfActiveBoundaryNodes();

        if (solution instanceof StaticEquilibriumPath) {
            modelId2 += "_" + currentNumberOfSteps + "steps";
            path = subPath + "\\" + modelId2;
        }

        persistence.init();

        persistence.setModel(model);
        persistence.setSolution(solution);
        persistence.setPath(Solver.MAIN_FOLDER);
        persistence.setFileName(modelId2);
        persistence.setSubPath(path);

        model.addObserver(persistence);
        model.addObserver(this);

    }

    /** */
    private void setUpAssembler() {

        assembler.setPrint(Solver.PRINT);
        assembler.setNumberOfThreads(Solver.THREADS_ASSEMBLY);
        assembler.setModel(model);

        solution.setAssembler(assembler);
        solution.setLoadCombination(model.getLoadCombinationsList().get(0));

        assembler.setLoading(model.getLoadCombinationsList().get(0).getLoadCasesList().get(0));

        printInputFile();

    }

    /** */
    private void printInputFile() {

//        (new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath)).mkdirs();
//        persistence.fillFileFromModelInputData();
//        persistence.serializeTreeIntoXMLDocument(Solver.MAIN_FOLDER + "RESULTS\\" + subPath + "\\input_" + modelId2 + ".xml");

    }

    /** */
    private void writeAdditionalResults() {

        model.setLabel(modelId1);

        print("\nPrinting maximum values by number of nodes.\n");
        MaxValuesOutput.printMaxValues(model, subPath, model.getNumberOfActiveBoundaryNodes(), MaxValuesOutput.BY_NUMBER_OF_NODES);

        if (Solver.INITIAL_SIZE_FACTOR != Solver.FINAL_SIZE_FACTOR) {
            print("Printing maximum values by size factor.\n");
            MaxValuesOutput.printMaxValues(model, subPath, currentParameterFactor, MaxValuesOutput.BY_SIZE_FACTOR);
        }

        if (Solver.INITIAL_NUMBER_OF_STEPS != Solver.FINAL_NUMBER_OF_STEPS) {
            print("Printing maximum values by number of steps.\n");
            MaxValuesOutput.printMaxValues(model, subPath, currentNumberOfSteps, MaxValuesOutput.BY_NUMBER_OF_NONLINEAR_STEPS);
        }

        print("Printing boundary values sequences.\n");
        model.setLabel(modelId2);
        BEMModelInstance.locateAllNodesOnPerimeter();
        SequenceOutput.printBoundarySequences(model, subPath);

    }

    /**@param overall A long */
    private void writeFileAndTimeInformation(long overall) {

        float seconds = (System.currentTimeMillis() - overall) / 1000F;

        MaxValuesOutput.printFileOperationsInformation(Solver.PRINT);
        SequenceOutput.printFileOperationsInformation(Solver.PRINT);
        CompactOutput.printFileOperationsInformation(Solver.PRINT);

        System.out.print(CompactOutput.printDateAndExectutionTime(seconds, Solver.PRINT));

    }

    /**@param s A String */
    private void print(String s) {
        if (Solver.PRINT) { System.out.print(s); }
    }

}
