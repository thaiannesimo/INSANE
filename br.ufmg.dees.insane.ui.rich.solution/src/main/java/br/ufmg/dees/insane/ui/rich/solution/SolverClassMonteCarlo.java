package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.ui.rich.solution.observers.ElementErosionObserver;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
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

  private final PersistenceAsXml p;
  private final Interface parent;
  private boolean isSynchSolver;
  private SynchronizedSolverManager syncSolverManager;

  /**
   * Constructor method.
   * 
   * @param parent The parent interface
   * @param p PersistenceAsXML
   */
  public SolverClassMonteCarlo(Interface parent, PersistenceAsXml p) {
	super(parent, p);
    this.parent = parent;
    this.p = p;
    syncSolverManager = new SynchronizedSolverManager();
  }

  /**
   * Runs the solver.
   */
  public void run() {
    ResourceBundle bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());
    try {
    	
      
      for(int m = 1;m<p.getSolution().getNumberProcessMonteCarlo()+1;m++) {
    	  
    	  // creating new persistence for new processing
    	  
          PersistenceAsXml pMonteCarlo = new PersistenceAsXml();
          
          String savePath = p.getPath();
          String saveName = p.getFileName();
          
          String aux3 = Integer.toString(m);
          String aux4 = saveName.concat(" - MonteCarlo - " + aux3);
          
          pMonteCarlo.setPath(savePath);
          pMonteCarlo.setSubPath(aux4);
          pMonteCarlo.setFileName(aux4);
          pMonteCarlo.fillInsaneFromFile(pMonteCarlo.getPath() + File.separator + saveName.concat(".xml"));
          
          //normal solver class now on
      	
          Assembler a = Assembler.AssemblerFactory.createInstance(pMonteCarlo.getModel(), pMonteCarlo.getSolution().getSolverType(), pMonteCarlo.getSolution().getClass().getSimpleName());
          
          ArrayList<Assembler> al = new ArrayList<Assembler>();

          pMonteCarlo.setId("Main");
          pMonteCarlo.init();
          a.setModel(pMonteCarlo.getModel());
          pMonteCarlo.getModel().addObserver(pMonteCarlo);
          if (isSynchSolver) {
        	  pMonteCarlo.addObserver(syncSolverManager);
          }
          pMonteCarlo.getSolution().setAssembler(a);

          
          ElementErosionObserver eeObserver = new ElementErosionObserver();
          pMonteCarlo.getSolution().addObserver(eeObserver);
          
          
          
          // Reading Local Models from file (local models files may be located at
          // the same folder where Global Model is located)
          // Local Models are: Global model name + "local name read at global model
          // file "
          if (pMonteCarlo.getSolution() instanceof GlobalLocal) {

            // directory where is located the global Model
            String globalPath = ((GlobalLocal) pMonteCarlo.getSolution()).getGlobalPath();
            String s = globalPath.replace(".xml", "");

            for (int i = 0; i < ((GlobalLocal) pMonteCarlo.getSolution()).getLocalPath().size(); i++) {
              String currentLocalPath = s + ((GlobalLocal) pMonteCarlo.getSolution()).getLocalPath().get(i) + ".xml";

              File file = new File(currentLocalPath);

              PersistenceAsXml pl = new PersistenceAsXml();
              pl.setId("local");
              pl.setPath(pMonteCarlo.getPath());
              pl.setSubPath(pMonteCarlo.getSubPath());
              String aux2 = file.getName().replace(".xml", "");
              pl.setFileName(aux2);
              pl.fillInsaneFromFile(currentLocalPath);

              Assembler currentLocalAssembler;

              if (pl.getModel() instanceof XFemModel) {
                currentLocalAssembler = new XFemAssembler();
              } else if (pl.getModel() instanceof NonLocalFemModel) {
                currentLocalAssembler = new NonLocalFemAssembler();
              } else if (pl.getModel() instanceof GFemModel) {
                if (pMonteCarlo.getSolution().getLocalSolverType().equals(SolverType.SuiteSparse) || pMonteCarlo.getSolution().getLocalSolverType().equals(SolverType.BabuskaSuiteSparse)) {
                  currentLocalAssembler = new GFemAssemblerSparse();
                } else {
                  currentLocalAssembler = new GFemAssembler();
                }
              } else {
                currentLocalAssembler = new FemAssembler();
              }

              pl.init();
              currentLocalAssembler.setModel(pl.getModel());
              pl.getModel().addObserver(pl);

              // adding local name
              pl.getModel().setLabel(((GlobalLocal) pMonteCarlo.getSolution()).getLocalPath().get(i));

              al.add(currentLocalAssembler);

              // adding load and restraint combination from local element
              Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();

              while (itl.hasNext()) {
                LoadCombination loadCombination = itl.next();
                ((GlobalLocal) pMonteCarlo.getSolution()).addLoadCombinationList(loadCombination);
                Iterator<ValueCombination> ite;
                ValueCombination restraintCombination;

                // adding restraints (related with penalty method)
                if ((pl.getModel() instanceof GFemModel)
                    && (!((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().isEmpty())) {
                  ite = ((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().iterator();
                  restraintCombination = ite.next();
                } else {
                  restraintCombination = null;
                }
                ((GlobalLocal) pMonteCarlo.getSolution()).addRestraintCombinationList(restraintCombination);
              }
              // finish adding load and restraint
            }
            ((GlobalLocal) pMonteCarlo.getSolution()).setLocalAssemblerList(al);
          }

          Iterator<LoadCombination> it = pMonteCarlo.getModel().getLoadCombinationsList().iterator();

          while (it.hasNext()) {
            LoadCombination loadCombination = it.next();
            pMonteCarlo.getSolution().setLoadCombination(loadCombination);

            // applying penalty method (only in GFemModel)
            if ((pMonteCarlo.getModel() instanceof GFemModel)
                && (!((GFemModel) a.getModel()).getRestraintCombinationsList().isEmpty())) {
              Iterator<ValueCombination> ite = ((GFemModel) a.getModel()).getRestraintCombinationsList().iterator();
              ValueCombination restraintCombination = ite.next();
              pMonteCarlo.getSolution().setRestraintCombination(restraintCombination);
            }

            try {
            	pMonteCarlo.getSolution().execute();
            } catch (Exception e) {
              e.printStackTrace();
            }
          }

          
      }
    } catch (Exception e) {
      Toolkit.getDefaultToolkit().beep();
      JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(),
          bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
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
    this.isSynchSolver = isSynchSolver;
  }

}
