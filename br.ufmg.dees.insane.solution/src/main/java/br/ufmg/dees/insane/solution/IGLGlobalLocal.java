package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.iglacceleration.IglAcceleration;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.io.InputOutputFiles;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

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
//import org.python.core.PyException;
//import org.python.core.PyObject;
//import org.python.core.PyString;
import org.python.util.PythonInterpreter;


/**
 * A class defining a IGL-MEFGgl strategy.
 * @author Ana Clara Pedras Bueno
 * @since 06/06/2023
 */

public class IGLGlobalLocal extends GlobalLocal{
  
  /**
   * Type of IGL-GFEMgl strategy: monolithic or staggered
   */
  private static final long serialVersionUID = 1L;
  
  private String type;
  /**
   * Name of the type of relaxation tecnique
   */
  private String relaxType;
  /**
   * Relaxation coefficient
   */
  private double relaxCoefficient;
  /**
   * Tolerance of IGL iterations
   */
  private double iglTolerance;
  /**
   * Interface elements of the Global Model with Local Model
   */
  private ArrayList<String> globalInterfaceElements;
  /**
   * Interface nodes of the global Model with Local Model
   */
  private ArrayList<String> globalInterfaceNodes;
  /**
   * Interface elements of the Local Model with Global Model
   */
  private ArrayList<String> localInterfaceElements;
  /**
   * Interface elements of the Local Model with Global Model
   */
  private ArrayList<String> localInterfaceNodes;
  
  //private String glStep = ""; /// step of global local analysis (op.: global, local, globalEnr) 
  
  private String outputFolderPath;
  private String inputFolderPath;
  private String tempFolderPath;
  
  NumberFormat formatter; 
  private int iglIterator;
  private int iterator;
  private boolean isMonolithic;
  private boolean isStaggered;
  
  private HashMap<String,String> abaqusInfo;
  private HashMap<String,double[]> u;
  private HashMap<String,double[]> du;
  private HashMap<String,double[]> fG;
  private HashMap<String,double[]> dfG;
  private HashMap<String,double[]> fL;
  private HashMap<String,double[]> r;
  double rNormRef;
  
  private IglAcceleration iglAcc;
  
  /**
   * The constructor of this class.
   */
  public IGLGlobalLocal() {

    super();
    rNormRef = 0.0;
    iglIterator = 0;
    iterator = 0;
    formatter = new DecimalFormat("000");
  }
  
  @Override
  public void execute() throws Exception {
	 
	  String exec = this.type.toUpperCase();
		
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
  private void executeMonolithicIGLGlobalLocal() throws Exception{
	  
	  	this.makeFolders();
	    this.prepareFiles();
	    this.setAbaqusInfo();
	    
	    this.solveGlobalModel();
	    u = this.getGlobalDisplacements();
	    iglAcc = IglAcceleration.factoryIglAcc(this.relaxType, this.relaxCoefficient, u, this.globalInterfaceNodes);
	    fG = this.getGlobalReactions();
	    
	    while(true) {
	    	
	    	 this.printIterationMsg();
	         
	         if(iterator > 0) {
	           
	           this.sendToGlobal(r); //(abaqus) > envia para o modelo global o vetor resíduo
	           this.solveGlobalModel();
	           du = this.getGlobalDisplacements();
	           u = this.updateVar(u, du);
	           u = iglAcc.relaxation(u, du, r);
	           dfG = this.getGlobalReactions();
	           fG = this.updateVar(fG, dfG);
	           
	         }
	         
	         this.setDisplacementsToMesoModel(u);
	         this.solveGLMesoModel();
	         fL = this.getLocalReactions();
	         r = calculateResidualReaction(fG, fL);
	       
	         this.saveIGLFiles();
	       
	         if(checkConvergence(r))
	          break;
	         iterator ++; 
	    }
	    
	    this.finalResults(u);
	    //writeResults(); 
  }
  
  /**
   * Execute the staggered IGL-GFEMgl strategy
   */
  private void executeStaggeredIGLGlobalLocal() throws Exception {
	  
	    this.makeFolders();
	    this.prepareFiles();
	    this.setAbaqusInfo();
	    
	    this.solveGlobalModel();
	    u = this.getGlobalDisplacements();
	    iglAcc = IglAcceleration.factoryIglAcc(this.relaxType, this.relaxCoefficient, u, this.globalInterfaceNodes);
	    fG = this.getGlobalReactions();
	    
	    while(true) {
	    	
	        this.printIterationMsg();  
	    
	        while(true) {
		      
		        this.printIGLIterationMsg();
		        
		        if(iglIterator > 0) {
		          
		          this.sendToGlobal(r); //(abaqus) > envia para o modelo global o vetor resíduo
		          this.solveGlobalModel();
		          du = this.getGlobalDisplacements();
		          u = this.updateVar(u, du);
		          u = iglAcc.relaxation(u, du, r);
		          dfG = this.getGlobalReactions();
		          fG = this.updateVar(fG, dfG);
		          
		        }
		        
		        this.setDisplacementsToMesoModel(u);
		        this.solveMesoModel();
		        fL = this.getLocalReactions();
		        r = calculateResidualReaction(fG, fL);
		      
		        this.saveIGLFiles();
		      
		        if(checkIGLConvergence(r))
		         break;
		        iglIterator ++;      
		      }
		      
		      iglIterator ++;
		      IConsole.print("\n");
		      IConsole.setShow(true);
		      IConsole.getConsole().setVisible(true);
		      
		      
		      this.solveGLMesoModel();
		      fL = this.getLocalReactions();
		      r = calculateResidualReaction(fG, fL);
		      
		      this.saveFiles(false);
		      
		      if(checkConvergence(r))
		        break;
		      iterator ++;
		}
	   
	    this.finalResults(u);
	    //writeResults();   
	    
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
    String tempFolder = this.getFolderPath() + "\\" + this.tempFolderPath;
    String stepName = this.abaqusInfo.get("stepName");
    String jobName = this.abaqusInfo.get("jobName");
    String nCPUs = this.abaqusInfo.get("nCPUs");
        
    try(PythonInterpreter pyInterp = new PythonInterpreter()) {
      String fileUrlPath = tempFolder.replaceAll("\\\\", "/");
      String scriptName = "run";
      pyInterp.exec("import sys\n" + "import os \n" + "sys.path.append('" + fileUrlPath + "')\n"+ "from "+scriptName+" import * \n");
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
    String gMPathInput = this.getFolderPath() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
    String gMPathTemp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";     
    this.copyFile(gMPathInput, gMPathTemp);
    
    String tempFolder = this.getFolderPath() + File.separator + this.tempFolderPath;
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
   * Read the abaqus displacement file (.txt) and return a hashmap with the nodal displacements of the global model
   * @param fileName (.txt)
   * @return hashmap with the nodal displacements of the global model
   */
  private HashMap<String,double[]> getGlobalDisplacements(){   
    String fileName = this.getFolderPath() + File.separator + this.tempFolderPath + "\\displacementsAbaqus.txt";
	  
	  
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
    
    String fileName = this.getFolderPath() + File.separator + this.tempFolderPath +"\\forcesAbaqus.txt";
    
    String line, idEl, idNode, gINodes, l;
    int fg = 0;
    double [] aux = null;
    StringTokenizer stk;    
    HashMap<String,double[]> globalReactions = new HashMap<String,double[]>();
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
                Iterator<String> itGlobalEleNodes = this.globalInterfaceElements.iterator();
                
                while(itGlobalEleNodes.hasNext()) {
                  idEl = itGlobalEleNodes.next();
                  
                  if(idEl.equals(l)) {
                    fg=1; //sinaliza que o elemento corrente pertence a lista de elementos da interface
                  }
                }
              }else if(l.equals("Node")) {
                
                if(fg==1) {  
                  idNode = stk.nextToken();
                  Iterator<String> itGlobalIntNodes = this.globalInterfaceNodes.iterator();
                  
                  while(itGlobalIntNodes.hasNext()) {
                    gINodes = itGlobalIntNodes.next();
                    
                    if(idNode.equals(gINodes)) {       
                      if(globalReactions.isEmpty() || !(globalReactions.containsKey(idNode))) {             
                        int cont = stk.countTokens();
                        aux = new double [cont];
                        for (int i = 0; i < cont; i++) {
                          aux[i] = Double.parseDouble(stk.nextToken());
                        }
                      }else {               
                        if(globalReactions.containsKey(idNode)) {             
                          int cont = stk.countTokens();
                          aux = new double [cont];
                          double [] aux2;
                          aux2 = globalReactions.get(idNode);
                          
                          for (int i = 0; i < cont; i++) {
                            aux[i] = Double.parseDouble(stk.nextToken());
                            aux[i] = aux[i] + aux2[i];
                          }      
                        }
                      }         
                      globalReactions.put(idNode, aux);
                      break;
                    }
                  }
                }
              }
              line = InputOutputFiles.readLine(fileIn).trim();
            }else {      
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
   * Increment the variable
   * @param x accumulated =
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
   * Set the displacements of the global model as boundary condition in meso model
   * @param displacements
   */
  private void setDisplacementsToMesoModel(HashMap<String,double[]> displacements) {
   
    String id,aux;
    ArrayList<Node> mesoModelNodes = this.getAssembler().getModel().getNodesList();
   
    for(int i=0; i<this.globalInterfaceNodes.size();i++) {            
      id = this.globalInterfaceNodes.get(i);
      aux = this.localInterfaceNodes.get(i);
      
      double aux1[] = displacements.get(id);
      DoublePointValues dpv = new DoublePointValues();
      for(int j=0; j<aux1.length; j++) {
        dpv.addPointValue(aux1[j]);
      }
      Iterator<Node> itMesoModelNodes = mesoModelNodes.iterator();
          
      while(itMesoModelNodes.hasNext()) {
        Node mesoModelNode = itMesoModelNodes.next();                
        if(mesoModelNode.getLabel().equals(aux)) {
          mesoModelNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
          break;
        }
      } 
    }
  }
  
  /**
   * Solve IGL meso Model 
   * @throws Exception
   */
  private void solveMesoModel() throws Exception { 
      
      // solving global problem
      if (this.getAssembler().getSizeOfXu() != 0) {
    	  
          this.setGlStep(1);
          
          IConsole.print("Running INSANE (Meso scale) ...");
          IConsole.setShow(true);  
    	  
          System.out.println("\nSolving Meso scale");
          
          //super.solveGlobalProblem();
         
        // begin - init global elements in GFemElement
        /*for (int i = 0; i < this.getAssembler().getModel().getNumberOfElements(); i++) {
          ArrayList<Element> localElements = new ArrayList<Element>();
          localElements.add(this.getAssembler().getModel().getElementsList().get(i));
          ((GFemElement) this.getAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
        }*/
        // end - creating ArrayList with labels
          
        
        this.getSel().setBVector(new IVector(this.getAssembler().getSizeOfXu()));
        this.getAssembler().addLoading(this.getLoadCombination());
        if ((this.getAssembler() instanceof GFemAssembler) && (this.getRestraintCombination() != null)) {
          ((GFemAssembler) this.getAssembler()).addRestraints(this.getRestraintCombination());
        }
        IVector v = this.getAssembler().getNp();
        this.getSel().addToBVector(v);
        this.getSel().addToBVector(this.getAssembler().getEp());
        this.getSel().addToBVector(this.getCupXp());
        IMatrix cuu = this.getAssembler().getCuu();
        this.getSel().setAMatrix(cuu);

        // Choice of the solver:
        long startTime = System.currentTimeMillis();
        if (this.getGlobalSolverType() == 1) { // Cholesky method
          this.getSel().choleskySolver(cuu, this.getSel().getBVector());

        } else if (this.getGlobalSolverType() == 2) { // Crout method
          this.getSel().croutSolver(cuu, this.getSel().getBVector());

        } else if (this.getGlobalSolverType() == 3) { // Pre-Conditioned Conjugate
                                                 // Gradients method
          this.getSel().preconditionedConjugateGradientsSolver(cuu, this.getSel().getBVector());

        } else if (this.getGlobalSolverType() == 4) { // Babuska Method with PCCG
          this.getSel().babuskaSolverWithPccgDiag(cuu, this.getSel().getBVector());

        } else if (this.getGlobalSolverType() == 200) { // SuiteSparse
          double[] w = new double[this.getSel().getBVector().getSize()];
          w = ((SparseMatrix) cuu).sparseSolver(this.getSel().getBVector().getVector(), w);
          this.getSel().setXVector(new IVector(w));

        } else if (this.getGlobalSolverType() == 201) { // SuiteSparse
          double[] w = new double[this.getSel().getBVector().getSize()];
          w = ((SparseMatrix) cuu).babuskaSparseSolver(this.getSel().getBVector().getVector(), w);
          this.getSel().setXVector(new IVector(w));
        } else {
          this.getSel().croutSolver();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");

        this.getAssembler().setXu(this.getSel().getXVector());

        this.getSel().setAMatrix(this.getAssembler().getCpu());
        this.getSel().setXVector(this.getAssembler().getXu());
        this.getSel().solverB();
        this.getSel().subFromBVector(this.getAssembler().getEu());
        this.getSel().addToBVector(this.getCppXp());
        // Subtracting possibles dual variables previously set.
        this.getSel().subFromBVector(this.getAssembler().getNu());

        this.getAssembler().setNu(this.getSel().getBVector());
        this.getAssembler().setXp();
        this.getAssembler().update();

        IVector desl = this.getAssembler().getX();

        IVector forc = this.getAssembler().getE();

        forc.add(this.getAssembler().getN());
        double strainEnergy = (desl.dot(forc)) / 2;
        int ngl = forc.getSize();
        System.out.println("\nStrain Energy 1st step = " + strainEnergy);
        System.out.println("Degrees of freedom = " + ngl);
      

    } else {
    	Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList().iterator();
        while (it.hasNext()) {
          this.getAssembler().initLoading();
          System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());
          this.getSel().setBVector(new IVector(this.getAssembler().getSizeOfXp()));
          this.getSel().setAMatrix(this.getAssembler().getCpu());
          this.getSel().setXVector(this.getAssembler().getXu());
          this.getSel().solverB();
          this.getSel().subFromBVector(this.getAssembler().getEu());
          this.getSel().addToBVector(this.getCppXp());
          // Subtracting possibles dual variables previously set.
          this.getSel().subFromBVector(this.getAssembler().getNu());
          this.getAssembler().setNu(this.getSel().getBVector());

          this.getAssembler().setXp();
          this.getAssembler().update();
        }
    }
    // end global
    
    
    IConsole.print(" OK!");
    IConsole.setShow(true);   
  }
  
  /**
   * Solve global-local meso Model
   */
  private void solveGLMesoModel() throws Exception{
    
    IConsole.print("\nRunning INSANE (Enriched Meso scale) ...");
    IConsole.setShow(true);
    
    super.execute();// executa iteração global-local 
    //this.executeGlobalLocal();
    
    IConsole.print(" OK!");
    IConsole.setShow(true); 
  }
  
  private void executeGlobalLocal() throws Exception {
	  
	  	// solving global problem
	    /*if (this.getAssembler().getSizeOfXu() != 0) {
	      System.out.println("\nSolving Global, 1st step");
	      this.glStep = "global";
	      
	      if(this.staggeredIterator == 0) {
	    	  // begin - init global elements in GFemElement
	    	  for (int i = 0; i < this.getAssembler().getModel().getNumberOfElements(); i++) {
	    		  ArrayList<Element> localElements = new ArrayList<Element>();
	    		  localElements.add(this.getAssembler().getModel().getElementsList().get(i));
	    		  ((GFemElement) this.getAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
	    	  }
	    	  // end - creating ArrayList with labels
	      }
	      this.getSel().setBVector(new IVector(this.getAssembler().getSizeOfXu()));
	      this.getAssembler().addLoading(this.getLoadCombination());
	      if ((this.getAssembler() instanceof GFemAssembler) && (this.getRestraintCombination() != null)) {
	        ((GFemAssembler) this.getAssembler()).addRestraints(this.getRestraintCombination());
	      }
	      
	      IVector v = this.getAssembler().getNp();
	      this.getSel().addToBVector(v);
	      this.getSel().addToBVector(this.getAssembler().getEp());
	      this.getSel().addToBVector(this.getCupXp());
	      IMatrix cuu = this.getAssembler().getCuu();
	      this.getSel().setAMatrix(cuu);

	      // Choice of the solver:
	      long startTime = System.currentTimeMillis();
	      if (this.getGlobalSolverType() == 1) { // Cholesky method
	    	  this.getSel().choleskySolver(cuu, this.getSel().getBVector());

	      } else if (this.getGlobalSolverType() == 2) { // Crout method
	    	  this.getSel().croutSolver(cuu, this.getSel().getBVector());

	      } else if (this.getGlobalSolverType() == 3) { // Pre-Conditioned Conjugate
	                                               // Gradients method
	    	  this.getSel().preconditionedConjugateGradientsSolver(cuu, this.getSel().getBVector());

	      } else if (this.getGlobalSolverType() == 4) { // Babuska Method with PCCG
	    	  this.getSel().babuskaSolverWithPccgDiag(cuu, this.getSel().getBVector());

	      } else if (this.getGlobalSolverType() == 200) { // SuiteSparse
	        double[] w = new double[this.getSel().getBVector().getSize()];
	        w = ((SparseMatrix) cuu).sparseSolver(this.getSel().getBVector().getVector(), w);
	        this.getSel().setXVector(new IVector(w));

	      } else if (this.getGlobalSolverType() == 201) { // SuiteSparse
	        double[] w = new double[this.getSel().getBVector().getSize()];
	        w = ((SparseMatrix) cuu).babuskaSparseSolver(this.getSel().getBVector().getVector(), w);
	        this.getSel().setXVector(new IVector(w));
	      } else {
	    	  this.getSel().croutSolver();
	      }
	      long endTime = System.currentTimeMillis();
	      System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");

	      this.getAssembler().setXu(this.getSel().getXVector());

	      this.getSel().setAMatrix(this.getAssembler().getCpu());
	      this.getSel().setXVector(this.getAssembler().getXu());
	      this.getSel().solverB();
	      this.getSel().subFromBVector(this.getAssembler().getEu());
	      this.getSel().addToBVector(this.getCppXp());
	      // Subtracting possibles dual variables previously set.
	      this.getSel().subFromBVector(this.getAssembler().getNu());

	      this.getAssembler().setNu(this.getSel().getBVector());
	      this.getAssembler().setXp();
	      this.getAssembler().update();

	      IVector desl = this.getAssembler().getX();

	      IVector forc = this.getAssembler().getE();

	      forc.add(this.getAssembler().getN());
	      double strainEnergy = (desl.dot(forc)) / 2;
	      int ngl = forc.getSize();
	      System.out.println("\nStrain Energy 1st step = " + strainEnergy);
	      System.out.println("Degrees of freedom = " + ngl);

	    } else {
	      Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList().iterator();
	      while (it.hasNext()) {
	    	this.getAssembler().initLoading();
	        System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());
	        this.getSel().setBVector(new IVector(this.getAssembler().getSizeOfXp()));
	        this.getSel().setAMatrix(this.getAssembler().getCpu());
	        this.getSel().setXVector(this.getAssembler().getXu());
	        this.getSel().solverB();
	        this.getSel().subFromBVector(this.getAssembler().getEu());
	        this.getSel().addToBVector(this.getCppXp());
	        // Subtracting possibles dual variables previously set.
	        this.getSel().subFromBVector(this.getAssembler().getNu());
	        this.getAssembler().setNu(this.getSel().getBVector());

	        this.getAssembler().setXp();
	        this.getAssembler().update();
	      }
	    }
	    // end solve global problem*/
	  	
	  	if(this.iterator == 0) {
      	  // begin - init global elements in GFemElement
      	  for (int i = 0; i < this.getAssembler().getModel().getNumberOfElements(); i++) {
      		  ArrayList<Element> localElements = new ArrayList<Element>();
      		  localElements.add(this.getAssembler().getModel().getElementsList().get(i));
      		  ((GFemElement) this.getAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
      	  }
  	  	}

	    for (int glIter = 0; glIter < this.getGlobalLocalIterations(); glIter++) {
	      this.setIterNumber(glIter + 1);  
	      //this.glStep = "local";
	      System.out.println("\n---------------------------------------------");
	      System.out.println("----  Global-Local iteration number " + String.format("%02d", this.getIterNumber()) + "   ----");
	      System.out.println("---------------------------------------------");
	      
	      this.setIterNumber(glIter + this.iterator + 1);	      
	      if (this.getIterNumber() > 1) { ////|| this.staggeredIterator > 0
	    	  this.eraseGFemGlobalDofs();
	      }

	      for (int j = 0; j < this.getLocalAssemblerList().size(); j++) {
	        int locNum = j + 1;
	        System.out.println("\nSolving Local, 2nd step\nLocal problem number " + locNum);
	        
	        this.setLocalAssembler(this.getLocalAssemblerList().get(j));
	              
	        // LOCAL PROBLEM
	        if (this.getLocalAssembler().getSizeOfXu() != 0) {
	          // begin - init local elements in GFemElement
	          for (int i = 0; i < this.getLocalAssembler().getModel().getNumberOfElements(); i++) {
	            ArrayList<Element> localElements = new ArrayList<Element>();
	            localElements.add(this.getLocalAssembler().getModel().getElementsList().get(i));
	            ((GFemElement) this.getLocalAssembler().getModel().getElementsList().get(i)).setElementValues("LOCAL_ELEMENTS", localElements);
	          }
	          // end - creating ArrayList with labels

	          this.getLocalAssembler().addLoading(this.getLoadCombinationList().get(j));
	          if ((this.getLocalAssembler() instanceof GFemAssembler) && (this.getRestraintCombinationList().get(j) != null)) {
	            ((GFemAssembler) this.getLocalAssembler()).addRestraints(this.getRestraintCombinationList().get(j));
	          }

	          // setting information from global elements to local elements
	          ArrayList<Element> localElements = this.getLocalAssembler().getModel().getElementsList();
	          for (int i = 0; i < localElements.size(); i++) {
	            String s = ((String) localElements.get(i).getElementValues("GLOBAL_ELEMENT_LABEL"));
	            // String s = ((String)
	            // localElements.get(i).getElementValues("GLOBAL_ELEMENT"));
	            // getting element with label e
	            Element e = this.getAssembler().getModel().getElement(s);
	            // putting information inside the local element
	            localElements.get(i).setElementValues("GLOBAL_ELEMENT", e);
	            localElements.get(i).setElementValues("GLOBAL_ELEMENT_LABEL", e.getLabel());
	          }
	          // }

	          //
	          if (this.getIterNumber()> 1) { ///  || this.staggeredIterator > 0
	            for (int i = 0; i < this.getLocalAssembler().getModel().getElementsList().size(); i++) {
	              GFemElement fatherElem = (GFemElement) this.getLocalAssembler().getModel().getElementsList().get(i).getElementValues("GLOBAL_ELEMENT");
	              fatherElem.setElementValues(fatherElem.STEP_GL, 2);
	            }
	          }
	          //

	          this.getSel().setBVector(new IVector(this.getLocalAssembler().getSizeOfXu()));
	          IVector v = this.getLocalAssembler().getNp();
	          this.getSel().addToBVector(v);
	          this.getSel().addToBVector(this.getLocalAssembler().getEp());
	          this.getSel().addToBVector(this.getLocalCupXp());
	          IMatrix cuu = this.getLocalAssembler().getCuu();
	          this.getSel().setAMatrix(cuu);

	          // Choice of the solver:
	          if (this.getLocalSolverType() == 1) { // Cholesky method
	        	  this.getSel().choleskySolver(cuu, this.getSel().getBVector());

	          } else if (this.getLocalSolverType() == 2) { // Crout method
	        	  this.getSel().croutSolver(cuu, this.getSel().getBVector());

	          } else if (this.getLocalSolverType() == 3) { // Pre-Conditioned Conjugate
	                                                  // Gradients method
	        	  this.getSel().preconditionedConjugateGradientsSolver(cuu, this.getSel().getBVector());

	          } else if (this.getLocalSolverType() == 4) { // Babuska Method with PCCG
	        	  this.getSel().babuskaSolverWithPccgDiag(cuu, this.getSel().getBVector());

	          } else if (this.getLocalSolverType() == 200) { // SuiteSparse
	            double[] w = new double[this.getSel().getBVector().getSize()];
	            w = ((SparseMatrix) cuu).sparseSolver(this.getSel().getBVector().getVector(), w);
	            this.getSel().setXVector(new IVector(w));

	          } else if (this.getLocalSolverType() == 201) { // SuiteSparse
	            double[] w = new double[this.getSel().getBVector().getSize()];
	            w = ((SparseMatrix) cuu).babuskaSparseSolver(this.getSel().getBVector().getVector(), w);
	            this.getSel().setXVector(new IVector(w));
	          } else {
	        	  this.getSel().croutSolver();
	          }

	          this.getLocalAssembler().setXu(this.getSel().getXVector());

	          this.getSel().setAMatrix(this.getLocalAssembler().getCpu());
	          this.getSel().setXVector(this.getLocalAssembler().getXu());
	          this.getSel().solverB();
	          this.getSel().subFromBVector(this.getLocalAssembler().getEu());
	          this.getSel().addToBVector(this.getLocalCppXp());
	          // Subtracting possibles dual variables previously set.
	          this.getSel().subFromBVector(this.getLocalAssembler().getNu());

	          this.getLocalAssembler().setNu(this.getSel().getBVector());
	          this.getLocalAssembler().setXp();
	          this.getLocalAssembler().update();

	          IVector desl = this.getLocalAssembler().getXu();
	          // Internal forces
	          IVector forc = this.getLocalAssembler().getFp();
	          int ngl = forc.getSize();
	          double strainEnergy = (desl.dot(forc)) / 2;
	          System.out.println("\nStrain Energy, 2nd step = " + strainEnergy);
	          System.out.println("Number of degrees of freedom =  " + ngl);

	        } else {
	          Iterator<LoadCombination> it = this.getLocalAssembler().getModel().getLoadCombinationsList().iterator();
	          while (it.hasNext()) {
	        	  this.getLocalAssembler().initLoading();
	            System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());
	            this.getSel().setBVector(new IVector(this.getLocalAssembler().getSizeOfXp()));
	            this.getSel().setAMatrix(this.getLocalAssembler().getCpu());
	            this.getSel().setXVector(this.getLocalAssembler().getXu());
	            this.getSel().solverB();
	            this.getSel().subFromBVector(this.getLocalAssembler().getEu());
	            this.getSel().addToBVector(this.getCppXp());
	            // Subtracting possibles dual variables previously set.
	            this.getSel().subFromBVector(this.getLocalAssembler().getNu());
	            this.getLocalAssembler().setNu(this.getSel().getBVector());

	            this.getLocalAssembler().setXp();
	            this.getLocalAssembler().update();
	          }
	        }
	        // end solve local problem
	      }

	      // begin enterlude

	      ArrayList<ArrayList<String>> fatherInfo = new ArrayList<ArrayList<String>>();
	      fatherInfo = this.getFatherInfo();
	      this.setLocalInGlobal(fatherInfo);
	      this.createGlDofs();

	      this.getAssembler().numberEquations();
	      // rps
	      if (this.getAssembler() instanceof GFemAssemblerSparse) { // createGLDofs()
	                                                            // changes the
	                                                            // sparse pattern.
	                                                            // Thus, rebuild it.
	        ((GFemAssemblerSparse) this.getAssembler()).setSparseDs();
	      }
	      // rps
	      // end - setting elements from fatherInfo labels and informing the node
	      // about the GlobalLocal enrichment

	      // ends enterlude

	      // BACK to global solution
	      if (this.getAssembler().getSizeOfXu() != 0) {
	        System.out.println("\n\nSolving Global-Local, 3rd step");
	        //this.glStep = "globalEnr";
	        
	        this.getSel().setBVector(new IVector(this.getAssembler().getSizeOfXu()));
	        this.getAssembler().addLoading(this.getLoadCombination());
	        if ((this.getAssembler() instanceof GFemAssembler) && (this.getRestraintCombination() != null)) {
	          ((GFemAssembler) this.getAssembler()).addRestraints(this.getRestraintCombination());
	        }
	        IVector v = this.getAssembler().getNp();
	        this.getSel().addToBVector(v);
	        this.getSel().addToBVector(this.getAssembler().getEp());
	        this.getSel().addToBVector(this.getCupXp());
	        IMatrix cuu = this.getAssembler().getCuu();
	        this.getSel().setAMatrix(cuu);

	        // Choice of the solver:
	        long startTime = System.currentTimeMillis();
	        if (this.getGlobalLocalSolverType() == 1) { // Cholesky method
	        	this.getSel().choleskySolver(cuu, this.getSel().getBVector());

	        } else if (this.getGlobalLocalSolverType() == 2) { // Crout method
	        	this.getSel().croutSolver(cuu, this.getSel().getBVector());

	        } else if (this.getGlobalLocalSolverType() == 3) { // PCCG method
	        	this.getSel().preconditionedConjugateGradientsSolver(cuu, this.getSel().getBVector());

	        } else if (this.getGlobalLocalSolverType() == 4) { // Babuska Method
	                                                           // with PCCG
	        	this.getSel().babuskaSolverWithPccgDiag(cuu, this.getSel().getBVector());

	        } else if (this.getGlobalLocalSolverType() == 200) { // SuiteSparse
	          double[] w = new double[this.getSel().getBVector().getSize()];
	          w = ((SparseMatrix) cuu).sparseSolver(this.getSel().getBVector().getVector(), w);
	          this.getSel().setXVector(new IVector(w));

	        } else if (this.getGlobalLocalSolverType() == 201) { // SuiteSparse
	          double[] w = new double[this.getSel().getBVector().getSize()];
	          w = ((SparseMatrix) cuu).babuskaSparseSolver(this.getSel().getBVector().getVector(), w);
	          this.getSel().setXVector(new IVector(w));
	        } else {
	        	this.getSel().croutSolver();
	        }
	        long endTime = System.currentTimeMillis();
	        System.out.println("\nSolver took:  " + (endTime - startTime) + "ms");
	        // System.out.println("Norm 2 Condition Number is = " + cuu.cond());

	        this.getAssembler().setXu(this.getSel().getXVector());

	        this.getSel().setAMatrix(this.getAssembler().getCpu());
	        this.getSel().setXVector(this.getAssembler().getXu());
	        this.getSel().solverB();
	        this.getSel().subFromBVector(this.getAssembler().getEu());
	        this.getSel().addToBVector(this.getCppXp());
	        // Subtracting possibles dual variables previously set.
	        this.getSel().subFromBVector(this.getAssembler().getNu());

	        this.getAssembler().setNu(this.getSel().getBVector());
	        this.getAssembler().setXp();
	        this.getAssembler().update();

	        IVector desl = this.getAssembler().getX();

	        IVector forc = this.getAssembler().getE();

	        forc.add(this.getAssembler().getN());
	        double strainEnergy = (desl.dot(forc)) / 2;
	        int ngl = forc.getSize();
	        System.out.println("\nStrain Energy 3rd step = " + strainEnergy);
	        System.out.println("Degrees of freedom = " + ngl);

	      } else {
	        Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList().iterator();
	        while (it.hasNext()) {
	        	this.getAssembler().initLoading();
	          System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());
	          this.getSel().setBVector(new IVector(this.getAssembler().getSizeOfXp()));
	          this.getSel().setAMatrix(this.getAssembler().getCpu());
	          this.getSel().setXVector(this.getAssembler().getXu());
	          this.getSel().solverB();
	          this.getSel().subFromBVector(this.getAssembler().getEu());
	          this.getSel().addToBVector(this.getCppXp());
	          // Subtracting possibles dual variables previously set.
	          this.getSel().subFromBVector(this.getAssembler().getNu());
	          this.getAssembler().setNu(this.getSel().getBVector());

	          this.getAssembler().setXp();
	          this.getAssembler().update();
	        }
	      }
	    }
  }
  
  /**
   * Return the hashmap with the interface node reactions of the meso model 
   * @return hashmap with the interface node reactions of the meso model
   */
  private HashMap<String,double[]> getLocalReactions(){
    
    String idNode;
    double [] aux = null;  
    HashMap<String,double[]> localReactions = new HashMap<String,double[]>();
    
    Iterator<Node> itNodes = this.getAssembler().getModel().getNodesList().iterator();
    
    
    while(itNodes.hasNext()) {
      Node nodeAux = itNodes.next();
      
      Iterator<String> itLocIntNodes = this.localInterfaceNodes.iterator();
      while(itLocIntNodes.hasNext()) {
        idNode = itLocIntNodes.next();
        
        if(nodeAux.getLabel().equals(idNode)) {
          
          aux = new double[nodeAux.getNumberOfDegreesOfFreedom()];
          for(int i=0; i<nodeAux.getNumberOfDegreesOfFreedom(); i++) {         
        	  if(i==0) { ////adaptação p funcionar nesse brunch
        		  aux[i] = nodeAux.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i);  
        	  }else {
        		  aux[i] = nodeAux.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i+1); 
        	  }          
          }
          
          localReactions.put(idNode, aux);
          break;
        }      
      }     
    }
    
    if(this.rNormRef == 0.0) {
    double [] vec = this.hashMapToArray(localReactions);
    IVector iVec = new IVector(vec);
    this.rNormRef = iVec.norm();
  	}
    
    return localReactions;    
  }
  
  /**
   * Calculate the residual reaction
   * @param fG hashmap with the interface node reactions of the global model
   * @param fL hashmap with the interface node reactions of the meso model
   * @return hashmap with the residual reactions
   */
  private HashMap<String,double[]> calculateResidualReaction(HashMap<String,double[]> fG, HashMap<String,double[]> fL){
    
    HashMap<String,double[]> r = new HashMap<String,double[]>();
    String idGNode, idLNode;
    double diff;
    double [] aux;
    double [] fGi;
    double [] fLi;
    
    for(int i=0; i<this.globalInterfaceNodes.size();i++) {
      idGNode = this.globalInterfaceNodes.get(i);
      idLNode = this.localInterfaceNodes.get(i);
      
      fGi = fG.get(idGNode);
      fLi = fL.get(idLNode);
      
      aux = new double[fGi.length];
      for(int j=0; j<fGi.length;j++) {
        
        //fGi[j] = (-1)*fGi[j];
        diff = (-1*(((-1)*fGi[j]) + fLi[j]));
        aux[j] = diff;   
      }
      
      r.put(idGNode, aux);
    }  
    
    /*if(this.rNormRef == 0.0) {
      double [] vec = this.hashMapToArray(r);
      IVector iVec = new IVector(vec);
      this.rNormRef = iVec.norm();
    }*/
    
    return r;    
  }
  
  private boolean checkIGLConvergence(HashMap<String, double[]> r) {
    
    boolean itConverge;
    double rNorm;
    
    double [] vec = this.hashMapToArray(r);
    IVector iVec = new IVector(vec);
    
    String txt;
    txt = "\n\nIGL Iteration ";
    txt += formatter.format(this.iglIterator);
    txt += " completed. \nChecking convergence ...";
    IConsole.print(txt);
    IConsole.setShow(true);
    
    rNorm = iVec.norm();
    if(rNorm >= this.rNormRef*this.iglTolerance) {
      txt = " Not ok. \n";
      itConverge = false;
    }else {
      txt = " Ok. \n";
      itConverge = true;
    }
    
    txt += String.format("Absolute residual: %2.3E \n", (rNorm/this.rNormRef));
    IConsole.print(txt);
    IConsole.setShow(true);
    
    return itConverge;
  }
  
  private boolean checkConvergence(HashMap<String, double[]> r) {
    
    boolean itConverge;
    double rNorm;
    
    double [] vec = this.hashMapToArray(r);
    IVector iVec = new IVector(vec);
    
    String txt = "";
    if(isMonolithic) {
    	txt = "\nIteration ";
    }else {
	    txt = "\nStaggered Iteration ";	    	
    }
    txt += formatter.format(this.iterator);
    txt += " completed. \nChecking convergence ...";
    IConsole.print(txt);
    IConsole.setShow(true);
    
    rNorm = iVec.norm();
    if(rNorm >= this.rNormRef*this.iglTolerance) {
      txt = " Not ok. \n";
      itConverge = false;
    }else {
      txt = " Ok. \n";
      itConverge = true;
    }
    
    txt += String.format("Absolute residual: %2.3E \n", (rNorm/this.rNormRef));
    IConsole.print(txt);
    IConsole.setShow(true);
    
    return itConverge;
  }
  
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

  private void finalResults(HashMap<String, double[]> u) {
    
    this.printFinalMsg();
    
    ///// Copy original global model from input folder to temp folder
    String gMPathInput = this.getFolderPath() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
    String gMPathTemp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";     
    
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
    
    String tempFolder = this.getFolderPath() + File.separator + this.tempFolderPath;
    String stepName = this.abaqusInfo.get("stepName");
    String modelName = this.abaqusInfo.get("modelName");
    String instanceName = this.abaqusInfo.get("instanceName");
    String dispFile = this.getFolderPath() + File.separator + "displacementsAbaqus.txt";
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
   * Writes a file .txt with the displacements 
   * @param u
   */
  private void printDisplacements(HashMap<String, double[]> u) {
    
    String fileName = this.getFolderPath() + File.separator + "displacementsAbaqus";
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
    
    String txt;
    txt = "\n                                          IGL Iteration ";
    txt += formatter.format(this.iglIterator);
    IConsole.println(txt);
    IConsole.setShow(true);
  }
  
  private void printFinalMsg() {
    
    String txt;
    txt = "\n\n===============    Final Solution  ";
    txt += " ===============";
    txt += "\nType of strategy: "+ this.type;
    txt += "\nRelaxation type: "+ this.relaxType;
    txt += "\nRelative residue criteria: ";
    txt += String.format("%2.3E", this.iglTolerance).replaceAll(",", ".");
    txt += "\n\nRunning final solution of the global model ...\n";
    IConsole.print(txt);
    IConsole.setShow(true);
    
  }
  
  /*
   * Read abaqusInfo.txt and set abaqus info
   */
  private void setAbaqusInfo() {
    
    String fileName = this.getFolderPath() + File.separator + "abaqusInfo.txt";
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
   * Create folders to save files.
   */
  private void makeFolders() {
    
    Date now = new Date();
    String d = new SimpleDateFormat("yyyy-MM-dd").format(now);
    String h = new SimpleDateFormat("HH").format(now);
    String m = new SimpleDateFormat("mm").format(now);
    String s = new SimpleDateFormat("ss").format(now);
    String rCoefficient = String.format("%1.3f", this.relaxCoefficient).replaceAll(",", ".");
    String tol = String.format("%2.0E", this.iglTolerance).replaceAll(",", ".");
    
    this.outputFolderPath = d + " " + h + "h" + m + "m" + s + "s" + " - " + tol + " - " + this.relaxType + " - " + rCoefficient +"\\";
    
    this.inputFolderPath = outputFolderPath + "Input files";
    this.tempFolderPath = outputFolderPath + "temp";
  
    File newdir = new File(this.getFolderPath());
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

  /**
   * Copy models files from source folder to input files folder and temp files folder
   */
  private void prepareFiles() {
    
    String gMPathInput = this.getFolderPath() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
    String fromGMFile = this.getGlobalModelPath();
    
    this.copyFile(fromGMFile, gMPathInput);
    
    
    String mMPathInput = this.getFolderPath() + File.separator + this.inputFolderPath + "\\MesoModel.xml";
    String fromMMFile = this.getGlobalPath();
    
    this.copyFile(fromMMFile, mMPathInput);
    
    String lMPathInput = this.getFolderPath() + File.separator + inputFolderPath + "\\LocalModel.xml";
    String fromLMFile = this.getLocalModelPath();
    
    this.copyFile(fromLMFile, lMPathInput);
    
    String gMPathTemp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";
    
    this.copyFile(fromGMFile, gMPathTemp);
    
    String mMPathTemp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\LocalModel.xml";
    
    this.copyFile(fromMMFile, mMPathTemp);
    
    String lMPathTemp = this.getFolderPath() + File.separator + tempFolderPath + "\\LocalModel-1.xml";

    this.copyFile(fromLMFile, lMPathTemp);
    
    this.copyAbaqusScripts();
  }
  
  /**
   * Copy scripts from source folder to temp files folder
   */
  private void copyAbaqusScripts() {
  
    String fromAbDisp = this.getFolderPath() + File.separator + "Abaqus_getDisplacements.py";
    String toAbDisp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\Abaqus_getDisplacements.py";
    
    this.copyFile(fromAbDisp, toAbDisp);
    
    String fromAbElNodForc = this.getFolderPath() + File.separator + "Abaqus_getElementNodalForces.py";
    String toAbElNodForc = this.getFolderPath() + File.separator + this.tempFolderPath + "\\Abaqus_getElementNodalForces.py";
    
    this.copyFile(fromAbElNodForc, toAbElNodForc);
    
    String fromAbRun = this.getFolderPath() + File.separator + "Abaqus_run.py";
    String toAbRun = this.getFolderPath() + File.separator + this.tempFolderPath + "\\Abaqus_run.py";
    
    this.copyFile(fromAbRun, toAbRun);
    
    String fromAbSetFor = this.getFolderPath() + File.separator + "Abaqus_setForces.py";
    String toAbSetFor = this.getFolderPath() + File.separator + this.tempFolderPath + "\\Abaqus_setForces.py";
    
    this.copyFile(fromAbSetFor, toAbSetFor);
    
    String fromAbSetDisp = this.getFolderPath() + File.separator + "Abaqus_setDisplacements.py";
    String toAbSetDisp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\Abaqus_setDisplacements.py";
    
    this.copyFile(fromAbSetDisp, toAbSetDisp);
    
    String fromRun = this.getFolderPath() + File.separator + "run.py";
    String toRun = this.getFolderPath() + File.separator + this.tempFolderPath + "\\run.py";
    
    this.copyFile(fromRun, toRun);
    
    String fromSet = this.getFolderPath() + File.separator + "setResForces.py";
    String toSet = this.getFolderPath() + File.separator + this.tempFolderPath + "\\setResForces.py";
    
    this.copyFile(fromSet, toSet);
    
    String fromDisp = this.getFolderPath() + File.separator + "setDisp.py";
    String toDisp = this.getFolderPath() + File.separator + this.tempFolderPath + "\\setDisp.py";
    
    this.copyFile(fromDisp, toDisp);
    
  }
  private void saveFiles(boolean fnl) {
    
    String folder; 
    
    if(fnl) {    
      folder = this.getFolderPath() +File.separator + this.outputFolderPath + File.separator +"Final";
      File finalFolder = new File(folder);
      if (finalFolder.mkdir()) {
          // TODO
      } 
      
    }else {
      
      String txt = "Iteration ";
      txt += formatter.format(this.iterator);
      
      folder = this.getFolderPath() +File.separator + this.outputFolderPath + File.separator + txt;
      
      File iterFolder = new File(folder);
      if (iterFolder.mkdir()) {
          // TODO
      } 
    }
    
    String fromGModel = this.getFolderPath() +  File.separator + this.tempFolderPath + "\\GlobalModel.cae";
    String toGModel = folder + File.separator + "GlobalModel.cae";
    
    this.copyFile(fromGModel, toGModel);
    
    String fromGResults = this.getFolderPath() + File.separator + this.tempFolderPath + File.separator + this.abaqusInfo.get("jobName") + ".odb";
    String toGResults = folder + File.separator + "GlobalResults.odb";
    
    this.copyFile(fromGResults, toGResults);
    
    String fromMesoResult= this.getFolderPath() + File.separator + "RESULTS" + File.separator + this.getFileName() + File.separator + this.getFileName() + "-GlobalEnriched-LOAD_COMBINATION-"+ formatter.format((this.iterator+1)*this.getGlobalLocalIterations()) + ".xml";
    String toMesoResult = folder + File.separator + "MesoResults-LOAD_COMBINATION-001.xml";
    
    this.copyFile(fromMesoResult, toMesoResult);
    
    String fromLocalResult= this.getFolderPath() + File.separator + "RESULTS" + File.separator + this.getFileName() + File.separator + this.getFileName() + "-1-LOAD_COMBINATION-"+ formatter.format((this.iterator+1)*this.getGlobalLocalIterations()) + ".xml";
    String toLocalResult = folder + File.separator + "LocalResults-LOAD_COMBINATION-001.xml";
    
    this.copyFile(fromLocalResult, toLocalResult);
  }
  
  private void saveIGLFiles() {
    
    String folder; 
  
    String txt = "Iteration ";
    txt += formatter.format(this.iterator);
    txt +=" - ";
    txt += formatter.format(this.iglIterator);
    
    folder = this.getFolderPath() +File.separator + this.outputFolderPath + File.separator + txt;
    
    File iterFolder = new File(folder);
    if (iterFolder.mkdir()) {
        // TODO
    } 
    
    String fromGModel = this.getFolderPath() +  File.separator + this.tempFolderPath + "\\GlobalModel.cae";
    String toGModel = folder + File.separator + "GlobalModel.cae";
    
    this.copyFile(fromGModel, toGModel);
    
    String fromGResults = this.getFolderPath() + File.separator + this.tempFolderPath + File.separator + this.abaqusInfo.get("jobName") + ".odb";
    String toGResults = folder + File.separator + "GlobalResults.odb";
    
    this.copyFile(fromGResults, toGResults);
    
    String fromMesoResult= this.getFolderPath() + File.separator + "RESULTS" + File.separator + this.getFileName() + File.separator + this.getFileName()+"-LOAD_COMBINATION-001.xml";
    String toMesoResult = folder + File.separator + "MesoResults-LOAD_COMBINATION-001.xml";
    
    this.copyFile(fromMesoResult, toMesoResult);
    
  }
  
  /**
   * Copy file from original location to destination location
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
   * Returns the source path of the global model (abaqus model)
   * @return global model source path
   */
  private String getGlobalModelPath() {
    
    String gModelPath = this.getFolderPath() + File.separator + "global.cae";
    return gModelPath;
  }
  
  /**
   * Returns the source path of the local model 
   * @return local model source path
   */
  private String getLocalModelPath() {
    
    String lModelPath = this.getGlobalPath().replace(".xml", "-1.xml");
    return lModelPath;
  }
  
  /**
   * Returns the directory path of the input file
   * @return directory path of the input file if file exists or nothing if the file does not exist
   */
  private String getFolderPath() {
    
    String path = this.getGlobalPath();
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
    
    String path = this.getGlobalPath();
    int indice = path.lastIndexOf(File.separatorChar);
    if (indice > -1) {
       return path.substring(indice+1).replace(".xml", "");
    }
    return "";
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

  public ArrayList<String> getLocalInterfaceElements() {
	return localInterfaceElements;
  }

  public void setLocalInterfaceElements(ArrayList<String> localInterfaceElements) {
	this.localInterfaceElements = localInterfaceElements;
  }

  public ArrayList<String> getLocalInterfaceNodes() {
	return localInterfaceNodes;
  }

  public void setLocalInterfaceNodes(ArrayList<String> localInterfaceNodes) {
	this.localInterfaceNodes = localInterfaceNodes;
  }

  public String getType() {
	return type;
  }

  public void setType(String type) {
	this.type = type;
  }
  
  /*public String getGlStep() {
	return glStep;
  }

  public void setGlStep(String glStep) {
	this.glStep = glStep;
  }*/
  
}

