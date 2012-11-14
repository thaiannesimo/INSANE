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
package br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction;

import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;


/**
 * This class create a hole.
 * @author Vilela, Carlos Henrique Belem
 * @since 21 jan 2009
 */
public class CreateHole {

	private HalfEdgeDataStructure dataStructure;
	private Face faceHole;
			
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure
	 */
	public CreateHole(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;

	}
	
	/**
	 * Creates the hole and a new loop inside the old face.
	 * @param faceOriginal the original face without the hole
	 * @param faceHole the face that forms the hole
	 * @return the original face with the hole
	 */
	public Face makeHole(Face faceOriginal, Face faceHole) {
		Loop loopFaceHole = faceHole.getLoopList().get(0);

		// Getting the half edges at the clock wise orientation.
		LinkedList<HalfEdge> halfEdgesToUse = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> halfEdgesLoop = (LinkedList<HalfEdge>) loopFaceHole.getHalfEdgeList();

		for (int i = halfEdgesLoop.size() - 1; i >= 0; i--) {
			HalfEdge he = halfEdgesLoop.get(i);
			Edge edge = he.getEdge();
			int pos = he.getId().length() - 1;
			if (he.getId().charAt(pos) == 'L' && !halfEdgesToUse.contains(edge.getRightHalfEdge())) {
				halfEdgesToUse.add(edge.getRightHalfEdge());
			} else if (!halfEdgesToUse.contains(edge.getLeftHalfEdge())) {
				halfEdgesToUse.add(edge.getLeftHalfEdge());
			}
		}
		
		// Making the internal loop. 
		//Loop intLoop = new Loop((faceOriginal.getLoopList().size() + 1) + "");
		Loop intLoop = new Loop();
		intLoop.setHalfEdgeList(halfEdgesToUse);
		
		// Adding the internal loop to the main face.
		faceOriginal.getLoopList().add(intLoop);
		RemoveFace opKF = new RemoveFace(dataStructure);
		opKF.removeFace(dataStructure.getPlanarSubdivision(), faceHole.getId());

		return faceOriginal;
	}

	/**
	 * Creates a list of half-edges using vertices.
	 * @param faceOriginal the original face
	 * @param vList the list of vertices
	 */
	public void makeHoleByVertices(Face faceOriginal, LinkedList<Vertex> vList) {
		if (vList.size() > 2) {
			
			ConstructFace opMF = new ConstructFace(dataStructure);
			opMF.addFaceByVertices(vList);
			dataStructure.getPlanarSubdivision().setMaxNumOfFaces(dataStructure.getPlanarSubdivision().getMaxNumOfFaces() - 1);
			this.faceHole = dataStructure.getFacesList().getLast();
			
			this.makeHole(faceOriginal, this.faceHole);
			
		}
	}
	
	/**
	 * Creates a list of half-edges for a circular face.
	 * @param faceOriginal the original face
	 * @param edge the circular edge
	 * @return the original face
	 */
	public Face makeCircularHole(Face faceOriginal, Edge edge) {
		ConstructFace opMF = new ConstructFace(dataStructure);
		opMF.addCircularFace(edge);
		dataStructure.getPlanarSubdivision().setMaxNumOfFaces(dataStructure.getPlanarSubdivision().getMaxNumOfFaces() - 1);
		faceHole = dataStructure.getFacesList().getLast();
		
		//this.makeHole(faceOriginal, this.faceHole);
		
		Loop loopFaceHole = faceHole.getLoopList().get(0);

		// Getting the half edges at the clock wise orientation.
		LinkedList<HalfEdge> halfEdgesToUse = new LinkedList<HalfEdge>();
		LinkedList<HalfEdge> halfEdgesLoop = (LinkedList<HalfEdge>) loopFaceHole.getHalfEdgeList();

		HalfEdge heC = halfEdgesLoop.get(0);
		halfEdgesToUse.add(heC);
				
		// Making the internal loop. 
		Loop intLoop = new Loop();
		intLoop.setHalfEdgeList(halfEdgesToUse);
		
		// Adding the internal loop to the main face.
		faceOriginal.getLoopList().add(intLoop);
		RemoveFace opKF = new RemoveFace(dataStructure);
		opKF.removeFace(dataStructure.getPlanarSubdivision(), faceHole.getId());

		return faceOriginal;
	}

	/**
	 * Return the dataStructure.
	 * @return the dataStructure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}
	
}

