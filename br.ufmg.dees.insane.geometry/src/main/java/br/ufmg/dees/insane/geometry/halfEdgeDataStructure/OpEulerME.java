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

package br.ufmg.dees.insane.geometry.halfEdgeDataStructure;

import java.util.ListIterator;

import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This class represents the Euler operator MEV (Make Edge, Vertex).
 * @author Ferreira, Reginaldo
 * @since 14/02/2007
 * @version 11/09/2007
 */
public class OpEulerME {

	private final HalfEdgeDataStructure dataStructure;
	private Edge newEdge;
	private HalfEdge leftHe, rightHe;
	private Edge edgeToReturn;
	private Boolean isNewEdge;

	/** 
	 * This operator adds a new edge and a new vertex in the model.
	 * @param mdlHE the half-edge data structure of the model.
	 */
	public OpEulerME(HalfEdgeDataStructure mdlHE) {
		this.dataStructure = mdlHE;
	}

	/** 
	 * Make an new edge using two vertex that already exist. 
	 * @param v1 The first vertex.
	 * @param v2  The second vertex
	 * @return The new edge.
	 */
	public Edge makeEdge(Vertex v1, Vertex v2) {
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);

		if (this.contains(newEdge)) {
			isNewEdge = false;
		} else {
			// Make the half-edges
			leftHe = new HalfEdge(v1, newEdge);
			leftHe.setId("he" + newEdge.getId() + "L");
			rightHe = new HalfEdge(v2, newEdge);
			rightHe.setId("he" + newEdge.getId() + "R");

			// Set the half-edges to the edge.
			newEdge.setLeftHalfEdge(leftHe);
			newEdge.setRightHalfEdge(rightHe);

			isNewEdge = true;
			edgeToReturn = newEdge;
			dataStructure.addEdgeInPSList(newEdge);
		}

		return this.edgeToReturn;
	}

	/** 
	 * Make an new edge using two vertex that already exist. 
	 * @return edgeToReturn: the new edge or one that already exist.
	 * @param v1 The first vertex
	 * @param v2 The second vertex
	 * @param curve The curve
	 */
	public Edge makeEdge(Vertex v1, Vertex v2, Curve curve) {
		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);
		newEdge.setShapeCurve(curve);

		if (this.contains(newEdge)) {
			isNewEdge = false;
		} else {
			// Make the half-edges
			leftHe = new HalfEdge(v1, newEdge);
			leftHe.setId("he" + newEdge.getId() + "L");
			rightHe = new HalfEdge(v2, newEdge);
			rightHe.setId("he" + newEdge.getId() + "R");

			// Set the half-edges to the edge.
			newEdge.setLeftHalfEdge(leftHe);
			newEdge.setRightHalfEdge(rightHe);

			isNewEdge = true;
			edgeToReturn = newEdge;
			dataStructure.addEdgeInPSList(newEdge);
		}

		return this.edgeToReturn;
	}

	/** 
	 * Make an new edge using one vertex that already exist and a new point. 
	 * @param v1 The first vertex.
	 * @param p3d A new point
	 * @return The new edge
	 */
	public Edge makeEdge(Vertex v1, IPoint3d p3d) {
		// Make the end vertex
		Vertex v2 = new Vertex("", p3d);

		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);

		if (this.contains(newEdge)) {
			isNewEdge = false;
		} else {
			// Make the half-edges
			leftHe = new HalfEdge(v1, newEdge);
			leftHe.setId("he" + newEdge.getId() + "L");
			rightHe = new HalfEdge(v2, newEdge);
			rightHe.setId("he" + newEdge.getId() + "R");

			// Set the half-edges to the edge.
			newEdge.setLeftHalfEdge(leftHe);
			newEdge.setRightHalfEdge(rightHe);

			isNewEdge = true;
			edgeToReturn = newEdge;
			dataStructure.addEdgeInPSList(newEdge);
		}

		return this.edgeToReturn;

	}

	/** 
	 * Make a new edge and two new vertex using 3d points. 
	 * @param p3dStart The initial point.
	 * @param p3dEnd The end point.
	 * @return The new Edge
	 */
	public Edge makeEdge(IPoint3d p3dStart, IPoint3d p3dEnd) {
		// Make the vertex.
		Vertex v1 = new Vertex("", p3dStart);
		Vertex v2 = new Vertex("", p3dEnd);

		// Make the edge
		newEdge = new Edge();
		newEdge.setId("" + (dataStructure.getNumberOfEdge() + 1));
		newEdge.setVStart(v1);
		newEdge.setVEnd(v2);

		if (this.contains(newEdge)) {
			isNewEdge = false;
		} else {
			// Make the half-edges
			leftHe = new HalfEdge(v1, newEdge);
			leftHe.setId("he" + newEdge.getId() + "L");
			rightHe = new HalfEdge(v2, newEdge);
			rightHe.setId("he" + newEdge.getId() + "R");

			// Set the half-edges to the edge.
			newEdge.setLeftHalfEdge(leftHe);
			newEdge.setRightHalfEdge(rightHe);

			isNewEdge = true;
			edgeToReturn = newEdge;
			dataStructure.addEdgeInPSList(newEdge);
		}

		return this.edgeToReturn;
	}

	/**
	 * Adds a edge to the Planar Subdivision. 
	 * @param edge The edge
	 */
	public void addEdge(Edge edge) {
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		if (!plnSub.getEdgeList().contains(edge)) {
			dataStructure.addEdgeInPSList(edge);
		}
	}

	/** 
	 * Verify if the model already contains one edge. 
	 * @param newEdge The new edge
	 * @return true or false
	 */
	private boolean contains(Edge newEdge) {
		Edge edgeMdl;
		Curve shapeCurveMdl, shapeCurveNewEdge;
		Boolean equalsCtrlPt;

		shapeCurveNewEdge = newEdge.getShapeCurve();

		IPoint3d p1n, p2n, p1e, p2e;
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		ListIterator<Edge> itr = plnSub.getEdgeList().listIterator();
		while (itr.hasNext()) {
			equalsCtrlPt = false;

			edgeMdl = itr.next();

			p1e = edgeMdl.getVStart().getCoords();
			p2e = edgeMdl.getVEnd().getCoords();

			p1n = newEdge.getVStart().getCoords();
			p2n = newEdge.getVEnd().getCoords();

			shapeCurveMdl = edgeMdl.getShapeCurve();

			if ((shapeCurveNewEdge instanceof QuadraticCurve) && (shapeCurveMdl instanceof QuadraticCurve)) {
				IPoint3d ctrl1N = ((QuadraticCurve) newEdge.getShapeCurve()).getControlPoint();
				IPoint3d ctrl1E = ((QuadraticCurve) shapeCurveMdl).getControlPoint();

				if ((ctrl1N.getX() == ctrl1E.getX()) && (ctrl1N.getY() == ctrl1E.getY()) && (ctrl1N.getZ() == ctrl1E.getZ())) {
					equalsCtrlPt = true;
				} else {
					equalsCtrlPt = false;
				}
			}

			if ((shapeCurveNewEdge instanceof CubicCurve) && (shapeCurveMdl instanceof CubicCurve)) {
				IPoint3d ctrl1N = ((CubicCurve) newEdge.getShapeCurve()).getControlPoint1();
				IPoint3d ctrl2N = ((CubicCurve) newEdge.getShapeCurve()).getControlPoint2();

				IPoint3d ctrl1E = ((CubicCurve) shapeCurveMdl).getControlPoint1();
				IPoint3d ctrl2E = ((CubicCurve) shapeCurveMdl).getControlPoint2();

				if (((ctrl1N.getX() == ctrl1E.getX()) && (ctrl1N.getY() == ctrl1E.getY()) && (ctrl1N.getZ() == ctrl1E.getZ())) && ((ctrl2N.getX() == ctrl2E.getX()) && (ctrl2N.getY() == ctrl2E.getY()) && (ctrl2N.getZ() == ctrl2E.getZ()))) {
					equalsCtrlPt = true;
				} else {
					equalsCtrlPt = false;
				}
			}

			if ((shapeCurveNewEdge instanceof Arc) & (shapeCurveMdl instanceof Arc)) {
				IPoint3d pcN = ((Arc) newEdge.getShapeCurve()).getCenter();
				IPoint3d pcE = ((Arc) shapeCurveMdl).getCenter();

				if ((pcN.getX() == pcE.getX()) && (pcN.getY() == pcE.getY()) && (pcN.getZ() == pcE.getZ())) {
					equalsCtrlPt = true;
				} else {
					equalsCtrlPt = false;
				}
			}

			if (((p1n.getX() == p1e.getX()) && (p1n.getY() == p1e.getY()) && (p1n.getZ() == p1e.getZ())) && ((p2n.getX() == p2e.getX()) && (p2n.getY() == p2e.getY()) && (p2n.getZ() == p2e.getZ())) 
					|| ((p2n.getX() == p1e.getX()) && (p2n.getY() == p1e.getY()) && (p2n.getZ() == p1e.getZ())) && ((p1n.getX() == p2e.getX()) && (p1n.getY() == p2e.getY()) && (p1n.getZ() == p2e.getZ()))) {
				if ((shapeCurveMdl != null) & equalsCtrlPt) {
					edgeToReturn = edgeMdl;
					return true;
				}
				if (shapeCurveMdl == null) {
					edgeToReturn = edgeMdl;
					return true;
				}
			}
		} // end while

		return false;

	}


	/** 
	 * Returns the isNewEdge variable. 
	 * @return true or false
	 */
	public Boolean isNewEdge() {
		return isNewEdge;
	}

} 
