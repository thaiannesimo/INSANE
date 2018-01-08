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

import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing a strategy for support nodes selection 
 * via nodal influence domains.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class InfluenceDomainsStrategy extends SupportNodesStrategy {

  @Override
  public void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology) {
    
    Degeneration dg = sd.getDegeneration();
    IPoint3d point = dg.getRepresentation().getCartesianCoords();
    
    ListIterator<Vertex> verticesList = domainTopology.getVerticesList().listIterator();
    while (verticesList.hasNext()) {
      Vertex vertex = verticesList.next();
      MeshfreeNode node = (MeshfreeNode) vertex.getValue(MeshfreeModel.NODE);
      InfluenceDomain influenceDomain = (InfluenceDomain) node.getNodeValues()
          .get(MeshfreeNode.INFLUENCE_DOMAIN);
      if (influenceDomain.isInside(point, node.getPoint())) {
        sd.addNode(node);
      }
    }
    
  }



}
