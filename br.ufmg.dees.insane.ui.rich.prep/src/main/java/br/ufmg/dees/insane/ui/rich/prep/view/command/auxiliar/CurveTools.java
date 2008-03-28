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

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class contains static methods used to curve edges.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 09/08/2007
 * @version 09/08/2007
 */
public class CurveTools {

// ****************************************************************************

	/**
	 * This method is used by the Move and Stretch commands. It updates the
	 * edges that represents a curve.
	 * @param curveList The list of curves.
	 * @param vert The selected vertex.
	 * @param dx The displacement dx.
	 * @param dy The displacement dy.
	 */
	public static void updateCurveEdges(ArrayList<Edge> curveList, Vertex vert, double dx, double dy) {
		Edge edge;

		for (int i = 0; i < curveList.size(); i++) {
			edge = curveList.get(i);

			if (edge.getShapeCurve() instanceof Arc) {
				Arc arc = (Arc) edge.getShapeCurve();
				IPoint3d p1new = new IPoint3d(arc.getStart().getX() + dx, arc.getStart().getY() + dy, vert.getCoords().getZ());
				IPoint3d p2new = new IPoint3d(arc.getEnd().getX() + dx, arc.getEnd().getY() + dy, vert.getCoords().getZ());
				IPoint3d pc = arc.getCenter();
				IPoint3d paux = arc.getAuxiliarPoint();
				IPoint3d pcnew = new IPoint3d(pc.getX() + dx, pc.getY() + dy, vert.getCoords().getZ());
				IPoint3d paxnew = new IPoint3d(paux.getX() + dx, paux.getY() + dy, vert.getCoords().getZ());

				Arc newArc = new Arc(pcnew, p1new, p2new, paxnew);
				edge.setShapeCurve(newArc);

				if (edge.getVEnd() == vert) {
					edge.getVStart().setCoords(p1new);
				} else {
					edge.getVEnd().setCoords(p2new);
				}
			} else if (edge.getShapeCurve() instanceof Circle) {
				IPoint3d pc = ((Circle) edge.getShapeCurve()).getCenter();
				IPoint3d pcnew = new IPoint3d(pc.getX() + dx, pc.getY() + dy, vert.getCoords().getZ());
				Circle newCircle = new Circle(pcnew, vert.getCoords());
				edge.setShapeCurve(newCircle);
			}
		}
	}

// ****************************************************************************

	/**
	 * This method is used by the Move and Stretch commands. It updates the
	 * curve edges that are linked with other edges.
	 * @param curveList The list of curves.
	 * @param v1 The first vertex.
	 * @param v2 The second vertex.
	 * @param dx The displacement dx.
	 * @param dy The displacement dy.
	 */
	public static void updateMovedCurve(ArrayList<Edge> curveList, Vertex v1, Vertex v2, double dx, double dy) {
		Edge edge;

		for (int i = 0; i < curveList.size(); i++) {
			edge = curveList.get(i);

			if (edge.getShapeCurve() instanceof Arc) {
				Arc arc = (Arc) edge.getShapeCurve();
				IPoint3d p1new = new IPoint3d(arc.getStart().getX() + dx, arc.getStart().getY() + dy, arc.getStart().getZ());
				IPoint3d p2new = new IPoint3d(arc.getEnd().getX() + dx, arc.getEnd().getY() + dy, arc.getEnd().getZ());
				IPoint3d pc = arc.getCenter();
				IPoint3d paux = arc.getAuxiliarPoint();
				IPoint3d pcnew = new IPoint3d(pc.getX() + dx, pc.getY() + dy, pc.getZ());
				IPoint3d paxnew = new IPoint3d(paux.getX() + dx, paux.getY() + dy, paux.getZ());
				Arc newArc = new Arc(pcnew, p1new, p2new, paxnew);
				edge.setShapeCurve(newArc);

				if ((edge.getVEnd() == v1) || (edge.getVEnd() == v2)) {
					edge.getVStart().setCoords(p1new);
				} else {
					edge.getVEnd().setCoords(p2new);
				}
			} else if (edge.getShapeCurve() instanceof Circle) {
				Circle circle = (Circle) edge.getShapeCurve();
				IPoint3d p1 = circle.getPStart();
				IPoint3d p1new = new IPoint3d(p1.getX() + dx, p1.getY() + dy, p1.getZ());
				IPoint3d pc = circle.getCenter();
				IPoint3d pcNew = new IPoint3d(pc.getX() + dx, pc.getY() + dy, pc.getZ());
				Circle newCircle = new Circle(pcNew, p1new);
				edge.setShapeCurve(newCircle);
			}
		}
	}

// ****************************************************************************

	/**
	 * This method is used by the Move and Stretch commands. Returns a list with
	 * a copy of each edge before changes.
	 * @param curveList The list of curves.
	 * @return originalCurves.
	 */
	public static ArrayList<Edge> makeCopyOfTheCurves(ArrayList<Edge> curveList) {
		ArrayList<Edge> originalCurves = new ArrayList<Edge>();
		for (int i = 0; i < curveList.size(); i++) {
			Edge edge = curveList.get(i);
			Edge oldEdge = new Edge();

			oldEdge.setId(edge.getId());
			oldEdge.setVStart(new Vertex("", edge.getVStart().getCoords()));
			oldEdge.setVEnd(new Vertex("", edge.getVEnd().getCoords()));
			oldEdge.setShapeCurve(edge.getShapeCurve());
			oldEdge.setLeftHalfEdge(edge.getLeftHalfEdge());
			oldEdge.setRightHalfEdge(edge.getRightHalfEdge());
			originalCurves.add(oldEdge);
		}

		return originalCurves;
	}

// ****************************************************************************

	/**
	 * This method is used by the undo method from Move and Stretch commands. It
	 * re-makes the original curves.
	 * @param curveList The list of curves.
	 * @param oldCurveList The list of old curves.
	 */
	public static void remakeOriginalCurves(ArrayList<Edge> curveList, ArrayList<Edge> oldCurveList) {
		Edge oldEdge, newEdge;

		for (int i = 0; i < oldCurveList.size(); i++) {
			oldEdge = oldCurveList.get(i);
			newEdge = curveList.get(i);

			if (oldEdge.getShapeCurve() instanceof Arc) {
				Arc arc = (Arc) oldEdge.getShapeCurve();
				Arc newArc = new Arc(arc.getCenter(), arc.getStart(), arc.getEnd(), arc.getAuxiliarPoint());
				newEdge.getVStart().setCoords(oldEdge.getVStart().getCoords());
				newEdge.getVEnd().setCoords(oldEdge.getVEnd().getCoords());
				newEdge.setShapeCurve(newArc);
				newEdge.setLeftHalfEdge(oldEdge.getLeftHalfEdge());
				newEdge.setRightHalfEdge(oldEdge.getRightHalfEdge());
			} else if (oldEdge.getShapeCurve() instanceof Circle) {
				Circle cir = (Circle) oldEdge.getShapeCurve();
				Circle newCircle = new Circle(cir.getCenter(), cir.getPStart());
				newEdge.setVStart(oldEdge.getVStart());
				newEdge.setVEnd(oldEdge.getVEnd());
				newEdge.setShapeCurve(newCircle);
				newEdge.setLeftHalfEdge(oldEdge.getLeftHalfEdge());
				newEdge.setRightHalfEdge(oldEdge.getRightHalfEdge());
			}
		}
	}

// ****************************************************************************
}
