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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * The class {@link CsPimTriangular2dStrategy} represents a strategy for the 
 * generation of two-dimensional smoothing domains of the cell-based 
 * smoothed point interpolation method (CS-PIM/CS-RPIM), using background 
 * triangular cells. 
 * 
 * @author Samir Silva Saliba
 * @since November 2019
 *
 */
public class CsPimTriangular2dStrategy extends Smoothed2dStrategy {

  /**
   * The number of smoothing cells in each integration domain.
   */
  private int numberOfSmoothingCells;
  private int numberOfCells;
  
  @Override
  public void generateIntegrationDomains() {
    //Generation of the smoothing domains
    this.generateSmoothingDomains();
  }
  
  private void generateSmoothingDomains() {
    ListIterator<Face> faces = this.getDomainDataStructure().getFacesList().listIterator();
    while (faces.hasNext()) {
      Face face = faces.next();
      CellBasedSmoothingDomain domain = new CellBasedSmoothingDomain("SD-" + face.getId());
      domain.setFace(face);

      //Counter for the integration cells label
      int labelIndex = 1; 

      /*
       * Set the degeneration
       */
      domain.setDg((Degeneration) face.getValue(DataModel.DEGENERATION));
      
      /*
       * Set the analysis model and constitutive model, getting them from one of the faces 
       * connected to the vertex. Is is assumed that they are the same for all the faces 
       * belonging to the smoothing domain.
       */
      domain.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
      domain.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
      
      ArrayList<Vertex> vertices = face.getVertices();
      double area = 0.0;
      
      //      double x = (vertices.get(0).getCoords().getX() + vertices.get(1).getCoords().getX() 
      //          + vertices.get(2).getCoords().getX()) / 3.0;
      //      double y = (vertices.get(0).getCoords().getY() + vertices.get(1).getCoords().getY() 
      //          + vertices.get(2).getCoords().getY()) / 3.0;
      //      IPoint3d centroid = new IPoint3d(x, y);
      
      area = area + 0.5 * Math.abs(vertices.get(0).getCoords().getX() * (vertices.get(1).getCoords().getY() - vertices.get(2).getCoords().getY()) 
          + vertices.get(1).getCoords().getX() * (vertices.get(2).getCoords().getY() - vertices.get(0).getCoords().getY())
          + vertices.get(2).getCoords().getX() * (vertices.get(0).getCoords().getY() - vertices.get(1).getCoords().getY())) / 3;
      
      if (this.numberOfCells == 1 || domain.getIntegrationCells().size() == 3) {
        UnidimensionalIntCell cell01 = new UnidimensionalIntCell();
        cell01.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell01.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell01.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell01.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell01.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell01.addVertex(vertices.get(0).getCoords());
        cell01.addVertex(vertices.get(1).getCoords());
        cell01.setShape(new L2());
        cell01.setIntegrationDomain(domain);
        
        UnidimensionalIntCell cell02 = new UnidimensionalIntCell();
        cell02.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell02.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell02.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell02.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell02.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell02.addVertex(vertices.get(1).getCoords());
        cell02.addVertex(vertices.get(2).getCoords());
        cell02.setShape(new L2());
        cell02.setIntegrationDomain(domain);
        
        UnidimensionalIntCell cell03 = new UnidimensionalIntCell();
        cell03.setLabel("IC-" + String.valueOf(labelIndex));
        labelIndex++;
        cell03.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
        cell03.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
        cell03.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
        cell03.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
        cell03.addVertex(vertices.get(2).getCoords());
        cell03.addVertex(vertices.get(0).getCoords());
        cell03.setShape(new L2());
        cell03.setIntegrationDomain(domain);
        
        //Setting the outward normal of the cells
        cell01.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertices.get(0).getCoords(), vertices.get(1).getCoords(), vertices.get(2), area, face));
        cell02.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertices.get(1).getCoords(), vertices.get(2).getCoords(), vertices.get(0), area, face));
        cell03.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertices.get(2).getCoords(), vertices.get(0).getCoords(), vertices.get(1), area, face));
        
        //Adding the cells to the domain
        domain.addIntegrationCell(cell01);
        domain.addIntegrationCell(cell02);
        domain.addIntegrationCell(cell03);

        //Setting the area into the integration domain values
        domain.setValue(SmoothingDomain.SMOOTHING_AREA, area);
              
        //Setting the integration order
        domain.setIntegrationOrder(this.getIntegrationOrder());
        
        //Adding the domain to the list in the model
        this.getModel().addIntegrationDomain(domain);
        
        //Updating the counter for the domain label
        labelIndex++;
      }
    }
      
    
      
//      Vertex edgeMidpoint = edge.getMidPoint();
//      boolean isOuter = edge.isOuter();
//      
//      ListIterator<Face> facesIterator = faces.listIterator();
//      while (facesIterator.hasNext()) {
//        Face face = facesIterator.next();
//        
//        ArrayList<Vertex> vertices = face.getVertices();
//        double x = (vertices.get(0).getCoords().getX() + vertices.get(1).getCoords().getX() 
//            + vertices.get(2).getCoords().getX()) / 3.0;
//        double y = (vertices.get(0).getCoords().getY() + vertices.get(1).getCoords().getY() 
//            + vertices.get(2).getCoords().getY()) / 3.0;
//        IPoint3d centroid = new IPoint3d(x, y);
//        
//        area = area + 0.5 * Math.abs(vertices.get(0).getCoords().getX() * (vertices.get(1).getCoords().getY() - vertices.get(2).getCoords().getY()) 
//            + vertices.get(1).getCoords().getX() * (vertices.get(2).getCoords().getY() - vertices.get(0).getCoords().getY())
//            + vertices.get(2).getCoords().getX() * (vertices.get(0).getCoords().getY() - vertices.get(1).getCoords().getY())) / 3;
//        
//        //Generation of the two one-dimensional integration cells of this face
//        UnidimensionalIntCell cell1 = new UnidimensionalIntCell();
//        cell1.setLabel("IC-" + String.valueOf(labelIndex));
//        labelIndex++;
//        cell1.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
//        cell1.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
//        cell1.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
//        cell1.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
//        cell1.addVertex(edge.getVEnd().getCoords());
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
//        cell2.addVertex(edge.getVStart().getCoords());
//        cell2.setShape(new L2());
//        cell2.setIntegrationDomain(domain);
//        
//        //Setting the outward normal of the cells
//        cell1.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(edge.getVEnd().getCoords(), centroid, edgeMidpoint, area, face));
//        cell2.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(centroid, edge.getVStart().getCoords(), edgeMidpoint, area, face));
//        
//        //Adding the cells to the domain
//        domain.addIntegrationCell(cell1);
//        domain.addIntegrationCell(cell2);
//        
//        //Set the cell on the eventual outer edges
//        if (isOuter) {
//          UnidimensionalIntCell cell3 = new UnidimensionalIntCell();
//          cell3.setLabel("IC-" + String.valueOf(labelIndex));
//          labelIndex++;
//          cell3.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
//          cell3.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
//          cell3.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
//          cell3.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
//          cell3.addVertex(edge.getVStart().getCoords());
//          cell3.addVertex(edge.getVEnd().getCoords());
//          cell3.setShape(new L2());
//          cell3.setIntegrationDomain(domain);
//          cell3.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(edge.getVStart().getCoords(), edge.getVEnd().getCoords(), 
//              new Vertex("", centroid), area, face));
//          
//          domain.addIntegrationCell(cell3);
//        }
//
//      } //End loop over the faces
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
//    }
  }

  /**
   * Returns the number of smoothing cells.
   * @return the number of smoothing cells
   */
  public int getNumberOfSmoothingCells() {
    return numberOfSmoothingCells;
  }

  /**
   * Set the number of smoothing cells.
   * @param numberOfSmoothingCells the number of smoothing cells to set
   */
  public void setNumberOfSmoothingCells(int numberOfSmoothingCells) {
    this.numberOfSmoothingCells = numberOfSmoothingCells;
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
