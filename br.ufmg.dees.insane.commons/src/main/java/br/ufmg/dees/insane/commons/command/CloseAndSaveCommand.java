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
import br.ufmg.dees.insane.commons.view.ModelList;

import java.beans.PropertyVetoException;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;

/**
 * This class closes the FramedStaticLinearInternalInterfaceGeoJOGL asking if
 * the user wants to save the model before. It's unabled to undo or redo.
 * 
 * @author Jale Nassrrlh
 * @since 09/03/2012
 */
public class CloseAndSaveCommand implements Command {
  private InsaneInternalInterface parent;
  private String extension;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   * @param extension The interface's extension.
   */
  public CloseAndSaveCommand(InsaneInternalInterface parent, String extension) {
    this.parent = parent;
    this.extension = extension;
  }

  /** {@inheritDoc} */
  public void execute() {
    int result = JOptionPane.showConfirmDialog(null, "Do you want to save the model before closing?", "Close",
        JOptionPane.YES_NO_CANCEL_OPTION);
    if (result == JOptionPane.YES_OPTION) {
      SaveXmlCommand saveFile = new SaveXmlCommand(parent, extension);
      saveFile.execute();
      if (saveFile.getReturnVal() == JFileChooser.CANCEL_OPTION) {
        this.parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
      } else if (saveFile.getReturnVal() == JFileChooser.APPROVE_OPTION) {
        this.parent.setVisible(false);
        try {
          this.parent.setIcon(true);
        } catch (PropertyVetoException e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
        this.parent.dispose();
        ModelList.getModelList().remove(this.parent.getView().getController().getModel().getId());
      }
    } else if (result == JOptionPane.NO_OPTION) {
      this.parent.setVisible(false);
      try {
        this.parent.setIcon(true);
      } catch (PropertyVetoException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      this.parent.dispose();
      ModelList.getModelList().remove(this.parent.getView().getController().getModel().getId());
    } else if (result == JOptionPane.CANCEL_OPTION) {
      this.parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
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
