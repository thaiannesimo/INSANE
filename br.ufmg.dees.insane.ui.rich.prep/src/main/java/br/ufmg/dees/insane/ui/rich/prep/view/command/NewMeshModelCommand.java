/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * The class with the main method.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 22/05/2007
 */

public class NewMeshModelCommand implements Command {

	private InternalInterfacePrep intFrame;
	private InsaneInterface frame;

//	*****************************************************************************
	/**
	 * This constructor receives frame.
	 */
	public NewMeshModelCommand(InternalInterfacePrep parent)
	{
		this.intFrame = parent;
	}
				
//	*****************************************************************************

	/**
	 * Makes the model
	 */
	public void execute()
	{		
		this.frame = (InsaneInterface)intFrame.getOwner();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
		GeoPrepModel geoModel = intFrame.getController().getModel();
		PlanarSubdivision geoPlnSub = geoModel.getDataStructure().getPlanarSubdivision();
		
		// makes a new MeshPrepModel
		MeshPrepModel meshModel = new MeshPrepModel();
		meshModel.getDataStructure().setPlanarSubdivision(copyPlanarSubdivision(geoPlnSub));
		meshModel.setIsModified(true);
		int n_mdl = ModelList.meshModelList.size() + 1;
		meshModel.setName(geoModel.getName() + " [" + n_mdl + "]");


		// makes the Intenal Interface Mesh
		InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
		newIntFrame.setModel(meshModel);
		newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + meshModel.getName() + " - v1");
		newIntFrame.setName("v1");

		meshModel.addObserver(newIntFrame);
		frame.addInternalFrame(newIntFrame);
		ModelList.modelList.add(meshModel);
		ModelList.meshModelList.add(meshModel);
		frame.getStatusBar().addText(bundle.getString("cmdNew_msg1") + meshModel.getName() + bundle.getString("cmdNew_msg2"));
	}
	
//	****************************************************************************
	
	private PlanarSubdivision copyPlanarSubdivision(PlanarSubdivision oldPlnSub)
	{
		PlanarSubdivision newPlnSub = new PlanarSubdivision();
		LinkedList<Vertex> vertexList = new LinkedList<Vertex>();
		LinkedList<Edge> edgeList = new LinkedList<Edge>();
		LinkedList<Face> faceList = new LinkedList<Face>();
		
		// Copy the vertex list.
		for (int i=0; i<oldPlnSub.getVertexList().size(); i++)
		{
			Vertex oldV = oldPlnSub.getVertexList().get(i);
			Vertex newV = (Vertex)oldV.clone();
			vertexList.add(newV);
		}
		newPlnSub.setVertexList(vertexList);
		
		
		// Copy the edge list.
		for (int i=0; i<oldPlnSub.getEdgeList().size(); i++)
		{
			Edge oldEd = oldPlnSub.getEdgeList().get(i);
			Edge newEd = (Edge)oldEd.clone();
			edgeList.add(newEd);
		}
		newPlnSub.setEdgeList(edgeList);
		
		
		// Copy the face list.
		for (int i=0; i<oldPlnSub.getFaceList().size(); i++)
		{
			Face oldFace = oldPlnSub.getFaceList().get(i);
			Face newFace = (Face)oldFace.clone();
			faceList.add(newFace);
		}
		newPlnSub.setFaceList(faceList);		
		
		return newPlnSub;
	}

//	****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

//	****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

//	****************************************************************************	
	/**
	 * @param frame the frame to set
	 */
	public void setFrame(InsaneInterface frame)
	{
		this.frame = frame;
	}

//	*****************************************************************************
}