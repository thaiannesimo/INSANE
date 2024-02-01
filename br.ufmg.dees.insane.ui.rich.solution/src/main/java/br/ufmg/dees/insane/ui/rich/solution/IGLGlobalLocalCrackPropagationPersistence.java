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
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.IGLGlobalLocalCrackPropagationSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class IGLGlobalLocalCrackPropagationPersistence {
	
	// -------- # INPUT - CHANGE THE KEY BEFORE RUNNING THE TESTS # -------
	static String glsmType = "IGLGlobalLocalCrackPropagationSimulationManager";
	static String globalSetUpType = "GlobalSetuperGfem";
	static String localSetUpType = "LocalSetuperGfem";
	static final String ROOT_PATH = "C:\\Users\\aanab\\Desktop\\DadosDissertacao\\Portico";
	static final String SUB_PATH = File.separator + "";
	// ----------------------------------------------------------------------
	// # TEST CLASS ATTRIBUTES #
	GlobalLocalDataManager gldm = new GlobalLocalDataManager();
	GlobalLocalSimulationManager simulationManager;
	Model global;
	static PersistenceAsXml p = new PersistenceAsXml();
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
		
		// The class test

	    IGLGlobalLocalCrackPropagationPersistence smTest = new IGLGlobalLocalCrackPropagationPersistence();

	    int numberOfModels = smTest.getNumberOfModelFiles();

	    for (Integer i = 0; i < numberOfModels; i++) {
	    
	    	// Fill global model
	        smTest.fillGlobalModel(i);
	        
	        // SimulationManager
	        smTest.simulationManager = GlobalLocalSimulationManager.createInstance(glsmType, globalSetUpType, localSetUpType);
	        smTest.simulationManager.getGlobalLocalDataManager().setGlobalModel(smTest.global);
	        
	        // PARA IMPRIMIR CÓDIGO DE FIGURAS DO LATEX - INÍCIO

	        // Creating a File object that
	        // represents the disk file
	        String a = "LatexLocalModelo_" + i.toString();

	        String b = "LatexGlobalModelo_" + i.toString();

	        String rootLocal = "C:\\Users\\aanab\\Desktop\\iglGlobalLocal_crack\\" + a + ".txt";
	        String rootGlobal = "C:\\Users\\aanab\\Desktop\\iglGlobalLocal_crack\\" + b + ".txt";
	        PrintStream o = null;
	        try {
	          o = new PrintStream(new File(rootLocal));

	        } catch (FileNotFoundException e1) {
	          // TODO Auto-generated catch block
	          e1.printStackTrace();
	        }

	        // Creating a File object that
	        // represents the disk file
	        PrintStream o2 = null;
	        try {
	          o2 = new PrintStream(new File(rootGlobal));

	        } catch (FileNotFoundException e1) {
	          // TODO Auto-generated catch block
	          e1.printStackTrace();
	        }

	        smTest.simulationManager.setLatexLocal(o);
	        smTest.simulationManager.setLatexGlobal(o2);

	        // PARA IMPRIMIR CÓDIGO DE FIGURAS DO LATEX - FIM
	        
	        smTest.simulationManager.setStableGlobalLocalEnrichment(true);

	        // // smTest.simulationManager.setcNCalculation(true);

	        // PARA GERAR ARQUIVOS DE SAÍDA:
	        smTest.simulationManager.setWriteOutputFile(true);
	        // smTest.simulationManager.setLatexFigures(true);

	        // ADAPTIVE, AUTOMATED OR PRESCRIBED LOCAL DOMAIN:
	        smTest.simulationManager.setAutomatedLocalModel(true);
	        // smTest.simulationManager.setAdaptiveLEFMAnalysis(true);

	        // NÚMERO DE CICLOS GLOBAL-LOCAL:
	        smTest.simulationManager.setGlobalLocalCycles(1); //// <<<<

	        // BOUNDARY CONDITIONS:
	        // CAUCHY:
	        smTest.simulationManager.setKappaCalculation(true);
	        smTest.simulationManager.setTransferRecovSolution(true);

	        // DIRICHLET:
	        //smTest.simulationManager.setKappaCalculation(false);
	        //smTest.simulationManager.setKappaParameter(1.0e10);
	        //smTest.simulationManager.setTransferRecovSolution(true);
	        //smTest.simulationManager.setTransferDiscontinuousStresses(true);
	        
	        // MODELOS PRÉ-DEFINIDOS - FACILITA A IMPRESSÃO DE RESULTADOS:

	        // smTest.simulationManager.setLins2019(true);
	        // smTest.simulationManager.setLinsMinimal1Edge(true);
	        // smTest.simulationManager.setCisalhamento(true);
	        // smTest.simulationManager.setTracao(true);
	        // LINS 2019:
	        if (smTest.simulationManager.isLins2019()) {
	          smTest.simulationManager.setImposeAsymptoticSolution(true);
	          smTest.simulationManager.setMode(3);
	        }

	        // CISALHAMENTO:
	        if (smTest.simulationManager.isCisalhamento()) {
	          smTest.simulationManager.setMode(3);
	        }

	        // TRAÇÃO:
	        if (smTest.simulationManager.isTracao()) {
	          smTest.simulationManager.setMode(1);
	        }

	        // MALHA LOCAL:
	        if (smTest.simulationManager.isCisalhamento() || smTest.simulationManager.isTracao()) {
	          smTest.simulationManager.setDivisionsNumber(3);
	        } else if (smTest.simulationManager.isLins2019()){ ////// (ACPB)
	            smTest.simulationManager.setDivisionsNumber(2);
	        }else {
	      	  smTest.simulationManager.setDivisionsNumber(3); ////// (ACPB)
	        }
	        
	        // NÚMERO DE PASSOS DE PROPAGAÇÃO:
	        smTest.simulationManager.setCrackPropagationSteps(7); //// <<<<
	        
	        // -----------------------------------------------------------------------------

	        // INFORMAÇÕES DA TRINCA:

	        double interactIntegRadiusMultiplier = 2.0;
	        smTest.simulationManager.setInteractIntegRadiusMultiplier(interactIntegRadiusMultiplier);

	        String discontinuityType = NewLefmCrackGrowthByGfem.class.getSimpleName();
	        smTest.simulationManager.setDiscontinuityType(discontinuityType);

	        String label = "D1";
	        smTest.simulationManager.setDiscontinuityLabel(label);

	        // Modo I: 1; Modo misto: 3
	        int fracModes = 0;

	        if (smTest.simulationManager.isLins2019()) {
	          if (smTest.simulationManager.getMode() == 1) {
	            fracModes = 1;
	          } else if (smTest.simulationManager.getMode() == 2) {
	            fracModes = 2;
	          }
	        } else if (smTest.simulationManager.isTracao()) {
	          fracModes = 3;
	        } else { ////// (ACPB)
	      	  fracModes = 3;
	        }
	        smTest.simulationManager.setFracModes(fracModes);

	        int singleOrDoubleCrackTip = 1;
	        smTest.simulationManager.setSingleOrDoubleCrackTip(singleOrDoubleCrackTip);

	        // Integration by Bruna Caroline
	        boolean subdivisionIntegration = false;
	        smTest.simulationManager.setSubdivisionIntegration(subdivisionIntegration);

	        // ACRESCENTAR ESSAS INFORMAÇÕES SE FOR TESTAR UM MODELO DIFERENTE DE
	        // TRAÇÃO, CISALHAMENTO OU LINS:

	        if (smTest.simulationManager.isCisalhamento()) {

	          // CISALHAMENTO:

	          IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0);
	          smTest.simulationManager.setInitialFirstPoint(firstPoint);

	          double firstTheta = 0.0;

	          smTest.simulationManager.setInitialFirstTheta(firstTheta);

	          IPoint3d secondPoint = new IPoint3d(3.5, 8.0, 0.0);
	          smTest.simulationManager.setInitialSecondPoint(secondPoint);

	          double secondTheta = 0.0;
	          smTest.simulationManager.setInitialSecondTheta(secondTheta);

	          // Only OD enrichments
	          smTest.simulationManager.setOnlyODenrichments(true);
	          //
	          // // Enrichment radius
	          double enrichmentRadius = 1.75;
	          smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);

	          smTest.simulationManager.setGeometricalEnrichment(true);

	          smTest.simulationManager.setCrackIncrement(0.21);

	        } else if (smTest.simulationManager.isLins2019()) {

	          IPoint3d firstPoint = new IPoint3d(0.0, 0.5, 0.0);
	          smTest.simulationManager.setInitialFirstPoint(firstPoint);

	          double firstTheta = 0.0;

	          smTest.simulationManager.setInitialFirstTheta(firstTheta);

	          IPoint3d secondPoint = new IPoint3d(0.5, 0.5, 0.0);
	          smTest.simulationManager.setInitialSecondPoint(secondPoint);

	          double secondTheta = 0.0;
	          smTest.simulationManager.setInitialSecondTheta(secondTheta);

	        }

	        // TRAÇÃO:
	        else if (smTest.simulationManager.isTracao()) {
	          IPoint3d firstPoint = new IPoint3d(0.0, 8.0, 0.0);
	          smTest.simulationManager.setInitialFirstPoint(firstPoint);

	          double firstTheta = 0.0;

	          smTest.simulationManager.setInitialFirstTheta(firstTheta);

	          IPoint3d secondPoint = new IPoint3d(3.5, 8.0, 0.0);
	          smTest.simulationManager.setInitialSecondPoint(secondPoint);

	          double secondTheta = 0.0;
	          smTest.simulationManager.setInitialSecondTheta(secondTheta);

	          // Only OD enrichments
	          // smTest.simulationManager.setOnlyODenrichments(true);

	          // // Enrichment radius
	          // double enrichmentRadius = 0.9;
	          // smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);

	          // smTest.simulationManager.setGeometricalEnrichment(true);

	          smTest.simulationManager.setCrackIncrement(0.21);
	        } else { //// (ACPB)	  
	        	
	        	// PRESCRIBED
	            IPoint3d firstPoint = new IPoint3d(30.000000, 270.000000, 0.000000);
	            smTest.simulationManager.setInitialFirstPoint(firstPoint);

	            double firstTheta = -0.3217506;

	            smTest.simulationManager.setInitialFirstTheta(firstTheta);

	            IPoint3d secondPoint = new IPoint3d(22.500000, 272.500000, 0.000000);
	            smTest.simulationManager.setInitialSecondPoint(secondPoint);

	            double secondTheta = 2.819842;
	            smTest.simulationManager.setInitialSecondTheta(secondTheta);

	            // Only OD enrichments
	            smTest.simulationManager.setOnlyODenrichments(false);
	            //
	            // // Enrichment radius
	            double enrichmentRadius = 10.0;
	            smTest.simulationManager.setEnrichmentRadius(enrichmentRadius);

	            smTest.simulationManager.setGeometricalEnrichment(false);

	            smTest.simulationManager.setCrackIncrement(1.66667);
	            //smTest.simulationManager.setCrackIncrement(0.833335);
	        }
	        
	        // -----------------------------------------------------------------------------
	        
	        // IGL  INFORMATIONS: set the igl informations in IGLGlobalLocalCrackPropagationSimulationManager from IGLGlobal Local solution	        
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setSolution(p.getSolution());
	        
	        /*String folderPath = ((IGLGlobalLocal) smTest.solution).getGlobalPath();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setFolderPath(folderPath);
	        
	        String iglType = ((IGLGlobalLocal) smTest.solution).getType();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setType(iglType);
	        
	        String relaxType = ((IGLGlobalLocal) smTest.solution).getRelaxType();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setRelaxType(relaxType);
	        
	        double relaxCoefficient = ((IGLGlobalLocal) smTest.solution).getRelaxCoefficient();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setRelaxCoefficient(relaxCoefficient);
	        
	        double iglTolerance = ((IGLGlobalLocal) smTest.solution).getIglTolerance();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setIglTolerance(iglTolerance);
	        
	        ArrayList<String> globalInterfaceElements = ((IGLGlobalLocal) smTest.solution).getGlobalInterfaceElements();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setGlobalInterfaceElements(globalInterfaceElements);
	        
	        ArrayList<String> globalInterfaceNodes = ((IGLGlobalLocal) smTest.solution).getGlobalInterfaceNodes();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setGlobalInterfaceNodes(globalInterfaceNodes);
	        
	        ArrayList<String> mesoInterfaceElements = ((IGLGlobalLocal) smTest.solution).getMesoInterfaceElements();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setMesoInterfaceElements(mesoInterfaceElements);
	        
	        ArrayList<String> mesoInterfaceNodes = ((IGLGlobalLocal) smTest.solution).getMesoInterfaceNodes();
	        ((IGLGlobalLocalCrackPropagationSimulationManager) smTest.simulationManager).setMesoInterfaceNodes(mesoInterfaceNodes);*/
	        
	        // -----------------------------------------------------------------------------

	        // GENERAL INFORMATIONS:

	        // SOLVER
	        smTest.simulationManager.setLocalSolverType(201);
	        smTest.simulationManager.setGlobalSolverType(201);

	        // LOCAL MESH
	        smTest.simulationManager.setMeshRefinementType("TransfiniteMapping");

	        // TRUE FOR MIXED MODE
	        if (smTest.simulationManager.getFracModes() == 3) {
	          smTest.simulationManager.setConvergencekII(true);
	        }

	        // Label
	        smTest.simulationManager.setLocalLabel("GfemModel");

	        // AnalysisModel
	        AnalysisModel am = smTest.global.getGlobalAnalysisModel();
	        smTest.simulationManager.setLocalAnalysisModel(am);

	        // ProblemDriver
	        ProblemDriver pd = new GFemParametric();
	        smTest.simulationManager.setLocalProblemDriver(pd);

	        // ConstitutiveModel
	        ConstitutiveModel cm = new LinearElasticConstModel();
	        smTest.simulationManager.setLocalConstitutiveModel(cm);

	        // Material
	        Material mat = smTest.global.getMaterialsList().get(0);
	        smTest.simulationManager.setLocalMaterial(mat);

	        // Degenerations
	        PrescribedDegeneration deg = new PrescribedDegeneration();
	        deg.setThickness(15.000);
	        deg.setMaterial(mat);
	        deg.setOriginalLabel("deg");
	        deg.setLabel("deg");
	        smTest.simulationManager.setLocalDegeneration(deg);

	        // Enriquecimentos a serem adicionados a todos os nós do problema local:
	        ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
	        smTest.simulationManager.setLocalEnrichmentsList(enrichList);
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

	        smTest.simulationManager.addObserver(p);

	        // // Configuring persistence
	        p.setDataManager(smTest.simulationManager.getGlobalLocalDataManager());
	        p.setDiscontinuityType(NewLefmCrackGrowthByGfem.class.getSimpleName());

	        // Running tests
	        smTest.testGlobalLocal();
	    }
	}
	
	/**
	 * Return the number of model files
	 * @return the number of meso model files
	 */
	public int getNumberOfModelFiles() {
	    // Getting input file
	    File dir = new File(ROOT_PATH + SUB_PATH);
	    File[] files = null;

	    if (dir.isDirectory()) {
	      files = getInputFiles(dir);
	    }
	    return files.length;
	}
	
	/**
	 * Gets all the .xml files inside a given directory.
	 * @param dir A directory.
	 * @return An array of .xml files inside dir.
	 */
	public File[] getInputFiles(File dir) {
		return dir.listFiles(new FilenameFilter() {
	      @Override
	      public boolean accept(File dir, String name) {
	        return name.toLowerCase().endsWith(".xml");
	      }
	    });
	}
	
	/**
	 * Fill global model  
	 * @param fileNumber number of meso model files
	 */
	public void fillGlobalModel(int fileNumber) {

		System.out.println("\nSTART!");
	    long startTime = System.currentTimeMillis();

	    // Getting input file
	    File dir = new File(ROOT_PATH + SUB_PATH);

	    if (dir.isDirectory()) {
	      File[] files = getInputFiles(dir);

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
	        this.global = p.getModel();
	      }
	    }
	}	  
	
	public void testGlobalLocal() throws Exception {
		System.out.println("\n### testGlobalLocal");
		simulationManager.execute();
	}	
}
