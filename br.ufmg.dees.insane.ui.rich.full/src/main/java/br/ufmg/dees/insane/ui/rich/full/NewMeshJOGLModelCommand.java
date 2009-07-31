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
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.parser.ParserGeoJOGLToMeshJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceMeshJOGL;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog.ChooseCombinableDialog;

/**
 * This command makes a new MeshModel using a copy of Planar Subdivision 
 * from the Geometric Model (OpenGL).
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque & Cordeiro, Debora
 * @since 28 July 2009
 */

public class NewMeshJOGLModelCommand implements Command {

	private InternalInterface intFrame;
	private InsaneInterface frame;
	private HalfEdgeDataStructure meshModel;
	private ResourceBundle bundle;

//  ****************************************************************************	
	
	/**
	 * This constructor receives frame.
	 * @param owner The owner InsaneInterface
	 */
	public NewMeshJOGLModelCommand(InsaneInterface owner) {
		this.frame = owner;
	}

//  ****************************************************************************	
	/**
	 * Makes the model.
	 */
	public void execute() {		
		this.intFrame = this.frame.getActiveInternalFrame();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		
		if (intFrame instanceof InternalInterfaceGeoJOGL) {
			this.makeMeshModel();
		} else if (intFrame instanceof InternalInterfaceMeshJOGL) {
			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Makes a mesh model.
	 */
	private void makeMeshModel() {
				
		// Opening a dialog to choose the combinable.
		ChooseCombinableDialog combDialog = new ChooseCombinableDialog(intFrame,false);
		combDialog.setVisible(true);
					
	}

//  ****************************************************************************
	
	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

//  ****************************************************************************
	
	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}
	
//  ****************************************************************************	
}
