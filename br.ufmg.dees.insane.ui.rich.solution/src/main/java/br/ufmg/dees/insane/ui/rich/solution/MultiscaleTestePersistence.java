package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.simulationmanager.MultiscaleSimulationManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;

import java.io.File;

import org.apache.axiom.om.OMElement;

public class MultiscaleTestePersistence {
  
  protected static OMElement elementRoot;

  static final String MICROSCALE_PATH = "C:\\Users\\eduar\\OneDrive\\Documentos\\AnalysisNovo\\Multiscale2\\Microscale_FD.xml";
  static final String MACROSCALE_PATH = "C:\\Users\\eduar\\OneDrive\\Documentos\\AnalysisNovo\\Multiscale2\\Macroscale_FD.xml";

  public static void main(String[] args) throws Exception {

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
      
      Model microModel = getMicroscaleModel();
      
      SinglePhysicsMultiscaleSetuper setuper = sm.getSetuper();
      
      sm.setUp();
      
      setuper.setMicroscaleModels(sm.getDataManager(), microModel);
      
      sm.solveCombinations();

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

  }

  private static Model getMicroscaleModel() throws Exception {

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

    return p.getModel();

  }

}