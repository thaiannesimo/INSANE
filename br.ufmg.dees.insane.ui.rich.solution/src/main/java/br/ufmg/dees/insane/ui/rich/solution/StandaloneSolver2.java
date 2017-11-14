package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.RandomDegenerationPitangueiraModel;
import br.ufmg.dees.insane.model.mesostructuremodel.RandomParticleDistributionModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.File;
import java.util.Iterator;

public class StandaloneSolver2 {

  /**
   * A standalone solver (don't use the User Interface) for multiple runs.
   * 
   */
  public static void main(String[] args) {

    System.out.println("START!");
    long startTime = System.currentTimeMillis();

    // Multiple runs
    int runs = 1;
    for (int i = 1; i <= runs; i++) {
      long startTimeRun = System.currentTimeMillis();
      // Getting input file
      // String path = "/home/users/insane/humberto/Documents/Insane/MesostrucureModel";
      String path = "C:\\Users\\humbe_000\\Documents\\01_Mestrado_Doutorado\\01_UFMG\\04_INSANE\\01_Testes\\Mesostructure\\multiplos";
      String name = "multiplo-" + i;
      String fileName = path + File.separator + name + ".xml";

      // Setting file to persistence
      PersistenceAsXml p = new PersistenceAsXml();
      String aux = fileName.replace(".xml", "");
      p.setPath(path);
      p.setSubPath(name);
      p.setFileName(name);

      // Filling Insane from file
      try {
        p.fillInsaneFromFile(fileName);
      } catch (Exception e) {
        e.printStackTrace();
      }

      // Solving
      try {
        Assembler a = null;
        if (p.getModel() instanceof FemModel
            || ((RandomParticleDistributionModel) p.getModel()).getNumericalModel() instanceof FemModel) {
          a = new FemAssembler();
        }

        // Initializing persistence; conversation between assembler, model and solution
        p.setId("Main");
        p.init();

        if (p.getModel() instanceof RandomParticleDistributionModel) {
          ((RandomParticleDistributionModel) p.getModel()).initDataManager();
          // ((RandomParticleDistributionModel) p.getModel()).setupNumericalModel();
          ((RandomParticleDistributionModel) p.getModel()).mirror();
          a.setModel(((RandomParticleDistributionModel) p.getModel()).getNumericalModel());
          ((RandomParticleDistributionModel) p.getModel()).getNumericalModel().addObserver(p);

        } else { // original
          a.setModel(p.getModel());
          p.getModel().addObserver(p);
        }

        p.getSolution().setAssembler(a);

        // chamar setuper aqui (após o setAssembler->assembler.init->model.init->elem.init (cria degenearacoes)
        // Setting up the numerical model
        // RandomParticleDistributionModel
        if (p.isRandomParticleModel) {
          ((RandomParticleDistributionModel) p.getModel()).setUpNumericalModel();
        }
        // RandomDegenerationModel
        if (p.getModel() instanceof RandomDegenerationPitangueiraModel) {
          ((RandomDegenerationPitangueiraModel) p.getModel()).setUp(p.getModel(), null, null);
        }
        
        // Setting loads
        Iterator<LoadCombination> it = p.getModel().getLoadCombinationsList().iterator();
        while (it.hasNext()) {
          LoadCombination loadCombination = it.next();
          p.getSolution().setLoadCombination(loadCombination);
        }

        // Executing solution
        try {
          p.getSolution().execute();
        } catch (Exception e) {
          e.printStackTrace();
        }
        long endTimeRun = System.currentTimeMillis();
        System.out.println("End run No_" + i + ": " + (endTimeRun - startTimeRun) + " ms");

      } catch (Exception e) {
        e.printStackTrace();
      }
      
    } // end for
    
    long endTime = System.currentTimeMillis();
    System.out.println("\nDONE! " + (endTime - startTime) + " ms");
    
  } // end main

} // end class
