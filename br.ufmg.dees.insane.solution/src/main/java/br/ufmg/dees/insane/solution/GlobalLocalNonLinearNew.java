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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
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
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.BarCell;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.solution.step.MfreeStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.io.IConsole;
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
 * @author Anelize Monteiro, Mohammad Malekan, Felicio Bruzzi, Debora Cordeiro
 * @since September 2018, last modified November 2018, 16
 */

public class GlobalLocalNonLinearNew extends StaticEquilibriumPath implements Observer, Serializable {

	private static final long serialVersionUID = 1L;
	private Step step;
//	private IterativeStrategy[] iterativeStrategy;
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
	private int GlobalLocalIterations;

	public static final String STEP_LOCAL = "STEP_LOCAL";
	public static final String NUM_MAX_STEPS_LOCAL = "NUM_MAX_STEPS_LOCAL";
	public static final String NUM_MAX_ITERATIONS_LOCAL = "NUM_MAX_ITERATIONS_LOCAL";
	public static final String TOLERANCE_LOCAL = "TOLERANCE_LOCAL";
	public static final String CONVERGENCE_TYPE_LOCAL = "CONVERGENCE_TYPE_LOCAL";
	public static final String ITERATIVE_STRATEGY_LOCAL = "ITERATIVE_STRATEGY_LOCAL";
	private int currentStepLocal = 0;

	private final LinearEquationSystems sel = new LinearEquationSystems();
	private Assembler globalAssembler;
	private ArrayList<Assembler> localAssemblerList;
	private String globalPath;
	private ArrayList<String> localPath;
	private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
	private ValueCombination restraintCombination;
	private ArrayList<ValueCombination> restraintCombinationList = new ArrayList<ValueCombination>();
	private ArrayList<String> globalEnrichedNodes;
	private ArrayList<String> localEnricherList;
	private String enrichmentType;
	private int GlobalSolverType;
	private int GlobalLocalSolverType;
	private IPoint3d crackTipPoint;
	private int localStepCounter = 0;
	private boolean isWithCrackPropagation = false;

	private double stepNumber;
	private int numMaxSteps;
	private int iterNumber;

	/** {@inheritDoc} */
	public Assembler getAssembler() {
		return this.globalAssembler;
	}


	/** {@inheritDoc} */
	public void setAssembler(Assembler asb) {
		this.globalAssembler = asb;
		asb.init();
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

	/**
	 * Initializes the solution from a map.
	 *
	 * @param map map
	 */
	public void setGlobalLocalNonLinearNew(HashMap<String, Object> map) {
		// Informacoes locais
		this.stepLocal = (Step) map.get(GlobalLocalNonLinearNew.STEP_LOCAL);
		this.setNumMaxStepsLocal((Integer) map.get(GlobalLocalNonLinearNew.NUM_MAX_STEPS_LOCAL));
		this.setNumMaxIterationsLocal((Integer) map.get(GlobalLocalNonLinearNew.NUM_MAX_ITERATIONS_LOCAL));
		this.setToleranceLocal((Double) map.get(GlobalLocalNonLinearNew.TOLERANCE_LOCAL));
		this.stepLocal.setConvType((Byte) map.get(GlobalLocalNonLinearNew.CONVERGENCE_TYPE_LOCAL));
		this.setIterativeStrategyLocal((IterativeStrategy[]) map.get(GlobalLocalNonLinearNew.ITERATIVE_STRATEGY_LOCAL));
		// Informacoes globais
		this.step = (Step) map.get(GlobalLocalNonLinearNew.STEP);
		this.setNumMaxSteps((Integer) map.get(GlobalLocalNonLinearNew.NUM_MAX_STEPS));
		this.setNumMaxIterations((Integer) map.get(GlobalLocalNonLinearNew.NUM_MAX_ITERATIONS)); // nao usado
		this.setTolerance((Double) map.get(GlobalLocalNonLinearNew.TOLERANCE)); // nao usado
		this.step.setConvType((Byte) map.get(GlobalLocalNonLinearNew.CONVERGENCE_TYPE)); // nao usado
		this.setIterativeStrategy((IterativeStrategy[]) map.get(GlobalLocalNonLinearNew.ITERATIVE_STRATEGY));// nao usado
	}

	/**
	 * @return keys
	 */
	public String[] getKeys() {
		String[] keys = new String[8];
		keys[0] = GlobalLocalNonLinearNew.NUM_MAX_STEPS;
		keys[1] = GlobalLocalNonLinearNew.NUM_MAX_STEPS_LOCAL;
		keys[2] = GlobalLocalNonLinearNew.NUM_MAX_ITERATIONS_LOCAL;
		keys[3] = GlobalLocalNonLinearNew.TOLERANCE_LOCAL;
		keys[4] = GlobalLocalNonLinearNew.CONVERGENCE_TYPE_LOCAL;
		keys[5] = GlobalLocalNonLinearNew.NUM_MAX_ITERATIONS; // nao usado
		keys[6] = GlobalLocalNonLinearNew.TOLERANCE;          // nao usado
		keys[7] = GlobalLocalNonLinearNew.CONVERGENCE_TYPE;   // nao usado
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
	  
	  boolean print = true; 
	  boolean printEt3 = false; 
	  boolean printIConsole = false; 
	  
	  IConsole.println(globalPath);
	  IConsole.println("disp LambdaEnriquecido");
		IVector xuEst =  null;
		double uPrevious = 0.0;
		
		DisplacementControl disControl = (DisplacementControl) this.getIterativeStrategy()[0]; // 07/11
		double dispStep = disControl.getLoadFactor();
		
		DisplacementControl disControlLocal = (DisplacementControl) this.getIterativeStrategyLocal()[0];

		//%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

		// INICIO DO EXECUTE

	  //%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

		// LACO "for" UTILIZADO PARA EXECUTAR O BLOCO DE INTRUCAO DA ANALISE GLOBAL-LOCAL NAO-LINEAR ENQUANTO A CONDICAO DE QUE O CONTADOR stpNum ESTIVER SENDO SATISFEITA

		//  (adaptar o diagrama de atividades Penna (2011) pagina 279)   

		//................................................................

		// INICIALIZACAO DO BLOCO DE ANALISE GLOBAL-LOCAL

		//................................................................

		for (int stpNum = 0; stpNum < this.getNumMaxSteps(); stpNum++) {
			this.stepNumber = stpNum + 1;
			this.setStepNumber((int) this.stepNumber);
			this.setCurrentStepLocal(0);
		
			if(print){
			  System.out.println("\n----------------------------------------------------------------------------");
			  System.out.println("----------------         BLOCO DE ANÁLISE GLOBAL-LOCAL " + String.format("%02d", (int) this.stepNumber) + "        -----------");
			  System.out.println("----------------------------------------------------------------------------");
			}
			
			if(printIConsole){
			  IConsole.println("\n----------------------------------------------------------------------------");
			  IConsole.println("----------------         BLOCO DE ANÁLISE GLOBAL-LOCAL " + String.format("%02d", (int) this.stepNumber) + "        -----------");
			  IConsole.println("----------------------------------------------------------------------------");
			}

			      if (this.stepNumber > 1) {
			        this.eraseGFemGlobalDofs();
			      }

			//.......................................................................

			// VERIFICACAO DO BLOCO DE ANALISE: SE CURRENT STEP = 0, GLOBAL INICIAL

			// SENAO, GLOBAL-LOCAL ENRIQUECIDO 

			//.......................................................................

			if(this.getCurrentStep() == 0){ // se o passo corrente e igual a 0, estamos na ETAPA GLOBAL INICIAL e passara aqui somente essa vez, solucionando linearmente

				//*****************************************************************

				// ETAPA GLOBAL INICIAL - getC(Element e) - MATRIZ ELÁSTICA

				//*****************************************************************

				if (globalAssembler.getSizeOfXu() != 0) {

				  if(print){	
				  System.out.println("\n---------------------------------------------------");

					System.out.println("Resolvendo a Etapa Global Linear Inicial  " + String.format("%02d", (int) this.stepNumber));

					System.out.println("---------------------------------------------------");
				  }
					// begin - init global elements in GFemElement

					for (int i = 0; i < globalAssembler.getModel().getNumberOfElements(); i++) {
						ArrayList<Element> localElements = new ArrayList<Element>();
						localElements.add(globalAssembler.getModel().getElementsList().get(i));
						((GFemElement) globalAssembler.getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS",
								localElements);
					}
					// end - creating ArrayList with labels

			        //no crack propagation in the first step of global-local analysis

			        if (((GFemModel) this.getAssembler().getModel()).isWithCrackPropagation()) {
			          isWithCrackPropagation = true;
			          ((GFemModel) this.getAssembler().getModel()).setWithCrackPropagation(false);
			        }

					sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
					globalAssembler.addLoading(loadCombination);
					if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
						((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
					}

					IVector v = globalAssembler.getNp();
					sel.addToBVector(v);
					sel.addToBVector(globalAssembler.getEp()); 
          sel.getBVector(); 
					sel.addToBVector(this.getCupXp());
					IMatrix cuu = globalAssembler.getCuu();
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
						sel.babuskaSolverWithPccgDiag(cuu, sel.getBVector());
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
					//Teste 
					IConsole.println("\nSolver took:  " + (endTime - startTime) + "ms");

					globalAssembler.setXu(sel.getXVector());
					sel.setAMatrix(globalAssembler.getCpu()); // mudei 30/10
					sel.setXVector(globalAssembler.getXu());
					sel.solverB();
					sel.subFromBVector(globalAssembler.getEu());
					sel.addToBVector(this.getCppXp()); // VERIFICAR!!! 29/10
					
					// Subtracting possibles dual variables previously set.

					sel.subFromBVector(globalAssembler.getNu());
					globalAssembler.setNu(sel.getBVector());
					globalAssembler.setXp();
				//	globalAssembler.update(); // TESTE 11/11 TIRAR

					// MODIFICAR AQUI 07/11
					//---------------------------------------------------------------------------------------------------------------------
					IVector x = this.getAssembler().getXu();
					
					int eqNumber = this.getAssembler().getModel().getNode(disControl.getNodeControl()).getNodeValues(Node.EQUATIONS)
					        .getIntPointValue(disControl.getDirectionControl() - 1);

					double uCurrent = uPrevious + dispStep;  // uPrevious foi inicializado 0.0
					double lambda = uCurrent / x.getElement(eqNumber-1);
			//		System.out.println("\nLambda = " + lambda + "\n");
					x.scale(lambda); 

					globalAssembler.setXu(x);
					globalAssembler.update(); // TESTE 11/11 COLOCAR
					//---------------------------------------------------------------------------------------------------------------------
					
					IVector desl = globalAssembler.getXu();

					IVector forc = globalAssembler.getFp();

					double strainEnergy = (desl.dot(forc)) / 2;
					if(print){
					  System.out.println("Energia de Deformação, Etapa Global Inicial = " + strainEnergy + "\n");
					}

			// Débora - comentado dia 03-02-2019 - estava diferente do código da ane		
		 //     this.hasChanged();
		 //     this.setChanged();
		 //     this.notifyObservers();
		      
				} else { // else do if globalAssembler.getSizeOfXu() !=0

					Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();

					while (it.hasNext()) {

						globalAssembler.initLoading();

						if(print){
						  System.out.println("Solving for Load Combination " + loadCombination.getLabel());
						}
						sel.setBVector(new IVector(globalAssembler.getSizeOfXp()));
						sel.setAMatrix(globalAssembler.getCpu());
						sel.setXVector(globalAssembler.getXu());
						sel.solverB();
						sel.subFromBVector(globalAssembler.getEu());
						sel.addToBVector(this.getCppXp());
						// Subtracting possibles dual variables previously set.
						sel.subFromBVector(globalAssembler.getNu());
						globalAssembler.setNu(sel.getBVector());
						globalAssembler.setXp();
						globalAssembler.update();
					}
				}
	
				//********************************************
				// FIM DA ETAPA GLOBAL INICIAL
				//********************************************

				//.......................................................................
				// VERIFICACAO DO BLOCO DE ANALISE: SE CURRENT STEP NAO FOR 0,
				// GLOBAL EXTRAPOLA O DESLOCAMENTO uG
				//.......................................................................


			} else { // else do if this.getCurrentStep() == 0

				//********************************************

				// ETAPA GLOBAL ESTIMADA

				//********************************************
			  if(print){
			      System.out.println("\n---------------------------------------------------");
			      System.out.println("Resolvendo a Etapa Global Linear Estimada  " + String.format("%02d", (int) this.stepNumber));
			      System.out.println("---------------------------------------------------");
			  }
			  
			  if(printIConsole){
	        IConsole.println("\n---------------------------------------------------");
	        IConsole.println("Resolvendo a Etapa Global Linear Estimada  " + String.format("%02d", (int) this.stepNumber));
	        IConsole.println("---------------------------------------------------");
			  }
			  
				IVector XuInicial = globalAssembler.getXu();
				if(print){
				  System.out.println("\nXUInicial = " + XuInicial + "\n");
				}
				
				double aux = (stpNum + 1);

				double estimate = aux/stpNum; // KIM eq. (17) pagina 9 Kim e Durte (2015) --> k/k-1; k/k+1
				if(print){
				  System.out.println("Estimativa = " + estimate + "\n");
				}
				
				xuEst = globalAssembler.getXu();
				xuEst.scale(estimate);
				globalAssembler.setXu(xuEst); //settando o Xu estimado 13/10

			//	globalAssembler.update();
				if(print){
				  System.out.println("\nXUEstimado = " + xuEst + "\n");
				}
			}
			
			// MODIFICAR AQUI 07/11 - LOADFACTORLOCAL depende do deslocamento do nó de controle local (seu valor correspondente no global)/nUm. steps local
			//--------------------------------------------------------------------------------------------------------------------------------------------------
			int eqNumberLocal = this.getAssembler().getModel().getNode(disControlLocal.getNodeControl()).getNodeValues(Node.EQUATIONS)
			        .getIntPointValue(disControlLocal.getDirectionControl() - 1); // pegou no Assembler global o deslocamento na direçãoo 1 ou 2 do nó local equivalente ao global
			IVector xLocal = this.getAssembler().getXu();
			double dispStepLocal = xLocal.getElement(eqNumberLocal-1) / numMaxStepsLocal;
			if(print){	
			  System.out.println("\nDispStepLocal = " + dispStepLocal + "\n");
			}
			disControlLocal.setLoadFactor(dispStepLocal);
			
			
			//--------------------------------------------------------------------------------------------------------------------------------------------------

			// Para malha 192 elementos (getNode 109)
//			 eqNumberLocal = this.getAssembler().getModel().getNode("109").getNodeValues(Node.EQUATIONS)
//           .getIntPointValue(disControlLocal.getDirectionControl() - 1); // pegou no Assembler global o deslocamento na direçãoo 1 ou 2 do nó local equivalente ao global
//			 xLocal = this.getAssembler().getXu();
//			 dispStepLocal = xLocal.getElement(eqNumberLocal-1) / numMaxStepsLocal;
//			
//			 if(print){  
//			     System.out.println("\nDispStepLocal = " + dispStepLocal + "\n");
//			 }
//  
//			 disControlLocal.setLoadFactor(dispStepLocal);
	
      // Para malha 48 elementos (getNode 22)
//    eqNumberLocal = this.getAssembler().getModel().getNode("21").getNodeValues(Node.EQUATIONS)
//        .getIntPointValue(disControlLocal.getDirectionControl() - 1); // pegou no Assembler global o deslocamento na direçãoo 1 ou 2 do nó local equivalente ao global
//    xLocal = this.getAssembler().getXu();
//    dispStepLocal = xLocal.getElement(eqNumberLocal-1) / numMaxStepsLocal;
//   
//    if(print){  
//        System.out.println("\nDispStepLocal = " + dispStepLocal + "\n");
//    }
//
//    disControlLocal.setLoadFactor(dispStepLocal);
			
			
			//incrementa X no numero de passos locais 
			//Débora 18-02-2019 
		//	if (numMaxStepsLocal < 100){
			  numMaxStepsLocal = numMaxStepsLocal + 30;
		//	}
			   //********************************************

			   // FIM DA ETAPA GLOBAL ESTIMADA

			   //********************************************

			// Na sequencia desse if ha a solucao da ETAPA LOCAL NAO LINEAR. Agora aqui se inicia o diagrama  de atividades tal qual Penna (2011) pagina 279. 
	//................................................................
			//ETAPA LOCAL NAO LINEAR + ENRIQUECIMENTO DO GLOBAL
			//................................................................

			for (int glIter = 0; glIter < this.getGlobalLocalIterations(); glIter++) {

				this.iterNumber = glIter + 1;

				if(print){
				  System.out.println("\n---------------------------------------------------------------");
			    System.out.println("Resolvendo as Etapas Local Não Linear e Global Linear Enriquecida  " + String.format("%02d", (int) this.stepNumber));
		      System.out.println("---------------------------------------------------------------");
				}
				
			  if(printIConsole){
			    IConsole.println("\n---------------------------------------------------------------");
          IConsole.println("Resolvendo as Etapas Local Não Linear e Global Linear Enriquecida  " + String.format("%02d", (int) this.stepNumber));
          IConsole.println("---------------------------------------------------------------");
			  }

				if (this.iterNumber > 1) {
					this.eraseGFemGlobalDofs();
				}

				//***************************************
				// SOLUCAO DO PROBLEMA LOCAL NAO LINEAR
				//***************************************

				for (int j = 0; j < localAssemblerList.size(); j++) {
					//    int locNum = j + 1;
					//     System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);
					//counting number of local problem solving times

					this.localStepCounter++;
					Assembler localAssembler = localAssemblerList.get(j);
					this.stepLocal.setLocalAssembler(localAssembler, this.localStepCounter);
				 
					// INICIALIZACAO DO PROBLEMA LOCAL
					if (this.stepLocal.getAssembler().getSizeOfXu() != 0) {
					
				   ArrayList<Element> realLocalElements; 
					  //Débora 11/11/2018
		        //This is necessary because mfreemodels have mfreelementslist and gfemmodels have elementslist 
		        if(localAssembler instanceof MfreeAssembler){
		          realLocalElements = ((MfreeModel) this.stepLocal.getAssembler().getModel()).getMfreeElementsList();
		        } else {
		          realLocalElements = this.stepLocal.getAssembler().getModel().getElementsList();
		        }
		        
		        // begin - init local elements in GFemElement
						for (int i = 0; i < realLocalElements.size(); i++) {
							ArrayList<Element> localElements = new ArrayList<Element>();
							localElements.add(realLocalElements.get(i));
							realLocalElements.get(i).setElementValues("LOCAL_ELEMENTS", localElements);
						}
						// end - creating ArrayList with labels
						this.stepLocal.getAssembler().addLoading(this.loadCombinationList.get(j));
						if ((this.stepLocal.getAssembler() instanceof GFemAssembler) && (this.restraintCombinationList.get(j) != null)) {
							((GFemAssembler) this.stepLocal.getAssembler()).addRestraints(restraintCombinationList.get(j));
						}

						// setting information from global elements to local elements

					//	ArrayList<Element> localElements = this.stepLocal.getAssembler().getModel().getElementsList();

						for (int i = 0; i < realLocalElements.size(); i++) {
							String s = ((String) realLocalElements.get(i).getElementValues("GLOBAL_ELEMENT_LABEL"));
							// getting element with label e
							Element e = globalAssembler.getModel().getElement(s);
							// putting information inside the local element
							realLocalElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
							realLocalElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
						}

						if (this.iterNumber > 1) {
							for (int i = 0; i < realLocalElements.size(); i++) {
								GFemElement fatherElem = (GFemElement) realLocalElements.get(i).getElementValues("GLOBAL_ELEMENT");
								fatherElem.setElementValues(fatherElem.STEP_GL, 2);
							}

						}

						 if (localAssembler instanceof MfreeAssembler){
	              this.loadGlobalResultsIntoLocalModel(localAssembler);
	           }
						 
						 if (localAssembler instanceof GFemAssembler){
			            //no crack propagation in the 2nd step of global-local analysis
			            if (((GFemModel) this.getLocalAssembler().getModel()).isWithCrackPropagation()) {
			              ((GFemModel) this.getLocalAssembler().getModel()).setWithCrackPropagation(false);
			            }
						 }
					
						if (this.getCurrentStepLocal() == 0) {
							stepLocal.getAssembler().setXp();
							this.setCurrentStepLocal(0);
   						stepLocal.setLabel(this.getCurrentStepLocal());
							stepLocal.update();
							//Teste Débora 
						//	stepLocal.getAssembler().update(); //comentei esta linha em 26-12-18 para ver se é ela que está causando a diferença entre os resultados -22-01-19 causa pouca diferença
							this.setCurrentStepLocal(1);
						
						}

						if (this.getCurrentStepLocal() == 1) { 
							stepLocal.setProportionalLoad(this.getLocalAssembler().setProportionalLoad());
							stepLocal.setConstantLoad(this.getLocalAssembler().setConstantLoad());
						}

						//****************************************************
						// STANDARD NEWTON-RAPHSON - PROBLEMA LOCAL NAO LINEAR
						//****************************************************

						do{

							if (stepLocal.getAssembler().getSizeOfXu() != 0) {
							  if(print){
							    System.out.println("\n******************************************************************");
							    System.out.println("Resolvendo a Etapa Local Não Linear com StandardNewtonRaphson " + String.format("%02d", this.currentStepLocal));
							    System.out.println("******************************************************************");

							  }
							  
							  if(printIConsole){
	                IConsole.println("\n******************************************************************");
	                IConsole.println("Resolvendo a Etapa Local Não Linear com StandardNewtonRaphson " + String.format("%02d", this.currentStepLocal));
	                IConsole.println("******************************************************************");
							  }
							  
								 if (localAssembler instanceof GFemAssembler){
				                if (((GFemModel) stepLocal.getAssembler().getModel()).isWithCrackPropagation()) {
				                    stepLocal.setProportionalLoad(this.getAssembler().setProportionalLoad());
				                    stepLocal.setConstantLoad(this.getAssembler().setConstantLoad());

				                  }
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
								if(print){
							    System.out.println("\nDESLOC = " + desloc + "\n");
								}
								IVector force = stepLocal.getAssembler().getFp();
                if(print){
                  System.out.println("\nFORCE = " + force + "\n");
                }
								double strainEnergyLocal = (desloc.dot(force)) / 2;
								if(print){ 
								  System.out.println("\nEnergia de Deformação, Etapa Local = " + strainEnergyLocal + "\n");
								}
							} else {

								Iterator<LoadCombination> it = this.stepLocal.getAssembler().getModel().getLoadCombinationsList().iterator();
								while (it.hasNext()) {
									stepLocal.getAssembler().initLoading();
									if(print){
									  System.out.println("Solving for Load Combination " + loadCombination.getLabel());
									}
									stepLocal.getAssembler().update();
								}
							}
						} while (this.getCurrentStepLocal() <= this.getNumMaxStepsLocal()); 

					} else {  
						Iterator<LoadCombination> it = this.stepLocal.getAssembler().getModel().getLoadCombinationsList().iterator();

						while (it.hasNext()) {

							this.stepLocal.getAssembler().initLoading();
							if(print){ 
							  System.out.println("Solving for Load Combination " + loadCombination.getLabel());
							}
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

				//***********************************************

				// FIM DA SOLUCAO DO PROBLEMA LOCAL NAO LINEAR

				//***********************************************

				//...........................................................................

				// ENRIQUECIMENTO DA ETAPA GLOBAL - getTotalC(Element e) - MATRIZ SECANTE

				//...........................................................................

				ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();

				fatherInfo = this.getFatherInfo();
				this.setLocalInGlobal(fatherInfo);
				this.createGLDofs();
				globalAssembler.numberEquations();

				// rps

				if (globalAssembler instanceof GFemAssemblerSparse) { // createGLDofs() changes the sparse pattern. Thus, rebuild it.
					((GFemAssemblerSparse) globalAssembler).setSparseDs();
				}

				// Back to global solution

				if (globalAssembler.getSizeOfXu() != 0) {	  
				  if(print){
				    System.out.println("\n.....................................................................");
				    System.out.println("Resolvendo a Etapa Global Linear Enriquecida " + String.format("%02d", (int) this.stepNumber));
				    System.out.println(".....................................................................");
				  }
				  
				  if(printIConsole){
				    IConsole.println("\n.....................................................................");
				    IConsole.println("Resolvendo a Etapa Global Linear Enriquecida " + String.format("%02d", (int) this.stepNumber));
				    IConsole.println(".....................................................................");
				  }
				    
				  sel.setBVector(new IVector(globalAssembler.getSizeOfXu()));
					globalAssembler.addLoading(loadCombination);

					if ((globalAssembler instanceof GFemAssembler) && (this.restraintCombination != null)) {
						((GFemAssembler) globalAssembler).addRestraints(restraintCombination);
					}
			          //crack propagation is active in the 3rd step of global-local analysis
			          if (isWithCrackPropagation) {
			            ((GFemModel) this.getAssembler().getModel()).setWithCrackPropagation(true);
			          }

					IVector v = globalAssembler.getNp();
					if(printEt3){
					  IConsole.println("v: " + v.toString());
					}
					sel.addToBVector(v);
					
					IVector ep = globalAssembler.getEp();
				  if(printEt3){
            IConsole.println("Ep: " + ep.toString());
          }
        
					sel.addToBVector(ep);
							     
					sel.getBVector(); // sel.getBVector().scale(mult);
					
					IVector cupxp = this.getTotalCupXp();
					if(printEt3){
            IConsole.println("cupxp: " + cupxp.toString());
          }
					sel.addToBVector(cupxp);
					
					IMatrix totalCuu = globalAssembler.getTotalCuu();
					if(printEt3){
					  IConsole.println("totalCuu: " + totalCuu.toString());
					}
					sel.setAMatrix(totalCuu);

					// Choice of the solver:

					long startTime = System.currentTimeMillis();
					if (this.GlobalLocalSolverType == 1) { // Cholesky method
						sel.choleskySolver(totalCuu, sel.getBVector());
					} else if (this.GlobalLocalSolverType == 2) { // Crout method
						sel.croutSolver(totalCuu, sel.getBVector());
					} else if (this.GlobalLocalSolverType == 3) { // Pre-Conditioned
						// Conjugate Gradients method
						sel.preconditionedConjugateGradientsSolver(totalCuu, sel.getBVector());
					} else if (this.GlobalLocalSolverType == 4) { // Babuska Method with
						// PCCG
						sel.babuskaSolverWithPccgDiag(totalCuu, sel.getBVector());
					} else if (this.GlobalLocalSolverType == 200) { // SuiteSparse
						double[] w = new double[sel.getBVector().getSize()];
						w = ((SparseMatrix) totalCuu).sparseSolver(sel.getBVector().getVector(), w);
						sel.setXVector(new IVector(w));
					} else if (this.GlobalLocalSolverType == 201) { // SuiteSparse with Babuska solver
						double[] w = new double[sel.getBVector().getSize()];
						w = ((SparseMatrix) totalCuu).babuskaSparseSolver(sel.getBVector().getVector(), w);
						sel.setXVector(new IVector(w));
					} else {
						sel.croutSolver();
					}

					long endTime = System.currentTimeMillis();
					if(print){ 
					  System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");
					}
					globalAssembler.setXu(sel.getXVector());
					
					IMatrix totalCpu = globalAssembler.getTotalCpu();
	         if(printEt3){
	            IConsole.println("totalCpu: " + totalCpu.toString());
	          }
					sel.setAMatrix(totalCpu);
					
		      IVector xu = globalAssembler.getXu();
					if(printEt3){
            IConsole.println("xu: " + xu.toString());
          }
					sel.setXVector(xu);
					
					sel.solverB();
					
          IVector eu = globalAssembler.getEu();
          if(printEt3){
            IConsole.println("eu: " + eu.toString());
          }
					sel.subFromBVector(eu);
					
					 IVector cppxp = this.getTotalCppXp();
	          if(printEt3){
	            IConsole.println("cppxp: " + cppxp.toString());
	          }
	   
					sel.addToBVector(cppxp);

					// Subtracting possibles dual variables previously set.
					
          IVector nu = globalAssembler.getNu();
          if(printEt3){
            IConsole.println("nu: " + nu.toString());
          }
					sel.subFromBVector(nu);
					
					globalAssembler.setNu(sel.getBVector());
					globalAssembler.setXp();
				//	globalAssembler.update(); // TESTE 11/11 TIRAR
				

					
					//--------------------------------------------------------------------------------------------------------------------------------------------------
					// MODIFICAR AQUI 05/11
					IVector x = this.getAssembler().getXu(); // AQUI ESTÁ GUARDANDO O PRIMEIRO VALOR DAS VARIVEIS
					
					int eqNumber = this.getAssembler().getModel().getNode(disControl.getNodeControl()).getNodeValues(Node.EQUATIONS)
					        .getIntPointValue(disControl.getDirectionControl() - 1);
					double uCurrent = uPrevious + dispStep;
					double lambda = uCurrent / x.getElement(eqNumber-1);	
					
					
					
					int eqNumber1 = this.getAssembler().getModel().getNode("1").getNodeValues(Node.EQUATIONS)
              .getIntPointValue(disControl.getDirectionControl() - 1);

					x.scale(lambda); // TERIA QUE IMPRIMIR ESSE VALOR NA SAÍDA
				
					
					//Teste para imprimir lambda e step label - Débora 08-03-19
					this.setCurrentStep((int) stepNumber);
					this.getStep().setLabel((int) stepNumber);
					this.getStep().setLoadFactorTotal(lambda);
					
         
//          //Cálculo do resíduo - 27-03-2019
//          IVector q = new IVector(this.getAssembler().getXu().getSize());
//          IVector f = this.getFp();
//          IVector r = new IVector(this.getAssembler().getXu().getSize());
//         // f.scale(lambda);
//          r.add(ep, v);
//         // r.scale(lambda);
//          q.sub(r, f);
//                    
//          IConsole.println("\nR = " + r);
//          IConsole.println("\nF = " + f);
//          IConsole.println("\nQ = " + q);
//          
//          double wgk = q.dot(this.getAssembler().getXu())/r.dot(this.getAssembler().getXu());
//         
//          double normaF = f.norm();
//          double normaR = r.norm();
//          double norma = q.norm(); 
//          
//          IConsole.println("norma r " + normaR);
//          IConsole.println("norma f " + normaF);
//          IConsole.println("norma q " + norma);
//
//          IConsole.println("antes de atualizar - tol reduzida wgk: " + wgk); 				
//					
					globalAssembler.setXu(x);
					globalAssembler.update(); // TESTE 11/11 COLOCAR
					uPrevious = uCurrent;




				//	System.out.println("\nLambdaEnriquecido = " + lambda + " " + "disp = " + x.getElement(eqNumber-1));
					
	        System.out.println("\n.....................................................................");
					System.out.println(lambda + " " + x.getElement(eqNumber-1));
				//	System.out.println(lambda + " " + x.getElement(eqNumber1-1) + " Nó 1");
          System.out.println("\n.....................................................................");
          
          
          IConsole.println(x.getElement(eqNumber-1) + " " + lambda);
					
          this.setCurrentStep(this.getCurrentStep() + 1);

					IVector desl = globalAssembler.getX();
					if(print){
					  System.out.println("\nDeslocamento global, Etapa Global Enriquecida = " + desl + "\n");
					}
					
					IVector forcint = globalAssembler.getE();
					forcint.add(globalAssembler.getN());                                    
					double strainEnergy = (desl.dot(forcint)) / 2;
					if(print){
					  System.out.println("\nEnergia de Deformação, Etapa Global Enriquecida = " + strainEnergy + "\n");
					}


					// VERIFICAR SE ESSE IF É NECESSÁRIO

					if (this.getNumMaxSteps() > 1) {
						for (int i = 0; i < stepLocal.getAssembler().getModel().getElementsList().size(); i++) {
							GFemElement fatherElem = (GFemElement)
							stepLocal.getAssembler().getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
					    fatherElem.setElementValues(fatherElem.STEP_GL, 2);
						}

					}

				} else {

					Iterator<LoadCombination> it = this.globalAssembler.getModel().getLoadCombinationsList().iterator();
					while (it.hasNext()) {
						globalAssembler.initLoading();
						if(print){ 
						  System.out.println("Solving for Load Combination " + loadCombination.getLabel());
						}

						sel.setBVector(new IVector(globalAssembler.getSizeOfXp()));
						sel.setAMatrix(globalAssembler.getTotalCpu());
						sel.setXVector(globalAssembler.getXu());
						sel.solverB();
						sel.subFromBVector(globalAssembler.getEu());
						sel.addToBVector(this.getTotalCppXp());

						// Subtracting possibles dual variables previously set.

						sel.subFromBVector(globalAssembler.getNu());
						globalAssembler.setNu(sel.getBVector());
						globalAssembler.setXp();
						globalAssembler.update(); // atualizacao so aqui, para imprimir a resposta correta

					}
				}
			} 

			//................................................................
			//FIM DA ETAPA LOCAL NAO LINEAR + ENRIQUECIMENTO DO GLOBAL
			//................................................................

			//atualizar o u de controle

			if(print){
			System.out.println("\n----------------------------------------------------------------------------");

			System.out.println("     FIM DO BLOCO DE ANÁLISE GLOBAL-LOCAL " + String.format("%02d", (int) this.stepNumber) );

			System.out.println("----------------------------------------------------------------------------");
			}
		}
	
		//................................................................

		// FIM DO BLOCO DE ANALISE GLOBAL-LOCAL

		//................................................................

		if(print){
		  System.out.println("\n----------------------------------------------------------------------------");
		  System.out.println("----------------         FIM DO EXECUTE " + String.format("%02d", (int) this.stepNumber) + "        ----------");
		  System.out.println("----------------------------------------------------------------------------");
		}
	}

	//****************************************************************
	// FIM DO EXECUTE
	//****************************************************************

	
	public IVector getFp() throws Exception {
    IVector efv = new IVector(globalAssembler.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = globalAssembler.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = ((GFemAssembler) globalAssembler).getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = this.getF(element);
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
        }
      }
    }

    System.out.println("\n efv = " + efv); 

    return (efv);
  }
	
	
	
	 public IVector getF(Element e) throws Exception {
	    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
	    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
	    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
	    internalForce.zero();
	    IMatrix cartesianNodalCoordsMatrix = null;
	    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
	    
	    boolean print = false; 
//	    if(e.getLabel().equals("E2")||e.getLabel().equals("E1")) {
//	     // System.out.println(); 
//	      print = true;
//	    }
	    
	    while (le.hasNext()) {
	      Element aux = le.next();
	            
	      ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
	      
	      EnrichedShape shape = (EnrichedShape) e.getShape();
	      cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
	        
	        while (gns.hasNext()) {
	          Degeneration degeneration = gns.next();
	          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
	    
	          IMatrix shapeFunction = ((EnrichedShape) shape).getShapeFunction(naturalCoords, aux);
	          IMatrix originalDerivedShapeFunction = ((EnrichedShape) shape).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	    
	          IMatrix derivedShapeFunction = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, aux);
	          IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	    
	          IVector f = new IVector(numberOfDegreesOfFreedom);
	          double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
	          IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
	          matrixB = degeneration.internalVariableOperatorModifier(matrixB);
	          matrixB.transpose();
	     
	          f.mul(matrixB, this.getDegenerationDualInternalVariables(degeneration, aux));
	          
	          double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
	          double weight = degeneration.getRepresentation().getWeight();
	          double integrationCoef = (weight * jac * intFactor * (aux.getElmCoefficient()));
	          f.scale(integrationCoef);
	          IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
	          matrixT.transpose();
	          internalForce.add(matrixT.mul(f));
	          

	          if (print){
	            
	            IConsole.println("natural coords:" + naturalCoords[0] + " " + naturalCoords[1]);
	         //  IConsole.println("shapeFunction:" + shapeFunction.toString());
	         //   IConsole.println("originalDerivedShapeFunction:" + originalDerivedShapeFunction.toString());
	         //   IConsole.println("derivedShapeFunction:" + derivedShapeFunction.toString());
	         //   IConsole.println("secondDerivedShapeFunction:" + secondDerivedShapeFunction.toString());
	         //   IConsole.println("matrixB:" + matrixB.toString());
	            IConsole.println("constitutive variables" + degeneration.getRepresentation().getConstitutiveVariables().toString());
	            IConsole.println("internalForce:" + internalForce.toString());
	                      
	          }
	        } 
	    }

	    return internalForce;
	  }

	 
	  /**
	   * Returns the Dual Internal Variables in a degeneration.
	   * 
	   * @param dg The degeneration.
	   * @return The IVector containing the Dual Internal Variables in a material
	   *         point
	   * @throws Exception An Exception can be thrown
	   */
	  public IVector getDegenerationDualInternalVariables(Degeneration dg, Element filho) throws Exception {
	    return dg.mountDualInternalVariableVector(this.getPointInternalVariables(dg, filho));
	  }

	  
	
	
	  /**
	   * Return the Internal Variables in a provided point.
	   * 
	   * @param dg
	   *          The Degeneration located in the point.
	   * @return The IVector containing the Internal Variables in a provided point
	   */
	  public IVector getPointInternalVariables(Degeneration dg, Element filho) {
	    IVector pointIntVar = null;
	    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
	    IVector displ = new IVector(filho.getStateVariables());
	  
      
	      boolean isStep3 = false;
	      
//      if (this.getLabel().equals("E9")){
//        System.out.println("E9");
//      }
//      
      if (filho.elementValuesContainsKey("GLOBAL_ELEMENT")) {
        if (((ParametricElement) filho).isStep3()) {
          isStep3 = true;
        
        } else {
          isStep3 = false;
        }
      }
    
      if (!isStep3) {
        
        System.out.println(displ);
        IMatrix t = filho.getParametricElm().getAnalysisModel().getTransformationMatrix(
            ((EnrichedShape) filho.getParametricElm().getShape()).getDerivedShapeFunction(a, filho), filho.getCartesianNodalCoordsMatrix());
        IMatrix matrixB;
        IMatrix dG = ((EnrichedShape) filho.getShape()).getDerivedShapeFunction(a, filho);
        matrixB = ((GFemAnalysisModel) filho.getAnalysisModel()).getInternalVariablesOperator(dG,
            filho.getParametricElm().getShape().getSecondDerivedShapeFunction(a, filho.getCartesianNodalCoordsMatrix()),
            ((EnrichedShape) filho.getShape()).getShapeFunction(a, filho), filho.getCartesianNodalCoordsMatrix());
        matrixB = dg.internalVariableOperatorModifier(matrixB);
        return (matrixB.mul(t.mul(displ)));
      } else {
//	      if (filho instanceof GFemElement){
//	      IMatrix t = filho.getAnalysisModel().getTransformationMatrix(
//	          ((EnrichedShape) filho.getShape()).getDerivedShapeFunction(a, filho), filho.getCartesianNodalCoordsMatrix());
//	      IMatrix matrixB;
//	      IMatrix dG = ((EnrichedShape) filho.getShape()).getDerivedShapeFunction(a, filho);
//	      matrixB = ((GFemAnalysisModel) filho.getAnalysisModel()).getInternalVariablesOperator(dG,
//	          filho.getShape().getSecondDerivedShapeFunction(a, filho.getCartesianNodalCoordsMatrix()),
//	          ((EnrichedShape) filho.getShape()).getShapeFunction(a, filho), filho.getCartesianNodalCoordsMatrix());
//	      matrixB = dg.internalVariableOperatorModifier(matrixB);
//	     // father.setElementValues(father.STEP_GL, 3);
//	      pointIntVar = matrixB.mul(t.mul(displ));
//	      
//	      }else{
         GFemElement father = ((GFemElement) filho.getElementValues("GLOBAL_ELEMENT"));
         displ = new IVector(father.getStateVariables());
        
	        IMatrix t = father.getAnalysisModel().getTransformationMatrix(
	            ((EnrichedShape) father.getShape()).getDerivedShapeFunction(a, filho), filho.getCartesianNodalCoordsMatrix());
	        IMatrix matrixB;
	        IMatrix dG = ((EnrichedShape) father.getShape()).getDerivedShapeFunction(a, filho);
	        matrixB = ((GFemAnalysisModel) father.getAnalysisModel()).getInternalVariablesOperator(dG,
	            father.getShape().getSecondDerivedShapeFunction(a, filho.getCartesianNodalCoordsMatrix()),
	            ((EnrichedShape) father.getShape()).getShapeFunction(a, filho), filho.getCartesianNodalCoordsMatrix());
	        matrixB = dg.internalVariableOperatorModifier(matrixB);
	        pointIntVar = matrixB.mul(t.mul(displ));

	      }

	  //    }
	      
	      return pointIntVar;

	  }
	 
	 
	 
	
	 private void loadGlobalResultsIntoLocalModel(Assembler localAssembler){
	    
	    ArrayList<Element> bcElements = ((MfreeModel) localAssembler.getModel()).getMfreeBoundaryElementsList("ESSENTIAL_BOUNDARIES");  
	   
	    Iterator<Element> bcElementsIterator = bcElements.listIterator();
	    
	    while(bcElementsIterator.hasNext()){
	      Element bcElem = bcElementsIterator.next();
	      
	      //For now, the bcElem has the same name as the element that contains it as a border. 
	      //It will not work if a element has 2 bcElem or if the local element is not the same as the global element
	      //(ex. 1 global element with four local elements). 
	      //this is not used 
	      //globalAssembler.getModel().getElement(bcElem.getLabel());
	        
	        for(int i=0;i<bcElem.getIncidence().size();i++){
	    
	          //Debora - 18-12-17 - this will work only for the  example I'm currently working with, 
	          //where the global and local models share the same coordinate system. 
	          //It is necessary to transform coordinates.
	          
	          Node n = globalAssembler.getModel().getNode(bcElem.getIncidence().get(i).getX(), bcElem.getIncidence().get(i).getY());
	     //     System.out.println("bcElem node: " + bcElem.getIncidence().get(i).getX() + " " + bcElem.getIncidence().get(i).getY() + "**************************************");
	          
	          //if the local node is not also a global node
	          if (n == (null)){
	            //Existe um método que checa se um elemento contém um dado nó? 
	            //Acho que tenho que usar o método isPointInsinePolygon 
	                        
	            //Finding a global element that contains the Local Boundary Node 
	            ParametricElement globalElem;
	            
	            for(int j = 0; j < globalAssembler.getModel().getElementsList().size(); j++){ 
	              
	             ArrayList<IPoint3d> vertices = new   ArrayList<IPoint3d>();
	             ParametricElement currentElem = (ParametricElement) globalAssembler.getModel().getElementsList().get(j);
	              
	     //        System.out.println("Element label: " + currentElem.getLabel());
	             
	             for(int k = 0; k < currentElem.getIncidence().size(); k++){
	               
	                vertices.add( currentElem.getIncidence().get(k).getPoint());
	     //         System.out.println("Incidence: " + currentElem.getIncidence().get(k).getLabel());
	                
	             }
	          
	              if (ComputationalGeometry.isPointInOrOnPolygon(bcElem.getIncidence().get(i), vertices)) {
	               
	                //Global Element that contains the current point
	                globalElem = currentElem; 
	 //               System.out.println("Global Element label: " + globalElem.getLabel());
	                
	                //Shape 
	                EnrichedShape shape = (EnrichedShape) globalElem.getShape();
	                
	                //I have a local real coordinate, I need a global natural coordinate 
	                
	                double[] natCoordFromMasterElem = globalElem.getNaturalCoords(bcElem.getIncidence().get(i)).getCoords();
	                IMatrix cartesianNodalCoordsMatrix = globalElem.getLocalCartesianNodalCoordsMatrix();
	                
	          
	                //Shape Functions
	                IMatrix shapeFunction = shape.getShapeFunction(natCoordFromMasterElem, globalElem);
	                
	                IMatrix shapeFunc = globalElem.getAnalysisModel().getStateVariablesOperator(shapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
	                               
	                //Displacements 
	                double[] nodalDisplacementOnDouble = globalElem.getStateVariables();
	                IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
	                IVector functionDisplacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
	                
	                //Node displacements 
	                DoublePointValues displacement = new DoublePointValues();
	                for (int m = 0; m < functionDisplacement.getSize(); m++){
	                  displacement.addDoublePointValue(m,functionDisplacement.getElement(m));
	                }
	                
	                bcElem.getIncidence().get(i).setNodeValues(Node.PRE_STATE_VARIABLE, displacement);
	 //               System.out.println("displ: " + functionDisplacement.toString()); 
	                
	              } 
	                        
	            }
	            
	          } else {
	            
	            DoublePointValues displacement = (DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE);
	            bcElem.getIncidence().get(i).setNodeValues(Node.PRE_STATE_VARIABLE, displacement);
	//            System.out.println("Global Node displ: " + displacement.getDoublePointValue(0) + " " + displacement.getDoublePointValue(1)); 
	          }
	          
	        }
	      
	   }

	  }
	
	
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
		IMatrix cup = globalAssembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, globalAssembler.getXp());
		fed.negate();
		return (fed);
	}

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
	private IVector getTotalCupXp() throws Exception {
		IMatrix totalCup = globalAssembler.getTotalCup();
		IVector fed = new IVector(totalCup.getNumRow());
		fed.mul(totalCup, globalAssembler.getXp());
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

	private IVector getTotalCppXp() throws Exception {
		IMatrix totalCpp = globalAssembler.getTotalCpp();
		IVector fed = new IVector(totalCpp.getNumRow());
		fed.mul(totalCpp, globalAssembler.getXp());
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
		IMatrix cpp = globalAssembler.getCpp();
		IVector fed = new IVector(cpp.getNumRow());
		fed.mul(cpp, globalAssembler.getXp());
		return (fed);
	}

	/** {@inheritDoc} */
	@Override
	public void addObserver(Observer arg0) {
	}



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



	/**

	 * @return GlobalLocalSolvertupe

	 */

	public int getGlobalLocalSolverType() {

		return GlobalLocalSolverType;

	}



	/**

	 * @param solverType

	 *          solverType

	 */

	public void setGlobalLocalSolverType(int GlobalLocalSolverType) {

		this.GlobalLocalSolverType = GlobalLocalSolverType;

	}





	/**

	 * @return GlobalLocalIterations

	 */

	public int getGlobalLocalIterations() {

		if (this.GlobalLocalIterations == 0) {

			this.GlobalLocalIterations = 1;

		}

		return GlobalLocalIterations;

	}



	/**

	 * @param globalLocalIterations

	 *          globalLocalIterations

	 */

	public void setGlobalLocalIterations(int globalLocalIterations) {

		this.GlobalLocalIterations = globalLocalIterations;

	}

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

	 * @return numMaxSteps

	 */

	public int getNumMaxSteps() {

		if (this.numMaxSteps == 0) {

			this.numMaxSteps = 1;

		}

		return numMaxSteps;

	}



	/**

	 * @param numMaxSteps

	 *          numMaxSteps

	 */

	public void setNumMaxSteps(int numMaxSteps) {

		this.numMaxSteps = numMaxSteps;

	}



	/**

	 * @return step

	 */

	public int getStepNumber() {

		return (int) this.stepNumber;

	}



	/**

	 * @param step int

	 */

	public void setStepNumber(int step) {

		this.stepNumber = step;

	}



	/**

	 * @return the sel

	 */

	public LinearEquationSystems getSel() {

		return sel;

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





	public ArrayList<ArrayList<String>> getFatherInfo(Assembler stepLocal, ArrayList<ArrayList<String>> fatherInfo) {



		ArrayList<String> elementsLocked = new ArrayList<String>();



		for (int i = 0; i < fatherInfo.size(); i++) {

			elementsLocked.add(fatherInfo.get(i).get(0));

		}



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



						// verifica se e um dos elementos locked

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

			 //Débora 15-11-18 - alterações para funcionar com modelo local sem malha
      ArrayList<Element> elemList;
      
      if(localAssembler instanceof MfreeAssembler){
        elemList = ((MfreeModel) localAssembler.getModel()).getMfreeElementsList();
      } else {
        elemList= localAssembler.getModel().getElementsList();
      }

			for (int j = 0; j <elemList.size(); j++) {



				// setting the local model name from the current element

				String localName = localAssembler.getModel().getLabel();

				elemList.get(j).setElementValues("LOCAL_NAME", localName);


				// getting the global element from the current element

				Element fatherElement = (Element) elemList.get(j).getElementValues("GLOBAL_ELEMENT");

				String fatherElementLabel = ((GFemElement) elemList.get(j).getElementValues("GLOBAL_ELEMENT")).getLabel();



				boolean createLine = true;

				if (fatherInfo.size() != 0) {

					createLine = true;

					for (int k = 0; k < fatherInfo.size(); k++) { // !



						if (fatherInfo.get(k).get(0) == fatherElementLabel) {



							// verifica se um dos elementos locked

							boolean locked = false;

							for (int m = 0; m < elementsLocked.size(); m++) {

								if (fatherElementLabel == elementsLocked.get(m)) {

									locked = true;

									int numDiv = elementsLockedDiv.get(m);

									while (contElm < numDiv) {

										Element mainElementTwin = fatherInfoElm.get(k).get(contElm + 1);

										((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))

										.add(elemList.get(j));

										contElm++;

									}

									if (contElm == numDiv) {

										contElm = 0;

									}

								}

							}



							// se nao for um dos elementos locked

							if (locked == false) {

								fatherInfo.get(k).add(elemList.get(j).getLabel());

								fatherInfoElm.get(k).add(elemList.get(j));



								// Element mainElementTwin = fatherInfoElm.get(k).get(contElm);

								Element mainElementTwin = elemList.get(j);

								if (((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS")) != null) {

									((ArrayList<Element>) mainElementTwin.getElementValues("LOCAL_TWINS"))

									.add(elemList.get(j));

								} else {

									ArrayList<Element> createMainTwin = new ArrayList<Element>();

									createMainTwin.add(elemList.get(j));

									elemList.get(j).setElementValues("LOCAL_TWINS", createMainTwin);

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



						newLine.add(elemList.get(j).getLabel());

						newLineElm.add(elemList.get(j));



						ArrayList<Element> createMainTwin = new ArrayList<Element>();

						createMainTwin.add(elemList.get(j));

						elemList.get(j).setElementValues("LOCAL_TWINS", createMainTwin);



						fatherInfo.add(newLine);

						fatherInfoElm.add(newLineElm);

					}

				}

				if (fatherInfo.size() == 0) {

					ArrayList<String> newLine = new ArrayList<String>();

					ArrayList<Element> newLineElm = new ArrayList<Element>();



					newLine.add(fatherElementLabel);

					newLineElm.add(fatherElement);



					newLine.add(elemList.get(j).getLabel());

					newLineElm.add(elemList.get(j));



					ArrayList<Element> createMainTwin = new ArrayList<Element>();

					createMainTwin.add(elemList.get(j));

					elemList.get(j).setElementValues("LOCAL_TWINS", createMainTwin);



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



		((GFemModel) this.globalAssembler.getModel()).add(enrichGL);



		GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);

		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();

		int problemDimension = cN.getNumCol();



		// GL Step number

		String glStep = "-" + String.format("%02d", (int) this.stepNumber);



		for (int k = 0; k < this.globalAssembler.getModel().getNumberOfNodes(); k++) {

			for (int m = 0; m < this.globalEnrichedNodes.size(); m++) {

				if (this.globalAssembler.getModel().getNodesList().get(k).getLabel().equals(this.globalEnrichedNodes.get(m))) {

					// add gl enrichment

					ArrayList<EnrichmentType> enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel()

							.getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));

					enrichmentArray.add(enrichGL);



					Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(m));



					if (problemDimension == 2) {

						if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {

							((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glStep);

							((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

							((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							//      ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);



							((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glStep);

							((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

							((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							//      ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);



							((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glStep);

							((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

							((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							//      ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

						} else {

							// add new dofs

							// int numberOfFEMDofs =

							// fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()

							// -

							// fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();

							((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glStep);

							((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

							//           ((PointValues) currentNode.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							//         ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);



							((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glStep);

							((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

							//     ((PointValues) currentNode.getNodeValues(Node.STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

							//        ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

						}



					} else if (problemDimension == 3) {

						// add new dofs

						// int numberOfFEMDofs =

						// fatherElement.getIncidence().get(k).getNumberOfDegreesOfFreedom()

						// -

						// fatherElement.getIncidence().get(k).getNumberOfEnrichedDOF();

						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl1" + glStep);

						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						//          ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);



						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl2" + glStep);

						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						//         ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);



						((PointValues) currentNode.getNodeValues("DOF_LABELS")).addPointValue("gl3" + glStep);

						((PointValues) currentNode.getNodeValues("RESTRAINTS")).addPointValue(false);

						((PointValues) currentNode.getNodeValues(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						((PointValues) currentNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);

						//       ((PointValues) currentNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);

					}



					StringPointValues localEnricher = ((StringPointValues) currentNode.getNodeValues("LOCAL_ENRICHER"));

					localEnricher.addPointValue(this.localEnricherList.get(m));



					enrichmentArray = ((ArrayList<EnrichmentType>) this.globalAssembler.getModel()

							.getNode(this.globalEnrichedNodes.get(m)).getArrayNodeValues("ENRICHMENT_TYPE"));

				}

			}

		}

	}



	@SuppressWarnings("unchecked")

	public void eraseGFemGlobalDofs() {



		GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);

		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();

		int problemDimension = cN.getNumCol();

		// GL step number

		String glStep = "-" + String.format("%02d", ((int) this.stepNumber - 1));



		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {

			for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {

				if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {

					Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));



					ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing

					// the

					// enrichment

					// matrix

					int numberOfEnrichTypes = enrichmentArray.size();



					GFemElement auxElemGlobal = null;

					boolean stop = false;

					for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {

						for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {

							if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode()

									.equals(currentNode)) {

								auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);

								stop = true;

								break;

							}

						}

						if (stop) {

							break;

						}

					}



					ListIterator<ParametricElement> le = ((ArrayList<ParametricElement>) auxElemGlobal.getElementValues("LOCAL_ELEMENTS")).listIterator();

					stop = false;

					ParametricElement auxElement = null;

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

							if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {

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



								for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {

									currentNode.setNodeValues(Node.STATE_VARIABLE,

											currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));

								}

							}

						}

						if (problemDimension == 3) {

							StringPointValues newDofLabel = new StringPointValues();

							newDofLabel.addPointValue("dx");

							newDofLabel.addPointValue("dy");

							newDofLabel.addPointValue("dz");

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

							if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {

								newDofLabel.addPointValue("W");

								newDofLabel.addPointValue("Rx");

								newDofLabel.addPointValue("Ry");

								for (int k = 3; k < numberOfNodalDofLabels; k++) {

									if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1" + glStep)

											&& !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2" + glStep)

											&& !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3" + glStep)) {

										newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));

									}

								}



							} else {

								newDofLabel.addPointValue("dx");

								newDofLabel.addPointValue("dy");

								for (int k = 2; k < numberOfNodalDofLabels; k++) {
								  //Débora correção 11-12-18
									if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl1" + glStep)

											&& !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals("gl2" + glStep)) {

										newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));

									}

								}

								currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);



							}

						}

						if (problemDimension == 3) {

							newDofLabel.addPointValue("dx");

							newDofLabel.addPointValue("dy");

							newDofLabel.addPointValue("dz");

							for (int k = 3; k < numberOfNodalDofLabels; k++) {

								if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1" + glStep)

										&& !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2" + glStep)

										&& !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3" + glStep)) {

									newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));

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

				}

			}

		}

	}



	@SuppressWarnings("unchecked")

	public void updateGLNodalDisplacement() {

		GFemElement e = (GFemElement) globalAssembler.getModel().getElementsList().get(0);
		IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
		int problemDimension = cN.getNumCol();


		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfNodes(); i++) {

			for (int j = 0; j < this.globalEnrichedNodes.size(); j++) {

				if (this.globalAssembler.getModel().getNodesList().get(i).getLabel().equals(this.globalEnrichedNodes.get(j))) {

					Node currentNode = this.getAssembler().getModel().getNode(this.globalEnrichedNodes.get(j));

					GFemElement auxElemGlobal = null;

					boolean stop = false;

					for (int k = 0; k < this.globalAssembler.getModel().getElementsList().size(); k++) {

						for (int l = 0; l < this.globalAssembler.getModel().getElementsList().get(k).getIncidence().size(); l++) {

							if (this.globalAssembler.getModel().getElementsList().get(k).getIncidence().get(l).getNode()

									.equals(currentNode)) {

								auxElemGlobal = (GFemElement) this.globalAssembler.getModel().getElementsList().get(k);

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

						if (this.globalAssembler.getModel().getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {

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

		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {

			GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));
			
		//	IConsole.println("fatherElement: " + fatherElement.getLabel());
			
			// Informing that now we are in step 3 analysis

			fatherElement.setElementValues(fatherElement.STEP_GL, 3);



			// Informing who are the sonElement to the fatherElements



			// percorre o fatherInfo pra ver se o elemento é enriquecido

			for (int j = 0; j < fatherInfo.size(); j++) {

				// se o elemento deve ser enriquecido eu descubro qual são os filhos

				if (fatherInfo.get(j).get(0) == fatherElement.getLabel()) {

					// removendo o primeiro elemento da lista - sobra  só os elementos

					// filhos

			//	  IConsole.println("fatherInfo.get(j): " + fatherInfo.get(j).toString());
				  
					fatherInfo.get(j).remove(0);

					//        if (this.getNumMaxSteps() == 1) {

					//Débora - 21-12-18 test to fix the gl nonlinear analisis
					//Débora - 10-02-2019 desfiz o comentário desta linha 
					if (this.iterNumber == 1) {
										  
						((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(0);

						//teste Débora 10-02-2019
					// for (int m = 0; m < ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).size(); m++) {
					//    ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).remove(m);
					//  }
					  

						// depois de descobrir o label dos filhos eu busco os filhos através

						// dos vários modelos locais

						ArrayList<String> sonListString = fatherInfo.get(j);

						ArrayList<Element> sonListElement = this.stringToElement(sonListString);



						for (int m = 0; m < sonListElement.size(); m++) {
						  if(!((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).contains(sonListElement.get(m))){
						    ((ArrayList<Element>) fatherElement.getElementValues("LOCAL_ELEMENTS")).add(sonListElement.get(m));
						  }
						}

					}


// System.out.println("PRINT");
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

		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {

			GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));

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

				}

			}

		}

	}



	@SuppressWarnings("unchecked")

	public void setStepGLForFather(ArrayList<ArrayList<String>> fatherInfo) {

		// percorre elementos do modelo global

		for (int i = 0; i < this.globalAssembler.getModel().getNumberOfElements(); i++) {

			GFemElement fatherElement = ((GFemElement) this.globalAssembler.getModel().getElementsList().get(i));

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
        
        if (this.localAssemblerList.get(j).getModel() instanceof MfreeModel){ 
        for (int k = 0; k < ((MfreeModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().size(); k++) {
        
         if (sonListString.get(i) == ((MfreeModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().get(k).getLabel()) {
           //   Element e = ((HpCloudModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().get(k);
          //    System.out.println("GlobalLocal StringToElement: incidence " + e.getIncidence());
          //    System.out.println("GlobalLocal StringToElement: globalanalysismodel " + e.getGlobalAnalysisModel());
              
              sonListElement.add(((MfreeModel) this.localAssemblerList.get(j).getModel()).getMfreeElementsList().get(k));
            
          }
        }
        
        }else{
        for (int k = 0; k < this.localAssemblerList.get(j).getModel().getElementsList().size(); k++) {
         if (sonListString.get(i) == this.localAssemblerList.get(j).getModel().getElementsList().get(k).getLabel()) {
              sonListElement.add(this.localAssemblerList.get(j).getModel().getElementsList().get(k));
          //    System.out.println("GlobalLocal StringToElement:" + this.localAssemblerList.get(j).getModel().getElementsList().get(k).getGlobalAnalysisModel());
          }
        }
        } 
      }
    }
    return sonListElement;
  }




	// b is global coordinate and e1 is the element where global coordinate lies

	// on that

	@SuppressWarnings("static-access")

	public IVector giveMeDisplacement(double[] b, ParametricElement e1) {

	  ParametricElement e2 = e1;

		if (((ParametricElement) e1).isStep3()) {

			e2 = ((ParametricElement) e1.getElementValues("GLOBAL_ELEMENT"));

			e2.setElementValues(e2.STEP_GL, 2);

		}

		double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();

		double[] nodalDisplacementOnDouble = e1.getStateVariables();

		IVector displacement = null;

		
		 if(e1 instanceof GFemElement){
		   
			 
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
		 } else {
	      
	      double tol = 0.0001;
	      
	      ArrayList<ElementNode> localIncidence = e1.getIncidence();
	      //System.out.println("coords b " + b[0] + " " + b[1]);      
	      
	      for(int i = 0; i< localIncidence.size();i++){
	      
	        IPoint3d nodeCoords = localIncidence.get(i).getPoint();
	      
	       // System.out.println("nodeCoords: " + nodeCoords.getX() + " " + nodeCoords.getY()); 
	    
	        //Débora - 20-11-2018 - To void NaN
	         if (b[0]==0.0){
	            b[0]=0.000000001;
	          }
	        
	        if (b[1]==0.0){
	          b[1]=0.000000001;
	        }
	        
	        
	        if (Math.abs(nodeCoords.getX() - b[0]) < tol &&
	            (nodeCoords.getX()/b[0]) >= 0.0 && 
	           (Math.abs(nodeCoords.getY() - b[1]) < tol &&
	            (nodeCoords.getY()/b[1]) >= 0.0)) {

	         //   System.out.println("In "); 
	          
	            MfreeNode n = (MfreeNode) localIncidence.get(i).getNode();
	            
	          // the support domain (a mfreenode arraylist) => get node's dual
	          // variables and add to a vector

	          ArrayList<MfreeNode> sd = (ArrayList<MfreeNode>) n.getSupportDomain();
	          IVector nodesDisplacements = new IVector(sd.size() * sd.get(0).getNodeValues("STATE_VARIABLE").getSize());
	          

	          int count = 0;
	          for (int j = 0; j < sd.size(); j++) {

	            PointValues pv = sd.get(j).getNodeValues("STATE_VARIABLE");

	            for (int k = 0; k < pv.getSize(); k++) {
	              nodesDisplacements.setElement(count, pv.getDoublePointValue(k));
	              count++;
	            }

	          }

	          IMatrix shapeFunctionAux = (IMatrix) n.getShapeFunctions();

	          //10-09-2018 - mudei 1 para 2 para funcionar com hp-cloud
	          IMatrix shapeFunction = shapeFunctionAux.getMatrix(0, 0, 2, shapeFunctionAux.getNumCol());

	          IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(shapeFunction, shapeFunction,
	              shapeFunction);

	          displacement = shapeFunc.mul(nodesDisplacements);
	         

	        }
	        
	      }
	    
	    }
		 
		return displacement;

	}




}
