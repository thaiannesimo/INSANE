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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.NsPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ListIterator;

/**
 * A class representing the strategy for integration domains 
 * generation in a two-dimensional NS-PIM/NS-RPIM model.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class NsPim2dStrategy extends IntegrationDomainStrategy {
  
  /**
   * The integration order for the triangular background integration cells.
   */
  private int[] backgroundCellsIntegrationOrder;

  /**
   * Returns the integration order of the triangular background cells.
   * @return the integration order of the triangular background cells
   */
  public int[] getBackgroundCellsIntegrationOrder() {
    return backgroundCellsIntegrationOrder;
  }

  /**
   * Set the integration order of the triangular background cells.
   * @param backgroundCellsIntegrationOrder the integration order to set
   */
  public void setBackgroundCellsIntegrationOrder(int[] backgroundCellsIntegrationOrder) {
    this.backgroundCellsIntegrationOrder = backgroundCellsIntegrationOrder;
  }

  @Override
  public void generateIntegrationDomains() {
    
    //Generation of the smoothing domains
    this.generateSmoothingDomains();
    
    //Generation of the background integration domains based on the triangular faces
    this.generateBackgroundDomains();
    
    //Generation of the boundary domains (SERVONO ????)//TODO
//    this.generateBoundaryDomains();
  }

  /**
   * Generates the smoothing domains of a planar PIM model. Each 
   * domain is represented by unidimensional integration cells, 
   * created using the background triangulation of the model domain.
   */
  private void generateSmoothingDomains() {
    
    //Loop over the vertices of the data structure
    ListIterator<Vertex> vertices = this.getDomainDataStructure().getVerticesList().listIterator();
    Vertex vertex;  
    while (vertices.hasNext()) {
      
      //The selected vertex
      vertex = vertices.next();
      
      //Counter for the integration cells label
      int labelIndex = 1; 
      
      //Construction of the integration domain
      NodeBasedSmoothingDomain domain = new NodeBasedSmoothingDomain("SD-" + vertex.getId());
      
      //Set the nodes associated to the smoothing domain
      domain.setNode((MeshfreeNode) vertex.getValues().get(MeshfreeModel.NODE));
      
      /*
       * Set the degeneration. The degeneration is getted from one of the faces connected 
       * to the vertex. It is assumed that the degeneration is the same for the whole 
       * smoohing domain.
       */
      Face aux = this.getDomainDataStructure().getFacesWithTheVertex(vertex.getId()).getFirst();
      domain.setDg((Degeneration) aux.getValue(DataModel.DEGENERATION));
      
      /*
       * Set the analysis model and constitutive model, getting them from one of the faces 
       * connected to the vertex. Is is assumed that they are the same for all the faces 
       * belonging to the smoothing domain.
       */
      domain.setAnalysisModel((AnalysisModel) aux.getValue(DataModel.ANALYSIS_MODEL));
      domain.setConstitutiveModel((ConstitutiveModel) aux.getValue(DataModel.CONSTITUTIVE_MODEL));
      
      
      //Setting some variables
      Face face;
      Edge[] edges;
      
      IPoint3d[] triangleVertices = new IPoint3d[3]; 
      
      IPoint3d centroid; //The centroid of the triangle
      IPoint3d midP1; //The mid point of an edge
      IPoint3d midP2; //The mid point of an edge
      double area = 0.0; //The area of the domain
      
      //Loop over the faces connected by this vertex
      ListIterator<Face> faces = this.getDomainDataStructure().getFacesWithTheVertex(vertex.getId()).listIterator();
      while (faces.hasNext()) {
        face = faces.next();
        
        boolean[] isOuter = {false, false}; //Check if one of the edges connected to the node is outer
        
        //Reading the edges of the face that contains the vertex
        edges = face.getEdges(vertex);
        
        //Check if the edges are on the boundary
        for (int i = 0; i < edges.length; i++) {
          if (edges[i].isOuter()) {
            isOuter[i] = true;
          }
        }
        
        //Evaluating the mid points of the edges
        midP1 = edges[0].getMidPoint().getCoords();
        midP2 = edges[1].getMidPoint().getCoords();
        
        //Evaluating the centroid of the triangle
        Loop loop = face.getLoopList().getFirst();
        ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
        HalfEdge he;
        int counter = 0;
        
        while (hes.hasNext()) {
          he = hes.next();
          IPoint3d heVertex = he.getVertex().getCoords();
          triangleVertices[counter] = heVertex;
          counter++;
        }
       
        centroid = new IPoint3d(
            (triangleVertices[0].getX() + triangleVertices[1].getX() + triangleVertices[2].getX()) / 3.0, 
            (triangleVertices[0].getY() + triangleVertices[1].getY() + triangleVertices[2].getY()) / 3.0);
        
        //The area of the integration domain
        double area1 = Math.abs(vertex.getCoords().getX() * (midP1.getY() - centroid.getY()) 
            + midP1.getX() * (centroid.getY() - vertex.getCoords().getY()) 
            + centroid.getX() * (vertex.getCoords().getY() - midP1.getY())) / 2.0 ;
        double area2 = Math.abs(vertex.getCoords().getX() * (centroid.getY() - midP2.getY()) 
            + centroid.getX() * (midP2.getY() - vertex.getCoords().getY()) 
            + midP2.getX() * (vertex.getCoords().getY() - centroid.getY())) / 2.0 ;
        area += area1 + area2;
                
        //Generation of the two one-dimensional integration cells of this face
        UnidimensionalIntCell cell1 = new UnidimensionalIntCell();
        cell1.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell1.addVertex(midP1);
        cell1.addVertex(centroid);
        cell1.setShape(new L2());
        cell1.setIntegrationDomain(domain);
        
        UnidimensionalIntCell cell2 = new UnidimensionalIntCell();
        cell2.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell2.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell2.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell2.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell2.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell2.addVertex(centroid);
        cell2.addVertex(midP2);
        cell2.setShape(new L2());
        cell2.setIntegrationDomain(domain);
        
        //Setting the outward normal of the cells
        cell1.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midP1, centroid, vertex, area1, face));
        cell2.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midP2, centroid, vertex, area2, face));
        
        //Adding the cells to the domain
        domain.addIntegrationCell(cell1);
        domain.addIntegrationCell(cell2);
        
        //Set the cell on the eventual outer edges
        if (isOuter[0]) {
          UnidimensionalIntCell cell3 = new UnidimensionalIntCell();
          cell3.setLabel("IC-" + String.valueOf(labelIndex));
          labelIndex++;
          cell3.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
          cell3.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
          cell3.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
          cell3.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
          cell3.addVertex(vertex.getCoords());
          cell3.addVertex(midP1);
          cell3.setShape(new L2());
          cell3.setIntegrationDomain(domain);
          cell3.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertex.getCoords(), midP1, 
              new Vertex("", centroid), area1, face));
          
          domain.addIntegrationCell(cell3);
        }
        
        if (isOuter[1]) {
          UnidimensionalIntCell cell4 = new UnidimensionalIntCell();
          cell4.setLabel("IC-" + String.valueOf(labelIndex));
          labelIndex++;
          cell4.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
          cell4.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
          cell4.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
          cell4.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
          cell4.addVertex(midP2);
          cell4.addVertex(vertex.getCoords());
          cell4.setShape(new L2());
          cell4.setIntegrationDomain(domain);
          cell4.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midP2, vertex.getCoords(), 
              new Vertex("", centroid), area2, face));
          
          domain.addIntegrationCell(cell4);
        }
        
      } //End loop over the faces connected to the vertex
      
      //Setting the area into the integration domain values
      domain.setValue(SmoothingDomain.SMOOTHING_AREA, area);
            
      //Setting the integration order
      domain.setIntegrationOrder(this.getIntegrationOrder());
      
      //Adding the domain to the list in the model
      this.getModel().addIntegrationDomain(domain);
      
      //Updating the counter for the domain label
      labelIndex++;
      
    } //End loop over the vertices
  }
  
//  /**
//   * Generates the smoothing domains of a planar PIM model. Each 
//   * domain is represented by unidimensional integration cells, 
//   * created using the background triangulation of the model domain.
//   */
//  private void generateSmoothingDomainsOLD() {
//    
//    //Loop over the vertices of the data structure
//    ListIterator<Vertex> vertices = this.getDomainDataStructure().getVerticesList().listIterator();
//    Vertex vertex;  
//    while (vertices.hasNext()) {
//      
//      //The selected vertex
//      vertex = vertices.next();
//      
//      //Counter for the integration cells label
//      int labelIndex = 1; 
//      
//      //Construction of the integration domain
//      IntegrationDomain domain = new IntegrationDomain("SD-" + vertex.getId());
//      
//      //Setting some variables
//      Face face;
//      IPoint3d[] triangleVertices = new IPoint3d[2]; //The other two vertices of the triangle
//      boolean[] isOuter = {false, false}; //Check if one of the edges connected to the node is outer
//      IPoint3d centroid; //The centroid of the triangle
//      IPoint3d midP1; //The mid point of an edge
//      IPoint3d midP2; //The mid point of an edge
//      double area = 0.0; //The area of the domain
//      
//      //Loop over the faces connected by this vertex
//      ListIterator<Face> faces = this.getDomainDataStructure().getFacesWithTheVertex(vertex.getId()).listIterator();
//      while (faces.hasNext()) {
//        face = faces.next();
//        
//        //Searching for the coordinates of the triangle vertices
//        Loop loop = face.getLoopList().getFirst();
//        ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
//        HalfEdge he;
//        int counter = 0;
//        
//        while (hes.hasNext()) {
//          he = hes.next();
//          IPoint3d heVertex = he.getVertex().getCoords();
//          if (!heVertex.isTheSame(vertex.getCoords())) {
//            triangleVertices[counter] = heVertex;
//            if (he.isOuter()) {
//              isOuter[counter] = true;
//            }
//            counter++;
//          }
//        }
//        
//        //The centroid of the triangle
//        centroid = new IPoint3d(
//            (vertex.getCoords().getX() + triangleVertices[0].getX() + triangleVertices[1].getX()) / 3.0, 
//            (vertex.getCoords().getY() + triangleVertices[0].getY() + triangleVertices[1].getY()) / 3.0);
//        
//        //The mid points of the edges
//        midP1 = new IPoint3d((vertex.getCoords().getX() + triangleVertices[0].getX()) / 2.0, 
//            (vertex.getCoords().getY() + triangleVertices[0].getY()) / 2.0);
//        midP2 = new IPoint3d((vertex.getCoords().getX() + triangleVertices[1].getX()) / 2.0, 
//            (vertex.getCoords().getY() + triangleVertices[1].getY()) / 2.0);
//        
//        //The area of the integration domain
//        double area1 = Math.abs(vertex.getCoords().getX() * (midP1.getY() - centroid.getY()) 
//            + midP1.getX() * (centroid.getY() - vertex.getCoords().getY()) 
//            + centroid.getX() * (vertex.getCoords().getY() - midP1.getY())) / 2.0 ;
//        double area2 = Math.abs(vertex.getCoords().getX() * (centroid.getY() - midP2.getY()) 
//            + centroid.getX() * (midP2.getY() - vertex.getCoords().getY()) 
//            + midP2.getX() * (vertex.getCoords().getY() - centroid.getY())) / 2.0 ;
//        area += area1 + area2;
//                
//        //Generation of the two one-dimensional integration cells of this face
//        UnidimensionalIntCell cell1 = new UnidimensionalIntCell();
//        cell1.setLabel("IC-" + String.valueOf(labelIndex));
//        labelIndex++;
//        cell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
//        cell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
//        cell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
//        cell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
//        cell1.addVertex(midP1);
//        cell1.addVertex(centroid);
//        cell1.setShape(new L2());
//        cell1.setIntegrationDomain(domain);
//        
//        UnidimensionalIntCell cell2 = new UnidimensionalIntCell();
//        cell2.setLabel("IC-" + String.valueOf(labelIndex));
//        labelIndex++;
//        cell2.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
//        cell2.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
//        cell2.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
//        cell2.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
//        cell2.addVertex(centroid);
//        cell2.addVertex(midP2);
//        cell2.setShape(new L2());
//        cell2.setIntegrationDomain(domain);
//        
//        //Setting the outward normal of the cells
//        cell1.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midP1, centroid, vertex, area1, face));
//        cell2.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midP2, centroid, vertex, area2, face));
//        
//        //Adding the cells to the domain
//        domain.addIntegrationCell(cell1);
//        domain.addIntegrationCell(cell2);
//        
//        //Set the cell on the eventual outer edges
//        if (isOuter[0]) {
//          UnidimensionalIntCell cell3 = new UnidimensionalIntCell();
//          cell3.setLabel("IC-" + String.valueOf(labelIndex));
//          labelIndex++;
//          cell3.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
//          cell3.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
//          cell3.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
//          cell3.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
//          cell3.addVertex(vertex.getCoords());
//          cell3.addVertex(midP1);
//          cell3.setShape(new L2());
//          cell3.setIntegrationDomain(domain);
//          cell3.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertex.getCoords(), midP1, 
//              new Vertex("", centroid), area1, face));
//          
//          domain.addIntegrationCell(cell3);
//        }
//        
//        if (isOuter[1]) {
//          UnidimensionalIntCell cell4 = new UnidimensionalIntCell();
//          cell4.setLabel("IC-" + String.valueOf(labelIndex));
//          labelIndex++;
//          cell4.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
//          cell4.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
//          cell4.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
//          cell4.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
//          cell4.addVertex(midP2);
//          cell4.addVertex(vertex.getCoords());
//          cell4.setShape(new L2());
//          cell4.setIntegrationDomain(domain);
//          cell4.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midP2, vertex.getCoords(), 
//              new Vertex("", centroid), area2, face));
//          
//          domain.addIntegrationCell(cell4);
//        }
//        
//      } //End loop over the faces connected to the vertex
//      
//      //Setting the area into the integration domain values
//      domain.setValue(SmoothingDomain.SMOOTHING_AREA, area);
//            
//      //Setting the integration order
//      domain.setIntegrationOrder(this.getIntegrationOrder());
//      
//      //Adding the domain to the list in the model
//      this.getModel().addIntegrationDomain(domain);
//      
//      //Updating the counter for the domain label
//      labelIndex++;
//      
//    } //End loop over the vertices
//  }
  
  /**
   * Compute the outward normal of the line between the points A and B. The outward direction 
   * is the one opposite to the position of the point O with respect to the line AB. A trial normal 
   * is evaluated using the coordinates of the points A and B; its direction is then defined 
   * considering its position with respect to the point O. The outward normal is the one that 
   * doesn't belong to the triangle ABO. The condition is checked with the scalar product between the 
   * trial normal and the vector from the mid-point of the segment AB and the point O. If the 
   * product is positive, the opposite direction to the trial one must be considered.
   * @param pointA the first point defining the line
   * @param pointB the second point defining the line
   * @param pointO the point defining the inward position
   * @param area the area of the triangle ABO
   * @param face the face where the integration cells are constructed
   * @return the X and Y components of the outward normal
   */
  private double[] computeOutwardNormal(IPoint3d pointA, IPoint3d pointB, Vertex pointO, double area, Face face) {
    
    //Initialization of the outward normal
    double[] normal = new double[2];
    
    //The length of the segment AB
    double lengthAB = Math.sqrt(Math.pow(pointA.getX() - pointB.getX(), 2) 
        + Math.pow(pointA.getY() - pointB.getY(), 2));
    
    //The trial normal
    double nx = - (pointB.getY() - pointA.getY()) / lengthAB;
    double ny = (pointB.getX() - pointA.getX()) / lengthAB;
    
    //The vector from the mid-point of the cell (V) to the vertex (O)
    double midPointX = (pointA.getX() + pointB.getX()) / 2.0;
    double midPointY = (pointA.getY() + pointB.getY()) / 2.0;
    
    double vx = pointO.getCoords().getX() - midPointX;
    double vy = pointO.getCoords().getY() - midPointY;
    
    //The scalar product between the trial normal and the vector VO
    double scalar = nx * vx + ny * vy;
    
    //If the scalar product is positive, the trial normal is inward
    if (scalar < 0) {
      normal[0] = nx;
      normal[1] = ny;
    } else {
      normal[0] = -nx;
      normal[1] = -ny;
    }
    
    return normal;
  }
  
//  /**
//   * Compute the outward normal of the line between the points A and B. The outward direction 
//   * is the one opposite to the position of the point O with respect to the line AB. A trial normal 
//   * is evaluated using the coordinates of the points A and B; its direction is then defined 
//   * considering its position with respect to the point O. The outward normal is the one that 
//   * doesn't belong to the triangle ABO.
//   * @param pointA the first point defining the line
//   * @param pointB the second point defining the line
//   * @param pointO the point defining the inward position
//   * @param area the area of the triangle ABO
//   * @param face the face where the integration cells are constructed
//   * @return the X and Y components of the outward normal
//   */
//  private double[] computeOutwardNormalOLD(IPoint3d pointA, IPoint3d pointB, Vertex pointO, double area, Face face) {
//    //Initialization of the outward normal
//    double[] normal = new double[2];
//    //The length of the segment AB
//    double lengthAB = Math.sqrt(Math.pow(pointA.getX() - pointB.getX(), 2) 
//        + Math.pow(pointA.getY() - pointB.getY(), 2));
//    //The trial normal
//    double nx = - (pointB.getY() - pointA.getY()) / lengthAB;
//    double ny = (pointB.getX() - pointA.getX()) / lengthAB;
//    //The heigth of the triangle from the point O
//    double d = 2.0 * area / lengthAB;
//    /*
//     * Checking if the trial normal is outward
//     */
//    //Scaled normal direction for the definition of a point to be checked with the is-inside condition on the face
//    double hx = 0.5 * d * nx;
//    double hy = 0.5 * d * ny;
//    //Creation of a points defined as the sum of O with the vector h, to be checked with the is-inside condition
//    Vertex k = new Vertex();
//    k.setCoords(new IPoint3d(pointO.getCoords().getX() + hx, pointO.getCoords().getY() + hy));
//    boolean isInside = k.isInsideWn(face);
//    if (isInside) {
//      normal[0] = nx;
//      normal[1] = ny;
//    } else {
//      normal[0] = -nx;
//      normal[1] = -ny;
//    }
//    
//    return normal;
//  }

  /**
   * Generates the triangular background integration domains of a 
   * planar PIM model. These domains are used to integrate the vector 
   * of nodal forces.
   */
  private void generateBackgroundDomains() {
    
    //Counter for the domain label
    int labelIndex = 1;
    
    //Loop over the triangular faces
    ListIterator<Face> triFaces = this.getDomainDataStructure().getFacesList().listIterator();
    Face triFace;
    
    while (triFaces.hasNext()) {
      triFace = triFaces.next();
      
      //An instance of the class IntegrationDomain
      IntegrationDomain intDom = new IntegrationDomain("BGD-" + Integer.toString(labelIndex));
      
      //An instance of the class IntegrationCell
      TriangularIntCell intCell = new TriangularIntCell();
      
      //Setting the parameters of the cell
      intCell.setAnalysisModel((AnalysisModel) triFace.getValues().get(DataModel.ANALYSIS_MODEL));
      intCell.setConstitutiveModel((ConstitutiveModel) triFace.getValues().get(DataModel.CONSTITUTIVE_MODEL));
//      intCell.setMaterial((Material) triFace.getValues().get(MeshfreeModel.MATERIAL));
      
      //Adding the vertices
      Loop loop = triFace.getLoopList().getFirst();
      ListIterator<HalfEdge> halfEdges = loop.getHalfEdgeList().listIterator();
      HalfEdge halfEdge;
      while (halfEdges.hasNext()) {
        halfEdge = halfEdges.next();
        intCell.addVertex(halfEdge.getVertex().getCoords());
      }
      
      //Adding the cell to the domain
      intDom.addIntegrationCell(intCell);
      
      //Setting the integration order
      intDom.setIntegrationOrder(this.backgroundCellsIntegrationOrder);
      
      //Adding the domain to the list in the model
      ((NsPimMeshfreeModel) this.getModel()).getBackgroundIntegrationDomains().add(intDom);
        
    } //End of the cycle over the faces
  }
  
//  private void generateBoundaryDomains() {
//    
//    //Counter for the domain label
//    int labelIndex = 1;
//    
//    //The list of boundary edges
//    ExtractBoundaryEdges exBoundary = new ExtractBoundaryEdges(this.getDomainDataStructure());
//    
//    //List iterator for the boundary edges
//    ListIterator<Edge> edges = exBoundary.getBoundaryEdges().listIterator();
//    Edge edge;
//    
//    while (edges.hasNext()) {
//      
//      edge = edges.next();
//      
//      //The face of this edge
//      Face face;
//      HalfEdge rhed = edge.getRightHalfEdge();
//      HalfEdge lhed = edge.getLeftHalfEdge();
//      if (rhed.getLoop().getFace() != null) {
//        face = rhed.getLoop().getFace();
//      } else {
//        face = lhed.getLoop().getFace();
//      }
//      
//      //Instance of the boundary integration domain
//      IntegrationDomain intDom = new IntegrationDomain("BD-" + Integer.toString(labelIndex));
//      
//      //Instance of the linear integration cell
//      IntegrationCell intCell = new UnidimensionalIntCell();
//      
//      //Setting the parameters of the cell
//      //TODO //See which analysis model should be associated to the linear cell
//      intCell.setAnalysisModel((AnalysisModel) face.getValues().get(MeshfreeModel.ANALYSIS_MODEL));
//      intCell.setConstitutiveModel((ConstitutiveModel) face.getValues().get(MeshfreeModel.CONSTITUTIVE_MODEL));
//      intCell.setMaterial((Material) face.getValues().get(MeshfreeModel.MATERIAL));
//      
//      //Adding the vertices
//      intCell.addVertex(edge.getVStart().getCoords());
//      intCell.addVertex(edge.getVEnd().getCoords());
//      
//      //Adding the integration cell to the integration domain
//      intDom.addIntegrationCell(intCell);
//      
//      //Setting the integration order
//      intDom.setIntegrationOrder(this.getBoundaryInterationOrder());
//      
//      //Adding the domain to the list in the model
//      this.getModel().addBoundaryIntegrationDomain(intDom);
//      
//    } //End of the loop on the edges
//  }

}
