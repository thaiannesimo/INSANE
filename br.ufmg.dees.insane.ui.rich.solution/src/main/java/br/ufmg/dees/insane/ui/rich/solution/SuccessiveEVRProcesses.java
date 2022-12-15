package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.geometry.particlegenerator.Particle;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.Wu2017LinearEnergeticFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.WuXiCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.parser.gmeshToXml.InsaneModel;
import br.ufmg.dees.insane.parser.gmeshToXml.ModelManager;
import br.ufmg.dees.insane.parser.gmeshToXml.SetUpXMLFile;
import br.ufmg.dees.insane.parser.gmeshToXml.XmlWritter;
import br.ufmg.dees.insane.parser.gmeshfilegenerator.GmeshFileGenerator;
import br.ufmg.dees.insane.parser.parserRVE.RVE;
import br.ufmg.dees.insane.persistence.GmeshFileToXml;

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
    
    // TODO Auto-generated method stub
    
    String path = "C:\\Users\\saull\\Desktop\\Aquivos de Teste\\";
    String resultFile = "C:\\Users\\saull\\Desktop\\Aquivos de Teste\\Cabeçalho.xml";
    
    SetUpXMLFile setup = new SetUpXMLFile();
    setup.setPath(resultFile);
    setup.setAgregateDegLabel("Aggregate");
    setup.setMatrixDegLabel("Matrix");
    
    GmeshFileToXml handlerFile = new GmeshFileToXml();
    handlerFile.setSetup(setup);
    handlerFile.init();
    
    // Configuração do modelo numerico
    setup.setSolution("PhaseFieldStaticEquilibriumPath");
    setup.setStepClass("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver");
    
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
    l0 = 2;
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
    
    // Configuração dos EVRs
    int sizeFator = 5;
    double minAggregateSize = 2.36;
    double maxAggregateSize = 4.75;
    
    double specimenSize = maxAggregateSize*sizeFator;

    double fullerExp = 0.7909;
    double particleFraction = 0.30;

    double distributionFactor = 0.05;
    String particleType = ParticleGenerator.CIRCULAR;
    String distributionType = ParticleGenerator.CONTINUOUS;
    
    RVE rve = new RVE(specimenSize, minAggregateSize, maxAggregateSize, fullerExp, particleFraction,
      distributionFactor, particleType, distributionType);
    
    //ajuste da malha
    
    String path_geo = path+"test_ssc2.geo";
    String path_info = path + "setup.xml-info";
    double[] p = {1.0, 1.5e-4};
    GmeshFileGenerator.generateGmeshFile(rve, setup,path_geo, GmeshFileGenerator.SIGMA_X, p);
    
    ModelManager manager = new ModelManager(path_geo, path_info);
    
    manager.createMshFile();
    manager.fillGmshModel();
    manager.getInsaneModel().setDegenerations(degenerations);
    manager.fillInsaneModel();
    InsaneModel model =  manager.getInsaneModel();
    
    
    setup.setModelInsane(model);
    handlerFile.fillInsaneXmlHeader();
    
    
    XmlWritter writter = new XmlWritter(manager.getInfoFilePath(), manager.getInsaneModel());
    writter.writeXml();
    
    System.out.println("L0 = " + rve.getCharacteristicSpacingBetweenAggregates());
    
    
    
    // Lsta de Distribuição dos Grãos
    //LinkedList<double[]> distrib= new LinkedList<double[]>();
    
    // Blank workbook
    //XSSFWorkbook workbook = new XSSFWorkbook();
    // Creating a blank Excel sheet
    //XSSFSheet sheet = workbook.createSheet("EVR");
    //int cellnum = -1;
    
    //for (int i = 0; i < 5; i++) {
      //RVE rve = new RVE(specimenSize, minAggregateSize, maxAggregateSize, fullerExp, particleFraction,
          //distributionFactor, particleType, distributionType);
      
      //distrib.add(rve.getDistributionOfSpacesBetweenParticles());
      
      //};
      
      //persistEVRStatistics(distrib, path +"Statistica.xlsx");

    
    //RVE rve = new RVE(specimenSize, minAggregateSize, maxAggregateSize, fullerExp, particleFraction,
    //    distributionFactor, particleType, distributionType);
    
    //path = path+"test_ssc2.geo";
    //double[] p = {-1.0, 1.5e-4};
    //GmeshFileGenerator.generateGmeshFile(rve, path, GmeshFileGenerator.SIGMA_X, p);
    
    //ModelManager manager = new ModelManager(path);
    //manager.createMshFile();
    //manager.fillGmshModel();
    //manager.fillInsaneModel();
    
    //XmlWritter writter = new XmlWritter(manager.getInfoFilePath(), manager.getInsaneModel());
    //writter.writeXml();

    };
    
  public static void persistEVRStatistics(LinkedList<double[]> distrib, String path) {
      
    // Blank workbook
    XSSFWorkbook workbook = new XSSFWorkbook();

    // Creating a blank Excel sheet
    XSSFSheet sheet = workbook.createSheet("EVR");

    // Creating an empty TreeMap of string and Object][]
    // type
    Map<String,  ArrayList> data = new TreeMap<String,  ArrayList>();
    int cont = 0;
    int end = 0;
    int rownum = 0;
    
    while (end < distrib.size()) {
      
      ArrayList<Double> s = new ArrayList<Double>();
      
      for (double[] d : distrib) {
        
        if (cont < d.length) {
          s.add(d[cont]);
        } else {
          s.add(null);
          end += 1;
        }
      }
      data.put(Integer.toString(cont+1),s);
      cont+=1;
    }
    

      // Iterating over data and writing it to sheet
      Set<String> keyset = data.keySet();

      rownum = 0;

      for (String key : keyset) {

          // Creating a new row in the sheet
          Row row = sheet.createRow(rownum++);

          ArrayList objArr = data.get(key);

          int cellnum = 0;

          for (Object obj : objArr) {

              // This line creates a cell in the next
              //  column of that row
              Cell cell = row.createCell(cellnum++);

              if (obj instanceof String)
                  cell.setCellValue((String)obj);

              else if (obj instanceof Double)
                  cell.setCellValue((Double)obj);
          }
      }

      // Try block to check for exceptions
      try {

          // Writing the workbook
          FileOutputStream out = new FileOutputStream(
              new File(path));
          workbook.write(out);

          // Closing file output connections
          out.close();

          // Console message for successful execution of
          // program
          System.out.println(
              path + " written successfully on disk.");
      }

      // Catch block to handle exceptions
      catch (Exception e) {

          // Display exceptions along with line number
          // using printStackTrace() method
          e.printStackTrace();
      }
    };
  }


