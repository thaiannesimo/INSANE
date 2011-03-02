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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.PostpModel;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.StepPostp;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Command to set the mesh state options.
 * @author Samuel Penna, Roque Pitangueira
 * @since January 2005
 */
public class MeshStateOnCommand implements Command {

	private GeneralInternalInterfacePostpJOGL parent;
	private StepPostp model;
	private PostpModel postpModel;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public MeshStateOnCommand(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		PostpViewStateJOGL state = (PostpViewStateJOGL) ((PostpJOGLView) ((IViewJOGL) this.parent.getView())).getViewStateJOGL();
		if (state.isDeformedOn()) {
			state.getMeshVisualizable().setMeshOnOff(true);
			state.getVertexVisualizable().setIsOn(true);
			state.getEdgeVisualizable().setIsOn(true);
			state.getFaceVisualizable().setIsOn(true);
			state.getRestraintsVisualizable().setIsOn(true);
			
			state.setDeformedOn(false);
			state.getMeshVisualizable().setMeshStateOnOff(false);
			state.getVertexStateVisualizable().setIsOn(false);
			state.getEdgeStateVisualizable().setIsOn(false);
			state.getFaceStateVisualizable().setIsOn(false);
			state.getRestraintsStateVisualizable().setIsOn(false);
			((IViewJOGL) this.parent.getView()).getControllerJOGL().compose();
			((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().display();
		} else {
//			state.getMeshVisualizable().setMeshOnOff(false);
//			state.getVertexVisualizable().setIsOn(false);
//			state.getEdgeVisualizable().setIsOn(false);
//			state.getFaceVisualizable().setIsOn(false);
//			state.getRestraintsVisualizable().setIsOn(false);
			
			state.setDeformedOn(true);
			state.getMeshVisualizable().setMeshStateOnOff(true);
			state.getVertexStateVisualizable().setIsOn(true);
			state.getEdgeStateVisualizable().setIsOn(true);
			state.getFaceStateVisualizable().setIsOn(true);
			state.getRestraintsStateVisualizable().setIsOn(true);
			
			state.getMeshVisualizable().setXKey("Displacements-Dx");
			state.getMeshVisualizable().setYKey("Displacements-Dy");
			state.getMeshVisualizable().setZKey("Displacements-Dz");
			((IViewJOGL) this.parent.getView()).getControllerJOGL().compose();
			((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().display();
		}
	}

	/**
	 * Check if a key is in an specified list.
	 * @param list The list.
	 * @param s The specified key.
	 * @return true or false.
	 */
	public boolean checkKey(ArrayList<String> list, String s) {
		for (int i = 0; i < list.size(); i++) {
			if ((list.get(i)).equals(s)) {
				return true;
			}
		}
		return false;
	}

	/** {@inheritDoc} */
	public void undo() {
		
	}

	/** {@inheritDoc} */
	public void redo() {
		
	}

	/**
	 * The method return the model.
	 * @return Returns The model.
	 */
	public StepPostp getModel() {
		return model;
	}

	/**
	 * The method set the field model from the parameter model.
	 * @param model The model to set.
	 */
	public void setModel(StepPostp model) {
		this.model = model;
	}

	/**
	 * The method return the postpModel.
	 * @return Returns The postpModel.
	 */
	public PostpModel getPostpModel() {
		return postpModel;
	}

	/**
	 * The method set the field postpModel from the parameter postpModel.
	 * @param postpModel The postpModel to set.
	 */
	public void setPostpModel(PostpModel postpModel) {
		this.postpModel = postpModel;
	}

	/**The method return the getParent.
	 * @return the parent
	 */
	public GeneralInternalInterfacePostpJOGL getParent() {
		return parent;
	}

	/**The method sets the InternalInterfacePostpJOGL.
	 * @param parent the parent to set
	 */
	public void setParent(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

}
