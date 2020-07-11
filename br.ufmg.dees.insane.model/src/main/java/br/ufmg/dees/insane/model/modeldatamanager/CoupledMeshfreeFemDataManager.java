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

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveFace;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;

import java.util.ArrayList;
import java.util.Iterator;

public class CoupledMeshfreeFemDataManager extends ModelDataManager {

  public CoupledMeshfreeFemDataManager(Model model) {
    this.setModel(model);
  }
  
  @Override
  public void init() {
    // TODO Auto-generated method stub
    
  }
  
  public void modifyCoupledMeshfreeFemModel(ArrayList<Element> elem) {
    Iterator<Element> elemIterator = elem.iterator();
    while (elemIterator.hasNext()) {
      Element element = (Element) elemIterator.next();
      
      // get the face of the element
      Face f = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds().getFace(element.getLabel());
      
      // remove the face from fem heds
      RemoveFace rf = new RemoveFace(((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getFemHeds());
      rf.removeFace(f.getId());

      // add the face in the meshfree heds
      ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology().addFace(f);
      
      // remove the internal edge from meshfree heds
      this.removeInternalEdge();

      
      
      this.getModel().getElementsList().remove(element);
    }
    
    
  }
  
  
  private void removeInternalEdge() {
    HalfEdgeDataStructure heds = ((CoupledSmoothedPimMeshfreeFemModel) this.getModel()).getDomainTopology();
    Iterator<Edge> edgeList = heds.getEdgesList().iterator();
    while (edgeList.hasNext()) {
      Edge edge = (Edge) edgeList.next();
      if (!edge.isOuter()) {
        RemoveEdge re = new RemoveEdge(heds);
        re.removeEdge(edge.getId());
      }
    }
  }
  
}
