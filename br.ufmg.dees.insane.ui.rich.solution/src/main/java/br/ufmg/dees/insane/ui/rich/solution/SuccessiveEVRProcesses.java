package br.ufmg.dees.insane.ui.rich.solution;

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
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.SQLiteManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;


public class SuccessiveEVRProcesses {

  
  public static void main(String[] args) throws SQLException {
    
    // Endereço do banco de dados. Alterar apenas o texto após jdbc:sqlite:
    String url = "jdbc:sqlite:C:\\Users\\saull\\Desktop\\ExperimentesTableJulio.db";
    
    // Endereço dos arquivos a serem executados
    String path = "C:\\Users\\saull\\Desktop\\Aquivos de Teste\\";
    
    /**
     * ========================================================================================================
     * Tests setup - User
     * ========================================================================================================
     */
    HashMap<String, Double> mortarMaterial = new HashMap<>();
    
    mortarMaterial.put("ft", 3.78);
    mortarMaterial.put("elasticity", 3.78);
    mortarMaterial.put("poisson", 0.18);
    mortarMaterial.put("gf", 0.018);
    
    HashMap<String, Double> aggregateMaterial = new HashMap<>();
    aggregateMaterial.put("ft", 16.0);
    aggregateMaterial.put("elasticity", 100000.0);
    aggregateMaterial.put("poisson", 0.2);
    aggregateMaterial.put("gf", 0.13);
    
    
    // MEF model setup
    String typeTest = GmeshFileGenerator.SIGMA_X;
    SetUpXMLFile setup = new SetUpXMLFile();
    
    setup.setProblemDriver("PhaseFieldPhysicallyNonLinear");
    setup.setGlobalAnalysisModel("PlaneStressPhaseFieldStaggeredSolver");
    setup.setAgregateDegLabel("Aggregate");
    setup.setMatrixDegLabel("Matrix");
    setup.setSolution("PhaseFieldStaticEquilibriumPath");
    setup.setStepClass("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver");
    setup.setAnalysisModel("PlaneStressPhaseFieldStaggeredSolver");
    setup.setConstitutiveModel("StgPfIsotropicConstModel");
    setup.setLoadFactor(1.3e-4);
    setup.setNodeLoad(1.0);
    
    // Setup of the granulometric curve of the aggregates 
    double distributionFactor = 0.2;
    
    double[] particleFractions = {0.30};
    int numberTestPerFraction = 1;
    String class_cg = "NBRbI";
    
    ArrayList<Double> sieves = getSieves(class_cg);
    ArrayList<Double> passingPercentage = getPassingPercentage (class_cg);    
    
    /**
     * ========================================================================================================
     * Tests processing
     * ========================================================================================================
     */
    for (Double particleFraction :particleFractions) {
      for (int i = 0; i < numberTestPerFraction; i++) {
        
        // Setup persistence XML
       // setup.setPath(resultFile);

        // EVR setup.
        double beta = passingPercentage.get(0) - passingPercentage.get(1);
        int sizeFator = (int) Math.ceil(Math.sqrt(Math.PI*0.25/(particleFraction*beta)));
        double maxAggregateSize = sieves.get(0);
        double specimenSize = maxAggregateSize*sizeFator;  
        RVE rve = new RVE(specimenSize, sieves, passingPercentage, particleFraction, distributionFactor, ParticleGenerator.CIRCULAR);
        double l0_matrix = rve.getCharacteristicSpacingBetweenAggregates();
        aggregateMaterial.put("l0", rve.getMinAggregateSize()*0.1);
        mortarMaterial.put("l0", l0_matrix);
        
        // Setup Materials
        ArrayList<Material> materials = new ArrayList<Material>();
        
        // Setup Geometric Crack Function
        HashMap<String, Double> parametersGCF = new HashMap<>();
        parametersGCF.put(WuXiCrackFunction.XI, 2.0);
        
        // Material setup for aggregates====================================================================================================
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
        
        // Material setup for aggregates====================================================================================================
        
        // Material setup for Mortar========================================================================================================
        
        // Setup Energetic Degradation Function
        HashMap<String, Double> matrixParametersEDF = new HashMap<>();
        matrixParametersEDF.put(Concrete.F_T, mortarMaterial.get("ft"));
        
        mortarMaterial.put("l0", l0_matrix);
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
        
        // Degeneration setup=================================================================================================================
        ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
        PhaseFieldPrescribedDegeneration dg_particle = new PhaseFieldPrescribedDegeneration();
        PhaseFieldPrescribedDegeneration dg_matrix = new PhaseFieldPrescribedDegeneration();
        
        // Aggregations
        dg_particle.setOriginalLabel(setup.getAgregateDegLabel());
        dg_particle.setMaterial(particle);
        degenerations.add(dg_particle);
        
        // Mortar
        dg_matrix.setOriginalLabel(setup.getMatrixDegLabel());
        dg_matrix.setMaterial(matrix);
        degenerations.add(dg_matrix);
      
        setup.setDegenerations(degenerations);
               
        // Persisting test information======================================================================================================
        SQLiteManager.createEvrExperimentsDB(url);
        SQLiteManager.fillGradingCurveOfAggregateTable(url, class_cg, rve.getMaxAggregateSize(),rve.getMinAggregateSize());
        SQLiteManager.fillDistributionAggregatesTable(url, rve.getParticleList());
        SQLiteManager.fillSpacingDistributionTable(url, rve.getSp());
        SQLiteManager.insertEVRExperiment(url, typeTest, mortarMaterial, mortarMaterial, particleFraction);
        
        //Mesh Setup ========================================================================================================================

        String file = path +  SQLiteManager.getLastValue(url, "evr_tests", "id") + ".xml";
        String path_geo = path +  SQLiteManager.getLastValue(url, "evr_tests", "id") + ".geo";
        GmeshFileGenerator.generateGmeshFile(rve, setup, path_geo, typeTest);
        ModelManager manager = new ModelManager(path_geo, setup);
        
        manager.setInsaneMaterialList(materials);
        manager.setInsaneDegenerationList(degenerations);    
        generateFEMModel(manager);
        persistEVRModel(manager, file);
      }    
    }
  };
    
    
    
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
  
  public static ArrayList<Double> getSieves(String gradingCurve) {
    
    ArrayList<Double> sieves = new ArrayList<Double>();
    //75.0, 63.0, 50.0, 37.5, 31.5, 25.0, 19.0, 12.5, 9.5, 6.3, 
    //4.75, 2.36, 1.18, 0.60, 0.30, 0.15
    
    switch (gradingCurve) {
      case "NBRaI":
        sieves.add(12.5);        
        sieves.add(9.5);
        sieves.add(6.3);
        sieves.add(4.75);
        sieves.add(2.36); 
        
        break;
      case "NBRbI":
        sieves.add(25.0); 
        sieves.add(19.0); 
        sieves.add(12.5);        
        sieves.add(9.5);
        sieves.add(6.3);
        sieves.add(4.75);
        
        break;
      case "NBRcI":
        
        break;
      case "NBRdI":
        
        break;
      case "NBReI":
        
        break;
    }
    return sieves;
  }
  
  public static ArrayList<Double> getPassingPercentage (String gradingCurve) {
    
    ArrayList<Double> passingPercentage = new ArrayList<Double>();
    
    switch (gradingCurve) {
      
      case "NBRaI":
        passingPercentage.add(1.00);
        passingPercentage.add(0.98);
        passingPercentage.add(0.60);  
        passingPercentage.add(0.20);  
        passingPercentage.add(0.05);  
        break;
        
      case "NBRbI":
        passingPercentage.add(1.00);
        passingPercentage.add(0.98);
        passingPercentage.add(0.60);  
        passingPercentage.add(0.20);  
        passingPercentage.add(0.08); 
        passingPercentage.add(0.05);
        break;
      case "NBRcI":
        
        break;
      case "NBRdI":
        
        break;
      case "NBReI":
        
        break;
    }
    return passingPercentage;
  }

  
}