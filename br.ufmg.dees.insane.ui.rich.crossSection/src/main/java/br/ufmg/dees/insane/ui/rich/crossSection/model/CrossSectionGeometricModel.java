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
package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This is the CrossSection geometric model. It's composed by a degeneration(only used as a Prescribed Degeneration) and a half edge data structure.
 * @author deboracordeiro
 * @since 2008
 */
public abstract class CrossSectionGeometricModel {

	private Degeneration degeneration;
	private HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
	private IPoint3d centroid;
	private HashMap<String, Object> map = new HashMap<String, Object>();
	private ArrayList<Material> materialsList = new ArrayList<Material>();	

	/**
	 * The Constructor method for this class.
	 */
	public CrossSectionGeometricModel() {

	}

	/**
	 * The Constructor method for this class.
	 * @param dataStructure the Half Edge Data Structure
	 */
	public CrossSectionGeometricModel(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}
	
	/**
	 * This method creates edges connecting all vertices.
	 */
	public void createEdges() {
	//Creates the edges.
		EulerOperatorME me = new EulerOperatorME(dataStructure);
		for (int i = 0; i < (dataStructure.getPlanarSubdivision().getVertexList().size() - 1); i++) {
			me.addEdge(dataStructure.getPlanarSubdivision().getVertexList().get(i), dataStructure.getPlanarSubdivision().getVertexList().get(i + 1));
		}
		me.addEdge(dataStructure.getPlanarSubdivision().getVertexList().getLast(), dataStructure.getPlanarSubdivision().getVertexList().getFirst());	
	}  
	
	/**
	 * This method creates a face with all edges of the list.
	 */
	public void createsFace() {
	
	//Creates an ArrayList from the linkedList;
		ArrayList<Edge> edgesList = new ArrayList<Edge>();
		
		for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
			Edge edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
			if (edge.getId() != null) {
				edgesList.add(edge);
			}			
		}	
	//Creates the face.
		EulerOperatorMF mf = new EulerOperatorMF(this.getDataStructure());
		mf.addFace(dataStructure.getHalfEdgesToFace(edgesList));	
	}
	
	
	/**
	 * This method gets the cross section points of the first loop of each face.
	 * @return pointsList the list
	 */
	public ArrayList<IPoint3d> getPointsList() {
		
		ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
		
		for (int i = 0; i < this.getDataStructure().getFacesList().size(); i++) {
			//gets the first loop's points and adds them to the points list;
			ArrayList<IPoint3d> auxPoints = this.getPointsFromLoop(this.getDataStructure().getFacesList().get(i)).get(0);
			pointsList.addAll(auxPoints);
			
		}
		
		return pointsList;
	}
	
	
	/**
	 * This method gets all the cross section's points.
	 * @return pointsList the list
	 */
	public ArrayList<IPoint3d> getAllPointsList() {
		ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
		
		for (int i = 0; i < this.getDataStructure().getVerticesList().size(); i++) {
			pointsList.add(this.getDataStructure().getVerticesList().get(i).getCoords());
		}
			
		for (int i = 0; i < this.getDataStructure().getEdgesList().size(); i++) {
			Edge edge = this.getDataStructure().getEdgesList().get(i);
			IPoint3d[] auxPoints;
			
			if (edge.getShapeCurve() != null) {
				if (edge.getShapeCurve() instanceof Circle) {
					auxPoints = ((Circle) edge.getShapeCurve()).getAuxiliarPoints();
				} else {
					
					if (edge.getShapeCurve() instanceof Arc) {
						auxPoints = ((Arc) edge.getShapeCurve()).getAuxiliarPoints();
					} else {
						auxPoints = edge.getShapeCurve().getDiscrete();
					}
					
				}
								
				for (int j = 0; j < auxPoints.length; j++) {
					if (!pointsList.contains(auxPoints[j])) {
						pointsList.add(auxPoints[j]);

					}
				}
				
			}
		}
					
		return pointsList;
	}
	
	/**
	 * This method gets the vertices of each loop of a particular face.
	 * @param f the face
	 * @return map the HashMap
	 */
	public HashMap<Integer, ArrayList<IPoint3d>> getPointsFromLoop(Face f) {
		
		HashMap<Integer, ArrayList<IPoint3d>> map = new HashMap<Integer, ArrayList<IPoint3d>>();
						
				for (int i = 0; i < f.getLoopList().size(); i++) {
					ArrayList<IPoint3d> pList = new ArrayList<IPoint3d>();
					
					for (int k = 0; k < f.getLoopList().get(i).getHalfEdgeList().size(); k++) {
						Edge edge = f.getLoopList().get(i).getHalfEdgeList().get(k).getEdge();
						Vertex v = f.getLoopList().get(i).getHalfEdgeList().get(k).getVertex();
						pList.add(v.getCoords());
												
						IPoint3d[] auxPoints;
						
						if (edge.getShapeCurve() != null) {
							if (edge.getShapeCurve() instanceof Circle) {
								auxPoints = ((Circle) edge.getShapeCurve()).getAuxiliarPoints();
							} else {
								
								if (edge.getShapeCurve() instanceof Arc) {
									auxPoints = ((Arc) edge.getShapeCurve()).getAuxiliarPoints();
								} else {
									auxPoints = edge.getShapeCurve().getDiscrete();
								}
								
							}
											
							for (int j = 0; j < auxPoints.length; j++) {
								pList.add(auxPoints[j]);
							}
							
						}
					}
					
					map.put(i, pList);	
				}				
			
		
		return map;
	}

		
	/**
	 * The abstract method that calculates the cross section properties. 
	 * Each geometric model has it's own way of calculating it. 
	 * @return (PrescribedDegeneration) this.getDegeneration()
	 */
	public abstract PrescribedDegeneration calculateProperties();

	/**
	 * @return the degeneration
	 */
	public Degeneration getDegeneration() {
		return degeneration;
	}

	/**
	 * @param degeneration the degeneration to set
	 */
	public void setDegeneration(Degeneration degeneration) {
		this.degeneration = degeneration;
	}
	
	/**
	 * @return the dataStructure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure the dataStructure to set
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/**
	 * @return the centroid
	 */
	public IPoint3d getCentroid() {
		return centroid;
	}

	/**
	 * @param centroid the centroid to set
	 */
	public void setCentroid(IPoint3d centroid) {
		this.centroid = centroid;
	}
	
	/**
	 * @return the map
	 */
	public HashMap<String, Object> getMap() {
		return map;
	}

	/**
	 * @param map the map to set
	 */
	public void setMap(HashMap<String, Object> map) {
		this.map = map;
	}
	
	/**
	 * @return the materialsList
	 */
	public ArrayList<Material> getMaterialsList() {
		return materialsList;
	}

	/**
	 * @param materialsList the materialsList to set
	 */
	public void setMaterialsList(ArrayList<Material> materialsList) {
		this.materialsList = materialsList;
	}
	

}
