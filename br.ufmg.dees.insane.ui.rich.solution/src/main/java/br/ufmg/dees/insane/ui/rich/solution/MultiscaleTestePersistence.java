package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.simulationmanager.MultiscaleSimulationManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.solution.Solution;

import java.io.File;

import org.apache.axiom.om.OMElement;

public class MultiscaleTestePersistence {
  
  protected static OMElement elementRoot;
  
  protected Solution microSolution;

  static final String MICROSCALE_PATH = "C:\\temp\\Microscale_FD.xml";
  static final String MACROSCALE_PATH = "C:\\temp\\Macroscale_FD.xml";

  public static void main(String[] args) throws Exception {
    
    MultiscaleTestePersistence multiscaleP = new MultiscaleTestePersistence();

    PersistenceAsXml p = new PersistenceAsXml();

    // Getting input file
    File file = new File(MACROSCALE_PATH);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName());

    try {

      p.fillInsaneFromFile(MACROSCALE_PATH);

      p.setId("Main");
      p.init();
      MultiscaleSimulationManager sm = (MultiscaleSimulationManager) p.getSimulationManager();
      sm.addObserver(p);
      
      Model microModel = multiscaleP.getMicroscaleModel();
      
      SinglePhysicsMultiscaleSetuper setuper = sm.getSetuper();
      
      sm.setUp();
      
      setuper.setMicroscaleModels(sm.getDataManager(), microModel);
      
      sm.setUpMicro(multiscaleP.microSolution);
      
      setuper.setInitialConstitutiveMatrix();
      
      sm.solveCombinations();

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

  }

  
  private Model getMicroscaleModel() throws Exception {

    PersistenceAsXml p = new PersistenceAsXml();

    // Getting input file
    File file = new File(MICROSCALE_PATH);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName());
    
    elementRoot = p.readXmlFile(MICROSCALE_PATH);
    p.setElementRoot(elementRoot);
    p.fillModelFromFile(MICROSCALE_PATH);
    p.fillSolutionFromFile(MICROSCALE_PATH);
    p.fillProblemDriverFromFile(MICROSCALE_PATH);
    p.fillGlobalAnalysisModelFromFile(MICROSCALE_PATH);
    p.fillNodesListFromFile(MICROSCALE_PATH);
    p.fillMaterialsListFromFile(MICROSCALE_PATH);
    p.fillDegenerationListFromFile(MICROSCALE_PATH);
    p.fillElementsListFromFile(MICROSCALE_PATH);

    this.microSolution = p.getSolution();

    return p.getModel();

  }

}