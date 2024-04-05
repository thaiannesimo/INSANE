package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.PersistenceTxtFile;
import br.ufmg.dees.insane.persistence.PersistenceXyzPlotFile;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.ui.rich.solution.observers.ElementErosionObserver;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This Class starts the solver in case of non-synchronized process for Monte Carlo
 * 
 * @author Matheus Moreno Fortes
 * @since 02/10/2023
 */
public class SolverClassMonteCarlo extends SolverClass {

  /**
   * Constructor method.
   * 
   * @param parent The parent interface
   * @param p PersistenceAsXML
   */
  public SolverClassMonteCarlo(Interface parent, PersistenceAsXml persistence) {
    this.setParent(parent);
    this.setPersistence(persistence);
  }

  /**
   * Runs the solver.
   */
  public void run() {
    PersistenceAsXml p = this.getPersistence();
    Interface parent = this.getParent();
    ResourceBundle bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());
    try {

      //for (int m = 1; m < p.getSolution().getNumberSamples() + 1; m++) {

      int cont = 1;
      while (cont <= p.getSolution().getNumberSamples()) {
        
      
        // creating new persistence for new processing

        PersistenceAsXml pMonteCarlo = new PersistenceAsXml();

        String savePath = p.getPath();
        String saveName = p.getFileName();

        String aux3 = Integer.toString(cont);
        String aux4 = saveName.concat("-MonteCarlo-" + aux3);

        pMonteCarlo.setPath(savePath);
        pMonteCarlo.setSubPath(aux4);
        pMonteCarlo.setFileName(aux4);
        pMonteCarlo.fillInsaneFromFile(pMonteCarlo.getPath() + File.separator + saveName.concat(".xml"));

        // normal solver class now on
        Assembler a = Assembler.AssemblerFactory.createInstance(pMonteCarlo.getModel(), pMonteCarlo.getSolution().getSolverType(), pMonteCarlo.getSolution().getClass().getSimpleName());

        pMonteCarlo.setId("Main");
        pMonteCarlo.init();
        a.setModel(pMonteCarlo.getModel());
        pMonteCarlo.getModel().addObserver(pMonteCarlo);
        pMonteCarlo.getSolution().setAssembler(a);

        ElementErosionObserver eeObserver = new ElementErosionObserver();
        pMonteCarlo.getSolution().addObserver(eeObserver);

        PersistenceTxtFile pTxt = new PersistenceTxtFile();
        pTxt.setPath(pMonteCarlo.getPath());
        pTxt.setFileName(pMonteCarlo.getFileName());
        pTxt.setModel(pMonteCarlo.getModel());
        pTxt.getModel().addObserver(pTxt);
        pTxt.setSolution(pMonteCarlo.getSolution());
        
        
        
        PersistenceXyzPlotFile pXyPlot = new PersistenceXyzPlotFile();
        pXyPlot.setPath(pMonteCarlo.getPath());
        pXyPlot.setFileName(pMonteCarlo.getFileName());
        pXyPlot.setModel(pMonteCarlo.getModel());
        pXyPlot.getModel().addObserver(pXyPlot);
        pXyPlot.setSolution(pMonteCarlo.getSolution());

        Iterator<LoadCombination> it = pMonteCarlo.getModel().getLoadCombinationsList().iterator();
        
        while (it.hasNext()) {
          LoadCombination loadCombination = it.next();
          pMonteCarlo.getSolution().setLoadCombination(loadCombination);

          // applying penalty method (only in GFemModel)
          if ((pMonteCarlo.getModel() instanceof GFemModel) && (!((GFemModel) a.getModel()).getRestraintCombinationsList().isEmpty())) {
            Iterator<ValueCombination> ite = ((GFemModel) a.getModel()).getRestraintCombinationsList().iterator();
            ValueCombination restraintCombination = ite.next();
            pMonteCarlo.getSolution().setRestraintCombination(restraintCombination);
          }

          try {
            pMonteCarlo.getSolution().execute();
            pXyPlot.fileLoadFactorVsDisplacementFootXYPlot();
            
            int currentStep = ((StaticEquilibriumPath) pMonteCarlo.getSolution()).getCurrentStep();
            int numMaxStep = ((StaticEquilibriumPath) pMonteCarlo.getSolution()).getNumMaxSteps();
            if ((currentStep-1) == numMaxStep) {
              cont++;
            }
            
          } catch (Exception e) {
            e.printStackTrace();
          }
        }

      }

    } catch (Exception e) {
      Toolkit.getDefaultToolkit().beep();
      JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(), bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
    }
  }

}
