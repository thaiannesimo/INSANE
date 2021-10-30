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

package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a L2-scheme for support nodes selection in
 * one-dimensional problems, that should be used in combination with (1D) PIM
 * models based on line background cells. The support domain is build using the
 * nodes lying on the vertices of the background cell (edge) where the
 * integration point is contained in. Each integration point (a point inside the
 * background cell) is a vertex of a (1D) smoothing domain
 * @author Felipe Pereira
 * @since april 2021
 * @version may 2021
 */
public class L2Scheme extends SupportNodesStrategy {
	// L2Scheme stands for line cell-based scheme
	@Override
	public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {

		Edge edge = null;

		if (sd.getDegeneration().getMeshFreeValues().containsKey(Degeneration.EDGE)) {
			edge = (Edge) sd.getDegeneration().getMeshFreeValues().get(Degeneration.EDGE);
		} else {
			IPoint3d point = sd.getDegeneration().getRepresentation().getCartesianCoords();
			boolean isOnEdge = false;
			for (Edge current_edge : domainTopology.getEdgesList()) {
				isOnEdge = current_edge.isPointOnEdge(point);
				if (isOnEdge) {
					edge = current_edge;
					break;
				}
			}
		}

		if (edge == null) {
			throw new UnsupportedOperationException("The support domain doesn't have an associated edge");
		} 

		// Getting the vertices of the edge and adding them to the support domain.
		sd.addNode((MeshfreeNode) edge.getLeftHalfEdge().getVertex().getValue(MeshfreeModel.NODE));
		sd.addNode((MeshfreeNode) edge.getRightHalfEdge().getVertex().getValue(MeshfreeModel.NODE));

	}// End of method findSupportDomain

}
