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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ResourceBundle;

/**
 * A command to add rectangles using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 16 jan 2009
 */
public class DrawFaceRecMouseCommand implements Command {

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
  public DrawFaceRecMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFRMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    clicks++;

    countClicks();

    if ((v1 != null) && (v2 != null)) {
      makeRecFace();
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
        InitHEDS opMVFS = new InitHEDS(dataStructure);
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
      da.recompose();
      da.display();
      getVertex();
      dataStructure.getVertex(point).setCtrlVertex(false);
      dataStructure.getVertex(point).setNotMovable(false);
      v1 = dataStructure.getVertex(point);
      PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
      pr.setInitialPoint(point);
      da.setMovedCommand(pr);
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDFRMsg2"));
    }

    if (clicks == 2) {
      da.recompose();
      da.display();
      getVertex();
      dataStructure.getVertex(point).setCtrlVertex(false);
      dataStructure.getVertex(point).setNotMovable(false);
      v2 = dataStructure.getVertex(point);
      v2.getCoords().setZ(v1.getCoords().getZ());
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawFaceRecMouseCommand(intFrame));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdOR") + bundle.getString("cmdRight"));
    }

  }

  /**
   * Makes a rectangular face using the two selected vertices.
   */
  private void makeRecFace() {
    // creates the vertices of the rectangle
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    ConstructVertex opMV = new ConstructVertex(this.dataStructure);

    vList.add(this.dataStructure.getVertex(v1.getCoords()));

    IPoint3d p1 = new IPoint3d(v2.getCoords().getX(), v1.getCoords().getY(), v1.getCoords().getZ());
    opMV.addVertex(p1);
    vList.add(this.dataStructure.getVertex(p1));

    vList.add(this.dataStructure.getVertex(v2.getCoords()));

    IPoint3d p2 = new IPoint3d(v1.getCoords().getX(), v2.getCoords().getY(), v1.getCoords().getZ());
    opMV.addVertex(p2);
    vList.add(this.dataStructure.getVertex(p2));

    // creates the edges and the rectangular face
    ConstructFace opMF = new ConstructFace(this.dataStructure);
    opMF.addFaceByVertices(vList);
    controller.setModel(this.dataStructure);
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
