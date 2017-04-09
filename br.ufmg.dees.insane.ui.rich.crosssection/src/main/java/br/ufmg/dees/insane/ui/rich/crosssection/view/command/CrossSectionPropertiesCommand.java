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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crosssection.view.dialog.CrossSectionPropertiesDialog;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This command calculates the cross section's properties.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class CrossSectionPropertiesCommand implements Command {

  private InternalInterfaceCrossSection parent;

  /**
   * Constructor.
   * @param parent the {@link InternalInterfaceCrossSection}
   */
  public CrossSectionPropertiesCommand(InternalInterfaceCrossSection parent) {
    this.parent = parent;

  }

  @Override
  public void execute() {
    String msg1 = "";
    ResourceBundle bundle = ResourceBundle
        .getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection", parent.getLocale());

    int size = ((CrossSectionController) ((IView) parent.getView()).getController()).getCrossSection()
        .getDataStructure().getFacesList().size();
    if (size != 0) {
      if (!((CrossSectionController) ((IView) parent.getView()).getController()).getCrossSection().isModelValid()) {
        msg1 += bundle.getString("intersectionWarning1");

      }

      if (!((CrossSectionController) ((IView) parent.getView()).getController()).getCrossSection().isModelValid2()) {
        msg1 += bundle.getString("intersectionWarning3");

      }
    } else {
      msg1 = bundle.getString("discretizeWarning");

    }

    if (msg1.equals("")) {
      CrossSectionPropertiesDialog dlg = new CrossSectionPropertiesDialog(parent, false);
      dlg.setVisible(true);
    } else {
      JOptionPane.showMessageDialog(parent, msg1, bundle.getString("discretizeWarningTitle"),
          JOptionPane.INFORMATION_MESSAGE);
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
