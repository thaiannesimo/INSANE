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

import br.ufmg.dees.insane.commons.command.CascadeViewCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;

/**
 * This class makes a new view to the current model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 04/08/2007
 */
public class NewViewCommand implements Command {

	private InternalInterfaceGeo	intFrame;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public NewViewCommand(InternalInterfaceGeo parent) {
		this.intFrame = parent;
	}

// *****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		// Gets de current model
		GeoPrepModel mdlAtual = intFrame.getModel();
		int nViews = mdlAtual.countObservers();
		String mdlName = mdlAtual.getName();
		String viewName = "v" + (nViews + 1);

		// Makes a new view for the current model
		InternalInterfaceGeo newIntFrame = new InternalInterfaceGeo();
		newIntFrame.setModel(mdlAtual);
		newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + mdlName + " - " + viewName);
		newIntFrame.setName(viewName);
		
		// Coping the ViewState
		IView geoView = intFrame.getView();
		ViewState geoViewState =  geoView.getViewState();
		IView newGeoView = newIntFrame.getView();
		ViewState newGeoViewState = newGeoView.getViewState();
		
		newGeoView.getDrawingArea().setBackground(geoView.getDrawingArea().getBackground());
		newGeoView.getDrawingArea().setGridColor(geoView.getDrawingArea().getGridColor());
	
		newGeoViewState.getVertexVisualizable().setColor(geoViewState.getVertexVisualizable().getColor());
		newGeoViewState.getEdgeVisualizable().setColor(geoViewState.getEdgeVisualizable().getColor());
		newGeoViewState.getFaceVisualizable().setColor(geoViewState.getFaceVisualizable().getColor());
		newGeoViewState.getGeneralVisualizable().setSelectColor(geoViewState.getGeneralVisualizable().getSelectColor());
		
		// Adding an observer to the model
		mdlAtual.addObserver(newIntFrame);
		intFrame.getOwner().addInternalFrame(newIntFrame);

		// Organize the windows
		int nIntFrames = intFrame.getOwner().getDesktop().getAllFrames().length;

		if (nIntFrames <= 6) {
			TileViewCommand cmd = new TileViewCommand(intFrame);
			cmd.execute();
		} else {
			CascadeViewCommand cmd = new CascadeViewCommand(intFrame);
			cmd.execute();
		}
	}

// *****************************************************************************

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

// *****************************************************************************

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

// *****************************************************************************
}
