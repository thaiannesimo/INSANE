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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DataModelPersistenceAsXml;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DiscreteModelPersistenceAsXml;

/**
 * Solver class for meshfree problems.
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class MeshfreeSolverClass implements Runnable {
  
  private final DataModelPersistenceAsXml p;
  private final Interface parent;
  private boolean isSynchSolver;
  private SynchronizedSolverManager syncSolverManager;
  private final DiscreteModelPersistenceAsXml dmP;

  /**
   * @param p
   * @param parent
   */
  public MeshfreeSolverClass(Interface parent, DataModelPersistenceAsXml p) {
    super();
    this.p = p;
    this.parent = parent;
    this.syncSolverManager = new SynchronizedSolverManager();
    this.dmP = new DiscreteModelPersistenceAsXml();
  }
  
  public MeshfreeSolverClass(Interface parent, DiscreteModelPersistenceAsXml dmP) {
    super();
    this.p = new DataModelPersistenceAsXml();
    this.parent = parent;
    this.syncSolverManager = new SynchronizedSolverManager();
    this.dmP = new DiscreteModelPersistenceAsXml();  
    }

  @Override
  public void run() {
    
    ResourceBundle bundle = ResourceBundle.getBundle("UiRichSolution", parent.getCurrentLocale());
    
    try {
      
      //Initialization of the assembler
      MeshfreeAssembler a = new MeshfreeAssembler();
      
      p.setId("Main");
      p.init();
      a.setModel(p.getModel());
      p.getModel().addObserver(p);
      if (isSynchSolver) {
        p.addObserver(syncSolverManager);
      }
      p.getSolution().setAssembler(a);
      
      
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
