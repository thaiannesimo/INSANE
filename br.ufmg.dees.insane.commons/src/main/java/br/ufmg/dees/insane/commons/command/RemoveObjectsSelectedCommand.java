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

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveVertex;

import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * A command to remove the selected vertices, edges, and faces.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 10 fev 2009
 */
public class RemoveObjectsSelectedCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private ArrayList<Vertex> vList;
  private ArrayList<Edge> eList;
  private ArrayList<Face> fList;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public RemoveObjectsSelectedCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    this.execute();
  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    fList = controller.getSelectedFacesList();
    eList = controller.getSelectedEdgesList();
    vList = controller.getSelectedVerticesList();

    while (fList.size() != 0) {
      for (int i = 0; i < fList.size(); i++) {
        RemoveFace opKf = new RemoveFace(dataStructure);
        opKf.removeFace(fList.get(i).getId());
        fList.remove(fList.get(i));
      }
    }

    while (eList.size() != 0) {
      for (int i = 0; i < eList.size(); i++) {
        RemoveEdge opKe = new RemoveEdge(dataStructure);
        opKe.removeEdge(eList.get(i).getId());
        eList.remove(eList.get(i));
      }
    }

    while (vList.size() != 0) {
      for (int i = 0; i < vList.size(); i++) {
        RemoveVertex opKv = new RemoveVertex(dataStructure);
        opKv.removeVertex(vList.get(i).getId());
        vList.remove(vList.get(i));
      }
    }

    controller.setModel(dataStructure);
    controller.deSelectAll();
    ((IView) controller.getView()).getDrawingArea().recompose();
    ((IView) controller.getView()).getDrawingArea().display();

    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdROSMsg"));
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
