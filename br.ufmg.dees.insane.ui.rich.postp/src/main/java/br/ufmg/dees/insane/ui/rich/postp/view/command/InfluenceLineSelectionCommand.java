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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.InfluenceLineSelectionDialog;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JOptionPane;

/**
 * Command to set the element result dialog.
 * 
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class InfluenceLineSelectionCommand implements Command {

  private GeneralInternalInterfacePostp parent;
  private HalfEdgeDataStructure model;
  private PostpModel postpModel;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface
   */
  public InfluenceLineSelectionCommand(GeneralInternalInterfacePostp parent) {
    this.parent = parent;
  }

  /** {@inheritDoc} */
  public void execute() {
    if (this.parent != null) {
      ArrayList<String> keys = new ArrayList<String>();
      this.model = this.parent.getModel();
      int numberOfBars = this.model.getSolidsList().size();
      for (int i = 0; i < numberOfBars; i++) {
        Solid solid = this.getModel().getSolidsList().get(i);
        for (int j = 0; j < solid.getValues().size(); j++) {
          String key = (String) (solid.getValues()).keySet().toArray()[j];
          // add the keys if only the keys wasn't add yet.
          if (!this.checkKey(keys, key)) {
            if (solid.getValue(key) instanceof ISequence
                || solid.getValue(key) instanceof Increment) {
              keys.add(key);
            }
          }
        }
      }
      String[] keysString = new String[keys.size()];
      for (int k = 0; k < keys.size(); k++) {
        keysString[k] = keys.get(k);
      }

      @SuppressWarnings("unchecked")
      HashMap<String, String[]> sectionsMap = (HashMap<String, String[]>) this.getModel()
          .getValue("InfluenceLineSections");
      String[] keysElmLabelsString = new String[sectionsMap.size()];
      for (int k = 0; k < sectionsMap.size(); k++) {
        keysElmLabelsString[k] = (String) sectionsMap.keySet().toArray()[k];
      }

      InfluenceLineSelectionDialog dlg = new InfluenceLineSelectionDialog(parent, keysString);
      dlg.setSectionsMap(sectionsMap);
      dlg.setKeysElmLabelsList(keysElmLabelsString);
      dlg.setPostpModel(this.postpModel);
    } else {
      String message = "Select a Frame!";
      JOptionPane.showMessageDialog(this.parent.getOwner(), message, "Error Message",
          JOptionPane.ERROR_MESSAGE);
    }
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
   * @return the model
   */
  public HalfEdgeDataStructure getModel() {
    return model;
  }

  /**
   * @param model the model to set
   */
  public void setModel(HalfEdgeDataStructure model) {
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

}
