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
package br.ufmg.dees.insane.ui.rich.geo.controller;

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

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.AxisDrawGlobal;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKE;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoView;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The geometric controller for the model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @version 03/10/2007
 */

public class GeoPrepController extends Controller {

	private GeoPrepModel		model;
	private PrepViewState		viewState;

// ****************************************************************************

	/**
	 * The constructor method xyplot_controller, initializes IView.
	 * @param vs a IView
	 * @see XYPlotInterface
	 */
	public GeoPrepController(IView vs) {
		this.setView(vs);
		this.setSelections(new ArrayList<Object>());
		this.setBarycenter(new Vertex("", new IPoint3d(0, 0, 0)));
		this.viewState = (PrepViewState) this.getView().getViewState();
		viewState.initGeoVisualizables();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void init() {
		this.clearComposers();

		FacesComposer facesComposer = new FacesComposer(this.getView(), this.model);
		facesComposer.getVisualizable().setIsOn(true);
		this.addComposer(facesComposer);

		EdgesComposer edgesComposer = new EdgesComposer(this.getView(), this.model);
		edgesComposer.getVisualizable().setIsOn(true);
		this.addComposer(edgesComposer);

		VertexComposer vertexComposer = new VertexComposer(this.getView(), this.model);
		vertexComposer.getVisualizable().setIsOn(true);
		this.addComposer(vertexComposer);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		Composable composable;

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.draw(g);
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
		drawObj.setLocation(new Point(25, ((GeoView) this.getView()).getDrawingArea().getHeight() - 25));
		drawObj.draw(g);

		// ----------------------------------------------------------------------
		// Draw the Local Axis
		//System.out.println("viewState.getAxisVisible() = " + viewState.getAxisVisible());
		if (viewState.getAxisVisible()) {
			double x, y, z;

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
		}
	} // end Draw

// ****************************************************************************

	/** {@inheritDoc} */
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

	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void add(Object obj) {
	}

// ****************************************************************************

	/** 
	 * Sets the model and calculates its baricenter.
	 * @param mdl The PrepModel.
	 */
	public void setModel(PrepModel mdl) {
		this.model = (GeoPrepModel) mdl;
		this.setBarycenter(new Vertex());
		this.setBarycenter(this.computeBarycenter());
	}

// ****************************************************************************

	/** 
	 * Return the model.
	 * @return model
	 */
	public GeoPrepModel getModel() {
		return this.model;
	}

// ****************************************************************************

	/** Renumerate all faces, edges and vertex of the Planar Subdivision. */
	public void renumElements() {
		HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();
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

// ****************************************************************************

	/** 
	 * Renumber all faces, edges and vertex of the Planar Subdivision.
	 * @param obj An object.
	 */
	public void renumerate(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();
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

// ****************************************************************************

	/** {@inheritDoc} */
	public void remove(Object obj) {
		HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();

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
		this.compose();

	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void removeAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public List<ArrayList<Object>> removeSelection() {
		ArrayList<ArrayList<Object>> sel = new ArrayList<ArrayList<Object>>();

		Object obj = null;
		int index;

		if (!this.getPointsDraw().isEmpty()) {
			ListIterator<Draw> itrPt = this.getPointsDraw().listIterator();
			while (itrPt.hasNext()) {
				MarkDraw pd = (MarkDraw) itrPt.next();
				if (pd.isSelected()) {
					Vertex vert = (Vertex) pd.getRepresents();
					this.getSelections().remove(vert);
					OpEulerKV opKV = new OpEulerKV(model.getDataStructure());
					opKV.removeVertex(vert);
					sel.add(opKV.getObjectsRemoved());
					obj = vert;
				}
			}
		}

		ListIterator<Draw> itrLns = this.getLinesDraw().listIterator();
		while (itrLns.hasNext()) {
			LineDraw ld = (LineDraw) itrLns.next();
			if (ld.isSelected()) {
				Edge edge = (Edge) ld.getRepresents();
				index = this.getSelections().indexOf(ld.getRepresents());
				this.getSelections().remove(index);
				OpEulerKE opKE = new OpEulerKE(model.getDataStructure());
				opKE.removeEdge(edge);
				sel.add(opKE.getObjectsRemoved());
				obj = edge;
			}
		}

		ListIterator<Draw> itrQds = this.getQuadsDraw().listIterator();
		while (itrQds.hasNext()) {
			QuadCurveDraw qd = (QuadCurveDraw) itrQds.next();
			if (qd.isSelected()) {
				Edge edge = (Edge) qd.getRepresents();
				index = this.getSelections().indexOf(qd.getRepresents());
				this.getSelections().remove(index);
				OpEulerKE opKE = new OpEulerKE(model.getDataStructure());
				opKE.removeEdge(edge);
				sel.add(opKE.getObjectsRemoved());
				obj = edge;
			}
		}

		ListIterator<Draw> itrCbs = this.getCubicsDraw().listIterator();
		while (itrCbs.hasNext()) {
			CubicCurveDraw cb = (CubicCurveDraw) itrCbs.next();
			if (cb.isSelected()) {
				Edge edge = (Edge) cb.getRepresents();
				index = this.getSelections().indexOf(cb.getRepresents());
				this.getSelections().remove(index);
				OpEulerKE opKE = new OpEulerKE(model.getDataStructure());
				opKE.removeEdge(edge);
				sel.add(opKE.getObjectsRemoved());
				obj = edge;
			}
		}

		ListIterator<Draw> itrCir = this.getCircleDraw().listIterator();
		while (itrCir.hasNext()) {
			CircleDraw cd = (CircleDraw) itrCir.next();
			if (cd.isSelected()) {
				Edge edge = (Edge) cd.getRepresents();
				index = this.getSelections().indexOf(cd.getRepresents());
				this.getSelections().remove(index);
				OpEulerKE opKE = new OpEulerKE(model.getDataStructure());
				opKE.removeEdge(edge);
				sel.add(opKE.getObjectsRemoved());
				obj = edge;
			}
		}

		ListIterator<Draw> itrArc = this.getArcDraw().listIterator();
		while (itrArc.hasNext()) {
			ArcDraw ard = (ArcDraw) itrArc.next();
			if (ard.isSelected()) {
				Edge edge = (Edge) ard.getRepresents();
				index = this.getSelections().indexOf(ard.getRepresents());
				this.getSelections().remove(index);
				OpEulerKE opKE = new OpEulerKE(model.getDataStructure());
				opKE.removeEdge(edge);
				sel.add(opKE.getObjectsRemoved());
				obj = edge;
			}
		}

		ListIterator<Draw> itrFcs = this.getFacesDraw().listIterator();
		while (itrFcs.hasNext()) {
			AreaGPDraw fd = (AreaGPDraw) itrFcs.next();
			if (fd.isSelected()) {
				Face face = (Face) fd.getRepresents();
				index = this.getSelections().indexOf(fd.getRepresents());
				this.getSelections().remove(index);
				OpEulerKF opKF = new OpEulerKF(model.getDataStructure());
				opKF.removeFace(face);
				sel.add(opKF.getObjectsRemoved());
				obj = face;
			}
		}

		ListIterator<Draw> itrCv = this.getOldCurveDraw().listIterator();
		while (itrCv.hasNext()) {
			Draw dr = itrCv.next();
			if (dr.isSelected()) {
				index = this.getSelections().indexOf(dr.getRepresents());
				this.getSelections().remove(index);
				this.getModel().getTempCurveList().remove(index);
				obj = null;
			}
		}

		this.renumerate(obj);
		this.compose();
		return sel;
	}

// ****************************************************************************

	/** 
	 * Searches if the model already contains a specified 2d point.
	 * @param p2d A Point2D.
	 * @return true or false.
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

// ****************************************************************************

	/** 
	 * Searches if the model already contains a specified 3d point.
	 * @param p3d A IPoint3d.
	 * @return true or false.
	 */
	public boolean contains(IPoint3d p3d) {
		IPoint3d pt;
		PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
		ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
		while (itr.hasNext()) {
			pt = (itr.next()).getCoords();
			if ((pt.getX() == p3d.getX()) & (pt.getY() == p3d.getY()) & (pt.getZ() == p3d.getZ())) {
				return true;
			}
		}

		return false;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Point pick(Point p) {
		return null;
	}

// ****************************************************************************

	/**
	 * The method check if the draw is selected.
	 * @return true or false.
	 */
	@Override
	public boolean isSelected() {
		Draw draw;

		ListIterator<Draw> itrPts = this.getPointsDraw().listIterator();
		while (itrPts.hasNext()) {
			draw = itrPts.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrLns = this.getLinesDraw().listIterator();
		while (itrLns.hasNext()) {
			draw = itrLns.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrQds = this.getQuadsDraw().listIterator();
		while (itrQds.hasNext()) {
			draw = itrQds.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrCbs = this.getCubicsDraw().listIterator();
		while (itrCbs.hasNext()) {
			draw = itrCbs.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrCir = this.getCircleDraw().listIterator();
		while (itrCir.hasNext()) {
			draw = itrCir.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrArc = this.getArcDraw().listIterator();
		while (itrArc.hasNext()) {
			draw = itrArc.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrFcs = this.getFacesDraw().listIterator();
		while (itrFcs.hasNext()) {
			draw = itrFcs.next();
			if (draw.isSelected()) {
				return true;
			}
		}

		ListIterator<Draw> itrOldCv = this.getOldCurveDraw().listIterator();
		while (itrOldCv.hasNext()) {
			draw = itrOldCv.next();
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
		Draw drawObj;

		// Points
		ListIterator<Draw> pts = this.getPointsDraw().listIterator();
		while (pts.hasNext()) {
			drawObj = pts.next();
			if (drawObj.contains(pView)) {
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}

		// Lines
		ListIterator<Draw> lns = this.getLinesDraw().listIterator();
		while (lns.hasNext()) {
			drawObj = lns.next();
			if (drawObj.contains(pView)) {
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}

		// Faces
		if (viewState.getFaceVisualizable().isSelectable()) {
			ListIterator<Draw> fcs = this.getFacesDraw().listIterator();
			while (fcs.hasNext()) {
				drawObj = fcs.next();
				if (drawObj.contains(pView)) {
					drawObj.setSelected(true);
					return drawObj.getRepresents();
				}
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
	public ArrayList<Draw> getPointsDraw() {
		VertexComposer composer = (VertexComposer) this.getComposer(VertexComposer.VERTEX_COMPOSER);
		return composer.getPointsDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the linesDrawList. 
	 * @return composer.getLinesDrawList()
	 */
	public ArrayList<Draw> getLinesDraw() {
		EdgesComposer composer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		return composer.getLinesDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the linesDrawList. 
	 * @return composer.getFacesDrawList()
	 */
	public ArrayList<Draw> getFacesDraw() {
		FacesComposer composer = (FacesComposer) this.getComposer(FacesComposer.FACES_COMPOSER);
		return composer.getFacesDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the quadsDrawList.
	 * @return composer.getQuadsDrawList()
	 */
	public ArrayList<Draw> getQuadsDraw() {
		EdgesComposer composer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		return composer.getQuadsDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the cubicsDrawList.
	 * @return composer.getCubicsDrawList()
	 */
	public ArrayList<Draw> getCubicsDraw() {
		EdgesComposer composer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		return composer.getCubicsDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the circleDrawList.
	 * @return composer.getCircleDrawList()
	 */
	public ArrayList<Draw> getCircleDraw() {
		EdgesComposer composer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		return composer.getCircleDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the arcDrawList. 
	 * @return composer.getArcDrawList()
	 */
	public ArrayList<Draw> getArcDraw() {
		EdgesComposer composer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		return composer.getArcDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the getOldCurveDraw. 
	 * @return composer.getCurveDrawList()
	 */
	public ArrayList<Draw> getOldCurveDraw() {
		EdgesComposer composer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		return composer.getCurveDrawList();
	}

// ****************************************************************************

	/** 
	 * Return the holesDrawList. 
	 * @return null
	 */
	public ArrayList<Draw> getHolesDraw() {
		return null;
	}

// ****************************************************************************

	/** Extends all the drawings in the drawing area. */
	@Override
	public void fit() {
		// Calculating bounds
		if (this.getPointsDraw().size() >= 2) {
			Point leftUp = new Point();
			Point rightDown = new Point();
			MarkDraw po;

			ListIterator<Draw> pts = this.getPointsDraw().listIterator();
			po = (MarkDraw) pts.next();
			leftUp.x = po.getLocation().x;
			leftUp.y = po.getLocation().y;
			rightDown.x = po.getLocation().x;
			rightDown.y = po.getLocation().y;

			while (pts.hasNext()) {
				po = (MarkDraw) pts.next();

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
		PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
		this.setBarycenter(ComputationalGeometry.barycentre(plnSub.getVertexList()));
		return this.getBarycenter();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	protected Rectangle2D.Double findMinMax() {
		LinkedList<Vertex> vertexList = this.getModel().getDataStructure().getPlanarSubdivision().getVertexList();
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

	/** Select only all edges. */
	public void selectAllEdges() {
		EdgesComposer edgesComposer = (EdgesComposer) this.getComposer(EdgesComposer.EDGES_COMPOSER);
		edgesComposer.selectAll();
	}

// ****************************************************************************

	/** Select only all vertex. */
	public void selectAllVertex() {
		VertexComposer vertexComposer = (VertexComposer) this.getComposer(VertexComposer.VERTEX_COMPOSER);
		vertexComposer.selectAll();
	}

// ****************************************************************************

	/** Select only all faces. */
	public void selectAllFaces() {
		FacesComposer facesComposer = (FacesComposer) this.getComposer(FacesComposer.FACES_COMPOSER);
		facesComposer.selectAll();
	}

// ****************************************************************************
} // end of this class
