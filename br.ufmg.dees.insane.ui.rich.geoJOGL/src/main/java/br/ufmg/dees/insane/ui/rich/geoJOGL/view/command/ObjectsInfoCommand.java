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
package br.ufmg.dees.insane.ui.rich.geoJOGL.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.CancelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;

/**
 * A command to add vertices.
 * @author Vilela, Carlos Henrique Belém
 * @since 17 dez 2008
 */
public class ObjectsInfoCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private GeoJOGLPrepController		controller;
	private DrawingAreaJOGL				da;

// *****************************************************************************

	/** This constructor default. */
	public ObjectsInfoCommand() {
	}

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public ObjectsInfoCommand(InternalInterfaceGeoJOGL parent) {
		this.intFrame = parent;
		this.controller = (GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
	}

// ***************************************************************************

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute() {
		boolean v = controller.getSelectedVerticesList().isEmpty();
		boolean e = controller.getSelectedEdgesList().isEmpty();
		boolean f = controller.getSelectedFacesList().isEmpty();
		
		da.removeAllCommands();

		if (v & e & f) {
			new ObjectsInfoNoneSelectedCommand(intFrame).execute();
		} else {
			if ((!v & e & f) && (controller.getSelectedVerticesList().size() == 1)) {
				//da.setClickedCommand(new VertexInfoDialog(intFrame));
			} else if ((v & !e & f) && (controller.getSelectedEdgesList().size() == 1)) {
				//da.setClickedCommand(new ObjectsInfoCommand(intFrame));
			} else if ((v & e & !f) && (controller.getSelectedFacesList().size() == 1)) {
				//da.setClickedCommand(new ObjectsInfoCommand(intFrame));	
			} else {
				//da.setClickedCommand(new ObjectsInfoSelectedCommand(intFrame));
			}
		}

		da.setRightClickedCommand(new CancelCommandJOGL(intFrame));
		da.setCursor();
		da.setShape(null);
		da.setMovedCommand(new DoesNothingCommand());
	}

// ****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// ****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

// ****************************************************************************

} // end of this class
