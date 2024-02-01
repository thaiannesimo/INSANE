package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.StringTokenizer;

import org.python.core.PyException;
import org.python.core.PyObject;
import org.python.util.PythonInterpreter;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.IGLGlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.io.InputOutputFiles;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * A class defining a simulation manager for IGL-GFEMgl strategy with crack propagation.
 * @author Ana Clara Pedras Bueno
 * @since 15/08/2023
 */

public class IGLGlobalLocalCrackPropagationSimulationManager extends GlobalLocalCrackPropagationSimulationManager{
	
	/*
	 * Type of IGL-GFEMgl strategy: monolithic or staggered
	 */
//	private String type;	
	/*
	 * Name of the type of relaxation tecnique
	 */
//	private String relaxType;
	/*
	 * Relaxation coefficient
	 */
//	private double relaxCoefficient;
	/*
	 * Tolerance of IGL iterations
	 */
//	private double iglTolerance;
	/*
	 * Interface elements of the Global Model with Meso Model
	 */
//	private ArrayList<String> globalInterfaceElements;
	/*
	 * Interface nodes of the global Model with Meso Model
	 */
//	private ArrayList<String> globalInterfaceNodes;
	/*
	 * Interface elements of the Meso Model with Global Model
	 */
//	private ArrayList<String> mesoInterfaceElements;
	/*
	 * Interface elements of the Meso Model with Global Model
	 */
//	private ArrayList<String> mesoInterfaceNodes;	
	
	private Solution solution;
	
	boolean isMonolithic;
	boolean isStaggered;
	
	private String outputFolderPath;
	private String inputFolderPath;
	private String tempFolderPath;
	  
	NumberFormat formatter; 
	private int iglIterator;
	private int iterator;
	private boolean nextStep;
	private boolean firstCycle;
	private boolean updateRNormRef;
	
	private HashMap<String,String> abaqusInfo;
	private HashMap<String,double[]> u;
	private HashMap<String,double[]> fG;
	private HashMap<String,double[]> fM;
	private HashMap<String,double[]> du;
	private HashMap<String,double[]> dfG;
	private HashMap<String,double[]> r;
	private double rNormRef;
	
	private int qAnt;
	private int q;
	
	/**
	 * The constructor of this class.
	 */
	public IGLGlobalLocalCrackPropagationSimulationManager() {
		
		super();
	    rNormRef = 0.0;
	    iglIterator = 0;
	    iterator = 0;
	    q = 0;
	    qAnt = 0;
	    nextStep = false;
	    formatter = new DecimalFormat("000");
	}
	
	@Override
	public void execute() { 
		
		String exec = ((IGLGlobalLocal) this.solution).getType().toUpperCase();
		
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
	
		this.makeFolders();
		this.prepareFiles();
		this.setAbaqusInfo();
		
		this.solveGlobalModel();
		u = this.getGlobalDisplacements();
		fG = this.getGlobalReactions();
		
		for(stepNumber=0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {		
			this.printCrackPropStepMsg();
			this.firstCycle = true;
			
			((IGLGlobalLocal) this.solution).setIglAcceleration(u); //// inicializa igl acceleration
			
			while (true) {			
				this.printIterationMsg();
				
				if(this.iterator > 0 && !nextStep) {
					
					//if(!nextStep) {/////<<
						
						this.sendToGlobal(r);
						this.solveGlobalModel();
						du = this.getGlobalDisplacements();
						u = this.updateVar(u, du);
						u = ((IGLGlobalLocal) this.solution).getIglAcceleration().relaxation(u, du, r);
						dfG = this.getGlobalReactions();
						fG = this.updateVar(fG, dfG);	
					//}	
				}
				
				nextStep = false;
				
				this.setDisplacementsToMesoModel(u);
				this.solveGlobalLocalMesoModel(); ////////// <<<< verificar 
				fM = this.getMesoReactions();
				r = calculateResidualReaction(fG, fM);
				
				this.saveFiles(false); //>>> verificar
				
				iterator ++;
				
				if(checkConvergence(r)) {					
					// Prepares the solution for the next propagation step:
					((LocalSetuperGfem) this.localSetuper).afterLastCycle();
					
					updateRNormRef = true;
					nextStep = true;					
					break;
				}
			}	
		}
			
		this.finalResults(u); 
	    //writeResults(); 
		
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
		
		this.makeFolders();
		this.prepareFiles();
		this.setAbaqusInfo();
		
		this.solveGlobalModel();
		u = this.getGlobalDisplacements();
		fG = this.getGlobalReactions();
		
		for(stepNumber=0; stepNumber < this.getCrackPropagationSteps(); stepNumber++) {		
			this.printCrackPropStepMsg();		
			this.firstCycle = true;
			//((IGLGlobalLocal) this.solution).setIglAcceleration(u); 
			
			while (true) {			
				this.printIterationMsg();
				((IGLGlobalLocal) this.solution).setIglAcceleration(u); //// inicializa igl acceleration
				
				while (true) {
					this.printIGLIterationMsg();
					
					if(this.iglIterator > 0 && !nextStep) {
						
						//if(!nextStep) {
						
							this.sendToGlobal(r);
							this.solveGlobalModel();
							du = this.getGlobalDisplacements();
							u = this.updateVar(u, du);
							u = ((IGLGlobalLocal) this.solution).getIglAcceleration().relaxation(u, du, r);
							dfG = this.getGlobalReactions();
							fG = this.updateVar(fG, dfG);
						//}
					}
					
					nextStep = false;
					
					this.setDisplacementsToMesoModel(u);
			        this.solveMesoModel();
			        fM = this.getMesoReactions();
			        r = calculateResidualReaction(fG, fM);
			      
			        this.saveIGLFiles();  //>>> terminar de implem
			      
			        iglIterator ++;  
			        
			        if(checkIGLConvergence(r))
			         break;    					
				}
				
				IConsole.print("\n");
				IConsole.setShow(true);
				IConsole.getConsole().setVisible(true);
								
				this.solveGlobalLocalMesoModel(); ////////// <<<< verificar 
				fM = this.getMesoReactions();
				r = calculateResidualReaction(fG, fM);
				
				this.saveFiles(false);
				
				iterator ++;
				
				if(checkConvergence(r)) {					
					// Prepares the solution for the next propagation step:
					((LocalSetuperGfem) this.localSetuper).afterLastCycle();
					
					updateRNormRef = true;
					nextStep = true;				
					break;
				}
			}	
		}
			
		this.finalResults(u); 
	    //writeResults(); 
		
		long endTime = System.currentTimeMillis();	
		String txt = "\n\nTotal time (s) = " + (endTime - startTime) / 1000;
		IConsole.print(txt);
		IConsole.setShow(true);
		
	}
	
	/**
	 * Solve the global model
	 */
	private void solveGlobalModel() {
	    
		IConsole.print("Running Abaqus (Global scale) ...");
	    IConsole.setShow(true);
	    IConsole.getConsole().setVisible(true);
	    
	    this.runAbaqus();
	    
	    IConsole.print(" OK!\n");
	    IConsole.setShow(true);     
	}
	
	/**
	 * Run abaqus and return the results files (global.odb, displacementsAbaqus and forcesAbaqus)
	 */
	private void runAbaqus() {
	    
	    String jobFolder = System.getProperty("user.dir");
	    String tempFolder = this.getDir() + "\\" + this.tempFolderPath;
	    String stepName = this.abaqusInfo.get("stepName");
	    String jobName = this.abaqusInfo.get("jobName");
	    String nCPUs = this.abaqusInfo.get("nCPUs");
	        
	    try(PythonInterpreter pyInterp = new PythonInterpreter()) {
	      String fileUrlPath = tempFolder.replaceAll("\\\\", "/");
	      String scriptName = "run";
	      String txt = "import sys\n" + "import os \n" + "sys.path.append('" + fileUrlPath + "')\n"+ "from "+scriptName+" import * \n";
	      pyInterp.exec(txt);
	      String funcName = "main";
	      PyObject func = pyInterp.get(funcName);
	      String [] args = {jobFolder, tempFolder, stepName, jobName, nCPUs};
	      pyInterp.set("pyObj", args);
	      PyObject pyObj = pyInterp.get("pyObj");
	           
	      if (func == null) {
	          ///("Could not find Python function: " + funcName);
	      }
	      try {
	          func.__call__(pyObj);
	      } catch (PyException e) {
	          e.printStackTrace();
	      }
	      
	      pyInterp.close();
	    }
	}
	
	/**
	 * Sends the residual forces to the global model
	 * @param r
	 */
	private void sendToGlobal(HashMap<String,double[]> r) {
	   
		///// Copy original global model from input folder to temp folder
	    String gMPathInput = this.getDir() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
	    String gMPathTemp = this.getDir() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";     
	    this.copyFile(gMPathInput, gMPathTemp);
	    
	    String tempFolder = this.getDir() + File.separator + this.tempFolderPath;
	    String stepName = this.abaqusInfo.get("stepName");
	    String modelName = this.abaqusInfo.get("modelName");
	    String IGLnodesSetName = this.abaqusInfo.get("IGLnodesSetName");
	    String instanceName = this.abaqusInfo.get("instanceName");
	    String send = this.stringR(r);
	    int suppress = true ? 1 : 0; //suprime carregamento inicial do modelo global
	    
	    try(PythonInterpreter pyInterp = new PythonInterpreter()) {
	      String fileUrlPath = tempFolder.replaceAll("\\\\", "/");
	      String scriptName = "setResForces";
	      pyInterp.exec("import sys\n" + "import os \n" + "sys.path.append('" + fileUrlPath + "')\n"+ "from "+scriptName+" import * \n");
	      String funcName = "main";
	      PyObject func = pyInterp.get(funcName);
	      String [] args = {tempFolder, stepName, modelName, IGLnodesSetName, instanceName, send, String.valueOf(suppress)};
	      pyInterp.set("pyObj", args);
	      PyObject pyObj = pyInterp.get("pyObj");
	      
	      if (func == null) {
	          ///("Could not find Python function: " + funcName);
	      }
	      try {
	          func.__call__(pyObj);
	      } catch (PyException e) {
	          e.printStackTrace();
	      }
	      
	      pyInterp.close();        
	    }	     
	}
	
	/**
	 * Read the abaqus displacement file (.txt) and return a hashmap with the nodal displacements of the global model
	 * @return hashmap with the nodal displacements of the global model
	 */
	private HashMap<String,double[]> getGlobalDisplacements(){   
	    
		String fileName = this.getDir() + File.separator + this.tempFolderPath + "\\displacementsAbaqus.txt";  
		  
	    String line, id;
	    double [] aux = null;
	    StringTokenizer stk;
	    HashMap<String,double[]> globalDisplacements = new HashMap<String,double[]>();
	    FileReader fileIn = InputOutputFiles.getReader(fileName);
	    
	    try {
	      InputOutputFiles.readLine(fileIn); // read header
	      line = InputOutputFiles.readLine(fileIn);
	      
	      while(!(line.equals(""))) {
	        
	        stk = new StringTokenizer(line);
	        
	        id = stk.nextToken();
	        int cont = stk.countTokens();
	        aux = new double [cont];
	        for (int i = 0; i < cont; i++) {
	          aux[i]=Double.parseDouble(stk.nextToken());
	        }
	        globalDisplacements.put(id, aux);
	        line = InputOutputFiles.readLine(fileIn);
	      } 
	    }catch(Exception e) {
	      e.printStackTrace();
	    }
	    
	    return globalDisplacements;
	}
	
	/**
	 * Read the abaqus forces file (.txt) and return a hashmap with the interface node reactions of the global model
	 * @return hashmap with the interface node reactions of the global model
	 */
	private HashMap<String,double[]> getGlobalReactions(){
	    
	    String fileName = this.getDir() + File.separator + this.tempFolderPath +"\\forcesAbaqus.txt";
	    
	    String line, idEl, idNode, gINodes, l;
	    int fg = 0;
	    double [] aux = null;
	    StringTokenizer stk;    
	    HashMap<String,double[]> globalReactions = new HashMap<String,double[]>();
	    ArrayList<String> globalInterfaceElements = ((IGLGlobalLocal) this.solution).getGlobalInterfaceElements();
	    ArrayList<String> globalInterfaceNodes = ((IGLGlobalLocal) this.solution).getGlobalInterfaceNodes();
	    FileReader fileIn = InputOutputFiles.getReader(fileName);
	       
	    try {   
	          line = InputOutputFiles.readLine(fileIn).trim();
	          while(true){
	            
	            if(!(line.equals(""))) {              
	              line = line.replaceAll(":", " ");
	              stk = new StringTokenizer(line);
	              l = stk.nextToken();    
	              
	              if(l.equals("Element")) {   
	                fg = 0;
	                l = stk.nextToken();
	                Iterator<String> itGlobalEleNodes = globalInterfaceElements.iterator();
	                
	                while(itGlobalEleNodes.hasNext()) {
	                  idEl = itGlobalEleNodes.next();
	                  
	                  if(idEl.equals(l)) {
	                    fg=1; //sinaliza que o elemento corrente pertence a lista de elementos da interface
	                    break;
	                  }
	                }
	              }else if(l.equals("Node")) {
	                
	                if(fg==1) { 
	                  idNode = stk.nextToken();
	                  Iterator<String> itGlobalIntNodes = globalInterfaceNodes.iterator();
	                  
	                  while(itGlobalIntNodes.hasNext()) {
	                    gINodes = itGlobalIntNodes.next();
	                    
	                    if(idNode.equals(gINodes)) {       
	                      if(globalReactions.isEmpty() || !(globalReactions.containsKey(idNode))) { //qnd o hashmap de global reactions está vazio ou o idNode ainda não foi adc ao hashmap            
	                        int cont = stk.countTokens();
	                        aux = new double [cont];
	                        for (int i = 0; i < cont; i++) {
	                          aux[i] = Double.parseDouble(stk.nextToken());
	                        }
	                      }else {               
	                        if(globalReactions.containsKey(idNode)) { //qnd o idNode já foi adc ao hashmap > acumular as reações             
	                          int cont = stk.countTokens();
	                          aux = new double [cont];
	                          double [] aux2;
	                          aux2 = globalReactions.get(idNode); //obtém as reações já adc
	                          
	                          for (int i = 0; i < cont; i++) {
	                            aux[i] = Double.parseDouble(stk.nextToken());
	                            aux[i] = aux[i] + aux2[i]; // acumula as reações já adc com as reações correntes
	                          }      
	                        }
	                      }         
	                      globalReactions.put(idNode, aux); // adc ao hashmap
	                      break;
	                    }
	                  }
	                }
	              }
	              line = InputOutputFiles.readLine(fileIn).trim();
	            }else {  // verifica se chegou ao fim do arquivo .txt. Ou seja, verifica se há duas linhas vazias consecutivas     
	              line = InputOutputFiles.readLine(fileIn);
	              if(line.equals("")){
	                break;
	              }
	            }
	          }
	    }catch(Exception e) {
	      e.printStackTrace();
	    }
	    
	    return globalReactions;             
	}
	
	/**
	 * Set the displacements of the global model as boundary condition in meso model
	 * @param displacements
	 */
	private void setDisplacementsToMesoModel(HashMap<String,double[]> displacements) {
	   
		String id,aux;
	    ArrayList<Node> mesoModelNodes = this.getGlobalLocalDataManager().getGlobalModel().getNodesList();
	    ArrayList<String> globalInterfaceNodes = ((IGLGlobalLocal) this.solution).getGlobalInterfaceNodes();
	    ArrayList<String> mesoInterfaceNodes = ((IGLGlobalLocal) this.solution).getMesoInterfaceNodes();
	   
	    for(int i=0; i<globalInterfaceNodes.size();i++) {            
	      id = globalInterfaceNodes.get(i); // id do nó da interface do modelo global
	      aux = mesoInterfaceNodes.get(i); // id do nó da interface do modelo de mesoescala na posição correspondente ao nó da interface do modelo global
	      
	      Iterator<Node> itMesoModelNodes = mesoModelNodes.iterator();    
	      while(itMesoModelNodes.hasNext()) { // percorre a lista de nós do modelo de mesoescala (que corresponde ao modelo global de global local data manager) para encontrar os nós da interface 
	        Node mesoModelNode = itMesoModelNodes.next();                
	        if(mesoModelNode.getLabel().equals(aux)) {
	        	
	  	      double aux1[] = displacements.get(id);
		      DoublePointValues dpv = new DoublePointValues();
		      for(int j=0; j<aux1.length; j++) {
		        dpv.addPointValue(aux1[j]); // cria uma variável do tipo point value a partir do vetor de doubles do hashmap displacements do modelo global
		      }
	       
	          mesoModelNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv); // seta nos nós da interface do modelo de mesoescala o point value correspondente aos deslocamentos do nó equivalente do modelo global
	          break;
	        }
	      } 
	    }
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
		
		
		/*if(iterator == 0 || nextStep) {		
			this.firstCycle = true;
			this.nextStep = false;
		}*/
		
		//Solves the global problem
		if (iterator == 0) { 
			this.solveGlobalProblem();
	        
	        if (this.isWriteOutputFile()) {
	        	sendMessage();
	        }
	      }else {// iterator > 0
	    	  //((GlobalSetuperGfem) this.globalSetuper).eraseGlobalLocalDofs();
	    	  this.solveEnrichedGlobalProblem();
	    	  
	    	  if (this.isWriteOutputFile()) {
		        	sendMessage();
	    	  }
	      }
			
		// Solves the Global-Local Cycles:
		this.solveIGLGlobalLocalCycles();

		long parcialEndTime = System.currentTimeMillis();
		System.out.println("\n Time of Iteration " + (this.iterator) + " in Step " + (this.stepNumber + 1) + " (s) = " + (parcialEndTime - parcialStartTime) / 1000);
	      
	}
	
	private void solveMesoModel() {
		
		IConsole.print("Running INSANE (Meso scale) ...");
        IConsole.setShow(true);  
        
		if (iterator == 0) { 
			this.solveGlobalProblem();
	        
	        if (this.isWriteOutputFile()) {
	        	sendMessage();
	        }
	      }else {// iterator > 0
	    	  //((GlobalSetuperGfem) this.globalSetuper).eraseGlobalLocalDofs();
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
	private void solveIGLGlobalLocalCycles() {
		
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
	
	/**
	 * Return the hashmap with the interface node reactions of the meso model 
	 * @return hashmap with the interface node reactions of the meso model
	 */
	private HashMap<String,double[]> getMesoReactions(){
	    
	    String idNode;
	    double [] aux = null;  
	    HashMap<String,double[]> mesoReactions = new HashMap<String,double[]>();
	    
	    ArrayList<String> mesoInterfaceNodes = ((IGLGlobalLocal) this.solution).getMesoInterfaceNodes();
	    ArrayList<Node> mesoModelNodes = this.getGlobalLocalDataManager().getGlobalModel().getNodesList();
	    Iterator<Node> itNodes = mesoModelNodes.iterator();
	    
	    while(itNodes.hasNext()) { // percorre a lista de nós do modelo de mesoescala (que corresponde ao modelo global de global local data manager)
	      Node nodeAux = itNodes.next();
	      
	      Iterator<String> itMesoIntNodes = mesoInterfaceNodes.iterator();
	      while(itMesoIntNodes.hasNext()) { // percorre a lista de nós da interface do modelo de mesoescala
	        idNode = itMesoIntNodes.next();
	        
	        if(nodeAux.getLabel().equals(idNode)) { // verifica se o nó corrente do modelo de mesoescala corresponde a um nó da interface
	          
	          aux = new double[nodeAux.getNumberOfDegreesOfFreedom()];
	          for(int i=0; i<nodeAux.getNumberOfDegreesOfFreedom(); i++) {         
	        	  aux[i] = nodeAux.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i);        
	          }
	          
	          mesoReactions.put(idNode, aux);
	          break;
	        }      
	      }     
	    }
	    
	    if(this.rNormRef == 0.0  || updateRNormRef) { // || updateRNormRef// se rNormRef for 0 seta como referencia a norma das reacoes da mesoescala obtida na 1° iteração	    	
	    	updateRNormRef = false;
	    	
	    	double [] vec = this.hashMapToArray(mesoReactions);
	    	IVector iVec = new IVector(vec);
	    	this.rNormRef = iVec.norm();    	
	  	}
	    
	    return mesoReactions;    
	}
	
	/**
	 * Calculate the residual reaction
	 * @param fG hashmap with the interface node reactions of the global model
	 * @param fM hashmap with the interface node reactions of the meso model
	 * @return hashmap with the residual reactions
	 */
	private HashMap<String,double[]> calculateResidualReaction(HashMap<String,double[]> fG, HashMap<String,double[]> fM){
	    
	    HashMap<String,double[]> r = new HashMap<String,double[]>();
	    String idGNode, idMNode;
	    double diff;
	    double [] aux;
	    double [] fGi;
	    double [] fMi;
	    
	    ArrayList<String> globalInterfaceNodes = ((IGLGlobalLocal) this.solution).getGlobalInterfaceNodes();
	    ArrayList<String> mesoInterfaceNodes = ((IGLGlobalLocal) this.solution).getMesoInterfaceNodes();
	        
	    for(int i=0; i<globalInterfaceNodes.size();i++) {
	      idGNode = globalInterfaceNodes.get(i); // obtém id do nó na posição i da lista de nós da interface do modelo global
	      idMNode = mesoInterfaceNodes.get(i); // obtém id do nó na posição i da lista de nós da interface do modelo mesoescala
	      
	      fGi = fG.get(idGNode); // array de double correspondente as reações do nó corrente da interface do modelo global
	      fMi = fM.get(idMNode); // array de double correspondente as reações do nó corrente da interface do modelo de mesoescala
	      
	      aux = new double[fGi.length]; 
	      for(int j=0; j<fGi.length;j++) { //calcula diferença das reações       
	        //fGi[j] = (-1)*fGi[j]; // erro: alterava o hashmap fG // force to reaction
	        diff = (-1*(((-1)*fGi[j]) + fMi[j]));
	        aux[j] = diff;   
	      }
	      
	      r.put(idGNode, aux);
	    }  
	    
	    return r;    
	}
	
	/**
	 * Check the convergence 
	 * @param r
	 * @return
	 */
	private boolean checkConvergence(HashMap<String, double[]> r) {
	    
	    boolean itConverge;
	    double rNorm;
	    
	    double [] vec = this.hashMapToArray(r);
	    IVector iVec = new IVector(vec);
	    
	    double iglTolerance = ((IGLGlobalLocal) this.solution).getIglTolerance();
	    
	    String txt = "";
	    if(isMonolithic) {
	    	txt = "\nIteration ";
	    }else {
		    txt = "\nStaggered Iteration ";	    	
	    }
	    txt += formatter.format(this.iterator - 1);
	    txt += " completed. \nChecking convergence ...";
	    IConsole.print(txt);
	    IConsole.setShow(true);
	    
	    rNorm = iVec.norm();
	    if(rNorm >= this.rNormRef*iglTolerance) {
	      txt = " Not ok. \n";
	      itConverge = false;
	    }else {
	      txt = " Ok. \n";
	      itConverge = true;
	    }
	    
	    txt += String.format("Relative residual: %2.3E \n", (rNorm/this.rNormRef));
	    IConsole.print(txt);
	    IConsole.setShow(true);
	    
	    return itConverge;
	}
	
	private boolean checkIGLConvergence(HashMap<String, double[]> r) {
	    
	    boolean itConverge;
	    double rNorm;
	    
	    double [] vec = this.hashMapToArray(r);
	    IVector iVec = new IVector(vec);
	    
	    double iglTolerance = ((IGLGlobalLocal) this.solution).getIglTolerance();
	    
	    String txt;
	    txt = "\n\nIGL Iteration ";
	    txt += formatter.format(this.iglIterator - 1);
	    txt += " completed. \nChecking convergence ...";
	    IConsole.print(txt);
	    IConsole.setShow(true);
	    
	    rNorm = iVec.norm();
	    if(rNorm >= this.rNormRef*iglTolerance) {
	      txt = " Not ok. \n";
	      itConverge = false;
	    }else {
	      txt = " Ok. \n";
	      itConverge = true;
	    }
	    
	    txt += String.format("Relative residual: %2.3E \n", (rNorm/this.rNormRef));
	    IConsole.print(txt);
	    IConsole.setShow(true);
	    
	    return itConverge;
	}
	
	/**
	 * Set the accumulated displacements in the global model and run the global model one last time
	 * @param u displacements
	 */
	private void finalResults(HashMap<String, double[]> u) {
	    
	    this.printFinalMsg();    
	    ///// Copy original global model from input folder to temp folder
	    String gMPathInput = this.getDir() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
	    String gMPathTemp = this.getDir() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";     
	    
	    this.copyFile(gMPathInput, gMPathTemp);
	    
	    this.setDisplacementsGlobalModel(u);
	    this.solveGlobalModel();
	    this.saveFiles(true);
	    
	    String txt;
	    txt = "\n===============         DONE         ";
	    txt += "===============";
	    IConsole.print(txt);
	    IConsole.setShow(true);	    
	}
	
	/**
	 * Sets the displacements in global model 
	 */
	private void setDisplacementsGlobalModel(HashMap<String, double[]> u) {
	    
		this.printDisplacements(u);
	    
	    String tempFolder = this.getDir() + File.separator + this.tempFolderPath;
	    String stepName = this.abaqusInfo.get("stepName");
	    String modelName = this.abaqusInfo.get("modelName");
	    String instanceName = this.abaqusInfo.get("instanceName");
	    String dispFile = this.getDir() + File.separator + "displacementsAbaqus.txt";
	    int supress = true ? 1 : 0; //suprime carregamento inicial do modelo global
	    
	    try(PythonInterpreter pyInterp = new PythonInterpreter()) {
	      String fileUrlPath = tempFolder.replaceAll("\\\\", "/");
	      String scriptName = "setDisp";
	      pyInterp.exec("import sys\n" + "import os \n" + "sys.path.append('" + fileUrlPath + "')\n"+ "from "+scriptName+" import * \n");
	      String funcName = "main";
	      PyObject func = pyInterp.get(funcName);
	      String [] args = {tempFolder, stepName, modelName, instanceName, dispFile, String.valueOf(supress)};
	      pyInterp.set("pyObj", args);
	      PyObject pyObj = pyInterp.get("pyObj");
	      
	      if (func == null) {
	          ///("Could not find Python function: " + funcName);
	      }
	      try {
	          func.__call__(pyObj);
	      } catch (PyException e) {
	          e.printStackTrace();
	      }
	      
	      pyInterp.close();
	    }    
	}
	
	/**
	 * Transforms r from HashMap<String, double[]> to string
	 * @param r 
	 * @return
	 */
	private  String stringR(HashMap<String, double[]> r){    
	    String key, text = "";
	    
	    int j=0;
	    text += "{";
	    for(Map.Entry<String,double []> iter : r.entrySet()) {
	      key = iter.getKey();
	      if(j==0) {
	        text += "'" + key + "'" +": [";
	      }else {
	        text += ", "+ "'" + key + "'" +": [";
	      }
	      
	      for(int i=0; i<iter.getValue().length; i++) {
	        text += "'";
	        text += String.format("%1.15E",iter.getValue()[i]).replaceAll(",", ".");
	        text += "'";
	        if(i<iter.getValue().length - 1) {
	          text += ", "; 
	        }  
	      }
	      
	      text += "]";
	      j++;
	    }
	    text += "}";
	    
	    return text;
	}
	
	/**
	 * Writes a file .txt with the displacements 
	 * @param u displacements
	 */
	private void printDisplacements(HashMap<String, double[]> u) {
	    
	    String fileName = this.getDir() + File.separator + "displacementsAbaqus";
	    PrintStream fileOut;
	    fileOut = InputOutputFiles.getPrinter(fileName, ".txt");
	    
	    double id;
	    String text,  key;
	    
	    try {      
	      text = "NODE ID                         x                           y\n";///header
	      
	      for(Map.Entry<String,double []> iter : u.entrySet()) {
	        key = iter.getKey();
	        id = Double.parseDouble(key);
	        text += String.format("%7.0f", id);
	        for(int i=0; i<iter.getValue().length; i++) {
	          text+="    ";
	          text += String.format("%24.15E",iter.getValue()[i]).replaceAll(",", ".");
	        } 
	        text += "\n";
	      }
	      
	      fileOut.print(text);
	      fileOut.close();
	      
	    }catch(Exception e) {
	      e.printStackTrace();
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

	/**
	 * If fnl is false, save the results files of the current iteration. If fnl is true, save the last results files
	 * @param fnl flag of the last iteration
	 */
	private void saveFiles(boolean fnl) {
	    
	    String folder; 	    
	    if(fnl) {    
	      qAnt = q - (1 + (2*this.getGlobalLocalCycles()));
	      folder = this.getDir() +File.separator + this.outputFolderPath + File.separator +"Final";
	      File finalFolder = new File(folder);
	      if (finalFolder.mkdir()) {
	          // TODO
	      } 
	      
	    }else {
	    	
	      qAnt = q;
	      String txt = "Iteration ";
	      txt += formatter.format(this.iterator);
	      
	      folder = this.getDir() +File.separator + this.outputFolderPath + File.separator + txt;
	      
	      File iterFolder = new File(folder);
	      if (iterFolder.mkdir()) {
	          // TODO
	      } 
	    }
	    
	    String fromGModel = this.getDir() +  File.separator + this.tempFolderPath + "\\GlobalModel.cae";
	    String toGModel = folder + File.separator + "GlobalModel.cae";
	    
	    this.copyFile(fromGModel, toGModel);
	    
	    String fromGResults = this.getDir() + File.separator + this.tempFolderPath + File.separator + this.abaqusInfo.get("jobName") + ".odb";
	    String toGResults = folder + File.separator + "GlobalResults.odb";
	    
	    this.copyFile(fromGResults, toGResults);
	    
	    //qAnt = q;
	    q = qAnt + (1 + (2*this.getGlobalLocalCycles()));
	    int j = 0;
	    
	    for(int i = qAnt; i<q; i++) { ///// <<< verificar se esta é mesma a forma correta de obter os resultados a cada iteração
	    	
	    	String fromMesoResult= this.getDir() + File.separator + "RESULTS" + File.separator + this.getFileName() + File.separator + this.getFileName() + "-LOAD_COMBINATION-"+ formatter.format(i+1) + ".xml";
	    	String toMesoResult = folder + File.separator + "MesoResults-LOAD_COMBINATION-"+ formatter.format(j+1) + ".xml";
	        
	        this.copyFile(fromMesoResult, toMesoResult);
	        j++;
	    }   
	}
	
	private void saveIGLFiles() {
		    
		String folder; 
		  
		String txt = "Iteration ";
		txt += formatter.format(this.iterator);
		txt +=" - ";
		txt += formatter.format(this.iglIterator);
		    
		folder = this.getDir() +File.separator + this.outputFolderPath + File.separator + txt;
		    
		File iterFolder = new File(folder);
		if (iterFolder.mkdir()) {
			// TODO
		} 
		    
		String fromGModel = this.getDir() +  File.separator + this.tempFolderPath + "\\GlobalModel.cae";
		String toGModel = folder + File.separator + "GlobalModel.cae";
		    
		this.copyFile(fromGModel, toGModel);
		    
		String fromGResults = this.getDir() + File.separator + this.tempFolderPath + File.separator + this.abaqusInfo.get("jobName") + ".odb";
		String toGResults = folder + File.separator + "GlobalResults.odb";
		    
		this.copyFile(fromGResults, toGResults);	
		
    	String fromMesoResult= this.getDir() + File.separator + "RESULTS" + File.separator + this.getFileName() + File.separator + this.getFileName() + "-LOAD_COMBINATION-"+ formatter.format(q+1) + ".xml";
    	String toMesoResult = folder + File.separator + "MesoResults-LOAD_COMBINATION-001.xml";        
    	q++;
    	
        this.copyFile(fromMesoResult, toMesoResult);
		
	}
	
	private void printFinalMsg() {
		
		String type = ((IGLGlobalLocal) this.solution).getType();
		String relaxType = ((IGLGlobalLocal) this.solution).getRelaxType();
		double iglTolerance = ((IGLGlobalLocal) this.solution).getIglTolerance();
		String txt;
		txt = "\n\n===============    Final Solution  ";
		txt += " ===============";
		txt += "\nType of strategy: "+ type; 
		txt += "\nRelaxation type: "+ relaxType;
		txt += "\nRelative residue criteria: ";
		txt += String.format("%2.3E", iglTolerance).replaceAll(",", ".");
		txt += "\n\nRunning final solution of the global model ...\n";
		IConsole.print(txt);
		IConsole.setShow(true);		    
	}
	
	/**
	 * Create folders to save files.
	 */
	private void makeFolders() {
		
		Date now = new Date();
	    String d = new SimpleDateFormat("yyyy-MM-dd").format(now);
	    String h = new SimpleDateFormat("HH").format(now);
	    String m = new SimpleDateFormat("mm").format(now);
	    String s = new SimpleDateFormat("ss").format(now);
	    String rCoefficient = String.format("%1.3f", ((IGLGlobalLocal) this.solution).getRelaxCoefficient()).replaceAll(",", ".");
	    String tol = String.format("%2.0E", ((IGLGlobalLocal) this.solution).getIglTolerance()).replaceAll(",", ".");
	    String relaxType = ((IGLGlobalLocal) this.solution).getRelaxType();
	    String type = ((IGLGlobalLocal) this.solution).getType();
	    
	    this.outputFolderPath = d + " " + h + "h" + m + "m" + s + "s" + " - " + type + " - " + tol + " - " + relaxType + " - " + rCoefficient +"\\";
	    
	    this.inputFolderPath = outputFolderPath + "Input files";
	    this.tempFolderPath = outputFolderPath + "temp";
	  
	    File newdir = new File(this.getDir());
	    if (newdir.mkdir()) {
	        // TODO
	    }
	    
	    File outputFolder = new File(newdir.getAbsolutePath() + File.separator + this.outputFolderPath);
	    if (outputFolder.mkdir()) {
	        // TODO
	    }
	    
	    File inputFolder = new File(newdir.getAbsoluteFile() + File.separator + this.inputFolderPath);
	    if (inputFolder.mkdir()) {
	        // TODO
	    }
	      
	    File tempFolder = new File(newdir.getAbsoluteFile() + File.separator + this.tempFolderPath);
	    if (tempFolder.mkdir()) {
	        // TODO
	    } 
	}
	
	private void prepareFiles() {
	    
	    String gMPathInput = this.getDir() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
	    String fromGMFile = this.getGlobalModelPath();	    
	    this.copyFile(fromGMFile, gMPathInput);
	        
	    String mMPathInput = this.getDir() + File.separator + this.inputFolderPath + "\\MesoModel.xml";
	    String fromMMFile = ((IGLGlobalLocal) this.solution).getGlobalPath();
	    this.copyFile(fromMMFile, mMPathInput);
	    
	    String gMPathTemp = this.getDir() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";	    
	    this.copyFile(fromGMFile, gMPathTemp);
	    
	    String mMPathTemp = this.getDir() + File.separator + this.tempFolderPath + "\\MesoModel.xml";
	    this.copyFile(fromMMFile, mMPathTemp);
	    
	    this.copyAbaqusScripts();
	}
	
	/**
	 * Copy scripts from source folder to temp files folder
	 */
	private void copyAbaqusScripts() {
	  
		String fromAbDisp = this.getDir() + File.separator + "Abaqus_getDisplacements.py";
	    String toAbDisp = this.getDir() + File.separator + this.tempFolderPath + "\\Abaqus_getDisplacements.py";	    
	    this.copyFile(fromAbDisp, toAbDisp);
	    
	    String fromAbElNodForc = this.getDir() + File.separator + "Abaqus_getElementNodalForces.py";
	    String toAbElNodForc = this.getDir() + File.separator + this.tempFolderPath + "\\Abaqus_getElementNodalForces.py";	    
	    this.copyFile(fromAbElNodForc, toAbElNodForc);
	    
	    String fromAbRun = this.getDir() + File.separator + "Abaqus_run.py";
	    String toAbRun = this.getDir() + File.separator + this.tempFolderPath + "\\Abaqus_run.py";	    
	    this.copyFile(fromAbRun, toAbRun);
	    
	    String fromAbSetFor = this.getDir() + File.separator + "Abaqus_setForces.py";
	    String toAbSetFor = this.getDir() + File.separator + this.tempFolderPath + "\\Abaqus_setForces.py";	    
	    this.copyFile(fromAbSetFor, toAbSetFor);
	    
	    String fromAbSetDisp = this.getDir() + File.separator + "Abaqus_setDisplacements.py";
	    String toAbSetDisp = this.getDir() + File.separator + this.tempFolderPath + "\\Abaqus_setDisplacements.py";	    
	    this.copyFile(fromAbSetDisp, toAbSetDisp);
	    
	    String fromRun = this.getDir() + File.separator + "run.py";
	    String toRun = this.getDir() + File.separator + this.tempFolderPath + "\\run.py";	    
	    this.copyFile(fromRun, toRun);
	    
	    String fromSet = this.getDir() + File.separator + "setResForces.py";
	    String toSet = this.getDir() + File.separator + this.tempFolderPath + "\\setResForces.py";	    
	    this.copyFile(fromSet, toSet);
	    
	    String fromDisp = this.getDir() + File.separator + "setDisp.py";
	    String toDisp = this.getDir() + File.separator + this.tempFolderPath + "\\setDisp.py";	    
	    this.copyFile(fromDisp, toDisp);	    
	}
	
	/*
	 * Read abaqusInfo.txt and set abaqus info
	 */
	private void setAbaqusInfo() {
	    
		String fileName = this.getDir() + File.separator + "abaqusInfo.txt";
	    String line, k, v;
	    StringTokenizer stk;
	    this.abaqusInfo = new HashMap<String, String>();
	    FileReader fileIn = InputOutputFiles.getReader(fileName);
	    
	    try {
	      line = InputOutputFiles.readLine(fileIn);
	      
	      while(!(line.equals(""))) {
	        
	        stk = new StringTokenizer(line,":");
	        k = stk.nextToken().trim();
	        v = stk.nextToken().trim();
	        
	        this.abaqusInfo.put(k, v);
	        
	        line = InputOutputFiles.readLine(fileIn);
	      } 
	    }catch(Exception e) {
	      e.printStackTrace();
	    }  
	  }
	
	/**
	 * Returns the directory path of the input file.
	 * @return directory path of the input file if file exists or nothing if the file does not exist.
	 */
	private String getDir() {
		
	    String path = ((IGLGlobalLocal) this.solution).getGlobalPath();
	    int pos = path.lastIndexOf(File.separatorChar);
	    if (pos > -1) {
	       return path.substring(0, pos);
	    }
	    return "";
	}
	
	/**
	 * Returns the file name of the input file
	 * @return file name of the input file if file exists or nothing if the file does not exist
	 */
	private String getFileName(){
	    
		String path = ((IGLGlobalLocal) this.solution).getGlobalPath();
		int indice = path.lastIndexOf(File.separatorChar);
		if (indice > -1) {
			return path.substring(indice+1).replace(".xml", "");
	    }
	    return "";
	}	
	
	/**
	 * Returns the source path of the global model (abaqus model)
	 * @return global model source path
	 */
	private String getGlobalModelPath() {
	    
		String gModelPath = this.getDir() + File.separator + "global.cae";
	    return gModelPath;
	}
	
	/**
	 * Increment the variable
	 * @param x accumulated 
	 * @param dx increment
	 * @return u updated variable
	 */
	private HashMap<String,double[]> updateVar(HashMap<String, double[]> x, HashMap<String, double[]> dx){
	    
	    HashMap<String, double[]> upX = new HashMap<String, double[]>();
	    String key;
	    double [] vAux;
	    
	    for(Map.Entry<String,double []> iter : x.entrySet()) {
	      key = iter.getKey();
	      vAux = new double[iter.getValue().length];
	      for(int i=0; i<iter.getValue().length; i++) {
	        vAux[i] = x.get(key)[i] + dx.get(key)[i];
	      }    
	      upX.put(key,vAux);    
	    }
	    
	    return upX;
	}
	  
	/**
	 * Copy file from original location to destination location.
	 * @param from orgn
	 * @param to dstn
	 */
	private void copyFile(String from, String to) {
		    
		File fromFile = new File(from);
		File toFile = new File(to);
		    
		try {
			Files.copy(fromFile.toPath(), toFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException ex) {
			ex.printStackTrace();
		}    
	}
	
	/**
	 * Create e return an array of double from a hashmap 
	 * @param hm hashmap 
	 * @return array
	 */
	private double[] hashMapToArray(HashMap<String,double[]> hm) {
	    
	    ArrayList<Double> arrayList = new ArrayList<Double>();
	    double aux;
	    
	    for(Map.Entry<String,double []> iter : hm.entrySet()) {
	      for(int i=0; i<iter.getValue().length; i++) {
	        aux = iter.getValue()[i];
	        arrayList.add(aux);
	      }
	    }
	    
	    double [] array = new double[arrayList.size()];
	    for(int j=0; j<array.length; j++) {
	      array[j] = arrayList.get(j);
	    }
	    
	    return array;
	}

	public Solution getSolution() {
		return solution;
	}

	public void setSolution(Solution solution) {
		this.solution = solution;
	}
	
	/*public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getRelaxType() {
		return relaxType;
	}
	public void setRelaxType(String relaxType) {
		this.relaxType = relaxType;
	}
	public double getRelaxCoefficient() {
		return relaxCoefficient;
	}
	public void setRelaxCoefficient(double relaxCoefficient) {
		this.relaxCoefficient = relaxCoefficient;
	}
	public double getIglTolerance() {
		return iglTolerance;
	}
	public void setIglTolerance(double iglTolerance) {
		this.iglTolerance = iglTolerance;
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
	}*/
	
}
