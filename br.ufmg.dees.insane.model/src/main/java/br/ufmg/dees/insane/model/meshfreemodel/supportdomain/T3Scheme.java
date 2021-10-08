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
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;

import java.util.ListIterator;

/**
 * A class representing a T3-scheme for support nodes selection, that should 
 * be used in combination with plane PIM models based on triangular 
 * background cells. The support domain is build using the nodes lying on 
 * the vertices of the background cell where the integration point is 
 * contained in. 
 * <p>
 * This scheme should be used only for integration points that are inside 
 * a background cell. In case of integration points lying on the boundary 
 * between two background cells, the T4-scheme should be used. 
 * @author Lapo Gori
 * @since june 2017
 * @version june 2020
 */
public class T3Scheme extends SupportNodesStrategy {

	@Override
	public void findSupportDomain(SupportDomain sd, IntegrationDomain integrationDomain) {

		Face face = (Face) sd.getDegeneration().getMeshFreeValues().get(Degeneration.FACE);

		if (face == null) {
			throw new UnsupportedOperationException("The support domain doesn't have an associated face");
		}

		//Adding the vertices of the current face to the support domain
		for (Vertex faceVertex : face.getVertices() ) {
			sd.addNode((MeshfreeNode) faceVertex.getValue(MeshfreeModel.NODE));
		}

	} //End of method findSupportDomain


}
