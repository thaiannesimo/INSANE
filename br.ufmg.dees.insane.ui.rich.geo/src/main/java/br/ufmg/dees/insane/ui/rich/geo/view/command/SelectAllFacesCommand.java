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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 20/03/2007
 * @version 30/05/2007
 */
public class SelectAllFacesCommand implements Command {

	private InternalInterfaceGeo	intFrame;

// *****************************************************************************

	/** The empty contructor */
	public SelectAllFacesCommand() {
	}

	/** This constructor receives an internal frame. */
	public SelectAllFacesCommand(InternalInterfaceGeo parent) {
		this.intFrame = parent;
	}

// *****************************************************************************

	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdSelect_msg10"));
		
		intFrame.getView().getController().deSelectAll();
		intFrame.getView().getDrawingArea().repaint();
		
		((GeoPrepController) intFrame.getView().getController()).selectAllFaces();
		intFrame.getView().getDrawingArea().repaint();
	}

// *****************************************************************************

	/** The undo method. */
	public void undo() {
		intFrame.getView().getController().deSelectAll();
		intFrame.getView().getDrawingArea().repaint();
	}

// *****************************************************************************

	/** The redo method. */
	public void redo() {
		this.execute();
	}

// ****************************************************************************
} // end of this class

