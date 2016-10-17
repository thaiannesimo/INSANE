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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to make rectangular holes using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 21 jan 2009
 */
public class MakeRectangularHoleMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;
  private IPoint3d point;
  private Vertex v1;
  private Vertex v2;
  private Face faceOriginal;
  private Face faceHole;
  private int clicks = 0;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public MakeRectangularHoleMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMRHMsg1"));
  }

  /**
   * The execute method.<br>
   * It adds points using the mouse to enter its coords.
   */
  public void execute() {
    clicks++;

    countClicks();

    if ((v1 != null) && (v2 != null)) {
      makeRectangularHole();
    }
  }

  /**
   * Gets a point of the view and verify if it's a vertex. If it's not, makes a
   * new vertex with the points coordinates.
   */
  private void getVertex() {
    point = da.getWorldPoint();
    controller.select(point);

    if (!controller.getSelectedVerticesList().isEmpty()) {

      point = controller.getSelectedVerticesList().get(0).getCoords();

    } else {

      if (dataStructure.getVerticesList().size() == 0) {
        InitHEDS opMVFS = new InitHEDS(dataStructure);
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
        da.setClickedCommand(new MakeRectangularHoleMouseCommand(intFrame));
      }
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMRHMsg2"));
    }

    if (clicks == 2) {
      da.recompose();
      da.display();
      getVertex();

      v1 = dataStructure.getVertex(point);
      v1.setCtrlVertex(false);
      v1.setNotMovable(false);

      if (this.hasOnlyStraightEdges(faceOriginal)) {
        if (dataStructure.isVertexOnFace(v1, faceOriginal)) {
          PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
          pr.setInitialPoint(point);
          da.setMovedCommand(pr);
          ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMRHMsg3"));
        } else {
          clicks--;
          RemoveVertex opKV = new RemoveVertex(dataStructure);
          opKV.removeVertex(dataStructure.getVerticesList().getLast().getId());
          v1 = null;
        }
      } else {
        PreviewRectangleCommand pr = new PreviewRectangleCommand(intFrame);
        pr.setInitialPoint(point);
        da.setMovedCommand(pr);
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMRHMsg3"));
      }
    }

    if (clicks == 3) {
      da.recompose();
      da.display();
      getVertex();

      v2 = dataStructure.getVertex(point);
      v2.setCtrlVertex(false);
      v2.setNotMovable(false);

      if (this.hasOnlyStraightEdges(faceOriginal)) {
        if (dataStructure.isVertexOnFace(v2, faceOriginal)) {
          da.setMovedCommand(null);
          da.setShape(null);
          da.setClickedCommand(new MakeRectangularHoleMouseCommand(intFrame));
          ((InsaneInterface) intFrame.getOwner()).getStatusBar()
              .addText(bundle.getString("cmdMRHMsg1") + bundle.getString("cmdOR"));
          ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
        } else {
          clicks--;
          RemoveVertex opKV = new RemoveVertex(dataStructure);
          opKV.removeVertex(dataStructure.getVerticesList().getLast().getId());
          v2 = null;
        }
      } else {
        da.setMovedCommand(null);
        da.setShape(null);
        da.setClickedCommand(new MakeRectangularHoleMouseCommand(intFrame));
        ((InsaneInterface) intFrame.getOwner()).getStatusBar()
            .addText(bundle.getString("cmdMRHMsg1") + bundle.getString("cmdOR"));
        ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));
      }
    }
  }

  /**
   * Makes a rectangular hole using the two selected vertices.
   */
  private void makeRectangularHole() {
    // creates the vertices of the rectangle
    LinkedList<Vertex> vList = new LinkedList<Vertex>();
    ConstructVertex opMV = new ConstructVertex(dataStructure);

    vList.add(dataStructure.getVertex(v1.getCoords()));

    IPoint3d p1 = new IPoint3d(v2.getCoords().getX(), v1.getCoords().getY(), v1.getCoords().getZ());
    opMV.addVertex(p1);
    vList.add(dataStructure.getVertex(p1));

    vList.add(dataStructure.getVertex(v2.getCoords()));

    IPoint3d p2 = new IPoint3d(v1.getCoords().getX(), v2.getCoords().getY(), v2.getCoords().getZ());
    opMV.addVertex(p2);
    vList.add(dataStructure.getVertex(p2));

    // creates the edges and the rectangular face
    ConstructFace opMF = new ConstructFace(dataStructure);
    opMF.addFaceByVertices(vList);
    faceHole = dataStructure.getFacesList().getLast();

    // kills the internal face and creates the hole on the original face
    CreateHole opKFME = new CreateHole(dataStructure);
    opKFME.makeHole(faceOriginal, faceHole);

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
   * @return true if the face contains only straight edges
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
