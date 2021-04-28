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
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.dialog.AddGraphicDialog;

import java.util.ArrayList;
import java.util.LinkedList;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;

/**
 * Command to set the values of the graphic dialog.
 * 
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class GraphicCommand implements Command {

  private GeneralInternalInterfacePostp intFrame;
  private HalfEdgeDataStructure model;
  private PostpModel postpModel;
  private ViewState vs;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public GraphicCommand(GeneralInternalInterfacePostp parent) {
    this.intFrame = parent;
  }

  @Override
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void execute() {
    if (this.intFrame != null) {
      ArrayList<String> keys = new ArrayList<String>();
      ArrayList<String> keysDg = new ArrayList<String>();
      this.model = this.intFrame.getModel();

      for (int i = 0; i < this.model.getVerticesList().size(); i++) {
        Vertex v = this.model.getVerticesList().get(i);
        for (int j = 0; j < v.getKeys().size(); j++) {
          String key = v.getKeys().get(j);
          if (v.getValue(key) instanceof Double) {
            // add the keys if only the keys wasn't add yet.
            if (!this.checkKey(keys, key)) {
              keys.add(key);
            }
          }
        }
      }

      if (model.getValues().containsKey("FinalLoadFactor")) {
        keys.add("FinalLoadFactor");
      }
      if (model.getValues().containsKey("ConditionNumber")) {
          keys.add("ConditionNumber");
        }
      if (model.getValues().containsKey("StepStartTime")) {
        keys.add("StepStartTime");
      }
      if (model.getValues().containsKey("StepEndTime")) {
        keys.add("StepEndTime");
      }

      String[] keysString = new String[keys.size()];
      for (int k = 0; k < keys.size(); k++) {
        keysString[k] = keys.get(k);
      }

      // degenerations list
      LinkedList<Solid> fList = this.model.getSolidsList();
      for (int k = 0; k < fList.size(); k++) {
        Solid solid = fList.get(k);
        LinkedList<Vertex> gaussPoints = (LinkedList<Vertex>) solid.getValue("DegenerationsPoints");
        for (int m = 0; m < gaussPoints.size(); m++) {
          Vertex v = gaussPoints.get(m);
          for (int j = 0; j < v.getKeys().size(); j++) {
            String key = v.getKeys().get(j);
            if (v.getValue(key) instanceof Double) {
              // add the keys if only the keys wasn't add yet.
              if (!this.checkKey(keysDg, key)) {
                keysDg.add(key);
              }
            }
          }

        }
      }

      // degenerations list
      String[] keysStringDg = new String[keysDg.size() + 1];
      for (int k = 0; k < keysDg.size(); k++) {
        keysStringDg[k] = keysDg.get(k);
      }

      this.vs = ((IView) this.intFrame.getView()).getViewState();

      // ArrayList<Object> aux = ((IView) ((GeneralInternalInterfacePostp)
      // this.intFrame).getView()).getController().getSelections();
      ArrayList<Vertex> selection = ((IView) ((GeneralInternalInterfacePostp) this.intFrame).getView()).getController().getSelectedVerticesList();
      // for (int i = 0; i < aux.size(); i++) {
      // if (aux.get(i) instanceof Vertex) {
      // selection.add((Vertex) aux.get(i));
      // }
      // }
      
      AddGraphicDialog dlg = new AddGraphicDialog(this.intFrame, this.vs);
      dlg.setPostpModel(this.postpModel);
      dlg.setKeysValues(keysString);
      dlg.setKeysValuesDg(keysStringDg);
      dlg.setSelection(selection);
      dlg.init();
      if (selection.size() > 0) {
        if (selection.get(0).getId().contains("IP")) {
          dlg.getOnDegeneration().setSelected(true);
          dlg.getOnNodes().setSelected(false);
          dlg.getxAxisValuesCombo().setModel(new DefaultComboBoxModel(keysStringDg));
          dlg.getyAxisValuesCombo().setModel(new DefaultComboBoxModel(keysStringDg));
        } else {
          dlg.getOnDegeneration().setSelected(false);
          dlg.getOnNodes().setSelected(true);
          dlg.getxAxisValuesCombo().setModel(new DefaultComboBoxModel(keysString));
          dlg.getyAxisValuesCombo().setModel(new DefaultComboBoxModel(keysString));
        }
      }
      dlg.setVisible(true);
    } else {
      String message = "Select a Frame!";
      JOptionPane.showMessageDialog(this.intFrame.getOwner(), message, "Error Message", JOptionPane.ERROR_MESSAGE);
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

  @Override
  public void undo() {

  }

  @Override
  public void redo() {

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
   * The method return the getIntFrame.
   * 
   * @return the intFrame
   */
  public GeneralInternalInterfacePostp getIntFrame() {
    return intFrame;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param intFrame the intFrame to set
   */
  public void setIntFrame(GeneralInternalInterfacePostp intFrame) {
    this.intFrame = intFrame;
  }

}