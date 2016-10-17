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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;
import javax.swing.WindowConstants;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 January 2009
 * @see gui.command.Command
 */
public class ExitAndSaveCommand implements Command {
  private InsaneInternalInterface parent;
  private String extension;
  private Thread threadSave;
  private Thread threadExit;

  /**
   * The constructor.
   * 
   * @param parent The JFrame parent.
   * @param extension The interface's extension.
   */
  public ExitAndSaveCommand(InsaneInternalInterface parent, String extension) {
    this.parent = parent;
    this.extension = extension;
  }

  /** {@inheritDoc} */
  public void execute() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        parent.getLocale());
    int result = JOptionPane.showConfirmDialog(null, bundle.getString("cmdExitGeoFrameMessage"),
        bundle.getString("cmdExitGeoFrameTitle"), JOptionPane.YES_NO_CANCEL_OPTION);
    if (result == JOptionPane.YES_OPTION) {
      SaveXmlCommand saveFile = new SaveXmlCommand(parent, extension);
      try {
        saveFile.execute2();
      } catch (Exception e) {
        System.exit(0);
      }

      // saveAsFile.execute();
      threadSave = new Thread(saveFile);
      threadSave.start();
      Exit exit = new Exit();
      System.out.println(threadSave.isAlive() + " exit1");
      // while (threadSave.isAlive()) {
      // System.out.println(threadSave.isAlive() + " exit2");
      // }

      // try {
      //
      // } catch (InterruptedException e) {
      // // TODO Auto-generated catch block
      // e.printStackTrace();
      // }

      // exit.notify();
      exit.execute();

      //
      threadExit = new Thread(exit);
      try {
        threadSave.join();
        threadExit.start();
      } catch (InterruptedException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      // System.exit(0);
    } else if (result == JOptionPane.NO_OPTION) {
      System.exit(0);

    } else if (result == JOptionPane.CANCEL_OPTION) {
      parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    }

    // synchronized (saveCompleted) {

    // System.exit(0);

    // System.out.println(saveCompleted);
    // System.out.println("To no exit");
    // saveCompleted = saveFile
    // .getP()
    // .isSaveCompleted();
    // while (!saveCompleted) {
    // saveCompleted = saveFile.getP().isSaveCompleted();
    // System.out.println(saveCompleted);
    // }

    // }
  }

  /**
   * Impossible to undo.
   */
  public void undo() {
    // TODO Auto-generated method stub

  }

  /**
   * Impossible to redo.
   */
  public void redo() {
    // TODO Auto-generated method stub

  }

  class Exit implements Runnable {

    public void execute() {
      System.exit(0);

      // try {
      // wait();
      // } catch (InterruptedException e) {
      // // TODO Auto-generated catch block
      // e.printStackTrace();
      // }
      //
    }

    public void run() {
      // TODO Auto-generated method stub
      // System.exit(0);
      // try {
      //// System.out.println(thread.isAlive());
      //// Thread.yield();
      //// System.out.println(threadSave.isAlive());
      // } catch (InterruptedException e) {
      // // TODO Auto-generated catch block
      // e.printStackTrace();
      // }

    }

  }

}
