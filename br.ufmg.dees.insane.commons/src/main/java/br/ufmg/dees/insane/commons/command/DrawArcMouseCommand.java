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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ResourceBundle;

/**
 * A command to add arcs using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 dez 2008
 */
public class DrawArcMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex start;
  private Vertex center;
  private Vertex end;
  private PreviewArcCommand par;
  private int clicks = 0;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawArcMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDAMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {

    ((ViewState) ((IView) intFrame.getView()).getViewState()).getVertexVisualizable().setSelectable(true);
    clicks++;
    countClicks();

    if ((start != null) && (center != null) && (end != null)) {
      makeArcEdge();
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
            if (!dataStructure.isStartEndEdgePoint((controller.getSelectedVerticesList().get(i).getId()))) {
              center = controller.getSelectedVerticesList().get(i);
              center.setCtrlVertex(true);
              aux = true;
            }
          } else if (clicks == 2) {
            start = controller.getSelectedVerticesList().get(i);
            aux = true;
          } else if (clicks == 3) {
            double tol = 1;
            if (((Math
                .abs(controller.getSelectedVerticesList().get(i).getCoords().getX() - par.getEndPoint().getX())) < tol)
                & ((Math.abs(
                    controller.getSelectedVerticesList().get(i).getCoords().getY() - par.getEndPoint().getY())) < tol)
                & ((Math.abs(controller.getSelectedVerticesList().get(i).getCoords().getZ()
                    - par.getEndPoint().getZ())) < tol)) {
              end = controller.getSelectedVerticesList().get(i);
              aux = true;
            }
          }
        }
      }

      if (!aux) {
        ConstructVertex opMV = new ConstructVertex(dataStructure);

        if (clicks == 2) {
          opMV.addVertex(point);
          start = dataStructure.getVerticesList().getLast();
        } else if (clicks == 1) {
          opMV.addVertex(point);
          center = dataStructure.getVerticesList().getLast();
          center.setCtrlVertex(true);
        } else if (clicks == 3) {
          opMV.addVertex(par.getEndPoint());
          end = dataStructure.getVerticesList().getLast();
        }
      }

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHEDS opMVFS = new InitHEDS(dataStructure);
        if (clicks == 2) {
          opMVFS.addVertex(point);
          start = dataStructure.getVerticesList().getLast();
        } else if (clicks == 1) {
          opMVFS.addVertex(point);
          center = dataStructure.getVerticesList().getLast();
          center.setCtrlVertex(true);
        } else if (clicks == 3) {
          opMVFS.addVertex(par.getEndPoint());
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
        if (clicks == 2) {
          opMV.addVertex(point);
          start = dataStructure.getVerticesList().getLast();
        } else if (clicks == 1) {
          opMV.addVertex(point);
          center = dataStructure.getVerticesList().getLast();
          center.setCtrlVertex(true);
        } else if (clicks == 3) {
          opMV.addVertex(par.getEndPoint());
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
      getVertex();
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(center.getCoords());
      da.setMovedCommand(pl);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDAMsg2"));
    }

    if (clicks == 2) {
      getVertex();
      da.setMovedCommand(null);
      par = new PreviewArcCommand(intFrame);
      par.setStartPoint(start.getCoords());
      par.setCenterPoint(center.getCoords());
      IPoint3d pAxis = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(),
          center.getCoords().getZ());
      par.setAuxPoint(pAxis);
      da.setMovedCommand(par);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDAMsg3"));
    }

    if (clicks == 3) {
      da.recompose();
      da.display();
      getVertex();
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawArcMouseCommand(intFrame));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDAMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
    }

  }

  /**
   * Makes an arc edge.
   */
  private void makeArcEdge() {

    // this is an auxiliar point to help the mapping process while creating
    // the arc
    IPoint3d aux = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(), center.getCoords().getZ());

    Arc curve = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);

    end.setCoords(curve.getEnd().getCoords());

    ConstructEdge opME = new ConstructEdge(dataStructure);
    opME.addEdge(start, end, center, curve);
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
