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
package br.ufmg.dees.insane.parser;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * This class represents a parser between GeoJOGLModel and MeshJOGLModel.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 28 July 2009
 */
public class ParserGeoJOGLToMeshJOGL {

	private ArrayList<Edge> edgesList;
	private String combineElements;

	/**
	 *  The default constructor.
	 */
	public ParserGeoJOGLToMeshJOGL() {
		edgesList = new ArrayList<Edge>();
	}

	/** 
	 * Returns a copy of GeoMeshModel's Planar Subdivision. 
	 * @param geoModel The preprocessor geometric model
	 * @return a copy of the geometric model
	 */
	public HalfEdgeDataStructure copyDataStructure(HalfEdgeDataStructure geoModel) {
		return geoModel.clone();
	}


	/** 
	 * Returns a copy of the curve.
	 * @param shapeCurve The shape.
	 * @param newEdge An edge that contains the specified curve
	 * @return the copy
	 */
	private Curve copyCurve(Curve shapeCurve, Edge newEdge) {
		Curve newCurve = null;

		IPoint3d p1 = newEdge.getVStart().getCoords();
		IPoint3d p2 = newEdge.getVEnd().getCoords();

		if (shapeCurve instanceof QuadraticCurve) {
			QuadraticCurve quadCurve = (QuadraticCurve) shapeCurve;
			IPoint3d ctrl1 = (IPoint3d) quadCurve.getControlPoint().clone();
			newCurve = new QuadraticCurve(p1, ctrl1, p2);
		} else if (shapeCurve instanceof CubicCurve) {
			CubicCurve cubicCurve = (CubicCurve) shapeCurve;
			IPoint3d ctrl1 = (IPoint3d) cubicCurve.getControlPoint1().clone();
			IPoint3d ctrl2 = (IPoint3d) cubicCurve.getControlPoint2().clone();
			newCurve = new CubicCurve(p1, ctrl1, ctrl2, p2);
		} else if (shapeCurve instanceof Arc) {
			Arc arcCurve = (Arc) shapeCurve;
			IPoint3d pcn = (IPoint3d) arcCurve.getCenter().clone();
			IPoint3d pax = (IPoint3d) arcCurve.getAuxiliarPoint().clone();
			newCurve = new Arc(pcn, p1, p2, pax);
		} else if (shapeCurve instanceof Circle) {
			Circle circle = (Circle) shapeCurve;
			IPoint3d pc = (IPoint3d) circle.getCenter().clone();
			newCurve = new Circle(pc, p1);
		}

		return newCurve;
	}


	/** 
	 * Returns the edge with the same id.
	 * @param id The id of an specified edge.
	 * @return an edge
	 */
	private Edge getEdgeWithId(String id) {
		Edge edge = new Edge();
		for (int i = 0; i < edgesList.size(); i++) {
			if (id.equals((edgesList.get(i).getId()))) {
				edge = (edgesList.get(i));
			}
		}
		return edge;
	}


	/** 
	 * Sets the combineElements.
	 *  If true the edges are transformed in faces to represents the framed elements. 
	 * @param st A statement to compare.
	 */
	public void setCombineElements(String st) {
		this.combineElements = st;
	}
}
