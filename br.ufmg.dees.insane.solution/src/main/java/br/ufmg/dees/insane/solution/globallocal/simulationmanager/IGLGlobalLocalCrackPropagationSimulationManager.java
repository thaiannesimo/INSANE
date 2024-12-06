package br.ufmg.dees.insane.solution.globallocal.simulationmanager;


import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Formatter;

import br.ufmg.dees.insane.solution.IGLGlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.io.ConsoleManager;
//import br.ufmg.dees.insane.util.io.IConsole;


/**
 * A class defining a simulation manager for IGL-GFEMgl strategy with crack propagation.
 * @author Ana Clara Pedras Bueno
 * @since 15/08/2023
 */

public class IGLGlobalLocalCrackPropagationSimulationManager extends GlobalLocalCrackPropagationSimulationManager{ 
	
  
  /*
   * Residual Vector
   */  
	private HashMap<String,double[]> r;
	/*
   * Interface elements of the Global Model with Meso Model
   */
  private ArrayList<String> globalInterfaceElements;
  /*
   * Interface nodes of the global Model with Meso Model
   */
  private ArrayList<String> globalInterfaceNodes;
  /*
   * Interface elements of the Meso Model with Global Model
   */
  private ArrayList<String> mesoInterfaceElements;
  /*
   * Interface elements of the Meso Model with Global Model
   */
  private ArrayList<String> mesoInterfaceNodes;
  /*
   * Indicador de convergência particularizado a mesoescala
   */
  private boolean converge;
  
  private String fileName;
  
  private int q;
  
  private int qAnt;
  
  //Túlio
  
  NumberFormat formatter = new DecimalFormat("000");
  
	/**
	 * The constructor of this class.
	 */
	public IGLGlobalLocalCrackPropagationSimulationManager() {
		
		super();
	}
		

	 public void solveMesoModel(int iterator, int index) {	    
	          
	      String title = "Meso" + formatter.format(index+1);
	      
	      ConsoleManager console = ConsoleManager.getConsole(title);
	      console.println("Running INSANE (Meso scale) ...");
	        
	    if (iterator == 0) { 
	      this.solveGlobalProblem();
	          
	          if (this.isWriteOutputFile()) {
	            sendMessage();
	          }
	        }else {// iterator > 0
	          ((GlobalSetuperGfem) this.globalSetuper).eraseGlobalLocalDofs();
	          this.solveEnrichedGlobalProblem();
	          ((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console); ///
	          
	          if (this.isWriteOutputFile()) {
	              sendMessage();
	          }
	        }
	    
	    console.println(" OK!");	    
	  }	
	
	
	/**
	 * Enrich the meso model
	 */
	public void solveGlobalLocalMesoModel(int iterator, boolean firstCycle, int index) {
		
    String title = "Meso" + formatter.format(index+1);
    
    ConsoleManager console = ConsoleManager.getConsole(title);
    console.println("Running INSANE (Enriched Meso scale) ...");	
	    
	    this.executeGlobalLocalMesoModel(iterator, firstCycle, console);
	    console.println(" OK!"); 	    
	}
	
	/**
	 * Method adapted from the 'execute' method of the mother class
	 */
	public void executeGlobalLocalMesoModel(int iterator, boolean firstCycle, ConsoleManager console) {
		
		if(iterator == 0) {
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
//		if (iterator == 0) { 	
//			this.solveGlobalProblem();
//	        
//	        if (this.isWriteOutputFile()) {
//	        	sendMessage();
//	        }
//	      }else {// iterator > 0
//	    	  ((GlobalSetuperGfem) this.globalSetuper).eraseGlobalLocalDofs();
//	    	  this.solveEnrichedGlobalProblem();
//	    	  
//	    	  if (this.isWriteOutputFile()) {
//		        	sendMessage();
//	    	  }
//	      }
			
		// Solves the Global-Local Cycles:
		this.executeIGLGlobalLocalCycles(iterator, firstCycle, console);

		long parcialEndTime = System.currentTimeMillis();
		System.out.println("\n Time of Iteration " + iterator + " in Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);
	      
	}
	

	
	/**
	 * Method adapted from 'solveGlobalLocalCycles' method of the mother class
	 */
	public void executeIGLGlobalLocalCycles(int iterator, boolean firstCycle, ConsoleManager console) {
		
		while(this.cycleNumber < this.getGlobalLocalCycles()) {
			
			console.println("\n ----------------------  Global-Local Cycle Number " + (cycleNumber + 1) + "   ---------------------- ");
			
			this.clearLists();
			
			// Erases the additional degrees of freedom due to crack propagation or
			// global-local
			// cycles.			
			if(iterator > 0 || this.cycleNumber > 0) {
				
				((GlobalSetuperGfem) globalSetuper).setStep2();
				((GlobalSetuperGfem) globalSetuper).eraseGlobalLocalDofs();
				((LocalSetuperGfem) localSetuper).removeDegenerations();
				
				if (this.isStableGlobalLocalEnrichment()) {
					((GlobalSetuperGfem) globalSetuper).eraseNodalStableMultipliers();
				}
			} 
		      
			if(firstCycle) {
				
				//firstCycle = false;
				//this.clearLists();
				 
				// *********************************** LOCAL PROBLEM
				// ***********************************

				// Builds a new local model at the beginning of each global-local cycle:
				localSetuper.buildLocalProblem();

				this.setUpLocalProblem();

				// Adds the initial notch for the first crack propagation step:
				// Adding the cracks:
				if (iterator == 0) {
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
			((GlobalSetuperGfem) this.globalSetuper).calculateStressIntensityFactorsGlobalModel(console);

			if (this.isWriteOutputFile()) {
				sendMessage();
			}
			
			// Updates the cycle number:
			this.cycleNumber = this.cycleNumber + 1;
		}
	}

  public HashMap<String, double[]> getR() {
    return r;
  }

  public void setR(HashMap<String, double[]> r) {
    this.r = r;
  }

  public ArrayList<String> getGlobalInterfaceElements() {
    return globalInterfaceElements;
  }

  public void setGlobalInterfaceElements(ArrayList<String> globalInterfaceElements) {
    this.globalInterfaceElements = globalInterfaceElements;
  }

  public ArrayList<String> getGlobalInterfaceNodes() {
    return globalInterfaceNodes;
  }

  public void setGlobalInterfaceNodes(ArrayList<String> globalInterfaceNodes) {
    this.globalInterfaceNodes = globalInterfaceNodes;
  }

  public ArrayList<String> getMesoInterfaceElements() {
    return mesoInterfaceElements;
  }

  public void setMesoInterfaceElements(ArrayList<String> mesoInterfaceElements) {
    this.mesoInterfaceElements = mesoInterfaceElements;
  }

  public ArrayList<String> getMesoInterfaceNodes() {
    return mesoInterfaceNodes;
  }

  public void setMesoInterfaceNodes(ArrayList<String> mesoInterfaceNodes) {
    this.mesoInterfaceNodes = mesoInterfaceNodes;
  }

  public boolean getConverge() {
    return converge;
  }

  public void setConverge(boolean converge) {
    this.converge = converge;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public int getq() {
    return q;
  }

  public void setq(int q) {
    this.q = q;
  }

  public int getqAnt() {
    return qAnt;
  }

  public void setqAnt(int qAnt) {
    this.qAnt = qAnt;
  }
  
  
	
}
