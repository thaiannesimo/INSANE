package br.ufmg.dees.insane.ui.rich.solution;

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


public class SuccessiveEVRProcesses {

  
  public static void main(String[] args) throws SQLException {
    
    // Caminho do banco de dados. Alterar apenas o texto apos jdbc:sqlite:
    String url = "jdbc:sqlite:C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\interface_test\\ITZ\\study_1\\numerical simulation\\testAlgoritmo.db";
    
    // caminho dos arquivos a serem executados
    String path = "C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\interface_test\\ITZ\\study_1\\numerical simulation\\teste_algor";
    
    /**
     * ========================================================================================================
     * Tests setup - User
     * ========================================================================================================
    */
    
    HashMap<String, Double> mortarMaterial = new HashMap<>();
    
    // Mortar Material
    mortarMaterial.put("ft", 3.48);
    mortarMaterial.put("elasticity", 21876.0);
    mortarMaterial.put("poisson", 0.18);
    mortarMaterial.put("gf", 0.018);
    
    // Aggregate Material
    HashMap<String, Double> aggregateMaterial = new HashMap<>();
    aggregateMaterial.put("ft", 16.0);
    aggregateMaterial.put("elasticity", 100000.0);
    aggregateMaterial.put("poisson", 0.2);
    aggregateMaterial.put("gf", 0.13);
    
    // Interfacial Transition Zone (ITZ) Material
    HashMap<String, Double> itzMaterial = new HashMap<>();
    itzMaterial.put("ft", 2.00);
    itzMaterial.put("elasticity", 17500.8);
    itzMaterial.put("poisson", 0.2);
    itzMaterial.put("gf", 0.0118);
    
    // MEF model setup
    String typeTest = GmeshFileGenerator.SIGMA_X;
    SetUpXMLFile setup = new SetUpXMLFile();

    setup.setNumMaxSteps(1000);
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
    setup.setLoadFactor(2.5e-5);
    setup.setNodeLoad(1.0);
    
    // Setup of the granulometric curve of the aggregates 
    double distributionFactor = .2;
    Random rand = new Random(); 
    
    double[] particleFractions = {0.35};
    double[] evrSizeFactorList = {2.5};
    int numberTestPerFraction = 15;
    
    //String class_cg = "NBRbI";
    //,"NBRbI","NBRcI", "NBRdI", "NBReI"
    
    String[] classCgList = {"NBRbI"};
    
    //Double particleFraction = 0.30;
    //ArrayList<Double> sieves = getSieves(class_cg);
    //ArrayList<Double> passingPercentage = getPassingPercentage (class_cg);    
    
    /**
     * ========================================================================================================
     * Tests processing
     * ========================================================================================================
     */
    for (double evrSizeFactor: evrSizeFactorList) {
      for (String class_cg :classCgList) {
        for (Double particleFractionBase :particleFractions) {
        
          Double particleFraction = particleFractionBase + round(rand.nextDouble()*0.05, 4)*0;
          ArrayList<Double> sieves = getSieves(class_cg);
          ArrayList<Double> passingPercentage = getPassingPercentage (class_cg);
        
          for (int i = 0; i < numberTestPerFraction; i++) {
            
               
            // EVR setup=====================================================================================================================================
            double beta = passingPercentage.get(0) - passingPercentage.get(1);
            int sizeFator = (int) Math.ceil(Math.sqrt(Math.PI*0.25/(particleFraction*beta)));
            double maxAggregateSize = sieves.get(0);
            double specimenSize = round(maxAggregateSize*sizeFator, 4);
    
            RVE rve = new RVE(specimenSize, evrSizeFactor,true, sieves, passingPercentage,
            		particleFraction, distributionFactor, ParticleGenerator.CIRCULAR);
            
            double l0_matrix = rve.getCharacteristicSpacingBetweenAggregates();
            
            aggregateMaterial.put("l0", l0_matrix);
            mortarMaterial.put("l0", l0_matrix);
            itzMaterial.put("l0",rve.getItzThickness()/4);
            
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
                   
            // Persisting test information ==================================================================================================================
            SQLiteManager.createEvrExperimentsDB(url);
            SQLiteManager.fillGradingCurveOfAggregateTable(url, class_cg, rve.getMaxAggregateSize(),rve.getMinAggregateSize());
            SQLiteManager.fillDistributionAggregatesTable(url, rve.getSampleParticleList(), "sample");
            SQLiteManager.fillDistributionAggregatesTable(url, rve.getParticleList(), "evr");
            SQLiteManager.fillSpacingDistributionTable(url, rve.getSpCurve(), "sample");
            SQLiteManager.fillSpacingDistributionTable(url,               rve.getSpEVR(), "evr");
            SQLiteManager.insertEVRExperiment(url, specimenSize, rve.getEvr_size(), rve.getEvr_xcg(),rve.getEvr_yxg(),typeTest, mortarMaterial,
                aggregateMaterial, particleFraction, rve.getParticleFraction());
    
            //Mesh Setup ====================================================================================================================================
            rve.setItzThickness(rve.getMaxAggregateSizeEVR()*0.2);
            String name = SQLiteManager.getLastValue(url, "evr_tests", "id") + ".xml";
            String file = path +  name;
            String path_geo = path +  SQLiteManager.getLastValue(url, "evr_tests", "id") + ".geo";
            GmeshFileGenerator generateGmeshFile = new GmeshFileGenerator(rve, setup, path_geo);
            generateGmeshFile.generateGmeshFile();
           //ModelManager manager = new ModelManager(path_geo, setup);
            
            //manager.setInsaneMaterialList(materials);
            //manager.setInsaneDegenerationList(degenerations);    
            //generateFEMModel(manager);
            //persistEVRModel(manager, file);
            //runAsCsv(path, name);
          }    
        }
      }
    }
    System.exit(0);
  };
    
    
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
  	  sieves.add(31.5); 
        sieves.add(19.0); 
        sieves.add(12.5);        
        sieves.add(9.5);
        break;
    case "NBRdI":
  	  sieves.add(50.0); 
        sieves.add(37.5); 
    	  sieves.add(31.5); 
        sieves.add(19.0);
        break;
    case "NBReI":
  	  sieves.add(75.0);
    	  sieves.add(63.0);
    	  sieves.add(50.0); 
        sieves.add(37.5); 
     	  sieves.add(31.5);  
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
  	  passingPercentage.add(1.00);
        passingPercentage.add(0.95);
        passingPercentage.add(0.35);    
        passingPercentage.add(0.08); 
        passingPercentage.add(0.05);
        break;
    case "NBRdI":
  	  	passingPercentage.add(1.00);
        passingPercentage.add(0.95);
        passingPercentage.add(0.25);    
        passingPercentage.add(0.13); 
        passingPercentage.add(0.05);
        break;
    case "NBReI":
  	  passingPercentage.add(1.00);
        passingPercentage.add(0.95);
        passingPercentage.add(0.25);    
        passingPercentage.add(0.10); 
        passingPercentage.add(0.05);
        break;
  }
  return passingPercentage;
}

  /**
   * Function to round values of a double or float.
   * 
   * @param value The value to be rounded.
   * @param place The number of decimals.
   *
   * @return rounded value
   */
  private static double round(double value, int places) {
    
    if (places < 0) throw new IllegalArgumentException();
    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }


}