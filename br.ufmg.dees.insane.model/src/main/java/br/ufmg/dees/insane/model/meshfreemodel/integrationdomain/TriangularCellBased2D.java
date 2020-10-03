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
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing a strategy for integration domains creation 
 * based on the cells tasselation of a two-dimensional 
 * domain defined during the nodal discretization phase. 
 * Each integration domain is constituted by a single integration cell.
 * @author Lapo Gori
 * @since september 2017
 * @version june 2020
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

		this.generateVertices();

		for (Face face : this.getDomainDataStructure().getFacesList()) {
			IntegrationDomain integrationDomain = new IntegrationDomain();
			integrationDomain.setLabel("ID-" + face.getId());
			integrationDomain.setIntegrationOrder(this.getIntegrationOrder());
			this.transferFaceProperties(integrationDomain, face);
			this.setIntegrationCells(integrationDomain, face);
			this.getModel().addIntegrationDomain(integrationDomain);
		}

	}

	/**
	 * It generates the vertices of the triangular integration domains. The method 
	 * only creates the instances of the class {@link IntegrationCellVertex} associated 
	 * to the vertices of the triangular background cells. When a triangular integration 
	 * domain is divided in more than one cell, additional instances of the 
	 * class {@link IntegrationCellVertex} must be created.
	 */
	private void generateVertices() {
		/*
		 * Generation of the vertices associated to the vertices 
		 * of the background cells.
		 */
		for (Vertex vertex : this.getDomainDataStructure().getVerticesList()) {
			IntegrationCellVertex integrationCellVertex = new IntegrationCellVertex();
			integrationCellVertex.setPoint(vertex.getCoords());
			integrationCellVertex.setLabel(vertex.getId());
			integrationCellVertex.setContainingVertex(vertex);
			vertex.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, integrationCellVertex);
			this.getModel().addIntegrationCellsVertex(integrationCellVertex);
		}

	}

	/**
	 * Set the integration cells for the informed integration domain.
	 * @param intDom an integration domain
	 * @param face the face associated to the informed integration domain
	 */
	private void setIntegrationCells(IntegrationDomain intDom, Face face) {

		TriangularIntCell integrationCell;

		switch (this.numberOfCells) {
		case 1:
			//Setting the integration cell of this domain
			integrationCell = new TriangularIntCell();

			//Set the cell label
			integrationCell.setLabel("IC-1");

			//Adding the vertices
			for (Vertex vertex : face.getVertices()) {
				integrationCell.addVertex((IntegrationCellVertex) vertex.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
			}

			//Set the cell values
			integrationCell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
			integrationCell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
			integrationCell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
			integrationCell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE, face);

			//Add the cell to the integration domain
			intDom.addIntegrationCell(integrationCell);

			break;

		case 3:
			//Getting the centroid of the face and creating a new IntegrationCellVertex
			IPoint3d centroid = face.faceToPolygon().getCentroid();
			IntegrationCellVertex centroidVertex = new IntegrationCellVertex();
			centroidVertex.setPoint(centroid);
			centroidVertex.setLabel("" + this.getModel().getIntegrationCellsVertices().size() + 1);
			centroidVertex.setContainingFace(face);
			face.setValue(MeshfreeModel.INTEGRATION_CELL_VERTEX, centroidVertex);
			this.getModel().addIntegrationCellsVertex(centroidVertex);

			ArrayList<Vertex> faceVertices = face.getVertices();

			for (int i = 0; i < 3; i++) {
				int j = i + 1;
				if (i == 2) {
					j = 0;
				}
				integrationCell = new TriangularIntCell();
				integrationCell.setLabel("IC-" + (i + 1));

				ArrayList<IntegrationCellVertex> unsortedVertices = new ArrayList<IntegrationCellVertex>();
				unsortedVertices.add(centroidVertex);
				unsortedVertices.add((IntegrationCellVertex) faceVertices.get(i).getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
				unsortedVertices.add((IntegrationCellVertex) faceVertices.get(j).getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));

				//Sorting the vertices in a counterclockwise manner
				ArrayList<IntegrationCellVertex> sortedVertices = IntegrationCellVertex.sortVertices(unsortedVertices);

				//Adding the vertices to the cell
				integrationCell.addVertex(sortedVertices.get(0));
				integrationCell.addVertex(sortedVertices.get(1));
				integrationCell.addVertex(sortedVertices.get(2));
				
				//Setting the attributes
				integrationCell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
				integrationCell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
				integrationCell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
				integrationCell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE, face);
				
				intDom.addIntegrationCell(integrationCell);
			}

		default:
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
