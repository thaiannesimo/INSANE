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

package br.ufmg.dees.insane.predefinedmodels.main;

import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel.AssemblerSelector;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemModelCreator;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemModelInstance;
import br.ufmg.dees.insane.predefinedmodels.output.CompactOutput;
import br.ufmg.dees.insane.predefinedmodels.output.MaxValuesOutput;
import br.ufmg.dees.insane.predefinedmodels.output.SequenceOutput;
import br.ufmg.dees.insane.predefinedmodels.selectors.AnalysisSelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

import java.util.Observable;
import java.util.Observer;

/**
 * BemAnalysis class.
 **/
public class BemAnalysis implements Observer {

  private BemModel model;
  private BemAssembler assembler;
  private Solution solution;
  private PersistenceAsXml persistence;

  private long currentStartingTime;
  private Integer currentDiscretizationFactor;
  private Integer currentParameterFactor;
  private Integer currentNumberOfSteps;

  private String subPath;
  private String modelId1;
  private String modelId2;

  /**
   * execute.
   */
  public void execute() {

    long overall = System.currentTimeMillis();

    for (int s = SolverPreDefinedModel.getSizeFactorInitial(); s <= SolverPreDefinedModel.getSizeFactorFinal(); s += SolverPreDefinedModel.getSizeFactorStep()) {
      for (int i = SolverPreDefinedModel.getDiscretizationFactorInitial(); i <= SolverPreDefinedModel.getDiscretizationFactorFinal(); i += SolverPreDefinedModel.getDiscretizationFactorStep()) {
        for (int j = SolverPreDefinedModel.getNumberOfStepsInitial(); j <= SolverPreDefinedModel.getNumberOfStepsFinal(); j += SolverPreDefinedModel.getNumberOfStepsStep()) {

          currentParameterFactor = s;
          currentDiscretizationFactor = i;
          currentNumberOfSteps = j;

          currentStartingTime = System.currentTimeMillis();

          assembler = AssemblerSelector.create();
          solution = AnalysisSelector.create(currentNumberOfSteps);
          model = BemModelCreator.create(solution, currentDiscretizationFactor, currentParameterFactor);

          if (SolverPreDefinedModel.solveConsistencyChecks(model)) {

            setUpPersistence();

            if (SolverPreDefinedModel.getSolve()) {

              setUpAssembler();
              try {
                solution.execute();
              } catch (Exception e) {
                System.err.print("\n\n" + e.getMessage() + "\n\n");
              }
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

    return;

  }

  @Override
  public void update(Observable arg0, Object arg1) {

    String label = modelId2;
    String path = subPath;
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    
    if (solution instanceof StaticEquilibriumPath) {
      if (((StaticEquilibriumPath) solution).getCurrentStep() != ((StaticEquilibriumPath) solution).getNumMaxSteps()) {
        label = ((StaticEquilibriumPath) solution).getNumMaxSteps() + "_" + ((StaticEquilibriumPath) solution).getCurrentStep();
        path = subPath + fsep + modelId2 + fsep + "compactOutputPerStep";
      }
    }

    // print("-------------------------------------Printing compact output.\n");
    model.setLabel(label);
    float seconds = (System.currentTimeMillis() - currentStartingTime) / 1000F;
    CompactOutput.writeTestSolution(model, solution, path, seconds);

    // Nodes results prints:
    if (solution instanceof StaticEquilibriumPath) {
      CompactOutput.writeNodalResults(model, solution, subPath + fsep + modelId2 + fsep + "nodalResults", ((StaticEquilibriumPath) solution).getCurrentStep(),
          ((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal());
    }

    // Summary results for linear elastic analysis:
    if (solution instanceof BemSteadyState) {
      CompactOutput.writeMaxMinMeanResults(model, solution, subPath + fsep + modelId2);
    }

  }

  /**
   * setUpPersistence.
   */
  private void setUpPersistence() {

    persistence = new PersistenceAsXml();

    subPath = model.getLabel();
    if (!SolverPreDefinedModel.getSolve()) {
      subPath += "_ONLY_MESH";
    }

    String path = subPath;
    String fsep = System.getProperty("file.separator");
    fsep = fsep.concat(fsep);
    
    modelId1 = BemModelInstance.getModelLabel(model);

    //modelId2 = modelId1 + "_S" + currentParameterFactor + "_F" + currentDiscretizationFactor + "_N"
    //+ model.getNumberOfActiveBoundaryNodes();
    
    modelId2 = "S" + currentParameterFactor + "_F" + currentDiscretizationFactor + "_N"
        + model.getNumberOfActiveBoundaryNodes();

    if (solution instanceof StaticEquilibriumPath) {
      modelId2 += "_" + currentNumberOfSteps + "steps";
      path = subPath + fsep + modelId2;
    }

    persistence.init();

    persistence.setModel(model);
    persistence.setSolution(solution);
    persistence.setPath(SolverPreDefinedModel.MAIN_FOLDER);
    persistence.setFileName(modelId2);
    persistence.setSubPath(path);

    model.addObserver(persistence);
    model.addObserver(this);

  }

  /**
   * setUpAssembler.
   */
  private void setUpAssembler() {

    assembler.setPrint(SolverPreDefinedModel.getPrint());
    assembler.setNumberOfThreads(SolverPreDefinedModel.getThreadsToAssembly());
    assembler.setModel(model);

    solution.setAssembler(assembler);
    solution.setLoadCombination(model.getLoadCombinationsList().get(0));

    assembler.setLoading(model.getLoadCombinationsList().get(0).getLoadCasesList().get(0));

    printInputFile();

  }

  /**
   * printInputFile.
   */
  private void printInputFile() {

    // (new File(Solver.MAIN_FOLDER + "RESULTS\\" + subPath)).mkdirs();
    // persistence.fillFileFromModelInputData();
    // persistence.serializeTreeIntoXMLDocument(Solver.MAIN_FOLDER + "RESULTS\\"
    // + subPath + "\\input_" + modelId2 + ".xml");

  }

  /**
   * writeAdditionalResults.
   */
  private void writeAdditionalResults() {

    model.setLabel(modelId1);

    print("\nPrinting maximum values by number of nodes.\n");
    MaxValuesOutput.printMaxValues(model, subPath, model.getNumberOfActiveBoundaryNodes(), MaxValuesOutput.BY_NUMBER_OF_NODES);

    if (SolverPreDefinedModel.getSizeFactorInitial() != SolverPreDefinedModel.getSizeFactorFinal()) {
      print("Printing maximum values by size factor.\n");
      MaxValuesOutput.printMaxValues(model, subPath, currentParameterFactor, MaxValuesOutput.BY_SIZE_FACTOR);
    }

    if (SolverPreDefinedModel.getNumberOfStepsInitial() != SolverPreDefinedModel.getNumberOfStepsFinal()) {
      print("Printing maximum values by number of steps.\n");
      MaxValuesOutput.printMaxValues(model, subPath, currentNumberOfSteps, MaxValuesOutput.BY_NUMBER_OF_NONLINEAR_STEPS);
    }

    print("Printing boundary values sequences.\n");
    model.setLabel(modelId2);
    BemModelInstance.locateAllNodesOnPerimeter();
    SequenceOutput.printBoundarySequences(model, subPath);

  }

  /**
   * writeFileAndTimeInformation.
   * @param overall A long
   **/
  private void writeFileAndTimeInformation(long overall) {

    final float seconds = (System.currentTimeMillis() - overall) / 1000F;

    MaxValuesOutput.printFileOperationsInformation(SolverPreDefinedModel.getPrint());
    SequenceOutput.printFileOperationsInformation(SolverPreDefinedModel.getPrint());
    CompactOutput.printFileOperationsInformation(SolverPreDefinedModel.getPrint());

    System.out.print(CompactOutput.printDateAndExectutionTime(seconds, SolverPreDefinedModel.getPrint()));

  }

  /**
   * Prints.
   * @param s A String
   **/
  private void print(String s) {
    if (SolverPreDefinedModel.getPrint()) {
      System.out.print(s);
    }
  }

  /**
   * Returns the model.
   * @return The model
   **/
  public BemModel getBemModel() {
    return model;
  }
  
//  public void checkNodeControlForBEWithDiscontinuity(Solution solution) {
//    if (solution instanceof StaticEquilibriumPath) {
//
//      String ctrlNode = ((StaticEquilibriumPath) solution).getStep().getIterativeStrategy().nodeControl;
//          
//      for (int i = 0; i < model.getGeometricNodesList().size() ; i++) {
//        if (ctrlNode.equals(model.getGeometricNodesList().get(i).getLabel())) {
//          // encontra o novo nó mais p´roximo e guarda a label do nó numa variavel string
//          // altera  solution.iteractiveStrategy[0].nodeControl["label"]
//          // retorna, sem fazer mais nada        
//        }
//      }
//      Double[] params = new Double[] { ctrlNode, 1., +1.0 };
//      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy((StaticEquilibriumPath)solution, params);
//      return;
//    }
//  }
  
  

}