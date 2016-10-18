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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ResourceBundle;

/**
 * A command to add circles using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 18 dez 2008
 * @version 16 April 2009
 */
public class DrawFaceCirMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex vertex;
  private Vertex center;
  private double ray;
  private int clicks = 0;
  private LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawFaceCirMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFCMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    clicks++;

    countClicks();

    if ((center != null) && (vertex != null) && (ray != 0)) {
      makeCircularFace();
    }

    controller.deSelectAll();
  }

  /**
   * Gets a point of the view and verify if it's a vertex. If it's not, it makes
   * a new vertex with the point's coordinates.
   */
  private void getVertex() {
    point = da.getWorldPoint();
    controller.select(point);

    if (!controller.getSelectedVerticesList().isEmpty()) {

      point = controller.getSelectedVerticesList().get(0).getCoords();

      // if Z is locked, get its value;
      if (((IView) controller.getView()).getViewState().isZLocked()) {
        point.setZ(((IView) controller.getView()).getViewState().getZ());
      }

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHeds opMVFS = new InitHeds(dataStructure);
        opMVFS.addVertex(point);
        Vertex v = dataStructure.getVertex(point);

        // if Z is locked, get its value;
        if (((IView) controller.getView()).getViewState().isZLocked()) {
          v.getCoords().setZ(((IView) controller.getView()).getViewState().getZ());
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
        Vertex v = dataStructure.getVertex(point);

        // if Z is locked, get its value;
        if (((IView) controller.getView()).getViewState().isZLocked()) {
          v.getCoords().setZ(((IView) controller.getView()).getViewState().getZ());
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
      da.recompose();
      da.display();
      getVertex();
      dataStructure.getVertex(point).setCtrlVertex(true);
      dataStructure.getVertex(point).setNotMovable(true);
      center = dataStructure.getVertex(point);
      PreviewCircleCommand pc = new PreviewCircleCommand(intFrame);
      pc.setCenterPoint(center.getCoords());
      da.setMovedCommand(pc);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFCMsg2"));
    }
    if (clicks == 2) {
      da.recompose();
      da.display();
      getVertex();
      dataStructure.getVertex(point).setCtrlVertex(false);
      dataStructure.getVertex(point).setNotMovable(false);
      dataStructure.getVertex(point).getCoords().setZ(center.getCoords().getZ());

      vertex = dataStructure.getVertex(point);

      ray = (center.getCoords()).distance(vertex.getCoords());
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawFaceCirMouseCommand(intFrame));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDFCMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
    }

  }

  /**
   * Makes a circular face.
   */
  private void makeCircularFace() {
    for (double a = 0; a < 2 * Math.PI; a += 2 * Math.PI / 100) {
      double x = ray * Math.cos(a) + center.getCoords().getX();
      double y = ray * Math.sin(a) + center.getCoords().getY();

      IPoint3d point = new IPoint3d();
      point.setX(x);
      point.setY(y);
      point.setZ(center.getCoords().getZ());

      pList.add(point);
    }

    Circle curve = new Circle(center.getCoords(), vertex.getCoords());
    Vertex v = dataStructure.getVertex(vertex.getCoords());
    ConstructEdge opME = new ConstructEdge(dataStructure);
    opME.addEdge(v, v, center, curve);

    Edge edge = dataStructure.getEdgesList().getLast();

    ConstructFace opMF = new ConstructFace(dataStructure);
    opMF.addCircularFace(edge);

    controller.setModel(dataStructure);
    da.recompose();
    da.display();

    pList.clear();
    clicks = 0;

  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
