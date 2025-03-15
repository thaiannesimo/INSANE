package br.ufmg.dees.insane.ui.rich.solution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Random;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.Wu2017LinearEnergeticFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.WuXiCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.parser.gmeshToXml.ModelManager;
import br.ufmg.dees.insane.parser.gmeshToXml.SetUpXMLFile;
import br.ufmg.dees.insane.parser.gmeshfilegenerator.GmeshFileGenerator;
import br.ufmg.dees.insane.parser.parserRVE.RVE;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.SQLiteManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Random;

public class MeshStudy {

	public static void main(String[] args) {
		
	    // Caminho do banco de dados. Alterar apenas o texto apos jdbc:sqlite:
	    String url = "jdbc:sqlite:C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\pf_ml\\Brazilian_discs\\noteched_plate_with_hole_R1.db";
	    
	    // caminho dos arquivos a serem executados
	    String path = "C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\pf_ml\\4_point_shearing_test_R0";
	    
	    /**
	     * ========================================================================================================
	     * Tests setup - User
	     * ========================================================================================================
	    */
	    
	    HashMap<String, Double> mortarMaterial = new HashMap<>();
	    
	    // Mortar Material
	    double l0_matrix = 2.234;
	    mortarMaterial.put("ft", 3.48);
	    mortarMaterial.put("elasticity", 21876.0);
	    mortarMaterial.put("poisson", 0.18);
	    mortarMaterial.put("gf", 0.018);
        mortarMaterial.put("l0", l0_matrix);
        
	    // Aggregate Material
	    HashMap<String, Double> aggregateMaterial = new HashMap<>();
	    aggregateMaterial.put("ft", 16.0);
	    aggregateMaterial.put("elasticity", 100000.0);
	    aggregateMaterial.put("poisson", 0.2);
	    aggregateMaterial.put("gf", 0.13);
	    aggregateMaterial.put("l0", l0_matrix);
	    
	    // Interfacial Transition Zone (ITZ) Material
	    HashMap<String, Double> itzMaterial = new HashMap<>();
	    itzMaterial.put("ft", 2.00);
	    itzMaterial.put("elasticity", 17500.8);
	    itzMaterial.put("poisson", 0.2);
	    itzMaterial.put("gf", 0.0118);
	    itzMaterial.put("l0", 0.10775/2);
	    
	    // MEF model setup
	    SetUpXMLFile setup = new SetUpXMLFile();

	    setup.setNumMaxSteps(800);
	    setup.setNumMaxIterations(200);
	    
	    setup.setProblemDriver("PhaseFieldPhysicallyNonLinear");
	    setup.setGlobalAnalysisModel("PlaneStressPhaseFieldStaggeredSolver");
	    setup.setAgregateDegLabel("Aggregate");
	    setup.setMatrixDegLabel("Matrix");
	    setup.setItzDegLabel("ITZ");
	    
	    setup.setSolution("PhaseFieldStaticEquilibriumPath");
	    setup.setStepClass("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver");
	    setup.setAnalysisModel("PlaneStressPhaseFieldStaggeredSolver");
	    setup.setConstitutiveModel("StgPfIsotropicConstModel");
	    setup.setLoadFactor(5e-5);
	    setup.setNodeLoad(1.0);
	    	    	                       
        // Setup Materials
        ArrayList<Material> materials = new ArrayList<Material>();
        
        // Setup Geometric Crack Function
        HashMap<String, Double> parametersGCF = new HashMap<>();
        parametersGCF.put(WuXiCrackFunction.XI, 2.0);
        
        // Material setup for aggregates ================================================================================================================
        // Setup Energetic Degradation Function
        HashMap<String, Double> agregParametersEDF = new HashMap<>();
        agregParametersEDF.put(Concrete.F_T, aggregateMaterial.get("ft"));
        
        PhaseFieldMaterial particle = new PhaseFieldMaterial(aggregateMaterial.get("elasticity"), aggregateMaterial.get("poisson") ,
            aggregateMaterial.get("l0"), aggregateMaterial.get("gf"));
        GeometricCrackFunction particleGCF = new WuXiCrackFunction();
        EnergeticDegradationFunction particleEDF = new Wu2017LinearEnergeticFunction();
        
        particleGCF.setGeoCrackFuncValues(parametersGCF);
        particleEDF.setEnergDegFuncValues(agregParametersEDF);
        particle.setLabel(setup.getAgregateDegLabel());
        particle.setGeometricCrackFunction(particleGCF);
        particle.setEnergeticDegradationFunction(particleEDF);
        materials.add(particle);
        
        // Material setup for Mortar ====================================================================================================================
        // Setup Energetic Degradation Function

        HashMap<String, Double> matrixParametersEDF = new HashMap<>();
        matrixParametersEDF.put(Concrete.F_T, mortarMaterial.get("ft"));
        
        
        PhaseFieldMaterial matrix = new PhaseFieldMaterial(mortarMaterial.get("elasticity"), mortarMaterial.get("poisson") ,
            mortarMaterial.get("l0"), mortarMaterial.get("gf"));
        
        GeometricCrackFunction matrixGCF = new WuXiCrackFunction();
        EnergeticDegradationFunction matrixEDF = new Wu2017LinearEnergeticFunction();
        
        matrixGCF.setGeoCrackFuncValues(parametersGCF);
        matrixEDF.setEnergDegFuncValues(matrixParametersEDF);        
        matrix.setLabel(setup.getMatrixDegLabel());
        matrix.setGeometricCrackFunction(matrixGCF);
        matrix.setEnergeticDegradationFunction(matrixEDF);
        materials.add(matrix);
        
        setup.setMaterials(materials);
        
        // Material setup for Interfacial Transition Zone (ITZ) ====================================================================================================================
        // Setup Energetic Degradation Function
        
        HashMap<String, Double> itzParametersEDF = new HashMap<>();
        itzParametersEDF.put(Concrete.F_T, itzMaterial.get("ft"));
        
        
        PhaseFieldMaterial itz = new PhaseFieldMaterial(itzMaterial.get("elasticity"), itzMaterial.get("poisson") ,
            itzMaterial.get("l0"), itzMaterial.get("gf"));
        
        
        GeometricCrackFunction itzGCF = new WuXiCrackFunction();
        EnergeticDegradationFunction itzEDF = new Wu2017LinearEnergeticFunction();
        
        itzGCF.setGeoCrackFuncValues(parametersGCF);
        itzEDF.setEnergDegFuncValues(itzParametersEDF);        
        itz.setLabel(setup.getItzDegLabel());
        itz.setGeometricCrackFunction(itzGCF);
        itz.setEnergeticDegradationFunction(itzEDF);
        materials.add(itz);
        
        setup.setMaterials(materials);
        
        // Degeneration setup ===========================================================================================================================
        
        ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
        PhaseFieldPrescribedDegeneration dg_particle = new PhaseFieldPrescribedDegeneration();
        PhaseFieldPrescribedDegeneration dg_matrix = new PhaseFieldPrescribedDegeneration();
        PhaseFieldPrescribedDegeneration dg_itz = new PhaseFieldPrescribedDegeneration();
        
        // Aggregations
        dg_particle.setOriginalLabel(setup.getAgregateDegLabel());
        dg_particle.setMaterial(particle);
        degenerations.add(dg_particle);
        
        // Mortar
        dg_matrix.setOriginalLabel(setup.getMatrixDegLabel());
        dg_matrix.setMaterial(matrix);
        degenerations.add(dg_matrix);
        
        // Interfacial Transition Zone (ITZ)
        dg_itz.setOriginalLabel(setup.getItzDegLabel());
        dg_itz.setMaterial(itz);
        degenerations.add(dg_itz);
      
        setup.setDegenerations(degenerations);
               
        //Mesh Setup ====================================================================================================================================
        String name = "4_point_shearing_test_R0" + ".xml";
        String file = path +  name;
        String path_geo = "C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\pf_ml\\4_point_shearing_test\\4_point_shearing_test_R0.geo";
        ModelManager manager = new ModelManager(path_geo, setup);
        
        manager.setInsaneMaterialList(materials);
        manager.setInsaneDegenerationList(degenerations);    
        generateFEMModel(manager);
        persistEVRModel(manager, file); 
        
        
        
        
        long startTime = System.currentTimeMillis();
        runAsCsv(path, name);

        // Capture the end time
        long endTime = System.currentTimeMillis();

        // Calculate the elapsed time in milliseconds
        long elapsedTime = endTime - startTime;

        // Convert milliseconds to seconds, minutes, and hours
        long elapsedSeconds = elapsedTime / 1000;
        long hours = elapsedSeconds / 3600;
        long minutes = (elapsedSeconds % 3600) / 60;
        long seconds = elapsedSeconds % 60;

        // Print the elapsed time
        System.out.printf("Elapsed time: %d hours, %d minutes, %d seconds%n", hours, minutes, seconds);
        
	    System.exit(0);
	}
	
	  public static void runAsCsv(String parentPath, String name) {
		    
		    String path = parentPath + name;
		    
		    final long startTimeAnalysis = System.currentTimeMillis();

		    PersistenceAsXml persistance = new PersistenceAsCsv();
		    int i = name.lastIndexOf('.');
		    name = name.substring(0, i);
		    
		    try {
		      persistance.setPath(parentPath);
		      persistance.setFileName(name);
		      persistance.fillInsaneFromFile(path);

		    } catch (Exception e) {
		      e.printStackTrace();
		    }

		    Assembler a = Assembler.AssemblerFactory.createInstance(persistance.getModel(), persistance.getSolution().getSolverType(), persistance.getSolution().getClass().getSimpleName());
		    
		    persistance.setId("Main");
		    persistance.init();
		    a.setModel(persistance.getModel());
		    persistance.getModel().addObserver(persistance);
		    persistance.getSolution().setAssembler(a);
		    Iterator<LoadCombination> it = persistance.getModel().getLoadCombinationsList().iterator();
		    ((PersistenceAsCsv) persistance).initVtkWriter();
		    while (it.hasNext()) {
		      LoadCombination loadCombination = it.next();
		      persistance.getSolution().setLoadCombination(loadCombination);
		      try {
		        persistance.getSolution().execute();
		        
		        long endTimeAnalysis = System.currentTimeMillis();
		        System.out.println("Total time of the analysis:");
		        System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");
		      } catch (Exception e) {
		        e.printStackTrace();
		      }
		    }

		  
		  }
		  
		  public static void generateFEMModel(ModelManager manager) {
			  
		    manager.createMshFile();
		    manager.fillGmshModel();
		    manager.fillInsaneModel();
		  };
		    
		  public static void persistEVRModel(ModelManager manager, String file) {
		    
		    PersistenceAsXml persistance = new PersistenceAsXml();
		    persistance.setModel(manager.getInsaneModel());
		    
		    persistance.setSolution(manager.getSolution());
		    persistance.init();
		    persistance.fillFileFromModelInputData();
		    persistance.serializeTreeIntoXmlDocument(file);
		    
		  };
}
