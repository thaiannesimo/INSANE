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

import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.controller.AttributesController;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.ElementAttributesDialog;

/**
 * This command sets the attributes of the selected elements.
 * 
 * @author Belem, Carlos & Pitangueira, Roque
 * @since 24 August 2009
 */
public class ElementAttributesCommand implements Command, Cloneable {

  private /* General */InternalInterfaceAttributes intFrame;
  private int pane;
  private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceAttributes
   * @param pane the number of the pane to open
   */
  public ElementAttributesCommand(/* General */InternalInterfaceAttributes parent, int pane) {
    this.intFrame = parent;
    this.pane = pane;
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.mesh.langpack.UiRichMeshJogl", intFrame.getLocale());
  }

  /** Execute method. */
  public void execute() {
    AttributesController controller = (AttributesController) ((IView) this.intFrame.getView()).getController();
    LinkedList<Edge> selectedEdge = null;
    LinkedList<Face> selectedFace = null;
    LinkedList<Edge> selectedBar = null;

    if (intFrame.getCombinable().getAnalysisModel() instanceof FrameElmAnalysis) {
      selectedEdge = new LinkedList<Edge>();

      for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
        selectedEdge.add(controller.getSelectedEdgesList().get(i));
      }

      if (selectedEdge.isEmpty()) {
        controller.getSelectedEdgesList().addAll(controller.getModel().getEdgesList());
        for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
          selectedEdge.add(controller.getSelectedEdgesList().get(i));
        }
      }
    } else {
      selectedEdge = new LinkedList<Edge>();
      selectedFace = new LinkedList<Face>();
      selectedBar = new LinkedList<Edge>();

      for (int i = 0; i < controller.getSelectedFacesList().size(); i++) {
        selectedFace.add(controller.getSelectedFacesList().get(i));
        for (int j = 0; j < controller.getSelectedFacesList().get(i).getLoopList().size(); j++) {
          for (int k = 0; k < controller.getSelectedFacesList().get(i).getLoopList().get(j).getHalfEdgeList().size(); k++) {
            if (!controller.getSelectedEdgesList().contains(controller.getSelectedFacesList().get(i).getLoopList().get(j).getHalfEdgeList().get(k).getEdge())) {
              controller.getSelectedEdgesList().add(controller.getSelectedFacesList().get(i).getLoopList().get(j).getHalfEdgeList().get(k).getEdge());
              selectedEdge.add(controller.getSelectedFacesList().get(i).getLoopList().get(j).getHalfEdgeList().get(k).getEdge());
            }
          }
        }
      }
      for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
        if (!selectedEdge.contains(controller.getSelectedEdgesList().get(i))) {
          selectedEdge.add(controller.getSelectedEdgesList().get(i));
          if (controller.getSelectedEdgesList().get(i).getLeftHalfEdge().getLoop() != null) {
            if (!controller.getSelectedFacesList().contains(controller.getSelectedEdgesList().get(i).getLeftHalfEdge().getLoop().getFace())) {
              controller.getSelectedFacesList().add(controller.getSelectedEdgesList().get(i).getLeftHalfEdge().getLoop().getFace());
              selectedFace.add(controller.getSelectedEdgesList().get(i).getLeftHalfEdge().getLoop().getFace());
            }
          }
          if (controller.getSelectedEdgesList().get(i).getRightHalfEdge().getLoop() != null) {
            if (!controller.getSelectedFacesList().contains(controller.getSelectedEdgesList().get(i).getRightHalfEdge().getLoop().getFace())) {
              controller.getSelectedFacesList().add(controller.getSelectedEdgesList().get(i).getRightHalfEdge().getLoop().getFace());
              selectedFace.add(controller.getSelectedEdgesList().get(i).getRightHalfEdge().getLoop().getFace());
            }
          }
        }
      }
      
      for (int i = 0; i < controller.getSelectedBarsList().size(); i++) {
        selectedBar.add(controller.getSelectedBarsList().get(i));
      }
      
      if (selectedEdge.isEmpty() && selectedFace.isEmpty() && selectedBar.isEmpty()) {
        controller.getSelectedFacesList().addAll(controller.getModel().getFacesList());
        for (int i = 0; i < controller.getSelectedFacesList().size(); i++) {
          selectedFace.add(controller.getSelectedFacesList().get(i));
        }

        controller.getSelectedEdgesList().addAll(controller.getModel().getEdgesList());
        for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
          selectedEdge.add(controller.getSelectedEdgesList().get(i));
        }
        
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        ((IView) intFrame.getView()).getDrawingArea().display();
      }
    }

    if ((!selectedEdge.isEmpty() || !selectedFace.isEmpty()) && (selectedBar == null || selectedBar.isEmpty())) {
      ElementAttributesDialog dlg = new ElementAttributesDialog(intFrame, selectedEdge, selectedFace);
      dlg.getTabbedPane().setSelectedIndex(pane);
      dlg.setVisible(true);
    } else if ((selectedEdge.isEmpty() && selectedFace.isEmpty()) && !selectedBar.isEmpty()) {
      ElementAttributesDialog dlg = new ElementAttributesDialog(intFrame, selectedBar, null);
      dlg.getTabbedPane().setSelectedIndex(pane);
      dlg.setVisible(true);      
    } else {
      JOptionPane.showMessageDialog(intFrame, "Select plane element or bar element!", bundle.getString("warning"), JOptionPane.WARNING_MESSAGE);
    }

    controller.deSelectAll();
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  @Override
  public Object clone() {
    try {
      ElementAttributesCommand cmd = (ElementAttributesCommand) super.clone();
      return cmd;
    } catch (CloneNotSupportedException e) {
      throw new Error("Clonning ERROR - This should never happen!");
    }
  }

}
