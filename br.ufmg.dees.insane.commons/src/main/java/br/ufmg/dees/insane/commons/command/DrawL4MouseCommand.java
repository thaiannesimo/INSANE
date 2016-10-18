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
import br.ufmg.dees.insane.util.geometry.L4Curve;

import java.util.ResourceBundle;

/**
 * A command to add cubic edges using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 18 dez 2008
 */
public class DrawL4MouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex start;
  private Vertex control1;
  private Vertex control2;
  private Vertex end;
  private int clicks = 0;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawL4MouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDCuMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {

    ((ViewState) ((IView) intFrame.getView()).getViewState()).getVertexVisualizable().setSelectable(true);
    clicks++;
    countClicks();

    if ((start != null) && (control1 != null) && (control2 != null) && (end != null)) {
      makeQuadEdge();
    }

    controller.deSelectAll();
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
            start = controller.getSelectedVerticesList().get(i);
            aux = true;
          } else if (clicks == 2) {
            // if
            // (!dataStructure.isStartEndEdgePoint((controller.getSelectedVerticesList().get(i).getId())))
            // {
            control1 = controller.getSelectedVerticesList().get(i);
            control1.setCtrlVertex(true);
            aux = true;
            // }
          } else if (clicks == 3) {
            // if
            // (!dataStructure.isStartEndEdgePoint((controller.getSelectedVerticesList().get(i).getId())))
            // {
            control2 = controller.getSelectedVerticesList().get(i);
            control2.setCtrlVertex(true);
            aux = true;
            // }
          } else if (clicks == 4) {
            end = controller.getSelectedVerticesList().get(i);
            aux = true;
          }
        }
      }

      if (!aux) {
        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);

        if (clicks == 1) {
          start = dataStructure.getVerticesList().getLast();
        } else if (clicks == 2) {
          control1 = dataStructure.getVerticesList().getLast();
          control1.setCtrlVertex(true);
        } else if (clicks == 3) {
          control2 = dataStructure.getVerticesList().getLast();
          control2.setCtrlVertex(true);
        } else if (clicks == 4) {
          end = dataStructure.getVerticesList().getLast();
        }
      }

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHeds opMVFS = new InitHeds(dataStructure);
        opMVFS.addVertex(point);
        if (clicks == 1) {
          start = dataStructure.getVerticesList().getLast();
        } else if (clicks == 2) {
          control1 = dataStructure.getVerticesList().getLast();
          control1.setCtrlVertex(true);
        } else if (clicks == 3) {
          control2 = dataStructure.getVerticesList().getLast();
          control2.setCtrlVertex(true);
        } else if (clicks == 4) {
          end = dataStructure.getVerticesList().getLast();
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
          start = dataStructure.getVerticesList().getLast();
        } else if (clicks == 2) {
          control1 = dataStructure.getVerticesList().getLast();
          control1.setCtrlVertex(true);
        } else if (clicks == 3) {
          control2 = dataStructure.getVerticesList().getLast();
          control2.setCtrlVertex(true);
        } else if (clicks == 4) {
          end = dataStructure.getVerticesList().getLast();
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
      da.recompose();
      da.display();
      getVertex();
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(start.getCoords());
      da.setMovedCommand(pl);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDCuMsg2"));
    }

    if (clicks == 2) {
      da.recompose();
      da.display();
      getVertex();
      PreviewL3Command pq = new PreviewL3Command(intFrame);
      pq.setStartPoint(start.getCoords());
      pq.setControlPoint(control1.getCoords());
      pq.setEndPoint(point);
      da.setMovedCommand(pq);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDCuMsg3"));
    }

    if (clicks == 3) {
      da.recompose();
      da.display();
      getVertex();
      PreviewL4Command pc = new PreviewL4Command(intFrame);
      pc.setStartPoint(start.getCoords());
      pc.setP2(control1.getCoords());
      pc.setP3(control2.getCoords());
      pc.setEndPoint(point);
      da.setMovedCommand(pc);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDCuMsg4"));
    }

    if (clicks == 4) {
      da.recompose();
      da.display();
      getVertex();
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawL4MouseCommand(intFrame));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDCuMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
    }

  }

  /**
   * Makes a cubic edge.
   */
  private void makeQuadEdge() {

    L4Curve curve = new L4Curve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());

    ConstructEdge opME = new ConstructEdge(dataStructure);
    opME.addEdge(start, end, control1, control2, curve);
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
