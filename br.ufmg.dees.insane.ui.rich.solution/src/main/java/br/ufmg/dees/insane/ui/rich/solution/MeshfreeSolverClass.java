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
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearMeshfree;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DiscreteModelPersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.awt.Toolkit;
import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * Solver class for meshfree problems.
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class MeshfreeSolverClass implements Runnable {

  private final Interface parent;
  private boolean isSynchSolver;
  private SynchronizedSolverManager syncSolverManager;
  private final DiscreteModelPersistenceAsXml dmP;

  /**
   * Constructor.
   * @param parent parent interface.
   * @param dmP persistence.
   */
  public MeshfreeSolverClass(Interface parent, DiscreteModelPersistenceAsXml dmP) {
    this.parent = parent;
    this.syncSolverManager = new SynchronizedSolverManager();
    this.dmP = dmP;  
  }

  @Override
  public void run() {
    
    System.out.println("----------------------------------------------------");
    System.out.println("Total time of processing.");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    ResourceBundle bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());

    try {

      //Initialization of the assembler
      Assembler a = null;
      if (this.dmP.getDiscreteModel() instanceof CoupledSmoothedPimMeshfreeFemModel) {
        if (this.dmP.getDiscreteModel().getProblemDriver() instanceof PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad) {
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse();
          } else {
            a = new PhaseFieldCoupledSmoothedMeshfreeFemAssembler();
          }
        } else if (this.dmP.getDiscreteModel().getProblemDriver() instanceof PhaseFieldPhysicallyNonLinearSmoothedPim) {
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse();
          } else {
            a = new PhaseFieldCoupledSmoothedMeshfreeFemAssembler();
          }
        } else {        
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new CoupledSmoothedMeshfreeFemAssemblerSparse();
          } else {
            a = new CoupledSmoothedMeshfreeFemAssembler();
          }         
        }       
      } else if (this.dmP.getDiscreteModel() instanceof SmoothedPimMeshfreeModel) {
        if (this.dmP.getDiscreteModel().getProblemDriver() instanceof PhaseFieldPhysicallyNonLinearSmoothedPim) {
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new PhaseFieldSmoothedMeshfreeAssemblerSparse();
          } else {
            a = new PhaseFieldSmoothedMeshfreeAssembler();
          }
        } else {
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new SmoothedMeshfreeAssemblerSparse();
          } else {
            a = new SmoothedMeshfreeAssembler();
          }          
        }
      } else if (this.dmP.getDiscreteModel() instanceof CoupledMeshfreeFemModel) {
        if (dmP.getSolution().getSolverType().getIndex() == 200) {
          a = new CoupledMeshfreeFemAssemblerSparse();
        } else {
          a = new CoupledMeshfreeFemAssembler();
        }
      } else if (this.dmP.getDiscreteModel() instanceof MeshfreeModel) {
        if (this.dmP.getDiscreteModel().getProblemDriver() instanceof PhaseFieldPhysicallyNonLinearMeshfree) {
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new PhaseFieldMeshfreeAssemblerSparse();
          } else {
            a = new PhaseFieldMeshfreeAssembler();
          }
        } else {
          if (dmP.getSolution().getSolverType().getIndex() == 200) {
            a = new MeshfreeAssemblerSparse();
          } else {
            a = new MeshfreeAssembler();
          }          
        }
      }

      dmP.setId("Main");
      dmP.init();
      a.setModel(dmP.getDiscreteModel());
      dmP.getDiscreteModel().addObserver(dmP);
      if (isSynchSolver) {
        dmP.addObserver(syncSolverManager);
      }
      dmP.getSolution().setAssembler(a);

      Iterator<LoadCombination> it = dmP.getDiscreteModel().getLoadCombinationsList().iterator();

      while (it.hasNext()) {
        LoadCombination loadCombination = it.next();
        dmP.getSolution().setLoadCombination(loadCombination);

        try {
          dmP.getSolution().execute();
        } catch (Exception e) {
          e.printStackTrace();
        }
      }

    } catch (Exception e) {
      Toolkit.getDefaultToolkit().beep();
      JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(),
          bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
    }
    
    long endTimeTot = System.currentTimeMillis();
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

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
