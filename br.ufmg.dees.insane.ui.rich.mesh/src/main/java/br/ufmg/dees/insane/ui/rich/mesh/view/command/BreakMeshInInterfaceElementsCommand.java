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

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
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
  private double h;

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
  public void execute() {

    HalfEdgeDataStructure model = this.intFrame.getView().getController().getModel();
    LinkedList<Face> faces = model.getFacesList();
    LinkedList<Edge> edgesAux = model.getEdgesList();
    for (int i = 0; i < faces.size(); i++) {

      Face face = faces.get(i);
      if (!face.getValues().containsKey("Interface")) {

        LinkedList<Edge> edges = model.getEdges(face);

        for (int j = 0; j < edges.size(); j++) {

          Edge edge = edges.get(j);

          ArrayList<Face> aux = model.getFacesWithTheEdge(edge);
          for (int k = 0; k < aux.size(); k++) {
            Face vizinha = (Face) aux.get(k);

            if (!vizinha.getId().equals(face.getId()) && !vizinha.getValues().containsKey("Interface")) {

                System.out.println("Achou a face:" + vizinha.getId());
                
                double vStartCoordX = edge.getVStart().getCoords().getX();
                double vStartCoordY = edge.getVStart().getCoords().getY();
                
                double vEndCoordX = edge.getVEnd().getCoords().getX();
                double vEndCoordY = edge.getVEnd().getCoords().getY();
                
                double dist = edge.getVStart().getCoords().distance(edge.getVEnd().getCoords());
                
                double cosTeta = (vEndCoordX - vStartCoordX) / dist;
                double senTeta = (vEndCoordY - vStartCoordY) / dist;

                IMatrix transGlobalLocal = new IMatrix(4, 4);
                
                transGlobalLocal.setElement(0, 0, cosTeta);
                transGlobalLocal.setElement(0, 1, senTeta);
                transGlobalLocal.setElement(1, 0, -senTeta);
                transGlobalLocal.setElement(1, 1, cosTeta);
                transGlobalLocal.setElement(2, 2, cosTeta);
                transGlobalLocal.setElement(2, 3, senTeta);
                transGlobalLocal.setElement(3, 2, -senTeta);
                transGlobalLocal.setElement(3, 3, cosTeta);
                
                IMatrix transLocalGlobal = new IMatrix(4, 4);
                transLocalGlobal.setElement(0, 0, cosTeta);
                transLocalGlobal.setElement(0, 1, -senTeta);
                transLocalGlobal.setElement(1, 0, senTeta);
                transLocalGlobal.setElement(1, 1, cosTeta);
                transLocalGlobal.setElement(2, 2, cosTeta);
                transLocalGlobal.setElement(2, 3, -senTeta);
                transLocalGlobal.setElement(3, 2, senTeta);
                transLocalGlobal.setElement(3, 3, cosTeta);
                
                IVector coordGlobal = new IVector(4);
                
                coordGlobal.setElement(0, vStartCoordX);
                coordGlobal.setElement(1, vStartCoordY);
                coordGlobal.setElement(2, vEndCoordX);
                coordGlobal.setElement(3, vEndCoordY);
                
                
                IVector coordLocal = transGlobalLocal.mul(coordGlobal);
                
                IVector somaH = new IVector(4);
                somaH.setElement(1, (0.1)/2);
                somaH.setElement(3, (0.1)/2);
                
                IVector coordLocalAux = coordLocal.add2(somaH);             
                IVector coordGlobalAux = transLocalGlobal.mul(coordLocalAux);
                
                edge.getVStart().getCoords().setX(coordGlobalAux.getElement(0));
                edge.getVStart().getCoords().setY(coordGlobalAux.getElement(1));
                edge.getVEnd().getCoords().setX(coordGlobalAux.getElement(2));
                edge.getVEnd().getCoords().setY(coordGlobalAux.getElement(3));
                
                IVector subtraiH = new IVector (4);
                subtraiH.setElement(1, (-0.1)/2);
                subtraiH.setElement(3, (-0.1)/2);
                
                coordLocalAux = coordLocal.add2(subtraiH);
                coordGlobalAux = transLocalGlobal.mul(coordLocalAux);
                                          
                Vertex s = edge.getVStart();
                String ids = model.getVerticesList().size() + 1 + "";
                Vertex si = new Vertex(ids, new IPoint3d(coordGlobalAux.getElement(0), coordGlobalAux.getElement(1), s.getCoords().getZ()));
                model.addVertex(si);

                Vertex e = edge.getVEnd();
                String ide = model.getVerticesList().size() + 1 + "";
                Vertex ei = new Vertex(ide, new IPoint3d(coordGlobalAux.getElement(2), coordGlobalAux.getElement(3), e.getCoords().getZ()));
                model.addVertex(ei);
                
                
                Edge newEdge = new Edge(si, ei);
                model.addEdge(newEdge);
                model.relpaceEdge(vizinha, newEdge, s, e);               
                vizinha.getValues().put("Done", true);

                LinkedList<Vertex> verticesAux = new LinkedList<Vertex>();
                verticesAux.add(s);
                verticesAux.add(si);
                verticesAux.add(e);
                model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
                model.getFacesList().getLast().getValues().put("Interface", true);

                verticesAux = new LinkedList<Vertex>();
                verticesAux.add(ei);
                verticesAux.add(e);
                verticesAux.add(si);
                model.fillModelFromAFace(verticesAux, (model.getFacesList().size() + 1) + "");
                model.getFacesList().getLast().getValues().put("Interface", true);

 //               this.intFrame.getView().getController().setModel(model);            

            }
          }

        }

      }

    }

    this.intFrame.getView().getController().setModel(model);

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

}