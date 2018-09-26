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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfacePlaneMesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The command thar refines the mesh.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna
 * @since March, 2016.
 */
public class BreakMeshInInterfaceElementsCommand implements Command {

  private InternalInterfacePlaneMesh intFrame;
  private Controller controller;
  private DrawingArea da;

  /**
   * Constructor.
   * @param parent parent InternalInterface
   */
  public BreakMeshInInterfaceElementsCommand(InternalInterfacePlaneMesh parent) {
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    da = ((IView) intFrame.getView()).getDrawingArea();
    controller.deSelectAll();
  }

  /**
   * The execute method.
   */
  public void execute() {

	  
	  HalfEdgeDataStructure model =  this.intFrame.getView().getController().getModel();	  
	  LinkedList<Face> faces = model.getFacesList();
	  LinkedList<Edge> edgesAux = model.getEdgesList();
	  for(int i = 0;i<faces.size();i++) {
		  
		  Face face = faces.get(i);
		  if(!face.getValues().containsKey("Interface")) {			  
			  
			  LinkedList<Edge> edges = model.getEdges(face);
			  
			  for(int j=0;j<edges.size();j++) {
				  
				  Edge edge = edges.get(j);
				  
				  ArrayList<Face> aux = model.getFacesWithTheEdge(edge);
				  for(int k=0;k<aux.size();k++) {
					  Face vizinha = (Face)aux.get(k);
					  				  
					  if(!vizinha.getId().equals(face.getId())&&!vizinha.getValues().containsKey("Interface")) {
					    
						  System.out.println("Achou a face:"+vizinha.getId());
						    
						  Vertex s = edge.getVStart();
						  String ids = model.getVerticesList().size()+1+"";
						  Vertex si = new Vertex(ids,new IPoint3d(s.getCoords().getX()+0.1,s.getCoords().getY(),s.getCoords().getZ()));
					    model.addVertex(si);
						  
						  Vertex e = edge.getVEnd();
						  String ide = model.getVerticesList().size()+1+"";
<<<<<<< HEAD
						  Vertex ei = new Vertex(ide,new IPoint3d(e.getCoords().getX()+0.001,e.getCoords().getY(),e.getCoords().getZ()));
						  model.addVertex(ei);
              
=======
						  Vertex ei = new Vertex(ide,new IPoint3d(e.getCoords().getX()+0.1,e.getCoords().getY(),e.getCoords().getZ()));
						  model.addVertex(ei);			  				  
						  
>>>>>>> branch 'InterfaceElementWithHighAspectRatio' of https://git.insane.dees.ufmg.br/insane/insane.git
						  LinkedList<Vertex> verticesAux = new LinkedList<Vertex>();
						  verticesAux.add(s);
						  verticesAux.add(si);
<<<<<<< HEAD
						  verticesAux.add(ei);
						  model.fillModelFromAFace(verticesAux, (model.getFacesList().size()+1)+"");
						  model.getFacesList().getLast().getValues().put("Interface", true);
						  
						  verticesAux.add(ei);
=======
>>>>>>> branch 'InterfaceElementWithHighAspectRatio' of https://git.insane.dees.ufmg.br/insane/insane.git
						  verticesAux.add(e);
						  verticesAux.add(s);
						  model.fillModelFromAFace(verticesAux, (model.getFacesList().size()+1)+"");
						  model.getFacesList().getLast().getValues().put("Interface", true);
						  
<<<<<<< HEAD
						  
					  }
					  
					  
				  }
				  
				  
				  
				  
				  
			  }
			  
			  
		  }
	
		  
		  
		  
		  
=======
              verticesAux = new LinkedList<Vertex>();						  
						  verticesAux.add(si);
						  verticesAux.add(ei);
						  verticesAux.add(e);
						  model.fillModelFromAFace(verticesAux, (model.getFacesList().size()+1)+"");
						  model.getFacesList().getLast().getValues().put("Interface", true);
						  
						  
						  model.relpaceEdge(vizinha, si, ei, s, e);
              model.removeFace(vizinha);
              
						  LinkedList<Vertex> auxVerticesList = model.getVertices(vizinha);
						  String idAux = vizinha.getId();


						  model.fillModelFromAFace(auxVerticesList, idAux);
					  }				  
				  }  
			  }			  
		  } 
>>>>>>> branch 'InterfaceElementWithHighAspectRatio' of https://git.insane.dees.ufmg.br/insane/insane.git
	  }
	  
	  this.intFrame.getView().getController().setModel(model);

  }


  /**
   * The undo method.
   */
  public void undo() {

  }

  /**
   * The redo method.
   */
  public void redo() {

  }

}
