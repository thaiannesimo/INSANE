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
package br.ufmg.dees.insane.ui.rich.full;

import java.util.ResourceBundle;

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
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since october 2006
 * @version 17/09/2007
 */
public class NewMeshModelCommand implements Command {

	private InternalInterfaceGeo intFrame;
	private final InsaneInterface frame;
	private MeshPrepModel meshModel;

	/**
	 * This constructor receives frame.
	 * @param owner the owner
	 */
	public NewMeshModelCommand(InsaneInterface owner) {
		this.frame = owner;
	}
				
	/**
	 * Makes the model.
	 */
	public void execute() {		
		this.intFrame = (InternalInterfaceGeo) this.frame.getActiveInternalFrame();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
		
		GeoPrepModel geoModel = intFrame.getModel();
		
		// makes a new MeshPrepModel
		meshModel = new MeshPrepModel();
		
		// Copying the GeoPrep PlanarSubdivision
		ParserGeoToMesh parser = new ParserGeoToMesh();
		HalfEdgeDataStructure copyDataStructure = parser.copyDataStructure(geoModel);
		meshModel.setDataStructure(copyDataStructure);
		
		meshModel.setIsModified(false);
		
		int nmdl = ModelList.meshModelList.size() + 1;
		meshModel.setName(geoModel.getName() + "@M" + nmdl);
		meshModel.setPath(geoModel.getPath());
		meshModel.setHasAttributes(false);

		// Makes the Internal Interface Mesh
		InternalInterfaceMesh newIntFrame = new InternalInterfaceMesh();
		newIntFrame.setMeshModel(meshModel);
		newIntFrame.setTitle(bundle.getString("gIntFrameMesh") + meshModel.getName() + " - v1");
		newIntFrame.setName("v1");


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
