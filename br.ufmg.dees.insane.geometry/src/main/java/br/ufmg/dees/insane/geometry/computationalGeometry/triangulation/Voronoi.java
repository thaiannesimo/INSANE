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
import java.util.LinkedList;
import java.util.List;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertice;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * 
 * @author Breno Faria & Pitangueira, Roque
 * @since 27/08/2013        
 */
public class Voronoi extends Delaunay {
	
	private LinkedList<Vertice> vertices = new LinkedList<Vertice>();

	/**
	 * The constructor of this class.
	 * @param vertices The vertices to triangulate
	 */
	public Voronoi(LinkedList<Vertice> vertices) {
		super(vertices);
		for (int i = 0; i < vertices.size(); ++i) {
			this.vertices.add(vertices.get(i));
		}
	}

	/**
	 * The method compute the Voronoi diagram for this Vertex array and 
	 * domain edges. 
	 */
	public void compute() {
		Vertice vertex;
		LinkedList<Edge> edges = new LinkedList<Edge>();
		List<Edge> ordenatedEdges = new ArrayList<Edge>();
		List<Double> ordenatedAngles = new ArrayList<Double>();
		
		super.compute();
		
		//Identificando os vértices do diagrama de Voronoi

				for (int i = 0; i < vertices.size(); i++) {
					vertex = vertices.get(i);
					HalfEdgeDataStructure he = fillHalfEdge();
					edges = he.getEdges(vertex);
					List<Double> angles = new ArrayList<Double>();

					for (int j = 0; j < edges.size(); j++) {
						Edge edge = edges.get(j);
						Vertice vStart = edge.getVStart();
						Vertice vEnd = edge.getVEnd();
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

					for (int j = 0; j < edges.size(); j++) {
						edge = edges.get(j);
						angle = angles.get(j);
						for (int k = j + 1; k < edges.size(); k++) {
							if (angle > angles.get(k)) {
								edge2 = edge;
								edge = edges.get(k);
								edges.set(k, edge2);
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

					// Imprimindo resultados

					System.out.println("Vertice " + vertices.get(i).getId());
					for (int j = 0; j < ordenatedEdges.size(); ++j) {
						System.out.println("Edge " + j + ": " + ordenatedEdges.get(j).getId());
						System.out.println("Angle " + j + ": " + ordenatedAngles.get(j));
					}

					//Levantando lista de baricentros
					Edge edgeI = new Edge();
					Edge edgeF = new Edge();
					List<IPoint3d> centroids = new ArrayList<IPoint3d>();
					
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

						List<Vertice> centers = new ArrayList<Vertice>();
						IPoint3d center;
						if (angle < Math.PI) {
							// Lendo o baricentro
							centers.add(edgeI.getVEnd());
							centers.add(edgeI.getVStart());
							if (edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVEnd().getId()) || edgeF.getVEnd().getId().equalsIgnoreCase(edgeI.getVStart().getId())) {
								centers.add(edgeF.getVStart());
							} else {
								centers.add(edgeF.getVEnd());
							}
							double x = (centers.get(0).getCoords().getX() + centers.get(1).getCoords().getX() + centers.get(2).getCoords().getX()) / 3;
							double y = (centers.get(0).getCoords().getY() + centers.get(1).getCoords().getY() + centers.get(2).getCoords().getY()) / 3;
							center = new IPoint3d(x, y, 0.0);
							centroids.add(center);
						}

					}
					
					System.out.println("Centroids: ");
					for (int j = 0; j < centroids.size(); ++j) {
						System.out.println("C " + j + ": " + centroids.get(j).getX() + ", " + centroids.get(j).getY());
					}
					
					System.out.println("End");
					
					//Levantando lista de pontos de bordas externas


					ordenatedEdges.clear();
					ordenatedAngles.clear();
					centroids.clear();
					
				}
	}
	
	
}
