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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/**
 * The class {@link EsPim2dStrategy} represents a strategy for the 
 * generation of two-dimensional smoothing domains of the edge-based 
 * smoothed point interpolation method (ES-PIM/ES/RPIM).
 * 
 * @author Lapo Gori
 * @since january 2018
 * @version june 2020, last modification august 2020 (Samir Silva Saliba)
 *
 */
public class EsPim2dStrategy extends Smoothed2dStrategy {

  public EsPim2dStrategy() {
  }

  @Override
  public void generateIntegrationDomains() {

    /*
     * Generates the vertices defining the boundaries of the edge-based 
     * smoothing domains.
     */
    this.generateVertices();

    //Generation of the smoothing domains
    this.generateSmoothingDomains();

  }

  /**
   * It generates the vertices of the smoothing domains of the edge-based 
   * smoothed point interpolation method (ES-PIM). Part of the vertices are the 
   * centroids of the background cells; the other correspond to the nodes of the
   * discrete model.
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
   * Modificated by: Samir Silva Saliba (January 2021)
   * 
   */
  private void generateVertices() {
    /*
     * Generation of the vertices associated to the vertices 
     * of the background cells.
     */
    int vertexCounter = 0 + this.getModel().getIntegrationCellsVertices().size();
    for (Vertex vertex : this.getDomainDataStructure().getVerticesList()) {
      IntegrationCellVertex integrationCellVertex = new IntegrationCellVertex();
      integrationCellVertex.setPoint(vertex.getCoords());
      integrationCellVertex.setLabel(vertex.getId());
      vertexCounter += 1;
      integrationCellVertex.setLabel(String.valueOf(vertexCounter));
      integrationCellVertex.setContainingVertex(vertex);
      vertex.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
      this.getModel().addIntegrationCellsVertex(integrationCellVertex);
    }

    /*
     * Generation of the vertices associated to the centroids of the 
     * faces of the background cells.
     */

    for (Face face : this.getDomainDataStructure().getFacesList()) {
      IPolygon polygon = face.faceToPolygon();
      IPoint3d centroid = polygon.getCentroid();
      //			ArrayList<Vertex> vertices = face.getVertices();
      //			double x = (vertices.get(0).getCoords().getX() + vertices.get(1).getCoords().getX() 
      //					+ vertices.get(2).getCoords().getX()) / 3.0;
      //			double y = (vertices.get(0).getCoords().getY() + vertices.get(1).getCoords().getY() 
      //					+ vertices.get(2).getCoords().getY()) / 3.0;
      //			IPoint3d centroid = new IPoint3d(x, y);
      IntegrationCellVertex integrationCellVertex = new IntegrationCellVertex();
      integrationCellVertex.setPoint(centroid);
      /*
       * These vertices are numbered progressively, starting from the 
       * last number of the vertices associated to the nodes.
       */
      vertexCounter += 1;
//      String label = "" + (this.getModel().getIntegrationCellsVertices().size() + 1);
      integrationCellVertex.setLabel(String.valueOf(vertexCounter));
      integrationCellVertex.setContainingFace(face);
      //face.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
      HashMap<String, Object> map = this.insertIntegrationCellVertex(face);
      map.put(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
      face.setValues(map);
      this.getModel().addIntegrationCellsVertex(integrationCellVertex);
    }
  }

  /**
   * Generates the smoothing domains of the edge-based point interpolation method 
   * (ES-PIM). The domains are generated using the background cells composing the 
   * the model domain. A smoothing domain is created for each edge of the 
   * background cells, connecting the vertices at the ends of the edge to the 
   * centroids of the two adjacent faces. 
   */
  private void generateSmoothingDomains() {

    for (Edge edge : this.getDomainDataStructure().getEdgesList()) {
      EdgeBasedSmoothingDomain smoothingDomain = new EdgeBasedSmoothingDomain("SD-" + edge.getId());
      smoothingDomain.setEdge(edge);

      /*
       * Setting the degeneration, analysis model, and constitutive model. These 
       * informations are taken from one of the faces connected to the current 
       * edge. It is implied that all the faces connected to the edge must 
       * have the same properties. 
       */
      ArrayList<Face> faces = this.getDomainDataStructure().getFaces(edge);
      Face aux = faces.get(0);
      this.transferFaceProperties(smoothingDomain, aux);
      //smoothingDomain.setDg((Degeneration) aux.getValue(DataModel.DEGENERATION));
      //smoothingDomain.setAnalysisModel((AnalysisModel) aux.getValue(DataModel.ANALYSIS_MODEL));
      //smoothingDomain.setConstitutiveModel((ConstitutiveModel) aux.getValue(DataModel.CONSTITUTIVE_MODEL));

      //Checking if the smoothing domain is a boundary smoothing domain
      boolean isOuter = edge.isOuter();

      //Getting the edge midpoint 
      IPoint3d edgeMidpoint = edge.getMidPoint().getCoords();

      //Initialization of the area of the smoothing domain
      double area = 0.0;

      if (isOuter) {
        //Getting the vertices to build the integration cells
        ArrayList<IntegrationCellVertex> vertices = new ArrayList<IntegrationCellVertex>();
        vertices.add((IntegrationCellVertex) edge.getVStart().getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        vertices.add((IntegrationCellVertex) edge.getVEnd().getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        vertices.add((IntegrationCellVertex) faces.get(0).getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));

        //Evaluating the area of the smoothing domain
        area = 0.5 * Math.abs(vertices.get(0).getPoint().getX() 
            * (vertices.get(1).getPoint().getY() - vertices.get(2).getPoint().getY()) 
            + vertices.get(1).getPoint().getX() 
            * (vertices.get(2).getPoint().getY() - vertices.get(0).getPoint().getY())
            + vertices.get(2).getPoint().getX() 
            * (vertices.get(0).getPoint().getY() - vertices.get(1).getPoint().getY()));

        //Sorting the vertices in a counterclockwise manner
        ArrayList<IntegrationCellVertex> sortedVertices = IntegrationCellVertex.sortVertices(vertices);

        //Creating the integration cells
        int cellCounter = 0;
        for (int i = 0; i < 3; i++) {
          cellCounter++;
          int j = i + 1;
          if (i == 2) {
            j = 0;
          }
          IntegrationCellVertex firstVertex = sortedVertices.get(i);
          IntegrationCellVertex secondVertex = sortedVertices.get(j);
          if (firstVertex.getContainingVertex() != null && secondVertex.getContainingVertex() != null) {
            /*
             * Boundary cell. It must use the centroid of the face as control 
             * point for the generation of the normal vector. Also, if the 
             * cell is a boundary cell, the edge where it lies on is stored in 
             * the degeneration of the cell.
             */
            this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
                faces.get(0), smoothingDomain, 
                ((IntegrationCellVertex) faces.get(0).getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX)).getPoint(), 
                edge);
          } else {
            /*
             * Internal cell. It must use the midpoint of the edge as control 
             * point for the generation of the normal vector
             */
            this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
                faces.get(0), smoothingDomain, edgeMidpoint);
          }
        }

      } else {
        /*
         * Getting the vertices to build the integration cells. The list of vertices is filled 
         * alternating vertices associated to nodes and vertices associated to faces. This is to 
         * evaluate correctly the area of the smoothing domain.
         */
        ArrayList<IntegrationCellVertex> vertices = new ArrayList<IntegrationCellVertex>();
        vertices.add((IntegrationCellVertex) edge.getVStart().getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        vertices.add((IntegrationCellVertex) faces.get(0).getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        vertices.add((IntegrationCellVertex) edge.getVEnd().getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
        vertices.add((IntegrationCellVertex) faces.get(1).getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));

        /*
         * Calculating the area of the smoothing domain, as the sum of the areas of the two 
         * triangular parts built on the edge.
         */
        area = 0.5 * Math.abs(vertices.get(0).getPoint().getX() * (vertices.get(1).getPoint().getY() - vertices.get(2).getPoint().getY()) 
            + vertices.get(1).getPoint().getX() * (vertices.get(2).getPoint().getY() - vertices.get(0).getPoint().getY())
            + vertices.get(2).getPoint().getX() * (vertices.get(0).getPoint().getY() - vertices.get(1).getPoint().getY()));
        area += 0.5 * Math.abs(vertices.get(2).getPoint().getX() * (vertices.get(3).getPoint().getY() - vertices.get(0).getPoint().getY()) 
            + vertices.get(3).getPoint().getX() * (vertices.get(0).getPoint().getY() - vertices.get(2).getPoint().getY())
            + vertices.get(0).getPoint().getX() * (vertices.get(2).getPoint().getY() - vertices.get(3).getPoint().getY()));

        //Sorting the vertices in a counterclockwise manner
        ArrayList<IntegrationCellVertex> sortedVertices = IntegrationCellVertex.sortVertices(vertices);

        //Creating the integration cells
        int cellCounter = 0;
        for (int i = 0; i < 4; i++) {
          cellCounter++;
          int j = i + 1;
          if (i == 3) {
            j = 0;
          }
          IntegrationCellVertex firstVertex = sortedVertices.get(i);
          IntegrationCellVertex secondVertex = sortedVertices.get(j);
          //Getting the face which this cell belongs to
          Face face;
          if (firstVertex.getContainingFace() != null) {
            face = firstVertex.getContainingFace();
          } else {
            face = secondVertex.getContainingFace();
          }
          this.addIntegrationCell(String.valueOf(cellCounter), firstVertex, secondVertex, 
              face, smoothingDomain, edgeMidpoint);
        }
      }

      //Setting the area into the integration domain values
      smoothingDomain.setValue(SmoothingDomain.SMOOTHING_AREA, area);

      //Setting the integration order
      smoothingDomain.setIntegrationOrder(this.getIntegrationOrder());
      
      //Setting the half-edge
      smoothingDomain.setHalfedge(this.getDomainDataStructure());

      //Adding the domain to the list in the model
      this.getModel().addIntegrationDomain(smoothingDomain);

    } //End loop over the edges

  }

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
