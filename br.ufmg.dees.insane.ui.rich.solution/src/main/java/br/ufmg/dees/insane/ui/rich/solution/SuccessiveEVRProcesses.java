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
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class SuccessiveEVRProcesses {

  
  public static void main(String[] args) {
    
    // Endereços
    String path = "C:\\Users\\saull\\Desktop\\Aquivos de Teste\\";
    String resultFile = "C:\\Users\\saull\\Desktop\\Aquivos de Teste\\Cabeçalho.xml";
    String path_geo = path+"test_ssc2.geo";
    String file = path +"teste_05_01_23.xml";
    
    // Configuração da curva de distribuição
    //double fullerExp = 0.7909;
    
    double particleFraction = 0.30;
    double distributionFactor = 0.05;
    
    ArrayList<Double> sieves = new ArrayList<Double>();
    ArrayList<Double> passingPercentage = new ArrayList<Double>();
    
    sieves.add(12.5);
    passingPercentage.add(1.00);
    
    sieves.add(9.5);
    passingPercentage.add(0.98);
    
    sieves.add(6.3);
    passingPercentage.add(0.60);  
    
    sieves.add(4.75);
    passingPercentage.add(0.20);  
    
    sieves.add(2.36);
    passingPercentage.add(0.05);  
    
    // Configuração dos EVRs
    double beta = passingPercentage.get(0) - passingPercentage.get(1);
    
    int sizeFator = (int) Math.ceil(Math.sqrt(Math.PI*0.25/(particleFraction*beta)));
    double maxAggregateSize = sieves.get(0);
    double specimenSize = maxAggregateSize*sizeFator;
    

    
    //Gera o EVR
    RVE rve = new RVE(specimenSize, sieves, passingPercentage, particleFraction, distributionFactor, ParticleGenerator.CIRCULAR);
    
    double l0_matrix = rve.getCharacteristicSpacingBetweenAggregates();
    System.out.println(l0_matrix);
    
    // Configura o MOdelo MEF    
    SetUpXMLFile setup = new SetUpXMLFile();    
    setup.setPath(resultFile);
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

    // Definição dos materiais
    ArrayList<Material> materials = new ArrayList<Material>();
    HashMap<String, Double> parametersGCF = new HashMap<>();
    HashMap<String, Double> agregParametersEDF = new HashMap<>();
    HashMap<String, Double> matrixParametersEDF = new HashMap<>();
    
    // Configuração do Parâmetro GeometricCrackFunction
    parametersGCF.put(WuXiCrackFunction.XI, 2.0);
    
    // Configuração do Parâmetro EnergeticDegradationFunction
    agregParametersEDF.put(Concrete.F_T, 16.0);
    matrixParametersEDF.put(Concrete.F_T, 3.48);
    
    // Definição do material que representa o agregado
    double elasticity = 100000.0;
    double poisson = 0.2;
    double l0 = 18.75;
    double gf = 0.13;
    
    PhaseFieldMaterial particle = new PhaseFieldMaterial(elasticity, poisson, l0, gf);
    GeometricCrackFunction particleGCF = new WuXiCrackFunction();
    EnergeticDegradationFunction particleEDF = new Wu2017LinearEnergeticFunction();
    
    particleGCF.setGeoCrackFuncValues(parametersGCF);
    particleEDF.setEnergDegFuncValues(agregParametersEDF);
    
    particle.setLabel(setup.getAgregateDegLabel());
    particle.setGeometricCrackFunction(particleGCF);
    particle.setEnergeticDegradationFunction(particleEDF);
    materials.add(particle);
    
    // definição do material que representa a Matriz
    elasticity = 21876.0;
    poisson = 0.18;
    l0 = l0_matrix;
    gf = 0.018;
    
    PhaseFieldMaterial matrix = new PhaseFieldMaterial(elasticity, poisson, l0, gf);
    GeometricCrackFunction matrixGCF = new WuXiCrackFunction();
    EnergeticDegradationFunction matrixEDF = new Wu2017LinearEnergeticFunction();
    
    matrixGCF.setGeoCrackFuncValues(parametersGCF);
    matrixEDF.setEnergDegFuncValues(matrixParametersEDF);
    
    
    matrix.setLabel(setup.getMatrixDegLabel());
    matrix.setGeometricCrackFunction(matrixGCF);
    matrix.setEnergeticDegradationFunction(matrixEDF);
    materials.add(matrix);
    
    setup.setMaterials(materials);
    
    // Definição das degenerações
    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    PhaseFieldPrescribedDegeneration dg_particle = new PhaseFieldPrescribedDegeneration();
    PhaseFieldPrescribedDegeneration dg_matrix = new PhaseFieldPrescribedDegeneration();
    
    dg_particle.setOriginalLabel(setup.getAgregateDegLabel());
    dg_particle.setMaterial(particle);
    
    dg_matrix.setOriginalLabel(setup.getMatrixDegLabel());
    dg_matrix.setMaterial(matrix);
    
    degenerations.add(dg_particle);
    degenerations.add(dg_matrix);
  
    setup.setDegenerations(degenerations);
       
    //ajuste da malha

    GmeshFileGenerator.generateGmeshFile(rve, setup, path_geo, GmeshFileGenerator.SIGMA_X);
    ModelManager manager = new ModelManager(path_geo, setup);
    
    manager.setInsaneMaterialList(materials);
    manager.setInsaneDegenerationList(degenerations);    
    generateFEMModel(manager);
    persistEVRModel(manager, file);
    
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

  
}