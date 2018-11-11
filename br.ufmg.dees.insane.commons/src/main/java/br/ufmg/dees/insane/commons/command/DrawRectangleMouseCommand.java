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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ListIterator;
import java.util.ResourceBundle;

/**
 * A command to add rectangles using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 16 jan 2009
 */
public class DrawRectangleMouseCommand implements Command {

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
  public DrawRectangleMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    clicks++;

    countClicks();

    if ((v1 != null) && (v2 != null)) {
      makeRectangle();
    }

    controller.deSelectAll();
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
            v1 = controller.getSelectedVerticesList().get(i);
            aux = true;
          } else if (clicks == 2) {
            v2 = controller.getSelectedVerticesList().get(i);
            aux = true;
          }
        }
      }

      if (!aux) {
        ConstructVertex opMv = new ConstructVertex(dataStructure);
        opMv.addVertex(point);

        if (clicks == 1) {
          v1 = dataStructure.getVerticesList().getLast();
        } else if (clicks == 2) {
          v2 = dataStructure.getVerticesList().getLast();
        }
      }

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHeds opMvfs = new InitHeds(dataStructure);
        opMvfs.addVertex(point);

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

        ConstructVertex opMv = new ConstructVertex(dataStructure);
        opMv.addVertex(point);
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
   * Returns the vertex. If there is only control vertex, null is returned.
   * 
   * @param p3dn the vertex coordinates
   * @return vertex.
   */
  public Vertex getVertex(IPoint3d p3dn) {
    double tolerance = 0.0000001;
    ListIterator<Vertex> itr = dataStructure.getVerticesList().listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      IPoint3d p3de = v.getCoords();
      if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
        if (!v.isCtrlVertex()) {
          return v;
        }
      }
      if (Math.abs(p3de.getX() - p3dn.getX()) <= tolerance && Math.abs(p3de.getY() - p3dn.getY()) <= tolerance
          && Math.abs(p3de.getZ() - p3dn.getZ()) <= tolerance) {
        if (!v.isCtrlVertex()) {
          return v;
        }
      }
    }
    return null;
  }
  
  /**
   * Decides what to do, depending on the number of clicks.
   */
  private void countClicks() {

    if (clicks == 1) {
      controller.deSelectAll();
      getVertex();
      v1.setCtrlVertex(false);
      v1.setNotMovable(false);
      PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
      pr.setInitialPoint(point);
      da.setMovedCommand(pr);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDRMsg2"));
    }

    if (clicks == 2) {
      getVertex();
      v2.setCtrlVertex(false);
      v2.setNotMovable(false);
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawRectangleMouseCommand(intFrame));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDRMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
    }

  }

  /**
   * Makes a rectangle using the two selected vertices.
   */
  private void makeRectangle() {
    // creates the vertices of the rectangle
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    ConstructVertex opMv = new ConstructVertex(dataStructure);

    vList.add(v1);

    IPoint3d p1 = new IPoint3d(v2.getCoords().getX(), v1.getCoords().getY(), v1.getCoords().getZ());
    if (dataStructure.verifyVertex(p1)) {
      opMv.addVertex(p1);
      vList.add(dataStructure.getVerticesList().getLast());
    } else {
      Vertex vP1 = getVertex(p1);
      if (vP1 == null) {
        opMv.addVertex(p1);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        vList.add(vP1);
      }
    }

    vList.add(v2);

    IPoint3d p2 = new IPoint3d(v1.getCoords().getX(), v2.getCoords().getY(), v2.getCoords().getZ());
    if (dataStructure.verifyVertex(p2)) {
      opMv.addVertex(p2);
      vList.add(dataStructure.getVerticesList().getLast());
    } else {
      Vertex vP2 = getVertex(p2);
      if (vP2 == null) {
        opMv.addVertex(p2);
        vList.add(dataStructure.getVerticesList().getLast());
      } else {
        vList.add(vP2);
      }
    }

    ConstructEdge opMe = new ConstructEdge(dataStructure);
    opMe.addEdge(vList.get(0), vList.get(1));
    opMe.addEdge(vList.get(1), vList.get(2));
    opMe.addEdge(vList.get(2), vList.get(3));
    opMe.addEdge(vList.get(3), vList.get(0));
    v1 = new Vertex();
    v1 = new Vertex();
    clicks = 0;
    point = new IPoint3d();
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}