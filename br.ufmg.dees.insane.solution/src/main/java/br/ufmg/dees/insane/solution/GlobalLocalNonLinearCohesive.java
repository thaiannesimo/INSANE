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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import no.uib.cipr.matrix.Matrix;
import no.uib.cipr.matrix.Vector;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.computeInteractionIntegral;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.stressMethod;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * A class representing a Non-Linear Solver using a Global-Local strategy.
 *
 * @author Mohammad Malekan, Felicio Bruzzi
 * @since November 2016, last modified January 2017
 */
public class GlobalLocalNonLinearCohesive extends StaticEquilibriumPath implements Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private Step step;
  private IterativeStrategy[] iterativeStrategy;
  private LoadCombination loadCombination;
  private int numMaxStepsLocal;

  public static final String STEP = "STEP";
  public static final String NUM_MAX_STEPS = "NUM_MAX_STEPS";
  public static final String NUM_MAX_ITERATIONS = "NUM_MAX_ITERATIONS";
  public static final String TOLERANCE = "TOLERANCE";
  public static final String CONVERGENCE_TYPE = "CONVERGENCE_TYPE";
  public static final String ITERATIVE_STRATEGY = "ITERATIVE_STRATEGY";

  private Step stepLocal;
  private IterativeStrategy[] iterativeStrategyLocal;
  private LoadCombination loadCombinationLocal;

  public static final String STEP_LOCAL = "STEP_LOCAL";
  public static final String NUM_MAX_STEPS_LOCAL = "NUM_MAX_STEPS_LOCAL";
  public static final String NUM_MAX_ITERATIONS_LOCAL = "NUM_MAX_ITERATIONS_LOCAL";
  public static final String TOLERANCE_LOCAL = "TOLERANCE_LOCAL";
  public static final String CONVERGENCE_TYPE_LOCAL = "CONVERGENCE_TYPE_LOCAL";
  public static final String ITERATIVE_STRATEGY_LOCAL = "ITERATIVE_STRATEGY_LOCAL";
  private int currentStepLocal = 0;

  private final LinearEquationSystems sel = new LinearEquationSystems();
  //  private Assembler step.getAssembler();
  // private Assembler localAssembler;
  private Assembler localAssembler;
  //  private Assembler localAssembler2; teste de impl
  private ArrayList<Assembler> localAssemblerList;
  // private String localPath;
  private String globalPath;
  private ArrayList<String> localPath;
  private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
  private ValueCombination restraintCombination;
  private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
  //  private int iterNumber;
  // private ArrayList<Integer> localElements;
  private ArrayList<String> globalEnrichedNodes;
  // if information "0" local comes from global element
  private ArrayList<String> localEnricherList;
  private String enrichmentType;
  private int GlobalSolverType;
  // private int LocalSolverType;
  private IPoint3d crackTipPoint;
  private int localStepCounter = 0;
  private boolean isWithCrackPropagation = false;



  @Override
  public Assembler getAssembler() {
    return this.step.getAssembler();
  }


  @Override
  public void setAssembler(Assembler asb) {
    this.step.setAssembler(asb);
  }


  /** {@inheritDoc} */
  public Assembler getLocalAssembler() {
    return this.stepLocal.getAssembler();
  }

  /** {@inheritDoc} */
  public void setLocalAssembler(Assembler asb) {
    this.stepLocal.setAssembler(asb);
    if (localStepCounter == 0) {
      asb.init();
    }
  }

  // /** {@inheritDoc} */ OU ESSE. Strain Energy, 2nd step = 0.4923672927817414, mas nao passou pra terceira etapa
  // public void setLocalAssembler(Assembler asb) {
  //   this.stepLocal.setAssembler(asb);
  //   if (this.getCurrentStep() == 1) { tira
  //    asb.init();tira
  // } tira
  //  }

  /**
   * Initializes the solution from a map.
   *
   * @param map map
   */
  public void setGlobalLocalNonLinear(HashMap<String, Object> map) {
    this.step = (Step) map.get(GlobalLocalNonLinearCohesive.STEP);
    this.setNumMaxSteps((Integer) map.get(GlobalLocalNonLinearCohesive.NUM_MAX_STEPS));
    this.setNumMaxIterations((Integer) map.get(GlobalLocalNonLinearCohesive.NUM_MAX_ITERATIONS));
    this.setTolerance((Double) map.get(GlobalLocalNonLinearCohesive.TOLERANCE));
    this.step.setConvType((Byte) map.get(GlobalLocalNonLinearCohesive.CONVERGENCE_TYPE));
    this.setIterativeStrategy((IterativeStrategy[]) map.get(GlobalLocalNonLinearCohesive.ITERATIVE_STRATEGY));

    this.stepLocal = (Step) map.get(GlobalLocalNonLinearCohesive.STEP_LOCAL);
    this.setNumMaxStepsLocal((Integer) map.get(GlobalLocalNonLinearCohesive.NUM_MAX_STEPS_LOCAL));
    this.setNumMaxIterationsLocal((Integer) map.get(GlobalLocalNonLinearCohesive.NUM_MAX_ITERATIONS_LOCAL));
    this.setToleranceLocal((Double) map.get(GlobalLocalNonLinearCohesive.TOLERANCE_LOCAL));
    this.stepLocal.setConvType((Byte) map.get(GlobalLocalNonLinearCohesive.CONVERGENCE_TYPE_LOCAL));
    this.setIterativeStrategyLocal((IterativeStrategy[]) map.get(GlobalLocalNonLinearCohesive.ITERATIVE_STRATEGY_LOCAL));
  }

  /**
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[8];
    keys[0] = GlobalLocalNonLinearCohesive.NUM_MAX_STEPS;
    keys[1] = GlobalLocalNonLinearCohesive.NUM_MAX_ITERATIONS;
    keys[2] = GlobalLocalNonLinearCohesive.TOLERANCE;
    keys[3] = GlobalLocalNonLinearCohesive.CONVERGENCE_TYPE;
    keys[4] = GlobalLocalNonLinearCohesive.NUM_MAX_STEPS_LOCAL;
    keys[5] = GlobalLocalNonLinearCohesive.NUM_MAX_ITERATIONS_LOCAL;
    keys[6] = GlobalLocalNonLinearCohesive.TOLERANCE_LOCAL;
    keys[7] = GlobalLocalNonLinearCohesive.CONVERGENCE_TYPE_LOCAL;

    return keys;
  }

  /** {@inheritDoc} */

  public void update(Observable o, Object arg) {
    this.hasChanged();
    this.setChanged();
    this.notifyObservers(this);
  }

  /** {@inheritDoc} */
  @Override
  public void execute() throws Exception {


    System.out.println("\nSolving for Load Combination " + loadCombination.getLabel());
    System.out.println("---------------------------------");

    // Persisting initial conditions
    //  step.setAssembler(step.getAssembler());
    step.getAssembler().setXp();
    this.setCurrentStep(0);
    step.setLabel(this.getCurrentStep());
    step.update();
    step.getAssembler().update();
    this.setCurrentStep(1);

    step.getAssembler().addLoading(loadCombination);

    this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
    this.step.setConstantLoad(this.getAssembler().setConstantLoad());

    //   for (int stpNum = 0; stpNum < this.getNumMaxSteps(); stpNum++) {
    //      this.stepNumber = stpNum + 1;
    //      this.setStepNumber((int) this.stepNumber);

    //      System.out.println("\n---------------------------------------------------------------");
    //     System.out.println("----------------         Step number " + String.format("%02d", (int) this.stepNumber) + "        ----------------");
    //      System.out.println("---------------------------------------------------------------");

    //scale for crack propagation multiple steps
    //    double mult = this.stepNumber/this.getNumMaxSteps();



    // solving global problem
    if (step.getAssembler().getSizeOfXu() != 0) {
      System.out.println("\nSolving Global, 1st step");

      // begin - init global elements in GFemElement
      for (int i = 0; i < step.getAssembler().getModel().getNumberOfElements(); i++) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(step.getAssembler().getModel().getElementsList().get(i));
        ((GFemElement) step.getAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS",
            localElements);
      }
      // end - creating ArrayList with labels

      //no crack propagation in the first step of global-local analysis
      if (((GFemModel) this.getAssembler().getModel()).isWithCrackPropagation()) {
        isWithCrackPropagation = true;
        ((GFemModel) this.getAssembler().getModel()).setWithCrackPropagation(false);
      }
      //

      sel.setBVector(new IVector(step.getAssembler().getSizeOfXu()));
      step.getAssembler().addLoading(loadCombination);
      if ((step.getAssembler() instanceof GFemAssembler) && (this.restraintCombination != null)) {
        ((GFemAssembler) step.getAssembler()).addRestraints(restraintCombination);
      }

      IVector v = step.getAssembler().getNp();
      sel.addToBVector(v);
      sel.addToBVector(step.getAssembler().getEp());
      sel.addToBVector(this.getCupXp());
      IMatrix cuu = step.getAssembler().getCuu();
      sel.setAMatrix(cuu);

      // Choice of the solver:
      long startTime = System.currentTimeMillis();
      if (this.GlobalSolverType == 1) { // Cholesky method
        sel.choleskySolver(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 2) { // Crout method
        sel.croutSolver(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 3) { // Pre-Conditioned Conjugate
        // Gradients method
        sel.preconditionedConjugateGradientsSolver(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 4) { // Babuska Method
        sel.babuskaSolverWithPCCGDiag(cuu, sel.getBVector());

      } else if (this.GlobalSolverType == 200) { // SuiteSparse
        double[] w = new double[sel.getBVector().getSize()];
        w = ((SparseMatrix) cuu).sparseSolver(sel.getBVector().getVector(), w);
        sel.setXVector(new IVector(w));

      } else if (this.GlobalSolverType == 201) { // SuiteSparse
        double[] w = new double[sel.getBVector().getSize()];
        w = ((SparseMatrix) cuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
        sel.setXVector(new IVector(w));
      } else {
        sel.croutSolver();
      }

      long endTime = System.currentTimeMillis();
      System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");

      step.getAssembler().setXu(sel.getXVector());

      sel.setAMatrix(step.getAssembler().getCpu());
      sel.setXVector(step.getAssembler().getXu());
      sel.solverB();
      sel.subFromBVector(step.getAssembler().getEu());
      sel.addToBVector(this.getCppXp());
      // Subtracting possibles dual variables previously set.
      sel.subFromBVector(step.getAssembler().getNu());

      step.getAssembler().setNu(sel.getBVector());
      step.getAssembler().setXp();
      step.getAssembler().update();

      IVector desl = step.getAssembler().getXu();
      IVector forc = step.getAssembler().getFp();
      double strainEnergy = (desl.dot(forc)) / 2;
      System.out.println("Strain Energy, 1st step = " + strainEnergy + "\n");

      // interacIntegral = new computeInteractionIntegral(crackTipPoint,
      // thetaCrack, integRadius, fractureModes,
      // this.globalAssembler.getModel());
      // System.out.println("mode I SIF = " +
      // interacIntegral.getInteractionIntegral().get(0));
      // System.out.println("mode II SIF = " +
      // interacIntegral.getInteractionIntegral().get(1));

    } else {
      Iterator<LoadCombination> it = this.step.getAssembler().getModel().getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        step.getAssembler().initLoading();
        System.out.println("Solving for Load Combination " + loadCombination.getLabel());
        sel.setBVector(new IVector(step.getAssembler().getSizeOfXp()));
        sel.setAMatrix(step.getAssembler().getCpu());
        sel.setXVector(step.getAssembler().getXu());
        sel.solverB();
        sel.subFromBVector(step.getAssembler().getEu());
        sel.addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
        sel.subFromBVector(step.getAssembler().getNu());
        step.getAssembler().setNu(sel.getBVector());

        step.getAssembler().setXp();
        step.getAssembler().update();
      }
    }
    //***********************************************************************
    //******************** Solving Local, then Enriching Global *************
    //***********************************************************************
    do{
      System.out.println("\n---------------------------------------------------------------");
      System.out.println("--------------       Global Step number " + String.format("%02d", this.getCurrentStep()) + "       --------------");
      System.out.println("---------------------------------------------------------------");

      if (this.getCurrentStepLocal() > 1 || this.getCurrentStep() > 1) {
        this.eraseGFemGlobalDofs();
      }

      for (int j = 0; j < localAssemblerList.size(); j++) {
        int locNum = j + 1;
        System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);

        //counting number of local problem solving times
        this.localStepCounter++;

        this.stepLocal.setLocalAssembler(localAssemblerList.get(j), this.localStepCounter);



        // LOCAL PROBLEM
        if (this.stepLocal.getAssembler().getSizeOfXu() != 0) {
          // System.out.println("Solving for Load Combination " +
          // loadCombination.getLabel());

          // begin - init local elements in GFemElement
          for (int i = 0; i < this.stepLocal.getAssembler().getModel().getNumberOfElements(); i++) {
            ArrayList<Element> localElements = new ArrayList<Element>();
            localElements.add(this.stepLocal.getAssembler().getModel().getElementsList().get(i));
            ((GFemElement) this.stepLocal.getAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS",
                localElements);
          }
          // end - creating ArrayList with labels

          this.stepLocal.getAssembler().addLoading(this.loadCombinationList.get(j));
          if ((this.stepLocal.getAssembler() instanceof GFemAssembler) && (this.restraintCombinationList.get(j) != null)) {
            ((GFemAssembler) this.stepLocal.getAssembler()).addRestraints(restraintCombinationList.get(j));
          }

          // setting information from global elements to local elements
          ArrayList<Element> localElements = this.stepLocal.getAssembler().getModel().getElementsList();
          for (int i = 0; i < localElements.size(); i++) {
            String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT_LABEL"));
            // String s = ((String)
            // localElements.get(i).getElementValues("GLOBAL_ELEMENT"));
            // getting element with label e
            Element e = step.getAssembler().getModel().getElement(s);
            // putting information inside the local element
            localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
            localElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
          }
          // }

          //
          if (this.getCurrentStepLocal() > 1) {
            for (int i = 0; i < this.stepLocal.getAssembler().getModel().getElementsList().size(); i++) {
              GFemElement fatherElem = (GFemElement)
                  this.stepLocal.getAssembler().getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
              fatherElem.setElementValues(fatherElem.STEP_GL, 2);
            }
          }
          //
          //no crack propagation in the 2nd step of global-local analysis
          if (((GFemModel) this.getLocalAssembler().getModel()).isWithCrackPropagation()) {
            ((GFemModel) this.getLocalAssembler().getModel()).setWithCrackPropagation(false);
          }

          // stepLocal.getAssembler().numberEquations(); // VER nao alterou nada

          if (this.getCurrentStepLocal() == 0) {
            stepLocal.getAssembler().setXp();
            this.setCurrentStepLocal(0);
            stepLocal.setLabel(this.getCurrentStepLocal());
            stepLocal.update();
            stepLocal.getAssembler().update();
            this.setCurrentStepLocal(1);
          }

          if (this.getCurrentStepLocal() == 1) { // VER era 1 e coloquei 0, rodou
            stepLocal.setProportionalLoad(this.getLocalAssembler().setProportionalLoad());
            stepLocal.setConstantLoad(this.getLocalAssembler().setConstantLoad());
          }


          do{
            if (stepLocal.getAssembler().getSizeOfXu() != 0) {
              System.out.println("\n\nSolving Local with StaticEquilibriumPath Procedure, 2nd step");

              if (((GFemModel) stepLocal.getAssembler().getModel()).isWithCrackPropagation()) {
                stepLocal.setProportionalLoad(this.getAssembler().setProportionalLoad());
                stepLocal.setConstantLoad(this.getAssembler().setConstantLoad());
              }


              int cont = 0;
              stepLocal.addObserver(this);
              stepLocal.setIterativeStrategy(iterativeStrategyLocal[cont]);
              iterativeStrategyLocal[cont].setStep(stepLocal);

              stepLocal.setLabel(this.getCurrentStepLocal());
              stepLocal.execute();
              stepLocal.getAssembler().setIterationEnd();
              if (!(stepLocal.getConvergence())) {
                break;
              } else {
                LoadCombination lcomb = stepLocal.getAssembler().getModel().getLoadCombinationsList().get(0);
                stepLocal.getAssembler().addLoading(lcomb);
                stepLocal.getAssembler().update();
                this.setCurrentStepLocal(this.getCurrentStepLocal() + 1);
              }

              IVector desloc = stepLocal.getAssembler().getXu();
              IVector force = stepLocal.getAssembler().getFp();
              double strainEnergyLocal = (desloc.dot(force)) / 2;
              System.out.println("\nStrain Energy, 2nd step = " + strainEnergyLocal + "\n");  

            } else {
              Iterator<LoadCombination> it = this.stepLocal.getAssembler().getModel().getLoadCombinationsList().iterator();
              while (it.hasNext()) {
                stepLocal.getAssembler().initLoading();
                System.out.println("Solving for Load Combination " + loadCombination.getLabel());

                stepLocal.getAssembler().update();
              }
            }

          } while (this.getCurrentStepLocal() <= this.getNumMaxStepsLocal()); // ou this.getNumMaxSteps()

        } else { // verificar se aqui stepLocal  ou localAssembler  
          Iterator<LoadCombination> it = this.stepLocal.getAssembler().getModel().getLoadCombinationsList().iterator();
          while (it.hasNext()) {
            this.stepLocal.getAssembler().initLoading();
            System.out.println("Solving for Load Combination " + loadCombination.getLabel());
            sel.setBVector(new IVector(this.stepLocal.getAssembler().getSizeOfXp()));
            sel.setAMatrix(this.stepLocal.getAssembler().getCpu());
            sel.setXVector(this.stepLocal.getAssembler().getXu());
            sel.solverB();
            sel.subFromBVector(this.stepLocal.getAssembler().getEu());
            sel.addToBVector(this.getCppXp());
            // Subtracting possibles dual variables previously set.
            sel.subFromBVector(this.stepLocal.getAssembler().getNu());
            this.stepLocal.getAssembler().setNu(sel.getBVector());

            this.stepLocal.getAssembler().setXp();
            this.stepLocal.getAssembler().update();
          }


        }
      }

      //*******************************************************************************
      // Enriched Global Problem
      ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
      fatherInfo = this.getFatherInfo();
      this.setLocalInGlobal(fatherInfo);


      this.createGLDofs();
      step.getAssembler().numberEquations();

      if (this.getCurrentStep() == 1) {
        this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
        this.step.setConstantLoad(this.getAssembler().setConstantLoad());
      }

      //        do{ 
      // BACK to global solution
      if (step.getAssembler().getSizeOfXu() != 0) {
        System.out.println("\n\nSolving Global-Local, 3rd step");

        if (((GFemModel) step.getAssembler().getModel()).isWithCrackPropagation()) {
          this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
          this.step.setConstantLoad(this.getAssembler().setConstantLoad());
        }

        //crack propagation is active in the 3rd step of global-local analysis
        if (isWithCrackPropagation) {
          ((GFemModel) this.getAssembler().getModel()).setWithCrackPropagation(true);
        }
        //
        int cont = 0;
        step.addObserver(this);
        step.setIterativeStrategy(iterativeStrategy[cont]);
        iterativeStrategy[cont].setStep(step);

        step.setLabel(this.getCurrentStep());
        step.execute();
        step.getAssembler().setIterationEnd();
        if (!(step.getConvergence())) {
          break;
        } else {
          LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
          step.getAssembler().addLoading(lcomb);
          step.getAssembler().update();
          this.setCurrentStep(this.getCurrentStep() + 1);
        }

        IVector desl = step.getAssembler().getXu();
        IVector forc = step.getAssembler().getFp();
        double strainEnergy = (desl.dot(forc)) / 2;
        System.out.println("\nStrain Energy, 3rd step = " + strainEnergy + "\n");

      } else {
        Iterator<LoadCombination> it = this.step.getAssembler().getModel().getLoadCombinationsList().iterator();
        while (it.hasNext()) {
          step.getAssembler().initLoading();
          System.out.println("Solving for Load Combination " + loadCombination.getLabel());

          step.getAssembler().update();
        }
      }

    } while (this.getCurrentStep() <= this.getNumMaxSteps());
  }
  // end solve global problem
  // }

  /**
   * Returns the Cup*Xp of global Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   *
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getCupXp() throws Exception {
    IMatrix cup = step.getAssembler().getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, step.getAssembler().getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cup*Xp of local Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   *
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getLocalCupXp() throws Exception {
    IMatrix cup = this.stepLocal.getAssembler().getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, this.stepLocal.getAssembler().getXp());
    fed.negate();
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of this Assembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   *
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getCppXp() throws Exception {
    IMatrix cpp = step.getAssembler().getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, step.getAssembler().getXp());
    return (fed);
  }

  /**
   * Returns the Cpp*Xp of localAssembler FemModel.
   * <p>
   * The data is stored in the same order of equations.<br>
   * Ex.: CppXp[0] is related to equation -1.
   *
   * @return The Cpp*Xp of this Assembler FemModel.
   * @throws Exception
   *           (Added by Luciana, 08/07/07, in order to not break the execution
   *           when runned by web Service - substitution of system.exit)
   */
  private IVector getLocalCppXp() throws Exception {
    IMatrix cpp = this.stepLocal.getAssembler().getCpp();
    IVector fed = new IVector(cpp.getNumRow());
    fed.mul(cpp, this.stepLocal.getAssembler().getXp());
    return (fed);
  }

  //  /** {@inheritDoc} */
  //  @Override
  //  public void addObserver(Observer arg0) {
  //  }

  /** {@inheritDoc} */
  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  /** {@inheritDoc} */
  @Override
  public ValueCombination getRestraintCombination() {
    return restraintCombination;
  }

  /** {@inheritDoc} */
  @Override
  public void setLoadCombination(LoadCombination lc) {
    this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
    this.loadCombination = lc;
  }

  /** {@inheritDoc} */
  @Override
  public void setRestraintCombination(ValueCombination lc) {
    ((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
    this.restraintCombination = lc;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate
        || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
        || am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D
        || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
        || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss
        || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
        || am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss
        || am instanceof TimoshenkoSpaceFrame) {
      return true;
    }
    return false;
  }

  /**
   * @return GlobalSolvertupe
   */
  public int getGlobalSolverType() {
    return GlobalSolverType;
  }

  /**
   * @param GlobalSolverType
   *          GlobalSolverType
   */
  public void setGlobalSolverType(int GlobalSolverType) {
    this.GlobalSolverType = GlobalSolverType;
  }

  // /**
  //  * @return LocalSolvertupe
  //  */
  //  public int getLocalSolverType() {
  //  return LocalSolverType;
  //}

  //  /**
  //  * @param LocalSolverType
  //   *          LocalSolverType
  //  */
  // public void setLocalSolverType(int LocalSolverType) {
  //   this.LocalSolverType = LocalSolverType;
  // }

  public String getEnrichmentType() {
    return enrichmentType;
  }

  public void setEnrichmentType(String enrichmentType) {
    this.enrichmentType = enrichmentType;
  }

  public IPoint3d getCrackTipPoint() {
    return crackTipPoint;
  }

  public void setCrackTipPoint(IPoint3d crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  /**
   * @param iM
   *          IMatrix
   * @param m
   *          Matrix
   */
  public void iMatrixToMatrix(IMatrix iM, Matrix m) {
    for (int i = 0; i < m.numRows(); i++) {
      for (int j = 0; j < m.numColumns(); j++) {
        if (iM.getElement(i, j) != 0) {
          m.set(i, j, iM.getElement(i, j));
        }
      }
    }
  }

  /**
   * @param iV
   *          IVector
   * @param v
   *          vector
   */
  public void iVectorToVector(IVector iV, Vector v) {
    for (int i = 0; i < v.size(); i++) {
      if (iV.getElement(i) != 0) {
        v.set(i, iV.getElement(i));
      }
    }
  }

  /**
   * @return path of the global file.
   */
  public ArrayList<String> getLocalPath() {
    return localPath;
  }

  /**
   * @param localPath
   *          path of global file.
   */
  public void setLocalPath(ArrayList<String> localPath) {
    this.localPath = localPath;
  }

  /**
   * @return globalEnrichedNodes.
   */
  public ArrayList<String> getGlobalEnrichedNodes() {
    return globalEnrichedNodes;
  }

  /**
   * @param globalEnrichedNodes
   *          globalEnrichedNodes.
   */
  public void setGlobalEnrichedNodes(ArrayList<String> globalEnrichedNodes) {
    this.globalEnrichedNodes = globalEnrichedNodes;
  }

  /**
   * @param localEnricherList
   *          localEnricherList.
   */
  public void setLocalEnricher(ArrayList<String> localEnricherList) {
    this.localEnricherList = localEnricherList;
  }

  public ArrayList<String> getLocalEnricher() {
    return localEnricherList;
  }

  public ArrayList<Assembler> getLocalAssemblerList() {
    return localAssemblerList;
  }

  public void setLocalAssemblerList(ArrayList<Assembler> localAssemblerList) {
    this.localAssemblerList = localAssemblerList;
  }

  public String getGlobalPath() {
    return globalPath;
  }

  public void setGlobalPath(String globalPath) {
    this.globalPath = globalPath;
  }

  public ArrayList<LoadCombination> getLoadCombinationList() {
    return loadCombinationList;
  }

  public void setLoadCombinationList(ArrayList<LoadCombination> loadCombinationList) {
    this.loadCombinationList = loadCombinationList;
  }

  public void addLoadCombinationList(LoadCombination loadCombination) {
    this.loadCombinationList.add(loadCombination);
  }

  public ArrayList<ValueCombination> getRestraintCombinationList() {
    return restraintCombinationList;
  }

  public void setRestraintCombinationList(ArrayList<ValueCombination> restraintCombinationList) {
    this.restraintCombinationList = restraintCombinationList;
  }

  public void addRestraintCombinationList(ValueCombination restraintCombination) {
    this.restraintCombinationList.add(restraintCombination);
  }

  /**
   * Returns iterative strategy array.
   * @return iterative strategy array
   */
  public IterativeStrategy[] getIterativeStrategy() {
    return iterativeStrategy;
  }

  /**
   * Sets iterative strategy array.
   * @param itestr the iterative strategy array.
   */
  public void setIterativeStrategy(IterativeStrategy[] itestr) {
    iterativeStrategy = itestr;
  }

  /**
   * Sets the maximum number of iterations.
   * @param nmi the maximum number of iterations
   */
  public void setNumMaxIterations(int nmi) {
    this.step.setNumMaxIterations(nmi);
  }

  /**
   * Sets tolerance.
   * @param tol the tolerance to set
   */
  public void setTolerance(double tol) {
    this.step.setTolerance(tol);
  }

  /**
   * Returns the step.
   * @return the step
   */
  public Step getStep() {
    return step;
  }

  /**
   * Sets the step.
   * @param sp the step to set
   */
  public void setStep(Step sp) {
    this.step = sp;
  }

  /**
   * Returns iterative strategy array.
   * @return iterative strategy array
   */
  public IterativeStrategy[] getIterativeStrategyLocal() {
    return iterativeStrategyLocal;
  }

  /**
   * Sets iterative strategy array.
   * @param itestr the iterative strategy array.
   */
  public void setIterativeStrategyLocal(IterativeStrategy[] itestr) {
    iterativeStrategyLocal = itestr;
  }

  /**
   * Sets the maximum number of iterations.
   * @param nmi the maximum number of iterations
   */
  public void setNumMaxIterationsLocal(int nmi) {
    this.stepLocal.setNumMaxIterations(nmi);
  }

  /**
   * Sets tolerance.
   * @param tol the tolerance to set
   */
  public void setToleranceLocal(double tol) {
    this.stepLocal.setTolerance(tol);
  }

  /**
   * Returns the step.
   * @return the step
   */
  public Step getStepLocal() {
    return stepLocal;
  }

  /**
   * Sets the step.
   * @param sp the step to set
   */
  public void setStepLocal(Step sp) {
    this.stepLocal = sp;
  }

  /**
   * @return Returns the numMaxSteps.
   */
  public int getNumMaxStepsLocal() {
    return numMaxStepsLocal;
  }

  /**
   * Sets the maximum number of steps.
   *
   * @param numMS the maximum number of steps
   */
  public void setNumMaxStepsLocal(int numMS) {
    numMaxStepsLocal = numMS;
  }

  /**
   * Returns the current step.
   *
   * @return The current step.
   */
  public int getCurrentStepLocal() {
    return currentStepLocal;
  }

  /**
   * @param cStep the currentStep to set
   */
  public void setCurrentStepLocal(int cStep) {
    this.currentStepLocal = cStep;
  }


  public ArrayList<ArrayList<String>> getFatherInfo(Assembler localAssembler, ArrayList<ArrayList<String>> fatherInfo) {

    ArrayList<String> elementsLocked = new ArrayList<String>();

    for (int i = 0; i < fatherInfo.size(); i++) {
      elementsLocked.add(fatherInfo.get(i).get(0));
    }

    // ArrayList<ArrayList<String>> fatherInfo = new
    // ArrayList<ArrayList<String>>();

    for (int i = 0; i < this.stepLocal.getAssembler().getModel().getNumberOfElements(); i++) {

      // setting the local model name in a certain local element
      String localName = this.stepLocal.getAssembler().getModel().getLabel();
      ((GFemElement) this.stepLocal.getAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_NAME", localName);

      // getting the global element for a certain local element
      String fatherElementLabel = ((GFemElement) ((GFemElement) this.stepLocal.getAssembler().getModel().getElementsList().get(i))
          .getElementValues("GLOBAL_ELEMENT")).getLabel();

      boolean createLine = true;
      if (fatherInfo.size() != 0) {
        createLine = true;
        for (int j = 0; j < fatherInfo.size(); j++) { // !

          if (fatherInfo.get(j).get(0) == fatherElementLabel) {

            // verifica se � um dos elementos locked
            boolean locked = false;
            for (int k = 0; k < elementsLocked.size(); k++) {
              if (fatherElementLabel == elementsLocked.get(k)) {
                locked = true;
              }
            }

            // se n�o for um dos elementos locked
            if (locked == false) {
              fatherInfo.get(j).add(this.stepLocal.getAssembler().getModel().getElementsList().get(i).getLabel());
            }

            createLine = false;

          }
        }

        if (createLine) {
          ArrayList<String> newLine = new ArrayList<String>();
          newLine.add(fatherElementLabel);
          newLine.add(this.stepLocal.getAssembler().getModel().getElementsList().get(i).getLabel());
          fatherInfo.add(newLine);
        }
      }
      if (fatherInfo.size() == 0) {
        ArrayList<String> newLine = new ArrayList<String>();
        newLine.add(fatherElementLabel);
        newLine.add(this.stepLocal.getAssembler().getModel().getElementsList().get(i).getLabel());
        fatherInfo.add(newLine);
      }
    }

    return fatherInfo;
  }

  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<String>> getFatherInfo() {

    ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
    ArrayList<ArrayList<Element>> fatherInfoElm = new ArrayList<ArrayList<Element>>();

    for (int i = 0; i < this.localAssemblerList.size(); i++) {

      Assembler localAssembler = this.localAssemblerList.get(i);

      ArrayList<String> elementsLocked = new ArrayList<String>();
      ArrayList<Integer> elementsLockedDiv = new ArrayList<Integer>();
      int contElm = 0;

      // after each local model the elements locked are actualized
      for (int j = 0; j < fatherInfo.size(); j++) {
        elementsLocked.add(fatherInfo.get(j).get(0));
      }

      for (int j = elementsLockedDiv.size(); j < fatherInfo.size(); j++) {
        elementsLockedDiv.add(fatherInfo.get(j).size() - 1);
      }

      for (int j = 0; j < this.stepLocal.getAssembler().getModel().getNumberOfElements(); j++) {

        // setting the local model name from the current element
        String localName = this.stepLocal.getAssembler().getModel().getLabel();
        ((GFemElement) this.stepLocal.getAssembler().getModel().getElementsList().get(j)).setElementValues("LOCAL_NAME", localName);

        // getting the global element from the current element
        Element fatherElement = ((GFemElement) ((GFemElement) this.stepLocal.getAssembler().getModel().getElementsList().get(j))
            .getElementValues("GLOBAL_ELEMENT"));
        String fatherElementLabel = ((GFemElement) ((GFemElement) this.stepLocal.getAssembler().getModel().getElementsList().get(j))
            .getElementValues("GLOBAL_ELEMENT")).getLabel();

        boolean createLine = true;
        if (fatherInfo.size() != 0) {
          createLine = true;
          for (int k = 0; k < fatherInfo.size(); k++) { // !

            if (fatherInfo.get(k).get(0) == fatherElementLabel) {

              // verifica se � um dos elementos locked
              boolean locked = false;
              for (int m = 0; m < elementsLocked.size(); m++) {
                if (fatherElementLabel == elementsLocked.get(m)) {
                  locked = true;
                  int numDiv = elementsLockedDiv.get(m);
                  while (contElm < numDiv) {
                    Element mainElementTwin = fatherInfoElm.get(k).get(contElm + 1);
                    ((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))
                    .add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));
                    contElm++;
                  }
                  if (contElm == numDiv) {
                    contElm = 0;
                  }
                }
              }

              // se n�o for um dos elementos locked
              if (locked == false) {
                fatherInfo.get(k).add(this.stepLocal.getAssembler().getModel().getElementsList().get(j).getLabel());
                fatherInfoElm.get(k).add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));

                // Element mainElementTwin = fatherInfoElm.get(k).get(contElm);
                Element mainElementTwin = this.stepLocal.getAssembler().getModel().getElementsList().get(j);
                if (((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")) != null) {
                  ((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))
                  .add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));
                } else {
                  ArrayList<Element> createMainTwin = new ArrayList<Element>();
                  createMainTwin.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));
                  this.stepLocal.getAssembler().getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);
                }

              }

              createLine = false;

            }
          }

          if (createLine) {
            ArrayList<String> newLine = new ArrayList<String>();
            ArrayList<Element> newLineElm = new ArrayList<Element>();

            newLine.add(fatherElementLabel);
            newLineElm.add(fatherElement);

            newLine.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j).getLabel());
            newLineElm.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));

            ArrayList<Element> createMainTwin = new ArrayList<Element>();
            createMainTwin.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));
            this.stepLocal.getAssembler().getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);

            fatherInfo.add(newLine);
            fatherInfoElm.add(newLineElm);
          }
        }
        if (fatherInfo.size() == 0) {
          ArrayList<String> newLine = new ArrayList<String>();
          ArrayList<Element> newLineElm = new ArrayList<Element>();

          newLine.add(fatherElementLabel);
          newLineElm.add(fatherElement);

          newLine.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j).getLabel());
          newLineElm.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));

          ArrayList<Element> createMainTwin = new ArrayList<Element>();
          createMainTwin.add(this.stepLocal.getAssembler().getModel().getElementsList().get(j));
          this.stepLocal.getAssembler().getModel().getElementsList().get(j).setElementValues("LOCAL_TWINS", createMainTwin);

          fatherInfo.add(newLine);
          fatherInfoElm.add(newLineElm);

        }
      }
    }

    return fatherInfo;
  }

  /**
   * Creating GL.
   */
  public void createGLDofs() {
    // creating a GlobalLocalEnrichment object and setting on GlobalModel
    EnrichmentType enrichGL = null;
    if (this.enrichmentType == null) {
      // default one
      enrichGL = new GlobalLocalEnrichment();
      enrichGL.setLabel("GlobalLocalEnrichment");
    } else if (this.enrichmentType.equals("SGFEMgl")) {
      enrichGL = new StableGlobalLocalEnrichment();
      enrichGL.setLabel("StableGlobalLocalEnrichment");
      ((StableGlobalLocalEnrichment) enrichGL).setModel((GFemModel) this.stepLocal.getAssembler().getModel());
    } else if (this.enrichmentType.equals("GFEMgl")) {
      enrichGL = new GlobalLocalEnrichment();
      enrichGL.setLabel("GlobalLocalEnrichment");
    }

    ((GFemModel) this.step.getAssembler().getModel()).add(enrichGL);

    GFemElement e = (GFemElement) step.getAssembler().getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.getCurrentStep());

    for (int k = 0; k < this.step.getAssembler().getModel().getNumberOfNodes(); k++) {
      for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {
        if (this.step.getAssembler().getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {
          // add gl enrichment
          ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.step.getAssembler().getModel()
              .getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
          enrichmentArray.add(enrichGL);

          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));

          if (problemDimension == 2) {
            if (this.step.getAssembler().getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
            } else {
              // add new dofs
              // int numberOfFEMDofs =
              // fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
              // -
              // fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

              ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
              ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
              ((PointValues) currentNode.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
              ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
            }

          } else if (problemDimension == 3) {
            // add new dofs
            // int numberOfFEMDofs =
            // fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()
            // -
            // fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();
            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

            ((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glCycle);
            ((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);
            ((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
            ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
          }

          StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));
          localEnricher.addPointValue(this.localEnricherList.get(m));

          enrichmentArray = ((ArrayList<EnrichmentType>) this.step.getAssembler().getModel()
              .getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));
        }
      }
    }
  }

  @SuppressWarnings("unchecked")
  public void eraseGFemGlobalDofs() {

    GFemElement e = (GFemElement) step.getAssembler().getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
    //    listOfElement = new ArrayList<GFemElement>();

    // GL cycle number
    String glCycle = "-" + String.format("%02d", this.getCurrentStep() - 1);

    for (int i = 0; i < this.step.getAssembler().getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
        if (this.step.getAssembler().getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

          ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing
          // the
          // enrichment
          // matrix
          int numberOfEnrichTypes = enrichmentArray.size();

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < this.step.getAssembler().getModel().getElementsList().size(); k++) {
            for (int l = 0; l < this.step.getAssembler().getModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (this.step.getAssembler().getModel().getElementsList().get(k).getIncidence().get(l).getNode()
                  .equals(currentNode)) {
                auxElemGlobal = (GFemElement) this.step.getAssembler().getModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS"))
              .listIterator();
          stop = false;
          GFemElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x
                  && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);
          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();

          if (numberOfEnrichTypes == 1) {
            // this node has only globalLocal enrichment function
            if (problemDimension == 2) {
              if (this.step.getAssembler().getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                StringPointValues newDofLabel = new StringPointValues();
                newDofLabel.addPointValue("W");
                newDofLabel.addPointValue("Rx");
                newDofLabel.addPointValue("Ry");
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
              } else {
                StringPointValues newDofLabel = new StringPointValues();
                newDofLabel.addPointValue("Dx");
                newDofLabel.addPointValue("Dy");
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
                // ((DoublePointValues)
                // currentNode.getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(finalNodalDisp1);
                // currentNode.setNodeValues(Node.STATE_VARIABLE,
                // finalNodalDisp);
                // currentNode.addNodeValues("STATE_VARIABLE", stateVariable);

                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                  currentNode.setNodeValues(Node.STATE_VARIABLE,
                      currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
              }
            }
            if (problemDimension == 3) {
              StringPointValues newDofLabel = new StringPointValues();
              newDofLabel.addPointValue("Dx");
              newDofLabel.addPointValue("Dy");
              newDofLabel.addPointValue("Dz");
              currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
              BooleanPointValues newRestraints = new BooleanPointValues();
              newRestraints.addPointValue(false);
              newRestraints.addPointValue(false);
              newRestraints.addPointValue(false);
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
            }
          } else {
            StringPointValues newDofLabel = new StringPointValues();
            // there are other enrichment types along with globalLocal
            // enrichment for this node
            if (problemDimension == 2) {
              if (this.step.getAssembler().getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                newDofLabel.addPointValue("W");
                newDofLabel.addPointValue("Rx");
                newDofLabel.addPointValue("Ry");
                for (int k = 3; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1" + glCycle)
                      && !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2" + glCycle)
                      && !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
                  }
                }

                // currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                // BooleanPointValues newRestraints = new BooleanPointValues();
                // for (int k = 0; k < newDofLabel.getSize(); k++) {
                // newRestraints.addPointValue(false);
                // }
                //// newRestraints.addPointValue(false);
                //// newRestraints.addPointValue(false);
                // currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                // ArrayList<EnrichmentType> newEnrichmentArray = new
                // ArrayList<EnrichmentType>();
                // for (int k = 0; k < numberOfEnrichTypes; k++) {
                // if
                // (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment")
                // &&
                // !enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment"))
                // {
                // newEnrichmentArray.add(enrichmentArray.get(k));
                // }
                // }
                // currentNode.setNodeValues(Node.ENRICHMENT_TYPE,
                // newEnrichmentArray);
              } else {
                newDofLabel.addPointValue("Dx");
                newDofLabel.addPointValue("Dy");
                for (int k = 2; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1" + glCycle)
                      && !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2" + glCycle)) {
                    newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
                  }
                }
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

              }
            }
            if (problemDimension == 3) {
              newDofLabel.addPointValue("Dx");
              newDofLabel.addPointValue("Dy");
              for (int k = 3; k < numberOfNodalDofLabels; k++) {
                if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1" + glCycle)
                    && !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2" + glCycle)
                    && !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3" + glCycle)) {
                  newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
                }
              }
            }
            BooleanPointValues newRestraints = new BooleanPointValues();
            for (int k = 0; k < newDofLabel.getSize(); k++) {
              newRestraints.addPointValue(false);
            }
            currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
            ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
            for (int k = 0; k < numberOfEnrichTypes; k++) {
              if (!enrichmentArray.get(k).getLabel().equals("GlobalLocalEnrichment")
                  && !enrichmentArray.get(k).getLabel().equals("StableGlobalLocalEnrichment")) {
                newEnrichmentArray.add(enrichmentArray.get(k));
              }
            }
            currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          }

          //          if (listOfElement.size() == 0) {
          //            listOfElement.add(auxElemGlobal);
          //          } else {
          //            for (int k = 0; k < listOfElement.size(); k++) {
          //              if (!listOfElement.get(k).getLabel().equals(auxElemGlobal.getLabel())) {
          //                listOfElement.add(auxElemGlobal);
          //              }
          //            }
          //          }
        }
      }
    }
    //    for (int k = 0; k < listOfElement.size(); k++) {
    //      System.out.println(listOfElement.get(k).getLabel());
    //      for (int l = 0; l < listOfElement.get(k).getStateVariables().length; l++) {
    //        System.out.print(listOfElement.get(k).getStateVariables()[l] + " ");
    //      }
    //      System.out.println("\n");
    //    }
  }

  @SuppressWarnings("unchecked")
  public void updateGLNodalDisplacement() {
    GFemElement e = (GFemElement) step.getAssembler().getModel().getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();

    for (int i = 0; i < this.step.getAssembler().getModel().getNumberOfNodes(); i++) {
      for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {
        if (this.step.getAssembler().getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {
          Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

          GFemElement auxElemGlobal = null;
          boolean stop = false;
          for (int k = 0; k < this.step.getAssembler().getModel().getElementsList().size(); k++) {
            for (int l = 0; l < this.step.getAssembler().getModel().getElementsList().get(k).getIncidence().size(); l++) {
              if (this.step.getAssembler().getModel().getElementsList().get(k).getIncidence().get(l).getNode()
                  .equals(currentNode)) {
                auxElemGlobal = (GFemElement) this.step.getAssembler().getModel().getElementsList().get(k);
                stop = true;
                break;
              }
            }
            if (stop) {
              break;
            }
          }

          ListIterator<GFemElement> le = ((ArrayList<GFemElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS"))
              .listIterator();
          stop = false;
          GFemElement auxElement = null;
          do {
            auxElement = le.next();
            for (int k = 0; k < auxElement.getIncidence().size(); k++) {
              double x = currentNode.getCoords()[0];
              double y = currentNode.getCoords()[1];
              double z = currentNode.getCoords()[2];
              if (auxElement.getIncidence().get(k).getNode().getCoords()[0] == x
                  && auxElement.getIncidence().get(k).getNode().getCoords()[1] == y
                  && auxElement.getIncidence().get(k).getNode().getCoords()[2] == z) {
                stop = true;
                break;
              }
            }
          } while (le.hasNext() && !stop);

          IVector nodalDispFromLocalElement = this.giveMeDisplacement(currentNode.getCoords(), auxElement);

          int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
          DoublePointValues stateVariable = new DoublePointValues();
          if (problemDimension == 2) {
            if (this.step.getAssembler().getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
              if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
                // 1st dof
                // nodal displacement
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 3);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                // nodal enriched displacement
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
                stateVariable.addDoublePointValue(2, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

                for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                  currentNode.setNodeValues(Node.STATE_VARIABLE,
                      currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
              }
            } else {
              if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
                // 1st dof
                // nodal displacement
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                // nodal enriched displacement
                double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 2);
                double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
                stateVariable.addDoublePointValue(0, finalNodalDisp);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(numberOfNodalDofLabels - 1);
                finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
                stateVariable.addDoublePointValue(1, finalNodalDisp);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

                for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
                  currentNode.setNodeValues(Node.STATE_VARIABLE,
                      currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
                }
              }
            }
          }
          if (problemDimension == 3) {
            if (currentNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
              // 1st dof
              // nodal displacement
              double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
              // nodal enriched displacement
              double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 3);
              double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
              stateVariable.addDoublePointValue(0, finalNodalDisp);

              // 2nd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 2);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
              stateVariable.addDoublePointValue(1, finalNodalDisp);

              // 3rd dof
              stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
              // nodal enriched displacement
              glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE)
                  .getDoublePointValue(numberOfNodalDofLabels - 1);
              finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(2);
              stateVariable.addDoublePointValue(2, finalNodalDisp);

              currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

              for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
                currentNode.setNodeValues(Node.STATE_VARIABLE,
                    currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
              }
            }
          }
        }
      }
    }
  }

  @SuppressWarnings({ "unchecked", "static-access" })
  public void setLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.step.getAssembler().getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.step.getAssembler().getModel().getElementsList().get(i));
      // Informing that now we are in step 3 analysis
      fatherElement.setElementValues(fatherElement.STEP_GL, 3);

      // Informing who are the sonElement to the fatherElements

      // percorre o fatherInfo pra ver se o elemento � enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual s�o os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra s� os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          if (this.getCurrentStep() == 1) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);

            //
            // depois de descobrir o label dos filhos eu busco os filhos atrav�s
            // dos v�rios modelos locais
            ArrayList<String> sonListString = fatherInfo.get(j);
            ArrayList<Element> sonListElement = this.stringToElement(sonListString);

            for (int m = 0; m < sonListElement.size(); m++) {
              ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
            }
          }
        }
      }
    }
  }

  /**
   * @param removeFatherInfo
   *          info.
   */
  @SuppressWarnings({ "unchecked", "static-access" })
  public void removeLocalInGlobal(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.step.getAssembler().getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.step.getAssembler().getModel().getElementsList().get(i));
      // Informing that now we are in step 3 analysis
      fatherElement.setElementValues(fatherElement.STEP_GL, 2);

      // Informing who are the sonElement to the fatherElements

      // percorre o fatherInfo pra ver se o elemento � enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual s�o os
        // filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra s� os
          // elementos filhos
          fatherInfo.get(j).remove(0);
          ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
          //
          // depois de descobrir o label dos filhos eu busco os filhos
          // atrav�s dos v�rios modelos locais
          // ArrayList<String> sonListString = fatherInfo.get(j);
          // ArrayList<Element> sonListElement =
          // this.stringToElement(sonListString);

          // for (int m = 0; m < sonListElement.size(); m++) {
          // ((ArrayList<Element>)
          // fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);
          // }
        }
      }
    }
  }

  @SuppressWarnings("unchecked")
  public void setStepGLForFather(ArrayList<ArrayList<String>> fatherInfo) {
    // percorre elementos do modelo global
    for (int i = 0; i < this.step.getAssembler().getModel().getNumberOfElements(); i++) {
      GFemElement fatherElement = ((GFemElement) this.step.getAssembler().getModel().getElementsList().get(i));
      // Informing that now we are in step 2 analysis
      fatherElement.setElementValues(fatherElement.STEP_GL, 2);

      // Informing who are the sonElement to the fatherElements

      // percorre o fatherInfo pra ver se o elemento � enriquecido
      for (int j = 0; j < fatherInfo.size(); j++) {
        // se o elemento deve ser enriquecido eu descubro qual s�o os filhos
        if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {
          // removendo o primeiro elemento da lista - sobra s� os elementos
          // filhos
          fatherInfo.get(j).remove(0);
          //
          // depois de descobrir o label dos filhos eu busco os filhos atrav�s
          // dos v�rios modelos locais
          ArrayList<String> sonListString = fatherInfo.get(j);
          ArrayList<Element> sonListElement = this.stringToElement(sonListString);

          for (int m = 0; m < sonListElement.size(); m++) {
            ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
          }
        }
      }
    }
  }

  public ArrayList<Element> stringToElement(ArrayList<String> sonListString) {
    ArrayList<Element> sonListElement = new ArrayList<Element>();
    for (int i = 0; i < sonListString.size(); i++) {
      for (int j = 0; j < this.localAssemblerList.size(); j++) {
        for (int k = 0; k < this.localAssemblerList.get(j).getModel().getElementsList().size(); k++) {
          if (sonListString.get(i) == this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()) {
            sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
          }
        }
      }
    }
    return sonListElement;
  }

  // b is global coordinate and e1 is the element where global coordinate lies
  // on that
  @SuppressWarnings("static-access")
  public IVector giveMeDisplacement(double[] b, GFemElement e1) {
    GFemElement e2 = e1;
    if (((GFemElement) e1).isStep3()) {
      e2 = ((GFemElement) e1.getElementValues("GLOBAL_ELEMENT"));
      e2.setElementValues(e2.STEP_GL, 2);
    }
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IVector displacement = null;
    IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
    IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    int problemDimension = cN.getNumCol();
    //
    if (problemDimension == 2) {
      if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
        displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
        //
      } else {
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }
        IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
        displacement = shapeF.mulDiagonal(nodalDisplacement);
      }
    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    if (((GFemElement) e1).isStep3()) {
      e2.setElementValues(e2.STEP_GL, 3);
    }
    return displacement;
  }


}
