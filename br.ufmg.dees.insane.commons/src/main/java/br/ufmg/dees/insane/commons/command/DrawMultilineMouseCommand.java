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
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * A command to add multilines using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 18 dez 2008
 */
public class DrawMultilineMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex first;
  private Vertex newP;
  private Vertex oldP;
  private int clicks = 0;
  private ArrayList<Edge> eList = new ArrayList<Edge>();
  // private static final String VERTEX_COMPOSER = "VERTEX_COMPOSER";

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawMultilineMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDMMsg1"));
    clicks = 0;
    da.removeAllCommands();
  }

  /**
   * The execute method.
   */
  public void execute() {
    ((ViewState) ((IView) intFrame.getView()).getViewState()).getVertexVisualizable().setSelectable(true);
    clicks++;
    countClicks();
    da.recompose();
    da.display();
  }

  /**
   * Gets a point of the view and verify if it's a vertex. If it's not, it makes
   * a new vertex with the point's coordinates.
   */
  private void getVertex() {
    point = da.getWorldPoint();
    // if Z is locked, get its value;
    if (((IView) controller.getView()).getViewState().isZLocked()) {
      point.setZ(((IView) controller.getView()).getViewState().getZ());
    }
    controller.select(point);

    if (!controller.getSelectedVerticesList().isEmpty()) {

      boolean aux = false;
      for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
        if (!controller.getSelectedVerticesList().get(i).isCtrlVertex()) {
          if (clicks == 1) {
            first = controller.getSelectedVerticesList().get(i);
            aux = true;
          } else {
            newP = controller.getSelectedVerticesList().get(i);
            aux = true;
          }
        }
      }

      if (!aux) {
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);

        if (clicks == 1) {
          first = dataStructure.getVerticesList().getLast();
        } else {
          newP = dataStructure.getVerticesList().getLast();
        }
      }

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHeds opMVFS = new InitHeds(dataStructure);
        opMVFS.addVertex(point);

        if (clicks == 1) {
          first = dataStructure.getVerticesList().getLast();
        } else {
          newP = dataStructure.getVerticesList().getLast();
        }

        controller.setModel(dataStructure);
        da.recompose();
        da.display();
      } else {
        if (dataStructure.getFacesList().size() != 0) {
          if ((dataStructure.getFacesList().getFirst().getId()) == null) {
            dataStructure.getFacesList().removeFirst();
          }
        }

        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);

        if (clicks == 1) {
          first = dataStructure.getVerticesList().getLast();
        } else {
          newP = dataStructure.getVerticesList().getLast();
        }

        controller.setModel(dataStructure);
        da.recompose();
        da.display();
      }
    }
  }

  /**
   * Decides what to do, depending on the number of clicks.
   */
  private void countClicks() {

    if (clicks == 1) {
      getVertex();
      first.setCtrlVertex(false);
      first.setNotMovable(false);
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(first.getCoords());
      da.setMovedCommand(pl);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDMMsg2"));
      controller.deSelectAll();
    }

    if (clicks == 2) {
      getVertex();
      newP.setCtrlVertex(false);
      newP.setNotMovable(false);
      makeEdges(first, newP);
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(newP.getCoords());
      da.setMovedCommand(pl);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDMMsg2"));
      controller.deSelectAll();
    }

    if (clicks > 2) {
      oldP = dataStructure.getVertex(newP.getId());
      getVertex();
      newP.setCtrlVertex(false);
      newP.setNotMovable(false);
      makeEdges(oldP, newP);
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(newP.getCoords());
      da.setMovedCommand(pl);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDMMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
      controller.deSelectAll();
    }

  }

  /**
   * Makes lines connecting the vertices.
   * 
   * @param v1 the vertex 1
   * @param v2 the vertex 2
   */
  private void makeEdges(Vertex v1, Vertex v2) {
    if ((v1 != v2) & (v1 != null) & (v2 != null)) {
      if (dataStructure.verifyEdge(v1, v2)) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        opME.addEdge(v1, v2);

        Edge edge = dataStructure.getEdgesList().getLast();
        eList.add(edge);

        controller.setModel(dataStructure);
        da.recompose();
        da.display();
      } else {
        // JOptionPane.showMessageDialog(intFrame, opME.getMessage(),
        // "Ooops...", 2);
      }
    }
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
