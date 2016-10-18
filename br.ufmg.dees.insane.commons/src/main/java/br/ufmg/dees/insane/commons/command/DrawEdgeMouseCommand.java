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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Cursor;
import java.util.ResourceBundle;

/**
 * A command to add edges using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 18 dez 2008
 */
public class DrawEdgeMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex v1;
  private Vertex v2;
  private int clicks = 0;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawEdgeMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDEMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    ((ViewState) ((IView) intFrame.getView()).getViewState()).getVertexVisualizable().setSelectable(true);
    try {
      ((IView) intFrame.getView()).getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    } catch (IndexOutOfBoundsException obe) {
      System.out.println(obe.toString());
    }
    clicks++;

    countClicks();

    if ((v1 != null) && (v2 != null)) {
      makeEdge();
    }

    controller.deSelectAll();

  }

  /**
   * Gets a point of the view and verify if it's a vertex. If it's not, it makes
   * a new vertex with the point's coordinates.
   */
  private void getVertex() {
    point = new IPoint3d(da.getWorldPoint());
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
            v1 = controller.getSelectedVerticesList().get(i);
            aux = true;
          } else {
            v2 = controller.getSelectedVerticesList().get(i);
            aux = true;
          }
        }
      }

      if (!aux) {
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);

        if (clicks == 1) {
          v1 = dataStructure.getVerticesList().getLast();
        } else {
          v2 = dataStructure.getVerticesList().getLast();
        }
      }

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHeds opMVFS = new InitHeds(dataStructure);
        opMVFS.addVertex(point);

        if (clicks == 1) {
          v1 = dataStructure.getVerticesList().getLast();
        } else {
          v2 = dataStructure.getVerticesList().getLast();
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
          v1 = dataStructure.getVerticesList().getLast();
        } else {
          v2 = dataStructure.getVerticesList().getLast();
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
      controller.deSelectAll();
      getVertex();
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(v1.getCoords());
      da.setMovedCommand(pl);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDEMsg2"));
    }

    if (clicks == 2) {
      getVertex();
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawEdgeMouseCommand(intFrame));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDEMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
    }

  }

  /**
   * Makes a line connecting the two selected vertices.
   */
  private void makeEdge() {
    ConstructEdge opME = new ConstructEdge(dataStructure);
    opME.addEdge(v1, v2);
    controller.setModel(dataStructure);
    da.recompose();
    da.display();

    clicks = 0;
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
