package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.modeldatamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.MultiscaleSimulationManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.File;
import java.util.Iterator;

public class MultiscaleTestePersistence {

  static final String MICROSCALE_PATH = "C:\\temp\\Microscale.xml";
  static final String MACROSCALE_PATH = "C:\\temp\\Macroscale.xml";

  public static void main(String[] args) throws Exception {
    MultiscaleDataManager dataManager = new MultiscaleDataManager();
    MultiscaleSimulationManager simulationManager = new MultiscaleSimulationManager();
    simulationManager.setDataManager(dataManager);
    setMacroscaleModel(dataManager, simulationManager);
    setMicroscaleModels(dataManager);
    dataManager.init();
    simulationManager.init();
    simulationManager.execute();
    var a=0;
  }

  private static void setMacroscaleModel(MultiscaleDataManager dataManager, MultiscaleSimulationManager simulationManager) {

    PersistenceAsXml p = new PersistenceAsXml();

    // Getting input file
    File file = new File(MACROSCALE_PATH);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName());
    
    try {
      
      p.fillInsaneFromFile(MACROSCALE_PATH);
      Assembler a = Assembler.AssemblerFactory.createInstance(p.getModel(), p.getSolution().getSolverType(), p.getSolution().getClass().getSimpleName());
      p.setId("Main");
      p.init();
      a.setModel(p.getModel());
      p.getModel().addObserver(p);
      p.getSolution().setAssembler(a);
      
      LoadCombination lc = p.getModel().getLoadCombinationsList().get(0);
      p.getSolution().setLoadCombination(lc);
      
      dataManager.setModel(p.getModel());
      simulationManager.setMacroscaleSolution(p.getSolution());
      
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
    p.fillInsaneFromFile(MICROSCALE_PATH);
    
    Assembler a = Assembler.AssemblerFactory.createInstance(p.getModel(), p.getSolution().getSolverType(), p.getSolution().getClass().getSimpleName());
    a.setModel(p.getModel());
    p.init();
    p.getSolution().setAssembler(a);
    return p.getModel();

  }

  private static void setMicroscaleModels(MultiscaleDataManager dataManager) throws Exception {

    Model macroModel = dataManager.getModel();

    for (Element element : macroModel.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        Model microModel = getMicroscaleModel();
        String key = dg.getLabel();
        dataManager.setMicroscaleModel(key, microModel);
      }
    }

  }

}