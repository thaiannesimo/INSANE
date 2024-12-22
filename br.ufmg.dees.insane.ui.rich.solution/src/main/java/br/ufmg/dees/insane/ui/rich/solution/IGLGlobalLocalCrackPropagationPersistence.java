package br.ufmg.dees.insane.ui.rich.solution;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.PrintStream;
import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.IGLGlobalLocal;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.IGLGlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;


public class IGLGlobalLocalCrackPropagationPersistence {
  
//-------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
 static String glsmType = "IGLGlobalLocalCrackPropagationSimulationManager";
 static String globalSetUpType = "GlobalSetuperGfem";
 static String localSetUpType = "LocalSetuperGfem";
 static final String ROOT_PATH = "C:\\Users\\tulio\\Desktop\\Mestrado\\Modelos-GLI\\chapa-6-mesos";
 static final String SUB_PATH = File.separator + "";
 // ----------------------------------------------------------------------
 // # TEST CLASS ATTRIBUTES #
 //GlobalLocalDataManager gldm;
 //GlobalLocalSimulationManager simulationManager;
 static Model global;
 static PersistenceAsXml p;
 // # END TEST CLASS ATTRIBUTES #
 // ----------------------------------------------------------------------

 // # MAIN TO CALL THE TESTS #
 /**
 * Main method to run the tests.
 * <p>
 * ATTENTION! Take a look at each method to see what they're doing.
 * <p>
 * *NOTE 1*: If you change the models, take a look at each test method and see
 * if they are checking what needs to be checked.
 * 
 * @param args string
 * @throws Exception
 */
   
 public static void main(String[] args) throws Exception {   
        
   int numberFiles = InputIGLFiles.getNumberOfModelFiles(ROOT_PATH + SUB_PATH);
   GlobalLocalSimulationManager[] globalLocalSimulationManager = new GlobalLocalSimulationManager[numberFiles];

   for (Integer i = 0; i < numberFiles; i++) {
       
     GlobalLocalSimulationManager simulationManager = null;
     p = new PersistenceAsXml();
         
     // Fill global model
       fillGlobalModel(i);       
           
       // SimulationManager
       simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
       simulationManager.getGlobalLocalDataManager().setGlobalModel(global);           
            
    // Fill information of IGL in Simulation Manager
       fillIGLInformation (i, simulationManager);
       fillLocalInformation (i, simulationManager);
       
       
       simulationManager.setGlobalLocalCycles(((GlobalLocal) p.getSolution()).getGlobalLocalIterations());
       simulationManager.setGlobalSolverType(p.getSolution().getGlobalSolverType());
       simulationManager.setLocalSolverType(p.getSolution().getLocalSolverType());
       simulationManager.setKappaParameter(((GlobalLocal) p.getSolution()).getKappa());
       simulationManager.setKappaCalculation(((GlobalLocal) p.getSolution()).getKappaCalculation());
       simulationManager.setTransferDiscontinuousStresses(((GlobalLocal) p.getSolution()).getTransferDiscontinuousStresses());
       simulationManager.setTransferRecovSolution(((GlobalLocal) p.getSolution()).getTransferRecovSolution());
       simulationManager.setStableGlobalLocalEnrichment(true);
       
    // PARA GERAR ARQUIVOS DE SAÍDA:
       simulationManager.setWriteOutputFile(true);
       
    // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:
       simulationManager.setAutomatedLocalModel(true);
       //smTest.simulationManager.setAdaptiveLEFMAnalysis(true);
       
    //Setar todas as propriedades da trinca e do modelo local (extendemos a classe NewLefmCrackGrowthByGfem a partir da DiscontinuityByGEfem - ver com Felício
                  
       double interactIntegRadiusMultiplier = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getIntegralRadiusMultiplier();
       simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);
              
       String discontinuityType = ((GFemModel) p.getModel()).getDiscontinuityType();
       simulationManager.setDiscontinuityType(discontinuityType);

       String label = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getLabel();
       simulationManager.setDiscontinuityLabel(label);
       
       int fracModes = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFractureMode();
       simulationManager.setFracModes(fracModes);

       int singleOrDoubleCrackTip = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getSingleOrDoubleCrackTip();
       simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

       IPoint3d firstPoint = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFirstPoint();
       simulationManager.setInitialFirstPoint(firstPoint);

       double firstTheta = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getFirstTheta0();
       simulationManager.setInitialFirstTheta(firstTheta);

       IPoint3d secondPoint = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getLastPoint();
       simulationManager.setInitialSecondPoint(secondPoint);

       double secondTheta = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getLastTheta0();
       simulationManager.setInitialSecondTheta(secondTheta);
       
       boolean onlyODenrichments = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).isOnlyODenrichments();
       simulationManager.setOnlyODenrichments(onlyODenrichments);
       
       double enrichmentRadius = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getEnrichmentRadius();
       simulationManager.setEnrichmentRadius(enrichmentRadius);
       
       boolean geometricalEnrichment = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).isGeometricalEnrichment();
       simulationManager.setGeometricalEnrichment(geometricalEnrichment);

       double increment = ((GFemModel) p.getModel()).getDiscontinuitiesNewLefmCrack().get(0).getCrackIncrement();
       simulationManager.setCrackIncrement(increment);
       
       int crackPropagationSteps = ((GFemModel) p.getModel()).getCrackPropagationSteps();
       simulationManager.setCrackPropagationSteps(crackPropagationSteps);
       
       // Label
       simulationManager.setLocalLabel(p.getModel().getLabel());

       // AnalysisModel
       AnalysisModel am = p.getModel().getGlobalAnalysisModel();
       simulationManager.setLocalAnalysisModel(am);

       // ProblemDriver
       ProblemDriver pd = new GFemParametric();
       simulationManager.setLocalProblemDriver(pd);

       // ConstitutiveModel
       ConstitutiveModel cm = new LinearElasticConstModel();
       simulationManager.setLocalConstitutiveModel(cm);

       // Material
       Material mat = p.getModel().getMaterialsList().get(0);
       simulationManager.setLocalMaterial(mat);

       // Degenerations
       PrescribedDegeneration deg = (PrescribedDegeneration) p.getModel().getDegeneration("Section");     
       simulationManager.setLocalDegeneration(deg);
       
       
       
       // PARA IMPRIMIR CÓDIGO DE FIGURAS DO LATEX - INÍCIO

       // Creating a File object that
       // represents the disk file
       //String a = "LatexLocalModelo_" + i.toString();
       //String b = "LatexGlobalModelo_" + i.toString();

       //String rootLocal = "C:\\Users\\aanab\\Desktop\\iglGlobalLocal_crack\\" + a + ".txt";
       //String rootGlobal = "C:\\Users\\aanab\\Desktop\\iglGlobalLocal_crack\\" + b + ".txt";
       //PrintStream o = null;
//       try {
//           o = new PrintStream(new File(rootLocal));
//
//       } catch (FileNotFoundException e1) {
//           // TODO Auto-generated catch block
//           e1.printStackTrace();
//       }
//
//       // Creating a File object that
//       // represents the disk file
//           PrintStream o2 = null;
//           try {
//             o2 = new PrintStream(new File(rootGlobal));
//
//       } catch (FileNotFoundException e1) {
//             // TODO Auto-generated catch block
//             e1.printStackTrace();
//       }
//
//       simulationManager.setLatexLocal(o);
//       simulationManager.setLatexGlobal(o2);

       // PARA IMPRIMIR CÓDIGO DE FIGURAS DO LATEX - FIM
           
       //simulationManager.setStableGlobalLocalEnrichment(true);

       //simulationManager.setcNCalculation(true);

       // PARA GERAR ARQUIVOS DE SAÍDA:
       //simulationManager.setWriteOutputFile(true);
       //smTest.simulationManager.setLatexFigures(true);

       // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:
       //simulationManager.setAutomatedLocalModel(true);
       //smTest.simulationManager.setAdaptiveLEFMAnalysis(true);
           
       // ADD LAYERS AO DOMINIO LOCAL MÍNIMO - está sendo setado no método fillLocalInformation
       //simulationManager.setHasExtraLayers(true);
       //simulationManager.setLocalDomainStrategy("EnrichmentZone_2Layers");
       //simulationManager.setMinimalDomain(true); 

       // NÚMERO DE CICLOS GLOBAL-LOCAL - está sendo setado aqui
       //simulationManager.setGlobalLocalCycles(1); //// <<<< Também é preciso alterar no arquivo xml

       // BOUNDARY CONDITIONS: - está sendo setado aqui
       // CAUCHY:
       //simulationManager.setKappaCalculation(true);
       //simulationManager.setTransferRecovSolution(true);

       // DIRICHLET: - está sendo setado aqui
       //simulationManager.setKappaCalculation(false);
       //simulationManager.setKappaParameter(1.0e11);
       //simulationManager.setTransferDiscontinuousStresses(true);
       //simulationManager.setTransferRecovSolution(true);

       // MALHA LOCAL: - está sendo setado no método fillLocalInformation
       //simulationManager.setDivisionsNumber(3);
           
       // NÚMERO DE PASSOS DE PROPAGAÇÃO:
       //simulationManager.setCrackPropagationSteps(1); //// <<<<
           
       // -----------------------------------------------------------------------------

       // INFORMAÇÕES DA TRINCA:

       //double interactIntegRadiusMultiplier = 2.0;
       //simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

       //String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
       //simulationManager.setDiscontinuityType(discontinuityType);

       //String label = "D1";
       //simulationManager.setDiscontinuityLabel(label);

       // Modo I: 1; Modo misto: 3
       //int fracModes = 3;
       //simulationManager.setFracModes(fracModes);

       //int singleOrDoubleCrackTip = 1;
       //simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

       // Integration by Bruna Caroline
       //boolean subdivisionIntegration = false;
       //simulationManager.setSubdivisionIntegration(subdivisionIntegration);

       // PRESCRIBED
       //IPoint3d firstPoint = new IPoint3d(30.0, 270.0, 0.0);
       //simulationManager.setInitialFirstPoint(firstPoint);

       //double firstTheta = -0.3217506;
       //simulationManager.setInitialFirstTheta(firstTheta);

       //IPoint3d secondPoint = new IPoint3d(22.5, 272.5, 0.0);
       //simulationManager.setInitialSecondPoint(secondPoint);

       //double secondTheta = 2.819842;
       //simulationManager.setInitialSecondTheta(secondTheta);

       // Only OD enrichments
       //simulationManager.setOnlyODenrichments(false);
       //
       
       // // Enrichment radius
       //double enrichmentRadius = 10.0;
       //double enrichmentRadius = 1.18; // diag/2 = 1.178511302
       //simulationManager.setEnrichmentRadius(enrichmentRadius);
       //simulationManager.setGeometricalEnrichment(true);

       //simulationManager.setCrackIncrement(1.66667);
       //simulationManager.setCrackIncrement(0.833335);
         
           
       // -----------------------------------------------------------------------------
       // GENERAL INFORMATIONS:

       // SOLVER
       //simulationManager.setLocalSolverType(201);
       //simulationManager.setGlobalSolverType(201);

       // LOCAL MESH
       //simulationManager.setMeshRefinementType("TransfiniteMapping");

       // TRUE FOR MIXED MODE
       //if (simulationManager.getFracModes() == 3) {
             //.setConvergencekII(false);
       //}

       // Label
       //simulationManager.setLocalLabel("GfemModel");

       // AnalysisModel
       //AnalysisModel am = global.getGlobalAnalysisModel();
       //simulationManager.setLocalAnalysisModel(am);

       // ProblemDriver
       //ProblemDriver pd = new GFemParametric();
       //simulationManager.setLocalProblemDriver(pd);

       // ConstitutiveModel
       //ConstitutiveModel cm = new LinearElasticConstModel();
       //simulationManager.setLocalConstitutiveModel(cm);

       // Material
       //Material mat = global.getMaterialsList().get(0);
       //simulationManager.setLocalMaterial(mat);

       // Degenerations
       //PrescribedDegeneration deg = new PrescribedDegeneration();
       //deg.setThickness(15.000);
       //deg.setMaterial(mat);
       //deg.setOriginalLabel("deg");
       //deg.setLabel("deg");
       //simulationManager.setLocalDegeneration(deg);

       // Enriquecimentos a serem adicionados a todos os nós do problema local:
       //ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
       //simulationManager.setLocalEnrichmentsList(enrichList);
            /*EnrichmentType enrich = new PolynomialEnrichment();
            enrich.setLabel("Poly1");
            ArrayList<Integer> enrichmentParametersX = new
            ArrayList<Integer>();
            ArrayList<Integer> enrichmentParametersY = new
            ArrayList<Integer>();
            ArrayList<Integer> enrichmentParametersZ = new
            ArrayList<Integer>();
           // // P1:
            enrichmentParametersX.add(1);
            enrichmentParametersX.add(0);
            enrichmentParametersX.add(1);
            enrichmentParametersY.add(0);
            enrichmentParametersY.add(1);
            enrichmentParametersY.add(1);
            enrichmentParametersZ.add(0);
            enrichmentParametersZ.add(0);
            enrichmentParametersZ.add(0);
            enrich.setEnrichmentParameterX(enrichmentParametersX);
            enrich.setEnrichmentParameterY(enrichmentParametersY);
            enrich.setEnrichmentParameterZ(enrichmentParametersZ);
            enrichList.add(enrich);
            smTest.simulationManager.setLocalEnrichmentsList(enrichList);*/
           
           // -----------------------------------------------------------------------------

           simulationManager.addObserver(p);

           //Configuring persistence
           p.setDataManager(simulationManager.getGlobalLocalDataManager());
           p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());
           
         //Setar no Simulation Manager o nome do arquivo de entrada
           
           ((IGLGlobalLocalCrackPropagationSimulationManager) simulationManager).setFileName(p.getFileName());

           globalLocalSimulationManager[i] = simulationManager;       
           
       }
   
     ((IGLGlobalLocal) p.getSolution()).setGlobalLocalSimulationManager(globalLocalSimulationManager);
     
     //Seta os parâmetros do IGL diretamente no "Solution" - posteriormente Felício gostaria que fosse via XML
     //Início
     
     //((IGLGlobalLocal) p.getSolution()).setType("MONOLITHIC");
     ((IGLGlobalLocal) p.getSolution()).setType("STAGGERED");
     ((IGLGlobalLocal) p.getSolution()).setRelaxType("DYNAMIC");
     ((IGLGlobalLocal) p.getSolution()).setRelaxCoefficient(1.00);
     ((IGLGlobalLocal) p.getSolution()).setIglTolerance(1.0E-5);     
     
     //Final
     
     p.getSolution().execute();     
   }
   
 /**
  * Fill global model
  * @param file meso model
  * @param fileNumber number of meso model files
  */
 public static void fillGlobalModel(int fileNumber) {

   System.out.println("\nSTART!");
     long startTime = System.currentTimeMillis();

     // Getting input file
     File dir = new File(ROOT_PATH + SUB_PATH);

     if (dir.isDirectory()) {
       File[] files = InputIGLFiles.getInputFiles(dir);

       File file = files[fileNumber];

       if (file.isFile()) {
         System.out.println("\n--------------------------------------------------");
         System.out.println("\nStart MODEL No_" + (fileNumber + 1) + ": " + file.getName());
         long startTimeRun = System.currentTimeMillis();

         // Setting file to persistence
         p.setPath(dir.getAbsolutePath());
         p.setSubPath(file.getName().replace(".xml", ""));
         p.setFileName(file.getName().replace(".xml", ""));

         // Filling Insane from file
         System.out.println("\nFilling INSANE from file...");
         try {
           p.fillInsaneFromFile(file.getPath());
         } catch (Exception e) {
           e.printStackTrace();
         }
         global = p.getModel();
       }
     }
 }
 
 /**
  * Fill IGL Information
  * @param file meso model
  * @param fileNumber number of meso model files
  */
 public static void fillIGLInformation(int fileNumber, GlobalLocalSimulationManager simulationManager) {

   // Getting input file
   File dir = new File(ROOT_PATH + SUB_PATH);

   if (dir.isDirectory()) {
     File[] files = InputIGLFiles.getInputFiles(dir);

     File file = files[fileNumber];

     if (file.isFile()) {        

       // Setting file to persistence
       p.setPath(dir.getAbsolutePath());
       p.setSubPath(file.getName().replace(".xml", ""));
       p.setFileName(file.getName().replace(".xml", ""));

       // Filling Insane from file      
       try {
         p.fillIGLGlobalLocalSolutionFromFile(file.getPath(), simulationManager);
       } catch (Exception e) {
         e.printStackTrace();
       }
       
      }
    }
 }
 
 /**
  * Fill Local Information
  * @param file meso model
  * @param fileNumber number of meso model files
  */
 public static void fillLocalInformation(int fileNumber, GlobalLocalSimulationManager simulationManager) {

   // Getting input file
   File dir = new File(ROOT_PATH + SUB_PATH);

   if (dir.isDirectory()) {
     File[] files = InputIGLFiles.getInputFiles(dir);

     File file = files[fileNumber];

     if (file.isFile()) {        

       // Setting file to persistence
       p.setPath(dir.getAbsolutePath());
       p.setSubPath(file.getName().replace(".xml", ""));
       p.setFileName(file.getName().replace(".xml", ""));

       // Filling Insane from file      
       try {
         p.fillLocalInformationFromFile(file.getPath(), simulationManager);
       } catch (Exception e) {
         e.printStackTrace();
       }
       
      }
    }
 }
   
}
