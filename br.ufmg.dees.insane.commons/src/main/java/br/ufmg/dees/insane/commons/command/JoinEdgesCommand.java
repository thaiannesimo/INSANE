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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveVertex;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to join edges using a common vertex.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 28 abr 2009
 */
public class JoinEdgesCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public JoinEdgesCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getLocale());
  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    int v = controller.getSelectedVerticesList().size();
    int e = controller.getSelectedEdgesList().size();
    int f = controller.getSelectedFacesList().size();

    da.removeAllCommands();

    if (v == 0 && f == 0) {
      if (e == 2) {
        Edge e1 = controller.getSelectedEdgesList().get(0);
        Edge e2 = controller.getSelectedEdgesList().get(1);
        int type = verify(e1, e2);
        if (type != 0) {
          join(e1, e2, type);
          controller.deSelectAll();
          da.recompose();
          da.display();
        } else {
          JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdJEMsg1") + bundle.getString("cmdJEMsg1_1")
              + bundle.getString("cmdJEMsg1_2") + bundle.getString("cmdJEMsg1_3"), "Ooops...", 1);
        }
      } else {
        JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdJEMsg2"), "Ooops...", 1);
      }
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdJEMsg3"), "Ooops...", 1);
    }

    da.setRightClickedCommand(new CancelCommand(intFrame));
    da.setCursor();
    da.setShape(null);
    da.setMovedCommand(new DoesNothingCommand());
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  /**
   * A method to check if the two edges have one, and only one, common vertex
   * (on the tip of the edges).
   * 
   * @param e1 the first edge
   * @param e2 the second edge
   * @return the result
   */
  public int verify(Edge e1, Edge e2) {
    int control = 0;

    if (e1.getVStart().getId().trim() == e2.getVEnd().getId().trim()) {
      if (e1.getVStart().getId().trim() != e2.getVStart().getId().trim()) {
        if (e1.getVEnd().getId().trim() != e2.getVStart().getId().trim()) {
          control = 1;
        }
      }
    }

    if (e1.getVStart().getId().trim() == e2.getVStart().getId().trim()) {
      if (e1.getVStart().getId().trim() != e2.getVEnd().getId().trim()) {
        if (e1.getVEnd().getId().trim() != e2.getVEnd().getId().trim()) {
          control = 2;
        }
      }
    }

    if (e2.getVStart().getId().trim() == e1.getVEnd().getId().trim()) {
      if (e2.getVStart().getId().trim() != e1.getVStart().getId().trim()) {
        if (e2.getVEnd().getId().trim() != e1.getVStart().getId().trim()) {
          control = 3;
        }
      }
    }

    if (e2.getVEnd().getId().trim() == e1.getVEnd().getId().trim()) {
      if (e2.getVEnd().getId().trim() != e1.getVStart().getId().trim()) {
        if (e2.getVStart().getId().trim() != e1.getVStart().getId().trim()) {
          control = 4;
        }
      }
    }

    return control;
  }

  /**
   * A method to join two edges, using its common vertex.
   * 
   * @param e1 the first edge to join
   * @param e2 the second edge to join
   * @param type the type of vertex that unites the edges (see the method
   *          "verify(Edge, Edge)")
   */
  public void join(Edge e1, Edge e2, int type) {
    Vertex v1 = null;
    Vertex v2 = null;
    Vertex vDelete = null;

    switch (type) {
    case 1:
      v1 = e1.getVEnd();
      v2 = e2.getVStart();
      vDelete = e1.getVStart();
      break;
    case 2:
      v1 = e1.getVEnd();
      v2 = e2.getVEnd();
      vDelete = e1.getVStart();
      break;
    case 3:
      v1 = e1.getVStart();
      v2 = e2.getVEnd();
      vDelete = e2.getVStart();
      break;
    case 4:
      v1 = e1.getVStart();
      v2 = e2.getVStart();
      vDelete = e2.getVStart();
      break;
    default:
      break;
    }

    if (v1 != null && v2 != null && vDelete != null) {
      // getting the common faces
      ArrayList<Face> f1 = controller.getModel().getFacesWithTheEdge(e1);
      ArrayList<Face> f2 = controller.getModel().getFacesWithTheEdge(e2);
      ArrayList<Face> commonFacesList = new ArrayList<Face>();

      for (int i = 0; i < f1.size(); i++) { // for each face of the edge 1
        for (int j = 0; j < f2.size(); j++) { // for each face of the
          // edge 2
          if (f1.get(i) == f2.get(j)) { // if the faces are common
            if (!commonFacesList.contains((Face) f1.get(i))) { // if
              // the
              // list
              // doesn't
              // have
              // the
              // face
              // yet
              commonFacesList.add(f1.get(i)); // add the face to
              // the common faces
              // list
            }
          }
        }
      }

      // deleting the common vertex
      RemoveVertex opKV = new RemoveVertex(controller.getModel());
      if (controller.getModel().getEdgesByVertexId(vDelete.getId()).size() <= 2) {
        opKV.removeVertex(vDelete.getId());
      } else {
        RemoveEdge opKE = new RemoveEdge(controller.getModel());
        opKE.removeEdge(e1.getId());
        opKE.removeEdge(e2.getId());
      }

      // creating the new joined edge
      ConstructEdge opME = new ConstructEdge(controller.getModel());
      opME.addEdge(v1, v2);
      Edge edge = controller.getModel().getEdgesList().getLast();

      // recreating the faces (if they exist)
      if (commonFacesList.size() != 0) {
        for (int j = 0; j < commonFacesList.size(); j++) {

          // getting the original edges, without the divided edge
          ArrayList<Edge> eList = new ArrayList<Edge>();
          String id = commonFacesList.get(j).getId();
          for (int k = 0; k < commonFacesList.get(j).getLoopList().size(); k++) {
            for (int l = 0; l < commonFacesList.get(j).getLoopList().get(k).getHalfEdgeList().size(); l++) {
              Edge edgeOld = commonFacesList.get(j).getLoopList().get(k).getHalfEdgeList().get(l).getEdge();
              double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
              double edgeID = Double.parseDouble(edge.getId().trim());
              if (edgeOldID != edgeID) {
                eList.add(edgeOld);
              }
            }
          }

          // adding the edge
          eList.add(edge);

          // recreating the old face
          LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
          heList = controller.getModel().getHalfEdgesToFace(eList);
          ConstructFace opMF = new ConstructFace(controller.getModel());
          opMF.addFace(heList);
          controller.getModel().getFacesList().getLast().setIndex(id);

        } // end of "for j"
      }
    } else {
      System.out.println("ERROR: THIS SHOULD NEVER HAPPEN!");
      System.exit(0);
    }

  }

} // end of this class
