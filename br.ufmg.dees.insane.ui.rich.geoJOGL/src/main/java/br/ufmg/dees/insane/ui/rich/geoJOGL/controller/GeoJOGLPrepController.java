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

package br.ufmg.dees.insane.ui.rich.geoJOGL.controller;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * The geometric controller for the Data Structure.
 * @author Vilela, Carlos Henrique Belem
 * @since 21 out 2008 
 */

public class GeoJOGLPrepController extends ControllerJOGL {
	
	private VertexComposer vertexComposer;
	private EdgesComposer edgesComposer;
	private FacesComposer facesComposer;
	private AxisComposer axisComposer;
	private GeoJOGLView view;
	private GLAutoDrawable drawable;
	private NumberFormat numberFormat;
	private HalfEdgeDataStructure dataStructure = new HalfEdgeDataStructure();
    private ArrayList<Vertex> selectedVerticesList = new ArrayList<Vertex>();
    private ArrayList<Edge> selectedEdgesList = new ArrayList<Edge>();
    private ArrayList<Face> selectedFacesList = new ArrayList<Face>();
	
	/**
	 * The default constructor.
	 * @param dataStructure the Data Structure
	 */
	public GeoJOGLPrepController(HalfEdgeDataStructure dataStructure) {
		 setUpFormat();
	}

	/**
	 * The constructor method geoJOGLController, initializes IView. 
	 * @param vs a IView
	 */
	public GeoJOGLPrepController(GeoJOGLView vs) {
		this.view = vs;
		 setUpFormat();
	 }
	
	/** {@inheritDoc} */
	public synchronized void init() {
		this.clearComposers();
		
		facesComposer = new FacesComposer((GeoJOGLView) view, dataStructure);
		facesComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(facesComposer);
		
		edgesComposer = new EdgesComposer((GeoJOGLView) view, dataStructure);
		edgesComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(edgesComposer);
		
		vertexComposer = new VertexComposer((GeoJOGLView) view, dataStructure);
		vertexComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(vertexComposer);
		
		axisComposer = new AxisComposer((GeoJOGLView) view);
		axisComposer.getVisualizable().setIsOn(true);
		this.getComposers().add(axisComposer);
	
	}
	
	/**
	 * The method gets the GeoJOGLView.
	 * @return the GeoJOGLView 
	 */
	public IViewJOGL getView() {
		return this.view;
	}
	
	/**
	 * The method sets the GeoJOGLView. 
	 * @param newView a new GeoJOGLView 
	 */
	public void setView(GeoJOGLView newView) {
		this.view = newView;
	}
	
	/** {@inheritDoc} */
	public void add(Object obj) {

	}
	
	/** {@inheritDoc} */
	public void remove(Object obj) {
//		HalfEdgeDataStructure mdlDataStructure = dataStructure;
//
//		if (obj instanceof Vertex) {
//			EulerOperatorKV op1 = new EulerOperatorKV(mdlDataStructure);
//			Vertex aux = (Vertex) obj;
//			op1.removeVertex(dataStructure.getPlanarSubdivision(), aux.getId());
//
//		}
//
//		if (obj instanceof Edge) {
//			EulerOperatorKE op2 = new EulerOperatorKE(mdlDataStructure);
//			Edge aux = (Edge) obj;
//			op2.removeEdge(dataStructure.getPlanarSubdivision(), aux.getId());
//
//		}
//
//		if (obj instanceof Face) {
//			EulerOperatorKF op3 = new EulerOperatorKF(mdlDataStructure);
//			Face aux = (Face) obj;
//			op3.removeFace(dataStructure.getPlanarSubdivision(), aux.getId());
//
//		}
//
//		this.renumerate(obj);
//		this.compose();

	}
	
	/** Renumerate all faces, edges and vertex of the Planar Subdivision. */
	public void renumElements() {
		HalfEdgeDataStructure mdlDataStructure = dataStructure;
		int cont;

		// Renumerate Vertex
		Vertex v;
		cont = 1;
		ListIterator<Vertex> itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
		while (itrV.hasNext()) {
			v = itrV.next();
			v.setId("" + cont);
			cont++;
		}

		// Renumerate Edges
		Edge edge;
		cont = 1;
		ListIterator<Edge> itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
		while (itrE.hasNext()) {
			edge = itrE.next();
			edge.setId("" + cont);
			edge.getLeftHalfEdge().setId("he" + cont + "L");
			edge.getRightHalfEdge().setId("he" + cont + "R");
			cont++;
		}

		// Renumerate Faces
		Face face;
		cont = 1;
		ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
		while (itrF.hasNext()) {
			face = itrF.next();
			face.setIndex("R" + cont);
			for (int i = 0; i < face.getLoopList().size(); i++) {
				Loop loop = face.getLoopList().get(i);
				loop.setId("L" + i + "-R" + cont);
			}
			cont++;
		}
	}

	/** 
	 * Renumber all faces, edges and vertex of the Planar Subdivision.
	 * @param obj An object.
	 */
	public void renumerate(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = dataStructure;
		int cont;

		// Renumerate Vertex
		if (obj instanceof Vertex) {
			Vertex v;
			cont = 1;
			ListIterator<Vertex> itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
			while (itrV.hasNext()) {
				v = itrV.next();
				v.setId("" + cont);
				cont++;
			}
		}

		// Renumerate Edges
		if (obj instanceof Edge) {
			Edge edge;
			cont = 1;
			ListIterator<Edge> itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
			while (itrE.hasNext()) {
				edge = itrE.next();
				edge.setId("" + cont);
				edge.getLeftHalfEdge().setId("he" + cont + "L");
				edge.getRightHalfEdge().setId("he" + cont + "R");
				cont++;
			}
		}

		// Renumerate Face
		if (obj instanceof Face) {
			Face face;
			cont = 1;
			ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
			while (itrF.hasNext()) {
				face = itrF.next();
				face.setIndex("F" + cont);
				for (int i = 0; i < face.getLoopList().size(); i++) {
					Loop loop = face.getLoopList().get(i);
					loop.setId("L" + i + "-F" + cont);
				}
				cont++;
			}
		}

	}

	/** 
	 * Sets up the number format. 
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(10);
	}
	
	/** {@inheritDoc} */
	public void compose() {
		
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}
		
	} //end of compose
	
	/** 
	 * Searches if the model already contains a specified 2d point.
	 * @param p2d A Point2D.
	 * @return true or false.
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}
	
	/** 
	 * Searches if the model already contains a specified 3d point.
	 * @param p3d A IPoint3d.
	 * @return true or false.
	 */
	public boolean contains(IPoint3d p3d) {
		IPoint3d pt;
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
		while (itr.hasNext()) {
			pt = (itr.next()).getCoords();
			if ((pt.getX() == p3d.getX()) & (pt.getY() == p3d.getY()) & (pt.getZ() == p3d.getZ())) {
				return true;
			}
		}

		return false;
	}
	
	/** {@inheritDoc} */
	public void display(GLAutoDrawable drawable) {
		this.drawable = drawable;
		
		GL gl = drawable.getGL();
		computeBarycenter();

		/* clear all pixels  */
		gl.glClear(GL.GL_COLOR_BUFFER_BIT);
		gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.display(drawable);
				
			}
		}
	}
	
	/** {@inheritDoc} */
	public void fit() {
		
		ArrayList<IPoint3d> pointsList = this.getAllPointsList();
		
		double maxX = calculeMaxX(pointsList);
		double minX = calculeMinX(pointsList);
		double maxY = calculeMaxY(pointsList);
		double minY = calculeMinY(pointsList);
		double maxZ = calculeMaxZ(pointsList);
		double minZ = calculeMinZ(pointsList);
		
		//sets the appropriate scale
		double limX = 1.05 * Math.abs(maxX - minX);
		double limY = 1.05 * Math.abs(maxY - minY);
		double limZ = 1.05 * Math.abs(maxZ - minZ);
		double oX = 1.05 * maxX - limX / 2;
		double oY = 1.05 * maxY - limY / 2;
		double oZ = 1.05 * maxZ - limZ / 2;

		this.view.getViewStateJOGL().setLimits(oX, oY, oZ, limX, limY, limZ);
		this.view.getViewStateJOGL().setLimitsHasChanged(true);
	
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
	 * Calculates the maxX. 
	 * @param pointList the points list.
	 * @return maxX the maximum x.
	 */
	public double calculeMaxX(ArrayList<IPoint3d> pointList) {
		double maxX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getX() >= maxX) {

				maxX = pointList.get(i).getX();

			} //end of if
		} // end of for
		return maxX;
	} // end of cauculeMaxX
	
	/**
	 * Calculates the maxY. 
	 * @param pointList the points list.
	 * @return maxY the maximum y.
	 */
	public double calculeMaxY(ArrayList<IPoint3d> pointList) {
		double maxY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() >= maxY) {

				maxY = pointList.get(i).getY();

			} //end of if
		} // end of for
		return maxY;
	} // end of cauculeMaxY
	
	/**
	 * Calculates the maxZ. 
	 * @param pointList the points list.
	 * @return maxZ the maximum z.
	 */
	public double calculeMaxZ(ArrayList<IPoint3d> pointList) {
		double maxZ = pointList.get(0).getZ();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() >= maxZ) {

				maxZ = pointList.get(i).getY();

			} //end of if
		} // end of for
		return maxZ;
	} // end of cauculeMaxZ
	
	
	
	/**
	 * Calculates the minX. 
	 * @param pointList the points list.
	 * @return minX the minimum x.
	 */
	public double calculeMinX(ArrayList<IPoint3d> pointList) {
		double minX = pointList.get(0).getX();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getX() <= minX) {

				minX = pointList.get(i).getX();

			} //end of if
		} // end of for
		
		return minX;
	} // end of cauculeMinX
	
	/**
	 * Calculates the minY. 
	 * @param pointList the points list.
	 * @return minY the minimum y.
	 */
	public double calculeMinY(ArrayList<IPoint3d> pointList) {
		double minY = pointList.get(0).getY();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getY() <= minY) {

				minY = pointList.get(i).getY();

			} //end of if
		} // end of for
		
		return minY;
	} // end of cauculeMinY
	
	/**
	 * Calculates the minZ. 
	 * @param pointList the points list.
	 * @return minZ the minimum z.
	 */
	public double calculeMinZ(ArrayList<IPoint3d> pointList) {
		double minZ = pointList.get(0).getZ();
		for (int i = 0; i < pointList.size(); i++) {

			if (pointList.get(i).getZ() <= minZ) {

				minZ = pointList.get(i).getZ();

			} //end of if
		} // end of for
		
		return minZ;
	} // end of cauculeMinZ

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
	
	/** {@inheritDoc} */
	public synchronized Rectangle2D.Double findMinMax() {

		return null;
	}
	
	/** {@inheritDoc} */
	public Object get(Point2D arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public ArrayList<Object> getSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}
	
	/** {@inheritDoc} */
	public Point pick(Point arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	public void removeAll() {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			composable.removeAll();
		}
	}
	
	/** {@inheritDoc} */
	public List<ArrayList<Object>> removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			it.next().selectAll();
		}
	}

	/** {@inheritDoc} */
	public void setView(IViewJOGL view) {
		this.view = (GeoJOGLView) view;
	}

	/**
	 * @return the Data Structure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure the Data Structure to set
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
		
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.setDataStructure(dataStructure);
			}
		}
	}
	
	/**
	 * @return the Vertex Composer
	 */
	public VertexComposer getVertexComposer() {
		return vertexComposer;
	}

	/**
	 * @param vertexComposer the Vertex Composer to set
	 */
	public void setVertexComposer(VertexComposer vertexComposer) {
		this.vertexComposer = vertexComposer;
	}
	
	/**
	 * @return the Edges Composer
	 */
	public EdgesComposer getEdgesComposer() {
		return edgesComposer;
	}

	/**
	 * @param edgesComposer the Edges Composer to set
	 */
	public void setEdgesComposer(EdgesComposer edgesComposer) {
		this.edgesComposer = edgesComposer;
	}

	/**
	 * @return the Faces Composer
	 */
	public FacesComposer getFacesComposer() {
		return facesComposer;
	}

	/**
	 * @param facesComposer the Faces Composer to set
	 */
	public void setFacesComposer(FacesComposer facesComposer) {
		this.facesComposer = facesComposer;
	}
	
	
	
	/**
	 * Return the axisComposer.
	 * @return the axisComposer
	 */
	public AxisComposer getAxisComposer() {
		return axisComposer;
	}

	/**
	 * @param axisComposer the axisComposer to set
	 */
	public void setAxisComposer(AxisComposer axisComposer) {
		this.axisComposer = axisComposer;
	}

	/**
	 * @return the drawable
	 */
	public GLAutoDrawable getDrawable() {
		return drawable;
	}
	
	/**
	 * @param drawable the drawable to set
	 */
	public void setDrawable(GLAutoDrawable drawable) {
		this.drawable = drawable;
	}
	
	/** {@inheritDoc} */
	@Override
	public Vertex computeBarycenter() {
		ArrayList<Vertex> vList = new ArrayList<Vertex>();
		for (int i = 0; i < this.getAllPointsList().size(); i++) {
			vList.add(new Vertex("", this.getAllPointsList().get(i)));
		}

		this.setBarycenter(ComputationalGeometry.barycentre(vList));
		return this.getBarycenter();
	}
	
	/**
	 * This method gets all the cross section's points.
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
	 * @return the list of selected vertices
	 */
	public ArrayList<Vertex> getSelectedVerticesList() {
		return selectedVerticesList;
	}

	/**
	 * @param selectedVerticesList the list of selected vertices to set
	 */
	public void setSelectedVerticesList(ArrayList<Vertex> selectedVerticesList) {
		this.selectedVerticesList = selectedVerticesList;
	}
	
	/**
	 * @return the list of selected edges
	 */
	public ArrayList<Edge> getSelectedEdgesList() {
		return selectedEdgesList;
	}

	/**
	 * @param selectedEdgesList the list of selected edges to set
	 */
	public void setSelectedEdgesList(ArrayList<Edge> selectedEdgesList) {
		this.selectedEdgesList = selectedEdgesList;
	}
	
	/**
	 * @return the list of selected faces
	 */
	public ArrayList<Face> getSelectedFacesList() {
		return selectedFacesList;
	}

	/**
	 * @param selectedFacesList the list of selected faces to set
	 */
	public void setSelectedFacesList(ArrayList<Face> selectedFacesList) {
		this.selectedFacesList = selectedFacesList;
	}

} // end of this class
