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
package br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar;

import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * This class contains static methods used to generate faces.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/05/2007
 * @version 20/12/2007
 */
public class FaceTools {

// ****************************************************************************

	/**
	 * Returns the half edges that will be form the face.
	 * @param edgeList a list of face's edges.
	 * @return heList
	 */
	public static LinkedList<HalfEdge> getHalfEdgesToFace(ArrayList<Edge> edgeList) {
		
		// ----------------------------------------------------------------------
		// Step 1: put in order the edgeList.
		ArrayList<Edge> edgeSortedList = new ArrayList<Edge>();
		ArrayList<Vertex> vertexList = new ArrayList<Vertex>();

		Vertex vLast = edgeList.get(0).getVStart();
		vertexList.add(vLast);

		int maxLoop = edgeList.size();

		for (int i = 0; i < maxLoop; i++) {
			for (int j = 0; j < edgeList.size(); j++) {
				Edge ed = edgeList.get(j);

				if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast))) {
					if (ed.getVStart().equals(vLast)) {
						vLast = ed.getVEnd();
					} else {
						vLast = ed.getVStart();
					}
					if (!edgeSortedList.contains(ed)) {
						edgeSortedList.add(ed);
					}
					if (!vertexList.contains(vLast)) {
						vertexList.add(vLast);
					}
				}
			}
			if (edgeSortedList.size() == edgeList.size()) {
				maxLoop = i + 1;
			}
		}

		if (vertexList.size() < edgeList.size() + 1) {
			vertexList.add(vertexList.get(0));
		}

		// ----------------------------------------------------------------------
		// Step 2: make the half-edge list.
		HalfEdge heL, heR;
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> heListTemp = new LinkedList<HalfEdge>();
		Vertex vI, vF;
		Edge edge;
		Vertex v1, v2, v3;
		double deter;

		v1 = vertexList.get(0);
		v2 = vertexList.get(1);
		v3 = vertexList.get(2);

		deter = ComputationalGeometry.crossProductAtVectorPlane(v1, v2, v3);

		for (int i = 0; i < vertexList.size() - 1; i++) {
			vI = vertexList.get(i);
			vF = vertexList.get(i + 1);
			for (int j = 0; j < edgeSortedList.size(); j++) {
				edge = edgeSortedList.get(j);
				heL = edge.getLeftHalfEdge();
				heR = edge.getRightHalfEdge();

				if (edge.getVStart().equals(vI) && edge.getVEnd().equals(vF) || edge.getVStart().equals(vF) && edge.getVEnd().equals(vI)) {
					if (deter >= 0) {
						if (heL.getVertex().equals(vI)) {
							heListTemp.add(heL);
						} else {
							heListTemp.add(heR);
						}
					} else {
						if (heL.getVertex().equals(vI)) {
							heListTemp.add(heR);
						} else {
							heListTemp.add(heL);
						}
					}
				}
			} // end for j
		} // end for i

		 //System.out.println("--------------------------------------------------");
		 //System.out.print("Face created. ");
		if (deter >= 0) {
			 //System.out.println("Deter >= 0 ");
			heList = heListTemp;
		} else {
			 //System.out.println("Deter < 0 ");
			Iterator<HalfEdge> itr = heListTemp.descendingIterator();
			while (itr.hasNext()) {
				heList.add(itr.next());
			}
		}

//	 System.out.print("Half-Edges: ");
//	 for (int i = 0; i < heList.size(); i++) {
//		 System.out.print(" | " + heList.get(i).getId() + "(" 
//				 + heList.get(i).getVertex().getId() + ")");
//	 }
//	 System.out.println();

		return heList;
	}

// ****************************************************************************

	/**
	 * Return the point of the face's center.
	 * @param view The view
	 * @param face The face
	 * @param model The PrepModel
	 * @return centerFace
	 */
	public static Point getCenterFace(IView view, Face face, PrepModel model) {
		Point centerFace = null;
		Loop loop = new Loop();
		loop = face.getLoopList().get(0);
		DrawingArea da = view.getDrawingArea();
		GeometricTransformation transform = ((PrepViewState) view.getViewState()).getGeoTransform();

		if (model.getDataStructure().getHalfEdges(face).size() > 1) {
			LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
			verticesList = model.getDataStructure().getVertexFromLoop(loop);
			double x = 0;
			double y = 0;
			double z = 0;
			for (int i = 0; i < verticesList.size(); i++) {
				IMatrix matPt = new IMatrix(4, 4);
				IMatrix matTransf = transform.getMatrix();
				matPt.setElement(0, 0, (verticesList.get(i)).getCoords().getX());
				matPt.setElement(0, 1, (verticesList.get(i)).getCoords().getY());
				matPt.setElement(0, 2, (verticesList.get(i)).getCoords().getZ());
				matPt.setElement(0, 3, 1);
				matPt.mul(matTransf);
				x += matPt.getElement(0, 0);
				y += matPt.getElement(0, 1);
				z += matPt.getElement(0, 2);
			}

			centerFace = da.getViewPoint(x / verticesList.size(), y / verticesList.size());
		} else {
			Edge edge = model.getDataStructure().getEdges(face).get(0);
			Point pc = InquiryView.getPointTransformed(view, ((Circle) edge.getShapeCurve()).getCenter());
			centerFace = pc;
		}

		return centerFace;
	}

// ****************************************************************************

	/**
	 * Returns the list of polygons of a face.
	 * @param view The view
	 * @param face The face
	 * @param mdl The PrepModel
	 * @return polygonList
	 */
	public static ArrayList<Polygon> getFacePolygons(IView view, Face face, PrepModel mdl) {
		ArrayList<Polygon> polygonList = new ArrayList<Polygon>();
		LinkedList<Vertex> verticesLoop;
		Point p;
		Vertex v;
		Loop loop;
		Polygon shape;
		PrepModel model = mdl;

		Iterator<Loop> itr1 = face.getLoopList().iterator();
		while (itr1.hasNext()) {
			loop = new Loop();
			loop = itr1.next();

			Vertex vi = loop.getHalfEdgeList().get(0).getVertex();
			Vertex vf = loop.getHalfEdgeList().get(1).getVertex();
			
			// Verifying if the edge represents a circle (vi = vf).
			if (vi.equals(vf)) {
				Edge edge = loop.getHalfEdgeList().get(0).getEdge();
				Point pc = InquiryView.getPointTransformed(view, ((Circle) edge.getShapeCurve()).getCenter());
				Point ps = InquiryView.getPointTransformed(view, ((Circle) edge.getShapeCurve()).getPStart());

				int w = Math.abs(ps.x - pc.x) * 2;
				int h = w;

				shape = new Polygon();
				shape.addPoint(pc.x - w / 2, pc.y - h / 2);
				shape.addPoint(pc.x - w / 2, pc.y + h / 2);
				shape.addPoint(pc.x + w / 2, pc.y + h / 2);
				shape.addPoint(pc.x + w / 2, pc.y - h / 2);

				polygonList.add(shape);
			} else {
				shape = new Polygon();
				verticesLoop = model.getDataStructure().getVertexFromLoop(loop);
				for (int j = 0; j < verticesLoop.size(); j++) {
					v = verticesLoop.get(j);
					p = InquiryView.getPointTransformed(view, v.getCoords());
					shape.addPoint(p.x, p.y);
				}
				polygonList.add(shape);
			}
		}

		return polygonList;
	}

// ****************************************************************************

	/**
	 * Returns the list of paths that forms a face.
	 * @param view The view
	 * @param face The face
	 * @return pathsList
	 */
	public static ArrayList<GeneralPath> getFacePaths(IView view, Face face) {
		ArrayList<GeneralPath> pathsList = new ArrayList<GeneralPath>();
		LinkedList<HalfEdge> halfEdgesLoop;

		Loop loop;
		Edge edge;
		GeneralPath gPath;
		int heNext;

		Iterator<Loop> itr1 = face.getLoopList().iterator();
		while (itr1.hasNext()) {
			loop = itr1.next();
			halfEdgesLoop = new LinkedList<HalfEdge>();
			halfEdgesLoop = (LinkedList<HalfEdge>) loop.getHalfEdgeList();

			Point p0 = InquiryView.getPointTransformed(view, halfEdgesLoop.get(0).getVertex().getCoords());

			gPath = new GeneralPath();
			gPath.moveTo(p0.x, p0.y);

			for (int j = 0; j < halfEdgesLoop.size(); j++) {
				edge = halfEdgesLoop.get(j).getEdge();

				if (j == halfEdgesLoop.size() - 1) {
					heNext = 0;
				} else {
					heNext = j + 1;
				}
				Vertex nextV = halfEdgesLoop.get(heNext).getVertex();

				if (edge.getShapeCurve() instanceof QuadraticCurve) {
					QuadraticCurve curve = (QuadraticCurve) edge.getShapeCurve();
					Point p1 = InquiryView.getPointTransformed(view, curve.getControlPoint());
					Point p2 = InquiryView.getPointTransformed(view, nextV.getCoords());
					gPath.quadTo(p1.x, p1.y, p2.x, p2.y);
				} else if (edge.getShapeCurve() instanceof CubicCurve) {
					CubicCurve curve = (CubicCurve) edge.getShapeCurve();
					Point p1 = InquiryView.getPointTransformed(view, curve.getControlPoint1());
					Point p2 = InquiryView.getPointTransformed(view, curve.getControlPoint2());
					Point p3 = InquiryView.getPointTransformed(view, nextV.getCoords());

					if (nextV.equals(edge.getRightHalfEdge().getVertex())) {
						gPath.curveTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y);
					} else {
						gPath.curveTo(p2.x, p2.y, p1.x, p1.y, p3.x, p3.y);
					}
				} else if (edge.getShapeCurve() instanceof Arc) {
					Arc arcCurve = (Arc) edge.getShapeCurve();
					int np = arcCurve.getAuxiliarPoints().length;
					Point[] auxPoints = new Point[np];
					for (int i = 0; i < np; i++) {
						IPoint3d pCir = arcCurve.getAuxiliarPoints()[i];
						Point p = InquiryView.getPointTransformed(view, pCir);
						auxPoints[i] = p;
					}
					Vertex vIni = halfEdgesLoop.get(j).getVertex();
					if (vIni.equals(edge.getLeftHalfEdge().getVertex())) {
						gPath.lineTo(auxPoints[0].x, auxPoints[0].y);
						for (int i = 0; i < np; i++) {
							if (i != np - 1) {
								gPath.lineTo(auxPoints[i + 1].x, auxPoints[i + 1].y);
							}
						}
					} else {
						gPath.lineTo(auxPoints[np - 1].x, auxPoints[np - 1].y);
						for (int i = np - 1; i > 0; i--) {
							gPath.lineTo(auxPoints[i - 1].x, auxPoints[i - 1].y);
						}
						Point ps = InquiryView.getPointTransformed(view, arcCurve.getStart());
						gPath.lineTo(ps.x, ps.y);
					}
				} else if (edge.getShapeCurve() instanceof Circle) {
					Circle circle = (Circle) edge.getShapeCurve();
					int np = circle.getAuxiliarPoints().length;
					Point[] auxPoints = new Point[np];
					for (int i = 0; i < np; i++) {
						IPoint3d pCir = circle.getAuxiliarPoints()[i];
						Point p = InquiryView.getPointTransformed(view, pCir);
						auxPoints[i] = p;
					}
					gPath.lineTo(auxPoints[0].x, auxPoints[0].y);

					for (int i = 0; i < np; i++) {
						if (i != np - 1) {
							gPath.lineTo(auxPoints[i + 1].x, auxPoints[i + 1].y);
						} else {
							gPath.closePath();
						}
					}
				} else {
					Point p2 = InquiryView.getPointTransformed(view, nextV.getCoords());
					gPath.lineTo(p2.x, p2.y);
				}
			}
			pathsList.add(gPath);
		}

		return pathsList;
	}

// ****************************************************************************
	
	
	/**
	 * Returns the plane of the element.
	 * @param pc The center point.
	 * @param p1 The another point
	 * @return plane
	 */
	public static String getPlane(IPoint3d pc, IPoint3d p1) {
		
		
		double deltaX = Math.abs(pc.getX() - p1.getX());
		double deltaY = Math.abs(pc.getY() - p1.getY());
		double deltaZ = Math.abs(pc.getZ() - p1.getZ());
		
		String plane = null;
		if (deltaZ == 0) { // XY plane
			plane = "XY";
		} else if (deltaY == 0) { // XZ plane
			plane = "XZ";
		} else if (deltaX == 0) { // YZ plane
			plane = "YZ";
		}	
		return plane;
	}

// ****************************************************************************
}
