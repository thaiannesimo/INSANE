package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MultiscaleDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.simulationmanager.MultiscaleSimulationManager;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.solution.Solution;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;
import org.apache.commons.math3.util.Pair;

public class MultiscaleTestePersistence {

  protected static OMElement elementRoot;

//  private static String[] MICROSCALE_PATHS = new String[] { 
//      "C:\\temp\\test2\\Micro9BCSTol.xml", 
//  };
//  private static String MACROSCALE_PATH = "C:\\temp\\test2\\MacroBCSTolmasterdof.xml";
  
  private static String[] MICROSCALE_PATHS = new String[] { 
      "C:\\temp\\test0\\RVE1.xml", 
      "C:\\temp\\test0\\RVE2.xml",
      "C:\\temp\\test0\\RVE3.xml",
      "C:\\temp\\test0\\RVE4.xml",
      "C:\\temp\\test0\\RVE5.xml",
      "C:\\temp\\test0\\RVE6.xml",
      "C:\\temp\\test0\\RVE7.xml",
      "C:\\temp\\test0\\RVE8.xml",
      "C:\\temp\\test0\\RVE9.xml",
      "C:\\temp\\test0\\RVE10.xml",
      "C:\\temp\\test0\\RVE11.xml",
      "C:\\temp\\test0\\RVE12.xml",
      "C:\\temp\\test0\\RVE13.xml",
      "C:\\temp\\test0\\RVE14.xml",
      "C:\\temp\\test0\\RVE15.xml",
      "C:\\temp\\test0\\RVE16.xml",
//      "C:\\temp\\test0\\RVE1_2.xml", 
//      "C:\\temp\\test0\\RVE2_2.xml",
//      "C:\\temp\\test0\\RVE3_2.xml",
//      "C:\\temp\\test0\\RVE4_2.xml",
//      "C:\\temp\\test0\\RVE5_2.xml",
//      "C:\\temp\\test0\\RVE6_2.xml",
//      "C:\\temp\\test0\\RVE7_2.xml",
//      "C:\\temp\\test0\\RVE8_2.xml",
//      "C:\\temp\\test0\\RVE9_2.xml",
//      "C:\\temp\\test0\\RVE10_2.xml",
//      "C:\\temp\\test0\\RVE11_2.xml",
//      "C:\\temp\\test0\\RVE12_2.xml",
      };
  private static String MACROSCALE_PATH = "C:\\temp\\test0\\Macro.xml";

  public static void main(String[] args) throws Exception {
    SetPaths(args);
    final long startTimeAnalysis = System.currentTimeMillis();

    PersistenceAsCsv p = new PersistenceAsCsv();

    // Getting input file
    File file = new File(MACROSCALE_PATH);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName().replace(".xml", ""));

    try {

      p.fillInsaneFromFile(MACROSCALE_PATH);
      p.getModel().setLabel("MacroModel");
      p.setId("Main");
      p.init();
      MultiscaleSimulationManager sm = (MultiscaleSimulationManager) p.getSimulationManager();
      
      int nThreads = p.getNumberOfThreads(MACROSCALE_PATH);
      sm.setNumberOfThreads(nThreads);
      sm.addObserver(p);

      SinglePhysicsMultiscaleSetuper setuper = sm.getSetuper();
      sm.setUp();

      // HashMap<String,Model> microModels =
      // getMicroscaleModels(sm.getDataManager());
      // setuper.setMicroscaleModels(sm.getDataManager(), microModels);

      HashMap<String, String> modelPath = getModelPathMap();
      Pair<HashMap<String, Model>, HashMap<String, Solution>> microModelsSolutions = getMicroscaleModelsAndSolutions(sm.getDataManager(), modelPath, nThreads);
      setuper.setMicroscaleModels(sm.getDataManager(), microModelsSolutions.getFirst());
      setuper.setMicroscaleSolutions(sm, microModelsSolutions.getSecond());

      sm.setUpMicro();

      sm.solveCombinations();

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    final long endTimeAnalysis = System.currentTimeMillis();

    System.out.println("Total time of the analysis:");
    System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");

    System.exit(0);

  }

  private static Pair<Model, Solution> getMicroscaleModelAndSolution(String path) throws Exception {

    PersistenceAsXml p = new PersistenceAsXml();

    // Getting input file
    File file = new File(path);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName());

    elementRoot = p.readXmlFile(path);
    p.setElementRoot(elementRoot);
    p.fillModelFromFile(path);
    p.fillSolutionFromFile(path);
    p.fillProblemDriverFromFile(path);
    p.fillGlobalAnalysisModelFromFile(path);
    p.fillNodesListFromFile(path);
    p.fillMaterialsListFromFile(path);
    p.fillDegenerationListFromFile(path);
    p.fillElementsListFromFile(path);

    return new Pair<Model, Solution>(p.getModel(), p.getSolution());
  }

  private static Pair<HashMap<String, Model>, HashMap<String, Solution>> getMicroscaleModelsAndSolutions(MultiscaleDataManager dm, HashMap<String, String> modelPath, int nThreads) throws Exception {
    HashMap<String, Model> modelMap = new HashMap<String, Model>();
    HashMap<String, Solution> solutionMap = new HashMap<String, Solution>();
    
    for (Element e : dm.getModel().getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {
        String degenerationLabel = dg.getLabel();
        String modelLabel = ((MultiscaleDegeneration)dg).getModelLabel();
        System.out.println("Lendo micromodelo " + degenerationLabel);
        setMicroscaleModelsAndSolutionsInPair(degenerationLabel, modelLabel, dm, modelPath, modelMap, solutionMap);
      }
    }
    System.out.println("Micromodelos lidos");
    
    return new Pair<HashMap<String, Model>, HashMap<String, Solution>>(modelMap, solutionMap);
  }
  
  private static void setMicroscaleModelsAndSolutionsInPair(String degenerationLabel, String modelLabel, MultiscaleDataManager dm, HashMap<String, String> modelPath, HashMap<String, Model> modelMap, HashMap<String, Solution> solutionMap) throws Exception {
    String path = modelPath.get(modelLabel);
    Pair<Model, Solution> ms = getMicroscaleModelAndSolution(path);
    modelMap.put(degenerationLabel, ms.getFirst());
    solutionMap.put(degenerationLabel, ms.getSecond());
  }

  private static HashMap<String, String> getModelPathMap() {
    HashMap<String, String> map = new HashMap<String, String>();
    try {
      for (int i = 0; i < MICROSCALE_PATHS.length; i++) {
        String path = MICROSCALE_PATHS[i];
        PersistenceAsXml p = new PersistenceAsXml();
        OMElement xml = p.readXmlFile(path);
        
        String ns = xml.getNamespace().getNamespaceURI();
        OMElement modelElement = xml.getFirstChildWithName(new QName(ns, "Model"));
        
        String label = modelElement.getAttributeValue(new QName(null, "label"));
        
        map.put(label, path);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return map;
  }
  
  private static void SetPaths(String[] args) {
    System.out.println("args :" + String.join(",", args));
    if(args.length > 1) {
      MACROSCALE_PATH = args[0];
      MICROSCALE_PATHS = Arrays.copyOfRange(args, 1, args.length);
    }
    System.out.println("Macroscale file :" + MACROSCALE_PATH);
    System.out.println("Microscale files :" + String.join(",", MICROSCALE_PATHS));
  }

  // private static HashMap<String,Model>
  // getMicroscaleModels(MultiscaleDataManager dm) throws Exception {
  // HashMap<String,Model> map = new HashMap<String,Model>();
  // for(Element e : dm.getModel().getElementsList()) {
  // for(Degeneration dg : e.getDegenerations()) {
  // String label = dg.getLabel();
  // Model model = getMicroscaleModel();
  // map.put(label, model);
  // }
  // }
  // return map;
  // }
  //
  // private static Model getMicroscaleModel() throws Exception {
  //
  // PersistenceAsXml p = new PersistenceAsXml();
  //
  // // Getting input file
  // File file = new File(MICROSCALE_PATH);
  //
  // p.setPath(file.getParentFile().getAbsolutePath());
  // p.setFileName(file.getName());
  //
  // elementRoot = p.readXmlFile(MICROSCALE_PATH);
  // p.setElementRoot(elementRoot);
  // p.fillModelFromFile(MICROSCALE_PATH);
  // p.fillSolutionFromFile(MICROSCALE_PATH);
  // p.fillProblemDriverFromFile(MICROSCALE_PATH);
  // p.fillGlobalAnalysisModelFromFile(MICROSCALE_PATH);
  // p.fillNodesListFromFile(MICROSCALE_PATH);
  // p.fillMaterialsListFromFile(MICROSCALE_PATH);
  // p.fillDegenerationListFromFile(MICROSCALE_PATH);
  // p.fillElementsListFromFile(MICROSCALE_PATH);
  //
  // return p.getModel();
  // }

}