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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;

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
   * Default constructor.
   */
  public TriangularCellBased2D() {
  }

  @Override
  public void generateIntegrationDomains() {
    
    //Auxiliary variables
    Face face;
    IntegrationDomain intDom;
    IntegrationCell intCell;
    Loop loop;
    HalfEdge he;
    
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
      
      //Setting the integration cell of this domain
      intCell = new TriangularIntCell();
      
      //Set the cell label
      intCell.setLabel("IC-1");
      
      //Set the cell vertices
      loop = face.getLoopList().get(0);
      ListIterator<HalfEdge> hes = loop.getHalfEdgeList().listIterator();
      while (hes.hasNext()) { 
        //The current half-edge
        he = hes.next();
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
      
      //Add the integration domain to the list of integration domains of the model
      this.getModel().addIntegrationDomain(intDom);
      
    } //End loop over the faces of the half-edge data structure
    
  }

}
