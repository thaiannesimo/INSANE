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
package br.ufmg.dees.insane.ui.rich.attributes.controller;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.drawJOGL.LineDraw;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKVF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.view.AttributesView;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The mesh/attributes controller for the model.
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 24 July 2009
 */
public class AttributesController extends ControllerJOGL {

	private IViewJOGL					view;
	private FacesComposer	            facesComposer;
	private EdegesComposer			    edgesComposer;
	private VerticesComposer				nodesComposer;
	private RestraintsComposer			restraintsComposer;
	private SpringsComposer			    springsComposer;
	private ReleasesComposer			releasesComposer;
	private NodalLoadsComposer			nodalLoadsComposer;
	private PreDiscplacementsComposer   preDiscplacementsComposer;
	private ElementLoadsComposer        elementLoadsComposer;
	private InternalInterfaceAttributes intFrame;
	private LinkedList<Vertex> vertices;
	
//	private HashMap<String, ArrayList<String>> 	visibleLoads = new HashMap<String, ArrayList<String>>();
//	private String						visibleLoadCombination = "";
	// ****************************************************************************

	/**
	 * The constructor method xyplot_controller, initializes IView.
	 * @param vs a IView
	 * @see XYPlotInterface
	 */
	public AttributesController(IViewJOGL vs) {
		this.view = vs;
		super.setView(vs);
		this.setSelections(new ArrayList<Object>());
		this.setBarycenter(new Vertex("", new IPoint3d(0, 0, 0)));
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void init() {
		this.clearComposers();
		
		facesComposer = new FacesComposer(this.view, this.getDataStructure());
		facesComposer.getVisualizable().setIsOn(true);
		this.addComposer(facesComposer);
		
		edgesComposer = new EdegesComposer(this.view, this.getDataStructure());
		edgesComposer.getVisualizable().setIsOn(true);
		this.addComposer(edgesComposer);

		nodesComposer = new VerticesComposer(this.view, this.getDataStructure());
		nodesComposer.getVisualizable().setIsOn(true);
		this.addComposer(nodesComposer);
		
		if (view instanceof AttributesView) {
			restraintsComposer = new RestraintsComposer(this.view, this.getDataStructure());
			restraintsComposer.getVisualizable().setIsOn(true);
			this.addComposer(restraintsComposer);
			
			springsComposer = new SpringsComposer(this.view, this.getDataStructure().getVerticesList());
			springsComposer.getVisualizable().setIsOn(true);
			this.addComposer(springsComposer);
			
			preDiscplacementsComposer = new PreDiscplacementsComposer(this.view, this.getDataStructure().getVerticesList());
			preDiscplacementsComposer.getVisualizable().setIsOn(true);
			this.addComposer(preDiscplacementsComposer);
						
			releasesComposer = new ReleasesComposer(this.view, this.getDataStructure().getEdges());
			releasesComposer.getVisualizable().setIsOn(true);
			this.addComposer(releasesComposer);
			
			nodalLoadsComposer = new NodalLoadsComposer(this.view, this.getDataStructure());
			nodalLoadsComposer.getVisualizable().setIsOn(true);
			this.addComposer(nodalLoadsComposer);
					
			elementLoadsComposer = new ElementLoadsComposer(this.view);
			elementLoadsComposer.getVisualizable().setIsOn(true);
			this.addComposer(elementLoadsComposer);
		
		}
		
	}
	
// ****************************************************************************	
	
	/**
	 * Sets the state of all composers.
	 * @param st A boolean to indicates ON or OFF.
	 */
	public void setStateOfAllComposers(boolean st) {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			composable.getVisualizable().setIsOn(st);
		}
	}
	
// ****************************************************************************	
	
	/** Composes the lists of draws. */
	@Override
	public void compose() {
		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}

		this.setBarycenter(new Vertex());
		this.setBarycenter(this.computeBarycenter());
		//IPoint3d p3d = this.getBarycenter().getCoords();
		//this.getBarycenter().setCoords(InquiryView.getPoint3dTransformed(this.getView(), p3d));

	} // end Compose

// ****************************************************************************

	/** 
	 * Sets the MeshModel and calculates its barycenter.
	 * @param dataStructure the data structure of the model
	 */
	public void setModel(HalfEdgeDataStructure dataStructure) {
		this.setDataStructure((HalfEdgeDataStructure) dataStructure);
		this.setBarycenter(this.computeBarycenter());
	}

	/** {@inheritDoc} */
	public void add(Object obj) {
	}

// ****************************************************************************

	/** Renumerate all faces, edges and vertex of the Planar Subdivision. */
	public void renumElements() {
		HalfEdgeDataStructure mdlDataStructure = this.getDataStructure();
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
			face.setIndex("E" + cont);
			for (int i = 0; i < face.getLoopList().size(); i++) {
				Loop loop = face.getLoopList().get(i);
				loop.setId("L" + i + "-E" + cont);
			}
			cont++;
		}
	}

// ****************************************************************************

	/** 
	 * Renumbers an specified object.
	 * @param obj The Object to be renumber.
	 */
	public void renumerate(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = this.getDataStructure();
		int cont;

		// Renumber Vertex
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

		// Renumber Edges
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

		// Renumber Face
		if (obj instanceof Face) {
			Face face;
			cont = 1;
			ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
			while (itrF.hasNext()) {
				face = itrF.next();
				face.setIndex("E" + cont);
				for (int i = 0; i < face.getLoopList().size(); i++) {
					Loop loop = face.getLoopList().get(i);
					loop.setId("L" + i + "-E" + cont);
				}
				cont++;
			}
		}

	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void remove(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = this.getDataStructure();

		if (obj instanceof Vertex) {
			OpEulerKV op1 = new OpEulerKV(mdlDataStructure);
			op1.removeVertex((Vertex) obj);

		}

		if (obj instanceof Edge) {
			OpEulerKE op2 = new OpEulerKE(mdlDataStructure);
			op2.removeEdge((Edge) obj);
		}

		if (obj instanceof Face) {
			OpEulerKF op3 = new OpEulerKF(mdlDataStructure);
			op3.removeFace((Face) obj);
		}

		this.renumerate(obj);
		
		//this.compose();
	}

// ****************************************************************************

	/** Remove all draw elements. */
	@Override
	public void removeAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public List<ArrayList<Object>> removeSelection() {
		ArrayList<ArrayList<Object>> sel = new ArrayList<ArrayList<Object>>();

		if (!this.getPointsDraw().isEmpty()) {
			ListIterator<PointDraw> itrPt = this.getPointsDraw().listIterator();
			while (itrPt.hasNext()) {
				PointDraw pd = (PointDraw) itrPt.next();
				if (pd.isSelected()) {
					Vertex vert = (Vertex) pd.getRepresents();
					this.getSelections().remove(vert);
					OpEulerKVF opKVF = new OpEulerKVF(this.getDataStructure());
					opKVF.removeVertex(vert);
					sel.add(opKVF.getObjectsRemoved());
				}
			}
		}

		this.compose();
		return sel;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 2d point.
	 * @param p2d The Point2D.
	 * @return false
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 3d point.
	 * @param p3d The IPoint3d.
	 * @return false
	 */
	public boolean contains(IPoint3d p3d) {
		return false;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Point pick(Point p) {
		return null;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public boolean isSelected() {
		boolean control = false;
		
		ListIterator<PointDraw> itPts = this.getPointsDraw().listIterator();
		while (itPts.hasNext()) {
			PointDraw draw = itPts.next();
			if (draw.isSelected()) {
				control = true;
			}
		}

		return control;
	}

// ****************************************************************************

	/** 
	 * Return the represents of an draw object.
	 * @param pView A Point
	 * @return drawObj.getRepresents()
	 */
	public Object getRepresents(Point pView) {
		// Points
		ListIterator<PointDraw> pts = this.getPointsDraw().listIterator();
		while (pts.hasNext()) {
			PointDraw drawObj = pts.next();
			if (drawObj.contains(pView)) {
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}

		return null;

	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Object get(Point2D po) {
		return null;
	}

	/** 
	 * Return the pointsDrawList.
	 * @return composer.getPointsDrawList()
	 */
	public ArrayList<PointDraw> getPointsDraw() {
		VerticesComposer composer = (VerticesComposer) this.getComposer(VerticesComposer.NODES_COMPOSER);
		return composer.getPointsDrawList();
	}

	/** 
	 * Return the lineDrawList.
	 * @return composer.getClosedFacesDrawList();
	 */
	public ArrayList<LineDraw> getLinesDraw() {
		EdegesComposer composer = (EdegesComposer) this.getComposer(EdegesComposer.ELEMENTS_COMPOSER);
		return composer.getLineDrawList();
	}	

// ****************************************************************************

	/**
	 * @return the intFrame
	 */
	public InternalInterfaceAttributes getIntFrame() {
		return intFrame;
	}

	/**
	 * @param intFrame the intFrame to set
	 */
	public void setIntFrame(InternalInterfaceAttributes intFrame) {
		this.intFrame = intFrame;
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
		
		for (int i = 0; i < this.getDataStructure().getVertices().size(); i++) {
			if (!pointsList.contains(this.getDataStructure().getVertices().get(i).getCoords())) {
				pointsList.add(this.getDataStructure().getVertices().get(i).getCoords());	
			}
		}
					
		return pointsList;
	}
	
// ****************************************************************************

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

// ****************************************************************************

	/** Select only all vertex. */
	public void selectAllVertex() {
		VerticesComposer composer = (VerticesComposer) this.getComposer(VerticesComposer.NODES_COMPOSER);
		composer.selectAll();
	}

	/** Select only all elements. */
	public void selectAllElements() {
		EdegesComposer composer = (EdegesComposer) this.getComposer(EdegesComposer.ELEMENTS_COMPOSER);
		composer.selectAll();
	}

// ****************************************************************************
	
	/** {@inheritDoc} */
	public synchronized Rectangle2D.Double findMinMax() {
		IMatrix pt = new IMatrix(1, 4);

		this.vertices = this.getDataStructure().getVertices();
		
		double xMin = ((vertices.get(0)).getCoords()).getX();
		double yMin = ((vertices.get(0)).getCoords()).getY();
		double xMax = ((vertices.get(0)).getCoords()).getX();
		double yMax = ((vertices.get(0)).getCoords()).getY();

		for (int i = 0; i < vertices.size(); i++) {
			pt.setElement(0, 0, ((vertices.get(i)).getCoords()).getX());
			pt.setElement(0, 1, ((vertices.get(i)).getCoords()).getY());
			pt.setElement(0, 2, ((vertices.get(i)).getCoords()).getZ());
			pt.setElement(0, 3, 1);

			if (pt.getElement(0, 0) <= xMin) {
				xMin = pt.getElement(0, 0);
			}
			if (pt.getElement(0, 1) <= yMin) {
				yMin = pt.getElement(0, 1);
			}
			if (pt.getElement(0, 0) >= xMax) {
				xMax = pt.getElement(0, 0);
			}
			if (pt.getElement(0, 1) >= yMax) {
				yMax = pt.getElement(0, 1);
			}
		}
		yMin -= 0.000005;
		yMax += 0.000005;
		xMin -= 0.000005;
		xMax += 0.000005;

		Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
		return limits;
	}
	
	
//	/**
//	 * @return the visibleLoads
//	 */
//	public HashMap<String, ArrayList<String>> getVisibleLoads() {
//		return visibleLoads;
//	}
//
//	/**
//	 * @param visibleLoads the visibleLoads to set
//	 */
//	public void setVisibleLoads(HashMap<String, ArrayList<String>> visibleLoads) {
//		this.visibleLoads = visibleLoads;
//	}
//
//	/**
//	 * @return the visibleLoadcombination
//	 */
//	public String getVisibleLoadCombination() {
//		return visibleLoadCombination;
//	}
//
//	/**
//	 * @param visibleLoadcombination the visibleLoadcombination to set
//	 */
//	public void setVisibleLoadCombination(String visibleLoadCombination) {
//		this.visibleLoadCombination = visibleLoadCombination;
//	}
	
	
	
// ****************************************************************************
	
} // end of this class
