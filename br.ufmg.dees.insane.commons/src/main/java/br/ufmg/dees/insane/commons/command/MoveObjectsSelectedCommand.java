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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * A command to move objects.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class MoveObjectsSelectedCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d basePoint;
  private IPoint3d finalPoint;
  private int clicks = 0;
  private ArrayList<Vertex> verticesList;
  private ArrayList<Edge> edgesList;
  private double deltaX;
  private double deltaY;
  private double deltaZ;

  // *************************************************************************************************************************************

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public MoveObjectsSelectedCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.verticesList = controller.getSelectedVerticesList();
    this.edgesList = controller.getSelectedEdgesList();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMOMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    clicks++;
    countClicks();
  }

  /**
   * Decides what to do, depending on the number of clicks.
   */
  private void countClicks() {

    if (clicks == 1) {
      basePoint = da.getWorldPoint();
      da.recompose();
      da.display();
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMOMsg2"));
    }

    if (clicks == 2) {
      finalPoint = da.getWorldPoint();
      move();
      controller.deSelectAll();
      da.recompose();
      da.display();
      clicks = 0;
      da.setClickedCommand(new CancelCommand(intFrame));
    }

  }

  /**
   * Moves the selected object(s).
   */
  private void move() {
    deltaX = finalPoint.getX() - basePoint.getX();
    deltaY = finalPoint.getY() - basePoint.getY();
    deltaZ = finalPoint.getZ() - basePoint.getZ();

    if (edgesList.size() != 0) {
      for (int i = 0; i < edgesList.size(); i++) {
        if (!verticesList.contains(edgesList.get(i).getVStart())) {
          verticesList.add(edgesList.get(i).getVStart());
        }

        if (!verticesList.contains(edgesList.get(i).getVEnd())) {
          verticesList.add(edgesList.get(i).getVEnd());
        }
      }
    }

    for (int i = 0; i < edgesList.size(); i++) {
      moveEdge(edgesList.get(i));
    }
    for (int i = 0; i < verticesList.size(); i++) {
      moveVertex(verticesList.get(i));
    }
  }

  /**
   * This method moves the selected vertex.
   * 
   * @param v the vertex to move
   * @return the vertex moved
   */
  private Vertex moveVertex(Vertex v) {
    Vertex prov = v;
    IPoint3d coord = v.getCoords();

    double x = coord.getX() + deltaX;
    double y = coord.getY() + deltaY;
    double z = coord.getZ() + deltaZ;

    IPoint3d coords = new IPoint3d(x, y, z);

    if (dataStructure.getVertex(coords) == null) {
      v.setCoords(coords);
    } else {
      dataStructure.removeVertexList(prov);
      v = dataStructure.getVertex(coords);
    }

    // v.setCoords(coords);

    return v;
  }

  /**
   * This method moves the selected edge.
   * 
   * @param e the edge to move
   */
  private void moveEdge(Edge e) {
    Curve curve = e.getShapeCurve();

    if (curve instanceof Circle) {
      // move the center point
      Vertex center = this.moveVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getCenter()));
      verticesList.remove((Vertex) center);
      ((Circle) e.getShapeCurve()).setCenter(center.getCoords());
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((Circle) e.getShapeCurve()).getPStart()));
      verticesList.remove((Vertex) start);
      ((Circle) e.getShapeCurve()).setPStart(start.getCoords());
      // redo the circle
      ((Circle) e.getShapeCurve()).makeAuxiliarPoints();
    } else if (curve instanceof Arc) {
      // move the center point
      Vertex center = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getCenter()));
      verticesList.remove((Vertex) center);
      ((Arc) e.getShapeCurve()).setCenter(center.getCoords());
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getStart()));
      verticesList.remove((Vertex) start);
      ((Arc) e.getShapeCurve()).setStart(start.getCoords());
      // move the end point
      Vertex end = this.moveVertex(dataStructure.getVertex(((Arc) e.getShapeCurve()).getEnd()));
      verticesList.remove((Vertex) end);
      ((Arc) e.getShapeCurve()).setEnd(end.getCoords());
      // redo the arc
      ((Arc) e.getShapeCurve()).makeAuxiliarPoints();
    } else if (curve instanceof QuadraticCurve) {
      // move the control point
      Vertex control = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getControlPoint()));
      verticesList.remove((Vertex) control);
      ((QuadraticCurve) e.getShapeCurve()).setControlPoint((control.getCoords()));
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPIni()));
      verticesList.remove((Vertex) start);
      ((QuadraticCurve) e.getShapeCurve()).setPIni(start.getCoords());
      // move the end point
      Vertex end = this.moveVertex(dataStructure.getVertex(((QuadraticCurve) e.getShapeCurve()).getPEnd()));
      verticesList.remove((Vertex) end);
      ((QuadraticCurve) e.getShapeCurve()).setPEnd(end.getCoords());
      // redo the quadratic curve
      ((QuadraticCurve) e.getShapeCurve()).discrete();
    } else if (curve instanceof CubicCurve) {
      // move the control point 1
      Vertex control = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint1()));
      verticesList.remove((Vertex) control);
      ((CubicCurve) e.getShapeCurve()).setCtrl1(control.getCoords());
      // move the control point 2
      Vertex control2 = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getControlPoint2()));
      verticesList.remove((Vertex) control2);
      ((CubicCurve) e.getShapeCurve()).setCtrl2(control2.getCoords());
      // move the start point
      Vertex start = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPIni()));
      verticesList.remove((Vertex) start);
      ((CubicCurve) e.getShapeCurve()).setPIni(start.getCoords());
      // move the end point
      Vertex end = this.moveVertex(dataStructure.getVertex(((CubicCurve) e.getShapeCurve()).getPEnd()));
      verticesList.remove((Vertex) end);
      ((CubicCurve) e.getShapeCurve()).setPEnd(end.getCoords());
      // redo the cubic curve
      ((CubicCurve) e.getShapeCurve()).discrete();
    } else if (curve == null) {

      // move the start point
      if (verticesList.contains(e.getVStart())) {
        Vertex start = this.moveVertex(e.getVStart());
        verticesList.remove((Vertex) start);
        e.setVStart(start);
      }
      // move the end point
      if (verticesList.contains(e.getVEnd())) {
        Vertex end = this.moveVertex(e.getVEnd());
        verticesList.remove((Vertex) end);
        e.setVEnd(end);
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
