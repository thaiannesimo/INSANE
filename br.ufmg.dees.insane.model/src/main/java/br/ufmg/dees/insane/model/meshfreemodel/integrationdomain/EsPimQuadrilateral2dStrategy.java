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

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

/**
 * The class {@link EsPimQuadrilateral2dStrategy} represents a strategy 
 * for the formation of smoothing domains of the ESPIM method in a 
 * two-dimensional domain, using background quadrilateral cells. 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class EsPimQuadrilateral2dStrategy extends Smoothed2dStrategy {

  @Override
  public void generateIntegrationDomains() {
    //Generation of the smoothing domains
    this.generateSmoothingDomains();
  }

  /**
   * Generates the smoothing domains of the edge-based point interpolation method 
   * (ES-PIM). The domains are generated using the background quadrilateral cells. 
   * A smoothing domains is created for each edge connecting the vertices of the 
   * edge with the centroids of the quadrilaterals adjacent to the edge.
   */
  private void generateSmoothingDomains() {

    ListIterator<Edge> edges = this.getDomainDataStructure().getEdgesList().listIterator();
    while (edges.hasNext()) {
      Edge edge = edges.next();
      EdgeBasedSmoothingDomain domain = new EdgeBasedSmoothingDomain("SD-" + edge.getId());
      domain.setEdge(edge);
      
      //Counter for the integration cells label
      int labelIndex = 1; 
      
      /*
       * Set the degeneration. The degeneration is gotten from one of the faces connected 
       * to the vertex. It is assumed that the degeneration is the same for the whole 
       * smoohing domain.
       */
      ArrayList<Face> faces = this.getDomainDataStructure().getFacesWithTheEdge(edge);
      Face aux = faces.get(0);
      domain.setDg((Degeneration) aux.getValue(DataModel.DEGENERATION));
      
      /*
       * Set the analysis model and constitutive model, getting them from one of the faces 
       * connected to the vertex. Is is assumed that they are the same for all the faces 
       * belonging to the smoothing domain.
       */
      domain.setAnalysisModel((AnalysisModel) aux.getValue(DataModel.ANALYSIS_MODEL));
      domain.setConstitutiveModel((ConstitutiveModel) aux.getValue(DataModel.CONSTITUTIVE_MODEL));
      
      Vertex edgeMidpoint = edge.getMidPoint();
      double area = 0.0;
      
      ListIterator<Face> facesIterator = faces.listIterator();
      while (facesIterator.hasNext()) {
        Face face = facesIterator.next();
        IPolygon polygon = face.faceToPolygon();
        IPoint3d centroid = polygon.getCentroid();
        
        //Generation of the two one-dimensional integration cells of this face
        UnidimensionalIntCell cell1 = new UnidimensionalIntCell();
        cell1.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell1.addVertex(edge.getVEnd().getCoords());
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
        cell2.addVertex(edge.getVStart().getCoords());
        cell2.setShape(new L2());
        cell2.setIntegrationDomain(domain);
        
        //Setting the outward normal of the cells
        cell1.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(edge.getVEnd().getCoords(), centroid, edgeMidpoint, area, face));
        cell2.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(centroid, edge.getVStart().getCoords(), edgeMidpoint, area, face));
        
        //Adding the cells to the domain
        domain.addIntegrationCell(cell1);
        domain.addIntegrationCell(cell2);
        
        //Set the cell on the eventual outer edges
        if (edge.isOuter()) {
          UnidimensionalIntCell cell3 = new UnidimensionalIntCell();
          cell3.setLabel("IC-" + String.valueOf(labelIndex));
          labelIndex++;
          cell3.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
          cell3.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
          cell3.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
          cell3.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
          cell3.addVertex(edge.getVStart().getCoords());
          cell3.addVertex(edge.getVEnd().getCoords());
          cell3.setShape(new L2());
          cell3.setIntegrationDomain(domain);
          cell3.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(edge.getVStart().getCoords(), edge.getVEnd().getCoords(), 
              new Vertex("", centroid), area, face));
          
          domain.addIntegrationCell(cell3);
        }
        
        //Evaluating the contribution to the smoothing area of this part
        ArrayList<IPoint3d> polygonPoints = new ArrayList<>();
        polygonPoints.add(centroid);
        polygonPoints.add(edge.getVStart().getCoords());
        polygonPoints.add(edge.getVEnd().getCoords());
        area = area + (new IPolygon(polygonPoints)).getArea();
        
      } //End loop over the faces
      
      //Setting the area into the integration domain values
      domain.setValue(SmoothingDomain.SMOOTHING_AREA, area);
            
      //Setting the integration order
      domain.setIntegrationOrder(this.getIntegrationOrder());
      
      //Adding the domain to the list in the model
      this.getModel().addIntegrationDomain(domain);
      
      //Updating the counter for the domain label
      labelIndex++;
      
    } //End loop over the edges
    
  }

}
