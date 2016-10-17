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

package br.ufmg.dees.insane.ui.rich.crosssection.view.command;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceDegeneration;

import java.awt.Dialog;

import javax.swing.JFileChooser;
import javax.swing.JFrame;

/**
 * This class is an implementation of the interface Command. It's unabled to
 * undo or redo. Its "execute" opens a stored model calling a file chooser to
 * get the file.
 * 
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 07/04/2007
 * @see gui.command.Command
 */
public class OpenCrossSectionCommand implements Command {

  private final InsaneInterface owner;
  private final JFileChooser fileChooser = new JFileChooser();
  private final ExtensionFileFilter filter = new ExtensionFileFilter("ipp", "INSANE-POSTP Files");
  private Dialog dlg;
  private JFrame frame;
  private boolean hasDialog = false;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public OpenCrossSectionCommand(InsaneInterface parent) {
    this.owner = parent;
    fileChooser.setFileFilter(filter);
    dlg = null;
  }

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   * @param dlg dialog.
   */
  public OpenCrossSectionCommand(InsaneInterface parent, Dialog dlg) {
    this.owner = parent;
    fileChooser.setFileFilter(filter);
    this.dlg = dlg;
  }

  /**
   * @param parent The InternalInterface
   * @param frame The frame that calls this command and will be closed
   */
  public OpenCrossSectionCommand(InsaneInterface parent, JFrame frame) {
    this.owner = parent;
    this.frame = frame;
    this.hasDialog = true;
  }

  /**
   * Calls the file chooser and opens a stored model.
   * 
   * @see gui.command.Command#execute()
   */
  public void execute() {
    owner.addInternalFrame(new InternalInterfaceDegeneration());
    owner.getItemSave().setVisible(true);
    owner.getItemSaveAs().setVisible(true);
    if (dlg != null) {
      dlg.dispose();
    }
    if (hasDialog) {
      this.frame.dispose();
    }
  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {
  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

}
