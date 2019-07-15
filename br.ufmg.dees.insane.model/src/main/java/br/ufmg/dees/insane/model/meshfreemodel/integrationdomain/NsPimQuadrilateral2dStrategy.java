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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * The class {@link NsPimQuadrilateral2dStrategy} represents a strategy 
 * for the formation of node-based smoothing domains, using quadrilateral 
 * background cells. The boundary of each smoothing domain is composed 
 * by the lines connecting the centroids of the cells with the mid-points 
 * of the cells boundaries. 
 * 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class NsPimQuadrilateral2dStrategy extends Smoothed2dStrategy {

  public NsPimQuadrilateral2dStrategy() {
  }

  @Override
  public void generateIntegrationDomains() {
    //Generation of the smoothing domains
    this.generateSmoothingDomains();
  }

  private void generateSmoothingDomains() {
    
    //Loop over the vertices of the data structure
    ListIterator<Vertex> vertices = this.getDomainDataStructure().getVerticesList().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      
      //The smoothing area
      double area = 0.0;
      
      //Counter used for the integration cells label
      int labelIndex = 1; 
      
      //Construction of the integration domain
      NodeBasedSmoothingDomain domain = new NodeBasedSmoothingDomain("SD-" + vertex.getId());
      
      //Set the node associated to the smoothing domain
      domain.setNode((MeshfreeNode) vertex.getValues().get(MeshfreeModel.NODE));
      
      /*
       * Set the degeneration. The degeneration is gotten from one of the faces connected 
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
      
      //Loop over the faces connected to this vertex
      ListIterator<Face> faces = this.getDomainDataStructure()
          .getFacesWithTheVertex(vertex.getId()).listIterator();
      while (faces.hasNext()) {
        Face face = faces.next();
        
        //Getting the centroid of the face
        IPolygon polygon = face.faceToPolygon();
        IPoint3d centroid = polygon.getCentroid();
        
        //Getting the edges of this face that contain this vertex
        Edge[] edges = face.getEdges(vertex);
        
        IPoint3d midpoint1 = edges[0].getMidPoint().getCoords();
        IPoint3d midpoint2 = edges[1].getMidPoint().getCoords();
        
        //Generation of the two one-dimensional integration cells of this face
        UnidimensionalIntCell cell1 = new UnidimensionalIntCell();
        cell1.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell1.addVertex(midpoint1);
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
        cell2.addVertex(midpoint2);
        cell2.setShape(new L2());
        cell2.setIntegrationDomain(domain);
        
        //Setting the outward normal of the cells
        cell1.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midpoint1, centroid, vertex, 0.0, face));
        cell2.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midpoint2, centroid, vertex, 0.0, face));
        
        //Adding the cells to the domain
        domain.addIntegrationCell(cell1);
        domain.addIntegrationCell(cell2);
        
        //Set the cell on the eventual outer edges
        if (edges[0].isOuter()) {
          UnidimensionalIntCell cell3 = new UnidimensionalIntCell();
          cell3.setLabel("IC-" + String.valueOf(labelIndex));
          labelIndex++;
          cell3.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
          cell3.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
          cell3.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
          cell3.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
          cell3.addVertex(vertex.getCoords());
          cell3.addVertex(midpoint1);
          cell3.setShape(new L2());
          cell3.setIntegrationDomain(domain);
          cell3.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertex.getCoords(), midpoint1, 
              new Vertex("", centroid), 0.0, face));
          
          domain.addIntegrationCell(cell3);
        }
        
        if (edges[1].isOuter()) {
          UnidimensionalIntCell cell4 = new UnidimensionalIntCell();
          cell4.setLabel("IC-" + String.valueOf(labelIndex));
          labelIndex++;
          cell4.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
          cell4.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
          cell4.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
          cell4.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
          cell4.addVertex(midpoint2);
          cell4.addVertex(vertex.getCoords());
          cell4.setShape(new L2());
          cell4.setIntegrationDomain(domain);
          cell4.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(midpoint2, vertex.getCoords(), 
              new Vertex("", centroid), 0.0, face));
          
          domain.addIntegrationCell(cell4);
        }
        
        //The area of the smoothing domain
        ArrayList<IPoint3d> polygonPoints = new ArrayList<>();
        polygonPoints.add(centroid);
        polygonPoints.add(midpoint1);
        polygonPoints.add(vertex.getCoords());
        polygonPoints.add(midpoint2);
        area = area + (new IPolygon(polygonPoints)).getArea();

      } //End loop over the faces
      
      //Setting the area into the integration domain values
      domain.setValue(SmoothingDomain.SMOOTHING_AREA, area);
            
      //Setting the integration order
      domain.setIntegrationOrder(this.getIntegrationOrder());
      
      //Adding the domain to the list in the model
      this.getModel().addIntegrationDomain(domain);
      
    } //End loop over the vertices
    
  }

}
