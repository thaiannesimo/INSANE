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

import java.util.LinkedList;


/**
 * This class represents the Euler operator MF (Make Face).
 * @author Vilela, Carlos Henrique Belém
 * @since 15 out 2008
 */
public class EulerOperatorMF {

	private HalfEdgeDataStructure dataStructure;
	private Face face;
	private Loop loop;
	private String message;
	private LinkedList<Edge> auxList = new LinkedList<Edge>();
			
	/**
	 * This class constructor.
	 * @param dataStructure the half-edge data structure
	 */
	public EulerOperatorMF(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;

	}
	
	/**
	 * Creates a loop and a face and adds them into the planar subdivision.
	 * @param heList the list of half-edges of the loop
	 */
	public void addFace(LinkedList<HalfEdge> heList) {
		boolean control = true;
//		int cont = 0;
		message = null;
//		
//		for (int i = 0; i < dataStructure.getPlanarSubdivision().getFaceList().size(); i++) {
//			for (int ii = 0; ii < dataStructure.getPlanarSubdivision().getFaceList().size(); ii++) {
//				for (int iii = 0; iii < dataStructure.getPlanarSubdivision().getFaceList().size(); iii++) {
//					Edge auxE = dataStructure.getPlanarSubdivision().getFaceList().get(i).getLoopList().get(ii).getHalfEdgeList().get(iii).getEdge();
//					auxList.add(auxE);
//				}
//			}
//			
//			for (int a = 0; a < dataStructure.getPlanarSubdivision().getFaceList().size(); a++) {
//				for (int b = 0; b < dataStructure.getPlanarSubdivision().getFaceList().size(); b++) {
//					if (auxList.get(a).getId().trim() == edgesList.get(b).getId().trim()) {
//						cont++;
//					}
//				}	
//			}
//		}
//		
//		if (cont/2 > edgesList.size()) {
//			control = false;
//		}
			
		if (control) {
			loop = new Loop("");
			this.loop.setHalfEdgeList(heList);

			int num = dataStructure.getPlanarSubdivision().getMaxNumOfFaces();
			this.face = new Face((num + 1) + "", loop);
			this.dataStructure.getPlanarSubdivision().getFaceList().add(face);
			this.dataStructure.getPlanarSubdivision().getFaceList().get(num).getLoopList().add(loop);
			int max = dataStructure.getPlanarSubdivision().getMaxNumOfFaces();
			this.dataStructure.getPlanarSubdivision().setMaxNumOfFaces(max + 1);
		} else {
			message = "This face already exists!";	
		}
	}

	/**
	 * @return the face
	 */
	public Face getFace() {
		return face;
	}

	/**
	 * @param face the face
	 */
	public void setFace(Face face) {
		this.face = face;
	}

	/**
	 * @return the loop
	 */
	public Loop getLoop() {
		return loop;
	}

	public String getMessage() {
		return message;
	}

}