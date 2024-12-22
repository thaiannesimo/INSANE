package br.ufmg.dees.insane.solution;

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
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.python.core.PyException;
import org.python.core.PyObject;
import org.python.util.PythonInterpreter;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.IGLGlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.util.iglacceleration.IglAcceleration;
//import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.io.ConsoleManager;
import br.ufmg.dees.insane.util.io.InputOutputFiles;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

public class IGLGlobalLocal extends GlobalLocal{

private static final long serialVersionUID = 1L;
  

  GlobalLocalSimulationManager[] globalLocalSimulationManager;
  
  /*
   * Type of IGL-GFEMgl strategy: monolithic or staggered
   */
  private String type;  
  
  /*
   * Name of the type of relaxation tecnique
   */
  private String relaxType;
  
  /*
   * Relaxation coefficient
   */
  private double relaxCoefficient;
  
  /*
   * Tolerance of IGL iterations
   */
  private double iglTolerance;

  /*
   * The relaxation or acceleration techniques
   */
  private IglAcceleration iglAcc;
  
  /*
   * Keep abaqus informations
   */
  private HashMap<String,String> abaqusInfo;
  
  /*
   * Paths of the input, temp and output folders
   */
  private String outputFolderPath;
  private String inputFolderPath;
  private String tempFolderPath;
  
  NumberFormat formatter = new DecimalFormat("000"); 
  
  private boolean isMonolithic;
  private boolean isStaggered;
  
  private HashMap<String,double[]> u;
  private HashMap<String,double[]> fG;
  private HashMap<String,double[]> fM;
  private HashMap<String,double[]> du;
  private HashMap<String,double[]> dfG;
  private HashMap<String,double[]> r;
  private HashMap<String,double[]> rTotal = new HashMap<String,double[]>();
  private ArrayList<String> interfaceNodesListTotal;
  private ArrayList<String> interfaceGlobalElementsListTotal;
  
  private boolean firstCycle;
  private int iterator = 0;
  private int iglIterator = 0;
  private boolean nextStep = false;
  private double rNormRef = 0.0;
    
  public IGLGlobalLocal() {
    
  }
  
  /**
   * Create and prepare the folders
   */
  public void init() {
    
    this.makeFolders();
    this.prepareFiles();
    this.setAbaqusInfo();
  }
  
  @Override
  public void execute() {
    
    this.init();
    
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
  private void executeMonolithicIGLGlobalLocal() {
  
    long startTime = System.currentTimeMillis();
    
  //Determina o marco de tempo inicial (startTime) como o tempo de processamento das mesoescalas
  //apenas para a primeira iteração
      
     long paralelTime = startTime;
       
    this.builtInterfaceNodesListTotal();   
    this.builtInterfaceGlobalElementsListTotal();    
    this.solveGlobalModel();
    u = this.getGlobalDisplacements();
    fG = this.getGlobalReactions();
    
 // PARALELISMO - Determina o número de núcleos do processador
    
    int availableProcessors = Runtime.getRuntime().availableProcessors();
    System.out.println("Numero de processadores disponiveis: " + availableProcessors);
    
//Laço das iterações (método completo)
    
    for(int stepNumber=0; stepNumber<this.maxNumberSteps(); stepNumber++){  
      
      ArrayList<Boolean> checkTotalConvergence = new ArrayList<Boolean>();
            
      this.printCrackPropStepMsg(stepNumber);
      this.firstCycle = true; 
            
      this.setIglAcceleration(u, interfaceNodesListTotal); //// inicializa igl acceleration
      
      while (true) {      
        this.printIterationMsg();
        
        if(this.iterator > 0 && !nextStep) {
          
          //System.out.println("Before calling executeMonolithicIGLGlobalLocal::sendToGlobal() : size =" + rTotal.size());
          //System.out.println(rTotal.toString());
            
            this.sendToGlobal(rTotal);
            this.solveGlobalModel();
            du = this.getGlobalDisplacements();
            u = this.updateVar(u, du);
            u = this.getIglAcceleration().relaxation(u, du, rTotal, this.globalLocalSimulationManager.length);
            dfG = this.getGlobalReactions();
            fG = this.updateVar(fG, dfG); 
        }
        
        nextStep = false;            
     
     // PARALELISMO - Cria um pool de threads com base no número de processadores
        ExecutorService executorService = Executors.newFixedThreadPool(availableProcessors);
        
     // PARALELISMO - Lista de tarefas (uma para cada GlobalLocalSimulationManager)
        List<Runnable> tasks = new ArrayList<>();
        
     //Contar o tempo antes das tarefas paralelizadas
        
        long sequentialTime = System.currentTimeMillis();  
        String txt = "Sequencial time (ms) = " + (sequentialTime - paralelTime);
        
        String title = "Meso" + formatter.format(1);
        
        ConsoleManager console = ConsoleManager.getConsole(title);
        console.println(txt);      
        
     // ***********************
        
        for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {
          
          final int index = j; //PARALELISMO
          int currentStep=stepNumber; //PARALELISMO
          
          tasks.add(() -> {
                      
          GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[index];
                    
          gLSM.setStepNumber(currentStep);
          
          if(currentStep < gLSM.getCrackPropagationSteps()) {
            
            //this.printNameMeso(index);
            
            if(!((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getConverge()){
              
              this.setDisplacementsToMesoModel(gLSM.getGlobalLocalDataManager().getGlobalModel(),((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(),((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes(),u);
              ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).solveMesoModel(iterator, index);
              ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).solveGlobalLocalMesoModel(iterator, firstCycle, index); 
              fM = this.getMesoReactions(gLSM.getGlobalLocalDataManager().getGlobalModel(), ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes()); 
                      
              rNormRef = this.updaterNormRef(rNormRef, fM);
              r = this.calculateResidualReaction(fG, fM, ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes());
              ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setR(r); //r vai ter que ser um atributo do Simulation Manager
                            
              synchronized (rTotal) { //PARALELISMO
                this.updateRTotal(r);
            }                         

              if(this.checkConvergence(r, rNormRef, index)) {
               ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setConverge(true);
                
               synchronized (checkTotalConvergence) { //PARALELISMO
                 checkTotalConvergence.add(true);
             }
                
                //como a mesoescala que convergiu não é mais processadad, ela deve parar de interagir com o global até o próximo ciclo
                // este trecho zera os componentes do vetor de resíduo inerente a mesoescala que já convergiu 
                
                //this.restartLocalResidualReaction(((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), r);
                //this.updateRTotal(r);
                
                // Prepares the solution for the next propagation step:
                ((LocalSetuperGfem) gLSM.getLocalSetuper()).afterLastCycle();

                this.rNormRef = 0.0;              

              }                                       
            }                       
          }else {
            
            synchronized (checkTotalConvergence) { //PARALELISMO
              checkTotalConvergence.add(true);
          }
            //this.restartLocalResidualReaction(((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), r);
            //this.updateRTotal(r);            
          }
          
          //this.saveFiles(this.iterator, gLSM);
        });
        }
        
     // PARALELISMO - Executa todas as tarefas em paralelo
        tasks.forEach(executorService::submit);
        
     // PARALELISMO - Encerra o pool de threads (não aceita mais tarefas e libera os processadores).
        executorService.shutdown();
        
        while (!executorService.isTerminated()) {  // Aguarda a conclusão de todas as tarefas
          try {
              Thread.sleep(200); // Espera 200ms antes de verificar novamente
          } catch (InterruptedException e) {
              Thread.currentThread().interrupt(); // Trata interrupções
          }
      }
        
//Contar o tempo após as tarefas paralelizadas
        
        paralelTime = System.currentTimeMillis();  
        txt = "Paralel time (ms) = " + (paralelTime - sequentialTime);
                
        console.println(txt);
        
//**********************
        
        this.firstCycle = false;
        this.iterator++;
                
        if(checkTotalConvergence.size() == this.globalLocalSimulationManager.length){          
          nextStep = true;
          this.restartCheckConvergence();
          break;
        }
      }
          
    }
    
    
    this.finalResults(u); 
    this.saveGlobalFiles(); 
    
    long endTime = System.currentTimeMillis();
    String txtAux = "Final processing time of the global model (ms) = " + (endTime - paralelTime);
    String txt = "\n\nTotal time (ms) = " + (endTime - startTime);
    
    String title = "Meso" + formatter.format(1);
    
    ConsoleManager console = ConsoleManager.getConsole(title);
    console.println(txtAux); 
    console.println(txt);    
  }
  
  
/**
* Execute the staggered IGL-GFEMgl strategy 
*/
  
private void executeStaggeredIGLGlobalLocal() {

 long startTime = System.currentTimeMillis();
 
 //Determina o marco de tempo inicial (startTime) como o tempo de processamento das mesoescalas
 //apenas para a primeira iteração
     
 long paralelTime = startTime;
 
 this.builtInterfaceNodesListTotal();   //realmente adicionados, correto?
 this.builtInterfaceGlobalElementsListTotal(); //realmente adicionados, correto?
 this.solveGlobalModel();
 u = this.getGlobalDisplacements();
 fG = this.getGlobalReactions();
 
//PARALELISMO - Determina o número de núcleos do processador
 
 int availableProcessors = Runtime.getRuntime().availableProcessors();
 System.out.println("Numero de processadores disponiveis: " + availableProcessors);
 
 for(int stepNumber=0; stepNumber < this.maxNumberSteps(); stepNumber++) {     
   
   ArrayList<Boolean> checkTotalConvergence = new ArrayList<Boolean>(); //adicionei essa linha
   
   this.printCrackPropStepMsg(stepNumber);   
   this.firstCycle = true;
   
   while (true) {     
     this.printIterationMsg();
     this.setIglAcceleration(u, interfaceNodesListTotal); //// inicializa igl acceleration
     
     ArrayList<Boolean> checkIglConvergence = new ArrayList<Boolean>(); //adicionei essa linha
     
     while (true) {
       this.printIGLIterationMsg();   //// não tem no monolitico, temos que passar o stepnumber?
       
       if(this.iglIterator > 0 && !nextStep) {
         
         this.sendToGlobal(rTotal);
         this.solveGlobalModel();
         du = this.getGlobalDisplacements();
         u = this.updateVar(u, du);
         u = this.getIglAcceleration().relaxation(u, du, rTotal, this.globalLocalSimulationManager.length);
         dfG = this.getGlobalReactions();
         fG = this.updateVar(fG, dfG); 

       }
       
       nextStep = false;
       
    // PARALELISMO - Cria um pool de threads com base no número de processadores
       ExecutorService executorService = Executors.newFixedThreadPool(availableProcessors);
       
    // PARALELISMO - Lista de tarefas (uma para cada GlobalLocalSimulationManager)
       List<Runnable> tasks = new ArrayList<>();
       
       //Contar o tempo antes das tarefas paralelizadas
       
       long sequentialTime = System.currentTimeMillis();  
       String txt = "Sequencial time (ms) = " + (sequentialTime - paralelTime);
       
       String title = "Meso" + formatter.format(1);
       
       ConsoleManager console = ConsoleManager.getConsole(title);
       console.println(txt);      
       
    // ***********************
       
       for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {         
         
         final int index = j; //PARALELISMO
         int currentStep=stepNumber; //PARALELISMO
         
         tasks.add(() -> {
         
         GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[index];
                   
         gLSM.setStepNumber(currentStep);
         
         if(currentStep < gLSM.getCrackPropagationSteps()) {
           
           //this.printNameMeso(index);
           
           if(!((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getConverge()){
             
             this.setDisplacementsToMesoModel(gLSM.getGlobalLocalDataManager().getGlobalModel(),((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(),((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes(),u);
             ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).solveMesoModel(iterator, index); //usa o iterator pq não quer fazer a meso enriquecida aqui
             //((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).solveGlobalLocalMesoModel(iterator, firstCycle); 
             fM = this.getMesoReactions(gLSM.getGlobalLocalDataManager().getGlobalModel(), ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes()); 
                     
             rNormRef = this.updaterNormRef(rNormRef, fM);
             r = this.calculateResidualReaction(fG, fM, ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes());
             ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setR(r); //r vai ter que ser um atributo do Simulation Manager
             
             synchronized (rTotal) { //PARALELISMO
               this.updateRTotal(r);
           }                 

             if(this.checkConvergence(r, rNormRef, index)) {
              ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setConverge(true);
                              
               synchronized (checkIglConvergence) { //PARALELISMO
                 checkIglConvergence.add(true);
             }
               
               //como a mesoescala que convergiu não é mais processadad, ela deve parar de interagir com o global até o próximo ciclo
               // este trecho zera os componentes do vetor de resíduo inerente a mesoescala que já convergiu 
               
               //this.restartLocalResidualReaction(((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), r);
               //this.updateRTotal(r);
               
               // Prepares the solution for the next propagation step:
               //((LocalSetuperGfem) gLSM.getLocalSetuper()).afterLastCycle(); - pois não tem o local agora

               //this.rNormRef = 0.0;              

             }                                       
           }                       
         }else {
           
           synchronized (checkIglConvergence) { //PARALELISMO
             checkIglConvergence.add(true);
         }
           //this.restartLocalResidualReaction(((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), r);
           //this.updateRTotal(r);            
         }
         
         //this.saveIGLFiles(this.iterator, this.iglIterator, gLSM);
         });
       }
       
    // PARALELISMO - Executa todas as tarefas em paralelo
       tasks.forEach(executorService::submit);
       
    // PARALELISMO - Encerra o pool de threads (não aceita mais tarefas e libera os processadores).
       executorService.shutdown();
       
       while (!executorService.isTerminated()) {  // Aguarda a conclusão de todas as tarefas
         try {
             Thread.sleep(200); // Espera 200ms antes de verificar novamente
         } catch (InterruptedException e) {
             Thread.currentThread().interrupt(); // Trata interrupções
         }
     }
       
     //Contar o tempo após as tarefas paralelizadas
       
       paralelTime = System.currentTimeMillis();  
       txt = "Paralel time (ms) = " + (paralelTime - sequentialTime);
               
       console.println(txt);
       
//**********************
       
       this.iglIterator++;
               
       if(checkIglConvergence.size() == this.globalLocalSimulationManager.length){          
         //nextStep = true; // não sei se tem mesmo
         this.restartCheckConvergence();
         this.printGlobalLocalMsg();
         break;
       }    
                      
     } // fechamento do laço do segundo "while"
     
     //IConsole.print("\n");
     //IConsole.setShow(true);
     //IConsole.getConsole().setVisible(true);      
     
  // PARALELISMO - Cria um pool de threads com base no número de processadores
     ExecutorService executorService = Executors.newFixedThreadPool(availableProcessors);
     
  // PARALELISMO - Lista de tarefas (uma para cada GlobalLocalSimulationManager)
     List<Runnable> tasks = new ArrayList<>();
     
   //Contar o tempo antes das tarefas paralelizadas
     
     long sequentialTime2 = System.currentTimeMillis();  
     String txt = "Sequencial time (ms) = " + (sequentialTime2 - paralelTime);
     
     String title = "Meso" + formatter.format(1);
     
     ConsoleManager console = ConsoleManager.getConsole(title);
     console.println(txt);      
     
  // ***********************
     
     for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {
       
       final int index = j; //PARALELISMO
       int currentStep=stepNumber; //PARALELISMO
       
       tasks.add(() -> {
       
       GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[index];
                 
       gLSM.setStepNumber(currentStep);
       
       if(currentStep < gLSM.getCrackPropagationSteps()) {
         
         //this.printNameMeso(index);
         
         if(!((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getConverge()){
           
           //this.setDisplacementsToMesoModel(gLSM.getGlobalLocalDataManager().getGlobalModel(),((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(),((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes(),u);
           //((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).solveMesoModel(iterator);
           ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).solveGlobalLocalMesoModel(iterator, firstCycle, index); 
           fM = this.getMesoReactions(gLSM.getGlobalLocalDataManager().getGlobalModel(), ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes()); 
                   
           rNormRef = this.updaterNormRef(rNormRef, fM);
           r = this.calculateResidualReaction(fG, fM, ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getMesoInterfaceNodes());
           ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setR(r); //r vai ter que ser um atributo do Simulation Manager
           
           synchronized (rTotal) { //PARALELISMO
             this.updateRTotal(r);
         }            

           if(this.checkConvergence(r, rNormRef, index)) {
            ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setConverge(true);
             
            synchronized (checkTotalConvergence) { //PARALELISMO
              checkTotalConvergence.add(true);
          }
             
             //como a mesoescala que convergiu não é mais processadad, ela deve parar de interagir com o global até o próximo ciclo
             // este trecho zera os componentes do vetor de resíduo inerente a mesoescala que já convergiu 
             
             //this.restartLocalResidualReaction(((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), r);
             //this.updateRTotal(r);
             
             // Prepares the solution for the next propagation step:
             ((LocalSetuperGfem) gLSM.getLocalSetuper()).afterLastCycle();

             this.rNormRef = 0.0;              

           }                                       
         }                       
       }else {
         
         synchronized (checkTotalConvergence) { //PARALELISMO
           checkTotalConvergence.add(true);
       }
         //this.restartLocalResidualReaction(((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes(), r);
         //this.updateRTotal(r);            
       }
       
       //this.saveFiles(this.iterator, gLSM);
       });
     }
     
  // PARALELISMO - Executa todas as tarefas em paralelo
     tasks.forEach(executorService::submit);
     
  // PARALELISMO - Encerra o pool de threads (não aceita mais tarefas e libera os processadores).
     executorService.shutdown();
     
     while (!executorService.isTerminated()) {  // Aguarda a conclusão de todas as tarefas
       try {
           Thread.sleep(200); // Espera 200ms antes de verificar novamente
       } catch (InterruptedException e) {
           Thread.currentThread().interrupt(); // Trata interrupções
       }
   }
     
     //Contar o tempo após as tarefas paralelizadas
     
     paralelTime = System.currentTimeMillis();  
     txt = "Paralel time (ms) = " + (paralelTime - sequentialTime2);
             
     console.println(txt);
     
//**********************
     
     this.firstCycle = false;
     this.iterator++;
             
     if(checkTotalConvergence.size() == this.globalLocalSimulationManager.length){          
       nextStep = true;
       this.restartCheckConvergence();
       break;
     }    
   } 
 }
   
 this.finalResults(u); 
 this.saveGlobalFiles(); 
 
 long endTime = System.currentTimeMillis();
 String txtAux = "Final processing time of the global model (ms) = " + (endTime - paralelTime);
 String txt = "\n\nTotal time (ms) = " + (endTime - startTime);
 
 String title = "Meso" + formatter.format(1);
 
 ConsoleManager console = ConsoleManager.getConsole(title);
 console.println(txtAux); 
 console.println(txt);
 
} 
  
  
  /**
   * Max number steps
   */

  public int maxNumberSteps() {
    
    int maxNumberSteps = 0;
    
    for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {      
      
      GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[j];
      
     int numberSteps = gLSM.getCrackPropagationSteps();
      
      if(numberSteps >= maxNumberSteps) {
        
        maxNumberSteps = numberSteps;
        
      }     
      
    }
    return maxNumberSteps;     
    
  }   
  
  /**
   * Constrói um array list com todos os nós da interface entre o global e as mesoescalas
   */
    
  public void builtInterfaceNodesListTotal(){
    
    ArrayList<String> interfaceNodesListTotal = new ArrayList<String>();
      
    for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {      
      
      GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[j];
      
      for(int i=0; i < ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes().size(); i++) {
        
        String node = ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceNodes().get(i);
        
        interfaceNodesListTotal.add(node);        
        
      }      
      
    }    
    
    this.interfaceNodesListTotal=interfaceNodesListTotal;
  }  
  
  /**
   * Constrói um array list com todos os elementos da interface entre o global e as mesoescalas
   */
  
  public void builtInterfaceGlobalElementsListTotal(){
    
    ArrayList<String> interfaceGlobalElementsListTotal = new ArrayList<String>();
    
    for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {      
      
      GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[j];
      
      for(int i=0; i < ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceElements().size(); i++) {
        
        String element = ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).getGlobalInterfaceElements().get(i);
        
        interfaceGlobalElementsListTotal.add(element);        
        
      }      
      
    }
    
    this.interfaceGlobalElementsListTotal=interfaceGlobalElementsListTotal;
  }
  
  /**
   * Setar no Hashmap do "rTotal" global o resíduo de cada mesoescala (r)
   */
  
  public void updateRTotal(HashMap<String,double[]> r){
    
    for(Map.Entry<String,double []> iter : r.entrySet()) {
      
      String idNode = iter.getKey();
      double [] residualForces = iter.getValue();
      
      this.rTotal.put(idNode, residualForces);      
      
    }    
  }
  
  /**
   * Renicializa o parâmemtro de "check" da convergência de todas as mesoescalas quando temos um novo passo de propagação
   */
    
  public void restartCheckConvergence(){
    
    for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {
      
      GlobalLocalSimulationManager gLSM = this.globalLocalSimulationManager[j];
      ((IGLGlobalLocalCrackPropagationSimulationManager)gLSM).setConverge(false);      
    }    
  }  

  /**
   * Solve the global model
   */
  public void solveGlobalModel() {    
    
      
      System.out.println("Running Abaqus (Global scale) ...");
                  
      this.runAbaqus();
      
      System.out.println(" OK!\n");           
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
  public void sendToGlobal(HashMap<String,double[]> r) {
     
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
        
        //para expor os dados da String passada para o Abaqus
//        for (int i=0; i<6; i++) {          
//          System.out.println(args[i]);          
//        }        
        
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
  public HashMap<String,double[]> getGlobalDisplacements(){   
      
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
  public HashMap<String,double[]> getGlobalReactions(){
      
      String fileName = this.getDir() + File.separator + this.tempFolderPath +"\\forcesAbaqus.txt";
      
      String line, idEl, idNode, gINodes, l;
      int fg = 0;
      double [] aux = null;
      StringTokenizer stk;    
      HashMap<String,double[]> globalReactions = new HashMap<String,double[]>();
      ArrayList<String> globalInterfaceElements = this.interfaceGlobalElementsListTotal;
      ArrayList<String> globalInterfaceNodes = this.interfaceNodesListTotal;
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
  public void setDisplacementsToMesoModel(Model model,ArrayList<String> globalInterfaceNodes, ArrayList<String> mesoInterfaceNodes, HashMap<String,double[]> displacements) {
     
    String id,aux;
      ArrayList<Node> mesoModelNodes = model.getNodesList();       
           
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
   * Return the hashmap with the interface node reactions of the meso model 
   * @return hashmap with the interface node reactions of the meso model
   */
  public HashMap<String,double[]> getMesoReactions(Model model, ArrayList<String> mesoInterfaceNodes){
      
      String idNode;
      double [] aux = null;  
      HashMap<String,double[]> mesoReactions = new HashMap<String,double[]>();
      
      ArrayList<Node> mesoModelNodes = model.getNodesList();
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
      
      /*if(rNormRef == 0.0) { // || updateRNormRef// se rNormRef for 0 seta como referencia a norma das reacoes da mesoescala obtida na 1° iteração       
        
        double [] vec = this.hashMapToArray(mesoReactions);
        IVector iVec = new IVector(vec);
        this.rNormRef = iVec.norm();    
      }*/
      
      return mesoReactions;    
  }
  
  /**
   * Update the reference residue norm
   * @param mesoReactions
   * @return
   */
  public double updaterNormRef (double rNormRef, HashMap<String,double[]> mesoReactions) {
    
    if(rNormRef == 0.0) {
      
      double [] vec = this.hashMapToArray(mesoReactions);
        IVector iVec = new IVector(vec);
        rNormRef = iVec.norm();
      
    }
      
      return rNormRef;
  }
  
  /**
   * Restart the local residual vector
   * @param globalInterfaceNodes array of the node of the global model interface
   * @param r hashmap with the local residual reactions
   */
  public void restartLocalResidualReaction(ArrayList<String> globalInterfaceNodes, HashMap<String,double[]> r){
            
      String idGNode;      
      double [] aux = new double[2];                 
                
      for(int i=0; i<globalInterfaceNodes.size();i++) {
        idGNode = globalInterfaceNodes.get(i); // obtém id do nó na posição i da lista de nós da interface do modelo global       
       
        r.put(idGNode, aux);
      }         
  }
  
  /**
   * Calculate the residual reaction
   * @param fG hashmap with the interface node reactions of the global model
   * @param fM hashmap with the interface node reactions of the meso model
   * @return hashmap with the residual reactions
   */
  public HashMap<String,double[]> calculateResidualReaction(HashMap<String,double[]> fG, HashMap<String,double[]> fM, ArrayList<String> globalInterfaceNodes, ArrayList<String> mesoInterfaceNodes){
      
      HashMap<String,double[]> r = new HashMap<String,double[]>();
      String idGNode, idMNode;
      double diff;
      double [] aux;
      double [] fGi;
      double [] fMi;       
                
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
  public boolean checkConvergence(HashMap<String, double[]> r, double rNormRef, int index) {
    
      boolean itConverge = false;
      double rNorm;
      
      double [] vec = this.hashMapToArray(r);
      IVector iVec = new IVector(vec);
      
      String txt = "";
      txt = "\nIteration completed. \nChecking convergence ...";
      
      String title = "Meso" + formatter.format(index+1);
      
      ConsoleManager console = ConsoleManager.getConsole(title);
      console.println(txt);
      
      rNorm = iVec.norm();
      if(rNorm >= (rNormRef * this.iglTolerance)) {
        txt = " Not ok. \n";
        itConverge = false;
      }else {
        txt = " Ok. \n";
        itConverge = true;
      }
      
      txt += String.format("Relative residual: %2.3E \n", (rNorm/rNormRef));
      console.println(txt);
      
      return itConverge;
  }
  
  /**
   * Check de igl convergence
   * @param solution
   * @param r
   * @return
   */
  /*public boolean checkIGLConvergence(HashMap<String, double[]> r, double rNormRef) {
    
      boolean itConverge;
      double rNorm;
      
      double [] vec = this.hashMapToArray(r);
      IVector iVec = new IVector(vec);
      
      String txt;
      txt = "\nIGL Iteration completed. \nChecking convergence ...";
      IConsole.print(txt);
      IConsole.setShow(true);
      
      rNorm = iVec.norm();
      if(rNorm >= (rNormRef * iglTolerance)) {
        txt = " Not ok. \n";
        itConverge = false;
      }else {
        txt = " Ok. \n";
        itConverge = true;
      }
      
      txt += String.format("Relative residual: %2.3E \n", (rNorm/rNormRef));
      IConsole.print(txt);
      IConsole.setShow(true);
      
      return itConverge;
  }*/
  
  /**
   * Set the accumulated displacements in the global model and run the global model one last time
   * @param u displacements
   */
  public void finalResults(HashMap<String, double[]> u) {
      
    this.printFinalMsg();    
      ///// Copy original global model from input folder to temp folder
      String gMPathInput = this.getDir() + File.separator + this.inputFolderPath + "\\GlobalModel.cae"; 
      String gMPathTemp = this.getDir() + File.separator + this.tempFolderPath + "\\GlobalModel.cae";     
      
      this.copyFile(gMPathInput, gMPathTemp);
      
      this.setDisplacementsGlobalModel(u);
      this.solveGlobalModel();
      //this.saveFiles(true);
      
      /*String txt;
      txt = "\n===============         DONE         ";
      txt += "===============";
      IConsole.print(txt);
      IConsole.setShow(true);*/     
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
  
  public void printFinalMsg(Solution solution) {
    
    String type = this.type;
    String relaxType = this.relaxType;
    double iglTolerance = this.iglTolerance;
    String txt;
    txt = "\n\n===============    Final Solution  ";
    txt += " ===============";
    txt += "\nType of strategy: "+ type; 
    txt += "\nRelaxation type: "+ relaxType;
    txt += "\nRelative residue criteria: ";
    txt += String.format("%2.3E", iglTolerance).replaceAll(",", ".");
    txt += "\n\nRunning final solution of the global model ...\n";
    
    String title = "Meso" + formatter.format(1);
    
    ConsoleManager console = ConsoleManager.getConsole(title);
    console.println(txt);
  }
  
  
  /**
   * Increment the variable
   * @param x accumulated 
   * @param dx increment
   * @return u updated variable
   */
  public HashMap<String,double[]> updateVar(HashMap<String, double[]> x, HashMap<String, double[]> dx){
      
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
   * Create folders to save files.
   */
  private void makeFolders() {
    
    Date now = new Date();
      String d = new SimpleDateFormat("yyyy-MM-dd").format(now);
      String h = new SimpleDateFormat("HH").format(now);
      String m = new SimpleDateFormat("mm").format(now);
      String s = new SimpleDateFormat("ss").format(now);
      String rCoefficient = String.format("%1.3f", this.getRelaxCoefficient()).replaceAll(",", ".");
      String tol = String.format("%2.0E", this.getIglTolerance()).replaceAll(",", ".");
      String relaxType = this.getRelaxType();
      String type = this.getType();
      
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
      String fromMMFile = this.getGlobalPath();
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
  
  /**
   * Returns the directory path of the input file.
   * @return directory path of the input file if file exists or nothing if the file does not exist.
   */
  private String getDir() {
    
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
  
  /**
   * Returns the source path of the global model (abaqus model)
   * @return global model source path
   */
  private String getGlobalModelPath() {
      
    String gModelPath = this.getDir() + File.separator + "global.cae";
      return gModelPath;
  }
  
  
  /**
   * If fnl is false, save the results files of the current iteration. If fnl is true, save the last results files
   * @param fnl flag of the last iteration
   */
  public void saveFiles(int iterator, SimulationManager simulationManager) {
      
      String folder;
      String fileName = ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).getFileName();
      int q = ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).getq();
      int qAnt = ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).getqAnt();
              
        qAnt = q;
        String txt = "Iteration ";
        txt += formatter.format(iterator);
        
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
      
      //qAnt = q;
      q = qAnt + ((1 + 2*((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).getGlobalLocalCycles()));
      int j = 0;
      
      for(int i = qAnt; i<q; i++) { ///// <<< verificar se esta é mesma a forma correta de obter os resultados a cada iteração
        
        String fromMesoResult= this.getDir() + File.separator + "RESULTS" + File.separator + fileName + File.separator + fileName + "-LOAD_COMBINATION-"+ formatter.format(i+1) + ".xml";
        String toMesoResult = folder + File.separator + fileName + "-LOAD_COMBINATION-"+ formatter.format(j+1) + ".xml";
          
        this.copyFile(fromMesoResult, toMesoResult);
          j++;
      } 
      
      ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).setq(q);
      ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).setqAnt(qAnt);
  }
  
   /**
   * If fnl is false, save the results files of the current iteration. If fnl is true, save the last results files
   * @param fnl flag of the last iteration
   */
  public void saveGlobalFiles() {
      
      String folder;
      
        folder = this.getDir() +File.separator + this.outputFolderPath + File.separator +"Final";
        File finalFolder = new File(folder);
        if (finalFolder.mkdir()) {
            // TODO
        }     
      
      String fromGModel = this.getDir() +  File.separator + this.tempFolderPath + "\\GlobalModel.cae";
      String toGModel = folder + File.separator + "GlobalModel.cae";
      
      this.copyFile(fromGModel, toGModel);
      
      String fromGResults = this.getDir() + File.separator + this.tempFolderPath + File.separator + this.abaqusInfo.get("jobName") + ".odb";
      String toGResults = folder + File.separator + "GlobalResults.odb";
      
      this.copyFile(fromGResults, toGResults);      
  }
  
  public void saveIGLFiles(int iterator, int iglIterator, SimulationManager simulationManager) {
      
    String folder;
    String fileName = ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).getFileName();
    int q = ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).getq();   
      
    String txt = "Iteration ";
    txt += formatter.format(iterator);
    txt +=" - ";
    txt += formatter.format(iglIterator);
        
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
    
      String fromMesoResult= this.getDir() + File.separator + "RESULTS" + File.separator + fileName + File.separator + fileName + "-LOAD_COMBINATION-"+ formatter.format(q+1) + ".xml";
      String toMesoResult = folder + File.separator + fileName + "-LOAD_COMBINATION-001.xml";        
      q++;
      
      this.copyFile(fromMesoResult, toMesoResult);
      
      //((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).setq(q);    
  }
  
  public void printFinalMsg() {
    
    String type = this.getType();
    String relaxType = this.getRelaxType();
    double iglTolerance = this.getIglTolerance();
    String txt;
    txt = "\n\n===============    Final Solution  ";
    txt += " ===============";
    txt += "\nType of strategy: "+ type; 
    txt += "\nRelaxation type: "+ relaxType;
    txt += "\nRelative residue criteria: ";
    txt += String.format("%2.3E", iglTolerance).replaceAll(",", ".");
    txt += "\n\nRunning final solution of the global model ...\n";
    
    String title = "Meso" + formatter.format(1);
    
    ConsoleManager console = ConsoleManager.getConsole(title);
    console.println(txt);       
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
  
  /*public void printIterationMsg(int) {
    
    // print console Insane
    System.out.print("\n======================= ITERATION " + this.formatter.format(this.iterator) + " ======================= \n");
    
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
  }*/
  
  /*public void printIGLIterationMsg() {
      
    // print console Insane
    System.out.println("\n                      IGL Iteration " + this.formatter.format(this.iglIterator));
    
    // print extra console
      String txt;
      txt = "\n                                          IGL Iteration ";
      txt += formatter.format(this.iglIterator);
      IConsole.println(txt);
      IConsole.setShow(true);;
  }*/
  
  /**
   * Transforms r from HashMap<String, double[]> to string
   * @param r 
   * @return
   */
  private String stringR(HashMap<String, double[]> r){    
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
          text += String.format("%1.5E",iter.getValue()[i]).replaceAll(",", "."); //corrigi a precisão - conferir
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
  
  public String getType() {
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
  
  public void setIglAcceleration(HashMap<String,double []> u, ArrayList<String> globalInterfaceNodes) {   
    this.iglAcc = IglAcceleration.factoryIglAcc(this.relaxType, this.relaxCoefficient, u, globalInterfaceNodes);
  }
  
  public IglAcceleration getIglAcceleration() { 
    return iglAcc;
  }

  public HashMap<String, String> getAbaqusInfo() {
    return abaqusInfo;
  }

  public String getOutputFolderPath() {
    return outputFolderPath;
  }

  public void setOutputFolderPath(String outputFolderPath) {
    this.outputFolderPath = outputFolderPath;
  }

  public String getInputFolderPath() {
    return inputFolderPath;
  }

  public void setInputFolderPath(String inputFolderPath) {
    this.inputFolderPath = inputFolderPath;
  }

  public String getTempFolderPath() {
    return tempFolderPath;
  }

  public void setTempFolderPath(String tempFolderPath) {
    this.tempFolderPath = tempFolderPath;
  }

  /*public double getrNormRef() {
    return rNormRef;
  }

  public void setrNormRef(double rNormRef) {
    this.rNormRef = rNormRef;
  }

  public boolean isUpdateRNormRef() {
    return updateRNormRef;
  }

  public void setUpdateRNormRef(boolean updateRNormRef) {
    this.updateRNormRef = updateRNormRef;
  }*/

  /*public boolean isMonolithic() {
    return isMonolithic;
  }

  public void setMonolithic(boolean isMonolithic) {
    this.isMonolithic = isMonolithic;
  }

  public boolean isStaggered() {
    return isStaggered;
  }

  public void setStaggered(boolean isStaggered) {
    this.isStaggered = isStaggered;
  }*/
  
  /*public int getIglIterator() {
    return iglIterator;
  }

  public void setIglIterator(int iglIterator) {
    this.iglIterator = iglIterator;
  }

  public int getIterator() {
    return iterator;
  }

  public void setIterator(int iterator) {
    this.iterator = iterator;
  }*/  
  
  private void printCrackPropStepMsg(int stepNumber) {
    
    // print console Insane
    System.out.println("\n                   Crack Propagation Step " + formatter.format(stepNumber + 1));
    
    // print extra console
    String txt = "\n                         Crack Propagation Step ";
    txt += formatter.format(stepNumber + 1);
    
    for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {
      
      if(stepNumber == 0) {
        
        ConsoleManager console = new ConsoleManager("Meso" + formatter.format(j+1));
        console.println(txt);
        
      }else {
        
        String title = "Meso" + formatter.format(j+1);
        
        ConsoleManager console = ConsoleManager.getConsole(title);
        console.println(txt);
        
      }      
            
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
    
    //////////////////////
    for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {      
      
      String title = "Meso" + formatter.format(j+1);
      
      ConsoleManager console = ConsoleManager.getConsole(title);
      console.println(txt);      
            
    }  
    
  }
  
  private void printIGLIterationMsg() {
      
    // print console Insane
    System.out.println("\n                      IGL Iteration " + formatter.format(this.iglIterator));
    
    // print extra console
      String txt;
      txt = "\n                                          IGL Iteration ";
      txt += formatter.format(this.iglIterator);
      
      for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {      
        
        String title = "Meso" + formatter.format(j+1);
        
        ConsoleManager console = ConsoleManager.getConsole(title);
        console.println(txt);      
              
      }
  }
  
//  private void printNameMeso(int j) {
//    
//    // print console Insane
//    System.out.println("\n                   Meso " + formatter.format(j + 1));
//    
//    // print extra console
//    String txt = "\n                         Meso ";
//    txt += formatter.format(j + 1);
//    txt += "\n\n";    
//    
//    String title = "Meso" + formatter.format(j+1);
//    
//    ConsoleManager console = ConsoleManager.getConsole(title);
//    console.println(txt);   
//  }
  
  private void printGlobalLocalMsg() {
    
    // print console Insane
    System.out.println("\n                      Global Local Cycle - Execute GFEMgl ");
    
    // print extra console
      String txt;
      txt = "\n                                          Global Local Cycle - Execute GFEMgl ";      
      
      for(int j = 0; j < this.globalLocalSimulationManager.length; j++) {      
        
        String title = "Meso" + formatter.format(j+1);
        
        ConsoleManager console = ConsoleManager.getConsole(title);
        console.println(txt);      
              
      }
  }
   

  public NumberFormat getFormatter() {
    return formatter;
  }

  public void setFormatter(NumberFormat formatter) {
    this.formatter = formatter;
  }

  public GlobalLocalSimulationManager[] getGlobalLocalSimulationManager() {
    return globalLocalSimulationManager;
  }

  public void setGlobalLocalSimulationManager(GlobalLocalSimulationManager[] globalLocalSimulationManager) {
    this.globalLocalSimulationManager = globalLocalSimulationManager;
  } 

}

 
