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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.crosssection.controller.CrossSectionController;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This command allows the user to verify if the drawn crossSection is valid.
 * 
 * @author Debora Cordeiro
 * 
 */
public class IsCrossSectionValidCommand implements Command {

  private InternalInterface parent;
  private String msg1 = "";
  private String msg2 = "";

  /**
   * The constructor.
   * 
   * @param parent the InternalInterfaceCrossSection
   */
  public IsCrossSectionValidCommand(InternalInterface parent) {
    this.parent = parent;

  }

  /**
   * Verifies.
   */
  public void execute() {
    ResourceBundle bundle = ResourceBundle
        .getBundle("br.ufmg.dees.insane.ui.rich.crosssection.langpack.UiRichCrosssection", parent.getLocale());

    int size = ((CrossSectionController) ((IView) parent.getView()).getController()).getCrossSection()
        .getDataStructure().getFacesList().size();
    if (size != 0) {
      if (!((CrossSectionController) ((IView) parent.getView()).getController()).getCrossSection().isModelValid()) {
        msg1 += bundle.getString("intersectionWarning1");

      } else {
        msg2 += bundle.getString("intersectionWarning2");

      }

      if (!((CrossSectionController) ((IView) parent.getView()).getController()).getCrossSection().isModelValid2()) {
        msg1 += bundle.getString("intersectionWarning3");

      } else {
        msg2 += bundle.getString("intersectionWarning4");

      }
    } else {
      msg1 = bundle.getString("discretizeWarning");
    }

    if (msg1.equals("")) {
      JOptionPane.showMessageDialog(parent, msg2, bundle.getString("discretizeWarningTitle2"),
          JOptionPane.WARNING_MESSAGE);
    } else {
      JOptionPane.showMessageDialog(parent, msg1, bundle.getString("discretizeWarningTitle"),
          JOptionPane.INFORMATION_MESSAGE);
    }

  }

  /**
   * Returns the msg1.
   * @return the msg1
   */
  public String getMsg1() {
    return msg1;
  }

  /**
   * Sets the msg1.
   * @param msg1 the msg1 to set
   */
  public void setMsg1(String msg1) {
    this.msg1 = msg1;
  }

  /**
   * Returns the msg2.
   * @return the msg2
   */
  public String getMsg2() {
    return msg2;
  }

  /**
   * Sets the msg2.
   * @param msg2 the msg2 to set
   */
  public void setMsg2(String msg2) {
    this.msg2 = msg2;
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