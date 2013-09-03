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

package br.ufmg.dees.insane.geometry.computationalGeometry.triangulation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * 
 * @author Breno Faria & Pitangueira, Roque
 * @since 27/08/2013        
 */
public class Voronoi extends Delaunay {

	private LinkedList<Vertex> vertices = new LinkedList<Vertex>();
	private LinkedList<Edge> edges = new LinkedList<Edge>();
	private List<Vertex> outerVertices = new ArrayList<Vertex>();

	/**
	 * The constructor of this class.
	 * @param vertices The vertices to Delaunay Triangulation. The vertices should have the same ID than 
	 * the nodes.
	 * @param outerVertices The vertices which define the external limits of the domain.  
	 * Must be in anti counter clock way.  The last and first item must not be the same.  
	 * The outerVertices must be inside vertices.  
	 */
	public Voronoi(LinkedList<Vertex> vertices, List<Vertex> outerVertices) {
		super(vertices);
		for (int i = 0; i < vertices.size(); ++i) {
			this.vertices.add(vertices.get(i));
		}
		for (int i = 0; i < outerVertices.size(); ++i) {
			this.outerVertices.add(outerVertices.get(i));
		}
	}

	/**
	 * The method compute the Voronoi diagram for this Vertex array and 
	 * domain outer edges. 
	 */
	@SuppressWarnings("unchecked")
	public void compute() {
		Vertex vertex;
		LinkedList<Edge> vertexEdges = new LinkedList<Edge>();

		super.compute();
		HalfEdgeDataStructure he = fillHalfEdge();
		this.edges = he.getEdgesList();
		fillOuterEdges();

		//Identificando os vértices do diagrama de Voronoi

		for (int i = 0; i < vertices.size(); i++) {
			List<Edge> ordenatedEdges = new ArrayList<Edge>();
			List<Double> ordenatedAngles = new ArrayList<Double>();
			vertex = vertices.get(i);
			vertexEdges = he.getEdges(vertex);
			List<Double> angles = new ArrayList<Double>();

			for (int j = 0; j < vertexEdges.size(); j++) {
				Edge edge = vertexEdges.get(j);
				Vertex vStart = edge.getVStart();
				Vertex vEnd = edge.getVEnd();
				//Todas bordas começando no nó atual
				if (vEnd.getId().trim().equals(vertex.getId().trim())) {
					vStart = edge.getVEnd();
					vEnd = edge.getVStart();
				}
				//Lendo as componentes da borda atual:
				double dx = (vEnd.getCoords().getX() - vStart.getCoords().getX());
				double dy = (vEnd.getCoords().getY() - vStart.getCoords().getY());
				//Lendo os ângulos da borda atual em relação à horizontal no sentido anti-horário:
				double teta = Math.acos(dx / Math.sqrt(dx * dx + dy * dy));
				if (dy < 0) {
					teta = 2 * Math.PI - teta;
				}
				angles.add(teta);
			}

			//Ordenando as bordas pelo ângulo com a horizontal no sentido anti-horário
			Edge edge = new Edge();
			Edge edge2 = new Edge();
			double angle, angle2;
			boolean repeted = false;

			for (int j = 0; j < vertexEdges.size(); j++) {
				edge = vertexEdges.get(j);
				angle = angles.get(j);
				for (int k = j + 1; k < vertexEdges.size(); k++) {
					if (angle > angles.get(k)) {
						edge2 = edge;
						edge = vertexEdges.get(k);
						vertexEdges.set(k, edge2);
						angle2 = angle;
						angle = angles.get(k);
						angles.set(k, angle2);
					} else if (angle == angles.get(k)) {
						repeted = true;
						break;
					}
				}
				if (!repeted) {
					ordenatedEdges.add(edge);
					ordenatedAngles.add(angle);
				} else {
					repeted = false;
				}
			}

			//System.out.println("Vertice " + vertices.get(i).getId());
			//for (int j = 0; j < ordenatedEdges.size(); ++j) {
			//System.out.println("Edge " + j + ": " + ordenatedEdges.get(j).getId());
			//System.out.println("Angle " + j + ": " + ordenatedAngles.get(j));
			//System.out.println();
			//}

			Edge edgeI = new Edge();
			Edge edgeF = new Edge();
			List<IPoint3d> voronoiVertices = new ArrayList<IPoint3d>();

			for (int j = 0; j < ordenatedEdges.size(); ++j) {
				if (j + 1 < ordenatedEdges.size()) {
					edgeI = ordenatedEdges.get(j);
					edgeF = ordenatedEdges.get(j + 1);
					angle = ordenatedAngles.get(j + 1) - ordenatedAngles.get(j);
				} else {
					edgeI = ordenatedEdges.get(j);
					edgeF = ordenatedEdges.get(0);
					angle = 2 * Math.PI + ordenatedAngles.get(0) - ordenatedAngles.get(j);
				}

				// Preenchendo o array que guarda os pontos que comporão a célula de Voronoi.

				List<Vertex> points = new ArrayList<Vertex>();
				if (angle < Math.PI && (!edgeI.isPartOfNonConvex() || !edgeF.isPartOfNonConvex() || !vertex.isNonConvexVertex())) {
					points.add(edgeI.getVEnd());
					points.add(edgeI.getVStart());
					if (edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVEnd().getId()) || edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVStart().getId())) {
						points.add(edgeF.getVStart());
					} else {
						points.add(edgeF.getVEnd());
					}

					double x, y, x1, x2, x3, y1, y2, y3;

					if (edgeI.isOuterEdge()) {

						x = vertex.getCoords().getX();
						y = vertex.getCoords().getY();
						voronoiVertices.add(new IPoint3d(x, y, 0.0));

						x = (edgeI.getVStart().getCoords().getX() + edgeI.getVEnd().getCoords().getX()) / 2;
						y = (edgeI.getVStart().getCoords().getY() + edgeI.getVEnd().getCoords().getY()) / 2;
						voronoiVertices.add(new IPoint3d(x, y, 0.0));
					}

					x1 = points.get(0).getCoords().getX();
					x2 = points.get(1).getCoords().getX();
					x3 = points.get(2).getCoords().getX();
					y1 = points.get(0).getCoords().getY();
					y2 = points.get(1).getCoords().getY();
					y3 = points.get(2).getCoords().getY();

					y = ((x2 - x1) * y3 * y3 + (x1 - x3) * y2 * y2 + (x3 - x2) * y1 * y1 + (x2 - x1) * x3 * x3 + (x1 * x1 - x2 * x2) * x3 + x1 * x2 * x2 - x1 * x1 * x2) / ((2 * x2 - 2 * x1) * y3 + (2 * x1 - 2 * x3) * y2 + (2 * x3 - 2 * x2) * y1);
					x = -((y2 - y1) * y3 * y3 + (-y2 * y2 + y1 * y1 - x2 * x2 + x1 * x1) * y3 + y1 * y2 * y2 + (-y1 * y1 + x3 * x3 - x1 * x1) * y2 + (x2 * x2 - x3 * x3) * y1) / ((2 * x2 - 2 * x1) * y3 + (2 * x1 - 2 * x3) * y2 + (2 * x3 - 2 * x2) * y1);

					IPoint3d p1 = voronoiVertices.get(voronoiVertices.size() - 1);
					IPoint3d p2 = new IPoint3d(x, y, 0.0);

					if (!(p1.getX() == p2.getX() && p1.getY() == p2.getY())) {
						voronoiVertices.add(p2);
					}

					if (edgeF.isOuterEdge()) {
						x = (edgeF.getVStart().getCoords().getX() + edgeF.getVEnd().getCoords().getX()) / 2;
						y = (edgeF.getVStart().getCoords().getY() + edgeF.getVEnd().getCoords().getY()) / 2;
						p1 = voronoiVertices.get(voronoiVertices.size() - 1);
						p2 = new IPoint3d(x, y, 0.0);
						if (!(p1.getX() == p2.getX() && p1.getY() == p2.getY())) {
							voronoiVertices.add(p2);
						}
					}

					vertex.setValue("VoronoiPoints", voronoiVertices);

				}
			}
		}



		for (int i = 0; i < vertices.size(); i++) {
			vertex = vertices.get(i);
			List<IPoint3d> v = new ArrayList<IPoint3d>();
			v = (List<IPoint3d>) vertex.getValue("VoronoiPoints");

			System.out.println("VORONOI POINTS, VERTICE " + vertex.getId() + ":");
			for (int j = 0; j < v.size(); ++j) {
				System.out.println("P " + j + ": " + v.get(j).getX() + ", " + v.get(j).getY());
			}

			System.out.println("End");
			System.out.println();
		}
	}

	/**
	 * This method identify and puts a mark on the outer edges, non-convex edges pairs
	 * and non-convex vertex.
	 */
	private void fillOuterEdges() {

		//Marcando os pares de bordas que são côncavos.
		IPoint3d pB = new IPoint3d();
		IPoint3d pA = new IPoint3d();
		IPoint3d pC = new IPoint3d();

		double dxBA, dxBC, dyBA, dyBC, tetaBA, tetaBC, teta;
		String pAId, pBId, pCId;

		for (int i = 0; i < outerVertices.size(); ++i) {
			if (i + 2 < outerVertices.size()) {
				pB = outerVertices.get(i + 1).getCoords();
				pA = outerVertices.get(i).getCoords();
				pC = outerVertices.get(i + 2).getCoords();
				pBId = outerVertices.get(i + 1).getId();
				pAId = outerVertices.get(i).getId();
				pCId = outerVertices.get(i + 2).getId();
			} else if (i + 2 == outerVertices.size()) {
				pB = outerVertices.get(i + 1).getCoords();
				pA = outerVertices.get(i).getCoords();
				pC = outerVertices.get(0).getCoords();
				pBId = outerVertices.get(i + 1).getId();
				pAId = outerVertices.get(i).getId();
				pCId = outerVertices.get(0).getId();	
			} else {
				pB = outerVertices.get(0).getCoords();
				pA = outerVertices.get(i).getCoords();
				pC = outerVertices.get(1).getCoords();
				pBId = outerVertices.get(0).getId();
				pAId = outerVertices.get(i).getId();
				pCId = outerVertices.get(1).getId();	
			}

			dxBA = pA.getX() - pB.getX();
			dyBA = pA.getY() - pB.getY();
			dxBC = pC.getX() - pB.getX();
			dyBC = pC.getY() - pB.getY();

			tetaBA = Math.acos(dxBA / Math.sqrt(dxBA * dxBA + dyBA * dyBA));
			tetaBC = Math.acos(dxBC / Math.sqrt(dxBC * dxBC + dyBC * dyBC));

			if (dyBA < 0) {
				tetaBA = 2 * Math.PI - tetaBA;
			}
			if (dyBC < 0) {
				tetaBC = 2 * Math.PI - tetaBC;
			}

			teta = tetaBA - tetaBC;

			if (teta < 0) {
				for (int j = 0; j < edges.size(); ++j) {
					String vStart = edges.get(j).getVStart().getId();
					String vEnd = edges.get(j).getVEnd().getId();
					if ((pAId.equals(vStart) && pBId.equals(vEnd)) || (pBId.equals(vStart) && pAId.equals(vEnd))) {
						edges.get(j).setPartOfNonConvex(true);
					} else if ((pCId.equals(vStart) && pBId.equals(vEnd)) || (pBId.equals(vStart) && pCId.equals(vEnd))) {
						edges.get(j).setPartOfNonConvex(true);
					}
				}
				for (int j = 0; j < vertices.size(); ++j) {
					if (vertices.get(j).getId().equals(pBId)) {
						vertices.get(j).setNonConvexVertex(true);
					}
				}
			}
		}


		// Marcando as bordas que são externas.
		for (int j = 0; j < outerVertices.size(); ++j) {
			String p1, p2;
			if (j + 1 < outerVertices.size()) {
				p1 = outerVertices.get(j).getId();
				p2 = outerVertices.get(j + 1).getId();
			} else {
				p1 = outerVertices.get(j).getId();
				p2 = outerVertices.get(0).getId();
			}

			for (int k = 0; k < edges.size(); ++k) {
				String vStart = edges.get(k).getVStart().getId();
				String vEnd = edges.get(k).getVEnd().getId();
				if ((p1.equals(vStart) && p2.equals(vEnd)) || (p2.equals(vStart) && p1.equals(vEnd))) {
					edges.get(k).setOuterEdge(true);
				}
			}
		}
	}

	/**
	 * Returns the Voronoi Points of the specified vertex.  
	 * @param id The vertex name
	 * @return the Voronoi Points for the specified vertex
	 */
	@SuppressWarnings("unchecked")
	public List<IPoint3d> getVoronoiVertices(String id) {
		Vertex vertex;
		List<IPoint3d> v = new ArrayList<IPoint3d>();

		for (int i = 0; i < vertices.size(); i++) {
			vertex = vertices.get(i);
			if (vertex.getId().equals(id)) {
				v = (List<IPoint3d>) vertex.getValue("VoronoiPoints");	
			}
		}
		return v;
	}

	/**
	 * Returns the Voronoi Points of all the vertexes.  
	 * @return the Voronoi Points of all the vertexes
	 */
	@SuppressWarnings("unchecked")
	public HashMap<String, List<IPoint3d>> getVoronoiVertices() {
		String id;
		List<IPoint3d> v = new ArrayList<IPoint3d>();
		HashMap<String, List<IPoint3d>> voronoiVertices = new HashMap<String, List<IPoint3d>>();
		
		for (int i = 0; i < vertices.size(); i++) {
			id = vertices.get(i).getId();
			v = (List<IPoint3d>) vertices.get(i).getValue("VoronoiPoints");	
			voronoiVertices.put(id, v);
		}
		return voronoiVertices;
	}
}
