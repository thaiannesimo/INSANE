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

import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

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
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * This Class starts the solver in case of non-synchronized process.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class SolverClass implements Runnable {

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
  public SolverClass(Interface parent, PersistenceAsXml p) {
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
      p.setId("Main");
      p.init();
      p.getModel().addObserver(p);
      if (isSynchSolver) {
        p.addObserver(syncSolverManager);
      }
      SimulationManager am = p.getAnalysisManager();
      am.solve();

      //Iterator<LoadCombination> it = p.getModel().getLoadCombinationsList().iterator();

      //while (it.hasNext()) {
        //LoadCombination loadCombination = it.next();
        //p.getSolution().setLoadCombination(loadCombination);

        // applying penalty method (only in GFemModel)
//        if ((p.getModel() instanceof GFemModel)
//            && (!((GFemModel) a.getModel()).getRestraintCombinationsList().isEmpty())) {
//          Iterator<ValueCombination> ite = ((GFemModel) a.getModel()).getRestraintCombinationsList().iterator();
//          ValueCombination restraintCombination = ite.next();
//          p.getSolution().setRestraintCombination(restraintCombination);
//        }

      //}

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
