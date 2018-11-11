/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.GFemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.HpCloudAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSkyline;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssemblerSparce;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.GlobalLocalNonLinearCohesive;
import br.ufmg.dees.insane.solution.GlobalLocalNonLinearNew;
import br.ufmg.dees.insane.solution.GlobalLocalNonLinearGlobal;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This Class starts the solver in case of non-synchronized process.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class SolverClass implements Runnable {

  private final PersistenceAsXML p;
  private final Interface parent;
  private boolean isSynchSolver;
  private SynchronizedSolverManager syncSolverManager;

  /**
   * Constructor method.
   * 
   * @param parent The parent interface
   * @param p PersistenceAsXML
   */
  public SolverClass(Interface parent, PersistenceAsXML p) {
    this.parent = parent;
    this.p = p;
    syncSolverManager = new SynchronizedSolverManager();
  }

  /**
   * Runs the solver.
   */
  public void run() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.solution.langpack.UiRichSolution",
        parent.getCurrentLocale());
    try {
      Assembler a = null;
      ArrayList<Assembler> al = new ArrayList<Assembler>();
      if (p.getModel() instanceof XFemModel) {
        a = new XFemAssembler();
      } else if (p.getModel() instanceof NonLocalFemModel) {
        if (p.getSolution().getSolverType() == 200) {
          a = new NonLocalFemAssemblerSparce();
        } else {
          a = new NonLocalFemAssembler();
        }
      } else if (p.getModel() instanceof GFemModel) {
        if (p.getSolution() instanceof GlobalLocal) {
          if (((GlobalLocal) p.getSolution()).getGlobalSolverType() == 200 || ((GlobalLocal) p.getSolution()).getGlobalSolverType() == 201
              || ((GlobalLocal) p.getSolution()).getLocalSolverType() == 200 || ((GlobalLocal) p.getSolution()).getLocalSolverType() == 201
              || ((GlobalLocal) p.getSolution()).getGlobalLocalSolverType() == 200
              || ((GlobalLocal) p.getSolution()).getGlobalLocalSolverType() == 201) {
            a = new GFemAssemblerSparse();
          } else {
            a = new GFemAssembler();
          }
        } else {
          if (p.getSolution().getSolverType() == 100) {
            a = new GFemAssemblerFlameMatrix();
          } else if (p.getSolution().getSolverType() == 9) {
            a = new GFemAssemblerSkyline();
          } else if (p.getSolution().getSolverType() == 200 || p.getSolution().getSolverType() == 201) {
            a = new GFemAssemblerSparse();
          } else {
            a = new GFemAssembler();
          }
        }
      } else if (p.getModel() instanceof HpCloudModel) {
        a = new HpCloudAssembler();
      } else if (p.getModel() instanceof MfreeModel) {
        if (p.getSolution().getSolverType() == 9) {
          a = new MfreeAssemblerSkyline();
        } else if (p.getSolution().getSolverType() == 100) {
          a = new MfreeAssemblerFlameMatrix();
        } else if (p.getSolution().getSolverType() == 200) {
          a = new MfreeAssemblerSparse();
        } else {
          a = new MfreeAssembler();
        }
      } else if (p.getModel() instanceof BemModel) {
        if (p.getSolution() instanceof BemSteadyState) {
          a = new BemExplicit();
        } else {
          a = new BemImplicit();
        }
      } else if (p.getModel() instanceof FemModel) {
        if (p.getSolution().getSolverType() == 9) {
          a = new FemAssemblerSkyline();
        } else if (p.getSolution().getSolverType() == 100) {
          a = new FemAssemblerFlameMatrix();
        } else if (p.getSolution().getSolverType() == 200) {
          a = new FemAssemblerSparse();
        } else {
          a = new FemAssembler();
        }
      }

      p.setId("Main");
      p.init();
      a.setModel(p.getModel());
      p.getModel().addObserver(p);
      if (isSynchSolver) {
        p.addObserver(syncSolverManager);
      }
      p.getSolution().setAssembler(a);

      // Reading Local Models from file (local models files may be located at
      // the same folder where Global Model is located)
      // Local Models are: Global model name + "local name read at global model
      // file "
      if (p.getSolution() instanceof GlobalLocal) {

        // directory where is located the global Model
        String globalPath = ((GlobalLocal) p.getSolution()).getGlobalPath();
        String s = globalPath.replace(".xml", "");

        for (int i = 0; i < ((GlobalLocal) p.getSolution()).getLocalPath().size(); i++) {
          String currentLocalPath = s + ((GlobalLocal) p.getSolution()).getLocalPath().get(i) + ".xml";

          File file = new File(currentLocalPath);

          PersistenceAsXML pl = new PersistenceAsXML();
          pl.setId("local");
          pl.setPath(p.getPath());
          pl.setSubPath(p.getSubPath());
          String aux2 = file.getName().replace(".xml", "");
          pl.setFileName(aux2);
          pl.fillInsaneFromFile(currentLocalPath);

          Assembler currentLocalAssembler;

          if (pl.getModel() instanceof XFemModel) {
            currentLocalAssembler = new XFemAssembler();
          } else if (pl.getModel() instanceof NonLocalFemModel) {
            currentLocalAssembler = new NonLocalFemAssembler();
          } else if (pl.getModel() instanceof GFemModel) {
            if (((GlobalLocal) p.getSolution()).getLocalSolverType() == 200 || ((GlobalLocal) p.getSolution()).getLocalSolverType() == 201) {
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
          pl.getModel().setLabel(((GlobalLocal) p.getSolution()).getLocalPath().get(i));

          al.add(currentLocalAssembler);

          // adding load and restraint combination from local element
          Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();

          while (itl.hasNext()) {
            LoadCombination loadCombination = itl.next();
            ((GlobalLocal) p.getSolution()).addLoadCombinationList(loadCombination);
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
            ((GlobalLocal) p.getSolution()).addRestraintCombinationList(restraintCombination);
          }
          // finish adding load and restraint
        }
        ((GlobalLocal) p.getSolution()).setLocalAssemblerList(al);
      
      //For GlobalLocalNonLinear analysis
      } else if (p.getSolution() instanceof GlobalLocalNonLinearCohesive) {

        // directory where is located the global Model
        String globalPath = ((GlobalLocalNonLinearCohesive) p.getSolution()).getGlobalPath();
        String s = globalPath.replace(".xml", "");

        for (int i = 0; i < ((GlobalLocalNonLinearCohesive) p.getSolution()).getLocalPath().size(); i++) {
          String currentLocalPath = s + ((GlobalLocalNonLinearCohesive) p.getSolution()).getLocalPath().get(i) + ".xml";

          File file = new File(currentLocalPath);

          PersistenceAsXML pl = new PersistenceAsXML();
          pl.setId("local");
          pl.setPath(p.getPath());
          pl.setSubPath(p.getSubPath());
          String aux2 = file.getName().replace(".xml", "");
          pl.setFileName(aux2);
          pl.fillInsaneFromFile(currentLocalPath);

          Assembler currentLocalAssembler;

          if (pl.getModel() instanceof XFemModel) {
            currentLocalAssembler = new XFemAssembler();
          } else if (pl.getModel() instanceof NonLocalFemModel) {
            currentLocalAssembler = new NonLocalFemAssembler();
          } else if (pl.getModel() instanceof GFemModel) {
              currentLocalAssembler = new GFemAssembler();
          } else {
            currentLocalAssembler = new FemAssembler();
          }

          pl.init();
          currentLocalAssembler.setModel(pl.getModel());
          pl.getModel().addObserver(pl);

          // adding local name
          pl.getModel().setLabel(((GlobalLocalNonLinearCohesive) p.getSolution()).getLocalPath().get(i));

          al.add(currentLocalAssembler);

          // adding load and restraint combination from local element
          Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();

          while (itl.hasNext()) {
            LoadCombination loadCombination = itl.next();
            ((GlobalLocalNonLinearCohesive) p.getSolution()).addLoadCombinationList(loadCombination);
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
            ((GlobalLocalNonLinearCohesive) p.getSolution()).addRestraintCombinationList(restraintCombination);
          }
          // finish adding load and restraint
        }
        ((GlobalLocalNonLinearCohesive) p.getSolution()).setLocalAssemblerList(al);
        
      //For GlobalLocalNonLinearNew analysis - setembro de 2018
      } else if (p.getSolution() instanceof GlobalLocalNonLinearNew) {

            // directory where is located the global Model
            String globalPath = ((GlobalLocalNonLinearNew) p.getSolution()).getGlobalPath();
            String s = globalPath.replace(".xml", "");

            for (int i = 0; i < ((GlobalLocalNonLinearNew) p.getSolution()).getLocalPath().size(); i++) {
              String currentLocalPath = s + ((GlobalLocalNonLinearNew) p.getSolution()).getLocalPath().get(i) + ".xml";

              File file = new File(currentLocalPath);

              PersistenceAsXML pl = new PersistenceAsXML();
              pl.setId("local");
              pl.setPath(p.getPath());
              pl.setSubPath(p.getSubPath());
              String aux2 = file.getName().replace(".xml", "");
              pl.setFileName(aux2);
              pl.fillInsaneFromFile(currentLocalPath);

              Assembler currentLocalAssembler;

              if (pl.getModel() instanceof XFemModel) {
                currentLocalAssembler = new XFemAssembler();
              } else if (pl.getModel() instanceof NonLocalFemModel) {
                currentLocalAssembler = new NonLocalFemAssembler();
              } else if (pl.getModel() instanceof GFemModel) {
                  currentLocalAssembler = new GFemAssembler();
              } else if (pl.getModel() instanceof HpCloudModel) {
                currentLocalAssembler = new HpCloudAssembler();
              } else if (pl.getModel() instanceof MfreeModel) {
                  currentLocalAssembler = new MfreeAssembler();
              } else {
                currentLocalAssembler = new FemAssembler();
              }

              pl.init();
              currentLocalAssembler.setModel(pl.getModel());
              pl.getModel().addObserver(pl);

              // adding local name
              pl.getModel().setLabel(((GlobalLocalNonLinearNew) p.getSolution()).getLocalPath().get(i));

              al.add(currentLocalAssembler);

              // adding load and restraint combination from local element
              Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();

              while (itl.hasNext()) {
                LoadCombination loadCombination = itl.next();
                ((GlobalLocalNonLinearNew) p.getSolution()).addLoadCombinationList(loadCombination);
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
                ((GlobalLocalNonLinearNew) p.getSolution()).addRestraintCombinationList(restraintCombination);
              }
              // finish adding load and restraint
            }
            ((GlobalLocalNonLinearNew) p.getSolution()).setLocalAssemblerList(al);
            
          //For GlobalLocalNonLinearGlobal analysis
          
      } else if (p.getSolution() instanceof GlobalLocalNonLinearGlobal) {

        // directory where is located the global Model
        String globalPath = ((GlobalLocalNonLinearGlobal) p.getSolution()).getGlobalPath();
        String s = globalPath.replace(".xml", "");

        for (int i = 0; i < ((GlobalLocalNonLinearGlobal) p.getSolution()).getLocalPath().size(); i++) {
          String currentLocalPath = s + ((GlobalLocalNonLinearGlobal) p.getSolution()).getLocalPath().get(i) + ".xml";

          File file = new File(currentLocalPath);

          PersistenceAsXML pl = new PersistenceAsXML();
          pl.setId("local");
          pl.setPath(p.getPath());
          pl.setSubPath(p.getSubPath());
          String aux2 = file.getName().replace(".xml", "");
          pl.setFileName(aux2);
          pl.fillInsaneFromFile(currentLocalPath);

          Assembler currentLocalAssembler;

          if (pl.getModel() instanceof XFemModel) {
            currentLocalAssembler = new XFemAssembler();
          } else if (pl.getModel() instanceof NonLocalFemModel) {
            currentLocalAssembler = new NonLocalFemAssembler();
          } else if (pl.getModel() instanceof GFemModel) {
              currentLocalAssembler = new GFemAssembler();
          } else {
            currentLocalAssembler = new FemAssembler();
          }

          pl.init();
          currentLocalAssembler.setModel(pl.getModel());
          pl.getModel().addObserver(pl);

          // adding local name
          pl.getModel().setLabel(((GlobalLocalNonLinearGlobal) p.getSolution()).getLocalPath().get(i));

          al.add(currentLocalAssembler);

          // adding load and restraint combination from local element
          Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();

          while (itl.hasNext()) {
            LoadCombination loadCombination = itl.next();
            ((GlobalLocalNonLinearGlobal) p.getSolution()).addLoadCombinationList(loadCombination);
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
            ((GlobalLocalNonLinearGlobal) p.getSolution()).addRestraintCombinationList(restraintCombination);
          }
          // finish adding load and restraint
        }
        ((GlobalLocalNonLinearGlobal) p.getSolution()).setLocalAssemblerList(al);
      }

      Iterator<LoadCombination> it = p.getModel().getLoadCombinationsList().iterator();

      while (it.hasNext()) {
        LoadCombination loadCombination = it.next();
        p.getSolution().setLoadCombination(loadCombination);

        // applying penalty method (only in GFemModel)
        if ((p.getModel() instanceof GFemModel)
            && (!((GFemModel) a.getModel()).getRestraintCombinationsList().isEmpty())) {
          Iterator<ValueCombination> ite = ((GFemModel) a.getModel()).getRestraintCombinationsList().iterator();
          ValueCombination restraintCombination = ite.next();
          p.getSolution().setRestraintCombination(restraintCombination);
        }

        try {
          p.getSolution().execute();
        } catch (Exception e) {
          e.printStackTrace();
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