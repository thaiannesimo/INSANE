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
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * The class {@link EsPimTriangular2dStrategy} represents a strategy for the 
 * generation of two-dimensional smoothing domains of the edge-based 
 * smoothed point interpolation method (ES-PIM/ES/RPIM), using background 
 * triangular cells. 
 * 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class EsPimTriangular2dStrategy extends Smoothed2dStrategy {

	public EsPimTriangular2dStrategy() {
	}

	@Override
	public void generateIntegrationDomains() {

		this.generateVertices();

		//Generation of the smoothing domains
		this.generateSmoothingDomains();

	}

	/**
	 * It generates the vertices of the smoothing domains of the edge-based 
	 * smoothed point interpolation method (ES-PIM). Part of the vertices are the 
	 * centroids of the background cells; the other correspond to the nodes of the
	 * discrete model.
	 */
	private void generateVertices() {
		/*
		 * Generation of the vertices associated to the nodes 
		 * of the discrete mode.
		 */
		for (Node node : this.getModel().getNodesList()) {
			IntegrationCellVertex vertex = new IntegrationCellVertex();
			vertex.setPoint(node.getPoint());
			vertex.setLabel(node.getLabel());
			vertex.setNodeVertex(((MeshfreeNode) node).getVertex().getId());
			this.getModel().addIntegrationCellsVertex(vertex);
		}

		/*
		 * Generation of the vertices associated to the controids of the 
		 * triangular faces.
		 */

		for (Face face : this.getDomainDataStructure().getFacesList()) {
			ArrayList<Vertex> vertices = face.getVertices();
			double x = (vertices.get(0).getCoords().getX() + vertices.get(1).getCoords().getX() 
					+ vertices.get(2).getCoords().getX()) / 3.0;
			double y = (vertices.get(0).getCoords().getY() + vertices.get(1).getCoords().getY() 
					+ vertices.get(2).getCoords().getY()) / 3.0;
			IPoint3d centroid = new IPoint3d(x, y);
			IntegrationCellVertex vertex = new IntegrationCellVertex();
			vertex.setPoint(centroid);
			/*
			 * These vertices are numbered progressively, starting from the 
			 * last number of the vertices associated to the nodes.
			 */
			String label = "" + (this.getModel().getIntegrationCellsVertices().size() + 1);
			vertex.setLabel(label);
			vertex.setFace(face.getId());
			face.setValue("CENTROID", vertex);
			this.getModel().addIntegrationCellsVertex(vertex);
		}
	}

	/**
	 * Generates the smoothing domains of the edge-based point interpolation method 
	 * (ES-PIM). The domains are generated using the background triangulation of 
	 * the model domain. A smoothing domains is created for each edge of the 
	 * triangulation, connecting the vertices at the ends of the edge to the 
	 * centroids of the two adjacent triangular faces. 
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
			smoothingDomain.setDg((Degeneration) aux.getValue(DataModel.DEGENERATION));
			smoothingDomain.setAnalysisModel((AnalysisModel) aux.getValue(DataModel.ANALYSIS_MODEL));
			smoothingDomain.setConstitutiveModel((ConstitutiveModel) aux.getValue(DataModel.CONSTITUTIVE_MODEL));

			//Checking if the smoothing domain is a boundary smoothing domain
			boolean isOuter = edge.isOuter();

			//Getting the edge midpoint 
			IPoint3d edgeMidpoint = edge.getMidPoint().getCoords();

			//Initialization of the area of the smoothing domain
			double area = 0.0;

			if (isOuter) {
				//Getting the vertices to build the integration cells
				ArrayList<IntegrationCellVertex> vertices = new ArrayList<IntegrationCellVertex>();
				vertices.add(this.getModel().getIntegrationCellsVertexByNodeVertex(edge.getVStart().getId()));
				vertices.add(this.getModel().getIntegrationCellsVertexByNodeVertex(edge.getVEnd().getId()));
				vertices.add((IntegrationCellVertex) faces.get(0).getValue("CENTROID"));

				//Creating the integration cells
				//1 - Boundary cell
				this.addIntegrationCell("1", vertices.get(0), vertices.get(1), faces.get(0), 
						smoothingDomain, ((IntegrationCellVertex) faces.get(0).getValue("CENTROID")).getPoint());
				//2 - Internal cell
				this.addIntegrationCell("2", vertices.get(1), vertices.get(2), faces.get(0), 
						smoothingDomain, edgeMidpoint);
				//3 - Internal cell
				this.addIntegrationCell("3", vertices.get(2), vertices.get(0), faces.get(0), 
						smoothingDomain, edgeMidpoint);

				area = 0.5 * Math.abs(vertices.get(0).getPoint().getX() * (vertices.get(1).getPoint().getY() - vertices.get(2).getPoint().getY()) 
						+ vertices.get(1).getPoint().getX() * (vertices.get(2).getPoint().getY() - vertices.get(0).getPoint().getY())
						+ vertices.get(2).getPoint().getX() * (vertices.get(0).getPoint().getY() - vertices.get(1).getPoint().getY()));

			} else {
				//Getting the vertices to build the integration cells
				ArrayList<IntegrationCellVertex> vertices = new ArrayList<IntegrationCellVertex>();
				vertices.add(this.getModel().getIntegrationCellsVertexByNodeVertex(edge.getVStart().getId()));
				vertices.add((IntegrationCellVertex) faces.get(0).getValue("CENTROID"));
				vertices.add(this.getModel().getIntegrationCellsVertexByNodeVertex(edge.getVEnd().getId()));
				vertices.add((IntegrationCellVertex) faces.get(1).getValue("CENTROID"));

				//Creating the integration cells
				this.addIntegrationCell("1", vertices.get(0), vertices.get(1), faces.get(0), 
						smoothingDomain, edgeMidpoint);
				this.addIntegrationCell("2", vertices.get(1), vertices.get(2), faces.get(0), 
						smoothingDomain, edgeMidpoint);
				this.addIntegrationCell("3", vertices.get(2), vertices.get(3), faces.get(1), 
						smoothingDomain, edgeMidpoint);
				this.addIntegrationCell("4", vertices.get(3), vertices.get(0), faces.get(1), 
						smoothingDomain, edgeMidpoint);

				area = 0.5 * Math.abs(vertices.get(0).getPoint().getX() * (vertices.get(1).getPoint().getY() - vertices.get(2).getPoint().getY()) 
						+ vertices.get(1).getPoint().getX() * (vertices.get(2).getPoint().getY() - vertices.get(0).getPoint().getY())
						+ vertices.get(2).getPoint().getX() * (vertices.get(0).getPoint().getY() - vertices.get(1).getPoint().getY()));
				area += 0.5 * Math.abs(vertices.get(2).getPoint().getX() * (vertices.get(3).getPoint().getY() - vertices.get(0).getPoint().getY()) 
						+ vertices.get(3).getPoint().getX() * (vertices.get(0).getPoint().getY() - vertices.get(2).getPoint().getY())
						+ vertices.get(0).getPoint().getX() * (vertices.get(2).getPoint().getY() - vertices.get(3).getPoint().getY()));
			}

			//Setting the area into the integration domain values
			smoothingDomain.setValue(SmoothingDomain.SMOOTHING_AREA, area);

			//Setting the integration order
			smoothingDomain.setIntegrationOrder(this.getIntegrationOrder());

			//Adding the domain to the list in the model
			this.getModel().addIntegrationDomain(smoothingDomain);

		}//End loop over the edges

	}

	private void addIntegrationCell(String index, IntegrationCellVertex vertex1, IntegrationCellVertex vertex2, 
			Face face, SmoothingDomain smoothingDomain, IPoint3d normalVectorControlPoint) {
		UnidimensionalIntCell cell = new UnidimensionalIntCell();
		cell.setLabel("IC-" + index);
		cell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
		cell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
		cell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
		cell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE_ID, face.getId());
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

}
