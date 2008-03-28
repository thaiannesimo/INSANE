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
package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * This class contains static methods used to inquiry the view.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/05/2007
 * @version 20/12/2007
 */
public class InquiryView {

// ****************************************************************************

	/**
	 * Returns a string with the vertex coordinates.
	 * @param v The vertex.
	 * @param bundle The current ResourceBundle.
	 * @return strP3d.
	 */
	public static String getVertexInfo(Vertex v, ResourceBundle bundle) {
		String strP3d = bundle.getString("cmdInquiry_msg1") + v.getId() + " ( " + v.getCoords().getX() + " , " + v.getCoords().getY() + " , " + v.getCoords().getZ() + " )";
		return strP3d;
	}

// ****************************************************************************

	/**
	 * Returns a string with the coordinates of a 3d point.
	 * @param p3d  A 3d point.
	 * @return strP3d.
	 */
	public static String getCoordsStr(IPoint3d p3d) {
		String strP3d = "(" + p3d.getX() + " , " + p3d.getY() + " , " + p3d.getZ() + ")";
		return strP3d;
	}

// ****************************************************************************

	/**
	 * Returns a string with the edge's vertex coordinates.
	 * @param edge The edge.
	 * @param bundle The current ResourceBundle.
	 * @return strEdge
	 */
	public static String getEdgeInfo(Edge edge, ResourceBundle bundle) {
		String vS, vF;
		String strEdge = "";
		String details = "";
		double length;

		Vertex v1 = edge.getVStart();
		Vertex v2 = edge.getVEnd();
		vS = InquiryView.getVertexInfo(v1, bundle);
		vF = InquiryView.getVertexInfo(v2, bundle);

		if (edge.getShapeCurve() instanceof QuadraticCurve) {

			details = bundle.getString("cmdInquiry_msg10");

		} else if (edge.getShapeCurve() instanceof CubicCurve) {

			details = bundle.getString("cmdInquiry_msg11");

		} else if (edge.getShapeCurve() instanceof Arc) {
			Arc arcCurve = (Arc) edge.getShapeCurve();
			details = bundle.getString("cmdInquiry_msg13") + bundle.getString("cmdInquiry_msg15") + InquiryView.getCoordsStr(arcCurve.getCenter()) + bundle.getString("cmdInquiry_msg7")
					+ arcCurve.getRadius() + bundle.getString("cmdInquiry_msg8") + arcCurve.getAngStart() + bundle.getString("cmdInquiry_msg9") + (arcCurve.getAngStart() + arcCurve.getAngArc());

		} else if (edge.getShapeCurve() instanceof Circle) {
			Circle circle = (Circle) edge.getShapeCurve();
			details = bundle.getString("cmdInquiry_msg12") + bundle.getString("cmdInquiry_msg15") + InquiryView.getCoordsStr(circle.getCenter()) + bundle.getString("cmdInquiry_msg7")
					+ circle.getRadius();

		} else {
			length = v1.getCoords().distance(v2.getCoords());
			details = bundle.getString("cmdInquiry_msg14") + bundle.getString("cmdInquiry_msg4") + length;

		}
		strEdge = bundle.getString("cmdInquiry_msg2") + edge.getId() + " [  " + vS + "  ,  " + vF + "  ]   " + details;

		return strEdge;
	}

// ****************************************************************************

	/**
	 * Returns a string with the face information.
	 * @param face The face selected.
	 * @param dataStructure The HalfEdgeDataStructure.
	 * @param bundle The bundle.
	 * @return message.
	 */
	@SuppressWarnings("unchecked")
	public static String getFaceInfo(Face face, HalfEdgeDataStructure dataStructure, ResourceBundle bundle) {
		LinkedList<HalfEdge> heList = dataStructure.getHalfEdges(face);

		String msg = face.getId();

		ArrayList<String> incidence = new ArrayList<String>();
		
		if (face.getValues().containsKey("INCIDENCE")) {
			incidence = (ArrayList<String>) face.getValue("INCIDENCE");
			
			int nVertex = 0;
			String faceType = (String) face.getValue("FACETYPE");
			if (faceType.equalsIgnoreCase("L2")) {
				nVertex = 2;
			} else if (faceType.equalsIgnoreCase("L3")) {
				nVertex = 3;
			} else if (faceType.equalsIgnoreCase("L4")) {
				nVertex = 4;
			} else {
				nVertex = incidence.size();
			}
			
			msg += "  [  ";
			for (int j = 0; j < nVertex; j++) {
				if (j >= heList.size()) {
					msg += " |  ";
				}
				msg += "v" + incidence.get(j) + "  ";
			}
			msg += "]";
			msg += "   Shape: " + (String) face.getValue("SHAPE");
		} else {
			HalfEdge he;
			LinkedList<Loop> loopList = face.getLoopList();

			for (int i = 0; i < loopList.size(); i++) {
				msg += "  [  ";
				for (int j = 0; j < heList.size(); j++) {
					he = heList.get(j);
					msg += "e" + he.getEdge().getId() + "  ";
				}
				msg += " |  ";
				for (int j = 0; j < heList.size(); j++) {
					he = heList.get(j);
					msg += "v" + he.getVertex().getId() + "  ";
				}
				msg += "]";
			}
			msg += "   Shape: " + (String) face.getValue("SHAPE");
		}
		return msg;
	}

// ****************************************************************************

	/**
	 * Returns a string with the face information.
	 * @param boundary The boundary to be investigate.
	 * @param bundle the current ResourceBundle.
	 * @return msg A message with information about the boundary.
	 */
	public static String getBondaryInfo(Boundary boundary, ResourceBundle bundle) {

		int nPoints = boundary.getVertexBoundary().size();
		String msg = "This boundary has " + nPoints + " vertex: | ";

		ArrayList<Vertex> vertexBondary = boundary.getVertexBoundary();

		for (int i = 0; i < vertexBondary.size(); i++) {
			msg += vertexBondary.get(i).getId() + " | ";
		}
		return msg;
	}

// ****************************************************************************

	/**
	 * Transform a point 3d with the current transformation and returns a point
	 * in the view.
	 * @param view The view.
	 * @param p3d A 3d point.
	 * @return point The 2d point transformed.
	 */
	public static Point getPointTransformed(IView view, IPoint3d p3d) {
		double x, y;
		DrawingArea da = view.getDrawingArea();
		IMatrix matPt = new IMatrix(1, 4);

		IMatrix matTransf = ((PrepViewState) view.getViewState()).getGeoTransform().getMatrix();

		matPt.setElement(0, 0, p3d.getX());
		matPt.setElement(0, 1, p3d.getY());
		matPt.setElement(0, 2, p3d.getZ());
		matPt.setElement(0, 3, 1);
		matPt.mul(matTransf);
		x = matPt.getElement(0, 0);
		y = matPt.getElement(0, 1);
		return da.getViewPoint(x, y);
	}

//  ****************************************************************************

	/**
	 * Transform a Point3d with the current transformation.
	 * @param view The view.
	 * @param p3d A 3d point.
	 * @return IPoint3d The 3d point transformed.
	 */
	public static IPoint3d getPoint3dTransformed(IView view, IPoint3d p3d) {
		double x, y, z;
		IMatrix matPt = new IMatrix(1, 4);

		IMatrix matTransf = ((PrepViewState) view.getViewState()).getGeoTransform().getMatrix();

		matPt.setElement(0, 0, p3d.getX());
		matPt.setElement(0, 1, p3d.getY());
		matPt.setElement(0, 2, p3d.getZ());
		matPt.setElement(0, 3, 1);
		matPt.mul(matTransf);
		x = matPt.getElement(0, 0);
		y = matPt.getElement(0, 1);
		z = matPt.getElement(0, 2);

		return new IPoint3d(x, y, z);
	}
//  ****************************************************************************
	
//  ****************************************************************************
	
	/**
	 * Returns the angle of the framed element.
	 * @param p1 The first point 
	 * @param p2 The second point
	 * @return angle The angle of the element.
	 */
	public static double getAngleElem(Point p1, Point p2) {
		double angle = 0;
		double deltaX = p2.x - p1.x;
		double deltaY = p2.y - p1.y;
		
		if ((deltaX == 0) && (deltaY != 0)) {
			angle = 90.0;
			//System.out.println("(deltaX == 0) && (deltaY != 0)  Angle= " + angle);
		}
		if ((deltaX != 0) && (deltaY == 0)) {
			angle = 0.0;
			//System.out.println("(deltaX != 0) && (deltaY == 0)  Angle= " + angle);
		}
		if ((deltaX > 0) && (deltaY < 0)) {
			angle = -1 * Math.toDegrees(Math.atan(deltaY / deltaX));
			//System.out.println("(deltaX > 0) && (deltaY < 0)  Angle= " + angle);
		}
		if ((deltaX < 0) && (deltaY > 0)) {
			angle = -1 * Math.toDegrees(Math.atan(deltaY / deltaX));
			//System.out.println("(deltaX < 0) && (deltaY > 0)  Angle= " + angle);
		}
		if ((deltaX < 0) && (deltaY < 0)) {
			double mult = 1;
			if (p2.y < p1.y) {
				mult = -1;
			}
			angle = mult * Math.toDegrees(Math.atan(deltaY / deltaX));
			//System.out.println("(deltaX < 0) && (deltaY < 0)  Angle= " + angle);
		}
		if ((deltaX > 0) && (deltaY > 0)) {
			double mult = 1;
			if (p2.y > p1.y) {
				mult = -1;
			}
			angle = mult * Math.toDegrees(Math.atan(deltaY / deltaX));
			//System.out.println("(deltaX > 0) && (deltaY > 0)  Angle= " + angle);
		}
		
		return angle;
	}
	
//  ****************************************************************************
}
