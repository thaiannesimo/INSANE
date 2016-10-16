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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

/**
 * A command to break edges (at 2 edges' intersection).
 * 
 * @author Vilela, Carlos Henrique Belem & Silveira, Marco Tulio
 * @since 27 abr 2009
 * @version 2 march 2011
 */
public class BreakEdgeAtIntersectionCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private ResourceBundle bundle;
  private static final double ERRORTOL = 0.001;

  /**
   * 
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public BreakEdgeAtIntersectionCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) parent.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
  }

  /**
   * The execute method.<br>
   */
  public void execute() {
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getLocale());
    boolean v = controller.getSelectedVerticesList().size() == 0;
    boolean e = controller.getSelectedEdgesList().size() == 2;
    boolean f = controller.getSelectedFacesList().size() == 0;

    da.removeAllCommands();

    if (v && e && f) {
      // getting the original edges and its faces (if they exist)
      Edge edge1 = controller.getSelectedEdgesList().get(0);
      Edge edge2 = controller.getSelectedEdgesList().get(1);
      ArrayList<Face> facesListE1 = controller.getModel().getFacesWithTheEdge(edge1);
      ArrayList<Face> facesListE2 = controller.getModel().getFacesWithTheEdge(edge2);

      if (intersects(edge1, edge2)) {
        // making the intersection point
        IPoint3d p = getIntersection(edge1, edge2);
        ConstructVertex opMV = new ConstructVertex(controller.getModel());
        opMV.addVertex(p);
        Vertex vertex = controller.getModel().getVerticesList().getLast();

        // removing the original edges
        RemoveEdge opKE = new RemoveEdge(controller.getModel());
        opKE.removeEdge(edge1.getId());
        opKE.removeEdge(edge2.getId());

        // creating the new edges
        ConstructEdge opME = new ConstructEdge(controller.getModel());
        opME.addEdge(edge1.getVStart(), vertex);
        Edge e1 = controller.getModel().getEdgesList().getLast();
        opME.addEdge(vertex, edge1.getVEnd());
        Edge e2 = controller.getModel().getEdgesList().getLast();
        opME.addEdge(edge2.getVStart(), vertex);
        Edge e3 = controller.getModel().getEdgesList().getLast();
        opME.addEdge(vertex, edge2.getVEnd());
        Edge e4 = controller.getModel().getEdgesList().getLast();

        // recreating the faces that use the broken edge 1 (if they exist)
        for (int j = 0; j < facesListE1.size(); j++) {

          // getting the original edges, without the divided edge
          ArrayList<Edge> eList = new ArrayList<Edge>();
          String id = facesListE1.get(j).getId();
          for (int k = 0; k < facesListE1.get(j).getLoopList().size(); k++) {
            for (int l = 0; l < facesListE1.get(j).getLoopList().get(k).getHalfEdgeList()
                .size(); l++) {
              Edge edgeOld = facesListE1.get(j).getLoopList().get(k).getHalfEdgeList().get(l)
                  .getEdge();
              // double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
              // double edgeID = Double.parseDouble(edge1.getId().trim());
              if (!edgeOld.isSimilarTo(edge1)) {
                eList.add(edgeOld);
              }
            }
          }

          // adding the new edges
          eList.add(e1);
          eList.add(e2);

          // recreating the old face
          LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
          heList = controller.getModel().getHalfEdgesToFace(eList);
          ConstructFace opMF = new ConstructFace(controller.getModel());
          opMF.addFace(heList);
          controller.getModel().getFacesList().getLast().setIndex(id);

        } // end of "for j"

        // recreating the faces that use the broken edge 2 (if they exist)
        for (int j = 0; j < facesListE2.size(); j++) {

          // getting the original edges, without the divided edge
          ArrayList<Edge> eList = new ArrayList<Edge>();
          String id = facesListE2.get(j).getId();
          for (int k = 0; k < facesListE2.get(j).getLoopList().size(); k++) {
            for (int l = 0; l < facesListE2.get(j).getLoopList().get(k).getHalfEdgeList()
                .size(); l++) {
              Edge edgeOld = facesListE2.get(j).getLoopList().get(k).getHalfEdgeList().get(l)
                  .getEdge();
              // double edgeOldID = Double.parseDouble(edgeOld.getId().trim());
              // double edgeID = Double.parseDouble(edge2.getId().trim());
              if (!edgeOld.isSimilarTo(edge2)) {
                eList.add(edgeOld);
              }
            }
          }

          // adding the new edges
          eList.add(e3);
          eList.add(e4);

          // recreating the old face
          LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
          heList = controller.getModel().getHalfEdgesToFace(eList);
          ConstructFace opMF = new ConstructFace(controller.getModel());
          opMF.addFace(heList);
          controller.getModel().getFacesList().getLast().setIndex(id);

        } // end of "for j"

        da.recompose();
        da.display();
        controller.deSelectAll();

      } else {
        JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBEAIMsg1"),
            bundle.getString("dlgDEError"), 1);
      }
    } else {
      JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBEAIMsg2"),
          bundle.getString("dlgDEError"), 1);
    }

    da.setRightClickedCommand(new CancelCommand(intFrame));
    da.setCursor();
    da.setShape(null);
    da.setMovedCommand(new DoesNothingCommand());
  }

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  /**
   * A method that checks if there is an intersection point of the two given
   * edges.
   * 
   * @param e1 the first edge
   * @param e2 the second edge
   * @return the result
   */
  public boolean intersects(Edge e1, Edge e2) {
    boolean control = false;

    IPoint3d vS1 = e1.getVStart().getCoords();
    IPoint3d vE1 = e1.getVEnd().getCoords();
    IPoint3d vS2 = e2.getVStart().getCoords();
    IPoint3d vE2 = e2.getVEnd().getCoords();

    double[] r1 = new double[3];
    r1[0] = vE1.getX() - vS1.getX();
    r1[1] = vE1.getY() - vS1.getY();
    r1[2] = vE1.getZ() - vS1.getZ();
    IVector vec1 = new IVector(r1);

    double[] r2 = new double[3];
    r2[0] = vE2.getX() - vS2.getX();
    r2[1] = vE2.getY() - vS2.getY();
    r2[2] = vE2.getZ() - vS2.getZ();
    IVector vec2 = new IVector(r2);

    if (Math.abs(vec1.dot(vec2)) != (vec1.norm() * vec2.norm())) {
      IPoint3d p = getIntersection(e1, e2);

      if (((p.getX() <= getMax(e1.getVStart().getCoords().getX(), e1.getVEnd().getCoords().getX()))
          & p.getX() >= getMin(e1.getVStart().getCoords().getX(), e1.getVEnd().getCoords().getX()))
          & ((p.getY() <= getMax(e1.getVStart().getCoords().getY(),
              e1.getVEnd().getCoords().getY()))
              & p.getY() >= getMin(e1.getVStart().getCoords().getY(),
                  e1.getVEnd().getCoords().getY()))
          & ((p.getZ() <= getMax(e1.getVStart().getCoords().getZ(),
              e1.getVEnd().getCoords().getZ()))
              & p.getZ() >= getMin(e1.getVStart().getCoords().getZ(),
                  e1.getVEnd().getCoords().getZ()))) {
        System.out.println("OK 2");
        if (((p.getX() <= getMax(e2.getVStart().getCoords().getX(),
            e2.getVEnd().getCoords().getX()))
            & p.getX() >= getMin(e2.getVStart().getCoords().getX(),
                e2.getVEnd().getCoords().getX()))
            & ((p.getY() <= getMax(e2.getVStart().getCoords().getY(),
                e2.getVEnd().getCoords().getY()))
                & p.getY() >= getMin(e2.getVStart().getCoords().getY(),
                    e2.getVEnd().getCoords().getY()))
            & ((p.getZ() <= getMax(e2.getVStart().getCoords().getZ(),
                e2.getVEnd().getCoords().getZ()))
                & p.getZ() >= getMin(e2.getVStart().getCoords().getZ(),
                    e2.getVEnd().getCoords().getZ()))) {

          control = true;
        }
      }
    }

    return control;
  }

  /**
   * @param n1 n1
   * @param n2 n2
   * @return max
   */
  public Double getMax(double n1, double n2) {
    double max = 0;
    if (n1 > n2) {
      max = n1;
    } else {
      max = n2;
    }
    return max;
  }

  /**
   * @param n1 n1
   * @param n2 n2
   * @return min
   */
  public Double getMin(double n1, double n2) {
    double min = 0;
    if (n1 < n2) {
      min = n1;
    } else {
      min = n2;
    }
    return min;
  }

  /**
   * A method to get the intersection point of two edges.
   * 
   * @param e1 the first edge
   * @param e2 the second edge
   * @return the intersection point
   */
  public IPoint3d getIntersection(Edge e1, Edge e2) {
    double x = 0.0;
    double y = 0.0;
    double z = 0.0;

    IPoint3d vS1 = e1.getVStart().getCoords();
    IPoint3d vE1 = e1.getVEnd().getCoords();

    IPoint3d vS2 = e2.getVStart().getCoords();
    IPoint3d vE2 = e2.getVEnd().getCoords();

    double r1 = vE1.getX() - vS1.getX();
    double r2 = vE1.getY() - vS1.getY();
    double r3 = vE1.getZ() - vS1.getZ();

    double vec1 = Math.sqrt((Math.pow(r1, 2) + Math.pow(r2, 2) + Math.pow(r3, 2)));

    double r4 = vE2.getX() - vS2.getX();
    double r5 = vE2.getY() - vS2.getY();
    double r6 = vE2.getZ() - vS2.getZ();

    double vec2 = Math.sqrt((Math.pow(r4, 2) + Math.pow(r5, 2) + Math.pow(r6, 2)));

    // XY
    double hxy2 = vec2 * ((vS2.getY() - vS1.getY()) * r1 - (vS2.getX() - vS1.getX()) * r2)
        / (r4 * r2 - r5 * r1);
    double hxy1 = ((vS2.getX() - vS1.getX()) * vec1 / r1) + (r4 * vec1 * hxy2 / (r1 * vec2));

    double z1 = vS1.getZ() + hxy1 * r3 / vec1;
    double z2 = vS2.getZ() + hxy2 * r6 / vec2;

    // XZ

    double hxz2 = vec2 * ((vS2.getZ() - vS1.getZ()) * r1 - (vS2.getX() - vS1.getX()) * r3)
        / (r4 * r3 - r6 * r1);
    double hxz1 = ((vS2.getX() - vS1.getX()) * vec1 / r1) + (r4 * vec1 * hxz2 / (r1 * vec2));

    double y1 = vS1.getY() + hxz1 * r2 / vec1;
    double y2 = vS2.getY() + hxz2 * r5 / vec2;

    // YZ

    double hyz2 = vec2 * ((vS2.getZ() - vS1.getZ()) * r2 - (vS2.getY() - vS1.getY()) * r3)
        / (r5 * r3 - r6 * r2);
    double hyz1 = ((vS2.getY() - vS1.getY()) * vec1 / r2) + (r5 * vec1 * hyz2 / (r2 * vec2));

    double x1 = vS1.getX() + hyz1 * r1 / vec1;
    double x2 = vS2.getX() + hyz2 * r4 / vec2;

    if (Math.abs(Math.abs(z1) - Math.abs(z2)) < ERRORTOL && (0 <= hxy1 && hxy1 <= vec1)
        && (0 <= hxy2 && hxy2 <= vec2)) {
      x = vS1.getX() + hxy1 * r1 / vec1;
      y = vS1.getY() + hxy1 * r2 / vec1;
      z = z1;

    } else if (Math.abs(Math.abs(y1) - Math.abs(y2)) < ERRORTOL && (0 <= hxz1 && hxz1 <= vec1)
        && (0 <= hxz2 && hxz2 <= vec2)) {

      x = vS1.getX() + hxz1 * r1 / vec1;
      y = y1;
      z = vS1.getZ() + hxz1 * r3 / vec1;

    } else if (Math.abs(Math.abs(x1) - Math.abs(x2)) < ERRORTOL && (0 <= hyz1 && hyz1 <= vec1)
        && (0 <= hyz2 && hyz2 <= vec2)) {

      x = x1;
      y = vS1.getY() + hyz1 * r2 / vec1;
      z = vS1.getZ() + hyz1 * r3 / vec1;

    } else {

      x = (((vS1.getY() - vS2.getY()) * r4 * r1) - (vS1.getX() * r2 * r4) + (vS2.getX() * r5 * r1))
          / (r5 * r1 - r2 * r4);
      y = (vS1.getY() - (vS1.getX() * r2 / r1)) + (r2 / r1) * x;
    }

    if (r1 == 0) {
      y = vS2.getY();
    }

    IPoint3d point = new IPoint3d(x, y, z);

    return point;
  }

} // end of this class
