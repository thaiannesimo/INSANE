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

package br.ufmg.dees.insane.ui.rich.solution.view;

import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.GlobalLocalNonLinearNew;
import br.ufmg.dees.insane.solution.ModalVibration;

import java.util.ResourceBundle;

/**
 * This Class starts the console writer in case of non-synchronized process.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class ShowConsoleWriter implements Runnable {
  private final PersistenceAsXml p;
  private final Interface parent;
  private InsaneStepConsoleWriter console;
  private Thread currentThread;

  /**
   * Constructor method.
   * 
   * @param parent Parent frame
   * @param p PersistenceAsXML
   */
  public ShowConsoleWriter(Interface parent, PersistenceAsXml p) {
    this.p = p;
    this.parent = parent;
    this.console = new InsaneStepConsoleWriter(parent);
  }

  /**
   * Runs class.
   */
  public void run() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.solution.langpack.UiRichSolution",
        parent.getCurrentLocale());
    try {
      console.setLocationRelativeTo(parent);
      // parent.addInternalFrame(console);
      console.validate();
      console.setVisible(true);
      if ((this.p.getSolution() instanceof EquilibriumPath) || (this.p.getSolution() instanceof ModalVibration)) {
        this.p.getSolution().addObserver(console);
      } else if ((this.p.getSolution() instanceof GlobalLocal) || (this.p.getSolution() instanceof GlobalLocalNonLinearNew)) {
        this.p.getSolution().addObserver(console);
      } else {
        this.p.getModel().addObserver(console);
      }
      console.setCurrentThread(currentThread);
      console.toFront();

    } catch (Exception e) {
      System.out.println(bundle.getString("gmThreadError") + " Show Console Writer");
    }
  }

  /**
   * .
   * @return the console
   */
  public InsaneStepConsoleWriter getConsole() {
    return console;
  }

  /**
   * .
   * @param console the console to set
   */
  public void setConsole(InsaneStepConsoleWriter console) {
    this.console = console;
  }

  /**
   * The method return the getCurrentThread.
   * 
   * @return the currentThread
   */
  public Thread getCurrentThread() {
    return currentThread;
  }

  /**
   * The method sets the Thread.
   * 
   * @param currentThread the currentThread to set
   */
  public void setCurrentThread(Thread currentThread) {
    this.currentThread = currentThread;
  }

}
