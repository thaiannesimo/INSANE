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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.view.dialog.CreateSteelReinforcingBarsDialog;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A command to add steel reinforcing bars.
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 21 July 2017
 */
public class CreateSteelReinforcingBarsCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private HalfEdgeDataStructure dataStructureBars;
  private HalfEdgeDataStructure dataStructureModel;
  private DrawingArea da;
  private NcsUnidimensional lineShape;
  private NcsUnidimensional lineAux = new L2();

  // *****************************************************************************

  /** This constructor default. */
  public CreateSteelReinforcingBarsCommand() {
  }

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterfaceGeo
   */
  public CreateSteelReinforcingBarsCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    
  }

  // ***************************************************************************

  /**
   * The execute method.<br>
   * Prepares the Interface to receive data to add points.
   */
  public void execute() {
    ((IView) intFrame.getView()).getDrawingArea().removeAllCommands();

    if (intFrame.isKeyboardOn()) {
      
      CreateSteelReinforcingBarsDialog deg = new CreateSteelReinforcingBarsDialog(intFrame, false);
      deg.setVisible(true);
      
    } else {
      
      if (controller.getSelectedEdgesList().isEmpty() && controller.getSelectedVerticesList().size() != 2) {
    	  ((IView) intFrame.getView()).getDrawingArea().setClickedCommand(new DrawReinforcingBarsMouseCommand(intFrame));
        
      }
      // construction of the embedded reinforcing bar
      
      if (controller.getSelectedVerticesList().size() == 2) {
        
        dataStructureModel = ((Controller) ((IView) intFrame.getView()).getController()).getModel();
        dataStructureBars = ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure();
        LinkedList<Face> faceListClone = (LinkedList<Face>) dataStructureModel.getFacesList().clone();
          
    	  HalfEdge halfEdge;
        Boolean isInitialPointContainedInThisEdge = false;
        Boolean isInitialPointInOrOnPolygon;
        Boolean isFinalPointInOrOnPolygon;
        Boolean isEdgeIntersectedByBar = false;
        IPoint3d intersectionBarEdge;
        Vertex vertexIntersectionBarEdge = null;
        ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
        ArrayList<IPoint3d> edgeInitialPoint = new ArrayList<IPoint3d>();
        Face faceClone;
        Face faceModel;
        String faceId;

        Vertex initialPoint = controller.getSelectedVerticesList().get(0);
        Vertex finalPoint = controller.getSelectedVerticesList().get(1);
        
        ArrayList<Edge> embeddedBarList;
        Edge embeddedBar;
        
        for (int i = 0; i < faceListClone.size(); i++) {
          faceClone = faceListClone.get(i);
          vertices.clear();
          for (int j = 0; j < faceClone.getLoopList().get(0).getHalfEdgeList().size(); j++) {
            halfEdge = faceClone.getLoopList().get(0).getHalfEdgeList().get(j); 
            vertices.add(halfEdge.getVertex().getCoords());
          }
          // verifies if the initial point interacts with the current face
          isInitialPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(initialPoint.getCoords(), vertices);
          isFinalPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(finalPoint.getCoords(), vertices);
          if (isInitialPointInOrOnPolygon) {
            // verifies if there is an edge that contains the initial point
            vertices.add(vertices.get(0));
            for (int j = 0; j < (vertices.size() - 1); j++) {
              isInitialPointContainedInThisEdge = ComputationalGeometry.isPointOnStraightLine(initialPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
              
              if (isInitialPointContainedInThisEdge) {
                edgeInitialPoint.add(vertices.get(j));
                edgeInitialPoint.add(vertices.get(j + 1));
                break;
              }
            }
          
            if (isInitialPointContainedInThisEdge && !isFinalPointInOrOnPolygon) {
              for (int j = 0; j < (vertices.size() - 1); j++) {
                isEdgeIntersectedByBar = ComputationalGeometry.intersects(initialPoint.getCoords(), finalPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                if (isEdgeIntersectedByBar && vertices.get(j) != edgeInitialPoint.get(0) && vertices.get(j + 1) != edgeInitialPoint.get(1)) {
                  intersectionBarEdge = ComputationalGeometry.intersection(initialPoint.getCoords(), finalPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
                  ConstructVertex opMV = new ConstructVertex(dataStructureModel);
                  opMV.addVertex(intersectionBarEdge);
                  vertexIntersectionBarEdge = dataStructureModel.getVerticesList().getLast();
                      
                 
                  ConstructEdge opME = new ConstructEdge(dataStructureBars);
                  opME.addEdge(initialPoint, vertexIntersectionBarEdge);
                      
                  initialPoint = vertexIntersectionBarEdge;
                  
                  lineShape = (NcsUnidimensional) intFrame.getCombinable().getNcsQuadrilateralShape().getLineShape();
                  
                  if (!(lineShape instanceof L2)) {   
                    double[] g = new double[2];
                    IVector n;
                    IPoint3d coords;
                    LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();

                    Vertex vStart;
                    Vertex vEnd;
                    HalfEdge rightHalfEdge;
                    HalfEdge leftHalfEdge;
                      
                    vStart = dataStructureBars.getEdgesList().getLast().getVStart();
                    vEnd = dataStructureBars.getEdgesList().getLast().getVEnd();
                    rightHalfEdge = dataStructureBars.getEdgesList().getLast().getRightHalfEdge();
                    leftHalfEdge = dataStructureBars.getEdgesList().getLast().getLeftHalfEdge();

                    internalVertices.clear();
                      
                    for (int k = 1; k < (lineShape.getNumberOfNodes() - 1); k++) {
                      opMV = new ConstructVertex(dataStructureModel);

                      g[0] = lineShape.getNaturalNodalCoords().getElement(0, k);

                      n = lineAux.getShapeFunction(g, null);

                      coords = new IPoint3d();
                      coords.setX(n.getElement(0) * vStart.getCoords().getX() + n.getElement(1) * vEnd.getCoords().getX());
                      coords.setY(n.getElement(0) * vStart.getCoords().getY() + n.getElement(1) * vEnd.getCoords().getY());
                      coords.setZ(n.getElement(0) * vStart.getCoords().getZ() + n.getElement(1) * vEnd.getCoords().getZ());

                      opMV.addVertex(coords);

                      internalVertices.add(opMV.getVertex());
                    }
                      
                    rightHalfEdge.getInternalVertices().addAll(internalVertices);
                    Collections.reverse(internalVertices);
                    leftHalfEdge.getInternalVertices().addAll(internalVertices);
                  }
                }
              } 
              
              faceId = faceClone.getId();
              embeddedBarList = new ArrayList<Edge>();
              
              // stores the embedded bars in the map of the corresponding face
              faceModel = dataStructureModel.getFace(faceId);
              
              if (faceModel.getValues().containsKey("embeddedBarList")) {
                ((ArrayList<Edge>)(faceModel.getValues().get("embeddedBarList"))).add(dataStructureBars.getEdgesList().getLast());
              } else {
                embeddedBarList.add(dataStructureBars.getEdgesList().getLast());
                faceModel.setValue("embeddedBarList", embeddedBarList);
              }
              
              faceListClone.remove(faceClone);
              i = -1;
              
              // stores a key in the hashmap of the embedded bar to differentiate it
              embeddedBar = dataStructureBars.getEdgesList().getLast();
              embeddedBar.setValue("embeddedBar", "yes");
              
            } else {
              if (isInitialPointInOrOnPolygon && isFinalPointInOrOnPolygon) {
                ConstructEdge opME = new ConstructEdge(dataStructureBars);
                opME.addEdge(initialPoint, finalPoint);
                
                lineShape = (NcsUnidimensional) intFrame.getCombinable().getNcsQuadrilateralShape().getLineShape();
                
                if (!(lineShape instanceof L2)) {
                  
                  ConstructVertex opMV;
                  double[] g = new double[2];
                  IVector n;
                  IPoint3d coords;
                  LinkedList<Vertex> internalVertices = new LinkedList<Vertex>();

                  Vertex vStart;
                  Vertex vEnd;
                  HalfEdge rightHalfEdge;
                  HalfEdge leftHalfEdge;
                    
                  vStart = dataStructureBars.getEdgesList().getLast().getVStart();
                  vEnd = dataStructureBars.getEdgesList().getLast().getVEnd();
                  rightHalfEdge = dataStructureBars.getEdgesList().getLast().getRightHalfEdge();
                  leftHalfEdge = dataStructureBars.getEdgesList().getLast().getLeftHalfEdge();

                  internalVertices.clear();
                    
                  for (int k = 1; k < (lineShape.getNumberOfNodes() - 1); k++) {
                    opMV = new ConstructVertex(dataStructureModel);

                    g[0] = lineShape.getNaturalNodalCoords().getElement(0, k);

                    n = lineAux.getShapeFunction(g, null);

                    coords = new IPoint3d();
                    coords.setX(n.getElement(0) * vStart.getCoords().getX() + n.getElement(1) * vEnd.getCoords().getX());
                    coords.setY(n.getElement(0) * vStart.getCoords().getY() + n.getElement(1) * vEnd.getCoords().getY());
                    coords.setZ(n.getElement(0) * vStart.getCoords().getZ() + n.getElement(1) * vEnd.getCoords().getZ());

                    opMV.addVertex(coords);

                    internalVertices.add(opMV.getVertex());
                  }
                    
                  rightHalfEdge.getInternalVertices().addAll(internalVertices);
                  Collections.reverse(internalVertices);
                  leftHalfEdge.getInternalVertices().addAll(internalVertices);
                } 
                
                faceId = faceClone.getId();
                embeddedBarList = new ArrayList<Edge>();
                
                // stores the embedded bars in the map of the corresponding face
                faceModel = dataStructureModel.getFace(faceId);
                
                if (faceModel.getValues().containsKey("embeddedBarList")) {
                  ((ArrayList<Edge>)(faceModel.getValues().get("embeddedBarList"))).add(dataStructureBars.getEdgesList().getLast());
                } else {
                  embeddedBarList.add(dataStructureBars.getEdgesList().getLast());
                  faceModel.setValue("embeddedBarList", embeddedBarList);
                }
                
                
                // stores a key in the hashmap of the embedded bar to differentiate it
                embeddedBar = dataStructureBars.getEdgesList().getLast();
                embeddedBar.setValue("embeddedBar", "yes");
                
              }
            }
          }
        }

        da.recompose();
        da.display();
        
        controller.deSelectAll();
        
      } 
      
      if (controller.getSelectedVerticesList().size() == 1 || controller.getSelectedVerticesList().size() > 2) {
        JOptionPane.showMessageDialog(intFrame, "Select two vertices!", "Error in data input", 2);
        controller.deSelectAll();
      }
      
      if (!controller.getSelectedEdgesList().isEmpty()) {
        
        dataStructureBars = ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure();
        
        int aux = controller.getSelectedEdgesList().size();
        
        for (int i = 0; i < aux; i++) {
          Edge e = controller.getSelectedEdgesList().get(i);
          Vertex v1 = e.getVStart();
          Vertex v2 = e.getVEnd();
          
          ConstructEdge opME = new ConstructEdge(dataStructureBars);
          opME.addEdge(v1, v2);
          Edge bar = opME.getEdge();
          
          LinkedList<Vertex> internalRightEdge = e.getRightHalfEdge().getInternalVertices();
          LinkedList<Vertex> internalLeftEdge = e.getLeftHalfEdge().getInternalVertices();
          
          bar.getRightHalfEdge().getInternalVertices().addAll(internalRightEdge);
          bar.getLeftHalfEdge().getInternalVertices().addAll(internalLeftEdge);
          da.recompose();
          da.display(); 
          
        }

        da.recompose();
        da.display();
          
        controller.deSelectAll();

      }
         
    }

    ((IView) intFrame.getView()).getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
    ((IView) intFrame.getView()).getDrawingArea().setCursor();
    ((IView) intFrame.getView()).getDrawingArea().setShape(null);
    ((IView) intFrame.getView()).getDrawingArea().setMovedCommand(new DoesNothingCommand());
  }

  // ****************************************************************************

  /** Impossible to undo - not implemented. */
  public void undo() {
  }

  // ****************************************************************************

  /** Impossible to redo - not implemented. */
  public void redo() {
  }

  // ****************************************************************************

} // end of this class
