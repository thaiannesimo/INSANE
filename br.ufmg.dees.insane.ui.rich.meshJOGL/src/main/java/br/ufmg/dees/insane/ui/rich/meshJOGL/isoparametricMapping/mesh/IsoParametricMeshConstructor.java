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

package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.mesh;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.consistence.Divisions;

/**
 * @author gabriel
 * 
 */
public class IsoParametricMeshConstructor {

	private HalfEdgeDataStructure dataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private LinkedList<Vertex> outerVertices = null;

	/**
	 * @param dataStructure 
	 */
	public IsoParametricMeshConstructor(HalfEdgeDataStructure dataStructure) {
		super();
		this.dataStructure = new HalfEdgeDataStructure();
		this.outerEdges = new LinkedList<Edge>();
		this.outerVertices = new LinkedList<Vertex>();
	}

	/**
	 * @return dataStructure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure 
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/**
	 * @return outerEdges
	 */
	public LinkedList<Edge> getOuterEdges() {
		return outerEdges;
	}

	/**
	 * @param outerEdges 
	 */
	public void setOuterEdges(LinkedList<Edge> outerEdges) {
		this.outerEdges = outerEdges;
	}

	/**
	 * @return outerVertices
	 */
	public LinkedList<Vertex> getOuterVertices() {
		return outerVertices;
	}

	/**
	 * @param outerVertices 
	 */
	public void setOuterVertices(LinkedList<Vertex> outerVertices) {
		this.outerVertices = outerVertices;
	}

	/**
	 * @param initial
	 *            initial þoints
	 */
	public void meshFromExistingDivisions(HalfEdgeDataStructure initial) {

		double tStart = new Date().getTime();

		boolean ok = true;

		for (int i = 0; i < initial.getFacesList().size(); i++) {
			if ((initial.getFacesList().get(i).getLoopList().size() == 1) && ((initial.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size() == 3) || (initial.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size() == 4))) {
			} else {
				ok = false;
			}
		}

		if (ok) {

			for (int i = 0; i < initial.getFacesList().size(); i++) {

				Face face = initial.getFacesList().get(i);

				if (face.getLoopList().getFirst().getHalfEdgeList().size() == 3) {

					Triangular constructor = new Triangular(this);

					int d = Divisions.getNumberOfDivisions(face.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge());

					constructor.generateTriangularMesh(face, d);

					this.setDataStructure(constructor.getDataStructure());
					this.setOuterEdges(constructor.getOuterEdges());

				}

				if (face.getLoopList().getFirst().getHalfEdgeList().size() == 4) {

					Quadrilateral constructor = new Quadrilateral(this);

					ArrayList<Edge> edgeList = new ArrayList<Edge>();

					for (int j = 0; j < 4; j++) {
						edgeList.add(face.getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
					}

					LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
					heList = this.dataStructure.getHalfEdgesToFace(edgeList);

					Loop loop = new Loop();
					loop.setHalfEdgeList(heList);

					Face faceAux = new Face("", loop);

					int h = Divisions.getNumberOfDivisions(faceAux.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge());
					int v = Divisions.getNumberOfDivisions(faceAux.getLoopList().getFirst().getHalfEdgeList().get(1).getEdge());

					constructor.generateQuadrilateralMesh(faceAux, h, v);

					this.setDataStructure(constructor.getDataStructure());
					this.setOuterEdges(constructor.getOuterEdges());

				}

			}

		}

		double tEnd = new Date().getTime();
		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("mesh Consturctor: " + executionTime);

	}
}
