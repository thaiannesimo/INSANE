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

package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Group;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;

import java.util.LinkedList;

public class GroupCommand implements Command {

  private InternalInterface parent;
  private HalfEdgeDataStructure heds;

  /**
   * @param parent the parent internal interface
   */
  public GroupCommand(InternalInterface parent) {
    this.parent = parent;
    heds = parent.getView().getController().getModel();
  }

  /**
   * 	
   */
  public void execute() {

    LinkedList<Edge> edgeList = new LinkedList<Edge>();

    for (int i = 0; i < parent.getView().getController().getSelectedEdgesList().size(); i++) {
      edgeList.add(parent.getView().getController().getSelectedEdgesList().get(i));
    }

    Group group = new Group("", edgeList);
    heds.getEdgesList().removeAll(group.getEdgeList());
    ConstructEdge opME = new ConstructEdge(heds);
    opME.addEdge(heds.getVertex(group.getPIni()), heds.getVertex(group.getPEnd()), group);

    // ArrayList<Face> facesWithGroup =
    // heds.getFacesWithTheEdge(edgeList.getFirst());
    // ArrayList<Face> newFacesWithGroup = new ArrayList<Face>();

    // for (int i = 0; i < facesWithGroup.size(); i++) {
    //
    // ArrayList<Edge> edgesInFace = new ArrayList<Edge>();
    // edgesInFace.add(heds.getEdgesList().getLast());
    //
    // for (int j = 0; j <
    // facesWithGroup.get(i).getLoopList().getFirst().getHalfEdgeList().size();
    // j++) {
    // if
    // (group.getEdgeList().contains(facesWithGroup.get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge()))
    // {
    // edgesInFace.add(facesWithGroup.get(i).getLoopList().getFirst().getHalfEdgeList().get(j).getEdge());
    // }
    // }
    //
    // Loop loop = new Loop();
    // loop.setHalfEdgeList(heds.getHalfEdgesToFace(edgesInFace));
    // newFacesWithGroup.add(new Face("", loop));
    //
    // }

    // heds.getFacesList().removeAll(facesWithGroup);
    // heds.getFacesList().addAll(newFacesWithGroup);

    parent.getView().getController().deSelectAll();
    parent.getView().getDrawingArea().recompose();
    parent.getView().getDrawingArea().display();

  }

  /**
   * Impossible to undo - not implemented.
   */
  public void undo() {

  }

  /**
   * Impossible to redo - not implemented.
   */
  public void redo() {
  }

}
