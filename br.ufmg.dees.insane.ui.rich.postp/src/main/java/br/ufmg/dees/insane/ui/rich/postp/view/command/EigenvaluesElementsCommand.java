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

package br.ufmg.dees.insane.ui.rich.postp.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;

import java.util.ArrayList;

/**
 * Command to set the eigenvalues element result dialog.
 * 
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class EigenvaluesElementsCommand implements Command {

  private GeneralInternalInterfacePostp parent;
  private StepPostp model;
  private PostpModel postpModel;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public EigenvaluesElementsCommand(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    // if (this.parent != null) {
    // ArrayList<String> keys = new ArrayList<String>();
    // this.model = this.parent.getModel();
    // this.postpModel = this.parent.getPostpModel();
    // for (int i = 0; i <
    // (this.model.getGeoPostpModelList().get(1)).getPoints().size(); i++) {
    // PointModel p =
    // (this.model.getGeoPostpModelList().get(1)).getPoints().get(i);
    // for (int j = 0; j < p.getKeys().size(); j++) {
    // String key = (p).getKeys().get(j);
    // if (p.getValue(key) instanceof Double) {
    // // add the keys if only the keys wasn't add yet.
    // if (!this.checkKey(keys, key)) {
    // keys.add(key);
    // }
    // }
    // }
    // }
    // String[] keysString = new String[keys.size()];
    // for (int k = 0; k < keys.size(); k++) {
    // keysString[k] = keys.get(k);
    // }
    // TensorResultsElementsDialog dlg = new TensorResultsElementsDialog(parent,
    // keysString);
    // dlg.setVisible(true);
    // } else {
    // String message = "Select a Frame!";
    // JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error
    // Message", JOptionPane.ERROR_MESSAGE);
    // }
  }

  /**
   * Check if a key is in an specified list.
   * 
   * @param list The list.
   * @param s The specified key.
   * @return true or false.
   */
  public boolean checkKey(ArrayList<String> list, String s) {
    for (int i = 0; i < list.size(); i++) {
      if ((list.get(i)).equals(s)) {
        return true;
      }
    }
    return false;
  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {

  }

  /**
   * The method return the model.
   * 
   * @return Returns The model.
   */
  public StepPostp getModel() {
    return model;
  }

  /**
   * The method set the field model from the parameter model.
   * 
   * @param model The model to set.
   */
  public void setModel(StepPostp model) {
    this.model = model;
  }

  /**
   * The method return the postpModel.
   * 
   * @return Returns The postpModel.
   */
  public PostpModel getPostpModel() {
    return postpModel;
  }

  /**
   * The method set the field postpModel from the parameter postpModel.
   * 
   * @param postpModel The postpModel to set.
   */
  public void setPostpModel(PostpModel postpModel) {
    this.postpModel = postpModel;
  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public GeneralInternalInterfacePostp getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param parent the parent to set
   */
  public void setParent(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

}
