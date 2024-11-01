package br.ufmg.dees.insane.solution.globallocal.simulationmanager;


import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import br.ufmg.dees.insane.solution.IGLGlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.io.IConsole;


/**
 * A class defining a simulation manager for IGL-GFEMgl strategy with crack propagation.
 * @author Ana Clara Pedras Bueno
 * @since 15/08/2023
 */

/* Testando */
/* Testando 2 */
/* Testando 3 */

public class IGLGlobalLocalCrackPropagationSimulationManager extends GlobalLocalCrackPropagationSimulationManager{ 
	
	//private Solution solution;
	private IGLGlobalLocal iglGlobalLocal;
	
	boolean isMonolithic;
	boolean isStaggered;
	  
	NumberFormat formatter = new DecimalFormat("000"); 
	private int iglIterator = 0;
	private int iterator = 0;
	private boolean nextStep = false;
	private boolean firstCycle;

	private HashMap<String,double[]> u;
	private HashMap<String,double[]> fG;
	private HashMap<String,double[]> fM;
	private HashMap<String,double[]> du;
	private HashMap<String,double[]> dfG;
	private HashMap<String,double[]> r;
	private double rNormRef = 0.0;
	
	/**
	 * The constructor of this class.
	 */
	public IGLGlobalLocalCrackPropagationSimulationManager() {
		
		super();
	}
	
	@Override
	public void execute() { 

		String exec = iglGlobalLocal.getType().toUpperCase();
		
		switch(exec) {
		case ("MONOLITHIC"):
			isMonolithic = true;
			this.executeMonolithicIGLGlobalLocal();
		break;
		case ("STAGGERED"):
			isStaggered = true;
			this.executeStaggeredIGLGlobalLocal(); 
		break;
		default:
			System.out.print("No valid type of IGL-GFEMgl strategy was selected: 'MONOLITHIC' or 'STAGGERED'."); 
		}
	}
	
	/**
	 * Execute the monolithic IGL-GFEMgl strategy 
	 */
	private void executeMonolithicIGLGlobalLocal() {
	
		long startTime = System.currentTimeMillis();
		
		iglGlobalLocal.solveGlobalModel();
		u = iglGlobalLocal.getGlobalDisplacements();
		fG = iglGlobalLocal.getGlobalReactions();
		
		for(stepNumber=0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {		
			this.printCrackPropStepMsg();
			this.firstCycle = true;
			
			iglGlobalLocal.setIglAcceleration(u); //// inicializa igl acceleration
			
			while (true) {			
				this.printIterationMsg();
				
				if(this.iterator > 0 && !nextStep) {
						
						iglGlobalLocal.sendToGlobal(r);
						iglGlobalLocal.solveGlobalModel();
						du = iglGlobalLocal.getGlobalDisplacements();
						u = iglGlobalLocal.updateVar(u, du);
						u = iglGlobalLocal.getIglAcceleration().relaxation(u, du, r);
						dfG = iglGlobalLocal.getGlobalReactions();
						fG = iglGlobalLocal.updateVar(fG, dfG);	
				}
				
				nextStep = false;
				
				iglGlobalLocal.setDisplacementsToMesoModel(this.getGlobalLocalDataManager().getGlobalModel(),u);
				this.solveGlobalLocalMesoModel(); 
				fM = iglGlobalLocal.getMesoReactions(this.getGlobalLocalDataManager().getGlobalModel());
				
				this.rNormRef = iglGlobalLocal.updaterNormRef(this.rNormRef, fM);
				r = iglGlobalLocal.calculateResidualReaction(fG, fM);
				
				iglGlobalLocal.saveFiles(false, this.iterator); 
				
				this.iterator++;
				
				if(iglGlobalLocal.checkConvergence(r, this.rNormRef)) {		
					// Prepares the solution for the next propagation step:
					((LocalSetuperGfem) this.localSetuper).afterLastCycle();
					
					this.rNormRef = 0.0;
					nextStep = true;					
					break;
				}
			}	
		}
			
		iglGlobalLocal.finalResults(u); 
		iglGlobalLocal.saveFiles(true, this.iterator); 
		
		long endTime = System.currentTimeMillis();	
		String txt = "\n\nTotal time (s) = " + (endTime - startTime) / 1000;
		IConsole.print(txt);
		IConsole.setShow(true);
	}
	
	/**
	 * Execute the staggered IGL-GFEMgl strategy 
	 */
	private void executeStaggeredIGLGlobalLocal() {

		long startTime = System.currentTimeMillis();
		
		iglGlobalLocal.solveGlobalModel();
		u = iglGlobalLocal.getGlobalDisplacements();
		fG = iglGlobalLocal.getGlobalReactions();
		
		for(stepNumber=0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {		
			this.printCrackPropStepMsg();		
			this.firstCycle = true;
			
			while (true) {			
				this.printIterationMsg();
				iglGlobalLocal.setIglAcceleration(u); //// inicializa igl acceleration
				
				while (true) {
					this.printIGLIterationMsg();
					
					if(this.iglIterator > 0 && !nextStep) {
						
						iglGlobalLocal.sendToGlobal(r);
						iglGlobalLocal.solveGlobalModel();
						du = iglGlobalLocal.getGlobalDisplacements();
						u = iglGlobalLocal.updateVar(u, du);
						u = iglGlobalLocal.getIglAcceleration().relaxation(u, du, r);
						dfG = iglGlobalLocal.getGlobalReactions();
						fG = iglGlobalLocal.updateVar(fG, dfG);	

					}
					
					nextStep = false;
					
					iglGlobalLocal.setDisplacementsToMesoModel(this.getGlobalLocalDataManager().getGlobalModel(), u);
			        this.solveMesoModel();
			        fM = iglGlobalLocal.getMesoReactions(this.getGlobalLocalDataManager().getGlobalModel());
			        
			        this.rNormRef = iglGlobalLocal.updaterNormRef(this.rNormRef, fM);
					r = iglGlobalLocal.calculateResidualReaction(fG, fM);
			      
					iglGlobalLocal.saveIGLFiles(this.iterator, this.iglIterator); 
					
					this.iglIterator++; 
			        
			        if(iglGlobalLocal.checkConvergence(r, this.rNormRef))
			         break;    					
				}
				
				IConsole.print("\n");
				IConsole.setShow(true);
				IConsole.getConsole().setVisible(true);
								
				this.solveGlobalLocalMesoModel(); 
				fM = iglGlobalLocal.getMesoReactions(this.getGlobalLocalDataManager().getGlobalModel());
				
				this.rNormRef = iglGlobalLocal.updaterNormRef(this.rNormRef, fM);
				r = iglGlobalLocal.calculateResidualReaction(fG, fM);
				
				iglGlobalLocal.saveFiles(false, this.iterator);
				
				this.iterator++;
				
				if(iglGlobalLocal.checkConvergence(r, this.rNormRef)) {					
					// Prepares the solution for the next propagation step:
					((LocalSetuperGfem) this.localSetuper).afterLastCycle();
					
					this.rNormRef = 0.0;
					nextStep = true;				
					break;
				}
			}	
		}
			
		iglGlobalLocal.finalResults(u); 
		iglGlobalLocal.saveFiles(true, this.iterator); 
		
		long endTime = System.currentTimeMillis();	
		String txt = "\n\nTotal time (s) = " + (endTime - startTime) / 1000;
		IConsole.print(txt);
		IConsole.setShow(true);
		
	}
	
	/**
	 * Solve and enrich the meso model
	 */
	private void solveGlobalLocalMesoModel() {
		
		IConsole.print("\nRunning INSANE (Enriched Meso scale) ...");
	    IConsole.setShow(true);
	    
	    this.executeGlobalLocalMesoModel();
	    IConsole.print(" OK!");
	    IConsole.setShow(true); 	    
	}
	
	/**
	 * Method adapted from the 'execute' method of the mother class
	 */
	private void executeGlobalLocalMesoModel() {
		
		if(this.iterator == 0) {
			this.setCurrentSecondCrackTip(this.getInitialSecondPoint());
		    this.listOfLastPoints.add(this.getInitialSecondPoint());

		    this.setCurrentFirstCrackTip(this.getInitialFirstPoint());
		    this.listOfFirstPoints.add(this.getInitialFirstPoint());
		}
		
		this.allkILocalProblem.clear();
		this.allkIILocalProblem.clear();

		long parcialStartTime = System.currentTimeMillis();
		this.cycleNumber = 0;
		
		//Solves the global problem
		if (iterator == 0) { 	
			this.solveGlobalProblem();
	        
	        if (this.isWriteOutputFile()) {
	        	sendMessage();
	        }
	      }else {// iterator > 0
	    	  ((GlobalSetuperGfem) this.globalSetuper).eraseGlobalLocalDofs();
	    	  this.solveEnrichedGlobalProblem();
	    	  
	    	  if (this.isWriteOutputFile()) {
		        	sendMessage();
	    	  }
	      }
			
		// Solves the Global-Local Cycles:
		this.executeIGLGlobalLocalCycles();

		long parcialEndTime = System.currentTimeMillis();
		System.out.println("\n Time of Iteration " + this.iterator + " in Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);
	      
	}
	
	private void solveMesoModel() {
		
		IConsole.print("Running INSANE (Meso scale) ...");
        IConsole.setShow(true);  
        
		if (this.iterator == 0) { 
			this.solveGlobalProblem();
	        
	        if (this.isWriteOutputFile()) {
	        	sendMessage();
	        }
	      }else {// iterator > 0
	    	  ((GlobalSetuperGfem) this.globalSetuper).eraseGlobalLocalDofs();
	    	  this.solveEnrichedGlobalProblem();
	    	  ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(); ///
	    	  
	    	  if (this.isWriteOutputFile()) {
		        	sendMessage();
	    	  }
	      }
		
	    IConsole.print(" OK!");
	    IConsole.setShow(true);
	}
	
	/**
	 * Method adapted from 'solveGlobalLocalCycles' method of the mother class
	 */
	private void executeIGLGlobalLocalCycles() {
		
		while(this.cycleNumber < this.getGlobalLocalCycles()) {
			
			System.out.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");
			
			this.clearLists();
			
			// Erases the additional degrees of freedom due to crack propagation or
			// global-local
			// cycles.			
			if(this.iterator > 0 || this.cycleNumber > 0) {
				
				((GlobalSetuperGfem) globalSetuper).setStep2();
				((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
				((LocalSetuperGfem) localSetuper).removeDegenerations();
				
				if (this.isStableGlobalLocalEnrichment()) {
					((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
				}
			} 
		      
			if(firstCycle) {
				
				firstCycle = false;
				//this.clearLists();
				 
				// *********************************** LOCAL PROBLEM
				// ***********************************

				// Builds a new local model at the beginning of each global-local cycle:
				localSetuper.buildLocalProblem();

				this.setUpLocalProblem();

				// Adds the initial notch for the first crack propagation step:
				// Adding the cracks:
				if (this.iterator == 0) {
					((LocalSetuperGfem) localSetuper).addInitialNotch();
				} else {
					((LocalSetuperGfem) this.localSetuper).addAllCracks();
				}
			}
				
			// SOLVING THE LOCAL PROBLEM
			this.solveLocalProblem();
			((LocalSetuperGfem) this.localSetuper).calculateStressIntensityFactorsLocalModel();

			if (this.isLatexFigures()) {
				this.printLatexLocalProblem();
			}
			if (this.isWriteOutputFile()) {
				sendMessage();
			}

			// *********************************** ENRICHED GLOBAL PROBLEM
			// ***********************************

			this.solveEnrichedGlobalProblem();

			// SIFs:
			((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel();

			if (this.isWriteOutputFile()) {
				sendMessage();
			}
			
			// Updates the cycle number:
			this.cycleNumber = this.cycleNumber + 1;
		}
	}
	
	private void printIterationMsg() {
		
		// print console Insane
		System.out.print("\n======================= ITERATION " + formatter.format(this.iterator) + " ======================= \n");
		
		// print extra console
		String txt = "";	
		if(isMonolithic) {
			txt = "\n=============== Iteration ";
		}else {
		    txt = "\n=============== Staggered Iteration ";			
		}		
		txt += formatter.format(this.iterator);
		txt += " =============== \n";
		IConsole.print(txt);
		IConsole.setShow(true);
	}
	
	private void printIGLIterationMsg() {
	    
		// print console Insane
		System.out.println("\n                      IGL Iteration " + formatter.format(this.iglIterator));
		
		// print extra console
	    String txt;
	    txt = "\n                                          IGL Iteration ";
	    txt += formatter.format(this.iglIterator);
	    IConsole.println(txt);
	    IConsole.setShow(true);;
	}
	
	private void printCrackPropStepMsg() {
		
		// print console Insane
		System.out.println("\n                   Crack Propagation Step " + formatter.format(this.stepNumber + 1));
		
		// print extra console
		String txt = "\n                         Crack Propagation Step ";
		txt += formatter.format(this.stepNumber + 1);
		IConsole.print(txt);
		IConsole.setShow(true);		
	}

	public Solution getSolution() {
		return iglGlobalLocal;
	}

	public void setSolution(Solution solution) {
		this.iglGlobalLocal = ((IGLGlobalLocal) solution);
	}
	
}
