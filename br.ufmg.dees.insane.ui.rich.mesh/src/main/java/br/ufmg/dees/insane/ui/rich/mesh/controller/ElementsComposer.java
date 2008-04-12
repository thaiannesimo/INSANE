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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * The elements composer for the mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/10/2007
 * @version 01/11/2007
 */

// ****************************************************************************
public class ElementsComposer implements Composable {

	private IView				view;
	private MeshPrepModel		meshPrepModel;
	private ArrayList<Draw>		facesDrawList;
	private ArrayList<Draw>		closedFacesDrawList;
	private ArrayList<Draw>		linesDrawList;
	private ArrayList<Draw>		quadsDrawList;
	private ArrayList<Draw>		cubicsDrawList;
	private ArrayList<Draw>		circleDrawList;
	private ArrayList<Draw>		arcDrawList;
	private ArrayList<Draw>		openedFacesDrawList;
	private ArrayList<Draw>		curveDrawList;
	private ArrayList<Edge>		edgesList;
	private EdgeVisualizable	edgeViewState;
	private FaceVisualizable	faceViewState;
	public static final String	ELEMENTS_COMPOSER	= "ELEMENTS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public ElementsComposer() {
	}

// ****************************************************************************

	/**
	 * This constructor receives the view and the femModel.
	 * @param view The view.
	 * @param mdl The MeshPrepModel.
	 */
	public ElementsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.edgeViewState = ((PrepViewState) view.getViewState()).getEdgeVisualizable();
		this.faceViewState = ((PrepViewState) view.getViewState()).getFaceVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		facesDrawList = new ArrayList<Draw>();
		closedFacesDrawList = new ArrayList<Draw>();
		openedFacesDrawList = new ArrayList<Draw>();
		linesDrawList = new ArrayList<Draw>();
		quadsDrawList = new ArrayList<Draw>();
		cubicsDrawList = new ArrayList<Draw>();
		circleDrawList = new ArrayList<Draw>();
		arcDrawList = new ArrayList<Draw>();
		edgesList = new ArrayList<Edge>();

		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			Face face = itr.next();

			if (!this.faceViewState.getInvisibleList().contains(face)) {
				ArrayList<GeneralPath> facePaths = new ArrayList<GeneralPath>();
				facePaths = FaceTools.getFacePaths(view, face);

				ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
				facePolygons = FaceTools.getFacePolygons(view, face, meshPrepModel);

				AreaGPDraw faceDraw = new AreaGPDraw(facePolygons, facePaths, face);
				if (view.getController().getSelection().contains(face)) {
					faceDraw.setSelected(true);
				}
				faceDraw.setBoundaryOn(false);

				facesDrawList.add(faceDraw);

				if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("PLANE")) {
					closedFacesDrawList.add(faceDraw);
					composeFaceBoundary(face);
					
				} else if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("COMB")) {
					String elemType = (String) face.getValue("FACETYPE");
					
					if ((elemType.equalsIgnoreCase("L2")) || (elemType.equalsIgnoreCase("L3")) || (elemType.equalsIgnoreCase("L4"))) {
						openedFacesDrawList.add(faceDraw);
					} else {
						closedFacesDrawList.add(faceDraw);
						composeFaceBoundary(face);
					}
				} else {
						openedFacesDrawList.add(faceDraw);
				}
			}
		}

		if (!meshPrepModel.getTempCurveList().isEmpty()) {
			this.composeOldCurves();
		}
	}

//  ****************************************************************************

	/**
	 * Composes the boundary of each closed face.
	 * @param face The face
	 */
	private void composeFaceBoundary(Face face) {
		LinkedList<HalfEdge> halfEdgesLoop = new LinkedList<HalfEdge>();
		Iterator<Loop> itr = face.getLoopList().iterator();

		while (itr.hasNext()) {
			Loop loop = itr.next();
			halfEdgesLoop = (LinkedList<HalfEdge>) loop.getHalfEdgeList();

			for (int j = 0; j < halfEdgesLoop.size(); j++) {
				Edge edge = halfEdgesLoop.get(j).getEdge();

				if (!edgesList.contains(edge)) {
					edgesList.add(edge);
					Point p1 = InquiryView.getPointTransformed(this.view, edge.getVStart().getCoords());
					Point p2 = InquiryView.getPointTransformed(this.view, edge.getVEnd().getCoords());

					Curve shapeCurve = edge.getShapeCurve();

					if (shapeCurve instanceof QuadraticCurve) {
						QuadraticCurve quadCurve = (QuadraticCurve) shapeCurve;
						Point pCrtl1 = InquiryView.getPointTransformed(this.view, quadCurve.getControlPoint());
						QuadCurveDraw draw = new QuadCurveDraw(p1, pCrtl1, p2, edge);
						if (view.getController().getSelection().contains(edge)) {
							draw.setSelected(true);
						}
						quadsDrawList.add(draw);
					} else if (shapeCurve instanceof CubicCurve) {
						CubicCurve cubicCurve = (CubicCurve) shapeCurve;
						Point pCrtl1 = InquiryView.getPointTransformed(this.view, cubicCurve.getControlPoint1());
						Point pCrtl2 = InquiryView.getPointTransformed(this.view, cubicCurve.getControlPoint2());
						CubicCurveDraw draw = new CubicCurveDraw(p1, pCrtl1, pCrtl2, p2, edge);
						if (view.getController().getSelection().contains(edge)) {
							draw.setSelected(true);
						}
						cubicsDrawList.add(draw);
					} else if (shapeCurve instanceof Circle) {
						Circle circleCurve = (Circle) shapeCurve;
						int np = circleCurve.getAuxiliarPoints().length;
						Point[] auxPoints = new Point[np];
						for (int i = 0; i < np; i++) {
							IPoint3d pCir = circleCurve.getAuxiliarPoints()[i];
							Point p = InquiryView.getPointTransformed(this.view, pCir);
							auxPoints[i] = p;
						}
						Point p0 = InquiryView.getPointTransformed(this.view, circleCurve.getCenter());
						CircleDraw draw = new CircleDraw(p0, p1, auxPoints, edge);
						if (view.getController().getSelection().contains(edge)) {
							draw.setSelected(true);
						}
						circleDrawList.add(draw);
					} else if (shapeCurve instanceof Arc) {
						Arc arcCurve = (Arc) shapeCurve;
						int np = arcCurve.getAuxiliarPoints().length;
						Point[] auxPoints = new Point[np];
						for (int i = 0; i < np; i++) {
							IPoint3d pCir = arcCurve.getAuxiliarPoints()[i];
							Point p = InquiryView.getPointTransformed(this.view, pCir);
							auxPoints[i] = p;
						}
						Point pc = InquiryView.getPointTransformed(this.view, arcCurve.getCenter());
						ArcDraw draw = new ArcDraw(pc, p1, p2, auxPoints, edge);
						if (view.getController().getSelection().contains(edge)) {
							draw.setSelected(true);
						}
						arcDrawList.add(draw);
					} else {
						LineDraw lnDraw = new LineDraw(edge.getVStart().getCoords(), edge.getVEnd().getCoords(), this.view, edge);
						lnDraw.setColor(this.edgeViewState.getColor());
						lnDraw.setWidth(1f);
						if (view.getController().getSelection().contains(edge)) {
							lnDraw.setSelected(true);
						}
						linesDrawList.add(lnDraw);
					}
				} // end of >> if (!edgesList.contains(edge))
			} // end of >> for
		} // end of >> While
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("PLANE")) {
			this.drawClosedFaces(g);
			this.drawFaceBondary(g);
			
		} else if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("COMB")) {
			this.drawClosedFaces(g);
			this.drawFaceBondary(g);
			this.drawOpenedFaces(g);
			
		} else {
			this.drawOpenedFaces(g);
		}

		if (!meshPrepModel.getTempCurveList().isEmpty()) {
			this.drawOldCurves(g);
		}
	}

// ****************************************************************************

	/** 
	 * Draws the closed faces.
	 * @param g The Graphics2D.
	 */
	private void drawClosedFaces(Graphics2D g) {
		Face face;

		ListIterator<Draw> fcs = closedFacesDrawList.listIterator();
		while (fcs.hasNext()) {
			AreaGPDraw areaDraw = (AreaGPDraw) fcs.next();
			face = (Face) areaDraw.getRepresents();

			areaDraw.setFaceColor(faceViewState.getColor());
			areaDraw.setFillColor(faceViewState.getColor());
			areaDraw.setLineWidth(edgeViewState.getWidth());

			if (faceViewState.getFillType() == "NONE") {
				areaDraw.setFillType((byte) 1);
				areaDraw.setLineWidth(3.0f);
			}
			if (faceViewState.getFillType() == "TRANSPARENT") {
				areaDraw.setFillType((byte) 2);
				areaDraw.setIntensity(faceViewState.getIntensity());
			}
			if (faceViewState.getFillType() == "OPAQUE") {
				areaDraw.setFillType((byte) 3);
			}

			areaDraw.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			areaDraw.draw(g);
			
			if (view.getController().getSelection().contains(face)) {
				areaDraw.setSelected(true);
			}
			
			if (this.faceViewState.isLabelOn()) {
				g.setColor(this.faceViewState.getLabelColor());
				StringDraw label = new StringDraw();
				label.setString(face.getId());
				label.setFontSize(faceViewState.getLabelSize());
				Point pc = FaceTools.getCenterFace(view, face, meshPrepModel);
				label.setCentre(pc);
				label.setLocation(pc);
				Draw drawLbl = label;
				drawLbl.draw(g);
			}
			
			if (this.faceViewState.isSectionIdOn()) {
				String crossSection = (String) face.getValue("CROSSSECTION");
				if (crossSection != null) {
					g.setColor(this.faceViewState.getLabelColor());	
					int h = faceViewState.getLabelSize();
					StringDraw label = new StringDraw();
					label.setString(crossSection);
					label.setFontSize(h);
					Point pc = FaceTools.getCenterFace(view, face, meshPrepModel);
					label.setCentre(new Point(pc.x, pc.y + h));
					label.setLocation(new Point(pc.x, pc.y + h));
					Draw drawLbl = label;
					drawLbl.draw(g);
				}
			}
		}
	}

// ****************************************************************************

	/** 
	 * Draws the face's boundary.
	 * @param g The Graphics2D.
	 */
	private void drawFaceBondary(Graphics2D g) {
		ListIterator<Draw> lns = linesDrawList.listIterator();
		while (lns.hasNext()) {
			LineDraw drawLine = (LineDraw) lns.next();
			drawLine.setColor(this.edgeViewState.getColor());
			drawLine.setWidth(this.edgeViewState.getWidth());
			drawLine.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			drawLine.draw(g);
			if (view.getController().getSelection().contains(drawLine.getRepresents())) {
				drawLine.setSelected(true);
			}
		}

		QuadCurveDraw drawQuad;
		ListIterator<Draw> qds = quadsDrawList.listIterator();
		while (qds.hasNext()) {
			drawQuad = (QuadCurveDraw) qds.next();
			drawQuad.setColor(this.edgeViewState.getColor());
			drawQuad.setWidth(this.edgeViewState.getWidth());
			drawQuad.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			drawQuad.draw(g);
			if (view.getController().getSelection().contains(drawQuad.getRepresents())) {
				drawQuad.setSelected(true);
			}
		}

		CubicCurveDraw drawCubic;
		ListIterator<Draw> cbs = cubicsDrawList.listIterator();
		while (cbs.hasNext()) {
			drawCubic = (CubicCurveDraw) cbs.next();
			drawCubic.setColor(this.edgeViewState.getColor());
			drawCubic.setWidth(this.edgeViewState.getWidth());
			drawCubic.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			drawCubic.draw(g);
			if (view.getController().getSelection().contains(drawCubic.getRepresents())) {
				drawCubic.setSelected(true);
			}
		}

		CircleDraw drawCircle;
		ListIterator<Draw> cir = circleDrawList.listIterator();
		while (cir.hasNext()) {
			drawCircle = (CircleDraw) cir.next();
			drawCircle.setColor(this.edgeViewState.getColor());
			drawCircle.setWidth(this.edgeViewState.getWidth());
			drawCircle.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			drawCircle.draw(g);
			if (view.getController().getSelection().contains(drawCircle.getRepresents())) {
				drawCircle.setSelected(true);
			}
		}

		ArcDraw drawArc;
		ListIterator<Draw> arc = arcDrawList.listIterator();
		while (arc.hasNext()) {
			drawArc = (ArcDraw) arc.next();
			drawArc.setColor(this.edgeViewState.getColor());
			drawArc.setWidth(this.edgeViewState.getWidth());
			drawArc.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			drawArc.draw(g);
			if (view.getController().getSelection().contains(drawArc.getRepresents())) {
				drawArc.setSelected(true);
			}
		}
	}

// ****************************************************************************

	/** 
	 * Draws the opened faces.
	 * @param g The Graphics2D.
	 */
	private void drawOpenedFaces(Graphics2D g) {
		Face face;

		ListIterator<Draw> fcs = openedFacesDrawList.listIterator();
		while (fcs.hasNext()) {
			AreaGPDraw areaDraw = (AreaGPDraw) fcs.next();
			face = (Face) areaDraw.getRepresents();

			if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("COMB")) {
				areaDraw.setFaceColor(faceViewState.getOpenFaceColor());
				areaDraw.setFillColor(faceViewState.getOpenFaceColor());
			} else {
				areaDraw.setFaceColor(edgeViewState.getColor());
				areaDraw.setFillColor(edgeViewState.getColor());
			}

			areaDraw.setLineWidth(edgeViewState.getWidth());
			areaDraw.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			areaDraw.draw(g);
			
			if (view.getController().getSelection().contains(face)) {
				areaDraw.setSelected(true);
			}
			
			Point pa = InquiryView.getPointTransformed(view, this.meshPrepModel.getDataStructure().getVerticesFace(face).getFirst().getCoords());
			Point pb = InquiryView.getPointTransformed(view, this.meshPrepModel.getDataStructure().getVerticesFace(face).getLast().getCoords());
			
			double angle = InquiryView.getAngleElem(pa, pb);

			if (this.faceViewState.isLabelOn()) {
				g.setColor(this.faceViewState.getLabelColor());
				int h = faceViewState.getLabelSize();
				StringDraw label = new StringDraw();
				label.setString(face.getId());
				label.setFontSize(h);
				
				double angRad = Math.toRadians(angle); // Math.abs(angle)
				int incrX = (int) (3 * Math.sin(angRad));
				int incrY = (int) (3 * Math.cos(angRad));

				Point pm = new Point((pa.x + pb.x) / 2, (pa.y + pb.y) / 2);
				Point pc = new Point(pm.x - incrX, pm.y - incrY);

				label.setAngle(Math.toRadians(angle));
				label.setCentre(pc);
				label.setLocation(pc);
				Draw drawLbl = label;
				drawLbl.draw(g);
			}
			
			if (this.faceViewState.isSectionIdOn()) {
				String crossSection = (String) face.getValue("CROSSSECTION");
				if (crossSection != null) {
					g.setColor(this.faceViewState.getLabelColor());	
					int h = faceViewState.getLabelSize();
					StringDraw label = new StringDraw();
					label.setString(crossSection);
					label.setFontSize(h);
					
					double angRad = Math.toRadians(angle); // Math.abs(angle)
					int incrX = (int) ((h + 2) * Math.sin(angRad));
					int incrY = (int) ((h + 2) * Math.cos(angRad));
	
					Point pm = new Point((pa.x + pb.x) / 2, (pa.y + pb.y) / 2);
					Point pc = new Point(pm.x + incrX, pm.y + incrY);
					
					label.setAngle(Math.toRadians(angle));
					label.setCentre(pc);
					label.setLocation(pc);
					Draw drawLbl = label;
					drawLbl.draw(g);
				}
			}
		}
	}
	
// ****************************************************************************

	/**
	 * Composes only the original curves that were in the edges before the
	 * divided command.
	 */
	private void composeOldCurves() {
		curveDrawList = new ArrayList<Draw>();
		Curve shapeCurve;

		ListIterator<Curve> itr = meshPrepModel.getTempCurveList().listIterator();
		while (itr.hasNext()) {
			shapeCurve = itr.next();

			if (shapeCurve instanceof QuadraticCurve) {
				QuadraticCurve quadCurve = (QuadraticCurve) shapeCurve;
				Point p1 = InquiryView.getPointTransformed(this.view, quadCurve.getPIni());
				Point pCrtl1 = InquiryView.getPointTransformed(this.view, quadCurve.getControlPoint());
				Point p2 = InquiryView.getPointTransformed(this.view, quadCurve.getPEnd());
				curveDrawList.add(new QuadCurveDraw(p1, pCrtl1, p2, shapeCurve));
			
			} else if (shapeCurve instanceof CubicCurve) {
				CubicCurve cubicCurve = (CubicCurve) shapeCurve;
				Point p1 = InquiryView.getPointTransformed(this.view, cubicCurve.getPIni());
				Point pCrtl1 = InquiryView.getPointTransformed(this.view, cubicCurve.getControlPoint1());
				Point pCrtl2 = InquiryView.getPointTransformed(this.view, cubicCurve.getControlPoint2());
				Point p2 = InquiryView.getPointTransformed(this.view, cubicCurve.getPEnd());
				curveDrawList.add(new CubicCurveDraw(p1, pCrtl1, pCrtl2, p2, shapeCurve));
			
			} else if (shapeCurve instanceof Circle) {
				Circle circleCurve = (Circle) shapeCurve;
				int np = circleCurve.getAuxiliarPoints().length;
				Point[] auxPoints = new Point[np];
				for (int i = 0; i < np; i++) {
					IPoint3d pCir = circleCurve.getAuxiliarPoints()[i];
					Point p = InquiryView.getPointTransformed(this.view, pCir);
					auxPoints[i] = p;
				}
				Point p0 = InquiryView.getPointTransformed(this.view, circleCurve.getCenter());
				Point p1 = InquiryView.getPointTransformed(this.view, circleCurve.getPStart());
				curveDrawList.add(new CircleDraw(p0, p1, auxPoints, shapeCurve));
			
			} else if (shapeCurve instanceof Arc) {
				Arc arcCurve = (Arc) shapeCurve;
				int np = arcCurve.getAuxiliarPoints().length;
				Point[] auxPoints = new Point[np];
				for (int i = 0; i < np; i++) {
					IPoint3d pCir = arcCurve.getAuxiliarPoints()[i];
					Point p = InquiryView.getPointTransformed(this.view, pCir);
					auxPoints[i] = p;
				}
				Point pc = InquiryView.getPointTransformed(this.view, arcCurve.getCenter());
				Point p1 = InquiryView.getPointTransformed(this.view, arcCurve.getStart());
				Point p2 = InquiryView.getPointTransformed(this.view, arcCurve.getEnd());
				curveDrawList.add(new ArcDraw(pc, p1, p2, auxPoints, shapeCurve));
			}
		}
	}

// ****************************************************************************

	/** 
	 * Draw the old curves.
	 * @param g The Graphics2D
	 */
	private void drawOldCurves(Graphics2D g) {

		// Draw the QuadCurves
		ListIterator<Draw> itr = curveDrawList.listIterator();
		while (itr.hasNext()) {
			Draw curveDraw = itr.next();
			Color color = Color.LIGHT_GRAY;
			float width = 0.70f;

			if (curveDraw instanceof QuadCurveDraw) {
				QuadCurveDraw cdr = (QuadCurveDraw) curveDraw;
				cdr.setColor(color);
				cdr.setWidth(width);
				cdr.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
				cdr.draw(g);
			
			} else if (curveDraw instanceof CubicCurveDraw) {
				CubicCurveDraw cdr = (CubicCurveDraw) curveDraw;
				cdr.setColor(color);
				cdr.setWidth(width);
				cdr.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
				cdr.draw(g);
			
			} else if (curveDraw instanceof CircleDraw) {
				CircleDraw cdr = (CircleDraw) curveDraw;
				cdr.setColor(color);
				cdr.setWidth(width);
				cdr.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
				cdr.draw(g);
			
			} else if (curveDraw instanceof ArcDraw) {
				ArcDraw cdr = (ArcDraw) curveDraw;
				cdr.setColor(color);
				cdr.setWidth(width);
				cdr.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
				cdr.draw(g);
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void select(Point p) {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;
		int index;

		if (edgeViewState.isSelectable()) {
			ListIterator<Draw> fcs = openedFacesDrawList.listIterator();
			while (fcs.hasNext()) {
				draw = fcs.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
		} // selection open faces

		if (faceViewState.isSelectable()) {
			ListIterator<Draw> fcs = closedFacesDrawList.listIterator();
			while (fcs.hasNext()) {
				draw = fcs.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
		}

		if (faceViewState.isBoundarySelectable()) {
			ListIterator<Draw> lns = linesDrawList.listIterator();
			while (lns.hasNext()) {
				draw = lns.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
			ListIterator<Draw> qds = quadsDrawList.listIterator();
			while (qds.hasNext()) {
				draw = qds.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}

			ListIterator<Draw> cbs = cubicsDrawList.listIterator();
			while (cbs.hasNext()) {
				draw = cbs.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}

			ListIterator<Draw> cir = circleDrawList.listIterator();
			while (cir.hasNext()) {
				draw = cir.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}

			ListIterator<Draw> arc = arcDrawList.listIterator();
			while (arc.hasNext()) {
				draw = arc.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}

		} // selection closed faces
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void selectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;

		ListIterator<Draw> ofcs = openedFacesDrawList.listIterator();
		while (ofcs.hasNext()) {
			draw = ofcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}

		ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
		while (cfcs.hasNext()) {
			draw = cfcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
	}

// ****************************************************************************

	/**
	 * Selects all open faces (framed elements).
	 */
	public void selectAllOpendedFaces() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;

		ListIterator<Draw> ofcs = openedFacesDrawList.listIterator();
		while (ofcs.hasNext()) {
			draw = ofcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
	}

//  ****************************************************************************

	/**
	 * Selects all closed faces (plane elements).
	 */
	public void selectAllClosedFaces() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;

		ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
		while (cfcs.hasNext()) {
			draw = cfcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void deSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;

		ListIterator<Draw> ofcs = openedFacesDrawList.listIterator();
		while (ofcs.hasNext()) {
			draw = ofcs.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
		while (cfcs.hasNext()) {
			draw = cfcs.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> lns = linesDrawList.listIterator();
		while (lns.hasNext()) {
			draw = lns.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> qds = quadsDrawList.listIterator();
		while (qds.hasNext()) {
			draw = qds.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> cbs = cubicsDrawList.listIterator();
		while (cbs.hasNext()) {
			draw = cbs.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> cir = circleDrawList.listIterator();
		while (cir.hasNext()) {
			draw = cir.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> arc = arcDrawList.listIterator();
		while (arc.hasNext()) {
			draw = arc.next();
			draw.setSelected(false);
		}

		selections.clear();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return ElementsComposer.ELEMENTS_COMPOSER;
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

	/**
	 * @return the facesDrawList
	 */
	public ArrayList<Draw> getFacesDrawList() {
		return facesDrawList;
	}
	
	/**
	 * @return the linesDrawList
	 */
	public ArrayList<Draw> getLinesDrawList() {
		return linesDrawList;
	}	

	/**
	 * @return the closedFacesDrawList
	 */
	public ArrayList<Draw> getClosedFacesDrawList() {
		return closedFacesDrawList;
	}

	/**
	 * @return the openFacesDrawList
	 */
	public ArrayList<Draw> getOpenFacesDrawList() {
		return openedFacesDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return faceViewState;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.faceViewState = (FaceVisualizable) visualizable;

	}

// ****************************************************************************
}
