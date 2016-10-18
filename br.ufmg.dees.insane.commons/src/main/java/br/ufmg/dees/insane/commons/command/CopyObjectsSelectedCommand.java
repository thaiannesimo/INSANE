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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

/**
 * A command to copy objects.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 17 fev 2009
 */
public class CopyObjectsSelectedCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d basePoint;
  private IPoint3d finalPoint;
  private int clicks = 0;
  private ArrayList<String> verticesList;
  private ArrayList<String> edgesList;
  private ArrayList<String> facesList;
  private ArrayList<String> movedsVerticesList;
  private ArrayList<String> newVerticesList;
  private double deltaX;
  private double deltaY;
  private double deltaZ;
  private Face face;
  private boolean hasFaces;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public CopyObjectsSelectedCommand(InternalInterface parent, boolean hasFaces) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    this.hasFaces = hasFaces;
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdCOMsg1"));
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
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdCOMsg2"));
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(basePoint);
      da.setMovedCommand(pl);
    }

    if (clicks == 2) {
      finalPoint = da.getWorldPoint();
      copy();
      controller.deSelectAll();
      da.recompose();
      da.display();
      clicks = 0;
      da.setMovedCommand(null);
      da.setClickedCommand(new CancelCommand(intFrame));
    }

  }

  /**
   * Copies the selected object(s).
   */
  private void copy() {
    verticesList = new ArrayList<String>();
    edgesList = new ArrayList<String>();
    facesList = new ArrayList<String>();

    movedsVerticesList = new ArrayList<String>();

    newVerticesList = new ArrayList<String>();

    for (int i = 0; i < controller.getSelectedVerticesList().size(); i++) {
      verticesList.add(controller.getSelectedVerticesList().get(i).getId());
    }
    for (int i = 0; i < controller.getSelectedEdgesList().size(); i++) {
      edgesList.add(controller.getSelectedEdgesList().get(i).getId());
    }
    if (hasFaces) {
      for (int i = 0; i < controller.getSelectedFacesList().size(); i++) {
        facesList.add(controller.getSelectedFacesList().get(i).getId());
      }
    }

    deltaX = finalPoint.getX() - basePoint.getX();
    deltaY = finalPoint.getY() - basePoint.getY();
    deltaZ = finalPoint.getZ() - basePoint.getZ();

    if (hasFaces) {
      for (int i = 0; i < facesList.size(); i++) {
        copyFace(dataStructure.getFace(facesList.get(i)));
      }
    }
    for (int i = 0; i < edgesList.size(); i++) {
      copyEdge(edgesList.get(i));
    }

    for (int i = 0; i < verticesList.size(); i++) {
      copyVertex(verticesList.get(i));
    }

  }

  /**
   * This method copies the selected vertex.
   * 
   * @param id the id of the vertex
   * @return the vertex copied
   */
  private Vertex copyVertex(String id) {
    movedsVerticesList.add(id);
    Vertex v = dataStructure.getVertex(id);
    IPoint3d p = new IPoint3d(v.getCoords());
    Vertex newV = new Vertex();

    double x = p.getX() + deltaX;
    double y = p.getY() + deltaY;
    double z = p.getZ() + deltaZ;

    IPoint3d coords = new IPoint3d(x, y, z);

    ConstructVertex opMV = new ConstructVertex(dataStructure);
    opMV.addVertex(coords);
    newV = opMV.getVertex();

    if (v.isCtrlVertex()) {
      newV.setCtrlVertex(true);
    }

    if (v.isNotMovable()) {
      newV.setNotMovable(true);
    }

    newVerticesList.add(newV.getId());

    return newV;
  }

  /**
   * This method copies the selected edge.
   * 
   * @param id the id of the edge
   * @return the copied edge
   */
  private Edge copyEdge(String id) {
    Edge e = dataStructure.getEdge(id);
    Curve curve = e.getShapeCurve();
    Edge edge = new Edge();

    if (curve == null) {
      // copy the start point
      Vertex start;
      if (movedsVerticesList.contains(e.getVStart().getId())) {
        start = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVStart().getId())));
      } else {
        start = copyVertex(e.getVStart().getId());
      }
      // copy the end point
      Vertex end;
      if (movedsVerticesList.contains(e.getVEnd().getId())) {
        end = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVEnd().getId())));
      } else {
        end = copyVertex(e.getVEnd().getId());
      }
      // make a new straight edge
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end);
      edge = dataStructure.getEdgesList().getLast();
    } else if (curve instanceof Circle) {
      // copy the center point
      Vertex center;
      if (movedsVerticesList.contains(e.getCenter())) {
        center = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getCenter().getId())));
      } else {
        center = copyVertex(e.getCenter().getId());
      }
      // copy the start point
      Vertex start;
      if (movedsVerticesList.contains(e.getVStart().getId())) {
        start = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVStart().getId())));
      } else {
        start = copyVertex(e.getVStart().getId());
      }
      // make a new circle
      Circle circle = new Circle(center.getCoords(), start.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, start, center, circle);
      edge = dataStructure.getEdgesList().getLast();
    } else if (curve instanceof Arc) {
      // copy the center point
      Vertex center;
      if (movedsVerticesList.contains(e.getCenter())) {
        center = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getCenter().getId())));
      } else {
        center = copyVertex(e.getCenter().getId());
      }
      // copy the start point
      Vertex start;
      if (movedsVerticesList.contains(e.getVStart().getId())) {
        start = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVStart().getId())));
      } else {
        start = copyVertex(e.getVStart().getId());
      }
      // copy the end point
      Vertex end;
      if (movedsVerticesList.contains(e.getVEnd().getId())) {
        end = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVEnd().getId())));
      } else {
        end = copyVertex(e.getVEnd().getId());
      }
      // make a new arc
      IPoint3d aux = new IPoint3d(center.getCoords().getX() + 10, center.getCoords().getY(), center.getCoords().getZ());
      Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), aux);
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, center, arc);
      edge = dataStructure.getEdgesList().getLast();
    } else if (curve instanceof QuadraticCurve) {
      // copy the control point
      Vertex control;
      if (movedsVerticesList.contains(e.getControl1().getId())) {
        control = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getControl1().getId())));
      } else {
        control = copyVertex(e.getControl1().getId());
      }
      // copy the start point
      Vertex start;
      if (movedsVerticesList.contains(e.getVStart().getId())) {
        start = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVStart().getId())));
      } else {
        start = copyVertex(e.getVStart().getId());
      }
      // copy the end point
      Vertex end;
      if (movedsVerticesList.contains(e.getVEnd().getId())) {
        end = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVEnd().getId())));
      } else {
        end = copyVertex(e.getVEnd().getId());
      }
      // make a new quadratic curve
      QuadraticCurve quad = new QuadraticCurve(start.getCoords(), control.getCoords(), end.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, control, null, quad);
      edge = dataStructure.getEdgesList().getLast();
    } else if (curve instanceof CubicCurve) {
      // copy the control point 1
      Vertex control1;
      if (movedsVerticesList.contains(e.getControl1().getId())) {
        control1 = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getControl1().getId())));
      } else {
        control1 = copyVertex(e.getControl1().getId());
      }
      // copy the control point 2
      Vertex control2;
      if (movedsVerticesList.contains(e.getControl2().getId())) {
        control2 = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getControl2().getId())));
      } else {
        control2 = copyVertex(e.getControl2().getId());
      }
      // copy the start point
      Vertex start;
      if (movedsVerticesList.contains(e.getVStart().getId())) {
        start = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVStart().getId())));
      } else {
        start = copyVertex(e.getVStart().getId());
      }
      // copy the end point
      Vertex end;
      if (movedsVerticesList.contains(e.getVEnd().getId())) {
        end = dataStructure.getVertex(newVerticesList.get(movedsVerticesList.indexOf(e.getVEnd().getId())));
      } else {
        end = copyVertex(e.getVEnd().getId());
      }
      // make a new quadratic curve
      CubicCurve cubic = new CubicCurve(start.getCoords(), control1.getCoords(), control2.getCoords(), end.getCoords());
      ConstructEdge opME = new ConstructEdge(dataStructure);
      opME.addEdge(start, end, control1, control2, cubic);
      edge = dataStructure.getEdgesList().getLast();
    }
    return edge;
  }

  /**
   * This method copies the face.
   * 
   * @param f the face to copy
   */
  private void copyFace(Face f) {
    for (int i = 0; i < f.getLoopList().size(); i++) {
      boolean isCircle = false;
      Edge e = new Edge();
      ArrayList<Edge> copiedEdgesForFaceList = new ArrayList<Edge>();
      // coping the edges (and vertices) of the face
      if (f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) { // if
                                                                                                         // it's
                                                                                                         // a
                                                                                                         // circle
        isCircle = true;
        e = this.copyEdge(f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge().getId());
        this.edgesList.remove((Edge) f.getLoopList().get(i).getHalfEdgeList().get(0).getEdge());

        Circle auxCurve = (Circle) e.getShapeCurve();
        int np = auxCurve.getAuxiliarPoints().length;
        for (int a = 0; a < (np - 1); a++) {
          IPoint3d coord1 = auxCurve.getAuxiliarPoints()[a];
          IPoint3d coord2 = auxCurve.getAuxiliarPoints()[a + 1];
          Vertex v1 = new Vertex("", coord1);
          Vertex v2 = new Vertex("", coord2);
          Edge aux = new Edge(v1, v2);
          copiedEdgesForFaceList.add(aux);
        }
        IPoint3d coord1 = auxCurve.getAuxiliarPoints()[0];
        IPoint3d coord2 = auxCurve.getAuxiliarPoints()[np - 1];
        Vertex v1 = new Vertex("", coord1);
        Vertex v2 = new Vertex("", coord2);
        Edge aux = new Edge(v1, v2);
        copiedEdgesForFaceList.add(aux);
      } else { // if it isn't a circle
        isCircle = false;
        LinkedList<Edge> edgesOfFaceList = new LinkedList<Edge>();
        for (int j = 0; j < f.getLoopList().get(i).getHalfEdgeList().size(); j++) {
          if (!edgesOfFaceList.contains((Edge) f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge())) {
            edgesOfFaceList.add(f.getLoopList().get(i).getHalfEdgeList().get(j).getEdge());
          }
        }
        for (int j = 0; j < edgesOfFaceList.size(); j++) {
          e = this.copyEdge(edgesOfFaceList.get(j).getId());
          copiedEdgesForFaceList.add(e);
          this.edgesList.remove((Edge) edgesOfFaceList.get(j));
        }
      }

      // composing the face
      LinkedList<HalfEdge> heList = dataStructure.getHalfEdgesToFace(copiedEdgesForFaceList);
      if (i == 0) { // if external loop, create new face
        ConstructFace opMF = new ConstructFace(dataStructure);
        opMF.addFace(heList);
        if (isCircle) {
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
          dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);
        }
        face = dataStructure.getFacesList().getLast();
      } else { // if internal loop, add hole to the face
        /*
         * Loop loop = new Loop(); loop.setHalfEdgeList(heList);
         * face.getLoopList().add(loop); if (isCircle) {
         * dataStructure.getFacesList().getLast().getLoopList().get(i).
         * getHalfEdgeList().get(0).setEdge(e);
         * dataStructure.getFacesList().getLast().getLoopList().get(i).
         * getHalfEdgeList().get(0).setVertex(e.getVStart());
         * dataStructure.getFacesList().getLast().getLoopList().get(i).
         * setHalfEdgeList(heList); }
         */
        if (isCircle) {
          Loop loop = new Loop();
          loop.setHalfEdgeList(heList);
          face.getLoopList().add(loop);
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setEdge(e);
          dataStructure.getFacesList().getLast().getLoopList().get(i).getHalfEdgeList().get(0).setVertex(e.getVStart());
          dataStructure.getFacesList().getLast().getLoopList().get(i).setHalfEdgeList(heList);

        } else {

          ConstructFace opMF = new ConstructFace(dataStructure);
          opMF.addFace(heList);
          Face faceHole = dataStructure.getFacesList().getLast();

          CreateHole opKFME = new CreateHole(dataStructure);
          opKFME.makeHole(face, faceHole);

        }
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
