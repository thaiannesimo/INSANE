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
package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.NodeAttributesDialog;

import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * This command sets the attributes of the selected nodes.
 * 
 * @author Vilela, Carlos & Pitangueira, Roque
 * @since 20/02/2009
 */
public class NodeAttributesCommand implements Command, Cloneable {

  private /* General */InternalInterfaceAttributes intFrame;
  private int pane;
  private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param pane the number of the pane to open
   */
  public NodeAttributesCommand(InternalInterfaceAttributes parent, int pane) {
    this.intFrame = parent;
    this.pane = pane;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJOGL",
        intFrame.getLocale());
  }

  /** Execute method. */
  public void execute() {
    AttributesController controller = (AttributesController) ((IView) this.intFrame.getView())
        .getController();
    LinkedList<Vertex> selected = new LinkedList<Vertex>();

    for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
      selected.add(controller.getSelectedVerticesList().get(i));
    }

    if (selected.isEmpty()) {
      controller.getSelectedVerticesList().addAll(controller.getModel().getVerticesList());
      for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
        selected.add(controller.getSelectedVerticesList().get(i));
      }

      ((IView) intFrame.getView()).getDrawingArea().recompose();
      ((IView) intFrame.getView()).getDrawingArea().display();
    }

    if (!selected.isEmpty()) {
      NodeAttributesDialog dlg = new NodeAttributesDialog(intFrame, selected);
      dlg.getTabbedPane().setSelectedIndex(pane);
      dlg.setVisible(true);
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdNodeAtt"),
          bundle.getString("warning"), JOptionPane.WARNING_MESSAGE);
    }

    controller.deSelectAll();
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  /** {@inheritDoc} */
  public Object clone() {
    try {
      NodeAttributesCommand cmd = (NodeAttributesCommand) super.clone();
      return cmd;
    } catch (CloneNotSupportedException e) {
      throw new Error("Clonning ERROR - This should never happen!");
    }
  }

}
