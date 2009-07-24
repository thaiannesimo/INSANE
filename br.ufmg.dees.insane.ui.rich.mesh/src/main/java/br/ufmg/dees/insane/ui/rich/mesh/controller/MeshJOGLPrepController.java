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
package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.AxisDrawGlobal;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.drawJOGL.PointDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKFV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKVF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshJOGLView;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The geometric controller for the model.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24 July 2009
 */

public class MeshJOGLPrepController extends ControllerJOGL {

	private MeshPrepModel				meshModel;
	private BoundaryComposer			boundaryComposer;
	private ElementAreaLoadsComposer	elementAreaLoadsComposer;
	private ElementLineLoadsComposer	elementLineLoadsComposer;
	private ElementPointLoadsComposer	elementPointLoadsComposer;
	private ElementsComposer			elementsComposer;
	private NodalLoadsComposer			nodalLoadsComposer;
	private NodesComposer				nodesComposer;
	private	RestraintsComposer			restraintsComposer;

// ****************************************************************************

	/**
	 * The constructor method xyplot_controller, initializes IView.
	 * @param vs a IView
	 * @see XYPlotInterface
	 */
	public MeshJOGLPrepController(IViewJOGL vs) {
		this.setView(vs);
		this.setSelections(new ArrayList<Object>());
		this.setBarycenter(new Vertex("", new IPoint3d(0, 0, 0)));
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void init() {
		this.clearComposers();

		if (meshModel.hasAttributes()) {
			meshModel.getTempCurveList().clear();

			elementsComposer = new ElementsComposer(this.getView(), meshModel);
			elementsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(elementsComposer);

			nodesComposer = new NodesComposer(this.getView(), meshModel);
			nodesComposer.getVisualizable().setIsOn(true);
			this.addComposer(nodesComposer);

			restraintsComposer = new RestraintsComposer(this.getView(), meshModel);
			restraintsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(restraintsComposer);

			nodalLoadsComposer = new NodalLoadsComposer(this.getView(), meshModel);
			nodalLoadsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(nodalLoadsComposer);

			elementPointLoadsComposer = new ElementPointLoadsComposer(this.getView(), meshModel);
			elementPointLoadsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(elementPointLoadsComposer);
			
			elementLineLoadsComposer = new ElementLineLoadsComposer(this.getView(), meshModel);
			elementLineLoadsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(elementLineLoadsComposer);
			
			elementAreaLoadsComposer = new ElementAreaLoadsComposer(this.getView(), meshModel);
			elementAreaLoadsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(elementAreaLoadsComposer);
			
		} else {
			elementsComposer = new ElementsComposer(this.getView(), meshModel);
			elementsComposer.getVisualizable().setIsOn(true);
			//this.addComposer(elementsComposer);

			boundaryComposer = new BoundaryComposer(this.getView(), meshModel);
			boundaryComposer.getVisualizable().setIsOn(true);
			//this.addComposer(boundaryComposer);

			nodesComposer = new NodesComposer(this.getView(), meshModel);
			nodesComposer.getVisualizable().setIsOn(true);
			this.addComposer(nodesComposer);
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
	
	/**
	 * Changes the state of all composers and composes only the loads.
	 */
	public void composeOnlyLoads() {
		this.setStateOfAllComposers(false);
		this.getComposer(NodalLoadsComposer.NODELOADS_COMPOSER).getVisualizable().setIsOn(true);
		this.getComposer(ElementPointLoadsComposer.ELEMPTLOADS_COMPOSER).getVisualizable().setIsOn(true);
		this.getComposer(ElementLineLoadsComposer.LINELOADS_COMPOSER).getVisualizable().setIsOn(true);
		this.getComposer(ElementAreaLoadsComposer.ELEMAREALOADS_COMPOSER).getVisualizable().setIsOn(true);
		this.compose();
		this.setStateOfAllComposers(true);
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
		IPoint3d p3d = this.getBarycenter().getCoords();
		this.getBarycenter().setCoords(InquiryView.getPoint3dTransformed(this.getView(), p3d));

	} // end Compose

// ****************************************************************************

	/** 
	 * Sets the MeshModel and calculates its barycenter.
	 * @param mdl The PrepModel
	 */
	public void setMeshModel(PrepModel mdl) {
		this.meshModel = (MeshPrepModel) mdl;
		this.setBarycenter(new Vertex());
		this.setBarycenter(this.computeBarycenter());
	}

// ****************************************************************************

	/** 
	 * Returns the MeshModel.
	 * @return meshModel
	 */
	public MeshPrepModel getMeshModel() {
		return this.meshModel;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		Composable composable;

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			composable = it.next();
			if (composable.getVisualizable().isOn()) {
				//composable.draw(g);
			}
		}

		// ----------------------------------------------------------------------
		// Draw the Global Axis
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		Draw drawObj = new AxisDrawGlobal();
		drawObj.setAngle(0);
		((AxisDrawGlobal) drawObj).setLabel1("X");
		((AxisDrawGlobal) drawObj).setLabel2("Y");
		((AxisDrawGlobal) drawObj).setLabel3("Z");
		drawObj.setLocation(new Point(25, ((MeshJOGLView) this.getView()).getDrawingArea().getHeight() - 25));
		drawObj.draw(g);

		// ----------------------------------------------------------------------
		// Draw the Axis3D at baricenter
		PrepViewState viewState = (PrepViewState) this.getView().getViewState();
		
		if (viewState.getAxisVisible()) {
			double x, y, z;
			//double inc = viewState.getAxisMarkSize();

			if (viewState.getAxisAtBaricenter()) {
				x = this.getBarycenter().getCoords().getX();
				y = this.getBarycenter().getCoords().getY();
				z = this.getBarycenter().getCoords().getZ();
			} else {
				x = viewState.getAxisXPosition();
				y = viewState.getAxisYPosition();
				z = viewState.getAxisZPosition();
			}
			
			IPoint3d pt = new IPoint3d(x, y, z);

			AxisDrawLocal axisDrawLocal = new AxisDrawLocal(pt, this.getView(), pt);
			axisDrawLocal.draw(g);

//			IPoint3d cen = new IPoint3d(x, y, z);
//			IPoint3d p1 = new IPoint3d(x + inc, y, z);
//			IPoint3d p2 = new IPoint3d(x, y + inc, z);
//			IPoint3d p3 = new IPoint3d(x, y, z + inc);
//
//			Point pc = InquiryView.getPointTransformed(this.getView(), cen);
//			Point pv1 = InquiryView.getPointTransformed(this.getView(), p1);
//			Point pv2 = InquiryView.getPointTransformed(this.getView(), p2);
//			Point pv3 = InquiryView.getPointTransformed(this.getView(), p3);
//
//			AxisDraw3D drawAxis = new AxisDraw3D(pc, pv1, pv2, pv3);
//			drawAxis.setPenWidth(2.0f);
//			drawAxis.draw(g);
		}
	} // end Draw

// ****************************************************************************

	/** {@inheritDoc} */
	public void add(Object obj) {
	}

// ****************************************************************************

	/** Renumerate all faces, edges and vertex of the Planar Subdivision. */
	public void renumElements() {
		HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();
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
		HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();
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
		HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();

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
					OpEulerKVF opKVF = new OpEulerKVF(meshModel.getDataStructure());
					opKVF.removeVertex(vert);
					sel.add(opKVF.getObjectsRemoved());
				}
			}
		}

		ListIterator<Draw> itrFcs = this.getFacesDraw().listIterator();
		while (itrFcs.hasNext()) {
			AreaGPDraw fd = (AreaGPDraw) itrFcs.next();
			if (fd.isSelected()) {
				Face face = (Face) fd.getRepresents();
				this.getSelections().remove(face);
				OpEulerKFV opKFV = new OpEulerKFV(meshModel.getDataStructure());
				opKFV.removeFace(face);
				sel.add(opKFV.getObjectsRemoved());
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
		ListIterator<PointDraw> itPts = this.getPointsDraw().listIterator();
		while (itPts.hasNext()) {
			PointDraw draw = itPts.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itFcs = this.getFacesDraw().listIterator();
		while (itFcs.hasNext()) {
			Draw draw = itFcs.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itr = this.getBoundaryDraw().listIterator();
		while (itr.hasNext()) {
			Draw draw = itr.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		return false;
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

		// Faces
		ListIterator<Draw> fcs = this.getFacesDraw().listIterator();
		while (fcs.hasNext()) {
			Draw drawObj = fcs.next();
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

// ****************************************************************************

	/** 
	 * Return the pointsDrawList.
	 * @return composer.getPointsDrawList()
	 */
	public ArrayList<PointDraw> getPointsDraw() {
		NodesComposer composer = (NodesComposer) this.getComposer(NodesComposer.NODES_COMPOSER);
		return composer.getPointsDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the facesDrawList.
	 * @return composer.getFacesDrawList()
	 */
	public ArrayList<Draw> getFacesDraw() {
		ElementsComposer composer = (ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
		return composer.getFacesDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the boundaryDrawList.
	 * @return composer.getBoundaryDrawList()
	 */
	public ArrayList<Draw> getBoundaryDraw() {
		BoundaryComposer composer = (BoundaryComposer) this.getComposer(BoundaryComposer.BOUNDARY_COMPOSER);
		return composer.getBoundaryDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the openedDrawList.
	 * @return composer.getOpenFacesDrawList()
	 */
	public ArrayList<Draw> getOpenedFacesDraw() {
		ElementsComposer composer = (ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
		return composer.getOpenFacesDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the closedDrawList.
	 * @return composer.getClosedFacesDrawList();
	 */
	public ArrayList<Draw> getClosedFacesDraw() {
		ElementsComposer composer = (ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
		return composer.getClosedFacesDrawList();
	}
	
// ****************************************************************************

	/** 
	 * Return the lineDrawList.
	 * @return composer.getClosedFacesDrawList();
	 */
	public ArrayList<Draw> getLinesDraw() {
		ElementsComposer composer = (ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
		return composer.getLinesDrawList();
	}	

// ****************************************************************************

	/** {@inheritDoc} */
	public void fit() {
		// Calculating bounds
		if (this.getPointsDraw().size() >= 2) {
			Point leftUp = new Point();
			Point rightDown = new Point();
			PointDraw po;

			ListIterator<PointDraw> pts = this.getPointsDraw().listIterator();
			po = (PointDraw) pts.next();
			leftUp.x = po.getLocation().x;
			leftUp.y = po.getLocation().y;
			rightDown.x = po.getLocation().x;
			rightDown.y = po.getLocation().y;

			while (pts.hasNext()) {
				po = (PointDraw) pts.next();

				if (po.getLocation().x < leftUp.x) {
					leftUp.x = po.getLocation().x;
				}
				if (po.getLocation().x > rightDown.x) {
					rightDown.x = po.getLocation().x;
				}
				if (po.getLocation().y < leftUp.y) {
					leftUp.y = po.getLocation().y;
				}
				if (po.getLocation().y > rightDown.y) {
					rightDown.y = po.getLocation().y;
				}
			}

			// Adding some border
			DrawingArea da = this.getView().getDrawingArea();

			leftUp.x = leftUp.x - 15;
			leftUp.y = leftUp.y - 15;
			rightDown.x = rightDown.x + 15;
			rightDown.y = rightDown.y + 15;

			Point2D p1 = da.getWorldPoint(leftUp);
			Point2D p2 = da.getWorldPoint(rightDown);
			Rectangle2D r = new Rectangle2D.Double(p1.getX(), p2.getY(), p2.getX(), p1.getY());

			da.setZoom(r);
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Vertex computeBarycenter() {
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
		this.setBarycenter(ComputationalGeometry.barycentre(plnSub.getVertexList()));
		return this.getBarycenter();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Rectangle2D.Double findMinMax() {
		LinkedList<Vertex> vertexList = meshModel.getDataStructure().getPlanarSubdivision().getVertexList();
		IPoint3d pI = vertexList.get(0).getCoords();

		double xMin = pI.getX();
		double yMin = pI.getY();
		double xMax = pI.getX();
		double yMax = pI.getY();

		Iterator<Vertex> it = vertexList.iterator();
		while (it.hasNext()) {

			Vertex temp = it.next();

			if (temp.getCoords().getX() > xMax) {
				xMax = temp.getCoords().getX();
			}
			if (temp.getCoords().getY() > yMax) {
				yMax = temp.getCoords().getY();
			}

			if (temp.getCoords().getX() < xMin) {
				xMin = temp.getCoords().getX();
			}
			if (temp.getCoords().getY() < yMin) {
				yMin = temp.getCoords().getY();
			}
		}

		Rectangle2D.Double r = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax - xMin), Math.abs(yMax - yMin));

		return r;
	}

// ****************************************************************************

	/** Select only all vertex. */
	public void selectAllVertex() {
		NodesComposer composer = (NodesComposer) this.getComposer(NodesComposer.NODES_COMPOSER);
		composer.selectAll();
	}

// ****************************************************************************

	/** Select only all vertex. */
	public void selectAllFramedElements() {
		ElementsComposer composer = (ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
		composer.selectAllOpendedFaces();
	}

// ****************************************************************************

	/** Select only all vertex. */
	public void selectAllParametricElements() {
		ElementsComposer composer = (ElementsComposer) this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
		composer.selectAllClosedFaces();
	}

// ****************************************************************************

	/** Select only all Boundaries. */
	public void selectAllBoundaries() {
		BoundaryComposer composer = (BoundaryComposer) this.getComposer(BoundaryComposer.BOUNDARY_COMPOSER);
		composer.selectAll();
	}

// ****************************************************************************
} // end of this class
