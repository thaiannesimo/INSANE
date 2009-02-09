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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This is the CrossSection geometric model. It's composed by a degeneration(only used as a Prescribed Degeneration) and a points list.
 * @author deboracordeiro
 * @since 2008
 */
public abstract class CrossSectionGeometricModel {

	private Degeneration degeneration;
	private HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
		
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
	
	
	
	public ArrayList<IPoint3d> getPointsList(){
		
		ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
		
		for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
			Edge edge = dataStructure.getEdgesList().get(i);
			
			IPoint3d p = edge.getVEnd().getCoords();
			pointsList.add(p);
			
			IPoint3d[] auxPoints;
			
			if (edge.getShapeCurve() != null) {
				if (edge.getShapeCurve() instanceof Circle) {
					auxPoints = ((Circle) edge.getShapeCurve()).getAuxiliarPoints();
				} else {
					auxPoints = edge.getShapeCurve().getDiscrete();
				}
								
				for (int j = 0; j < auxPoints.length; j++) {
					pointsList.add(auxPoints[j]);
				}
				
			}
		}		
		
		return pointsList;
	}
	
	public HashMap<Integer, ArrayList<IPoint3d>> getPointsFromLoop(Face f) {
		
		HashMap<Integer, ArrayList<IPoint3d>> map = new HashMap<Integer, ArrayList<IPoint3d>>();
						
				for (int i = 0; i < f.getLoopList().size(); i++) {
					ArrayList<IPoint3d> pList = new ArrayList<IPoint3d>();
					
					for (int k = 0; k < f.getLoopList().get(i).getHalfEdgeList().size(); k++) {
						Edge edge = f.getLoopList().get(i).getHalfEdgeList().get(k).getEdge();
						
						pList.add(edge.getVEnd().getCoords());	
						
						IPoint3d[] auxPoints;
						
						if (edge.getShapeCurve() != null) {
							if (edge.getShapeCurve() instanceof Circle) {
								auxPoints = ((Circle) edge.getShapeCurve()).getAuxiliarPoints();
							} else {
								auxPoints = edge.getShapeCurve().getDiscrete();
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
//	for (int i = 0; i < dataStructure.getFacesList().size() ; i++) {
//		Face f = 
//		
//	}	
//ArrayList<E> auxList = crossSection.getDataStructure().getFacesList().get(g).getLoopList().get(0).getHalfEdgeList().get(index)
	
//	public ArrayList<IPoint3d> getPointsList(){
//		
//		ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
//		
//		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
//			IPoint3d p = dataStructure.getVerticesList().get(i).getCoords();
//			pointsList.add(p);
//		}
//		
//		return pointsList;
//	}
	
	
		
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

}
