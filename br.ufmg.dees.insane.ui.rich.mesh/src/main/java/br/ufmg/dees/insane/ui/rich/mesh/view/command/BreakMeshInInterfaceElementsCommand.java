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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * The command thar refines the mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna
 * @since March, 2016.
 */
public class BreakMeshInInterfaceElementsCommand implements Command {

  private InternalInterfacePlaneMesh intFrame;
  private Controller controller;
  private DrawingArea da;
  private double h = 0.1;

  /**
   * Constructor.
   * 
   * @param parent
   *          parent InternalInterface
   */
  public BreakMeshInInterfaceElementsCommand(InternalInterfacePlaneMesh parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    da = ((IView) intFrame.getView()).getDrawingArea();
    controller.deSelectAll();
  }

  /**
   * The execute method.
   */
  public void execute3() {

    long tempoI = System.currentTimeMillis();

    // boolean isOk=false;
    // while(!isOk){
    // JFrame frameH = new JFrame("Setting H");
    // frameH.setSize(250, 150);
    // frameH.setLayout(null);
    // frameH.setVisible(true);
    // frameH.setLocationRelativeTo(this.intFrame);
    //
    // JPanel panelH = new JPanel();
    // panelH.setLayout(null);
    // panelH.setBounds(0, 0, 250, 150);
    // frameH.add(panelH);
    //
    // JLabel label = new JLabel("Define H:");
    // label.setBounds(5, 5, 50, 25);
    // panelH.add(label);
    //
    // DecimalField decimalFieldlH = new DecimalField();
    // decimalFieldlH.setBounds(85, 5, 50, 25);
    // panelH.add(decimalFieldlH);
    //
    //
    // this.h = 0.1;
    // JButton buttonOk = new JButton("OK");
    // buttonOk.addActionListener(new ActionListener() {
    // public void actionPerformed(ActionEvent event) {
    // h = Double.parseDouble(decimalFieldlH.getText());
    // frameH.setVisible(false);
    // isOk = true;
    // frameH.dispose();
    // }
    // });
    // buttonOk.setBounds(85, 60, 50, 25);
    // panelH.add(buttonOk);
    // }

    HalfEdgeDataStructure model = this.intFrame.getView().getController().getModel();
    LinkedList<Face> faces = model.getFacesList();
    // ArrayList<Face> faces = intFrame.getController().getSelectedFacesList();
    LinkedList<Edge> edges = model.getEdgesList();
    LinkedList<Vertex> vertices = model.getVerticesList();
    ArrayList<Edge> edgesToReplace = new ArrayList<Edge>();
    ArrayList<Vertex> verticesToReplace = new ArrayList<Vertex>();

    long t0i = System.currentTimeMillis();

    for (int i = 0; i < faces.size(); i++) {

      Face face = faces.get(i);

      if (!face.getValues().containsKey("Interface")) {

        edges = model.getEdges(face);

        for (int j = 0; j < edges.size(); j++) {

          Edge edge = edges.get(j);

          // ArrayList<Face> aux = model.getFacesWithTheEdge(faces, edge);
          ArrayList<Face> aux = model.getFacesWithTheEdge(edge);

          for (int k = 0; k < aux.size(); k++) {

            Face vizinha = (Face) aux.get(k);

            if (!vizinha.getId().equals(face.getId()) && !vizinha.getValues().containsKey("Interface")
                && !face.getValues().containsKey("Done")) {

              System.out.println("Achou a face:" + vizinha.getId());

              face.getFacesVizinhas().add(vizinha);
              face.getOldEdgesVizinhas().add(edge);
              edgesToReplace.add(edge);
              // verticesToReplace.add(edge.getVEnd());
              // verticesToReplace.add(edge.getVStart());

              IVector coordLocal = this.transformaCoordGlobalLocal(edge);

              HalfEdge hEAux = edge.getRightHalfEdge();
              if (face.getLoopList().get(0).getHalfEdgeList().contains(hEAux)) {

                IVector coordLocalAdicionado = this.addH(coordLocal);
                IVector coordGlobalAdicionado = this.transformaCoordLocalGlobal(edge, coordLocalAdicionado);

                String idsAdd = vertices.size() + 1 + "";
                Vertex siAdd = null;
                IPoint3d psiAdd = new IPoint3d(coordGlobalAdicionado.getElement(0), coordGlobalAdicionado.getElement(1),
                    coordGlobalAdicionado.getElement(2));
                siAdd = new Vertex(idsAdd, psiAdd);
                vertices.add(siAdd);

                String ideAdd = vertices.size() + 1 + "";
                Vertex eiAdd = null;
                IPoint3d peiAdd = new IPoint3d(coordGlobalAdicionado.getElement(3), coordGlobalAdicionado.getElement(4),
                    coordGlobalAdicionado.getElement(5));
                eiAdd = new Vertex(ideAdd, peiAdd);
                vertices.add(eiAdd);

                Edge newEdgeAdd = new Edge(siAdd, eiAdd);
                model.addEdge(newEdgeAdd);
                face.getNewEdgesVizinhas().add(newEdgeAdd);

              } else {

                IVector coordLocalSubtraido = this.subtraiH(coordLocal);
                IVector coordGlobalSubtraido = this.transformaCoordLocalGlobal(edge, coordLocalSubtraido);

                String idsSub = vertices.size() + 1 + "";
                Vertex siSub = null;
                IPoint3d psiSub = new IPoint3d(coordGlobalSubtraido.getElement(0), coordGlobalSubtraido.getElement(1),
                    coordGlobalSubtraido.getElement(2));
                siSub = new Vertex(idsSub, psiSub);
                vertices.add(siSub);

                String ideSub = vertices.size() + 1 + "";
                Vertex eiSub = null;
                IPoint3d peiSub = new IPoint3d(coordGlobalSubtraido.getElement(3), coordGlobalSubtraido.getElement(4),
                    coordGlobalSubtraido.getElement(5));
                eiSub = new Vertex(ideSub, peiSub);
                vertices.add(eiSub);

                Edge newEdgeSub = new Edge(siSub, eiSub);
                model.addEdge(newEdgeSub);
                face.getNewEdgesVizinhas().add(newEdgeSub);
              }

            }
          }
        }
        face.getValues().put("Done", true);
      }

    }
    long t0f = System.currentTimeMillis();
    System.out.println("Tempo 0 total: " + (t0f - t0i));

    long t1i = System.currentTimeMillis();
    for (int i = 0; i < faces.size(); i++) {
      Face face = faces.get(i);
      ArrayList<Face> viz = face.getFacesVizinhas();

      for (int j = 0; j < viz.size(); j++) {
        ArrayList<Edge> oldEdges = face.getOldEdgesVizinhas();
        ArrayList<Edge> newEdges = face.getNewEdgesVizinhas();
        Face vizinha = viz.get(j);
        Edge oldEdge = oldEdges.get(j);
        Edge newEdge = newEdges.get(j);

        model.relpaceEdge(face, newEdge, oldEdge.getVStart(), oldEdge.getVEnd(), edgesToReplace, verticesToReplace);
      }

    }
    long t1f = System.currentTimeMillis();
    System.out.println("Tempo 1 total: " + (t1f - t1i));

    long t2i = System.currentTimeMillis();
    for (int k = 0; k < edgesToReplace.size(); k++) {
      Edge edge = edgesToReplace.get(k);
      // System.out.println("Removeu:" + edge.getId());
      model.removeEdge(edge);
    }
    long t2f = System.currentTimeMillis();
    System.out.println("Tempo 2 total: " + (t2f - t2i));

    long t3i = System.currentTimeMillis();
    for (int t = 0; t < verticesToReplace.size(); t++) {
      Vertex v = verticesToReplace.get(t);
      // for (int i = 0; i < faces.size(); i++) {
      // Face face = faces.get(i);
      // for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++)
      // {
      // Edge edgeAux = face.getLoopList().get(0).getHalfEdgeList().get(j).getEdge();
      // if (!edgeAux.getVStart().equals(v) && !edgeAux.getVEnd().equals(v)) {
      model.removeVertexList(v);
      // }
      // }
      // }
    }
    long t3f = System.currentTimeMillis();
    System.out.println("Tempo 3 total: " + (t3f - t3i));

    long t4i = System.currentTimeMillis();
    for (int i = 0; i < faces.size(); i++) {
      Face face = faces.get(i);
      ArrayList<Face> vizList = face.getFacesVizinhas();
      for (int j = 0; j < vizList.size(); j++) {
        Face viz = vizList.get(j);
        for (int k = 0; k < face.getLoopList().get(0).getHalfEdgeList().size(); k++) {
          Edge face1Edge = face.getLoopList().get(0).getHalfEdgeList().get(k).getEdge();

          for (int l = 0; l < viz.getLoopList().get(0).getHalfEdgeList().size(); l++) {
            Edge face2Edge = viz.getLoopList().get(0).getHalfEdgeList().get(l).getEdge();

            double coordXs1 = face1Edge.getVStart().getCoords().getX();
            double coordXs2 = face2Edge.getVStart().getCoords().getX();
            double coordXe1 = face1Edge.getVEnd().getCoords().getX();
            double coordXe2 = face2Edge.getVEnd().getCoords().getX();
            double a = coordXs1 + h;
            double b = coordXe1 + h;

            double coordYs1 = face1Edge.getVStart().getCoords().getY();
            double coordYs2 = face2Edge.getVStart().getCoords().getY();
            double coordYe1 = face1Edge.getVEnd().getCoords().getY();
            double coordYe2 = face2Edge.getVEnd().getCoords().getY();
            double c = coordYs1 + h;
            double d = coordYe1 + h;

            double tol = 0.0000000001;
            if (Math.abs(a - coordXs2) <= tol && Math.abs(b - coordXe2) <= tol && !face.getValues().containsKey("OK")) {

              LinkedList<Vertex> verticesAux = new LinkedList<Vertex>();
              verticesAux.add(face1Edge.getVStart());
              verticesAux.add(face2Edge.getVStart());
              verticesAux.add(face1Edge.getVEnd());
              model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
              model.getFacesList().getLast().getValues().put("Interface", true);

              verticesAux = new LinkedList<Vertex>();
              verticesAux.add(face2Edge.getVStart());
              verticesAux.add(face2Edge.getVEnd());
              verticesAux.add(face1Edge.getVEnd());
              model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
              model.getFacesList().getLast().getValues().put("Interface", true);

            } else if (Math.abs(c - coordYs2) < tol && Math.abs(d - coordYe2) < tol
                && !face.getValues().containsKey("OK")) {

              LinkedList<Vertex> verticesAux = new LinkedList<Vertex>();
              verticesAux.add(face1Edge.getVStart());
              verticesAux.add(face2Edge.getVStart());
              verticesAux.add(face1Edge.getVEnd());
              model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
              model.getFacesList().getLast().getValues().put("Interface", true);

              verticesAux = new LinkedList<Vertex>();
              verticesAux.add(face2Edge.getVStart());
              verticesAux.add(face2Edge.getVEnd());
              verticesAux.add(face1Edge.getVEnd());
              model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
              model.getFacesList().getLast().getValues().put("Interface", true);

            }

          }

        }
      }

      face.getValues().put("OK", true);

    }
    long t4f = System.currentTimeMillis();
    System.out.println("Tempo 4 total: " + (t4f - t4i));

    long tempoF = System.currentTimeMillis();

    System.out.println("Tempo total: " + (tempoF - tempoI));

    this.intFrame.getView().getController().setModel(model);
    this.intFrame.getView().getDrawingArea().recompose();
    this.intFrame.getView().getDrawingArea().display();
  }

  public void execute() {

    long tempoI = System.currentTimeMillis();

    HalfEdgeDataStructure model = this.intFrame.getView().getController().getModel();
    LinkedList<Face> faces = model.getFacesList();
    LinkedList<Edge> edges = model.getEdgesList();
    LinkedList<Vertex> vertices = model.getVerticesList();
    ArrayList<Edge> edgesToReplace = new ArrayList<Edge>();
    ArrayList<Vertex> verticesToReplace = new ArrayList<Vertex>();

    long t0i = System.currentTimeMillis();

    for (int i = 0; i < faces.size(); i++) {

      Face face = faces.get(i);

      if (!face.getValues().containsKey("Interface")) {

        edges = model.getEdges(face);

        for (int j = 0; j < edges.size(); j++) {

          Edge edge = edges.get(j);

          ArrayList<Face> aux = model.getFacesWithTheEdge(edge);

          for (int k = 0; k < aux.size(); k++) {

            Face vizinha = (Face) aux.get(k);

            if (!vizinha.getId().equals(face.getId()) && !vizinha.getValues().containsKey("Interface")
                && !face.getValues().containsKey("Done")) {

              face.getFacesVizinhas().add(vizinha);
              face.getOldEdgesVizinhas().add(edge);
              face.getOldOldEdgesVizinhas().add(edge);
              edgesToReplace.add(edge);

              String ids = vertices.size() + 1 + "";
              Vertex si = null;
              IPoint3d psi = new IPoint3d(edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
                  edge.getVStart().getCoords().getZ());
              si = new Vertex(ids, psi);
              vertices.add(si);

              String ide = vertices.size() + 1 + "";
              Vertex ei = null;
              IPoint3d pei = new IPoint3d(edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(),
                  edge.getVEnd().getCoords().getZ());
              ei = new Vertex(ide, pei);
              vertices.add(ei);

              Edge newEdge = new Edge(si, ei);
              model.addEdge(newEdge);
              face.getNewEdgesVizinhas().add(newEdge);

            }
          }
        }
        face.getValues().put("Done", true);
      }

    }

    long t0f = System.currentTimeMillis();
    System.out.println("Tempo 0 total: " + (t0f - t0i));

    long t1i = System.currentTimeMillis();
    for (int i = 0; i < faces.size(); i++) {
      Face face = faces.get(i);
      ArrayList<Face> viz = face.getFacesVizinhas();

      for (int j = 0; j < viz.size(); j++) {
        ArrayList<Edge> oldEdges = face.getOldEdgesVizinhas();
        ArrayList<Edge> newEdges = face.getNewEdgesVizinhas();
        Face vizinha = viz.get(j);
        Edge oldEdge = oldEdges.get(j);
        Edge newEdge = newEdges.get(j);

        model.relpaceEdge2(face, newEdge, oldEdge.getVStart(), oldEdge.getVEnd(), edgesToReplace, verticesToReplace);
      }

    }

    long t1f = System.currentTimeMillis();
    System.out.println("Tempo 1 total: " + (t1f - t1i));

    long t2i = System.currentTimeMillis();
    for (int k = 0; k < edgesToReplace.size(); k++) {
      Edge edge = edgesToReplace.get(k);
      model.removeEdge(edge);
    }

    long t2f = System.currentTimeMillis();
    System.out.println("Tempo 2 total: " + (t2f - t2i));

    long t3i = System.currentTimeMillis();
    for (int t = 0; t < verticesToReplace.size(); t++) {
      Vertex v = verticesToReplace.get(t);
      model.removeVertexList(v);
    }

    long t3f = System.currentTimeMillis();
    System.out.println("Tempo 3 total: " + (t3f - t3i));

    long t4i = System.currentTimeMillis();

    for (int i = 0; i < faces.size(); i++) {
      Face face = faces.get(i);
      for (int j = 0; j < face.getNewEdgesVizinhas().size(); j++) {
        Edge face1Edge = face.getNewEdgesVizinhas().get(j);
        HalfEdge hEAux = face1Edge.getRightHalfEdge();
        IVector coordLocal = this.transformaCoordGlobalLocal(face1Edge);
        if (face.getLoopList().get(0).getHalfEdgeList().contains(hEAux)) {

          IVector coordLocalAdicionado = this.addH(coordLocal);
          IVector coordGlobalAdicionado = this.transformaCoordLocalGlobal(face1Edge, coordLocalAdicionado);

          IPoint3d vStartCoords = new IPoint3d(coordGlobalAdicionado.getElement(0), coordGlobalAdicionado.getElement(1),
              coordGlobalAdicionado.getElement(2));
          IPoint3d vEndCoords = new IPoint3d(coordGlobalAdicionado.getElement(3), coordGlobalAdicionado.getElement(4),
              coordGlobalAdicionado.getElement(5));
          face1Edge.getVStart().setCoords(vStartCoords);
          face1Edge.getVEnd().setCoords(vEndCoords);

        } else {

          IVector coordLocalSubtraido = this.subtraiH(coordLocal);
          IVector coordGlobalSubtraido = this.transformaCoordLocalGlobal(face1Edge, coordLocalSubtraido);

          IPoint3d vStartCoords = new IPoint3d(coordGlobalSubtraido.getElement(0), coordGlobalSubtraido.getElement(1),
              coordGlobalSubtraido.getElement(2));
          IPoint3d vEndCoords = new IPoint3d(coordGlobalSubtraido.getElement(3), coordGlobalSubtraido.getElement(4),
              coordGlobalSubtraido.getElement(5));
          face1Edge.getVStart().setCoords(vStartCoords);
          face1Edge.getVEnd().setCoords(vEndCoords);

        }
      }
    }

    for (int i = 0; i < faces.size(); i++) {
      Face face = faces.get(i);
      ArrayList<Face> vizList = face.getFacesVizinhas();
      for (int j = 0; j < vizList.size(); j++) {
        Face viz = vizList.get(j);
        for (int k = 0; k < face.getOldOldEdgesVizinhas().size(); k++) {
          Edge face1Edge = face.getOldOldEdgesVizinhas().get(k);
          Vertex v1Start = face.getNewEdgesVizinhas().get(k).getVStart();
          Vertex v1End = face.getNewEdgesVizinhas().get(k).getVEnd();
          for (int l = 0; l < viz.getOldOldEdgesVizinhas().size(); l++) {
            Edge face2Edge = viz.getOldOldEdgesVizinhas().get(l);
            Vertex v2Start = viz.getNewEdgesVizinhas().get(l).getVStart();
            Vertex v2End = viz.getNewEdgesVizinhas().get(l).getVEnd();

            if (face1Edge.equals(face2Edge) && !face.getValues().containsKey("OK") && !face1Edge.getValues().containsKey("OK") && !face2Edge.getValues().containsKey("OK")) {

             if(face.getNewEdgesVizinhas().get(k).getRightHalfEdge().getVertex().equals(v1Start) ) {
               
               LinkedList<Vertex> verticesAux = new LinkedList<Vertex>();

               verticesAux.add(v1Start);
               verticesAux.add(v2Start);
               verticesAux.add(v1End);
               
               model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
               model.getFacesList().getLast().getValues().put("Interface", true);

               verticesAux = new LinkedList<Vertex>();

               verticesAux.add(v2Start);
               verticesAux.add(v2End);
               verticesAux.add(v1End);

               model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
               model.getFacesList().getLast().getValues().put("Interface", true);
               
             }else {
               
               LinkedList<Vertex> verticesAux = new LinkedList<Vertex>();

               verticesAux.add(v1End);
               verticesAux.add(v2Start);
               verticesAux.add(v1Start);
               
               model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
               model.getFacesList().getLast().getValues().put("Interface", true);

               verticesAux = new LinkedList<Vertex>();

               verticesAux.add(v1End);
               verticesAux.add(v2End);
               verticesAux.add(v2Start);

               model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
               model.getFacesList().getLast().getValues().put("Interface", true);
                             
             }
              
             face1Edge.getValues().put("OK", true);
             face2Edge.getValues().put("OK", true);

            }
          }
        }
      }
      face.getValues().put("OK", true);
    }
    
    
    long t4f = System.currentTimeMillis();
    System.out.println("Tempo 4 total: " + (t4f - t4i));

    long tempoF = System.currentTimeMillis();

    System.out.println("Tempo total: " + (tempoF - tempoI));

    this.intFrame.getView().getController().setModel(model);
    this.intFrame.getView().getDrawingArea().recompose();
    this.intFrame.getView().getDrawingArea().display();
  }

  /**
   * The undo method.
   */
  public void undo() {

  }

  /**
   * The redo method.
   */
  public void redo() {

  }

  public IVector transformaCoordGlobalLocal(Edge edge) {

    double vStartCoordX = edge.getVStart().getCoords().getX();
    double vStartCoordY = edge.getVStart().getCoords().getY();
    double vStartCoordZ = edge.getVStart().getCoords().getZ();

    double vEndCoordX = edge.getVEnd().getCoords().getX();
    double vEndCoordY = edge.getVEnd().getCoords().getY();
    double vEndCoordZ = edge.getVStart().getCoords().getZ();

    // translação

    double xm = (vStartCoordX + vEndCoordX) / 2.0;
    double ym = (vStartCoordY + vEndCoordY) / 2.0;
    double zm = (vStartCoordZ + vEndCoordZ) / 2.0;

    double piX = vStartCoordX - xm;
    double piY = vStartCoordY - ym;
    double piZ = vStartCoordZ - zm;

    double pfX = vEndCoordX - xm;
    double pfY = vEndCoordY - ym;
    double pfZ = vEndCoordZ - zm;

    double dist = edge.getVStart().getCoords().distance(edge.getVEnd().getCoords());

    double cosTeta = (pfX - piX) / dist;
    double senTeta = (pfY - piY) / dist;

    IMatrix transGlobalLocal = new IMatrix(6, 6);

    transGlobalLocal.setElement(0, 0, cosTeta);
    transGlobalLocal.setElement(0, 1, senTeta);
    transGlobalLocal.setElement(1, 0, -senTeta);
    transGlobalLocal.setElement(1, 1, cosTeta);
    transGlobalLocal.setElement(2, 2, 1.0);
    transGlobalLocal.setElement(3, 3, cosTeta);
    transGlobalLocal.setElement(3, 4, senTeta);
    transGlobalLocal.setElement(4, 3, -senTeta);
    transGlobalLocal.setElement(4, 4, cosTeta);
    transGlobalLocal.setElement(5, 5, 1.0);

    IVector coordGlobal = new IVector(6);

    coordGlobal.setElement(0, piX);
    coordGlobal.setElement(1, piY);
    coordGlobal.setElement(2, piZ);
    coordGlobal.setElement(3, pfX);
    coordGlobal.setElement(4, pfY);
    coordGlobal.setElement(5, pfZ);

    IVector coordLocal = transGlobalLocal.mul(coordGlobal);

    return coordLocal;

  }

  public IVector transformaCoordLocalGlobal(Edge edge, IVector coordLocal) {

    double vStartCoordX = edge.getVStart().getCoords().getX();
    double vStartCoordY = edge.getVStart().getCoords().getY();
    double vStartCoordZ = edge.getVStart().getCoords().getZ();

    double vEndCoordX = edge.getVEnd().getCoords().getX();
    double vEndCoordY = edge.getVEnd().getCoords().getY();
    double vEndCoordZ = edge.getVStart().getCoords().getZ();

    // translação

    double xm = (vStartCoordX + vEndCoordX) / 2.0;
    double ym = (vStartCoordY + vEndCoordY) / 2.0;
    double zm = (vStartCoordZ + vEndCoordZ) / 2.0;

    double piX = vStartCoordX - xm;
    double piY = vStartCoordY - ym;
    double piZ = vStartCoordZ - zm;

    double pfX = vEndCoordX - xm;
    double pfY = vEndCoordY - ym;
    double pfZ = vEndCoordZ - zm;

    double dist = edge.getVStart().getCoords().distance(edge.getVEnd().getCoords());

    double cosTeta = (pfX - piX) / dist;
    double senTeta = (pfY - piY) / dist;

    IMatrix transGlobalLocal = new IMatrix(6, 6);

    transGlobalLocal.setElement(0, 0, cosTeta);
    transGlobalLocal.setElement(0, 1, senTeta);
    transGlobalLocal.setElement(1, 0, -senTeta);
    transGlobalLocal.setElement(1, 1, cosTeta);
    transGlobalLocal.setElement(2, 2, 1.0);
    transGlobalLocal.setElement(3, 3, cosTeta);
    transGlobalLocal.setElement(3, 4, senTeta);
    transGlobalLocal.setElement(4, 3, -senTeta);
    transGlobalLocal.setElement(4, 4, cosTeta);
    transGlobalLocal.setElement(5, 5, 1.0);

    IVector coordGlobal = (transGlobalLocal.transpose3()).mul(coordLocal);

    IVector coordGlobalTrans = new IVector(6);
    coordGlobalTrans.setElement(0, coordGlobal.getElement(0) + xm);
    coordGlobalTrans.setElement(1, coordGlobal.getElement(1) + ym);
    coordGlobalTrans.setElement(2, coordGlobal.getElement(2) + zm);
    coordGlobalTrans.setElement(3, coordGlobal.getElement(3) + xm);
    coordGlobalTrans.setElement(4, coordGlobal.getElement(4) + ym);
    coordGlobalTrans.setElement(5, coordGlobal.getElement(5) + zm);

    return coordGlobalTrans;

  }

  public IVector addH(IVector coordLocal) {

    IVector coordLocaltoAdd = new IVector(6);

    coordLocaltoAdd.setElement(0, coordLocal.getElement(0));
    coordLocaltoAdd.setElement(1, coordLocal.getElement(1));
    coordLocaltoAdd.setElement(2, coordLocal.getElement(2));
    coordLocaltoAdd.setElement(3, coordLocal.getElement(3));
    coordLocaltoAdd.setElement(4, coordLocal.getElement(4));
    coordLocaltoAdd.setElement(5, coordLocal.getElement(5));

    IVector somaH = new IVector(6);
    somaH.setElement(1, (h) / 2.0);
    somaH.setElement(4, (h) / 2.0);

    IVector coordLocalAdicionado = coordLocaltoAdd.add2(somaH);

    return coordLocalAdicionado;

  }

  public IVector subtraiH(IVector coordLocal) {

    IVector coordLocaltoSub = new IVector(6);

    coordLocaltoSub.setElement(0, coordLocal.getElement(0));
    coordLocaltoSub.setElement(1, coordLocal.getElement(1));
    coordLocaltoSub.setElement(2, coordLocal.getElement(2));
    coordLocaltoSub.setElement(3, coordLocal.getElement(3));
    coordLocaltoSub.setElement(4, coordLocal.getElement(4));
    coordLocaltoSub.setElement(5, coordLocal.getElement(5));

    IVector subtraiH = new IVector(6);
    subtraiH.setElement(1, (-h) / 2.0);
    subtraiH.setElement(4, (-h) / 2.0);

    IVector coordLocalSubtraido = coordLocaltoSub.add2(subtraiH);

    return coordLocalSubtraido;
  }

}