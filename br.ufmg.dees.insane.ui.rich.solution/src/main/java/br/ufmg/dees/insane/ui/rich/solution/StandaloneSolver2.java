package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.MesostructureModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;

public class StandaloneSolver2 {
  
  private static boolean isSynchSolver;
  private static SynchronizedSolverManager syncSolverManager;

  /**
   * Constructor method.
   * 
   * @param p PersistenceAsXML
   */
  public StandaloneSolver2(PersistenceAsXml p) {
    syncSolverManager = new SynchronizedSolverManager();
  }

  /**
   * Runs the solver.
   * 
   * @param args 
   */
  public static void main(String[] args) {

    // Getting input file
    String path = "/home/users/insane/humberto/Documents/Insane/MesostrucureModel/";
    String name = "novoTeste.xml";
    String fileName = path + name;

    // Setting file to persistence
    PersistenceAsXml p = new PersistenceAsXml();
    String aux = fileName.replace(".xml", "");
    p.setPath(".");
    p.setSubPath(aux);
    p.setFileName(aux);

    // Filling Insane from file
    try {
      p.fillInsaneFromFile(fileName);
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Solving
    try {
      Assembler a = null;      
      if (((MesostructureModel) p.getModel()).getNumericalModel() instanceof FemModel) {
        a = new FemAssembler();
      }
      
      p.setId("Main");
      p.init();
      
      if (p.getModel() instanceof MesostructureModel) {
        ((MesostructureModel) p.getModel()).initDataManager();
        ((MesostructureModel) p.getModel()).setupNumericalModel();
        a.setModel(((MesostructureModel) p.getModel()).getNumericalModel());
        ((MesostructureModel) p.getModel()).getNumericalModel().addObserver(p);
        
      } else { // original
        a.setModel(p.getModel());
        p.getModel().addObserver(p);
      }    
      
      if (isSynchSolver) {
        p.addObserver(syncSolverManager);
      }
      
      p.getSolution().setAssembler(a);
   
      try {
        p.getSolution().execute();
      } catch (Exception e) {
        e.printStackTrace();
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * .
   * @return true or false
   */
  public boolean isSynchSolver() {
    return isSynchSolver;
  }

  /**
   * .
   * @param isSynchSolver true or false
   */
  public void setSynchSolver(boolean isSynchSolver) {
    StandaloneSolver2.isSynchSolver = isSynchSolver;
  }

}

