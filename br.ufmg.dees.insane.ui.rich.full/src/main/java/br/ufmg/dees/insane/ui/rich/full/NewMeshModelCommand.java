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
package br.ufmg.dees.insane.ui.rich.full;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.parser.ParserGeoToMesh;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;


/**
 * This command makes a new MeshModel using a copy of Planar Subdivision 
 * from the Geometric Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 17/09/2007
 */

public class NewMeshModelCommand implements Command {

	private InternalInterfaceGeo intFrame;
	private InsaneInterface frame;
	private MeshPrepModel meshModel;

	/**
	 * This constructor receives frame.
	 */
	public NewMeshModelCommand(InsaneInterface owner)
	{
		this.frame = owner;
	}
				
	/**
	 * Makes the model
	 */
	public void execute()
	{		
		this.intFrame = (InternalInterfaceGeo)this.frame.getActiveInternalFrame();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
		
		// Making a new MeshPrepModel
		meshModel = new MeshPrepModel();
		
		// Preparing the parser 
		ParserGeoToMesh parser = new ParserGeoToMesh();
		
		
		// Opening a dialog to show the GeoDataStructure. 
		GeoPrepModel geoModel = intFrame.getModel();
		HalfEdgeDataStructure geoDataStructure = geoModel.getDataStructure();
		if (geoDataStructure.getNumberOfFaces() != 0)
		{
			String geoDataTxt = bundle.getString("cmdParserGM_msg4");
			geoDataTxt += "\n"  + bundle.getString("cmdParserGM_msg1") + geoDataStructure.getNumberOfEdge() + 
			              "   " + bundle.getString("cmdParserGM_msg2") + geoDataStructure.getNumberOfFaces() + "\n";
			geoDataTxt += "\n"  + bundle.getString("cmdParserGM_msg3");

			int value = JOptionPane.showConfirmDialog(frame, geoDataTxt,
					bundle.getString("cmdParserGM_msg0"), JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (value == JOptionPane.YES_OPTION)
				{ 
				 	// The edges and regions will be transformed in a face.
					parser.setCombineElements("COMB"); 
					meshModel.setCombinedElemType("COMB");
				}
			else
				{ 
				  	// Only the regions will be transformed in a face.
					parser.setCombineElements("PLANE");
					meshModel.setCombinedElemType("PLANE");
				}
		}
		else
		{
			// This is a especial case where exists only framed elements.
			parser.setCombineElements("FRAMED");
			meshModel.setCombinedElemType("FRAMED");
		}

		
		// Copying the GeoDataStructure
		HalfEdgeDataStructure copyDataStructure = parser.copyDataStructure(geoModel);
		
		
		// Setting the copy of GeoDataStructure to the MeshModel
		meshModel.setDataStructure(copyDataStructure);
		
		
		// Setting another attributes
		meshModel.setIsModified(false);
		int n_mdl = ModelList.meshModelList.size() + 1;
		meshModel.setName(geoModel.getName() + "@M" + n_mdl);
		meshModel.setPath(geoModel.getPath());
		meshModel.setHasAttributes(false);

		
		// Makes the Internal Interface Mesh
		InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
		newIntFrame.setMeshModel(meshModel);
		newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + meshModel.getName() + " - v1");
		newIntFrame.setName("v1");

		
		// Adding the observer and the internal frame.
		meshModel.addObserver(newIntFrame);
		frame.addInternalFrame(newIntFrame);
		ModelList.meshModelList.add(meshModel);
		
		frame.getStatusBar().addText(bundle.getString("cmdNew_msg1") + meshModel.getName() + bundle.getString("cmdNew_msg2"));
	}
	
	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}
}
