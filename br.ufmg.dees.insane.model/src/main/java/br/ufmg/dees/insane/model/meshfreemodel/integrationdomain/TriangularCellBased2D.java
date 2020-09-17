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
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ListIterator;

/**
 * A class representing a strategy for integration domains creation 
 * based on the cells tasselation of a two-dimensional 
 * domain defined during the nodal discretization phase. 
 * Each integration domain is constituted by a single integration cell.
 * @author Lapo Gori
 * @since september 2017
 *
 */
public class TriangularCellBased2D extends IntegrationDomainStrategy {

  /**
   * The number of cells in each integration domain.
   */
  private int numberOfCells;

  /**
   * Default constructor.
   */
  public TriangularCellBased2D() {
  }

  @Override
  public void generateIntegrationDomains() {

    //Auxiliary variables
    Face face;
    IntegrationDomain intDom;

    //Loop over the faces of the domain topology
    ListIterator<Face> faces = this.getDomainDataStructure().getFacesList().listIterator();
    while (faces.hasNext()) {
      //The current face
      face = faces.next();

      //Initialization of the new integration domain
      intDom = new IntegrationDomain();

      //Setting the label of the integration domain
      intDom.setLabel("ID-" + face.getId());

      //Setting the integration order
      intDom.setIntegrationOrder(this.getIntegrationOrder());

      //Setting the integration cells
      this.setIntegrationCells(intDom, face);

      //Add the integration domain to the list of integration domains of the model
      this.getModel().addIntegrationDomain(intDom);

    } //End loop over the faces of the half-edge data structure

  }

  /**
   * Set the integration cells for the informed integration domain.
   * @param intDom an integration domain
   * @param face the face associated to the informed integration domain
   */
  private void setIntegrationCells(IntegrationDomain intDom, Face face) {

    if (this.numberOfCells == 1) {

      /*
       * The integration cell coincide with the integration domain.
       */

      //Setting the integration cell of this domain
      IntegrationCell intCell = new TriangularIntCell();

      //Set the cell label
      intCell.setLabel("IC-1");

      //Set the cell vertices
      Loop loop = face.getLoopList().get(0);
      ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
      while (hes.hasNext()) { 
        //The current half-edge
        HalfEdge he = hes.next();
        //Read the vertex of this half-edge and add it to the vertices list of the cell
        intCell.addVertex(he.getVertex().getCoords());
      }

      //Set the cell values
      intCell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      intCell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      intCell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
      intCell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());

      //Add the cell to the integration domain
      intDom.addIntegrationCell(intCell);

    } else if (this.numberOfCells == 2) {

      /*
       * The triangular integration domain is divided in two triangular cells. The two 
       * cells are obtained dividing the original integration domain with a line from 
       * the midpoint of the edge with maximum length to the node opposite to that edge.
       */

      //The position of the vertex opposite to the midpoint in the vertices array
      int vertex3Index = 0;

      //The length of an edge
      double length = 0.0;

      //The edge with maximum length
      Edge maxEdge = null;

      //Initialization of the two integration cells
      IntegrationCell intCell1 = new TriangularIntCell();
      IntegrationCell intCell2 = new TriangularIntCell();

      //Setting the labels
      intCell1.setLabel("IC-1");
      intCell2.setLabel("IC-2");

      //Search for the edge with maximum length
      Loop loop = face.getLoopList().get(0);
      ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
      while (hes.hasNext()) { 
        //The current half-edge
        HalfEdge he = hes.next();
        //The edge associated to this half-edge
        Edge edge = he.getEdge();
        if (edge.getLength() > length) {
          length = edge.getLength();
          maxEdge = edge;
        }
      } //End loop over the half-edges

      //The additional vertex
      Vertex midPoint = maxEdge.getMidPoint(); 

      //Get the ordered vector of vertices and the vertex opposite to the midpoint
      Vertex[] vertices = new Vertex[3];
      Vertex vertex3 = null;
      hes = loop.getHalfEdgeList().listIterator();
      int counter = 0;
      while (hes.hasNext()) { 
        //The current half-edge
        HalfEdge he = hes.next();
        //The vertex associated to this half-edge
        Vertex vertex = he.getVertex();

        //Add the vertex to the array
        vertices[counter] = vertex;

        //Check for the vertex opposite to the midpoint
        if (!(vertex.isTheSame(maxEdge.getLeftHalfEdge().getVertex())) && !(vertex.isTheSame(maxEdge.getRightHalfEdge().getVertex()))) {
          vertex3 = vertex;
          vertex3Index = counter;
        } 

        //Updating the counter
        counter++;

      } //End loop over the half-edges

      //Reordering the vertices starting from the one opposite to the midpoint
      Vertex[] orderedVertices = new Vertex[3];
      switch (vertex3Index) {
        case 0:
          orderedVertices = vertices;
          break;
        case 1:
          orderedVertices[0] = vertex3;
          orderedVertices[1] = vertices[2];
          orderedVertices[2] = vertices[0];
          break;
        case 2:
          orderedVertices[0] = vertex3;
          orderedVertices[1] = vertices[0];
          orderedVertices[2] = vertices[1];
          break;
        default:
          break;
      }

      //Set the cells vertices
      intCell1.addVertex(orderedVertices[0].getCoords());
      intCell1.addVertex(orderedVertices[1].getCoords());
      intCell1.addVertex(midPoint.getCoords());

      intCell2.addVertex(orderedVertices[0].getCoords());
      intCell2.addVertex(midPoint.getCoords());
      intCell2.addVertex(orderedVertices[2].getCoords());

      //Set the attributes
      intCell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      intCell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      intCell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
      intCell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());

      intCell2.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      intCell2.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      intCell2.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
      intCell2.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());

      //Adding the cells to the integration domain
      intDom.addIntegrationCell(intCell1);
      intDom.addIntegrationCell(intCell2);

    } else if (this.numberOfCells == 3) {

      /*
       * The integration domain is divided in three triangular integration cells. The three triangles 
       * are obtained using the centroid of the integration domain as an additional vertex.
       */

      //Initialization of the three integration cells
      IntegrationCell intCell1 = new TriangularIntCell();
      IntegrationCell intCell2 = new TriangularIntCell();
      IntegrationCell intCell3 = new TriangularIntCell();

      //Setting the labels
      intCell1.setLabel("IC-1");
      intCell2.setLabel("IC-2");
      intCell3.setLabel("IC-3");

      //Getting the vertices of the integration domain
      IPoint3d[] triangleVertices = new IPoint3d[3];
      int counter = 0;
      Loop loop = face.getLoopList().getFirst();
      ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
      while (hes.hasNext()) {
        //The current half-edge 
        HalfEdge he = hes.next();
        triangleVertices[counter] = he.getVertex().getCoords();
        counter++;
      }

      //Evaluating the centroid of the integration domain
      IPoint3d centroid = new IPoint3d(
          (triangleVertices[0].getX() + triangleVertices[1].getX() + triangleVertices[2].getX()) / 3.0, 
          (triangleVertices[0].getY() + triangleVertices[1].getY() + triangleVertices[2].getY()) / 3.0);

      //Adding the vertices to the cells
      intCell1.addVertex(triangleVertices[0]);
      intCell1.addVertex(triangleVertices[1]);
      intCell1.addVertex(centroid);

      intCell2.addVertex(triangleVertices[1]);
      intCell2.addVertex(triangleVertices[2]);
      intCell2.addVertex(centroid);

      intCell3.addVertex(triangleVertices[2]);
      intCell3.addVertex(triangleVertices[0]);
      intCell3.addVertex(centroid);

      //Set the attributes
      intCell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      intCell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      intCell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
      intCell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());

      intCell2.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      intCell2.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      intCell2.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
      intCell2.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());

      intCell3.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      intCell3.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      intCell3.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
      intCell3.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());

      //Adding the cells to the integration domain
      intDom.addIntegrationCell(intCell1);
      intDom.addIntegrationCell(intCell2);
      intDom.addIntegrationCell(intCell3);


    } else if (this.numberOfCells == 4) {
      throw new UnsupportedOperationException("Unsupported number of integration cells");
    } else {
      throw new UnsupportedOperationException("Unsupported number of integration cells");
    }
  }

  /**
   * Returns the number of cells.
   * @return the number of cells
   */
  public int getNumberOfCells() {
    return numberOfCells;
  }

  /**
   * Set the number of cells.
   * @param numberOfCells the number of cells to set
   */
  public void setNumberOfCells(int numberOfCells) {
    this.numberOfCells = numberOfCells;
  }

}
