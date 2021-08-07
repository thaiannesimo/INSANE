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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/**
 * A class representing the strategy for generation of node-based smoothing 
 * domains for a two-dimensional model.
 * 
 * @author Lapo Gori
 * @since march 2017
 * @version june 2020, last modification september 2020 (Samir Silva Saliba)
 *
 */
public class NsPim2dStrategy extends Smoothed2dStrategy {

  /**
   * The integration order for the triangular background integration cells.
   */
  //  private int[] backgroundCellsIntegrationOrder;

  /**
   * Returns the integration order of the triangular background cells.
   * @return the integration order of the triangular background cells
   */
  //  public int[] getBackgroundCellsIntegrationOrder() {
  //    return backgroundCellsIntegrationOrder;
  //  }

  /**
   * Set the integration order of the triangular background cells.
   * @param backgroundCellsIntegrationOrder the integration order to set
   */
  //  public void setBackgroundCellsIntegrationOrder(int[] backgroundCellsIntegrationOrder) {
  //    this.backgroundCellsIntegrationOrder = backgroundCellsIntegrationOrder;
  //  }

  @Override
  public void generateIntegrationDomains() {

    /*
     * Generates the vertices defining the boundaries of the node-based 
     * smoothing domains.
     */
    this.generateVertices();

    //Generation of the smoothing domains
    this.generateSmoothingDomains();

    //Generation of the background integration domains based on the triangular faces
    //    this.generateBackgroundDomains();

    //Generation of the boundary domains (SERVONO ????)//TODO
    //    this.generateBoundaryDomains();
  }

  /**
   * This method generate the vertices in the faces and on the vertices.
   * 
   * When include the integration cell vertex in the map using the line:
   *  face.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
   * the map of the several faces presented a strange behaviour, where more than one
   * map were modified in the same time (is possible that this problem happens because 
   * the map is been modified in processing time together threads). For overcome this
   * issue was necessary to changed the simple line by:
   *  HashMap<String, Object> map = this.insertIntegrationCellVertex(face);
   *  map.put(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
   *  face.setValues(map);
   * where the map was cloned and completely set.
   * Modificated by: Samir Silva Saliba (september 2020)
   * 
   */
  private void generateVertices() {
    /*
     * Generating the vertices associated to the centroids of 
     * the background cells.
     */
    int vertexCounter = 0 + this.getModel().getIntegrationCellsVertices().size();
    for (Face face : this.getDomainDataStructure().getFacesList()) {
      IPolygon polygon = face.faceToPolygon();
      IPoint3d centroid = polygon.getCentroid();
      IntegrationCellVertex integrationCellVertex = new IntegrationCellVertex();
      integrationCellVertex.setPoint(centroid);
      vertexCounter += 1;
      integrationCellVertex.setLabel(String.valueOf(vertexCounter));
      integrationCellVertex.setContainingFace(face);
      //face.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
      HashMap<String, Object> map = this.insertIntegrationCellVertex(face);
      map.put(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
      face.setValues(map);
      this.getModel().addIntegrationCellsVertex(integrationCellVertex);
    }

    /*
     * Generating the vertices associated to the midpoints of the 
     * edges of the background cells. If the edge lies on the boundary 
     * of the discrete model, it is necessary to set its containing 
     * face.
     */
    for (Edge edge : this.getDomainDataStructure().getEdgesList()) {
      Vertex midpoint = edge.getMidPoint();
      IntegrationCellVertex integrationCellVertex = new IntegrationCellVertex();
      integrationCellVertex.setPoint(midpoint.getCoords());
      vertexCounter += 1;
      integrationCellVertex.setLabel(String.valueOf(vertexCounter));
      integrationCellVertex.setContainingEdge(edge);
      if (edge.isOuter()) {
        integrationCellVertex.setContainingFace(this.getDomainDataStructure().getFaces(edge).get(0));
      }
      edge.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
      this.getModel().addIntegrationCellsVertex(integrationCellVertex);
    }

  }

  /**
   * Generates the smoothing domains twodimensional node-based smoothed 
   * point interpolation model. The smoothing domains are generated using the 
   * background cells composing the model domain. A smoothing domain is 
   * created for each node of the model, i.e. for each vertex of the 
   * background cells. For a given node, its smoothing domain is the 
   * polygon connecting the centroids of the faces connected to the 
   * node and the midpoints of the edges connected to the node.  
   */
  private void generateSmoothingDomains() {

    //Loop over the nodes of the discrete model/vertices of the triangular background cells
    for (Vertex nodalVertex : this.getDomainDataStructure().getVerticesList()) {

      //Construction of the integration domain
      NodeBasedSmoothingDomain smoothingDomain = new NodeBasedSmoothingDomain("SD-" + nodalVertex.getId());

      //Set the node associated to the smoothing domain
      smoothingDomain.setNode((MeshfreeNode) nodalVertex.getValues().get(MeshfreeModel.NODE));

      /*
       * Set the degeneration, analysis model, and constitutive model. These informations 
       * are taken from the first among the faces connected to the current vertex. It is 
       * assumed that such informations are the same for the whole smoothing domain.
       */
      Face aux = this.getDomainDataStructure().getFaces(nodalVertex.getId()).getFirst();
      this.transferFaceProperties(smoothingDomain, aux);
      //      smoothingDomain.setDg((Degeneration) aux.getValue(DataModel.DEGENERATION));
      //      smoothingDomain.setAnalysisModel((AnalysisModel) aux.getValue(DataModel.ANALYSIS_MODEL));
      //      smoothingDomain.setConstitutiveModel((ConstitutiveModel) aux.getValue(DataModel.CONSTITUTIVE_MODEL));

      //Initialization of the area of the smoothing domain
      double area = 0.0;

      /*
       * Getting the vertices to build the integration cells
       */
      ArrayList<IntegrationCellVertex> vertices = new ArrayList<IntegrationCellVertex>();
      //Getting the vertices associated to the faces connected to the current node
      //      for (Face face :  this.getDomainDataStructure().getFaces(nodalVertex)) {
      for (Face face :  this.getDomainDataStructure().getFaces(nodalVertex.getId())) {
        vertices.add((IntegrationCellVertex) face.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
      }
      
      //Getting the vertices associated to the edges connected to the current vertex.
      //Also checking if one of the edges is on the boundary. If it is, also the node 
      //is added to the vertices list
      boolean isOuter = false;
      for (Edge edge : this.getDomainDataStructure().getEdges(nodalVertex)) {
        if (edge.isOuter()) {
          isOuter = true;
          vertices.add(0, (IntegrationCellVertex) edge.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        } else {
          vertices.add((IntegrationCellVertex) edge.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        }
      }
      
      //Sorting the vertices in a counterclockwise manner
      ArrayList<IntegrationCellVertex> sortedVertices;
      
      /*
       * If the node is on the boundary, an instance of the class IntegrationCellVertex must 
       * be created for that node, and added to the list of vertices of the current 
       * smoothing domain.
       */
      if (isOuter) {
        IntegrationCellVertex integrationCellVertex = new IntegrationCellVertex();
        integrationCellVertex.setLabel(String.valueOf(this.getModel().getIntegrationCellsVertices().size() + 1));
        integrationCellVertex.setPoint(nodalVertex.getCoords());
        integrationCellVertex.setContainingVertex(nodalVertex);
        nodalVertex.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
        vertices.add(integrationCellVertex);
        this.getModel().addIntegrationCellsVertex(integrationCellVertex);
        sortedVertices = IntegrationCellVertex.sortVertices(vertices, integrationCellVertex, this.getDomainDataStructure());
      } else {
        sortedVertices = IntegrationCellVertex.sortVertices(vertices);
      }

      //Creating the integration cells
      if (isOuter) {
        /*
         * Evaluating the centroid of this smoothing domain, to be used to 
         * compute the normal vector to the boundary cells.
         */
        ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
        for (IntegrationCellVertex v : sortedVertices) {
          points.add(v.getPoint());
        }
        IPolygon polygon = new IPolygon(points);
        IPoint3d centroid = polygon.getCentroid();

        /*
         * Creating the cells
         */
        int cellCounter = 0;
        for (int i = 0; i < sortedVertices.size(); i++) {
          cellCounter++;
          int j = i + 1;
          if (i == sortedVertices.size() - 1) {
            j = 0;
          }
          IntegrationCellVertex firstVertex = sortedVertices.get(i);
          IntegrationCellVertex secondVertex = sortedVertices.get(j);
          if (firstVertex.getContainingVertex() != null) {
            /*
             * The first vertex is associated to a node and the second one 
             * to a boundary edge
             */
            this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
                secondVertex.getContainingFace(), smoothingDomain, centroid,
                secondVertex.getContainingEdge());

          } else if (secondVertex.getContainingVertex() != null) {
            /*
             * The second vertex is associated to a node and the first one 
             * to a boundary edge
             */
            this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
                firstVertex.getContainingFace(), smoothingDomain, centroid, 
                firstVertex.getContainingEdge());
          } else {
            /*
             * Internal cell. It must use the node as control 
             * point for the generation of the normal vector
             */
            Face face;
            if (firstVertex.getContainingFace() != null) {
              face = firstVertex.getContainingFace();
            } else {
              face = secondVertex.getContainingFace();
            }

            System.out.println("Nó, " + nodalVertex.getId() + ", Face, " + face.getId());
            
            this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
                face, smoothingDomain, nodalVertex.getCoords());
//            /*
//             * Evaluation of the contribution to the total area of the triangle 
//             * formed by the two vertices of this cell and the node.
//             */
//            area += 0.5 * Math.abs(firstVertex.getPoint().getX() 
//                * (secondVertex.getPoint().getY() - nodalVertex.getCoords().getY()) 
//                + secondVertex.getPoint().getX() 
//                * (nodalVertex.getCoords().getY() - firstVertex.getPoint().getY())
//                + nodalVertex.getCoords().getX() 
//                * (firstVertex.getPoint().getY() - secondVertex.getPoint().getY()));
          }
          
          /*
           * Evaluation of the contribution to the total area of the triangle 
           * formed by the two vertices of this cell and the node.
           */
          area += 0.5 * Math.abs(firstVertex.getPoint().getX() 
              * (secondVertex.getPoint().getY() - nodalVertex.getCoords().getY()) 
              + secondVertex.getPoint().getX() 
              * (nodalVertex.getCoords().getY() - firstVertex.getPoint().getY())
              + nodalVertex.getCoords().getX() 
              * (firstVertex.getPoint().getY() - secondVertex.getPoint().getY()));
          
        }//End loop over the vertices
      } else {
        /*
         * Creating the cells
         */
        int cellCounter = 0;
        for (int i = 0; i < sortedVertices.size(); i++) {
          cellCounter++;
          int j = i + 1;
          if (i == sortedVertices.size() - 1) {
            j = 0;
          }
          IntegrationCellVertex firstVertex = sortedVertices.get(i);
          IntegrationCellVertex secondVertex = sortedVertices.get(j);

          //Getting the face to be associated to this integration cell
          Face face;
          if (firstVertex.getContainingFace() != null) {
            face = firstVertex.getContainingFace();
          } else {
            face = secondVertex.getContainingFace();
          }
          this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
              face, smoothingDomain, nodalVertex.getCoords());
          /*
           * Evaluation of the contribution to the total area of the triangle 
           * formed by the two vertices of this cell and the node.
           */
          area += 0.5 * Math.abs(firstVertex.getPoint().getX() 
              * (secondVertex.getPoint().getY() - nodalVertex.getCoords().getY()) 
              + secondVertex.getPoint().getX() 
              * (nodalVertex.getCoords().getY() - firstVertex.getPoint().getY())
              + nodalVertex.getCoords().getX() 
              * (firstVertex.getPoint().getY() - secondVertex.getPoint().getY()));

        }
      } //End generation of integration cells

      //Setting the area into the integration domain values
      smoothingDomain.setValue(SmoothingDomain.SMOOTHING_AREA, area);

      //Setting the integration order
      smoothingDomain.setIntegrationOrder(this.getIntegrationOrder());

      //Setting the half-edge
      smoothingDomain.setHalfedge(this.getDomainDataStructure());

      //Adding the domain to the list in the model
      this.getModel().addIntegrationDomain(smoothingDomain);

    } //End loop over the vertices of the background cells
  }

  /**
   * Generates the triangular background integration domains of a 
   * planar PIM model. These domains are used to integrate the vector 
   * of nodal forces.
   */
  /*
   * private void generateBackgroundDomains() {
   * 
   * //Counter for the domain label int labelIndex = 1;
   * 
   * //Loop over the triangular faces ListIterator<Face> triFaces =
   * this.getDomainDataStructure().getFacesList().listIterator(); Face triFace;
   * 
   * while (triFaces.hasNext()) { triFace = triFaces.next();
   * 
   * //An instance of the class IntegrationDomain IntegrationDomain intDom = new
   * IntegrationDomain("BGD-" + Integer.toString(labelIndex));
   * 
   * //An instance of the class IntegrationCell TriangularIntCell intCell = new
   * TriangularIntCell();
   * 
   * //Setting the parameters of the cell intCell.setAnalysisModel((AnalysisModel)
   * triFace.getValues().get(DataModel.ANALYSIS_MODEL));
   * intCell.setConstitutiveModel((ConstitutiveModel)
   * triFace.getValues().get(DataModel.CONSTITUTIVE_MODEL)); //
   * intCell.setMaterial((Material)
   * triFace.getValues().get(MeshfreeModel.MATERIAL));
   * 
   * //Adding the vertices Loop loop = triFace.getLoopList().getFirst();
   * ListIterator<HalfEdge> halfEdges = loop.getHalfEdgeList().listIterator();
   * HalfEdge halfEdge; while (halfEdges.hasNext()) { halfEdge = halfEdges.next();
   * intCell.addVertex(halfEdge.getVertex().getCoords()); }
   * 
   * //Adding the cell to the domain intDom.addIntegrationCell(intCell);
   * 
   * //Setting the integration order
   * intDom.setIntegrationOrder(this.backgroundCellsIntegrationOrder);
   * 
   * //Adding the domain to the list in the model ((SmoothedPimMeshfreeModel)
   * this.getModel()).getBackgroundIntegrationDomains().add(intDom);
   * 
   * } //End of the cycle over the faces }
   */

  /*
   * private void generateBoundaryDomains() {
   * 
   * //Counter for the domain label int labelIndex = 1;
   * 
   * //The list of boundary edges ExtractBoundaryEdges exBoundary = new
   * ExtractBoundaryEdges(this.getDomainDataStructure());
   * 
   * //List iterator for the boundary edges ListIterator<Edge> edges =
   * exBoundary.getBoundaryEdges().listIterator(); Edge edge;
   * 
   * while (edges.hasNext()) {
   * 
   * edge = edges.next();
   * 
   * //The face of this edge Face face; HalfEdge rhed = edge.getRightHalfEdge();
   * HalfEdge lhed = edge.getLeftHalfEdge(); if (rhed.getLoop().getFace() != null)
   * { face = rhed.getLoop().getFace(); } else { face = lhed.getLoop().getFace();
   * }
   * 
   * //Instance of the boundary integration domain IntegrationDomain intDom = new
   * IntegrationDomain("BD-" + Integer.toString(labelIndex));
   * 
   * //Instance of the linear integration cell IntegrationCell intCell = new
   * UnidimensionalIntCell();
   * 
   * //Setting the parameters of the cell //TODO //See which analysis model should
   * be associated to the linear cell intCell.setAnalysisModel((AnalysisModel)
   * face.getValues().get(MeshfreeModel.ANALYSIS_MODEL));
   * intCell.setConstitutiveModel((ConstitutiveModel)
   * face.getValues().get(MeshfreeModel.CONSTITUTIVE_MODEL));
   * intCell.setMaterial((Material) face.getValues().get(MeshfreeModel.MATERIAL));
   * 
   * //Adding the vertices intCell.addVertex(edge.getVStart().getCoords());
   * intCell.addVertex(edge.getVEnd().getCoords());
   * 
   * //Adding the integration cell to the integration domain
   * intDom.addIntegrationCell(intCell);
   * 
   * //Setting the integration order
   * intDom.setIntegrationOrder(this.getBoundaryInterationOrder());
   * 
   * //Adding the domain to the list in the model
   * this.getModel().addBoundaryIntegrationDomain(intDom);
   * 
   * } //End of the loop on the edges }
   */
  
  /**
   * Clone the map to overcome the issue conform informed above.
   * @param face face that the map will be cloned
   * @return new map just like the old one
   */
  private HashMap<String, Object> insertIntegrationCellVertex(Face face) {
    HashMap<String, Object> map = new HashMap<String, Object>();
    Set<String> keySet = face.getValues().keySet();
    Iterator<String> keyIterator = keySet.iterator();
    while (keyIterator.hasNext()) {
      String key = (String) keyIterator.next();
      map.put(key, face.getValue(key));
    }
    return map;
  }
  
}
