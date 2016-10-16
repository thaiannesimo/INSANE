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
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.awt.Toolkit;
import java.util.Iterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This Class starts the solver in case of non-synchronized process.
 * 
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro, Carlos Belem
 * @since 13/01/2010
 */
public class SolverClassJOGL implements Runnable {
  private FemModel model;
  private boolean isXml = true;
  private boolean isBinObj = true;
  private final Interface parent;

  /**
   * The constructor of this class.
   * 
   * @param parent interface.
   * @param model femmodel.
   */
  public SolverClassJOGL(Interface parent, FemModel model) {
    this.parent = parent;
    this.model = model;
  }

  /**
   * Runs the solver.
   */
  public void run() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.solution.langpack.UiRichSolution",
        parent.getCurrentLocale());
    try {
      Thread.sleep(500);
      Assembler a = new FemAssembler();

      a.setModel(model);

      Iterator<LoadCombination> it = model.getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        a.assignInitialState();
        // LoadCombination loadCombination = it.next();
        // PersistenceAsXML p = new PersistenceAsXML();
        // p.getSolution().setLoadCombination(loadCombination);
        // p.getSolution().execute();
      }

    } catch (Exception e) {
      Toolkit.getDefaultToolkit().beep();
      JOptionPane.showMessageDialog(null, bundle.getString("gmException") + "\n" + e.getClass(),
          bundle.getString("gmError"), JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * The method returns the isBinObj.
   * 
   * @return Returns The isBinObj.
   */
  public boolean isBinObj() {
    return isBinObj;
  }

  /**
   * The method sets the field isBinObj from the parameter isBinObj.
   * 
   * @param isBinObj The isBinObj to set.
   */
  public void setBinObj(boolean isBinObj) {
    this.isBinObj = isBinObj;
  }

  /**
   * The method returns the isXML.
   * 
   * @return Returns The isXML.
   */
  public boolean isXml() {
    return isXml;
  }

  /**
   * The method sets the field isXML from the parameter isXML.
   * 
   * @param isXml The isXML to set.
   */
  public void setXml(boolean isXml) {
    this.isXml = isXml;
  }

}
