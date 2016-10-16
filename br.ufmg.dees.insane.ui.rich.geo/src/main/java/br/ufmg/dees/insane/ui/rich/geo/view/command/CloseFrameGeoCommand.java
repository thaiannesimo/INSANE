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

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SaveXmlCommand;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.ui.rich.geo.FramedStaticLinearInternalInterfaceGeoJOGL;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This class closes the FramedStaticLinearInternalInterfaceGeoJOGL asking if
 * the user wants to save the model before. It's unabled to undo or redo.
 * 
 * @author Jale Nassrrlh
 * @since 09/03/2012
 */
public class CloseFrameGeoCommand implements Command {
  private FramedStaticLinearInternalInterfaceGeoJOGL parent;

  /**
   * Creates new OpenCommand and sets the FileFilter do FileChooser.
   * 
   * @param parent The JFrame parent.
   */
  public CloseFrameGeoCommand(FramedStaticLinearInternalInterfaceGeoJOGL parent) {
    this.parent = parent;
  }

  /**
   * {@inheritDoc}.
   **/
  @Override
  public void execute() {
    ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.UiRichPrep", parent.getLocale());
    int result = JOptionPane.showConfirmDialog(null, bundle.getString("cmdCloseFrameGeoMessage"),
        bundle.getString("cmdCloseFrameGeoTitle"), JOptionPane.YES_NO_CANCEL_OPTION);
    if (result == JOptionPane.YES_OPTION) {
      SaveXmlCommand saveFile = new SaveXmlCommand(parent, "igeo");
      saveFile.execute();
      // SaveGeoCommand saveFile = new SaveGeoCommand(parent);
      // saveFile.execute();
      this.parent.setVisible(false);
      this.parent.dispose();
      ModelList.getModelList().remove(this.parent.getView().getController().getModel().getId());
    } else if (result == JOptionPane.NO_OPTION) {
      this.parent.setVisible(false);
      this.parent.dispose();
      ModelList.getModelList().remove(this.parent.getView().getController().getModel().getId());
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
