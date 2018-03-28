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

import java.awt.Cursor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewEdgeCommand;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHeds;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.parser.combinations.PlaneStaticAnalysis;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A command to add steel reinforcing bars using the mouse.
 * 
 * @author Pamela Nogueira and Leandro Lopes and Roque Pitangueira
 * @since 27 sep 2017
 */
public class DrawReinforcingBarsMouseCommand implements Command {

  private InternalInterface intFrame;
  private Controller controller;
  private DrawingArea da;
  private HalfEdgeDataStructure dataStructureModel;
  private HalfEdgeDataStructure dataStructureBars;
  private IPoint3d point;
  private Vertex v1;
  private Vertex v2;
  private int clicks = 0;
  private NcsUnidimensional lineShape;
  private NcsUnidimensional lineAux = new L2();
  private boolean auxV1 = false;
  private boolean auxV2 = false;
  private int auxV1V2 = 0;

  /**
   * Default constructor.
   * 
   * @param parent The InternalInterface
   */
  public DrawReinforcingBarsMouseCommand(InternalInterface parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructureModel = ((Controller) ((IView) parent.getView()).getController()).getModel();
    /*this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());
    controller.deSelectAll();
    ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDEMsg1"));*/
  }

  /**
   * The execute method.
   */
  public void execute() {
    ((ViewState) ((IView) intFrame.getView()).getViewState()).getVertexVisualizable().setSelectable(true);
    try {
      ((IView) intFrame.getView()).getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    } catch (IndexOutOfBoundsException obe) {
      System.out.println(obe.toString());
    }
    clicks++;

    countClicks();

    if ((v1 != null) && (v2 != null)) {
      makeEdge();
    }

    controller.deSelectAll();

  }

  /**
   * Gets a point of the view and verify if it's a vertex. If it's not, it makes
   * a new vertex with the point's coordinates.
   */
  private void getVertex() {
    point = new IPoint3d(da.getWorldPoint());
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
            auxV1 = true;
            aux = true;
          } else {
            v2 = controller.getSelectedVerticesList().get(i);
            auxV2 = true;
            aux = true;
          }
        }
      }

      if (!aux) {
        ConstructVertex opMV = new ConstructVertex(dataStructureModel);
        opMV.addVertex(point);
        auxV1V2++;

        if (clicks == 1) {
          v1 = dataStructureModel.getVerticesList().getLast();
        } else {
          v2 = dataStructureModel.getVerticesList().getLast();
        }
      }

    } else {

      if (dataStructureModel.getVerticesList().size() == 0) {
        InitHeds opMVFS = new InitHeds(dataStructureModel);
        opMVFS.addVertex(point);

        if (clicks == 1) {
          v1 = dataStructureModel.getVerticesList().getLast();
        } else {
          v2 = dataStructureModel.getVerticesList().getLast();
        }

        controller.setModel(dataStructureModel);
        da.recompose();
        da.display();
      } else {
        if (dataStructureModel.getFacesList().size() != 0) {
          if ((dataStructureModel.getFacesList().getFirst().getId()) == null) {
            dataStructureModel.getFacesList().removeFirst();
          }
        }

        ConstructVertex opMV = new ConstructVertex(dataStructureModel);
        opMV.addVertex(point);
        auxV1V2++;
        
        if (clicks == 1) {
          v1 = dataStructureModel.getVerticesList().getLast();
        } else {
          v2 = dataStructureModel.getVerticesList().getLast();
        }

        controller.setModel(dataStructureModel);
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
      getVertex();
      PreviewEdgeCommand pl = new PreviewEdgeCommand(intFrame);
      pl.setInitialPoint(v1.getCoords());
      da.setMovedCommand(pl);
      /*((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdDEMsg2"));*/
    }

    if (clicks == 2) {
      getVertex();
      da.setMovedCommand(null);
      da.setShape(null);
      da.setClickedCommand(new DrawReinforcingBarsMouseCommand(intFrame));
      /*((InsaneInterface) intFrame.getOwner()).getStatusBar()
          .addText(bundle.getString("cmdDEMsg1") + bundle.getString("cmdOR"));
      ((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRight"));*/
    }

  }

  /**
   * Makes a line connecting the two selected vertices.
   */
  private void makeEdge() {

    dataStructureBars = ((PlaneStaticAnalysis) intFrame.getCombinable()).getBarsDataStructure();
    
    // construction of the embedded reinforcing bar

    LinkedList<Face> faceListClone = new LinkedList<Face>();
    faceListClone.addAll(dataStructureModel.getFacesList());

    HalfEdge halfEdge;
    Boolean isInitialPointContainedInThisEdge = false;
    Boolean isInitialPointContainedInSomeEdge = false;
    Boolean isFinalPointContainedInSomeEdge = false;
    Boolean isInitialPointInOrOnPolygon;
    Boolean isFinalPointInOrOnPolygon;
    Boolean isEdgeIntersectedByBar = false;
    IPoint3d intersectionBarEdge;
    Vertex vertexIntersectionBarEdge = null;
    ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> edgeInitialPoint = new ArrayList<IPoint3d>();
    Face faceClone;
    Vertex initialPoint = null;
    Vertex finalPoint = null;
    
    Face faceModel;
    String faceId;
    
    ArrayList<Edge> embeddedBarList;
    Edge embeddedBar;
    
    if (auxV1V2 == 0) {
    	IPoint3d initialCoords = v1.getCoords();
        IPoint3d finalCoords = v2.getCoords();
        
        ConstructVertex opMV = new ConstructVertex(dataStructureModel);
        opMV.addVertex(initialCoords);
        initialPoint = dataStructureModel.getVerticesList().getLast();
        
        opMV = new ConstructVertex(dataStructureModel);
        opMV.addVertex(finalCoords);
        finalPoint = dataStructureModel.getVerticesList().getLast();
    }
    
    if (auxV1V2 != 0) {
    	initialPoint = v1;
    	finalPoint = v2;
    }
    
    
    //verifies if the initial and the final point are contained in some edge
    for (int i = 0; i < faceListClone.size(); i++) {
      faceClone = faceListClone.get(i);
      vertices.clear();
      for (int j = 0; j < faceClone.getLoopList().get(0).getHalfEdgeList().size(); j++) {
        halfEdge = faceClone.getLoopList().get(0).getHalfEdgeList().get(j); 
        vertices.add(halfEdge.getVertex().getCoords());
      }
        
      isInitialPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(initialPoint.getCoords(), vertices);
      if (isInitialPointInOrOnPolygon) {
        vertices.add(vertices.get(0));
        for (int j = 0; j < (vertices.size() - 1); j++) {
          isInitialPointContainedInSomeEdge = ComputationalGeometry.isPointOnStraightLine(initialPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
          if (isInitialPointContainedInSomeEdge) {
            break;
          }
        }
      } 
    }
    
    if (isInitialPointContainedInSomeEdge) {
      for (int i = 0; i < faceListClone.size(); i++) {
        faceClone = faceListClone.get(i);
        vertices.clear();
        for (int j = 0; j < faceClone.getLoopList().get(0).getHalfEdgeList().size(); j++) {
          halfEdge = faceClone.getLoopList().get(0).getHalfEdgeList().get(j); 
          vertices.add(halfEdge.getVertex().getCoords());
        }
        
        isFinalPointInOrOnPolygon = ComputationalGeometry.isPointInOrOnPolygon(finalPoint.getCoords(), vertices);
        if (isFinalPointInOrOnPolygon) {
          vertices.add(vertices.get(0));
          for (int j = 0; j < (vertices.size() - 1); j++) {
            isFinalPointContainedInSomeEdge = ComputationalGeometry.isPointOnStraightLine(finalPoint.getCoords(), vertices.get(j), vertices.get(j + 1));
            if (isFinalPointContainedInSomeEdge) {
              break;
            }
          }
        } 
      }
    }
    
    
    if (isInitialPointContainedInSomeEdge && isFinalPointContainedInSomeEdge) {   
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
                
                lineShape = (NcsUnidimensional) intFrame.getCombinable().getNCSQuadrilateralShape().getLineShape();
                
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
            
            faceListClone.remove(faceClone);
            i = -1;
            
          } else {
            if (isInitialPointInOrOnPolygon && isFinalPointInOrOnPolygon) {
      	      ConstructEdge opME = new ConstructEdge(dataStructureBars);
              opME.addEdge(initialPoint, finalPoint);
              
              lineShape = (NcsUnidimensional) intFrame.getCombinable().getNCSQuadrilateralShape().getLineShape();
              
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
                  ConstructVertex opMV = new ConstructVertex(dataStructureModel);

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
    } else {
      
      if (!auxV1 && auxV2) {
        JOptionPane.showMessageDialog(intFrame, "The initial point must be contained in some edge.", "Error in data input", 2);
        dataStructureModel.getVerticesList().remove(initialPoint);
      }
      if (!auxV2 && auxV1) {
        JOptionPane.showMessageDialog(intFrame, "The final point must be contained in some edge.", "Error in data input", 2);
        dataStructureModel.getVerticesList().remove(finalPoint);
      }
      if (!auxV1 && !auxV2) {
        JOptionPane.showMessageDialog(intFrame, "The initial and the final point must be contained in some edge.", "Error in data input", 2);
        dataStructureModel.getVerticesList().remove(initialPoint);
        dataStructureModel.getVerticesList().remove(finalPoint); 
      }
      
    }

    controller.setModel(dataStructureModel);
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
