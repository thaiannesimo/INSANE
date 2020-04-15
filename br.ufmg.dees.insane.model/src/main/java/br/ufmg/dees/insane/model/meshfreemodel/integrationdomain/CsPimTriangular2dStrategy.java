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

      //Counter for the integration cells label
      int index = 0; 

      ArrayList<Vertex> vertices = face.getVertices();
      double area = 0.0;
      
      area = area + 0.5 * Math.abs(vertices.get(0).getCoords().getX() * (vertices.get(1).getCoords().getY() - vertices.get(2).getCoords().getY()) 
          + vertices.get(1).getCoords().getX() * (vertices.get(2).getCoords().getY() - vertices.get(0).getCoords().getY())
          + vertices.get(2).getCoords().getX() * (vertices.get(0).getCoords().getY() - vertices.get(1).getCoords().getY()));
      
      if (this.numberOfCells == 1) {
        /*
         * Create the domain
         */
        CellBasedSmoothingDomain domain = new CellBasedSmoothingDomain("SD-" + face.getId());
        domain.setFace(face);
        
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

        UnidimensionalIntCell cell01 = new UnidimensionalIntCell();
        UnidimensionalIntCell cell02 = new UnidimensionalIntCell();
        UnidimensionalIntCell cell03 = new UnidimensionalIntCell();
        
        ArrayList<UnidimensionalIntCell> cells = new ArrayList<UnidimensionalIntCell>();
        cells.add(cell01);
        cells.add(cell02);
        cells.add(cell03);
        
        int[] i = {0,1,2};
        int[] j = {1,2,0};
        int[] k = {2,0,1};
        
        for (UnidimensionalIntCell unidimensionalIntCell : cells) {
          unidimensionalIntCell.setLabel("IC-" + String.valueOf(index + 1));
          unidimensionalIntCell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
          unidimensionalIntCell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
          unidimensionalIntCell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
          unidimensionalIntCell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
          unidimensionalIntCell.addVertex(vertices.get(i[index]).getCoords());
          unidimensionalIntCell.addVertex(vertices.get(j[index]).getCoords());
          unidimensionalIntCell.setShape(new L2());
          unidimensionalIntCell.setIntegrationDomain(domain);
          //Setting the outward normal of the cells
          unidimensionalIntCell.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertices.get(i[index]).getCoords(),
              vertices.get(j[index]).getCoords(), vertices.get(k[index]), area, face));
          //Adding the cells to the domain
          domain.addIntegrationCell(unidimensionalIntCell);
          index++;
        }
        
        //Setting the area into the integration domain values
        domain.setValue(SmoothingDomain.SMOOTHING_AREA, area);
              
        //Setting the integration order
        domain.setIntegrationOrder(this.getIntegrationOrder());
        
        //Adding the domain to the list in the model
        this.getModel().addIntegrationDomain(domain);

      } else if (this.numberOfCells == 3) {
        
        IPoint3d centroid = new IPoint3d((vertices.get(0).getCoords().getX() + vertices.get(1).getCoords().getX() + vertices.get(2).getCoords().getX()) / 3.0,
            (vertices.get(0).getCoords().getY() + vertices.get(1).getCoords().getY() + vertices.get(2).getCoords().getY()) / 3.0);
        
        Vertex vertex;

        for (int i = 0; i < 3; i++) {
          /*
           * Create the domain
           */
          CellBasedSmoothingDomain domain = new CellBasedSmoothingDomain("SD-" + face.getId() + "-" + (i + 1));
          domain.setFace(face);
          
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
          
          vertex = vertices.get(i);
          
          Edge[] edges = face.getEdges(vertex); 
          IPoint3d midPointEdge1 = edges[0].getMidPoint().getCoords();            
          IPoint3d midPointEdge2 = edges[1].getMidPoint().getCoords();            

          ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
          points.add(vertex.getCoords());
          points.add(midPointEdge1);
          points.add(centroid);
          points.add(midPointEdge2);
          
          UnidimensionalIntCell cell01 = new UnidimensionalIntCell();
          UnidimensionalIntCell cell02 = new UnidimensionalIntCell();
          UnidimensionalIntCell cell03 = new UnidimensionalIntCell();
          UnidimensionalIntCell cell04 = new UnidimensionalIntCell();
          
          ArrayList<UnidimensionalIntCell> cells = new ArrayList<UnidimensionalIntCell>();
          cells.add(cell01);
          cells.add(cell02);
          cells.add(cell03);
          cells.add(cell04);
          
          int[] r = {0,1,2,3};
          int[] s = {1,2,3,0};
          int[] t = {3,0,1,2};
          
          for (int j = 0; j < cells.size(); j++) {
            UnidimensionalIntCell unidimensionalIntCell = cells.get(j);
            unidimensionalIntCell.setLabel("IC-" + String.valueOf(j + 1));
            unidimensionalIntCell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
            unidimensionalIntCell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
            unidimensionalIntCell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
            unidimensionalIntCell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
            unidimensionalIntCell.addVertex(points.get(r[j]));
            unidimensionalIntCell.addVertex(points.get(s[j]));
            unidimensionalIntCell.setShape(new L2());
            unidimensionalIntCell.setIntegrationDomain(domain);
            //Setting the outward normal of the cells
            unidimensionalIntCell.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(points.get(r[j]), 
                points.get(s[j]), new Vertex("", points.get(t[j])), (area / 3.0), face));
            //Adding the cells to the domain
            domain.addIntegrationCell(unidimensionalIntCell);
          }
  
          //Setting the area into the integration domain values
          domain.setValue(SmoothingDomain.SMOOTHING_AREA, (area / 3.0));
                
          //Setting the integration order
          domain.setIntegrationOrder(this.getIntegrationOrder());
          
          //Adding the domain to the list in the model
          this.getModel().addIntegrationDomain(domain);
        }
      }
    }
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
