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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;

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
	private int numberOfCells;

	@Override
	public void generateIntegrationDomains() {

		/*
		 * Generates the vertices defining the boundaries of the cell-based 
		 * smoothing domains.
		 */
		this.generateVertices();

		//Generation of the smoothing domains
		this.generateSmoothingDomains();
	}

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

		if (this.numberOfCells == 3) {
			//TODO add the vertices associated to the centroid or orthocentre of the triangular cell
			//TODO the subdivision by orthocentre is limited to triangular cells
		}

	}

	private void generateSmoothingDomains() {

		switch (this.numberOfCells) {
		case 1:
			for (Face face : this.getDomainDataStructure().getFacesList()) {
				CellBasedSmoothingDomain smoothingDomain = new CellBasedSmoothingDomain("SD-" + face.getId());
				smoothingDomain.setFace(face);

				/*
				 * Setting the degeneration, analysis model, and constitutive model. These 
				 * informations are taken from the current face.
				 */
				smoothingDomain.setDg((Degeneration) face.getValue(DataModel.DEGENERATION));
				smoothingDomain.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
				smoothingDomain.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));

				/*
				 * Getting the vertices to build the integration cells. The corresponding vertices 
				 * are also used to build a polygon, that is used to compute the centroid of 
				 * the face. The centroid is needed as a control point for the computation 
				 * of the normal vectors to the integration cells.
				 */
				ArrayList<IntegrationCellVertex> vertices = new ArrayList<IntegrationCellVertex>();
				ArrayList<IPoint3d> facePoints = new ArrayList<IPoint3d>();
				for (Vertex faceVertex : face.getVertices()) {
					vertices.add((IntegrationCellVertex) faceVertex.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
					facePoints.add(faceVertex.getCoords());
				}
				IPolygon polygon = new IPolygon(facePoints);
				IPoint3d faceCentroid = polygon.getCentroid();

				//Evaluating the area of the smoothing domain
				double area = 0.5 * Math.abs(vertices.get(0).getPoint().getX() 
						* (vertices.get(1).getPoint().getY() - vertices.get(2).getPoint().getY()) 
						+ vertices.get(1).getPoint().getX() 
						* (vertices.get(2).getPoint().getY() - vertices.get(0).getPoint().getY())
						+ vertices.get(2).getPoint().getX() 
						* (vertices.get(0).getPoint().getY() - vertices.get(1).getPoint().getY()));

				//Sorting the vertices in a counterclockwise manner
				ArrayList<IntegrationCellVertex> sortedVertices = IntegrationCellVertex.sortVertices(vertices);

				/*
				 * Creating the integration cells on the boundary of the triangular 
				 * background cell.
				 */
				int integrationCellCounter = 0;
				for (int i = 0; i < sortedVertices.size(); i++) {
					integrationCellCounter++;
					int j = i + 1;
					if (i == sortedVertices.size() - 1) {
						j = 0;
					}
					IntegrationCellVertex firstVertex = sortedVertices.get(i);
					IntegrationCellVertex secondVertex = sortedVertices.get(j);
					
					/**
					 * Getting the edge where this integration cell 
					 * is lying on.
					 */
					Edge edges1[] = face.getEdges(firstVertex.getContainingVertex());
					Edge edges2[] = face.getEdges(secondVertex.getContainingVertex());
					Edge edge = null;
					for (Edge edge1 : edges1) {
						for (Edge edge2 : edges2) {
							if (edge1.getId().equals(edge2.getId())) {
								edge = edge1;
							}
						}
					}
					
					this.addIntegrationCell(String.valueOf(integrationCellCounter), firstVertex, secondVertex, 
							face, smoothingDomain, faceCentroid, edge);
				}

				//Setting the area into the integration domain values
				smoothingDomain.setValue(SmoothingDomain.SMOOTHING_AREA, area);

				//Setting the integration order
				smoothingDomain.setIntegrationOrder(this.getIntegrationOrder());

				//Adding the domain to the list in the model
				this.getModel().addIntegrationDomain(smoothingDomain);

			}//End loop over the faces
			break;

		default:
			break;
		}
	}

	/**
	 * 
	 * @param index
	 * @param vertex1
	 * @param vertex2
	 * @param face
	 * @param smoothingDomain
	 * @param normalVectorControlPoint
	 * @param edge
	 */
	protected void addIntegrationCell(String index, IntegrationCellVertex vertex1, IntegrationCellVertex vertex2, 
			Face face, SmoothingDomain smoothingDomain, IPoint3d normalVectorControlPoint, Edge edge) {
		UnidimensionalIntCell cell = new UnidimensionalIntCell();
		cell.setLabel("IC-" + index);
		cell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
		cell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
		cell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
		cell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE, face);
		cell.getDegenerations().get(0).addMeshFreeValue(Degeneration.EDGE, edge);
		cell.addVertex(vertex1);
		cell.addVertex(vertex2);
		cell.setShape(new L2());
		cell.setIntegrationDomain(smoothingDomain);
		//Setting the outward normal of the cells
		cell.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertex1.getPoint(), 
				vertex2.getPoint(), normalVectorControlPoint));

		//Adding the cells to the domain
		smoothingDomain.addIntegrationCell(cell);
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
