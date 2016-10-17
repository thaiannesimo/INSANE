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
public class ExitCommand implements Command {
  private InsaneInternalInterface parent;

  /**
   * The constructor.
   * 
   * @param parent The JFrame parent.
   */
  public ExitCommand(InsaneInternalInterface parent) {
    this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep",
        parent.getLocale());

    Object[] options = { "Exit without saving", "No" };
    int result = JOptionPane.showOptionDialog(null,
        "Your changes will be lost if you don't save them. Do you wish to proceed?",
        bundle.getString("cmdExitGeoFrameTitle"), JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null, options,
        null);
    if (result == JOptionPane.YES_OPTION) {
      System.exit(0);
    } else if (result == JOptionPane.NO_OPTION) {
      parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    }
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
}
