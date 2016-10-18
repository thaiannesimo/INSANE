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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveVertex;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to make circular holes using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 30 jan 2009
 */
public class MakeCircularHoleMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex vertex;
  private Vertex center;
  private double ray;
  private Face faceOriginal;
  private PreviewCircleCommand pc;
  private int clicks = 0;
  private LinkedList<IPoint3d> pList = new LinkedList<IPoint3d>();

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public MakeCircularHoleMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMCHMsg1"));
  }

  /**
   * The execute method.
   */
  public void execute() {
    clicks++;

    countClicks();

    if ((center != null) && (vertex != null) && (ray != 0)) {
      makeCircularHole();
    }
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

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHeds opMVFS = new InitHeds(dataStructure);
        opMVFS.addVertex(point);

        // if Z is locked, get its value;
        if (((IView) controller.getView()).getViewState().isZLocked()) {
          dataStructure.getVerticesList().getLast().getCoords()
              .setZ(((IView) controller.getView()).getViewState().getZ());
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

        // if Z is locked, get its value;
        if (((IView) controller.getView()).getViewState().isZLocked()) {
          dataStructure.getVerticesList().getLast().getCoords()
              .setZ(((IView) controller.getView()).getViewState().getZ());
        }

        ConstructVertex opMV = new ConstructVertex(dataStructure);
        opMV.addVertex(point);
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
      point = da.getWorldPoint();
      controller.select(point);
      if (!controller.getSelectedFacesList().isEmpty()) {
        faceOriginal = dataStructure.getFace(controller.getSelectedFacesList().get(0).getId());
      } else {
        JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdMRHMsg4"), "Ooops...", 2);
        controller.deSelectAll();
        clicks = 0;
        da.setClickedCommand(new MakeCircularHoleMouseCommand(intFrame));
      }
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMCHMsg2"));
    }

    if (clicks == 2) {
      da.recompose();
      da.display();
      getVertex();

      center = dataStructure.getVertex(point);
      center.setCtrlVertex(true);
      center.setNotMovable(true);

      if (this.hasOnlyStraightEdges(faceOriginal)) {
        if (dataStructure.isVertexOnFace(center, faceOriginal)) {
          pc = new PreviewCircleCommand(intFrame);
          pc.setCenterPoint(center.getCoords());
          da.setMovedCommand(pc);
        } else {
          clicks--;
          RemoveVertex opKV = new RemoveVertex(dataStructure);
          opKV.removeVertex(dataStructure.getVerticesList().getLast().getId());
          center = null;
        }
      } else {
        pc = new PreviewCircleCommand(intFrame);
        pc.setCenterPoint(center.getCoords());
        da.setMovedCommand(pc);
      }
    }

    if (clicks == 3) {
      int control = 0;

      da.recompose();
      da.display();
      getVertex();

      vertex = dataStructure.getVertex(point);
      vertex.setCtrlVertex(false);

      for (int i = 0; i < pc.getAuxiliarPoints().length; i++) {
        Vertex v = new Vertex("", pc.getAuxiliarPoints()[i]);
        if (dataStructure.isVertexOnFace(v, faceOriginal)) {
          control++;
        }
      }

      if (this.hasOnlyStraightEdges(faceOriginal)) {
        if (dataStructure.isVertexOnFace(vertex, faceOriginal) && control == pc.getAuxiliarPoints().length) {
          ray = (center.getCoords()).distance(vertex.getCoords());
          da.setMovedCommand(null);
          da.setShape(null);
          da.setClickedCommand(new MakeCircularHoleMouseCommand(intFrame));
          ((InsaneInterface) intFrame.getOwner()).getStatusBar()
              .addText(bundle.getString("cmdMCHMsg1") + bundle.getString("cmdOR"));
          ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
        } else {
          clicks--;
          RemoveVertex opKV = new RemoveVertex(dataStructure);
          opKV.removeVertex(dataStructure.getVerticesList().getLast().getId());
          vertex = null;
          ray = 0;
        }
      } else {
        ray = (center.getCoords()).distance(vertex.getCoords());
        da.setMovedCommand(null);
        da.setShape(null);
        da.setClickedCommand(new MakeCircularHoleMouseCommand(intFrame));
        ((InsaneInterface) intFrame.getOwner()).getStatusBar()
            .addText(bundle.getString("cmdMCHMsg1") + bundle.getString("cmdOR"));
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
      }
    }
  }

  /**
   * Makes a circular hole using the two selected vertices.
   */
  private void makeCircularHole() {
    // creates the circular edge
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
    opME.addEdge(v, v, curve);
    Edge edge = dataStructure.getEdgesList().getLast();

    // kills the internal face and creates the hole on the original face
    CreateHole opKFME = new CreateHole(dataStructure);
    opKFME.makeCircularHole(faceOriginal, edge);

    controller.setModel(dataStructure);
    da.recompose();
    da.display();

    clicks = 0;
    controller.deSelectAll();
  }

  /**
   * Verifies if the face contains only straight edges.
   * 
   * @param f the face to verify
   * @return true if it contains only straight edges
   */
  public boolean hasOnlyStraightEdges(Face f) {
    boolean control = true;

    LinkedList<Edge> eList = new LinkedList<Edge>();

    for (int i = 0; i < f.getLoopList().size(); i++) {
      Loop loop = f.getLoopList().get(i);
      for (int j = 0; j < loop.getHalfEdgeList().size(); j++) {
        eList.add(loop.getHalfEdgeList().get(j).getEdge());
      }
    }

    for (int i = 0; i < eList.size(); i++) {
      if (eList.get(i).getShapeCurve() != null) {
        control = false;
      }
    }

    return control;
  }

  /** The undo method. */
  public void undo() {

  }

  /** The redo method. */
  public void redo() {

  }

}
