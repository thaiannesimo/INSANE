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

import java.awt.geom.Area;
import java.awt.geom.GeneralPath;
import java.io.Serializable;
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
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This is the CrossSection geometric model. It's composed by a
 * degeneration(only used as a Prescribed Degeneration) and a half edge data
 * structure.
 * @author deboracordeiro
 * @since 2008
 */
public abstract class CrossSectionGeometricModel implements Serializable {

	private static final long serialVersionUID = 1L;
	private String label;
	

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
		// Creates the edges.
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

		// Creates an ArrayList from the linkedList;
		ArrayList<Edge> edgesList = new ArrayList<Edge>();

		for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
			Edge edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
			if (edge.getId() != null) {
				edgesList.add(edge);
			}
		}
		// Creates the face.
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
			// gets the first loop's points and adds them to the points list;
			ArrayList<IPoint3d> auxPoints = this.getPointsFromLoop(this.getDataStructure().getFacesList().get(i)).get(0);
			pointsList.addAll(auxPoints);

		}

		return pointsList;
	}

	/**
	 * This method gets the cross section's points that are necessary to compute
	 * the barycenter.
	 * @return pointsList the list
	 */
	public ArrayList<IPoint3d> getAllPointsList() {
		ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();

		for (int i = 0; i < this.getDataStructure().getEdgesList().size(); i++) {
			Edge edge = this.getDataStructure().getEdgesList().get(i);

			if (edge.getShapeCurve() != null) {
				if (edge.getShapeCurve() instanceof Circle) {

					IPoint3d pCenter = ((Circle) edge.getShapeCurve()).getCenter();
					double r = ((Circle) edge.getShapeCurve()).getRadius();

					pointsList.add(pCenter);
					pointsList.add(new IPoint3d(pCenter.getX() - r, pCenter.getY(), pCenter.getZ()));
					pointsList.add(new IPoint3d(pCenter.getX(), pCenter.getY() + r, pCenter.getZ()));
					pointsList.add(new IPoint3d(pCenter.getX() + r, pCenter.getY(), pCenter.getZ()));
					pointsList.add(new IPoint3d(pCenter.getX(), pCenter.getY() - r, pCenter.getZ()));

				} else {

					if (edge.getShapeCurve() instanceof Arc) {
						pointsList.add(((Arc) edge.getShapeCurve()).getStart());
						pointsList.add(((Arc) edge.getShapeCurve()).getEnd());
						pointsList.add(((Arc) edge.getShapeCurve()).getCenter());
						pointsList.add(((Arc) edge.getShapeCurve()).getAuxiliarPoints()[((Arc) edge.getShapeCurve()).getAuxiliarPoints().length / 2]);
					}

					if (edge.getShapeCurve() instanceof QuadraticCurve) {
						pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getPIni());
						pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getPEnd());
						pointsList.add(((QuadraticCurve) edge.getShapeCurve()).getControlPoint());

					}

					if (edge.getShapeCurve() instanceof CubicCurve) {
						pointsList.add(((CubicCurve) edge.getShapeCurve()).getPIni());
						pointsList.add(((CubicCurve) edge.getShapeCurve()).getPEnd());
						pointsList.add(((CubicCurve) edge.getShapeCurve()).getControlPoint1());
						pointsList.add(((CubicCurve) edge.getShapeCurve()).getControlPoint2());

					}
				}
			}
					
			}
		
		for (int i = 0; i < this.getDataStructure().getVerticesList().size(); i++) {
			if (!pointsList.contains(this.getDataStructure().getVerticesList().get(i).getCoords())) {
				pointsList.add(this.getDataStructure().getVerticesList().get(i).getCoords());	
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
	 * This method makes a general path of each loop of a particular face.
	 * @param f the face
	 * @return map the HashMap
	 */
	public ArrayList<GeneralPath> getGeneralPathsForFace(Face f) {
		
	HashMap<Integer, ArrayList<IPoint3d>> map = this.getPointsFromLoop(f);
	
	ArrayList<GeneralPath> gPs = new ArrayList<GeneralPath>();
	
	//a general path for each loop

	for (int m = 0; m < f.getLoopList().size(); m++) {
		GeneralPath gp = new GeneralPath();
		gp.moveTo(map.get(m).get(0).getX(), map.get(m).get(0).getY());
		
		for (int p = 1; p < map.get(m).size(); p++) {
			IPoint3d auxp = map.get(m).get(p);
			gp.lineTo(auxp.getX(), auxp.getY());
		}
		
		gp.closePath();
		
		//adds the gp at the gp's list
		gPs.add(gp);
	}
	return gPs;
	}	
	
	/**
	 * This method verifies if the faces composing this model intersects each other.
	 * @return boolean
	 */
	public boolean isModelValid() {
	
	boolean control = true;
		
	for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
		Area a = new Area(this.getGeneralPathsForFace(dataStructure.getFacesList().get(i)).get(0));
		
		for (int j = 0; j < dataStructure.getFacesList().size(); j++) {
			if (i != j) {
				Area b = new Area(this.getGeneralPathsForFace(dataStructure.getFacesList().get(j)).get(0));
				a.intersect(b);
				if (!a.isEmpty()) {
					control = false;
					i = dataStructure.getFacesList().size();
					j = i;
				}
			}
		}
	}	
		
	return control;
	}	
	
	/**
	 * This method verifies if the edges composing this model have at least one vertex in common.
	 * @return boolean
	 */
	public boolean isModelValid2() {
	
	int control = 0;
	
	int size = dataStructure.getFacesList().size();
	if (size > 1) {
		for (int i = 0; i < size; i++) {
			Face a = dataStructure.getFacesList().get(i);
			
			for (int j = 0; j < dataStructure.getFacesList().size(); j++) {
				if (i != j) {
					
					Face b = dataStructure.getFacesList().get(j);
					
					for (int k = 0; k < dataStructure.getVerticesFace(a).size(); k++) {
						for (int k2 = 0; k2 < dataStructure.getVerticesFace(b).size(); k2++) {
							if (dataStructure.getVerticesFace(a).get(k).equals(dataStructure.getVerticesFace(b).get(k2))) {
								control++ ;
								k = dataStructure.getVerticesFace(a).size();
								k2 = k;
							}
						}
						
						
					}
					
				}
			}
	} 
	} else {
		control = dataStructure.getFacesList().size();
	
	}
	
	if (control < dataStructure.getFacesList().size()) {
		return false;
	} else 
		return true;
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
	
	/**
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}
	

}
